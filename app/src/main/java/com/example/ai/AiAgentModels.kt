package com.example.ai

import androidx.compose.runtime.Immutable

enum class AiProviderId(
    val id: String,
    val displayName: String,
    val shortBadge: String,
    val defaultChatModel: String,
    val defaultRealtimeModel: String,
    val defaultVoice: String,
    val presetChatModels: List<String>,
    val presetRealtimeModels: List<String>,
    val presetVoices: List<String>,
    val supportsNativeRealtimeAudio: Boolean,
    val defaultBaseUrl: String,
) {
    GEMINI(
        id = "GEMINI",
        displayName = "Gemini API",
        shortBadge = "Gemini",
        defaultChatModel = "gemini-helium",
        defaultRealtimeModel = "gemini-live-1",
        defaultVoice = "Fola",
        presetChatModels = listOf(
            "gemini-helium",
            "gemini-4-neon",
            "gemini-4-carbon",
            "gemini-4-hydrogen",
            "gemini-3.5-flash-lite",
        ),
        presetRealtimeModels = listOf(
            "gemini-live-1",
            "gemini-4-live",
        ),
        presetVoices = listOf("Fola", "Aoede", "Charon", "Fenrir", "Kore", "Puck"),
        supportsNativeRealtimeAudio = true,
        defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta",
    ),
    OPENAI(
        id = "OPENAI",
        displayName = "ChatGPT (OpenAI)",
        shortBadge = "ChatGPT",
        defaultChatModel = "gpt-4.1-mini",
        defaultRealtimeModel = "gpt-realtime",
        defaultVoice = "alloy",
        presetChatModels = listOf(
            "gpt-4.1-mini",
            "gpt-4.1",
            "gpt-4o",
            "gpt-4o-mini",
            "o4-mini",
        ),
        presetRealtimeModels = listOf(
            "gpt-realtime",
            "gpt-4o-realtime-preview",
            "gpt-4o-mini-realtime-preview",
        ),
        presetVoices = listOf("alloy", "ash", "ballad", "coral", "echo", "sage", "shimmer", "verse"),
        supportsNativeRealtimeAudio = true,
        defaultBaseUrl = "https://api.openai.com/v1",
    ),
    OPENROUTER(
        id = "OPENROUTER",
        displayName = "OpenRouter",
        shortBadge = "OpenRouter",
        defaultChatModel = "openai/gpt-4.1-mini",
        defaultRealtimeModel = "",
        defaultVoice = "System Voice",
        presetChatModels = listOf(
            "openai/gpt-4.1-mini",
            "google/gemini-2.5-flash",
            "anthropic/claude-sonnet-4",
            "deepseek/deepseek-chat-v3-0324",
            "meta-llama/llama-4-maverick",
        ),
        presetRealtimeModels = emptyList(),
        presetVoices = listOf("System Voice"),
        supportsNativeRealtimeAudio = false,
        defaultBaseUrl = "https://openrouter.ai/api/v1",
    );

    companion object {
        fun fromId(raw: String?): AiProviderId =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: GEMINI
    }
}

enum class AiChatMode(val key: String) {
    TEXT("TEXT"),
    VOICE("VOICE"),
    REALTIME("REALTIME"),
}

enum class ToolPermissionTier(val key: String) {
    READ("READ"),
    WRITE("WRITE"),
    DESTRUCTIVE("DESTRUCTIVE");

    companion object {
        fun fromKey(raw: String?): ToolPermissionTier =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: READ
    }
}

enum class ToolSafetyPolicy(val key: String) {
    TIERED_SAFETY("TIERED_SAFETY"),
    CONFIRM_ALL_WRITES("CONFIRM_ALL_WRITES"),
    FULL_AUTO("FULL_AUTO");

    companion object {
        fun fromKey(raw: String?): ToolSafetyPolicy =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: TIERED_SAFETY
    }
}

/**
 * Decrypted in-memory provider configuration. [toString] explicitly masks the API key.
 */
@Immutable
data class AiProviderConfig(
    val provider: AiProviderId,
    val apiKey: String = "",
    val keyPreview: String = "",
    val chatModel: String = provider.defaultChatModel,
    val realtimeModel: String = provider.defaultRealtimeModel,
    val voiceName: String = provider.defaultVoice,
    val baseUrlOverride: String = "",
    val isActive: Boolean = false,
    val updatedAtMillis: Long = 0L,
) {
    val isConfigured: Boolean get() = apiKey.isNotBlank()
    val effectiveChatModel: String get() = chatModel.trim().ifBlank { provider.defaultChatModel }
    val effectiveRealtimeModel: String get() = realtimeModel.trim().ifBlank { provider.defaultRealtimeModel }
    val effectiveVoice: String get() = voiceName.trim().ifBlank { provider.defaultVoice }
    val effectiveBaseUrl: String get() = baseUrlOverride.trim().ifBlank { provider.defaultBaseUrl }.trimEnd('/')

    override fun toString(): String =
        "AiProviderConfig(provider=$provider, configured=$isConfigured, preview=$keyPreview, chatModel=$effectiveChatModel, realtimeModel=$effectiveRealtimeModel, active=$isActive)"
}

