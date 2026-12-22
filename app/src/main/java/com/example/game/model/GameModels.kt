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
        powerStat = 0.25f,
        speedStat = 0.50f,
        energyStat = 0.50f,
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
        powerStat = 0.25f,
        speedStat = 0.50f,
        energyStat = 0.50f,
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
        powerStat = 0.25f,
        speedStat = 0.50f,
        energyStat = 0.50f,
        moveSpeed = 0.92f,
        fireInterval = 0.29f,
        bulletDamage = 30,
        dashCooldown = 3.5f,
        ultName = "Agujero Negro",
        attackName = "Orbes de Gravedad",
        dashName = "Desfase Cósmico"
    );

    fun scaledStats(level: Int): HeroScaledStats {
        val lvl = level.coerceIn(1, PlayerProgress.MAX_LEVEL)
        val bonusSteps = (lvl - 1).coerceIn(0, PlayerProgress.MAX_LEVEL - 1)
        val progress = bonusSteps / (PlayerProgress.MAX_LEVEL - 1).toFloat()
        val powerMult = 1f + bonusSteps * 0.04f
        val speedMult = 1f + bonusSteps * 0.012f
        val fireIntervalMult = (1f - bonusSteps * 0.009f).coerceAtLeast(0.56f)
        val dashCooldownMult = (1f - bonusSteps * 0.010f).coerceAtLeast(0.51f)
        val energyChargeMult = 1f + bonusSteps * 0.025f
        val ultDamageMult = 1f + bonusSteps * 0.05f

        return HeroScaledStats(
            level = lvl,
            bulletDamage = (bulletDamage * powerMult).toInt().coerceAtLeast(bulletDamage),
            moveSpeed = moveSpeed * speedMult,
            fireInterval = (fireInterval * fireIntervalMult).coerceAtLeast(0.085f),
            dashCooldown = (dashCooldown * dashCooldownMult).coerceAtLeast(1.1f),
            energyChargeMult = energyChargeMult,
            ultDamageMult = ultDamageMult,
            powerBonusPct = ((powerMult - 1f) * 100f).toInt(),
            speedBonusPct = ((speedMult - 1f) * 100f).toInt(),
            energyBonusPct = ((energyChargeMult - 1f) * 100f).toInt(),
            powerBar = (powerStat + progress * 0.75f).coerceIn(0f, 1f),
            speedBar = (speedStat + progress * 0.50f).coerceIn(0f, 1f),
            energyBar = (energyStat + progress * 0.50f).coerceIn(0f, 1f)
        )
    }

    companion object {
        fun fromId(id: String): HeroType = entries.firstOrNull { it.id == id } ?: SOLARIUS
    }
}

