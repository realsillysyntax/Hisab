package com.example.ai.voice

import android.util.Base64
import android.util.Log
import com.example.ai.AiProviderConfig
import com.example.ai.AiProviderId
import com.example.ai.AiToolCallBadge
import com.example.ai.HisabAgentOrchestrator
import com.example.ai.PendingToolApproval
import com.example.ai.RealtimeCallStatus
import com.example.ai.providers.HisabAiHttp
import com.example.ai.providers.ProviderToolCall
import com.example.ai.security.ApiKeySecurity
import com.example.ai.tools.AgentToolRegistry
import com.example.i18n.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "RealtimeVoiceSessions"

interface RealtimeSessionCallbacks {
    fun onStatusChanged(status: RealtimeCallStatus)
    fun onAmplitudeChanged(amplitude: Float)
    fun onUserTranscript(text: String, isFinal: Boolean)
    fun onAssistantTranscriptDelta(delta: String, isFinal: Boolean)
    fun onToolActivity(toolName: String?)
    fun onToolCompleted(badge: AiToolCallBadge)
    suspend fun onApprovalRequired(pending: PendingToolApproval): Boolean
    fun onError(message: String)
    fun onClosed()
}

interface RealtimeVoiceSession {
    val transportLabel: String
    fun start()
    fun sendTextMidCall(text: String)
    fun setMuted(muted: Boolean)
    fun close()
}

/**
 * Pure JSON protocol builders/parsers for Gemini Live (`BidiGenerateContent`) and OpenAI Realtime
 * WebSockets, isolated for direct JVM unit testing.
 */
object RealtimeProtocolCodec {
    fun encodeBase64(bytes: ByteArray): String =
        try {
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Throwable) {
            java.util.Base64.getEncoder().encodeToString(bytes)
        }

    fun decodeBase64(text: String): ByteArray =
        try {
            Base64.decode(text, Base64.NO_WRAP)
        } catch (_: Throwable) {
            java.util.Base64.getDecoder().decode(text)
        }

    // ---- Gemini Live API (BidiGenerateContent v1beta) ----

    fun buildGeminiLiveWsUrl(baseUrl: String): String {
        val host = runCatching { URI(baseUrl).host }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: "generativelanguage.googleapis.com"
        return "wss://$host/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent"
    }

