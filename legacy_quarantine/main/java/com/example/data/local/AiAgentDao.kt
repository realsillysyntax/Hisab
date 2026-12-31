package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AiAgentDao {
    // Provider Configs (encrypted API keys)
    @Query("SELECT * FROM ai_provider_configs ORDER BY providerId ASC")
    fun observeProviderConfigs(): Flow<List<AiProviderConfigEntity>>

    @Query("SELECT * FROM ai_provider_configs")
    suspend fun getAllProviderConfigsOnce(): List<AiProviderConfigEntity>

    @Query("SELECT * FROM ai_provider_configs WHERE providerId = :providerId LIMIT 1")
    suspend fun getProviderConfigOnce(providerId: String): AiProviderConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProviderConfig(config: AiProviderConfigEntity)

    @Query("UPDATE ai_provider_configs SET isActive = CASE WHEN providerId = :providerId THEN 1 ELSE 0 END")
    suspend fun markOnlyProviderActive(providerId: String)

    @Query("DELETE FROM ai_provider_configs WHERE providerId = :providerId")
    suspend fun deleteProviderConfig(providerId: String)

    @Query("DELETE FROM ai_provider_configs")
    suspend fun clearAllProviderConfigs()

    @Transaction
    suspend fun saveConfigAndOptionallyActivate(config: AiProviderConfigEntity, makeActive: Boolean) {
        upsertProviderConfig(config)
        if (makeActive) {
            markOnlyProviderActive(config.providerId)
        }
    }

    // Settings
    @Query("SELECT * FROM ai_agent_settings WHERE id = 'default' LIMIT 1")
    fun observeSettings(): Flow<AiAgentSettingsEntity?>

    @Query("SELECT * FROM ai_agent_settings WHERE id = 'default' LIMIT 1")
    suspend fun getSettingsOnce(): AiAgentSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AiAgentSettingsEntity)

    // Chat Threads
    @Query("SELECT * FROM ai_chat_threads ORDER BY updatedAtMillis DESC")
    fun observeThreads(): Flow<List<AiChatThreadEntity>>

    @Query("SELECT * FROM ai_chat_threads WHERE id = :threadId LIMIT 1")
    suspend fun getThreadOnce(threadId: String): AiChatThreadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThread(thread: AiChatThreadEntity)

    @Query("UPDATE ai_chat_threads SET title = :title, updatedAtMillis = :updatedAtMillis WHERE id = :threadId")
    suspend fun updateThreadTitle(threadId: String, title: String, updatedAtMillis: Long)

    @Query("UPDATE ai_chat_threads SET updatedAtMillis = :updatedAtMillis, providerId = :providerId, modelName = :modelName, mode = :mode WHERE id = :threadId")
    suspend fun touchThread(threadId: String, updatedAtMillis: Long, providerId: String, modelName: String, mode: String)

    @Query("DELETE FROM ai_chat_threads WHERE id = :threadId")
    suspend fun deleteThreadById(threadId: String)

    @Query("DELETE FROM ai_chat_threads")
    suspend fun clearAllThreads()

    // Chat Messages
    @Query("SELECT * FROM ai_chat_messages WHERE threadId = :threadId ORDER BY createdAtMillis ASC")
    fun observeMessages(threadId: String): Flow<List<AiChatMessageEntity>>

    @Query("SELECT * FROM ai_chat_messages WHERE threadId = :threadId ORDER BY createdAtMillis ASC")
    suspend fun getMessagesOnce(threadId: String): List<AiChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: AiChatMessageEntity)

    @Query("DELETE FROM ai_chat_messages WHERE threadId = :threadId")
    suspend fun deleteMessagesForThread(threadId: String)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearAllMessages()

    @Transaction
    suspend fun deleteThreadCascade(threadId: String) {
        deleteMessagesForThread(threadId)
        deleteThreadById(threadId)
    }

    // Tool Audit Logs
    @Query("SELECT * FROM ai_tool_audit_logs ORDER BY createdAtMillis DESC LIMIT :limit")
    fun observeRecentAuditLogs(limit: Int = 100): Flow<List<AiToolAuditLogEntity>>

    @Query("SELECT * FROM ai_tool_audit_logs WHERE id = :auditId LIMIT 1")
    suspend fun getAuditLogOnce(auditId: String): AiToolAuditLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAuditLog(log: AiToolAuditLogEntity)

    @Query("UPDATE ai_tool_audit_logs SET status = :status, encryptedResultJson = :encryptedResultJson, encryptedUndoPayloadJson = :encryptedUndoPayloadJson WHERE id = :auditId")
    suspend fun updateAuditLogOutcome(
        auditId: String,
        status: String,
        encryptedResultJson: String,
        encryptedUndoPayloadJson: String,
    )

    @Query("UPDATE ai_tool_audit_logs SET status = :status WHERE id = :auditId")
    suspend fun updateAuditLogStatus(auditId: String, status: String)

    @Query("DELETE FROM ai_tool_audit_logs")
    suspend fun clearAllAuditLogs()

    @Transaction
    suspend fun clearChatsAndAuditLogs() {
        clearAllMessages()
        clearAllThreads()
        clearAllAuditLogs()
    }
}
