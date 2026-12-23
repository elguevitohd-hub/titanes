package com.example.game.model

object GameCatalog {

    val mainMissions: List<MissionDefinition> = listOf(
        MissionDefinition(
            id = "main_1",
            chapter = 1,
            type = MissionType.MAIN,
            title = "Alerta en el Centro",
            description = "Un comando aéreo saquea Plaza Central. Derríbalos y detén al Dron Comandante.",
            district = CityDistrict.CENTRO_SOLAR,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 180,
            difficulty = 1,
            villain = VillainType.DRONE_COMMANDER,
            prerequisiteId = null
        ),
        MissionDefinition(
            id = "main_2",
            chapter = 2,
            type = MissionType.MAIN,
            title = "Apagón en Torre Voltio",
            description = "Electro-Mente sobrecarga la red eléctrica con pulsos EMP. ¡Restaura la energía!",
            district = CityDistrict.TORRE_VOLTIO,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 280,
            difficulty = 2,
            villain = VillainType.ELECTRO_MIND,
            prerequisiteId = "main_1"
        ),
        MissionDefinition(
            id = "main_3",
            chapter = 3,
            type = MissionType.MAIN,
            title = "Asedio en Puerto Negro",
            description = "Titán de Hierro bloquea los muelles con blindaje reactivo y lluvia de misiles.",
            district = CityDistrict.PUERTO_NEGRO,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 380,
            difficulty = 3,
            villain = VillainType.IRON_TITAN,
            prerequisiteId = "main_2"
        ),
        MissionDefinition(
            id = "main_4",
            chapter = 4,
            type = MissionType.MAIN,
            title = "Eclipse sobre Metrópolis",
            description = "La Emperatriz Umbra cubre el cielo con clones sombríos y un rayo de eclipse.",
            district = CityDistrict.OBSERVATORIO_NOVA,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 500,
            difficulty = 3,
            villain = VillainType.EMPRESS_UMBRA,
            prerequisiteId = "main_3"
        ),
        MissionDefinition(
            id = "main_5",
            chapter = 5,
            type = MissionType.MAIN,
            title = "Traición en la Bóveda",
            description = "El Centinela Solar corrompido toma Bóveda Áurea con energía robada.",
            district = CityDistrict.BOVEDA_AUREA,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 620,
            difficulty = 4,
            villain = VillainType.SOLAR_SENTINEL,
            prerequisiteId = "main_4"
        ),
        MissionDefinition(
            id = "main_6",
            chapter = 6,
            type = MissionType.MAIN,
            title = "Fisura Temporal",
            description = "Crono-Vórtice abre portales en el Observatorio amenazando toda la línea de tiempo.",
            district = CityDistrict.OBSERVATORIO_NOVA,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 740,
            difficulty = 4,
            villain = VillainType.CHRONO_VORTEX,
            prerequisiteId = "main_5"
        ),
        MissionDefinition(
            id = "main_7",
            chapter = 7,
            type = MissionType.MAIN,
            title = "Inferno en Puerto Negro",
            description = "El Señor Carmesí dirige un ejército de sombras y misiles contra la ciudad.",
            district = CityDistrict.PUERTO_NEGRO,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 860,
            difficulty = 4,
            villain = VillainType.CRIMSON_OVERLORD,
            prerequisiteId = "main_6"
        ),
        MissionDefinition(
            id = "main_8",
            chapter = 8,
            type = MissionType.MAIN,
            title = "La Batalla por Metrópolis",
            description = "Enfrenta al Nexo Omega antes de que apague la ciudad para siempre.",
            district = CityDistrict.CENTRO_SOLAR,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 1100,
            difficulty = 4,
            villain = VillainType.OMEGA_NEXUS,
            prerequisiteId = "main_7"
        ),
        MissionDefinition(
            id = "main_9",
            chapter = 9,
            type = MissionType.MAIN,
            title = "Tormenta Cero",
            description = "Espectro Glacial congela Torre Voltio con ventiscas y pulsos EMP helados.",
            district = CityDistrict.TORRE_VOLTIO,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 1220,
            difficulty = 4,
            villain = VillainType.FROST_SPECTER,
            prerequisiteId = "main_8"
        ),
        MissionDefinition(
            id = "main_10",
            chapter = 10,
            type = MissionType.MAIN,
            title = "Veneno en Puerto Negro",
            description = "Víbora Tóxica libera clones ácidos y agujas venenosas en los muelles.",
            district = CityDistrict.PUERTO_NEGRO,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 1350,
            difficulty = 4,
            villain = VillainType.VENOM_VIPER,
            prerequisiteId = "main_9"
        ),
        MissionDefinition(
            id = "main_11",
            chapter = 11,
            type = MissionType.MAIN,
            title = "Juicio del Vacío",
            description = "Enfrenta al Arquitecto del Vacío en el Observatorio antes de que abra el siguiente arco.",
            district = CityDistrict.OBSERVATORIO_NOVA,
            objectiveType = ObjectiveType.DEFEAT_VILLAIN,
            targetCount = 1,
            xpReward = 1600,
            difficulty = 4,
            villain = VillainType.VOID_ARCHITECT,
            prerequisiteId = "main_10"
        )
    ) + generateExtendedCampaignChapters()

