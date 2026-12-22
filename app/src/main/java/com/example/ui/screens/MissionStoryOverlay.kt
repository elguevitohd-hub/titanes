package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.game.audio.VoiceManager
import com.example.game.model.HeroType
import com.example.game.model.MissionStory
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.theme.ComicInk
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Comic-book pre-mission confrontation overlay featuring bespoke dialogue between
 * the player's chosen superhero and the mission's villain, spoken aloud with unique voices.
 */
@Composable
fun MissionStoryOverlay(
    missionTitle: String,
    hero: HeroType,
    story: MissionStory,
    voices: VoiceManager,
    onStartBattle: () -> Unit
) {
    var lineIndex by remember(story) { mutableIntStateOf(0) }
    var finished by remember(story) { mutableStateOf(false) }
    val lines = story.introLines
    val currentLine = lines.getOrElse(lineIndex) { lines.last() }
    val isLastLine = lineIndex >= lines.lastIndex

    LaunchedEffect(story, lineIndex) {
        voices.speakStoryLine(currentLine)
    }

    val finishStory: () -> Unit = {
        if (!finished) {
            finished = true
            voices.stop()
            onStartBattle()
        }
    }

    val advance: () -> Unit = {
        if (isLastLine) {
            finishStory()
        } else {
            lineIndex++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        NightSkyDeep.copy(alpha = 0.72f),
                        currentLine.accentColor.copy(alpha = 0.16f),
                        NightSkyDeep.copy(alpha = 0.92f)
                    )
                )
            )
            .clickable(onClick = advance)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top header: Mission chapter/alert + Skip button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ComicBadge(
                    text = story.villainTitle,
                    backgroundColor = story.villainColor,
                    contentColor = ComicInk
                )
                Text(
                    text = missionTitle.uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SolarGold,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = finishStory)
                    .testTag("story_skip_button"),
                color = ComicInk.copy(alpha = 0.85f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("SALTAR", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    Icon(Icons.Filled.SkipNext, contentDescription = "Saltar historia", tint = SolarGold, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Dramatic Face-Off Avatars in the center (weighted so they never collide with the dialogue panel)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hero avatar
            val heroActive = currentLine.speakerIsHero
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(if (heroActive) 118.dp else 82.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (heroActive) 4.dp else 2.dp,
                            color = if (heroActive) hero.primaryColor else ComicInk,
                            shape = CircleShape
                        )
                ) {
                    Image(
                        painter = painterResource(hero.portraitRes),
                        contentDescription = hero.displayName,
                        contentScale = ContentScale.Crop,
                        alpha = if (heroActive) 1f else 0.45f,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                ComicBadge(
                    text = hero.displayName,
                    backgroundColor = if (heroActive) hero.primaryColor else SurfaceCard,
                    contentColor = if (heroActive) ComicInk else TextSecondary
                )
            }

            Text(
                text = "VS",
                style = MaterialTheme.typography.displayMedium,
                color = SolarGold
            )

            // Villain emblem avatar
            val villainActive = !currentLine.speakerIsHero
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(if (villainActive) 118.dp else 82.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    story.villainColor.copy(alpha = if (villainActive) 0.9f else 0.35f),
                                    ComicInk
                                )
                            )
                        )
                        .border(
                            width = if (villainActive) 4.dp else 2.dp,
                            color = if (villainActive) story.villainColor else ComicInk,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = story.villainName,
                        tint = Color.White.copy(alpha = if (villainActive) 0.95f else 0.4f),
                        modifier = Modifier.size(if (villainActive) 52.dp else 34.dp)
                    )
                }
                ComicBadge(
                    text = story.villainName.uppercase(),
                    backgroundColor = if (villainActive) story.villainColor else SurfaceCard,
                    contentColor = if (villainActive) ComicInk else TextSecondary
                )
            }
        }

        // Bottom Comic Dialogue Panel
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ComicPanel(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SurfaceCard.copy(alpha = 0.96f),
                borderColor = currentLine.accentColor,
                borderWidth = 3.dp,
                shadowOffset = 5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComicBadge(
                                text = if (currentLine.speakerIsHero) "HÉROE" else "VILLANO",
                                backgroundColor = currentLine.accentColor,
                                contentColor = ComicInk
                            )
                            Text(
                                text = currentLine.speakerName.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = currentLine.accentColor
                            )
                        }
                        Text(
                            text = "${lineIndex + 1} / ${lines.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    AnimatedContent(
                        targetState = currentLine,
                        transitionSpec = {
                            (fadeIn() + slideInHorizontally { if (targetState.speakerIsHero) -40 else 40 })
                                .togetherWith(fadeOut() + slideOutHorizontally { if (initialState.speakerIsHero) 40 else -40 })
                        },
                        label = "dialogue_text"
                    ) { line ->
                        Text(
                            text = "“${line.text}”",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    ComicButton(
                        text = if (isLastLine) "¡A LUCHAR!" else "SIGUIENTE",
                        onClick = advance,
                        containerColor = if (isLastLine) SolarGold else currentLine.accentColor,
                        contentColor = ComicInk,
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = if (isLastLine) "story_fight_button" else "story_next_button"
                    )
                }
            }
        }
    }
}
