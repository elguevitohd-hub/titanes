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
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.model.EnemyEntity
import com.example.game.model.EnemyKind
import com.example.game.model.GameSnapshot
import com.example.game.model.HeroOutfit
import com.example.game.model.HeroType
import com.example.game.model.VillainType
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.ComicInk
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.renderGameWorld(
    state: GameSnapshot,
    animTime: Float,
    quality: com.example.game.model.GraphicsQuality = com.example.game.model.GraphicsQuality.HIGH,
    particlesEnabled: Boolean = true,
    bloomEnabled: Boolean = true,
    reduceMotion: Boolean = false,
    highContrast: Boolean = false,
    equippedOutfit: HeroOutfit? = null
) {
    val w = size.width
    val h = size.height
    val minDim = size.minDimension
    val useBloom = bloomEnabled && quality != com.example.game.model.GraphicsQuality.LOW
    val addBlend = if (useBloom) BlendMode.Plus else BlendMode.SrcOver

    // 1. Multi-layer volumetric skyline, searchlights, rain/embers, nebula glow
    renderNextGenEnvironment(state, animTime, quality, useBloom, highContrast, reduceMotion)

    // 2. Swirling cosmic Black Hole ultimate vortex (layered accretion disk + event horizon)
    state.blackHole?.let { bh ->
        val cx = bh.x * w
        val cy = bh.y * h
        val baseR = minDim * 0.23f * (0.86f + 0.14f * sin(animTime * 9f))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(NovaMagenta.copy(alpha = 0.55f), NovaViolet.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(cx, cy),
                radius = baseR * 1.9f
            ),
            radius = baseR * 1.9f,
            center = Offset(cx, cy),
            blendMode = addBlend
        )
        rotate(degrees = animTime * 250f, pivot = Offset(cx, cy)) {
            drawArc(
                brush = Brush.sweepGradient(listOf(NovaViolet, NovaMagenta, Color.White, NovaViolet), Offset(cx, cy)),
                startAngle = 0f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(cx - baseR * 0.85f, cy - baseR * 0.85f),
                size = Size(baseR * 1.7f, baseR * 1.7f),
                style = Stroke(width = 11f, cap = StrokeCap.Round),
                blendMode = addBlend
            )
            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = 140f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(cx - baseR * 0.54f, cy - baseR * 0.54f),
                size = Size(baseR * 1.08f, baseR * 1.08f),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round),
                blendMode = addBlend
            )
        }
        drawCircle(color = ComicInk, radius = baseR * 0.34f, center = Offset(cx, cy))
        drawCircle(
            color = NovaMagenta.copy(alpha = 0.9f),
            radius = baseR * 0.35f,
            center = Offset(cx, cy),
            style = Stroke(width = 3f),
            blendMode = addBlend
        )
    }

    // 3. Double-ring chromatic shockwaves with additive bloom
    state.shockwaves.forEach { sw ->
        val alpha = (sw.life / sw.maxLife).coerceIn(0f, 1f)
        val r = sw.radius * minDim
        val c = Offset(sw.x * w, sw.y * h)
        drawCircle(
            color = sw.color.copy(alpha = alpha * 0.45f),
            radius = r * 1.04f,
            center = c,
            style = Stroke(width = (16f * alpha).coerceAtLeast(3f)),
            blendMode = addBlend
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha * 0.85f),
            radius = r,
            center = c,
            style = Stroke(width = (5f * alpha).coerceAtLeast(1.5f)),
            blendMode = addBlend
        )
    }

    // 4. Boss volumetric Eclipse Laser (telegraph + blinding multi-layer beam)
    state.enemies.filter { it.kind == EnemyKind.BOSS }.forEach { boss ->
        if (boss.telegraphTimer > 0f) {
            val bx = boss.telegraphX * w
            val pulse = 0.38f + 0.52f * sin(animTime * 30f).coerceAtLeast(0f)
            val widthGlow = minDim * 0.045f * (1f + pulse * 0.3f)
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, NovaMagenta.copy(alpha = pulse * 0.4f), Color.Transparent),
                    startX = bx - widthGlow,
                    endX = bx + widthGlow
                ),
                topLeft = Offset(bx - widthGlow, boss.y * h),
                size = Size(widthGlow * 2f, h - boss.y * h),
                blendMode = addBlend
            )
            drawLine(
                color = Color.White.copy(alpha = pulse),
                start = Offset(bx, boss.y * h),
                end = Offset(bx, h),
                strokeWidth = 3f
            )
        }
        if (boss.beamActiveTimer > 0f) {
            val bx = boss.telegraphX * w
            val beamW = minDim * 0.13f * (0.92f + 0.12f * sin(animTime * 48f))
            // Outer plasma aura
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, NovaViolet.copy(alpha = 0.55f), NovaMagenta.copy(alpha = 0.9f), Color.White, NovaMagenta.copy(alpha = 0.9f), NovaViolet.copy(alpha = 0.55f), Color.Transparent),
                    startX = bx - beamW,
                    endX = bx + beamW
                ),
                topLeft = Offset(bx - beamW, boss.y * h),
                size = Size(beamW * 2f, h - boss.y * h),
                blendMode = addBlend
            )
            // White-hot core beam
            drawRect(
                color = Color.White.copy(alpha = 0.92f),
                topLeft = Offset(bx - beamW * 0.16f, boss.y * h),
                size = Size(beamW * 0.32f, h - boss.y * h),
                blendMode = addBlend
            )
        }
    }

    // 5. Luminous crystalline Power-ups with rotating halo
    state.powerUps.forEach { pu ->
        val px = pu.x * w
        val py = pu.y * h
        val r = minDim * 0.032f * (1f + 0.1f * sin(pu.age * 8f))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(pu.kind.color.copy(alpha = 0.6f), Color.Transparent),
                center = Offset(px, py),
                radius = r * 2.4f
            ),
            radius = r * 2.4f,
            center = Offset(px, py),
            blendMode = addBlend
        )
        rotate(pu.age * 95f, Offset(px, py)) {
            val diamond = Path().apply {
                moveTo(px, py - r * 1.15f)
                lineTo(px + r * 0.95f, py)
                lineTo(px, py + r * 1.15f)
                lineTo(px - r * 0.95f, py)
                close()
            }
            drawPath(diamond, color = ComicInk)
            drawPath(diamond, color = pu.kind.color, style = Stroke(width = 4.5f))
            drawCircle(color = Color.White, radius = r * 0.42f, center = Offset(px, py))
        }
    }

    // 6. Enemies & Supervillains
    state.enemies.forEach { enemy -> drawNextGenEnemy(enemy, w, h, minDim, animTime, addBlend) }

    // 7. Additive glowing projectiles with luminous cores & trails
    state.bullets.forEach { b ->
        val bx = b.x * w
        val by = b.y * h
        val br = b.radius * minDim
        if (b.isPlayer) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(b.color.copy(alpha = 0.62f), Color.Transparent),
                    center = Offset(bx, by),
                    radius = br * 3.1f
                ),
                radius = br * 3.1f,
                center = Offset(bx, by),
                blendMode = addBlend
            )
            if (b.splashRadius > 0f) {
                drawCircle(color = b.color, radius = br * 1.18f, center = Offset(bx, by), blendMode = addBlend)
                rotate(animTime * 220f, Offset(bx, by)) {
                    drawArc(
                        color = Color.White,
                        startAngle = 0f,
                        sweepAngle = 210f,
                        useCenter = false,
                        topLeft = Offset(bx - br * 1.35f, by - br * 1.35f),
                        size = Size(br * 2.7f, br * 2.7f),
                        style = Stroke(width = 2.6f, cap = StrokeCap.Round),
                        blendMode = addBlend
                    )
                }
                drawCircle(color = Color.White, radius = br * 0.56f, center = Offset(bx, by))
            } else {
                // Sleek plasma lance with glowing tail
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White, b.color, Color.Transparent),
                        startY = by - br * 2.2f,
                        endY = by + br * 3.2f
                    ),
                    topLeft = Offset(bx - br * 0.58f, by - br * 2.2f),
                    size = Size(br * 1.16f, br * 5.4f),
                    cornerRadius = CornerRadius(br, br),
                    blendMode = addBlend
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(bx - br * 0.25f, by - br * 1.5f),
                    size = Size(br * 0.5f, br * 2.5f),
                    cornerRadius = CornerRadius(br, br)
                )
            }
        } else if (b.isMissile) {
            // Smoke & bright flare trail behind missile
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, AmberAlert.copy(alpha = 0.65f), Color.White)),
                topLeft = Offset(bx - br * 0.4f, by - br * 3.2f),
                size = Size(br * 0.8f, br * 2.8f),
                cornerRadius = CornerRadius(br, br),
                blendMode = addBlend
            )
            val path = Path().apply {
                moveTo(bx, by + br * 1.5f)
                lineTo(bx - br * 0.85f, by - br)
                lineTo(bx + br * 0.85f, by - br)
                close()
            }
            drawPath(path, brush = Brush.linearGradient(listOf(SolarCrimson, AmberAlert), Offset(bx - br, by - br), Offset(bx + br, by + br)))
            drawPath(path, color = ComicInk, style = Stroke(width = 3f))
        } else if (b.isEmp) {
            drawCircle(
                brush = Brush.radialGradient(listOf(VoltCyan.copy(alpha = 0.72f), Color.Transparent), Offset(bx, by), br * 2.2f),
                radius = br * 2.2f,
                center = Offset(bx, by),
                blendMode = addBlend
            )
            rotate(animTime * 280f, Offset(bx, by)) {
                drawCircle(color = VoltCyan, radius = br * 0.96f, center = Offset(bx, by), style = Stroke(width = 4.5f), blendMode = addBlend)
            }
            drawCircle(color = Color.White, radius = br * 0.4f, center = Offset(bx, by))
        } else {
            drawCircle(
                brush = Brush.radialGradient(listOf(b.color.copy(alpha = 0.6f), Color.Transparent), Offset(bx, by), br * 2.4f),
                radius = br * 2.4f,
                center = Offset(bx, by),
                blendMode = addBlend
            )
            drawCircle(color = ComicInk, radius = br * 1.15f, center = Offset(bx, by))
            drawCircle(color = b.color, radius = br * 0.9f, center = Offset(bx, by))
            drawCircle(color = Color.White, radius = br * 0.4f, center = Offset(bx, by))
        }
    }

    // 8. Multi-layer additive lightning arcs
    state.lightningBolts.forEach { bolt ->
        val alpha = (bolt.life / bolt.maxLife).coerceIn(0f, 1f)
        val path = Path()
        bolt.points.forEachIndexed { idx, (px, py) ->
            if (idx == 0) path.moveTo(px * w, py * h) else path.lineTo(px * w, py * h)
        }
        drawPath(path, color = bolt.color.copy(alpha = alpha * 0.36f), style = Stroke(width = 28f * alpha, cap = StrokeCap.Round), blendMode = addBlend)
        drawPath(path, color = bolt.color.copy(alpha = alpha * 0.85f), style = Stroke(width = 11f * alpha, cap = StrokeCap.Round), blendMode = addBlend)
        drawPath(path, color = Color.White.copy(alpha = alpha), style = Stroke(width = 4f * alpha, cap = StrokeCap.Round), blendMode = addBlend)
    }

    // 9. Next-gen metallic superhero sprite with articulated cape & thrusters
    drawNextGenHero(state, w, h, minDim, animTime, addBlend, equippedOutfit)

    // 10. Volumetric additive sparks & debris particles
    if (particlesEnabled && quality != com.example.game.model.GraphicsQuality.LOW) {
        val blend = addBlend
        state.particles.forEach { p ->
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            val pr = p.radius * minDim * (0.45f + 0.75f * alpha)
            val pos = Offset(p.x * w, p.y * h)
            drawCircle(
                color = p.color.copy(alpha = alpha * 0.55f),
                radius = pr * 1.85f,
                center = pos,
                blendMode = blend
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.9f),
                radius = pr * 0.55f,
                center = pos,
                blendMode = blend
            )
        }
    }

    // 11. Screen flash bloom on super / damage / victory (skipped when reduceMotion is active)
    if (!reduceMotion && bloomEnabled && state.screenFlash > 0f) {
        drawRect(
            color = state.flashColor.copy(alpha = (state.screenFlash * 0.32f).coerceIn(0f, 0.36f)),
            blendMode = addBlend
        )
    }

    // 12. Atmospheric reactive vignette
    if (!highContrast) {
        renderAtmosphericVignette(state, animTime)
    }
}

