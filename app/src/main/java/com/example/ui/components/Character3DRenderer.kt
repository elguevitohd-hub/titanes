package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.model.HeroOutfit
import com.example.game.model.HeroType
import com.example.game.model.OutfitCatalog
import com.example.ui.theme.ComicInk
import com.example.ui.theme.SolarGold
import com.example.ui.theme.ViceAqua
import com.example.ui.theme.ViceHotPink
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** Minimal 3D vector for lightweight software-rendered cel-shaded characters. */
internal data class Vec3(val x: Float, val y: Float, val z: Float)

internal data class Face3D(
    val points: List<Vec3>,
    val color: Color,
    val emissive: Boolean = false,
    val strokeAlpha: Float = 0.72f,
    val strokeWidth: Float = 1.4f
)

private val LIGHT_DIR = run {
    val lx = -0.42f
    val ly = 0.62f
    val lz = 0.66f
    val len = sqrt(lx * lx + ly * ly + lz * lz)
    Vec3(lx / len, ly / len, lz / len)
}

internal fun shadeFaceColor(base: Color, normal: Vec3, emissive: Boolean): Color {
    if (emissive) return base
    val dot = (normal.x * LIGHT_DIR.x + normal.y * LIGHT_DIR.y + normal.z * LIGHT_DIR.z).coerceIn(-1f, 1f)
    val rim = (1f - kotlin.math.abs(normal.z)).coerceIn(0f, 1f) * 0.14f
    val factor = (0.50f + (dot * 0.5f + 0.5f) * 0.58f + rim).coerceIn(0.32f, 1.24f)
    return Color(
        red = (base.red * factor).coerceIn(0f, 1f),
        green = (base.green * factor).coerceIn(0f, 1f),
        blue = (base.blue * factor).coerceIn(0f, 1f),
        alpha = base.alpha
    )
}

internal fun rotatePoint(p: Vec3, cosYaw: Float, sinYaw: Float, cosPitch: Float, sinPitch: Float): Vec3 {
    val rx = p.x * cosYaw + p.z * sinYaw
    val rz = -p.x * sinYaw + p.z * cosYaw
    val ry = p.y * cosPitch - rz * sinPitch
    val rz2 = p.y * sinPitch + rz * cosPitch
    return Vec3(rx, ry, rz2)
}

internal fun computeNormal(pts: List<Vec3>): Vec3 {
    if (pts.size < 3) return Vec3(0f, 0f, 1f)
    val ax = pts[1].x - pts[0].x
    val ay = pts[1].y - pts[0].y
    val az = pts[1].z - pts[0].z
    val bx = pts[2].x - pts[0].x
    val by = pts[2].y - pts[0].y
    val bz = pts[2].z - pts[0].z
    val nx = ay * bz - az * by
    val ny = az * bx - ax * bz
    val nz = ax * by - ay * bx
    val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f)
    return Vec3(nx / len, ny / len, nz / len)
}

internal fun MutableList<Face3D>.addBox3D(
    cx: Float,
    cy: Float,
    cz: Float,
    hx: Float,
    hy: Float,
    hz: Float,
    color: Color,
    topColor: Color = color,
    emissive: Boolean = false,
    strokeWidth: Float = 1.4f
) {
    val v000 = Vec3(cx - hx, cy - hy, cz - hz)
    val v100 = Vec3(cx + hx, cy - hy, cz - hz)
    val v110 = Vec3(cx + hx, cy + hy, cz - hz)
    val v010 = Vec3(cx - hx, cy + hy, cz - hz)
    val v001 = Vec3(cx - hx, cy - hy, cz + hz)
    val v101 = Vec3(cx + hx, cy - hy, cz + hz)
    val v111 = Vec3(cx + hx, cy + hy, cz + hz)
    val v011 = Vec3(cx - hx, cy + hy, cz + hz)

    add(Face3D(listOf(v001, v101, v111, v011), color, emissive, strokeWidth = strokeWidth)) // front
    add(Face3D(listOf(v100, v000, v010, v110), color, emissive, strokeWidth = strokeWidth)) // back
    add(Face3D(listOf(v101, v100, v110, v111), color, emissive, strokeWidth = strokeWidth)) // right
    add(Face3D(listOf(v000, v001, v011, v010), color, emissive, strokeWidth = strokeWidth)) // left
    add(Face3D(listOf(v011, v111, v110, v010), topColor, emissive, strokeWidth = strokeWidth)) // top
    add(Face3D(listOf(v000, v100, v101, v001), color, emissive, strokeWidth = strokeWidth)) // bottom
}

