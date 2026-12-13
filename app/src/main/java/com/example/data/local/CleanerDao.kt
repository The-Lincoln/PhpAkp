package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CleanerDao {

    @Query("SELECT * FROM clean_rules ORDER BY id ASC")
    fun observeRules(): Flow<List<CleanRuleEntity>>

    @Query("SELECT * FROM clean_rules ORDER BY id ASC")
    suspend fun getRulesOnce(): List<CleanRuleEntity>

    @Query("SELECT COUNT(*) FROM clean_rules")
    suspend fun getRuleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: CleanRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<CleanRuleEntity>)

    @Query("UPDATE clean_rules SET is_active = CASE WHEN is_active = 1 THEN 0 ELSE 1 END WHERE id = :id")
    suspend fun toggleRuleActive(id: Int)

    @Query("UPDATE clean_rules SET is_malicious = CASE WHEN is_malicious = 1 THEN 0 ELSE 1 END WHERE id = :id")
    suspend fun toggleRuleMalicious(id: Int)

    @Query("DELETE FROM clean_rules WHERE id = :id")
    suspend fun deleteRuleById(id: Int)

    @Query("SELECT * FROM cleanup_logs ORDER BY cleaned_at DESC, id DESC")
    fun observeLogs(): Flow<List<CleanupLogEntity>>

    @Query("SELECT * FROM cleanup_logs ORDER BY cleaned_at DESC, id DESC")
    suspend fun getLogsOnce(): List<CleanupLogEntity>

    @Query("SELECT COUNT(*) FROM cleanup_logs")
    suspend fun getLogCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: CleanupLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<CleanupLogEntity>)

    @Query("DELETE FROM cleanup_logs")
    suspend fun clearAllLogs()
}
