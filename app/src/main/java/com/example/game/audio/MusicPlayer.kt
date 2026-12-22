package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class MusicTrack {
    NONE,
    INTRO,
    MENU,
    OPEN_WORLD,
    COMBAT
}

/**
 * Real-time procedural synthwave/superhero PCM music engine (zero external audio files).
 * Dynamically shifts tempo, chords, bassline, arpeggiator, and percussion across Intro,
 * Menus, Open World flight, and Combat missions.
 */
class MusicPlayer {
    private val sampleRate = 16000
    private val lock = Object()

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var volume: Float = 0.45f

    @Volatile
    private var targetTrack: MusicTrack = MusicTrack.NONE

    @Volatile
    private var appPaused: Boolean = false

    @Volatile
    private var running: Boolean = true

    private var workerThread: Thread? = null

    init {
        startLoop()
    }

    fun setTrack(track: MusicTrack) {
        if (targetTrack != track) {
            targetTrack = track
            synchronized(lock) { lock.notifyAll() }
        }
    }

    fun setPaused(paused: Boolean) {
        appPaused = paused
        synchronized(lock) { lock.notifyAll() }
    }

    fun release() {
        running = false
        synchronized(lock) { lock.notifyAll() }
        workerThread?.interrupt()
        workerThread = null
    }

