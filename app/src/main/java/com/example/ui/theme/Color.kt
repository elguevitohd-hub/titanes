package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core GTA 6 / Vice Dusk obsidian-noir palette (names preserved across codebase)
val NightSkyDeep = Color(0xFF070312)
val NightSkyBase = Color(0xFF100723)
val SurfaceCard = Color(0xFF180C2E)
val SurfaceCardElevated = Color(0xFF241242)
val SurfaceCardBorder = Color(0xFF432169)
val ComicInk = Color(0xFF04020A)

// Iconic Vice Sunset & Neon Aura tokens
val ViceSunsetGold = Color(0xFFFFCA58)
val ViceCoral = Color(0xFFFF6E6C)
val ViceHotPink = Color(0xFFFF2E93)
val ViceMagenta = Color(0xFFC81DFF)
val ViceAqua = Color(0xFF00F5D4)
val ViceGlass = Color(0xCC160B29)
val ViceGlassStroke = Color(0x4DFFFFFF)

// Heroic & neon semantic accents
val SolarGold = Color(0xFFFFC845)
val SolarCrimson = Color(0xFFFF3864)
val SolarOrange = Color(0xFFFF7A3D)

val VoltCyan = Color(0xFF00F0FF)
val VoltBlue = Color(0xFF3385FF)

val NovaViolet = Color(0xFFB44CFF)
val NovaMagenta = Color(0xFFFF2E93)

// Semantic UI colors
val EmeraldHero = Color(0xFF00F5B8)
val AmberAlert = Color(0xFFFFB732)
val DangerRed = Color(0xFFFF335E)
val TextPrimary = Color(0xFFFAF6FF)
val TextSecondary = Color(0xFFCFC0EB)
val TextMuted = Color(0xFF8E7BAE)

// Signature reusable brushes for the GTA 6 sunset & neon atmosphere
val ViceSunsetBrush: Brush
    get() = Brush.verticalGradient(
        listOf(ViceSunsetGold, ViceCoral, ViceHotPink)
    )

val ViceSunsetHorizontalBrush: Brush
    get() = Brush.horizontalGradient(
        listOf(ViceSunsetGold, ViceCoral, ViceHotPink, ViceMagenta)
    )

val ViceNeonBrush: Brush
    get() = Brush.horizontalGradient(
        listOf(ViceAqua, VoltCyan, NovaViolet, ViceHotPink)
    )

val ViceBackdropBrush: Brush
    get() = Brush.verticalGradient(
        0.0f to Color(0xFF0B041B),
        0.35f to Color(0xFF170830),
        0.72f to Color(0xFF280D3E),
        1.0f to Color(0xFF080312)
    )
