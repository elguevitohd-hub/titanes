package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.model.AVENUE_POSITIONS
import com.example.game.model.GraphicsQuality
import com.example.game.model.MissionType
import com.example.game.model.OPEN_WORLD_SIZE
import com.example.game.model.OpenWorldSnapshot
import com.example.game.model.TrafficCar
import com.example.game.model.WorldBeacon
import com.example.game.model.WorldBuilding
import com.example.game.model.WorldDrone
import com.example.game.model.WorldLamp
import com.example.game.model.WorldOrb
import com.example.game.model.WorldParkZone
import com.example.game.model.WorldTree
import com.example.ui.theme.ComicInk
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// Reusable scratch objects (single UI-thread Canvas pass) to keep 60-120 FPS GC-free
private val sharedCam = City3DCamera()
private val p0 = ProjectedPoint()
private val p1 = ProjectedPoint()
private val p2 = ProjectedPoint()
private val p3 = ProjectedPoint()
private val p4 = ProjectedPoint()
private val p5 = ProjectedPoint()
private val p6 = ProjectedPoint()
private val p7 = ProjectedPoint()
private val scratchPath = Path()

private const val MAX_DRAW_DEPTH = 1450f
private const val ROAD_HALF_WIDTH = 34f

private class RenderItem(
    val depth: Float,
    val draw: DrawScope.() -> Unit
)

