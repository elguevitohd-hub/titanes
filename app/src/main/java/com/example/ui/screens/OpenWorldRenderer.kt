package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.game.model.AVENUE_POSITIONS
import com.example.game.model.CityDistrict
import com.example.game.model.GraphicsQuality
import com.example.game.model.MissionType
import com.example.game.model.OPEN_WORLD_SIZE
import com.example.game.model.OpenWorldSnapshot
import com.example.game.model.worldCenter
import com.example.ui.theme.ComicInk
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

fun DrawScope.renderOpenWorld(
    state: OpenWorldSnapshot,
    animTime: Float,
    quality: GraphicsQuality = GraphicsQuality.HIGH,
    particlesEnabled: Boolean = true,
    bloomEnabled: Boolean = true
) {
    val vw = size.width
    val vh = size.height
    val worldScale = (size.minDimension / 720f).coerceIn(1.0f, 1.85f)
    val halfVisW = (vw * 0.5f) / worldScale
    val halfVisH = (vh * 0.5f) / worldScale
    val showBloom = bloomEnabled && quality != GraphicsQuality.LOW
    val showParticles = particlesEnabled && quality != GraphicsQuality.LOW
    val addBlend = if (showBloom) BlendMode.Plus else BlendMode.SrcOver
    val originX = vw * 0.5f - state.cameraX
    val originY = vh * 0.5f - state.cameraY

    // Base deep nocturnal city floor
    drawRect(color = Color(0xFF070C1B))

    scale(scale = worldScale, pivot = Offset(vw * 0.5f, vh * 0.5f)) {
        translate(left = originX, top = originY) {
            // Outer ocean / bay perimeter glow around Metropolis
            drawRect(
                color = Color(0xFF041322),
                topLeft = Offset(-600f, -600f),
                size = Size(OPEN_WORLD_SIZE + 1200f, OPEN_WORLD_SIZE + 1200f)
            )
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0A1128), Color(0xFF0B1530), Color(0xFF091024))),
                topLeft = Offset(0f, 0f),
                size = Size(OPEN_WORLD_SIZE, OPEN_WORLD_SIZE)
            )
            // Glowing city seawall border
            drawRect(
                color = VoltCyan.copy(alpha = 0.45f),
                topLeft = Offset(0f, 0f),
                size = Size(OPEN_WORLD_SIZE, OPEN_WORLD_SIZE),
                style = Stroke(width = 10f),
                blendMode = addBlend
            )

        // Neon avenues & highways
        AVENUE_POSITIONS.forEach { ave ->
            // Horizontal avenue
            drawRect(Color(0xFF111A33), Offset(0f, ave - 34f), Size(OPEN_WORLD_SIZE, 68f))
            drawLine(
                color = SolarGold.copy(alpha = 0.36f),
                start = Offset(0f, ave),
                end = Offset(OPEN_WORLD_SIZE, ave),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 22f))
            )
            // Vertical avenue
            drawRect(Color(0xFF111A33), Offset(ave - 34f, 0f), Size(68f, OPEN_WORLD_SIZE))
            drawLine(
                color = SolarGold.copy(alpha = 0.36f),
                start = Offset(ave, 0f),
                end = Offset(ave, OPEN_WORLD_SIZE),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 22f))
            )
        }

        // District glowing plazas
        CityDistrict.entries.forEach { d ->
            val (cx, cy) = d.worldCenter()
            drawCircle(
                brush = Brush.radialGradient(listOf(d.color.copy(alpha = 0.22f), Color.Transparent), Offset(cx, cy), 220f),
                radius = 220f,
                center = Offset(cx, cy),
                blendMode = addBlend
            )
            drawCircle(
                color = d.color.copy(alpha = 0.32f),
                radius = 128f,
                center = Offset(cx, cy),
                style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f)))
            )
        }

        // Moving luminous hover-traffic along avenues
        val trafficMinX = state.cameraX - halfVisW * 1.3f
        val trafficMaxX = state.cameraX + halfVisW * 1.3f
        val trafficMinY = state.cameraY - halfVisH * 1.3f
        val trafficMaxY = state.cameraY + halfVisH * 1.3f
        state.traffic.forEach { car ->
            if (car.x < trafficMinX || car.x > trafficMaxX ||
                car.y < trafficMinY || car.y > trafficMaxY
            ) return@forEach
            val horiz = car.vx != 0f
            val w = if (horiz) car.length else 7f
            val h = if (horiz) 7f else car.length
            if (showBloom) {
                drawCircle(car.color.copy(alpha = 0.28f), 14f, Offset(car.x, car.y), blendMode = BlendMode.Plus)
            }
            drawRoundRect(
                color = car.color.copy(alpha = 0.9f),
                topLeft = Offset(car.x - w / 2f, car.y - h / 2f),
                size = Size(w, h),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }

        // Extruded 3D-feel skyscrapers with shadows & neon rims (culled to scaled viewport!)
        val minVisX = state.cameraX - halfVisW * 1.36f
        val maxVisX = state.cameraX + halfVisW * 1.36f
        val minVisY = state.cameraY - halfVisH * 1.36f
        val maxVisY = state.cameraY + halfVisH * 1.36f
        state.buildings.forEach { b ->
            if (b.x + b.w < minVisX || b.x > maxVisX || b.y + b.h < minVisY || b.y > maxVisY) return@forEach
            val off = b.heightFactor * 16f
            // Soft cast shadow
            drawRoundRect(
                color = ComicInk.copy(alpha = 0.55f),
                topLeft = Offset(b.x + off, b.y + off),
                size = Size(b.w, b.h),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Building base facade
            drawRoundRect(
                color = Color(0xFF0E1630),
                topLeft = Offset(b.x, b.y),
                size = Size(b.w, b.h),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Elevated rooftop plate
            val roofX = b.x - off * 0.45f
            val roofY = b.y - off * 0.45f
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF1A2854), Color(0xFF0C142B)),
                    start = Offset(roofX, roofY),
                    end = Offset(roofX + b.w, roofY + b.h)
                ),
                topLeft = Offset(roofX, roofY),
                size = Size(b.w, b.h),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = b.districtColor.copy(alpha = 0.34f),
                topLeft = Offset(roofX, roofY),
                size = Size(b.w, b.h),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2f)
            )
            if (b.hasHelipad) {
                val hx = roofX + b.w * 0.5f
                val hy = roofY + b.h * 0.5f
                val hr = minOf(b.w, b.h) * 0.25f
                drawCircle(b.districtColor.copy(alpha = 0.55f), hr, Offset(hx, hy), style = Stroke(width = 2.5f))
                drawCircle(b.districtColor.copy(alpha = 0.16f), hr * 0.7f, Offset(hx, hy))
            }
            if (b.hasBeacon) {
                val blink = 0.35f + 0.65f * sin(animTime * 4f + b.x * 0.01f).coerceAtLeast(0f)
                drawCircle(SolarCrimson.copy(alpha = blink * 0.45f), 11f, Offset(roofX + 10f, roofY + 10f), blendMode = BlendMode.Plus)
                drawCircle(SolarCrimson.copy(alpha = blink), 3.2f, Offset(roofX + 10f, roofY + 10f))
            }
        }

        // Mission beacons (pulsing holographic entry rings!)
        state.beacons.forEach { beacon ->
            val pulse = (animTime * 0.85f) % 1f
            val isMain = beacon.mission.type == MissionType.MAIN
            val baseR = if (isMain) 86f else 72f
            drawCircle(
                brush = Brush.radialGradient(listOf(beacon.color.copy(alpha = 0.35f), Color.Transparent), Offset(beacon.x, beacon.y), baseR * 1.45f),
                radius = baseR * 1.45f,
                center = Offset(beacon.x, beacon.y),
                blendMode = addBlend
            )
            drawCircle(
                color = beacon.color.copy(alpha = 1f - pulse),
                radius = baseR * (0.55f + pulse * 0.9f),
                center = Offset(beacon.x, beacon.y),
                style = Stroke(width = 5f),
                blendMode = addBlend
            )
            drawCircle(
                color = beacon.color,
                radius = if (isMain) 32f else 24f,
                center = Offset(beacon.x, beacon.y),
                style = Stroke(width = 4f),
                blendMode = addBlend
            )
            drawCircle(
                color = Color.White,
                radius = if (isMain) 12f else 9f,
                center = Offset(beacon.x, beacon.y),
                blendMode = addBlend
            )
        }

        // Collectible Energy Orbs scattered on rooftops
        state.orbs.filter { !it.collected }.forEach { orb ->
            val bob = sin(animTime * 5f + orb.id) * 6f
            val pos = Offset(orb.x, orb.y + bob)
            drawCircle(
                brush = Brush.radialGradient(listOf(orb.color.copy(alpha = 0.72f), Color.Transparent), pos, 44f),
                radius = 44f,
                center = pos,
                blendMode = addBlend
            )
            rotate(animTime * 110f + orb.id * 35f, pos) {
                val p = Path().apply {
                    moveTo(pos.x, pos.y - 18f)
                    lineTo(pos.x + 14f, pos.y)
                    lineTo(pos.x, pos.y + 18f)
                    lineTo(pos.x - 14f, pos.y)
                    close()
                }
                drawPath(p, orb.color)
                drawPath(p, Color.White, style = Stroke(width = 2.5f))
            }
        }

        // Roaming patrol drones
        state.drones.forEach { d ->
            val flash = d.hitFlash > 0.25f
            drawCircle(DangerRed.copy(alpha = 0.35f), 32f, Offset(d.x, d.y), blendMode = addBlend)
            drawCircle(if (flash) Color.White else DangerRed, 19f, Offset(d.x, d.y))
            drawCircle(ComicInk, 19f, Offset(d.x, d.y), style = Stroke(width = 4f))
            drawCircle(SolarGold, 6f, Offset(d.x, d.y))
        }

        // Projectiles
        state.projectiles.forEach { pr ->
            drawCircle(pr.color.copy(alpha = 0.55f), 14f, Offset(pr.x, pr.y), blendMode = addBlend)
            drawCircle(Color.White, 5.5f, Offset(pr.x, pr.y))
        }

        // Free-roaming superhero with flowing cape & directional rotation
        val pl = state.player
        val deg = (pl.angleRad * (180f / PI.toFloat())) + 90f
        drawCircle(
            brush = Brush.radialGradient(listOf(state.hero.primaryColor.copy(alpha = 0.45f), Color.Transparent), Offset(pl.x, pl.y), 68f),
            radius = 68f,
            center = Offset(pl.x, pl.y),
            blendMode = addBlend
        )
        rotate(degrees = deg, pivot = Offset(pl.x, pl.y)) {
            val flame = 28f + 16f * sin(animTime * 36f) + if (pl.boostTimer > 0f) 28f else 0f
            val trail = Path().apply {
                moveTo(pl.x - 10f, pl.y + 18f)
                lineTo(pl.x, pl.y + 18f + flame)
                lineTo(pl.x + 10f, pl.y + 18f)
                close()
            }
            drawPath(trail, state.hero.primaryColor, blendMode = addBlend)

            val sway = sin(animTime * 14f) * 8f
            val cape = Path().apply {
                moveTo(pl.x - 18f, pl.y - 6f)
                lineTo(pl.x + 18f, pl.y - 6f)
                lineTo(pl.x + 24f + sway, pl.y + 34f)
                lineTo(pl.x - 24f + sway, pl.y + 34f)
                close()
            }
            drawPath(cape, state.hero.accentColor)
            drawPath(cape, ComicInk, style = Stroke(width = 3f))

            val torso = Path().apply {
                moveTo(pl.x, pl.y - 30f)
                lineTo(pl.x + 22f, pl.y + 4f)
                lineTo(pl.x + 12f, pl.y + 20f)
                lineTo(pl.x - 12f, pl.y + 20f)
                lineTo(pl.x - 22f, pl.y + 4f)
                close()
            }
            drawPath(torso, state.hero.primaryColor)
            drawPath(torso, ComicInk, style = Stroke(width = 3.5f))
            drawCircle(Color.White, 9.5f, Offset(pl.x, pl.y - 14f))
            drawCircle(ComicInk, 9.5f, Offset(pl.x, pl.y - 14f), style = Stroke(width = 2.5f))
        }

        // Particles
        if (showParticles) {
            state.particles.forEach { pt ->
                val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                drawCircle(pt.color.copy(alpha = alpha * 0.8f), pt.radius * (0.4f + 0.6f * alpha), Offset(pt.x, pt.y), blendMode = addBlend)
            }
        }
    }
    }

    // Off-screen directional arrow pointing to the nearest Main Mission beacon
    val mainBeacon = state.beacons.firstOrNull { it.mission.type == MissionType.MAIN } ?: state.beacons.firstOrNull()
    if (mainBeacon != null) {
        val dx = (mainBeacon.x - state.cameraX) * worldScale
        val dy = (mainBeacon.y - state.cameraY) * worldScale
        if (hypot(dx, dy) > minOf(vw, vh) * 0.44f) {
            val angle = atan2(dy, dx)
            val edgeR = minOf(vw, vh) * 0.38f
            val ax = vw * 0.5f + cos(angle) * edgeR
            val ay = vh * 0.5f + sin(angle) * edgeR
            val arrowScale = worldScale.coerceIn(1f, 1.5f)
            val deg = angle * (180f / PI.toFloat())
            rotate(degrees = deg, pivot = Offset(ax, ay)) {
                val arrow = Path().apply {
                    moveTo(ax + 20f * arrowScale, ay)
                    lineTo(ax - 12f * arrowScale, ay - 13f * arrowScale)
                    lineTo(ax - 5f * arrowScale, ay)
                    lineTo(ax - 12f * arrowScale, ay + 13f * arrowScale)
                    close()
                }
                drawPath(arrow, SolarGold)
                drawPath(arrow, ComicInk, style = Stroke(width = 3f * arrowScale))
            }
        }
    }

    // Floating virtual joystick indicator scaled ergonomically for high-DPI screens
    val jo = state.joystickOrigin
    val jc = state.joystickCurrent
    if (jo != null && jc != null) {
        val joyR = 52f * density
        val knobR = 22f * density
        drawCircle(VoltCyan.copy(alpha = 0.22f), joyR, Offset(jo.first, jo.second))
        drawCircle(VoltCyan.copy(alpha = 0.65f), joyR, Offset(jo.first, jo.second), style = Stroke(width = 2.5f * density))
        drawCircle(state.hero.primaryColor.copy(alpha = 0.85f), knobR, Offset(jc.first, jc.second))
    }

    // Subtle edge atmosphere vignette
    drawRect(
        brush = Brush.radialGradient(
            0f to Color.Transparent,
            0.66f to Color.Transparent,
            1f to NightSkyDeep.copy(alpha = 0.48f),
            center = Offset(vw * 0.5f, vh * 0.5f),
            radius = maxOf(vw, vh) * 0.72f
        )
    )
}

