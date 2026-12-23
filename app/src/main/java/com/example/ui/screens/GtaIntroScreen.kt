package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.audio.SoundEffects
import com.example.game.audio.VoiceManager
import com.example.game.model.HeroType
import com.example.ui.components.ViceGradientTitle
import com.example.ui.theme.ComicInk
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceAqua
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceMagenta
import com.example.ui.theme.ViceSunsetGold
import com.example.ui.theme.VoltCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val COLD_OPEN_DURATION = 1.45f
private const val HERO_SCENE_DURATION = 2.05f
private const val FINALE_DURATION = 3.0f
private const val TOTAL_INTRO_DURATION =
    COLD_OPEN_DURATION + HERO_SCENE_DURATION * 3f + FINALE_DURATION

private data class ViceIntroHeroBeat(
    val hero: HeroType,
    val indexStamp: String,
    val roleStamp: String,
    val subtitle: String,
    val gradeTop: Color,
    val gradeMid: Color,
    val slideFromRight: Boolean,
    val panSign: Float
)

private val VICE_HERO_BEATS = listOf(
    ViceIntroHeroBeat(
        hero = HeroType.SOLARIUS,
        indexStamp = "01",
        roleStamp = "GUARDIÁN SOLAR",
        subtitle = "SUPERNOVA • PLASMA DORADO",
        gradeTop = ViceSunsetGold,
        gradeMid = ViceCoral,
        slideFromRight = true,
        panSign = -1f
    ),
    ViceIntroHeroBeat(
        hero = HeroType.CENTELLA,
        indexStamp = "02",
        roleStamp = "VELOCISTA ELÉCTRICA",
        subtitle = "TORMENTA • ALTA TENSIÓN",
        gradeTop = VoltCyan,
        gradeMid = ViceAqua,
        slideFromRight = false,
        panSign = 1f
    ),
    ViceIntroHeroBeat(
        hero = HeroType.VORTICE,
        indexStamp = "03",
        roleStamp = "MAESTRO CÓSMICO",
        subtitle = "SINGULARIDAD • GRAVEDAD PURA",
        gradeTop = ViceMagenta,
        gradeMid = ViceHotPink,
        slideFromRight = true,
        panSign = -0.85f
    )
)

/**
 * Full-screen GTA 6-inspired Vice Sunset cinematic intro with cold open,
 * swaying palm silhouettes, full-bleed hero poster cuts, chromatic cut flashes,
 * anamorphic lens flares, and an iconic sunset key-art finale.
 */