    fun buildGeminiSetupJson(
        modelName: String,
        voiceName: String,
        systemPrompt: String,
        toolRegistry: AgentToolRegistry,
    ): JSONObject {
        val qualifiedModel = if (modelName.startsWith("models/")) modelName else "models/$modelName"
        return JSONObject().put(
            "setup",
            JSONObject().apply {
                put("model", qualifiedModel)
                put("generationConfig", JSONObject().apply {
                    put("responseModalities", JSONArray().put("AUDIO"))
                    put("speechConfig", JSONObject().apply {
                        put("voiceConfig", JSONObject().apply {
                            put("prebuiltVoiceConfig", JSONObject().put("voiceName", voiceName.ifBlank { "Fola" }))
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
                })
                put("tools", toolRegistry.geminiToolsArray())
                put("inputAudioTranscription", JSONObject())
                put("outputAudioTranscription", JSONObject())
            }
        )
    }

    fun buildGeminiAudioInputJson(pcm16kBytes: ByteArray): JSONObject =
        JSONObject().put(
            "realtimeInput",
            JSONObject().put(
                "audio",
                JSONObject().apply {
                    put("data", encodeBase64(pcm16kBytes))
                    put("mimeType", "audio/pcm;rate=16000")
                }
            )
        )

    fun buildGeminiTextInputJson(text: String): JSONObject =
        JSONObject().put(
            "realtimeInput",
            JSONObject().put("text", text)
        )

    fun buildGeminiToolResponseJson(callId: String, name: String, resultObj: JSONObject): JSONObject =
        JSONObject().put(
            "toolResponse",
            JSONObject().put(
                "functionResponses",
                JSONArray().put(
                    JSONObject().apply {
                        put("id", callId)
                        put("name", name)
                        put("response", resultObj)
                    }
                )
            )
        )

    data class GeminiParsedEvent(
        val setupComplete: Boolean = false,
        val audioChunks24k: List<ByteArray> = emptyList(),
        val inputTranscript: String? = null,
        val outputTranscript: String? = null,
        val interrupted: Boolean = false,
        val turnComplete: Boolean = false,
        val toolCalls: List<ProviderToolCall> = emptyList(),
    )

    fun parseGeminiServerEvent(rawJson: String): GeminiParsedEvent {
        val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return GeminiParsedEvent()
        if (root.has("setupComplete")) {
            return GeminiParsedEvent(setupComplete = true)
        }

        val audioChunks = mutableListOf<ByteArray>()
        var inputTranscript: String? = null
        var outputTranscript: String? = null
        var interrupted = false
        var turnComplete = false

        val sc = root.optJSONObject("serverContent")
        if (sc != null) {
            interrupted = sc.optBoolean("interrupted", false)
            turnComplete = sc.optBoolean("turnComplete", false)
            val inTr = sc.optJSONObject("inputTranscription")?.optString("text")
            if (!inTr.isNullOrBlank()) inputTranscript = inTr
            val outTr = sc.optJSONObject("outputTranscription")?.optString("text")
            if (!outTr.isNullOrBlank()) outputTranscript = outTr

            val parts = sc.optJSONObject("modelTurn")?.optJSONArray("parts")
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    val p = parts.optJSONObject(i) ?: continue
                    val inline = p.optJSONObject("inlineData") ?: continue
                    val data = inline.optString("data")
                    if (data.isNotBlank()) {
                        runCatching { decodeBase64(data) }.getOrNull()?.let { audioChunks.add(it) }
                    }
                }
            }
        }

        val calls = mutableListOf<ProviderToolCall>()
        val tcObj = root.optJSONObject("toolCall")
        val fcs = tcObj?.optJSONArray("functionCalls")
        if (fcs != null) {
            for (i in 0 until fcs.length()) {
                val fc = fcs.optJSONObject(i) ?: continue
                val name = fc.optString("name")
                if (name.isBlank()) continue
                calls.add(
                    ProviderToolCall(
                        id = fc.optString("id").ifBlank { "gl_${UUID.randomUUID().toString().take(8)}" },
                        name = name,
                        arguments = fc.optJSONObject("args") ?: JSONObject(),
                    )
                )
            }
        }

        return GeminiParsedEvent(
            audioChunks24k = audioChunks,
            inputTranscript = inputTranscript,
            outputTranscript = outputTranscript,
            interrupted = interrupted,
            turnComplete = turnComplete,
            toolCalls = calls,
        )
    }

    // ---- OpenAI Realtime API ----

    fun buildOpenAiRealtimeWsUrl(baseUrl: String, realtimeModel: String): String {
        val host = runCatching { URI(baseUrl).host }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: "api.openai.com"
        return "wss://$host/v1/realtime?model=${realtimeModel.trim()}"
    }

    fun buildOpenAiSessionUpdateJson(
        voiceName: String,
        systemPrompt: String,
        toolRegistry: AgentToolRegistry,
    ): JSONObject = JSONObject().apply {
        put("type", "session.update")
        put("session", JSONObject().apply {
            put("modalities", JSONArray().put("text").put("audio"))
            put("instructions", systemPrompt)
            put("voice", voiceName.ifBlank { "alloy" })
            put("input_audio_format", "pcm16")
            put("output_audio_format", "pcm16")
            put("input_audio_transcription", JSONObject().put("model", "whisper-1"))
            put("turn_detection", JSONObject().apply {
                put("type", "server_vad")
                put("threshold", 0.5)
                put("prefix_padding_ms", 300)
                put("silence_duration_ms", 550)
            })
            put("tools", toolRegistry.openAiRealtimeToolsArray())
            put("tool_choice", "auto")
        })
    }

    fun buildOpenAiAudioAppendJson(pcm24kBytes: ByteArray): JSONObject = JSONObject().apply {
        put("type", "input_audio_buffer.append")
        put("audio", encodeBase64(pcm24kBytes))
    }

    fun buildOpenAiTextItemJson(text: String): JSONObject = JSONObject().apply {
        put("type", "conversation.item.create")
        put("item", JSONObject().apply {
            put("type", "message")
            put("role", "user")
            put("content", JSONArray().put(JSONObject().put("type", "input_text").put("text", text)))
        })
    }

    fun buildOpenAiToolOutputJson(callId: String, outputJson: JSONObject): JSONObject = JSONObject().apply {
        put("type", "conversation.item.create")
        put("item", JSONObject().apply {
            put("type", "function_call_output")
            put("call_id", callId)
            put("output", outputJson.toString())
        })
    }

    fun buildOpenAiResponseCreateJson(): JSONObject = JSONObject().put("type", "response.create")
}

/**
 * Native real-time bidirectional voice + agentic tool-calling session for **Gemini Live API**
 * (`gemini-live-1` / `gemini-4-live`) over `BidiGenerateContent` WebSocket.
 */
class GeminiRealtimeSession(
    private val config: AiProviderConfig,
    private val threadId: String,
    private val systemPrompt: String,
    private val toolRegistry: AgentToolRegistry,
    private val orchestrator: HisabAgentOrchestrator,
    private val audioEngine: RealtimeAudioEngine,
    private val callbacks: RealtimeSessionCallbacks,
    private val okHttpClient: OkHttpClient = HisabAiHttp.sharedClient,
) : RealtimeVoiceSession {
    override val transportLabel: String = "Gemini Live · ${config.effectiveRealtimeModel}"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val closed = AtomicBoolean(false)
    private var webSocket: WebSocket? = null
    private val assistantTurnTranscript = StringBuilder()

    override fun start() {
        callbacks.onStatusChanged(RealtimeCallStatus.CONNECTING)
        val url = RealtimeProtocolCodec.buildGeminiLiveWsUrl(config.effectiveBaseUrl)
        val req = Request.Builder()
            .url(url)
            .header("x-goog-api-key", config.apiKey.trim())
            .build()

        webSocket = okHttpClient.newWebSocket(req, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val setup = RealtimeProtocolCodec.buildGeminiSetupJson(
                    modelName = config.effectiveRealtimeModel,
                    voiceName = config.effectiveVoice,
                    systemPrompt = systemPrompt,
                    toolRegistry = toolRegistry,
                )
                webSocket.send(setup.toString())
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleServerPayload(text)
            }

            override fun onMessage(webSocket: WebSocket, bytes: okio.ByteString) {
                handleServerPayload(bytes.utf8())
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (closed.get()) return
                val detail = response?.let { "HTTP ${it.code}: ${it.message}" } ?: (t.message ?: "Connection failed")
                val safeMsg = ApiKeySecurity.redactSecrets("Gemini Live error: $detail", listOf(config.apiKey))
                Log.w(TAG, safeMsg, t)
                callbacks.onError(safeMsg)
                close()
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(code, reason)
                if (!closed.get() && code != 1000) {
                    callbacks.onError("Live session ended ($code): ${reason.ifBlank { "Disconnected" }}")
                }
                close()
            }
        })
    }

