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
import com.example.game.model.HeroOutfit
import com.example.game.model.HeroType
import com.example.game.model.MissionStory
import com.example.game.model.OutfitCatalog
import com.example.ui.components.ComicBadge
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.Hero3DViewer
import com.example.ui.components.ViceGradientTitle
import com.example.ui.components.Villain3DViewer
import com.example.ui.components.resolveVillainPortraitKey
import com.example.ui.theme.ComicInk
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceSunsetGold
import androidx.compose.ui.unit.sp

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
    equippedOutfit: HeroOutfit = OutfitCatalog.defaultFor(hero),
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
                    0.0f to Color(0xF0080312),
                    0.35f to currentLine.accentColor.copy(alpha = 0.24f),
                    0.62f to ViceHotPink.copy(alpha = 0.20f),
                    1.0f to Color(0xFA05020C)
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
            // 3D Hero avatar with equipped outfit
            val heroActive = currentLine.speakerIsHero
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Hero3DViewer(
                    hero = hero,
                    outfit = equippedOutfit,
                    autoRotate = true,
                    allowDragRotate = true,
                    showPedestal = true,
                    activeAlpha = if (heroActive) 1f else 0.50f,
                    cornerRadius = 18.dp,
                    borderWidth = if (heroActive) 3.dp else 1.5.dp,
                    contentDescriptionText = hero.displayName,
                    modifier = Modifier.size(if (heroActive) 128.dp else 92.dp)
                )
                ComicBadge(
                    text = hero.displayName,
                    backgroundColor = if (heroActive) equippedOutfit.primaryColor else SurfaceCard,
                    contentColor = if (heroActive) ComicInk else TextSecondary
                )
            }

            ViceGradientTitle(
                text = "VS",
                style = MaterialTheme.typography.displayMedium,
                fontSize = 46.sp,
                brush = Brush.verticalGradient(listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink)),
                shadowOffset = 3.dp
            )

            // 3D Villain character face-off
            val villainActive = !currentLine.speakerIsHero
            val portraitKey = remember(story.villainKey, story.villainName) {
                resolveVillainPortraitKey(story.villainKey, story.villainName)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Villain3DViewer(
                    villainKey = portraitKey,
                    primaryColor = story.villainColor,
                    accentColor = Color.White.copy(alpha = 0.9f),
                    contentDescription = story.villainName,
                    autoRotate = true,
                    allowDragRotate = true,
                    showPedestal = true,
                    activeAlpha = if (villainActive) 1f else 0.50f,
                    cornerRadius = 18.dp,
                    borderWidth = if (villainActive) 3.dp else 1.5.dp,
                    modifier = Modifier.size(if (villainActive) 128.dp else 92.dp)
                )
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
