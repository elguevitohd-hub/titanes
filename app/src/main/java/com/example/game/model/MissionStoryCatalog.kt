package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarCrimson
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VoltCyan

/**
 * Provides bespoke comic-book pre-battle dialogues and post-battle epilogues between the
 * selected superhero and the mission's villain for every main and side mission.
 */
object MissionStoryCatalog {

    private fun heroVoice(hero: HeroType): Pair<Float, Float> = when (hero) {
        HeroType.SOLARIUS -> 0.96f to 1.06f
        HeroType.CENTELLA -> 1.24f to 1.20f
        HeroType.VORTICE -> 0.78f to 0.95f
    }

    private fun heroReply(hero: HeroType, solar: String, volt: String, nova: String): String = when (hero) {
        HeroType.SOLARIUS -> solar
        HeroType.CENTELLA -> volt
        HeroType.VORTICE -> nova
    }

    private fun lineHero(hero: HeroType, text: String): StoryLine {
        val (p, r) = heroVoice(hero)
        return StoryLine(
            speakerName = hero.displayName,
            speakerIsHero = true,
            text = text,
            accentColor = hero.primaryColor,
            pitch = p,
            rate = r,
            speakerKey = hero.id
        )
    }

    private fun lineVillain(
        name: String,
        color: Color,
        pitch: Float,
        rate: Float,
        text: String,
        key: String = ""
    ): StoryLine = StoryLine(
        speakerName = name,
        speakerIsHero = false,
        text = text,
        accentColor = color,
        pitch = pitch,
        rate = rate,
        speakerKey = key
    )

