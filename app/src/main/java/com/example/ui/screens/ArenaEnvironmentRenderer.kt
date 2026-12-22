package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.model.CityDistrict
import com.example.game.model.EnemyKind
import com.example.game.model.GameSnapshot
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class DistrictAtmosphere(
    val zenith: Color,
    val mid: Color,
    val horizon: Color,
    val accent: Color,
    val fog: Color
)

private fun districtAtmosphere(district: CityDistrict): DistrictAtmosphere = when (district) {
    CityDistrict.CENTRO_SOLAR -> DistrictAtmosphere(
        zenith = Color(0xFF060A18),
        mid = Color(0xFF10193B),
        horizon = Color(0xFF2B1C3E),
        accent = SolarGold,
        fog = Color(0xFFFF8F00)
    )
    CityDistrict.TORRE_VOLTIO -> DistrictAtmosphere(
        zenith = Color(0xFF040A16),
        mid = Color(0xFF071F3A),
        horizon = Color(0xFF0D3A58),
        accent = VoltCyan,
        fog = VoltCyan
    )
    CityDistrict.PUERTO_NEGRO -> DistrictAtmosphere(
        zenith = Color(0xFF0A0710),
        mid = Color(0xFF1E1122),
        horizon = Color(0xFF3E1822),
        accent = Color(0xFFFF6D00),
        fog = SolarCrimson
    )
    CityDistrict.BOVEDA_AUREA -> DistrictAtmosphere(
        zenith = Color(0xFF040C14),
        mid = Color(0xFF0A2430),
        horizon = Color(0xFF123B38),
        accent = EmeraldHero,
        fog = EmeraldHero
    )
    CityDistrict.OBSERVATORIO_NOVA -> DistrictAtmosphere(
        zenith = Color(0xFF060414),
        mid = Color(0xFF180E38),
        horizon = Color(0xFF3A1250),
        accent = NovaMagenta,
        fog = NovaViolet
    )
}

/**
 * Draws a multi-layer volumetric skyline backdrop with 2 parallax building planes,
 * sweeping searchlights, lit window matrices, rooftop beacons, nebula clouds, and
 * weather/ember particles for rich next-gen depth.
 */