private fun DrawScope.drawNextGenHero(
    state: GameSnapshot,
    w: Float,
    h: Float,
    minDim: Float,
    animTime: Float,
    addBlend: BlendMode = BlendMode.Plus,
    equippedOutfit: HeroOutfit? = null
) {
    val p = state.player
    val blink = p.invulnTimer > 0f && ((animTime * 18f).toInt() % 2 == 0)
    if (blink) return

    val px = p.x * w
    val py = p.y * h
    val r = minDim * 0.060f
    val bank = (p.vx * 20f).coerceIn(-22f, 22f)
    val hero = state.hero
    val suitPrimary = equippedOutfit?.primaryColor ?: hero.primaryColor
    val suitAccent = equippedOutfit?.accentColor ?: hero.accentColor
    val suitCore = equippedOutfit?.coreColor ?: when (hero) {
        HeroType.SOLARIUS -> SolarGold
        HeroType.CENTELLA -> VoltCyan
        HeroType.VORTICE -> NovaMagenta
    }
    val suitHelmet = equippedOutfit?.helmetColor ?: Color(0xFFDCE6FF)
    val suitVisor = equippedOutfit?.visorColor ?: suitAccent

    // Motion-blurred afterimages during dash impulse
    if (p.dashTimer > 0f) {
        for (g in 1..3) {
            drawCircle(
                color = suitPrimary.copy(alpha = 0.24f / g),
                radius = r * (1.05f - g * 0.14f),
                center = Offset(px - p.vx * g * 18f, py + g * r * 0.7f),
                blendMode = addBlend
            )
        }
    }

    // Volumetric engine ambient bloom under hero
    drawCircle(
        brush = Brush.radialGradient(
            listOf(suitPrimary.copy(alpha = if (p.overdriveTimer > 0f) 0.55f else 0.28f), Color.Transparent),
            center = Offset(px, py + r * 0.35f),
            radius = r * (if (p.overdriveTimer > 0f) 2.6f else 1.85f)
        ),
        radius = r * (if (p.overdriveTimer > 0f) 2.6f else 1.85f),
        center = Offset(px, py + r * 0.35f),
        blendMode = addBlend
    )

    rotate(degrees = bank, pivot = Offset(px, py)) {
        // Dual supersonic plasma thrusters with incandescent inner cones
        val flameLen = r * (1.15f + 0.35f * sin(animTime * 38f))
        listOf(-r * 0.28f, r * 0.28f).forEach { ox ->
            val outer = Path().apply {
                moveTo(px + ox - r * 0.18f, py + r * 0.55f)
                lineTo(px + ox, py + r * 0.55f + flameLen)
                lineTo(px + ox + r * 0.18f, py + r * 0.55f)
                close()
            }
            drawPath(outer, color = suitPrimary.copy(alpha = 0.85f), blendMode = addBlend)
            val inner = Path().apply {
                moveTo(px + ox - r * 0.08f, py + r * 0.55f)
                lineTo(px + ox, py + r * 0.55f + flameLen * 0.62f)
                lineTo(px + ox + r * 0.08f, py + r * 0.55f)
                close()
            }
            drawPath(inner, color = Color.White, blendMode = addBlend)
        }

        // Articulated multi-fold flowing cape with rim highlight
        val sway1 = sin(animTime * 12f) * r * 0.22f - bank * 0.8f
        val sway2 = cos(animTime * 15f) * r * 0.14f - bank * 1.2f
        val cape = Path().apply {
            moveTo(px - r * 0.58f, py - r * 0.24f)
            lineTo(px + r * 0.58f, py - r * 0.24f)
            quadraticTo(px + r * 0.78f + sway1 * 0.5f, py + r * 0.45f, px + r * 0.82f + sway2, py + r * 1.05f)
            lineTo(px + sway1 * 0.4f, py + r * 0.84f)
            lineTo(px - r * 0.82f + sway2, py + r * 1.05f)
            quadraticTo(px - r * 0.78f + sway1 * 0.5f, py + r * 0.45f, px - r * 0.58f, py - r * 0.24f)
            close()
        }
        drawPath(
            cape,
            brush = Brush.verticalGradient(listOf(suitAccent, suitAccent.copy(alpha = 0.55f), ComicInk))
        )
        drawPath(cape, color = suitPrimary.copy(alpha = 0.45f), style = Stroke(width = 2.2f))

        // Metallic beveled shoulder pauldrons & armored torso
        val armor = Path().apply {
            moveTo(px, py - r * 1.02f)
            lineTo(px + r * 0.88f, py - r * 0.15f)
            lineTo(px + r * 0.70f, py + r * 0.30f)
            lineTo(px + r * 0.42f, py + r * 0.66f)
            lineTo(px - r * 0.42f, py + r * 0.66f)
            lineTo(px - r * 0.70f, py + r * 0.30f)
            lineTo(px - r * 0.88f, py - r * 0.15f)
            close()
        }
        drawPath(
            armor,
            brush = Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.92f), suitPrimary, suitAccent),
                start = Offset(px - r * 0.7f, py - r * 0.8f),
                end = Offset(px + r * 0.7f, py + r * 0.7f)
            )
        )
        drawPath(armor, color = ComicInk, style = Stroke(width = 4f))

        // Specular chest highlight & reactor core lens flare
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, suitCore, Color.Transparent), Offset(px, py - r * 0.08f), r * 0.55f),
            radius = r * 0.55f,
            center = Offset(px, py - r * 0.08f),
            blendMode = addBlend
        )
        drawCircle(color = Color.White, radius = r * 0.18f, center = Offset(px, py - r * 0.08f))

        // Sculpted helmet & glowing visor lens flare
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, suitHelmet, suitAccent), Offset(px - r * 0.1f, py - r * 0.72f), r * 0.42f),
            radius = r * 0.35f,
            center = Offset(px, py - r * 0.62f)
        )
        drawCircle(color = ComicInk, radius = r * 0.35f, center = Offset(px, py - r * 0.62f), style = Stroke(width = 3.2f))
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(suitVisor, Color.White, suitVisor)),
            topLeft = Offset(px - r * 0.28f, py - r * 0.72f),
            size = Size(r * 0.56f, r * 0.15f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        if (equippedOutfit?.requiresFullCompletion == true) {
            val crown = Path().apply {
                moveTo(px - r * 0.30f, py - r * 0.94f)
                lineTo(px - r * 0.20f, py - r * 1.24f)
                lineTo(px - r * 0.08f, py - r * 1.06f)
                lineTo(px, py - r * 1.32f)
                lineTo(px + r * 0.08f, py - r * 1.06f)
                lineTo(px + r * 0.20f, py - r * 1.24f)
                lineTo(px + r * 0.30f, py - r * 0.94f)
                close()
            }
            drawPath(
                crown,
                brush = Brush.verticalGradient(listOf(Color.White, SolarGold, Color(0xFFFF8F00)))
            )
            drawPath(crown, color = ComicInk, style = Stroke(width = 2.2f))
        }
    }

    // Rotating Hexagonal Energy Shield Dome
    if (p.shieldActive) {
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.Transparent, VoltCyan.copy(alpha = 0.28f)), Offset(px, py), r * 1.56f),
            radius = r * 1.56f,
            center = Offset(px, py),
            blendMode = addBlend
        )
        rotate(animTime * 48f, Offset(px, py)) {
            drawHexagon(Offset(px, py), r * 1.52f, VoltCyan, 4f)
            drawHexagon(Offset(px, py), r * 1.38f, Color.White.copy(alpha = 0.45f), 1.8f)
        }
    }

    // Orbiting Plasma Satellite Drone (unlocked at Level 9)
    if (p.hasOrbitalDrone) {
        val ox = (p.x + cos(p.orbitalAngle) * 0.115f) * w
        val oy = (p.y + sin(p.orbitalAngle) * 0.085f) * h
        val dr = minDim * 0.024f
        drawCircle(
            brush = Brush.radialGradient(listOf(NovaViolet.copy(alpha = 0.65f), Color.Transparent), Offset(ox, oy), dr * 2.5f),
            radius = dr * 2.5f,
            center = Offset(ox, oy),
            blendMode = addBlend
        )
        rotate(animTime * 220f, Offset(ox, oy)) {
            val dronePath = Path().apply {
                moveTo(ox, oy - dr)
                lineTo(ox + dr, oy)
                lineTo(ox, oy + dr)
                lineTo(ox - dr, oy)
                close()
            }
            drawPath(dronePath, NovaViolet)
            drawPath(dronePath, Color.White, style = Stroke(width = 2.4f))
        }
        drawCircle(Color.White, dr * 0.34f, Offset(ox, oy))
    }

    // Overdrive orbital golden energy rings
    if (p.overdriveTimer > 0f) {
        rotate(-animTime * 190f, Offset(px, py)) {
            drawArc(
                color = SolarGold,
                startAngle = 0f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(px - r * 1.4f, py - r * 1.4f),
                size = Size(r * 2.8f, r * 2.8f),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round),
                blendMode = addBlend
            )
            drawArc(
                color = SolarGold,
                startAngle = 180f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(px - r * 1.4f, py - r * 1.4f),
                size = Size(r * 2.8f, r * 2.8f),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round),
                blendMode = addBlend
            )
        }
    }
}