    private fun generateExtendedCampaignChapters(): List<MissionDefinition> {
        val villains = VillainType.entries
        val districts = CityDistrict.entries
        val arcNames = listOf(
            "Eco del Eclipse",
            "Asedio Industrial",
            "Tormenta Criogénica",
            "Guerra del Vacío",
            "Ascensión Final",
            "Era Neón",
            "Sombra Suprema",
            "Horizonte Infinito"
        )
        return (12..PlayerProgress.MAX_LEVEL).map { ch ->
            val v = villains[(ch - 1) % villains.size]
            val d = districts[(ch - 1) % districts.size]
            val arcIdx = ((ch - 12) / 18).coerceIn(0, arcNames.lastIndex)
            val arc = arcNames[arcIdx]
            val diff = when {
                ch < 16 -> 3
                ch < 40 -> 4
                else -> 5
            }
            val title = when (ch) {
                20 -> "Crisis de la Red"
                30 -> "Fractura de Metrópolis"
                40 -> "Ocaso de los Titanes"
                50 -> "Batalla Suprema: Nivel 50"
                75 -> "Colapso Solar: Nivel 75"
                100 -> "Guerra Centenaria: Nivel 100"
                125 -> "Dominio del Vacío: Nivel 125"
                150 -> "Batalla Definitiva: Nivel 150"
                else -> "$arc ${ch - 11}"
            }
            val desc = "${v.displayName} regresa reforzado en ${d.displayName} (Nivel $ch). ¡Su poder está sincronizado con el nivel de tu héroe!"
            MissionDefinition(
                id = "main_$ch",
                chapter = ch,
                type = MissionType.MAIN,
                title = title,
                description = desc,
                district = d,
                objectiveType = ObjectiveType.DEFEAT_VILLAIN,
                targetCount = 1,
                xpReward = (560 + ch * 18).coerceAtMost(3200),
                difficulty = diff,
                villain = v,
                prerequisiteId = "main_${ch - 1}",
                recommendedLevel = ch
            )
        }
    }

