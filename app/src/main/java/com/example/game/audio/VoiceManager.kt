package com.example.game.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.example.game.model.HeroType
import com.example.game.model.StoryLine
import com.example.game.model.VillainType
import java.util.Locale

enum class VoiceGenderHint { MALE, FEMALE, NEUTRAL }

data class CharacterVoiceProfile(
    val key: String,
    val pitch: Float,
    val rate: Float,
    val gender: VoiceGenderHint,
    val preferredRegions: List<String> = listOf("MX", "US", "ES", "AR", "CO"),
    val slotIndex: Int = 0
)

/**
 * Multi-voice Spanish TTS manager.
 * Inspects installed Spanish voices on the device and casts distinct Voice instances
 * (plus tailored pitch, speech rate, and regional locale preference) to every hero and villain.
 */
class VoiceManager(context: Context) : TextToSpeech.OnInitListener {
    private data class PendingSpeech(
        val speakerKey: String,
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
    private var activeVoiceName: String? = null

    @Volatile
    private var pendingSpeech: PendingSpeech? = null

    private val assignedVoices = mutableMapOf<String, Voice>()
    private var detectedSpanishVoices: List<Voice> = emptyList()

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var volume: Float = 0.90f

    @Volatile
    var spanishVoiceCount: Int = 0
        private set

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val engine = tts ?: return

        val candidates = listOf(
            Locale("es", "MX"),
            Locale("es", "US"),
            Locale("es", "ES"),
            Locale("es")
        )
        for (loc in candidates) {
            val res = engine.setLanguage(loc)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                break
            }
        }

        // Discover all distinct Spanish voices installed on this device
        val voices = runCatching {
            engine.voices
                ?.filter { v ->
                    v.locale != null &&
                        v.locale.language.equals("es", ignoreCase = true) &&
                        !v.isNetworkConnectionRequired
                }
                ?.sortedWith(compareBy<Voice>({ it.locale.country }, { it.name }))
                .orEmpty()
        }.getOrDefault(emptyList())

        // Fallback to any Spanish voice (including cloud-enhanced) if no offline voices returned
        val finalVoices = if (voices.isNotEmpty()) {
            voices
        } else {
            runCatching {
                engine.voices
                    ?.filter { it.locale?.language.equals("es", ignoreCase = true) }
                    ?.sortedBy { it.name }
                    .orEmpty()
            }.getOrDefault(emptyList())
        }

        detectedSpanishVoices = finalVoices
        spanishVoiceCount = finalVoices.size
        castCharacterVoices(finalVoices)