internal fun MutableList<Face3D>.addPyramid3D(
    baseCx: Float,
    baseCy: Float,
    baseCz: Float,
    baseHalf: Float,
    tip: Vec3,
    color: Color,
    emissive: Boolean = false
) {
    val b0 = Vec3(baseCx - baseHalf, baseCy, baseCz + baseHalf)
    val b1 = Vec3(baseCx + baseHalf, baseCy, baseCz + baseHalf)
    val b2 = Vec3(baseCx + baseHalf, baseCy, baseCz - baseHalf)
    val b3 = Vec3(baseCx - baseHalf, baseCy, baseCz - baseHalf)
    add(Face3D(listOf(b0, b1, tip), color, emissive, strokeWidth = 1.2f))
    add(Face3D(listOf(b1, b2, tip), color, emissive, strokeWidth = 1.2f))
    add(Face3D(listOf(b2, b3, tip), color, emissive, strokeWidth = 1.2f))
    add(Face3D(listOf(b3, b0, tip), color, emissive, strokeWidth = 1.2f))
}

internal fun MutableList<Face3D>.addOctahedron3D(
    cx: Float,
    cy: Float,
    cz: Float,
    r: Float,
    color: Color,
    emissive: Boolean = false
) {
    addPyramid3D(cx, cy, cz, r, Vec3(cx, cy + r * 1.25f, cz), color, emissive)
    addPyramid3D(cx, cy, cz, r, Vec3(cx, cy - r * 1.25f, cz), color, emissive)
}

internal fun MutableList<Face3D>.addHaloRing3D(
    cx: Float,
    cy: Float,
    cz: Float,
    radius: Float,
    tiltX: Float,
    segments: Int,
    color: Color,
    phase: Float = 0f,
    thickness: Float = 0.045f
) {
    val ct = cos(tiltX)
    val st = sin(tiltX)
    for (i in 0 until segments) {
        val a0 = (i.toFloat() / segments) * 6.28318f + phase
        val a1 = ((i + 1).toFloat() / segments) * 6.28318f + phase
        val innerR = radius - thickness
        val outerR = radius + thickness
        fun pt(r: Float, a: Float): Vec3 {
            val px = cos(a) * r
            val pz = sin(a) * r
            return Vec3(cx + px, cy + pz * st, cz + pz * ct)
        }
        add(
            Face3D(
                points = listOf(pt(innerR, a0), pt(outerR, a0), pt(outerR, a1), pt(innerR, a1)),
                color = color,
                emissive = true,
                strokeAlpha = 0.35f,
                strokeWidth = 0.9f
            )
        )
    }
}

internal fun MutableList<Face3D>.addCrown3D(cy: Float, radius: Float, color: Color) {
    val spikes = 6
    for (i in 0 until spikes) {
        val a0 = (i.toFloat() / spikes) * 6.28318f
        val a1 = ((i + 1).toFloat() / spikes) * 6.28318f
        val am = (a0 + a1) * 0.5f
        val p0 = Vec3(cos(a0) * radius, cy, sin(a0) * radius)
        val p1 = Vec3(cos(a1) * radius, cy, sin(a1) * radius)
        val tip = Vec3(cos(am) * radius * 1.12f, cy + (if (i % 2 == 0) 0.22f else 0.16f), sin(am) * radius * 1.12f)
        add(Face3D(listOf(p0, p1, tip), color, emissive = true, strokeAlpha = 0.9f, strokeWidth = 1.2f))
    }
}

