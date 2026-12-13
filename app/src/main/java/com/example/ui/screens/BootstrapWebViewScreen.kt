package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.CleanupLogEntity
import com.example.ui.WebViewUiState
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber950
import com.example.ui.theme.Blue600
import com.example.ui.theme.Cyan300
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Cyan950
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Indigo600
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Sky500
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import java.util.Locale

@Composable
fun BootstrapWebViewScreen(
    uiState: WebViewUiState,
    logs: List<CleanupLogEntity>,
    onToggleNetworkInspector: () -> Unit,
    onOpenHistory: () -> Unit,
    onCloseHistory: () -> Unit,
    onRunScan: () -> Unit,
    onCleanCategory: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // WebView Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Slate900,
            border = BorderStroke(1.dp, Slate700.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = Cyan400,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Storage Cleaner",
                        style = MaterialTheme.typography.titleMedium,
                        color = Cyan400
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Cyan950,
                        border = BorderStroke(1.dp, Cyan400.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "PHP+SQLite",
                            style = MaterialTheme.typography.labelSmall,
                            color = Cyan300,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onToggleNetworkInspector,
                        modifier = Modifier.testTag("webview_network_inspector_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = "Inspect REST API Calls",
                            tint = Emerald400
                        )
                    }
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("webview_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Cleanup History",
                            tint = Cyan300
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // REST API Traffic Inspector
            item {
                AnimatedVisibility(visible = uiState.showNetworkInspector) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Slate950,
                        border = BorderStroke(1.dp, Slate700)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "REST API Traffic: api.php",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Emerald400
                                )
                                IconButton(
                                    onClick = onToggleNetworkInspector,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close inspector",
                                        tint = Slate400,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = Slate800)
                            val trace = uiState.lastApiCall
                            if (trace == null) {
                                Text(
                                    text = "No API calls recorded yet. Tap ANALYZE STORAGE.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Blue600.copy(alpha = 0.35f)
                                    ) {
                                        Text(
                                            text = trace.method,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Cyan300,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = trace.endpoint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate300
                                    )
                                }
                                trace.payload?.let { payload ->
                                    Text(
                                        text = "Payload: $payload",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate400,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Response: ${trace.response}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald300,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Slate800,
                    border = BorderStroke(1.dp, Slate700)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Slate800, Slate900)
                                )
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "JUNK FILES DETECTED",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400
                        )
                        Spacer(modifier = Modifier.heightIn(min = 6.dp))
                        Text(
                            text = uiState.displaySizeText,
                            style = MaterialTheme.typography.displaySmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = Slate100
                        )
                        Spacer(modifier = Modifier.heightIn(min = 6.dp))
                        Text(
                            text = uiState.scanStatusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.heightIn(min = 16.dp))
                        Button(
                            onClick = onRunScan,
                            enabled = !uiState.isScanning,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("webview_analyze_button"),
                            shape = RoundedCornerShape(25.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Blue600),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.horizontalGradient(listOf(Sky500, Blue600, Indigo600)))
                                    .padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = Slate100,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (uiState.isScanning) {
                                        "ANALYZING STORAGE..."
                                    } else {
                                        stringResource(R.string.action_analyze_storage)
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate100
                                )
                            }
                        }
                    }
                }
            }

            // Cleanup Modules Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CLEANUP MODULES",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate400
                    )
                    uiState.scanData?.let { data ->
                        Text(
                            text = "${data.categories.size} modules ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = Cyan400
                        )
                    }
                }
            }

            val scanData = uiState.scanData
            if (scanData == null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Slate950.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, Slate800)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                tint = Slate500,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Tap \"ANALYZE STORAGE\" to run local diagnostic.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate300
                            )
                            Text(
                                text = "Queries app cache, temp directories & media thumbnails",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate500
                            )
                        }
                    }
                }
            } else {
                items(scanData.categories.values.toList(), key = { it.name }) { info ->
                    val catMb = String.format(Locale.US, "%.1f", info.sizeBytes / (1024.0 * 1024.0))
                    val isCleaned = info.name in uiState.cleanedCategories || info.count == 0
                    val isCleaning = info.name in uiState.cleaningCategories

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Slate800.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, Slate700)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = info.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Slate100
                                    )
                                    if (info.name == "Orphaned APKs") {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Amber950,
                                            border = BorderStroke(1.dp, Amber300.copy(alpha = 0.4f))
                                        ) {
                                            Text(
                                                text = "OSINT Threat",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Amber300,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (isCleaned) "0 files (0.0 MB)" else "${info.count} files ($catMb MB)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                            }

                            if (isCleaned) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Emerald950,
                                    border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Emerald300,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Done",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Emerald300
                                        )
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onCleanCategory(info.name) },
                                    enabled = !isCleaning,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("webview_clean_${info.name}"),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, Cyan400)
                                ) {
                                    Text(
                                        text = if (isCleaning) "Cleaning..." else "Clean",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Cyan300
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showHistoryModal) {
        Dialog(
            onDismissRequest = onCloseHistory,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("webview_history_modal"),
                shape = RoundedCornerShape(20.dp),
                color = Slate900,
                border = BorderStroke(1.dp, Slate700)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Slate950)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = Cyan400
                            )
                            Text(
                                text = "Cleanup History (SQLite)",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate100
                            )
                        }
                        IconButton(onClick = onCloseHistory) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close history modal",
                                tint = Slate400
                            )
                        }
                    }

                    if (logs.isEmpty()) {
                        Text(
                            text = "No cleanup logs in SQLite database.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                            modifier = Modifier.padding(24.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(logs, key = { it.id }) { item ->
                                val mb = String.format(Locale.US, "%.1f", item.bytesFreed / (1024.0 * 1024.0))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.category,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Slate100
                                        )
                                        Text(
                                            text = item.cleanedAt,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Slate400
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Blue600.copy(alpha = 0.25f),
                                        border = BorderStroke(1.dp, Blue600.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "$mb MB Freed",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Cyan300,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = Slate800, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Slate950)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Table: cleanup_logs",
                            style = MaterialTheme.typography.labelSmall,
                            color = Cyan300
                        )
                        OutlinedButton(onClick = onCloseHistory) {
                            Text("Close", color = Slate300)
                        }
                    }
                }
            }
        }
    }
}
