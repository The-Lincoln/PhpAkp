package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CategorySummary
import com.example.model.JunkFile
import com.example.model.RiskLevel
import com.example.ui.CleanerUiState
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber950
import com.example.ui.theme.Blue600
import com.example.ui.theme.Cyan300
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Cyan500
import com.example.ui.theme.Cyan950
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald950
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Pink400
import com.example.ui.theme.Purple400
import com.example.ui.theme.Rose300
import com.example.ui.theme.Rose400
import com.example.ui.theme.Rose950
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileCleanerScreen(
    uiState: CleanerUiState,
    activeRulesCount: Int,
    onRunScan: () -> Unit,
    onCleanAll: () -> Unit,
    onCleanCategory: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onCloseCategory: () -> Unit,
    onDeleteFile: (JunkFile) -> Unit,
    onToggleDeepScan: () -> Unit,
    onResetDemo: () -> Unit,
    onToggleMute: () -> Unit,
    onNavigateOsint: () -> Unit,
    onNavigateSqlite: () -> Unit
) {
    val scanResult = uiState.scanResult
    val totalMb = scanResult?.let {
        String.format(Locale.US, "%.1f", it.totalBytes / (1024.0 * 1024.0))
    } ?: "0.0"

    val targetFraction = when {
        uiState.isScanning -> (uiState.scanProgress / 100f).coerceIn(0f, 1f)
        scanResult != null && scanResult.totalBytes > 0 -> 0.76f
        else -> 0f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "storageRingFraction"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top App Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Slate950,
            border = BorderStroke(1.dp, Slate800)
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Cyan500.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Cyan500.copy(alpha = 0.35f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = stringResource(R.string.app_name),
                            tint = Cyan400,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(18.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate100
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Cyan950,
                                border = BorderStroke(1.dp, Cyan500.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "PRO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Cyan300,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "Android ${android.os.Build.VERSION.RELEASE} · API ${android.os.Build.VERSION.SDK_INT}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("cleaner_mute_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = if (uiState.isMuted) "Unmute sound feedback" else "Mute sound feedback",
                            tint = Slate400
                        )
                    }
                    IconButton(
                        onClick = onNavigateOsint,
                        modifier = Modifier.testTag("cleaner_osint_shortcut")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Open OSINT Threat Lab",
                            tint = Amber300
                        )
                    }
                    IconButton(
                        onClick = onNavigateSqlite,
                        modifier = Modifier.testTag("cleaner_sqlite_shortcut")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Open SQLite Logs and Rules",
                            tint = Cyan300
                        )
                    }
                    IconButton(
                        onClick = onResetDemo,
                        modifier = Modifier.testTag("cleaner_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.action_reset_storage),
                            tint = Slate300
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
            // Storage Scope Banner
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Slate950,
                    border = BorderStroke(1.dp, Slate800)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (uiState.deepScanEnabled) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (uiState.deepScanEnabled) Emerald400 else Rose400,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (uiState.deepScanEnabled) {
                                    "Storage Scope: Deep Scan Mode"
                                } else {
                                    "Storage Scope: Sandbox Cache Only"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (uiState.deepScanEnabled) Emerald300 else Rose300
                            )
                        }
                        OutlinedButton(
                            onClick = onToggleDeepScan,
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("cleaner_scope_toggle_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, Slate700),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Toggle",
                                style = MaterialTheme.typography.labelSmall,
                                color = Cyan300
                            )
                        }
                    }
                }
            }

            // Status toast banner if present
            uiState.statusMessage?.let { message ->
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Cyan950,
                        border = BorderStroke(1.dp, Cyan500.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Cyan300,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = Cyan300
                            )
                        }
                    }
                }
            }

            // Circular Gauge Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Slate800.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, Slate700),
                    tonalElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Slate800.copy(alpha = 0.85f), Slate900, Slate950)
                                )
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(176.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                drawArc(
                                    color = Slate800,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(Cyan400, Sky500, Blue600, Cyan400)),
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedFraction,
                                    useCenter = false,
                                    style = stroke
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (uiState.isScanning) "ANALYZING" else "JUNK SPACE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate400
                                )
                                Text(
                                    text = if (uiState.isScanning) "${uiState.scanProgress}%" else totalMb,
                                    style = MaterialTheme.typography.displaySmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = Slate100
                                )
                                Text(
                                    text = if (uiState.isScanning) "Traversing" else "MB Detected",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Cyan400
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = uiState.scanStage,
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate400,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRunScan,
                                enabled = !uiState.isScanning && !uiState.isCleaningAll,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("cleaner_rescan_button"),
                                border = BorderStroke(1.dp, Slate700),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = Cyan400,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.isScanning) "Scanning..." else stringResource(R.string.action_rescan),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate100
                                )
                            }
                            Button(
                                onClick = onCleanAll,
                                enabled = !uiState.isScanning &&
                                    !uiState.isCleaningAll &&
                                    (scanResult?.totalBytes ?: 0L) > 0L,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("cleaner_clean_all_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Cyan500,
                                    contentColor = Slate950
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.isCleaningAll) "Cleaning..." else stringResource(R.string.action_clean_all),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DETECTED CLEANUP MODULES",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate400
                    )
                    Text(
                        text = "Rules: $activeRulesCount Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = Cyan400
                    )
                }
            }

            // Category Cards
            val categoryList = scanResult?.categories?.values?.toList().orEmpty()
            items(categoryList, key = { it.name }) { category ->
                CategoryModuleCard(
                    category = category,
                    isCleaning = category.name in uiState.cleaningCategories,
                    onInspect = { onOpenCategory(category.name) },
                    onClean = { onCleanCategory(category.name) }
                )
            }
        }
    }

    val selectedCategory = uiState.selectedCategoryName?.let { scanResult?.categories?.get(it) }
    if (selectedCategory != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseCategory,
            sheetState = sheetState,
            containerColor = Slate900,
            contentColor = Slate100
        ) {
            CategoryFilesSheetContent(
                category = selectedCategory,
                onDeleteFile = onDeleteFile,
                onPurgeCategory = { onCleanCategory(selectedCategory.name) },
                onClose = onCloseCategory
            )
        }
    }
}

