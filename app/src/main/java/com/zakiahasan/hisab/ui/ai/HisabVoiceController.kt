package com.zakiahasan.hisab.ui.ai

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.zakiahasan.hisab.i18n.AiAgentStrings
import com.zakiahasan.hisab.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

enum class VoiceState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING,
    ERROR,
}

data class VoiceUiSnapshot(
    val state: VoiceState = VoiceState.IDLE,
    val partialTranscript: String = "",
    val rmsNormalized: Float = 0f,
    val isMuted: Boolean = false,
    val errorMessage: String? = null,
    val recognizerAvailable: Boolean = true,
)

/**
 * Real Android SpeechRecognizer + TextToSpeech controller for Hisab AI.
 * Does not simulate speech or transcripts when unavailable; reports clear errors instead.
 */
class HisabVoiceController(
    private val context: Context,
    private val onFinalTranscript: (String) -> Unit,
) {
    private val tag = "HisabVoiceController"
    private val mainHandler = Handler(Looper.getMainLooper())
    private val _state = MutableStateFlow(
        VoiceUiSnapshot(recognizerAvailable = runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false))
    )
    val state: StateFlow<VoiceUiSnapshot> = _state.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var ttsInitializing = false
    private var released = false
    private var sessionActive = false
    private var pendingSpeakText: String? = null
    private var pendingStartRunnable: Runnable? = null
    private var currentLanguage: AppLanguage = AppLanguage.EN
    private var activeStrings: AiAgentStrings? = null

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post { if (!released) block() }
        }
    }

    private fun destroyRecognizer() {
        runCatching { speechRecognizer?.cancel() }
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
        sessionActive = false
    }

    private fun clearPendingStart() {
        pendingStartRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingStartRunnable = null
    }

    private fun ensureRecognizer(): SpeechRecognizer? {
        if (speechRecognizer != null) return speechRecognizer
        if (!runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)) {
            _state.value = _state.value.copy(recognizerAvailable = false)
            return null
        }
        return runCatching {
            SpeechRecognizer.createSpeechRecognizer(context.applicationContext).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        if (released) return
                        sessionActive = true
                        _state.value = _state.value.copy(
                            state = VoiceState.LISTENING,
                            partialTranscript = "",
                            errorMessage = null,
                        )
                    }

                    override fun onBeginningOfSpeech() {
                        if (released) return
                        sessionActive = true
                        _state.value = _state.value.copy(state = VoiceState.LISTENING, errorMessage = null)
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        if (released) return
                        val norm = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                        _state.value = _state.value.copy(rmsNormalized = norm)
                    }

                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        if (released) return
                        _state.value = _state.value.copy(state = VoiceState.PROCESSING, rmsNormalized = 0f)
                    }

                    override fun onError(error: Int) {
                        if (released) return
                        sessionActive = false
                        val mapped = errorMessageForCode(error)
                        Log.w(tag, "SpeechRecognizer error=$error")
                        // Recreate recognizer after busy/client/audio failures so subsequent taps recover cleanly.
                        if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                            error == SpeechRecognizer.ERROR_CLIENT ||
                            error == SpeechRecognizer.ERROR_AUDIO
                        ) {
                            destroyRecognizer()
                        }
                        _state.value = _state.value.copy(
                            state = VoiceState.ERROR,
                            rmsNormalized = 0f,
                            errorMessage = mapped,
                        )
                    }

                    override fun onResults(results: Bundle?) {
                        if (released) return
                        sessionActive = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()?.trim().orEmpty()
                        if (text.isEmpty()) {
                            _state.value = _state.value.copy(
                                state = VoiceState.ERROR,
                                partialTranscript = "",
                                rmsNormalized = 0f,
                                errorMessage = activeStrings?.voiceNoMatchError
                                    ?: "Didn't catch that clearly. Please try again.",
                            )
                            return
                        }
                        _state.value = _state.value.copy(
                            state = VoiceState.IDLE,
                            partialTranscript = text,
                            rmsNormalized = 0f,
                            errorMessage = null,
                        )
                        onFinalTranscript(text)
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        if (released) return
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val partial = matches?.firstOrNull()?.trim().orEmpty()
                        if (partial.isNotEmpty()) {
                            _state.value = _state.value.copy(partialTranscript = partial)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })
            }
        }.onFailure {
            Log.e(tag, "Failed to create SpeechRecognizer", it)
            _state.value = _state.value.copy(recognizerAvailable = false)
        }.getOrNull().also { speechRecognizer = it }
    }

    private fun errorMessageForCode(code: Int): String {
        val s = activeStrings
        return when (code) {
            SpeechRecognizer.ERROR_NO_MATCH,
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
            -> s?.voiceNoMatchError ?: "Didn't catch that clearly. Please try again."
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
            -> s?.voiceNetworkError ?: "Voice recognition needs an internet connection."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS,
            SpeechRecognizer.ERROR_AUDIO,
            -> s?.voiceAudioError ?: "Could not access microphone audio."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> s?.voiceAudioError
                ?: "Microphone is busy. Please try again in a moment."
            else -> s?.voiceUnavailableError ?: "Speech recognition unavailable right now."
        }
    }

    private fun ensureTts() {
        if (tts != null || ttsInitializing || released) return
        ttsInitializing = true
        tts = runCatching {
            TextToSpeech(context.applicationContext) { status ->
                ttsInitializing = false
                if (released) return@TextToSpeech
                ttsReady = (status == TextToSpeech.SUCCESS)
                if (!ttsReady) {
                    Log.w(tag, "TextToSpeech initialization returned status=$status")
                    pendingSpeakText = null
                    if (_state.value.state == VoiceState.SPEAKING) {
                        _state.value = _state.value.copy(state = VoiceState.IDLE)
                    }
                    return@TextToSpeech
                }
                runCatching {
                    tts?.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                }
                applyTtsLocale(currentLanguage)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        if (released) return
                        _state.value = _state.value.copy(state = VoiceState.SPEAKING, errorMessage = null)
                    }

                    override fun onDone(utteranceId: String?) {
                        if (released) return
                        if (_state.value.state == VoiceState.SPEAKING) {
                            _state.value = _state.value.copy(state = VoiceState.IDLE)
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (released) return
                        if (_state.value.state == VoiceState.SPEAKING) {
                            _state.value = _state.value.copy(state = VoiceState.IDLE)
                        }
                    }
                })
                val queued = pendingSpeakText
                pendingSpeakText = null
                if (!queued.isNullOrBlank() && !_state.value.isMuted) {
                    runCatching {
                        val result = tts?.speak(queued, TextToSpeech.QUEUE_FLUSH, null, "hisab_ai_${UUID.randomUUID()}")
                        if (result == TextToSpeech.ERROR) {
                            Log.w(tag, "Queued tts.speak returned ERROR")
                            if (_state.value.state == VoiceState.SPEAKING) {
                                _state.value = _state.value.copy(state = VoiceState.IDLE)
                            }
                        }
                    }.onFailure {
                        Log.w(tag, "Queued tts.speak failed", it)
                    }
                }
            }
        }.onFailure {
            ttsInitializing = false
            Log.w(tag, "TextToSpeech init failed", it)
        }.getOrNull()
    }

    private fun applyTtsLocale(language: AppLanguage) {
        val locale = if (language == AppLanguage.BN) Locale.forLanguageTag("bn-BD") else Locale.US
        val res = runCatching { tts?.setLanguage(locale) }.getOrNull()
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            runCatching { tts?.setLanguage(Locale.US) }
        }
    }

    fun startListening(language: AppLanguage, strings: AiAgentStrings): Boolean {
        if (released) return false
        currentLanguage = language
        activeStrings = strings
        clearPendingStart()
        stopSpeaking()

        // Guard against duplicate overlapping start calls while already actively listening.
        if (sessionActive && _state.value.state == VoiceState.LISTENING) {
            return true
        }

        val available = runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)
        if (!available) {
            _state.value = _state.value.copy(
                state = VoiceState.ERROR,
                recognizerAvailable = false,
                errorMessage = strings.voiceUnavailableError,
            )
            return false
        }

        val localeTag = if (language == AppLanguage.BN) "bn-BD" else "en-US"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        }

        val wasActive = sessionActive
        if (wasActive) {
            runCatching { speechRecognizer?.cancel() }
            sessionActive = false
        }

        val startTask = Runnable {
            if (released) return@Runnable
            val recognizer = ensureRecognizer()
            if (recognizer == null) {
                _state.value = _state.value.copy(
                    state = VoiceState.ERROR,
                    recognizerAvailable = false,
                    errorMessage = strings.voiceUnavailableError,
                )
                return@Runnable
            }
            runCatching {
                recognizer.startListening(intent)
                sessionActive = true
                _state.value = _state.value.copy(
                    state = VoiceState.LISTENING,
                    recognizerAvailable = true,
                    partialTranscript = "",
                    errorMessage = null,
                )
            }.onFailure {
                sessionActive = false
                Log.w(tag, "startListening failed", it)
                destroyRecognizer()
                _state.value = _state.value.copy(
                    state = VoiceState.ERROR,
                    errorMessage = strings.voiceAudioError,
                )
            }
        }

        if (wasActive) {
            // Brief gap avoids ERROR_RECOGNIZER_BUSY on Samsung/Xiaomi/MIUI after cancel().
            pendingStartRunnable = startTask
            mainHandler.postDelayed(startTask, 120L)
        } else {
            runOnMain { startTask.run() }
        }
        return true
    }

    fun stopListening() {
        clearPendingStart()
        runOnMain {
            runCatching { speechRecognizer?.stopListening() }
            sessionActive = false
            if (_state.value.state == VoiceState.LISTENING) {
                _state.value = _state.value.copy(state = VoiceState.PROCESSING, rmsNormalized = 0f)
            }
        }
    }

    fun cancelListening() {
        clearPendingStart()
        runOnMain {
            runCatching { speechRecognizer?.cancel() }
            sessionActive = false
            _state.value = _state.value.copy(
                state = VoiceState.IDLE,
                rmsNormalized = 0f,
                partialTranscript = "",
                errorMessage = null,
            )
        }
    }

    fun speak(text: String, language: AppLanguage) {
        if (released) return
        currentLanguage = language
        if (_state.value.isMuted) {
            pendingSpeakText = null
            return
        }
        val clean = text.trim().take(600)
        if (clean.isEmpty()) return
        ensureTts()
        if (!ttsReady) {
            pendingSpeakText = clean
            return
        }
        applyTtsLocale(language)
        runCatching {
            val result = tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "hisab_ai_${UUID.randomUUID()}")
            if (result == TextToSpeech.ERROR) {
                Log.w(tag, "tts.speak returned ERROR")
                if (_state.value.state == VoiceState.SPEAKING) {
                    _state.value = _state.value.copy(state = VoiceState.IDLE)
                }
            }
        }.onFailure {
            Log.w(tag, "tts.speak failed", it)
        }
    }

    fun stopSpeaking() {
        pendingSpeakText = null
        runCatching { tts?.stop() }
        if (_state.value.state == VoiceState.SPEAKING) {
            _state.value = _state.value.copy(state = VoiceState.IDLE)
        }
    }

    fun toggleMute() {
        val next = !_state.value.isMuted
        _state.value = _state.value.copy(isMuted = next)
        if (next) stopSpeaking()
    }

    fun markProcessing() {
        stopSpeaking()
        _state.value = _state.value.copy(state = VoiceState.PROCESSING, errorMessage = null)
    }

    fun markIdle() {
        if (_state.value.state != VoiceState.SPEAKING && _state.value.state != VoiceState.LISTENING) {
            _state.value = _state.value.copy(state = VoiceState.IDLE, rmsNormalized = 0f)
        }
    }

    fun markError(message: String) {
        clearPendingStart()
        sessionActive = false
        _state.value = _state.value.copy(
            state = VoiceState.ERROR,
            rmsNormalized = 0f,
            errorMessage = message,
        )
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null, state = VoiceState.IDLE)
    }

    fun release() {
        released = true
        clearPendingStart()
        pendingSpeakText = null
        destroyRecognizer()
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
        ttsInitializing = false
    }
}
