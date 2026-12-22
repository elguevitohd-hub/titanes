package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan

const val OPEN_WORLD_SIZE = 1600f

data class WorldBuilding(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val heightFactor: Float, // 0.35..1.0 normalized height
    val districtColor: Color,
    val hasHelipad: Boolean = false,
    val hasBeacon: Boolean = false,
    val isLandmark: Boolean = false,
    val height: Float = 96f,
    val wallColor: Color = Color(0xFF1D2C56),
    val roofColor: Color = Color(0xFF283A6E),
    val style: Int = 0 // 0 = glass tower, 1 = brick apartment, 2 = stepped plaza, 3 = cozy shop
)

data class WorldTree(
    val x: Float,
    val y: Float,
    val scale: Float = 1f,
    val foliageColor: Color = Color(0xFF1D8A64)
)

data class WorldLamp(
    val x: Float,
    val y: Float,
    val lightColor: Color = SolarGold
)

data class WorldParkZone(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val hasFountain: Boolean = false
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
    val maxLife: Float,
    val z: Float = 44f
)

data class WorldCallout(
    val id: Int,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float,
    val z: Float = 88f
)

data class OpenWorldPlayer(
    val x: Float = OPEN_WORLD_SIZE * 0.5f,
    val y: Float = OPEN_WORLD_SIZE * 0.58f,
    val z: Float = 44f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val angleRad: Float = -1.57f, // facing north initially
    val bank: Float = 0f,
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
    val cameraZ: Float,
    val cameraYaw: Float,
    val cameraPitch: Float,
    val buildings: List<WorldBuilding>,
    val trees: List<WorldTree>,
    val lamps: List<WorldLamp>,
    val parks: List<WorldParkZone>,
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
 * Maps each CityDistrict across the compact 1600x1600 3D small city.
 */
fun CityDistrict.worldCenter(): Pair<Float, Float> = when (this) {
    CityDistrict.CENTRO_SOLAR -> (OPEN_WORLD_SIZE * 0.50f) to (OPEN_WORLD_SIZE * 0.50f)
    CityDistrict.TORRE_VOLTIO -> (OPEN_WORLD_SIZE * 0.24f) to (OPEN_WORLD_SIZE * 0.26f)
    CityDistrict.OBSERVATORIO_NOVA -> (OPEN_WORLD_SIZE * 0.76f) to (OPEN_WORLD_SIZE * 0.24f)
    CityDistrict.BOVEDA_AUREA -> (OPEN_WORLD_SIZE * 0.24f) to (OPEN_WORLD_SIZE * 0.76f)
    CityDistrict.PUERTO_NEGRO -> (OPEN_WORLD_SIZE * 0.76f) to (OPEN_WORLD_SIZE * 0.76f)
}

fun nearestDistrict(x: Float, y: Float): CityDistrict {
    return CityDistrict.entries.minByOrNull { d ->
        val (dx, dy) = d.worldCenter()
        val rx = x - dx
        val ry = y - dy
        rx * rx + ry * ry
    } ?: CityDistrict.CENTRO_SOLAR
}

val AVENUE_POSITIONS = listOf(420f, 800f, 1180f)

val DISTRICT_ACCENT_PALETTE = listOf(SolarGold, VoltCyan, NovaViolet, EmeraldHero)