@Composable
fun GtaIntroScreen(
    sfx: SoundEffects,
    voices: VoiceManager,
    reduceMotion: Boolean,
    onFinished: () -> Unit
) {
    var elapsed by remember { mutableFloatStateOf(0f) }
    var lastBeatIndex by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableIntStateOf(0) }

    val completeIntro = {
        if (finished == 0) {
            finished = 1
            voices.stop()
            onFinished()
        }
    }

    BackHandler(onBack = completeIntro)

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (elapsed < TOTAL_INTRO_DURATION && finished == 0) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                elapsed = (elapsed + dt).coerceAtMost(TOTAL_INTRO_DURATION)

                val beat = resolveBeat(elapsed)
                if (beat != lastBeatIndex) {
                    lastBeatIndex = beat
                    when (beat) {
                        0 -> sfx.playPickup()
                        1, 2, 3 -> {
                            sfx.playDash()
                            voices.speakIntroScene(beat - 1)
                        }
                        4 -> {
                            sfx.playUnlock()
                            voices.speakIntroScene(3)
                        }
                    }
                }
                if (elapsed >= TOTAL_INTRO_DURATION) {
                    completeIntro()
                }
            }
        }
    }

    val overallProgress = (elapsed / TOTAL_INTRO_DURATION).coerceIn(0f, 1f)
    val beatIndex = resolveBeat(elapsed)
    val beatStart = when (beatIndex) {
        0 -> 0f
        1 -> COLD_OPEN_DURATION
        2 -> COLD_OPEN_DURATION + HERO_SCENE_DURATION
        3 -> COLD_OPEN_DURATION + HERO_SCENE_DURATION * 2f
        else -> COLD_OPEN_DURATION + HERO_SCENE_DURATION * 3f
    }
    val beatDuration = when (beatIndex) {
        0 -> COLD_OPEN_DURATION
        4 -> FINALE_DURATION
        else -> HERO_SCENE_DURATION
    }
    val localTime = (elapsed - beatStart).coerceAtLeast(0f)
    val beatProgress = (localTime / beatDuration).coerceIn(0f, 1f)
    val motionScale = if (reduceMotion) 0.16f else 1f

    // Smooth cinema fade-in & seamless fade-out into Hub
    val entryFade = (elapsed / 0.35f).coerceIn(0f, 1f)
    val exitFade = if (overallProgress > 0.92f) {
        ((1f - overallProgress) / 0.08f).coerceIn(0f, 1f)
    } else 1f

    // Anamorphic white-sunset flash on hard trailer cuts
    val cutFlash = if (!reduceMotion && beatIndex > 0 && localTime < 0.24f) {
        ((0.24f - localTime) / 0.24f) * 0.62f
    } else 0f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ComicInk)
            .graphicsLayer { alpha = entryFade * exitFade }
    ) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()

        when (beatIndex) {
            0 -> ViceColdOpenScene(
                progress = beatProgress,
                elapsed = elapsed,
                motionScale = motionScale
            )
            1, 2, 3 -> ViceHeroPosterScene(
                beat = VICE_HERO_BEATS[beatIndex - 1],
                progress = beatProgress,
                localTime = localTime,
                elapsed = elapsed,
                screenW = screenW,
                motionScale = motionScale
            )
            else -> ViceFinaleKeyArtScene(
                progress = beatProgress,
                elapsed = elapsed,
                motionScale = motionScale
            )
        }

        // Subtle cinema letterbox framing bars (top/bottom vignette)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.14f)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(listOf(ComicInk.copy(alpha = 0.88f), Color.Transparent))
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.24f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, ComicInk.copy(alpha = 0.94f)))
                )
        )

        // Subtle warm sunset atmospheric film grain lines
        Canvas(modifier = Modifier.fillMaxSize().alpha(0.22f)) {
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color.White.copy(alpha = 0.045f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += 10f
            }
        }

        // Hard trailer cut flash tinted with Vice Coral/Gold
        if (cutFlash > 0.01f) {
            val flashColor = when (beatIndex) {
                1 -> ViceSunsetGold
                2 -> VoltCyan
                3 -> ViceHotPink
                else -> ViceCoral
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(flashColor.copy(alpha = cutFlash * 0.42f))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = cutFlash * 0.38f))
            )
        }

        // Top HUD: Sleek Neon Live Pill + Accessible Skip Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = ComicInk.copy(alpha = 0.62f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(listOf(ViceSunsetGold, ViceHotPink))
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    val pulse = 0.45f + 0.55f * sin(elapsed * 7.5f)
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(ViceHotPink.copy(alpha = pulse))
                    )
                    Text(
                        text = stringResource(R.string.intro_badge_live),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = ViceSunsetGold
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = completeIntro)
                    .testTag("intro_skip_button"),
                color = ComicInk.copy(alpha = 0.72f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.intro_skip),
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
                        color = TextPrimary
                    )
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = stringResource(R.string.intro_skip),
                        tint = ViceSunsetGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Bottom GTA 6 Cinematic Loading Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val statusText = when (beatIndex) {
                    0 -> stringResource(R.string.intro_loading_1)
                    1 -> stringResource(R.string.intro_loading_2)
                    2 -> stringResource(R.string.intro_loading_2)
                    3 -> stringResource(R.string.intro_loading_3)
                    else -> stringResource(R.string.intro_loading_4)
                }
                Text(
                    text = statusText.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = TextSecondary
                )
                Text(
                    text = "${(overallProgress * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    color = ViceSunsetGold
                )
            }

            // Ultra-sleek glowing Vice Sunset progress rail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(overallProgress)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ViceSunsetGold, ViceCoral, ViceHotPink, ViceAqua)
                            )
                        )
                )
            }

            // 5 minimal cinema beat markers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(5) { idx ->
                    val active = idx == beatIndex
                    val done = idx < beatIndex
                    val accent = when (idx) {
                        0 -> ViceCoral
                        1 -> ViceSunsetGold
                        2 -> VoltCyan
                        3 -> ViceHotPink
                        else -> ViceAqua
                    }
                    Box(
                        modifier = Modifier
                            .weight(if (active) 2.2f else 1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                when {
                                    active -> accent
                                    done -> accent.copy(alpha = 0.55f)
                                    else -> Color.White.copy(alpha = 0.16f)
                                }
                            )
                    )
                }
            }
        }
    }
}

