package com.example.ui

import android.content.Context
import com.example.ai.AgentNavDestination
import com.example.ai.AiAgentUiState
import com.example.ai.AiChatMessage
import com.example.ai.AiChatMode
import com.example.ai.AiProviderId
import com.example.ai.AiToolCallBadge
import com.example.ai.ApprovalCoordinator
import com.example.ai.HisabAgentOrchestrator
import com.example.ai.PendingToolApproval
import com.example.ai.RealtimeCallStatus
import com.example.ai.RealtimeCaptionEntry
import com.example.ai.ToolSafetyPolicy
import com.example.ai.data.AiVaultRepository
import com.example.ai.providers.AiChatProviderClient
import com.example.ai.providers.MultiProviderChatRouter
import com.example.ai.security.ApiKeySecurity
import com.example.ai.tools.AgentToolRegistry
import com.example.ai.tools.HisabAgentActionBridge
import com.example.ai.tools.HisabAgentToolKit
import com.example.ai.tools.ToolUndoSnapshot
import com.example.ai.voice.GeminiRealtimeSession
import com.example.ai.voice.OpenAiRealtimeSession
import com.example.ai.voice.OpenRouterLiveLoopSession
import com.example.ai.voice.RealtimeAudioEngine
import com.example.ai.voice.RealtimeSessionCallbacks
import com.example.ai.voice.RealtimeVoiceSession
import com.example.ai.voice.VoiceSpeechController
import com.example.i18n.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Coordinates the full-access Hisab Agentic AI experience:
 * - Encrypted local SQLite vault (Gemini, ChatGPT, OpenRouter keys + threads + audit logs)
 * - LangChain-style secured tool calling (Text Chat, Voice Chat, Real-Time Voice Call)
 * - Interactive approval cards, 1-tap Undo, and in-app navigation dispatch
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AiAgentController(
    private val scope: CoroutineScope,
    private val vaultRepo: AiVaultRepository,
    private val actionBridge: HisabAgentActionBridge,
    private val appContext: Context? = null,
    private val providerClient: AiChatProviderClient = MultiProviderChatRouter(),
    private val toolRegistry: AgentToolRegistry = HisabAgentToolKit.buildRegistry(),
    private val onStatusBanner: (String) -> Unit = {},
) {
    private val orchestrator = HisabAgentOrchestrator(
        vaultRepo = vaultRepo,
        providerClient = providerClient,
        toolRegistry = toolRegistry,
        actionBridge = actionBridge,
    )
    private val approvalCoordinator = ApprovalCoordinator()

    private val speechController: VoiceSpeechController? by lazy {
        appContext?.let { VoiceSpeechController(it) }?.also { ctrl ->
            ctrl.setSpeakingStateListener { speaking ->
                _uiState.update { it.copy(voiceChatSpeaking = speaking) }
            }
        }
    }

    private val audioEngine: RealtimeAudioEngine? by lazy {
        appContext?.let { RealtimeAudioEngine(it) }
    }

    private val selectedThreadId = MutableStateFlow<String?>(null)
    private val _uiState = MutableStateFlow(AiAgentUiState())
    val uiState: StateFlow<AiAgentUiState> = _uiState.asStateFlow()

    private var activeGenerationJob: Job? = null
    private var realtimeSession: RealtimeVoiceSession? = null
    private val liveAssistantBuffer = StringBuilder()

    init {
        scope.launch {
            vaultRepo.providerConfigs.collect { configs ->
                val active = configs.firstOrNull { it.isActive }?.provider ?: AiProviderId.GEMINI
                _uiState.update { it.copy(providerConfigs = configs, activeProvider = active) }
            }
        }
        scope.launch {
            vaultRepo.settings.collect { s ->
                _uiState.update {
                    it.copy(
                        safetyPolicy = ToolSafetyPolicy.fromKey(s.safetyPolicy),
                        voiceChatAutoSpeak = s.voiceAutoSpeak,
                    )
                }
            }
        }
        scope.launch {
            vaultRepo.threads.collect { threads ->
                val currentSel = selectedThreadId.value
                val nextSel = when {
                    currentSel != null && threads.any { it.id == currentSel } -> currentSel
                    threads.isNotEmpty() -> threads.first().id
                    else -> null
                }
                if (nextSel != currentSel) {
                    selectedThreadId.value = nextSel
                }
                _uiState.update { it.copy(threads = threads, activeThreadId = nextSel) }
            }
        }
        scope.launch {
            selectedThreadId.flatMapLatest { tid ->
                if (tid.isNullOrBlank()) flowOf(emptyList()) else vaultRepo.observeMessages(tid)
            }.collect { messages ->
                _uiState.update { it.copy(messages = messages) }
            }
        }
        scope.launch {
            vaultRepo.auditLogs.collect { logs ->
                _uiState.update { it.copy(auditLogs = logs) }
            }
        }
    }

    // ---- Vault & Provider Configuration ----

    fun saveProviderConfig(
        provider: AiProviderId,
        rawApiKey: String?,
        chatModel: String,
        realtimeModel: String,
        voiceName: String,
        baseUrlOverride: String,
        makeActive: Boolean,
        successMessage: String,
    ) {
        scope.launch {
            val res = vaultRepo.saveProviderConfig(
                provider = provider,
                rawApiKey = rawApiKey,
                chatModel = chatModel,
                realtimeModel = realtimeModel,
                voiceName = voiceName,
                baseUrlOverride = baseUrlOverride,
                makeActive = makeActive,
            )
            res.onSuccess {
                _uiState.update { it.copy(errorMessage = null) }
                onStatusBanner(successMessage)
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Invalid configuration") }
            }
        }
    }

    fun setActiveProvider(provider: AiProviderId) {
        scope.launch {
            if (_uiState.value.realtimeStatus != RealtimeCallStatus.IDLE) {
                stopRealtimeCall()
            }
            vaultRepo.setActiveProvider(provider)
            _uiState.update { it.copy(errorMessage = null) }
        }
    }

    fun removeProviderKey(provider: AiProviderId, removedMessage: String) {
        scope.launch {
            vaultRepo.removeProviderKey(provider)
            onStatusBanner(removedMessage)
        }
    }

    fun setSafetyPolicy(policy: ToolSafetyPolicy) {
        scope.launch { vaultRepo.setSafetyPolicy(policy) }
    }

    fun setVoiceAutoSpeak(enabled: Boolean) {
        scope.launch { vaultRepo.setVoiceAutoSpeak(enabled) }
    }

    fun clearChatsAndAuditLogs(doneMessage: String) {
        scope.launch {
            stopGeneration()
            stopRealtimeCall()
            vaultRepo.clearChatsAndAuditLogs()
            selectedThreadId.value = null
            _uiState.update {
                it.copy(
                    activeThreadId = null,
                    messages = emptyList(),
                    realtimeCaptions = emptyList(),
                )
            }
            onStatusBanner(doneMessage)
        }
    }

    // ---- Mode & Thread Management ----

    fun setMode(mode: AiChatMode) {
        if (mode != AiChatMode.REALTIME && _uiState.value.realtimeStatus != RealtimeCallStatus.IDLE) {
            stopRealtimeCall()
        }
        if (mode != AiChatMode.VOICE) {
            speechController?.stopListening()
            _uiState.update { it.copy(voiceChatListening = false, voiceChatPartialTranscript = "", voiceAmplitude = 0f) }
        }
        _uiState.update { it.copy(mode = mode, errorMessage = null) }
    }

    fun startNewThread() {
        scope.launch {
            val cfg = vaultRepo.getActiveProviderConfigOnce()
            val thread = vaultRepo.createThread(
                title = "New Chat",
                provider = cfg.provider,
                modelName = cfg.effectiveChatModel,
                mode = _uiState.value.mode,
            )
            selectedThreadId.value = thread.id
            _uiState.update { it.copy(activeThreadId = thread.id, errorMessage = null) }
        }
    }

    fun selectThread(threadId: String) {
        selectedThreadId.value = threadId
        _uiState.update { it.copy(activeThreadId = threadId, errorMessage = null) }
    }

    fun deleteThread(threadId: String) {
        scope.launch {
            vaultRepo.deleteThread(threadId)
            if (selectedThreadId.value == threadId) {
                selectedThreadId.value = null
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dispatchNavigation(destination: AgentNavDestination) {
        _uiState.update { it.copy(pendingNavigation = destination) }
    }

    fun consumePendingNavigation() {
        _uiState.update { it.copy(pendingNavigation = null) }
    }

    // ---- Text Chat & Voice Chat Agent Turn ----

    fun sendTextMessage(rawText: String, fromVoiceChat: Boolean = false) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        if (_uiState.value.isGenerating) return

        val currentCfg = _uiState.value.activeConfig
        if (!currentCfg.isConfigured) {
            _uiState.update {
                it.copy(errorMessage = "Configure your ${currentCfg.provider.displayName} API key in the Local AI Vault first.")
            }
            return
        }

        speechController?.stopSpeaking()
        activeGenerationJob?.cancel()
        activeGenerationJob = scope.launch(Dispatchers.IO) {
            val tid = ensureActiveThreadId(text, if (fromVoiceChat) AiChatMode.VOICE else AiChatMode.TEXT)
            _uiState.update {
                it.copy(
                    isGenerating = true,
                    streamingText = "",
                    activeToolStatus = null,
                    errorMessage = null,
                )
            }
            try {
                val result = orchestrator.runAgentTurn(
                    threadId = tid,
                    userText = text,
                    modality = if (fromVoiceChat) "VOICE_NOTE" else "TEXT",
                    isVoiceStyle = fromVoiceChat,
                    listener = object : HisabAgentOrchestrator.TurnListener {
                        override fun onStreamingDelta(accumulatedText: String) {
                            _uiState.update { it.copy(streamingText = accumulatedText) }
                        }

                        override fun onToolActivity(toolName: String?) {
                            _uiState.update { it.copy(activeToolStatus = toolName) }
                        }

                        override suspend fun requestUserApproval(pending: PendingToolApproval): Boolean {
                            return approvalCoordinator.awaitDecision(pending.approvalId) {
                                _uiState.update { it.copy(pendingApproval = pending) }
                            }.also {
                                _uiState.update { state ->
                                    if (state.pendingApproval?.approvalId == pending.approvalId) {
                                        state.copy(pendingApproval = null)
                                    } else {
                                        state
                                    }
                                }
                            }
                        }
                    },
                )
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        streamingText = "",
                        activeToolStatus = null,
                        pendingApproval = null,
                    )
                }
                if (fromVoiceChat && _uiState.value.voiceChatAutoSpeak) {
                    val lang = actionBridge.currentState().prefs.language
                    speechController?.speak(result.assistantMessage.content, lang)
                }
            } catch (_: CancellationException) {
                _uiState.update {
                    it.copy(isGenerating = false, streamingText = "", activeToolStatus = null, pendingApproval = null)
                }
            } catch (e: Exception) {
                val safeMsg = ApiKeySecurity.redactSecrets(
                    e.message ?: "Unable to reach AI provider.",
                    vaultRepo.getKnownApiKeysOnce(),
                )
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        streamingText = "",
                        activeToolStatus = null,
                        pendingApproval = null,
                        errorMessage = safeMsg,
                    )
                }
            }
        }
    }

    fun stopGeneration() {
        approvalCoordinator.cancelAll()
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        _uiState.update {
            it.copy(isGenerating = false, streamingText = "", activeToolStatus = null, pendingApproval = null)
        }
    }