    fun storyFor(mission: MissionDefinition, hero: HeroType): MissionStory {
        val key = if (mission.type == MissionType.SIDE) {
            mission.id.substringBefore("_lv").substringBeforeLast("_")
        } else {
            mission.id
        }
        return when (key) {
            // ==================== 8 MAIN STORY CHAPTERS ====================
            "main_1" -> {
                val vn = "Dron Comandante"
                val vc = VillainType.DRONE_COMMANDER.primaryColor
                MissionStory(
                    villainName = vn,
                    villainTitle = "CAPÍTULO 1 • PLAZA CENTRAL",
                    villainColor = vc,
                    introLines = listOf(
                        lineVillain(vn, vc, 0.72f, 0.96f, "Plaza Central ahora es territorio de mi enjambre. ¡Entreguen los generadores o caerá la torre!"),
                        lineHero(hero, heroReply(hero,
                            "¡Suéltalos, chatarra! Metrópolis no se rinde ante un ejército de drones.",
                            "¿Un enjambre? ¡Perfecto! Me encanta desarmar robots en un parpadeo.",
                            "Tus circuitos se quebran ante la gravedad. Retírate mientras puedas."
                        )),
                        lineVillain(vn, vc, 0.72f, 0.96f, "¡Escudo giratorio al máximo! Veremos cuánto resistes.")
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡Plaza Central despejada! Pero algo me dice que alguien más dio la orden…",
                        "¡Uf, eso fue rápido! Revisaré la señal que controlaba esos drones.",
                        "El comandante cayó, aunque detecto un pulso eléctrico oculto en la torre."
                    )),
                    defeatLine = lineVillain(vn, vc, 0.72f, 0.96f, "¡Victoria para la colmena! Regresa cuando tengas más potencia.")
                )
            }
            "main_2" -> {
                val vn = "Electro-Mente"
                val vc = VillainType.ELECTRO_MIND.primaryColor
                MissionStory(
                    villainName = vn,
                    villainTitle = "CAPÍTULO 2 • TORRE VOLTIO",
                    villainColor = vc,
                    introLines = listOf(
                        lineVillain(vn, vc, 1.12f, 1.12f, "¡Fui yo quien activó los drones! Y ahora dejaré a toda Metrópolis a oscuras."),
                        lineHero(hero, heroReply(hero,
                            "¡Electro-Mente! Con mi luz solar ni tu apagón podrá detenernos.",
                            "¡Robar energía eléctrica frente a mí fue tu peor error!",
                            "Tu tormenta artificial es caótica. La apagaré en silencio."
                        )),
                        lineVillain(vn, vc, 1.12f, 1.12f, "¡Prueba mi pulso electromagnético y quédate sin impulso!")
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡Red restaurada! Sin embargo, el Titán de Hierro acaba de cerrar los muelles.",
                        "¡Toma voltaje de verdad! Ahora a detener el bloqueo en Puerto Negro.",
                        "La energía fluye en paz de nuevo. Puerto Negro será nuestro próximo paso."
                    )),
                    defeatLine = lineVillain(vn, vc, 1.12f, 1.12f, "¡Ja! Tu traje se apagó antes que mis turbinas.")
                )
            }
            "main_3" -> {
                val vn = "Titán de Hierro"
                val vc = VillainType.IRON_TITAN.primaryColor
                MissionStory(
                    villainName = vn,
                    villainTitle = "CAPÍTULO 3 • PUERTO NEGRO",
                    villainColor = vc,
                    introLines = listOf(
                        lineVillain(vn, vc, 0.62f, 0.88f, "¡Nadie cruza Puerto Negro! Este cargamento de núcleos es para nuestra emperatriz."),
                        lineHero(hero, heroReply(hero,
                            "¿Blindaje reactivo? ¡Pues verás el calor de una Supernova!",
                            "Entre más pesado seas, más lento te mueves. ¡A esquivar misiles!",
                            "Ni el acero más denso escapa al peso de un agujero negro."
                        )),
                        lineVillain(vn, vc, 0.62f, 0.88f, "¡Artillería lista! ¡Lluvia de misiles!")
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡Muelle liberado! Dijo 'nuestra emperatriz'… debemos subir al Observatorio.",
                        "¡Boom! Nada supera la velocidad. Vamos a ver a esa tal Emperatriz.",
                        "Su armadura cedió. La verdadera mente oscura aguarda en las alturas."
                    )),
                    defeatLine = lineVillain(vn, vc, 0.62f, 0.88f, "¡Mi hierro no se doblega! Puerto Negro sigue bajo mi mando.")
                )
            }
            "main_4" -> {
                val vn = "Emperatriz Umbra"
                val vc = VillainType.EMPRESS_UMBRA.primaryColor
                MissionStory(
                    villainName = vn,
                    villainTitle = "CAPÍTULO 4 • OBSERVATORIO NOVA",
                    villainColor = vc,
                    introLines = listOf(
                        lineVillain(vn, vc, 0.88f, 0.92f, "Has derrotado a mis generales, titán. Ahora contemplarás el eclipse eterno."),
                        lineHero(hero, heroReply(hero,
                            "¡Tu oscuridad no apagará el corazón de Metrópolis!",
                            "¿Clones de sombra? ¡Más objetivos para mi tormenta!",
                            "Conozco el vacío mejor que tú, Emperatriz. Tus ilusiones terminan hoy."
                        )),
                        lineVillain(vn, vc, 0.88f, 0.92f, "¡Contemplad mis clones y el rayo de eclipse!")
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡Cielo despejado! Espera… se activó una señal dorada en Bóveda Áurea.",
                        "¡Qué batalla! Pero las alertas dicen que un guardián solar se rebeló.",
                        "La Emperatriz cayó, mas una energía solar corrupta despierta en la Bóveda."
                    )),
                    defeatLine = lineVillain(vn, vc, 0.88f, 0.92f, "La noche ahora me pertenece. Nadie recuerda la luz.")
                )
            }
            "main_5" -> {
                val vn = "Centinela Solar"
                val vc = VillainType.SOLAR_SENTINEL.primaryColor
                MissionStory(
                    villainName = vn,
                    villainTitle = "CAPÍTULO 5 • BÓVEDA ÁUREA",
                    villainColor = vc,
                    introLines = listOf(
                        lineVillain(vn, vc, 0.82f, 0.98f, "Fui creado para proteger esta ciudad… ¡ahora yo decido quién merece la luz!"),
                        lineHero(hero, heroReply(hero,
                            "¡El poder solar es para salvar vidas, no para gobernar con miedo!",
                            "¡Estás sobrecalentado, Centinela! Déjame enfriarte a rayos.",
                            "Tu luz ciega tu juicio. La gravedad te devolverá a la tierra."
                        )),
                        lineVillain(vn, vc, 0.82f, 0.98f, "¡Siente mis aros solares y mi coraza invencible!")
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "Su núcleo está a salvo. Alerta: el Observatorio reporta grietas en el tiempo.",
                        "¡Por los pelos! Corramos al Observatorio antes de que se rompa el reloj.",
                        "El Centinela descansa, pero Crono-Vórtice ya rasga la realidad."
                    )),
                    defeatLine = lineVillain(vn, vc, 0.82f, 0.98f, "La luz obedece únicamente a los más fuertes.")
                )
            }
            "main_6" -> {
                val vn = "Crono-Vórtice"
                val vc = VillainType.CHRONO_VORTEX.primaryColor
                MissionStory(
                    villainName = vn,
                    villainTitle = "CAPÍTULO 6 • FISURA TEMPORAL",
                    villainColor = vc,
                    introLines = listOf(
                        lineVillain(vn, vc, 0.74f, 0.90f, "Ya he visto todas las líneas del tiempo, héroe. En ninguna ganas esta batalla."),
                        lineHero(hero, heroReply(hero,
                            "¡El futuro se escribe hoy, y Metrópolis seguirá brillando!",
                            "¡Correré tan rápido que romperé tus predicciones!",
                            "El tiempo también se curva ante un verdadero agujero negro."
                        )),
                        lineVillain(vn, vc, 0.74f, 0.90f, "¡Tormenta temporal activada! ¡Desaparece del presente!")
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡La fisura se cerró! Solo quedan las flotas del Señor Carmesí.",
                        "¡Lo logramos! ¡Otro récord contra las leyes del tiempo!",
                        "El presente está intacto. Ahora enfrentaremos el fuego carmesí."
                    )),
                    defeatLine = lineVillain(vn, vc, 0.74f, 0.90f, "Tal como lo predije… tu era ha terminado.")
                )
            }
            "main_7" -> {
                val vn = "Señor Carmesí"
                val vc = VillainType.CRIMSON_OVERLORD.primaryColor
                MissionStory(
                    villainName = vn,
                    villainTitle = "CAPÍTULO 7 • INFERNO EN PUERTO NEGRO",
                    villainColor = vc,
                    introLines = listOf(
                        lineVillain(vn, vc, 0.60f, 0.90f, "¡Metrópolis arderá para que Nexo Omega reclame su trono!"),
                        lineHero(hero, heroReply(hero,
                            "¡No mientras yo respire! Nadie quema esta ciudad.",
                            "¡Tantas explosiones no te salvarán de mi velocidad!",
                            "Tu ambición arde sin control. Es hora de extinguirla."
                        )),
                        lineVillain(vn, vc, 0.60f, 0.90f, "¡Clones sombríos y bombardeo total! ¡Abran fuego!")
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡Carmesí derrotado! Todos los sistemas apuntan al Nexo Omega en el Centro.",
                        "¡Ya casi terminamos! ¡Última parada: el combate final!",
                        "El camino al trono está abierto. Preparemos todo contra Nexo Omega."
                    )),
                    defeatLine = lineVillain(vn, vc, 0.60f, 0.90f, "¡Las cenizas de Metrópolis iluminarán nuestro reinado!")
                )
            }
            "main_8" -> {
                val vn = "Nexo Omega"
                val vc = VillainType.OMEGA_NEXUS.primaryColor
                MissionStory(
                    villainName = vn,
                    villainTitle = "CAPÍTULO FINAL • CENTRO SOLAR",
                    villainColor = vc,
                    introLines = listOf(
                        lineVillain(vn, vc, 0.65f, 0.86f, "Soy la suma de cada villano que venciste. Blindaje, EMP, clones y eclipse: ¡el fin de los Titanes!"),
                        lineHero(hero, heroReply(hero,
                            "¡Los tres Titanes luchamos juntos por cada persona allá abajo! ¡Vamos!",
                            "¡Puedes copiar poderes, pero nunca el corazón de un héroe!",
                            "Aunque reúnes toda la oscuridad, la esperanza de Metrópolis pesa más."
                        )),
                        lineVillain(vn, vc, 0.65f, 0.86f, "¡Protocolo Omega! ¡Arrodíllate ante la perfección!")
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡Nexo Omega destruido! ¡Metrópolis es libre gracias a ti, titán!",
                        "¡SÍ! ¡Lo hicimos! La ciudad entera celebra nuestra victoria.",
                        "La paz regresa al cielo nocturno. Somos los guardianes eternos de Metrópolis."
                    )),
                    defeatLine = lineVillain(vn, vc, 0.65f, 0.86f, "El ciclo se reinicia. Nadie puede vencer al Nexo Omega.", key = VillainType.OMEGA_NEXUS.id)
                )
            }
            "main_9" -> {
                val v = VillainType.FROST_SPECTER
                MissionStory(
                    villainName = v.displayName,
                    villainTitle = "CAPÍTULO 9 • TORRE VOLTIO",
                    villainColor = v.primaryColor,
                    villainKey = v.id,
                    introLines = listOf(
                        lineVillain(v.displayName, v.primaryColor, 1.16f, 0.84f, "Creyeron que vencer a Nexo Omega trajo la paz. Ahora sentirán el cero absoluto.", key = v.id),
                        lineHero(hero, heroReply(hero,
                            "¡Mi calor solar derrite cualquier ventisca! ¡Sal de ahí!",
                            "¿Hielo sobre mis cables? ¡Voy a recalentar esta torre!",
                            "Tu frío no detiene la atracción gravitatoria de mi cosmos."
                        )),
                        lineVillain(v.displayName, v.primaryColor, 1.16f, 0.84f, "¡Ventisca de cristal y EMP helado! ¡Congélate!", key = v.id)
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡Torre Voltio descongelada! Ahora reportan vapores verdes en Puerto Negro.",
                        "¡Demasiado fría para mí! Vamos rápido a los muelles.",
                        "El hielo se quebró. Una nueva amenaza tóxica surge en el puerto."
                    )),
                    defeatLine = lineVillain(v.displayName, v.primaryColor, 1.16f, 0.84f, "Metrópolis dormirá bajo el hielo eterno.", key = v.id)
                )
            }
            "main_10" -> {
                val v = VillainType.VENOM_VIPER
                MissionStory(
                    villainName = v.displayName,
                    villainTitle = "CAPÍTULO 10 • PUERTO NEGRO",
                    villainColor = v.primaryColor,
                    villainKey = v.id,
                    introLines = listOf(
                        lineVillain(v.displayName, v.primaryColor, 1.38f, 1.08f, "¡Bienvenidos a mi laboratorio flotante! Mis víboras sombra ya rodean el puerto.", key = v.id),
                        lineHero(hero, heroReply(hero,
                            "¡No dejaré que tus toxinas lleguen a la ciudad! ¡Retrocede!",
                            "¿Agujas ácidas? ¡A ver si alcanzan mi velocidad!",
                            "Sellaré tus vapores en un vórtice de vacío."
                        )),
                        lineVillain(v.displayName, v.primaryColor, 1.38f, 1.08f, "¡Clones venenosos, ataquen sin piedad!", key = v.id)
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡Muelles purificados! Espera… el cielo sobre el Observatorio se está abriendo.",
                        "¡Puaj, qué desastre! Corre al Observatorio, algo enorme está llegando.",
                        "Víbora Tóxica cayó. El Arquitecto del Vacío desciende sobre la cima."
                    )),
                    defeatLine = lineVillain(v.displayName, v.primaryColor, 1.38f, 1.08f, "Mi veneno siempre encuentra una grieta en tu armadura.", key = v.id)
                )
            }
            "main_11" -> {
                val v = VillainType.VOID_ARCHITECT
                MissionStory(
                    villainName = v.displayName,
                    villainTitle = "CAPÍTULO FINAL • OBSERVATORIO",
                    villainColor = v.primaryColor,
                    villainKey = v.id,
                    introLines = listOf(
                        lineVillain(v.displayName, v.primaryColor, 0.55f, 0.78f, "Yo moví los hilos desde las sombras. Nexo, Umbra y todos fueron solo piezas de mi plan.", key = v.id),
                        lineHero(hero, heroReply(hero,
                            "¡Mientras brille el sol en Metrópolis, nunca borrarás nuestro hogar!",
                            "¡Ningún arquitecto puede rediseñar el valor de esta ciudad!",
                            "Tu vacío es frío y egoísta. El mío protege cada vida allá abajo."
                        )),
                        lineVillain(v.displayName, v.primaryColor, 0.55f, 0.78f, "¡Coraza dimensional, misiles y eclipse total! ¡Desaparece!", key = v.id)
                    ),
                    victoryLine = lineHero(hero, heroReply(hero,
                        "¡El Arquitecto del Vacío fue derrotado! Metrópolis entra en una era dorada.",
                        "¡HISTÓRICO! ¡Rompimos el récord y salvamos el universo entero!",
                        "El horizonte vuelve a brillar en calma. ¡Titanes, misión cumplida!"
                    )),
                    defeatLine = lineVillain(v.displayName, v.primaryColor, 0.55f, 0.78f, "El vacío reclama todo. Tu historia termina aquí.", key = v.id)
                )
            }

            // ==================== 8 SIDE MISSIONS ====================
            "side_thieves" -> sideStory(
                mission, hero,
                villainName = "Saqueador Alfa",
                villainColor = Color(0xFFFF9800),
                pitch = 1.08f, rate = 1.10f,
                vLine1 = "¡Rápido, drones! Vacíen las cajas fuertes antes de que lleguen los Titanes.",
                hLine = heroReply(hero,
                    "¡Demasiado tarde! Ese botín regresa a sus dueños.",
                    "¡Conmigo patrullando, nadie escapa con un solo crédito!",
                    "Sus naves cargadas pesan demasiado para huir de mí."
                ),
                vLine2 = "¡No dejen que nos atrape! ¡A toda potencia!",
                vVictory = "¡Botín recuperado! Excelente trabajo en la patrulla.",
                vDefeat = "¡Ja! Nos llevamos todo el cargamento."
            )
            "side_cores" -> sideStory(
                mission, hero,
                villainName = "Doctor Pulso",
                villainColor = NovaMagenta,
                pitch = 1.16f, rate = 1.06f,
                vLine1 = "¡Mis tres reactores de plasma están al límite! Nadie los desactivará a tiempo.",
                hLine = heroReply(hero,
                    "¡Los destruiré antes de que hieran a un solo ciudadano!",
                    "¿Tres reactores? ¡Dame treinta segundos y asunto resuelto!",
                    "Contendré su energía inestable desde el aire."
                ),
                vLine2 = "¡El reloj avanza, héroe! ¡Disparen las torretas!",
                vVictory = "¡Reactores neutralizados! El distrito respira tranquilo.",
                vDefeat = "¡Mi experimento sí que hizo un gran estruendo!"
            )
            "side_civilians" -> sideStory(
                mission, hero,
                villainName = "Capitana Escarlata",
                villainColor = SolarCrimson,
                pitch = 1.05f, rate = 1.04f,
                vLine1 = "Esos drones médicos traen suministros clave. ¡Córtenles el paso!",
                hLine = heroReply(hero,
                    "¡Ni un rasguño tocará ese convoy! Escolta solar activada.",
                    "¡Aquí no pasa nadie! Yo cubro todo el cielo.",
                    "Formaré un escudo gravitatorio alrededor del rescate."
                ),
                vLine2 = "¡Emboscada aérea en formación! ¡Ataquen!",
                vVictory = "¡Convoy a salvo! Metrópolis te lo agradece.",
                vDefeat = "El convoy cayó… nuestra emboscada fue un éxito."
            )
            "side_ambush" -> sideStory(
                mission, hero,
                villainName = "Cazador Nocturno",
                villainColor = NovaViolet,
                pitch = 0.76f, rate = 0.94f,
                vLine1 = "Te atraje a esta azotea para acabar contigo sin testigos.",
                hLine = heroReply(hero,
                    "¡Si buscabas una pelea justa, aquí tienes el sol entero!",
                    "¿Emboscada? ¡Acabas de encerrarte con la más rápida!",
                    "Las sombras no asustan a quien domina el vacío."
                ),
                vLine2 = "¡Escuadrón sombra, cierren la trampa!",
                vVictory = "¡Emboscada superada! Las azoteas vuelven a ser seguras.",
                vDefeat = "La noche reclama a otro héroe descuidado."
            )
            "side_blackmarket" -> sideStory(
                mission, hero,
                villainName = "Dron Comandante",
                villainColor = VillainType.DRONE_COMMANDER.primaryColor,
                pitch = 0.72f, rate = 0.96f,
                vLine1 = "Este convoy de plasma ilegal financiará mi próximo ejército.",
                hLine = heroReply(hero,
                    "¡No mientras yo vigile los cielos! Voy por esos cargueros.",
                    "¡Contrabando interceptado en tiempo récord!",
                    "Tu mercado negro se derrumba hoy mismo."
                ),
                vLine2 = "¡Cargueros, activen ruta de escape!",
                vVictory = "¡Contrabando confiscado! Gran golpe contra el crimen.",
                vDefeat = "Las armas llegarán a destino. Muy lento, titán."
            )
            "side_reactor_storm" -> sideStory(
                mission, hero,
                villainName = "Electro-Mente",
                villainColor = VoltCyan,
                pitch = 1.12f, rate = 1.12f,
                vLine1 = "¡Sobrecargaré la subestación para freír todas las pantallas del barrio!",
                hLine = heroReply(hero,
                    "¡No te saldrás con la tuya! Apagaré esos núcleos.",
                    "¿Sabotear mi distrito eléctrico? ¡Ni lo sueñes!",
                    "Estabilizaré cada reactor antes de la tormenta."
                ),
                vLine2 = "¡Disfruten el chisporroteo de la tormenta!",
                vVictory = "¡Subestación asegurada! La energía de la ciudad sigue estable.",
                vDefeat = "¡Apagón completado! ¡Ja, ja, ja!"
            )
            "side_sky_rescue" -> sideStory(
                mission, hero,
                villainName = "Titán de Hierro",
                villainColor = DangerRed,
                pitch = 0.62f, rate = 0.88f,
                vLine1 = "Mis baterías antiaéreas derribarán cada cápsula de auxilio en las alturas.",
                hLine = heroReply(hero,
                    "¡Ponte detrás de mí, equipo médico! ¡Abriré paso!",
                    "¡Interceptaré cada tiro antes de que los alcance!",
                    "Desviaré su artillería lejos de los civiles."
                ),
                vLine2 = "¡Fuego concentrado! Que no llegue nadie al hospital.",
                vVictory = "¡Todos rescatados! Hoy volviste a salvar muchas vidas.",
                vDefeat = "El cielo es demasiado peligroso para tu patrulla."
            )
            else -> {
                if (mission.type == MissionType.MAIN && mission.villain != null) {
                    val v = mission.villain
                    val ch = mission.chapter
                    val isFinal = ch == PlayerProgress.MAX_LEVEL
                    val vIntro = if (isFinal) {
                        "Llegaste al Nivel 50, titán. ¡Todas las fuerzas de Metrópolis chocan aquí por última vez!"
                    } else {
                        "¡He evolucionado para el nivel $ch en ${mission.district.displayName}! Tu poder ya no me sorprende."
                    }
                    val hReply = heroReply(
                        hero,
                        "¡Nivel $ch o no, la luz solar de Metrópolis siempre brilla más fuerte!",
                        "¡Más velocidad, más voltaje! Ningún nivel $ch me detiene.",
                        "Mi energía cósmica crece contigo. Prepárate para caer, ${v.displayName}."
                    )
                    val vTaunt = "¡Sincronización al máximo! ¡${v.abilityName} activado!"
                    val vVictory = heroReply(
                        hero,
                        "¡Capítulo $ch superado! Cada batalla nos acerca a la cima.",
                        "¡Victoria relámpago en el nivel $ch! ¿Quién sigue?",
                        "El equilibrio de ${mission.district.displayName} ha sido restaurado."
                    )
                    val vDefeat = "Te faltó nivel para superar el capítulo $ch. ¡Vuelve más fuerte!"
                    MissionStory(
                        villainName = v.displayName,
                        villainTitle = if (isFinal) "NIVEL FINAL 50 • ${mission.district.displayName.uppercase()}" else "NIVEL $ch • ${mission.district.displayName.uppercase()}",
                        villainColor = v.primaryColor,
                        villainKey = v.id,
                        introLines = listOf(
                            lineVillain(v.displayName, v.primaryColor, 0.85f, 0.96f, vIntro, key = v.id),
                            lineHero(hero, hReply),
                            lineVillain(v.displayName, v.primaryColor, 0.85f, 0.96f, vTaunt, key = v.id)
                        ),
                        victoryLine = lineHero(hero, vVictory),
                        defeatLine = lineVillain(v.displayName, v.primaryColor, 0.85f, 0.96f, vDefeat, key = v.id)
                    )
                } else {
                    sideStory(
                        mission, hero,
                        villainName = "Emperatriz Umbra",
                        villainColor = VillainType.EMPRESS_UMBRA.primaryColor,
                        pitch = 0.88f, rate = 0.92f,
                        vLine1 = "Envié a mis guerreros de élite para poner a prueba tu resistencia.",
                        hLine = heroReply(hero,
                            "¡Que vengan todos! Mi fuerza crece en cada batalla.",
                            "¡Mejor! Así gano más experiencia en menos tiempo.",
                            "Despejaré su ejército sombrío sin dudarlo."
                        ),
                        vLine2 = "¡Que comience la cacería de élite!",
                        vVictory = "¡Escuadrón de élite derrotado! Excelente combate.",
                        vDefeat = "Aún te falta poder para desafiar a mi guardia."
                    )
                }
            }
        }
    }

    private fun sideStory(
        mission: MissionDefinition,
        hero: HeroType,
        villainName: String,
        villainColor: Color,
        pitch: Float,
        rate: Float,
        vLine1: String,
        hLine: String,
        vLine2: String,
        vVictory: String,
        vDefeat: String
    ): MissionStory = MissionStory(
        villainName = villainName,
        villainTitle = "ALERTA EN ${mission.district.displayName.uppercase()}",
        villainColor = villainColor,
        introLines = listOf(
            lineVillain(villainName, villainColor, pitch, rate, vLine1),
            lineHero(hero, hLine),
            lineVillain(villainName, villainColor, pitch, rate, vLine2)
        ),
        victoryLine = lineHero(hero, vVictory),
        defeatLine = lineVillain(villainName, villainColor, pitch, rate, vDefeat)
    )
}
