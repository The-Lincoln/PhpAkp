package com.example

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.CleanerViewModel
import com.example.ui.components.MaliciousWarningDialog
import com.example.ui.screens.BootstrapWebViewScreen
import com.example.ui.screens.MobileCleanerScreen
import com.example.ui.screens.OsintLabScreen
import com.example.ui.screens.SourceDocsScreen
import com.example.ui.screens.SqliteManagerScreen
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Cyan950
import com.example.ui.theme.DroidCleanTheme
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

private enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
) {
    CLEANER("cleaner", R.string.nav_cleaner, Icons.Rounded.PhoneAndroid),
    WEBVIEW("webview", R.string.nav_webview, Icons.Rounded.Language),
    OSINT("osint", R.string.nav_osint, Icons.Rounded.Shield),
    SQLITE("sqlite", R.string.nav_sqlite, Icons.Rounded.Storage),
    SOURCE("source", R.string.nav_source, Icons.Rounded.Code)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DroidCleanTheme {
                DroidCleanApp()
            }
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun DroidCleanApp(viewModel: CleanerViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val cleanerState by viewModel.cleanerState.collectAsStateWithLifecycle()
    val webViewState by viewModel.webViewState.collectAsStateWithLifecycle()
    val osintState by viewModel.osintState.collectAsStateWithLifecycle()
    val sqlState by viewModel.sqlState.collectAsStateWithLifecycle()
    val rules by viewModel.rules.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val pendingThreat by viewModel.pendingThreat.collectAsStateWithLifecycle()

    val navigateTo: (AppDestination) -> Unit = { dest ->
        viewModel.playPop()
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Slate900,
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = Slate950,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Cyan400,
                                    selectedTextColor = Cyan400,
                                    indicatorColor = Cyan950,
                                    unselectedIconColor = Slate400,
                                    unselectedTextColor = Slate400
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = Slate950) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Cyan400,
                                    selectedTextColor = Cyan400,
                                    indicatorColor = Cyan950,
                                    unselectedIconColor = Slate400,
                                    unselectedTextColor = Slate400
                                ),
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppDestination.CLEANER.route,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(AppDestination.CLEANER.route) {
                        MobileCleanerScreen(
                            uiState = cleanerState,
                            activeRulesCount = rules.count { it.isActive == 1 },
                            onRunScan = { viewModel.runScan(silent = false) },
                            onCleanAll = { viewModel.cleanAll() },
                            onCleanCategory = { viewModel.cleanCategory(it) },
                            onOpenCategory = { viewModel.openCategorySheet(it) },
                            onCloseCategory = { viewModel.closeCategorySheet() },
                            onDeleteFile = { viewModel.deleteSingleFile(it) },
                            onToggleDeepScan = { viewModel.toggleDeepScanMode() },
                            onResetDemo = { viewModel.resetDemoData() },
                            onToggleMute = { viewModel.toggleMute() },
                            onNavigateOsint = { navigateTo(AppDestination.OSINT) },
                            onNavigateSqlite = { navigateTo(AppDestination.SQLITE) }
                        )
                    }

                    composable(AppDestination.WEBVIEW.route) {
                        BootstrapWebViewScreen(
                            uiState = webViewState,
                            logs = logs,
                            onToggleNetworkInspector = { viewModel.toggleNetworkInspector() },
                            onOpenHistory = { viewModel.openWebViewHistory() },
                            onCloseHistory = { viewModel.closeWebViewHistory() },
                            onRunScan = { viewModel.runWebViewScan() },
                            onCleanCategory = { viewModel.cleanWebViewCategory(it) }
                        )
                    }

                    composable(AppDestination.OSINT.route) {
                        OsintLabScreen(
                            uiState = osintState,
                            onHashInputChange = { viewModel.updateHashInput(it) },
                            onQueryHash = { viewModel.queryOsintHash(it) },
                            onSelectReport = { viewModel.selectOsintReport(it) },
                            onAddRuleFromThreat = { viewModel.addRuleFromThreat(it) }
                        )
                    }

                    composable(AppDestination.SQLITE.route) {
                        SqliteManagerScreen(
                            rules = rules,
                            logs = logs,
                            sqlState = sqlState,
                            onAddRule = { name, pattern, isMalicious, desc ->
                                viewModel.addCleanRule(name, pattern, isMalicious, desc)
                            },
                            onToggleRuleActive = { viewModel.toggleRuleActive(it) },
                            onToggleRuleMalicious = { viewModel.toggleRuleMalicious(it) },
                            onDeleteRule = { viewModel.deleteRule(it) },
                            onSqlQueryChange = { viewModel.updateSqlQuery(it) },
                            onExecuteSql = { viewModel.executeSqlQuery(it) }
                        )
                    }

                    composable(AppDestination.SOURCE.route) {
                        SourceDocsScreen()
                    }
                }
            }
        }
    }

    pendingThreat?.let { pending ->
        MaliciousWarningDialog(
            threat = pending.threat,
            onConfirmDelete = { viewModel.confirmPendingThreatDeletion() },
            onCancel = { viewModel.cancelPendingThreatDeletion() }
        )
    }
}
