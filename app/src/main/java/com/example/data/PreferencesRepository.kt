package com.example.data

import android.app.ActivityManager
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.model.GraphicsQuality
import com.example.game.model.PlayerProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.titanesDataStore: DataStore<Preferences> by preferencesDataStore(name = "titanes_progress")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_HERO = stringPreferencesKey("selected_hero")
        val LEVEL = intPreferencesKey("level")
        val XP = intPreferencesKey("xp")
        val POWER_POINTS = intPreferencesKey("power_points")
        val TOKENS = intPreferencesKey("tokens")
        val HERO_LEVELS = stringPreferencesKey("hero_levels")
        val HERO_XPS = stringPreferencesKey("hero_xps")
        val HERO_POWER_UPGRADES = stringPreferencesKey("hero_power_upgrades")
        val HERO_SPEED_UPGRADES = stringPreferencesKey("hero_speed_upgrades")
        val HERO_ENERGY_UPGRADES = stringPreferencesKey("hero_energy_upgrades")
        val UNLOCKED_OUTFITS = stringSetPreferencesKey("unlocked_outfits")
        val EQUIPPED_OUTFITS = stringPreferencesKey("equipped_outfits")
        val UNLOCKED_POWERS = stringSetPreferencesKey("unlocked_powers")
        val COMPLETED_MAIN = stringSetPreferencesKey("completed_main")
        val SIDE_COMPLETED = intPreferencesKey("side_completed")
        val BEST_SCORE = intPreferencesKey("best_score")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val VOICES_ENABLED = booleanPreferencesKey("voices_enabled")
        val VOICES_VOLUME = floatPreferencesKey("voices_volume")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val TARGET_FPS = intPreferencesKey("target_fps")
        val SHOW_FPS_COUNTER = booleanPreferencesKey("show_fps_counter")
        val PARTICLES_ENABLED = booleanPreferencesKey("particles_enabled")
        val BLOOM_ENABLED = booleanPreferencesKey("bloom_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val LARGE_CONTROLS = booleanPreferencesKey("large_controls")
    }

    private val isLowEndDevice: Boolean by lazy {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val lowRam = am?.isLowRamDevice == true
        val smallHeap = (am?.memoryClass ?: 256) <= 128
        val fewCores = Runtime.getRuntime().availableProcessors() <= 4
        lowRam || smallHeap || fewCores
    }

    val progressFlow: Flow<PlayerProgress> = context.titanesDataStore.data.map { prefs ->
        val defaultQuality = if (isLowEndDevice) GraphicsQuality.LOW.id else GraphicsQuality.HIGH.id
        val defaultFps = if (isLowEndDevice) 30 else 60
        val defaultEffects = !isLowEndDevice
        val selectedHeroId = prefs[Keys.SELECTED_HERO] ?: "solarius"
        val legacyLevel = (prefs[Keys.LEVEL] ?: 1).coerceIn(1, PlayerProgress.MAX_LEVEL)
        val legacyXp = (prefs[Keys.XP] ?: 0).coerceAtLeast(0)
        val parsedLevels = decodeIntMap(prefs[Keys.HERO_LEVELS]).ifEmpty {
            mapOf(selectedHeroId to legacyLevel)
        }
        val parsedXps = decodeIntMap(prefs[Keys.HERO_XPS]).ifEmpty {
            mapOf(selectedHeroId to legacyXp)
        }
        val activeLevel = (parsedLevels[selectedHeroId] ?: legacyLevel).coerceIn(1, PlayerProgress.MAX_LEVEL)
        val activeXp = (parsedXps[selectedHeroId] ?: 0).coerceAtLeast(0)

        PlayerProgress(
            selectedHeroId = selectedHeroId,
            level = activeLevel,
            xp = activeXp,
            powerPoints = (prefs[Keys.POWER_POINTS] ?: 0).coerceAtLeast(0),
            tokens = (prefs[Keys.TOKENS] ?: 0).coerceAtLeast(0),
            heroLevels = parsedLevels,
            heroXps = parsedXps,
            heroPowerUpgrades = decodeIntMap(prefs[Keys.HERO_POWER_UPGRADES]),
            heroSpeedUpgrades = decodeIntMap(prefs[Keys.HERO_SPEED_UPGRADES]),
            heroEnergyUpgrades = decodeIntMap(prefs[Keys.HERO_ENERGY_UPGRADES]),
            unlockedOutfitIds = prefs[Keys.UNLOCKED_OUTFITS] ?: emptySet(),
            equippedOutfits = decodeStringMap(prefs[Keys.EQUIPPED_OUTFITS]),
            unlockedPowerIds = prefs[Keys.UNLOCKED_POWERS] ?: emptySet(),
            completedMainIds = prefs[Keys.COMPLETED_MAIN] ?: emptySet(),
            sideMissionsCompleted = prefs[Keys.SIDE_COMPLETED] ?: 0,
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.45f).coerceIn(0f, 1f),
            voicesEnabled = prefs[Keys.VOICES_ENABLED] ?: true,
            voicesVolume = (prefs[Keys.VOICES_VOLUME] ?: 0.90f).coerceIn(0f, 1f),
            graphicsQualityId = prefs[Keys.GRAPHICS_QUALITY] ?: defaultQuality,
            targetFps = prefs[Keys.TARGET_FPS] ?: defaultFps,
            showFpsCounter = prefs[Keys.SHOW_FPS_COUNTER] ?: false,
            particlesEnabled = prefs[Keys.PARTICLES_ENABLED] ?: defaultEffects,
            bloomEnabled = prefs[Keys.BLOOM_ENABLED] ?: defaultEffects,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            largeText = prefs[Keys.LARGE_TEXT] ?: false,
            largeControls = prefs[Keys.LARGE_CONTROLS] ?: false
        )
    }

    suspend fun saveProgress(progress: PlayerProgress) {
        context.titanesDataStore.edit { prefs ->
            prefs[Keys.SELECTED_HERO] = progress.selectedHeroId
            prefs[Keys.LEVEL] = progress.level
            prefs[Keys.XP] = progress.xp
            prefs[Keys.POWER_POINTS] = progress.powerPoints
            prefs[Keys.TOKENS] = progress.tokens
            prefs[Keys.HERO_LEVELS] = encodeIntMap(progress.heroLevels)
            prefs[Keys.HERO_XPS] = encodeIntMap(progress.heroXps)
            prefs[Keys.HERO_POWER_UPGRADES] = encodeIntMap(progress.heroPowerUpgrades)
            prefs[Keys.HERO_SPEED_UPGRADES] = encodeIntMap(progress.heroSpeedUpgrades)
            prefs[Keys.HERO_ENERGY_UPGRADES] = encodeIntMap(progress.heroEnergyUpgrades)
            prefs[Keys.UNLOCKED_OUTFITS] = progress.unlockedOutfitIds
            prefs[Keys.EQUIPPED_OUTFITS] = encodeStringMap(progress.equippedOutfits)
            prefs[Keys.UNLOCKED_POWERS] = progress.unlockedPowerIds
            prefs[Keys.COMPLETED_MAIN] = progress.completedMainIds
            prefs[Keys.SIDE_COMPLETED] = progress.sideMissionsCompleted
            prefs[Keys.BEST_SCORE] = progress.bestScore
            prefs[Keys.SOUND_ENABLED] = progress.soundEnabled
            prefs[Keys.SFX_VOLUME] = progress.sfxVolume
            prefs[Keys.MUSIC_ENABLED] = progress.musicEnabled
            prefs[Keys.MUSIC_VOLUME] = progress.musicVolume
            prefs[Keys.VOICES_ENABLED] = progress.voicesEnabled
            prefs[Keys.VOICES_VOLUME] = progress.voicesVolume
            prefs[Keys.GRAPHICS_QUALITY] = progress.graphicsQualityId
            prefs[Keys.TARGET_FPS] = progress.targetFps
            prefs[Keys.SHOW_FPS_COUNTER] = progress.showFpsCounter
            prefs[Keys.PARTICLES_ENABLED] = progress.particlesEnabled
            prefs[Keys.BLOOM_ENABLED] = progress.bloomEnabled
            prefs[Keys.HAPTICS_ENABLED] = progress.hapticsEnabled
            prefs[Keys.REDUCE_MOTION] = progress.reduceMotion
            prefs[Keys.HIGH_CONTRAST] = progress.highContrast
            prefs[Keys.LARGE_TEXT] = progress.largeText
            prefs[Keys.LARGE_CONTROLS] = progress.largeControls
        }
    }

    private fun encodeIntMap(map: Map<String, Int>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val key = parts[0].trim()
                val value = parts[1].trim().toIntOrNull()
                if (key.isNotEmpty() && value != null) key to value else null
            } else null
        }.toMap()
    }

    private fun encodeStringMap(map: Map<String, String>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val key = parts[0].trim()
                val value = parts[1].trim()
                if (key.isNotEmpty() && value.isNotEmpty()) key to value else null
            } else null
        }.toMap()
    }
}
