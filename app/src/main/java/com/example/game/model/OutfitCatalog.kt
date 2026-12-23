package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.ViceAqua
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceSunsetGold
import com.example.ui.theme.VoltBlue
import com.example.ui.theme.VoltCyan

data class HeroOutfit(
    val id: String,
    val heroId: String,
    val name: String,
    val rarityLabel: String,
    val priceTokens: Int,
    val primaryColor: Color,
    val accentColor: Color,
    val coreColor: Color,
    val helmetColor: Color,
    val visorColor: Color,
    val isDefault: Boolean = false,
    val requiresFullCompletion: Boolean = false
)

object OutfitCatalog {
    val allOutfits: List<HeroOutfit> = listOf(
        // SOLARIUS
        HeroOutfit(
            id = "solarius_classic",
            heroId = HeroType.SOLARIUS.id,
            name = "Sol Clásico",
            rarityLabel = "BASE",
            priceTokens = 0,
            primaryColor = SolarGold,
            accentColor = SolarCrimson,
            coreColor = SolarGold,
            helmetColor = Color(0xFFDCE6FF),
            visorColor = Color.White,
            isDefault = true
        ),
        HeroOutfit(
            id = "solarius_vice",
            heroId = HeroType.SOLARIUS.id,
            name = "Vice Atardecer",
            rarityLabel = "VICE",
            priceTokens = 15,
            primaryColor = ViceSunsetGold,
            accentColor = ViceHotPink,
            coreColor = ViceAqua,
            helmetColor = Color(0xFFFFE5F1),
            visorColor = ViceAqua
        ),
        HeroOutfit(
            id = "solarius_obsidian",
            heroId = HeroType.SOLARIUS.id,
            name = "Eclipse Dorado",
            rarityLabel = "ÉPICO",
            priceTokens = 25,
            primaryColor = Color(0xFFFFC400),
            accentColor = Color(0xFF1F1630),
            coreColor = Color(0xFFFF5252),
            helmetColor = Color(0xFF2B2240),
            visorColor = Color(0xFFFFC400)
        ),
        HeroOutfit(
            id = "solarius_arctic",
            heroId = HeroType.SOLARIUS.id,
            name = "Alba Polar",
            rarityLabel = "RARO",
            priceTokens = 45,
            primaryColor = Color(0xFFE0F7FA),
            accentColor = Color(0xFF00B8D4),
            coreColor = SolarGold,
            helmetColor = Color.White,
            visorColor = SolarGold
        ),
        HeroOutfit(
            id = "solarius_omega",
            heroId = HeroType.SOLARIUS.id,
            name = "Fénix Supremo",
            rarityLabel = "LEYENDA",
            priceTokens = 70,
            primaryColor = Color(0xFFFF6D00),
            accentColor = Color(0xFFB71C1C),
            coreColor = Color(0xFFFFEA00),
            helmetColor = Color(0xFFFFB300),
            visorColor = Color(0xFFFFEA00)
        ),
        HeroOutfit(
            id = "solarius_centurion_100",
            heroId = HeroType.SOLARIUS.id,
            name = "Emperador 100%",
            rarityLabel = "100%",
            priceTokens = 0,
            primaryColor = Color(0xFFFFF8E1),
            accentColor = Color(0xFFFF2E93),
            coreColor = Color(0xFFFFD600),
            helmetColor = Color(0xFFFFD600),
            visorColor = Color(0xFF00F5D4),
            requiresFullCompletion = true
        ),

        // CENTELLA
        HeroOutfit(
            id = "centella_classic",
            heroId = HeroType.CENTELLA.id,
            name = "Rayo Clásico",
            rarityLabel = "BASE",
            priceTokens = 0,
            primaryColor = VoltCyan,
            accentColor = VoltBlue,
            coreColor = VoltCyan,
            helmetColor = Color(0xFFDCE6FF),
            visorColor = Color.White,
            isDefault = true
        ),
        HeroOutfit(
            id = "centella_neon",
            heroId = HeroType.CENTELLA.id,
            name = "Pulso Neón",
            rarityLabel = "VICE",
            priceTokens = 15,
            primaryColor = Color(0xFF00F5D4),
            accentColor = ViceHotPink,
            coreColor = ViceSunsetGold,
            helmetColor = Color(0xFFE0FFF9),
            visorColor = ViceHotPink
        ),
        HeroOutfit(
            id = "centella_stealth",
            heroId = HeroType.CENTELLA.id,
            name = "Sombra Voltio",
            rarityLabel = "ÉPICO",
            priceTokens = 25,
            primaryColor = Color(0xFF26324A),
            accentColor = Color(0xFF00E5FF),
            coreColor = Color(0xFF00E5FF),
            helmetColor = Color(0xFF141C2B),
            visorColor = Color(0xFF00E5FF)
        ),
        HeroOutfit(
            id = "centella_plasma",
            heroId = HeroType.CENTELLA.id,
            name = "Tormenta Solar",
            rarityLabel = "RARO",
            priceTokens = 45,
            primaryColor = Color(0xFFFFEA00),
            accentColor = Color(0xFF2979FF),
            coreColor = Color(0xFFFFFFFF),
            helmetColor = Color(0xFFFFF59D),
            visorColor = Color(0xFF00E5FF)
        ),
        HeroOutfit(
            id = "centella_hyper",
            heroId = HeroType.CENTELLA.id,
            name = "Hipervelocidad",
            rarityLabel = "LEYENDA",
            priceTokens = 70,
            primaryColor = Color(0xFF76FF03),
            accentColor = Color(0xFF00B0FF),
            coreColor = Color(0xFFE0FF8C),
            helmetColor = Color(0xFF1A2E20),
            visorColor = Color(0xFF76FF03)
        ),
        HeroOutfit(
            id = "centella_centurion_100",
            heroId = HeroType.CENTELLA.id,
            name = "Leyenda 100%",
            rarityLabel = "100%",
            priceTokens = 0,
            primaryColor = Color(0xFFE0FFFF),
            accentColor = Color(0xFFFFD600),
            coreColor = Color(0xFF00F5D4),
            helmetColor = Color(0xFFFFD600),
            visorColor = Color(0xFFFF2E93),
            requiresFullCompletion = true
        ),

        // VÓRTICE
        HeroOutfit(
            id = "vortice_classic",
            heroId = HeroType.VORTICE.id,
            name = "Cosmos Clásico",
            rarityLabel = "BASE",
            priceTokens = 0,
            primaryColor = NovaViolet,
            accentColor = NovaMagenta,
            coreColor = NovaMagenta,
            helmetColor = Color(0xFFDCE6FF),
            visorColor = Color.White,
            isDefault = true
        ),
        HeroOutfit(
            id = "vortice_miami",
            heroId = HeroType.VORTICE.id,
            name = "Noche Miami",
            rarityLabel = "VICE",
            priceTokens = 15,
            primaryColor = ViceHotPink,
            accentColor = ViceAqua,
            coreColor = ViceSunsetGold,
            helmetColor = Color(0xFFFFEAF5),
            visorColor = ViceAqua
        ),
        HeroOutfit(
            id = "vortice_void",
            heroId = HeroType.VORTICE.id,
            name = "Abismo Estelar",
            rarityLabel = "ÉPICO",
            priceTokens = 25,
            primaryColor = Color(0xFF2A144D),
            accentColor = Color(0xFFE040FB),
            coreColor = Color(0xFF00E5FF),
            helmetColor = Color(0xFF120824),
            visorColor = Color(0xFFE040FB)
        ),
        HeroOutfit(
            id = "vortice_imperial",
            heroId = HeroType.VORTICE.id,
            name = "Monarca Áureo",
            rarityLabel = "RARO",
            priceTokens = 45,
            primaryColor = Color(0xFFD500F9),
            accentColor = SolarGold,
            coreColor = SolarGold,
            helmetColor = Color(0xFFF3E5F5),
            visorColor = SolarGold
        ),
        HeroOutfit(
            id = "vortice_astral",
            heroId = HeroType.VORTICE.id,
            name = "Singularidad",
            rarityLabel = "LEYENDA",
            priceTokens = 70,
            primaryColor = Color(0xFFEDE7F6),
            accentColor = Color(0xFF651FFF),
            coreColor = ViceAqua,
            helmetColor = Color.White,
            visorColor = Color(0xFF651FFF)
        ),
        HeroOutfit(
            id = "vortice_centurion_100",
            heroId = HeroType.VORTICE.id,
            name = "Soberano 100%",
            rarityLabel = "100%",
            priceTokens = 0,
            primaryColor = Color(0xFF1B0A35),
            accentColor = Color(0xFFFFD600),
            coreColor = Color(0xFF00F5D4),
            helmetColor = Color(0xFFFFD600),
            visorColor = Color(0xFF00F5D4),
            requiresFullCompletion = true
        )
    )

    val purchasableOutfits: List<HeroOutfit> =
        allOutfits.filter { !it.isDefault && !it.requiresFullCompletion }

    fun outfitsFor(hero: HeroType): List<HeroOutfit> =
        allOutfits.filter { it.heroId == hero.id }

    fun defaultFor(hero: HeroType): HeroOutfit =
        allOutfits.first { it.heroId == hero.id && it.isDefault }

    fun byId(id: String?): HeroOutfit? =
        if (id == null) null else allOutfits.firstOrNull { it.id == id }

    fun resolveEquipped(
        hero: HeroType,
        equippedMap: Map<String, String>,
        isGameComplete100: Boolean = false
    ): HeroOutfit {
        val id = equippedMap[hero.id]
        val found = byId(id)
        if (found != null && found.heroId == hero.id) {
            if (!found.requiresFullCompletion || isGameComplete100) return found
        }
        return defaultFor(hero)
    }
}