    private fun handleServerPayload(rawText: String) {
        if (closed.get()) return
        val ev = RealtimeProtocolCodec.parseGeminiServerEvent(rawText)

        if (ev.setupComplete) {
            audioEngine.preparePlayback(24_000)
            val started = audioEngine.startCapture(
                sampleRateHz = 16_000,
                onPcmChunk = { pcm ->
                    if (!closed.get()) {
                        webSocket?.send(RealtimeProtocolCodec.buildGeminiAudioInputJson(pcm).toString())
                    }
                },
                onRmsAmplitude = { callbacks.onAmplitudeChanged(it) },
            )
            if (!started) {
                callbacks.onError("Could not start microphone capture. Check microphone permission.")
                close()
                return
            }
            callbacks.onStatusChanged(RealtimeCallStatus.LISTENING)
            return
        }

        if (ev.interrupted) {
            audioEngine.interruptPlayback()
            if (assistantTurnTranscript.isNotEmpty()) {
                callbacks.onAssistantTranscriptDelta("", isFinal = true)
                assistantTurnTranscript.clear()
            }
            callbacks.onStatusChanged(RealtimeCallStatus.LISTENING)
        }

        if (!ev.inputTranscript.isNullOrBlank()) {
            callbacks.onUserTranscript(ev.inputTranscript, isFinal = true)
        }

        if (ev.audioChunks24k.isNotEmpty()) {
            callbacks.onStatusChanged(RealtimeCallStatus.SPEAKING)
            for (chunk in ev.audioChunks24k) {
                audioEngine.enqueuePcmOutput(chunk)
            }
        }

        if (!ev.outputTranscript.isNullOrBlank()) {
            assistantTurnTranscript.append(ev.outputTranscript)
            callbacks.onAssistantTranscriptDelta(ev.outputTranscript, isFinal = false)
        }

        if (ev.turnComplete) {
            if (assistantTurnTranscript.isNotEmpty()) {
                callbacks.onAssistantTranscriptDelta("", isFinal = true)
                assistantTurnTranscript.clear()
            }
            callbacks.onStatusChanged(RealtimeCallStatus.LISTENING)
        }

        if (ev.toolCalls.isNotEmpty()) {
            scope.launch {
                for (call in ev.toolCalls) {
                    if (!isActive || closed.get()) break
                    callbacks.onToolActivity(call.name)
                    callbacks.onStatusChanged(RealtimeCallStatus.RUNNING_TOOL)
                    val (resJson, badge) = orchestrator.executeGuardedToolCall(
                        threadId = threadId,
                        provider = AiProviderId.GEMINI,
                        call = call,
                        fromRealtime = true,
                        requestApproval = { pending ->
                            callbacks.onStatusChanged(RealtimeCallStatus.AWAITING_APPROVAL)
                            callbacks.onApprovalRequired(pending)
                        },
                    )
                    callbacks.onToolCompleted(badge)
                    callbacks.onToolActivity(null)
                    if (!closed.get()) {
                        webSocket?.send(
                            RealtimeProtocolCodec.buildGeminiToolResponseJson(call.id, call.name, resJson).toString()
                        )
                    }
                }
                if (!closed.get()) callbacks.onStatusChanged(RealtimeCallStatus.THINKING)
            }
        }
    }