    private fun startLoop() {
        workerThread = Thread({
            var audioTrack: AudioTrack? = null
            var activeTrack = MusicTrack.NONE
            var sampleIndex = 0L
            var smoothGain = 0f
            var phaseBass = 0.0
            var phaseLead = 0.0
            var phasePad1 = 0.0
            var phasePad2 = 0.0
            var phasePad3 = 0.0
            var phaseKick = 0.0
            var noiseSeed = 918273

            val chunkSize = 1024
            val buffer = ShortArray(chunkSize)

            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(chunkSize * 4)

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(minBuf)
                    .build()

                var trackPlaying = true
                audioTrack.play()

                while (running) {
                    val desired = targetTrack
                    val shouldPlay = enabled && !appPaused && desired != MusicTrack.NONE && volume > 0.01f

                    if (!shouldPlay && smoothGain < 0.005f) {
                        if (trackPlaying) {
                            runCatching {
                                audioTrack.pause()
                                audioTrack.flush()
                            }
                            trackPlaying = false
                        }
                        activeTrack = desired
                        synchronized(lock) {
                            if (running && !(enabled && !appPaused && targetTrack != MusicTrack.NONE && volume > 0.01f)) {
                                lock.wait(250L)
                            }
                        }
                        continue
                    }

                    if (!trackPlaying && shouldPlay) {
                        runCatching { audioTrack.play() }
                        trackPlaying = true
                    }

                    if (desired != activeTrack && smoothGain < 0.04f) {
                        activeTrack = desired
                        sampleIndex = 0L
                    }

                    val pattern = patternFor(if (activeTrack == MusicTrack.NONE) desired else activeTrack)
                    val targetGain = if (shouldPlay && desired == activeTrack) volume.coerceIn(0f, 1f) * 0.58f else 0f

                    val samplesPerStep = (sampleRate * (60.0 / pattern.bpm / 4.0)).toInt().coerceAtLeast(1)

                    for (i in 0 until chunkSize) {
                        // Smooth click-free fade in/out and crossfade
                        smoothGain += (targetGain - smoothGain) * 0.0022f

                        val stepTotal = sampleIndex / samplesPerStep
                        val stepInBar = (stepTotal % 16).toInt()
                        val barIndex = ((stepTotal / 16) % pattern.chordRoots.size).toInt()
                        val sampleInStep = (sampleIndex % samplesPerStep).toDouble() / samplesPerStep

                        val rootHz = pattern.chordRoots[barIndex]
                        val chord = pattern.chords[barIndex]

                        // 1. Driving Synth Bass
                        val bassActive = pattern.bassSteps[stepInBar]
                        val bassEnv = if (bassActive) exp(-sampleInStep * pattern.bassDecay).toFloat() else 0.08f
                        val bassFreq = if (stepInBar % 4 == 2 && pattern.octaveBass) rootHz * 1.0f else rootHz * 0.5f
                        phaseBass += 2.0 * PI * bassFreq / sampleRate
                        val rawBass = sin(phaseBass) * 0.72 + sin(phaseBass * 2.0) * 0.28
                        val bass = rawBass * bassEnv * pattern.bassMix

                        // 2. Pulsing Heroic Chord Pad
                        phasePad1 += 2.0 * PI * chord[0] / sampleRate
                        phasePad2 += 2.0 * PI * chord[1] / sampleRate
                        phasePad3 += 2.0 * PI * chord[2] / sampleRate
                        val padLfo = 0.65 + 0.35 * sin(2.0 * PI * sampleIndex / (sampleRate * 4.0))
                        val pad = ((sin(phasePad1) + sin(phasePad2) + sin(phasePad3)) / 3.0) * padLfo * pattern.padMix

                        // 3. Arpeggiator / Heroic Synth Lead
                        val arpIdx = pattern.arpPattern[stepInBar]
                        val leadFreq = if (arpIdx >= 0) chord[arpIdx % chord.size] * (if (arpIdx >= 3) 2.0 else 1.0) else 0.0
                        val leadEnv = if (arpIdx >= 0) exp(-sampleInStep * pattern.arpDecay).toFloat() else 0f
                        phaseLead += 2.0 * PI * leadFreq / sampleRate
                        val leadWave = sin(phaseLead) * 0.7 + sin(phaseLead * 2.0) * 0.22 + sin(phaseLead * 3.0) * 0.08
                        val lead = if (leadFreq > 0.0) leadWave * leadEnv * pattern.arpMix else 0.0

                        // 4. Kick Drum
                        var drum = 0.0
                        if (pattern.kickSteps[stepInBar]) {
                            val kickEnv = exp(-sampleInStep * 11.0)
                            val kickFreq = 48.0 + 110.0 * exp(-sampleInStep * 18.0)
                            phaseKick += 2.0 * PI * kickFreq / sampleRate
                            drum += sin(phaseKick) * kickEnv * pattern.drumMix
                        } else {
                            phaseKick = 0.0
                        }

                        // 5. Snare / Crisp Hi-Hat noise
                        noiseSeed = (noiseSeed * 1103515245 + 12345) and 0x7fffffff
                        val noise = (noiseSeed.toFloat() / 0x3fffffff) - 1f
                        if (pattern.snareSteps[stepInBar]) {
                            drum += noise * exp(-sampleInStep * 10.5) * pattern.drumMix * 0.62
                        } else if (pattern.hatSteps[stepInBar]) {
                            drum += noise * exp(-sampleInStep * 28.0) * pattern.drumMix * 0.24
                        }

                        val mix = ((bass + pad + lead + drum) * smoothGain).coerceIn(-0.98, 0.98)
                        buffer[i] = (mix * Short.MAX_VALUE).toInt().toShort()
                        sampleIndex++
                    }

                    audioTrack.write(buffer, 0, chunkSize)
                }
            } catch (_: Throwable) {
                // Gracefully exit if audio hardware is unavailable (e.g., unit tests)
            } finally {
                runCatching {
                    audioTrack?.pause()
                    audioTrack?.flush()
                    audioTrack?.stop()
                    audioTrack?.release()
                }
            }
        }, "TitanesMusicThread").apply {
            isDaemon = true
            start()
        }
    }

    private data class TrackPattern(
        val bpm: Double,
        val chordRoots: List<Double>,
        val chords: List<List<Double>>,
        val bassSteps: BooleanArray,
        val kickSteps: BooleanArray,
        val snareSteps: BooleanArray,
        val hatSteps: BooleanArray,
        val arpPattern: IntArray,
        val bassMix: Double,
        val padMix: Double,
        val arpMix: Double,
        val drumMix: Double,
        val bassDecay: Double,
        val arpDecay: Double,
        val octaveBass: Boolean
    )

    private fun patternFor(track: MusicTrack): TrackPattern = when (track) {
        // Dramatic GTA-style nocturnal synthwave pulse
        MusicTrack.INTRO -> TrackPattern(
            bpm = 102.0,
            chordRoots = listOf(110.0, 87.31, 98.0, 82.41), // A - F - G - E
            chords = listOf(
                listOf(220.0, 261.63, 329.63), // Am
                listOf(174.61, 220.0, 261.63), // F
                listOf(196.0, 246.94, 293.66), // G
                listOf(164.81, 207.65, 246.94) // E
            ),
            bassSteps = boolSteps("1010101010101010"),
            kickSteps = boolSteps("1000000010000010"),
            snareSteps = boolSteps("0000100000001000"),
            hatSteps = boolSteps("0010001000100010"),
            arpPattern = intArrayOf(0, -1, 1, -1, 2, -1, 3, 2, 1, -1, 0, -1, 2, -1, 4, -1),
            bassMix = 0.48,
            padMix = 0.34,
            arpMix = 0.24,
            drumMix = 0.44,
            bassDecay = 4.2,
            arpDecay = 5.5,
            octaveBass = true
        )
        // Smooth cool heroic groove for Hub, Missions, Powers & Settings
        MusicTrack.MENU -> TrackPattern(
            bpm = 96.0,
            chordRoots = listOf(130.81, 110.0, 87.31, 98.0), // C - Am - F - G
            chords = listOf(
                listOf(261.63, 329.63, 392.0), // C
                listOf(220.0, 261.63, 329.63), // Am
                listOf(174.61, 220.0, 261.63), // F
                listOf(196.0, 246.94, 293.66)  // G
            ),
            bassSteps = boolSteps("1000100010100010"),
            kickSteps = boolSteps("1000000010000000"),
            snareSteps = boolSteps("0000100000001000"),
            hatSteps = boolSteps("0101010101010101"),
            arpPattern = intArrayOf(0, -1, 2, -1, 1, -1, -1, 2, 3, -1, 2, -1, 1, -1, 0, -1),
            bassMix = 0.34,
            padMix = 0.36,
            arpMix = 0.16,
            drumMix = 0.24,
            bassDecay = 3.2,
            arpDecay = 4.5,
            octaveBass = false
        )
        // Adventurous cruising synthwave for 360° Open World Metropolis patrol
        MusicTrack.OPEN_WORLD -> TrackPattern(
            bpm = 116.0,
            chordRoots = listOf(146.83, 116.54, 130.81, 110.0), // Dm - Bb - C - Am
            chords = listOf(
                listOf(293.66, 349.23, 440.0),  // Dm
                listOf(233.08, 293.66, 349.23), // Bb
                listOf(261.63, 329.63, 392.0),  // C
                listOf(220.0, 261.63, 329.63)   // Am
            ),
            bassSteps = boolSteps("1011101010111010"),
            kickSteps = boolSteps("1000100010001000"),
            snareSteps = boolSteps("0000100000001000"),
            hatSteps = boolSteps("0010001000100010"),
            arpPattern = intArrayOf(0, 1, 2, 1, 3, 2, 1, 0, 0, 2, 1, 3, 4, 2, 1, 2),
            bassMix = 0.42,
            padMix = 0.28,
            arpMix = 0.22,
            drumMix = 0.40,
            bassDecay = 5.0,
            arpDecay = 6.2,
            octaveBass = true
        )
        // High-octane superhero battle theme for missions & supervillain fights
        MusicTrack.COMBAT, MusicTrack.NONE -> TrackPattern(
            bpm = 134.0,
            chordRoots = listOf(110.0, 130.81, 146.83, 123.47), // Am - C - Dm - Bdim/E
            chords = listOf(
                listOf(220.0, 261.63, 329.63), // Am
                listOf(261.63, 329.63, 392.0), // C
                listOf(293.66, 349.23, 440.0), // Dm
                listOf(246.94, 329.63, 392.0)  // Em/G
            ),
            bassSteps = boolSteps("1110111011101111"),
            kickSteps = boolSteps("1000100010101000"),
            snareSteps = boolSteps("0000100000001010"),
            hatSteps = boolSteps("1010101010101010"),
            arpPattern = intArrayOf(0, 2, 3, 2, 4, 2, 3, 1, 0, 3, 2, 4, 5, 3, 2, 1),
            bassMix = 0.46,
            padMix = 0.26,
            arpMix = 0.28,
            drumMix = 0.48,
            bassDecay = 6.2,
            arpDecay = 7.0,
            octaveBass = true
        )
    }

    private fun boolSteps(mask: String): BooleanArray = BooleanArray(mask.length) { mask[it] == '1' }
}
