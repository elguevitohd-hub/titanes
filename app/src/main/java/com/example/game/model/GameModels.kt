package com.example.game.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltBlue
import com.example.ui.theme.VoltCyan

enum class HeroType(
    val id: String,
    val displayName: String,
    val roleLabel: String,
    val primaryColor: Color,
    val accentColor: Color,
    val secondaryColor: Color,
    @param:DrawableRes val portraitRes: Int,
    val powerStat: Float,
    val speedStat: Float,
    val energyStat: Float,
    val moveSpeed: Float,
    val fireInterval: Float,
    val bulletDamage: Int,
    val dashCooldown: Float,
    val ultName: String,
    val attackName: String,
    val dashName: String
) {
    SOLARIUS(
        id = "solarius",
        displayName = "SOLARIUS",
        roleLabel = "Equilibrado • Solar",
        primaryColor = SolarGold,
        accentColor = SolarCrimson,
        secondaryColor = Color(0xFFFF8F00),
        portraitRes = R.drawable.img_hero_solar,
        powerStat = 0.85f,
        speedStat = 0.72f,
        energyStat = 0.78f,
        moveSpeed = 1.0f,
        fireInterval = 0.21f,
        bulletDamage = 18,
        dashCooldown = 3.2f,
        ultName = "Supernova Solar",
        attackName = "Rayos Solares",
        dashName = "Carga Meteoro"
    ),
    CENTELLA(
        id = "centella",
        displayName = "CENTELLA",
        roleLabel = "Velocista • Rayo",
        primaryColor = VoltCyan,
        accentColor = VoltBlue,
        secondaryColor = Color(0xFF80F5FF),
        portraitRes = R.drawable.img_hero_volt,
        powerStat = 0.70f,
        speedStat = 0.96f,
        energyStat = 0.84f,
        moveSpeed = 1.24f,
        fireInterval = 0.16f,
        bulletDamage = 12,
        dashCooldown = 2.4f,
        ultName = "Tormenta de Rayos",
        attackName = "Arcos Voltaicos",
        dashName = "Salto Relámpago"
    ),
    VORTICE(
        id = "vortice",
        displayName = "VÓRTICE",
        roleLabel = "Control • Cósmico",
        primaryColor = NovaViolet,
        accentColor = NovaMagenta,
        secondaryColor = Color(0xFFE0B3FF),
        portraitRes = R.drawable.img_hero_nova,
        powerStat = 0.92f,
        speedStat = 0.66f,
        energyStat = 0.94f,
        moveSpeed = 0.92f,
        fireInterval = 0.29f,
        bulletDamage = 30,
        dashCooldown = 3.5f,
        ultName = "Agujero Negro",
        attackName = "Orbes de Gravedad",
        dashName = "Desfase Cósmico"
    );

    companion object {
        fun fromId(id: String): HeroType = entries.firstOrNull { it.id == id } ?: SOLARIUS
    }
}

enum class PowerId(
    val id: String,
    val title: String,
    val description: String,
    val requiredLevel: Int,
    val badge: String,
    val accentColor: Color
) {
    REINFORCED_SHOT(
        id = "reinforced_shot",
        title = "Disparo Reforzado",
        description = "Añade un proyectil extra a tu ataque o amplía la explosión cósmica.",
        requiredLevel = 2,
        badge = "ATAQUE",
        accentColor = SolarGold
    ),
    ENERGY_MAGNET(
        id = "energy_magnet",
        title = "Imán de Energía",
        description = "Atrae orbes desde más lejos y recarga el Súper un 30% más rápido.",
        requiredLevel = 3,
        badge = "ENERGÍA",
        accentColor = VoltCyan
    ),
    LAUNCH_SHIELD(
        id = "launch_shield",
        title = "Escudo Inicial",
        description = "Comienzas cada misión con escudo activo y tu Impulso recarga 25% antes.",
        requiredLevel = 4,
        badge = "DEFENSA",
        accentColor = Color(0xFF10E58B)
    ),
    DASH_SHOCKWAVE(
        id = "dash_shockwave",
        title = "Onda de Impacto",
        description = "Al usar Impulso, liberas una explosión que borra disparos y daña enemigos.",
        requiredLevel = 5,
        badge = "IMPULSO",
        accentColor = NovaMagenta
    ),
    TITAN_FURY(
        id = "titan_fury",
        title = "Furia Titánica",
        description = "Activa Sobrecarga automática al quedar con 1 vida y +35% de daño en tu Súper.",
        requiredLevel = 6,
        badge = "SUPREMO",
        accentColor = SolarCrimson
    ),
    VITAL_ARMOR(
        id = "vital_armor",
        title = "Coraza Vital",
        description = "Aumenta tu vida máxima de 4 a 6 corazones y recupera +1 vida al usar tu Súper.",
        requiredLevel = 7,
        badge = "VIDA",
        accentColor = Color(0xFF10E58B)
    ),
    HYPER_CADENCE(
        id = "hyper_cadence",
        title = "Cadencia Hiper",
        description = "Disparas un 25% más rápido y tus proyectiles viajan un 18% más veloces.",
        requiredLevel = 8,
        badge = "VELOCIDAD",
        accentColor = VoltCyan
    ),
    ORBITAL_PLASMA(
        id = "orbital_plasma",
        title = "Satélite Orbital",
        description = "Un dron orbita a tu héroe, destruye disparos enemigos y lanza rayos teledirigidos.",
        requiredLevel = 9,
        badge = "DRON",
        accentColor = NovaViolet
    ),
    OMEGA_ASCENSION(
        id = "omega_ascension",
        title = "Ascensión Omega",
        description = "+25% de daño total, escudo regenerativo cada 18s y salva radial extra en tu Súper.",
        requiredLevel = 10,
        badge = "OMEGA",
        accentColor = SolarGold
    );

    companion object {
        fun fromId(id: String): PowerId? = entries.firstOrNull { it.id == id }
    }
}

