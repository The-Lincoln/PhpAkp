package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.CleanRuleEntity
import com.example.data.local.CleanupLogEntity
import com.example.model.CategorySummary
import com.example.model.CleanCategoryResult
import com.example.model.JunkFile
import com.example.model.OsintReport
import com.example.model.OsintThreatCheckResponse
import com.example.model.RiskLevel
import com.example.model.ScanResult
import com.example.model.ScanStatus
import com.example.model.SqlExecutionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StorageRepository(private val database: AppDatabase) {

    private val dao = database.cleanerDao()
    private val filesMutex = Mutex()
    private var currentFiles: MutableMap<String, MutableList<JunkFile>> =
        MockStorageDataset.createDefaultJunkFiles()

    val rulesFlow: Flow<List<CleanRuleEntity>> = dao.observeRules()
    val logsFlow: Flow<List<CleanupLogEntity>> = dao.observeLogs()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getRuleCount() == 0) {
            dao.insertRules(MockStorageDataset.defaultRules)
        }
        if (dao.getLogCount() == 0) {
            dao.insertLogs(MockStorageDataset.initialLogs)
        }
    }

    suspend fun resetDemoStorage() {
        filesMutex.withLock {
            currentFiles = MockStorageDataset.createDefaultJunkFiles()
        }
    }

    suspend fun runScan(
        deepScanEnabled: Boolean,
        onProgress: (stage: String, percent: Int) -> Unit
    ): ScanResult {
        ensureSeeded()

        val stages = listOf(
            "Loading SQLite clean_rules & active glob patterns..." to 15,
            if (deepScanEnabled) {
                "Scanning /data/user/0 & shared storage volumes..."
            } else {
                "Scanning app-scoped sandbox cache directory..."
            } to 35,
            "Traversing MediaStore & .thumbnails buffers..." to 60,
            "Analyzing Orphaned APK headers & AndroidManifest..." to 80,
            "Executing OSINT hash queries & threat heuristics..." to 95,
            "Compiling storage diagnostic payload..." to 100
        )

        for ((stage, pct) in stages) {
            onProgress(stage, pct)
            delay(180L)
        }

        return buildScanResult(deepScanEnabled)
    }

    suspend fun getCurrentScanSnapshot(deepScanEnabled: Boolean): ScanResult {
        return buildScanResult(deepScanEnabled)
    }

    private suspend fun buildScanResult(deepScanEnabled: Boolean): ScanResult = filesMutex.withLock {
        val categories = linkedMapOf<String, CategorySummary>()
        var totalFiles = 0
        var totalBytes = 0L

        for ((catName, fileList) in currentFiles) {
            val visibleFiles = if (deepScanEnabled || catName == "App Cache") {
                fileList.toList()
            } else {
                emptyList()
            }
            val catSize = visibleFiles.sumOf { it.sizeBytes }
            val catCount = visibleFiles.size
            totalFiles += catCount
            totalBytes += catSize

            val meta = MockStorageDataset.categoryMetadata[catName]
            categories[catName] = CategorySummary(
                name = catName,
                count = catCount,
                sizeBytes = catSize,
                description = meta?.description ?: "Targeted storage directory",
                iconKey = meta?.iconKey ?: "folder",
                files = visibleFiles,
                isCleaned = catCount == 0
            )
        }

        ScanResult(
            status = ScanStatus.SUCCESS,
            totalFiles = totalFiles,
            totalBytes = totalBytes,
            categories = categories,
            scanTimestamp = System.currentTimeMillis()
        )
    }

    suspend fun cleanCategory(
        categoryName: String,
        forceConfirmMalicious: Boolean = false
    ): CleanCategoryResult {
        val snapshotFiles = filesMutex.withLock {
            currentFiles[categoryName]?.toList().orEmpty()
        }

        if (snapshotFiles.isEmpty()) {
            return CleanCategoryResult.Success(
                category = categoryName,
                bytesFreed = 0L,
                filesRemoved = 0,
                message = "No files to clean in this category"
            )
        }

        if (!forceConfirmMalicious) {
            val flagged = snapshotFiles.firstOrNull {
                it.riskLevel == RiskLevel.MALICIOUS ||
                    it.riskLevel == RiskLevel.SUSPICIOUS ||
                    it.ext.equals("apk", ignoreCase = true)
            }
            if (flagged != null) {
                val hash = flagged.hashSha256.ifEmpty { flagged.hashMd5 }
                val threat = OsintThreatEngine.checkFileThreat(hash, flagged.name)
                if (threat.isMalicious) {
                    return CleanCategoryResult.ThreatWarning(
                        category = categoryName,
                        threatInfo = threat,
                        message = "Security Warning: ${flagged.name} was flagged by VirusTotal OSINT intelligence (${threat.detectionRatio}). Explicit user confirmation required before deletion."
                    )
                }
            }
        }

        var count = 0
        var bytes = 0L
        filesMutex.withLock {
            val list = currentFiles[categoryName]
            if (list != null) {
                count = list.size
                bytes = list.sumOf { it.sizeBytes }
                list.clear()
            }
        }

        if (count > 0) {
            dao.insertLog(
                CleanupLogEntity(
                    category = categoryName,
                    filesRemoved = count,
                    bytesFreed = bytes,
                    cleanedAt = currentTimestamp()
                )
            )
        }

        val mb = String.format(Locale.US, "%.1f", bytes / (1024.0 * 1024.0))
        return CleanCategoryResult.Success(
            category = categoryName,
            bytesFreed = bytes,
            filesRemoved = count,
            message = "Successfully cleaned $categoryName ($mb MB freed)"
        )
    }

    suspend fun deleteSingleFile(
        fileId: String,
        forceConfirmMalicious: Boolean = false
    ): CleanCategoryResult? {
        val match = filesMutex.withLock {
            currentFiles.entries.firstNotNullOfOrNull { (cat, list) ->
                list.firstOrNull { it.id == fileId }?.let { cat to it }
            }
        } ?: return null

        val (categoryName, targetFile) = match
        if (!forceConfirmMalicious &&
            (targetFile.riskLevel == RiskLevel.MALICIOUS || targetFile.riskLevel == RiskLevel.SUSPICIOUS)
        ) {
            val hash = targetFile.hashSha256.ifEmpty { targetFile.hashMd5 }
            val threat = OsintThreatEngine.checkFileThreat(hash, targetFile.name)
            if (threat.isMalicious) {
                return CleanCategoryResult.ThreatWarning(
                    category = categoryName,
                    threatInfo = threat,
                    message = "Security Warning: ${targetFile.name} flagged by VirusTotal OSINT (${threat.detectionRatio}).",
                    fileId = targetFile.id
                )
            }
        }

        val removed = filesMutex.withLock {
            currentFiles[categoryName]?.removeAll { it.id == fileId } == true
        }

        if (removed) {
            dao.insertLog(
                CleanupLogEntity(
                    category = "$categoryName (${targetFile.name})",
                    filesRemoved = 1,
                    bytesFreed = targetFile.sizeBytes,
                    cleanedAt = currentTimestamp()
                )
            )
        }

        return CleanCategoryResult.Success(
            category = categoryName,
            bytesFreed = targetFile.sizeBytes,
            filesRemoved = 1,
            message = "Deleted ${targetFile.name}"
        )
    }

    suspend fun findPendingMaliciousCategory(deepScanEnabled: Boolean): CleanCategoryResult.ThreatWarning? {
        val candidate = filesMutex.withLock {
            currentFiles.entries.firstNotNullOfOrNull { (catName, list) ->
                if (!deepScanEnabled && catName != "App Cache") return@firstNotNullOfOrNull null
                list.firstOrNull { it.riskLevel == RiskLevel.MALICIOUS }?.let { catName to it }
            }
        } ?: return null

        val (catName, malFile) = candidate
        val hash = malFile.hashSha256.ifEmpty { malFile.hashMd5 }
        val threat = OsintThreatEngine.checkFileThreat(hash, malFile.name)
        return if (threat.isMalicious) {
            CleanCategoryResult.ThreatWarning(
                category = catName,
                threatInfo = threat,
                message = "Malicious payload found in $catName (${malFile.name})."
            )
        } else {
            null
        }
    }

    suspend fun cleanAll(deepScanEnabled: Boolean): Pair<Long, Int> {
        var totalBytes = 0L
        var totalFiles = 0
        val timestamp = currentTimestamp()
        val logsToInsert = mutableListOf<CleanupLogEntity>()

        filesMutex.withLock {
            for ((catName, fileList) in currentFiles) {
                if (!deepScanEnabled && catName != "App Cache") continue
                if (fileList.isNotEmpty()) {
                    val catBytes = fileList.sumOf { it.sizeBytes }
                    val catCount = fileList.size
                    totalBytes += catBytes
                    totalFiles += catCount
                    logsToInsert.add(
                        CleanupLogEntity(
                            category = catName,
                            filesRemoved = catCount,
                            bytesFreed = catBytes,
                            cleanedAt = timestamp
                        )
                    )
                    fileList.clear()
                }
            }
        }

        if (logsToInsert.isNotEmpty()) {
            dao.insertLogs(logsToInsert)
        }
        return totalBytes to totalFiles
    }

    suspend fun addRule(
        ruleName: String,
        targetPattern: String,
        isMalicious: Boolean,
        description: String? = null
    ) {
        dao.insertRule(
            CleanRuleEntity(
                ruleName = ruleName,
                targetPattern = targetPattern,
                isActive = 1,
                isMalicious = if (isMalicious) 1 else 0,
                description = description?.takeIf { it.isNotBlank() } ?: "Clean rule for $targetPattern"
            )
        )
    }

    suspend fun toggleRuleActive(id: Int) = dao.toggleRuleActive(id)

    suspend fun toggleRuleMalicious(id: Int) = dao.toggleRuleMalicious(id)

    suspend fun deleteRule(id: Int) = dao.deleteRuleById(id)

    suspend fun getRecentLogsOnce(limit: Int = 10): List<CleanupLogEntity> =
        dao.getLogsOnce().take(limit)

    suspend fun checkFileThreat(rawHash: String, fileName: String? = null): OsintThreatCheckResponse =
        OsintThreatEngine.checkFileThreat(rawHash, fileName)

    fun getOsintReports(): List<OsintReport> = OsintThreatEngine.getOsintReports()

    suspend fun executeSql(rawSql: String): SqlExecutionResult = withContext(Dispatchers.IO) {
        val trimmed = rawSql.trim()
        if (trimmed.isEmpty()) {
            return@withContext SqlExecutionResult(
                success = false,
                message = "Enter a SQLite query to execute."
            )
        }

        val upper = trimmed.uppercase(Locale.US)
        val db = database.openHelper.writableDatabase
        return@withContext try {
            if (upper.startsWith("SELECT") || upper.startsWith("PRAGMA")) {
                db.query(trimmed).use { cursor ->
                    val columns = cursor.columnNames.toList()
                    val rows = mutableListOf<Map<String, String>>()
                    while (cursor.moveToNext()) {
                        val row = linkedMapOf<String, String>()
                        for (index in columns.indices) {
                            val value = when (cursor.getType(index)) {
                                android.database.Cursor.FIELD_TYPE_NULL -> "NULL"
                                android.database.Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index).toString()
                                android.database.Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(index).toString()
                                android.database.Cursor.FIELD_TYPE_BLOB -> "<BLOB>"
                                else -> cursor.getString(index) ?: "NULL"
                            }
                            row[columns[index]] = value
                        }
                        rows.add(row)
                    }
                    SqlExecutionResult(
                        success = true,
                        columns = columns,
                        rows = rows,
                        rowCount = rows.size
                    )
                }
            } else {
                db.execSQL(trimmed)
                // Notify Room observers by invalidating tables
                database.invalidationTracker.refreshVersionsAsync()
                SqlExecutionResult(
                    success = true,
                    message = "SQL statement executed against storage_cleaner.db.",
                    rowCount = 1
                )
            }
        } catch (ex: Exception) {
            SqlExecutionResult(
                success = false,
                message = "SQLite Error: ${ex.message ?: ex.javaClass.simpleName}"
            )
        }
    }

    private fun currentTimestamp(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        return formatter.format(Date())
    }
}
