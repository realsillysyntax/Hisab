package com.example.ai.voice

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

private const val TAG = "RealtimeAudioEngine"

/**
 * Low-latency bidirectional PCM16 mono audio engine for real-time voice sessions:
 * - Captures microphone audio via [AudioRecord] with VOICE_COMMUNICATION AEC + NoiseSuppressor
 * - Plays streamed 24 kHz PCM16 audio via [AudioTrack] with zero-lag barge-in flush
 */
class RealtimeAudioEngine(
    private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val muted = AtomicBoolean(false)

    private var audioRecord: AudioRecord? = null
    private var echoCanceler: AcousticEchoCanceler? = null
    private var noiseSuppressor: NoiseSuppressor? = null
    private var captureJob: Job? = null

    private var audioTrack: AudioTrack? = null
    private var playbackChannel: Channel<ByteArray>? = null
    private var playbackJob: Job? = null

    private var previousAudioMode: Int? = null
    private var previousSpeakerphone: Boolean? = null

    fun setMuted(isMuted: Boolean) {
        muted.set(isMuted)
    }

    fun isMuted(): Boolean = muted.get()

    private fun configureCommunicationAudioMode() {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (previousAudioMode == null) {
                previousAudioMode = am.mode
                @Suppress("DEPRECATION")
                previousSpeakerphone = am.isSpeakerphoneOn
            }
            am.mode = AudioManager.MODE_IN_COMMUNICATION
            @Suppress("DEPRECATION")
            am.isSpeakerphoneOn = true
        }.onFailure { Log.w(TAG, "Unable to set communication audio mode", it) }
    }

    private fun restoreAudioMode() {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            previousAudioMode?.let { am.mode = it }
            @Suppress("DEPRECATION")
            previousSpeakerphone?.let { am.isSpeakerphoneOn = it }
            previousAudioMode = null
            previousSpeakerphone = null
        }
    }

    @SuppressLint("MissingPermission")
    fun startCapture(
        sampleRateHz: Int,
        onPcmChunk: (ByteArray) -> Unit,
        onRmsAmplitude: (Float) -> Unit,
    ): Boolean {
        stopCapture()
        configureCommunicationAudioMode()

        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val minBuf = AudioRecord.getMinBufferSize(sampleRateHz, channelConfig, encoding)
        if (minBuf <= 0) {
            Log.e(TAG, "Invalid AudioRecord minBufferSize=$minBuf for rate=$sampleRateHz")
            return false
        }
        // 100 ms frame size: sampleRate * 2 bytes/sample / 10
        val chunkBytes = (sampleRateHz * 2) / 10
        val bufferSize = maxOf(minBuf * 2, chunkBytes * 4)

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                sampleRateHz,
                channelConfig,
                encoding,
                bufferSize,
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "RECORD_AUDIO permission missing", e)
            return false
        } catch (e: Exception) {
            Log.e(TAG, "AudioRecord creation failed", e)
            return false
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return false
        }

        audioRecord = recorder
        val sessionId = recorder.audioSessionId
        runCatching {
            if (AcousticEchoCanceler.isAvailable()) {
                echoCanceler = AcousticEchoCanceler.create(sessionId)?.apply { enabled = true }
            }
        }
        runCatching {
            if (NoiseSuppressor.isAvailable()) {
                noiseSuppressor = NoiseSuppressor.create(sessionId)?.apply { enabled = true }
            }
        }

        recorder.startRecording()
        captureJob = scope.launch {
            val buf = ByteArray(chunkBytes)
            while (isActive) {
                val read = runCatching { recorder.read(buf, 0, buf.size) }.getOrDefault(-1)
                if (read > 0) {
                    if (muted.get()) {
                        onRmsAmplitude(0f)
                        continue
                    }
                    val copy = buf.copyOf(read)
                    onRmsAmplitude(computeNormalizedRms(copy))
                    onPcmChunk(copy)
                } else if (read < 0) {
                    break
                }
            }
        }
        return true
    }

    fun preparePlayback(sampleRateHz: Int = 24_000) {
        stopPlayback()
        configureCommunicationAudioMode()

        val channelMask = AudioFormat.CHANNEL_OUT_MONO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val minBuf = AudioTrack.getMinBufferSize(sampleRateHz, channelMask, encoding).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRateHz)
                    .setEncoding(encoding)
                    .setChannelMask(channelMask)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        track.play()
        audioTrack = track
        val ch = Channel<ByteArray>(capacity = 256)
        playbackChannel = ch
        playbackJob = scope.launch {
            for (pcm in ch) {
                if (!isActive) break
                runCatching {
                    track.write(pcm, 0, pcm.size)
                }
            }
        }
    }

    fun enqueuePcmOutput(pcmBytes: ByteArray) {
        // Filter tiny leading zero-byte PCM artifacts (Gemini Live API best practice)
        if (pcmBytes.isEmpty()) return
        if (pcmBytes.size <= 4 && pcmBytes.all { it.toInt() == 0 }) return
        playbackChannel?.trySend(pcmBytes)
    }

    /**
     * Immediately halts and flushes queued AI audio for responsive human barge-in.
     */
    fun interruptPlayback() {
        val ch = playbackChannel
        if (ch != null) {
            while (ch.tryReceive().isSuccess) {
                // drain queued PCM chunks
            }
        }
        runCatching {
            audioTrack?.let { track ->
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                    track.play()
                }
            }
        }
    }

    fun stopCapture() {
        captureJob?.cancel()
        captureJob = null
        runCatching { echoCanceler?.release() }
        echoCanceler = null
        runCatching { noiseSuppressor?.release() }
        noiseSuppressor = null
        runCatching {
            audioRecord?.let { rec ->
                if (rec.recordingState == AudioRecord.RECORDSTATE_RECORDING) rec.stop()
                rec.release()
            }
        }
        audioRecord = null
    }

    fun stopPlayback() {
        playbackChannel?.close()
        playbackChannel = null
        playbackJob?.cancel()
        playbackJob = null
        runCatching {
            audioTrack?.let { track ->
                track.pause()
                track.flush()
                track.stop()
                track.release()
            }
        }
        audioTrack = null
    }

    fun stopAll() {
        stopCapture()
        stopPlayback()
        restoreAudioMode()
    }

    fun release() {
        stopAll()
        scope.cancel()
    }

    companion object {
        fun computeNormalizedRms(pcm16Le: ByteArray): Float {
            if (pcm16Le.size < 2) return 0f
            var sumSq = 0.0
            val samples = pcm16Le.size / 2
            var i = 0
            while (i + 1 < pcm16Le.size) {
                val lo = pcm16Le[i].toInt() and 0xFF
                val hi = pcm16Le[i + 1].toInt()
                val sample = ((hi shl 8) or lo).toShort().toDouble()
                sumSq += sample * sample
                i += 2
            }
            val rms = sqrt(sumSq / samples.coerceAtLeast(1))
            return (rms / 12000.0).toFloat().coerceIn(0f, 1f)
        }
    }
}