enum class CityDistrict(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val mapX: Float, // normalized 0..1 on patrol map
    val mapY: Float,
    val color: Color
) {
    CENTRO_SOLAR("centro", "Centro Solar", "Plaza Central", 0.50f, 0.50f, SolarGold),
    TORRE_VOLTIO("torre", "Torre Voltio", "Distrito Tecnológico", 0.24f, 0.30f, VoltCyan),
    PUERTO_NEGRO("puerto", "Puerto Negro", "Muelles Industriales", 0.78f, 0.68f, Color(0xFFFF7A00)),
    BOVEDA_AUREA("boveda", "Bóveda Áurea", "Zona Financiera", 0.26f, 0.72f, Color(0xFF10E58B)),
    OBSERVATORIO_NOVA("observatorio", "Observatorio Nova", "Cima de Metrópolis", 0.76f, 0.27f, NovaViolet)
}

enum class MissionType { MAIN, SIDE }

enum class ObjectiveType {
    DEFEAT_WAVE,
    INTERCEPT_THIEVES,
    DESTROY_CORES,
    PROTECT_CIVILIANS,
    DEFEAT_VILLAIN
}

enum class VillainType(
    val displayName: String,
    val abilityName: String,
    val abilityDesc: String,
    val primaryColor: Color,
    val accentColor: Color,
    val maxHp: Int
) {
    DRONE_COMMANDER(
        displayName = "Dron Comandante",
        abilityName = "Escudo Giratorio",
        abilityDesc = "Placas orbitales giratorias y ráfagas en cruz.",
        primaryColor = Color(0xFFFF9800),
        accentColor = Color(0xFFFFEB3B),
        maxHp = 520
    ),
    ELECTRO_MIND(
        displayName = "Electro-Mente",
        abilityName = "Pulso EMP & Arcos",
        abilityDesc = "Lanza rayos en zigzag y un pulso EMP que frena tu impulso.",
        primaryColor = Color(0xFF00E5FF),
        accentColor = Color(0xFF2979FF),
        maxHp = 780
    ),
    IRON_TITAN(
        displayName = "Titán de Hierro",
        abilityName = "Blindaje & Misiles",
        abilityDesc = "Alterna armadura reactiva y lluvia de misiles guiados.",
        primaryColor = Color(0xFFFF5252),
        accentColor = Color(0xFFFFD600),
        maxHp = 1050
    ),
    EMPRESS_UMBRA(
        displayName = "Emperatriz Umbra",
        abilityName = "Clones & Eclipse",
        abilityDesc = "Invoca sombras ilusorias y dispara un rayo de eclipse.",
        primaryColor = Color(0xFFD500F9),
        accentColor = Color(0xFFFF4081),
        maxHp = 1380
    ),
    SOLAR_SENTINEL(
        displayName = "Centinela Solar",
        abilityName = "Aros Solares & Blindaje",
        abilityDesc = "Alterna armadura áurea y ráfagas dobles de fuego solar.",
        primaryColor = Color(0xFFFFAB00),
        accentColor = Color(0xFFFF3D00),
        maxHp = 1520
    ),
    CHRONO_VORTEX(
        displayName = "Crono-Vórtice",
        abilityName = "Tormenta Temporal",
        abilityDesc = "Proyecta arcos en zigzag y pulsos EMP de energía temporal.",
        primaryColor = Color(0xFF00E5FF),
        accentColor = Color(0xFFAA00FF),
        maxHp = 1750
    ),
    CRIMSON_OVERLORD(
        displayName = "Señor Carmesí",
        abilityName = "Misiles & Clones",
        abilityDesc = "Ordena bombardeos guiados mientras invoca tropas sombra.",
        primaryColor = Color(0xFFFF1744),
        accentColor = Color(0xFFFF9100),
        maxHp = 1980
    ),
    OMEGA_NEXUS(
        displayName = "Nexo Omega",
        abilityName = "Eclipse, EMP & Blindaje",
        abilityDesc = "La amenaza suprema: combina escudo, pulso EMP y rayo eclipse.",
        primaryColor = Color(0xFFF50057),
        accentColor = Color(0xFFFFD600),
        maxHp = 2350
    )
}