internal fun DrawScope.renderSceneFaces3D(
    faces: List<Face3D>,
    yaw: Float,
    pitch: Float,
    centerOffset: Offset,
    modelScale: Float,
    fov: Float = 4.2f,
    ambientGlowColor: Color? = null,
    showPedestal: Boolean = false
) {
    val cosYaw = cos(yaw)
    val sinYaw = sin(yaw)
    val cosPitch = cos(pitch)
    val sinPitch = sin(pitch)

    if (ambientGlowColor != null) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(ambientGlowColor.copy(alpha = 0.42f), ambientGlowColor.copy(alpha = 0.10f), Color.Transparent),
                center = centerOffset,
                radius = modelScale * 1.55f
            ),
            radius = modelScale * 1.55f,
            center = centerOffset,
            blendMode = BlendMode.Plus
        )
    }

    if (showPedestal) {
        val pedY = centerOffset.y + modelScale * 0.98f
        drawOval(
            color = ComicInk.copy(alpha = 0.65f),
            topLeft = Offset(centerOffset.x - modelScale * 0.68f, pedY - modelScale * 0.16f),
            size = androidx.compose.ui.geometry.Size(modelScale * 1.36f, modelScale * 0.32f)
        )
        drawOval(
            color = (ambientGlowColor ?: ViceAqua).copy(alpha = 0.55f),
            topLeft = Offset(centerOffset.x - modelScale * 0.62f, pedY - modelScale * 0.14f),
            size = androidx.compose.ui.geometry.Size(modelScale * 1.24f, modelScale * 0.28f),
            style = Stroke(width = 2.4f)
        )
    }

    data class ProjectedFace(
        val avgZ: Float,
        val screenPts: List<Offset>,
        val fill: Color,
        val emissive: Boolean,
        val strokeAlpha: Float,
        val strokeWidth: Float
    )

    val projected = ArrayList<ProjectedFace>(faces.size)
    for (face in faces) {
        val rPts = face.points.map { rotatePoint(it, cosYaw, sinYaw, cosPitch, sinPitch) }
        val normal = computeNormal(rPts)
        val avgZ = rPts.sumOf { it.z.toDouble() }.toFloat() / rPts.size
        val screenPts = rPts.map { v ->
            val persp = fov / (fov - v.z).coerceAtLeast(1.1f)
            Offset(
                x = centerOffset.x + v.x * modelScale * persp,
                y = centerOffset.y - v.y * modelScale * persp
            )
        }
        val shaded = shadeFaceColor(face.color, normal, face.emissive)
        projected.add(ProjectedFace(avgZ, screenPts, shaded, face.emissive, face.strokeAlpha, face.strokeWidth))
    }

    // Painter's algorithm: draw farthest faces first
    projected.sortBy { it.avgZ }

    val path = Path()
    for (pf in projected) {
        if (pf.screenPts.size < 3) continue
        path.reset()
        path.moveTo(pf.screenPts[0].x, pf.screenPts[0].y)
        for (i in 1 until pf.screenPts.size) {
            path.lineTo(pf.screenPts[i].x, pf.screenPts[i].y)
        }
        path.close()
        drawPath(path, pf.fill, blendMode = if (pf.emissive) BlendMode.SrcOver else BlendMode.SrcOver)
        if (pf.strokeWidth > 0f && pf.strokeAlpha > 0.05f) {
            drawPath(path, ComicInk.copy(alpha = pf.strokeAlpha), style = Stroke(width = pf.strokeWidth))
        }
    }
}

