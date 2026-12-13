package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OsintThreatEngine
import com.example.model.HashType
import com.example.model.OsintReport
import com.example.model.OsintThreatCheckResponse
import com.example.model.RiskLevel
import com.example.model.VendorResultStatus
import com.example.ui.OsintUiState
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber950
import com.example.ui.theme.Cyan300
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Cyan950
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald950
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Purple400
import com.example.ui.theme.Rose300
import com.example.ui.theme.Rose400
import com.example.ui.theme.Rose600
import com.example.ui.theme.Rose950
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OsintLabScreen(
    uiState: OsintUiState,
    onHashInputChange: (String) -> Unit,
    onQueryHash: (String) -> Unit,
    onSelectReport: (OsintReport) -> Unit,
    onAddRuleFromThreat: (OsintThreatCheckResponse) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copiedHash by remember { mutableStateOf(false) }
    val detectedAlgo = OsintThreatEngine.detectHashType(uiState.hashInput)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Amber400.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Amber400.copy(alpha = 0.35f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Amber400,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "OSINT Threat Intelligence",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate100
                            )
                            Text(
                                text = "Audit MD5 / SHA-1 / SHA-256 hashes against 72 vendor engines",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Slate950,
                        border = BorderStroke(1.dp, Slate800)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RadioButtonChecked,
                                contentDescription = null,
                                tint = Emerald400,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "72 Security Vendor Engines Connected · VirusTotal v3 DB",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate300
                            )
                        }
                    }
                }
            }

            // Hash Query Console
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Slate950,
                    border = BorderStroke(1.dp, Slate800)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tag,
                                    contentDescription = null,
                                    tint = Cyan400,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "FILE HASH AUDIT",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Slate100
                                )
                            }

                            if (uiState.hashInput.isNotBlank()) {
                                val badgeColor = when (detectedAlgo) {
                                    HashType.MD5 -> Amber300 to Amber950
                                    HashType.SHA1 -> Purple400 to Slate800
                                    HashType.SHA256 -> Cyan300 to Cyan950
                                    HashType.UNKNOWN -> Slate300 to Slate800
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = badgeColor.second,
                                    border = BorderStroke(1.dp, badgeColor.first.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "${detectedAlgo.label} (${uiState.hashInput.trim().length})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeColor.first,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = uiState.hashInput,
                            onValueChange = onHashInputChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("osint_hash_input"),
                            textStyle = MaterialTheme.typography.labelMedium.copy(color = Cyan300),
                            placeholder = {
                                Text(
                                    text = "Paste MD5 (32) or SHA-256 (64) hash...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Slate500
                                )
                            },
                            singleLine = true,
                            trailingIcon = {
                                Row {
                                    if (uiState.hashInput.isNotEmpty()) {
                                        IconButton(onClick = { onHashInputChange("") }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = "Clear hash input",
                                                tint = Slate400
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.getText()?.text?.let {
                                                onHashInputChange(it.trim())
                                            }
                                        },
                                        modifier = Modifier.testTag("osint_paste_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentPaste,
                                            contentDescription = "Paste hash from clipboard",
                                            tint = Cyan400
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Cyan400,
                                unfocusedBorderColor = Slate700,
                                focusedContainerColor = Slate900,
                                unfocusedContainerColor = Slate900
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Button(
                            onClick = { onQueryHash(uiState.hashInput) },
                            enabled = !uiState.isQuerying && uiState.hashInput.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("osint_query_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.isQuerying) "Querying Threat DB..." else stringResource(R.string.action_query_virustotal),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Preset Samples
                        Text(
                            text = "Preset Samples",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PresetSampleChip(
                                label = "SHA256: Adware Dropper (34/72)",
                                accent = Rose300,
                                onClick = {
                                    onQueryHash("3a52e07198e3b26c2e3612502efae8eb3595cfad7e1f4094a9a957d1976a26df")
                                }
                            )
                            PresetSampleChip(
                                label = "MD5: Adware Dropper (34/72)",
                                accent = Rose300,
                                onClick = { onQueryHash("d7a8fbb307d7809469ca9ab5d0fed30e") }
                            )
                            PresetSampleChip(
                                label = "SHA256: Fake Booster (14/72)",
                                accent = Amber300,
                                onClick = {
                                    onQueryHash("8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918")
                                }
                            )
                            PresetSampleChip(
                                label = "SHA256: Clean VLC (0/72)",
                                accent = Emerald300,
                                onClick = {
                                    onQueryHash("6b86b273ff34fce19d6b804eff5a3f5747ada4eaa22f1d49c01e52ddb7875b4b")
                                }
                            )
                        }
                    }
                }
            }

            // Active Query Result Card
            uiState.activeResult?.let { res ->
                item {
                    OsintResultCard(
                        result = res,
                        copiedHash = copiedHash,
                        ruleAddedBanner = uiState.ruleAddedBanner,
                        onCopyHash = {
                            clipboard.setText(AnnotatedString(res.hash))
                            copiedHash = true
                        },
                        onAddRule = { onAddRuleFromThreat(res) }
                    )
                }
            }

            // Detected Storage Binaries
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DETECTED STORAGE BINARIES (${uiState.reports.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate300
                    )
                    Text(
                        text = "Tap to audit",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400
                    )
                }
            }

            items(uiState.reports, key = { it.id }) { report ->
                val isSelected = uiState.hashInput.equals(report.sha256, ignoreCase = true) ||
                    uiState.hashInput.equals(report.md5, ignoreCase = true)
                val ratioColor = when (report.riskLevel) {
                    RiskLevel.MALICIOUS -> Rose400
                    RiskLevel.SUSPICIOUS -> Amber400
                    else -> Emerald400
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            copiedHash = false
                            onSelectReport(report)
                        }
                        .testTag("osint_report_${report.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) Slate800 else Slate950,
                    border = BorderStroke(1.dp, if (isSelected) Cyan400 else Slate800)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = report.fileName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Slate100,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (report.riskLevel == RiskLevel.MALICIOUS) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Rose950,
                                            border = BorderStroke(1.dp, Rose400.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = "THREAT",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Rose300,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Pkg: ${report.packageName} · SDK ${report.minSdk}–${report.targetSdk} · Entropy ${report.entropy}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate400
                                )
                                Text(
                                    text = "SHA: ${report.sha256.take(18)}...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500
                                )
                            }
                            Text(
                                text = report.detectionRatio,
                                style = MaterialTheme.typography.labelMedium,
                                color = ratioColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetSampleChip(
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    FilterChip(
        selected = false,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        },
        colors = FilterChipDefaults.filterChipColors(containerColor = Slate900),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = false,
            borderColor = accent.copy(alpha = 0.45f)
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OsintResultCard(
    result: OsintThreatCheckResponse,
    copiedHash: Boolean,
    ruleAddedBanner: String?,
    onCopyHash: () -> Unit,
    onAddRule: () -> Unit
) {
    val headerBg = if (result.isMalicious) Rose950.copy(alpha = 0.7f) else Emerald950.copy(alpha = 0.7f)
    val accentColor = if (result.isMalicious) Rose300 else Emerald300

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("osint_result_card"),
        shape = RoundedCornerShape(20.dp),
        color = Slate950,
        border = BorderStroke(1.dp, Slate800)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Result Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (result.isMalicious) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = result.threatName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Slate100
                        )
                        Text(
                            text = result.details,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate300
                        )
                    }
                }

                if (result.isMalicious) {
                    Button(
                        onClick = onAddRule,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("osint_add_rule_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add to clean_rules (is_malicious = 1)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (ruleAddedBanner != null) {
                Surface(color = Emerald950, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Emerald400,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = ruleAddedBanner,
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald300
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 3 Metrics Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(
                        modifier = Modifier.weight(1f),
                        label = "VENDORS",
                        value = result.detectionRatio,
                        valueColor = if (result.isMalicious) Rose400 else Emerald400
                    )
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = Slate900,
                        border = BorderStroke(1.dp, Slate800)
                    ) {
                        val scoreColor = when {
                            result.threatScore > 50 -> Rose400
                            result.threatScore > 20 -> Amber400
                            else -> Emerald400
                        }
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("SEVERITY", style = MaterialTheme.typography.labelSmall, color = Slate400)
                            Text(
                                text = "${result.threatScore}/100",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = scoreColor
                            )
                            LinearProgressIndicator(
                                progress = { (result.threatScore / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = scoreColor,
                                trackColor = Slate800
                            )
                        }
                    }
                    MetricBox(
                        modifier = Modifier.weight(1f),
                        label = "REPUTATION",
                        value = result.communityReputation.toString(),
                        valueColor = if (result.communityReputation < 0) Rose400 else Emerald400
                    )
                }

                // Queried Hash Strip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate900,
                    border = BorderStroke(1.dp, Slate800)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = result.hash,
                            style = MaterialTheme.typography.labelSmall,
                            color = Cyan300,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onCopyHash) {
                            Icon(
                                imageVector = if (copiedHash) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.copy_hash),
                                tint = if (copiedHash) Emerald400 else Cyan400,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (copiedHash) stringResource(R.string.copied_hash) else stringResource(R.string.copy_hash),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (copiedHash) Emerald400 else Cyan400
                            )
                        }
                    }
                }

                // Vendor Detections
                if (result.vendors.isNotEmpty()) {
                    Text(
                        text = "ANTIVIRUS VENDOR TELEMETRY",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate300
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        result.vendors.forEach { v ->
                            val (statusColor, statusBg) = when (v.result) {
                                VendorResultStatus.MALICIOUS -> Rose300 to Rose950
                                VendorResultStatus.SUSPICIOUS -> Amber300 to Amber950
                                else -> Emerald300 to Emerald950
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Slate900,
                                border = BorderStroke(1.dp, Slate800)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = v.vendor,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Slate100
                                        )
                                        Text(
                                            text = v.signature,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Slate400,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = statusBg,
                                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = v.result.name.lowercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Signatures / Indicators
                if (result.signatures.isNotEmpty()) {
                    Text(
                        text = "EXTRACTED INDICATORS & PRIVILEGES",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate300
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        result.signatures.forEach { sig ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Slate900,
                                border = BorderStroke(1.dp, Slate800)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = Amber400,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = sig,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate300
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    modifier: Modifier,
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Slate900,
        border = BorderStroke(1.dp, Slate800)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Slate400)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = JetBrainsMonoFontFamily,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