data class MissionDefinition(
    val id: String,
    val chapter: Int,
    val type: MissionType,
    val title: String,
    val description: String,
    val district: CityDistrict,
    val objectiveType: ObjectiveType,
    val targetCount: Int,
    val xpReward: Int,
    val difficulty: Int, // 1..4 stars
    val villain: VillainType? = null,
    val storyVillainName: String? = null,
    val timeLimitSec: Int? = null,
    val prerequisiteId: String? = null
)

data class StoryLine(
    val speakerName: String,
    val speakerIsHero: Boolean,
    val text: String,
    val accentColor: Color,
    val pitch: Float = 1.0f,
    val rate: Float = 1.05f
)

data class MissionStory(
    val villainName: String,
    val villainTitle: String,
    val villainColor: Color,
    val introLines: List<StoryLine>,
    val victoryLine: StoryLine,
    val defeatLine: StoryLine
)

enum class EnemyKind {
    SCOUT_DRONE,
    HEAVY_GUNNER,
    SHADOW_DIVER,
    THIEF_DRONE,
    PLASMA_CORE,
    CIVILIAN_DRONE,
    VILLAIN_CLONE,
    BOSS
}

enum class PowerUpKind(val color: Color, val symbol: String) {
    ENERGY(Color(0xFFA855F7), "E"),
    SHIELD(Color(0xFF00E5FF), "S"),
    OVERDRIVE(Color(0xFFFFD600), "⚡"),
    HEAL(Color(0xFF10E58B), "+")
}

data class PlayerEntity(
    val x: Float = 0.5f,
    val y: Float = 0.78f,
    val targetX: Float = 0.5f,
    val targetY: Float = 0.78f,
    val vx: Float = 0f,
    val hp: Int = 4,
    val maxHp: Int = 4,
    val energy: Float = 0f, // 0..100
    val shieldActive: Boolean = false,
    val overdriveTimer: Float = 0f,
    val invulnTimer: Float = 0f,
    val dashTimer: Float = 0f,
    val dashCooldownRemaining: Float = 0f,
    val empLockedTimer: Float = 0f,
    val fireCooldown: Float = 0f,
    val furyTriggered: Boolean = false,
    val hasOrbitalDrone: Boolean = false,
    val orbitalAngle: Float = 0f
)

data class BulletEntity(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Int,
    val radius: Float,
    val isPlayer: Boolean,
    val color: Color,
    val splashRadius: Float = 0f,
    val isZigzag: Boolean = false,
    val zigzagPhase: Float = 0f,
    val isEmp: Boolean = false,
    val isMissile: Boolean = false,
    val baseX: Float = x
)

data class EnemyEntity(
    val id: Int,
    val kind: EnemyKind,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val hp: Int,
    val maxHp: Int,
    val radius: Float,
    val age: Float = 0f,
    val hitFlash: Float = 0f,
    val fireTimer: Float = 1.2f,
    val phaseOffset: Float = 0f,
    val villainType: VillainType? = null,
    val armored: Boolean = false,
    val telegraphX: Float = -1f,
    val telegraphTimer: Float = 0f,
    val beamActiveTimer: Float = 0f,
    val specialTimer: Float = 3.5f,
    val specialState: Int = 0
)

data class PowerUpEntity(
    val id: Int,
    val kind: PowerUpKind,
    val x: Float,
    val y: Float,
    val vy: Float,
    val age: Float = 0f
)