private fun resolveBeat(elapsed: Float): Int = when {
    elapsed < COLD_OPEN_DURATION -> 0
    elapsed < COLD_OPEN_DURATION + HERO_SCENE_DURATION -> 1
    elapsed < COLD_OPEN_DURATION + HERO_SCENE_DURATION * 2f -> 2
    elapsed < COLD_OPEN_DURATION + HERO_SCENE_DURATION * 3f -> 3
    else -> 4
}

/**
 * Beat 0: Blazing Vice Sunset horizon over the Metropolis skyline with palm silhouettes,
 * twin anamorphic lens flare, and a monumental edition card.
 */
@Composable
private fun ViceColdOpenScene(
    progress: Float,
    elapsed: Float,
    motionScale: Float
) {
    val reveal = FastOutSlowInEasing.transform((progress / 0.55f).coerceIn(0f, 1f))
    val zoom = 1.06f + progress * 0.18f * motionScale

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_city_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationY = (1f - progress) * 28f * motionScale
                }
        )

        // Signature GTA 6 sunset sky dome wash
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xCC0A0318),
                        0.32f to Color(0x883A0F4D),
                        0.58f to Color(0x88FF2E93),
                        0.76f to Color(0x66FF785A),
                        1.0f to Color(0xEE070210)
                    )
                )
        )

        // Split retro-neon sun disc, anamorphic flare & coastal palm silhouettes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val sunCenter = Offset(w * 0.5f, h * (0.44f - 0.04f * reveal))
            val sunR = size.minDimension * (0.28f + 0.04f * reveal)

            // Outer sunset aura bloom
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        ViceSunsetGold.copy(alpha = 0.58f * reveal),
                        ViceHotPink.copy(alpha = 0.36f * reveal),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = sunR * 2.15f
                ),
                radius = sunR * 2.15f,
                center = sunCenter,
                blendMode = BlendMode.Plus
            )

            // Crisp glowing sunset disc
            drawCircle(
                brush = Brush.verticalGradient(
                    listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink),
                    startY = sunCenter.y - sunR,
                    endY = sunCenter.y + sunR
                ),
                radius = sunR,
                center = sunCenter
            )

            // Subtle horizontal sunset horizon bands across lower sun
            for (i in 0..4) {
                val bandY = sunCenter.y + sunR * (0.12f + i * 0.17f)
                val bandH = (3.5f + i * 2.6f)
                drawRect(
                    color = Color(0xFF1F0833).copy(alpha = 0.85f),
                    topLeft = Offset(sunCenter.x - sunR, bandY),
                    size = Size(sunR * 2f, bandH)
                )
            }

            // Sweeping horizontal anamorphic lens flare
            val flareY = sunCenter.y + sunR * 0.06f
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        ViceAqua.copy(alpha = 0.38f * reveal),
                        Color.White.copy(alpha = 0.82f * reveal),
                        ViceHotPink.copy(alpha = 0.45f * reveal),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(0f, flareY - 4f),
                size = Size(w, 8f),
                blendMode = BlendMode.Plus
            )

            // Swaying coastal palm-tree silhouettes on left & right edges
            val sway = sin(elapsed * 1.4f) * 8f * motionScale
            drawPalmSilhouette(Offset(-w * 0.03f, h * 0.98f), h * 0.44f, 0.34f, sway, ComicInk.copy(alpha = 0.92f))
            drawPalmSilhouette(Offset(w * 1.03f, h * 0.98f), h * 0.39f, -0.36f, -sway * 0.85f, ComicInk.copy(alpha = 0.90f))
        }

        // Centered editorial cold-open title card
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (18.dp * (1f - reveal)))
                .alpha(reveal)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "PRESENTA",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 5.sp),
                color = ViceAqua
            )
            ViceGradientTitle(
                text = "METRÓPOLIS",
                style = MaterialTheme.typography.displayLarge,
                fontSize = 60.sp,
                textAlign = TextAlign.Center,
                brush = Brush.verticalGradient(listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink)),
                shadowOffset = 4.dp
            )
            Surface(
                color = ComicInk.copy(alpha = 0.65f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, ViceSunsetGold.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "150 NIVELES • EDICIÓN TITANES",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.6.sp),
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

/**
 * Beats 1–3: Full-bleed magazine poster character reveal with diagonal neon frame,
 * chromatic cut ghost, giant background numeral, custom hero atmospheric FX, and stat aura strip.
 */
@Composable
private fun ViceHeroPosterScene(
    beat: ViceIntroHeroBeat,
    progress: Float,
    localTime: Float,
    elapsed: Float,
    screenW: Float,
    motionScale: Float
) {
    val enterT = FastOutSlowInEasing.transform((progress / 0.24f).coerceIn(0f, 1f))
    val titleT = FastOutSlowInEasing.transform(((progress - 0.08f) / 0.24f).coerceIn(0f, 1f))
    val dir = if (beat.slideFromRight) 1f else -1f

    val bgScale = 1.08f + progress * 0.14f * motionScale
    val portraitPanX = beat.panSign * (progress - 0.5f) * 52f * motionScale
    val portraitZoom = 1.04f + progress * 0.11f * motionScale
    val enterOffset = (1f - enterT) * dir * screenW * 0.35f * motionScale
    val titleSlideX = (1f - titleT) * (-dir) * screenW * 0.25f * motionScale
    val chromaGhost = if (motionScale > 0.5f && localTime < 0.28f) {
        ((0.28f - localTime) / 0.28f)
    } else 0f

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Sunset-graded skyline base
        Image(
            painter = painterResource(R.drawable.img_city_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgScale
                    scaleY = bgScale
                    translationX = -portraitPanX * 0.8f
                }
        )

        // 2. Full-bleed hero artwork sliding aggressively across the frame
        Image(
            painter = painterResource(beat.hero.portraitRes),
            contentDescription = beat.hero.displayName,
            contentScale = ContentScale.Crop,
            alpha = 0.92f,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = portraitZoom
                    scaleY = portraitZoom
                    translationX = enterOffset + portraitPanX
                }
        )

        // Brief RGB chromatic split echo right on cut-in
        if (chromaGhost > 0.02f) {
            Image(
                painter = painterResource(beat.hero.portraitRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = chromaGhost * 0.34f,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = portraitZoom + 0.04f
                        scaleY = portraitZoom + 0.04f
                        translationX = enterOffset + portraitPanX + chromaGhost * 24f
                    }
            )
        }

        // 3. Vice color grade duotone vignette so text reads razor-sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xAA0B0318),
                        0.30f to beat.gradeTop.copy(alpha = 0.14f),
                        0.60f to beat.gradeMid.copy(alpha = 0.28f),
                        0.82f to Color(0xD90A0318),
                        1.0f to Color(0xF505020C)
                    )
                )
        )

        // 4. Giant translucent poster numeral bleeding across upper-right/left
        Text(
            text = beat.indexStamp,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 188.sp, lineHeight = 160.sp),
            color = Color.White.copy(alpha = 0.12f),
            modifier = Modifier
                .align(if (beat.slideFromRight) Alignment.TopStart else Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 56.dp)
                .graphicsLayer {
                    translationX = -portraitPanX * 1.4f
                }
        )

        // 5. Diagonal glowing neon slash + hero-specific energy FX + palm foreground
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Diagonal neon horizon slash cutting across the lower third
            val slashPath = Path().apply {
                moveTo(-w * 0.05f, h * 0.72f)
                lineTo(w * 1.05f, h * 0.56f)
                lineTo(w * 1.05f, h * 0.578f)
                lineTo(-w * 0.05f, h * 0.738f)
                close()
            }
            drawPath(
                path = slashPath,
                brush = Brush.horizontalGradient(listOf(beat.gradeTop, Color.White, beat.gradeMid)),
                alpha = 0.72f * enterT,
                blendMode = BlendMode.Plus
            )

            // Hero signature FX
            when (beat.hero) {
                HeroType.SOLARIUS -> {
                    for (i in 0..4) {
                        val rx = ((i * 0.24f + progress * 0.15f) % 1.25f) * w - w * 0.1f
                        drawLine(
                            color = ViceSunsetGold.copy(alpha = 0.26f),
                            start = Offset(rx, h),
                            end = Offset(rx + w * 0.26f, 0f),
                            strokeWidth = 7f,
                            blendMode = BlendMode.Plus
                        )
                    }
                }
                HeroType.CENTELLA -> {
                    val bx = w * (0.20f + 0.05f * sin(elapsed * 12f))
                    val bolt = Path().apply {
                        moveTo(bx, 0f)
                        lineTo(bx + 44f, h * 0.20f)
                        lineTo(bx - 16f, h * 0.42f)
                        lineTo(bx + 58f, h * 0.64f)
                    }
                    drawPath(
                        bolt,
                        color = VoltCyan.copy(alpha = 0.65f),
                        style = Stroke(width = 7f, cap = StrokeCap.Round),
                        blendMode = BlendMode.Plus
                    )
                }
                HeroType.VORTICE -> {
                    val vc = Offset(w * 0.5f, h * 0.36f)
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(Color.Transparent, ViceHotPink, ViceMagenta, VoltCyan, Color.Transparent),
                            center = vc
                        ),
                        radius = size.minDimension * (0.36f + 0.04f * sin(elapsed * 6f)),
                        center = vc,
                        style = Stroke(width = 6f),
                        blendMode = BlendMode.Plus
                    )
                }
            }

            // Rising neon embers
            for (k in 0..16) {
                val seed = k * 17.3f
                val px = (sin(seed) * 0.5f + 0.5f) * w + sin(elapsed * 1.6f + seed) * 24f
                val py = (1f - ((progress * 0.9f + k * 0.068f) % 1f)) * h
                val r = 2.2f + (k % 3) * 2.1f
                drawCircle(
                    color = if (k % 2 == 0) beat.gradeTop.copy(alpha = 0.7f) else beat.gradeMid.copy(alpha = 0.6f),
                    radius = r,
                    center = Offset(px, py),
                    blendMode = BlendMode.Plus
                )
            }

            // Horizontal anamorphic gleam at lower edge of portrait
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, beat.gradeTop.copy(alpha = 0.48f), Color.White.copy(alpha = 0.72f), Color.Transparent)
                ),
                topLeft = Offset(0f, h * 0.66f),
                size = Size(w, 4f),
                blendMode = BlendMode.Plus
            )
        }

        // 6. Monumental GTA 6 lower-third identity lockup
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 22.dp, end = 22.dp, bottom = 92.dp)
                .offset { IntOffset(titleSlideX.roundToInt(), 0) }
                .alpha(titleT),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(listOf(beat.gradeTop, beat.gradeMid))
                        )
                )
                Text(
                    text = "${beat.indexStamp}  //  ${beat.roleStamp}",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
                    color = beat.gradeTop
                )
            }

            ViceGradientTitle(
                text = beat.hero.displayName,
                style = MaterialTheme.typography.displayLarge,
                fontSize = 68.sp,
                brush = Brush.verticalGradient(listOf(Color.White, beat.gradeTop, beat.gradeMid)),
                shadowOffset = 5.dp
            )

            Text(
                text = beat.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.2.sp),
                color = TextPrimary.copy(alpha = 0.88f)
            )

            Spacer(Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IntroStatPill("POD", "25 → 100", beat.gradeTop)
                IntroStatPill("VEL", "25 → 100", ViceAqua)
                IntroStatPill("ENE", "25 → 100", ViceHotPink)
            }
        }
    }
}

