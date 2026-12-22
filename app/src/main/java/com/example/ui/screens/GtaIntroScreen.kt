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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
import com.example.ui.components.ComicBadge
import com.example.ui.components.HalftoneOverlay
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoltCyan
import kotlin.math.roundToInt
import kotlin.math.sin

private const val SCENE_DURATION = 2.25f
private const val FINALE_DURATION = 2.65f
private const val TOTAL_INTRO_DURATION = SCENE_DURATION * 3f + FINALE_DURATION

private data class IntroSceneData(
    val hero: HeroType,
    val tagline: String,
    val subtitle: String,
    val bgTint: Color,
    val cardTiltDeg: Float,
    val slideFromRight: Boolean,
    val bgPanDir: Float
)

private val INTRO_SCENES = listOf(
    IntroSceneData(
        hero = HeroType.SOLARIUS,
        tagline = "GUARDIÁN SOLAR",
        subtitle = "SUPERNOVA • PLASMA DORADO",
        bgTint = SolarCrimson,
        cardTiltDeg = -3.8f,
        slideFromRight = true,
        bgPanDir = -1f
    ),
    IntroSceneData(
        hero = HeroType.CENTELLA,
        tagline = "VELOCISTA ELÉCTRICA",
        subtitle = "TORMENTA DE RAYOS • ALTA TENSIÓN",
        bgTint = VoltCyan,
        cardTiltDeg = 3.5f,
        slideFromRight = false,
        bgPanDir = 1f
    ),
    IntroSceneData(
        hero = HeroType.VORTICE,
        tagline = "MAESTRO CÓSMICO",
        subtitle = "AGUJERO NEGRO • GRAVEDAD PURA",
        bgTint = NovaViolet,
        cardTiltDeg = -2.6f,
        slideFromRight = true,
        bgPanDir = -0.8f
    )
)