/** Builds a bespoke articulated 3D mesh for any of the 3 heroes using their equipped outfit. */
internal fun buildHeroFaces3D(
    hero: HeroType,
    outfit: HeroOutfit,
    animTime: Float,
    capeSwayScale: Float = 1f
): List<Face3D> {
    val faces = ArrayList<Face3D>(68)
    val bob = sin(animTime * 3.4f) * 0.045f
    val capeSway = sin(animTime * 4.5f) * 0.09f * capeSwayScale
    val p = outfit.primaryColor
    val a = outfit.accentColor
    val core = outfit.coreColor
    val helm = outfit.helmetColor
    val visor = outfit.visorColor
    val dark = Color(0xFF1A142B)

    val shoulderW = when (hero) {
        HeroType.SOLARIUS -> 0.36f
        HeroType.CENTELLA -> 0.29f
        HeroType.VORTICE -> 0.32f
    }
    val chestHx = when (hero) {
        HeroType.SOLARIUS -> 0.27f
        HeroType.CENTELLA -> 0.22f
        HeroType.VORTICE -> 0.24f
    }

    // Boots & legs (dynamic hovering pose)
    faces.addBox3D(-0.12f, -0.58f + bob, 0.03f, 0.08f, 0.20f, 0.09f, a)
    faces.addBox3D(0.12f, -0.56f + bob, -0.04f, 0.08f, 0.20f, 0.09f, a)
    faces.addBox3D(-0.12f, -0.80f + bob, 0.05f, 0.09f, 0.06f, 0.13f, p)
    faces.addBox3D(0.12f, -0.78f + bob, -0.02f, 0.09f, 0.06f, 0.13f, p)

    // Thruster flame tips under boots
    faces.addPyramid3D(-0.12f, -0.85f + bob, 0.04f, 0.06f, Vec3(-0.12f, -1.04f + bob - sin(animTime * 18f) * 0.05f, 0.04f), core, emissive = true)
    faces.addPyramid3D(0.12f, -0.83f + bob, -0.03f, 0.06f, Vec3(0.12f, -1.00f + bob - cos(animTime * 16f) * 0.05f, -0.03f), core, emissive = true)

    // Hips & heroic belt
    faces.addBox3D(0f, -0.34f + bob, 0f, 0.21f, 0.09f, 0.14f, dark)
    faces.addBox3D(0f, -0.27f + bob, 0.01f, 0.22f, 0.04f, 0.15f, core, emissive = true)

    // Sculpted V-taper armored torso
    faces.addBox3D(0f, -0.08f + bob, 0f, chestHx * 0.82f, 0.16f, 0.15f, a)
    faces.addBox3D(0f, 0.16f + bob, 0.01f, chestHx, 0.18f, 0.18f, p, topColor = Color.White.copy(alpha = 0.85f))

    // Glowing chest reactor emblem
    faces.addBox3D(0f, 0.17f + bob, 0.20f, 0.085f, 0.085f, 0.03f, core, emissive = true)
    faces.addBox3D(0f, 0.17f + bob, 0.22f, 0.04f, 0.04f, 0.02f, Color.White, emissive = true)

    // Shoulder pauldrons
    faces.addBox3D(-shoulderW, 0.26f + bob, 0.01f, 0.12f, 0.10f, 0.14f, p)
    faces.addBox3D(shoulderW, 0.26f + bob, 0.01f, 0.12f, 0.10f, 0.14f, p)

    // Arms & gauntlets
    faces.addBox3D(-shoulderW - 0.04f, -0.04f + bob, 0.03f, 0.07f, 0.22f, 0.08f, a)
    faces.addBox3D(shoulderW + 0.04f, -0.04f + bob, 0.03f, 0.07f, 0.22f, 0.08f, a)
    faces.addBox3D(-shoulderW - 0.04f, -0.26f + bob, 0.06f, 0.075f, 0.075f, 0.085f, p)
    faces.addBox3D(shoulderW + 0.04f, -0.26f + bob, 0.06f, 0.075f, 0.075f, 0.085f, p)

    // Flowing multi-panel cape
    val cTopY = 0.28f + bob
    val cBotY = -0.62f + bob
    val cTopL = Vec3(-0.24f, cTopY, -0.17f)
    val cTopR = Vec3(0.24f, cTopY, -0.17f)
    val cMidL = Vec3(-0.32f + capeSway * 0.45f, -0.16f + bob, -0.28f)
    val cMidR = Vec3(0.32f + capeSway * 0.45f, -0.16f + bob, -0.28f)
    val cBotL = Vec3(-0.42f + capeSway, cBotY, -0.36f)
    val cBotR = Vec3(0.42f + capeSway, cBotY, -0.36f)
    faces.add(Face3D(listOf(cTopL, cTopR, cMidR, cMidL), a))
    faces.add(Face3D(listOf(cMidL, cMidR, cBotR, cBotL), p))

    // Sculpted helmet & glowing visor
    faces.addBox3D(0f, 0.40f + bob, 0f, 0.07f, 0.05f, 0.07f, dark)
    faces.addBox3D(0f, 0.56f + bob, 0.01f, 0.16f, 0.16f, 0.16f, helm)
    faces.addBox3D(0f, 0.58f + bob, 0.18f, 0.13f, 0.045f, 0.025f, visor, emissive = true)

    // Hero-specific iconic 3D signature gear!
    when (hero) {
        HeroType.SOLARIUS -> {
            // Radiant solar halo behind shoulders + winged crest on helmet
            faces.addHaloRing3D(0f, 0.34f + bob, -0.24f, 0.48f, tiltX = 1.52f, segments = 10, color = core, phase = animTime * 1.4f, thickness = 0.032f)
            faces.addPyramid3D(-0.18f, 0.62f + bob, 0f, 0.05f, Vec3(-0.34f, 0.80f + bob, -0.06f), p)
            faces.addPyramid3D(0.18f, 0.62f + bob, 0f, 0.05f, Vec3(0.34f, 0.80f + bob, -0.06f), p)
        }
        HeroType.CENTELLA -> {
            // Electric ear fins + back speed fins + diagonal lightning ring
            faces.addPyramid3D(-0.17f, 0.58f + bob, 0.02f, 0.04f, Vec3(-0.33f, 0.72f + bob, -0.22f), visor, emissive = true)
            faces.addPyramid3D(0.17f, 0.58f + bob, 0.02f, 0.04f, Vec3(0.33f, 0.72f + bob, -0.22f), visor, emissive = true)
            faces.addBox3D(-0.20f, 0.12f + bob, -0.24f, 0.04f, 0.22f, 0.12f, visor, emissive = true)
            faces.addBox3D(0.20f, 0.12f + bob, -0.24f, 0.04f, 0.22f, 0.12f, visor, emissive = true)
            faces.addHaloRing3D(0f, 0.05f + bob, 0f, 0.46f, tiltX = 0.42f, segments = 10, color = core, phase = animTime * 3.2f, thickness = 0.024f)
        }
        HeroType.VORTICE -> {
            // Pointed cosmic hood crest + orbiting gravity crystals + tilted singularity ring
            faces.addPyramid3D(0f, 0.72f + bob, 0f, 0.13f, Vec3(0f, 0.94f + bob, -0.08f), a)
            val orbA = animTime * 2.1f
            faces.addOctahedron3D(cos(orbA) * 0.50f, 0.22f + bob, sin(orbA) * 0.50f, 0.085f, core, emissive = true)
            faces.addOctahedron3D(cos(orbA + 3.14f) * 0.50f, 0.06f + bob, sin(orbA + 3.14f) * 0.50f, 0.085f, p, emissive = true)
            faces.addHaloRing3D(0f, 0.14f + bob, 0f, 0.52f, tiltX = 0.25f, segments = 10, color = core, phase = -animTime * 2.0f, thickness = 0.026f)
        }
    }

    // Floating golden crown for 100% completion exclusive outfits
    if (outfit.requiresFullCompletion) {
        faces.addCrown3D(0.78f + bob + sin(animTime * 5f) * 0.025f, 0.19f, SolarGold)
    }

    return faces
}

