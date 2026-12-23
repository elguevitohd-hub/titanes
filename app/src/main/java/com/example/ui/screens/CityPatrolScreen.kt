package com.example.ui.screens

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.GameCatalog
import com.example.game.model.MissionDefinition
import com.example.game.model.MissionType
import com.example.game.model.PlayerProgress
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.Hero3DViewer
import com.example.ui.components.ViceGradientTitle
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NightSkyBase
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceAqua
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceSunsetGold
import com.example.ui.theme.VoltCyan
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun CityPatrolScreen(
    progress: PlayerProgress,
    sideMissions: List<MissionDefinition>,
    selectedMission: MissionDefinition,
    onSelectMission: (MissionDefinition) -> Unit,
    onLaunchMission: (MissionDefinition) -> Unit,
    onEnterOpenWorld: () -> Unit,
    onOpenPowers: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMain = GameCatalog.nextRecommendedMission(progress.completedMainIds, progress.level)
    val pins = listOf(activeMain) + sideMissions
        .filter { it.district != activeMain.district }
        .distinctBy { it.district }
        .take(4)

    val pulseTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse_ring"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // GTA 6 Vice-Dusk Masthead with gradient title & sleek glass action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                ViceGradientTitle(
                    text = stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.displayMedium,
                    fontSize = 38.sp,
                    brush = Brush.verticalGradient(listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink)),
                    shadowOffset = 3.dp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(2.dp)
                            .background(Brush.horizontalGradient(listOf(ViceAqua, ViceHotPink)))
                    )
                    Text(
                        text = stringResource(R.string.menu_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.8.sp),
                        color = ViceAqua
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = SurfaceCard.copy(alpha = 0.72f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("toggle_sound_button")
                    ) {
                        Icon(
                            imageVector = if (progress.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                            contentDescription = stringResource(R.string.menu_sound_toggle),
                            tint = if (progress.soundEnabled) TextPrimary else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    color = SurfaceCard.copy(alpha = 0.72f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ViceAqua.copy(alpha = 0.35f))
                ) {
                    IconButton(
                        onClick = onOpenGuide,
                        modifier = Modifier.testTag("open_guide_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = stringResource(R.string.menu_heroes_info),
                            tint = ViceAqua,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    color = SurfaceCard.copy(alpha = 0.72f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ViceSunsetGold.copy(alpha = 0.45f))
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings_open),
                            tint = ViceSunsetGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Compact Hero & XP Progress Strip
        val hero = progress.selectedHero
        ComicPanel(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenPowers)
                .testTag("hero_status_banner"),
            backgroundColor = SurfaceCard.copy(alpha = 0.94f),
            borderColor = hero.primaryColor.copy(alpha = 0.7f),
            shadowOffset = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Hero3DViewer(
                    hero = hero,
                    outfit = progress.equippedOutfitFor(hero),
                    autoRotate = true,
                    allowDragRotate = false,
                    showPedestal = false,
                    cornerRadius = 12.dp,
                    borderWidth = 2.dp,
                    contentDescriptionText = stringResource(R.string.cd_hero_portrait, hero.displayName),
                    modifier = Modifier.size(50.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = hero.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            ComicBadge(
                                text = stringResource(R.string.city_level_label, progress.level),
                                backgroundColor = hero.primaryColor,
                                contentColor = ComicInk
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComicBadge(
                                text = "${progress.tokens} TRY",
                                backgroundColor = ViceSunsetGold,
                                contentColor = ComicInk
                            )
                            if (progress.powerPoints > 0) {
                                ComicBadge(
                                    text = "+${progress.powerPoints} PTO",
                                    backgroundColor = EmeraldHero,
                                    contentColor = ComicInk
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.city_xp_progress, progress.xp, progress.xpForNextLevel),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(ComicInk)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.xpFraction)
                                .height(7.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(hero.accentColor, hero.primaryColor))
                                )
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Interactive Vice-Dusk Patrol Map Canvas
        ComicPanel(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            backgroundColor = NightSkyDeep,
            borderColor = ViceHotPink.copy(alpha = 0.72f),
            borderWidth = 1.6.dp,
            shadowOffset = 4.dp
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val mapW = constraints.maxWidth.toFloat()
                val mapH = constraints.maxHeight.toFloat()

                Image(
                    painter = painterResource(R.drawable.img_city_backdrop),
                    contentDescription = stringResource(R.string.cd_city_backdrop),
                    contentScale = ContentScale.Crop,
                    alpha = 0.56f,
                    modifier = Modifier.fillMaxSize()
                )

                // Tactical holographic grid, rotating radar sweep & neon route pulses
                val sweepAngle by pulseTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
                    label = "radar_sweep"
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        Brush.verticalGradient(
                            0.0f to NightSkyBase.copy(alpha = 0.34f),
                            0.55f to ViceHotPink.copy(alpha = 0.18f),
                            1.0f to NightSkyDeep.copy(alpha = 0.72f)
                        )
                    )
                    // Subtle holographic scanlines
                    var sy = 0f
                    while (sy < size.height) {
                        drawLine(
                            color = VoltCyan.copy(alpha = 0.03f),
                            start = Offset(0f, sy),
                            end = Offset(size.width, sy),
                            strokeWidth = 1f
                        )
                        sy += 12f
                    }
                    // Radar rings
                    val center = Offset(size.width * 0.5f, size.height * 0.5f)
                    val maxR = size.minDimension * 0.50f
                    // Rotating holographic sweep cone
                    rotate(degrees = sweepAngle, pivot = center) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                0.0f to Color.Transparent,
                                0.78f to Color.Transparent,
                                0.96f to VoltCyan.copy(alpha = 0.20f),
                                1.0f to VoltCyan.copy(alpha = 0.42f),
                                center = center
                            ),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = true,
                            topLeft = Offset(center.x - maxR, center.y - maxR),
                            size = androidx.compose.ui.geometry.Size(maxR * 2f, maxR * 2f),
                            blendMode = androidx.compose.ui.graphics.BlendMode.Plus
                        )
                    }
                    listOf(0.18f, 0.34f, 0.49f).forEach { frac ->
                        drawCircle(
                            color = VoltCyan.copy(alpha = 0.22f),
                            radius = size.minDimension * frac,
                            center = center,
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                            )
                        )
                    }
                    // Neon route links connecting patrol districts with travelling signal pulses
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    for (i in pins.indices) {
                        val a = pins[i]
                        val b = pins[(i + 1) % pins.size]
                        val start = Offset(a.district.mapX * size.width, a.district.mapY * size.height)
                        val end = Offset(b.district.mapX * size.width, b.district.mapY * size.height)
                        drawLine(
                            color = SolarGold.copy(alpha = 0.32f),
                            start = start,
                            end = end,
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = dashEffect
                        )
                        val t = (pulse + i * 0.21f) % 1f
                        val px = start.x + (end.x - start.x) * t
                        val py = start.y + (end.y - start.y) * t
                        drawCircle(
                            color = SolarGold.copy(alpha = 0.7f),
                            radius = 5.dp.toPx(),
                            center = Offset(px, py),
                            blendMode = androidx.compose.ui.graphics.BlendMode.Plus
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }

                // Header badge inside map
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ComicBadge(
                        text = stringResource(R.string.city_patrol_title),
                        backgroundColor = SurfaceCard.copy(alpha = 0.9f),
                        contentColor = VoltCyan
                    )
                    ComicBadge(
                        text = stringResource(R.string.city_active_alerts, pins.size),
                        backgroundColor = SolarCrimson,
                        contentColor = TextPrimary
                    )
                }

                if (progress.bestScore > 0) {
                    ComicBadge(
                        text = stringResource(R.string.menu_best_score, progress.bestScore),
                        backgroundColor = SolarGold,
                        contentColor = ComicInk,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    )
                }

                // Interactive mission pins across the metropolis
                val density = androidx.compose.ui.platform.LocalDensity.current
                val pinOffsetX = with(density) { 46.dp.toPx() }
                val pinOffsetY = with(density) { 28.dp.toPx() }
                pins.forEach { mission ->
                    val isSelected = selectedMission.id == mission.id
                    val isMain = mission.type == MissionType.MAIN
                    val pinColor = when {
                        isMain && progress.completedMainIds.contains(mission.id) -> EmeraldHero
                        isMain -> SolarGold
                        else -> AmberAlert
                    }

                    val px = (mission.district.mapX * mapW - pinOffsetX).roundToInt()
                    val py = (mission.district.mapY * mapH - pinOffsetY).roundToInt()
                    val pinContainerPx = 56.dp

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(px, py) }
                            .width(92.dp)
                            .clickable { onSelectMission(mission) }
                            .testTag("map_pin_${mission.district.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier.size(pinContainerPx),
                                contentAlignment = Alignment.Center
                            ) {
                                // Animated radar ring
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val r = (18.dp.toPx() + pulse * 14.dp.toPx())
                                    drawCircle(
                                        color = pinColor.copy(alpha = (1f - pulse) * if (isSelected) 0.75f else 0.45f),
                                        radius = r,
                                        style = Stroke(width = if (isSelected) 3.dp.toPx() else 2.dp.toPx())
                                    )
                                }
                                Surface(
                                    modifier = Modifier.size(if (isSelected) 46.dp else 40.dp),
                                    shape = CircleShape,
                                    color = if (isSelected) pinColor else SurfaceCard,
                                    border = BorderStroke(
                                        width = if (isSelected) 3.dp else 2.dp,
                                        color = if (isSelected) ComicInk else pinColor
                                    ),
                                    shadowElevation = if (isSelected) 8.dp else 2.dp
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when {
                                                isMain && progress.completedMainIds.contains(mission.id) -> Icons.Filled.CheckCircle
                                                isMain -> Icons.Filled.Star
                                                else -> Icons.Filled.Warning
                                            },
                                            contentDescription = mission.title,
                                            tint = if (isSelected) ComicInk else pinColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                color = ComicInk.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, pinColor.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = mission.district.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) pinColor else TextPrimary,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Active Mission Dispatch Card
        val isMain = selectedMission.type == MissionType.MAIN
        val accent = if (isMain) SolarGold else VoltCyan
        ComicPanel(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SurfaceCard,
            borderColor = accent,
            borderWidth = 2.dp,
            shadowOffset = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        ComicBadge(
                            text = stringResource(if (isMain) R.string.mission_badge_main else R.string.mission_badge_side),
                            backgroundColor = accent,
                            contentColor = ComicInk
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = selectedMission.district.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    ComicBadge(
                        text = stringResource(R.string.mission_reward_xp, selectedMission.xpReward),
                        backgroundColor = NovaViolet,
                        contentColor = TextPrimary
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = selectedMission.title.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = selectedMission.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                selectedMission.villain?.let { villain ->
                    Surface(
                        color = villain.primaryColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, villain.primaryColor.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = villain.primaryColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${villain.displayName} • ${villain.abilityName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = villain.primaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ComicButton(
                        text = stringResource(R.string.open_world_btn),
                        onClick = onEnterOpenWorld,
                        containerColor = EmeraldHero,
                        contentColor = ComicInk,
                        modifier = Modifier.weight(1f),
                        height = 50.dp,
                        testTag = "enter_open_world_button"
                    )
                    ComicButton(
                        text = stringResource(R.string.mission_launch),
                        onClick = { onLaunchMission(selectedMission) },
                        containerColor = accent,
                        contentColor = ComicInk,
                        modifier = Modifier.weight(1f),
                        height = 50.dp,
                        testTag = "launch_mission_button"
                    )
                }
            }
        }
    }
}
