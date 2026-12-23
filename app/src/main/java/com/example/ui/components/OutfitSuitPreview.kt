package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.model.HeroOutfit
import com.example.ui.theme.ComicInk

/**
 * Lightweight comic-book preview rendering of a hero's purchasable outfit
 * using the exact suit colors seen in combat and open world patrol.
 */
@Composable
fun OutfitSuitPreview(
    outfit: HeroOutfit,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f

        // Background ambient aura
        drawCircle(
            brush = Brush.radialGradient(
                listOf(outfit.primaryColor.copy(alpha = 0.45f), outfit.accentColor.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.9f
            ),
            radius = r * 1.9f,
            center = Offset(cx, cy),
            blendMode = BlendMode.Plus
        )

        // Flowing cape
        val cape = Path().apply {
            moveTo(cx - r * 0.62f, cy - r * 0.25f)
            lineTo(cx + r * 0.62f, cy - r * 0.25f)
            lineTo(cx + r * 0.92f, cy + r * 1.08f)
            lineTo(cx, cy + r * 0.88f)
            lineTo(cx - r * 0.92f, cy + r * 1.08f)
            close()
        }
        drawPath(
            cape,
            brush = Brush.verticalGradient(listOf(outfit.accentColor, outfit.accentColor.copy(alpha = 0.62f), ComicInk))
        )
        drawPath(cape, color = outfit.primaryColor.copy(alpha = 0.55f), style = Stroke(width = 2f))

        // Armored torso & shoulder pauldrons
        val armor = Path().apply {
            moveTo(cx, cy - r * 0.98f)
            lineTo(cx + r * 0.86f, cy - r * 0.14f)
            lineTo(cx + r * 0.66f, cy + r * 0.30f)
            lineTo(cx + r * 0.40f, cy + r * 0.68f)
            lineTo(cx - r * 0.40f, cy + r * 0.68f)
            lineTo(cx - r * 0.66f, cy + r * 0.30f)
            lineTo(cx - r * 0.86f, cy - r * 0.14f)
            close()
        }
        drawPath(
            armor,
            brush = Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.85f), outfit.primaryColor, outfit.accentColor),
                start = Offset(cx - r * 0.7f, cy - r * 0.8f),
                end = Offset(cx + r * 0.7f, cy + r * 0.7f)
            )
        )
        drawPath(armor, color = ComicInk, style = Stroke(width = 3f))

        // Chest reactor emblem
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White, outfit.coreColor, Color.Transparent),
                center = Offset(cx, cy - r * 0.05f),
                radius = r * 0.50f
            ),
            radius = r * 0.50f,
            center = Offset(cx, cy - r * 0.05f),
            blendMode = BlendMode.Plus
        )
        drawCircle(color = outfit.coreColor, radius = r * 0.22f, center = Offset(cx, cy - r * 0.05f))
        drawCircle(color = Color.White, radius = r * 0.11f, center = Offset(cx, cy - r * 0.05f))

        // Helmet & visor
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White, outfit.helmetColor, outfit.accentColor),
                center = Offset(cx - r * 0.08f, cy - r * 0.72f),
                radius = r * 0.42f
            ),
            radius = r * 0.35f,
            center = Offset(cx, cy - r * 0.62f)
        )
        drawCircle(color = ComicInk, radius = r * 0.35f, center = Offset(cx, cy - r * 0.62f), style = Stroke(width = 2.6f))
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(outfit.visorColor, Color.White, outfit.visorColor)),
            topLeft = Offset(cx - r * 0.27f, cy - r * 0.72f),
            size = Size(r * 0.54f, r * 0.15f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        if (outfit.requiresFullCompletion) {
            val crown = Path().apply {
                moveTo(cx - r * 0.30f, cy - r * 0.94f)
                lineTo(cx - r * 0.22f, cy - r * 1.24f)
                lineTo(cx - r * 0.08f, cy - r * 1.06f)
                lineTo(cx, cy - r * 1.32f)
                lineTo(cx + r * 0.08f, cy - r * 1.06f)
                lineTo(cx + r * 0.22f, cy - r * 1.24f)
                lineTo(cx + r * 0.30f, cy - r * 0.94f)
                close()
            }
            drawPath(
                crown,
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFD600), Color(0xFFFF8F00)))
            )
            drawPath(crown, color = ComicInk, style = Stroke(width = 2f))
        }
    }
}
