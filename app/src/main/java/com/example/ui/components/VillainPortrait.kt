package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.model.VillainType
import com.example.ui.theme.ComicInk
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class SideVillainInfo(
    val key: String,
    val displayName: String,
    val title: String,
    val lore: String,
    val primaryColor: Color,
    val accentColor: Color,
    val sampleLine: String
)

val SIDE_VILLAINS: List<SideVillainInfo> = listOf(
    SideVillainInfo(
        key = "side_thief",
        displayName = "Saqueador Alfa",
        title = "Ladrón de Bóvedas",
        lore = "Piloto mercenario especializado en asaltos rápidos a la Bóveda Áurea.",
        primaryColor = Color(0xFFFF9800),
        accentColor = SolarGold,
        sampleLine = "¡Rápido, drones! Vacíen las cajas fuertes antes de que lleguen los Titanes."
    ),
    SideVillainInfo(
        key = "side_pulse",
        displayName = "Doctor Pulso",
        title = "Saboteador de Plasma",
        lore = "Inventor excéntrico obsesionado con detonar reactores experimentales.",
        primaryColor = NovaMagenta,
        accentColor = VoltCyan,
        sampleLine = "¡Mis reactores de plasma están al límite! Nadie los detendrá a tiempo."
    ),
    SideVillainInfo(
        key = "side_scarlet",
        displayName = "Capitana Escarlata",
        title = "Jefa de Emboscadas",
        lore = "Estratega implacable que bloquea rutas aéreas de rescate en Torre Voltio.",
        primaryColor = SolarCrimson,
        accentColor = Color(0xFFFF8A80),
        sampleLine = "¡Emboscada aérea en formación! Ningún convoy pasará por aquí."
    ),
    SideVillainInfo(
        key = "side_hunter",
        displayName = "Cazador Nocturno",
        title = "Acechador de Azoteas",
        lore = "Espía con visor infrarrojo que tiende trampas en los tejados de Centro Solar.",
        primaryColor = NovaViolet,
        accentColor = Color(0xFF80D8FF),
        sampleLine = "Te atraje a esta azotea para acabar contigo sin testigos."
    )
)

fun resolveVillainPortraitKey(villainKey: String, villainName: String): String {
    if (villainKey.isNotBlank()) return villainKey
    val n = villainName.lowercase()
    return when {
        "dron comandante" in n -> VillainType.DRONE_COMMANDER.id
        "electro-mente" in n -> VillainType.ELECTRO_MIND.id
        "titán de hierro" in n || "titan de hierro" in n -> VillainType.IRON_TITAN.id
        "emperatriz umbra" in n -> VillainType.EMPRESS_UMBRA.id
        "centinela solar" in n -> VillainType.SOLAR_SENTINEL.id
        "crono-vórtice" in n || "crono-vortice" in n -> VillainType.CHRONO_VORTEX.id
        "señor carmesí" in n || "senor carmesi" in n -> VillainType.CRIMSON_OVERLORD.id
        "nexo omega" in n -> VillainType.OMEGA_NEXUS.id
        "espectro glacial" in n -> VillainType.FROST_SPECTER.id
        "víbora tóxica" in n || "vibora toxica" in n -> VillainType.VENOM_VIPER.id
        "arquitecto del vacío" in n || "arquitecto del vacio" in n -> VillainType.VOID_ARCHITECT.id
        "saqueador" in n -> "side_thief"
        "doctor pulso" in n -> "side_pulse"
        "capitana escarlata" in n -> "side_scarlet"
        "cazador nocturno" in n -> "side_hunter"
        else -> VillainType.DRONE_COMMANDER.id
    }
}

/**
 * Lightweight procedural vector comic-book portrait giving every main and side villain
 * a unique character silhouette, helmet/crown/mask, eyes, and energy aura.
 */
@Composable
fun VillainPortrait(
    villainKey: String,
    primaryColor: Color,
    accentColor: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    borderWidth: Dp = 3.dp,
    activeAlpha: Float = 1f
) {
    Box(
        modifier = modifier
            .size(size)
            .alpha(activeAlpha)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        primaryColor.copy(alpha = 0.55f),
                        Color(0xFF140D26),
                        ComicInk
                    )
                )
            )
            .border(borderWidth, primaryColor, CircleShape)
            .semantics { this.contentDescription = contentDescription }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawVillainBust(villainKey, primaryColor, accentColor)
        }
    }
}

