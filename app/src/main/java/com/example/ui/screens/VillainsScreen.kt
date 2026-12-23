package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.GameCatalog
import com.example.game.model.MissionDefinition
import com.example.game.model.PlayerProgress
import com.example.game.model.VillainType
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicStatBar
import com.example.ui.components.SIDE_VILLAINS
import com.example.ui.components.SideVillainInfo
import com.example.ui.components.ViceGradientTitle
import com.example.ui.components.Villain3DViewer
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceMagenta
import com.example.ui.theme.ViceSunsetGold
import com.example.ui.theme.VoltCyan
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp

/**
 * Full rogue's gallery showcasing all 11 main supervillains and 4 side-mission villains,
 * each with their own unique vector character portrait, lore, stats, voice preview, and mission launch.
 */
@Composable
fun VillainsScreen(
    progress: PlayerProgress,
    onPreviewVillainVoice: (VillainType) -> Unit,
    onPreviewSideVoice: (speakerKey: String, line: String) -> Unit,
    onLaunchMission: (MissionDefinition) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ViceGradientTitle(
                    text = stringResource(R.string.villains_title),
                    style = MaterialTheme.typography.displayMedium,
                    fontSize = 38.sp,
                    brush = Brush.verticalGradient(listOf(Color.White, ViceCoral, SolarCrimson, ViceMagenta)),
                    shadowOffset = 3.dp
                )
                Text(
                    text = stringResource(R.string.villains_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ViceSunsetGold
                )
            }
        }

        item {
            Text(
                text = "SUPERVILLANOS PRINCIPALES (${VillainType.entries.size})",
                style = MaterialTheme.typography.labelMedium,
                color = SolarGold
            )
        }

        items(VillainType.entries, key = { it.id }) { villain ->
            val mission = GameCatalog.mainMissions.firstOrNull { it.villain == villain }
            val unlocked = mission == null || GameCatalog.isMainUnlocked(mission, progress.completedMainIds, progress.level)
            val defeated = mission != null && progress.completedMainIds.contains(mission.id)
            SupervillainCard(
                villain = villain,
                chapter = mission?.chapter ?: 0,
                playerLevel = progress.level,
                unlocked = unlocked,
                defeated = defeated,
                onTestVoice = { onPreviewVillainVoice(villain) },
                onFight = { if (mission != null) onLaunchMission(mission) }
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "VILLANOS DE PATRULLA (${SIDE_VILLAINS.size})",
                style = MaterialTheme.typography.labelMedium,
                color = VoltCyan
            )
        }

        items(SIDE_VILLAINS, key = { it.key }) { side ->
            SideVillainCard(
                info = side,
                onTestVoice = { onPreviewSideVoice(side.key, side.sampleLine) }
            )
        }
    }
}

@Composable
private fun SupervillainCard(
    villain: VillainType,
    chapter: Int,
    playerLevel: Int,
    unlocked: Boolean,
    defeated: Boolean,
    onTestVoice: () -> Unit,
    onFight: () -> Unit
) {
    val syncLevel = maxOf(chapter.coerceAtLeast(1), playerLevel)
    val scaled = villain.scaledStats(syncLevel)
    ComicPanel(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("villain_card_${villain.id}"),
        backgroundColor = if (unlocked) SurfaceCard else SurfaceCard.copy(alpha = 0.72f),
        borderColor = when {
            defeated -> EmeraldHero
            unlocked -> villain.primaryColor
            else -> SurfaceCardBorder
        },
        borderWidth = 2.dp,
        shadowOffset = if (unlocked) 4.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Villain3DViewer(
                    villainKey = villain.id,
                    primaryColor = villain.primaryColor,
                    accentColor = villain.accentColor,
                    contentDescription = villain.displayName,
                    autoRotate = unlocked,
                    allowDragRotate = true,
                    showPedestal = true,
                    activeAlpha = if (unlocked) 1f else 0.58f,
                    cornerRadius = 14.dp,
                    borderWidth = 2.5.dp,
                    modifier = Modifier.size(92.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        ComicBadge(
                            text = if (defeated) "VENCIDO" else "CAP. $chapter",
                            backgroundColor = if (defeated) EmeraldHero else villain.primaryColor,
                            contentColor = ComicInk
                        )
                        ComicBadge(
                            text = "NV. $syncLevel • HP ${scaled.maxHp}",
                            backgroundColor = SurfaceCardElevated,
                            contentColor = TextSecondary
                        )
                    }
                    Text(
                        text = villain.displayName.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (unlocked) villain.primaryColor else TextMuted
                    )
                    Text(
                        text = villain.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Text(
                text = villain.lore,
                style = MaterialTheme.typography.bodyMedium,
                color = if (unlocked) TextPrimary else TextMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComicStatBar("PODER", scaled.powerBar, villain.primaryColor, Modifier.weight(1f))
                ComicStatBar("VELOC.", scaled.speedBar, VoltCyan, Modifier.weight(1f))
                ComicStatBar("DEF.", scaled.defenseBar, NovaViolet, Modifier.weight(1f))
            }

            Surface(
                color = SurfaceCardElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, villain.primaryColor.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = villain.accentColor, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${villain.abilityName}: ${villain.abilityDesc}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VoicePreviewButton(
                    accentColor = villain.primaryColor,
                    onClick = onTestVoice,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("villain_voice_${villain.id}")
                )
                if (unlocked) {
                    ComicButton(
                        text = if (defeated) "REVANCHA" else "¡ENFRENTAR!",
                        onClick = onFight,
                        containerColor = if (defeated) EmeraldHero else villain.primaryColor,
                        contentColor = ComicInk,
                        height = 48.dp,
                        modifier = Modifier.weight(1.15f),
                        testTag = "villain_fight_${villain.id}"
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .weight(1.15f)
                            .heightIn(min = 48.dp),
                        color = SurfaceCardElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, SurfaceCardBorder)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("BLOQUEADO", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideVillainCard(
    info: SideVillainInfo,
    onTestVoice: () -> Unit
) {
    ComicPanel(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("side_villain_card_${info.key}"),
        backgroundColor = SurfaceCard,
        borderColor = info.primaryColor.copy(alpha = 0.85f),
        borderWidth = 2.dp,
        shadowOffset = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Villain3DViewer(
                villainKey = info.key,
                primaryColor = info.primaryColor,
                accentColor = info.accentColor,
                contentDescription = info.displayName,
                autoRotate = true,
                allowDragRotate = true,
                showPedestal = true,
                cornerRadius = 12.dp,
                borderWidth = 2.dp,
                modifier = Modifier.size(76.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = info.displayName.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = info.primaryColor
                )
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = SolarGold
                )
                Text(
                    text = info.lore,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(2.dp))
                VoicePreviewButton(
                    accentColor = info.primaryColor,
                    onClick = onTestVoice,
                    modifier = Modifier.testTag("villain_voice_${info.key}")
                )
            }
        }
    }
}

@Composable
private fun VoicePreviewButton(
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        color = accentColor.copy(alpha = 0.16f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, accentColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(R.string.villains_voice_preview),
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.villains_voice_preview),
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}