private fun DrawScope.drawNextGenEnemy(
    e: EnemyEntity,
    w: Float,
    h: Float,
    minDim: Float,
    animTime: Float,
    addBlend: BlendMode = BlendMode.Plus
) {
    val ex = e.x * w
    val ey = e.y * h
    val r = e.radius * minDim
    val flash = e.hitFlash > 0.25f

    when (e.kind) {
        EnemyKind.SCOUT_DRONE -> {
            drawCircle(DangerRed.copy(alpha = 0.22f), r * 1.45f, Offset(ex, ey), blendMode = addBlend)
            val path = Path().apply {
                moveTo(ex, ey + r * 1.05f)
                lineTo(ex - r * 0.98f, ey - r * 0.65f)
                lineTo(ex, ey - r * 0.30f)
                lineTo(ex + r * 0.98f, ey - r * 0.65f)
                close()
            }
            drawPath(
                path,
                if (flash) Brush.linearGradient(listOf(Color.White, Color.White))
                else Brush.linearGradient(listOf(Color(0xFFFF7A8A), DangerRed, Color(0xFF5D0A1B)), Offset(ex - r, ey - r), Offset(ex + r, ey + r))
            )
            drawPath(path, ComicInk, style = Stroke(width = 3.2f))
            drawCircle(Color.White, r * 0.19f, Offset(ex, ey + r * 0.05f), blendMode = addBlend)
        }
        EnemyKind.HEAVY_GUNNER -> {
            drawCircle(Color(0xFFFF6D00).copy(alpha = 0.22f), r * 1.4f, Offset(ex, ey), blendMode = addBlend)
            val body = Path().apply {
                moveTo(ex - r * 0.6f, ey - r * 0.8f)
                lineTo(ex + r * 0.6f, ey - r * 0.8f)
                lineTo(ex + r * 1.05f, ey)
                lineTo(ex + r * 0.6f, ey + r * 0.8f)
                lineTo(ex - r * 0.6f, ey + r * 0.8f)
                lineTo(ex - r * 1.05f, ey)
                close()
            }
            drawPath(
                body,
                if (flash) Brush.linearGradient(listOf(Color.White, Color.White))
                else Brush.linearGradient(listOf(Color(0xFFFFB74D), Color(0xFFE65100), Color(0xFF4A1800)), Offset(ex - r, ey - r), Offset(ex + r, ey + r))
            )
            drawPath(body, ComicInk, style = Stroke(width = 4f))
            drawCircle(SolarCrimson, r * 0.32f, Offset(ex, ey))
            drawCircle(Color.White, r * 0.12f, Offset(ex - r * 0.08f, ey - r * 0.08f))
            drawEnemyHpBar(ex, ey - r * 1.08f, r * 1.6f, e.hp.toFloat() / e.maxHp, SolarGold)
        }
        EnemyKind.SHADOW_DIVER -> {
            drawCircle(NovaViolet.copy(alpha = 0.28f), r * 1.5f, Offset(ex, ey), blendMode = addBlend)
            val path = Path().apply {
                moveTo(ex, ey + r * 1.25f)
                lineTo(ex - r * 0.9f, ey - r * 0.85f)
                lineTo(ex, ey - r * 0.45f)
                lineTo(ex + r * 0.9f, ey - r * 0.85f)
                close()
            }
            drawPath(
                path,
                if (flash) Brush.linearGradient(listOf(Color.White, Color.White))
                else Brush.linearGradient(listOf(NovaMagenta, NovaViolet, Color(0xFF1A0730)), Offset(ex, ey - r), Offset(ex, ey + r))
            )
            drawPath(path, ComicInk, style = Stroke(width = 3.2f))
        }
        EnemyKind.THIEF_DRONE -> {
            val siren = if ((animTime * 10f).toInt() % 2 == 0) SolarGold else DangerRed
            drawCircle(
                brush = Brush.radialGradient(listOf(siren.copy(alpha = 0.5f), Color.Transparent), Offset(ex, ey), r * 2.0f),
                radius = r * 2.0f,
                center = Offset(ex, ey),
                blendMode = addBlend
            )
            drawRoundRect(
                brush = if (flash) Brush.linearGradient(listOf(Color.White, Color.White))
                else Brush.linearGradient(listOf(Color(0xFFFFF59D), SolarGold, Color(0xFF9C6D00))),
                topLeft = Offset(ex - r, ey - r * 0.72f),
                size = Size(r * 2f, r * 1.44f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
            )
            drawRoundRect(
                color = ComicInk,
                topLeft = Offset(ex - r, ey - r * 0.72f),
                size = Size(r * 2f, r * 1.44f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
                style = Stroke(width = 4f)
            )
            drawCircle(siren, r * 0.26f, Offset(ex, ey))
            drawEnemyHpBar(ex, ey - r * 1.06f, r * 1.45f, e.hp.toFloat() / e.maxHp, SolarGold)
        }
        EnemyKind.PLASMA_CORE -> {
            val pulse = 1f + 0.12f * sin(animTime * 7f + e.phaseOffset)
            drawCircle(
                brush = Brush.radialGradient(listOf(NovaMagenta.copy(alpha = 0.65f), NovaViolet.copy(alpha = 0.2f), Color.Transparent), Offset(ex, ey), r * 2.2f),
                radius = r * 2.2f,
                center = Offset(ex, ey),
                blendMode = addBlend
            )
            drawCircle(
                brush = if (flash) Brush.radialGradient(listOf(Color.White, Color.White))
                else Brush.radialGradient(listOf(Color.White, SolarGold, NovaMagenta, ComicInk)),
                radius = r * pulse,
                center = Offset(ex, ey)
            )
            rotate(animTime * 135f, Offset(ex, ey)) {
                drawHexagon(Offset(ex, ey), r * 1.24f, VoltCyan.copy(alpha = 0.85f), 2.5f)
                for (k in 0 until 3) {
                    val a = k * (PI * 2 / 3).toFloat()
                    drawCircle(Color.White, r * 0.16f, Offset(ex + cos(a) * r * 1.24f, ey + sin(a) * r * 1.24f), blendMode = addBlend)
                }
            }
            drawEnemyHpBar(ex, ey - r * 1.44f, r * 1.85f, e.hp.toFloat() / e.maxHp, NovaMagenta)
        }
        EnemyKind.CIVILIAN_DRONE -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(EmeraldHero.copy(alpha = 0.45f), Color.Transparent), Offset(ex, ey), r * 1.9f),
                radius = r * 1.9f,
                center = Offset(ex, ey),
                blendMode = addBlend
            )
            drawCircle(
                brush = if (flash) Brush.radialGradient(listOf(Color.White, Color.White))
                else Brush.radialGradient(listOf(Color.White, EmeraldHero, Color(0xFF005C36))),
                radius = r,
                center = Offset(ex, ey)
            )
            drawCircle(ComicInk, r, Offset(ex, ey), style = Stroke(width = 3.2f))
            drawRect(Color.White, Offset(ex - r * 0.16f, ey - r * 0.5f), Size(r * 0.32f, r))
            drawRect(Color.White, Offset(ex - r * 0.5f, ey - r * 0.16f), Size(r, r * 0.32f))
        }
        EnemyKind.VILLAIN_CLONE -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(NovaMagenta.copy(alpha = 0.5f), Color.Transparent), Offset(ex, ey), r * 1.8f),
                radius = r * 1.8f,
                center = Offset(ex, ey),
                blendMode = addBlend
            )
            drawCircle(if (flash) Color.White else NovaViolet.copy(alpha = 0.72f), r, Offset(ex, ey))
            drawCircle(NovaMagenta, r * 0.85f, Offset(ex, ey), style = Stroke(width = 3f), blendMode = addBlend)
            drawCircle(Color.White, r * 0.24f, Offset(ex, ey))
        }
        EnemyKind.BOSS -> drawNextGenBoss(e, ex, ey, r, animTime, flash, addBlend)
    }
}