@Composable
fun GtaIntroScreen(
    sfx: SoundEffects,
    voices: VoiceManager,
    reduceMotion: Boolean,
    onFinished: () -> Unit
) {
    var elapsed by remember { mutableFloatStateOf(0f) }
    var lastSceneIndex by remember { mutableIntStateOf(-1) }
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

                val sceneIdx = when {
                    elapsed < SCENE_DURATION -> 0
                    elapsed < SCENE_DURATION * 2f -> 1
                    elapsed < SCENE_DURATION * 3f -> 2
                    else -> 3
                }
                if (sceneIdx != lastSceneIndex) {
                    lastSceneIndex = sceneIdx
                    if (sceneIdx < 3) {
                        sfx.playDash()
                    } else {
                        sfx.playUnlock()
                    }
                    voices.speakIntroScene(sceneIdx)
                }
                if (elapsed >= TOTAL_INTRO_DURATION) {
                    completeIntro()
                }
            }
        }
    }

    val overallProgress = (elapsed / TOTAL_INTRO_DURATION).coerceIn(0f, 1f)
    val sceneIndex = when {
        elapsed < SCENE_DURATION -> 0
        elapsed < SCENE_DURATION * 2f -> 1
        elapsed < SCENE_DURATION * 3f -> 2
        else -> 3
    }
    val sceneLocalTime = when (sceneIndex) {
        0 -> elapsed
        1 -> elapsed - SCENE_DURATION
        2 -> elapsed - SCENE_DURATION * 2f
        else -> elapsed - SCENE_DURATION * 3f
    }
    val sceneDuration = if (sceneIndex < 3) SCENE_DURATION else FINALE_DURATION
    val sceneProgress = (sceneLocalTime / sceneDuration).coerceIn(0f, 1f)

    // Brief exit fade at the very end so entering the Hub feels seamless
    val exitFade = if (overallProgress > 0.93f) {
        ((1f - overallProgress) / 0.07f).coerceIn(0f, 1f)
    } else 1f

    // Crisp camera flash right at every GTA scene cut
    val cutFlash = if (!reduceMotion && sceneLocalTime < 0.22f) {
        ((0.22f - sceneLocalTime) / 0.22f) * 0.55f
    } else 0f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NightSkyDeep)
            .graphicsLayer { alpha = exitFade }
    ) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()
        val motionScale = if (reduceMotion) 0.18f else 1f

        if (sceneIndex < 3) {
            val scene = INTRO_SCENES[sceneIndex]
            HeroSpotlightScene(
                scene = scene,
                progress = sceneProgress,
                elapsed = elapsed,
                screenW = screenW,
                screenH = screenH,
                motionScale = motionScale
            )
        } else {
            FinaleTriptychScene(
                progress = sceneProgress,
                elapsed = elapsed,
                motionScale = motionScale
            )
        }

        // Subtle halftone texture across all scenes for authentic comic/GTA print grain
        HalftoneOverlay(modifier = Modifier.fillMaxSize().alpha(0.18f))

        // White-tinted flash overlay on scene cuts
        if (cutFlash > 0.01f) {
            val flashTint = if (sceneIndex < 3) INTRO_SCENES[sceneIndex].hero.primaryColor else SolarGold
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(flashTint.copy(alpha = cutFlash * 0.55f))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = cutFlash * 0.35f))
            )
        }

        // Top HUD: Live badge + Skip button (safe-area aware around POCO punch-hole)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = ComicInk.copy(alpha = 0.72f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.5.dp, SolarGold.copy(alpha = 0.75f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val pulse = 0.55f + 0.45f * sin(elapsed * 8f)
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(EmeraldHero.copy(alpha = pulse))
                    )
                    Text(
                        text = stringResource(R.string.intro_badge_live),
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarGold
                    )
                }
            }

            // Accessible >= 48dp touch target Skip button
            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = completeIntro)
                    .testTag("intro_skip_button"),
                color = ComicInk.copy(alpha = 0.78f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.intro_skip),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = stringResource(R.string.intro_skip),
                        tint = SolarGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Bottom GTA Loading Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val statusText = when (sceneIndex) {
                    0 -> stringResource(R.string.intro_loading_1)
                    1 -> stringResource(R.string.intro_loading_2)
                    2 -> stringResource(R.string.intro_loading_3)
                    else -> stringResource(R.string.intro_loading_4)
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${(overallProgress * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = SolarGold
                )
            }

            // Segmented GTA-style glowing progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ComicInk.copy(alpha = 0.85f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(overallProgress)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(SolarGold, VoltCyan, NovaViolet)
                            )
                        )
                )
            }

            // 4 scene dots indicating the character reel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) { i ->
                    val active = i == sceneIndex
                    val done = i < sceneIndex
                    val dotColor = when (i) {
                        0 -> SolarGold
                        1 -> VoltCyan
                        2 -> NovaViolet
                        else -> EmeraldHero
                    }
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .width(if (active) 24.dp else 8.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                when {
                                    active -> dotColor
                                    done -> dotColor.copy(alpha = 0.5f)
                                    else -> Color.White.copy(alpha = 0.25f)
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSpotlightScene(
    scene: IntroSceneData,
    progress: Float,
    elapsed: Float,
    screenW: Float,
    screenH: Float,
    motionScale: Float
) {
    val enterT = (progress / 0.24f).coerceIn(0f, 1f)
    val easedEnter = FastOutSlowInEasing.transform(enterT)

    // Opposite-direction Ken Burns parallax background
    val bgZoom = 1.12f + progress * 0.16f * motionScale
    val bgPanX = scene.bgPanDir * (progress - 0.5f) * 68f * motionScale

    // Hero card enters fast then slowly drifts opposite the background (classic GTA parallax!)
    val dirSign = if (scene.slideFromRight) 1f else -1f
    val enterSlide = (1f - easedEnter) * screenW * 0.42f * dirSign * motionScale
    val driftSlide = (progress - 0.5f) * (-56f) * dirSign * motionScale
    val heroScale = 0.96f + progress * 0.08f * motionScale

    val titleEnter = ((progress - 0.08f) / 0.22f).coerceIn(0f, 1f)
    val titleEased = FastOutSlowInEasing.transform(titleEnter)
    val titleOffsetX = (1f - titleEased) * (-dirSign) * screenW * 0.28f * motionScale

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Parallax Metropolis skyline backdrop
        Image(
            painter = painterResource(R.drawable.img_city_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgZoom
                    scaleY = bgZoom
                    translationX = bgPanX
                }
        )

        // 2. Dramatic hero color grade wash + dark comic contrast vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NightSkyDeep.copy(alpha = 0.52f),
                            scene.bgTint.copy(alpha = 0.30f),
                            NightSkyDeep.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // 3. Atmospheric Canvas: diagonal speedlines, volumetric flare, rising embers / lightning
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Volumetric back-glow behind the hero portrait
            val flareCenter = Offset(w * 0.5f + driftSlide * 0.5f, h * 0.42f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(scene.hero.primaryColor.copy(alpha = 0.52f), Color.Transparent),
                    center = flareCenter,
                    radius = size.minDimension * 0.65f
                ),
                radius = size.minDimension * 0.65f,
                center = flareCenter,
                blendMode = BlendMode.Plus
            )

            // Diagonal GTA-style graphic color slash stripe
            val slash = Path().apply {
                moveTo(-w * 0.1f, h * 0.66f)
                lineTo(w * 1.1f, h * 0.44f)
                lineTo(w * 1.1f, h * 0.58f)
                lineTo(-w * 0.1f, h * 0.80f)
                close()
            }
            drawPath(slash, color = scene.hero.primaryColor.copy(alpha = 0.24f))
            drawPath(slash, color = ComicInk.copy(alpha = 0.55f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))

            // Hero-specific atmospheric motif (sparks / lightning / cosmic vortex ring)
            when (scene.hero) {
                HeroType.VORTICE -> {
                    val vCenter = Offset(w * 0.5f, h * 0.41f)
                    val vR = size.minDimension * 0.44f
                    drawCircle(
                        color = NovaMagenta.copy(alpha = 0.35f),
                        radius = vR,
                        center = vCenter,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f),
                        blendMode = BlendMode.Plus
                    )
                }
                HeroType.CENTELLA -> {
                    val boltX = (w * 0.18f + (sin(elapsed * 9f) * 20f))
                    val p = Path().apply {
                        moveTo(boltX, 0f)
                        lineTo(boltX + 46f, h * 0.22f)
                        lineTo(boltX - 18f, h * 0.45f)
                        lineTo(boltX + 54f, h * 0.72f)
                    }
                    drawPath(
                        p,
                        color = VoltCyan.copy(alpha = 0.45f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f, cap = StrokeCap.Round),
                        blendMode = BlendMode.Plus
                    )
                }
                HeroType.SOLARIUS -> {
                    // Rising diagonal solar rays
                    for (i in 0..4) {
                        val rx = ((i * 0.26f + progress * 0.18f) % 1.2f) * w
                        drawLine(
                            color = SolarGold.copy(alpha = 0.28f),
                            start = Offset(rx, h),
                            end = Offset(rx + w * 0.22f, 0f),
                            strokeWidth = 6f,
                            blendMode = BlendMode.Plus
                        )
                    }
                }
            }

            // Floating comic sparks / embers
            for (k in 0..14) {
                val seed = k * 13.7f
                val px = ((sin(seed) * 0.5f + 0.5f) * w + sin(elapsed * 1.4f + seed) * 26f)
                val py = ((1f - ((progress * 0.85f + k * 0.08f) % 1f)) * h)
                val r = 2.5f + (k % 3) * 2.2f
                drawCircle(
                    color = scene.hero.primaryColor.copy(alpha = 0.65f),
                    radius = r,
                    center = Offset(px, py),
                    blendMode = BlendMode.Plus
                )
            }
        }

        // 4. Tilted thick-inked GTA character card (parallax foreground layer)
        val density = LocalDensity.current.density
        val cardW = (screenW * 0.72f).coerceAtMost(screenH * 0.48f)
        val cardH = cardW * 1.26f
        val cardWDp = (cardW / density).dp
        val cardHDp = (cardH / density).dp
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset {
                    IntOffset(
                        (enterSlide + driftSlide).roundToInt(),
                        (-screenH * 0.06f).roundToInt()
                    )
                }
                .graphicsLayer {
                    rotationZ = scene.cardTiltDeg
                    scaleX = heroScale
                    scaleY = heroScale
                }
        ) {
            // Hard black GTA/comic drop shadow
            Box(
                modifier = Modifier
                    .size(width = cardWDp, height = cardHDp)
                    .offset(x = 12.dp, y = 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ComicInk)
            )
            Box(
                modifier = Modifier
                    .size(width = cardWDp, height = cardHDp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(5.dp, ComicInk, RoundedCornerShape(14.dp))
                    .border(2.5.dp, scene.hero.primaryColor, RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(scene.hero.portraitRes),
                    contentDescription = scene.hero.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1.06f + progress * 0.06f * motionScale)
                )
                // Bottom gradient rim inside frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.32f)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ComicInk.copy(alpha = 0.85f))
                            )
                        )
                )
                // Character index stamp (01 / 02 / 03)
                val num = when (scene.hero) {
                    HeroType.SOLARIUS -> "01"
                    HeroType.CENTELLA -> "02"
                    HeroType.VORTICE -> "03"
                }
                Text(
                    text = num,
                    style = MaterialTheme.typography.displayMedium,
                    color = scene.hero.primaryColor,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // 5. Bold slamming hero name & role typography near lower third
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 22.dp, end = 22.dp, bottom = 92.dp)
                .offset { IntOffset(titleOffsetX.roundToInt(), 0) }
                .alpha(titleEased),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ComicBadge(
                text = scene.tagline,
                backgroundColor = scene.hero.primaryColor,
                contentColor = ComicInk
            )
            Box {
                // Hard comic ink shadow behind Bangers title
                Text(
                    text = scene.hero.displayName,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 62.sp, lineHeight = 62.sp),
                    color = ComicInk,
                    modifier = Modifier.offset(4.dp, 4.dp)
                )
                Text(
                    text = scene.hero.displayName,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 62.sp, lineHeight = 62.sp),
                    color = Color.White
                )
            }
            Text(
                text = scene.subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = scene.hero.primaryColor
            )
        }
    }
}