data class HeroScaledStats(
    val level: Int,
    val bulletDamage: Int,
    val moveSpeed: Float,
    val fireInterval: Float,
    val dashCooldown: Float,
    val energyChargeMult: Float,
    val ultDamageMult: Float,
    val powerBonusPct: Int,
    val speedBonusPct: Int,
    val energyBonusPct: Int,
    val powerBar: Float,
    val speedBar: Float,
    val energyBar: Float
)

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
    ),
    PLASMA_OVERLOAD(
        id = "plasma_overload",
        title = "Sobrecarga de Plasma",
        description = "+15% de daño en todos tus ataques y +15% recarga de energía.",
        requiredLevel = 12,
        badge = "PLASMA",
        accentColor = Color(0xFFFF7A3D)
    ),
    PHASE_REFLEX(
        id = "phase_reflex",
        title = "Reflejo de Fase",
        description = "Tu Impulso recarga 22% más rápido y otorga invulnerabilidad prolongada.",
        requiredLevel = 15,
        badge = "FASE",
        accentColor = VoltCyan
    ),
    NOVA_CORE(
        id = "nova_core",
        title = "Núcleo Nova",
        description = "+1 corazón máximo y el escudo regenerativo se recarga más rápido (14s).",
        requiredLevel = 18,
        badge = "NÚCLEO",
        accentColor = NovaMagenta
    ),
    TWIN_ORBITAL(
        id = "twin_orbital",
        title = "Doble Satélite",
        description = "El satélite orbital dispara 40% más rápido y causa 45% más daño.",
        requiredLevel = 22,
        badge = "ORBITAL",
        accentColor = NovaViolet
    ),
    SONIC_BARRAGE(
        id = "sonic_barrage",
        title = "Ráfaga Sónica",
        description = "Aumenta la cadencia de fuego en 18% y la velocidad de proyectiles en 22%.",
        requiredLevel = 26,
        badge = "VELOZ",
        accentColor = Color(0xFF00F5D4)
    ),
    TITAN_VITALITY(
        id = "titan_vitality",
        title = "Vitalidad Titánica",
        description = "+2 corazones máximos y comienzas cada combate con mayor resistencia.",
        requiredLevel = 30,
        badge = "VIDA+",
        accentColor = Color(0xFF10E58B)
    ),
    STORM_SURGE(
        id = "storm_surge",
        title = "Oleada Eléctrica",
        description = "+30% daño en tu Súper y la onda del Impulso crece un 40%.",
        requiredLevel = 34,
        badge = "SÚPER",
        accentColor = VoltCyan
    ),
    APEX_BATTERY(
        id = "apex_battery",
        title = "Batería Ápice",
        description = "Cargas el Súper 40% más rápido con orbes, impactos y combos.",
        requiredLevel = 38,
        badge = "ENERGÍA+",
        accentColor = NovaViolet
    ),
    COSMIC_AEGIS(
        id = "cosmic_aegis",
        title = "Égida Cósmica",
        description = "Escudo inicial garantizado y regeneración de escudo cada 9 segundos.",
        requiredLevel = 42,
        badge = "ESCUDO+",
        accentColor = Color(0xFF00F5D4)
    ),
    SUPERNOVA_MASTER(
        id = "supernova_master",
        title = "Maestría Supernova",
        description = "+30% de daño total y una descarga radial reforzada en cada Súper.",
        requiredLevel = 46,
        badge = "MAESTRO",
        accentColor = SolarCrimson
    ),
    INFINITE_TITAN(
        id = "infinite_titan",
        title = "Titán Infinito",
        description = "Aura máxima de Nivel 50: +45% daño, +1 corazón, -20% recarga de Impulso y +40% Súper.",
        requiredLevel = 50,
        badge = "NV. 50",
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
    val id: String,
    val displayName: String,
    val title: String,
    val lore: String,
    val abilityName: String,
    val abilityDesc: String,
    val primaryColor: Color,
    val accentColor: Color,
    val maxHp: Int,
    val powerStat: Float,
    val speedStat: Float,
    val defenseStat: Float
) {
    DRONE_COMMANDER(
        id = "drone_commander",
        displayName = "Dron Comandante",
        title = "Señor de la Colmena",
        lore = "IA táctica que tomó el control de la flota aérea de Plaza Central.",
        abilityName = "Escudo Giratorio",
        abilityDesc = "Placas orbitales giratorias y ráfagas en cruz.",
        primaryColor = Color(0xFFFF9800),
        accentColor = Color(0xFFFFEB3B),
        maxHp = 520,
        powerStat = 0.58f,
        speedStat = 0.65f,
        defenseStat = 0.72f
    ),
    ELECTRO_MIND(
        id = "electro_mind",
        displayName = "Electro-Mente",
        title = "Mente del Apagón",
        lore = "Científico cibernético fusionado con las turbinas de Torre Voltio.",
        abilityName = "Pulso EMP & Arcos",
        abilityDesc = "Lanza rayos en zigzag y un pulso EMP que frena tu impulso.",
        primaryColor = Color(0xFF00E5FF),
        accentColor = Color(0xFF2979FF),
        maxHp = 780,
        powerStat = 0.74f,
        speedStat = 0.82f,
        defenseStat = 0.58f
    ),
    IRON_TITAN(
        id = "iron_titan",
        displayName = "Titán de Hierro",
        title = "Coloso de los Muelles",
        lore = "Exoesqueleto industrial blindado con baterías de misiles guiados.",
        abilityName = "Blindaje & Misiles",
        abilityDesc = "Alterna armadura reactiva y lluvia de misiles guiados.",
        primaryColor = Color(0xFFFF5252),
        accentColor = Color(0xFFFFD600),
        maxHp = 1050,
        powerStat = 0.82f,
        speedStat = 0.52f,
        defenseStat = 0.94f
    ),
    EMPRESS_UMBRA(
        id = "empress_umbra",
        displayName = "Emperatriz Umbra",
        title = "Reina del Eclipse",
        lore = "Soberana de las sombras que domina clones ilusorios en las alturas.",
        abilityName = "Clones & Eclipse",
        abilityDesc = "Invoca sombras ilusorias y dispara un rayo de eclipse.",
        primaryColor = Color(0xFFD500F9),
        accentColor = Color(0xFFFF4081),
        maxHp = 1380,
        powerStat = 0.88f,
        speedStat = 0.78f,
        defenseStat = 0.76f
    ),
    SOLAR_SENTINEL(
        id = "solar_sentinel",
        displayName = "Centinela Solar",
        title = "Guardián Corrupto",
        lore = "Prototipo de defensa solar que decidió gobernar Bóveda Áurea por la fuerza.",
        abilityName = "Aros Solares & Blindaje",
        abilityDesc = "Alterna armadura áurea y ráfagas dobles de fuego solar.",
        primaryColor = Color(0xFFFFAB00),
        accentColor = Color(0xFFFF3D00),
        maxHp = 1520,
        powerStat = 0.86f,
        speedStat = 0.75f,
        defenseStat = 0.88f
    ),
    CHRONO_VORTEX(
        id = "chrono_vortex",
        displayName = "Crono-Vórtice",
        title = "Ruptor del Tiempo",
        lore = "Viajero temporal que distorsiona segundos enteros con tormentas EMP.",
        abilityName = "Tormenta Temporal",
        abilityDesc = "Proyecta arcos en zigzag y pulsos EMP de energía temporal.",
        primaryColor = Color(0xFF00E5FF),
        accentColor = Color(0xFFAA00FF),
        maxHp = 1750,
        powerStat = 0.90f,
        speedStat = 0.92f,
        defenseStat = 0.74f
    ),
    CRIMSON_OVERLORD(
        id = "crimson_overlord",
        displayName = "Señor Carmesí",
        title = "General del Inferno",
        lore = "Comandante implacable que lidera escuadrones sombra y bombardeos.",
        abilityName = "Misiles & Clones",
        abilityDesc = "Ordena bombardeos guiados mientras invoca tropas sombra.",
        primaryColor = Color(0xFFFF1744),
        accentColor = Color(0xFFFF9100),
        maxHp = 1980,
        powerStat = 0.94f,
        speedStat = 0.72f,
        defenseStat = 0.86f
    ),
    OMEGA_NEXUS(
        id = "omega_nexus",
        displayName = "Nexo Omega",
        title = "Inteligencia Suprema",
        lore = "Fusión de todos los datos de batalla enemigos en una sola entidad.",
        abilityName = "Eclipse, EMP & Blindaje",
        abilityDesc = "Combina escudo reactivo, pulso EMP y rayo eclipse.",
        primaryColor = Color(0xFFF50057),
        accentColor = Color(0xFFFFD600),
        maxHp = 2350,
        powerStat = 0.96f,
        speedStat = 0.84f,
        defenseStat = 0.92f
    ),
    FROST_SPECTER(
        id = "frost_specter",
        displayName = "Espectro Glacial",
        title = "Asesino de Cero Absoluto",
        lore = "Espectro criogénico que congela las redes de Torre Voltio con agujas de hielo.",
        abilityName = "Ventisca & EMP Helado",
        abilityDesc = "Desata ráfagas de cristal helado y un pulso EMP congelante.",
        primaryColor = Color(0xFF40C4FF),
        accentColor = Color(0xFFE1F5FE),
        maxHp = 2520,
        powerStat = 0.92f,
        speedStat = 0.95f,
        defenseStat = 0.82f
    ),
    VENOM_VIPER(
        id = "venom_viper",
        displayName = "Víbora Tóxica",
        title = "Alquimista de Puerto Negro",
        lore = "Saboteadora bio-tecnológica experta en clones ácidos y disparos en zigzag.",
        abilityName = "Clones & Agujas Ácidas",
        abilityDesc = "Invoca víboras sombra y proyecta ráfagas tóxicas en zigzag.",
        primaryColor = Color(0xFF76FF03),
        accentColor = Color(0xFF00E676),
        maxHp = 2740,
        powerStat = 0.95f,
        speedStat = 0.90f,
        defenseStat = 0.84f
    ),
    VOID_ARCHITECT(
        id = "void_architect",
        displayName = "Arquitecto del Vacío",
        title = "Señor del Horizonte Oscuro",
        lore = "Mente cósmica oculta más allá del Observatorio que amenaza con borrar Metrópolis.",
        abilityName = "Vacío Total & Misiles",
        abilityDesc = "Alterna coraza dimensional, bombardeo cósmico y rayo de eclipse.",
        primaryColor = Color(0xFF651FFF),
        accentColor = Color(0xFFFF1744),
        maxHp = 3100,
        powerStat = 1.0f,
        speedStat = 0.88f,
        defenseStat = 0.96f
    );

    fun scaledStats(level: Int): VillainScaledStats {
        val lvl = level.coerceIn(1, PlayerProgress.MAX_LEVEL)
        val bonusSteps = (lvl - 1).coerceIn(0, PlayerProgress.MAX_LEVEL - 1)
        val progress = bonusSteps / (PlayerProgress.MAX_LEVEL - 1).toFloat()
        val hpMult = 1f + bonusSteps * 0.065f
        val speedMult = (1f + bonusSteps * 0.0085f).coerceAtMost(1.42f)
        val fireRateMult = (1f + bonusSteps * 0.009f).coerceAtMost(1.45f)
        val scaledHp = (maxHp * hpMult).toInt().coerceAtLeast(maxHp)
        return VillainScaledStats(
            level = lvl,
            maxHp = scaledHp,
            speedMult = speedMult,
            fireRateMult = fireRateMult,
            powerBar = (0.28f + (powerStat - 0.55f).coerceAtLeast(0f) * 0.45f + progress * 0.52f).coerceIn(0.25f, 1f),
            speedBar = (0.36f + (speedStat - 0.50f).coerceAtLeast(0f) * 0.40f + progress * 0.44f).coerceIn(0.30f, 1f),
            defenseBar = (0.32f + (defenseStat - 0.55f).coerceAtLeast(0f) * 0.42f + progress * 0.49f).coerceIn(0.30f, 1f)
        )
    }

    companion object {
        fun fromId(id: String): VillainType? = entries.firstOrNull { it.id == id }
    }
}

