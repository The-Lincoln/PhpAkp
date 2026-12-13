package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CleanRuleEntity
import com.example.data.local.CleanupLogEntity
import com.example.ui.SqlUiState
import com.example.ui.theme.Cyan300
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Cyan500
import com.example.ui.theme.Cyan950
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Rose300
import com.example.ui.theme.Rose400
import com.example.ui.theme.Rose950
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
fun SqliteManagerScreen(
    rules: List<CleanRuleEntity>,
    logs: List<CleanupLogEntity>,
    sqlState: SqlUiState,
    onAddRule: (name: String, pattern: String, isMalicious: Boolean, desc: String) -> Unit,
    onToggleRuleActive: (Int) -> Unit,
    onToggleRuleMalicious: (Int) -> Unit,
    onDeleteRule: (Int) -> Unit,
    onSqlQueryChange: (String) -> Unit,
    onExecuteSql: (String?) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var newRuleName by remember { mutableStateOf("") }
    var newRulePattern by remember { mutableStateOf("") }
    var newRuleIsMalicious by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Slate950,
            border = BorderStroke(1.dp, Slate800)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Cyan500.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Cyan500.copy(alpha = 0.35f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = Cyan400,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(18.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "SQLite Database Inspector",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate100
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Cyan950,
                                border = BorderStroke(1.dp, Cyan500.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "storage_cleaner.db",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Cyan300,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "Room SQLite tables: clean_rules & cleanup_logs",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Slate950,
                    contentColor = Cyan400
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("clean_rules (${rules.size})", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("sqlite_tab_rules")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("cleanup_logs (${logs.size})", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("sqlite_tab_logs")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("SQL Console", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("sqlite_tab_console")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> RulesTabContent(
                rules = rules,
                newRuleName = newRuleName,
                newRulePattern = newRulePattern,
                newRuleIsMalicious = newRuleIsMalicious,
                onRuleNameChange = { newRuleName = it },
                onRulePatternChange = { newRulePattern = it },
                onMaliciousFlagChange = { newRuleIsMalicious = it },
                onInsertRule = {
                    if (newRuleName.isNotBlank() && newRulePattern.isNotBlank()) {
                        onAddRule(newRuleName, newRulePattern, newRuleIsMalicious, "")
                        newRuleName = ""
                        newRulePattern = ""
                        newRuleIsMalicious = false
                    }
                },
                onToggleActive = onToggleRuleActive,
                onToggleMalicious = onToggleRuleMalicious,
                onDeleteRule = onDeleteRule
            )

            1 -> LogsTabContent(logs = logs)

            2 -> SqlConsoleTabContent(
                sqlState = sqlState,
                onQueryChange = onSqlQueryChange,
                onExecute = onExecuteSql
            )
        }
    }
}

@Composable
private fun RulesTabContent(
    rules: List<CleanRuleEntity>,
    newRuleName: String,
    newRulePattern: String,
    newRuleIsMalicious: Boolean,
    onRuleNameChange: (String) -> Unit,
    onRulePatternChange: (String) -> Unit,
    onMaliciousFlagChange: (Boolean) -> Unit,
    onInsertRule: () -> Unit,
    onToggleActive: (Int) -> Unit,
    onToggleMalicious: (Int) -> Unit,
    onDeleteRule: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Add Rule Form Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Slate950,
                border = BorderStroke(1.dp, Slate800)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ADD RULE WITH IS_MALICIOUS FLAG",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate300
                    )

                    OutlinedTextField(
                        value = newRuleName,
                        onValueChange = onRuleNameChange,
                        label = { Text("Rule Name") },
                        placeholder = { Text("e.g. Sideloaded APKs") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sqlite_rule_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Cyan400,
                            unfocusedBorderColor = Slate700,
                            focusedContainerColor = Slate900,
                            unfocusedContainerColor = Slate900
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = newRulePattern,
                        onValueChange = onRulePatternChange,
                        label = { Text("Target Glob Pattern") },
                        placeholder = { Text("e.g. *.dex.enc or downloads/*.apk") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sqlite_rule_pattern_input"),
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = Cyan300),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Cyan400,
                            unfocusedBorderColor = Slate700,
                            focusedContainerColor = Slate900,
                            unfocusedContainerColor = Slate900
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = newRuleIsMalicious,
                            onCheckedChange = onMaliciousFlagChange,
                            colors = CheckboxDefaults.colors(checkedColor = Rose400),
                            modifier = Modifier.testTag("sqlite_rule_malicious_checkbox")
                        )
                        Text(
                            text = "Flag as is_malicious (Trigger OSINT check)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Rose300
                        )
                    }

                    Button(
                        onClick = onInsertRule,
                        enabled = newRuleName.isNotBlank() && newRulePattern.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sqlite_insert_rule_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Cyan500,
                            contentColor = Slate950
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Insert Rule into SQLite",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Rules List
        items(rules, key = { it.id }) { rule ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Slate950,
                border = BorderStroke(1.dp, Slate800),
                modifier = Modifier.testTag("sqlite_rule_row_${rule.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            Text(
                                text = "#${rule.id} · ${rule.ruleName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate100
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Slate900,
                                border = BorderStroke(1.dp, Slate800)
                            ) {
                                Text(
                                    text = rule.targetPattern,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Cyan300,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (rule.description.isNotBlank()) {
                                Text(
                                    text = rule.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                            }
                        }

                        IconButton(onClick = { onDeleteRule(rule.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete rule ${rule.ruleName}",
                                tint = Rose400
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = rule.isActive == 1,
                            onClick = { onToggleActive(rule.id) },
                            label = {
                                Text(
                                    text = if (rule.isActive == 1) "Active (1)" else "Disabled (0)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Emerald950,
                                selectedLabelColor = Emerald300,
                                containerColor = Slate900,
                                labelColor = Slate400
                            )
                        )
                        FilterChip(
                            selected = rule.isMalicious == 1,
                            onClick = { onToggleMalicious(rule.id) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (rule.isMalicious == 1) Icons.Rounded.Shield else Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (rule.isMalicious == 1) "Malicious (1)" else "Standard (0)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Rose950,
                                selectedLabelColor = Rose300,
                                selectedLeadingIconColor = Rose400,
                                containerColor = Slate900,
                                labelColor = Slate400
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LogsTabContent(logs: List<CleanupLogEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (logs.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Slate950,
                    border = BorderStroke(1.dp, Slate800)
                ) {
                    Text(
                        text = "No cleanup logs recorded in SQLite yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                val mb = String.format(Locale.US, "%.1f", log.bytesFreed / (1024.0 * 1024.0))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Slate950,
                    border = BorderStroke(1.dp, Slate800)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "#${log.id} · ${log.category}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate100
                            )
                            Text(
                                text = "${log.filesRemoved} files removed · ${log.cleanedAt}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate400
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Cyan950,
                            border = BorderStroke(1.dp, Cyan500.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "$mb MB",
                                style = MaterialTheme.typography.labelMedium,
                                color = Cyan300,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SqlConsoleTabContent(
    sqlState: SqlUiState,
    onQueryChange: (String) -> Unit,
    onExecute: (String?) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Slate950,
                border = BorderStroke(1.dp, Slate800)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "SQLITE 3 TERMINAL (LIVE STORAGE_CLEANER.DB)",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate300
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = { onExecute("SELECT * FROM clean_rules WHERE is_malicious = 1;") },
                            label = { Text("WHERE is_malicious = 1", style = MaterialTheme.typography.labelSmall, color = Rose300) },
                            colors = FilterChipDefaults.filterChipColors(containerColor = Slate900)
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onExecute("SELECT SUM(bytes_freed) AS total_bytes_freed, SUM(files_removed) AS total_files, COUNT(*) AS sessions FROM cleanup_logs;") },
                            label = { Text("SUM(bytes_freed)", style = MaterialTheme.typography.labelSmall, color = Cyan300) },
                            colors = FilterChipDefaults.filterChipColors(containerColor = Slate900)
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onExecute("SELECT * FROM cleanup_logs ORDER BY cleaned_at DESC LIMIT 10;") },
                            label = { Text("Recent Logs", style = MaterialTheme.typography.labelSmall, color = Emerald300) },
                            colors = FilterChipDefaults.filterChipColors(containerColor = Slate900)
                        )
                    }

                    OutlinedTextField(
                        value = sqlState.sqlQuery,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sql_console_input"),
                        minLines = 3,
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = Cyan300),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Cyan400,
                            unfocusedBorderColor = Slate700,
                            focusedContainerColor = Slate900,
                            unfocusedContainerColor = Slate900
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = { onExecute(null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sql_execute_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Cyan500,
                            contentColor = Slate950
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_execute_sql),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        sqlState.queryResult?.let { result ->
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Slate950,
                    border = BorderStroke(1.dp, Slate800)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Execution Result",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate100
                            )
                            Text(
                                text = "${result.rowCount} rows",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate400
                            )
                        }

                        result.message?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (result.success) Emerald950 else Rose950,
                                border = BorderStroke(
                                    1.dp,
                                    if (result.success) Emerald300.copy(alpha = 0.4f) else Rose300.copy(alpha = 0.4f)
                                )
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (result.success) Emerald300 else Rose300,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                )
                            }
                        }

                        if (result.columns.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(Slate900)
                                        .padding(vertical = 8.dp)
                                ) {
                                    result.columns.forEach { col ->
                                        Text(
                                            text = col.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Slate400,
                                            modifier = Modifier
                                                .width(140.dp)
                                                .padding(horizontal = 8.dp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                HorizontalDivider(color = Slate800)
                                result.rows.forEach { row ->
                                    Row(modifier = Modifier.padding(vertical = 8.dp)) {
                                        result.columns.forEach { col ->
                                            Text(
                                                text = row[col] ?: "NULL",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Slate100,
                                                modifier = Modifier
                                                    .width(140.dp)
                                                    .padding(horizontal = 8.dp),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Slate800.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
