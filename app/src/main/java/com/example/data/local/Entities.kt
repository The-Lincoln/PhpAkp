package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cleanup_logs")
data class CleanupLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "files_removed")
    val filesRemoved: Int = 0,
    @ColumnInfo(name = "bytes_freed")
    val bytesFreed: Long = 0L,
    @ColumnInfo(name = "cleaned_at")
    val cleanedAt: String
)

@Entity(tableName = "clean_rules")
data class CleanRuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "rule_name")
    val ruleName: String,
    @ColumnInfo(name = "target_pattern")
    val targetPattern: String,
    @ColumnInfo(name = "is_active")
    val isActive: Int = 1,
    @ColumnInfo(name = "is_malicious")
    val isMalicious: Int = 0,
    @ColumnInfo(name = "description")
    val description: String = ""
)