private fun DrawScope.drawNextGenBoss(
    e: EnemyEntity,
    ex: Float,
    ey: Float,
    r: Float,
    animTime: Float,
    flash: Boolean,
    addBlend: BlendMode = BlendMode.Plus
) {
    val vt = e.villainType ?: VillainType.DRONE_COMMANDER

    // Volumetric boss halo
    drawCircle(
        brush = Brush.radialGradient(
            listOf(vt.primaryColor.copy(alpha = 0.52f), vt.accentColor.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(ex, ey),
            radius = r * 2.3f
        ),
        radius = r * 2.3f,
        center = Offset(ex, ey),
        blendMode = addBlend
    )

    // Reactive hexagonal armor dome for Titán de Hierro
    if (e.armored) {
        rotate(animTime * 40f, Offset(ex, ey)) {
            drawHexagon(Offset(ex, ey), r * 1.56f, SolarGold, 6f)
            drawHexagon(Offset(ex, ey), r * 1.44f, Color.White.copy(alpha = 0.65f), 2f)
        }
    }

    // Unique orbiting energy plates / crown per supervillain
    when (vt) {
        VillainType.DRONE_COMMANDER -> {
            rotate(animTime * 105f, Offset(ex, ey)) {
                for (k in 0 until 4) {
                    val a = k * (PI / 2).toFloat()
                    val sx = ex + cos(a) * r * 1.35f
                    val sy = ey + sin(a) * r * 1.35f
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color.White, SolarGold, Color(0xFF9C5700))),
                        topLeft = Offset(sx - r * 0.28f, sy - r * 0.14f),
                        size = Size(r * 0.56f, r * 0.28f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
        VillainType.ELECTRO_MIND -> {
            rotate(-animTime * 145f, Offset(ex, ey)) {
                for (k in 0 until 6) {
                    val a = k * (PI / 3).toFloat()
                    drawCircle(VoltCyan, r * 0.14f, Offset(ex + cos(a) * r * 1.32f, ey + sin(a) * r * 1.32f), blendMode = addBlend)
                }
            }
        }
        VillainType.IRON_TITAN -> {
            // Twin heavy shoulder missile pods
            listOf(-r * 1.08f, r * 1.08f).forEach { ox ->
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF9E9E9E), Color(0xFF37474F), ComicInk)),
                    topLeft = Offset(ex + ox - r * 0.26f, ey - r * 0.45f),
                    size = Size(r * 0.52f, r * 0.9f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawCircle(SolarCrimson, r * 0.12f, Offset(ex + ox, ey + r * 0.18f), blendMode = addBlend)
            }
        }
        VillainType.EMPRESS_UMBRA -> {
            // Sweeping dark-matter eclipse halo behind queen
            rotate(animTime * 55f, Offset(ex, ey)) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(NovaMagenta, Color.White, NovaViolet, NovaMagenta), Offset(ex, ey)),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(ex - r * 1.4f, ey - r * 1.4f),
                    size = Size(r * 2.8f, r * 2.8f),
                    style = Stroke(width = 7f),
                    blendMode = addBlend
                )
            }
        }
        VillainType.SOLAR_SENTINEL -> {
            rotate(animTime * 88f, Offset(ex, ey)) {
                for (k in 0 until 6) {
                    val a = k * (PI / 3).toFloat()
                    drawCircle(SolarGold, r * 0.16f, Offset(ex + cos(a) * r * 1.38f, ey + sin(a) * r * 1.38f), blendMode = addBlend)
                }
            }
        }
        VillainType.CHRONO_VORTEX -> {
            rotate(-animTime * 120f, Offset(ex, ey)) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(VoltCyan, NovaViolet, Color.White, VoltCyan), Offset(ex, ey)),
                    startAngle = 0f,
                    sweepAngle = 300f,
                    useCenter = false,
                    topLeft = Offset(ex - r * 1.45f, ey - r * 1.45f),
                    size = Size(r * 2.9f, r * 2.9f),
                    style = Stroke(width = 6.5f),
                    blendMode = addBlend
                )
            }
        }
        VillainType.CRIMSON_OVERLORD -> {
            listOf(-r * 1.12f, r * 1.12f).forEach { ox ->
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(SolarCrimson, Color(0xFF4A000A), ComicInk)),
                    topLeft = Offset(ex + ox - r * 0.28f, ey - r * 0.50f),
                    size = Size(r * 0.56f, r * 0.98f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawCircle(SolarGold, r * 0.14f, Offset(ex + ox, ey), blendMode = addBlend)
            }
        }
        VillainType.OMEGA_NEXUS -> {
            rotate(animTime * 95f, Offset(ex, ey)) {
                drawHexagon(Offset(ex, ey), r * 1.62f, SolarGold, 5.5f)
            }
            rotate(-animTime * 75f, Offset(ex, ey)) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(NovaMagenta, SolarGold, VoltCyan, NovaMagenta), Offset(ex, ey)),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(ex - r * 1.4f, ey - r * 1.4f),
                    size = Size(r * 2.8f, r * 2.8f),
                    style = Stroke(width = 6.5f),
                    blendMode = addBlend
                )
            }
        }
        VillainType.FROST_SPECTER -> {
            rotate(animTime * 72f, Offset(ex, ey)) {
                for (k in 0 until 6) {
                    val a = k * (PI / 3).toFloat()
                    val px = ex + cos(a) * r * 1.42f
                    val py = ey + sin(a) * r * 1.42f
                    val shard = Path().apply {
                        moveTo(px, py - r * 0.28f)
                        lineTo(px + r * 0.14f, py)
                        lineTo(px, py + r * 0.28f)
                        lineTo(px - r * 0.14f, py)
                        close()
                    }
                    drawPath(shard, Color(0xFFE1F5FE))
                }
            }
        }
        VillainType.VENOM_VIPER -> {
            rotate(-animTime * 110f, Offset(ex, ey)) {
                for (k in 0 until 5) {
                    val a = k * (PI * 2 / 5).toFloat()
                    drawCircle(
                        color = Color(0xFF76FF03),
                        radius = r * 0.18f,
                        center = Offset(ex + cos(a) * r * 1.38f, ey + sin(a) * r * 1.38f),
                        blendMode = addBlend
                    )
                }
            }
            drawArc(
                color = Color(0xFF00E676).copy(alpha = 0.72f),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(ex - r * 1.45f, ey - r * 1.45f),
                size = Size(r * 2.9f, r * 2.9f),
                style = Stroke(width = 7f, cap = StrokeCap.Round),
                blendMode = addBlend
            )
        }
        VillainType.VOID_ARCHITECT -> {
            rotate(animTime * 68f, Offset(ex, ey)) {
                drawHexagon(Offset(ex, ey), r * 1.66f, Color(0xFF651FFF), 5f)
            }
            rotate(-animTime * 90f, Offset(ex, ey)) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(Color(0xFF651FFF), SolarCrimson, Color.White, Color(0xFF651FFF)), Offset(ex, ey)),
                    startAngle = 0f,
                    sweepAngle = 320f,
                    useCenter = false,
                    topLeft = Offset(ex - r * 1.44f, ey - r * 1.44f),
                    size = Size(r * 2.88f, r * 2.88f),
                    style = Stroke(width = 7.5f),
                    blendMode = addBlend
                )
            }
        }
    }

    // Metallic beveled boss hull
    val chassis = Path().apply {
        moveTo(ex, ey - r * 0.98f)
        lineTo(ex + r * 1.22f, ey - r * 0.22f)
        lineTo(ex + r * 0.85f, ey + r * 0.92f)
        lineTo(ex, ey + r * 0.58f)
        lineTo(ex - r * 0.85f, ey + r * 0.92f)
        lineTo(ex - r * 1.22f, ey - r * 0.22f)
        close()
    }
    drawPath(
        chassis,
        if (flash) Brush.linearGradient(listOf(Color.White, Color.White))
        else Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.85f), vt.primaryColor, vt.accentColor.copy(alpha = 0.85f), Color(0xFF120B20)),
            start = Offset(ex - r, ey - r),
            end = Offset(ex + r, ey + r)
        )
    )
    drawPath(chassis, ComicInk, style = Stroke(width = 5.5f))

    // Glowing menacing visor & reactor core lens flare
    drawRoundRect(
        color = ComicInk,
        topLeft = Offset(ex - r * 0.64f, ey - r * 0.24f),
        size = Size(r * 1.28f, r * 0.34f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawCircle(vt.accentColor, r * 0.17f, Offset(ex - r * 0.28f, ey - r * 0.07f), blendMode = addBlend)
    drawCircle(vt.accentColor, r * 0.17f, Offset(ex + r * 0.28f, ey - r * 0.07f), blendMode = addBlend)
    drawCircle(Color.White, r * 0.08f, Offset(ex - r * 0.28f, ey - r * 0.07f))
    drawCircle(Color.White, r * 0.08f, Offset(ex + r * 0.28f, ey - r * 0.07f))

    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, vt.accentColor, Color.Transparent), Offset(ex, ey + r * 0.32f), r * 0.58f),
        radius = r * 0.58f,
        center = Offset(ex, ey + r * 0.32f),
        blendMode = addBlend
    )
}

private fun DrawScope.drawHexagon(center: Offset, radius: Float, color: Color, strokeWidth: Float, addBlend: BlendMode = BlendMode.Plus) {
    val path = Path()
    for (i in 0 until 6) {
        val angle = (i * 60f - 30f) * (PI / 180f).toFloat()
        val px = center.x + cos(angle) * radius
        val py = center.y + sin(angle) * radius
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = color, style = Stroke(width = strokeWidth), blendMode = addBlend)
}

private fun DrawScope.drawEnemyHpBar(cx: Float, y: Float, width: Float, frac: Float, color: Color) {
    val h = 7f
    drawRoundRect(
        color = ComicInk,
        topLeft = Offset(cx - width / 2f, y),
        size = Size(width, h),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(color, Color.White.copy(alpha = 0.9f))),
        topLeft = Offset(cx - width / 2f + 1.5f, y + 1.5f),
        size = Size(((width - 3f) * frac.coerceIn(0f, 1f)), h - 3f),
        cornerRadius = CornerRadius(3f, 3f)
    )
}
