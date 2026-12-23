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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.model.VillainType
import com.example.ui.theme.ComicInk
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Builds unique articulated 3D geometry for all 11 supervillains and 4 side villains. */
internal fun buildVillainFaces3D(
    villainKey: String,
    primary: Color,
    accent: Color,
    animTime: Float
): List<Face3D> {
    val faces = ArrayList<Face3D>(64)
    val bob = sin(animTime * 3.0f) * 0.045f
    val dark = Color(0xFF150E24)
    val isHeavy = villainKey == VillainType.IRON_TITAN.id ||
        villainKey == VillainType.CRIMSON_OVERLORD.id ||
        villainKey == VillainType.SOLAR_SENTINEL.id ||
        villainKey == VillainType.VOID_ARCHITECT.id

    val torsoHx = if (isHeavy) 0.30f else 0.24f
    val shoulderX = if (isHeavy) 0.41f else 0.33f

    // Hovering villain legs / mech thrusters
    faces.addBox3D(-0.13f, -0.56f + bob, 0f, 0.09f, 0.20f, 0.10f, dark)
    faces.addBox3D(0.13f, -0.56f + bob, 0f, 0.09f, 0.20f, 0.10f, dark)
    faces.addPyramid3D(-0.13f, -0.78f + bob, 0f, 0.07f, Vec3(-0.13f, -0.98f + bob - sin(animTime * 15f) * 0.04f, 0f), accent, emissive = true)
    faces.addPyramid3D(0.13f, -0.78f + bob, 0f, 0.07f, Vec3(0.13f, -0.98f + bob - cos(animTime * 15f) * 0.04f, 0f), accent, emissive = true)

    // Core torso armor
    faces.addBox3D(0f, -0.26f + bob, 0f, torsoHx * 0.78f, 0.12f, 0.16f, dark)
    faces.addBox3D(0f, 0.09f + bob, 0f, torsoHx, 0.24f, 0.20f, primary)
    faces.addBox3D(0f, 0.12f + bob, 0.22f, 0.10f, 0.09f, 0.03f, accent, emissive = true)

    // Heavy menacing pauldrons + arms
    faces.addBox3D(-shoulderX, 0.24f + bob, 0f, 0.14f, 0.12f, 0.16f, primary)
    faces.addBox3D(shoulderX, 0.24f + bob, 0f, 0.14f, 0.12f, 0.16f, primary)
    faces.addBox3D(-shoulderX - 0.04f, -0.08f + bob, 0.04f, 0.085f, 0.22f, 0.09f, dark)
    faces.addBox3D(shoulderX + 0.04f, -0.08f + bob, 0.04f, 0.085f, 0.22f, 0.09f, dark)

    // Menacing helmet + glowing eyes
    faces.addBox3D(0f, 0.52f + bob, 0.02f, 0.17f, 0.17f, 0.17f, dark)
    faces.addBox3D(-0.07f, 0.54f + bob, 0.20f, 0.045f, 0.028f, 0.02f, accent, emissive = true)
    faces.addBox3D(0.07f, 0.54f + bob, 0.20f, 0.045f, 0.028f, 0.02f, accent, emissive = true)

    // Bespoke villain 3D silhouette gear
    when (villainKey) {
        VillainType.DRONE_COMMANDER.id -> {
            // Orbiting shield plates + antenna spire
            faces.addPyramid3D(0f, 0.69f + bob, 0f, 0.06f, Vec3(0f, 0.96f + bob, 0f), accent, emissive = true)
            for (i in 0..2) {
                val a = animTime * 2.2f + i * 2.094f
                faces.addBox3D(cos(a) * 0.56f, 0.08f + bob, sin(a) * 0.56f, 0.11f, 0.16f, 0.03f, accent)
            }
        }
        VillainType.ELECTRO_MIND.id -> {
            // Tall twin tesla coils + glowing brain dome
            faces.addOctahedron3D(0f, 0.72f + bob, 0f, 0.14f, accent, emissive = true)
            faces.addBox3D(-0.32f, 0.48f + bob, -0.14f, 0.05f, 0.22f, 0.05f, accent, emissive = true)
            faces.addBox3D(0.32f, 0.48f + bob, -0.14f, 0.05f, 0.22f, 0.05f, accent, emissive = true)
            faces.addHaloRing3D(0f, 0.50f + bob, 0f, 0.44f, tiltX = 0.22f, segments = 10, color = accent, phase = animTime * 3.5f, thickness = 0.022f)
        }
        VillainType.IRON_TITAN.id -> {
            // Twin missile shoulder pods + heavy jaw plate
            faces.addBox3D(-0.42f, 0.42f + bob, -0.02f, 0.12f, 0.14f, 0.14f, accent)
            faces.addBox3D(0.42f, 0.42f + bob, -0.02f, 0.12f, 0.14f, 0.14f, accent)
            faces.addBox3D(0f, 0.42f + bob, 0.14f, 0.15f, 0.06f, 0.07f, primary)
        }
        VillainType.EMPRESS_UMBRA.id -> {
            // Dark eclipse halo + floating shadow blades + royal crown
            faces.addHaloRing3D(0f, 0.34f + bob, -0.22f, 0.54f, tiltX = 1.50f, segments = 10, color = primary, phase = -animTime * 1.6f, thickness = 0.036f)
            faces.addCrown3D(0.70f + bob, 0.18f, accent)
            faces.addPyramid3D(-0.50f, 0.12f + bob, 0f, 0.05f, Vec3(-0.62f, 0.62f + bob, -0.08f), accent, emissive = true)
            faces.addPyramid3D(0.50f, 0.12f + bob, 0f, 0.05f, Vec3(0.62f, 0.62f + bob, -0.08f), accent, emissive = true)
        }
        VillainType.SOLAR_SENTINEL.id -> {
            // Golden sun spikes framing head
            faces.addCrown3D(0.70f + bob, 0.21f, primary)
            faces.addHaloRing3D(0f, 0.26f + bob, -0.24f, 0.52f, tiltX = 1.52f, segments = 10, color = accent, phase = animTime * 1.8f, thickness = 0.030f)
        }
        VillainType.CHRONO_VORTEX.id -> {
            // Dual intersecting time rings + floating diamond core
            faces.addHaloRing3D(0f, 0.14f + bob, 0f, 0.54f, tiltX = 0.45f, segments = 10, color = primary, phase = animTime * 2.4f, thickness = 0.025f)
            faces.addHaloRing3D(0f, 0.14f + bob, 0f, 0.46f, tiltX = -0.75f, segments = 10, color = accent, phase = -animTime * 2.8f, thickness = 0.022f)
            faces.addOctahedron3D(0f, 0.84f + bob, 0f, 0.11f, accent, emissive = true)
        }
        VillainType.CRIMSON_OVERLORD.id -> {
            // Demon horns + spiked cape + shoulder cannons
            faces.addPyramid3D(-0.15f, 0.66f + bob, 0.02f, 0.06f, Vec3(-0.34f, 0.96f + bob, -0.06f), accent)
            faces.addPyramid3D(0.15f, 0.66f + bob, 0.02f, 0.06f, Vec3(0.34f, 0.96f + bob, -0.06f), accent)
            faces.addBox3D(-0.46f, 0.30f + bob, 0.12f, 0.07f, 0.08f, 0.24f, dark)
            faces.addBox3D(0.46f, 0.30f + bob, 0.12f, 0.07f, 0.08f, 0.24f, dark)
        }
        VillainType.OMEGA_NEXUS.id -> {
            // Floating AI pyramid eyes + dual cyber wings
            faces.addOctahedron3D(0f, 0.86f + bob, 0f, 0.12f, primary, emissive = true)
            faces.addBox3D(-0.50f, 0.26f + bob, -0.18f, 0.18f, 0.28f, 0.04f, accent, emissive = true)
            faces.addBox3D(0.50f, 0.26f + bob, -0.18f, 0.18f, 0.28f, 0.04f, accent, emissive = true)
        }
        VillainType.FROST_SPECTER.id -> {
            // Sharp crystalline ice spikes protruding from shoulders & crown
            faces.addPyramid3D(-0.36f, 0.34f + bob, -0.04f, 0.08f, Vec3(-0.56f, 0.72f + bob, -0.14f), accent, emissive = true)
            faces.addPyramid3D(0.36f, 0.34f + bob, -0.04f, 0.08f, Vec3(0.56f, 0.72f + bob, -0.14f), accent, emissive = true)
            faces.addPyramid3D(0f, 0.68f + bob, 0f, 0.08f, Vec3(0f, 0.98f + bob, 0f), accent, emissive = true)
        }
        VillainType.VENOM_VIPER.id -> {
            // Hooded cobra collar + twin acid tanks
            faces.addBox3D(-0.28f, 0.44f + bob, -0.12f, 0.09f, 0.22f, 0.06f, primary)
            faces.addBox3D(0.28f, 0.44f + bob, -0.12f, 0.09f, 0.22f, 0.06f, primary)
            faces.addOctahedron3D(-0.42f, 0.06f + bob, -0.14f, 0.09f, accent, emissive = true)
            faces.addOctahedron3D(0.42f, 0.06f + bob, -0.14f, 0.09f, accent, emissive = true)
        }
        VillainType.VOID_ARCHITECT.id -> {
            // Floating cosmic monolith shards + void crown + halo
            faces.addHaloRing3D(0f, 0.30f + bob, -0.20f, 0.58f, tiltX = 1.48f, segments = 10, color = primary, phase = animTime * 1.3f, thickness = 0.036f)
            for (i in 0..3) {
                val a = animTime * 1.5f + i * 1.57f
                faces.addOctahedron3D(cos(a) * 0.56f, 0.20f + bob + sin(a * 2f) * 0.08f, sin(a) * 0.56f, 0.09f, accent, emissive = true)
            }
            faces.addCrown3D(0.70f + bob, 0.20f, primary)
        }
        "side_thief" -> {
            faces.addBox3D(0f, 0.14f + bob, -0.22f, 0.20f, 0.20f, 0.12f, accent) // jetpack loot box
            faces.addBox3D(0f, 0.54f + bob, 0.19f, 0.14f, 0.05f, 0.03f, primary, emissive = true)
        }
        "side_pulse" -> {
            faces.addOctahedron3D(-0.46f, 0.30f + bob, 0f, 0.10f, accent, emissive = true)
            faces.addOctahedron3D(0.46f, 0.30f + bob, 0f, 0.10f, accent, emissive = true)
        }
        "side_scarlet" -> {
            faces.addPyramid3D(-0.22f, 0.56f + bob, -0.06f, 0.06f, Vec3(-0.44f, 0.80f + bob, -0.14f), primary)
            faces.addPyramid3D(0.22f, 0.56f + bob, -0.06f, 0.06f, Vec3(0.44f, 0.80f + bob, -0.14f), primary)
        }
        else -> { // side_hunter & fallback
            faces.addPyramid3D(0f, 0.68f + bob, 0f, 0.14f, Vec3(0f, 0.90f + bob, -0.06f), primary)
            faces.addBox3D(0f, 0.55f + bob, 0.20f, 0.12f, 0.035f, 0.025f, accent, emissive = true)
        }
    }

    return faces
}