        ready = true
        val pending = pendingSpeech
        pendingSpeech = null
        if (pending != null) {
            speak(
                speakerKey = pending.speakerKey,
                text = pending.text,
                pitch = pending.pitch,
                rate = pending.rate,
                priority = pending.priority,
                minGapMs = pending.minGapMs
            )
        }
    }

    private fun castCharacterVoices(voices: List<Voice>) {
        assignedVoices.clear()
        if (voices.isEmpty()) return

        val femalePool = voices.filter { looksFemale(it.name) }
        val malePool = voices.filter { looksMale(it.name) }

        PROFILES.values.forEach { profile ->
            val preferredPool = when (profile.gender) {
                VoiceGenderHint.FEMALE -> femalePool.ifEmpty { voices }
                VoiceGenderHint.MALE -> malePool.ifEmpty { voices }
                VoiceGenderHint.NEUTRAL -> voices
            }
            val regional = preferredPool.filter { v ->
                profile.preferredRegions.any { r -> v.locale.country.equals(r, ignoreCase = true) }
            }.ifEmpty { preferredPool }

            // Spread characters evenly across distinct available voice models
            val chosen = if (regional.size > 1) {
                regional[profile.slotIndex % regional.size]
            } else {
                voices[profile.slotIndex % voices.size]
            }
            assignedVoices[profile.key] = chosen
        }
    }

    private fun looksFemale(rawName: String): Boolean {
        val n = rawName.lowercase(Locale.ROOT)
        return n.contains("female") ||
            n.contains("woman") ||
            n.contains("f-") ||
            n.contains("esf") ||
            n.contains("sfb") ||
            n.contains("sfg") ||
            n.contains("eea") ||
            n.contains("eed") ||
            n.contains("lucia") ||
            n.contains("monica") ||
            n.contains("paulina") ||
            n.contains("helena") ||
            n.contains("sabina") ||
            n.contains("sofia") ||
            n.contains("carmen") ||
            n.contains("conchita")
    }

    private fun looksMale(rawName: String): Boolean {
        val n = rawName.lowercase(Locale.ROOT)
        return n.contains("male") && !n.contains("female") ||
            n.contains("man") && !n.contains("woman") ||
            n.contains("esm") ||
            n.contains("efc") ||
            n.contains("eeg") ||
            n.contains("eef") ||
            n.contains("jorge") ||
            n.contains("diego") ||
            n.contains("pablo") ||
            n.contains("carlos") ||
            n.contains("enrique") ||
            n.contains("miguel") ||
            n.contains("mateo")
    }

    fun speakIntroScene(sceneIndex: Int) {
        when (sceneIndex) {
            0 -> speakHero(HeroType.SOLARIUS, "Solarius. Guardián solar.", priority = true)
            1 -> speakHero(HeroType.CENTELLA, "Centella. Velocista eléctrica.", priority = true)
            2 -> speakHero(HeroType.VORTICE, "Vórtice. Maestro cósmico.", priority = true)
            else -> speak(
                speakerKey = "narrator",
                text = "Titanes. Defensores de Metrópolis.",
                pitch = 0.90f,
                rate = 0.98f,
                priority = true,
                minGapMs = 300L
            )
        }
    }

    fun speakStoryLine(line: StoryLine) {
        val key = line.speakerKey.ifBlank { resolveSpeakerKey(line.speakerName) }
        val profile = PROFILES[key]
        speak(
            speakerKey = key,
            text = line.text,
            pitch = profile?.pitch ?: line.pitch,
            rate = profile?.rate ?: line.rate,
            priority = true,
            minGapMs = 150L
        )
    }

    fun speakTestVoice(hero: HeroType) {
        val line = when (hero) {
            HeroType.SOLARIUS -> "¡Solarius listo para proteger Metrópolis!"
            HeroType.CENTELLA -> "¡Centella a máxima velocidad!"
            HeroType.VORTICE -> "El poder del cosmos te escucha."
        }
        speakHero(hero, line, priority = true)
    }

    fun speakVillainPreview(villain: VillainType) {
        speakVillainEntrance(villain)
    }

    fun speakSideVillainPreview(speakerKey: String, line: String) {
        val profile = PROFILES[speakerKey]
        speak(
            speakerKey = speakerKey,
            text = line,
            pitch = profile?.pitch ?: 0.92f,
            rate = profile?.rate ?: 1.0f,
            priority = true,
            minGapMs = 150L
        )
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
        val line = when (villain) {
            VillainType.DRONE_COMMANDER -> "¡Drones al ataque! Nadie cruza mi perímetro."
            VillainType.ELECTRO_MIND -> "¡Apagaré Metrópolis con un pulso electromagnético!"
            VillainType.IRON_TITAN -> "¡Mi blindaje es indestructible! ¡Lluvia de misiles!"
            VillainType.EMPRESS_UMBRA -> "¡La oscuridad del eclipse cubrirá esta ciudad!"
            VillainType.SOLAR_SENTINEL -> "¡La luz solar ahora me obedece a mí!"
            VillainType.CHRONO_VORTEX -> "¡Tu tiempo en Metrópolis se acaba!"
            VillainType.CRIMSON_OVERLORD -> "¡Abran fuego! ¡Que arda el cielo!"
            VillainType.OMEGA_NEXUS -> "¡Protocolo Omega activado! ¡Es el fin!"
            VillainType.FROST_SPECTER -> "¡El frío absoluto congelará cada rincón de esta ciudad!"
            VillainType.VENOM_VIPER -> "¡Siente el veneno de mis víboras sombra, héroe!"
            VillainType.VOID_ARCHITECT -> "¡Soy el Arquitecto del Vacío! Borraré tu existencia."
        }
        val profile = PROFILES[villain.id]
        speak(
            speakerKey = villain.id,
            text = line,
            pitch = profile?.pitch ?: 0.78f,
            rate = profile?.rate ?: 0.94f,
            priority = true,
            minGapMs = 260L
        )
    }

    fun speakOrbCollected() {
        speak("narrator", "¡Orbe recolectado!", 1.10f, 1.10f, priority = false, minGapMs = 2600L)
    }

    fun profileFor(key: String): CharacterVoiceProfile =
        PROFILES[key] ?: PROFILES["narrator"]!!

    fun stop() {
        pendingSpeech = null
        runCatching { tts?.stop() }
    }

    fun release() {
        pendingSpeech = null
        assignedVoices.clear()
        detectedSpanishVoices = emptyList()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
        activeVoiceName = null
    }

    private fun speakHero(hero: HeroType, text: String, priority: Boolean, minGapMs: Long = 500L) {
        val profile = PROFILES[hero.id]
        speak(
            speakerKey = hero.id,
            text = text,
            pitch = profile?.pitch ?: 1.0f,
            rate = profile?.rate ?: 1.05f,
            priority = priority,
            minGapMs = minGapMs
        )
    }

    private fun speak(
        speakerKey: String,
        text: String,
        pitch: Float,
        rate: Float,
        priority: Boolean,
        minGapMs: Long
    ) {
        if (!enabled || volume <= 0.01f) return
        if (!ready) {
            if (priority || pendingSpeech == null) {
                pendingSpeech = PendingSpeech(speakerKey, text, pitch, rate, priority, minGapMs)
            }
            return
        }
        val now = System.currentTimeMillis()
        if (!priority && now - lastSpeakTimeMs < minGapMs) return
        lastSpeakTimeMs = now
        val engine = tts ?: return
        runCatching {
            val targetVoice = assignedVoices[speakerKey]
            if (targetVoice != null && activeVoiceName != targetVoice.name) {
                engine.voice = targetVoice
                activeVoiceName = targetVoice.name
            }
            engine.setPitch(pitch.coerceIn(0.55f, 1.55f))
            engine.setSpeechRate(rate.coerceIn(0.72f, 1.42f))
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
            }
            val mode = if (priority) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(text, mode, params, "titanes_$now")
        }
    }

    private fun resolveSpeakerKey(speakerName: String): String {
        val lower = speakerName.lowercase(Locale.ROOT)
        return when {
            "solarius" in lower -> HeroType.SOLARIUS.id
            "centella" in lower -> HeroType.CENTELLA.id
            "vórtice" in lower || "vortice" in lower -> HeroType.VORTICE.id
            "dron comandante" in lower -> VillainType.DRONE_COMMANDER.id
            "electro-mente" in lower -> VillainType.ELECTRO_MIND.id
            "titán de hierro" in lower || "titan de hierro" in lower -> VillainType.IRON_TITAN.id
            "emperatriz umbra" in lower -> VillainType.EMPRESS_UMBRA.id
            "centinela solar" in lower -> VillainType.SOLAR_SENTINEL.id
            "crono-vórtice" in lower || "crono-vortice" in lower -> VillainType.CHRONO_VORTEX.id
            "señor carmesí" in lower || "senor carmesi" in lower -> VillainType.CRIMSON_OVERLORD.id
            "nexo omega" in lower -> VillainType.OMEGA_NEXUS.id
            "espectro glacial" in lower -> VillainType.FROST_SPECTER.id
            "víbora tóxica" in lower || "vibora toxica" in lower -> VillainType.VENOM_VIPER.id
            "arquitecto del vacío" in lower || "arquitecto del vacio" in lower -> VillainType.VOID_ARCHITECT.id
            "saqueador" in lower -> "side_thief"
            "doctor pulso" in lower -> "side_pulse"
            "capitana escarlata" in lower -> "side_scarlet"
            "cazador nocturno" in lower -> "side_hunter"
            else -> "narrator"
        }
    }

    companion object {
        val PROFILES: Map<String, CharacterVoiceProfile> = mapOf(
            // Heroes — strongly differentiated pitch, speed, gender, and voice slots
            HeroType.SOLARIUS.id to CharacterVoiceProfile(
                key = HeroType.SOLARIUS.id, pitch = 0.94f, rate = 1.06f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("MX", "US", "ES"), slotIndex = 0
            ),
            HeroType.CENTELLA.id to CharacterVoiceProfile(
                key = HeroType.CENTELLA.id, pitch = 1.32f, rate = 1.24f,
                gender = VoiceGenderHint.FEMALE, preferredRegions = listOf("MX", "CO", "ES"), slotIndex = 1
            ),
            HeroType.VORTICE.id to CharacterVoiceProfile(
                key = HeroType.VORTICE.id, pitch = 0.70f, rate = 0.92f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("ES", "AR", "MX"), slotIndex = 2
            ),
            // Main Supervillains
            VillainType.DRONE_COMMANDER.id to CharacterVoiceProfile(
                key = VillainType.DRONE_COMMANDER.id, pitch = 0.76f, rate = 1.12f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("US", "ES", "MX"), slotIndex = 3
            ),
            VillainType.ELECTRO_MIND.id to CharacterVoiceProfile(
                key = VillainType.ELECTRO_MIND.id, pitch = 1.26f, rate = 1.20f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("ES", "MX", "US"), slotIndex = 4
            ),
            VillainType.IRON_TITAN.id to CharacterVoiceProfile(
                key = VillainType.IRON_TITAN.id, pitch = 0.58f, rate = 0.80f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("AR", "MX", "ES"), slotIndex = 5
            ),
            VillainType.EMPRESS_UMBRA.id to CharacterVoiceProfile(
                key = VillainType.EMPRESS_UMBRA.id, pitch = 0.88f, rate = 0.88f,
                gender = VoiceGenderHint.FEMALE, preferredRegions = listOf("ES", "AR", "MX"), slotIndex = 0
            ),
            VillainType.SOLAR_SENTINEL.id to CharacterVoiceProfile(
                key = VillainType.SOLAR_SENTINEL.id, pitch = 1.02f, rate = 0.94f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("ES", "MX", "US"), slotIndex = 1
            ),
            VillainType.CHRONO_VORTEX.id to CharacterVoiceProfile(
                key = VillainType.CHRONO_VORTEX.id, pitch = 0.68f, rate = 1.16f,
                gender = VoiceGenderHint.NEUTRAL, preferredRegions = listOf("US", "MX", "ES"), slotIndex = 2
            ),
            VillainType.CRIMSON_OVERLORD.id to CharacterVoiceProfile(
                key = VillainType.CRIMSON_OVERLORD.id, pitch = 0.56f, rate = 0.86f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("MX", "ES", "AR"), slotIndex = 3
            ),
            VillainType.OMEGA_NEXUS.id to CharacterVoiceProfile(
                key = VillainType.OMEGA_NEXUS.id, pitch = 0.62f, rate = 0.82f,
                gender = VoiceGenderHint.NEUTRAL, preferredRegions = listOf("ES", "US", "MX"), slotIndex = 4
            ),
            VillainType.FROST_SPECTER.id to CharacterVoiceProfile(
                key = VillainType.FROST_SPECTER.id, pitch = 1.16f, rate = 0.84f,
                gender = VoiceGenderHint.FEMALE, preferredRegions = listOf("US", "ES", "MX"), slotIndex = 2
            ),
            VillainType.VENOM_VIPER.id to CharacterVoiceProfile(
                key = VillainType.VENOM_VIPER.id, pitch = 1.38f, rate = 1.08f,
                gender = VoiceGenderHint.FEMALE, preferredRegions = listOf("AR", "CO", "MX"), slotIndex = 3
            ),
            VillainType.VOID_ARCHITECT.id to CharacterVoiceProfile(
                key = VillainType.VOID_ARCHITECT.id, pitch = 0.55f, rate = 0.78f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("ES", "US", "MX"), slotIndex = 6
            ),
            // Side-mission villains
            "side_thief" to CharacterVoiceProfile(
                key = "side_thief", pitch = 1.22f, rate = 1.22f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("MX", "US"), slotIndex = 4
            ),
            "side_pulse" to CharacterVoiceProfile(
                key = "side_pulse", pitch = 1.36f, rate = 1.10f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("ES", "MX"), slotIndex = 5
            ),
            "side_scarlet" to CharacterVoiceProfile(
                key = "side_scarlet", pitch = 1.08f, rate = 1.04f,
                gender = VoiceGenderHint.FEMALE, preferredRegions = listOf("ES", "MX"), slotIndex = 4
            ),
            "side_hunter" to CharacterVoiceProfile(
                key = "side_hunter", pitch = 0.66f, rate = 0.90f,
                gender = VoiceGenderHint.MALE, preferredRegions = listOf("AR", "ES"), slotIndex = 6
            ),
            "narrator" to CharacterVoiceProfile(
                key = "narrator", pitch = 1.0f, rate = 1.0f,
                gender = VoiceGenderHint.NEUTRAL, preferredRegions = listOf("MX", "US", "ES"), slotIndex = 0
            )
        )
    }
}
