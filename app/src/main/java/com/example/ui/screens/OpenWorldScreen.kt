package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.audio.SoundEffects
import com.example.game.audio.VoiceManager
import com.example.game.engine.OpenWorldEngine
import com.example.game.model.GameCatalog
import com.example.game.model.MissionDefinition
import com.example.game.model.MissionType
import com.example.game.model.PlayerProgress
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltCyan
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun OpenWorldScreen(
    progress: PlayerProgress,
    sideMissions: List<MissionDefinition>,
    collectedOrbIds: Set<Int>,
    lastPlayerPos: Pair<Float, Float>?,
    sfx: SoundEffects,
    voices: VoiceManager,
    isPaused: Boolean = false,
    onExitToHub: (Pair<Float, Float>) -> Unit,
    onEnterMission: (MissionDefinition, Pair<Float, Float>) -> Unit,
    onOpenSettings: () -> Unit,
    onOrbCollected: (orbId: Int, xpGain: Int) -> Unit,
    onDroneDefeated: (xpGain: Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val currentHapticsEnabled by rememberUpdatedState(progress.hapticsEnabled)
    val hero = progress.selectedHero
    val activeMain = remember(progress.completedMainIds, progress.level) {
        GameCatalog.nextRecommendedMission(progress.completedMainIds, progress.level)
    }
    val worldMissions = remember(activeMain.id, sideMissions) {
        listOf(activeMain) + sideMissions
            .filter { it.district != activeMain.district }
            .distinctBy { it.district }
            .take(4)
    }

    val heroPowerUp = progress.powerUpgradeFor(hero)
    val heroSpeedUp = progress.speedUpgradeFor(hero)
    val heroEnergyUp = progress.energyUpgradeFor(hero)
    val equippedOutfit = remember(hero.id, progress.equippedOutfits) {
        progress.equippedOutfitFor(hero)
    }
    val engine = remember(hero.id, worldMissions, progress.level, heroPowerUp, heroSpeedUp, heroEnergyUp) {
        OpenWorldEngine(
            hero = hero,
            missions = worldMissions,
            heroLevel = progress.level,
            heroPowerUpgrades = heroPowerUp,
            heroSpeedUpgrades = heroSpeedUp,
            heroEnergyUpgrades = heroEnergyUp,
            initialOrbsCollected = collectedOrbIds,
            initialPlayerPos = lastPlayerPos,
            onOrbCollected = { id, xp ->
                if (currentHapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOrbCollected(id, xp)
            },
            onDroneDefeated = onDroneDefeated,
            onShoot = { sfx.playShoot(hero.id) },
            onExplosion = { sfx.playExplosion() },
            onPickup = { sfx.playPickup() },
            onDash = {
                sfx.playDash()
                voices.speakHeroDash(hero)
                if (currentHapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            onSuper = {
                sfx.playSuper()
                voices.speakHeroSuper(hero)
                if (currentHapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onHurt = {
                sfx.playHurt()
                voices.speakHeroHurt(hero)
                if (currentHapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        )
    }

    var snapshot by remember(engine) { mutableStateOf(engine.snapshot()) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var liveFps by remember(progress.targetFps) { mutableIntStateOf(progress.targetFps) }

    LaunchedEffect(engine, isPaused) {
        if (isPaused) {
            engine.setJoystick(null, null)
            snapshot = engine.snapshot()
        }
    }

    LaunchedEffect(engine, progress.targetFps, isPaused) {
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
                if (isPaused) {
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
                snapshot = engine.step(dt)
            }
        }
    }

    BackHandler {
        onExitToHub(snapshot.player.x to snapshot.player.y)
    }

    val shakeScale = if (progress.reduceMotion) 0f else 1f
    val shakeX = if (snapshot.screenShake > 0f) sin(animTime * 88f) * snapshot.screenShake * 12f * shakeScale else 0f
    val shakeY = if (snapshot.screenShake > 0f) sin(animTime * 112f) * snapshot.screenShake * 9f * shakeScale else 0f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NightSkyDeep)
    ) {
        val viewW = constraints.maxWidth.toFloat()
        val viewH = constraints.maxHeight.toFloat()

        // Full-bleed explorable 3D Small-City Canvas with floating virtual joystick
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shakeX.roundToInt(), shakeY.roundToInt()) }
                .pointerInput(engine, isPaused) {
                    if (isPaused) return@pointerInput
                    detectDragGestures(
                        onDragStart = { start ->
                            engine.setJoystick(start.x to start.y, start.x to start.y)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val origin = engine.currentJoystickOrigin() ?: (change.position.x to change.position.y)
                            engine.setJoystick(origin, change.position.x to change.position.y)
                        },
                        onDragEnd = { engine.setJoystick(null, null) },
                        onDragCancel = { engine.setJoystick(null, null) }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                renderOpenWorld(
                    state = snapshot,
                    animTime = animTime,
                    quality = progress.graphicsQuality,
                    particlesEnabled = progress.particlesEnabled,
                    bloomEnabled = progress.bloomEnabled,
                    equippedOutfit = equippedOutfit
                )
            }

            // World-space floating comic callouts projected through the exact 3D camera
            snapshot.callouts.forEach { c ->
                val screenPos = projectOpenWorldPoint(snapshot, c.x, c.y, c.z, viewW, viewH) ?: return@forEach
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset { IntOffset((screenPos.x - 42f).roundToInt(), (screenPos.y - 16f).roundToInt()) }
                ) {
                    Text(
                        text = c.text,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ComicInk,
                        modifier = Modifier.offset(2.dp, 2.dp)
                    )
                    Text(
                        text = c.text,
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.color.copy(alpha = (c.life / c.maxLife).coerceIn(0f, 1f))
                    )
                }
            }
        }

        // Top HUD: Back, Current District, Orbs Counter, Live Corner Minimap
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = SurfaceCard.copy(alpha = 0.9f),
                        shape = CircleShape,
                        border = BorderStroke(2.dp, SurfaceCardBorder)
                    ) {
                        IconButton(
                            onClick = { onExitToHub(snapshot.player.x to snapshot.player.y) },
                            modifier = Modifier.testTag("open_world_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.open_world_back),
                                tint = TextPrimary
                            )
                        }
                    }

                    Surface(
                        color = SurfaceCard.copy(alpha = 0.9f),
                        shape = CircleShape,
                        border = BorderStroke(2.dp, SurfaceCardBorder)
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("open_world_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.settings_open),
                                tint = SolarGold
                            )
                        }
                    }

                    Surface(
                        color = SurfaceCard.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, snapshot.currentDistrict.color)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = snapshot.currentDistrict.color,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = snapshot.currentDistrict.displayName.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "NV. ${progress.level} • ${hero.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = snapshot.currentDistrict.color
                                )
                            }
                        }
                    }
                }

                // Orbs & Patrol XP pill + optional FPS counter
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = ComicInk.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldHero.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Diamond, null, tint = EmeraldHero, modifier = Modifier.size(15.dp))
                            Text(
                                text = stringResource(
                                    R.string.open_world_orbs,
                                    snapshot.orbsCollectedCount,
                                    snapshot.orbsTotalCount
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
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
            }

            // Live Radar Minimap + 3D Camera Orbit Controls
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        renderOpenWorldMinimap(snapshot)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = SurfaceCard.copy(alpha = 0.9f),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, VoltCyan.copy(alpha = 0.7f))
                    ) {
                        IconButton(
                            onClick = { engine.rotateCamera(-0.7854f) },
                            modifier = Modifier.testTag("open_world_rotate_left")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RotateLeft,
                                contentDescription = stringResource(R.string.open_world_rotate_left),
                                tint = VoltCyan
                            )
                        }
                    }
                    Surface(
                        color = SurfaceCard.copy(alpha = 0.9f),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, VoltCyan.copy(alpha = 0.7f))
                    ) {
                        IconButton(
                            onClick = { engine.rotateCamera(0.7854f) },
                            modifier = Modifier.testTag("open_world_rotate_right")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RotateRight,
                                contentDescription = stringResource(R.string.open_world_rotate_right),
                                tint = VoltCyan
                            )
                        }
                    }
                }
            }
        }

        // Bottom Controls + Proximity Mission Dispatch Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Slides up smoothly whenever the player flies inside a crime / mission beacon!
            AnimatedVisibility(
                visible = snapshot.nearbyBeacon != null,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                snapshot.nearbyBeacon?.let { beacon ->
                    val m = beacon.mission
                    val isMain = m.type == MissionType.MAIN
                    ComicPanel(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SurfaceCard.copy(alpha = 0.96f),
                        borderColor = beacon.color,
                        borderWidth = 2.dp,
                        shadowOffset = 4.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ComicBadge(
                                        text = stringResource(if (isMain) R.string.mission_badge_main else R.string.mission_badge_side),
                                        backgroundColor = beacon.color,
                                        contentColor = ComicInk
                                    )
                                    ComicBadge(
                                        text = stringResource(R.string.mission_reward_xp, m.xpReward),
                                        backgroundColor = NovaViolet,
                                        contentColor = TextPrimary
                                    )
                                }
                                Text(
                                    text = m.title.uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                            }
                            ComicButton(
                                text = stringResource(R.string.open_world_enter),
                                onClick = { onEnterMission(m, snapshot.player.x to snapshot.player.y) },
                                containerColor = beacon.color,
                                contentColor = ComicInk,
                                height = 46.dp,
                                modifier = Modifier.width(120.dp),
                                testTag = "enter_beacon_mission_button"
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Surface(
                    color = ComicInk.copy(alpha = 0.68f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VoltCyan.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = stringResource(R.string.open_world_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                    val boostReady = snapshot.player.boostCooldown <= 0f
                    val boostMaxCd = (hero.scaledStats(progress.level, heroPowerUp, heroSpeedUp, heroEnergyUp).dashCooldown * 0.65f).coerceAtLeast(0.5f)
                    val boostProg = 1f - (snapshot.player.boostCooldown / boostMaxCd).coerceIn(0f, 1f)
                    WorldActionButton(
                        label = stringResource(R.string.open_world_boost),
                        progress = boostProg,
                        ready = boostReady,
                        color = VoltCyan,
                        icon = Icons.Filled.FlashOn,
                        onClick = { engine.triggerBoost() },
                        testTag = "open_world_boost_button",
                        largeControls = progress.largeControls
                    )

                    val superReady = snapshot.player.energy >= 100f
                    WorldActionButton(
                        label = if (superReady) stringResource(R.string.hud_super_ready) else "${snapshot.player.energy.toInt()}%",
                        progress = (snapshot.player.energy / 100f).coerceIn(0f, 1f),
                        ready = superReady,
                        color = hero.primaryColor,
                        icon = Icons.Filled.Bolt,
                        onClick = { engine.triggerSuper() },
                        testTag = "open_world_super_button",
                        largeControls = progress.largeControls
                    )
                }
            }
        }
    }
}

@Composable
private fun WorldActionButton(
    label: String,
    progress: Float,
    ready: Boolean,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    largeControls: Boolean = false
) {
    val sizeDp = if (largeControls) 82.dp else 66.dp
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .clip(CircleShape)
                .background(if (ready) color.copy(alpha = 0.92f) else SurfaceCard.copy(alpha = 0.86f))
                .clickable(enabled = ready, onClick = onClick)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (ready) {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(color.copy(alpha = 0.45f), Color.Transparent)),
                        radius = size.maxDimension * 0.72f,
                        blendMode = BlendMode.Plus
                    )
                }
                drawCircle(color = ComicInk, style = Stroke(width = 3.5.dp.toPx()))
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Icon(icon, contentDescription = label, tint = if (ready) ComicInk else color, modifier = Modifier.size(28.dp))
        }
        Surface(color = ComicInk.copy(alpha = 0.8f), shape = RoundedCornerShape(6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (ready) color else TextSecondary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