@Immutable
data class AiChatThread(
    val id: String,
    val title: String,
    val provider: AiProviderId,
    val modelName: String,
    val mode: AiChatMode,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
)

@Immutable
data class AiToolCallBadge(
    val callId: String,
    val toolName: String,
    val tier: ToolPermissionTier,
    val summary: String,
    val status: String,
    val auditId: String = "",
    val canUndo: Boolean = false,
)

@Immutable
data class AiChatMessage(
    val id: String,
    val threadId: String,
    val role: String, // USER, ASSISTANT, TOOL, SYSTEM
    val content: String,
    val modality: String = "TEXT", // TEXT, VOICE_NOTE, REALTIME_AUDIO
    val toolBadges: List<AiToolCallBadge> = emptyList(),
    val toolCallId: String = "",
    val toolName: String = "",
    val provider: AiProviderId = AiProviderId.GEMINI,
    val modelName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
data class AiToolAuditRecord(
    val id: String,
    val threadId: String,
    val provider: AiProviderId,
    val toolName: String,
    val tier: ToolPermissionTier,
    val argsJson: String,
    val resultJson: String,
    val status: String, // EXECUTED, PENDING_APPROVAL, APPROVED, DENIED, BLOCKED, ERROR, UNDONE
    val canUndo: Boolean,
    val createdAtMillis: Long,
)

@Immutable
data class PendingToolApproval(
    val approvalId: String,
    val auditId: String,
    val callId: String,
    val toolName: String,
    val tier: ToolPermissionTier,
    val humanSummary: String,
    val argsJson: String,
    val fromRealtime: Boolean = false,
)

enum class RealtimeCallStatus {
    IDLE,
    CONNECTING,
    LISTENING,
    THINKING,
    RUNNING_TOOL,
    SPEAKING,
    AWAITING_APPROVAL,
    ERROR,
}

@Immutable
data class RealtimeCaptionEntry(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val toolBadge: AiToolCallBadge? = null,
    val timestampMillis: Long = System.currentTimeMillis(),
)

/**
 * Navigation targets that the AI Agent can open on the user's behalf.
 */
enum class AgentNavDestination(val key: String) {
    HOME("HOME"),
    LEDGER("LEDGER"),
    INSIGHTS("INSIGHTS"),
    MORE("MORE"),
    PLAN_BUDGETS("PLAN_BUDGETS"),
    PLAN_BILLS("PLAN_BILLS"),
    PLAN_DEBTS("PLAN_DEBTS"),
    PLAN_GOALS("PLAN_GOALS"),
    ACCOUNTS("ACCOUNTS"),
    JOURNAL("JOURNAL"),
    SPLITTER("SPLITTER"),
    FRIENDS("FRIENDS"),
    THEMES("THEMES"),
    REWARDS("REWARDS"),
    SETTINGS("SETTINGS"),
    NOTIFICATIONS("NOTIFICATIONS");

    companion object {
        fun fromKey(raw: String?): AgentNavDestination? =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) }
    }
}

@Immutable
data class AiAgentUiState(
    val providerConfigs: List<AiProviderConfig> = AiProviderId.entries.map {
        AiProviderConfig(provider = it, isActive = it == AiProviderId.GEMINI)
    },
    val activeProvider: AiProviderId = AiProviderId.GEMINI,
    val safetyPolicy: ToolSafetyPolicy = ToolSafetyPolicy.TIERED_SAFETY,
    val mode: AiChatMode = AiChatMode.TEXT,
    val threads: List<AiChatThread> = emptyList(),
    val activeThreadId: String? = null,
    val messages: List<AiChatMessage> = emptyList(),
    val auditLogs: List<AiToolAuditRecord> = emptyList(),
    val isGenerating: Boolean = false,
    val streamingText: String = "",
    val activeToolStatus: String? = null,
    val pendingApproval: PendingToolApproval? = null,
    val voiceChatListening: Boolean = false,
    val voiceChatPartialTranscript: String = "",
    val voiceChatAutoSpeak: Boolean = true,
    val voiceChatSpeaking: Boolean = false,
    val voiceAmplitude: Float = 0f,
    val realtimeStatus: RealtimeCallStatus = RealtimeCallStatus.IDLE,
    val realtimeMuted: Boolean = false,
    val realtimeTransportLabel: String = "",
    val realtimeCaptions: List<RealtimeCaptionEntry> = emptyList(),
    val realtimeActiveToolName: String? = null,
    val errorMessage: String? = null,
    val pendingNavigation: AgentNavDestination? = null,
) {
    val activeConfig: AiProviderConfig
        get() = providerConfigs.firstOrNull { it.provider == activeProvider }
            ?: AiProviderConfig(provider = activeProvider, isActive = true)
    val isActiveProviderReady: Boolean
        get() = activeConfig.isConfigured
}
