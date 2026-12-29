package com.example.ai.data

import com.example.ai.AiChatMessage
import com.example.ai.AiChatMode
import com.example.ai.AiChatThread
import com.example.ai.AiProviderConfig
import com.example.ai.AiProviderId
import com.example.ai.AiToolAuditRecord
import com.example.ai.AiToolCallBadge
import com.example.ai.ToolPermissionTier
import com.example.ai.ToolSafetyPolicy
import com.example.ai.security.ApiKeySecurity
import com.example.ai.security.SecretCipher
import com.example.data.local.AiAgentDao
import com.example.data.local.AiAgentSettingsEntity
import com.example.data.local.AiChatMessageEntity
import com.example.data.local.AiChatThreadEntity
import com.example.data.local.AiProviderConfigEntity
import com.example.data.local.AiToolAuditLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Local-only secured SQLite repository for AI provider API keys, encrypted conversation history,
 * agent safety policy, and encrypted tool audit logs.
 *
 * All sensitive payloads (API keys, message contents, tool call args/results, undo snapshots)
 * are AES-256-GCM encrypted via [SecretCipher] before writing to Room SQLite.
 */
class AiVaultRepository(
    private val dao: AiAgentDao,
    private val cipher: SecretCipher,
) {
    val providerConfigs: Flow<List<AiProviderConfig>> = dao.observeProviderConfigs().map { entities ->
        val byId = entities.associateBy { AiProviderId.fromId(it.providerId) }
        val hasAnyActive = entities.any { it.isActive }
        AiProviderId.entries.map { provider ->
            val entity = byId[provider]
            if (entity == null) {
                AiProviderConfig(
                    provider = provider,
                    isActive = !hasAnyActive && provider == AiProviderId.GEMINI,
                )
            } else {
                decryptProviderEntity(entity)
            }
        }
    }

    val settings: Flow<AiAgentSettingsEntity> = dao.observeSettings().map {
        it ?: AiAgentSettingsEntity()
    }

    val threads: Flow<List<AiChatThread>> = dao.observeThreads().map { list ->
        list.map { e ->
            AiChatThread(
                id = e.id,
                title = e.title,
                provider = AiProviderId.fromId(e.providerId),
                modelName = e.modelName,
                mode = AiChatMode.entries.firstOrNull { it.key == e.mode } ?: AiChatMode.TEXT,
                createdAtMillis = e.createdAtMillis,
                updatedAtMillis = e.updatedAtMillis,
            )
        }
    }

    val auditLogs: Flow<List<AiToolAuditRecord>> = dao.observeRecentAuditLogs(120).map { list ->
        list.map { decryptAuditEntity(it) }
    }

    fun observeMessages(threadId: String): Flow<List<AiChatMessage>> =
        dao.observeMessages(threadId).map { list -> list.map { decryptMessageEntity(it) } }

    suspend fun getMessagesOnce(threadId: String): List<AiChatMessage> =
        dao.getMessagesOnce(threadId).map { decryptMessageEntity(it) }

    suspend fun getAllProviderConfigsOnce(): List<AiProviderConfig> {
        val entities = dao.getAllProviderConfigsOnce()
        val byId = entities.associateBy { AiProviderId.fromId(it.providerId) }
        val hasAnyActive = entities.any { it.isActive }
        return AiProviderId.entries.map { provider ->
            byId[provider]?.let { decryptProviderEntity(it) }
                ?: AiProviderConfig(provider = provider, isActive = !hasAnyActive && provider == AiProviderId.GEMINI)
        }
    }

    suspend fun getActiveProviderConfigOnce(): AiProviderConfig {
        val all = getAllProviderConfigsOnce()
        return all.firstOrNull { it.isActive } ?: all.first()
    }

    suspend fun getKnownApiKeysOnce(): List<String> =
        getAllProviderConfigsOnce().mapNotNull { it.apiKey.takeIf { k -> k.isNotBlank() } }

    suspend fun getSafetyPolicyOnce(): ToolSafetyPolicy =
        ToolSafetyPolicy.fromKey(dao.getSettingsOnce()?.safetyPolicy)

    suspend fun setSafetyPolicy(policy: ToolSafetyPolicy) {
        val current = dao.getSettingsOnce() ?: AiAgentSettingsEntity()
        dao.upsertSettings(
            current.copy(
                safetyPolicy = policy.key,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun setVoiceAutoSpeak(enabled: Boolean) {
        val current = dao.getSettingsOnce() ?: AiAgentSettingsEntity()
        dao.upsertSettings(
            current.copy(
                voiceAutoSpeak = enabled,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun saveProviderConfig(
        provider: AiProviderId,
        rawApiKey: String?,
        chatModel: String,
        realtimeModel: String,
        voiceName: String,
        baseUrlOverride: String,
        makeActive: Boolean,
    ): Result<Unit> {
        val cleanUrl = baseUrlOverride.trim()
        if (!ApiKeySecurity.isSafeHttpsBaseUrl(cleanUrl)) {
            return Result.failure(IllegalArgumentException("Custom endpoint must use https://"))
        }
        val existing = dao.getProviderConfigOnce(provider.id)
        val trimmedKey = rawApiKey?.trim()
        val finalEncryptedKey: String
        val finalPreview: String
        if (!trimmedKey.isNullOrEmpty()) {
            finalEncryptedKey = cipher.encrypt(trimmedKey)
            finalPreview = ApiKeySecurity.maskKey(trimmedKey)
        } else if (rawApiKey == null && existing != null) {
            finalEncryptedKey = existing.encryptedApiKey
            finalPreview = existing.keyPreview
        } else {
            finalEncryptedKey = ""
            finalPreview = ""
        }

        val entity = AiProviderConfigEntity(
            providerId = provider.id,
            encryptedApiKey = finalEncryptedKey,
            keyPreview = finalPreview,
            chatModel = chatModel.trim().ifBlank { provider.defaultChatModel },
            realtimeModel = realtimeModel.trim().ifBlank { provider.defaultRealtimeModel },
            voiceName = voiceName.trim().ifBlank { provider.defaultVoice },
            baseUrlOverride = cleanUrl,
            isActive = makeActive || (existing?.isActive == true),
            updatedAtMillis = System.currentTimeMillis(),
        )
        dao.saveConfigAndOptionallyActivate(entity, makeActive = makeActive)
        return Result.success(Unit)
    }

    suspend fun setActiveProvider(provider: AiProviderId) {
        val existing = dao.getProviderConfigOnce(provider.id)
        if (existing == null) {
            dao.saveConfigAndOptionallyActivate(
                AiProviderConfigEntity(
                    providerId = provider.id,
                    encryptedApiKey = "",
                    keyPreview = "",
                    chatModel = provider.defaultChatModel,
                    realtimeModel = provider.defaultRealtimeModel,
                    voiceName = provider.defaultVoice,
                    baseUrlOverride = "",
                    isActive = true,
                    updatedAtMillis = System.currentTimeMillis(),
                ),
                makeActive = true,
            )
        } else {
            dao.markOnlyProviderActive(provider.id)
        }
    }

    suspend fun removeProviderKey(provider: AiProviderId) {
        val existing = dao.getProviderConfigOnce(provider.id) ?: return
        dao.upsertProviderConfig(
            existing.copy(
                encryptedApiKey = "",
                keyPreview = "",
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun createThread(
        title: String,
        provider: AiProviderId,
        modelName: String,
        mode: AiChatMode,
    ): AiChatThread {
        val now = System.currentTimeMillis()
        val entity = AiChatThreadEntity(
            id = "thr_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            title = title.trim().ifBlank { "New Conversation" }.take(80),
            providerId = provider.id,
            modelName = modelName,
            mode = mode.key,
            createdAtMillis = now,
            updatedAtMillis = now,
        )
        dao.upsertThread(entity)
        return AiChatThread(
            id = entity.id,
            title = entity.title,
            provider = provider,
            modelName = modelName,
            mode = mode,
            createdAtMillis = now,
            updatedAtMillis = now,
        )
    }

    suspend fun updateThreadTitle(threadId: String, title: String) {
        dao.updateThreadTitle(threadId, title.trim().take(80), System.currentTimeMillis())
    }

    suspend fun deleteThread(threadId: String) {
        dao.deleteThreadCascade(threadId)
    }

    suspend fun saveMessage(message: AiChatMessage) {
        val badgesJson = serializeBadges(message.toolBadges)
        val entity = AiChatMessageEntity(
            id = message.id,
            threadId = message.threadId,
            role = message.role,
            encryptedContent = if (message.content.isEmpty()) "" else cipher.encrypt(message.content),
            modality = message.modality,
            encryptedToolBadgesJson = if (badgesJson == "[]") "" else cipher.encrypt(badgesJson),
            toolCallId = message.toolCallId,
            toolName = message.toolName,
            providerId = message.provider.id,
            modelName = message.modelName,
            createdAtMillis = message.createdAtMillis,
        )
        dao.upsertMessage(entity)
        dao.touchThread(
            threadId = message.threadId,
            updatedAtMillis = message.createdAtMillis,
            providerId = message.provider.id,
            modelName = message.modelName,
            mode = when (message.modality) {
                "REALTIME_AUDIO" -> AiChatMode.REALTIME.key
                "VOICE_NOTE" -> AiChatMode.VOICE.key
                else -> AiChatMode.TEXT.key
            },
        )
    }

    suspend fun recordAuditLog(
        auditId: String = "aud_${UUID.randomUUID().toString().replace("-", "").take(12)}",
        threadId: String,
        provider: AiProviderId,
        toolName: String,
        tier: ToolPermissionTier,
        argsJson: String,
        resultJson: String,
        status: String,
        undoPayloadJson: String = "",
        createdAtMillis: Long = System.currentTimeMillis(),
    ): String {
        val entity = AiToolAuditLogEntity(
            id = auditId,
            threadId = threadId,
            providerId = provider.id,
            toolName = toolName,
            permissionTier = tier.key,
            encryptedArgsJson = if (argsJson.isBlank()) "" else cipher.encrypt(argsJson),
            encryptedResultJson = if (resultJson.isBlank()) "" else cipher.encrypt(resultJson),
            status = status,
            encryptedUndoPayloadJson = if (undoPayloadJson.isBlank()) "" else cipher.encrypt(undoPayloadJson),
            createdAtMillis = createdAtMillis,
        )
        dao.upsertAuditLog(entity)
        return auditId
    }

    suspend fun updateAuditOutcome(
        auditId: String,
        status: String,
        resultJson: String,
        undoPayloadJson: String = "",
    ) {
        dao.updateAuditLogOutcome(
            auditId = auditId,
            status = status,
            encryptedResultJson = if (resultJson.isBlank()) "" else cipher.encrypt(resultJson),
            encryptedUndoPayloadJson = if (undoPayloadJson.isBlank()) "" else cipher.encrypt(undoPayloadJson),
        )
    }

    suspend fun markAuditUndone(auditId: String) {
        dao.updateAuditLogStatus(auditId, "UNDONE")
    }

    suspend fun getDecryptedUndoPayloadOnce(auditId: String): Pair<AiToolAuditRecord, String>? {
        val entity = dao.getAuditLogOnce(auditId) ?: return null
        val payload = safeDecrypt(entity.encryptedUndoPayloadJson)
        if (payload.isBlank()) return null
        return decryptAuditEntity(entity) to payload
    }

    suspend fun clearChatsAndAuditLogs() {
        dao.clearChatsAndAuditLogs()
    }

    suspend fun wipeAllVaultData() {
        dao.clearChatsAndAuditLogs()
        dao.clearAllProviderConfigs()
    }

    private fun safeDecrypt(ciphertext: String): String {
        if (ciphertext.isBlank()) return ""
        return runCatching { cipher.decrypt(ciphertext) }.getOrDefault("")
    }

    private fun decryptProviderEntity(entity: AiProviderConfigEntity): AiProviderConfig {
        val provider = AiProviderId.fromId(entity.providerId)
        val rawKey = safeDecrypt(entity.encryptedApiKey)
        return AiProviderConfig(
            provider = provider,
            apiKey = rawKey,
            keyPreview = if (rawKey.isNotBlank()) entity.keyPreview.ifBlank { ApiKeySecurity.maskKey(rawKey) } else "",
            chatModel = entity.chatModel.ifBlank { provider.defaultChatModel },
            realtimeModel = entity.realtimeModel.ifBlank { provider.defaultRealtimeModel },
            voiceName = entity.voiceName.ifBlank { provider.defaultVoice },
            baseUrlOverride = entity.baseUrlOverride,
            isActive = entity.isActive,
            updatedAtMillis = entity.updatedAtMillis,
        )
    }

    private fun decryptMessageEntity(entity: AiChatMessageEntity): AiChatMessage {
        val badgesRaw = safeDecrypt(entity.encryptedToolBadgesJson)
        return AiChatMessage(
            id = entity.id,
            threadId = entity.threadId,
            role = entity.role,
            content = safeDecrypt(entity.encryptedContent),
            modality = entity.modality,
            toolBadges = deserializeBadges(badgesRaw),
            toolCallId = entity.toolCallId,
            toolName = entity.toolName,
            provider = AiProviderId.fromId(entity.providerId),
            modelName = entity.modelName,
            createdAtMillis = entity.createdAtMillis,
        )
    }

    private fun decryptAuditEntity(entity: AiToolAuditLogEntity): AiToolAuditRecord {
        val undoPayload = safeDecrypt(entity.encryptedUndoPayloadJson)
        return AiToolAuditRecord(
            id = entity.id,
            threadId = entity.threadId,
            provider = AiProviderId.fromId(entity.providerId),
            toolName = entity.toolName,
            tier = ToolPermissionTier.fromKey(entity.permissionTier),
            argsJson = safeDecrypt(entity.encryptedArgsJson),
            resultJson = safeDecrypt(entity.encryptedResultJson),
            status = entity.status,
            canUndo = undoPayload.isNotBlank() && entity.status in setOf("EXECUTED", "APPROVED"),
            createdAtMillis = entity.createdAtMillis,
        )
    }

    private fun serializeBadges(badges: List<AiToolCallBadge>): String {
        if (badges.isEmpty()) return "[]"
        val arr = JSONArray()
        for (b in badges) {
            arr.put(JSONObject().apply {
                put("callId", b.callId)
                put("toolName", b.toolName)
                put("tier", b.tier.key)
                put("summary", b.summary)
                put("status", b.status)
                put("auditId", b.auditId)
                put("canUndo", b.canUndo)
            })
        }
        return arr.toString()
    }

    private fun deserializeBadges(raw: String): List<AiToolCallBadge> {
        if (raw.isBlank() || raw == "[]") return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        AiToolCallBadge(
                            callId = obj.optString("callId"),
                            toolName = obj.optString("toolName"),
                            tier = ToolPermissionTier.fromKey(obj.optString("tier")),
                            summary = obj.optString("summary"),
                            status = obj.optString("status"),
                            auditId = obj.optString("auditId"),
                            canUndo = obj.optBoolean("canUndo", false),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