fun DrawScope.renderOpenWorld(
    state: OpenWorldSnapshot,
    animTime: Float,
    quality: GraphicsQuality = GraphicsQuality.HIGH,
    particlesEnabled: Boolean = true,
    bloomEnabled: Boolean = true,
    equippedOutfit: com.example.game.model.HeroOutfit? = null
) {
    val vw = size.width
    val vh = size.height
    val showBloom = bloomEnabled && quality != GraphicsQuality.LOW
    val showParticles = particlesEnabled && quality != GraphicsQuality.LOW
    val showWindows = quality != GraphicsQuality.LOW
    val addBlend = if (showBloom) BlendMode.Plus else BlendMode.SrcOver

    val camDist = 370f
    sharedCam.configure(
        targetX = state.cameraX,
        targetY = state.cameraY,
        targetZ = state.cameraZ,
        yawRad = state.cameraYaw,
        pitchRad = state.cameraPitch,
        distance = camDist,
        width = vw,
        height = vh
    )

    val horizonY = sharedCam.computeSkyHorizonY().coerceIn(vh * 0.14f, vh * 0.42f)

    // 1) Twilight-midnight 3D sky dome, moon, twinkling stars & rotating skyline silhouette
    draw3DSkyAndHorizon(vw, vh, horizonY, state.cameraYaw, animTime, quality)

    // 2) Coastal ocean & compact city island ground plane
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A1D36), Color(0xFF081427), Color(0xFF060E1D)),
            startY = horizonY,
            endY = vh
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(vw, vh - horizonY)
    )

    drawQuad3D(
        0f, 0f, 0f,
        OPEN_WORLD_SIZE, 0f, 0f,
        OPEN_WORLD_SIZE, OPEN_WORLD_SIZE, 0f,
        0f, OPEN_WORLD_SIZE, 0f,
        Color(0xFF151F3A),
        strokeColor = VoltCyan.copy(alpha = 0.55f),
        strokeWidth = 3f
    )

    // 3) Sidewalks, avenues, dashed lane lines & zebra crosswalks in true 3D perspective
    draw3DRoadNetwork(quality)

    // 4) Green neighborhood parks & Central Plaza Solar stone ring
    state.parks.forEach { park ->
        draw3DParkGround(park, animTime, addBlend)
    }

    // 5) Build depth-sorted painter's list of every 3D object (far -> near)
    val items = ArrayList<RenderItem>(180)

    // Buildings
    state.buildings.forEach { b ->
        val cx = b.x + b.w * 0.5f
        val cy = b.y + b.h * 0.5f
        val depth = sharedCam.depthOf(cx, cy, b.height * 0.35f)
        if (depth < -160f || depth > MAX_DRAW_DEPTH) return@forEach
        items.add(RenderItem(depth) {
            draw3DBuilding(b, depth, animTime, showWindows, showBloom, addBlend)
        })
    }

    // Central fountain centerpiece
    state.parks.filter { it.hasFountain }.forEach { p ->
        val fx = p.x + p.w * 0.5f
        val fy = p.y + p.h * 0.5f
        val depth = sharedCam.depthOf(fx, fy, 12f)
        if (depth > 20f && depth < MAX_DRAW_DEPTH) {
            items.add(RenderItem(depth) {
                draw3DFountain(fx, fy, animTime, addBlend)
            })
        }
    }

    // Trees
    state.trees.forEach { t ->
        val depth = sharedCam.depthOf(t.x, t.y, 20f)
        if (depth < 24f || depth > MAX_DRAW_DEPTH * 0.85f) return@forEach
        items.add(RenderItem(depth) { draw3DTree(t, depth) })
    }

    // Streetlamps
    if (quality != GraphicsQuality.LOW) {
        state.lamps.forEach { lamp ->
            val depth = sharedCam.depthOf(lamp.x, lamp.y, 18f)
            if (depth < 24f || depth > MAX_DRAW_DEPTH * 0.72f) return@forEach
            items.add(RenderItem(depth) { draw3DLamp(lamp, addBlend) })
        }
    }

    // 3D Cars driving along avenues
    state.traffic.forEach { car ->
        val depth = sharedCam.depthOf(car.x, car.y, 8f)
        if (depth < 24f || depth > MAX_DRAW_DEPTH * 0.85f) return@forEach
        items.add(RenderItem(depth) { draw3DCar(car, showBloom, addBlend) })
    }

    // Mission holographic pillars & beacons
    state.beacons.forEach { beacon ->
        val depth = sharedCam.depthOf(beacon.x, beacon.y, 35f)
        if (depth < 24f || depth > MAX_DRAW_DEPTH * 1.15f) return@forEach
        items.add(RenderItem(depth) { draw3DBeacon(beacon, animTime, addBlend) })
    }

    // Collectible energy orbs floating in 3D space
    state.orbs.forEach { orb ->
        if (orb.collected) return@forEach
        val depth = sharedCam.depthOf(orb.x, orb.y, 44f)
        if (depth < 24f || depth > MAX_DRAW_DEPTH * 0.92f) return@forEach
        items.add(RenderItem(depth) { draw3DOrb(orb, animTime, addBlend) })
    }

    // Enemy patrol drones hovering in 3D
    state.drones.forEach { d ->
        val depth = sharedCam.depthOf(d.x, d.y, 46f)
        if (depth < 24f || depth > MAX_DRAW_DEPTH * 0.95f) return@forEach
        items.add(RenderItem(depth) { draw3DDrone(d, animTime, addBlend) })
    }

    // 3D flying superhero
    val pl = state.player
    val playerDepth = sharedCam.depthOf(pl.x, pl.y, pl.z)
    items.add(RenderItem(playerDepth) {
        draw3DHero(state, animTime, addBlend, equippedOutfit)
    })

    // 3D projectiles
    state.projectiles.forEach { pr ->
        val depth = sharedCam.depthOf(pr.x, pr.y, 44f)
        if (depth < 24f || depth > MAX_DRAW_DEPTH) return@forEach
        items.add(RenderItem(depth) {
            if (sharedCam.project(pr.x, pr.y, 44f, p0)) {
                val r = (7f * sharedCam.screenScaleAt(p0.depth) * 0.35f).coerceIn(2.5f, 12f)
                drawCircle(pr.color.copy(alpha = 0.55f), r * 2.1f, Offset(p0.x, p0.y), blendMode = addBlend)
                drawCircle(Color.White, r, Offset(p0.x, p0.y))
            }
        })
    }

    // Particles in 3D space
    if (showParticles) {
        state.particles.forEach { pt ->
            val depth = sharedCam.depthOf(pt.x, pt.y, pt.z)
            if (depth < 24f || depth > MAX_DRAW_DEPTH * 0.85f) return@forEach
            items.add(RenderItem(depth) {
                if (sharedCam.project(pt.x, pt.y, pt.z, p0)) {
                    val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                    val r = (pt.radius * sharedCam.screenScaleAt(p0.depth) * 0.28f * (0.4f + 0.6f * alpha)).coerceIn(1.5f, 14f)
                    drawCircle(pt.color.copy(alpha = alpha * 0.82f), r, Offset(p0.x, p0.y), blendMode = addBlend)
                }
            })
        }
    }

    items.sortByDescending { it.depth }
    for (i in items.indices) {
        items[i].draw(this)
    }

    // 6) Off-screen directional indicator arrow toward the active Main Mission
    val mainBeacon = state.beacons.firstOrNull { it.mission.type == MissionType.MAIN } ?: state.beacons.firstOrNull()
    if (mainBeacon != null) {
        val visible = sharedCam.project(mainBeacon.x, mainBeacon.y, 60f, p0)
        val outside = !visible || p0.x < 36f || p0.x > vw - 36f || p0.y < 80f || p0.y > vh - 120f
        if (outside) {
            val dx = mainBeacon.x - pl.x
            val dy = mainBeacon.y - pl.y
            val worldAngle = atan2(dy, dx)
            // Transform angle relative to camera yaw so arrow points correctly on screen!
            val screenAngle = worldAngle - state.cameraYaw
            val edgeR = minOf(vw, vh) * 0.34f
            val ax = vw * 0.5f + cos(screenAngle) * edgeR
            val ay = (vh * 0.52f + sin(screenAngle) * edgeR).coerceIn(120f, vh - 160f)
            val deg = screenAngle * (180f / PI.toFloat())
            rotate(degrees = deg, pivot = Offset(ax, ay)) {
                scratchPath.reset()
                scratchPath.moveTo(ax + 20f, ay)
                scratchPath.lineTo(ax - 12f, ay - 13f)
                scratchPath.lineTo(ax - 5f, ay)
                scratchPath.lineTo(ax - 12f, ay + 13f)
                scratchPath.close()
                drawPath(scratchPath, SolarGold)
                drawPath(scratchPath, ComicInk, style = Stroke(width = 3f))
            }
        }
    }

    // 7) Floating virtual joystick indicator
    val jo = state.joystickOrigin
    val jc = state.joystickCurrent
    if (jo != null && jc != null) {
        val joyR = 50f * density
        val knobR = 20f * density
        drawCircle(VoltCyan.copy(alpha = 0.2f), joyR, Offset(jo.first, jo.second))
        drawCircle(VoltCyan.copy(alpha = 0.65f), joyR, Offset(jo.first, jo.second), style = Stroke(width = 2.5f * density))
        drawCircle(state.hero.primaryColor.copy(alpha = 0.88f), knobR, Offset(jc.first, jc.second))
    }

    // 8) Subtle atmospheric edge vignette
    drawRect(
        brush = Brush.radialGradient(
            0f to Color.Transparent,
            0.70f to Color.Transparent,
            1f to NightSkyDeep.copy(alpha = 0.42f),
            center = Offset(vw * 0.5f, vh * 0.5f),
            radius = maxOf(vw, vh) * 0.72f
        )
    )
}

/**
 * Projects a 3D world point using the current frame's camera so Compose callout overlays align cleanly.
 */
fun projectOpenWorldPoint(
    state: OpenWorldSnapshot,
    wx: Float,
    wy: Float,
    wz: Float,
    viewW: Float,
    viewH: Float
): Offset? {
    sharedCam.configure(
        targetX = state.cameraX,
        targetY = state.cameraY,
        targetZ = state.cameraZ,
        yawRad = state.cameraYaw,
        pitchRad = state.cameraPitch,
        distance = 370f,
        width = viewW,
        height = viewH
    )
    val pt = ProjectedPoint()
    return if (sharedCam.project(wx, wy, wz, pt)) Offset(pt.x, pt.y) else null
}

