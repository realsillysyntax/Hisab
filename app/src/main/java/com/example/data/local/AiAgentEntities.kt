package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local-only SQLite table storing AES-256-GCM encrypted API keys and model settings
 * per AI provider (GEMINI, OPENAI, OPENROUTER). Never synced to Firestore.
 */
@Entity(tableName = "ai_provider_configs")
data class AiProviderConfigEntity(
    @PrimaryKey val providerId: String,
    val encryptedApiKey: String,
    val keyPreview: String,
    val chatModel: String,
    val realtimeModel: String,
    val voiceName: String,
    val baseUrlOverride: String,
    val isActive: Boolean,
    val updatedAtMillis: Long,
)

/**
 * Local-only SQLite singleton row storing AI agent safety policy & voice preferences.
 */
@Entity(tableName = "ai_agent_settings")
data class AiAgentSettingsEntity(
    @PrimaryKey val id: String = "default",
    val safetyPolicy: String = "TIERED_SAFETY",
    val voiceAutoSpeak: Boolean = true,
    val updatedAtMillis: Long = 0L,
)

@Entity(
    tableName = "ai_chat_threads",
    indices = [
        Index(value = ["updatedAtMillis"]),
    ],
)
data class AiChatThreadEntity(
    @PrimaryKey val id: String,
    val title: String,
    val providerId: String,
    val modelName: String,
    val mode: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
)

/**
 * Local-only SQLite table storing chat turns with AES-256-GCM encrypted message body
 * and tool-call metadata. Never synced to Firestore.
 */
@Entity(
    tableName = "ai_chat_messages",
    indices = [
        Index(value = ["threadId"]),
        Index(value = ["createdAtMillis"]),
    ],
)
data class AiChatMessageEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val role: String,
    val encryptedContent: String,
    val modality: String,
    val encryptedToolBadgesJson: String,
    val toolCallId: String,
    val toolName: String,
    val providerId: String,
    val modelName: String,
    val createdAtMillis: Long,
)

/**
 * Local-only SQLite audit log of every LangChain-style agent tool call, encrypted at rest.
 */
@Entity(
    tableName = "ai_tool_audit_logs",
    indices = [
        Index(value = ["threadId"]),
        Index(value = ["createdAtMillis"]),
    ],
)
data class AiToolAuditLogEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val providerId: String,
    val toolName: String,
    val permissionTier: String,
    val encryptedArgsJson: String,
    val encryptedResultJson: String,
    val status: String,
    val encryptedUndoPayloadJson: String,
    val createdAtMillis: Long,
)
