package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StorageRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CleanRuleEntity
import com.example.data.local.CleanupLogEntity
import com.example.model.ApiCallTrace
import com.example.model.CleanCategoryResult
import com.example.model.JunkFile
import com.example.model.OsintReport
import com.example.model.OsintThreatCheckResponse
import com.example.model.ScanResult
import com.example.model.SqlExecutionResult
import com.example.utils.SoundFeedback
import com.example.utils.SoundType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class PendingThreatAction(
    val threat: OsintThreatCheckResponse,
    val categoryName: String,
    val fileId: String? = null,
    val fromWebView: Boolean = false
)

data class CleanerUiState(
    val scanResult: ScanResult? = null,
    val isScanning: Boolean = false,
    val scanStage: String = "Tap Re-Scan to diagnose storage",
    val scanProgress: Int = 0,
    val isCleaningAll: Boolean = false,
    val cleaningCategories: Set<String> = emptySet(),
    val deepScanEnabled: Boolean = true,
    val selectedCategoryName: String? = null,
    val statusMessage: String? = null,
    val isMuted: Boolean = false
)

data class WebViewUiState(
    val scanData: ScanResult? = null,
    val isScanning: Boolean = false,
    val scanStatusText: String = "Ready to perform full analysis",
    val displaySizeText: String = "0 MB",
    val cleaningCategories: Set<String> = emptySet(),
    val cleanedCategories: Set<String> = emptySet(),
    val showNetworkInspector: Boolean = false,
    val showHistoryModal: Boolean = false,
    val lastApiCall: ApiCallTrace? = null
)

data class OsintUiState(
    val hashInput: String = "3a52e07198e3b26c2e3612502efae8eb3595cfad7e1f4094a9a957d1976a26df",
    val isQuerying: Boolean = false,
    val activeResult: OsintThreatCheckResponse? = null,
    val recentQueries: List<String> = listOf(
        "3a52e07198e3b26c2e3612502efae8eb3595cfad7e1f4094a9a957d1976a26df",
        "d7a8fbb307d7809469ca9ab5d0fed30e",
        "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918",
        "6b86b273ff34fce19d6b804eff5a3f5747ada4eaa22f1d49c01e52ddb7875b4b"
    ),
    val reports: List<OsintReport> = emptyList(),
    val selectedReport: OsintReport? = null,
    val ruleAddedBanner: String? = null
)

data class SqlUiState(
    val sqlQuery: String = "SELECT * FROM clean_rules WHERE is_malicious = 1;",
    val queryResult: SqlExecutionResult? = null
)

class CleanerViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = StorageRepository(database)
    private val sound = SoundFeedback()

    val rules: StateFlow<List<CleanRuleEntity>> = repository.rulesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val logs: StateFlow<List<CleanupLogEntity>> = repository.logsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _cleanerState = MutableStateFlow(CleanerUiState())
    val cleanerState: StateFlow<CleanerUiState> = _cleanerState.asStateFlow()

    private val _webViewState = MutableStateFlow(WebViewUiState())
    val webViewState: StateFlow<WebViewUiState> = _webViewState.asStateFlow()

    private val _osintState = MutableStateFlow(
        OsintUiState(
            reports = repository.getOsintReports(),
            selectedReport = repository.getOsintReports().firstOrNull()
        )
    )
    val osintState: StateFlow<OsintUiState> = _osintState.asStateFlow()

    private val _sqlState = MutableStateFlow(SqlUiState())
    val sqlState: StateFlow<SqlUiState> = _sqlState.asStateFlow()

    private val _pendingThreat = MutableStateFlow<PendingThreatAction?>(null)
    val pendingThreat: StateFlow<PendingThreatAction?> = _pendingThreat.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            runScan(silent = true)
        }
    }

    fun playPop() = sound.play(SoundType.POP)

    fun toggleMute() {
        val next = !_cleanerState.value.isMuted
        sound.isMuted = next
        _cleanerState.update { it.copy(isMuted = next) }
    }

    fun toggleDeepScanMode() {
        sound.play(SoundType.POP)
        val next = !_cleanerState.value.deepScanEnabled
        _cleanerState.update { it.copy(deepScanEnabled = next) }
        viewModelScope.launch {
            val snapshot = repository.getCurrentScanSnapshot(next)
            _cleanerState.update { it.copy(scanResult = snapshot) }
        }
    }

    fun resetDemoData() {
        sound.play(SoundType.CLEAN)
        viewModelScope.launch {
            repository.resetDemoStorage()
            _webViewState.update {
                it.copy(
                    cleanedCategories = emptySet(),
                    scanData = null,
                    displaySizeText = "0 MB",
                    scanStatusText = "Ready to perform full analysis"
                )
            }
            runScan(silent = true)
            _cleanerState.update { it.copy(statusMessage = "Mock Android storage restored to default") }
        }
    }

    fun clearStatusMessage() {
        _cleanerState.update { it.copy(statusMessage = null) }
    }

    fun runScan(silent: Boolean = false) {
        if (_cleanerState.value.isScanning) return
        if (!silent) sound.play(SoundType.SCAN)

        viewModelScope.launch {
            _cleanerState.update {
                it.copy(isScanning = true, scanProgress = 5, statusMessage = null)
            }
            val deep = _cleanerState.value.deepScanEnabled
            val result = repository.runScan(deep) { stage, pct ->
                _cleanerState.update { it.copy(scanStage = stage, scanProgress = pct) }
            }
            _cleanerState.update {
                it.copy(
                    isScanning = false,
                    scanResult = result,
                    scanProgress = 100,
                    scanStage = "${result.totalFiles} junk items identified"
                )
            }
            if (!silent) sound.play(SoundType.BEEP)
        }
    }

    fun openCategorySheet(categoryName: String) {
        sound.play(SoundType.POP)
        _cleanerState.update { it.copy(selectedCategoryName = categoryName) }
    }

    fun closeCategorySheet() {
        _cleanerState.update { it.copy(selectedCategoryName = null) }
    }

    fun cleanCategory(categoryName: String, forceConfirm: Boolean = false) {
        viewModelScope.launch {
            _cleanerState.update {
                it.copy(cleaningCategories = it.cleaningCategories + categoryName)
            }
            sound.play(SoundType.CLEAN)

            when (val result = repository.cleanCategory(categoryName, forceConfirm)) {
                is CleanCategoryResult.ThreatWarning -> {
                    sound.play(SoundType.ALERT)
                    _cleanerState.update {
                        it.copy(cleaningCategories = it.cleaningCategories - categoryName)
                    }
                    _pendingThreat.value = PendingThreatAction(
                        threat = result.threatInfo,
                        categoryName = categoryName,
                        fromWebView = false
                    )
                }

                is CleanCategoryResult.Success -> {
                    sound.play(SoundType.SUCCESS)
                    val snapshot = repository.getCurrentScanSnapshot(_cleanerState.value.deepScanEnabled)
                    _cleanerState.update { state ->
                        state.copy(
                            cleaningCategories = state.cleaningCategories - categoryName,
                            scanResult = snapshot,
                            selectedCategoryName = if (state.selectedCategoryName == categoryName) null else state.selectedCategoryName,
                            statusMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun deleteSingleFile(file: JunkFile, forceConfirm: Boolean = false) {
        viewModelScope.launch {
            val result = repository.deleteSingleFile(file.id, forceConfirm) ?: return@launch
            when (result) {
                is CleanCategoryResult.ThreatWarning -> {
                    sound.play(SoundType.ALERT)
                    _pendingThreat.value = PendingThreatAction(
                        threat = result.threatInfo,
                        categoryName = result.category,
                        fileId = file.id,
                        fromWebView = false
                    )
                }

                is CleanCategoryResult.Success -> {
                    sound.play(SoundType.POP)
                    val snapshot = repository.getCurrentScanSnapshot(_cleanerState.value.deepScanEnabled)
                    _cleanerState.update {
                        it.copy(scanResult = snapshot, statusMessage = result.message)
                    }
                }
            }
        }
    }

    fun cleanAll() {
        if (_cleanerState.value.isCleaningAll || _cleanerState.value.isScanning) return
        viewModelScope.launch {
            val deep = _cleanerState.value.deepScanEnabled
            val threatWarning = repository.findPendingMaliciousCategory(deep)
            if (threatWarning != null) {
                sound.play(SoundType.ALERT)
                _pendingThreat.value = PendingThreatAction(
                    threat = threatWarning.threatInfo,
                    categoryName = threatWarning.category,
                    fromWebView = false
                )
                return@launch
            }

            _cleanerState.update { it.copy(isCleaningAll = true) }
            sound.play(SoundType.CLEAN)
            delay(450L)
            val (freedBytes, filesRemoved) = repository.cleanAll(deep)
            val snapshot = repository.getCurrentScanSnapshot(deep)
            sound.play(SoundType.SUCCESS)
            val freedMb = String.format(Locale.US, "%.1f", freedBytes / (1024.0 * 1024.0))
            _cleanerState.update {
                it.copy(
                    isCleaningAll = false,
                    scanResult = snapshot,
                    statusMessage = "Purged $filesRemoved items ($freedMb MB freed)"
                )
            }
        }
    }

    // --- WebView / PHP API Mode ---

    fun toggleNetworkInspector() {
        sound.play(SoundType.POP)
        _webViewState.update { it.copy(showNetworkInspector = !it.showNetworkInspector) }
    }

    fun openWebViewHistory() {
        sound.play(SoundType.BEEP)
        viewModelScope.launch {
            val recent = repository.getRecentLogsOnce(10)
            val summaryJson = recent.joinToString(prefix = "[", postfix = "]") {
                "{\"id\":${it.id},\"category\":\"${it.category}\",\"bytes_freed\":${it.bytesFreed}}"
            }
            _webViewState.update {
                it.copy(
                    showHistoryModal = true,
                    lastApiCall = ApiCallTrace(
                        method = "GET",
                        endpoint = "api.php?action=history",
                        response = "{\"status\":\"success\",\"history\":$summaryJson}"
                    )
                )
            }
        }
    }

    fun closeWebViewHistory() {
        _webViewState.update { it.copy(showHistoryModal = false) }
    }

    fun runWebViewScan() {
        if (_webViewState.value.isScanning) return
        sound.play(SoundType.SCAN)
        viewModelScope.launch {
            _webViewState.update {
                it.copy(
                    isScanning = true,
                    displaySizeText = "Scanning...",
                    lastApiCall = ApiCallTrace(
                        method = "GET",
                        endpoint = "api.php?action=scan",
                        response = "Waiting for response..."
                    )
                )
            }

            val result = repository.runScan(deepScanEnabled = true) { stage, _ ->
                _webViewState.update { it.copy(scanStatusText = stage) }
            }

            val mbText = String.format(Locale.US, "%.1f MB", result.totalBytes / (1024.0 * 1024.0))
            val catSummary = result.categories.entries.joinToString(",") { (k, v) ->
                "\"$k\":{\"count\":${v.count},\"size\":${v.sizeBytes}}"
            }
            sound.play(SoundType.BEEP)

            _webViewState.update {
                it.copy(
                    isScanning = false,
                    scanData = result,
                    displaySizeText = mbText,
                    scanStatusText = "${result.totalFiles} junk items found",
                    cleanedCategories = emptySet(),
                    lastApiCall = ApiCallTrace(
                        method = "GET",
                        endpoint = "api.php?action=scan",
                        response = "{\"status\":\"success\",\"total_files\":${result.totalFiles},\"total_bytes\":${result.totalBytes},\"categories\":{$catSummary}}"
                    )
                )
            }
            // Keep Native Cleaner state synced too
            _cleanerState.update { it.copy(scanResult = result) }
        }
    }

    fun cleanWebViewCategory(categoryName: String, forceConfirm: Boolean = false) {
        val currentScan = _webViewState.value.scanData ?: return
        val cat = currentScan.categories[categoryName] ?: return
        val payloadJson = "{\"category\":\"$categoryName\",\"bytes_freed\":${cat.sizeBytes},\"files_removed\":${cat.count},\"force_confirm\":$forceConfirm}"

        viewModelScope.launch {
            sound.play(SoundType.CLEAN)
            _webViewState.update {
                it.copy(
                    cleaningCategories = it.cleaningCategories + categoryName,
                    lastApiCall = ApiCallTrace(
                        method = "POST",
                        endpoint = "api.php?action=clean",
                        payload = payloadJson,
                        response = "Running VirusTotal OSINT heuristic check..."
                    )
                )
            }

            delay(350L)
            when (val res = repository.cleanCategory(categoryName, forceConfirm)) {
                is CleanCategoryResult.ThreatWarning -> {
                    sound.play(SoundType.ALERT)
                    _webViewState.update {
                        it.copy(
                            cleaningCategories = it.cleaningCategories - categoryName,
                            lastApiCall = ApiCallTrace(
                                method = "POST",
                                endpoint = "api.php?action=clean",
                                payload = payloadJson,
                                response = "{\"status\":\"warning\",\"requires_confirmation\":true,\"threat\":\"${res.threatInfo.threatName}\",\"ratio\":\"${res.threatInfo.detectionRatio}\"}"
                            )
                        )
                    }
                    _pendingThreat.value = PendingThreatAction(
                        threat = res.threatInfo,
                        categoryName = categoryName,
                        fromWebView = true
                    )
                }

                is CleanCategoryResult.Success -> {
                    sound.play(SoundType.SUCCESS)
                    val refreshed = repository.getCurrentScanSnapshot(true)
                    val mbText = String.format(Locale.US, "%.1f MB", refreshed.totalBytes / (1024.0 * 1024.0))
                    _webViewState.update {
                        it.copy(
                            cleaningCategories = it.cleaningCategories - categoryName,
                            cleanedCategories = it.cleanedCategories + categoryName,
                            scanData = refreshed,
                            displaySizeText = mbText,
                            scanStatusText = "${refreshed.totalFiles} junk items remaining",
                            lastApiCall = ApiCallTrace(
                                method = "POST",
                                endpoint = "api.php?action=clean",
                                payload = payloadJson,
                                response = "{\"status\":\"success\",\"message\":\"Successfully cleaned $categoryName\",\"bytes_freed\":${res.bytesFreed}}"
                            )
                        )
                    }
                    _cleanerState.update { it.copy(scanResult = refreshed) }
                }
            }
        }
    }

    fun confirmPendingThreatDeletion() {
        val pending = _pendingThreat.value ?: return
        _pendingThreat.value = null

        if (pending.fromWebView) {
            cleanWebViewCategory(pending.categoryName, forceConfirm = true)
        } else if (pending.fileId != null) {
            viewModelScope.launch {
                val res = repository.deleteSingleFile(pending.fileId, forceConfirmMalicious = true)
                val snapshot = repository.getCurrentScanSnapshot(_cleanerState.value.deepScanEnabled)
                sound.play(SoundType.CLEAN)
                _cleanerState.update {
                    it.copy(
                        scanResult = snapshot,
                        statusMessage = (res as? CleanCategoryResult.Success)?.message
                    )
                }
            }
        } else {
            cleanCategory(pending.categoryName, forceConfirm = true)
        }
    }

    fun cancelPendingThreatDeletion() {
        sound.play(SoundType.POP)
        _pendingThreat.value = null
    }

    // --- OSINT Lab ---

    fun updateHashInput(value: String) {
        _osintState.update { it.copy(hashInput = value) }
    }

    fun selectOsintReport(report: OsintReport) {
        sound.play(SoundType.POP)
        _osintState.update { it.copy(selectedReport = report, hashInput = report.sha256) }
        queryOsintHash(report.sha256)
    }

    fun queryOsintHash(rawHash: String = _osintState.value.hashInput) {
        val trimmed = rawHash.trim()
        if (trimmed.isEmpty()) return

        sound.play(SoundType.SCAN)
        viewModelScope.launch {
            _osintState.update {
                it.copy(hashInput = trimmed, isQuerying = true, ruleAddedBanner = null)
            }
            val result = repository.checkFileThreat(trimmed)
            sound.play(if (result.isMalicious) SoundType.ALERT else SoundType.SUCCESS)
            _osintState.update { state ->
                val updatedHistory = if (trimmed in state.recentQueries) {
                    state.recentQueries
                } else {
                    (listOf(trimmed) + state.recentQueries).take(6)
                }
                state.copy(
                    isQuerying = false,
                    activeResult = result,
                    recentQueries = updatedHistory
                )
            }
        }
    }

    fun addRuleFromThreat(threat: OsintThreatCheckResponse) {
        val pattern = threat.suggestedRulePattern ?: "*${threat.hash.take(8)}*"
        val ruleName = "OSINT Block: ${threat.threatName}"
        viewModelScope.launch {
            repository.addRule(
                ruleName = ruleName,
                targetPattern = pattern,
                isMalicious = true,
                description = "Auto-generated rule from VirusTotal query (${threat.detectionRatio})"
            )
            sound.play(SoundType.SUCCESS)
            _osintState.update {
                it.copy(ruleAddedBanner = "Added rule: $pattern (is_malicious = 1)")
            }
        }
    }

    // --- SQLite Manager ---

    fun addCleanRule(ruleName: String, targetPattern: String, isMalicious: Boolean, description: String) {
        if (ruleName.isBlank() || targetPattern.isBlank()) return
        viewModelScope.launch {
            repository.addRule(ruleName.trim(), targetPattern.trim(), isMalicious, description.trim())
            sound.play(SoundType.SUCCESS)
        }
    }

    fun toggleRuleActive(id: Int) {
        sound.play(SoundType.POP)
        viewModelScope.launch { repository.toggleRuleActive(id) }
    }

    fun toggleRuleMalicious(id: Int) {
        sound.play(SoundType.POP)
        viewModelScope.launch { repository.toggleRuleMalicious(id) }
    }

    fun deleteRule(id: Int) {
        sound.play(SoundType.CLEAN)
        viewModelScope.launch { repository.deleteRule(id) }
    }

    fun updateSqlQuery(query: String) {
        _sqlState.update { it.copy(sqlQuery = query) }
    }

    fun executeSqlQuery(queryOverride: String? = null) {
        val query = queryOverride ?: _sqlState.value.sqlQuery
        sound.play(SoundType.BEEP)
        viewModelScope.launch {
            val result = repository.executeSql(query)
            _sqlState.update { it.copy(sqlQuery = query, queryResult = result) }
        }
    }
}