/**
 * Interactive 360° 3D hero viewer displaying the hero's unique sculpted armor,
 * signature gear, equipped outfit colors, and optional 100% golden crown.
 */
@Composable
fun Hero3DViewer(
    hero: HeroType,
    outfit: HeroOutfit = OutfitCatalog.defaultFor(hero),
    modifier: Modifier = Modifier,
    autoRotate: Boolean = true,
    allowDragRotate: Boolean = true,
    showPedestal: Boolean = true,
    activeAlpha: Float = 1f,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 2.dp,
    showFrame: Boolean = true,
    initialYaw: Float = 0.35f,
    contentDescriptionText: String = hero.displayName
) {
    var animTime by remember { mutableFloatStateOf(0f) }
    var dragYaw by remember { mutableFloatStateOf(initialYaw) }

    LaunchedEffect(autoRotate) {
        var last = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (last == 0L) {
                    last = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
                last = nanos
                animTime += dt
                if (autoRotate) {
                    dragYaw += dt * 0.65f
                }
            }
        }
    }

    val frameMod = if (showFrame) {
        modifier
            .alpha(activeAlpha)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.radialGradient(
                    listOf(outfit.primaryColor.copy(alpha = 0.28f), Color(0xFF140B26), ComicInk)
                )
            )
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    if (outfit.requiresFullCompletion) listOf(SolarGold, ViceHotPink, ViceAqua)
                    else listOf(outfit.primaryColor, outfit.accentColor)
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
    } else {
        modifier.alpha(activeAlpha)
    }

    val gestureMod = if (allowDragRotate) {
        frameMod.pointerInput(hero.id, outfit.id) {
            detectHorizontalDragGestures { _, dragAmount ->
                dragYaw += dragAmount * 0.015f
            }
        }
    } else frameMod

    Box(
        modifier = gestureMod.semantics { contentDescription = contentDescriptionText }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val faces = buildHeroFaces3D(hero, outfit, animTime)
            val modelScale = min(size.width, size.height) * 0.41f
            renderSceneFaces3D(
                faces = faces,
                yaw = dragYaw,
                pitch = 0.16f,
                centerOffset = Offset(size.width * 0.5f, size.height * 0.48f),
                modelScale = modelScale,
                ambientGlowColor = outfit.primaryColor,
                showPedestal = showPedestal
            )
        }
    }
}
