package com.quoridor.futuriste.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import kotlin.math.PI
import kotlin.math.sin

/**
 * Effets sonores synthétisés localement (aucun fichier audio, 100 % hors ligne).
 * Reprend les séquences du prototype web (oscillateurs WebAudio).
 */
class SoundManager {

    @Volatile
    var enabled: Boolean = true

    private val mainHandler = Handler(Looper.getMainLooper())

    fun playMove() = playSequence(intArrayOf(420, 620), volume = 0.055, sine = true)

    fun playWall() = playSequence(intArrayOf(240, 360), volume = 0.055, sine = false)

    fun playWin() = playSequence(intArrayOf(523, 659, 784, 1047), volume = 0.12, sine = true)

    private fun playSequence(freqs: IntArray, volume: Double, sine: Boolean) {
        if (!enabled) return
        try {
            val sampleRate = 44100
            val samplesPerTone = sampleRate * 90 / 1000
            val totalSamples = samplesPerTone * freqs.size
            val buffer = ShortArray(totalSamples)

            for (t in freqs.indices) {
                val freq = freqs[t]
                for (i in 0 until samplesPerTone) {
                    val time = i.toDouble() / sampleRate
                    val envelope = (1.0 - i.toDouble() / samplesPerTone).coerceIn(0.0, 1.0)
                    val wave = if (sine) sin(2 * PI * freq * time) else triangle(freq, time)
                    val idx = t * samplesPerTone + i
                    buffer[idx] = (wave * envelope * volume * Short.MAX_VALUE).toInt().toShort()
                }
            }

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
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            val releaseDelay = (totalSamples * 1000L / sampleRate) + 250
            mainHandler.postDelayed({ runCatching { track.release() } }, releaseDelay)
        } catch (e: Exception) {
            // Le son est un bonus : on ignore silencieusement les erreurs audio.
        }
    }

    private fun triangle(freq: Int, time: Double): Double {
        val phase = (freq * time) % 1.0
        return if (phase < 0.5) 4 * phase - 1 else 3 - 4 * phase
    }
}