data class ParticleEntity(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class CalloutEntity(
    val id: Int,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val rotationDeg: Float,
    val life: Float,
    val maxLife: Float,
    val isBig: Boolean = false
)

data class ShockwaveEntity(
    val x: Float,
    val y: Float,
    val radius: Float,
    val maxRadius: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class LightningBoltEntity(
    val points: List<Pair<Float, Float>>,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class BlackHoleEntity(
    val x: Float,
    val y: Float,
    val life: Float,
    val maxLife: Float
)

enum class GamePlayPhase {
    ACTIVE, PAUSED, VICTORY, DEFEAT
}

data class MissionResult(
    val mission: MissionDefinition,
    val hero: HeroType,
    val victory: Boolean,
    val score: Int,
    val bestScore: Int,
    val isNewRecord: Boolean,
    val enemiesDefeated: Int,
    val maxCombo: Int,
    val xpEarned: Int,
    val leveledUp: Boolean,
    val newLevel: Int,
    val newPowerPoints: Int
)

data class GameSnapshot(
    val phase: GamePlayPhase = GamePlayPhase.ACTIVE,
    val hero: HeroType = HeroType.SOLARIUS,
    val mission: MissionDefinition,
    val player: PlayerEntity = PlayerEntity(),
    val enemies: List<EnemyEntity> = emptyList(),
    val bullets: List<BulletEntity> = emptyList(),
    val powerUps: List<PowerUpEntity> = emptyList(),
    val particles: List<ParticleEntity> = emptyList(),
    val callouts: List<CalloutEntity> = emptyList(),
    val shockwaves: List<ShockwaveEntity> = emptyList(),
    val lightningBolts: List<LightningBoltEntity> = emptyList(),
    val blackHole: BlackHoleEntity? = null,
    val score: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val comboTimer: Float = 0f,
    val enemiesDefeated: Int = 0,
    val objectiveProgress: Int = 0,
    val objectiveTarget: Int = 10,
    val timeRemaining: Float? = null,
    val civiliansAlive: Int = 3,
    val escapedThieves: Int = 0,
    val bossBannerTimer: Float = 0f,
    val screenShake: Float = 0f,
    val screenFlash: Float = 0f,
    val flashColor: Color = SolarGold,
    val scrollOffset: Float = 0f,
    val statusAlert: String? = null,
    val statusAlertTimer: Float = 0f
)

enum class GraphicsQuality(val id: String, val label: String, val desc: String) {
    LOW("low", "BAJO", "Máximo rendimiento y batería"),
    MEDIUM("medium", "MEDIO", "Gráficos equilibrados y fluidos"),
    HIGH("high", "ALTO", "Iluminación, lluvia y efectos completos");

    companion object {
        fun fromId(id: String?): GraphicsQuality = entries.firstOrNull { it.id == id } ?: HIGH
    }
}

enum class FpsOption(val fps: Int, val label: String, val desc: String) {
    FPS_30(30, "30 FPS", "Ahorro de batería y menor temperatura"),
    FPS_60(60, "60 FPS", "Fluidez arcade estándar"),
    FPS_MAX(120, "MÁX", "Tasa nativa de la pantalla (90/120 Hz)");

    companion object {
        fun fromValue(fps: Int): FpsOption = entries.firstOrNull { it.fps == fps } ?: FPS_60
    }
}

data class PlayerProgress(
    val selectedHeroId: String = HeroType.SOLARIUS.id,
    val level: Int = 1,
    val xp: Int = 0,
    val powerPoints: Int = 0,
    val unlockedPowerIds: Set<String> = emptySet(),
    val completedMainIds: Set<String> = emptySet(),
    val sideMissionsCompleted: Int = 0,
    val bestScore: Int = 0,
    // Audio settings
    val soundEnabled: Boolean = true,
    val sfxVolume: Float = 0.85f,
    val musicEnabled: Boolean = true,
    val musicVolume: Float = 0.45f,
    val voicesEnabled: Boolean = true,
    val voicesVolume: Float = 0.90f,
    // Graphics settings
    val graphicsQualityId: String = GraphicsQuality.HIGH.id,
    val targetFps: Int = FpsOption.FPS_60.fps,
    val showFpsCounter: Boolean = false,
    val particlesEnabled: Boolean = true,
    val bloomEnabled: Boolean = true,
    // Accessibility settings
    val hapticsEnabled: Boolean = true,
    val reduceMotion: Boolean = false,
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val largeControls: Boolean = false
) {
    val selectedHero: HeroType get() = HeroType.fromId(selectedHeroId)
    val graphicsQuality: GraphicsQuality get() = GraphicsQuality.fromId(graphicsQualityId)
    val fpsOption: FpsOption get() = FpsOption.fromValue(targetFps)
    val xpForNextLevel: Int get() = xpNeededForLevel(level)
    val xpFraction: Float get() = (xp.toFloat() / xpForNextLevel.coerceAtLeast(1)).coerceIn(0f, 1f)

    fun hasPower(power: PowerId): Boolean = unlockedPowerIds.contains(power.id)

    companion object {
        const val MAX_POWER_LEVEL = 10
        fun xpNeededForLevel(level: Int): Int = minOf(850, 150 + (level - 1) * 110)
    }
}

