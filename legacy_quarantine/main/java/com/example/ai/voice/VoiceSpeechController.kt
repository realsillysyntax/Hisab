package com.example.ai.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.i18n.AppLanguage
import java.util.Locale
import java.util.UUID

private const val TAG = "VoiceSpeechController"

/**
 * Bilingual (English + Bangladeshi Bengali) on-device Speech-to-Text and Text-to-Speech
 * controller used by Voice Chat mode and OpenRouter's hands-free real-time voice loop.
 */
class VoiceSpeechController(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    @Volatile private var ttsReady = false
    private var pendingUtterance: Pair<String, (() -> Unit)?>? = null
    private var onSpeakComplete: (() -> Unit)? = null
    private var onSpeakingChanged: ((Boolean) -> Unit)? = null

    init {
        mainHandler.post {
            runCatching {
                tts = TextToSpeech(appContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        ttsReady = true
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                mainHandler.post { onSpeakingChanged?.invoke(true) }
                            }

                            override fun onDone(utteranceId: String?) {
                                mainHandler.post {
                                    onSpeakingChanged?.invoke(false)
                                    val cb = onSpeakComplete
                                    onSpeakComplete = null
                                    cb?.invoke()
                                }
                            }

                            @Deprecated("Deprecated in Android SDK")
                            override fun onError(utteranceId: String?) {
                                mainHandler.post {
                                    onSpeakingChanged?.invoke(false)
                                    val cb = onSpeakComplete
                                    onSpeakComplete = null
                                    cb?.invoke()
                                }
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                mainHandler.post {
                                    onSpeakingChanged?.invoke(false)
                                    val cb = onSpeakComplete
                                    onSpeakComplete = null
                                    cb?.invoke()
                                }
                            }
                        })
                        pendingUtterance?.let { (text, cb) ->
                            pendingUtterance = null
                            speak(text, AppLanguage.EN, cb)
                        }
                    }
                }
            }.onFailure { Log.w(TAG, "TTS initialization failed", it) }
        }
    }

    fun setSpeakingStateListener(listener: (Boolean) -> Unit) {
        onSpeakingChanged = listener
    }

    fun startListening(
        language: AppLanguage,
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onRmsAmplitude: (Float) -> Unit,
        onError: (String) -> Unit,
    ) {
        mainHandler.post {
            stopSpeaking()
            stopListeningInternal()

            if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
                onError("Speech recognition service is not available on this device.")
                return@post
            }

            val recognizer = runCatching { SpeechRecognizer.createSpeechRecognizer(appContext) }.getOrNull()
            if (recognizer == null) {
                onError("Unable to initialize speech recognizer.")
                return@post
            }
            speechRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    onRmsAmplitude(normalized)
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    onRmsAmplitude(0f)
                }

                override fun onError(error: Int) {
                    onRmsAmplitude(0f)
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network speech error"
                        SpeechRecognizer.ERROR_NO_MATCH -> "NO_MATCH"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "SPEECH_TIMEOUT"
                        else -> "Speech recognizer error ($error)"
                    }
                    onError(msg)
                }

                override fun onResults(results: Bundle?) {
                    onRmsAmplitude(0f)
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty().trim()
                    if (text.isNotBlank()) onFinal(text) else onError("NO_MATCH")
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (partial.isNotBlank()) onPartial(partial)
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val localeTag = if (language == AppLanguage.BN) "bn-BD" else "en-US"
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            runCatching { recognizer.startListening(intent) }.onFailure {
                onError(it.localizedMessage ?: "Failed to start microphone listening")
            }
        }
    }

    fun stopListening() {
        mainHandler.post { stopListeningInternal() }
    }

    private fun stopListeningInternal() {
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    fun speak(
        rawText: String,
        fallbackLanguage: AppLanguage,
        onDone: (() -> Unit)? = null,
    ) {
        val clean = sanitizeForSpeech(rawText)
        if (clean.isBlank()) {
            onDone?.invoke()
            return
        }
        mainHandler.post {
            val engine = tts
            if (!ttsReady || engine == null) {
                pendingUtterance = clean to onDone
                return@post
            }
            val hasBangla = clean.any { it.code in 0x0980..0x09FF }
            val locale = if (hasBangla || fallbackLanguage == AppLanguage.BN) {
                Locale.forLanguageTag("bn-BD")
            } else {
                Locale.US
            }
            val langRes = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                runCatching { engine.setLanguage(Locale.US) }
            }
            onSpeakComplete = onDone
            val utteranceId = "hisab_tts_${UUID.randomUUID().toString().take(8)}"
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    fun stopSpeaking() {
        mainHandler.post {
            onSpeakComplete = null
            runCatching { tts?.stop() }
            onSpeakingChanged?.invoke(false)
        }
    }

    fun release() {
        mainHandler.post {
            stopListeningInternal()
            onSpeakComplete = null
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
            tts = null
            ttsReady = false
        }
    }

    companion object {
        fun sanitizeForSpeech(raw: String): String =
            raw.replace(Regex("""```[\s\S]*?```"""), " ")
                .replace(Regex("""[*_`#~>\[\]]"""), "")
                .replace(Regex("""\s+"""), " ")
                .trim()
                .take(1200)
    }
}
