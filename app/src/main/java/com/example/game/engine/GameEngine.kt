package com.example.game.engine

import androidx.compose.ui.graphics.Color
import com.example.game.model.BlackHoleEntity
import com.example.game.model.BulletEntity
import com.example.game.model.CalloutEntity
import com.example.game.model.EnemyEntity
import com.example.game.model.EnemyKind
import com.example.game.model.GamePlayPhase
import com.example.game.model.GameSnapshot
import com.example.game.model.HeroType
import com.example.game.model.LightningBoltEntity
import com.example.game.model.MissionDefinition
import com.example.game.model.ObjectiveType
import com.example.game.model.ParticleEntity
import com.example.game.model.PlayerEntity
import com.example.game.model.PowerId
import com.example.game.model.PowerUpEntity
import com.example.game.model.PowerUpKind
import com.example.game.model.ShockwaveEntity
import com.example.game.model.VillainType
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin real-time combat simulation operating in normalized [0..1] world space.
 * Supports 3 playable heroes, 5 unlockable power upgrades, 4 main supervillains with unique
 * abilities, and 4 side-mission patrol objectives.
 */
class GameEngine(
    private val mission: MissionDefinition,
    private val hero: HeroType,
    private val unlockedPowers: Set<PowerId>,
    private val heroLevel: Int,
    private val heroPowerUpgrades: Int = 0,
    private val heroSpeedUpgrades: Int = 0,
    private val heroEnergyUpgrades: Int = 0,
    private val onShoot: () -> Unit = {},
    private val onHit: () -> Unit = {},
    private val onExplosion: () -> Unit = {},
    private val onPickup: () -> Unit = {},
    private val onDash: () -> Unit = {},
    private val onSuper: () -> Unit = {},
    private val onHurt: () -> Unit = {},
    private val onVibrateHeavy: () -> Unit = {},
    private val onVibrateLight: () -> Unit = {},
    private val onBossSpawn: (VillainType) -> Unit = {}
) {
    private val rng = Random(System.nanoTime())
    private var nextId = 1

    private val hasReinforcedShot = unlockedPowers.contains(PowerId.REINFORCED_SHOT)
    private val hasEnergyMagnet = unlockedPowers.contains(PowerId.ENERGY_MAGNET)
    private val hasLaunchShield = unlockedPowers.contains(PowerId.LAUNCH_SHIELD)
    private val hasDashShockwave = unlockedPowers.contains(PowerId.DASH_SHOCKWAVE)
    private val hasTitanFury = unlockedPowers.contains(PowerId.TITAN_FURY)
    private val hasVitalArmor = unlockedPowers.contains(PowerId.VITAL_ARMOR)
    private val hasHyperCadence = unlockedPowers.contains(PowerId.HYPER_CADENCE)
    private val hasOrbitalPlasma = unlockedPowers.contains(PowerId.ORBITAL_PLASMA)
    private val hasOmegaAscension = unlockedPowers.contains(PowerId.OMEGA_ASCENSION)
    private val hasPlasmaOverload = unlockedPowers.contains(PowerId.PLASMA_OVERLOAD)
    private val hasPhaseReflex = unlockedPowers.contains(PowerId.PHASE_REFLEX)
    private val hasNovaCore = unlockedPowers.contains(PowerId.NOVA_CORE)
    private val hasTwinOrbital = unlockedPowers.contains(PowerId.TWIN_ORBITAL)
    private val hasSonicBarrage = unlockedPowers.contains(PowerId.SONIC_BARRAGE)
    private val hasTitanVitality = unlockedPowers.contains(PowerId.TITAN_VITALITY)
    private val hasStormSurge = unlockedPowers.contains(PowerId.STORM_SURGE)
    private val hasApexBattery = unlockedPowers.contains(PowerId.APEX_BATTERY)
    private val hasCosmicAegis = unlockedPowers.contains(PowerId.COSMIC_AEGIS)
    private val hasSupernovaMaster = unlockedPowers.contains(PowerId.SUPERNOVA_MASTER)
    private val hasInfiniteTitan = unlockedPowers.contains(PowerId.INFINITE_TITAN)
    private val hasHyperCore = unlockedPowers.contains(PowerId.HYPER_CORE)
    private val hasStarlightAegis = unlockedPowers.contains(PowerId.STARLIGHT_AEGIS)
    private val hasQuantumDrive = unlockedPowers.contains(PowerId.QUANTUM_DRIVE)
    private val hasGalacticStorm = unlockedPowers.contains(PowerId.GALACTIC_STORM)
    private val hasGodModeTitan = unlockedPowers.contains(PowerId.GOD_MODE_TITAN)

    private val scaledStats = hero.scaledStats(
        level = heroLevel,
        powerUpgrades = heroPowerUpgrades,
        speedUpgrades = heroSpeedUpgrades,
        energyUpgrades = heroEnergyUpgrades
    )
    private val levelDamageBonus =
        (if (hasOmegaAscension) 1.25f else 1f) *
            (if (hasPlasmaOverload) 1.15f else 1f) *
            (if (hasSupernovaMaster) 1.30f else 1f) *
            (if (hasInfiniteTitan) 1.45f else 1f) *
            (if (hasHyperCore) 1.20f else 1f) *
            (if (hasGodModeTitan) 1.50f else 1f)
    private val effectiveDashCooldown = scaledStats.dashCooldown *
        (if (hasLaunchShield) 0.75f else 1f) *
        (if (hasPhaseReflex) 0.78f else 1f) *
        (if (hasInfiniteTitan) 0.80f else 1f) *
        (if (hasQuantumDrive) 0.80f else 1f)
    val dashMaxCooldown: Float get() = effectiveDashCooldown
    private val dashInvulnDuration = if (hasPhaseReflex) 0.70f else 0.45f
    private val dashShockwaveRadius = if (hasDashShockwave) {
        if (hasGalacticStorm) 0.44f else if (hasStormSurge) 0.39f else 0.28f
    } else 0.12f
    private val magnetRadius = if (hasEnergyMagnet) 0.34f else 0.14f
    private val energyChargeMult = scaledStats.energyChargeMult *
        (if (hasEnergyMagnet) 1.32f else 1.0f) *
        (if (hasPlasmaOverload) 1.15f else 1.0f) *
        (if (hasApexBattery) 1.40f else 1.0f) *
        (if (hasHyperCore) 1.20f else 1.0f)
    private val bulletSpeedMult = (if (hasHyperCadence) 1.18f else 1.0f) *
        (if (hasSonicBarrage) 1.22f else 1.0f)
    private val cadenceMult = (if (hasHyperCadence) 0.75f else 1.0f) *
        (if (hasSonicBarrage) 0.82f else 1.0f) *
        (if (hasQuantumDrive) 0.80f else 1.0f)
    private val hasRegenShield = hasOmegaAscension || hasCosmicAegis || hasNovaCore || hasStarlightAegis
    private val shieldRegenInterval = when {
        hasStarlightAegis -> 6f
        hasCosmicAegis -> 9f
        hasNovaCore -> 14f
        else -> 18f
    }
    private val superBonusMult = (if (hasTitanFury) 1.35f else 1.0f) *
        (if (hasStormSurge) 1.30f else 1.0f) *
        (if (hasInfiniteTitan) 1.40f else 1.0f) *
        (if (hasGalacticStorm) 1.35f else 1.0f) *
        (if (hasGodModeTitan) 1.50f else 1.0f)

    // Stronger scaling enemy threat across ALL missions (main & side)
    private val diffMult = 1f + (mission.difficulty - 1) * 0.22f
    private val chapterBonus = if (mission.chapter > 0) (mission.chapter - 1) * 0.05f else 0.18f
    private val enemyHpScale = (1.22f + chapterBonus) * (1f + (mission.difficulty - 1) * 0.16f)
    private val enemyBulletSpeedScale = (1.14f + (mission.difficulty - 1) * 0.09f).coerceAtMost(1.58f)
    private var hazardTimer = (6.8f - mission.difficulty * 0.65f).coerceAtLeast(3.8f)
    private var bossEnraged = false

    private var orbitalFireTimer = 0.7f
    private var omegaShieldTimer = shieldRegenInterval

    private val playerMaxHp = (4 +
        (if (hasVitalArmor) 2 else 0) +
        (if (hasNovaCore) 1 else 0) +
        (if (hasTitanVitality) 2 else 0) +
        (if (hasInfiniteTitan) 1 else 0) +
        (if (hasStarlightAegis) 1 else 0) +
        (if (hasGodModeTitan) 1 else 0)).coerceAtMost(10)
    private var player = PlayerEntity(
        x = 0.5f,
        y = 0.78f,
        targetX = 0.5f,
        targetY = 0.78f,
        hp = playerMaxHp,
        maxHp = playerMaxHp,
        shieldActive = hasLaunchShield || hasCosmicAegis,
        energy = if (hasEnergyMagnet) 25f else 10f,
        hasOrbitalDrone = hasOrbitalPlasma || hasTwinOrbital
    )

    private val enemies = mutableListOf<EnemyEntity>()
    private val bullets = mutableListOf<BulletEntity>()
    private val powerUps = mutableListOf<PowerUpEntity>()
    private val particles = mutableListOf<ParticleEntity>()
    private val callouts = mutableListOf<CalloutEntity>()
    private val shockwaves = mutableListOf<ShockwaveEntity>()
    private val lightningBolts = mutableListOf<LightningBoltEntity>()
    private var blackHole: BlackHoleEntity? = null

    private var phase = GamePlayPhase.ACTIVE
    private var score = 0
    private var combo = 0
    private var maxCombo = 0
    private var comboTimer = 0f
    private var enemiesDefeated = 0
    private var objectiveProgress = 0
    private var timeRemaining: Float? = mission.timeLimitSec?.toFloat()
    private var civiliansAlive = 3
    private var escapedThieves = 0
    private var bossBannerTimer = 0f
    private var bossSpawned = false
    private var preBossKills = 0
    private var spawnTimer = 0.45f
    private var civilianSpawnTimer = 1.2f
    private var screenShake = 0f
    private var screenFlash = 0f
    private var flashColor = SolarGold
    private var scrollOffset = 0f
    private var statusAlert: String? = null
    private var statusAlertTimer = 0f
    private var elapsed = 0f
    private var shootSoundGate = 0f

    private val comicWords = listOf("¡POW!", "¡ZAS!", "¡BOOM!", "¡CRACK!", "¡PUM!")

    init {
        if (mission.objectiveType == ObjectiveType.DESTROY_CORES) {
            spawnPlasmaCores()
        } else if (mission.objectiveType == ObjectiveType.PROTECT_CIVILIANS) {
            showAlert("¡Protege los drones de auxilio!")
            spawnCivilianDrone(0.3f, 0.14f)
            spawnCivilianDrone(0.7f, 0.28f)
        } else if (mission.objectiveType == ObjectiveType.INTERCEPT_THIEVES) {
            showAlert("¡Detén a los ladrones!")
            spawnThiefDrone()
        } else if (mission.objectiveType == ObjectiveType.DEFEAT_VILLAIN && mission.villain != null) {
            showAlert("¡Llega ${mission.villain.displayName}!")
        } else {
            showAlert("¡Despeja la patrulla!")
        }
    }

    fun setDragTarget(nx: Float, ny: Float) {
        if (phase != GamePlayPhase.ACTIVE) return
        player = player.copy(
            targetX = nx.coerceIn(0.08f, 0.92f),
            targetY = ny.coerceIn(0.16f, 0.88f)
        )
    }

    fun triggerPause(paused: Boolean) {
        if (phase == GamePlayPhase.ACTIVE && paused) {
            phase = GamePlayPhase.PAUSED
        } else if (phase == GamePlayPhase.PAUSED && !paused) {
            phase = GamePlayPhase.ACTIVE
        }
    }

    fun triggerDash() {
        if (phase != GamePlayPhase.ACTIVE) return
        if (player.dashCooldownRemaining > 0f || player.empLockedTimer > 0f) return

        player = player.copy(
            dashTimer = 0.26f,
            invulnTimer = maxOf(player.invulnTimer, dashInvulnDuration),
            dashCooldownRemaining = effectiveDashCooldown
        )
        onDash()
        onVibrateLight()
        addCallout("¡FLASH!", player.x, player.y - 0.05f, hero.primaryColor, isBig = false)
        addShockwave(player.x, player.y, dashShockwaveRadius, hero.primaryColor, 0.32f)
        spawnParticles(player.x, player.y, hero.primaryColor, 12, 0.32f)

        if (hasDashShockwave) {
            // Clear nearby enemy projectiles & blast close villains
            bullets.removeAll { !it.isPlayer && hypot(it.x - player.x, it.y - player.y) < dashShockwaveRadius }
            val hitTargets = enemies.filter {
                it.kind != EnemyKind.CIVILIAN_DRONE && hypot(it.x - player.x, it.y - player.y) < dashShockwaveRadius
            }
            for (target in hitTargets) {
                damageEnemy(target.id, (45 * levelDamageBonus).toInt(), hero.primaryColor)
            }
            screenShake = maxOf(screenShake, 0.35f)
        }
    }

    fun triggerSuper() {
        if (phase != GamePlayPhase.ACTIVE) return
        if (player.energy < 100f) return

        val startEnergy = if (hasOmegaAscension) 15f else 0f
        val healedHp = if (hasVitalArmor && player.hp < player.maxHp) player.hp + 1 else player.hp
        if (healedHp > player.hp) {
            addCallout("+1 VIDA", player.x, player.y - 0.09f, EmeraldHero, isBig = false)
        }
        player = player.copy(hp = healedHp, energy = startEnergy, invulnTimer = maxOf(player.invulnTimer, 0.85f))
        onSuper()
        onVibrateHeavy()
        val ultMult = superBonusMult
        screenShake = 0.85f
        screenFlash = 0.65f
        flashColor = hero.primaryColor

        if (hasOmegaAscension || hasSupernovaMaster) {
            val volleyCount = if (hasSupernovaMaster) 12 else 8
            val omegaDmg = (65 * levelDamageBonus).toInt()
            for (k in 0 until volleyCount) {
                val angle = k * (PI * 2 / volleyCount).toFloat()
                bullets += BulletEntity(
                    id = nextId++,
                    x = player.x,
                    y = player.y,
                    vx = cos(angle) * 0.95f,
                    vy = sin(angle) * 0.95f,
                    damage = omegaDmg,
                    radius = 0.018f,
                    isPlayer = true,
                    color = SolarGold
                )
            }
            addShockwave(player.x, player.y, 0.62f, SolarGold, 0.45f)
        }

        when (hero) {
            HeroType.SOLARIUS -> {
                addCallout("¡SUPERNOVA!", 0.5f, 0.42f, SolarGold, isBig = true)
                addShockwave(player.x, player.y, 1.15f, SolarGold, 0.65f)
                addShockwave(player.x, player.y, 0.85f, SolarCrimson, 0.52f)
                bullets.removeAll { !it.isPlayer }
                spawnParticles(player.x, player.y, SolarGold, 36, 0.72f)
                val dmg = (145 * scaledStats.ultDamageMult * levelDamageBonus * ultMult).toInt()
                enemies.toList().filter { it.kind != EnemyKind.CIVILIAN_DRONE }.forEach {
                    damageEnemy(it.id, dmg, SolarGold)
                }
            }
            HeroType.CENTELLA -> {
                addCallout("¡TORMENTA!", 0.5f, 0.42f, VoltCyan, isBig = true)
                bullets.removeAll { !it.isPlayer }
                val targets = enemies.filter { it.kind != EnemyKind.CIVILIAN_DRONE }
                val dmg = (170 * scaledStats.ultDamageMult * levelDamageBonus * ultMult).toInt()
                targets.forEach { e ->
                    addLightningArc(player.x, player.y, e.x, e.y, VoltCyan)
                    spawnParticles(e.x, e.y, VoltCyan, 14, 0.45f)
                    damageEnemy(e.id, dmg, VoltCyan)
                }
                if (targets.isEmpty()) {
                    addLightningArc(player.x, player.y, 0.5f, 0.1f, VoltCyan)
                }
            }
            HeroType.VORTICE -> {
                addCallout("¡AGUJERO NEGRO!", 0.5f, 0.38f, NovaMagenta, isBig = true)
                blackHole = BlackHoleEntity(x = 0.5f, y = 0.42f, life = 2.6f, maxLife = 2.6f)
                addShockwave(0.5f, 0.42f, 0.65f, NovaViolet, 0.75f)
                val dmg = (110 * scaledStats.ultDamageMult * levelDamageBonus * ultMult).toInt()
                enemies.toList().filter { it.kind != EnemyKind.CIVILIAN_DRONE }.forEach {
                    damageEnemy(it.id, dmg, NovaViolet)
                }
            }
        }
    }

    fun step(rawDt: Float): GameSnapshot {
        val dt = rawDt.coerceIn(0f, 0.05f)
        if (phase != GamePlayPhase.ACTIVE) {
            return snapshot()
        }
        elapsed += dt
        scrollOffset = (scrollOffset + dt * 0.22f) % 1f
        shootSoundGate = (shootSoundGate - dt).coerceAtLeast(0f)

        // Timers
        if (screenShake > 0f) screenShake = (screenShake - dt * 2.4f).coerceAtLeast(0f)
        if (screenFlash > 0f) screenFlash = (screenFlash - dt * 2.2f).coerceAtLeast(0f)
        if (bossBannerTimer > 0f) bossBannerTimer = (bossBannerTimer - dt).coerceAtLeast(0f)
        if (statusAlertTimer > 0f) statusAlertTimer = (statusAlertTimer - dt).coerceAtLeast(0f)
        if (comboTimer > 0f) {
            comboTimer -= dt
            if (comboTimer <= 0f) combo = 0
        }

        timeRemaining = timeRemaining?.let {
            val next = (it - dt).coerceAtLeast(0f)
            if (next <= 0f && phase == GamePlayPhase.ACTIVE) {
                phase = GamePlayPhase.DEFEAT
                onHurt()
            }
            next
        }
        if (phase != GamePlayPhase.ACTIVE) {
            return snapshot()
        }

        updatePlayer(dt)
        updateBlackHole(dt)
        updateSpawning(dt)
        updateEnemies(dt)
        updateBullets(dt)
        updatePowerUps(dt)
        updateEffects(dt)
        checkMissionCompletion()

        return snapshot()
    }

    private fun updatePlayer(dt: Float) {
        val dx = player.targetX - player.x
        val dy = player.targetY - player.y
        val lerpSpeed = (if (player.dashTimer > 0f) 18.5f else 11.8f) * scaledStats.moveSpeed
        val moveX = dx * (lerpSpeed * dt).coerceAtMost(1f)
        val moveY = dy * (lerpSpeed * dt).coerceAtMost(1f)
        val newX = (player.x + moveX).coerceIn(0.08f, 0.92f)
        val newY = (player.y + moveY).coerceIn(0.16f, 0.88f)

        val dashT = (player.dashTimer - dt).coerceAtLeast(0f)
        val invT = (player.invulnTimer - dt).coerceAtLeast(0f)
        val empT = (player.empLockedTimer - dt).coerceAtLeast(0f)
        val cdMult = if (empT > 0f) 0.25f else 1.0f
        val dashCd = (player.dashCooldownRemaining - dt * cdMult).coerceAtLeast(0f)
        val odT = (player.overdriveTimer - dt).coerceAtLeast(0f)
        val fireCd = (player.fireCooldown - dt).coerceAtLeast(0f)
        val passiveEnergy = (player.energy + dt * 2.4f * energyChargeMult).coerceAtMost(100f)

        val nextOrbAngle = if (hasOrbitalPlasma || hasTwinOrbital) (player.orbitalAngle + dt * 3.4f) % (PI.toFloat() * 2f) else 0f
        var nextShield = player.shieldActive
        if (hasRegenShield && !nextShield) {
            omegaShieldTimer -= dt
            if (omegaShieldTimer <= 0f) {
                nextShield = true
                omegaShieldTimer = shieldRegenInterval
                addCallout(if (hasCosmicAegis) "¡ÉGIDA!" else "¡ESCUDO!", player.x, player.y - 0.08f, SolarGold)
                addShockwave(player.x, player.y, 0.24f, SolarGold, 0.32f)
                onPickup()
            }
        } else if (hasRegenShield && nextShield) {
            omegaShieldTimer = shieldRegenInterval
        }

        player = player.copy(
            x = newX,
            y = newY,
            vx = if (dt > 0f) moveX / dt else 0f,
            shieldActive = nextShield,
            dashTimer = dashT,
            invulnTimer = invT,
            empLockedTimer = empT,
            dashCooldownRemaining = dashCd,
            overdriveTimer = odT,
            fireCooldown = fireCd,
            energy = passiveEnergy,
            orbitalAngle = nextOrbAngle
        )

        if (hasOrbitalPlasma || hasTwinOrbital) {
            val ox = player.x + cos(nextOrbAngle) * 0.115f
            val oy = player.y + sin(nextOrbAngle) * 0.085f
            // Satellite intercepts incoming enemy bullets near its orbit
            bullets.removeAll { b ->
                !b.isPlayer && hypot(b.x - ox, b.y - oy) < 0.052f
            }
            orbitalFireTimer -= dt
            if (orbitalFireTimer <= 0f) {
                val target = enemies
                    .filter { it.kind != EnemyKind.CIVILIAN_DRONE && it.y > 0f }
                    .minByOrNull { hypot(it.x - ox, it.y - oy) }
                if (target != null) {
                    val tdx = target.x - ox
                    val tdy = target.y - oy
                    val tDist = hypot(tdx, tdy).coerceAtLeast(0.01f)
                    val orbDmgMult = if (hasTwinOrbital) 1.95f else 1.35f
                    bullets += BulletEntity(
                        id = nextId++,
                        x = ox,
                        y = oy,
                        vx = (tdx / tDist) * 1.15f * bulletSpeedMult,
                        vy = (tdy / tDist) * 1.15f * bulletSpeedMult,
                        damage = (scaledStats.bulletDamage * orbDmgMult * levelDamageBonus).toInt(),
                        radius = 0.014f,
                        isPlayer = true,
                        color = NovaViolet
                    )
                    orbitalFireTimer = if (hasTwinOrbital) 0.55f else 0.92f
                }
            }
        }

        if (dashT > 0f && rng.nextFloat() < 0.7f) {
            spawnParticles(player.x, player.y + 0.02f, hero.primaryColor, 1, 0.14f)
        }

        // Auto-fire
        if (player.fireCooldown <= 0f) {
            val interval = scaledStats.fireInterval * cadenceMult * if (player.overdriveTimer > 0f) 0.56f else 1.0f
            player = player.copy(fireCooldown = interval)
            fireHeroWeapons()
        }
    }

    private fun fireHeroWeapons() {
        val baseDmg = (scaledStats.bulletDamage * levelDamageBonus).toInt()
        when (hero) {
            HeroType.SOLARIUS -> {
                val offsets = if (hasReinforcedShot) listOf(-0.032f, 0f, 0.032f) else listOf(-0.022f, 0.022f)
                offsets.forEach { ox ->
                    bullets += BulletEntity(
                        id = nextId++,
                        x = player.x + ox,
                        y = player.y - 0.045f,
                        vx = ox * 1.4f * bulletSpeedMult,
                        vy = -1.18f * bulletSpeedMult,
                        damage = baseDmg,
                        radius = 0.014f,
                        isPlayer = true,
                        color = SolarGold
                    )
                }
            }
            HeroType.CENTELLA -> {
                val angles = if (hasReinforcedShot) {
                    listOf(-0.26f, -0.09f, 0.09f, 0.26f)
                } else {
                    listOf(-0.18f, 0f, 0.18f)
                }
                angles.forEach { vx ->
                    bullets += BulletEntity(
                        id = nextId++,
                        x = player.x,
                        y = player.y - 0.042f,
                        vx = vx * bulletSpeedMult,
                        vy = -1.32f * bulletSpeedMult,
                        damage = baseDmg,
                        radius = 0.012f,
                        isPlayer = true,
                        color = VoltCyan
                    )
                }
            }
            HeroType.VORTICE -> {
                val splash = if (hasReinforcedShot) 0.13f else 0.085f
                bullets += BulletEntity(
                    id = nextId++,
                    x = player.x,
                    y = player.y - 0.048f,
                    vx = 0f,
                    vy = -0.96f * bulletSpeedMult,
                    damage = baseDmg,
                    radius = if (hasReinforcedShot) 0.025f else 0.020f,
                    isPlayer = true,
                    color = NovaViolet,
                    splashRadius = splash
                )
            }
        }
        if (shootSoundGate <= 0f) {
            onShoot()
            shootSoundGate = 0.11f
        }
    }

    private fun updateBlackHole(dt: Float) {
        val bh = blackHole ?: return
        val nextLife = bh.life - dt
        if (nextLife <= 0f) {
            // Final detonation!
            addShockwave(bh.x, bh.y, 0.72f, NovaMagenta, 0.55f)
            spawnParticles(bh.x, bh.y, NovaMagenta, 30, 0.65f)
            onExplosion()
            screenShake = maxOf(screenShake, 0.55f)
            val detDmg = (85 * scaledStats.ultDamageMult * levelDamageBonus * if (hasTitanFury) 1.35f else 1f).toInt()
            enemies.toList().filter { it.kind != EnemyKind.CIVILIAN_DRONE }.forEach {
                if (hypot(it.x - bh.x, it.y - bh.y) < 0.45f) damageEnemy(it.id, detDmg, NovaMagenta)
            }
            blackHole = null
            return
        }
        blackHole = bh.copy(life = nextLife)
        // Pull enemy bullets in and erase
        bullets.removeAll { !it.isPlayer && hypot(it.x - bh.x, it.y - bh.y) < 0.25f }
        for (i in enemies.indices) {
            val e = enemies[i]
            if (e.kind == EnemyKind.CIVILIAN_DRONE || e.kind == EnemyKind.BOSS || e.kind == EnemyKind.PLASMA_CORE) continue
            val ddx = bh.x - e.x
            val ddy = bh.y - e.y
            val dist = hypot(ddx, ddy).coerceAtLeast(0.02f)
            if (dist < 0.55f) {
                enemies[i] = e.copy(x = e.x + (ddx / dist) * dt * 0.28f, y = e.y + (ddy / dist) * dt * 0.28f)
            }
        }
    }

    private fun updateSpawning(dt: Float) {
        // Periodic tactical hazard missile barrage on difficulty >= 2 to keep combat tense
        if (mission.difficulty >= 2) {
            hazardTimer -= dt
            if (hazardTimer <= 0f) {
                val missiles = if (mission.difficulty >= 4) 3 else 2
                showAlert("¡Alerta aérea!")
                repeat(missiles) { idx ->
                    val mx = (player.x + (idx - (missiles - 1) / 2f) * 0.22f + (rng.nextFloat() - 0.5f) * 0.06f)
                        .coerceIn(0.10f, 0.90f)
                    bullets += BulletEntity(
                        id = nextId++,
                        x = mx,
                        y = -0.02f,
                        vx = 0f,
                        vy = 0.44f * enemyBulletSpeedScale,
                        damage = 1,
                        radius = 0.021f,
                        isPlayer = false,
                        color = SolarCrimson,
                        isMissile = true
                    )
                }
                hazardTimer = (7.2f - mission.difficulty * 0.8f).coerceAtLeast(3.8f)
            }
        }

        val maxEnemies = (4 + mission.difficulty).coerceAtMost(8)
        val requiredPreBoss = 5 + (mission.difficulty / 2)

        when (mission.objectiveType) {
            ObjectiveType.DEFEAT_VILLAIN -> {
                if (!bossSpawned) {
                    spawnTimer -= dt
                    if (spawnTimer <= 0f && enemies.count { it.kind != EnemyKind.CIVILIAN_DRONE } < maxEnemies - 1) {
                        spawnStandardEnemy()
                        spawnTimer = (1.22f - mission.difficulty * 0.12f).coerceAtLeast(0.72f)
                    }
                    if (preBossKills >= requiredPreBoss) {
                        bossSpawned = true
                        bossBannerTimer = 2.4f
                        mission.villain?.let { spawnVillain(it) }
                    }
                } else {
                    // Reinforce boss fights with occasional escort drones
                    spawnTimer -= dt
                    if (spawnTimer <= 0f && enemies.count { it.kind != EnemyKind.BOSS && it.kind != EnemyKind.CIVILIAN_DRONE } < 2 + mission.difficulty / 2) {
                        spawnScout(rng.nextFloat() * 0.72f + 0.14f)
                        spawnTimer = (4.6f - mission.difficulty * 0.45f).coerceAtLeast(2.6f)
                    }
                }
            }
            ObjectiveType.DEFEAT_WAVE -> {
                spawnTimer -= dt
                val remaining = mission.targetCount - objectiveProgress
                val activeEnemies = enemies.count { it.kind != EnemyKind.CIVILIAN_DRONE }
                if (spawnTimer <= 0f && activeEnemies < maxEnemies && activeEnemies < remaining) {
                    spawnStandardEnemy()
                    spawnTimer = (1.0f - mission.difficulty * 0.10f).coerceAtLeast(0.58f)
                }
            }
            ObjectiveType.INTERCEPT_THIEVES -> {
                spawnTimer -= dt
                val activeThieves = enemies.count { it.kind == EnemyKind.THIEF_DRONE }
                if (spawnTimer <= 0f && activeThieves < 2 + (mission.difficulty / 3) && objectiveProgress + activeThieves < mission.targetCount) {
                    spawnThiefDrone()
                    spawnTimer = (2.0f - mission.difficulty * 0.12f).coerceAtLeast(1.35f)
                }
                if (rng.nextFloat() < dt * (0.45f + mission.difficulty * 0.08f) && enemies.count { it.kind == EnemyKind.SCOUT_DRONE } < 3) {
                    spawnScout(rng.nextFloat() * 0.7f + 0.15f)
                }
            }
            ObjectiveType.DESTROY_CORES -> {
                spawnTimer -= dt
                if (spawnTimer <= 0f && enemies.count { it.kind == EnemyKind.SCOUT_DRONE || it.kind == EnemyKind.HEAVY_GUNNER } < 3 + mission.difficulty / 2) {
                    spawnStandardEnemy()
                    spawnTimer = (1.75f - mission.difficulty * 0.15f).coerceAtLeast(1.05f)
                }
            }
            ObjectiveType.PROTECT_CIVILIANS -> {
                spawnTimer -= dt
                if (spawnTimer <= 0f && enemies.count { it.kind != EnemyKind.CIVILIAN_DRONE } < maxEnemies - 1) {
                    spawnStandardEnemy()
                    spawnTimer = (1.15f - mission.difficulty * 0.11f).coerceAtLeast(0.68f)
                }
                civilianSpawnTimer -= dt
                if (civilianSpawnTimer <= 0f && enemies.count { it.kind == EnemyKind.CIVILIAN_DRONE } < 2 && civiliansAlive > 0) {
                    spawnCivilianDrone(rng.nextFloat() * 0.6f + 0.2f, -0.06f)
                    civilianSpawnTimer = 6.0f
                }
            }
        }
    }

    private fun spawnStandardEnemy() {
        val diff = mission.difficulty
        val roll = rng.nextFloat()
        val x = rng.nextFloat() * 0.78f + 0.11f
        when {
            roll < 0.24f + diff * 0.06f -> {
                val hp = ((68 + diff * 24) * enemyHpScale).toInt()
                enemies += EnemyEntity(
                    id = nextId++,
                    kind = EnemyKind.HEAVY_GUNNER,
                    x = x,
                    y = -0.07f,
                    vx = 0f,
                    vy = 0.095f * diffMult.coerceAtMost(1.35f),
                    hp = hp,
                    maxHp = hp,
                    radius = 0.052f,
                    fireTimer = (1.05f - diff * 0.08f).coerceAtLeast(0.65f),
                    phaseOffset = rng.nextFloat() * 6f
                )
            }
            roll < 0.50f + diff * 0.06f -> {
                val hp = ((40 + diff * 14) * enemyHpScale).toInt()
                enemies += EnemyEntity(
                    id = nextId++,
                    kind = EnemyKind.SHADOW_DIVER,
                    x = x,
                    y = -0.07f,
                    vx = 0f,
                    vy = 0.25f * diffMult.coerceAtMost(1.38f),
                    hp = hp,
                    maxHp = hp,
                    radius = 0.038f,
                    fireTimer = 1.6f,
                    phaseOffset = rng.nextFloat() * 6f
                )
            }
            else -> spawnScout(x)
        }
    }

    private fun spawnScout(x: Float) {
        val diff = mission.difficulty
        val hp = ((30 + diff * 11) * enemyHpScale).toInt()
        enemies += EnemyEntity(
            id = nextId++,
            kind = EnemyKind.SCOUT_DRONE,
            x = x,
            y = -0.06f,
            vx = 0f,
            vy = (0.16f + rng.nextFloat() * 0.06f) * diffMult.coerceAtMost(1.32f),
            hp = hp,
            maxHp = hp,
            radius = 0.036f,
            fireTimer = (1.15f - diff * 0.10f).coerceAtLeast(0.65f) + rng.nextFloat() * 0.45f,
            phaseOffset = rng.nextFloat() * 6.28f
        )
    }

    private fun spawnThiefDrone() {
        val fromLeft = rng.nextBoolean()
        val speed = (0.19f + mission.difficulty * 0.015f).coerceAtMost(0.27f)
        val hp = ((66 + mission.difficulty * 18) * enemyHpScale).toInt()
        enemies += EnemyEntity(
            id = nextId++,
            kind = EnemyKind.THIEF_DRONE,
            x = if (fromLeft) -0.05f else 1.05f,
            y = 0.22f + rng.nextFloat() * 0.24f,
            vx = if (fromLeft) speed else -speed,
            vy = -0.018f,
            hp = hp,
            maxHp = hp,
            radius = 0.044f,
            fireTimer = 2.0f
        )
    }

    private fun spawnPlasmaCores() {
        val hp = ((210 + mission.difficulty * 42) * enemyHpScale).toInt()
        listOf(0.24f to 0.26f, 0.50f to 0.20f, 0.76f to 0.26f).forEachIndexed { idx, (cx, cy) ->
            enemies += EnemyEntity(
                id = nextId++,
                kind = EnemyKind.PLASMA_CORE,
                x = cx,
                y = cy,
                vx = 0f,
                vy = 0f,
                hp = hp,
                maxHp = hp,
                radius = 0.058f,
                fireTimer = 1.35f + idx * 0.45f,
                phaseOffset = idx * 1.4f
            )
        }
    }

    private fun spawnCivilianDrone(x: Float, y: Float) {
        enemies += EnemyEntity(
            id = nextId++,
            kind = EnemyKind.CIVILIAN_DRONE,
            x = x,
            y = y,
            vx = if (rng.nextBoolean()) 0.07f else -0.07f,
            vy = 0.045f,
            hp = 90,
            maxHp = 90,
            radius = 0.036f
        )
    }

    private fun spawnVillain(villain: VillainType) {
        bossEnraged = false
        val syncLevel = maxOf(mission.chapter.coerceAtLeast(1), heroLevel)
        val vStats = villain.scaledStats(syncLevel)
        val scaledBossHp = (vStats.maxHp * (1.12f + (mission.difficulty - 1) * 0.08f)).toInt()
        enemies += EnemyEntity(
            id = nextId++,
            kind = EnemyKind.BOSS,
            x = 0.5f,
            y = -0.14f,
            vx = (0.14f + mission.difficulty * 0.012f) * vStats.speedMult,
            vy = 0.16f * vStats.speedMult.coerceAtMost(1.25f),
            hp = scaledBossHp,
            maxHp = scaledBossHp,
            radius = 0.088f,
            fireTimer = (1.18f / vStats.fireRateMult).coerceAtLeast(0.75f),
            specialTimer = (3.2f / vStats.fireRateMult).coerceAtLeast(2.2f),
            villainType = villain
        )
        addCallout("¡${villain.displayName.uppercase()} NV.$syncLevel!", 0.5f, 0.28f, villain.primaryColor, isBig = true)
        onBossSpawn(villain)
        screenShake = 0.45f
    }

    private fun updateEnemies(dt: Float) {
        val toRemove = mutableListOf<Int>()
        for (i in enemies.indices) {
            var e = enemies[i]
            val age = e.age + dt
            val flash = (e.hitFlash - dt * 6f).coerceAtLeast(0f)
            var x = e.x
            var y = e.y
            var vx = e.vx
            var vy = e.vy
            var fireTimer = e.fireTimer - dt
            var specialTimer = e.specialTimer - dt
            var specialState = e.specialState
            var armored = e.armored
            var telegraphX = e.telegraphX
            var telegraphTimer = e.telegraphTimer
            var beamActiveTimer = e.beamActiveTimer

            when (e.kind) {
                EnemyKind.SCOUT_DRONE -> {
                    x += sin(age * 2.9f + e.phaseOffset) * dt * 0.20f
                    y += vy * dt
                    if (fireTimer <= 0f && y > 0.08f && y < 0.72f) {
                        fireAimedBullet(x, y + 0.03f, 0.44f * enemyBulletSpeedScale, DangerRed, 0.013f)
                        fireTimer = (1.55f - mission.difficulty * 0.10f).coerceAtLeast(0.95f) + rng.nextFloat() * 0.5f
                    }
                    if (y > 1.12f) toRemove += e.id
                }
                EnemyKind.HEAVY_GUNNER -> {
                    y = if (y < 0.26f + (e.phaseOffset % 0.18f)) y + vy * dt else y + sin(age * 1.6f) * dt * 0.05f
                    x += sin(age * 1.3f + e.phaseOffset) * dt * 0.11f
                    if (fireTimer <= 0f && y > 0.06f) {
                        fireEnemyBullet(x, y + 0.04f, -0.16f, 0.40f * enemyBulletSpeedScale, AmberAlert, 0.016f)
                        fireEnemyBullet(x, y + 0.04f, 0f, 0.43f * enemyBulletSpeedScale, AmberAlert, 0.016f)
                        fireEnemyBullet(x, y + 0.04f, 0.16f, 0.40f * enemyBulletSpeedScale, AmberAlert, 0.016f)
                        fireTimer = (1.55f - mission.difficulty * 0.09f).coerceAtLeast(1.05f)
                    }
                }
                EnemyKind.SHADOW_DIVER -> {
                    val targetDx = (player.x - x)
                    vx = (vx + targetDx * dt * 1.35f).coerceIn(-0.36f, 0.36f)
                    x += vx * dt
                    y += vy * dt
                    if (y > 1.12f) toRemove += e.id
                }
                EnemyKind.THIEF_DRONE -> {
                    x += vx * dt
                    y += sin(age * 4.2f) * dt * 0.10f + vy * dt
                    if (x < -0.14f || x > 1.14f) {
                        escapedThieves++
                        addCallout("¡ESCAPÓ!", x.coerceIn(0.18f, 0.82f), y.coerceIn(0.2f, 0.6f), DangerRed)
                        toRemove += e.id
                    }
                }
                EnemyKind.PLASMA_CORE -> {
                    x += sin(age * 1.5f + e.phaseOffset) * dt * 0.032f
                    if (fireTimer <= 0f) {
                        for (a in 0 until 8) {
                            val angle = a * (PI * 2 / 8).toFloat() + age
                            fireEnemyBullet(x, y, cos(angle) * 0.32f * enemyBulletSpeedScale, sin(angle) * 0.32f * enemyBulletSpeedScale, NovaMagenta, 0.014f)
                        }
                        fireTimer = (2.1f - mission.difficulty * 0.10f).coerceAtLeast(1.45f)
                    }
                }
                EnemyKind.CIVILIAN_DRONE -> {
                    x += vx * dt
                    if (x < 0.14f || x > 0.86f) vx = -vx
                    y += vy * dt
                    if (y > 0.86f) {
                        toRemove += e.id
                    }
                }
                EnemyKind.VILLAIN_CLONE -> {
                    x += sin(age * 2.8f + e.phaseOffset) * dt * 0.24f
                    y = 0.24f + cos(age * 1.9f + e.phaseOffset) * 0.09f
                    if (fireTimer <= 0f) {
                        fireAimedBullet(x - 0.02f, y, 0.44f * enemyBulletSpeedScale, NovaMagenta, 0.014f)
                        fireAimedBullet(x + 0.02f, y, 0.42f * enemyBulletSpeedScale, NovaMagenta, 0.014f)
                        fireTimer = 1.65f
                    }
                }
                EnemyKind.BOSS -> {
                    val vt = e.villainType ?: VillainType.DRONE_COMMANDER
                    // Trigger Enrage Mode once boss drops below 45% HP
                    if (!bossEnraged && e.hp.toFloat() / e.maxHp.coerceAtLeast(1) < 0.45f) {
                        bossEnraged = true
                        addCallout("¡MODO FURIA!", x, y + 0.04f, SolarCrimson, isBig = true)
                        showAlert("¡${vt.displayName} enfureció!")
                        addShockwave(x, y, 0.46f, vt.accentColor, 0.55f)
                        screenShake = maxOf(screenShake, 0.65f)
                        vx *= 1.38f
                    }
                    val enrageSpeed = if (bossEnraged) 1.32f else 1.0f
                    if (y < 0.21f) {
                        y += 0.16f * dt
                    } else {
                        x += vx * dt
                        if (x < 0.20f || x > 0.80f) vx = -vx
                        y = 0.21f + sin(age * 1.95f * enrageSpeed) * 0.036f
                    }
                    if (bossEnraged) {
                        fireTimer -= dt * 0.28f
                        specialTimer -= dt * 0.26f
                    }

                    // Primary boss pattern
                    if (fireTimer <= 0f && y > 0.10f) {
                        when (vt) {
                            VillainType.DRONE_COMMANDER -> {
                                val count = 5
                                for (k in 0 until count) {
                                    val spread = -0.34f + (k.toFloat() / (count - 1)) * 0.68f
                                    fireEnemyBullet(x, y + 0.05f, spread, 0.42f * enemyBulletSpeedScale, SolarGold, 0.015f)
                                }
                                fireTimer = 1.65f
                            }
                            VillainType.ELECTRO_MIND -> {
                                listOf(-0.18f, 0.18f).forEachIndexed { idx, ox ->
                                    bullets += BulletEntity(
                                        id = nextId++,
                                        x = x + ox,
                                        y = y + 0.05f,
                                        vx = 0f,
                                        vy = 0.44f * enemyBulletSpeedScale,
                                        damage = 1,
                                        radius = 0.016f,
                                        isPlayer = false,
                                        color = VoltCyan,
                                        isZigzag = true,
                                        zigzagPhase = idx * 3.14f,
                                        baseX = x + ox
                                    )
                                }
                                fireTimer = 1.45f
                            }
                            VillainType.IRON_TITAN -> {
                                fireAimedBullet(x - 0.04f, y + 0.05f, 0.44f * enemyBulletSpeedScale, SolarCrimson, 0.016f)
                                fireAimedBullet(x + 0.04f, y + 0.05f, 0.44f * enemyBulletSpeedScale, SolarCrimson, 0.016f)
                                fireTimer = 1.35f
                            }
                            VillainType.EMPRESS_UMBRA -> {
                                for (k in -2..2) {
                                    fireEnemyBullet(x, y + 0.05f, k * 0.16f, 0.40f * enemyBulletSpeedScale, NovaMagenta, 0.015f)
                                }
                                fireTimer = 1.5f
                            }
                            VillainType.SOLAR_SENTINEL -> {
                                for (k in -2..2) {
                                    fireEnemyBullet(x, y + 0.05f, k * 0.18f, 0.46f * enemyBulletSpeedScale, SolarGold, 0.016f)
                                }
                                fireTimer = 1.35f
                            }
                            VillainType.CHRONO_VORTEX -> {
                                listOf(-0.22f, 0f, 0.22f).forEachIndexed { idx, ox ->
                                    bullets += BulletEntity(
                                        id = nextId++,
                                        x = x + ox,
                                        y = y + 0.05f,
                                        vx = 0f,
                                        vy = 0.45f * enemyBulletSpeedScale,
                                        damage = 1,
                                        radius = 0.016f,
                                        isPlayer = false,
                                        color = VoltCyan,
                                        isZigzag = true,
                                        zigzagPhase = idx * 2.1f,
                                        baseX = x + ox
                                    )
                                }
                                fireTimer = 1.4f
                            }
                            VillainType.CRIMSON_OVERLORD -> {
                                listOf(-0.08f, 0f, 0.08f).forEach { ox ->
                                    fireAimedBullet(x + ox, y + 0.05f, 0.46f * enemyBulletSpeedScale, SolarCrimson, 0.016f)
                                }
                                fireTimer = 1.3f
                            }
                            VillainType.OMEGA_NEXUS -> {
                                for (k in -3..3) {
                                    fireEnemyBullet(x, y + 0.05f, k * 0.13f, 0.44f * enemyBulletSpeedScale, NovaMagenta, 0.015f)
                                }
                                fireTimer = 1.3f
                            }
                            VillainType.FROST_SPECTER -> {
                                for (k in -2..2) {
                                    fireEnemyBullet(x, y + 0.05f, k * 0.19f, 0.48f * enemyBulletSpeedScale, Color(0xFF40C4FF), 0.015f)
                                }
                                fireTimer = 1.25f
                            }
                            VillainType.VENOM_VIPER -> {
                                listOf(-0.20f, 0.20f).forEachIndexed { idx, ox ->
                                    bullets += BulletEntity(
                                        id = nextId++,
                                        x = x + ox,
                                        y = y + 0.05f,
                                        vx = 0f,
                                        vy = 0.46f * enemyBulletSpeedScale,
                                        damage = 1,
                                        radius = 0.016f,
                                        isPlayer = false,
                                        color = Color(0xFF76FF03),
                                        isZigzag = true,
                                        zigzagPhase = idx * 3.14f,
                                        baseX = x + ox
                                    )
                                }
                                fireAimedBullet(x, y + 0.05f, 0.46f * enemyBulletSpeedScale, Color(0xFF00E676), 0.015f)
                                fireTimer = 1.25f
                            }
                            VillainType.VOID_ARCHITECT -> {
                                for (k in -3..3) {
                                    fireEnemyBullet(x, y + 0.05f, k * 0.14f, 0.46f * enemyBulletSpeedScale, Color(0xFF651FFF), 0.015f)
                                }
                                fireAimedBullet(x, y + 0.06f, 0.50f * enemyBulletSpeedScale, SolarCrimson, 0.017f)
                                fireTimer = 1.2f
                            }
                        }
                    }

                    // Unique supervillain special ability!
                    if (specialTimer <= 0f && y > 0.14f) {
                        when (vt) {
                            VillainType.DRONE_COMMANDER -> {
                                // Spinning shield burst
                                addShockwave(x, y, 0.34f, SolarGold, 0.45f)
                                for (k in 0 until 10) {
                                    val angle = k * (PI * 2 / 10).toFloat() + age
                                    fireEnemyBullet(x, y, cos(angle) * 0.34f, sin(angle) * 0.34f, AmberAlert, 0.014f)
                                }
                                showAlert("¡Escudo Giratorio!")
                                specialTimer = 4.6f
                            }
                            VillainType.ELECTRO_MIND -> {
                                // EMP pulse bullet aimed at player
                                addShockwave(x, y, 0.38f, VoltCyan, 0.45f)
                                val dx = player.x - x
                                val dy = player.y - y
                                val d = hypot(dx, dy).coerceAtLeast(0.01f)
                                bullets += BulletEntity(
                                    id = nextId++,
                                    x = x,
                                    y = y + 0.04f,
                                    vx = dx / d * 0.40f,
                                    vy = dy / d * 0.40f,
                                    damage = 1,
                                    radius = 0.032f,
                                    isPlayer = false,
                                    color = VoltCyan,
                                    isEmp = true
                                )
                                addLightningArc(x, y, x + (rng.nextFloat() - 0.5f) * 0.4f, y + 0.3f, VoltCyan)
                                showAlert("¡Pulso EMP!")
                                specialTimer = 4.8f
                            }
                            VillainType.IRON_TITAN -> {
                                if (specialState == 0) {
                                    armored = true
                                    specialState = 1
                                    showAlert("¡Blindaje Reactivo!")
                                    addShockwave(x, y, 0.25f, SolarGold, 0.4f)
                                    specialTimer = 3.2f
                                } else {
                                    armored = false
                                    specialState = 0
                                    showAlert("¡Lluvia de Misiles!")
                                    listOf(0.18f, 0.38f, 0.62f, 0.82f).forEach { mx ->
                                        bullets += BulletEntity(
                                            id = nextId++,
                                            x = mx,
                                            y = 0.04f,
                                            vx = 0f,
                                            vy = 0.48f,
                                            damage = 1,
                                            radius = 0.022f,
                                            isPlayer = false,
                                            color = SolarCrimson,
                                            isMissile = true
                                        )
                                    }
                                    specialTimer = 4.2f
                                }
                            }
                            VillainType.EMPRESS_UMBRA -> {
                                if (specialState == 0) {
                                    specialState = 1
                                    if (enemies.count { it.kind == EnemyKind.VILLAIN_CLONE } < 2) {
                                        showAlert("¡Clones Sombríos!")
                                        listOf(-0.22f, 0.22f).forEachIndexed { idx, ox ->
                                            enemies += EnemyEntity(
                                                id = nextId++,
                                                kind = EnemyKind.VILLAIN_CLONE,
                                                x = (x + ox).coerceIn(0.15f, 0.85f),
                                                y = 0.26f,
                                                vx = 0f,
                                                vy = 0f,
                                                hp = 95,
                                                maxHp = 95,
                                                radius = 0.046f,
                                                phaseOffset = idx * 3.14f,
                                                fireTimer = 1.4f
                                            )
                                        }
                                    }
                                    specialTimer = 4.4f
                                } else {
                                    specialState = 0
                                    telegraphX = player.x
                                    telegraphTimer = 1.15f
                                    showAlert("¡Rayo de Eclipse!")
                                    specialTimer = 5.4f
                                }
                            }
                            VillainType.SOLAR_SENTINEL -> {
                                if (specialState == 0) {
                                    armored = true
                                    specialState = 1
                                    showAlert("¡Coraza Solar!")
                                    addShockwave(x, y, 0.28f, SolarGold, 0.42f)
                                    specialTimer = 3.0f
                                } else {
                                    armored = false
                                    specialState = 0
                                    for (k in 0 until 12) {
                                        val angle = k * (PI * 2 / 12).toFloat() + age
                                        fireEnemyBullet(x, y, cos(angle) * 0.36f, sin(angle) * 0.36f, SolarGold, 0.015f)
                                    }
                                    showAlert("¡Aros Solares!")
                                    specialTimer = 4.2f
                                }
                            }
                            VillainType.CHRONO_VORTEX -> {
                                addShockwave(x, y, 0.40f, NovaViolet, 0.48f)
                                val dx = player.x - x
                                val dy = player.y - y
                                val d = hypot(dx, dy).coerceAtLeast(0.01f)
                                bullets += BulletEntity(
                                    id = nextId++,
                                    x = x,
                                    y = y + 0.04f,
                                    vx = dx / d * 0.42f,
                                    vy = dy / d * 0.42f,
                                    damage = 1,
                                    radius = 0.032f,
                                    isPlayer = false,
                                    color = VoltCyan,
                                    isEmp = true
                                )
                                for (k in 0 until 8) {
                                    val angle = k * (PI * 2 / 8).toFloat() - age
                                    fireEnemyBullet(x, y, cos(angle) * 0.34f, sin(angle) * 0.34f, NovaViolet, 0.014f)
                                }
                                showAlert("¡Tormenta Temporal!")
                                specialTimer = 4.4f
                            }
                            VillainType.CRIMSON_OVERLORD -> {
                                if (specialState == 0) {
                                    specialState = 1
                                    showAlert("¡Bombardeo Carmesí!")
                                    listOf(0.14f, 0.32f, 0.50f, 0.68f, 0.86f).forEach { mx ->
                                        bullets += BulletEntity(
                                            id = nextId++,
                                            x = mx,
                                            y = 0.04f,
                                            vx = 0f,
                                            vy = 0.50f,
                                            damage = 1,
                                            radius = 0.022f,
                                            isPlayer = false,
                                            color = SolarCrimson,
                                            isMissile = true
                                        )
                                    }
                                    specialTimer = 4.0f
                                } else {
                                    specialState = 0
                                    if (enemies.count { it.kind == EnemyKind.VILLAIN_CLONE } < 2) {
                                        showAlert("¡Guardia Carmesí!")
                                        listOf(-0.24f, 0.24f).forEachIndexed { idx, ox ->
                                            enemies += EnemyEntity(
                                                id = nextId++,
                                                kind = EnemyKind.VILLAIN_CLONE,
                                                x = (x + ox).coerceIn(0.15f, 0.85f),
                                                y = 0.26f,
                                                vx = 0f,
                                                vy = 0f,
                                                hp = 115,
                                                maxHp = 115,
                                                radius = 0.046f,
                                                phaseOffset = idx * 3.14f,
                                                fireTimer = 1.2f
                                            )
                                        }
                                    }
                                    specialTimer = 4.5f
                                }
                            }
                            VillainType.OMEGA_NEXUS -> {
                                when (specialState) {
                                    0 -> {
                                        armored = true
                                        specialState = 1
                                        addShockwave(x, y, 0.34f, SolarGold, 0.45f)
                                        showAlert("¡Blindaje Omega!")
                                        specialTimer = 3.0f
                                    }
                                    1 -> {
                                        armored = false
                                        specialState = 2
                                        val dx = player.x - x
                                        val dy = player.y - y
                                        val d = hypot(dx, dy).coerceAtLeast(0.01f)
                                        bullets += BulletEntity(
                                            id = nextId++,
                                            x = x,
                                            y = y + 0.04f,
                                            vx = dx / d * 0.44f,
                                            vy = dy / d * 0.44f,
                                            damage = 1,
                                            radius = 0.032f,
                                            isPlayer = false,
                                            color = VoltCyan,
                                            isEmp = true
                                        )
                                        showAlert("¡Pulso Omega!")
                                        specialTimer = 3.4f
                                    }
                                    else -> {
                                        specialState = 0
                                        telegraphX = player.x
                                        telegraphTimer = 1.05f
                                        showAlert("¡Eclipse Final!")
                                        specialTimer = 4.6f
                                    }
                                }
                            }
                            VillainType.FROST_SPECTER -> {
                                if (specialState == 0) {
                                    specialState = 1
                                    addShockwave(x, y, 0.36f, Color(0xFF40C4FF), 0.44f)
                                    for (k in 0 until 12) {
                                        val angle = k * (PI * 2 / 12).toFloat() + age
                                        fireEnemyBullet(x, y, cos(angle) * 0.38f, sin(angle) * 0.38f, Color(0xFFE1F5FE), 0.014f)
                                    }
                                    showAlert("¡Ventisca Glacial!")
                                    specialTimer = 4.0f
                                } else {
                                    specialState = 0
                                    val dx = player.x - x
                                    val dy = player.y - y
                                    val d = hypot(dx, dy).coerceAtLeast(0.01f)
                                    bullets += BulletEntity(
                                        id = nextId++,
                                        x = x,
                                        y = y + 0.04f,
                                        vx = dx / d * 0.46f,
                                        vy = dy / d * 0.46f,
                                        damage = 1,
                                        radius = 0.032f,
                                        isPlayer = false,
                                        color = Color(0xFF40C4FF),
                                        isEmp = true
                                    )
                                    showAlert("¡EMP Helado!")
                                    specialTimer = 4.2f
                                }
                            }
                            VillainType.VENOM_VIPER -> {
                                if (specialState == 0) {
                                    specialState = 1
                                    if (enemies.count { it.kind == EnemyKind.VILLAIN_CLONE } < 2) {
                                        showAlert("¡Víboras Sombra!")
                                        listOf(-0.24f, 0.24f).forEachIndexed { idx, ox ->
                                            enemies += EnemyEntity(
                                                id = nextId++,
                                                kind = EnemyKind.VILLAIN_CLONE,
                                                x = (x + ox).coerceIn(0.15f, 0.85f),
                                                y = 0.25f,
                                                vx = 0f,
                                                vy = 0f,
                                                hp = 120,
                                                maxHp = 120,
                                                radius = 0.046f,
                                                phaseOffset = idx * 3.14f,
                                                fireTimer = 1.15f
                                            )
                                        }
                                    }
                                    specialTimer = 4.4f
                                } else {
                                    specialState = 0
                                    showAlert("¡Agujas Ácidas!")
                                    for (k in 0 until 10) {
                                        val angle = k * (PI * 2 / 10).toFloat() - age
                                        fireEnemyBullet(x, y, cos(angle) * 0.40f, sin(angle) * 0.40f, Color(0xFF76FF03), 0.015f)
                                    }
                                    specialTimer = 3.8f
                                }
                            }
                            VillainType.VOID_ARCHITECT -> {
                                when (specialState) {
                                    0 -> {
                                        armored = true
                                        specialState = 1
                                        addShockwave(x, y, 0.38f, Color(0xFF651FFF), 0.45f)
                                        showAlert("¡Coraza Dimensional!")
                                        specialTimer = 2.8f
                                    }
                                    1 -> {
                                        armored = false
                                        specialState = 2
                                        showAlert("¡Lluvia del Vacío!")
                                        listOf(0.14f, 0.32f, 0.50f, 0.68f, 0.86f).forEach { mx ->
                                            bullets += BulletEntity(
                                                id = nextId++,
                                                x = mx,
                                                y = 0.04f,
                                                vx = 0f,
                                                vy = 0.52f,
                                                damage = 1,
                                                radius = 0.022f,
                                                isPlayer = false,
                                                color = Color(0xFF651FFF),
                                                isMissile = true
                                            )
                                        }
                                        specialTimer = 3.6f
                                    }
                                    else -> {
                                        specialState = 0
                                        telegraphX = player.x
                                        telegraphTimer = 0.98f
                                        showAlert("¡Eclipse del Vacío!")
                                        specialTimer = 4.4f
                                    }
                                }
                            }
                        }
                    }

                    // Handle Eclipse Beam telegraph & active beam
                    if (telegraphTimer > 0f) {
                        telegraphTimer -= dt
                        if (telegraphTimer <= 0f) {
                            beamActiveTimer = 0.95f
                            screenShake = maxOf(screenShake, 0.4f)
                        }
                    }
                    if (beamActiveTimer > 0f) {
                        beamActiveTimer -= dt
                        if (abs(player.x - telegraphX) < 0.068f && player.y > 0.20f) {
                            hurtPlayer()
                        }
                    }
                }
            }

            // Player collision with enemy
            if (e.kind != EnemyKind.CIVILIAN_DRONE &&
                hypot(e.x - player.x, e.y - player.y) < e.radius + 0.036f
            ) {
                hurtPlayer()
            }

            enemies[i] = e.copy(
                x = x.coerceIn(if (e.kind == EnemyKind.THIEF_DRONE) -0.2f else 0.06f, if (e.kind == EnemyKind.THIEF_DRONE) 1.2f else 0.94f),
                y = y,
                vx = vx,
                vy = vy,
                age = age,
                hitFlash = flash,
                fireTimer = fireTimer,
                specialTimer = specialTimer,
                specialState = specialState,
                armored = armored,
                telegraphX = telegraphX,
                telegraphTimer = telegraphTimer,
                beamActiveTimer = beamActiveTimer
            )
        }
        enemies.removeAll { it.id in toRemove }
    }

    private fun fireEnemyBullet(x: Float, y: Float, vx: Float, vy: Float, color: Color, radius: Float) {
        bullets += BulletEntity(
            id = nextId++,
            x = x,
            y = y,
            vx = vx,
            vy = vy,
            damage = 1,
            radius = radius,
            isPlayer = false,
            color = color
        )
    }

    private fun fireAimedBullet(x: Float, y: Float, speed: Float, color: Color, radius: Float) {
        val dx = player.x - x
        val dy = player.y - y
        val d = hypot(dx, dy).coerceAtLeast(0.01f)
        fireEnemyBullet(x, y, dx / d * speed, dy / d * speed, color, radius)
    }

    private fun updateBullets(dt: Float) {
        val removed = mutableSetOf<Int>()
        for (i in bullets.indices) {
            val b = bullets[i]
            val nextY = b.y + b.vy * dt
            val nextX = if (b.isZigzag) {
                b.baseX + sin(elapsed * 10f + b.zigzagPhase) * 0.085f
            } else {
                b.x + b.vx * dt
            }
            if (nextY < -0.06f || nextY > 1.08f || nextX < -0.08f || nextX > 1.08f) {
                removed += b.id
                continue
            }
            bullets[i] = b.copy(x = nextX, y = nextY)

            if (b.isPlayer) {
                val hit = enemies.firstOrNull {
                    it.kind != EnemyKind.CIVILIAN_DRONE &&
                        hypot(it.x - nextX, it.y - nextY) < it.radius + b.radius + 0.012f
                }
                if (hit != null) {
                    removed += b.id
                    if (b.splashRadius > 0f) {
                        addShockwave(nextX, nextY, b.splashRadius, b.color, 0.25f)
                        enemies.toList().filter {
                            it.kind != EnemyKind.CIVILIAN_DRONE &&
                                hypot(it.x - nextX, it.y - nextY) < b.splashRadius + it.radius
                        }.forEach { splashTarget ->
                            damageEnemy(splashTarget.id, b.damage, b.color)
                        }
                    } else {
                        damageEnemy(hit.id, b.damage, b.color)
                    }
                    spawnParticles(nextX, nextY, b.color, 4, 0.18f)
                }
            } else {
                // Enemy bullet hitting player
                if (hypot(nextX - player.x, nextY - player.y) < b.radius + 0.032f) {
                    removed += b.id
                    val tookDamage = hurtPlayer()
                    if (tookDamage && b.isEmp && phase == GamePlayPhase.ACTIVE) {
                        player = player.copy(empLockedTimer = 2.6f, dashCooldownRemaining = maxOf(player.dashCooldownRemaining, 1.8f))
                        showAlert("¡EMP! Impulso bloqueado")
                        addLightningArc(player.x - 0.05f, player.y, player.x + 0.05f, player.y, VoltCyan)
                    }
                } else {
                    // Enemy bullet hitting civilian drone during rescue mission
                    val civ = enemies.firstOrNull {
                        it.kind == EnemyKind.CIVILIAN_DRONE &&
                            hypot(it.x - nextX, it.y - nextY) < it.radius + b.radius
                    }
                    if (civ != null) {
                        removed += b.id
                        val nextHp = civ.hp - 18
                        if (nextHp <= 0) {
                            civiliansAlive = (civiliansAlive - 1).coerceAtLeast(0)
                            enemies.removeAll { it.id == civ.id }
                            onExplosion()
                            onVibrateHeavy()
                            addCallout("¡CAÍDO!", civ.x, civ.y, DangerRed)
                            spawnParticles(civ.x, civ.y, DangerRed, 14, 0.36f)
                            if (civiliansAlive <= 0) {
                                phase = GamePlayPhase.DEFEAT
                            }
                        } else {
                            val idx = enemies.indexOfFirst { it.id == civ.id }
                            if (idx >= 0) enemies[idx] = civ.copy(hp = nextHp, hitFlash = 1f)
                        }
                    }
                }
            }
        }
        bullets.removeAll { it.id in removed }
    }

    private fun damageEnemy(enemyId: Int, rawDamage: Int, color: Color) {
        val idx = enemies.indexOfFirst { it.id == enemyId }
        if (idx < 0) return
        val e = enemies[idx]
        val finalDmg = if (e.armored) (rawDamage * 0.45f).toInt().coerceAtLeast(2) else rawDamage
        val newHp = e.hp - finalDmg
        if (newHp <= 0) {
            enemies.removeAt(idx)
            onEnemyDefeated(e, color)
        } else {
            enemies[idx] = e.copy(hp = newHp, hitFlash = 1f)
            if (rng.nextFloat() < 0.25f) onHit()
        }
    }

    private fun onEnemyDefeated(e: EnemyEntity, color: Color) {
        enemiesDefeated++
        combo++
        maxCombo = maxOf(maxCombo, combo)
        comboTimer = 3.2f
        val mult = 1 + (combo / 5).coerceAtMost(4)
        val basePts = when (e.kind) {
            EnemyKind.BOSS -> 1500
            EnemyKind.PLASMA_CORE -> 400
            EnemyKind.THIEF_DRONE -> 260
            EnemyKind.HEAVY_GUNNER -> 180
            EnemyKind.VILLAIN_CLONE -> 200
            else -> 100
        }
        score += basePts * mult
        player = player.copy(energy = (player.energy + (if (e.kind == EnemyKind.BOSS) 40f else 8f) * energyChargeMult).coerceAtMost(100f))

        onExplosion()
        onVibrateLight()
        spawnParticles(e.x, e.y, if (e.kind == EnemyKind.BOSS) SolarGold else color, if (e.kind == EnemyKind.BOSS) 45 else 14, if (e.kind == EnemyKind.BOSS) 0.7f else 0.35f)
        addShockwave(e.x, e.y, if (e.kind == EnemyKind.BOSS) 0.55f else 0.14f, color, if (e.kind == EnemyKind.BOSS) 0.55f else 0.24f)

        val word = if (e.kind == EnemyKind.BOSS) "¡KO!" else comicWords[rng.nextInt(comicWords.size)]
        addCallout(word, e.x, e.y, if (e.kind == EnemyKind.BOSS) SolarGold else color, isBig = e.kind == EnemyKind.BOSS)
        if (e.kind == EnemyKind.BOSS) screenShake = 0.8f

        // Update objective progress
        when (mission.objectiveType) {
            ObjectiveType.DEFEAT_VILLAIN -> {
                if (!bossSpawned && e.kind != EnemyKind.BOSS) {
                    preBossKills++
                }
                if (e.kind == EnemyKind.BOSS) {
                    objectiveProgress = 1
                }
            }
            ObjectiveType.DEFEAT_WAVE -> {
                if (e.kind != EnemyKind.CIVILIAN_DRONE) objectiveProgress++
            }
            ObjectiveType.INTERCEPT_THIEVES -> {
                if (e.kind == EnemyKind.THIEF_DRONE) objectiveProgress++
            }
            ObjectiveType.DESTROY_CORES -> {
                if (e.kind == EnemyKind.PLASMA_CORE) objectiveProgress++
            }
            ObjectiveType.PROTECT_CIVILIANS -> {
                if (e.kind != EnemyKind.CIVILIAN_DRONE) objectiveProgress++
            }
        }

        // Drop power-ups
        val dropChance = if (e.kind == EnemyKind.HEAVY_GUNNER || e.kind == EnemyKind.THIEF_DRONE) 0.55f else 0.28f
        if (rng.nextFloat() < dropChance || e.kind == EnemyKind.PLASMA_CORE) {
            val kind = when (rng.nextFloat()) {
                in 0f..0.46f -> PowerUpKind.ENERGY
                in 0.46f..0.68f -> PowerUpKind.OVERDRIVE
                in 0.68f..0.85f -> PowerUpKind.SHIELD
                else -> PowerUpKind.HEAL
            }
            powerUps += PowerUpEntity(id = nextId++, kind = kind, x = e.x, y = e.y, vy = 0.16f)
        }
    }

    private fun hurtPlayer(): Boolean {
        if (player.invulnTimer > 0f || player.dashTimer > 0f || phase != GamePlayPhase.ACTIVE) return false
        if (player.shieldActive) {
            player = player.copy(shieldActive = false, invulnTimer = 1.0f)
            addCallout("¡ESCUDO!", player.x, player.y - 0.06f, VoltCyan)
            addShockwave(player.x, player.y, 0.22f, VoltCyan, 0.3f)
            onPickup()
            return false
        }
        val nextHp = (player.hp - 1).coerceAtLeast(0)
        var od = player.overdriveTimer
        var fury = player.furyTriggered
        if (nextHp == 1 && hasTitanFury && !fury) {
            od = maxOf(od, 8f)
            fury = true
            addCallout("¡FURIA TITÁNICA!", 0.5f, 0.55f, SolarCrimson, isBig = true)
        }
        player = player.copy(hp = nextHp, invulnTimer = 1.35f, overdriveTimer = od, furyTriggered = fury)
        combo = 0
        screenShake = 0.65f
        screenFlash = 0.45f
        flashColor = DangerRed
        onHurt()
        onVibrateHeavy()
        spawnParticles(player.x, player.y, DangerRed, 18, 0.38f)

        if (nextHp <= 0) {
            phase = GamePlayPhase.DEFEAT
        }
        return true
    }

    private fun updatePowerUps(dt: Float) {
        val collected = mutableSetOf<Int>()
        for (i in powerUps.indices) {
            var p = powerUps[i]
            val dx = player.x - p.x
            val dy = player.y - p.y
            val dist = hypot(dx, dy)
            var nx = p.x
            var ny = p.y + p.vy * dt
            if (dist < magnetRadius && dist > 0.005f) {
                val pull = 0.72f * dt
                nx += dx / dist * pull
                ny += dy / dist * pull
            }
            if (dist < 0.065f) {
                collected += p.id
                applyPowerUp(p.kind)
                continue
            }
            if (ny > 1.08f) {
                collected += p.id
                continue
            }
            powerUps[i] = p.copy(x = nx, y = ny, age = p.age + dt)
        }
        powerUps.removeAll { it.id in collected }
    }

    private fun applyPowerUp(kind: PowerUpKind) {
        onPickup()
        onVibrateLight()
        when (kind) {
            PowerUpKind.ENERGY -> {
                player = player.copy(energy = (player.energy + 24f * energyChargeMult).coerceAtMost(100f))
                addCallout("+ENERGÍA", player.x, player.y - 0.05f, NovaViolet)
            }
            PowerUpKind.SHIELD -> {
                player = player.copy(shieldActive = true)
                addCallout("¡ESCUDO!", player.x, player.y - 0.05f, VoltCyan)
            }
            PowerUpKind.OVERDRIVE -> {
                player = player.copy(overdriveTimer = 7f)
                addCallout("¡SOBRECARGA!", player.x, player.y - 0.05f, SolarGold)
            }
            PowerUpKind.HEAL -> {
                player = player.copy(hp = (player.hp + 1).coerceAtMost(player.maxHp))
                addCallout("+VIDA", player.x, player.y - 0.05f, EmeraldHero)
            }
        }
    }

    private fun updateEffects(dt: Float) {
        particles.replaceAll { it.copy(x = it.x + it.vx * dt, y = it.y + it.vy * dt, life = it.life - dt) }
        particles.removeAll { it.life <= 0f }

        callouts.replaceAll { it.copy(y = it.y - dt * 0.07f, life = it.life - dt) }
        callouts.removeAll { it.life <= 0f }

        shockwaves.replaceAll {
            val t = 1f - ((it.life - dt) / it.maxLife).coerceIn(0f, 1f)
            it.copy(radius = it.maxRadius * t, life = it.life - dt)
        }
        shockwaves.removeAll { it.life <= 0f }

        lightningBolts.replaceAll { it.copy(life = it.life - dt) }
        lightningBolts.removeAll { it.life <= 0f }
    }

    private fun checkMissionCompletion() {
        if (phase != GamePlayPhase.ACTIVE) return
        if (mission.objectiveType == ObjectiveType.INTERCEPT_THIEVES && escapedThieves >= 3) {
            phase = GamePlayPhase.DEFEAT
            return
        }
        if (objectiveProgress >= mission.targetCount) {
            phase = GamePlayPhase.VICTORY
            screenFlash = 0.55f
            flashColor = EmeraldHero
            addCallout("¡VICTORIA!", 0.5f, 0.42f, SolarGold, isBig = true)
        }
    }

    private fun spawnParticles(x: Float, y: Float, color: Color, count: Int, speed: Float) {
        val room = (56 - particles.size).coerceAtLeast(0)
        val actual = minOf(count, room)
        repeat(actual) {
            val angle = rng.nextFloat() * (PI * 2).toFloat()
            val spd = speed * (0.35f + rng.nextFloat() * 0.85f)
            val life = 0.25f + rng.nextFloat() * 0.32f
            particles += ParticleEntity(
                x = x,
                y = y,
                vx = cos(angle) * spd,
                vy = sin(angle) * spd,
                radius = 0.006f + rng.nextFloat() * 0.011f,
                color = color,
                life = life,
                maxLife = life
            )
        }
    }

    private fun addCallout(text: String, x: Float, y: Float, color: Color, isBig: Boolean = false) {
        callouts += CalloutEntity(
            id = nextId++,
            text = text,
            x = x.coerceIn(0.18f, 0.82f),
            y = y.coerceIn(0.16f, 0.78f),
            color = color,
            rotationDeg = (rng.nextFloat() - 0.5f) * 18f,
            life = if (isBig) 1.25f else 0.75f,
            maxLife = if (isBig) 1.25f else 0.75f,
            isBig = isBig
        )
    }

    private fun addShockwave(x: Float, y: Float, maxRadius: Float, color: Color, life: Float) {
        shockwaves += ShockwaveEntity(x, y, 0.02f, maxRadius, color, life, life)
    }

    private fun addLightningArc(x1: Float, y1: Float, x2: Float, y2: Float, color: Color) {
        val pts = mutableListOf<Pair<Float, Float>>()
        val steps = 6
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val jx = if (i == 0 || i == steps) 0f else (rng.nextFloat() - 0.5f) * 0.09f
            val jy = if (i == 0 || i == steps) 0f else (rng.nextFloat() - 0.5f) * 0.05f
            pts += (x1 + (x2 - x1) * t + jx) to (y1 + (y2 - y1) * t + jy)
        }
        lightningBolts += LightningBoltEntity(pts, color, 0.34f, 0.34f)
    }

    private fun showAlert(text: String) {
        statusAlert = text
        statusAlertTimer = 2.0f
    }

    fun snapshot(): GameSnapshot = GameSnapshot(
        phase = phase,
        hero = hero,
        mission = mission,
        player = player,
        enemies = enemies.toList(),
        bullets = bullets.toList(),
        powerUps = powerUps.toList(),
        particles = particles.toList(),
        callouts = callouts.toList(),
        shockwaves = shockwaves.toList(),
        lightningBolts = lightningBolts.toList(),
        blackHole = blackHole,
        score = score,
        combo = combo,
        maxCombo = maxCombo,
        comboTimer = comboTimer,
        enemiesDefeated = enemiesDefeated,
        objectiveProgress = objectiveProgress,
        objectiveTarget = mission.targetCount,
        timeRemaining = timeRemaining,
        civiliansAlive = civiliansAlive,
        escapedThieves = escapedThieves,
        bossBannerTimer = bossBannerTimer,
        screenShake = screenShake,
        screenFlash = screenFlash,
        flashColor = flashColor,
        scrollOffset = scrollOffset,
        statusAlert = statusAlert,
        statusAlertTimer = statusAlertTimer
    )
}
