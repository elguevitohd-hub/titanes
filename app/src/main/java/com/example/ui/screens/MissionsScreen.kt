package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.GameCatalog
import com.example.game.model.MissionDefinition
import com.example.game.model.MissionType
import com.example.game.model.ObjectiveType
import com.example.game.model.PlayerProgress
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ViceGradientTitle
import com.example.ui.components.Villain3DViewer
import com.example.ui.components.resolveVillainPortraitKey
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceAqua
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceSunsetGold
import com.example.ui.theme.VoltCyan
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp

@Composable
fun MissionsScreen(
    progress: PlayerProgress,
    sideMissions: List<MissionDefinition>,
    onLaunchMission: (MissionDefinition) -> Unit,
    onRefreshSideMissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Main, 1 = Side

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                ViceGradientTitle(
                    text = stringResource(R.string.nav_missions).uppercase(),
                    style = MaterialTheme.typography.displayMedium,
                    fontSize = 36.sp,
                    brush = Brush.verticalGradient(listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink)),
                    shadowOffset = 3.dp
                )
                Text(
                    text = "Nv. ${progress.level} • ${progress.completedMainIds.size}/${GameCatalog.mainMissions.size} principales • ${sideMissions.size} secundarias",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ViceAqua
                )
            }
            if (selectedTab == 1) {
                IconButton(
                    onClick = onRefreshSideMissions,
                    modifier = Modifier.testTag("refresh_side_missions_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.mission_refresh_patrol),
                        tint = VoltCyan
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Comic segmented toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SegmentTabButton(
                text = stringResource(R.string.mission_tab_main),
                selected = selectedTab == 0,
                accentColor = SolarGold,
                onClick = { selectedTab = 0 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_main_missions")
            )
            SegmentTabButton(
                text = stringResource(R.string.mission_tab_side),
                selected = selectedTab == 1,
                accentColor = VoltCyan,
                onClick = { selectedTab = 1 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_side_missions")
            )
        }

        Spacer(Modifier.height(12.dp))

        val missions = if (selectedTab == 0) {
            GameCatalog.visibleMainMissions(progress.completedMainIds, progress.level)
        } else sideMissions

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(missions, key = { it.id }) { mission ->
                val isMain = mission.type == MissionType.MAIN
                val unlocked = if (isMain) {
                    GameCatalog.isMainUnlocked(mission, progress.completedMainIds, progress.level)
                } else true
                val completed = isMain && progress.completedMainIds.contains(mission.id)

                MissionCard(
                    mission = mission,
                    playerLevel = progress.level,
                    unlocked = unlocked,
                    completed = completed,
                    onLaunch = { onLaunchMission(mission) }
                )
            }
        }
    }
}

@Composable
private fun SegmentTabButton(
    text: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        color = if (selected) accentColor else SurfaceCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, if (selected) ComicInk else SurfaceCardBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) ComicInk else TextSecondary
            )
        }
    }
}