/**
 * Draws the live corner radar minimap showing streets, hero position, beacons, orbs, and drones.
 */
fun DrawScope.renderOpenWorldMinimap(state: OpenWorldSnapshot) {
    val mw = size.width
    val mh = size.height
    val scale = mw / OPEN_WORLD_SIZE

    drawRoundRect(color = Color(0xFF060A18).copy(alpha = 0.88f), cornerRadius = CornerRadius(14f, 14f))
    AVENUE_POSITIONS.forEach { ave ->
        val p = ave * scale
        drawLine(Color.White.copy(alpha = 0.14f), Offset(p, 0f), Offset(p, mh), strokeWidth = 1.5f)
        drawLine(Color.White.copy(alpha = 0.14f), Offset(0f, p), Offset(mw, p), strokeWidth = 1.5f)
    }

    state.orbs.filter { !it.collected }.forEach { orb ->
        drawCircle(orb.color.copy(alpha = 0.75f), 2.5f, Offset(orb.x * scale, orb.y * scale))
    }
    state.drones.forEach { d ->
        drawCircle(DangerRed, 3f, Offset(d.x * scale, d.y * scale))
    }
    state.beacons.forEach { b ->
        drawCircle(b.color, if (b.mission.type == MissionType.MAIN) 6f else 4.5f, Offset(b.x * scale, b.y * scale))
    }
    // Player arrow
    val px = state.player.x * scale
    val py = state.player.y * scale
    drawCircle(Color.White, 5.5f, Offset(px, py))
    drawCircle(state.hero.primaryColor, 3.6f, Offset(px, py))

    drawRoundRect(
        color = VoltCyan.copy(alpha = 0.72f),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = 2.5f)
    )
}
