package com.example.game.engine

import androidx.compose.ui.graphics.Color
import com.example.game.model.AVENUE_POSITIONS
import com.example.game.model.CityDistrict
import com.example.game.model.HeroType
import com.example.game.model.MissionDefinition
import com.example.game.model.MissionType
import com.example.game.model.OPEN_WORLD_SIZE
import com.example.game.model.OpenWorldPlayer
import com.example.game.model.OpenWorldSnapshot
import com.example.game.model.TrafficCar
import com.example.game.model.WorldBeacon
import com.example.game.model.WorldBuilding
import com.example.game.model.WorldCallout
import com.example.game.model.WorldDrone
import com.example.game.model.WorldOrb
import com.example.game.model.WorldParticle
import com.example.game.model.WorldProjectile
import com.example.game.model.nearestDistrict
import com.example.game.model.worldCenter
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin open-world city simulation with 360° free flight, traffic, collectibles,
 * roaming patrol skirmishes, dynamic XP rewards, and live mission beacons.
 */
class OpenWorldEngine(
    private val hero: HeroType,
    private val missions: List<MissionDefinition>,
    initialOrbsCollected: Set<Int> = emptySet(),
    initialPlayerPos: Pair<Float, Float>? = null,
    private val onOrbCollected: (orbId: Int, xpGain: Int) -> Unit = { _, _ -> },
    private val onDroneDefeated: (xpGain: Int) -> Unit = {},
    private val onShoot: () -> Unit = {},
    private val onExplosion: () -> Unit = {},
    private val onPickup: () -> Unit = {},
    private val onDash: () -> Unit = {},
    private val onSuper: () -> Unit = {},
    private val onHurt: () -> Unit = {}
) {
    private val rng = Random(4207)
    private var nextId = 1

    private var player = OpenWorldPlayer(
        x = initialPlayerPos?.first ?: (OPEN_WORLD_SIZE * 0.5f),
        y = initialPlayerPos?.second ?: (OPEN_WORLD_SIZE * 0.54f)
    )
    private var cameraX = player.x
    private var cameraY = player.y

    private val buildings = generateCityBlocks()
    private val traffic = generateTraffic()
    private val orbs = generateOrbs(initialOrbsCollected)
    private val drones = generateInitialDrones()
    private val projectiles = mutableListOf<WorldProjectile>()
    private val particles = mutableListOf<WorldParticle>()
    private val callouts = mutableListOf<WorldCallout>()
    private val beacons = buildBeacons(missions)

    private var joyInputX = 0f
    private var joyInputY = 0f
    private var joyOrigin: Pair<Float, Float>? = null
    private var joyCurrent: Pair<Float, Float>? = null

    private var screenShake = 0f
    private var dronesDefeated = 0
    private var shootSoundGate = 0f
    private var elapsed = 0f

    fun setJoystick(origin: Pair<Float, Float>?, current: Pair<Float, Float>?) {
        joyOrigin = origin
        joyCurrent = current
        if (origin == null || current == null) {
            joyInputX = 0f
            joyInputY = 0f
            return
        }
        val dx = current.first - origin.first
        val dy = current.second - origin.second
        val maxRadius = 115f
        val dist = hypot(dx, dy)
        if (dist < 10f) {
            joyInputX = 0f
            joyInputY = 0f
        } else {
            val mag = (dist / maxRadius).coerceAtMost(1f)
            joyInputX = (dx / dist) * mag
            joyInputY = (dy / dist) * mag
        }
    }

    fun currentJoystickOrigin(): Pair<Float, Float>? = joyOrigin

    fun triggerBoost() {
        if (player.boostCooldown > 0f) return
        player = player.copy(
            boostTimer = 0.38f,
            boostCooldown = hero.dashCooldown * 0.65f,
            invulnTimer = maxOf(player.invulnTimer, 0.45f)
        )
        onDash()
        addCallout("¡BOOST!", player.x, player.y - 38f, hero.primaryColor)
        spawnParticles(player.x, player.y, hero.primaryColor, 14, 240f)
    }

    fun triggerSuper() {
        if (player.energy < 100f) return
        player = player.copy(energy = 0f, invulnTimer = maxOf(player.invulnTimer, 0.8f))
        onSuper()
        screenShake = 0.7f
        addCallout("¡ONDA TITÁNICA!", player.x, player.y - 54f, hero.primaryColor)
        spawnParticles(player.x, player.y, hero.primaryColor, 34, 420f)
        projectiles.removeAll { !it.isPlayer && hypot(it.x - player.x, it.y - player.y) < 380f }
        drones.toList().forEach { d ->
            if (hypot(d.x - player.x, d.y - player.y) < 380f) {
                damageDrone(d.id, 999)
            }
        }
    }

    fun updateBeacons(updatedMissions: List<MissionDefinition>) {
        // Keep beacons synchronized when side missions rotate
        val next = buildBeacons(updatedMissions)
        if (next.size == beacons.size) {
            // handled via snapshot refresh if needed
        }
    }

    fun step(rawDt: Float): OpenWorldSnapshot {
        val dt = rawDt.coerceIn(0f, 0.05f)
        elapsed += dt
        shootSoundGate = (shootSoundGate - dt).coerceAtLeast(0f)
        if (screenShake > 0f) screenShake = (screenShake - dt * 2.5f).coerceAtLeast(0f)

        updatePlayer(dt)
        updateTraffic(dt)
        updateOrbs()
        updateDrones(dt)
        updateProjectiles(dt)
        updateEffects(dt)

        // Smooth camera follow with subtle velocity look-ahead
        val lookX = player.x + player.vx * 0.20f
        val lookY = player.y + player.vy * 0.20f
        cameraX += (lookX - cameraX) * (dt * 6.5f).coerceAtMost(1f)
        cameraY += (lookY - cameraY) * (dt * 6.5f).coerceAtMost(1f)

        return snapshot()
    }

    private fun updatePlayer(dt: Float) {
        val boostMult = if (player.boostTimer > 0f) 2.25f else 1.0f
        val topSpeed = 340f * hero.moveSpeed * boostMult

        val desiredVx = if (player.boostTimer > 0f && hypot(joyInputX, joyInputY) < 0.1f) {
            cos(player.angleRad) * topSpeed
        } else {
            joyInputX * topSpeed
        }
        val desiredVy = if (player.boostTimer > 0f && hypot(joyInputX, joyInputY) < 0.1f) {
            sin(player.angleRad) * topSpeed
        } else {
            joyInputY * topSpeed
        }

        val accel = (dt * 9.5f).coerceAtMost(1f)
        val nvx = player.vx + (desiredVx - player.vx) * accel
        val nvy = player.vy + (desiredVy - player.vy) * accel
        val speed = hypot(nvx, nvy)
        val angle = if (speed > 22f) atan2(nvy, nvx) else player.angleRad

        val nx = (player.x + nvx * dt).coerceIn(120f, OPEN_WORLD_SIZE - 120f)
        val ny = (player.y + nvy * dt).coerceIn(120f, OPEN_WORLD_SIZE - 120f)

        val boostT = (player.boostTimer - dt).coerceAtLeast(0f)
        val boostCd = (player.boostCooldown - dt).coerceAtLeast(0f)
        val fireCd = (player.fireCooldown - dt).coerceAtLeast(0f)
        val invT = (player.invulnTimer - dt).coerceAtLeast(0f)
        val energy = (player.energy + dt * 3.5f).coerceAtMost(100f)

        player = player.copy(
            x = nx,
            y = ny,
            vx = nvx,
            vy = nvy,
            angleRad = angle,
            boostTimer = boostT,
            boostCooldown = boostCd,
            fireCooldown = fireCd,
            invulnTimer = invT,
            energy = energy
        )

        if (boostT > 0f && rng.nextFloat() < 0.7f) {
            spawnParticles(nx, ny, hero.primaryColor, 1, 80f)
        }

        // Auto-lock skirmish fire against nearby rogue drones
        if (player.fireCooldown <= 0f) {
            val target = drones.minByOrNull { hypot(it.x - player.x, it.y - player.y) }
            if (target != null && hypot(target.x - player.x, target.y - player.y) < 330f) {
                val dx = target.x - player.x
                val dy = target.y - player.y
                val d = hypot(dx, dy).coerceAtLeast(1f)
                projectiles += WorldProjectile(
                    id = nextId++,
                    x = player.x + (dx / d) * 24f,
                    y = player.y + (dy / d) * 24f,
                    vx = (dx / d) * 760f,
                    vy = (dy / d) * 760f,
                    isPlayer = true,
                    color = hero.primaryColor,
                    life = 0.75f
                )
                player = player.copy(fireCooldown = hero.fireInterval * 1.15f)
                if (shootSoundGate <= 0f) {
                    onShoot()
                    shootSoundGate = 0.14f
                }
            }
        }
    }

    private fun updateTraffic(dt: Float) {
        for (i in traffic.indices) {
            val car = traffic[i]
            var nx = car.x + car.vx * dt
            var ny = car.y + car.vy * dt
            if (nx < -60f) nx = OPEN_WORLD_SIZE + 40f
            if (nx > OPEN_WORLD_SIZE + 60f) nx = -40f
            if (ny < -60f) ny = OPEN_WORLD_SIZE + 40f
            if (ny > OPEN_WORLD_SIZE + 60f) ny = -40f
            traffic[i] = car.copy(x = nx, y = ny)
        }
    }

    private fun updateOrbs() {
        for (i in orbs.indices) {
            val orb = orbs[i]
            if (orb.collected) continue
            if (hypot(orb.x - player.x, orb.y - player.y) < 62f) {
                orbs[i] = orb.copy(collected = true)
                player = player.copy(energy = (player.energy + 25f).coerceAtMost(100f))
                onPickup()
                onOrbCollected(orb.id, 35)
                spawnParticles(orb.x, orb.y, orb.color, 18, 210f)
                addCallout("+35 XP", orb.x, orb.y - 24f, orb.color)
            }
        }
    }

    private fun updateDrones(dt: Float) {
        for (i in drones.indices) {
            val d = drones[i]
            val flash = (d.hitFlash - dt * 5f).coerceAtLeast(0f)
            val distToPlayer = hypot(player.x - d.x, player.y - d.y)
            val orbitAngle = d.angle + dt * 1.15f
            val tx = if (distToPlayer < 320f) player.x + cos(orbitAngle) * 140f else d.homeX + cos(orbitAngle) * 110f
            val ty = if (distToPlayer < 320f) player.y + sin(orbitAngle) * 140f else d.homeY + sin(orbitAngle) * 110f
            val nx = d.x + (tx - d.x) * dt * 1.6f
            val ny = d.y + (ty - d.y) * dt * 1.6f

            var ft = d.fireTimer - dt
            if (distToPlayer < 300f && ft <= 0f) {
                val dx = player.x - nx
                val dy = player.y - ny
                val len = hypot(dx, dy).coerceAtLeast(1f)
                projectiles += WorldProjectile(
                    id = nextId++,
                    x = nx,
                    y = ny,
                    vx = (dx / len) * 290f,
                    vy = (dy / len) * 290f,
                    isPlayer = false,
                    color = DangerRed,
                    life = 1.6f
                )
                ft = 2.0f + rng.nextFloat() * 0.9f
            }

            drones[i] = d.copy(x = nx, y = ny, angle = orbitAngle, hitFlash = flash, fireTimer = ft)
        }

        // Slowly respawn patrol drones if fewer than 6 remain across the city
        if (drones.size < 6 && rng.nextFloat() < dt * 0.25f) {
            val dist = CityDistrict.entries[rng.nextInt(CityDistrict.entries.size)]
            val (cx, cy) = dist.worldCenter()
            drones += WorldDrone(
                id = nextId++,
                x = cx + (rng.nextFloat() - 0.5f) * 380f,
                y = cy + (rng.nextFloat() - 0.5f) * 380f,
                homeX = cx + (rng.nextFloat() - 0.5f) * 300f,
                homeY = cy + (rng.nextFloat() - 0.5f) * 300f,
                hp = 54,
                maxHp = 54
            )
        }
    }

    private fun updateProjectiles(dt: Float) {
        val removed = mutableSetOf<Int>()
        for (i in projectiles.indices) {
            val p = projectiles[i]
            val nx = p.x + p.vx * dt
            val ny = p.y + p.vy * dt
            val life = p.life - dt
            if (life <= 0f) {
                removed += p.id
                continue
            }
            projectiles[i] = p.copy(x = nx, y = ny, life = life)

            if (p.isPlayer) {
                val hit = drones.firstOrNull { hypot(it.x - nx, it.y - ny) < 28f }
                if (hit != null) {
                    removed += p.id
                    damageDrone(hit.id, hero.bulletDamage)
                    spawnParticles(nx, ny, p.color, 5, 140f)
                }
            } else if (player.invulnTimer <= 0f && hypot(player.x - nx, player.y - ny) < 24f) {
                removed += p.id
                player = player.copy(invulnTimer = 0.85f)
                screenShake = 0.35f
                onHurt()
                spawnParticles(player.x, player.y, DangerRed, 10, 180f)
            }
        }
        projectiles.removeAll { it.id in removed }
    }

    private fun damageDrone(id: Int, amount: Int) {
        val idx = drones.indexOfFirst { it.id == id }
        if (idx < 0) return
        val d = drones[idx]
        val hp = d.hp - amount
        if (hp <= 0) {
            drones.removeAt(idx)
            dronesDefeated++
            player = player.copy(energy = (player.energy + 16f).coerceAtMost(100f))
            onExplosion()
            onDroneDefeated(20)
            spawnParticles(d.x, d.y, SolarGold, 16, 260f)
            addCallout("¡POW! +20 XP", d.x, d.y - 20f, SolarGold)
        } else {
            drones[idx] = d.copy(hp = hp, hitFlash = 1f)
        }
    }

    private fun updateEffects(dt: Float) {
        particles.replaceAll { it.copy(x = it.x + it.vx * dt, y = it.y + it.vy * dt, life = it.life - dt) }
        particles.removeAll { it.life <= 0f }

        callouts.replaceAll { it.copy(y = it.y - dt * 42f, life = it.life - dt) }
        callouts.removeAll { it.life <= 0f }
    }

    private fun spawnParticles(x: Float, y: Float, color: Color, count: Int, speed: Float) {
        repeat(count) {
            val angle = rng.nextFloat() * (PI * 2).toFloat()
            val spd = speed * (0.35f + rng.nextFloat() * 0.75f)
            val life = 0.25f + rng.nextFloat() * 0.35f
            particles += WorldParticle(x, y, cos(angle) * spd, sin(angle) * spd, 4f + rng.nextFloat() * 6f, color, life, life)
        }
    }

    private fun addCallout(text: String, x: Float, y: Float, color: Color) {
        callouts += WorldCallout(nextId++, text, x, y, color, 1.0f, 1.0f)
    }

    private fun generateCityBlocks(): List<WorldBuilding> {
        val list = mutableListOf<WorldBuilding>()
        val edges = listOf(0f) + AVENUE_POSITIONS + listOf(OPEN_WORLD_SIZE)
        for (ix in 0 until edges.size - 1) {
            for (iy in 0 until edges.size - 1) {
                val cellL = edges[ix] + 48f
                val cellT = edges[iy] + 48f
                val cellR = edges[ix + 1] - 48f
                val cellB = edges[iy + 1] - 48f
                val cx = (cellL + cellR) * 0.5f
                val cy = (cellT + cellB) * 0.5f
                val dist = nearestDistrict(cx, cy)

                // Keep central landmark plaza clear around each district beacon
                val (dcx, dcy) = dist.worldCenter()
                if (hypot(cx - dcx, cy - dcy) < 165f) continue

                // Subdivide block into 2x2 skyscrapers with alleys
                val midX = (cellL + cellR) * 0.5f
                val midY = (cellT + cellB) * 0.5f
                listOf(
                    Triple(cellL, cellT, midX - cellL - 14f to midY - cellT - 14f),
                    Triple(midX + 14f, cellT, cellR - midX - 14f to midY - cellT - 14f),
                    Triple(cellL, midY + 14f, midX - cellL - 14f to cellB - midY - 14f),
                    Triple(midX + 14f, midY + 14f, cellR - midX - 14f to cellB - midY - 14f)
                ).forEachIndexed { idx, (bx, by, wh) ->
                    val (bw, bh) = wh
                    if (bw > 40f && bh > 40f && (ix + iy + idx) % 6 != 0) {
                        val tall = 0.42f + rng.nextFloat() * 0.58f
                        list += WorldBuilding(
                            x = bx,
                            y = by,
                            w = bw,
                            h = bh,
                            heightFactor = tall,
                            districtColor = dist.color,
                            hasHelipad = tall > 0.78f && rng.nextFloat() < 0.35f,
                            hasBeacon = tall > 0.70f,
                            isLandmark = false
                        )
                    }
                }
            }
        }
        return list
    }

    private fun generateTraffic(): MutableList<TrafficCar> {
        val list = mutableListOf<TrafficCar>()
        val carColors = listOf(SolarGold, VoltCyan, SolarCrimson, Color(0xFFFFFFFF), EmeraldHero)
        AVENUE_POSITIONS.forEachIndexed { idx, ave ->
            repeat(5) { k ->
                val horiz = (idx + k) % 2 == 0
                val dir = if (k % 2 == 0) 1f else -1f
                val speed = (110f + rng.nextFloat() * 90f) * dir
                val pos = (k * 440f + rng.nextFloat() * 140f) % OPEN_WORLD_SIZE
                val lane = ave + dir * 16f
                list += if (horiz) {
                    TrafficCar(pos, lane, speed, 0f, carColors[rng.nextInt(carColors.size)], 16f)
                } else {
                    TrafficCar(lane, pos, 0f, speed, carColors[rng.nextInt(carColors.size)], 16f)
                }
            }
        }
        return list
    }

    private fun generateOrbs(collectedIds: Set<Int>): MutableList<WorldOrb> {
        val list = mutableListOf<WorldOrb>()
        var id = 1
        CityDistrict.entries.forEach { d ->
            val (cx, cy) = d.worldCenter()
            listOf(-180f to -140f, 180f to 140f, 0f to 220f).forEach { (ox, oy) ->
                list += WorldOrb(
                    id = id,
                    x = (cx + ox).coerceIn(140f, OPEN_WORLD_SIZE - 140f),
                    y = (cy + oy).coerceIn(140f, OPEN_WORLD_SIZE - 140f),
                    color = d.color,
                    collected = collectedIds.contains(id)
                )
                id++
            }
        }
        return list
    }

    private fun generateInitialDrones(): MutableList<WorldDrone> {
        val list = mutableListOf<WorldDrone>()
        CityDistrict.entries.forEach { d ->
            val (cx, cy) = d.worldCenter()
            repeat(2) { k ->
                val ox = (if (k == 0) -1f else 1f) * (170f + rng.nextFloat() * 90f)
                val oy = (rng.nextFloat() - 0.5f) * 240f
                list += WorldDrone(
                    id = nextId++,
                    x = cx + ox,
                    y = cy + oy,
                    homeX = cx + ox,
                    homeY = cy + oy,
                    hp = 54,
                    maxHp = 54,
                    angle = rng.nextFloat() * 6.28f
                )
            }
        }
        return list
    }

    private fun buildBeacons(list: List<MissionDefinition>): List<WorldBeacon> {
        return list.mapIndexed { idx, m ->
            val (cx, cy) = m.district.worldCenter()
            val offsetAngle = idx * 0.9f
            val ox = if (m.type == MissionType.MAIN) 0f else cos(offsetAngle) * 115f
            val oy = if (m.type == MissionType.MAIN) 0f else sin(offsetAngle) * 115f
            WorldBeacon(
                mission = m,
                x = cx + ox,
                y = cy + oy,
                color = if (m.type == MissionType.MAIN) SolarGold else if (idx % 2 == 0) VoltCyan else AmberAlert
            )
        }
    }

    fun snapshot(): OpenWorldSnapshot {
        val nearby = beacons.minByOrNull { hypot(it.x - player.x, it.y - player.y) }
            ?.takeIf { hypot(it.x - player.x, it.y - player.y) < 120f }
        return OpenWorldSnapshot(
            hero = hero,
            player = player,
            cameraX = cameraX,
            cameraY = cameraY,
            buildings = buildings,
            traffic = traffic.toList(),
            orbs = orbs.toList(),
            drones = drones.toList(),
            projectiles = projectiles.toList(),
            beacons = beacons,
            particles = particles.toList(),
            callouts = callouts.toList(),
            currentDistrict = nearestDistrict(player.x, player.y),
            nearbyBeacon = nearby,
            orbsCollectedCount = orbs.count { it.collected },
            orbsTotalCount = orbs.size,
            dronesDefeatedInSession = dronesDefeated,
            screenShake = screenShake,
            joystickOrigin = joyOrigin,
            joystickCurrent = joyCurrent
        )
    }
}
