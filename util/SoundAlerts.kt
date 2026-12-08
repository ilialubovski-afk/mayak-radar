package com.mayak.radar.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin

object SoundAlerts {
    private const val SAMPLE_RATE = 22050

    /**
     * Signature R1 radar alert: crisp ascending two-tone sonar ping (880 Hz -> 1175 Hz)
     */
    fun playR1() {
        playSequence(
            listOf(
                880.0 to 110,
                0.0 to 40,
                1174.66 to 150
            )
        )
    }

    /**
     * Signature C2 chat chime: warm double pulse (659 Hz -> 988 Hz)
     */
    fun playC2() {
        playSequence(
            listOf(
                659.25 to 90,
                0.0 to 35,
                987.77 to 120
            )
        )
    }

    private fun playSequence(notes: List<Pair<Double, Int>>) {
        Thread {
            try {
                val totalSamples = notes.sumOf { (SAMPLE_RATE * it.second) / 1000 }
                if (totalSamples <= 0) return@Thread
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (SAMPLE_RATE * durationMs) / 1000
                    for (i in 0 until count) {
                        val env = when {
                            i < count * 0.1 -> i / (count * 0.1)
                            i > count * 0.8 -> (count - i) / (count * 0.2)
                            else -> 1.0
                        }.coerceIn(0.0, 1.0)
                        val sample = if (freq > 0.0) {
                            sin(2.0 * PI * freq * i / SAMPLE_RATE) * 0.45 * env
                        } else 0.0
                        buffer[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
                    }
                    offset += count
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(notes.sumOf { it.second }.toLong() + 80L)
                track.release()
            } catch (_: Exception) {
            }
        }.start()
    }
}
