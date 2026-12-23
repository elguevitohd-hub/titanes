package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.audio.SoundEffects
import com.example.game.audio.VoiceManager
import com.example.game.engine.GameEngine
import com.example.game.model.EnemyKind
import com.example.game.model.GamePlayPhase
import com.example.game.model.MissionDefinition
import com.example.game.model.MissionResult
import com.example.game.model.MissionStory
import com.example.game.model.MissionStoryCatalog
import com.example.game.model.ObjectiveType
import com.example.game.model.PlayerProgress
import com.example.game.model.PowerId
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.Hero3DViewer
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.ComicInk
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NightSkyBase
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltCyan
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameScreen(
    mission: MissionDefinition,
    runAttempt: Int,
    progress: PlayerProgress,
    sfx: SoundEffects,
    voices: VoiceManager,
    lastResult: MissionResult?,
    isAppPaused: Boolean = false,
    onMissionFinished: (victory: Boolean, score: Int, enemiesDefeated: Int, maxCombo: Int) -> Unit,
    onReplay: () -> Unit,
    onExitToCity: () -> Unit,
    onOpenPowers: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val hero = progress.selectedHero
    val currentHapticsEnabled by rememberUpdatedState(progress.hapticsEnabled)
    val unlockedPowers = remember(progress.unlockedPowerIds) {
        progress.unlockedPowerIds.mapNotNull { PowerId.fromId(it) }.toSet()
    }

    val heroPowerUp = progress.powerUpgradeFor(hero)
    val heroSpeedUp = progress.speedUpgradeFor(hero)
    val heroEnergyUp = progress.energyUpgradeFor(hero)
    val equippedOutfit = remember(hero.id, progress.equippedOutfits) {
        progress.equippedOutfitFor(hero)
    }

    val engine = remember(mission.id, runAttempt, hero.id, unlockedPowers, progress.level, heroPowerUp, heroSpeedUp, heroEnergyUp) {
        GameEngine(
            mission = mission,
            hero = hero,
            unlockedPowers = unlockedPowers,
            heroLevel = progress.level,
            heroPowerUpgrades = heroPowerUp,
            heroSpeedUpgrades = heroSpeedUp,
            heroEnergyUpgrades = heroEnergyUp,
            onShoot = { sfx.playShoot(hero.id) },
            onHit = { sfx.playHit() },
            onExplosion = { sfx.playExplosion() },
            onPickup = { sfx.playPickup() },
            onDash = {
                sfx.playDash()
                voices.speakHeroDash(hero)
            },
            onSuper = {
                sfx.playSuper()
                voices.speakHeroSuper(hero)
            },
            onHurt = {
                sfx.playHurt()
                voices.speakHeroHurt(hero)
            },
            onVibrateHeavy = {
                if (currentHapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onVibrateLight = {
                if (currentHapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            onBossSpawn = { villain ->
                voices.speakVillainEntrance(villain)
            }
        )
    }

    val missionStory = remember(mission.id, hero.id) { MissionStoryCatalog.storyFor(mission, hero) }
    var showingStory by remember(engine) { mutableStateOf(true) }
    var snapshot by remember(engine) { mutableStateOf(engine.snapshot()) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var reportedFinish by remember(engine) { mutableStateOf(false) }
    var liveFps by remember(progress.targetFps) { mutableIntStateOf(progress.targetFps) }

    // Real-time game loop honoring selected FPS limit (30 / 60 / MAX) and app lifecycle
    LaunchedEffect(engine, progress.targetFps, showingStory, isAppPaused) {
        val minFrameNanos = when (progress.targetFps) {
            30 -> 32_000_000L
            60 -> 15_500_000L
            else -> 0L
        }
        var lastNanos = 0L
        var fpsWindowStart = 0L
        var framesInWindow = 0
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    fpsWindowStart = nanos
                    return@withFrameNanos
                }
                if (minFrameNanos > 0L && (nanos - lastNanos) < minFrameNanos) {
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                if (isAppPaused) {
                    return@withFrameNanos
                }
                framesInWindow++
                val windowElapsed = nanos - fpsWindowStart
                if (windowElapsed >= 500_000_000L) {
                    liveFps = (framesInWindow / (windowElapsed / 1_000_000_000f)).roundToInt()
                    framesInWindow = 0
                    fpsWindowStart = nanos
                }
                animTime += dt
                if (!showingStory) {
                    val next = engine.step(dt)
                    snapshot = next
                    if (!reportedFinish && (next.phase == GamePlayPhase.VICTORY || next.phase == GamePlayPhase.DEFEAT)) {
                        reportedFinish = true
                        onMissionFinished(
                            next.phase == GamePlayPhase.VICTORY,
                            next.score,
                            next.enemiesDefeated,
                            next.maxCombo
                        )
                    }
                }
            }
        }
    }

    BackHandler {
        if (showingStory) {
            voices.stop()
            showingStory = false
            return@BackHandler
        }
        when (snapshot.phase) {
            GamePlayPhase.ACTIVE -> {
                engine.triggerPause(true)
                snapshot = engine.snapshot()
            }
            GamePlayPhase.PAUSED -> {
                engine.triggerPause(false)
                snapshot = engine.snapshot()
            }
            else -> onExitToCity()
        }
    }

    val shakeScale = if (progress.reduceMotion) 0f else 1f
    val shakeX = if (snapshot.screenShake > 0f) sin(animTime * 90f) * snapshot.screenShake * 14f * shakeScale else 0f
    val shakeY = if (snapshot.screenShake > 0f) sin(animTime * 110f + 1.2f) * snapshot.screenShake * 10f * shakeScale else 0f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NightSkyBase)
    ) {
        val arenaW = constraints.maxWidth.toFloat()
        val arenaH = constraints.maxHeight.toFloat()

        // Full-bleed live gameplay layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shakeX.roundToInt(), shakeY.roundToInt()) }
                .pointerInput(engine, showingStory) {
                    if (showingStory) return@pointerInput
                    detectDragGestures(
                        onDragStart = { offset ->
                            engine.setDragTarget(offset.x / arenaW, (offset.y / arenaH) - 0.06f)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            engine.setDragTarget(change.position.x / arenaW, (change.position.y / arenaH) - 0.06f)
                        }
                    )
                }
        ) {
            Image(
                painter = painterResource(R.drawable.img_city_backdrop),
                contentDescription = stringResource(R.string.cd_city_backdrop),
                contentScale = ContentScale.Crop,
                alpha = 0.46f,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                NightSkyBase.copy(alpha = 0.46f),
                                NightSkyBase.copy(alpha = 0.18f),
                                NightSkyBase.copy(alpha = 0.56f)
                            )
                        )
                    )
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                renderGameWorld(
                    state = snapshot,
                    animTime = animTime,
                    quality = progress.graphicsQuality,
                    particlesEnabled = progress.particlesEnabled,
                    bloomEnabled = progress.bloomEnabled,
                    reduceMotion = progress.reduceMotion,
                    highContrast = progress.highContrast,
                    equippedOutfit = equippedOutfit
                )
            }

            // Comic Onomatopoeia Callouts
            snapshot.callouts.forEach { c ->
                val lifeFrac = (c.life / c.maxLife).coerceIn(0f, 1f)
                val popScale = if (lifeFrac > 0.8f) 1.35f - (lifeFrac - 0.8f) else 0.9f + lifeFrac * 0.25f
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (c.x * arenaW).roundToInt() - 90,
                                (c.y * arenaH).roundToInt() - 28
                            )
                        }
                        .rotate(c.rotationDeg)
                        .scale(popScale)
                ) {
                    Text(
                        text = c.text,
                        style = (if (c.isBig) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineMedium).copy(
                            color = ComicInk
                        ),
                        modifier = Modifier.offset(2.dp, 2.dp)
                    )
                    Text(
                        text = c.text,
                        style = if (c.isBig) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineMedium,
                        color = c.color.copy(alpha = lifeFrac)
                    )
                }
            }
        }

        // Top HUD (safe-area aware)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Hearts + active buffs
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (i in 0 until snapshot.player.maxHp) {
                            val full = i < snapshot.player.hp
                            Icon(
                                imageVector = if (full) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = stringResource(if (full) R.string.cd_heart_full else R.string.cd_heart_empty),
                                tint = if (full) SolarCrimson else TextMuted.copy(alpha = 0.5f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (snapshot.player.shieldActive) {
                            ComicBadge(stringResource(R.string.hud_shield), VoltCyan, ComicInk)
                        }
                        if (snapshot.player.overdriveTimer > 0f) {
                            ComicBadge(stringResource(R.string.hud_overdrive), SolarGold, ComicInk)
                        }
                    }
                    if (progress.showFpsCounter) {
                        ComicBadge(
                            text = "$liveFps FPS",
                            backgroundColor = ComicInk.copy(alpha = 0.85f),
                            contentColor = EmeraldHero
                        )
                    }
                }

                // Score, Objective & Combo
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = snapshot.score.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = SolarGold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        val objText = when (mission.objectiveType) {
                            ObjectiveType.DEFEAT_VILLAIN -> mission.villain?.displayName ?: "JEFE"
                            ObjectiveType.INTERCEPT_THIEVES -> "Robo ${snapshot.objectiveProgress}/${snapshot.objectiveTarget}"
                            ObjectiveType.DESTROY_CORES -> "Núcleos ${snapshot.objectiveProgress}/${snapshot.objectiveTarget}"
                            ObjectiveType.PROTECT_CIVILIANS -> "Escolta ${snapshot.objectiveProgress}/${snapshot.objectiveTarget}"
                            ObjectiveType.DEFEAT_WAVE -> "Patrulla ${snapshot.objectiveProgress}/${snapshot.objectiveTarget}"
                        }
                        ComicBadge(objText, SurfaceCard.copy(alpha = 0.9f), TextPrimary)
                        snapshot.timeRemaining?.let { secs ->
                            ComicBadge(
                                text = stringResource(R.string.hud_timer, ceil(secs).toInt()),
                                backgroundColor = if (secs < 12f) DangerRed else AmberAlert,
                                contentColor = ComicInk
                            )
                        }
                    }
                    if (snapshot.combo >= 3) {
                        Spacer(Modifier.height(2.dp))
                        ComicBadge(
                            text = stringResource(R.string.hud_combo, 1 + (snapshot.combo / 5).coerceAtMost(4)),
                            backgroundColor = NovaViolet,
                            contentColor = TextPrimary
                        )
                    }
                }

                // Pause button (48dp touch target)
                Surface(
                    color = SurfaceCard.copy(alpha = 0.88f),
                    shape = CircleShape,
                    border = BorderStroke(2.dp, SurfaceCardBorder)
                ) {
                    IconButton(
                        onClick = {
                            engine.triggerPause(true)
                            snapshot = engine.snapshot()
                        },
                        modifier = Modifier.testTag("hud_pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = stringResource(R.string.hud_pause),
                            tint = TextPrimary
                        )
                    }
                }
            }

            // Boss Health Bar when supervillain enters
            val boss = snapshot.enemies.firstOrNull { it.kind == EnemyKind.BOSS }
            AnimatedVisibility(visible = boss != null) {
                boss?.let { b ->
                    val vt = b.villainType
                    ComicPanel(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SurfaceCard.copy(alpha = 0.94f),
                        borderColor = vt?.primaryColor ?: DangerRed,
                        shadowOffset = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = vt?.displayName?.uppercase() ?: "SUPERVILLANO",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = vt?.primaryColor ?: DangerRed
                                )
                                Text(
                                    text = vt?.abilityName ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(ComicInk)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((b.hp.toFloat() / b.maxHp).coerceIn(0f, 1f))
                                        .height(10.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(vt?.primaryColor ?: DangerRed, vt?.accentColor ?: SolarGold)
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Transient Villain / Mission Status Alert
            AnimatedVisibility(visible = snapshot.statusAlertTimer > 0f && !snapshot.statusAlert.isNullOrEmpty()) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ComicBadge(
                        text = snapshot.statusAlert ?: "",
                        backgroundColor = SolarGold,
                        contentColor = ComicInk
                    )
                }
            }
        }

        // Bottom Controls: IMPULSO (left) & SÚPER PODER (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            val dashCdFrac = (snapshot.player.dashCooldownRemaining / engine.dashMaxCooldown.coerceAtLeast(0.4f)).coerceIn(0f, 1f)
            val dashReady = snapshot.player.dashCooldownRemaining <= 0f && snapshot.player.empLockedTimer <= 0f
            ActionRadialButton(
                label = stringResource(R.string.hud_dash),
                progress = 1f - dashCdFrac,
                ready = dashReady,
                locked = snapshot.player.empLockedTimer > 0f,
                color = VoltCyan,
                icon = if (snapshot.player.empLockedTimer > 0f) Icons.Filled.Lock else Icons.Filled.Shield,
                onClick = { engine.triggerDash() },
                testTag = "hud_dash_button",
                largeControls = progress.largeControls
            )

            val energyFrac = (snapshot.player.energy / 100f).coerceIn(0f, 1f)
            val superReady = snapshot.player.energy >= 100f
            ActionRadialButton(
                label = if (superReady) stringResource(R.string.hud_super_ready) else "${snapshot.player.energy.toInt()}%",
                progress = energyFrac,
                ready = superReady,
                locked = false,
                color = equippedOutfit.primaryColor,
                icon = Icons.Filled.Bolt,
                onClick = { engine.triggerSuper() },
                testTag = "hud_super_button",
                isBig = true,
                largeControls = progress.largeControls
            )
        }

        // Pause Overlay
        if (snapshot.phase == GamePlayPhase.PAUSED) {
            PauseOverlay(
                progress = progress,
                onResume = {
                    engine.triggerPause(false)
                    snapshot = engine.snapshot()
                },
                onRestart = onReplay,
                onOpenSettings = onOpenSettings,
                onExit = onExitToCity,
                onToggleSound = onToggleSound,
                onToggleHaptics = onToggleHaptics
            )
        }

        // Pre-battle Hero vs Villain Story Overlay
        if (showingStory) {
            MissionStoryOverlay(
                missionTitle = mission.title,
                hero = hero,
                story = missionStory,
                voices = voices,
                equippedOutfit = equippedOutfit,
                onStartBattle = { showingStory = false }
            )
        }

        // Result Overlay (Victory / Defeat)
        if ((snapshot.phase == GamePlayPhase.VICTORY || snapshot.phase == GamePlayPhase.DEFEAT) && lastResult != null) {
            ResultOverlay(
                result = lastResult,
                story = missionStory,
                equippedOutfit = equippedOutfit,
                onReplay = onReplay,
                onGoCity = onExitToCity,
                onGoPowers = onOpenPowers
            )
        }
    }
}