@Composable
private fun FinaleTriptychScene(
    progress: Float,
    elapsed: Float,
    motionScale: Float
) {
    val enterT = FastOutSlowInEasing.transform((progress / 0.25f).coerceIn(0f, 1f))
    val logoT = FastOutSlowInEasing.transform(((progress - 0.14f) / 0.26f).coerceIn(0f, 1f))
    val logoScale = 1.45f - 0.45f * logoT

    // Skewed comic panel shapes so all 3 heroes form a dynamic GTA V split-screen wall
    val leftPanelShape = remember {
        GenericShape { size, _ ->
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width * 0.86f, size.height)
            lineTo(0f, size.height)
            close()
        }
    }
    val rightPanelShape = remember {
        GenericShape { size, _ ->
            moveTo(size.width * 0.14f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ComicInk)) {
        // 3 full-height hero panels bursting in from left, top, and right
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // Left: Centella
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = (1f - enterT) * -220f * motionScale
                    }
                    .clip(leftPanelShape)
                    .background(VoltCyan)
            ) {
                Image(
                    painter = painterResource(HeroType.CENTELLA.portraitRes),
                    contentDescription = HeroType.CENTELLA.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 4.dp)
                        .scale(1.08f + progress * 0.08f * motionScale)
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(VoltCyan.copy(alpha = 0.18f))
                )
            }

            // Center: Solarius (hero leader)
            Box(
                modifier = Modifier
                    .weight(1.12f)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationY = (1f - enterT) * -180f * motionScale
                    }
                    .border(4.dp, ComicInk)
                    .background(SolarGold)
            ) {
                Image(
                    painter = painterResource(HeroType.SOLARIUS.portraitRes),
                    contentDescription = HeroType.SOLARIUS.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1.04f + progress * 0.10f * motionScale)
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(SolarGold.copy(alpha = 0.14f))
                )
            }

            // Right: Vórtice
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = (1f - enterT) * 220f * motionScale
                    }
                    .clip(rightPanelShape)
                    .background(NovaViolet)
            ) {
                Image(
                    painter = painterResource(HeroType.VORTICE.portraitRes),
                    contentDescription = HeroType.VORTICE.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 4.dp)
                        .scale(1.08f + progress * 0.08f * motionScale)
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(NovaViolet.copy(alpha = 0.20f))
                )
            }
        }

        // Dramatic bottom & center gradient so the TITANES logo pops hard
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NightSkyDeep.copy(alpha = 0.35f),
                            NightSkyDeep.copy(alpha = 0.18f),
                            NightSkyDeep.copy(alpha = 0.72f),
                            NightSkyDeep.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        // Glowing golden energy sweep behind logo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width * 0.5f, size.height * 0.54f)
            val pulseR = size.minDimension * (0.48f + 0.06f * sin(elapsed * 10f))
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(SolarGold.copy(alpha = 0.45f), Color.Transparent),
                    center = c,
                    radius = pulseR
                ),
                radius = pulseR,
                center = c,
                blendMode = BlendMode.Plus
            )
        }

        // Slammed GTA-style TITANES group emblem
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 26.dp)
                .graphicsLayer {
                    scaleX = if (motionScale < 0.5f) 1f else logoScale
                    scaleY = if (motionScale < 0.5f) 1f else logoScale
                    alpha = logoT
                }
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                Text(
                    text = "TITANES",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 84.sp, lineHeight = 82.sp),
                    color = ComicInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.offset(6.dp, 6.dp)
                )
                Text(
                    text = "TITANES",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 84.sp, lineHeight = 82.sp),
                    color = SolarGold,
                    textAlign = TextAlign.Center
                )
            }
            Surface(
                color = ComicInk.copy(alpha = 0.9f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(2.dp, SolarGold)
            ) {
                Text(
                    text = stringResource(R.string.intro_finale_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ComicBadge("SOLARIUS", SolarGold, ComicInk)
                ComicBadge("CENTELLA", VoltCyan, ComicInk)
                ComicBadge("VÓRTICE", NovaMagenta, TextPrimary)
            }
        }
    }
}
