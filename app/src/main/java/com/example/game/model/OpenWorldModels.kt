package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan

const val OPEN_WORLD_SIZE = 2400f

data class WorldBuilding(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val heightFactor: Float, // 0.4..1.0 for subtle 3D roof offset & shadow
    val districtColor: Color,
    val hasHelipad: Boolean = false,
    val hasBeacon: Boolean = false,
    val isLandmark: Boolean = false
)

data class TrafficCar(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val length: Float
)

data class WorldOrb(
    val id: Int,
    val x: Float,
    val y: Float,
    val color: Color,
    val collected: Boolean = false
)

data class WorldDrone(
    val id: Int,
    val x: Float,
    val y: Float,
    val homeX: Float,
    val homeY: Float,
    val hp: Int,
    val maxHp: Int,
    val angle: Float = 0f,
    val hitFlash: Float = 0f,
    val fireTimer: Float = 1.6f
)

data class WorldProjectile(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val isPlayer: Boolean,
    val color: Color,
    val life: Float
)

data class WorldBeacon(
    val mission: MissionDefinition,
    val x: Float,
    val y: Float,
    val color: Color
)

data class WorldParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class WorldCallout(
    val id: Int,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class OpenWorldPlayer(
    val x: Float = OPEN_WORLD_SIZE * 0.5f,
    val y: Float = OPEN_WORLD_SIZE * 0.52f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val angleRad: Float = -1.57f, // facing north initially
    val hp: Int = 5,
    val maxHp: Int = 5,
    val energy: Float = 60f,
    val boostTimer: Float = 0f,
    val boostCooldown: Float = 0f,
    val fireCooldown: Float = 0f,
    val invulnTimer: Float = 0f
)

data class OpenWorldSnapshot(
    val hero: HeroType,
    val player: OpenWorldPlayer,
    val cameraX: Float,
    val cameraY: Float,
    val buildings: List<WorldBuilding>,
    val traffic: List<TrafficCar>,
    val orbs: List<WorldOrb>,
    val drones: List<WorldDrone>,
    val projectiles: List<WorldProjectile>,
    val beacons: List<WorldBeacon>,
    val particles: List<WorldParticle>,
    val callouts: List<WorldCallout>,
    val currentDistrict: CityDistrict,
    val nearbyBeacon: WorldBeacon?,
    val orbsCollectedCount: Int,
    val orbsTotalCount: Int,
    val dronesDefeatedInSession: Int,
    val screenShake: Float,
    val joystickOrigin: Pair<Float, Float>?,
    val joystickCurrent: Pair<Float, Float>?
)

/**
 * Maps each CityDistrict to a wide coordinate across the 2400x2400 open-world Metropolis.
 */
fun CityDistrict.worldCenter(): Pair<Float, Float> = when (this) {
    CityDistrict.CENTRO_SOLAR -> (OPEN_WORLD_SIZE * 0.50f) to (OPEN_WORLD_SIZE * 0.50f)
    CityDistrict.TORRE_VOLTIO -> (OPEN_WORLD_SIZE * 0.22f) to (OPEN_WORLD_SIZE * 0.24f)
    CityDistrict.OBSERVATORIO_NOVA -> (OPEN_WORLD_SIZE * 0.78f) to (OPEN_WORLD_SIZE * 0.22f)
    CityDistrict.BOVEDA_AUREA -> (OPEN_WORLD_SIZE * 0.24f) to (OPEN_WORLD_SIZE * 0.76f)
    CityDistrict.PUERTO_NEGRO -> (OPEN_WORLD_SIZE * 0.78f) to (OPEN_WORLD_SIZE * 0.76f)
}

fun nearestDistrict(x: Float, y: Float): CityDistrict {
    return CityDistrict.entries.minByOrNull { d ->
        val (dx, dy) = d.worldCenter()
        val rx = x - dx
        val ry = y - dy
        rx * rx + ry * ry
    } ?: CityDistrict.CENTRO_SOLAR
}

val AVENUE_POSITIONS = listOf(420f, 820f, 1200f, 1580f, 1980f)

val DISTRICT_ACCENT_PALETTE = listOf(SolarGold, VoltCyan, NovaViolet, EmeraldHero)
