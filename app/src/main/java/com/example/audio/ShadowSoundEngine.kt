package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class ShadowSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    var musicVolume: Float = 0.45f

    @Volatile
    var sfxVolume: Float = 0.8f

    fun startAmbientMusic() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val notes = listOf(110.0, 130.81, 146.83, 164.81, 130.81, 110.0, 98.0, 123.47)
            var idx = 0
            while (isActive) {
                val vol = musicVolume
                if (vol > 0.02f) {
                    playToneInternal(
                        freqStart = notes[idx % notes.size],
                        freqEnd = notes[idx % notes.size] * 0.995,
                        durationMs = 780,
                        volume = vol * 0.16f,
                        waveform = 0
                    )
                }
                idx++
                delay(850)
            }
        }
    }

    fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playUiClick() {
        if (sfxVolume <= 0.02f) return
        scope.launch {
            playToneInternal(540.0, 680.0, 55, sfxVolume * 0.25f, 0)
        }
    }

    fun playTaskComplete() {
        if (sfxVolume <= 0.02f) return
        scope.launch {
            playToneInternal(523.25, 523.25, 90, sfxVolume * 0.35f, 0)
            delay(85)
            playToneInternal(659.25, 659.25, 90, sfxVolume * 0.35f, 0)
            delay(85)
            playToneInternal(783.99, 1046.5, 190, sfxVolume * 0.4f, 0)
        }
    }

    fun playElimination() {
        if (sfxVolume <= 0.02f) return
        scope.launch {
            playToneInternal(220.0, 68.0, 320, sfxVolume * 0.55f, 1)
        }
    }

    fun playVentSwoosh() {
        if (sfxVolume <= 0.02f) return
        scope.launch {
            playToneInternal(180.0, 420.0, 140, sfxVolume * 0.35f, 0)
        }
    }

    fun playMeetingAlarm() {
        if (sfxVolume <= 0.02f) return
        scope.launch {
            repeat(3) {
                playToneInternal(720.0, 460.0, 180, sfxVolume * 0.5f, 1)
                delay(220)
            }
        }
    }

    fun playVictory() {
        if (sfxVolume <= 0.02f) return
        scope.launch {
            val chord = listOf(523.25, 659.25, 783.99, 1046.50)
            for (f in chord) {
                playToneInternal(f, f, 140, sfxVolume * 0.4f, 0)
                delay(110)
            }
        }
    }

    fun playDefeat() {
        if (sfxVolume <= 0.02f) return
        scope.launch {
            val notes = listOf(392.0, 349.23, 311.13, 261.63)
            for (f in notes) {
                playToneInternal(f, f * 0.96, 170, sfxVolume * 0.42f, 1)
                delay(150)
            }
        }
    }

    private fun playToneInternal(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        volume: Float,
        waveform: Int // 0 = sine, 1 = soft square
    ) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000).coerceAtLeast(1)
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * t) * exp(-1.5 * t)
            val raw = if (waveform == 0) sin(phase) else if (sin(phase) >= 0) 0.6 else -0.6
            samples[i] = (raw * env * volume.coerceIn(0f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }

        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, samples.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safe no-op on environments without audio hardware
        }
    }

    fun release() {
        stopAmbientMusic()
    }
}