fun DrawScope.renderNextGenEnvironment(
    state: GameSnapshot,
    animTime: Float,
    quality: com.example.game.model.GraphicsQuality = com.example.game.model.GraphicsQuality.HIGH,
    bloomEnabled: Boolean = true,
    highContrast: Boolean = false,
    reduceMotion: Boolean = false
) {
    val w = size.width
    val h = size.height
    val atmo = districtAtmosphere(state.mission.district)
    val bossPresent = state.enemies.any { it.kind == EnemyKind.BOSS }

    // 1. Atmospheric sky & nebula gradient tint (darker clean base in high contrast)
    if (highContrast) {
        drawRect(color = Color(0xFF02040A).copy(alpha = 0.84f))
    } else {
        drawRect(
            brush = Brush.verticalGradient(
                0f to atmo.zenith.copy(alpha = 0.72f),
                0.48f to atmo.mid.copy(alpha = 0.36f),
                0.85f to atmo.horizon.copy(alpha = 0.45f),
                1f to NightSkyDeep.copy(alpha = 0.78f)
            )
        )
    }

    if (quality == com.example.game.model.GraphicsQuality.LOW) return

    // 2. Drifting volumetric nebula / storm glow pools (HIGH + bloom)
    if (quality == com.example.game.model.GraphicsQuality.HIGH && bloomEnabled) {
        for (i in 0 until 4) {
            val cx = w * ((i * 0.31f + 0.12f + sin(animTime * 0.16f + i * 1.9f) * 0.08f))
            val cy = h * ((0.18f + i * 0.22f + (state.scrollOffset * 0.2f)) % 1.0f)
            val r = w * (0.42f + (i % 2) * 0.14f)
            val tint = if (i % 2 == 0) atmo.accent else atmo.fog
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(tint.copy(alpha = if (bossPresent) 0.14f else 0.085f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r
                ),
                radius = r,
                center = Offset(cx, cy),
                blendMode = BlendMode.Plus
            )
        }
    }

    // 3. Sweeping volumetric city searchlights rising from below (HIGH only)
    if (quality == com.example.game.model.GraphicsQuality.HIGH) {
        drawSearchlight(w * 0.18f, h * 1.04f, -0.35f + sin(animTime * 0.65f) * 0.28f, h * 0.92f, atmo.accent)
        drawSearchlight(w * 0.82f, h * 1.04f, 0.35f + cos(animTime * 0.55f + 1f) * 0.28f, h * 0.88f, atmo.fog)
    }

    // 4. Far parallax scrolling skyscraper silhouettes with lit windows
    drawParallaxBuildings(
        scroll = (state.scrollOffset * 0.65f) % 1f,
        w = w,
        h = h,
        seed = 11,
        baseColor = Color(0xFF0A1229).copy(alpha = 0.42f),
        rimColor = atmo.accent.copy(alpha = 0.24f),
        windowColor = atmo.accent.copy(alpha = 0.20f),
        scaleFactor = 0.72f,
        animTime = animTime
    )

    // 5. Near parallax high-detail rooftops (HIGH only)
    if (quality == com.example.game.model.GraphicsQuality.HIGH) {
        drawParallaxBuildings(
            scroll = (state.scrollOffset * 1.45f) % 1f,
            w = w,
            h = h,
            seed = 29,
            baseColor = Color(0xFF070C1C).copy(alpha = 0.58f),
            rimColor = atmo.fog.copy(alpha = 0.36f),
            windowColor = Color(0xFFFFF3C4).copy(alpha = 0.22f),
            scaleFactor = 1.0f,
            animTime = animTime,
            drawSideDetails = true
        )
    }

    // 6. Subtle atmospheric rain / high-altitude energy embers (HIGH only)
    if (quality == com.example.game.model.GraphicsQuality.HIGH) {
        val isStormy = state.mission.district == CityDistrict.TORRE_VOLTIO || state.mission.district == CityDistrict.PUERTO_NEGRO
        for (i in 0 until 24) {
            val fx = ((i * 61 % 100) / 100f) * w
            val speed = 1.8f + (i % 5) * 0.45f
            val fy = ((state.scrollOffset * speed + i * 0.137f) % 1.15f - 0.08f) * h
            if (isStormy) {
                drawLine(
                    color = atmo.accent.copy(alpha = if (i % 4 == 0) 0.26f else 0.12f),
                    start = Offset(fx, fy),
                    end = Offset(fx - 5f, fy + 26f + (i % 3) * 14f),
                    strokeWidth = if (i % 5 == 0) 2.2f else 1.2f,
                    cap = StrokeCap.Round
                )
            } else {
                if (i % 3 == 0) {
                    drawCircle(
                        color = (if (i % 2 == 0) atmo.accent else Color.White).copy(alpha = 0.28f),
                        radius = 2f + (i % 3) * 1.4f,
                        center = Offset(fx + sin(animTime * 2f + i) * 8f, fy),
                        blendMode = if (bloomEnabled) BlendMode.Plus else BlendMode.SrcOver
                    )
                } else {
                    drawLine(
                        color = atmo.accent.copy(alpha = 0.16f),
                        start = Offset(fx, fy),
                        end = Offset(fx, fy + 22f + (i % 4) * 16f),
                        strokeWidth = if (i % 4 == 0) 2.6f else 1.3f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }

    // 7. Distant storm lightning flash for electric/boss tension
    if (bloomEnabled && !reduceMotion && state.mission.district == CityDistrict.TORRE_VOLTIO && sin(animTime * 3.1f) > 0.965f) {
        drawRect(color = VoltCyan.copy(alpha = 0.08f), blendMode = BlendMode.Plus)
    }
}

private fun DrawScope.drawSearchlight(
    originX: Float,
    originY: Float,
    angleRad: Float,
    length: Float,
    color: Color
) {
    val spread = 0.13f
    val endLeft = Offset(
        originX + sin(angleRad - spread) * length,
        originY - cos(angleRad - spread) * length
    )
    val endRight = Offset(
        originX + sin(angleRad + spread) * length,
        originY - cos(angleRad + spread) * length
    )
    val cone = Path().apply {
        moveTo(originX, originY)
        lineTo(endLeft.x, endLeft.y)
        lineTo(endRight.x, endRight.y)
        close()
    }
    drawPath(
        path = cone,
        brush = Brush.verticalGradient(
            listOf(color.copy(alpha = 0.0f), color.copy(alpha = 0.06f), color.copy(alpha = 0.14f)),
            startY = minOf(endLeft.y, endRight.y),
            endY = originY
        ),
        blendMode = BlendMode.Plus
    )
}

private fun DrawScope.drawParallaxBuildings(
    scroll: Float,
    w: Float,
    h: Float,
    seed: Int,
    baseColor: Color,
    rimColor: Color,
    windowColor: Color,
    scaleFactor: Float,
    animTime: Float,
    drawSideDetails: Boolean = false
) {
    // Draw scrolling rooftops on left and right corridors so the middle sky stays crystal clear for combat
    val sides = listOf(0f, 1f)
    for (side in sides) {
        val isLeft = side == 0f
        for (idx in 0 until 5) {
            val slot = (idx * 0.25f + scroll) % 1.25f - 0.15f
            val y = slot * h
            val bh = h * (0.14f + ((idx * seed) % 5) * 0.018f) * scaleFactor
            val bw = w * (0.11f + ((idx * (seed + 7)) % 4) * 0.028f) * scaleFactor
            val x = if (isLeft) -bw * 0.15f else w - bw * 0.85f

            // Main building top-down block with subtle depth edge
            drawRoundRect(
                color = baseColor,
                topLeft = Offset(x, y),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // 3D beveled rooftop rim highlight
            drawRoundRect(
                color = rimColor,
                topLeft = Offset(x, y),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 1.6f)
            )

            // Lit window matrix on inner facade
            val cols = 3
            val rows = 3
            val padX = bw * 0.16f
            val padY = bh * 0.16f
            val cellW = (bw - padX * 2f) / cols
            val cellH = (bh - padY * 2f) / rows
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if ((r * 7 + c * 13 + idx + seed) % 3 != 0) {
                        drawRect(
                            color = windowColor,
                            topLeft = Offset(x + padX + c * cellW + 2f, y + padY + r * cellH + 2f),
                            size = Size((cellW - 4f).coerceAtLeast(3f), (cellH - 5f).coerceAtLeast(3f))
                        )
                    }
                }
            }

            if (drawSideDetails && idx % 2 == 0) {
                // Blinking red rooftop aviation beacon
                val beaconX = if (isLeft) x + bw - 10f else x + 10f
                val beaconY = y + 10f
                val blink = 0.35f + 0.65f * sin(animTime * 4.5f + idx * 1.3f).coerceAtLeast(0f)
                drawCircle(
                    color = SolarCrimson.copy(alpha = blink * 0.45f),
                    radius = 12f,
                    center = Offset(beaconX, beaconY),
                    blendMode = BlendMode.Plus
                )
                drawCircle(
                    color = SolarCrimson.copy(alpha = blink),
                    radius = 3.5f,
                    center = Offset(beaconX, beaconY)
                )

                // Rooftop glowing helipad ring on every 4th building
                if (idx == 0) {
                    val hx = x + bw * 0.5f
                    val hy = y + bh * 0.5f
                    drawCircle(
                        color = rimColor,
                        radius = minOf(bw, bh) * 0.24f,
                        center = Offset(hx, hy),
                        style = Stroke(width = 2f)
                    )
                }
            }
        }
    }
}

/**
 * Draws the subtle edge vignette indicating combat intensity, overdrive, EMP lock, or low HP.
 */
fun DrawScope.renderAtmosphericVignette(state: GameSnapshot, animTime: Float) {
    val w = size.width
    val h = size.height
    val edgeColor = when {
        state.player.hp == 1 -> SolarCrimson.copy(alpha = 0.28f + 0.16f * sin(animTime * 9f).coerceAtLeast(0f))
        state.player.empLockedTimer > 0f -> VoltCyan.copy(alpha = 0.26f)
        state.player.overdriveTimer > 0f -> SolarGold.copy(alpha = 0.18f + 0.08f * sin(animTime * 12f))
        else -> ComicInk.copy(alpha = 0.36f)
    }

    drawRect(
        brush = Brush.radialGradient(
            0.0f to Color.Transparent,
            0.62f to Color.Transparent,
            1.0f to edgeColor,
            center = Offset(w * 0.5f, h * 0.5f),
            radius = maxOf(w, h) * 0.72f
        )
    )
}

@Suppress("unused")
private val unusedPiRef = PI