private fun DrawScope.draw3DSkyAndHorizon(
    vw: Float,
    vh: Float,
    horizonY: Float,
    yaw: Float,
    animTime: Float,
    quality: GraphicsQuality
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A112E), Color(0xFF1A2552), Color(0xFF334275)),
            startY = 0f,
            endY = horizonY + 8f
        ),
        topLeft = Offset.Zero,
        size = Size(vw, horizonY + 10f)
    )

    // Twinkling stars
    val starCount = if (quality == GraphicsQuality.LOW) 16 else 36
    val yawShift = (yaw / (PI * 2f).toFloat()) * vw
    for (i in 0 until starCount) {
        val sx = (((i * 97.3f + yawShift * -0.4f) % vw) + vw) % vw
        val sy = (i * 53.7f) % (horizonY * 0.78f).coerceAtLeast(10f)
        val twinkle = 0.35f + 0.65f * sin(animTime * 2.2f + i * 1.7f).coerceAtLeast(0f)
        drawCircle(Color.White.copy(alpha = twinkle * 0.85f), if (i % 5 == 0) 2.2f else 1.3f, Offset(sx, sy))
    }

    // Glowing crescent/full moon rotating subtly with yaw
    val moonX = ((((vw * 0.76f) - yawShift * 0.35f) % vw) + vw) % vw
    val moonY = horizonY * 0.36f
    drawCircle(
        brush = Brush.radialGradient(listOf(SolarGold.copy(alpha = 0.25f), Color.Transparent), Offset(moonX, moonY), 68f),
        radius = 68f,
        center = Offset(moonX, moonY)
    )
    drawCircle(Color(0xFFFFF3C4), 22f, Offset(moonX, moonY))

    // Distant rotating low-poly skyline ridge along the horizon
    val ridgeH = (vh * 0.055f).coerceAtLeast(22f)
    val count = 18
    val segW = vw / (count - 2)
    val parallaxOffset = (((yaw / (PI * 2f).toFloat()) * vw * -1.2f) % segW + segW) % segW
    for (i in -1..count) {
        val x = i * segW + parallaxOffset - segW
        val hSeed = ((i * 7 + 3) % 5) / 5f
        val bh = ridgeH * (0.45f + hSeed * 0.85f)
        drawRect(
            color = Color(0xFF101938),
            topLeft = Offset(x, horizonY - bh),
            size = Size(segW + 2f, bh + 4f)
        )
    }

    // Soft glowing horizon mist separating sky from small city island
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color.Transparent, VoltCyan.copy(alpha = 0.14f), Color.Transparent),
            startY = horizonY - 26f,
            endY = horizonY + 26f
        ),
        topLeft = Offset(0f, horizonY - 26f),
        size = Size(vw, 52f)
    )
}

private fun DrawScope.draw3DRoadNetwork(quality: GraphicsQuality) {
    val roadColor = Color(0xFF1F273B)
    val sidewalkColor = Color(0xFF333F5E)
    val lineColor = SolarGold.copy(alpha = 0.62f)

    // Raised sidewalks bordering each avenue
    AVENUE_POSITIONS.forEach { ave ->
        drawQuad3D(0f, ave - 46f, 0.2f, OPEN_WORLD_SIZE, ave - 46f, 0.2f, OPEN_WORLD_SIZE, ave + 46f, 0.2f, 0f, ave + 46f, 0.2f, sidewalkColor)
        drawQuad3D(ave - 46f, 0f, 0.2f, ave + 46f, 0f, 0.2f, ave + 46f, OPEN_WORLD_SIZE, 0.2f, ave - 46f, OPEN_WORLD_SIZE, 0.2f, sidewalkColor)
    }

    // Asphalt roadways
    AVENUE_POSITIONS.forEach { ave ->
        drawQuad3D(0f, ave - ROAD_HALF_WIDTH, 0.5f, OPEN_WORLD_SIZE, ave - ROAD_HALF_WIDTH, 0.5f, OPEN_WORLD_SIZE, ave + ROAD_HALF_WIDTH, 0.5f, 0f, ave + ROAD_HALF_WIDTH, 0.5f, roadColor)
        drawQuad3D(ave - ROAD_HALF_WIDTH, 0f, 0.5f, ave + ROAD_HALF_WIDTH, 0f, 0.5f, ave + ROAD_HALF_WIDTH, OPEN_WORLD_SIZE, 0.5f, ave - ROAD_HALF_WIDTH, OPEN_WORLD_SIZE, 0.5f, roadColor)
    }

    // Dashed yellow centerlines
    val dashStep = 76f
    val dashLen = 34f
    AVENUE_POSITIONS.forEach { ave ->
        var pos = 20f
        while (pos < OPEN_WORLD_SIZE - 20f) {
            drawLine3D(pos, ave, 0.9f, (pos + dashLen).coerceAtMost(OPEN_WORLD_SIZE), ave, 0.9f, lineColor, 2.2f)
            drawLine3D(ave, pos, 0.9f, ave, (pos + dashLen).coerceAtMost(OPEN_WORLD_SIZE), 0.9f, lineColor, 2.2f)
            pos += dashStep
        }
    }

    // Zebra crosswalks around intersections
    if (quality != GraphicsQuality.LOW) {
        val white = Color.White.copy(alpha = 0.52f)
        AVENUE_POSITIONS.forEach { ax ->
            AVENUE_POSITIONS.forEach { ay ->
                for (s in -2..2) {
                    val off = s * 11f
                    drawLine3D(ax - ROAD_HALF_WIDTH - 12f, ay + off, 0.9f, ax - ROAD_HALF_WIDTH - 2f, ay + off, 0.9f, white, 2f)
                    drawLine3D(ax + ROAD_HALF_WIDTH + 2f, ay + off, 0.9f, ax + ROAD_HALF_WIDTH + 12f, ay + off, 0.9f, white, 2f)
                }
            }
        }
    }
}

