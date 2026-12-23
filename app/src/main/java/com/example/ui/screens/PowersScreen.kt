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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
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
import com.example.game.model.HeroOutfit
import com.example.game.model.HeroStatKind
import com.example.game.model.HeroType
import com.example.game.model.OutfitCatalog
import com.example.game.model.PlayerProgress
import com.example.game.model.PowerId
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicStatBar
import com.example.ui.components.Hero3DViewer
import com.example.ui.components.OutfitSuitPreview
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
    onUpgradeStat: (HeroStatKind) -> Unit,
    onBuyOrEquipOutfit: (HeroType, HeroOutfit) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedHero = progress.selectedHero
    val equippedOutfit = progress.equippedOutfitFor(selectedHero)
    val heroOutfits = OutfitCatalog.outfitsFor(selectedHero)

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
                    text = "Cada titán tiene su nivel • Gasta puntos en mejoras o poderes",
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComicBadge(
                                text = ptText,
                                backgroundColor = if (progress.powerPoints > 0) EmeraldHero else SurfaceCardBorder,
                                contentColor = if (progress.powerPoints > 0) ComicInk else TextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ViceSunsetGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.2.dp, ViceSunsetGold)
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
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = stringResource(R.string.tokens_balance, progress.tokens),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ViceSunsetGold
                                )
                            }
                        }
                        Surface(
                            color = equippedOutfit.primaryColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, equippedOutfit.primaryColor.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Checkroom,
                                    contentDescription = null,
                                    tint = equippedOutfit.primaryColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = equippedOutfit.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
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
                        heroLevel = progress.levelFor(hero),
                        outfit = progress.equippedOutfitFor(hero),
                        isSelected = isSelected,
                        onClick = { onSelectHero(hero) }
                    )
                }
            }
        }

        // Selected Hero Active Abilities Card
        item {
            val powerUp = progress.powerUpgradeFor(selectedHero)
            val speedUp = progress.speedUpgradeFor(selectedHero)
            val energyUp = progress.energyUpgradeFor(selectedHero)
            val scaled = selectedHero.scaledStats(progress.level, powerUp, speedUp, energyUp)
            ComicPanel(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SurfaceCard,
                borderColor = equippedOutfit.primaryColor,
                shadowOffset = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) {
                        Hero3DViewer(
                            hero = selectedHero,
                            outfit = equippedOutfit,
                            autoRotate = true,
                            allowDragRotate = true,
                            showPedestal = true,
                            contentDescriptionText = stringResource(R.string.cd_hero_portrait, selectedHero.displayName),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("hero_3d_showcase")
                        )
                        Surface(
                            color = ComicInk.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, equippedOutfit.primaryColor.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = "3D • ARRASTRA PARA GIRAR 360°",
                                style = MaterialTheme.typography.labelSmall,
                                color = ViceAqua,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroStatUpgradeColumn(
                            label = stringResource(R.string.stat_power),
                            barProgress = scaled.powerBar,
                            color = selectedHero.primaryColor,
                            bonusPct = scaled.powerBonusPct,
                            upgradeCount = powerUp,
                            canUpgrade = progress.powerPoints > 0 && powerUp < PlayerProgress.MAX_STAT_UPGRADES,
                            testTag = "upgrade_stat_power",
                            onUpgrade = { onUpgradeStat(HeroStatKind.POWER) },
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatUpgradeColumn(
                            label = stringResource(R.string.stat_speed),
                            barProgress = scaled.speedBar,
                            color = selectedHero.accentColor,
                            bonusPct = scaled.speedBonusPct,
                            upgradeCount = speedUp,
                            canUpgrade = progress.powerPoints > 0 && speedUp < PlayerProgress.MAX_STAT_UPGRADES,
                            testTag = "upgrade_stat_speed",
                            onUpgrade = { onUpgradeStat(HeroStatKind.SPEED) },
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatUpgradeColumn(
                            label = stringResource(R.string.stat_energy),
                            barProgress = scaled.energyBar,
                            color = NovaViolet,
                            bonusPct = scaled.energyBonusPct,
                            upgradeCount = energyUp,
                            canUpgrade = progress.powerPoints > 0 && energyUp < PlayerProgress.MAX_STAT_UPGRADES,
                            testTag = "upgrade_stat_energy",
                            onUpgrade = { onUpgradeStat(HeroStatKind.ENERGY) },
                            modifier = Modifier.weight(1f)
                        )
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
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.powers_section_outfits),
                        style = MaterialTheme.typography.labelMedium,
                        color = ViceSunsetGold
                    )
                    Text(
                        text = stringResource(R.string.tokens_balance, progress.tokens),
                        style = MaterialTheme.typography.labelSmall,
                        color = ViceAqua
                    )
                }
                Text(
                    text = stringResource(R.string.powers_outfits_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(2.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(heroOutfits, key = { it.id }) { outfit ->
                        val owned = progress.hasOutfit(outfit)
                        val equipped = equippedOutfit.id == outfit.id
                        val canAfford = !outfit.requiresFullCompletion && progress.tokens >= outfit.priceTokens
                        OutfitShopCard(
                            outfit = outfit,
                            owned = owned,
                            equipped = equipped,
                            canAfford = canAfford,
                            onClick = { onBuyOrEquipOutfit(selectedHero, outfit) }
                        )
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
private fun HeroStatUpgradeColumn(
    label: String,
    barProgress: Float,
    color: Color,
    bonusPct: Int,
    upgradeCount: Int,
    canUpgrade: Boolean,
    testTag: String,
    onUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ComicStatBar(label, barProgress, color)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (bonusPct > 0) "+$bonusPct%" else stringResource(R.string.powers_stat_base),
                style = MaterialTheme.typography.labelSmall,
                color = if (bonusPct > 0) EmeraldHero else TextMuted
            )
            Text(
                text = "$upgradeCount/${PlayerProgress.MAX_STAT_UPGRADES}",
                style = MaterialTheme.typography.labelSmall,
                color = if (upgradeCount > 0) ViceSunsetGold else TextMuted
            )
        }
        val isMaxed = upgradeCount >= PlayerProgress.MAX_STAT_UPGRADES
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = canUpgrade, onClick = onUpgrade)
                .testTag(testTag),
            shape = RoundedCornerShape(10.dp),
            color = when {
                isMaxed -> EmeraldHero.copy(alpha = 0.22f)
                canUpgrade -> color.copy(alpha = 0.22f)
                else -> ComicInk.copy(alpha = 0.45f)
            },
            border = BorderStroke(
                width = 1.2.dp,
                color = when {
                    isMaxed -> EmeraldHero
                    canUpgrade -> color
                    else -> SurfaceCardBorder
                }
            )
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                Text(
                    text = if (isMaxed) {
                        stringResource(R.string.powers_upgrade_max)
                    } else {
                        stringResource(R.string.powers_upgrade_plus)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isMaxed -> EmeraldHero
                        canUpgrade -> TextPrimary
                        else -> TextMuted
                    },
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun OutfitShopCard(
    outfit: HeroOutfit,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit
) {
    val borderCol = when {
        equipped -> EmeraldHero
        owned -> outfit.primaryColor
        canAfford -> ViceSunsetGold
        else -> SurfaceCardBorder
    }
    ComicPanel(
        modifier = Modifier
            .width(138.dp)
            .testTag("outfit_card_${outfit.id}"),
        backgroundColor = if (equipped) SurfaceCard else SurfaceCard.copy(alpha = 0.82f),
        borderColor = borderCol,
        borderWidth = if (equipped) 2.5.dp else 1.5.dp,
        shadowOffset = if (equipped) 4.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ComicBadge(
                    text = outfit.rarityLabel,
                    backgroundColor = outfit.accentColor,
                    contentColor = Color.White
                )
                if (equipped) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = stringResource(R.string.outfit_equipped),
                        tint = EmeraldHero,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ComicInk.copy(alpha = 0.65f))
                    .border(1.dp, outfit.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                OutfitSuitPreview(
                    outfit = outfit,
                    modifier = Modifier.size(66.dp)
                )
            }
            Text(
                text = outfit.name,
                style = MaterialTheme.typography.labelLarge,
                color = if (equipped) EmeraldHero else TextPrimary,
                maxLines = 1
            )
                val locked100 = outfit.requiresFullCompletion && !owned
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !equipped && (owned || canAfford), onClick = onClick)
                        .testTag("outfit_action_${outfit.id}"),
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        equipped -> EmeraldHero.copy(alpha = 0.24f)
                        owned -> outfit.primaryColor.copy(alpha = 0.26f)
                        locked100 -> NovaViolet.copy(alpha = 0.22f)
                        canAfford -> ViceSunsetGold
                        else -> ComicInk.copy(alpha = 0.55f)
                    },
                    border = BorderStroke(
                        width = 1.2.dp,
                        color = when {
                            equipped -> EmeraldHero
                            owned -> outfit.primaryColor
                            locked100 -> ViceHotPink
                            canAfford -> ViceSunsetGold
                            else -> SurfaceCardBorder
                        }
                    )
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
                        Text(
                            text = when {
                                equipped -> stringResource(R.string.outfit_equipped)
                                owned -> stringResource(R.string.outfit_equip)
                                locked100 -> stringResource(R.string.outfit_locked_100)
                                else -> stringResource(R.string.outfit_buy, outfit.priceTokens)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                equipped -> EmeraldHero
                                owned -> TextPrimary
                                locked100 -> ViceSunsetGold
                                canAfford -> ComicInk
                                else -> TextMuted
                            },
                            maxLines = 1
                        )
                    }
                }
        }
    }
}