@Composable
private fun ActionRadialButton(
    label: String,
    progress: Float,
    ready: Boolean,
    locked: Boolean,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    isBig: Boolean = false,
    largeControls: Boolean = false
) {
    val sizeDp = (if (isBig) 80.dp else 70.dp) + (if (largeControls) 16.dp else 0.dp)
    val pulse = rememberInfiniteTransition(label = "btn_pulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (ready && isBig) 1.09f else 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .scale(scale)
                .clip(CircleShape)
                .background(if (ready) color.copy(alpha = 0.92f) else SurfaceCard.copy(alpha = 0.85f))
                .clickable(enabled = ready && !locked, onClick = onClick)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (ready) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(color.copy(alpha = if (isBig) 0.55f else 0.35f), Color.Transparent)
                        ),
                        radius = size.maxDimension * 0.72f,
                        blendMode = androidx.compose.ui.graphics.BlendMode.Plus
                    )
                }
                drawCircle(color = ComicInk, style = Stroke(width = 4.dp.toPx()))
                drawArc(
                    color = if (locked) DangerRed else color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (ready) ComicInk else if (locked) DangerRed else color,
                modifier = Modifier.size(if (isBig) 34.dp else 28.dp)
            )
        }
        Surface(
            color = ComicInk.copy(alpha = 0.82f),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (ready) color else TextSecondary,
                    fontWeight = FontWeight.ExtraBold
                ),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun PauseOverlay(
    progress: PlayerProgress,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onExit: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ComicInk.copy(alpha = 0.72f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        ComicPanel(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SurfaceCard,
            borderColor = SolarGold,
            borderWidth = 3.dp,
            shadowOffset = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.pause_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = SolarGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier.clickable(onClick = onToggleSound),
                        color = if (progress.soundEnabled) EmeraldHero.copy(alpha = 0.2f) else ComicInk,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, if (progress.soundEnabled) EmeraldHero else TextMuted)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                if (progress.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                                null,
                                tint = if (progress.soundEnabled) EmeraldHero else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(stringResource(R.string.toggle_sound), style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                    Surface(
                        modifier = Modifier.clickable(onClick = onToggleHaptics),
                        color = if (progress.hapticsEnabled) EmeraldHero.copy(alpha = 0.2f) else ComicInk,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, if (progress.hapticsEnabled) EmeraldHero else TextMuted)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Filled.Vibration,
                                null,
                                tint = if (progress.hapticsEnabled) EmeraldHero else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(stringResource(R.string.toggle_haptics), style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                }
                ComicButton(stringResource(R.string.pause_resume), onResume, Modifier.fillMaxWidth(), SolarGold, ComicInk, testTag = "pause_resume_button")
                ComicButton(stringResource(R.string.pause_settings), onOpenSettings, Modifier.fillMaxWidth(), EmeraldHero, ComicInk, testTag = "pause_settings_button")
                ComicButton(stringResource(R.string.pause_restart), onRestart, Modifier.fillMaxWidth(), VoltCyan, ComicInk, testTag = "pause_restart_button")
                ComicButton(stringResource(R.string.pause_menu), onExit, Modifier.fillMaxWidth(), SurfaceCard, TextPrimary, testTag = "pause_exit_button")
            }
        }
    }
}