/** Interactive 360° 3D viewer for any main supervillain or side villain. */
@Composable
fun Villain3DViewer(
    villainKey: String,
    primaryColor: Color,
    accentColor: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
    autoRotate: Boolean = true,
    allowDragRotate: Boolean = true,
    showPedestal: Boolean = true,
    activeAlpha: Float = 1f,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 2.dp,
    showFrame: Boolean = true,
    initialYaw: Float = -0.35f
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
                    dragYaw -= dt * 0.58f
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
                    listOf(primaryColor.copy(alpha = 0.34f), Color(0xFF140B26), ComicInk)
                )
            )
            .border(borderWidth, primaryColor, RoundedCornerShape(cornerRadius))
    } else {
        modifier.alpha(activeAlpha)
    }

    val gestureMod = if (allowDragRotate) {
        frameMod.pointerInput(villainKey) {
            detectHorizontalDragGestures { _, dragAmount ->
                dragYaw += dragAmount * 0.015f
            }
        }
    } else frameMod

    Box(
        modifier = gestureMod.semantics { this.contentDescription = contentDescription }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val faces = buildVillainFaces3D(villainKey, primaryColor, accentColor, animTime)
            val modelScale = min(size.width, size.height) * 0.40f
            renderSceneFaces3D(
                faces = faces,
                yaw = dragYaw,
                pitch = 0.16f,
                centerOffset = Offset(size.width * 0.5f, size.height * 0.48f),
                modelScale = modelScale,
                ambientGlowColor = primaryColor,
                showPedestal = showPedestal
            )
        }
    }
}