private fun DrawScope.drawVillainBust(
    key: String,
    primary: Color,
    accent: Color
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val r = size.minDimension * 0.34f
    val strokeW = (size.minDimension * 0.032f).coerceAtLeast(1.8f)

    // Subtle energy backdrop ring
    drawCircle(
        color = accent.copy(alpha = 0.16f),
        radius = r * 1.38f,
        center = Offset(cx, cy)
    )

    // Shoulders base
    val shoulders = Path().apply {
        moveTo(cx - r * 1.25f, h * 1.05f)
        quadraticTo(cx - r * 0.9f, cy + r * 0.72f, cx, cy + r * 0.65f)
        quadraticTo(cx + r * 0.9f, cy + r * 0.72f, cx + r * 1.25f, h * 1.05f)
        close()
    }
    drawPath(shoulders, Brush.verticalGradient(listOf(primary.copy(alpha = 0.85f), Color(0xFF0E091A))))
    drawPath(shoulders, ComicInk, style = Stroke(width = strokeW))

    when (key) {
        VillainType.DRONE_COMMANDER.id -> {
            // Twin cyber antennae + tactical wing-fins
            drawLine(accent, Offset(cx - r * 0.78f, cy - r * 0.35f), Offset(cx - r * 1.08f, cy - r * 1.15f), strokeW * 1.1f, StrokeCap.Round)
            drawLine(accent, Offset(cx + r * 0.78f, cy - r * 0.35f), Offset(cx + r * 1.08f, cy - r * 1.15f), strokeW * 1.1f, StrokeCap.Round)
            drawCircle(accent, r * 0.11f, Offset(cx - r * 1.08f, cy - r * 1.15f))
            drawCircle(accent, r * 0.11f, Offset(cx + r * 1.08f, cy - r * 1.15f))
            // Rounded angular drone helm
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(accent, primary, Color(0xFF5D3400))),
                topLeft = Offset(cx - r * 0.86f, cy - r * 0.84f),
                size = Size(r * 1.72f, r * 1.62f),
                cornerRadius = CornerRadius(r * 0.4f, r * 0.4f)
            )
            drawRoundRect(ComicInk, Offset(cx - r * 0.86f, cy - r * 0.84f), Size(r * 1.72f, r * 1.62f), CornerRadius(r * 0.4f, r * 0.4f), style = Stroke(strokeW))
            // Cyclops scanner bar
            drawRoundRect(ComicInk, Offset(cx - r * 0.66f, cy - r * 0.24f), Size(r * 1.32f, r * 0.36f), CornerRadius(r * 0.16f, r * 0.16f))
            drawCircle(accent, r * 0.19f, Offset(cx, cy - r * 0.06f))
            drawCircle(Color.White, r * 0.08f, Offset(cx, cy - r * 0.06f))
            // Tactical mouth grille
            for (k in -1..1) {
                drawLine(ComicInk, Offset(cx + k * r * 0.26f, cy + r * 0.30f), Offset(cx + k * r * 0.26f, cy + r * 0.56f), strokeW)
            }
        }
        VillainType.ELECTRO_MIND.id -> {
            // Crackling lightning halo
            for (i in 0 until 6) {
                val a = (i * 60f - 90f) * (PI / 180f).toFloat()
                drawLine(
                    color = primary,
                    start = Offset(cx + cos(a) * r * 0.85f, cy - r * 0.25f + sin(a) * r * 0.85f),
                    end = Offset(cx + cos(a) * r * 1.28f, cy - r * 0.25f + sin(a) * r * 1.28f),
                    strokeWidth = strokeW * 0.9f,
                    cap = StrokeCap.Round
                )
            }
            // Tall domed neural brain-case
            drawOval(
                brush = Brush.radialGradient(listOf(Color.White, primary, accent), Offset(cx - r * 0.2f, cy - r * 0.55f), r * 1.3f),
                topLeft = Offset(cx - r * 0.78f, cy - r * 1.12f),
                size = Size(r * 1.56f, r * 1.72f)
            )
            drawOval(ComicInk, Offset(cx - r * 0.78f, cy - r * 1.12f), Size(r * 1.56f, r * 1.72f), style = Stroke(strokeW))
            // Faceplate & glowing eyes
            drawRoundRect(Color(0xFF0A1930), Offset(cx - r * 0.62f, cy - r * 0.22f), Size(r * 1.24f, r * 0.86f), CornerRadius(r * 0.3f, r * 0.3f))
            drawOval(primary, Offset(cx - r * 0.44f, cy - r * 0.08f), Size(r * 0.34f, r * 0.22f))
            drawOval(primary, Offset(cx + r * 0.10f, cy - r * 0.08f), Size(r * 0.34f, r * 0.22f))
            drawCircle(Color.White, r * 0.07f, Offset(cx - r * 0.27f, cy + r * 0.03f))
            drawCircle(Color.White, r * 0.07f, Offset(cx + r * 0.27f, cy + r * 0.03f))
        }
        VillainType.IRON_TITAN.id -> {
            // Massive boxy steel juggernaut head + jaw plate
            val helm = Path().apply {
                moveTo(cx - r * 0.82f, cy - r * 0.88f)
                lineTo(cx + r * 0.82f, cy - r * 0.88f)
                lineTo(cx + r * 1.0f, cy + r * 0.2f)
                lineTo(cx + r * 0.68f, cy + r * 0.82f)
                lineTo(cx - r * 0.68f, cy + r * 0.82f)
                lineTo(cx - r * 1.0f, cy + r * 0.2f)
                close()
            }
            drawPath(helm, Brush.verticalGradient(listOf(Color(0xFFB0BEC5), primary, Color(0xFF3E0000))))
            drawPath(helm, ComicInk, style = Stroke(strokeW * 1.15f))
            // Heavy armored crest stripe
            drawRect(accent, Offset(cx - r * 0.18f, cy - r * 0.86f), Size(r * 0.36f, r * 0.56f))
            // Dual fierce slit eyes
            drawRect(ComicInk, Offset(cx - r * 0.72f, cy - r * 0.24f), Size(r * 1.44f, r * 0.28f))
            drawRect(accent, Offset(cx - r * 0.56f, cy - r * 0.16f), Size(r * 0.40f, r * 0.13f))
            drawRect(accent, Offset(cx + r * 0.16f, cy - r * 0.16f), Size(r * 0.40f, r * 0.13f))
            // Riveted steel jaw grille
            drawRoundRect(Color(0xFF263238), Offset(cx - r * 0.52f, cy + r * 0.24f), Size(r * 1.04f, r * 0.42f), CornerRadius(6f, 6f))
            for (k in -1..1) {
                drawLine(Color(0xFFCFD8DC), Offset(cx + k * r * 0.28f, cy + r * 0.28f), Offset(cx + k * r * 0.28f, cy + r * 0.62f), strokeW * 0.8f)
            }
        }
        VillainType.EMPRESS_UMBRA.id -> {
            // Sweeping dark eclipse veil behind crown
            drawOval(Color(0xFF1A002A), Offset(cx - r * 1.02f, cy - r * 0.88f), Size(r * 2.04f, r * 1.88f))
            // Regal pointed crescent crown
            val crown = Path().apply {
                moveTo(cx - r * 0.92f, cy - r * 0.35f)
                lineTo(cx - r * 0.72f, cy - r * 1.18f)
                lineTo(cx - r * 0.26f, cy - r * 0.72f)
                lineTo(cx, cy - r * 1.32f)
                lineTo(cx + r * 0.26f, cy - r * 0.72f)
                lineTo(cx + r * 0.72f, cy - r * 1.18f)
                lineTo(cx + r * 0.92f, cy - r * 0.35f)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(accent, primary, Color(0xFF2D004E))))
            drawPath(crown, ComicInk, style = Stroke(strokeW))
            // Sculpted mask face
            val face = Path().apply {
                moveTo(cx - r * 0.62f, cy - r * 0.36f)
                lineTo(cx + r * 0.62f, cy - r * 0.36f)
                lineTo(cx + r * 0.44f, cy + r * 0.46f)
                lineTo(cx, cy + r * 0.84f)
                lineTo(cx - r * 0.44f, cy + r * 0.46f)
                close()
            }
            drawPath(face, Brush.verticalGradient(listOf(Color(0xFF2B1040), Color(0xFF12041E))))
            drawPath(face, accent.copy(alpha = 0.7f), style = Stroke(strokeW * 0.8f))
            drawOval(accent, Offset(cx - r * 0.44f, cy - r * 0.08f), Size(r * 0.32f, r * 0.16f))
            drawOval(accent, Offset(cx + r * 0.12f, cy - r * 0.08f), Size(r * 0.32f, r * 0.16f))
            drawCircle(Color.White, r * 0.10f, Offset(cx, cy - r * 0.68f))
        }
        VillainType.SOLAR_SENTINEL.id -> {
            // Blazing sun rays halo
            for (i in 0 until 8) {
                val a = (i * 45f) * (PI / 180f).toFloat()
                drawLine(primary, Offset(cx + cos(a) * r * 0.7f, cy + sin(a) * r * 0.7f), Offset(cx + cos(a) * r * 1.28f, cy + sin(a) * r * 1.28f), strokeW * 1.2f, StrokeCap.Round)
            }
            // Valkyrie winged gold helm
            val wingL = Path().apply {
                moveTo(cx - r * 0.6f, cy - r * 0.3f)
                lineTo(cx - r * 1.22f, cy - r * 0.96f)
                lineTo(cx - r * 0.7f, cy + r * 0.1f)
                close()
            }
            val wingR = Path().apply {
                moveTo(cx + r * 0.6f, cy - r * 0.3f)
                lineTo(cx + r * 1.22f, cy - r * 0.96f)
                lineTo(cx + r * 0.7f, cy + r * 0.1f)
                close()
            }
            drawPath(wingL, primary)
            drawPath(wingR, primary)
            drawCircle(Brush.radialGradient(listOf(Color.White, primary, accent)), r * 0.76f, Offset(cx, cy - r * 0.04f))
            drawCircle(ComicInk, r * 0.76f, Offset(cx, cy - r * 0.04f), style = Stroke(strokeW))
            // Crimson battle visor T-shape
            drawRoundRect(ComicInk, Offset(cx - r * 0.56f, cy - r * 0.18f), Size(r * 1.12f, r * 0.28f), CornerRadius(6f, 6f))
            drawRect(accent, Offset(cx - r * 0.44f, cy - r * 0.10f), Size(r * 0.88f, r * 0.12f))
        }
        VillainType.CHRONO_VORTEX.id -> {
            // Clockwork outer ring with notches
            drawCircle(primary, r * 1.1f, Offset(cx, cy - r * 0.08f), style = Stroke(strokeW * 1.2f))
            // Hooded astral cowl
            val hood = Path().apply {
                moveTo(cx, cy - r * 1.16f)
                lineTo(cx + r * 0.92f, cy + r * 0.22f)
                lineTo(cx + r * 0.68f, cy + r * 0.82f)
                lineTo(cx - r * 0.68f, cy + r * 0.82f)
                lineTo(cx - r * 0.92f, cy + r * 0.22f)
                close()
            }
            drawPath(hood, Brush.verticalGradient(listOf(accent, Color(0xFF140D38))))
            drawPath(hood, ComicInk, style = Stroke(strokeW))
            // Void face + asymmetric clock eyes
            drawOval(ComicInk, Offset(cx - r * 0.52f, cy - r * 0.34f), Size(r * 1.04f, r * 0.96f))
            drawCircle(primary, r * 0.22f, Offset(cx - r * 0.24f, cy + r * 0.04f))
            drawCircle(accent, r * 0.16f, Offset(cx + r * 0.24f, cy + r * 0.04f))
            drawCircle(Color.White, r * 0.08f, Offset(cx - r * 0.24f, cy + r * 0.04f))
            // Clock hand crest
            drawLine(Color.White, Offset(cx, cy - r * 0.56f), Offset(cx + r * 0.16f, cy - r * 0.78f), strokeW * 0.8f, StrokeCap.Round)
        }
        VillainType.CRIMSON_OVERLORD.id -> {
            // Twin sweeping warlord horns
            val hornL = Path().apply {
                moveTo(cx - r * 0.58f, cy - r * 0.42f)
                quadraticTo(cx - r * 1.24f, cy - r * 0.92f, cx - r * 0.86f, cy - r * 1.28f)
                quadraticTo(cx - r * 0.76f, cy - r * 0.74f, cx - r * 0.30f, cy - r * 0.70f)
                close()
            }
            val hornR = Path().apply {
                moveTo(cx + r * 0.58f, cy - r * 0.42f)
                quadraticTo(cx + r * 1.24f, cy - r * 0.92f, cx + r * 0.86f, cy - r * 1.28f)
                quadraticTo(cx + r * 0.76f, cy - r * 0.74f, cx + r * 0.30f, cy - r * 0.70f)
                close()
            }
            drawPath(hornL, accent)
            drawPath(hornR, accent)
            drawPath(hornL, ComicInk, style = Stroke(strokeW * 0.8f))
            drawPath(hornR, ComicInk, style = Stroke(strokeW * 0.8f))
            // Iron warlord helmet
            drawRoundRect(
                Brush.verticalGradient(listOf(primary, Color(0xFF4A000A))),
                Offset(cx - r * 0.78f, cy - r * 0.76f),
                Size(r * 1.56f, r * 1.56f),
                CornerRadius(r * 0.3f, r * 0.3f)
            )
            drawRoundRect(ComicInk, Offset(cx - r * 0.78f, cy - r * 0.76f), Size(r * 1.56f, r * 1.56f), CornerRadius(r * 0.3f, r * 0.3f), style = Stroke(strokeW))
            // Molten eyes & furnace grille
            drawCircle(accent, r * 0.16f, Offset(cx - r * 0.32f, cy - r * 0.10f))
            drawCircle(accent, r * 0.16f, Offset(cx + r * 0.32f, cy - r * 0.10f))
            drawRoundRect(Color(0xFF2B0004), Offset(cx - r * 0.46f, cy + r * 0.28f), Size(r * 0.92f, r * 0.32f), CornerRadius(4f, 4f))
            drawLine(accent, Offset(cx - r * 0.36f, cy + r * 0.44f), Offset(cx + r * 0.36f, cy + r * 0.44f), strokeW)
        }
        VillainType.OMEGA_NEXUS.id -> {
            // Hexagonal omega halo
            drawHex(Offset(cx, cy - r * 0.04f), r * 1.15f, accent, strokeW * 1.1f)
            // Monolith diamond head
            val body = Path().apply {
                moveTo(cx, cy - r * 1.06f)
                lineTo(cx + r * 0.88f, cy - r * 0.12f)
                lineTo(cx + r * 0.56f, cy + r * 0.88f)
                lineTo(cx - r * 0.56f, cy + r * 0.88f)
                lineTo(cx - r * 0.88f, cy - r * 0.12f)
                close()
            }
            drawPath(body, Brush.linearGradient(listOf(accent, primary, Color(0xFF1A0024))))
            drawPath(body, ComicInk, style = Stroke(strokeW))
            // Triple glowing AI eyes
            drawCircle(Color.White, r * 0.16f, Offset(cx, cy - r * 0.34f))
            drawCircle(accent, r * 0.14f, Offset(cx - r * 0.36f, cy + r * 0.06f))
            drawCircle(accent, r * 0.14f, Offset(cx + r * 0.36f, cy + r * 0.06f))
            drawCircle(ComicInk, r * 0.07f, Offset(cx, cy - r * 0.34f))
        }
        VillainType.FROST_SPECTER.id -> {
            // Jagged glacial crystal crown
            val spikes = Path().apply {
                moveTo(cx - r * 0.88f, cy - r * 0.18f)
                lineTo(cx - r * 0.72f, cy - r * 1.12f)
                lineTo(cx - r * 0.32f, cy - r * 0.60f)
                lineTo(cx, cy - r * 1.32f)
                lineTo(cx + r * 0.32f, cy - r * 0.60f)
                lineTo(cx + r * 0.72f, cy - r * 1.12f)
                lineTo(cx + r * 0.88f, cy - r * 0.18f)
                lineTo(cx + r * 0.44f, cy + r * 0.86f)
                lineTo(cx, cy + r * 0.98f)
                lineTo(cx - r * 0.44f, cy + r * 0.86f)
                close()
            }
            drawPath(spikes, Brush.verticalGradient(listOf(Color.White, primary, Color(0xFF01579B))))
            drawPath(spikes, ComicInk, style = Stroke(strokeW))
            // Cryo respirator mask
            drawRoundRect(Color(0xFF002F6C), Offset(cx - r * 0.56f, cy + r * 0.18f), Size(r * 1.12f, r * 0.54f), CornerRadius(r * 0.2f, r * 0.2f))
            drawLine(accent, Offset(cx - r * 0.34f, cy + r * 0.44f), Offset(cx + r * 0.34f, cy + r * 0.44f), strokeW)
            // Sharp diamond ice eyes
            drawCircle(accent, r * 0.16f, Offset(cx - r * 0.30f, cy - r * 0.12f))
            drawCircle(accent, r * 0.16f, Offset(cx + r * 0.30f, cy - r * 0.12f))
            drawCircle(Color.White, r * 0.08f, Offset(cx - r * 0.30f, cy - r * 0.12f))
            drawCircle(Color.White, r * 0.08f, Offset(cx + r * 0.30f, cy - r * 0.12f))
        }
        VillainType.VENOM_VIPER.id -> {
            // Flared cobra/viper hood
            val cobra = Path().apply {
                moveTo(cx, cy - r * 1.06f)
                quadraticTo(cx + r * 1.24f, cy - r * 0.46f, cx + r * 0.96f, cy + r * 0.52f)
                lineTo(cx + r * 0.44f, cy + r * 0.86f)
                lineTo(cx - r * 0.44f, cy + r * 0.86f)
                lineTo(cx - r * 0.96f, cy + r * 0.52f)
                quadraticTo(cx - r * 1.24f, cy - r * 0.46f, cx, cy - r * 1.06f)
                close()
            }
            drawPath(cobra, Brush.verticalGradient(listOf(primary, Color(0xFF1B5E20), Color(0xFF0A200C))))
            drawPath(cobra, ComicInk, style = Stroke(strokeW))
            // Inner sleek mask
            drawOval(Color(0xFF0E2912), Offset(cx - r * 0.56f, cy - r * 0.62f), Size(r * 1.12f, r * 1.28f))
            // Slanted toxic lenses
            drawOval(primary, Offset(cx - r * 0.44f, cy - r * 0.22f), Size(r * 0.36f, r * 0.20f))
            drawOval(primary, Offset(cx + r * 0.08f, cy - r * 0.22f), Size(r * 0.36f, r * 0.20f))
            // Glowing twin fang mark
            val fangL = Path().apply {
                moveTo(cx - r * 0.24f, cy + r * 0.24f)
                lineTo(cx - r * 0.14f, cy + r * 0.58f)
                lineTo(cx - r * 0.04f, cy + r * 0.24f)
                close()
            }
            val fangR = Path().apply {
                moveTo(cx + r * 0.04f, cy + r * 0.24f)
                lineTo(cx + r * 0.14f, cy + r * 0.58f)
                lineTo(cx + r * 0.24f, cy + r * 0.24f)
                close()
            }
            drawPath(fangL, accent)
            drawPath(fangR, accent)
        }
        VillainType.VOID_ARCHITECT.id -> {
            // Event horizon orbiting ring
            drawCircle(
                brush = Brush.sweepGradient(listOf(primary, accent, Color.White, primary), Offset(cx, cy - r * 0.06f)),
                radius = r * 1.18f,
                center = Offset(cx, cy - r * 0.06f),
                style = Stroke(strokeW * 1.4f)
            )
            // Cosmic obsidian core head
            drawCircle(Color(0xFF0A0018), r * 0.80f, Offset(cx, cy - r * 0.06f))
            drawCircle(primary, r * 0.80f, Offset(cx, cy - r * 0.06f), style = Stroke(strokeW))
            // Floating shattered mask plates
            val plateL = Path().apply {
                moveTo(cx - r * 0.72f, cy - r * 0.42f)
                lineTo(cx - r * 0.10f, cy - r * 0.82f)
                lineTo(cx - r * 0.14f, cy + r * 0.56f)
                lineTo(cx - r * 0.62f, cy + r * 0.36f)
                close()
            }
            val plateR = Path().apply {
                moveTo(cx + r * 0.72f, cy - r * 0.42f)
                lineTo(cx + r * 0.10f, cy - r * 0.82f)
                lineTo(cx + r * 0.14f, cy + r * 0.56f)
                lineTo(cx + r * 0.62f, cy + r * 0.36f)
                close()
            }
            drawPath(plateL, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.8f), primary)))
            drawPath(plateR, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.8f), primary)))
            // Glowing crimson rift eye in center
            drawOval(accent, Offset(cx - r * 0.14f, cy - r * 0.36f), Size(r * 0.28f, r * 0.62f))
            drawOval(Color.White, Offset(cx - r * 0.06f, cy - r * 0.22f), Size(r * 0.12f, r * 0.34f))
        }
        "side_thief" -> {
            // Sleek bandit helmet + goggles
            drawCircle(Brush.verticalGradient(listOf(primary, Color(0xFF4A2500))), r * 0.76f, Offset(cx, cy))
            drawCircle(ComicInk, r * 0.76f, Offset(cx, cy), style = Stroke(strokeW))
            drawRoundRect(ComicInk, Offset(cx - r * 0.68f, cy - r * 0.24f), Size(r * 1.36f, r * 0.40f), CornerRadius(r * 0.2f, r * 0.2f))
            drawCircle(accent, r * 0.18f, Offset(cx - r * 0.28f, cy - r * 0.04f))
            drawCircle(accent, r * 0.18f, Offset(cx + r * 0.28f, cy - r * 0.04f))
            drawRoundRect(Color(0xFF212121), Offset(cx - r * 0.5f, cy + r * 0.26f), Size(r * 1.0f, r * 0.34f), CornerRadius(8f, 8f))
        }
        "side_pulse" -> {
            // Mad-scientist coils + glowing visor
            drawRect(accent, Offset(cx - r * 0.94f, cy - r * 0.56f), Size(r * 0.24f, r * 0.68f))
            drawRect(accent, Offset(cx + r * 0.70f, cy - r * 0.56f), Size(r * 0.24f, r * 0.68f))
            drawRoundRect(Brush.verticalGradient(listOf(primary, Color(0xFF3E004A))), Offset(cx - r * 0.72f, cy - r * 0.86f), Size(r * 1.44f, r * 1.62f), CornerRadius(r * 0.5f, r * 0.5f))
            drawRoundRect(ComicInk, Offset(cx - r * 0.72f, cy - r * 0.86f), Size(r * 1.44f, r * 1.62f), CornerRadius(r * 0.5f, r * 0.5f), style = Stroke(strokeW))
            drawCircle(accent, r * 0.26f, Offset(cx - r * 0.26f, cy - r * 0.08f))
            drawCircle(accent, r * 0.16f, Offset(cx + r * 0.28f, cy - r * 0.08f))
        }
        "side_scarlet" -> {
            // Commander beret/crest + crimson tactical visor
            val crest = Path().apply {
                moveTo(cx - r * 0.86f, cy - r * 0.26f)
                lineTo(cx - r * 0.42f, cy - r * 1.02f)
                lineTo(cx + r * 0.96f, cy - r * 0.70f)
                lineTo(cx + r * 0.76f, cy - r * 0.18f)
                close()
            }
            drawPath(crest, primary)
            drawPath(crest, ComicInk, style = Stroke(strokeW))
            drawOval(Color(0xFF28080F), Offset(cx - r * 0.66f, cy - r * 0.46f), Size(r * 1.32f, r * 1.24f))
            drawRoundRect(accent, Offset(cx - r * 0.54f, cy - r * 0.14f), Size(r * 1.08f, r * 0.22f), CornerRadius(6f, 6f))
        }
        else -> {
            // side_hunter: stealth hood + dual cyan infrared optics
            val hood = Path().apply {
                moveTo(cx, cy - r * 1.08f)
                lineTo(cx + r * 0.86f, cy - r * 0.12f)
                lineTo(cx + r * 0.70f, cy + r * 0.84f)
                lineTo(cx - r * 0.70f, cy + r * 0.84f)
                lineTo(cx - r * 0.86f, cy - r * 0.12f)
                close()
            }
            drawPath(hood, Brush.verticalGradient(listOf(primary, Color(0xFF0D081C))))
            drawPath(hood, ComicInk, style = Stroke(strokeW))
            drawOval(ComicInk, Offset(cx - r * 0.54f, cy - r * 0.36f), Size(r * 1.08f, r * 0.94f))
            drawCircle(accent, r * 0.16f, Offset(cx - r * 0.26f, cy + r * 0.02f))
            drawCircle(accent, r * 0.16f, Offset(cx + r * 0.26f, cy + r * 0.02f))
            drawCircle(Color.White, r * 0.07f, Offset(cx - r * 0.26f, cy + r * 0.02f))
            drawCircle(Color.White, r * 0.07f, Offset(cx + r * 0.26f, cy + r * 0.02f))
        }
    }
}

private fun DrawScope.drawHex(center: Offset, radius: Float, color: Color, strokeWidth: Float) {
    val path = Path()
    for (i in 0 until 6) {
        val angle = (i * 60f - 30f) * (PI / 180f).toFloat()
        val px = center.x + cos(angle) * radius
        val py = center.y + sin(angle) * radius
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = color, style = Stroke(width = strokeWidth))
}