@Composable
private fun IntroStatPill(label: String, value: String, color: Color) {
    Surface(
        color = ComicInk.copy(alpha = 0.68f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            Text(value, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
        }
    }
}

/**
 * Beat 4: Iconic GTA 6 key-art triptych finale under blazing Vice Sunset wash
 * with twin palm silhouettes, sunset crest ring, and monumental TITANES logo.
 */
@Composable
private fun ViceFinaleKeyArtScene(
    progress: Float,
    elapsed: Float,
    motionScale: Float
) {
    val enterT = FastOutSlowInEasing.transform((progress / 0.25f).coerceIn(0f, 1f))
    val logoT = FastOutSlowInEasing.transform(((progress - 0.12f) / 0.28f).coerceIn(0f, 1f))
    val logoScale = 1.38f - 0.38f * logoT

    val leftPanelShape = remember {
        GenericShape { size, _ ->
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width * 0.84f, size.height)
            lineTo(0f, size.height)
            close()
        }
    }
    val rightPanelShape = remember {
        GenericShape { size, _ ->
            moveTo(size.width * 0.16f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ComicInk)) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left: Centella
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer { translationX = (1f - enterT) * -220f * motionScale }
                    .clip(leftPanelShape)
                    .background(VoltCyan)
            ) {
                Image(
                    painter = painterResource(HeroType.CENTELLA.portraitRes),
                    contentDescription = HeroType.CENTELLA.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 3.dp)
                        .graphicsLayer {
                            val s = 1.08f + progress * 0.08f * motionScale
                            scaleX = s
                            scaleY = s
                        }
                )
            }

            // Center: Solarius
            Box(
                modifier = Modifier
                    .weight(1.16f)
                    .fillMaxHeight()
                    .graphicsLayer { translationY = (1f - enterT) * -190f * motionScale }
                    .border(3.dp, ComicInk)
                    .background(ViceSunsetGold)
            ) {
                Image(
                    painter = painterResource(HeroType.SOLARIUS.portraitRes),
                    contentDescription = HeroType.SOLARIUS.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = 1.05f + progress * 0.10f * motionScale
                            scaleX = s
                            scaleY = s
                        }
                )
            }

            // Right: Vórtice
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer { translationX = (1f - enterT) * 220f * motionScale }
                    .clip(rightPanelShape)
                    .background(NovaViolet)
            ) {
                Image(
                    painter = painterResource(HeroType.VORTICE.portraitRes),
                    contentDescription = HeroType.VORTICE.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 3.dp)
                        .graphicsLayer {
                            val s = 1.08f + progress * 0.08f * motionScale
                            scaleX = s
                            scaleY = s
                        }
                )
            }
        }

        // Unified Vice Sunset color grade wash pulling all 3 heroes together
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x990A0318),
                        0.28f to ViceHotPink.copy(alpha = 0.24f),
                        0.55f to ViceCoral.copy(alpha = 0.20f),
                        0.76f to Color(0xC80B031A),
                        1.0f to Color(0xF505020C)
                    )
                )
        )

        // Glowing sunset crest ring, twin anamorphic flare, and palms
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val c = Offset(w * 0.5f, h * 0.51f)
            val pulseR = size.minDimension * (0.34f + 0.03f * sin(elapsed * 8f))

            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        ViceSunsetGold.copy(alpha = 0.48f),
                        ViceHotPink.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = pulseR * 1.9f
                ),
                radius = pulseR * 1.9f,
                center = c,
                blendMode = BlendMode.Plus
            )

            // Iconic sunset ring emblem framing TITANES
            drawCircle(
                brush = Brush.verticalGradient(
                    listOf(ViceSunsetGold, ViceCoral, ViceHotPink, ViceMagenta)
                ),
                radius = pulseR,
                center = c,
                style = Stroke(width = 6.dp.toPx()),
                alpha = 0.85f * logoT
            )

            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, ViceAqua.copy(alpha = 0.45f), Color.White.copy(alpha = 0.8f), ViceHotPink.copy(alpha = 0.45f), Color.Transparent)
                ),
                topLeft = Offset(0f, c.y - 2.5f),
                size = Size(w, 5f),
                alpha = logoT,
                blendMode = BlendMode.Plus
            )

            val sway = sin(elapsed * 1.5f) * 7f * motionScale
            drawPalmSilhouette(Offset(-w * 0.04f, h * 0.99f), h * 0.34f, 0.30f, sway, ComicInk.copy(alpha = 0.86f))
            drawPalmSilhouette(Offset(w * 1.04f, h * 0.99f), h * 0.32f, -0.32f, -sway, ComicInk.copy(alpha = 0.86f))
        }

        // Monumental GTA 6 TITANES key-art logo lockup
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 14.dp)
                .graphicsLayer {
                    scaleX = if (motionScale < 0.5f) 1f else logoScale
                    scaleY = if (motionScale < 0.5f) 1f else logoScale
                    alpha = logoT
                }
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "METRÓPOLIS • LV. 150",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 4.sp),
                color = ViceAqua
            )
            ViceGradientTitle(
                text = "TITANES",
                style = MaterialTheme.typography.displayLarge,
                fontSize = 86.sp,
                textAlign = TextAlign.Center,
                brush = Brush.verticalGradient(
                    listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink, ViceMagenta)
                ),
                shadowOffset = 6.dp
            )
            Surface(
                color = ComicInk.copy(alpha = 0.86f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(
                    1.5.dp,
                    Brush.horizontalGradient(listOf(ViceSunsetGold, ViceHotPink, ViceAqua))
                )
            ) {
                Text(
                    text = stringResource(R.string.intro_finale_subtitle),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.6.sp),
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IntroHeroTag("SOLARIUS", ViceSunsetGold)
                IntroHeroTag("CENTELLA", VoltCyan)
                IntroHeroTag("VÓRTICE", NovaMagenta)
            }
        }
    }
}

