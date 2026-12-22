package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight procedural PCM arcade sound synthesizer with zero external audio assets.
 */
class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private val activeTracks = AtomicInteger(0)
    private val maxActiveTracks = 8

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var volume: Float = 0.85f

    private val shootSolar = createToneSweep(880f, 360f, 0.06f, 0.16f)
    private val shootVolt = createToneSweep(1320f, 520f, 0.045f, 0.14f)
    private val shootNova = createToneSweep(340f, 120f, 0.09f, 0.20f)
    private val hitEnemy = createNoiseBurst(0.055f, 0.14f)
    private val explosion = createExplosion(0.24f, 0.30f)
    private val pickup = createArpeggio(listOf(660f, 880f, 1175f), 0.045f, 0.22f)
    private val dash = createToneSweep(280f, 920f, 0.12f, 0.22f)
    private val superPower = createArpeggio(listOf(330f, 495f, 660f, 990f, 1320f), 0.05f, 0.30f)
    private val playerHurt = createToneSweep(240f, 75f, 0.22f, 0.34f)
    private val victory = createArpeggio(listOf(523f, 659f, 784f, 1046f), 0.09f, 0.28f)
    private val unlock = createArpeggio(listOf(587f, 880f, 1174f, 1480f), 0.07f, 0.25f)

    fun playShoot(heroId: String) = play(
        when (heroId) {
            "centella" -> shootVolt
            "vortice" -> shootNova
            else -> shootSolar
        }
    )

    fun playHit() = play(hitEnemy)
    fun playExplosion() = play(explosion)
    fun playPickup() = play(pickup)
    fun playDash() = play(dash)
    fun playSuper() = play(superPower)
    fun playHurt() = play(playerHurt)
    fun playVictory() = play(victory)
    fun playUnlock() = play(unlock)

    private fun play(samples: ShortArray) {
        if (!enabled || volume <= 0.01f) return
        if (activeTracks.incrementAndGet() > maxActiveTracks) {
            activeTracks.decrementAndGet()
            return
        }
        scope.launch {
            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(samples.size * 2)
                    .build()
                track.write(samples, 0, samples.size)
                track.setVolume(volume.coerceIn(0f, 1f))
                track.play()
                val durationMs = (samples.size * 1000L / sampleRate) + 40L
                kotlinx.coroutines.delay(durationMs)
            } catch (_: Throwable) {
                // Ignore audio hardware failures
            } finally {
                runCatching {
                    track?.stop()
                    track?.release()
                }
                activeTracks.decrementAndGet()
            }
        }
    }

    private fun createToneSweep(startHz: Float, endHz: Float, durSec: Float, amp: Float): ShortArray {
        val count = (sampleRate * durSec).toInt().coerceAtLeast(1)
        val data = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = (1f - t) * amp
            data[i] = (sin(phase) * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return data
    }

    private fun createNoiseBurst(durSec: Float, amp: Float): ShortArray {
        val count = (sampleRate * durSec).toInt().coerceAtLeast(1)
        val data = ShortArray(count)
        var seed = 1337
        for (i in 0 until count) {
            val t = i.toFloat() / count
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val noise = (seed.toFloat() / 0x3fffffff) - 1f
            val env = exp(-t * 5f) * amp
            data[i] = (noise * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return data
    }

    private fun createExplosion(durSec: Float, amp: Float): ShortArray {
        val count = (sampleRate * durSec).toInt().coerceAtLeast(1)
        val data = ShortArray(count)
        var seed = 4242
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val noise = (seed.toFloat() / 0x3fffffff) - 1f
            val freq = 140f * (1f - t * 0.7f)
            phase += 2.0 * PI * freq / sampleRate
            val wave = sin(phase) * 0.55f + noise * 0.45f
            val env = exp(-t * 3.8f) * amp
            data[i] = (wave * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return data
    }

    private fun createArpeggio(freqs: List<Float>, noteDurSec: Float, amp: Float): ShortArray {
        val noteLen = (sampleRate * noteDurSec).toInt().coerceAtLeast(1)
        val data = ShortArray(noteLen * freqs.size)
        var phase = 0.0
        for ((idx, freq) in freqs.withIndex()) {
            for (j in 0 until noteLen) {
                val t = j.toFloat() / noteLen
                phase += 2.0 * PI * freq / sampleRate
                val env = (1f - t * 0.65f) * amp
                data[idx * noteLen + j] = (sin(phase) * env * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return data
    }

    fun release() {
        scope.cancel()
    }
}