@Composable
private fun CategoryModuleCard(
    category: CategorySummary,
    isCleaning: Boolean,
    onInspect: () -> Unit,
    onClean: () -> Unit
) {
    val hasMalicious = category.files.any { it.riskLevel == RiskLevel.MALICIOUS }
    val catMb = String.format(Locale.US, "%.1f", category.sizeBytes / (1024.0 * 1024.0))
    val isDone = category.count == 0

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("category_card_${category.name}"),
        shape = RoundedCornerShape(18.dp),
        color = Slate950,
        border = BorderStroke(
            width = 1.dp,
            color = if (hasMalicious) Rose400.copy(alpha = 0.5f) else Slate800
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate900,
                    border = BorderStroke(1.dp, Slate800)
                ) {
                    val (icon, tint) = categoryIconAndTint(category.iconKey)
                    Icon(
                        imageVector = icon,
                        contentDescription = category.name,
                        tint = tint,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(18.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = Slate100,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hasMalicious) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Rose950,
                                border = BorderStroke(1.dp, Rose400.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "OSINT Alert",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Rose300,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (isDone) "0 files (Cleaned)" else "${category.count} files · $catMb MB",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onInspect) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Inspect ${category.name}",
                        tint = Slate400
                    )
                }

                if (isDone) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Emerald950,
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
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
                        onClick = onClean,
                        enabled = !isCleaning,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("clean_category_${category.name}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (hasMalicious) Rose400.copy(alpha = 0.6f) else Cyan500.copy(alpha = 0.55f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (hasMalicious) Rose950 else Cyan950,
                            contentColor = if (hasMalicious) Rose300 else Cyan300
                        )
                    ) {
                        Text(
                            text = if (isCleaning) "Cleaning..." else "Clean",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilesSheetContent(
    category: CategorySummary,
    onDeleteFile: (JunkFile) -> Unit,
    onPurgeCategory: () -> Unit,
    onClose: () -> Unit
) {
    val totalMb = String.format(Locale.US, "%.1f", category.sizeBytes / (1024.0 * 1024.0))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleMedium,
                color = Slate100
            )
            Text(
                text = "${category.files.size} items · $totalMb MB total — ${category.description}",
                style = MaterialTheme.typography.bodySmall,
                color = Slate400
            )
        }

        HorizontalDivider(color = Slate800)

        if (category.files.isEmpty()) {
            Text(
                text = "All files in this category have been removed.",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate500,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(category.files, key = { it.id }) { file ->
                    val mb = String.format(Locale.US, "%.1f", file.sizeBytes / (1024.0 * 1024.0))
                    val cardColor = when (file.riskLevel) {
                        RiskLevel.MALICIOUS -> Rose950.copy(alpha = 0.4f)
                        RiskLevel.SUSPICIOUS -> Amber950.copy(alpha = 0.3f)
                        else -> Slate950
                    }
                    val borderColor = when (file.riskLevel) {
                        RiskLevel.MALICIOUS -> Rose400.copy(alpha = 0.5f)
                        RiskLevel.SUSPICIOUS -> Amber400.copy(alpha = 0.45f)
                        else -> Slate800
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cardColor,
                        border = BorderStroke(1.dp, borderColor)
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
                                verticalAlignment = Alignment.Top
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
                                            text = file.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Slate100,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (file.riskLevel == RiskLevel.MALICIOUS) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Rose950,
                                                border = BorderStroke(1.dp, Rose400.copy(alpha = 0.5f))
                                            ) {
                                                Text(
                                                    text = "Threat Flagged",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Rose300,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = file.path,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate400,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$mb MB · SHA: ${file.hashSha256.take(12)}...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate500
                                    )
                                }

                                IconButton(
                                    onClick = { onDeleteFile(file) },
                                    modifier = Modifier.testTag("delete_file_${file.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete ${file.name}",
                                        tint = Rose400
                                    )
                                }
                            }

                            file.threatDetails?.let { details ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Amber950.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, Amber400.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = details,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Amber300,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                border = BorderStroke(1.dp, Slate700),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Close", color = Slate300)
            }
            Button(
                onClick = onPurgeCategory,
                enabled = category.files.isNotEmpty(),
                modifier = Modifier
                    .weight(1.4f)
                    .heightIn(min = 48.dp)
                    .testTag("purge_category_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Cyan500, contentColor = Slate950),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Purge (${category.files.size} files)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun categoryIconAndTint(key: String): Pair<ImageVector, Color> = when (key) {
    "layers" -> Icons.Rounded.Layers to Cyan400
    "cpu" -> Icons.Rounded.Memory to Purple400
    "package" -> Icons.Rounded.Inventory2 to Amber400
    "image" -> Icons.Rounded.Image to Emerald400
    "download" -> Icons.Rounded.CloudDownload to Pink400
    else -> Icons.Rounded.Folder to Cyan300
}
