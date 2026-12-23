package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MotionPhotosOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.FpsOption
import com.example.game.model.GraphicsQuality
import com.example.game.model.PlayerProgress
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ViceGradientTitle
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceAqua
import com.example.ui.theme.ViceBackdropBrush
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceSunsetGold
import com.example.ui.theme.VoltCyan
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp

@Composable
fun SettingsOverlay(
    progress: PlayerProgress,
    onDismiss: () -> Unit,
    onToggleSound: () -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onTestSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onToggleVoices: () -> Unit,
    onVoicesVolumeChange: (Float) -> Unit,
    onTestVoice: () -> Unit,
    onGraphicsQualityChange: (GraphicsQuality) -> Unit,
    onTargetFpsChange: (Int) -> Unit,
    onShowFpsCounterChange: (Boolean) -> Unit,
    onParticlesChange: (Boolean) -> Unit,
    onBloomChange: (Boolean) -> Unit,
    onToggleHaptics: () -> Unit,
    onReduceMotionChange: (Boolean) -> Unit,
    onHighContrastChange: (Boolean) -> Unit,
    onLargeTextChange: (Boolean) -> Unit,
    onLargeControlsChange: (Boolean) -> Unit,
    onResetDefaults: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ViceBackdropBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    ViceGradientTitle(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.displayMedium,
                        fontSize = 36.sp,
                        brush = Brush.verticalGradient(listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink)),
                        shadowOffset = 3.dp
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ViceAqua
                    )
                }
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, SurfaceCardBorder)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.settings_close),
                            tint = TextPrimary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // === SECTION: GAME COMPLETION (%) ===
                item {
                    val stats = progress.completionStats()
                    SettingsSectionHeader(
                        icon = Icons.Filled.EmojiEvents,
                        title = stringResource(R.string.settings_section_progress),
                        accent = if (stats.isComplete100) EmeraldHero else ViceSunsetGold
                    )
                    Spacer(Modifier.height(6.dp))
                    ComicPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_progress_panel"),
                        backgroundColor = SurfaceCard,
                        borderColor = if (stats.isComplete100) EmeraldHero else ViceHotPink.copy(alpha = 0.72f),
                        shadowOffset = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_progress_total, stats.percent),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (stats.isComplete100) EmeraldHero else ViceSunsetGold
                                )
                                Surface(
                                    color = ViceSunsetGold.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, ViceSunsetGold)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MonetizationOn,
                                            contentDescription = null,
                                            tint = ViceSunsetGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.tokens_balance, progress.tokens),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ViceSunsetGold
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ComicInk)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(stats.fraction.coerceIn(0f, 1f))
                                        .height(12.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                if (stats.isComplete100) {
                                                    listOf(EmeraldHero, VoltCyan, ViceSunsetGold)
                                                } else {
                                                    listOf(ViceSunsetGold, ViceCoral, ViceHotPink, ViceAqua)
                                                }
                                            )
                                        )
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ProgressMiniChip("Principales", "${stats.mainDone}/${stats.mainTotal}", ViceSunsetGold, Modifier.weight(1f))
                                    ProgressMiniChip("Secundarias", "${stats.sideDone}/${stats.sideTotal}", VoltCyan, Modifier.weight(1f))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ProgressMiniChip("Niveles", "${stats.heroLevelsDone}/${stats.heroLevelsTotal}", ViceCoral, Modifier.weight(1f))
                                    ProgressMiniChip("Poderes", "${stats.powersDone}/${stats.powersTotal}", NovaViolet, Modifier.weight(1f))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ProgressMiniChip("Mejoras", "${stats.upgradesDone}/${stats.upgradesTotal}", EmeraldHero, Modifier.weight(1f))
                                    ProgressMiniChip("Trajes", "${stats.outfitsDone}/${stats.outfitsTotal}", ViceHotPink, Modifier.weight(1f))
                                }
                            }

                            Text(
                                text = stringResource(
                                    if (stats.isComplete100) R.string.settings_progress_unlocked_100
                                    else R.string.settings_progress_hint_100
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (stats.isComplete100) EmeraldHero else ViceAqua
                            )
                        }
                    }
                }

                // === SECTION: AUDIO ===
                item {
                    SettingsSectionHeader(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        title = stringResource(R.string.settings_section_audio),
                        accent = SolarGold
                    )
                    Spacer(Modifier.height(6.dp))
                    ComicPanel(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SurfaceCard,
                        borderColor = SolarGold.copy(alpha = 0.55f),
                        shadowOffset = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SettingsToggleRow(
                                icon = Icons.AutoMirrored.Filled.VolumeUp,
                                title = stringResource(R.string.settings_sound_title),
                                subtitle = stringResource(R.string.settings_sound_desc),
                                checked = progress.soundEnabled,
                                accent = SolarGold,
                                onCheckedChange = { onToggleSound() },
                                testTag = "settings_sound_switch"
                            )

                            // Volume slider
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.GraphicEq,
                                            contentDescription = null,
                                            tint = if (progress.soundEnabled) SolarGold else TextMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.settings_volume_title),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (progress.soundEnabled) TextPrimary else TextMuted
                                        )
                                    }
                                    ComicBadge(
                                        text = "${(progress.sfxVolume * 100).toInt()}%",
                                        backgroundColor = if (progress.soundEnabled) SolarGold else SurfaceCardBorder,
                                        contentColor = if (progress.soundEnabled) ComicInk else TextSecondary
                                    )
                                }
                                Slider(
                                    value = progress.sfxVolume,
                                    onValueChange = onSfxVolumeChange,
                                    enabled = progress.soundEnabled,
                                    colors = SliderDefaults.colors(
                                        thumbColor = SolarGold,
                                        activeTrackColor = SolarGold,
                                        inactiveTrackColor = ComicInk
                                    ),
                                    modifier = Modifier.testTag("settings_volume_slider")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ComicButton(
                                    text = stringResource(R.string.settings_test_sound),
                                    onClick = onTestSound,
                                    enabled = progress.soundEnabled,
                                    containerColor = SolarGold,
                                    contentColor = ComicInk,
                                    height = 44.dp,
                                    modifier = Modifier.weight(1f),
                                    testTag = "settings_test_sound_button"
                                )
                                ComicButton(
                                    text = stringResource(R.string.settings_test_voice),
                                    onClick = onTestVoice,
                                    enabled = progress.voicesEnabled,
                                    containerColor = VoltCyan,
                                    contentColor = ComicInk,
                                    height = 44.dp,
                                    modifier = Modifier.weight(1f),
                                    testTag = "settings_test_voice_button"
                                )
                            }

                            Spacer(Modifier.height(2.dp))

                            SettingsToggleRow(
                                icon = Icons.Filled.MusicNote,
                                title = stringResource(R.string.settings_music_title),
                                subtitle = stringResource(R.string.settings_music_desc),
                                checked = progress.musicEnabled,
                                accent = EmeraldHero,
                                onCheckedChange = { onToggleMusic() },
                                testTag = "settings_music_switch"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_music_volume_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (progress.musicEnabled) TextPrimary else TextMuted
                                    )
                                    ComicBadge(
                                        text = "${(progress.musicVolume * 100).toInt()}%",
                                        backgroundColor = if (progress.musicEnabled) EmeraldHero else SurfaceCardBorder,
                                        contentColor = if (progress.musicEnabled) ComicInk else TextSecondary
                                    )
                                }
                                Slider(
                                    value = progress.musicVolume,
                                    onValueChange = onMusicVolumeChange,
                                    enabled = progress.musicEnabled,
                                    colors = SliderDefaults.colors(
                                        thumbColor = EmeraldHero,
                                        activeTrackColor = EmeraldHero,
                                        inactiveTrackColor = ComicInk
                                    ),
                                    modifier = Modifier.testTag("settings_music_volume_slider")
                                )
                            }

                            SettingsToggleRow(
                                icon = Icons.Filled.RecordVoiceOver,
                                title = stringResource(R.string.settings_voices_title),
                                subtitle = stringResource(R.string.settings_voices_desc),
                                checked = progress.voicesEnabled,
                                accent = NovaViolet,
                                onCheckedChange = { onToggleVoices() },
                                testTag = "settings_voices_switch"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_voices_volume_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (progress.voicesEnabled) TextPrimary else TextMuted
                                    )
                                    ComicBadge(
                                        text = "${(progress.voicesVolume * 100).toInt()}%",
                                        backgroundColor = if (progress.voicesEnabled) NovaViolet else SurfaceCardBorder,
                                        contentColor = if (progress.voicesEnabled) TextPrimary else TextSecondary
                                    )
                                }
                                Slider(
                                    value = progress.voicesVolume,
                                    onValueChange = onVoicesVolumeChange,
                                    enabled = progress.voicesEnabled,
                                    colors = SliderDefaults.colors(
                                        thumbColor = NovaViolet,
                                        activeTrackColor = NovaViolet,
                                        inactiveTrackColor = ComicInk
                                    ),
                                    modifier = Modifier.testTag("settings_voices_volume_slider")
                                )
                            }
                        }
                    }
                }

                // === SECTION: GRAPHICS ===
                item {
                    SettingsSectionHeader(
                        icon = Icons.Filled.DisplaySettings,
                        title = stringResource(R.string.settings_section_graphics),
                        accent = VoltCyan
                    )
                    Spacer(Modifier.height(6.dp))
                    ComicPanel(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SurfaceCard,
                        borderColor = VoltCyan.copy(alpha = 0.55f),
                        shadowOffset = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_quality_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GraphicsQuality.entries.forEach { q ->
                                    val selected = progress.graphicsQuality == q
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clickable { onGraphicsQualityChange(q) }
                                            .testTag("settings_quality_${q.id}"),
                                        color = if (selected) VoltCyan else ComicInk.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            width = 2.dp,
                                            color = if (selected) ComicInk else SurfaceCardBorder
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = q.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) ComicInk else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = progress.graphicsQuality.desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = VoltCyan
                            )

                            // FPS Cap selector
                            Text(
                                text = stringResource(R.string.settings_fps_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FpsOption.entries.forEach { option ->
                                    val selected = progress.fpsOption == option
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clickable { onTargetFpsChange(option.fps) }
                                            .testTag("settings_fps_${option.fps}"),
                                        color = if (selected) SolarGold else ComicInk.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            width = 2.dp,
                                            color = if (selected) ComicInk else SurfaceCardBorder
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) ComicInk else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = progress.fpsOption.desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SolarGold
                            )

                            SettingsToggleRow(
                                icon = Icons.Filled.DisplaySettings,
                                title = stringResource(R.string.settings_show_fps_title),
                                subtitle = stringResource(R.string.settings_show_fps_desc),
                                checked = progress.showFpsCounter,
                                accent = SolarGold,
                                onCheckedChange = onShowFpsCounterChange,
                                testTag = "settings_show_fps_switch"
                            )

                            SettingsToggleRow(
                                icon = Icons.Filled.Grain,
                                title = stringResource(R.string.settings_particles_title),
                                subtitle = stringResource(R.string.settings_particles_desc),
                                checked = progress.particlesEnabled,
                                accent = VoltCyan,
                                onCheckedChange = onParticlesChange,
                                testTag = "settings_particles_switch"
                            )
                            SettingsToggleRow(
                                icon = Icons.Filled.Flare,
                                title = stringResource(R.string.settings_bloom_title),
                                subtitle = stringResource(R.string.settings_bloom_desc),
                                checked = progress.bloomEnabled,
                                accent = VoltCyan,
                                onCheckedChange = onBloomChange,
                                testTag = "settings_bloom_switch"
                            )
                        }
                    }
                }

                // === SECTION: ACCESSIBILITY ===
                item {
                    SettingsSectionHeader(
                        icon = Icons.Filled.AccessibilityNew,
                        title = stringResource(R.string.settings_section_accessibility),
                        accent = EmeraldHero
                    )
                    Spacer(Modifier.height(6.dp))
                    ComicPanel(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SurfaceCard,
                        borderColor = EmeraldHero.copy(alpha = 0.55f),
                        shadowOffset = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingsToggleRow(
                                icon = Icons.Filled.Vibration,
                                title = stringResource(R.string.settings_haptics_title),
                                subtitle = stringResource(R.string.settings_haptics_desc),
                                checked = progress.hapticsEnabled,
                                accent = EmeraldHero,
                                onCheckedChange = { onToggleHaptics() },
                                testTag = "settings_haptics_switch"
                            )
                            SettingsToggleRow(
                                icon = Icons.Filled.MotionPhotosOff,
                                title = stringResource(R.string.settings_reduce_motion_title),
                                subtitle = stringResource(R.string.settings_reduce_motion_desc),
                                checked = progress.reduceMotion,
                                accent = EmeraldHero,
                                onCheckedChange = onReduceMotionChange,
                                testTag = "settings_reduce_motion_switch"
                            )
                            SettingsToggleRow(
                                icon = Icons.Filled.Contrast,
                                title = stringResource(R.string.settings_high_contrast_title),
                                subtitle = stringResource(R.string.settings_high_contrast_desc),
                                checked = progress.highContrast,
                                accent = EmeraldHero,
                                onCheckedChange = onHighContrastChange,
                                testTag = "settings_high_contrast_switch"
                            )
                            SettingsToggleRow(
                                icon = Icons.Filled.FormatSize,
                                title = stringResource(R.string.settings_large_text_title),
                                subtitle = stringResource(R.string.settings_large_text_desc),
                                checked = progress.largeText,
                                accent = EmeraldHero,
                                onCheckedChange = onLargeTextChange,
                                testTag = "settings_large_text_switch"
                            )
                            SettingsToggleRow(
                                icon = Icons.Filled.TouchApp,
                                title = stringResource(R.string.settings_large_controls_title),
                                subtitle = stringResource(R.string.settings_large_controls_desc),
                                checked = progress.largeControls,
                                accent = EmeraldHero,
                                onCheckedChange = onLargeControlsChange,
                                testTag = "settings_large_controls_switch"
                            )
                        }
                    }
                }

                // Reset & Close actions
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clickable(onClick = onResetDefaults)
                                .testTag("settings_reset_button"),
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, NovaViolet)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.RestartAlt, null, tint = NovaViolet, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.settings_reset),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NovaViolet
                                )
                            }
                        }
                        ComicButton(
                            text = stringResource(R.string.settings_done),
                            onClick = onDismiss,
                            containerColor = EmeraldHero,
                            contentColor = ComicInk,
                            height = 48.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "settings_done_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    title: String,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = accent
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) accent else TextMuted,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ComicInk,
                checkedTrackColor = accent,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ComicInk
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun ProgressMiniChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = ComicInk.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.labelSmall, color = accent)
        }
    }
}