@Composable
private fun IntroHeroTag(name: String, color: Color) {
    Surface(
        color = ComicInk.copy(alpha = 0.78f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
            color = color,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

/**
 * Draws a crisp stylized coastal palm silhouette (GTA 6 Vice aesthetic) on Canvas.
 */
private fun DrawScope.drawPalmSilhouette(
    base: Offset,
    trunkHeight: Float,
    leanFactor: Float,
    swayPx: Float,
    color: Color
) {
    val crown = Offset(base.x + trunkHeight * leanFactor + swayPx, base.y - trunkHeight)
    val ctrl = Offset(base.x + trunkHeight * leanFactor * 0.35f, base.y - trunkHeight * 0.58f)

    val trunk = Path().apply {
        moveTo(base.x - 14f, base.y)
        quadraticTo(ctrl.x - 8f, ctrl.y, crown.x - 5f, crown.y)
        lineTo(crown.x + 5f, crown.y)
        quadraticTo(ctrl.x + 12f, ctrl.y, base.x + 14f, base.y)
        close()
    }
    drawPath(trunk, color = color)

    val frondAngles = listOf(-2.7f, -2.15f, -1.55f, -0.95f, -0.35f, 0.25f, 0.85f)
    val frondLen = trunkHeight * 0.48f
    frondAngles.forEachIndexed { idx, angle ->
        val len = frondLen * (0.82f + (idx % 3) * 0.14f)
        val tipX = crown.x + cos(angle.toDouble()).toFloat() * len + swayPx * 0.35f
        val tipY = crown.y + sin(angle.toDouble()).toFloat() * len * 0.72f + len * 0.26f
        val midX = (crown.x + tipX) * 0.5f
        val midY = crown.y + (tipY - crown.y) * 0.22f - 18f

        val frond = Path().apply {
            moveTo(crown.x, crown.y)
            quadraticTo(midX, midY, tipX, tipY)
            quadraticTo(midX, midY + 26f, crown.x, crown.y + 4f)
            close()
        }
        drawPath(frond, color = color)
    }
}