    override fun sendTextMidCall(text: String) {
        if (closed.get() || text.isBlank()) return
        callbacks.onUserTranscript(text.trim(), isFinal = true)
        webSocket?.send(RealtimeProtocolCodec.buildGeminiTextInputJson(text.trim()).toString())
        callbacks.onStatusChanged(RealtimeCallStatus.THINKING)
    }

    override fun setMuted(muted: Boolean) {
        audioEngine.setMuted(muted)
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        audioEngine.stopAll()
        runCatching { webSocket?.close(1000, "Client closed") }
        webSocket = null
        scope.cancel()
        callbacks.onStatusChanged(RealtimeCallStatus.IDLE)
        callbacks.onClosed()
    }
}

/**
 * Native real-time bidirectional voice + agentic tool-calling session for **OpenAI Realtime API**
 * (`gpt-realtime` / `gpt-4o-realtime-preview`) over WebSocket.
 */
class OpenAiRealtimeSession(
    private val config: AiProviderConfig,
    private val threadId: String,
    private val systemPrompt: String,
    private val toolRegistry: AgentToolRegistry,
    private val orchestrator: HisabAgentOrchestrator,
    private val audioEngine: RealtimeAudioEngine,
    private val callbacks: RealtimeSessionCallbacks,
    private val okHttpClient: OkHttpClient = HisabAiHttp.sharedClient,
) : RealtimeVoiceSession {
    override val transportLabel: String = "OpenAI Realtime · ${config.effectiveRealtimeModel}"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val closed = AtomicBoolean(false)
    private var webSocket: WebSocket? = null
    private val pendingCallNames = mutableMapOf<String, String>()

    override fun start() {
        callbacks.onStatusChanged(RealtimeCallStatus.CONNECTING)
        val url = RealtimeProtocolCodec.buildOpenAiRealtimeWsUrl(config.effectiveBaseUrl, config.effectiveRealtimeModel)
        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer ${config.apiKey.trim()}")
            .header("OpenAI-Beta", "realtime=v1")
            .build()

        webSocket = okHttpClient.newWebSocket(req, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val update = RealtimeProtocolCodec.buildOpenAiSessionUpdateJson(
                    voiceName = config.effectiveVoice,
                    systemPrompt = systemPrompt,
                    toolRegistry = toolRegistry,
                )
                webSocket.send(update.toString())
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleEvent(text)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (closed.get()) return
                val detail = response?.let { "HTTP ${it.code}: ${it.message}" } ?: (t.message ?: "Connection failed")
                val safeMsg = ApiKeySecurity.redactSecrets("OpenAI Realtime error: $detail", listOf(config.apiKey))
                callbacks.onError(safeMsg)
                close()
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(code, reason)
                if (!closed.get() && code != 1000) {
                    callbacks.onError("Realtime call closed ($code): ${reason.ifBlank { "Disconnected" }}")
                }
                close()
            }
        })
    }

    private fun handleEvent(rawText: String) {
        if (closed.get()) return
        val json = runCatching { JSONObject(rawText) }.getOrNull() ?: return
        when (json.optString("type")) {
            "session.created", "session.updated" -> {
                if (json.optString("type") == "session.updated") {
                    audioEngine.preparePlayback(24_000)
                    val started = audioEngine.startCapture(
                        sampleRateHz = 24_000,
                        onPcmChunk = { pcm ->
                            if (!closed.get()) {
                                webSocket?.send(RealtimeProtocolCodec.buildOpenAiAudioAppendJson(pcm).toString())
                            }
                        },
                        onRmsAmplitude = { callbacks.onAmplitudeChanged(it) },
                    )
                    if (!started) {
                        callbacks.onError("Could not start microphone capture. Check microphone permission.")
                        close()
                        return
                    }
                    callbacks.onStatusChanged(RealtimeCallStatus.LISTENING)
                }
            }
            "input_audio_buffer.speech_started" -> {
                audioEngine.interruptPlayback()
                callbacks.onStatusChanged(RealtimeCallStatus.LISTENING)
            }
            "input_audio_buffer.speech_stopped" -> {
                callbacks.onStatusChanged(RealtimeCallStatus.THINKING)
            }
            "conversation.item.input_audio_transcription.completed" -> {
                val tr = json.optString("transcript").trim()
                if (tr.isNotBlank()) callbacks.onUserTranscript(tr, isFinal = true)
            }
            "response.audio.delta" -> {
                val deltaB64 = json.optString("delta")
                if (deltaB64.isNotBlank()) {
                    callbacks.onStatusChanged(RealtimeCallStatus.SPEAKING)
                    runCatching { RealtimeProtocolCodec.decodeBase64(deltaB64) }.getOrNull()?.let {
                        audioEngine.enqueuePcmOutput(it)
                    }
                }
            }
            "response.audio_transcript.delta" -> {
                val d = json.optString("delta")
                if (d.isNotEmpty()) callbacks.onAssistantTranscriptDelta(d, isFinal = false)
            }
            "response.audio_transcript.done" -> {
                callbacks.onAssistantTranscriptDelta("", isFinal = true)
            }
            "response.output_item.added" -> {
                val item = json.optJSONObject("item")
                if (item?.optString("type") == "function_call") {
                    val callId = item.optString("call_id")
                    val name = item.optString("name")
                    if (callId.isNotBlank() && name.isNotBlank()) {
                        pendingCallNames[callId] = name
                    }
                }
            }
            "response.function_call_arguments.done" -> {
                val callId = json.optString("call_id")
                val name = json.optString("name").ifBlank { pendingCallNames.remove(callId).orEmpty() }
                val argsRaw = json.optString("arguments", "{}")
                val argsObj = runCatching { JSONObject(argsRaw) }.getOrElse { JSONObject() }
                if (callId.isNotBlank() && name.isNotBlank()) {
                    scope.launch {
                        callbacks.onToolActivity(name)
                        callbacks.onStatusChanged(RealtimeCallStatus.RUNNING_TOOL)
                        val (resJson, badge) = orchestrator.executeGuardedToolCall(
                            threadId = threadId,
                            provider = AiProviderId.OPENAI,
                            call = ProviderToolCall(callId, name, argsObj),
                            fromRealtime = true,
                            requestApproval = { pending ->
                                callbacks.onStatusChanged(RealtimeCallStatus.AWAITING_APPROVAL)
                                callbacks.onApprovalRequired(pending)
                            },
                        )
                        callbacks.onToolCompleted(badge)
                        callbacks.onToolActivity(null)
                        if (!closed.get()) {
                            webSocket?.send(RealtimeProtocolCodec.buildOpenAiToolOutputJson(callId, resJson).toString())
                            webSocket?.send(RealtimeProtocolCodec.buildOpenAiResponseCreateJson().toString())
                            callbacks.onStatusChanged(RealtimeCallStatus.THINKING)
                        }
                    }
                }
            }
            "response.done" -> {
                if (!closed.get()) callbacks.onStatusChanged(RealtimeCallStatus.LISTENING)
            }
            "error" -> {
                val msg = json.optJSONObject("error")?.optString("message").orEmpty().ifBlank { "Realtime error" }
                callbacks.onError(ApiKeySecurity.redactSecrets(msg, listOf(config.apiKey)))
            }
        }
    }

    override fun sendTextMidCall(text: String) {
        if (closed.get() || text.isBlank()) return
        callbacks.onUserTranscript(text.trim(), isFinal = true)
        webSocket?.send(RealtimeProtocolCodec.buildOpenAiTextItemJson(text.trim()).toString())
        webSocket?.send(RealtimeProtocolCodec.buildOpenAiResponseCreateJson().toString())
        callbacks.onStatusChanged(RealtimeCallStatus.THINKING)
    }

    override fun setMuted(muted: Boolean) {
        audioEngine.setMuted(muted)
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        audioEngine.stopAll()
        runCatching { webSocket?.close(1000, "Client closed") }
        webSocket = null
        scope.cancel()
        callbacks.onStatusChanged(RealtimeCallStatus.IDLE)
        callbacks.onClosed()
    }
}