@Composable
private fun HeroSelectorCard(
    hero: HeroType,
    heroLevel: Int,
    outfit: HeroOutfit,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val outfitColor = outfit.primaryColor
    ComicPanel(
        modifier = Modifier
            .width(126.dp)
            .clickable(onClick = onClick)
            .testTag("hero_card_${hero.id}"),
        backgroundColor = if (isSelected) SurfaceCard else SurfaceCard.copy(alpha = 0.72f),
        borderColor = if (isSelected) outfitColor else SurfaceCardBorder,
        borderWidth = if (isSelected) 2.5.dp else 1.5.dp,
        shadowOffset = if (isSelected) 4.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Hero3DViewer(
                hero = hero,
                outfit = outfit,
                autoRotate = isSelected,
                allowDragRotate = false,
                showPedestal = true,
                cornerRadius = 12.dp,
                borderWidth = if (isSelected) 2.dp else 1.dp,
                contentDescriptionText = stringResource(R.string.cd_hero_portrait, hero.displayName),
                modifier = Modifier.size(84.dp)
            )
            Text(
                text = hero.displayName,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) outfitColor else TextPrimary,
                maxLines = 1
            )
            ComicBadge(
                text = "NV. $heroLevel",
                backgroundColor = if (isSelected) outfitColor else SurfaceCardBorder,
                contentColor = if (isSelected) ComicInk else TextSecondary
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
        PowerId.HYPER_CORE -> Icons.Filled.LocalFireDepartment
        PowerId.STARLIGHT_AEGIS -> Icons.Filled.Shield
        PowerId.QUANTUM_DRIVE -> Icons.Filled.Speed
        PowerId.GALACTIC_STORM -> Icons.Filled.Bolt
        PowerId.GOD_MODE_TITAN -> Icons.Filled.Star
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