@Composable
private fun ResultOverlay(
    result: MissionResult,
    story: MissionStory,
    equippedOutfit: com.example.game.model.HeroOutfit,
    onReplay: () -> Unit,
    onGoCity: () -> Unit,
    onGoPowers: () -> Unit
) {
    val accent = if (result.victory) EmeraldHero else DangerRed
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ComicInk.copy(alpha = 0.78f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        ComicPanel(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SurfaceCard,
            borderColor = accent,
            borderWidth = 3.dp,
            shadowOffset = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(if (result.victory) R.string.result_victory else R.string.result_defeat),
                    style = MaterialTheme.typography.displayMedium,
                    color = accent
                )
                if (result.isNewRecord) {
                    ComicBadge(stringResource(R.string.result_new_record), SolarGold, ComicInk)
                }

                Hero3DViewer(
                    hero = result.hero,
                    outfit = equippedOutfit,
                    autoRotate = true,
                    allowDragRotate = true,
                    showPedestal = true,
                    cornerRadius = 16.dp,
                    borderWidth = 2.5.dp,
                    contentDescriptionText = stringResource(R.string.cd_hero_portrait, result.hero.displayName),
                    modifier = Modifier.size(96.dp)
                )

                val epilogue = if (result.victory) story.victoryLine else story.defeatLine
                Surface(
                    color = ComicInk.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, epilogue.accentColor.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = epilogue.speakerName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = epilogue.accentColor
                        )
                        Text(
                            text = "“${epilogue.text}”",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ComicBadge(
                        text = stringResource(R.string.result_xp_earned, result.xpEarned),
                        backgroundColor = NovaViolet,
                        contentColor = TextPrimary
                    )
                    if (result.tokensEarned > 0) {
                        ComicBadge(
                            text = stringResource(R.string.result_tokens_earned, result.tokensEarned),
                            backgroundColor = SolarGold,
                            contentColor = ComicInk
                        )
                    }
                }

                if (result.leveledUp) {
                    Surface(
                        color = SolarGold.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, SolarGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.result_level_up, result.newLevel),
                                style = MaterialTheme.typography.headlineMedium,
                                color = SolarGold
                            )
                            Text(
                                text = stringResource(R.string.result_power_point),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldHero
                            )
                            Text(
                                text = stringResource(R.string.result_stats_up),
                                style = MaterialTheme.typography.labelSmall,
                                color = VoltCyan
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResultStatTile(stringResource(R.string.result_score), result.score.toString(), SolarGold, Modifier.weight(1f))
                    ResultStatTile(stringResource(R.string.result_enemies), result.enemiesDefeated.toString(), VoltCyan, Modifier.weight(1f))
                    ResultStatTile(stringResource(R.string.result_combo), "x${1 + (result.maxCombo / 5).coerceAtMost(4)}", NovaViolet, Modifier.weight(1f))
                }

                ComicButton(
                    text = stringResource(R.string.result_city),
                    onClick = onGoCity,
                    containerColor = accent,
                    contentColor = ComicInk,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "result_city_button"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ComicButton(
                        text = stringResource(R.string.result_replay),
                        onClick = onReplay,
                        containerColor = VoltCyan,
                        contentColor = ComicInk,
                        height = 44.dp,
                        modifier = Modifier.weight(1f),
                        testTag = "result_replay_button"
                    )
                    if (result.newPowerPoints > 0 || result.leveledUp || result.tokensEarned > 0) {
                        ComicButton(
                            text = stringResource(R.string.result_powers),
                            onClick = onGoPowers,
                            containerColor = SolarGold,
                            contentColor = ComicInk,
                            height = 44.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "result_powers_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = ComicInk.copy(alpha = 0.6f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, color.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