/**
 * Hands-free continuous live voice session for **OpenRouter** (which uses HTTP Chat Completions
 * rather than native audio WebSockets): runs an automatic STT -> Streaming Agentic Tool Loop -> TTS cycle.
 */
class OpenRouterLiveLoopSession(
    private val config: AiProviderConfig,
    private val threadId: String,
    private val languageProvider: () -> AppLanguage,
    private val orchestrator: HisabAgentOrchestrator,
    private val speechController: VoiceSpeechController,
    private val callbacks: RealtimeSessionCallbacks,
) : RealtimeVoiceSession {
    override val transportLabel: String = "OpenRouter Live Loop · ${config.effectiveChatModel}"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val closed = AtomicBoolean(false)
    private val muted = AtomicBoolean(false)
    private var activeTurnJob: Job? = null

    override fun start() {
        callbacks.onStatusChanged(RealtimeCallStatus.LISTENING)
        beginListeningCycle()
    }

    private fun beginListeningCycle() {
        if (closed.get() || muted.get()) return
        callbacks.onStatusChanged(RealtimeCallStatus.LISTENING)
        speechController.startListening(
            language = languageProvider(),
            onPartial = { partial -> callbacks.onUserTranscript(partial, isFinal = false) },
            onFinal = { spoken ->
                if (!closed.get()) {
                    callbacks.onUserTranscript(spoken, isFinal = true)
                    processSpokenTurn(spoken)
                }
            },
            onRmsAmplitude = { callbacks.onAmplitudeChanged(it) },
            onError = { err ->
                if (closed.get()) return@startListening
                if (err == "NO_MATCH" || err == "SPEECH_TIMEOUT") {
                    scope.launch {
                        delay(450L)
                        if (!closed.get() && !muted.get() && activeTurnJob?.isActive != true) {
                            beginListeningCycle()
                        }
                    }
                } else {
                    callbacks.onError(err)
                }
            },
        )
    }

    private fun processSpokenTurn(userText: String) {
        activeTurnJob?.cancel()
        activeTurnJob = scope.launch(Dispatchers.IO) {
            callbacks.onStatusChanged(RealtimeCallStatus.THINKING)
            try {
                val res = orchestrator.runAgentTurn(
                    threadId = threadId,
                    userText = userText,
                    modality = "REALTIME_AUDIO",
                    isVoiceStyle = true,
                    listener = object : HisabAgentOrchestrator.TurnListener {
                        override fun onStreamingDelta(accumulatedText: String) {
                            // Stream final reply cleanly at turn end for speech synthesis
                        }

                        override fun onToolActivity(toolName: String?) {
                            callbacks.onToolActivity(toolName)
                            if (toolName != null) callbacks.onStatusChanged(RealtimeCallStatus.RUNNING_TOOL)
                        }

                        override suspend fun requestUserApproval(pending: PendingToolApproval): Boolean {
                            callbacks.onStatusChanged(RealtimeCallStatus.AWAITING_APPROVAL)
                            return callbacks.onApprovalRequired(pending.copy(fromRealtime = true))
                        }
                    },
                )
                res.executedBadges.forEach { callbacks.onToolCompleted(it) }
                val reply = res.assistantMessage.content
                callbacks.onAssistantTranscriptDelta(reply, isFinal = true)
                if (!closed.get()) {
                    callbacks.onStatusChanged(RealtimeCallStatus.SPEAKING)
                    speechController.speak(reply, languageProvider()) {
                        if (!closed.get() && !muted.get()) {
                            beginListeningCycle()
                        } else if (!closed.get()) {
                            callbacks.onStatusChanged(RealtimeCallStatus.LISTENING)
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                callbacks.onError(ApiKeySecurity.redactSecrets(e.message ?: "Voice loop error", listOf(config.apiKey)))
                delay(1200L)
                if (!closed.get() && !muted.get()) beginListeningCycle()
            }
        }
    }

    override fun sendTextMidCall(text: String) {
        if (closed.get() || text.isBlank()) return
        speechController.stopListening()
        speechController.stopSpeaking()
        callbacks.onUserTranscript(text.trim(), isFinal = true)
        processSpokenTurn(text.trim())
    }

    override fun setMuted(muted: Boolean) {
        this.muted.set(muted)
        if (muted) {
            speechController.stopListening()
        } else if (!closed.get() && activeTurnJob?.isActive != true) {
            beginListeningCycle()
        }
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        activeTurnJob?.cancel()
        speechController.stopListening()
        speechController.stopSpeaking()
        scope.cancel()
        callbacks.onStatusChanged(RealtimeCallStatus.IDLE)
        callbacks.onClosed()
    }
}