fun resolveToolApproval(approvalId: String, approved: Boolean) {
        val resolved = approvalCoordinator.resolve(approvalId, approved)
        if (resolved) {
            _uiState.update { state ->
                if (state.pendingApproval?.approvalId == approvalId) {
                    state.copy(pendingApproval = null)
                } else {
                    state
                }
            }
        }
    }

    fun undoToolAction(auditId: String) {
        scope.launch {
            val pair = vaultRepo.getDecryptedUndoPayloadOnce(auditId) ?: return@launch
            val snapshot = ToolUndoSnapshot.fromJsonString(pair.second) ?: return@launch
            val undone = HisabAgentToolKit.executeUndo(snapshot, actionBridge)
            if (undone) {
                vaultRepo.markAuditUndone(auditId)
                val isBn = actionBridge.currentState().prefs.language == AppLanguage.BN
                onStatusBanner(if (isBn) "এজেন্টের পরিবর্তন পূর্বাবস্থায় নেওয়া হয়েছে" else "Agent action undone")
            }
        }
    }

    // ---- Voice Chat Mode (Push-to-Talk STT + TTS) ----

    fun toggleVoiceChatListening() {
        val ctrl = speechController ?: run {
            _uiState.update { it.copy(errorMessage = "Voice recognizer unavailable.") }
            return
        }
        if (_uiState.value.realtimeStatus != RealtimeCallStatus.IDLE) {
            stopRealtimeCall()
        }
        if (_uiState.value.voiceChatListening) {
            ctrl.stopListening()
            _uiState.update { it.copy(voiceChatListening = false, voiceAmplitude = 0f) }
            return
        }
        val lang = actionBridge.currentState().prefs.language
        _uiState.update { it.copy(mode = AiChatMode.VOICE, voiceChatListening = true, voiceChatPartialTranscript = "", errorMessage = null) }
        ctrl.startListening(
            language = lang,
            onPartial = { partial -> _uiState.update { it.copy(voiceChatPartialTranscript = partial) } },
            onFinal = { spoken ->
                _uiState.update { it.copy(voiceChatListening = false, voiceChatPartialTranscript = "", voiceAmplitude = 0f) }
                sendTextMessage(spoken, fromVoiceChat = true)
            },
            onRmsAmplitude = { amp -> _uiState.update { it.copy(voiceAmplitude = amp) } },
            onError = { err ->
                _uiState.update {
                    it.copy(
                        voiceChatListening = false,
                        voiceAmplitude = 0f,
                        errorMessage = if (err == "NO_MATCH" || err == "SPEECH_TIMEOUT") null else err,
                    )
                }
            },
        )
    }

    fun stopSpeaking() {
        speechController?.stopSpeaking()
        _uiState.update { it.copy(voiceChatSpeaking = false) }
    }

    // ---- Real-Time Voice Call Mode ----

    fun startRealtimeCall() {
        if (_uiState.value.realtimeStatus != RealtimeCallStatus.IDLE) return
        if (_uiState.value.voiceChatListening) {
            speechController?.stopListening()
            _uiState.update { it.copy(voiceChatListening = false, voiceChatPartialTranscript = "", voiceAmplitude = 0f) }
        }
        speechController?.stopSpeaking()
        scope.launch {
            val cfg = vaultRepo.getActiveProviderConfigOnce()
            if (!cfg.isConfigured) {
                _uiState.update {
                    it.copy(errorMessage = "Add your ${cfg.provider.displayName} API key in the Local AI Vault to start a Live Call.")
                }
                return@launch
            }
            val tid = ensureActiveThreadId("Live Voice Call", AiChatMode.REALTIME)
            liveAssistantBuffer.clear()
            _uiState.update {
                it.copy(
                    mode = AiChatMode.REALTIME,
                    realtimeStatus = RealtimeCallStatus.CONNECTING,
                    realtimeMuted = false,
                    realtimeCaptions = emptyList(),
                    realtimeActiveToolName = null,
                    errorMessage = null,
                )
            }

            val callbacks = object : RealtimeSessionCallbacks {
                override fun onStatusChanged(status: RealtimeCallStatus) {
                    _uiState.update { it.copy(realtimeStatus = status) }
                }

                override fun onAmplitudeChanged(amplitude: Float) {
                    _uiState.update { it.copy(voiceAmplitude = amplitude) }
                }

                override fun onUserTranscript(text: String, isFinal: Boolean) {
                    if (text.isBlank()) return
                    appendOrUpdateCaption(isUser = true, text = text, isFinal = isFinal)
                    if (isFinal && cfg.provider != AiProviderId.OPENROUTER) {
                        scope.launch {
                            vaultRepo.saveMessage(
                                AiChatMessage(
                                    id = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                                    threadId = tid,
                                    role = "USER",
                                    content = text,
                                    modality = "REALTIME_AUDIO",
                                    provider = cfg.provider,
                                    modelName = cfg.effectiveRealtimeModel.ifBlank { cfg.effectiveChatModel },
                                )
                            )
                        }
                    }
                }

                override fun onAssistantTranscriptDelta(delta: String, isFinal: Boolean) {
                    if (delta.isNotEmpty()) liveAssistantBuffer.append(delta)
                    val full = liveAssistantBuffer.toString().trim()
                    if (full.isNotBlank()) {
                        appendOrUpdateCaption(isUser = false, text = full, isFinal = isFinal)
                    }
                    if (isFinal) {
                        if (full.isNotBlank() && cfg.provider != AiProviderId.OPENROUTER) {
                            scope.launch {
                                vaultRepo.saveMessage(
                                    AiChatMessage(
                                        id = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                                        threadId = tid,
                                        role = "ASSISTANT",
                                        content = full,
                                        modality = "REALTIME_AUDIO",
                                        provider = cfg.provider,
                                        modelName = cfg.effectiveRealtimeModel.ifBlank { cfg.effectiveChatModel },
                                    )
                                )
                            }
                        }
                        liveAssistantBuffer.clear()
                    }
                }

                override fun onToolActivity(toolName: String?) {
                    _uiState.update { it.copy(realtimeActiveToolName = toolName) }
                }

                override fun onToolCompleted(badge: AiToolCallBadge) {
                    val caption = RealtimeCaptionEntry(
                        id = "cap_tool_${UUID.randomUUID().toString().take(8)}",
                        isUser = false,
                        text = badge.summary,
                        toolBadge = badge,
                    )
                    _uiState.update { st ->
                        st.copy(realtimeCaptions = (st.realtimeCaptions + caption).takeLast(40))
                    }
                }

                override suspend fun onApprovalRequired(pending: PendingToolApproval): Boolean {
                    return approvalCoordinator.awaitDecision(pending.approvalId) {
                                _uiState.update { it.copy(pendingApproval = pending) }
                            }.also {
                                _uiState.update { state ->
                                    if (state.pendingApproval?.approvalId == pending.approvalId) {
                                        state.copy(pendingApproval = null)
                                    } else {
                                        state
                                    }
                                }
                            }
                }

                override fun onError(message: String) {
                    _uiState.update { it.copy(errorMessage = message, realtimeStatus = RealtimeCallStatus.ERROR) }
                }

                override fun onClosed() {
                    realtimeSession = null
                    _uiState.update {
                        it.copy(
                            realtimeStatus = RealtimeCallStatus.IDLE,
                            realtimeActiveToolName = null,
                            voiceAmplitude = 0f,
                            pendingApproval = null,
                        )
                    }
                }
            }

            val sysPrompt = HisabAgentOrchestrator.buildSystemPrompt(actionBridge.currentState(), isVoiceMode = true)
            val session: RealtimeVoiceSession = when (cfg.provider) {
                AiProviderId.GEMINI -> {
                    val engine = audioEngine ?: run {
                        _uiState.update { it.copy(errorMessage = "Audio engine unavailable.", realtimeStatus = RealtimeCallStatus.IDLE) }
                        return@launch
                    }
                    GeminiRealtimeSession(
                        config = cfg,
                        threadId = tid,
                        systemPrompt = sysPrompt,
                        toolRegistry = toolRegistry,
                        orchestrator = orchestrator,
                        audioEngine = engine,
                        callbacks = callbacks,
                    )
                }
                AiProviderId.OPENAI -> {
                    val engine = audioEngine ?: run {
                        _uiState.update { it.copy(errorMessage = "Audio engine unavailable.", realtimeStatus = RealtimeCallStatus.IDLE) }
                        return@launch
                    }
                    OpenAiRealtimeSession(
                        config = cfg,
                        threadId = tid,
                        systemPrompt = sysPrompt,
                        toolRegistry = toolRegistry,
                        orchestrator = orchestrator,
                        audioEngine = engine,
                        callbacks = callbacks,
                    )
                }
                AiProviderId.OPENROUTER -> {
                    val speech = speechController ?: run {
                        _uiState.update { it.copy(errorMessage = "Speech engine unavailable.", realtimeStatus = RealtimeCallStatus.IDLE) }
                        return@launch
                    }
                    OpenRouterLiveLoopSession(
                        config = cfg,
                        threadId = tid,
                        languageProvider = { actionBridge.currentState().prefs.language },
                        orchestrator = orchestrator,
                        speechController = speech,
                        callbacks = callbacks,
                    )
                }
            }

            realtimeSession = session
            _uiState.update { it.copy(realtimeTransportLabel = session.transportLabel) }
            session.start()
        }
    }

    fun toggleRealtimeMute() {
        val next = !_uiState.value.realtimeMuted
        realtimeSession?.setMuted(next)
        _uiState.update { it.copy(realtimeMuted = next, voiceAmplitude = if (next) 0f else it.voiceAmplitude) }
    }

    fun sendRealtimeText(text: String) {
        if (text.isBlank()) return
        realtimeSession?.sendTextMidCall(text.trim())
    }

    fun stopRealtimeCall() {
        approvalCoordinator.cancelAll()
        realtimeSession?.close()
        realtimeSession = null
        liveAssistantBuffer.clear()
        _uiState.update {
            it.copy(
                realtimeStatus = RealtimeCallStatus.IDLE,
                realtimeMuted = false,
                realtimeActiveToolName = null,
                voiceAmplitude = 0f,
                pendingApproval = null,
            )
        }
    }

    private fun appendOrUpdateCaption(isUser: Boolean, text: String, isFinal: Boolean) {
        _uiState.update { st ->
            val list = st.realtimeCaptions.toMutableList()
            val last = list.lastOrNull()
            if (last != null && last.isUser == isUser && last.toolBadge == null && !isFinal) {
                list[list.lastIndex] = last.copy(text = text)
            } else if (last != null && last.isUser == isUser && last.toolBadge == null && last.text == text) {
                // deduplicate identical final line
            } else {
                list.add(
                    RealtimeCaptionEntry(
                        id = "cap_${UUID.randomUUID().toString().take(8)}",
                        isUser = isUser,
                        text = text,
                    )
                )
            }
            st.copy(realtimeCaptions = list.takeLast(40))
        }
    }

    private suspend fun ensureActiveThreadId(seedPrompt: String, mode: AiChatMode): String {
        val existingId = selectedThreadId.value
        if (!existingId.isNullOrBlank()) {
            val currentThread = _uiState.value.threads.firstOrNull { it.id == existingId }
            if (currentThread != null && (currentThread.title == "New Chat" || currentThread.title == "New Conversation")) {
                vaultRepo.updateThreadTitle(existingId, seedPrompt.take(46))
            }
            return existingId
        }
        val cfg = vaultRepo.getActiveProviderConfigOnce()
        val created = vaultRepo.createThread(
            title = seedPrompt.take(46),
            provider = cfg.provider,
            modelName = cfg.effectiveChatModel,
            mode = mode,
        )
        selectedThreadId.value = created.id
        _uiState.update { it.copy(activeThreadId = created.id) }
        return created.id
    }

    fun release() {
        stopGeneration()
        stopRealtimeCall()
        runCatching { speechController?.release() }
        runCatching { audioEngine?.release() }
    }
}