@Composable
private fun MissionCard(
    mission: MissionDefinition,
    playerLevel: Int,
    unlocked: Boolean,
    completed: Boolean,
    onLaunch: () -> Unit
) {
    val isMain = mission.type == MissionType.MAIN
    val borderAccent = when {
        !unlocked -> SurfaceCardBorder
        completed -> EmeraldHero
        isMain -> SolarGold
        else -> VoltCyan
    }

    ComicPanel(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_card_${mission.id}"),
        backgroundColor = if (unlocked) SurfaceCard else SurfaceCard.copy(alpha = 0.6f),
        borderColor = borderAccent,
        borderWidth = 2.dp,
        shadowOffset = if (unlocked) 4.dp else 2.dp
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
                        text = when {
                            !unlocked -> stringResource(R.string.mission_badge_locked)
                            completed -> stringResource(R.string.mission_badge_completed)
                            isMain -> "CAP. ${mission.chapter}"
                            else -> stringResource(R.string.mission_badge_side)
                        },
                        backgroundColor = when {
                            !unlocked -> SurfaceCardBorder
                            completed -> EmeraldHero
                            isMain -> SolarGold
                            else -> VoltCyan
                        },
                        contentColor = if (unlocked) ComicInk else TextSecondary
                    )
                    // Difficulty stars
                    Row {
                        repeat(mission.difficulty) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = AmberAlert,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    val (rankText, rankBg, rankFg) = when (mission.difficulty) {
                        1 -> Triple(stringResource(R.string.rank_normal), EmeraldHero.copy(alpha = 0.22f), EmeraldHero)
                        2 -> Triple(stringResource(R.string.rank_hard), AmberAlert.copy(alpha = 0.24f), AmberAlert)
                        3 -> Triple(stringResource(R.string.rank_extreme), SolarCrimson.copy(alpha = 0.26f), SolarCrimson)
                        4 -> Triple(stringResource(R.string.rank_nightmare), NovaMagenta.copy(alpha = 0.28f), NovaMagenta)
                        else -> Triple(stringResource(R.string.rank_cosmic), NovaViolet.copy(alpha = 0.34f), SolarGold)
                    }
                    ComicBadge(
                        text = rankText,
                        backgroundColor = rankBg,
                        contentColor = rankFg
                    )
                }
                ComicBadge(
                    text = stringResource(R.string.mission_reward_xp, mission.xpReward),
                    backgroundColor = NovaViolet,
                    contentColor = TextPrimary
                )
            }

            Text(
                text = mission.title.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = if (unlocked) TextPrimary else TextMuted
            )
            Text(
                text = mission.description,
                style = MaterialTheme.typography.bodyMedium,
                color = if (unlocked) TextSecondary else TextMuted
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.LocationOn, null, tint = TextMuted, modifier = Modifier.size(15.dp))
                    Text(mission.district.displayName, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                ComicBadge(
                    text = "NV. ${mission.recommendedLevel}",
                    backgroundColor = SurfaceCardElevated,
                    contentColor = SolarGold
                )
                mission.timeLimitSec?.let { secs ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Timer, null, tint = AmberAlert, modifier = Modifier.size(15.dp))
                        Text("${secs}s", style = MaterialTheme.typography.labelSmall, color = AmberAlert)
                    }
                }
                if (mission.type == MissionType.SIDE) {
                    val objLabel = when (mission.objectiveType) {
                        ObjectiveType.INTERCEPT_THIEVES -> "Detén ${mission.targetCount}"
                        ObjectiveType.DESTROY_CORES -> "Destruye ${mission.targetCount}"
                        ObjectiveType.PROTECT_CIVILIANS -> "Repele ${mission.targetCount}"
                        ObjectiveType.DEFEAT_WAVE -> "Elimina ${mission.targetCount}"
                        ObjectiveType.DEFEAT_VILLAIN -> "Jefe"
                    }
                    Text(objLabel, style = MaterialTheme.typography.labelSmall, color = VoltCyan)
                }
            }

            val sideVillainName = mission.storyVillainName
            if (mission.villain != null) {
                val villain = mission.villain
                Surface(
                    color = SurfaceCardElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, villain.primaryColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Villain3DViewer(
                            villainKey = villain.id,
                            primaryColor = villain.primaryColor,
                            accentColor = villain.accentColor,
                            contentDescription = villain.displayName,
                            autoRotate = false,
                            allowDragRotate = false,
                            showPedestal = false,
                            cornerRadius = 10.dp,
                            borderWidth = 2.dp,
                            modifier = Modifier.size(46.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${villain.displayName} • ${villain.abilityName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = villain.primaryColor
                            )
                            Text(
                                text = villain.abilityDesc,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else if (!sideVillainName.isNullOrBlank()) {
                val sideKey = remember(sideVillainName) { resolveVillainPortraitKey("", sideVillainName) }
                Surface(
                    color = SurfaceCardElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VoltCyan.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Villain3DViewer(
                            villainKey = sideKey,
                            primaryColor = VoltCyan,
                            accentColor = SolarGold,
                            contentDescription = sideVillainName,
                            autoRotate = false,
                            allowDragRotate = false,
                            showPedestal = false,
                            cornerRadius = 9.dp,
                            borderWidth = 2.dp,
                            modifier = Modifier.size(40.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sideVillainName,
                                style = MaterialTheme.typography.labelMedium,
                                color = VoltCyan
                            )
                            Text(
                                text = "Incluye diálogo de historia y voz propia",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            if (unlocked) {
                ComicButton(
                    text = stringResource(if (completed) R.string.mission_replay else R.string.mission_launch),
                    onClick = onLaunch,
                    containerColor = if (completed) EmeraldHero else borderAccent,
                    contentColor = ComicInk,
                    height = 46.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Surface(
                    color = SurfaceCardElevated.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Lock, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (playerLevel < mission.recommendedLevel) {
                                "Requiere Nivel ${mission.recommendedLevel}"
                            } else {
                                "Completa el capítulo anterior"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}