    val sideMissionTemplates: List<MissionDefinition> = listOf(
        MissionDefinition(
            id = "side_thieves",
            chapter = 0,
            type = MissionType.SIDE,
            title = "Asalto en Bóveda Áurea",
            description = "Intercepta a los drones ladrones antes de que escapen con el botín.",
            district = CityDistrict.BOVEDA_AUREA,
            objectiveType = ObjectiveType.INTERCEPT_THIEVES,
            targetCount = 7,
            xpReward = 145,
            difficulty = 1,
            storyVillainName = "Saqueador Alfa",
            timeLimitSec = 50,
            minLevel = 1
        ),
        MissionDefinition(
            id = "side_ambush",
            chapter = 0,
            type = MissionType.SIDE,
            title = "Emboscada Sombra",
            description = "Patrulla los tejados y elimina a toda la escuadra de cazas nocturnos.",
            district = CityDistrict.CENTRO_SOLAR,
            objectiveType = ObjectiveType.DEFEAT_WAVE,
            targetCount = 14,
            xpReward = 165,
            difficulty = 1,
            storyVillainName = "Cazador Nocturno",
            timeLimitSec = null,
            minLevel = 1
        ),
        MissionDefinition(
            id = "side_cores",
            chapter = 0,
            type = MissionType.SIDE,
            title = "Núcleos Inestables",
            description = "Destruye los 3 reactores de plasma antes de que detonen en la ciudad.",
            district = CityDistrict.PUERTO_NEGRO,
            objectiveType = ObjectiveType.DESTROY_CORES,
            targetCount = 3,
            xpReward = 185,
            difficulty = 2,
            storyVillainName = "Doctor Pulso",
            timeLimitSec = 42,
            minLevel = 2
        ),
        MissionDefinition(
            id = "side_civilians",
            chapter = 0,
            type = MissionType.SIDE,
            title = "Escolta Aérea",
            description = "Protege a los drones de auxilio mientras repeles la emboscada enemiga.",
            district = CityDistrict.TORRE_VOLTIO,
            objectiveType = ObjectiveType.PROTECT_CIVILIANS,
            targetCount = 14,
            xpReward = 205,
            difficulty = 2,
            storyVillainName = "Capitana Escarlata",
            timeLimitSec = null,
            minLevel = 3
        ),
        MissionDefinition(
            id = "side_blackmarket",
            chapter = 0,
            type = MissionType.SIDE,
            title = "Contrabando de Plasma",
            description = "Frena el convoy clandestino enviado por el Dron Comandante.",
            district = CityDistrict.PUERTO_NEGRO,
            objectiveType = ObjectiveType.INTERCEPT_THIEVES,
            targetCount = 9,
            xpReward = 230,
            difficulty = 3,
            storyVillainName = "Dron Comandante",
            timeLimitSec = 44,
            minLevel = 5
        ),
        MissionDefinition(
            id = "side_reactor_storm",
            chapter = 0,
            type = MissionType.SIDE,
            title = "Tormenta en la Subestación",
            description = "Desactiva los reactores sobrecargados que planea detonar Electro-Mente.",
            district = CityDistrict.TORRE_VOLTIO,
            objectiveType = ObjectiveType.DESTROY_CORES,
            targetCount = 3,
            xpReward = 260,
            difficulty = 3,
            storyVillainName = "Electro-Mente",
            timeLimitSec = 36,
            minLevel = 8
        ),
        MissionDefinition(
            id = "side_sky_rescue",
            chapter = 0,
            type = MissionType.SIDE,
            title = "Rescate en las Alturas",
            description = "Escolta los drones médicos bajo fuego de la artillería del Titán de Hierro.",
            district = CityDistrict.OBSERVATORIO_NOVA,
            objectiveType = ObjectiveType.PROTECT_CIVILIANS,
            targetCount = 16,
            xpReward = 295,
            difficulty = 4,
            storyVillainName = "Titán de Hierro",
            timeLimitSec = null,
            minLevel = 12
        ),
        MissionDefinition(
            id = "side_elite_patrol",
            chapter = 0,
            type = MissionType.SIDE,
            title = "Cacería de Élite",
            description = "Enfrenta la oleada de élite enviada por la Emperatriz Umbra.",
            district = CityDistrict.BOVEDA_AUREA,
            objectiveType = ObjectiveType.DEFEAT_WAVE,
            targetCount = 24,
            xpReward = 340,
            difficulty = 4,
            storyVillainName = "Emperatriz Umbra",
            timeLimitSec = null,
            minLevel = 18
        )
    )

