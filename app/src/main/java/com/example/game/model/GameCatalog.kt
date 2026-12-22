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
            "Ascensión Final"
        )
        return (12..PlayerProgress.MAX_LEVEL).map { ch ->
            val v = villains[(ch - 1) % villains.size]
            val d = districts[(ch - 1) % districts.size]
            val arcIdx = ((ch - 12) / 8).coerceIn(0, arcNames.lastIndex)
            val arc = arcNames[arcIdx]
            val diff = when {
                ch < 16 -> 3
                ch < 28 -> 4
                else -> 5
            }
            val title = when (ch) {
                20 -> "Crisis de la Red"
                30 -> "Fractura de Metrópolis"
                40 -> "Ocaso de los Titanes"
                50 -> "Batalla Definitiva: Nivel 50"
                else -> "$arc ${ch - 11}"
            }
            val desc = "${v.displayName} regresa reforzado en ${d.displayName} (Nivel $ch). ¡Su poder está sincronizado con tu nivel!"
            MissionDefinition(
                id = "main_$ch",
                chapter = ch,
                type = MissionType.MAIN,
                title = title,
                description = desc,
                district = d,
                objectiveType = ObjectiveType.DEFEAT_VILLAIN,
                targetCount = 1,
                xpReward = (560 + ch * 32).coerceAtMost(2400),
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
            targetCount = 8,
            xpReward = 145,
            difficulty = 2,
            storyVillainName = "Saqueador Alfa",
            timeLimitSec = 48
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
            xpReward = 175,
            difficulty = 3,
            storyVillainName = "Doctor Pulso",
            timeLimitSec = 38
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
            xpReward = 185,
            difficulty = 3,
            storyVillainName = "Capitana Escarlata",
            timeLimitSec = null
        ),
        MissionDefinition(
            id = "side_ambush",
            chapter = 0,
            type = MissionType.SIDE,
            title = "Emboscada Sombra",
            description = "Patrulla los tejados y elimina a toda la escuadra de cazas nocturnos.",
            district = CityDistrict.CENTRO_SOLAR,
            objectiveType = ObjectiveType.DEFEAT_WAVE,
            targetCount = 18,
            xpReward = 165,
            difficulty = 3,
            storyVillainName = "Cazador Nocturno",
            timeLimitSec = null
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
            xpReward = 205,
            difficulty = 3,
            storyVillainName = "Dron Comandante",
            timeLimitSec = 44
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
            xpReward = 225,
            difficulty = 4,
            storyVillainName = "Electro-Mente",
            timeLimitSec = 34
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
            xpReward = 240,
            difficulty = 4,
            storyVillainName = "Titán de Hierro",
            timeLimitSec = null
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
            xpReward = 270,
            difficulty = 4,
            storyVillainName = "Emperatriz Umbra",
            timeLimitSec = null
        )
    )

    fun isMainUnlocked(mission: MissionDefinition, completedMainIds: Set<String>): Boolean {
        val req = mission.prerequisiteId ?: return true
        return completedMainIds.contains(req)
    }

    fun activeSideMissions(rotationSeed: Int): List<MissionDefinition> {
        val districts = CityDistrict.entries
        return sideMissionTemplates.mapIndexed { idx, template ->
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
            template.copy(
                id = "${template.id}_$rotationSeed",
                district = shiftedDistrict,
                title = titleSuffix
            )
        }
    }

    fun nextRecommendedMission(completedMainIds: Set<String>): MissionDefinition {
        return mainMissions.firstOrNull {
            !completedMainIds.contains(it.id) && isMainUnlocked(it, completedMainIds)
        } ?: mainMissions.last()
    }
}
