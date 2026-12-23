package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import com.example.game.model.HeroOutfit
import com.example.game.model.HeroType
import kotlin.math.min

/**
 * 3D cel-shaded suit preview rendering the exact hero model and outfit colors
 * seen in the 3D showcase, combat, and open world patrol.
 */
@Composable
fun OutfitSuitPreview(
    outfit: HeroOutfit,
    modifier: Modifier = Modifier,
    yaw: Float = 0.42f
) {
    val hero = HeroType.fromId(outfit.heroId)
    Canvas(modifier = modifier) {
        val faces = buildHeroFaces3D(hero, outfit, animTime = 0.35f, capeSwayScale = 0.6f)
        val modelScale = min(size.width, size.height) * 0.42f
        renderSceneFaces3D(
            faces = faces,
            yaw = yaw,
            pitch = 0.16f,
            centerOffset = Offset(size.width * 0.5f, size.height * 0.49f),
            modelScale = modelScale,
            ambientGlowColor = outfit.primaryColor,
            showPedestal = false
        )
    }
}
