package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.HeroType
import com.example.game.model.PlayerProgress
import com.example.game.model.PowerId
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicStatBar
import com.example.ui.components.ViceGradientTitle
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceAqua
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceSunsetGold
import com.example.ui.theme.VoltCyan
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

@Composable
fun PowersScreen(
    progress: PlayerProgress,
    onSelectHero: (HeroType) -> Unit,
    onUnlockPower: (PowerId) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedHero = progress.selectedHero

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                ViceGradientTitle(
                    text = stringResource(R.string.powers_title),
                    style = MaterialTheme.typography.displayMedium,
                    fontSize = 34.sp,
                    brush = Brush.verticalGradient(listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink)),
                    shadowOffset = 3.dp
                )
                Text(
                    text = "Elige a tu titán y gasta tus puntos de poder",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ViceAqua
                )
            }
        }

        // Level & Power Points Summary Banner
        item {
            ComicPanel(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SurfaceCard,
                borderColor = if (progress.powerPoints > 0) EmeraldHero else NovaViolet,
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ComicBadge(
                                text = stringResource(R.string.city_level_label, progress.level),
                                backgroundColor = SolarGold,
                                contentColor = ComicInk
                            )
                            Text(
                                text = stringResource(R.string.city_xp_progress, progress.xp, progress.xpForNextLevel),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                        val ptText = if (progress.powerPoints == 1) {
                            stringResource(R.string.powers_points_available, progress.powerPoints)
                        } else {
                            stringResource(R.string.powers_points_plural, progress.powerPoints)
                        }
                        ComicBadge(
                            text = ptText,
                            backgroundColor = if (progress.powerPoints > 0) EmeraldHero else SurfaceCardBorder,
                            contentColor = if (progress.powerPoints > 0) ComicInk else TextSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(ComicInk)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.xpFraction)
                                .height(10.dp)
                                .background(Brush.horizontalGradient(listOf(NovaViolet, SolarGold)))
                        )
                    }

                    val unlockedCount = progress.unlockedPowerIds.size
                    val nextPower = PowerId.entries.firstOrNull { it.requiredLevel > progress.level }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Poderes activos: $unlockedCount / ${PowerId.entries.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlockedCount == PowerId.entries.size) EmeraldHero else TextSecondary
                        )
                        Text(
                            text = if (nextPower != null) {
                                "Siguiente poder: Nv. ${nextPower.requiredLevel} • ${nextPower.title}"
                            } else if (progress.level < PlayerProgress.MAX_LEVEL) {
                                "Poderes listos • Sigue subiendo hasta Nv. ${PlayerProgress.MAX_LEVEL}"
                            } else {
                                "¡Nivel ${PlayerProgress.MAX_LEVEL} máximo alcanzado!"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = SolarGold
                        )
                    }
                }
            }
        }

        // Hero Selector Carousel
        item {
            Text(
                text = stringResource(R.string.powers_section_hero),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(HeroType.entries) { hero ->
                    val isSelected = hero == selectedHero
                    HeroSelectorCard(
                        hero = hero,
                        isSelected = isSelected,
                        onClick = { onSelectHero(hero) }
                    )
                }
            }
        }

        // Selected Hero Active Abilities Card
        item {
            val scaled = selectedHero.scaledStats(progress.level)
            ComicPanel(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SurfaceCard,
                borderColor = selectedHero.primaryColor,
                shadowOffset = 3.dp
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
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = selectedHero.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = selectedHero.primaryColor
                            )
                            Text(
                                text = selectedHero.roleLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        ComicBadge(
                            text = "NV. ${progress.level}/${PlayerProgress.MAX_LEVEL}",
                            backgroundColor = EmeraldHero,
                            contentColor = ComicInk
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            ComicStatBar(stringResource(R.string.stat_power), scaled.powerBar, selectedHero.primaryColor)
                            Text(
                                text = if (scaled.powerBonusPct > 0) "+${scaled.powerBonusPct}%" else stringResource(R.string.powers_stat_base),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (scaled.powerBonusPct > 0) EmeraldHero else TextMuted
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            ComicStatBar(stringResource(R.string.stat_speed), scaled.speedBar, selectedHero.accentColor)
                            Text(
                                text = if (scaled.speedBonusPct > 0) "+${scaled.speedBonusPct}%" else stringResource(R.string.powers_stat_base),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (scaled.speedBonusPct > 0) EmeraldHero else TextMuted
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            ComicStatBar(stringResource(R.string.stat_energy), scaled.energyBar, NovaViolet)
                            Text(
                                text = if (scaled.energyBonusPct > 0) "+${scaled.energyBonusPct}%" else stringResource(R.string.powers_stat_base),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (scaled.energyBonusPct > 0) EmeraldHero else TextMuted
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ComicInk.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SurfaceCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.powers_live_damage, scaled.bulletDamage),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = selectedHero.primaryColor
                                )
                                Text(
                                    text = stringResource(R.string.powers_live_dash, scaled.dashCooldown),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VoltCyan
                                )
                                Text(
                                    text = stringResource(R.string.powers_live_energy, scaled.energyBonusPct),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaViolet
                                )
                            }
                            Text(
                                text = if (progress.level < PlayerProgress.MAX_LEVEL) {
                                    stringResource(R.string.powers_next_level_growth, progress.level + 1)
                                } else {
                                    stringResource(R.string.powers_max_level_reached)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldHero
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AbilityChip("ATAQUE", selectedHero.attackName, selectedHero.primaryColor, Modifier.weight(1f))
                        AbilityChip("SÚPER", selectedHero.ultName, selectedHero.accentColor, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.powers_section_tree),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }

        // Unlockable Power Cards
        items(PowerId.entries, key = { it.id }) { power ->
            val unlocked = progress.hasPower(power)
            val eligibleLevel = progress.level >= power.requiredLevel
            val canUnlock = !unlocked && eligibleLevel && progress.powerPoints > 0

            PowerTreeCard(
                power = power,
                unlocked = unlocked,
                eligibleLevel = eligibleLevel,
                canUnlock = canUnlock,
                onUnlock = { onUnlockPower(power) }
            )
        }
    }
}

@Composable
private fun HeroSelectorCard(
    hero: HeroType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    ComicPanel(
        modifier = Modifier
            .width(126.dp)
            .clickable(onClick = onClick)
            .testTag("hero_card_${hero.id}"),
        backgroundColor = if (isSelected) SurfaceCard else SurfaceCard.copy(alpha = 0.72f),
        borderColor = if (isSelected) hero.primaryColor else SurfaceCardBorder,
        borderWidth = if (isSelected) 2.5.dp else 1.5.dp,
        shadowOffset = if (isSelected) 4.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(hero.portraitRes),
                contentDescription = stringResource(R.string.cd_hero_portrait, hero.displayName),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, if (isSelected) hero.primaryColor else ComicInk, RoundedCornerShape(12.dp))
            )
            Text(
                text = hero.displayName,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) hero.primaryColor else TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AbilityChip(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun PowerTreeCard(
    power: PowerId,
    unlocked: Boolean,
    eligibleLevel: Boolean,
    canUnlock: Boolean,
    onUnlock: () -> Unit
) {
    val icon: ImageVector = when (power) {
        PowerId.REINFORCED_SHOT -> Icons.Filled.Bolt
        PowerId.ENERGY_MAGNET -> Icons.Filled.AutoAwesome
        PowerId.LAUNCH_SHIELD -> Icons.Filled.Shield
        PowerId.DASH_SHOCKWAVE -> Icons.Filled.Bolt
        PowerId.TITAN_FURY -> Icons.Filled.LocalFireDepartment
        PowerId.VITAL_ARMOR -> Icons.Filled.Favorite
        PowerId.HYPER_CADENCE -> Icons.Filled.Speed
        PowerId.ORBITAL_PLASMA -> Icons.Filled.AutoAwesome
        PowerId.OMEGA_ASCENSION -> Icons.Filled.Star
        PowerId.PLASMA_OVERLOAD -> Icons.Filled.LocalFireDepartment
        PowerId.PHASE_REFLEX -> Icons.Filled.Speed
        PowerId.NOVA_CORE -> Icons.Filled.Shield
        PowerId.TWIN_ORBITAL -> Icons.Filled.AutoAwesome
        PowerId.SONIC_BARRAGE -> Icons.Filled.Speed
        PowerId.TITAN_VITALITY -> Icons.Filled.Favorite
        PowerId.STORM_SURGE -> Icons.Filled.Bolt
        PowerId.APEX_BATTERY -> Icons.Filled.AutoAwesome
        PowerId.COSMIC_AEGIS -> Icons.Filled.Shield
        PowerId.SUPERNOVA_MASTER -> Icons.Filled.LocalFireDepartment
        PowerId.INFINITE_TITAN -> Icons.Filled.Star
    }

    val borderColor = when {
        unlocked -> EmeraldHero
        canUnlock -> SolarGold
        eligibleLevel -> power.accentColor.copy(alpha = 0.6f)
        else -> SurfaceCardBorder
    }

    ComicPanel(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("power_card_${power.id}"),
        backgroundColor = if (unlocked || eligibleLevel) SurfaceCard else SurfaceCard.copy(alpha = 0.6f),
        borderColor = borderColor,
        borderWidth = 2.dp,
        shadowOffset = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape,
                    color = if (unlocked || eligibleLevel) power.accentColor.copy(alpha = 0.2f) else SurfaceCardBorder.copy(alpha = 0.4f),
                    border = BorderStroke(2.dp, if (unlocked) EmeraldHero else power.accentColor)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (!eligibleLevel && !unlocked) Icons.Filled.Lock else icon,
                            contentDescription = null,
                            tint = if (unlocked) EmeraldHero else power.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = power.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (unlocked || eligibleLevel) TextPrimary else TextMuted
                        )
                        ComicBadge(
                            text = power.badge,
                            backgroundColor = power.accentColor,
                            contentColor = ComicInk
                        )
                    }
                    Text(
                        text = power.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (unlocked || eligibleLevel) TextSecondary else TextMuted
                    )
                }
            }

            when {
                unlocked -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, tint = EmeraldHero, modifier = Modifier.size(18.dp))
                        Text(
                            text = stringResource(R.string.powers_unlocked),
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldHero
                        )
                    }
                }
                canUnlock -> {
                    ComicButton(
                        text = stringResource(R.string.powers_unlock),
                        onClick = onUnlock,
                        containerColor = SolarGold,
                        contentColor = ComicInk,
                        height = 44.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "unlock_power_${power.id}"
                    )
                }
                !eligibleLevel -> {
                    Text(
                        text = stringResource(R.string.powers_req_level, power.requiredLevel),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                else -> {
                    Text(
                        text = stringResource(R.string.powers_no_points),
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAlertColor
                    )
                }
            }
        }
    }
}

private val AmberAlertColor = com.example.ui.theme.AmberAlert