private fun DrawScope.draw3DParkGround(park: WorldParkZone, animTime: Float, addBlend: BlendMode) {
    drawQuad3D(
        park.x, park.y, 0.6f,
        park.x + park.w, park.y, 0.6f,
        park.x + park.w, park.y + park.h, 0.6f,
        park.x, park.y + park.h, 0.6f,
        Color(0xFF174F41),
        strokeColor = EmeraldHero.copy(alpha = 0.45f),
        strokeWidth = 2f
    )
    if (park.hasFountain) {
        val cx = park.x + park.w * 0.5f
        val cy = park.y + park.h * 0.5f
        // Stone plaza octagon pad
        drawQuad3D(
            cx - 46f, cy - 46f, 1.1f,
            cx + 46f, cy - 46f, 1.1f,
            cx + 46f, cy + 46f, 1.1f,
            cx - 46f, cy + 46f, 1.1f,
            Color(0xFF4A597D)
        )
        val pulse = 0.5f + 0.5f * sin(animTime * 2.5f)
        if (sharedCam.project(cx, cy, 2f, p0)) {
            val r = (48f * sharedCam.screenScaleAt(p0.depth)).coerceIn(8f, 140f)
            drawCircle(VoltCyan.copy(alpha = 0.16f + pulse * 0.12f), r, Offset(p0.x, p0.y), blendMode = addBlend)
        }
    }
}

private fun DrawScope.draw3DFountain(cx: Float, cy: Float, animTime: Float, addBlend: BlendMode) {
    // Low 3D fountain stone basin
    drawBox3D(cx - 28f, cy - 28f, 0f, 56f, 56f, 12f, Color(0xFF627298), Color(0xFF18B5D9), Color(0xFF28D6F5))
    // Center pedestal
    drawBox3D(cx - 8f, cy - 8f, 10f, 16f, 16f, 24f, Color(0xFF8193BD), Color(0xFF9EB0D9), Color.Transparent)
    // Shimmering animated water jet arcs
    if (sharedCam.project(cx, cy, 34f, p0)) {
        val sc = sharedCam.screenScaleAt(p0.depth)
        val jetH = (18f + sin(animTime * 7f) * 5f) * sc * 0.55f
        drawCircle(VoltCyan.copy(alpha = 0.6f), (12f * sc * 0.45f).coerceIn(3f, 22f), Offset(p0.x, p0.y - jetH * 0.35f), blendMode = addBlend)
        drawCircle(Color.White.copy(alpha = 0.85f), (5f * sc * 0.4f).coerceIn(2f, 10f), Offset(p0.x, p0.y - jetH * 0.55f))
    }
}

private fun DrawScope.draw3DBuilding(
    b: WorldBuilding,
    depth: Float,
    animTime: Float,
    showWindows: Boolean,
    showBloom: Boolean,
    addBlend: BlendMode
) {
    val x0 = b.x
    val y0 = b.y
    val x1 = b.x + b.w
    val y1 = b.y + b.h
    val h = b.height

    val camX = sharedCam.camX
    val camY = sharedCam.camY

    val litLeft = shadeColor(b.wallColor, 1.08f)
    val litRight = shadeColor(b.wallColor, 0.80f)
    val litFront = shadeColor(b.wallColor, 0.94f)
    val litBack = shadeColor(b.wallColor, 0.72f)
    val winColor = if (b.style == 1) SolarGold.copy(alpha = 0.78f) else VoltCyan.copy(alpha = 0.70f)

    // Back-face culled vertical walls (drawn only if camera faces that side!)
    if (camY < y0) { // North face (-Y normal)
        drawBuildingFace(x0, y0, x1, y0, h, litBack, b.districtColor, winColor, showWindows && depth < 980f)
    }
    if (camY > y1) { // South face (+Y normal)
        drawBuildingFace(x1, y1, x0, y1, h, litFront, b.districtColor, winColor, showWindows && depth < 980f)
    }
    if (camX < x0) { // West face (-X normal)
        drawBuildingFace(x0, y1, x0, y0, h, litLeft, b.districtColor, winColor, showWindows && depth < 980f)
    }
    if (camX > x1) { // East face (+X normal)
        drawBuildingFace(x1, y0, x1, y1, h, litRight, b.districtColor, winColor, showWindows && depth < 980f)
    }

    // Rooftop plate (visible when camera is higher than the roof)
    if (sharedCam.camZ > h) {
        drawQuad3D(
            x0, y0, h,
            x1, y0, h,
            x1, y1, h,
            x0, y1, h,
            b.roofColor,
            strokeColor = b.districtColor.copy(alpha = 0.55f),
            strokeWidth = 2f
        )
    }

    // Stepped penthouse crown for tall/landmark buildings
    if (b.style == 2 || b.isLandmark) {
        val pad = minOf(b.w, b.h) * 0.22f
        drawBox3D(
            x0 + pad, y0 + pad, h,
            b.w - pad * 2f, b.h - pad * 2f, 18f,
            shadeColor(b.wallColor, 1.12f),
            shadeColor(b.roofColor, 1.18f),
            b.districtColor.copy(alpha = 0.5f)
        )
    } else if (b.hasHelipad) {
        val cx = (x0 + x1) * 0.5f
        val cy = (y0 + y1) * 0.5f
        if (sharedCam.project(cx, cy, h + 1f, p0)) {
            val r = (minOf(b.w, b.h) * 0.28f * sharedCam.screenScaleAt(p0.depth)).coerceIn(4f, 44f)
            drawCircle(b.districtColor.copy(alpha = 0.65f), r, Offset(p0.x, p0.y), style = Stroke(width = 2.2f))
        }
    }

    // Blinking aviation antenna on taller rooftops
    if (b.hasBeacon) {
        val ax = x0 + b.w * 0.24f
        val ay = y0 + b.h * 0.24f
        drawLine3D(ax, ay, h, ax, ay, h + 20f, Color(0xFF9EB0D9), 2f)
        if (sharedCam.project(ax, ay, h + 22f, p0)) {
            val blink = 0.35f + 0.65f * sin(animTime * 4.5f + b.x * 0.02f).coerceAtLeast(0f)
            if (showBloom) {
                drawCircle(SolarCrimson.copy(alpha = blink * 0.48f), 10f, Offset(p0.x, p0.y), blendMode = addBlend)
            }
            drawCircle(SolarCrimson.copy(alpha = blink), 3.2f, Offset(p0.x, p0.y))
        }
    }
}

