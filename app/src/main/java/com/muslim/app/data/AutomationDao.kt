package com.muslim.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AutomationDao {
    @Query("SELECT * FROM automation_rules ORDER BY enabled DESC, createdAt DESC")
    fun observeRules(): Flow<List<AutomationRuleEntity>>

    @Query("SELECT * FROM automation_rules WHERE id = :id LIMIT 1")
    suspend fun getRule(id: Long): AutomationRuleEntity?

    @Query("SELECT * FROM automation_rules WHERE triggerType = :trigger AND enabled = 1")
    suspend fun enabledRulesForTrigger(trigger: String): List<AutomationRuleEntity>

    @Insert
    suspend fun insertRule(rule: AutomationRuleEntity): Long

    @Update
    suspend fun updateRule(rule: AutomationRuleEntity)

    @Query("UPDATE automation_rules SET enabled = :enabled WHERE id = :id")
    suspend fun setRuleEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE automation_rules SET lastRunAt = :at WHERE id = :id")
    suspend fun setLastRun(id: Long, at: Long)

    @Query("DELETE FROM automation_rules WHERE id = :id")
    suspend fun deleteRule(id: Long)

    @Query("SELECT * FROM automation_logs ORDER BY executedAt DESC LIMIT 100")
    fun observeLogs(): Flow<List<AutomationLogEntity>>

    @Insert
    suspend fun insertLog(log: AutomationLogEntity): Long

    @Query("SELECT * FROM operator_logs ORDER BY executedAt DESC LIMIT 50")
    fun observeOperatorLogs(): Flow<List<OperatorLogEntity>>

    @Insert
    suspend fun insertOperatorLog(log: OperatorLogEntity): Long

    @Query("SELECT * FROM assistant_messages ORDER BY createdAt ASC, id ASC LIMIT 200")
    fun observeAssistantMessages(): Flow<List<AssistantMessageEntity>>

    @Insert
    suspend fun insertAssistantMessage(message: AssistantMessageEntity): Long

    @Query("DELETE FROM assistant_messages")
    suspend fun clearAssistantMessages()
}