    fun isMainUnlocked(
        mission: MissionDefinition,
        completedMainIds: Set<String>,
        playerLevel: Int = 1
    ): Boolean {
        val levelOk = playerLevel >= mission.recommendedLevel
        val req = mission.prerequisiteId ?: return levelOk
        return levelOk && completedMainIds.contains(req)
    }

    /**
     * Returns only main missions available at the player's current level, plus one upcoming
     * teaser mission so the campaign expands visibly as you level up toward level 50.
     */
    fun visibleMainMissions(
        completedMainIds: Set<String>,
        playerLevel: Int
    ): List<MissionDefinition> {
        val available = mainMissions.filter { it.recommendedLevel <= playerLevel || completedMainIds.contains(it.id) }
        val nextLocked = mainMissions.firstOrNull { it.recommendedLevel > playerLevel && !completedMainIds.contains(it.id) }
        return if (nextLocked != null) available + nextLocked else available
    }

    fun activeSideMissions(rotationSeed: Int, playerLevel: Int = 1): List<MissionDefinition> {
        val lvl = playerLevel.coerceIn(1, PlayerProgress.MAX_LEVEL)
        val districts = CityDistrict.entries
        val eligible = sideMissionTemplates.filter { it.minLevel <= lvl }
            .ifEmpty { sideMissionTemplates.take(2) }
        val scaledDifficulty = when {
            lvl < 5 -> 1
            lvl < 12 -> 2
            lvl < 22 -> 3
            lvl < 35 -> 4
            else -> 5
        }
        return eligible.mapIndexed { idx, template ->
            val shiftedDistrict = districts[(idx + rotationSeed) % districts.size]
            val titleSuffix = when (template.id) {
                "side_thieves" -> "Robo en ${shiftedDistrict.displayName}"
                "side_cores" -> "Bombas en ${shiftedDistrict.displayName}"
                "side_civilians" -> "Rescate en ${shiftedDistrict.displayName}"
                "side_ambush" -> "Emboscada en ${shiftedDistrict.displayName}"
                "side_blackmarket" -> "Contrabando en ${shiftedDistrict.displayName}"
                "side_reactor_storm" -> "Subestación en ${shiftedDistrict.displayName}"
                "side_sky_rescue" -> "Evacuación en ${shiftedDistrict.displayName}"
                "side_elite_patrol" -> "Élite en ${shiftedDistrict.displayName}"
                else -> template.title
            }
            val bonusTarget = when (template.objectiveType) {
                ObjectiveType.DEFEAT_WAVE -> (lvl / 5).coerceAtMost(10)
                ObjectiveType.INTERCEPT_THIEVES -> (lvl / 10).coerceAtMost(4)
                ObjectiveType.PROTECT_CIVILIANS -> (lvl / 8).coerceAtMost(6)
                ObjectiveType.DESTROY_CORES -> (lvl / 20).coerceAtMost(2)
                ObjectiveType.DEFEAT_VILLAIN -> 0
            }
            val scaledXp = template.xpReward + (lvl - 1) * 18
            template.copy(
                id = "${template.id}_${rotationSeed}_lv$lvl",
                district = shiftedDistrict,
                title = titleSuffix,
                targetCount = template.targetCount + bonusTarget,
                xpReward = scaledXp,
                difficulty = maxOf(template.difficulty, scaledDifficulty).coerceAtMost(5),
                recommendedLevel = lvl
            )
        }
    }

    fun nextRecommendedMission(
        completedMainIds: Set<String>,
        playerLevel: Int = 1
    ): MissionDefinition {
        return mainMissions.firstOrNull {
            !completedMainIds.contains(it.id) && isMainUnlocked(it, completedMainIds, playerLevel)
        } ?: mainMissions.lastOrNull {
            isMainUnlocked(it, completedMainIds, playerLevel)
        } ?: mainMissions.first()
    }
}
