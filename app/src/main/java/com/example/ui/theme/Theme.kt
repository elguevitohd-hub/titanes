package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TitanesColorScheme = darkColorScheme(
    primary = ViceSunsetGold,
    onPrimary = ComicInk,
    primaryContainer = ColorTokens.SunsetContainer,
    onPrimaryContainer = ViceSunsetGold,
    secondary = ViceAqua,
    onSecondary = ComicInk,
    secondaryContainer = ColorTokens.AquaContainer,
    onSecondaryContainer = ViceAqua,
    tertiary = ViceHotPink,
    onTertiary = TextPrimary,
    background = NightSkyBase,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceCardBorder,
    error = DangerRed,
    onError = TextPrimary
)

private val HighContrastColorScheme = TitanesColorScheme.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF0D0817),
    surfaceVariant = Color(0xFF1A102C),
    outline = Color(0xFFFFFFFF),
    onSurface = Color(0xFFFFFFFF),
    onBackground = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFFF2EBFF)
)

private object ColorTokens {
    val SunsetContainer = Color(0xFF3E1924)
    val AquaContainer = Color(0xFF032D36)
}

val ComicShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

private fun scaledTypography(scale: Float): Typography = AppTypography.copy(
    displayLarge = AppTypography.displayLarge.copy(fontSize = AppTypography.displayLarge.fontSize * scale),
    displayMedium = AppTypography.displayMedium.copy(fontSize = AppTypography.displayMedium.fontSize * scale),
    headlineLarge = AppTypography.headlineLarge.copy(fontSize = AppTypography.headlineLarge.fontSize * scale),
    headlineMedium = AppTypography.headlineMedium.copy(fontSize = AppTypography.headlineMedium.fontSize * scale),
    titleLarge = AppTypography.titleLarge.copy(fontSize = AppTypography.titleLarge.fontSize * scale),
    titleMedium = AppTypography.titleMedium.copy(fontSize = AppTypography.titleMedium.fontSize * scale),
    bodyLarge = AppTypography.bodyLarge.copy(fontSize = AppTypography.bodyLarge.fontSize * scale),
    bodyMedium = AppTypography.bodyMedium.copy(fontSize = AppTypography.bodyMedium.fontSize * scale),
    labelLarge = AppTypography.labelLarge.copy(fontSize = AppTypography.labelLarge.fontSize * scale),
    labelMedium = AppTypography.labelMedium.copy(fontSize = AppTypography.labelMedium.fontSize * scale),
    labelSmall = AppTypography.labelSmall.copy(fontSize = AppTypography.labelSmall.fontSize * scale)
)

@Composable
fun TitanesTheme(
    highContrast: Boolean = false,
    largeText: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (highContrast) HighContrastColorScheme else TitanesColorScheme,
        typography = if (largeText) scaledTypography(1.16f) else AppTypography,
        shapes = ComicShapes,
        content = content
    )
}
