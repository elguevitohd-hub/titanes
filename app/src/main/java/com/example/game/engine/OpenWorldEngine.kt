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
import com.example.game.model.WorldLamp
import com.example.game.model.WorldOrb
import com.example.game.model.WorldParkZone
import com.example.game.model.WorldParticle
import com.example.game.model.WorldProjectile
import com.example.game.model.WorldTree
import com.example.game.model.nearestDistrict
import com.example.game.model.worldCenter
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldHero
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
 * Pure Kotlin 3D small-city open-world simulation with rotatable perspective camera,
 * dynamic rooftop-clearing flight altitude, traffic, parks, trees, streetlamps,
 * collectibles, roaming patrol drones, and live mission beacons.
 */
class OpenWorldEngine(
    private val hero: HeroType,
    private val missions: List<MissionDefinition>,
    private val heroLevel: Int = 1,
    heroPowerUpgrades: Int = 0,
    heroSpeedUpgrades: Int = 0,
    heroEnergyUpgrades: Int = 0,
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
    private val scaledStats = hero.scaledStats(heroLevel, heroPowerUpgrades, heroSpeedUpgrades, heroEnergyUpgrades)
    private val rng = Random(4207)
    private var nextId = 1

    private var player = OpenWorldPlayer(
        x = (initialPlayerPos?.first ?: (OPEN_WORLD_SIZE * 0.5f)).coerceIn(130f, OPEN_WORLD_SIZE - 130f),
        y = (initialPlayerPos?.second ?: (OPEN_WORLD_SIZE * 0.62f)).coerceIn(130f, OPEN_WORLD_SIZE - 130f),
        z = 46f
    )
    private var cameraX = player.x
    private var cameraY = player.y
    private var cameraZ = player.z
    private var cameraYaw = 0f
    private var targetCameraYaw = 0f
    private val cameraPitch = 0.44f

    private val parks = generateParks()
    private val buildings = generateSmallCityBlocks()
    private val trees = generateTrees()
    private val lamps = generateStreetLamps()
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
        val maxRadius = 110f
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

    fun rotateCamera(deltaRad: Float) {
        targetCameraYaw += deltaRad
    }

    fun resetCamera() {
        targetCameraYaw = 0f
    }

    fun triggerBoost() {
        if (player.boostCooldown > 0f) return
        player = player.copy(
            boostTimer = 0.42f,
            boostCooldown = scaledStats.dashCooldown * 0.65f,
            invulnTimer = maxOf(player.invulnTimer, 0.48f)
        )
        onDash()
        addCallout("¡BOOST!", player.x, player.y, hero.primaryColor, player.z + 44f)
        spawnParticles(player.x, player.y, hero.primaryColor, 14, 210f, player.z)
    }

    fun triggerSuper() {
        if (player.energy < 100f) return
        player = player.copy(energy = 0f, invulnTimer = maxOf(player.invulnTimer, 0.85f))
        onSuper()
        screenShake = 0.72f
        addCallout("¡ONDA TITÁNICA!", player.x, player.y, hero.primaryColor, player.z + 58f)
        spawnParticles(player.x, player.y, hero.primaryColor, 34, 380f, player.z)
        projectiles.removeAll { !it.isPlayer && hypot(it.x - player.x, it.y - player.y) < 360f }
        drones.toList().forEach { d ->
            if (hypot(d.x - player.x, d.y - player.y) < 360f) {
                damageDrone(d.id, 999)
            }
        }
    }

    fun step(rawDt: Float): OpenWorldSnapshot {
        val dt = rawDt.coerceIn(0f, 0.05f)
        elapsed += dt
        shootSoundGate = (shootSoundGate - dt).coerceAtLeast(0f)
        if (screenShake > 0f) screenShake = (screenShake - dt * 2.5f).coerceAtLeast(0f)

        // Smooth camera yaw rotation
        cameraYaw += (targetCameraYaw - cameraYaw) * (dt * 7.5f).coerceAtMost(1f)

        updatePlayer(dt)
        updateTraffic(dt)
        updateOrbs()
        updateDrones(dt)
        updateProjectiles(dt)
        updateEffects(dt)

        // Smooth 3D chase camera follow with subtle forward look-ahead
        val lookX = player.x + player.vx * 0.16f
        val lookY = player.y + player.vy * 0.16f
        val lookZ = player.z * 0.68f + 16f
        cameraX += (lookX - cameraX) * (dt * 7.0f).coerceAtMost(1f)
        cameraY += (lookY - cameraY) * (dt * 7.0f).coerceAtMost(1f)
        cameraZ += (lookZ - cameraZ) * (dt * 5.2f).coerceAtMost(1f)

        return snapshot()
    }

    private fun updatePlayer(dt: Float) {
        val boostMult = if (player.boostTimer > 0f) 2.15f else 1.0f
        val topSpeed = 300f * scaledStats.moveSpeed * boostMult

        // Transform screen-space joystick input by cameraYaw so UP always flies into the 3D view
        val fwdX = sin(cameraYaw)
        val fwdY = -cos(cameraYaw)
        val rightX = cos(cameraYaw)
        val rightY = sin(cameraYaw)
        val worldJoyX = rightX * joyInputX + fwdX * (-joyInputY)
        val worldJoyY = rightY * joyInputX + fwdY * (-joyInputY)
        val joyMag = hypot(joyInputX, joyInputY)

        val desiredVx = if (player.boostTimer > 0f && joyMag < 0.1f) {
            cos(player.angleRad) * topSpeed
        } else {
            worldJoyX * topSpeed
        }
        val desiredVy = if (player.boostTimer > 0f && joyMag < 0.1f) {
            sin(player.angleRad) * topSpeed
        } else {
            worldJoyY * topSpeed
        }

        val accel = (dt * 9.5f).coerceAtMost(1f)
        val nvx = player.vx + (desiredVx - player.vx) * accel
        val nvy = player.vy + (desiredVy - player.vy) * accel
        val speed = hypot(nvx, nvy)
        val angle = if (speed > 20f) atan2(nvy, nvx) else player.angleRad
        val targetBank = (joyInputX * 0.42f).coerceIn(-0.45f, 0.45f)
        val nBank = player.bank + (targetBank - player.bank) * (dt * 10f).coerceAtMost(1f)

        val nx = (player.x + nvx * dt).coerceIn(100f, OPEN_WORLD_SIZE - 100f)
        val ny = (player.y + nvy * dt).coerceIn(100f, OPEN_WORLD_SIZE - 100f)

        // Smooth 3D altitude: cruise over streets and glide cleanly above any rooftop beneath the hero
        var rooftopZ = 0f
        for (i in buildings.indices) {
            val b = buildings[i]
            if (nx >= b.x - 16f && nx <= b.x + b.w + 16f &&
                ny >= b.y - 16f && ny <= b.y + b.h + 16f
            ) {
                if (b.height > rooftopZ) rooftopZ = b.height
            }
        }
        val hoverBob = sin(elapsed * 4.2f) * 4f
        val baseCruise = if (player.boostTimer > 0f) 68f else 44f
        val targetZ = maxOf(baseCruise, rooftopZ + 28f) + hoverBob
        val nz = player.z + (targetZ - player.z) * (dt * 6.5f).coerceAtMost(1f)

        val boostT = (player.boostTimer - dt).coerceAtLeast(0f)
        val boostCd = (player.boostCooldown - dt).coerceAtLeast(0f)
        val fireCd = (player.fireCooldown - dt).coerceAtLeast(0f)
        val invT = (player.invulnTimer - dt).coerceAtLeast(0f)
        val energy = (player.energy + dt * 3.5f * scaledStats.energyChargeMult).coerceAtMost(100f)

        player = player.copy(
            x = nx,
            y = ny,
            z = nz,
            vx = nvx,
            vy = nvy,
            angleRad = angle,
            bank = nBank,
            boostTimer = boostT,
            boostCooldown = boostCd,
            fireCooldown = fireCd,
            invulnTimer = invT,
            energy = energy
        )

        if (boostT > 0f && rng.nextFloat() < 0.72f) {
            spawnParticles(nx, ny, hero.primaryColor, 1, 70f, nz)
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
                    x = player.x + (dx / d) * 22f,
                    y = player.y + (dy / d) * 22f,
                    vx = (dx / d) * 700f,
                    vy = (dy / d) * 700f,
                    isPlayer = true,
                    color = hero.primaryColor,
                    life = 0.72f
                )
                player = player.copy(fireCooldown = scaledStats.fireInterval * 1.15f)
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
            if (nx < 30f) nx = OPEN_WORLD_SIZE - 30f
            if (nx > OPEN_WORLD_SIZE - 30f) nx = 30f
            if (ny < 30f) ny = OPEN_WORLD_SIZE - 30f
            if (ny > OPEN_WORLD_SIZE - 30f) ny = 30f
            traffic[i] = car.copy(x = nx, y = ny)
        }
    }

    private fun updateOrbs() {
        for (i in orbs.indices) {
            val orb = orbs[i]
            if (orb.collected) continue
            if (hypot(orb.x - player.x, orb.y - player.y) < 60f) {
                orbs[i] = orb.copy(collected = true)
                player = player.copy(energy = (player.energy + 25f).coerceAtMost(100f))
                onPickup()
                onOrbCollected(orb.id, 35)
                spawnParticles(orb.x, orb.y, orb.color, 16, 180f, 54f)
                addCallout("+35 XP", orb.x, orb.y, orb.color, 84f)
            }
        }
    }

    private fun updateDrones(dt: Float) {
        for (i in drones.indices) {
            val d = drones[i]
            val flash = (d.hitFlash - dt * 5f).coerceAtLeast(0f)
            val distToPlayer = hypot(player.x - d.x, player.y - d.y)
            val orbitAngle = d.angle + dt * 1.15f
            val tx = if (distToPlayer < 310f) player.x + cos(orbitAngle) * 135f else d.homeX + cos(orbitAngle) * 95f
            val ty = if (distToPlayer < 310f) player.y + sin(orbitAngle) * 135f else d.homeY + sin(orbitAngle) * 95f
            val nx = d.x + (tx - d.x) * dt * 1.6f
            val ny = d.y + (ty - d.y) * dt * 1.6f

            var ft = d.fireTimer - dt
            if (distToPlayer < 350f && ft <= 0f) {
                val dx = player.x - nx
                val dy = player.y - ny
                val len = hypot(dx, dy).coerceAtLeast(1f)
                projectiles += WorldProjectile(
                    id = nextId++,
                    x = nx,
                    y = ny,
                    vx = (dx / len) * 355f,
                    vy = (dy / len) * 355f,
                    isPlayer = false,
                    color = DangerRed,
                    life = 1.75f
                )
                ft = 1.35f + rng.nextFloat() * 0.55f
            }

            drones[i] = d.copy(x = nx, y = ny, angle = orbitAngle, hitFlash = flash, fireTimer = ft)
        }

        if (drones.size < 8 && rng.nextFloat() < dt * 0.38f) {
            val dist = CityDistrict.entries[rng.nextInt(CityDistrict.entries.size)]
            val (cx, cy) = dist.worldCenter()
            val droneHp = 58 + heroLevel * 9
            drones += WorldDrone(
                id = nextId++,
                x = (cx + (rng.nextFloat() - 0.5f) * 260f).coerceIn(140f, OPEN_WORLD_SIZE - 140f),
                y = (cy + (rng.nextFloat() - 0.5f) * 260f).coerceIn(140f, OPEN_WORLD_SIZE - 140f),
                homeX = cx,
                homeY = cy,
                hp = droneHp,
                maxHp = droneHp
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
                    damageDrone(hit.id, scaledStats.bulletDamage)
                    spawnParticles(nx, ny, p.color, 5, 130f, 52f)
                }
            } else if (player.invulnTimer <= 0f && hypot(player.x - nx, player.y - ny) < 24f) {
                removed += p.id
                player = player.copy(invulnTimer = 0.85f)
                screenShake = 0.35f
                onHurt()
                spawnParticles(player.x, player.y, DangerRed, 10, 170f, player.z)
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
            spawnParticles(d.x, d.y, SolarGold, 16, 220f, 54f)
            addCallout("¡POW! +20 XP", d.x, d.y, SolarGold, 88f)
        } else {
            drones[idx] = d.copy(hp = hp, hitFlash = 1f)
        }
    }

    private fun updateEffects(dt: Float) {
        particles.replaceAll {
            it.copy(
                x = it.x + it.vx * dt,
                y = it.y + it.vy * dt,
                z = it.z + 28f * dt,
                life = it.life - dt
            )
        }
        particles.removeAll { it.life <= 0f }

        callouts.replaceAll { it.copy(z = it.z + dt * 42f, life = it.life - dt) }
        callouts.removeAll { it.life <= 0f }
    }

    private fun spawnParticles(x: Float, y: Float, color: Color, count: Int, speed: Float, z: Float) {
        repeat(count) {
            val angle = rng.nextFloat() * (PI * 2).toFloat()
            val spd = speed * (0.35f + rng.nextFloat() * 0.75f)
            val life = 0.25f + rng.nextFloat() * 0.35f
            particles += WorldParticle(
                x = x,
                y = y,
                vx = cos(angle) * spd,
                vy = sin(angle) * spd,
                radius = 4f + rng.nextFloat() * 5.5f,
                color = color,
                life = life,
                maxLife = life,
                z = z
            )
        }
    }

    private fun addCallout(text: String, x: Float, y: Float, color: Color, z: Float) {
        callouts += WorldCallout(nextId++, text, x, y, color, 1.0f, 1.0f, z)
    }

    private fun generateParks(): List<WorldParkZone> = listOf(
        // Central Plaza Solar park with fountain
        WorldParkZone(x = 695f, y = 695f, w = 210f, h = 210f, hasFountain = true),
        // Two cozy neighborhood pocket parks
        WorldParkZone(x = 130f, y = 510f, w = 185f, h = 185f, hasFountain = false),
        WorldParkZone(x = 1285f, y = 905f, w = 185f, h = 185f, hasFountain = false)
    )

    private fun isInsidePark(x: Float, y: Float, w: Float, h: Float): Boolean {
        return parks.any { p ->
            x < p.x + p.w + 26f && x + w > p.x - 26f &&
                y < p.y + p.h + 26f && y + h > p.y - 26f
        }
    }

    private fun generateSmallCityBlocks(): List<WorldBuilding> {
        val list = mutableListOf<WorldBuilding>()
        val edges = listOf(56f) + AVENUE_POSITIONS + listOf(OPEN_WORLD_SIZE - 56f)
        val wallPalettes = listOf(
            Color(0xFF21335E) to Color(0xFF314982), // glass blue tower
            Color(0xFF3C2B4F) to Color(0xFF563E70), // twilight plum apartment
            Color(0xFF2A3B52) to Color(0xFF3B516E), // steel slate office
            Color(0xFF4A353A) to Color(0xFF66474D), // warm brick mid-rise
            Color(0xFF1F3E4B) to Color(0xFF2E5C6E)  // coastal teal loft
        )

        for (ix in 0 until edges.size - 1) {
            for (iy in 0 until edges.size - 1) {
                val cellL = edges[ix] + 54f
                val cellT = edges[iy] + 54f
                val cellR = edges[ix + 1] - 54f
                val cellB = edges[iy + 1] - 54f
                val cx = (cellL + cellR) * 0.5f
                val cy = (cellT + cellB) * 0.5f
                if (isInsidePark(cellL, cellT, cellR - cellL, cellB - cellT)) continue

                val dist = nearestDistrict(cx, cy)
                val (dcx, dcy) = dist.worldCenter()
                // Keep breathing room around central district plazas
                if (hypot(cx - dcx, cy - dcy) < 110f) continue

                val midX = (cellL + cellR) * 0.5f
                val midY = (cellT + cellB) * 0.5f
                val slots = listOf(
                    Triple(cellL, cellT, (midX - cellL - 12f) to (midY - cellT - 12f)),
                    Triple(midX + 12f, cellT, (cellR - midX - 12f) to (midY - cellT - 12f)),
                    Triple(cellL, midY + 12f, (midX - cellL - 12f) to (cellB - midY - 12f)),
                    Triple(midX + 12f, midY + 12f, (cellR - midX - 12f) to (cellB - midY - 12f))
                )
                slots.forEachIndexed { idx, (bx, by, wh) ->
                    val (bw, bh) = wh
                    if (bw < 48f || bh < 48f) return@forEachIndexed
                    // Leave a few charming open courtyard slots in this small city
                    if ((ix + iy + idx) % 5 == 0) return@forEachIndexed

                    val distFromCenter = hypot(cx - OPEN_WORLD_SIZE * 0.5f, cy - OPEN_WORLD_SIZE * 0.5f)
                    val isInnerRing = distFromCenter < 480f
                    val tallFactor = if (isInnerRing) {
                        0.62f + rng.nextFloat() * 0.38f
                    } else {
                        0.36f + rng.nextFloat() * 0.42f
                    }
                    val heightPx = 56f + tallFactor * 124f
                    val palette = wallPalettes[(ix * 3 + iy + idx) % wallPalettes.size]
                    val style = (ix + iy * 2 + idx) % 4
                    list += WorldBuilding(
                        x = bx,
                        y = by,
                        w = bw,
                        h = bh,
                        heightFactor = tallFactor,
                        districtColor = dist.color,
                        hasHelipad = tallFactor > 0.78f && rng.nextFloat() < 0.38f,
                        hasBeacon = tallFactor > 0.72f,
                        isLandmark = isInnerRing && tallFactor > 0.88f,
                        height = heightPx,
                        wallColor = palette.first,
                        roofColor = palette.second,
                        style = style
                    )
                }
            }
        }
        return list
    }

    private fun generateTrees(): List<WorldTree> {
        val list = mutableListOf<WorldTree>()
        val foliageColors = listOf(Color(0xFF1A8F63), Color(0xFF22A670), Color(0xFF157856))

        // Ring of lush trees inside Central Plaza Solar park
        val cx = 800f
        val cy = 800f
        repeat(10) { i ->
            val a = (i / 10f) * (PI * 2).toFloat()
            list += WorldTree(
                x = cx + cos(a) * 84f,
                y = cy + sin(a) * 84f,
                scale = 0.9f + rng.nextFloat() * 0.32f,
                foliageColor = foliageColors[i % foliageColors.size]
            )
        }

        // Pocket park trees
        parks.drop(1).forEach { p ->
            repeat(6) { i ->
                list += WorldTree(
                    x = p.x + 28f + rng.nextFloat() * (p.w - 56f),
                    y = p.y + 28f + rng.nextFloat() * (p.h - 56f),
                    scale = 0.85f + rng.nextFloat() * 0.35f,
                    foliageColor = foliageColors[i % foliageColors.size]
                )
            }
        }

        // Avenue sidewalk trees
        AVENUE_POSITIONS.forEach { ave ->
            listOf(230f, 610f, 990f, 1370f).forEachIndexed { idx, along ->
                val side = if (idx % 2 == 0) 48f else -48f
                if (!isInsideBuilding(ave + side, along)) {
                    list += WorldTree(ave + side, along, 0.72f, foliageColors[idx % foliageColors.size])
                }
                if (!isInsideBuilding(along, ave - side)) {
                    list += WorldTree(along, ave - side, 0.72f, foliageColors[(idx + 1) % foliageColors.size])
                }
            }
        }
        return list
    }

    private fun isInsideBuilding(x: Float, y: Float): Boolean =
        buildings.any { x >= it.x - 12f && x <= it.x + it.w + 12f && y >= it.y - 12f && y <= it.y + it.h + 12f }

    private fun generateStreetLamps(): List<WorldLamp> {
        val list = mutableListOf<WorldLamp>()
        val lampPos = listOf(280f, 580f, 1020f, 1320f)
        AVENUE_POSITIONS.forEach { ave ->
            lampPos.forEach { pos ->
                list += WorldLamp(ave + 42f, pos, SolarGold)
                list += WorldLamp(pos, ave - 42f, VoltCyan)
            }
        }
        return list
    }

    private fun generateTraffic(): MutableList<TrafficCar> {
        val list = mutableListOf<TrafficCar>()
        val carColors = listOf(SolarGold, VoltCyan, SolarCrimson, Color(0xFFEAF1FF), EmeraldHero)
        AVENUE_POSITIONS.forEachIndexed { idx, ave ->
            repeat(4) { k ->
                val horiz = (idx + k) % 2 == 0
                val dir = if (k % 2 == 0) 1f else -1f
                val speed = (85f + rng.nextFloat() * 75f) * dir
                val pos = (k * 360f + rng.nextFloat() * 120f) % (OPEN_WORLD_SIZE - 80f) + 40f
                val lane = ave + dir * 15f
                list += if (horiz) {
                    TrafficCar(pos, lane, speed, 0f, carColors[rng.nextInt(carColors.size)], 26f)
                } else {
                    TrafficCar(lane, pos, 0f, speed, carColors[rng.nextInt(carColors.size)], 26f)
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
            listOf(-120f to -95f, 120f to 95f, 0f to 145f).forEach { (ox, oy) ->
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
            val droneHp = 58 + heroLevel * 9
            list += WorldDrone(
                id = nextId++,
                x = (cx + 110f).coerceIn(140f, OPEN_WORLD_SIZE - 140f),
                y = (cy - 90f).coerceIn(140f, OPEN_WORLD_SIZE - 140f),
                homeX = cx,
                homeY = cy,
                hp = droneHp,
                maxHp = droneHp,
                angle = rng.nextFloat() * 6.28f
            )
        }
        return list
    }

    private fun buildBeacons(list: List<MissionDefinition>): List<WorldBeacon> {
        return list.mapIndexed { idx, m ->
            val (cx, cy) = m.district.worldCenter()
            val offsetAngle = idx * 0.9f
            val ox = if (m.type == MissionType.MAIN) 0f else cos(offsetAngle) * 82f
            val oy = if (m.type == MissionType.MAIN) 0f else sin(offsetAngle) * 82f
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
            ?.takeIf { hypot(it.x - player.x, it.y - player.y) < 115f }
        return OpenWorldSnapshot(
            hero = hero,
            player = player,
            cameraX = cameraX,
            cameraY = cameraY,
            cameraZ = cameraZ,
            cameraYaw = cameraYaw,
            cameraPitch = cameraPitch,
            buildings = buildings,
            trees = trees,
            lamps = lamps,
            parks = parks,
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