data class VillainScaledStats(
    val level: Int,
    val maxHp: Int,
    val speedMult: Float,
    val fireRateMult: Float,
    val powerBar: Float,
    val speedBar: Float,
    val defenseBar: Float
)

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
    val difficulty: Int, // 1..5 stars
    val villain: VillainType? = null,
    val storyVillainName: String? = null,
    val timeLimitSec: Int? = null,
    val prerequisiteId: String? = null,
    val recommendedLevel: Int = chapter.coerceAtLeast(1),
    val minLevel: Int = 1
)

data class StoryLine(
    val speakerName: String,
    val speakerIsHero: Boolean,
    val text: String,
    val accentColor: Color,
    val pitch: Float = 1.0f,
    val rate: Float = 1.05f,
    val speakerKey: String = ""
)

data class MissionStory(
    val villainName: String,
    val villainTitle: String,
    val villainColor: Color,
    val introLines: List<StoryLine>,
    val victoryLine: StoryLine,
    val defeatLine: StoryLine,
    val villainKey: String = ""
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
        const val MAX_POWER_LEVEL = 50
        const val MAX_LEVEL = 50
        fun xpNeededForLevel(level: Int): Int {
            val l = level.coerceIn(1, MAX_LEVEL)
            return minOf(1200, 140 + (l - 1) * 42)
        }
    }
}