private fun DrawScope.drawBuildingFace(
    ax: Float,
    ay: Float,
    bx: Float,
    by: Float,
    height: Float,
    faceColor: Color,
    accentColor: Color,
    windowColor: Color,
    drawWindows: Boolean
) {
    val v0 = sharedCam.project(ax, ay, 0f, p0)
    val v1 = sharedCam.project(bx, by, 0f, p1)
    val v2 = sharedCam.project(bx, by, height, p2)
    val v3 = sharedCam.project(ax, ay, height, p3)
    if (!v0 && !v1 && !v2 && !v3) return
    sharedCam.projectClamped(ax, ay, 0f, p0)
    sharedCam.projectClamped(bx, by, 0f, p1)
    sharedCam.projectClamped(bx, by, height, p2)
    sharedCam.projectClamped(ax, ay, height, p3)

    scratchPath.reset()
    scratchPath.moveTo(p0.x, p0.y)
    scratchPath.lineTo(p1.x, p1.y)
    scratchPath.lineTo(p2.x, p2.y)
    scratchPath.lineTo(p3.x, p3.y)
    scratchPath.close()
    drawPath(scratchPath, faceColor)
    drawPath(scratchPath, ComicInk.copy(alpha = 0.5f), style = Stroke(width = 1.4f))

    // Glowing roof trim accent stripe
    drawLine(accentColor.copy(alpha = 0.5f), Offset(p3.x, p3.y), Offset(p2.x, p2.y), strokeWidth = 2f)

    // Perspective-correct lit window grid along the facade
    if (drawWindows && v0 && v1 && v2 && v3) {
        val rows = (height / 24f).toInt().coerceIn(2, 6)
        val cols = 3
        for (r in 1..rows) {
            val zFrac = (r - 0.35f) / (rows + 0.5f)
            for (c in 1..cols) {
                val hFrac = c / (cols + 1f)
                // Skip a few windows deterministically for lively nighttime city look
                if (((ax.toInt() + r * 3 + c * 7) % 5) == 0) continue
                val wx = ax + (bx - ax) * hFrac
                val wy = ay + (by - ay) * hFrac
                val wz = height * zFrac
                if (sharedCam.project(wx, wy, wz, p4)) {
                    val sc = (sharedCam.screenScaleAt(p4.depth) * 4.5f).coerceIn(1.8f, 6.5f)
                    drawRect(
                        color = windowColor,
                        topLeft = Offset(p4.x - sc * 0.6f, p4.y - sc * 0.7f),
                        size = Size(sc * 1.2f, sc * 1.4f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.draw3DTree(tree: WorldTree, depth: Float) {
    // Ground shadow
    if (sharedCam.project(tree.x, tree.y, 0.8f, p0)) {
        val sc = sharedCam.screenScaleAt(depth)
        drawOval(
            color = ComicInk.copy(alpha = 0.36f),
            topLeft = Offset(p0.x - 14f * sc * tree.scale, p0.y - 6f * sc * tree.scale),
            size = Size(28f * sc * tree.scale, 12f * sc * tree.scale)
        )
    }
    // Trunk
    drawLine3D(tree.x, tree.y, 0f, tree.x, tree.y, 18f * tree.scale, Color(0xFF6B4423), (5f * tree.scale).coerceAtLeast(2.2f))
    // Two-tier 3D foliage canopy
    if (sharedCam.project(tree.x, tree.y, 24f * tree.scale, p1)) {
        val r = (14f * sharedCam.screenScaleAt(p1.depth) * tree.scale).coerceIn(4f, 34f)
        drawCircle(shadeColor(tree.foliageColor, 0.78f), r, Offset(p1.x, p1.y))
        drawCircle(tree.foliageColor, r * 0.78f, Offset(p1.x - r * 0.14f, p1.y - r * 0.22f))
        drawCircle(ComicInk.copy(alpha = 0.38f), r, Offset(p1.x, p1.y), style = Stroke(width = 1.4f))
    }
}

private fun DrawScope.draw3DLamp(lamp: WorldLamp, addBlend: BlendMode) {
    drawLine3D(lamp.x, lamp.y, 0f, lamp.x, lamp.y, 26f, Color(0xFF475778), 2.2f)
    if (sharedCam.project(lamp.x, lamp.y, 0.9f, p0)) {
        val r = (18f * sharedCam.screenScaleAt(p0.depth)).coerceIn(4f, 36f)
        drawCircle(lamp.lightColor.copy(alpha = 0.16f), r, Offset(p0.x, p0.y), blendMode = addBlend)
    }
    if (sharedCam.project(lamp.x, lamp.y, 27f, p1)) {
        drawCircle(lamp.lightColor.copy(alpha = 0.5f), 7f, Offset(p1.x, p1.y), blendMode = addBlend)
        drawCircle(Color.White, 2.5f, Offset(p1.x, p1.y))
    }
}

private fun DrawScope.draw3DCar(car: TrafficCar, showBloom: Boolean, addBlend: BlendMode) {
    val horiz = car.vx != 0f
    val w = if (horiz) car.length else 12f
    val h = if (horiz) 12f else car.length
    val x0 = car.x - w * 0.5f
    val y0 = car.y - h * 0.5f
    // Lower chassis
    drawBox3D(x0, y0, 1f, w, h, 8f, shadeColor(car.color, 0.85f), car.color, ComicInk.copy(alpha = 0.55f))
    // Raised cabin roof
    val cw = if (horiz) w * 0.52f else w * 0.82f
    val ch = if (horiz) h * 0.82f else h * 0.52f
    drawBox3D(car.x - cw * 0.5f, car.y - ch * 0.5f, 8f, cw, ch, 6f, Color(0xFF1B2B4B), Color(0xFFD6E6FF).copy(alpha = 0.8f), ComicInk.copy(alpha = 0.45f))

    // Glowing headlights ahead
    if (showBloom) {
        val hx = car.x + (if (horiz) (if (car.vx > 0) w * 0.55f else -w * 0.55f) else 0f)
        val hy = car.y + (if (!horiz) (if (car.vy > 0) h * 0.55f else -h * 0.55f) else 0f)
        if (sharedCam.project(hx, hy, 5f, p0)) {
            drawCircle(SolarGold.copy(alpha = 0.48f), 7f, Offset(p0.x, p0.y), blendMode = addBlend)
        }
    }
}

private fun DrawScope.draw3DBeacon(beacon: WorldBeacon, animTime: Float, addBlend: BlendMode) {
    val isMain = beacon.mission.type == MissionType.MAIN
    val pulse = (animTime * 0.9f) % 1f

    // Ground ring
    if (sharedCam.project(beacon.x, beacon.y, 1.5f, p0)) {
        val sc = sharedCam.screenScaleAt(p0.depth)
        val r = ((if (isMain) 54f else 42f) * sc).coerceIn(10f, 110f)
        drawOval(
            color = beacon.color.copy(alpha = 1f - pulse),
            topLeft = Offset(p0.x - r * (0.65f + pulse * 0.7f), p0.y - r * 0.45f * (0.65f + pulse * 0.7f)),
            size = Size(r * 2f * (0.65f + pulse * 0.7f), r * 0.9f * (0.65f + pulse * 0.7f)),
            style = Stroke(width = 4f),
            blendMode = addBlend
        )
        drawOval(
            color = beacon.color.copy(alpha = 0.35f),
            topLeft = Offset(p0.x - r * 0.75f, p0.y - r * 0.42f),
            size = Size(r * 1.5f, r * 0.84f),
            blendMode = addBlend
        )
    }

    // Tall vertical holographic light beam rising into the 3D sky
    if (sharedCam.project(beacon.x, beacon.y, 2f, p0) && sharedCam.project(beacon.x, beacon.y, if (isMain) 260f else 190f, p1)) {
        val beamW = (if (isMain) 14f else 9f) * sharedCam.screenScaleAt(p0.depth).coerceIn(0.4f, 1.8f)
        drawLine(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, beacon.color.copy(alpha = 0.42f), beacon.color.copy(alpha = 0.72f)),
                startY = p1.y,
                endY = p0.y
            ),
            start = Offset(p0.x, p0.y),
            end = Offset(p1.x, p1.y),
            strokeWidth = beamW,
            blendMode = addBlend
        )
        drawLine(Color.White.copy(alpha = 0.7f), Offset(p0.x, p0.y), Offset(p1.x, p1.y), strokeWidth = 2.5f, blendMode = addBlend)
    }
}

private fun DrawScope.draw3DOrb(orb: WorldOrb, animTime: Float, addBlend: BlendMode) {
    val bob = sin(animTime * 4.8f + orb.id) * 6f
    val orbZ = 44f + bob
    // Shadow on street
    if (sharedCam.project(orb.x, orb.y, 1.2f, p0)) {
        val sr = (12f * sharedCam.screenScaleAt(p0.depth)).coerceIn(3f, 22f)
        drawOval(ComicInk.copy(alpha = 0.42f), Offset(p0.x - sr, p0.y - sr * 0.45f), Size(sr * 2f, sr * 0.9f))
    }
    if (sharedCam.project(orb.x, orb.y, orbZ, p1)) {
        val s = (16f * sharedCam.screenScaleAt(p1.depth)).coerceIn(5f, 34f)
        drawCircle(
            brush = Brush.radialGradient(listOf(orb.color.copy(alpha = 0.7f), Color.Transparent), Offset(p1.x, p1.y), s * 2.2f),
            radius = s * 2.2f,
            center = Offset(p1.x, p1.y),
            blendMode = addBlend
        )
        rotate(animTime * 95f + orb.id * 35f, Offset(p1.x, p1.y)) {
            scratchPath.reset()
            scratchPath.moveTo(p1.x, p1.y - s)
            scratchPath.lineTo(p1.x + s * 0.75f, p1.y)
            scratchPath.lineTo(p1.x, p1.y + s)
            scratchPath.lineTo(p1.x - s * 0.75f, p1.y)
            scratchPath.close()
            drawPath(scratchPath, orb.color)
            drawPath(scratchPath, Color.White, style = Stroke(width = 2.2f))
        }
    }
}

private fun DrawScope.draw3DDrone(d: WorldDrone, animTime: Float, addBlend: BlendMode) {
    val hoverZ = 46f + sin(animTime * 5f + d.id) * 5f
    if (sharedCam.project(d.x, d.y, 1.2f, p0)) {
        val sr = (16f * sharedCam.screenScaleAt(p0.depth)).coerceIn(4f, 26f)
        drawOval(ComicInk.copy(alpha = 0.45f), Offset(p0.x - sr, p0.y - sr * 0.45f), Size(sr * 2f, sr * 0.9f))
    }
    if (sharedCam.project(d.x, d.y, hoverZ, p1)) {
        val sc = sharedCam.screenScaleAt(p1.depth)
        val r = (16f * sc).coerceIn(6f, 30f)
        val bodyColor = if (d.hitFlash > 0.25f) Color.White else DangerRed
        drawCircle(DangerRed.copy(alpha = 0.35f), r * 1.75f, Offset(p1.x, p1.y), blendMode = addBlend)
        // Side thruster pods
        drawCircle(Color(0xFF28324C), r * 0.48f, Offset(p1.x - r * 1.05f, p1.y))
        drawCircle(Color(0xFF28324C), r * 0.48f, Offset(p1.x + r * 1.05f, p1.y))
        // Core armored sphere
        drawCircle(bodyColor, r, Offset(p1.x, p1.y))
        drawCircle(ComicInk, r, Offset(p1.x, p1.y), style = Stroke(width = 2.8f))
        drawCircle(SolarGold, r * 0.35f, Offset(p1.x, p1.y))
        // Mini HP bar above wounded drone
        if (d.hp < d.maxHp) {
            val bw = r * 2.2f
            val ratio = (d.hp.toFloat() / d.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            drawRect(ComicInk, Offset(p1.x - bw * 0.5f, p1.y - r * 1.55f), Size(bw, 5f))
            drawRect(DangerRed, Offset(p1.x - bw * 0.5f, p1.y - r * 1.55f), Size(bw * ratio, 5f))
        }
    }
}

private fun DrawScope.draw3DHero(
    state: OpenWorldSnapshot,
    animTime: Float,
    addBlend: BlendMode,
    equippedOutfit: com.example.game.model.HeroOutfit? = null
) {
    val pl = state.player
    val suitPrimary = equippedOutfit?.primaryColor ?: state.hero.primaryColor
    val suitAccent = equippedOutfit?.accentColor ?: state.hero.accentColor
    val suitHelmet = equippedOutfit?.helmetColor ?: Color.White
    // Ground contact shadow directly beneath hero
    if (sharedCam.project(pl.x, pl.y, 1.5f, p0)) {
        val sc = sharedCam.screenScaleAt(p0.depth)
        val altFactor = (1f - (pl.z / 260f)).coerceIn(0.42f, 1f)
        val sr = (22f * sc * altFactor).coerceIn(6f, 40f)
        drawOval(
            color = ComicInk.copy(alpha = 0.52f * altFactor),
            topLeft = Offset(p0.x - sr, p0.y - sr * 0.45f),
            size = Size(sr * 2f, sr * 0.9f)
        )
    }

    if (!sharedCam.project(pl.x, pl.y, pl.z, p1)) return
    val sc = (sharedCam.screenScaleAt(p1.depth) * 1.08f).coerceIn(0.65f, 1.7f)
    val screenDirRad = (pl.angleRad - state.cameraYaw) + (PI.toFloat() * 0.5f)
    val bankDeg = sin(screenDirRad) * 28f + pl.bank * 22f

    // Subtle energy halo behind the hero
    drawCircle(
        brush = Brush.radialGradient(
            listOf(suitPrimary.copy(alpha = 0.46f), Color.Transparent),
            Offset(p1.x, p1.y),
            48f * sc
        ),
        radius = 48f * sc,
        center = Offset(p1.x, p1.y),
        blendMode = addBlend
    )

    rotate(degrees = bankDeg, pivot = Offset(p1.x, p1.y)) {
        // Thruster energy trail behind hero
        val flame = (26f + 12f * sin(animTime * 36f) + if (pl.boostTimer > 0f) 24f else 0f) * sc
        scratchPath.reset()
        scratchPath.moveTo(p1.x - 9f * sc, p1.y + 12f * sc)
        scratchPath.lineTo(p1.x, p1.y + 12f * sc + flame)
        scratchPath.lineTo(p1.x + 9f * sc, p1.y + 12f * sc)
        scratchPath.close()
        drawPath(scratchPath, suitPrimary, blendMode = addBlend)

        // Flowing dynamic cape
        val sway = sin(animTime * 14f) * 7f * sc
        scratchPath.reset()
        scratchPath.moveTo(p1.x - 16f * sc, p1.y - 6f * sc)
        scratchPath.lineTo(p1.x + 16f * sc, p1.y - 6f * sc)
        scratchPath.lineTo(p1.x + 22f * sc + sway, p1.y + 30f * sc)
        scratchPath.lineTo(p1.x - 22f * sc + sway, p1.y + 30f * sc)
        scratchPath.close()
        drawPath(scratchPath, suitAccent)
        drawPath(scratchPath, ComicInk, style = Stroke(width = 2.6f * sc))

        // Heroic armored torso/shoulders
        scratchPath.reset()
        scratchPath.moveTo(p1.x, p1.y - 25f * sc)
        scratchPath.lineTo(p1.x + 19f * sc, p1.y + 2f * sc)
        scratchPath.lineTo(p1.x + 11f * sc, p1.y + 16f * sc)
        scratchPath.lineTo(p1.x - 11f * sc, p1.y + 16f * sc)
        scratchPath.lineTo(p1.x - 19f * sc, p1.y + 2f * sc)
        scratchPath.close()
        drawPath(scratchPath, suitPrimary)
        drawPath(scratchPath, ComicInk, style = Stroke(width = 3f * sc))

        // Head & heroic visor highlight
        drawCircle(suitHelmet, 8.5f * sc, Offset(p1.x, p1.y - 12f * sc))
        drawCircle(ComicInk, 8.5f * sc, Offset(p1.x, p1.y - 12f * sc), style = Stroke(width = 2.2f * sc))
        if (equippedOutfit?.requiresFullCompletion == true) {
            scratchPath.reset()
            scratchPath.moveTo(p1.x - 8f * sc, p1.y - 20f * sc)
            scratchPath.lineTo(p1.x - 5.5f * sc, p1.y - 29f * sc)
            scratchPath.lineTo(p1.x, p1.y - 23.5f * sc)
            scratchPath.lineTo(p1.x + 5.5f * sc, p1.y - 29f * sc)
            scratchPath.lineTo(p1.x + 8f * sc, p1.y - 20f * sc)
            scratchPath.close()
            drawPath(scratchPath, Color(0xFFFFD600))
            drawPath(scratchPath, ComicInk, style = Stroke(width = 1.6f * sc))
        }
    }
}

private fun DrawScope.drawBox3D(
    x: Float,
    y: Float,
    z0: Float,
    w: Float,
    h: Float,
    dz: Float,
    sideColor: Color,
    topColor: Color,
    strokeColor: Color
) {
    val x1 = x + w
    val y1 = y + h
    val z1 = z0 + dz
    if (sharedCam.camY < y) drawQuad3D(x, y, z0, x1, y, z0, x1, y, z1, x, y, z1, shadeColor(sideColor, 0.78f), strokeColor, 1.2f)
    if (sharedCam.camY > y1) drawQuad3D(x1, y1, z0, x, y1, z0, x, y1, z1, x1, y1, z1, sideColor, strokeColor, 1.2f)
    if (sharedCam.camX < x) drawQuad3D(x, y1, z0, x, y, z0, x, y, z1, x, y1, z1, shadeColor(sideColor, 1.08f), strokeColor, 1.2f)
    if (sharedCam.camX > x1) drawQuad3D(x1, y, z0, x1, y1, z0, x1, y1, z1, x1, y, z1, shadeColor(sideColor, 0.85f), strokeColor, 1.2f)
    drawQuad3D(x, y, z1, x1, y, z1, x1, y1, z1, x, y1, z1, topColor, strokeColor, 1.2f)
}

private fun DrawScope.drawQuad3D(
    x0: Float, y0: Float, z0: Float,
    x1: Float, y1: Float, z1: Float,
    x2: Float, y2: Float, z2: Float,
    x3: Float, y3: Float, z3: Float,
    color: Color,
    strokeColor: Color = Color.Transparent,
    strokeWidth: Float = 0f
) {
    val v0 = sharedCam.project(x0, y0, z0, p4)
    val v1 = sharedCam.project(x1, y1, z1, p5)
    val v2 = sharedCam.project(x2, y2, z2, p6)
    val v3 = sharedCam.project(x3, y3, z3, p7)
    if (!v0 && !v1 && !v2 && !v3) return
    sharedCam.projectClamped(x0, y0, z0, p4)
    sharedCam.projectClamped(x1, y1, z1, p5)
    sharedCam.projectClamped(x2, y2, z2, p6)
    sharedCam.projectClamped(x3, y3, z3, p7)

    scratchPath.reset()
    scratchPath.moveTo(p4.x, p4.y)
    scratchPath.lineTo(p5.x, p5.y)
    scratchPath.lineTo(p6.x, p6.y)
    scratchPath.lineTo(p7.x, p7.y)
    scratchPath.close()
    drawPath(scratchPath, color)
    if (strokeWidth > 0f && strokeColor.alpha > 0f) {
        drawPath(scratchPath, strokeColor, style = Stroke(width = strokeWidth))
    }
}

private fun DrawScope.drawLine3D(
    x0: Float, y0: Float, z0: Float,
    x1: Float, y1: Float, z1: Float,
    color: Color,
    strokeWidth: Float
) {
    val v0 = sharedCam.project(x0, y0, z0, p4)
    val v1 = sharedCam.project(x1, y1, z1, p5)
    if (!v0 && !v1) return
    sharedCam.projectClamped(x0, y0, z0, p4)
    sharedCam.projectClamped(x1, y1, z1, p5)
    drawLine(color = color, start = Offset(p4.x, p4.y), end = Offset(p5.x, p5.y), strokeWidth = strokeWidth)
}

private fun shadeColor(color: Color, factor: Float): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

/**
 * Draws the live corner radar minimap showing streets, parks, camera heading, beacons, orbs, and drones.
 */
fun DrawScope.renderOpenWorldMinimap(state: OpenWorldSnapshot) {
    val mw = size.width
    val mh = size.height
    val scale = mw / OPEN_WORLD_SIZE

    drawRoundRect(color = Color(0xFF060A18).copy(alpha = 0.88f), cornerRadius = CornerRadius(14f, 14f))

    state.parks.forEach { p ->
        drawRect(
            color = EmeraldHero.copy(alpha = 0.35f),
            topLeft = Offset(p.x * scale, p.y * scale),
            size = Size(p.w * scale, p.h * scale)
        )
    }

    AVENUE_POSITIONS.forEach { ave ->
        val p = ave * scale
        drawLine(Color.White.copy(alpha = 0.22f), Offset(p, 0f), Offset(p, mh), strokeWidth = 2f)
        drawLine(Color.White.copy(alpha = 0.22f), Offset(0f, p), Offset(mw, p), strokeWidth = 2f)
    }

    state.orbs.filter { !it.collected }.forEach { orb ->
        drawCircle(orb.color.copy(alpha = 0.78f), 2.6f, Offset(orb.x * scale, orb.y * scale))
    }
    state.drones.forEach { d ->
        drawCircle(DangerRed, 3f, Offset(d.x * scale, d.y * scale))
    }
    state.beacons.forEach { b ->
        drawCircle(b.color, if (b.mission.type == MissionType.MAIN) 6f else 4.5f, Offset(b.x * scale, b.y * scale))
    }

    // Player + camera FOV cone on minimap
    val px = state.player.x * scale
    val py = state.player.y * scale
    val fwdX = sin(state.cameraYaw)
    val fwdY = -cos(state.cameraYaw)
    drawLine(
        color = VoltCyan.copy(alpha = 0.65f),
        start = Offset(px, py),
        end = Offset(px + fwdX * 14f, py + fwdY * 14f),
        strokeWidth = 2f
    )
    drawCircle(Color.White, 5.5f, Offset(px, py))
    drawCircle(state.hero.primaryColor, 3.6f, Offset(px, py))

    drawRoundRect(
        color = VoltCyan.copy(alpha = 0.72f),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = 2.5f)
    )
}
