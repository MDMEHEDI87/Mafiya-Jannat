package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.ProposalChoice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight native PCM audio synthesizer using Android AudioTrack.
 * OFF by default; initializes lazily only after explicit user opt-in.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var ambientJob: Job? = null
    private var ambientTrack: AudioTrack? = null

    @Volatile
    private var isUserEnabled: Boolean = false

    @Volatile
    private var isForegrounded: Boolean = true

    private val sampleRate = 22050

    fun setEnabled(enabled: Boolean) {
        isUserEnabled = enabled
        if (enabled && isForegrounded) {
            startAmbientLoop()
        } else {
            stopAmbientLoop()
        }
    }

    fun onForegroundChanged(inForeground: Boolean) {
        isForegrounded = inForeground
        if (inForeground && isUserEnabled) {
            startAmbientLoop()
        } else {
            stopAmbientLoop()
        }
    }

    fun playGentleTap() {
        if (!canPlay()) return
        playToneSequence(
            notes = listOf(587.33 to 0.0f),
            durationSeconds = 0.16f,
            volume = 0.14f,
            decayRate = 18f,
        )
    }

    fun playSparkle() {
        if (!canPlay()) return
        playToneSequence(
            notes = listOf(1046.50 to 0.0f, 1318.51 to 0.055f),
            durationSeconds = 0.24f,
            volume = 0.08f,
            decayRate = 14f,
        )
    }

    fun playTransitionChime() {
        if (!canPlay()) return
        playToneSequence(
            notes = listOf(523.25 to 0.0f, 659.25 to 0.09f, 783.99 to 0.18f),
            durationSeconds = 0.55f,
            volume = 0.13f,
            decayRate = 6.5f,
        )
    }

    fun playQuestionReveal() {
        if (!canPlay()) return
        playToneSequence(
            notes = listOf(440.00 to 0.0f, 554.37 to 0.14f, 659.25 to 0.28f, 880.00 to 0.44f),
            durationSeconds = 1.05f,
            volume = 0.15f,
            decayRate = 3.8f,
        )
    }

    fun playEndingChime(choice: ProposalChoice) {
        if (!canPlay()) return
        val notes = when (choice) {
            ProposalChoice.YES -> listOf(
                523.25 to 0.0f,
                659.25 to 0.14f,
                783.99 to 0.28f,
                987.77 to 0.44f,
                1046.50 to 0.62f,
            )
            ProposalChoice.NO -> listOf(
                392.00 to 0.0f,
                440.00 to 0.20f,
                493.88 to 0.42f,
            )
            ProposalChoice.MORE_TIME, ProposalChoice.NONE -> listOf(
                440.00 to 0.0f,
                523.25 to 0.18f,
                659.25 to 0.36f,
            )
        }
        playToneSequence(
            notes = notes,
            durationSeconds = 1.3f,
            volume = 0.15f,
            decayRate = 3.0f,
        )
    }

    fun release() {
        isUserEnabled = false
        stopAmbientLoop()
        scope.cancel()
    }

    private fun canPlay(): Boolean = isUserEnabled && isForegrounded

    private fun startAmbientLoop() {
        if (ambientJob?.isActive == true) return
        ambientJob = scope.launch {
            val loopSeconds = 4
            val totalSamples = sampleRate * loopSeconds
            val buffer = ShortArray(totalSamples)
            // Soft midnight pad chord: D3 + A3 + E4 + F#4 with gentle breathing envelope
            val freqs = doubleArrayOf(146.83, 220.00, 329.63, 369.99)
            val weights = doubleArrayOf(0.36, 0.28, 0.20, 0.16)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val fadeEnvelope = 0.72 + 0.28 * sin(2.0 * PI * t / loopSeconds - PI / 2.0)
                var sample = 0.0
                for (f in freqs.indices) {
                    sample += weights[f] * sin(2.0 * PI * freqs[f] * t)
                }
                val scaled = (sample * fadeEnvelope * 0.055 * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[i] = scaled.toShort()
            }

            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            if (minBuf <= 0) return@launch

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, totalSamples * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@launch

            runCatching {
                track.write(buffer, 0, buffer.size)
                track.setLoopPoints(0, totalSamples, -1)
                track.play()
                ambientTrack = track
            }.onFailure {
                runCatching { track.release() }
            }

            while (isActive && canPlay()) {
                delay(250)
            }
        }
    }

    private fun stopAmbientLoop() {
        ambientJob?.cancel()
        ambientJob = null
        ambientTrack?.let { track ->
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                }
                track.release()
            }
        }
        ambientTrack = null
    }

    private fun playToneSequence(
        notes: List<Pair<Double, Float>>,
        durationSeconds: Float,
        volume: Float,
        decayRate: Float,
    ) {
        scope.launch {
            if (!canPlay()) return@launch
            val totalSamples = (sampleRate * durationSeconds).toInt().coerceAtLeast(1)
            val buffer = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toFloat() / sampleRate
                var mix = 0.0
                for ((freq, offset) in notes) {
                    val dt = t - offset
                    if (dt >= 0f) {
                        val attack = (dt / 0.014f).coerceIn(0f, 1f)
                        val env = attack * exp((-decayRate * dt).toDouble())
                        val fundamental = sin(2.0 * PI * freq * dt)
                        val harmonic = 0.25 * sin(4.0 * PI * freq * dt)
                        mix += (fundamental + harmonic) * env
                    }
                }
                val scaled = (mix * volume * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[i] = scaled.toShort()
            }

            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            if (minBuf <= 0) return@launch

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, totalSamples * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@launch

            runCatching {
                track.write(buffer, 0, buffer.size)
                track.play()
                delay((durationSeconds * 1000).toLong() + 120L)
                track.stop()
                track.release()
            }.onFailure {
                runCatching { track.release() }
            }
        }
    }
}
