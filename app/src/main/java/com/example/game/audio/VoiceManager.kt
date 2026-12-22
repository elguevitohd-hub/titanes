package com.example.game.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import com.example.game.model.HeroType
import com.example.game.model.StoryLine
import com.example.game.model.VillainType
import java.util.Locale

/**
 * On-device Spanish voice manager powered by Android TextToSpeech.
 * Plays character voices during intro, mission stories, combat, and Open World
 * (menu/navigation voices removed as requested).
 */
class VoiceManager(context: Context) : TextToSpeech.OnInitListener {
    private data class PendingSpeech(
        val text: String,
        val pitch: Float,
        val rate: Float,
        val priority: Boolean,
        val minGapMs: Long
    )

    private var tts: TextToSpeech? = null
    @Volatile
    private var ready = false
    private var lastSpeakTimeMs = 0L
    private var quoteCursor = 0
    @Volatile
    private var pendingSpeech: PendingSpeech? = null

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var volume: Float = 0.90f

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val engine = tts ?: return
        val candidates = listOf(Locale("es", "MX"), Locale("es", "US"), Locale("es", "ES"), Locale("es"))
        for (loc in candidates) {
            val res = engine.setLanguage(loc)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                break
            }
        }
        ready = true
        val pending = pendingSpeech
        pendingSpeech = null
        if (pending != null) {
            speak(pending.text, pending.pitch, pending.rate, pending.priority, pending.minGapMs)
        }
    }

    fun speakIntroScene(sceneIndex: Int) {
        when (sceneIndex) {
            0 -> speakHero(HeroType.SOLARIUS, "Solarius. Guardián solar.", priority = true)
            1 -> speakHero(HeroType.CENTELLA, "Centella. Velocista eléctrica.", priority = true)
            2 -> speakHero(HeroType.VORTICE, "Vórtice. Maestro cósmico.", priority = true)
            else -> speak("Titanes. Defensores de Metrópolis.", 1.0f, 1.04f, priority = true, minGapMs = 300L)
        }
    }

    fun speakStoryLine(line: StoryLine) {
        speak(line.text, line.pitch, line.rate, priority = true, minGapMs = 150L)
    }

    fun speakTestVoice(hero: HeroType) {
        val line = when (hero) {
            HeroType.SOLARIUS -> "¡Solarius listo para proteger Metrópolis!"
            HeroType.CENTELLA -> "¡Centella a máxima velocidad!"
            HeroType.VORTICE -> "El poder del cosmos te escucha."
        }
        speakHero(hero, line, priority = true)
    }

    fun speakOpenWorldEnter(hero: HeroType) {
        val line = when (hero) {
            HeroType.SOLARIUS -> "Patrullando los cielos de Metrópolis."
            HeroType.CENTELLA -> "¡La ciudad entera es nuestra pista!"
            HeroType.VORTICE -> "Observando la ciudad desde el cielo."
        }
        speakHero(hero, line, priority = true)
    }

    fun speakHeroSuper(hero: HeroType) {
        val line = when (hero) {
            HeroType.SOLARIUS -> "¡Supernova solar!"
            HeroType.CENTELLA -> "¡Tormenta de rayos!"
            HeroType.VORTICE -> "¡Agujero negro!"
        }
        speakHero(hero, line, priority = true, minGapMs = 700L)
    }

    fun speakHeroDash(hero: HeroType) {
        val lines = when (hero) {
            HeroType.SOLARIUS -> listOf("¡Carga meteoro!", "¡Impulso!")
            HeroType.CENTELLA -> listOf("¡Demasiado lento!", "¡Relámpago!")
            HeroType.VORTICE -> listOf("¡Desfase!", "¡Evasión!")
        }
        speakHero(hero, lines[quoteCursor++ % lines.size], priority = false, minGapMs = 2600L)
    }

    fun speakHeroHurt(hero: HeroType) {
        val lines = when (hero) {
            HeroType.SOLARIUS -> listOf("¡Agh! ¡No me detendrás!", "¡Cuidado!")
            HeroType.CENTELLA -> listOf("¡Eso estuvo cerca!", "¡Alto voltaje!")
            HeroType.VORTICE -> listOf("Mi escudo se resiente.", "¡Resiste!")
        }
        speakHero(hero, lines[quoteCursor++ % lines.size], priority = false, minGapMs = 2800L)
    }

    fun speakVillainEntrance(villain: VillainType) {
        val (pitch, rate, line) = when (villain) {
            VillainType.DRONE_COMMANDER -> Triple(0.72f, 0.96f, "¡Drones al ataque! Nadie cruza mi perímetro.")
            VillainType.ELECTRO_MIND -> Triple(1.12f, 1.12f, "¡Apagaré Metrópolis con un pulso electromagnético!")
            VillainType.IRON_TITAN -> Triple(0.62f, 0.88f, "¡Mi blindaje es indestructible! ¡Lluvia de misiles!")
            VillainType.EMPRESS_UMBRA -> Triple(0.88f, 0.92f, "¡La oscuridad del eclipse cubrirá esta ciudad!")
            VillainType.SOLAR_SENTINEL -> Triple(0.82f, 0.98f, "¡La luz solar ahora me obedece a mí!")
            VillainType.CHRONO_VORTEX -> Triple(0.74f, 0.90f, "¡Tu tiempo en Metrópolis se acaba!")
            VillainType.CRIMSON_OVERLORD -> Triple(0.60f, 0.90f, "¡Abran fuego! ¡Que arda el cielo!")
            VillainType.OMEGA_NEXUS -> Triple(0.65f, 0.86f, "¡Protocolo Omega activado! ¡Es el fin!")
        }
        speak(line, pitch, rate, priority = true, minGapMs = 300L)
    }

    fun speakOrbCollected() {
        speak("¡Orbe recolectado!", 1.02f, 1.06f, priority = false, minGapMs = 2600L)
    }

    fun stop() {
        pendingSpeech = null
        runCatching { tts?.stop() }
    }

    fun release() {
        pendingSpeech = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
    }

    private fun speakHero(hero: HeroType, text: String, priority: Boolean, minGapMs: Long = 500L) {
        val (pitch, rate) = when (hero) {
            HeroType.SOLARIUS -> 0.96f to 1.06f
            HeroType.CENTELLA -> 1.24f to 1.20f
            HeroType.VORTICE -> 0.78f to 0.95f
        }
        speak(text, pitch, rate, priority, minGapMs)
    }

    private fun speak(text: String, pitch: Float, rate: Float, priority: Boolean, minGapMs: Long) {
        if (!enabled || volume <= 0.01f) return
        if (!ready) {
            if (priority || pendingSpeech == null) {
                pendingSpeech = PendingSpeech(text, pitch, rate, priority, minGapMs)
            }
            return
        }
        val now = System.currentTimeMillis()
        if (!priority && now - lastSpeakTimeMs < minGapMs) return
        lastSpeakTimeMs = now
        val engine = tts ?: return
        runCatching {
            engine.setPitch(pitch)
            engine.setSpeechRate(rate)
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
            }
            val mode = if (priority) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(text, mode, params, "titanes_$now")
        }
    }
}
