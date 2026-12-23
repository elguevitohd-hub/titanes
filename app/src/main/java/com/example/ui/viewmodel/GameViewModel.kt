package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.game.audio.MusicPlayer
import com.example.game.audio.SoundEffects
import com.example.game.audio.VoiceManager
import com.example.game.model.GameCatalog
import com.example.game.model.HeroOutfit
import com.example.game.model.HeroStatKind
import com.example.game.model.HeroType
import com.example.game.model.MissionDefinition
import com.example.game.model.MissionResult
import com.example.game.model.MissionType
import com.example.game.model.PlayerProgress
import com.example.game.model.PowerId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HubTab {
    CITY, MISSIONS, POWERS, VILLAINS
}

data class AppUiState(
    val progress: PlayerProgress = PlayerProgress(),
    val activeTab: HubTab = HubTab.CITY,
    val selectedMission: MissionDefinition = GameCatalog.mainMissions.first(),
    val sideRotationSeed: Int = 0,
    val activeSideMissions: List<MissionDefinition> = GameCatalog.activeSideMissions(0),
    val runningMission: MissionDefinition? = null,
    val runAttempt: Int = 0,
    val isInOpenWorld: Boolean = false,
    val collectedOrbIds: Set<Int> = emptySet(),
    val lastOpenWorldPos: Pair<Float, Float>? = null,
    val lastResult: MissionResult? = null,
    val showGuideSheet: Boolean = false,
    val showSettings: Boolean = false,
    val showIntro: Boolean = true
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = PreferencesRepository(application)
    val sfx = SoundEffects()
    val music = MusicPlayer()
    val voices = VoiceManager(application)

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.progressFlow.collect { loaded ->
                sfx.enabled = loaded.soundEnabled
                sfx.volume = loaded.sfxVolume
                music.enabled = loaded.musicEnabled
                music.volume = loaded.musicVolume
                voices.enabled = loaded.voicesEnabled
                voices.volume = loaded.voicesVolume
                _uiState.update { state ->
                    val rec = GameCatalog.nextRecommendedMission(loaded.completedMainIds, loaded.level)
                    val levelChanged = state.progress.level != loaded.level ||
                        state.progress.selectedHeroId != loaded.selectedHeroId
                    val refreshedSides = if (levelChanged) {
                        GameCatalog.activeSideMissions(state.sideRotationSeed, loaded.level)
                    } else {
                        state.activeSideMissions
                    }
                    state.copy(
                        progress = loaded,
                        activeSideMissions = refreshedSides,
                        selectedMission = if (state.runningMission == null && state.lastResult == null) {
                            state.selectedMission.takeIf {
                                (it.type == MissionType.SIDE && it.recommendedLevel == loaded.level) ||
                                    (it.type == MissionType.MAIN && GameCatalog.isMainUnlocked(it, loaded.completedMainIds, loaded.level))
                            } ?: rec
                        } else state.selectedMission
                    )
                }
            }
        }
    }

    fun selectTab(tab: HubTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectHero(hero: HeroType) {
        voices.stop()
        var targetLevel = 1
        updateProgress { curr ->
            val savedLevels = curr.heroLevels + (curr.selectedHeroId to curr.level)
            val savedXps = curr.heroXps + (curr.selectedHeroId to curr.xp)
            val nextLevel = (savedLevels[hero.id] ?: 1).coerceIn(1, PlayerProgress.MAX_LEVEL)
            val nextXp = (savedXps[hero.id] ?: 0).coerceAtLeast(0)
            targetLevel = nextLevel
            curr.copy(
                selectedHeroId = hero.id,
                level = nextLevel,
                xp = nextXp,
                heroLevels = savedLevels + (hero.id to nextLevel),
                heroXps = savedXps + (hero.id to nextXp)
            )
        }
        _uiState.update { state ->
            val refreshedSides = GameCatalog.activeSideMissions(state.sideRotationSeed, targetLevel)
            val rec = GameCatalog.nextRecommendedMission(state.progress.completedMainIds, targetLevel)
            val kept = state.selectedMission.takeIf {
                (it.type == MissionType.SIDE && it.recommendedLevel == targetLevel) ||
                    (it.type == MissionType.MAIN && GameCatalog.isMainUnlocked(it, state.progress.completedMainIds, targetLevel))
            } ?: rec
            state.copy(
                activeSideMissions = refreshedSides,
                selectedMission = kept
            )
        }
    }

    fun upgradeHeroStat(stat: HeroStatKind) {
        val curr = _uiState.value.progress
        if (curr.powerPoints <= 0) return
        val hero = curr.selectedHero
        val currentUpgrade = when (stat) {
            HeroStatKind.POWER -> curr.powerUpgradeFor(hero)
            HeroStatKind.SPEED -> curr.speedUpgradeFor(hero)
            HeroStatKind.ENERGY -> curr.energyUpgradeFor(hero)
        }
        if (currentUpgrade >= PlayerProgress.MAX_STAT_UPGRADES) return

        sfx.playUnlock()
        updateProgress { p ->
            val h = p.selectedHero
            when (stat) {
                HeroStatKind.POWER -> p.copy(
                    powerPoints = (p.powerPoints - 1).coerceAtLeast(0),
                    heroPowerUpgrades = p.heroPowerUpgrades + (h.id to (p.powerUpgradeFor(h) + 1).coerceAtMost(PlayerProgress.MAX_STAT_UPGRADES))
                )
                HeroStatKind.SPEED -> p.copy(
                    powerPoints = (p.powerPoints - 1).coerceAtLeast(0),
                    heroSpeedUpgrades = p.heroSpeedUpgrades + (h.id to (p.speedUpgradeFor(h) + 1).coerceAtMost(PlayerProgress.MAX_STAT_UPGRADES))
                )
                HeroStatKind.ENERGY -> p.copy(
                    powerPoints = (p.powerPoints - 1).coerceAtLeast(0),
                    heroEnergyUpgrades = p.heroEnergyUpgrades + (h.id to (p.energyUpgradeFor(h) + 1).coerceAtMost(PlayerProgress.MAX_STAT_UPGRADES))
                )
            }
        }
    }

    fun selectMission(mission: MissionDefinition) {
        _uiState.update { it.copy(selectedMission = mission) }
    }

    fun refreshSideMissions() {
        _uiState.update { state ->
            val nextSeed = state.sideRotationSeed + 1
            val nextSide = GameCatalog.activeSideMissions(nextSeed, state.progress.level)
            state.copy(
                sideRotationSeed = nextSeed,
                activeSideMissions = nextSide,
                selectedMission = nextSide.first()
            )
        }
    }

    fun startMission(mission: MissionDefinition) {
        voices.stop()
        _uiState.update {
            it.copy(
                selectedMission = mission,
                runningMission = mission,
                runAttempt = it.runAttempt + 1,
                isInOpenWorld = false,
                lastResult = null
            )
        }
    }

    fun enterOpenWorld() {
        _uiState.update { it.copy(isInOpenWorld = true, runningMission = null, lastResult = null) }
        voices.speakOpenWorldEnter(_uiState.value.progress.selectedHero)
    }

    fun exitOpenWorld(lastPos: Pair<Float, Float>) {
        voices.stop()
        _uiState.update { it.copy(isInOpenWorld = false, lastOpenWorldPos = lastPos) }
    }

    fun enterMissionFromWorld(mission: MissionDefinition, lastPos: Pair<Float, Float>) {
        voices.stop()
        _uiState.update {
            it.copy(
                selectedMission = mission,
                lastOpenWorldPos = lastPos,
                isInOpenWorld = false,
                runningMission = mission,
                runAttempt = it.runAttempt + 1,
                lastResult = null
            )
        }
    }

    fun grantWorldXp(xpGain: Int, orbId: Int? = null) {
        if (orbId != null) {
            _uiState.update { it.copy(collectedOrbIds = it.collectedOrbIds + orbId) }
            voices.speakOrbCollected()
        }
        var leveledUp = false
        var finalLevel = _uiState.value.progress.level
        updateProgress { curr ->
            var newLevel = curr.level
            var newXp = curr.xp + xpGain
            var newPts = curr.powerPoints
            while (newLevel < PlayerProgress.MAX_LEVEL && newXp >= PlayerProgress.xpNeededForLevel(newLevel)) {
                newXp -= PlayerProgress.xpNeededForLevel(newLevel)
                newLevel++
                newPts++
                leveledUp = true
            }
            if (newLevel >= PlayerProgress.MAX_LEVEL) {
                newLevel = PlayerProgress.MAX_LEVEL
                newXp = newXp.coerceAtMost(PlayerProgress.xpNeededForLevel(newLevel))
            }
            finalLevel = newLevel
            val heroId = curr.selectedHeroId
            curr.copy(
                level = newLevel,
                xp = newXp,
                powerPoints = newPts,
                heroLevels = curr.heroLevels + (heroId to newLevel),
                heroXps = curr.heroXps + (heroId to newXp)
            )
        }
        if (leveledUp) {
            sfx.playUnlock()
            _uiState.update { state ->
                state.copy(activeSideMissions = GameCatalog.activeSideMissions(state.sideRotationSeed, finalLevel))
            }
        }
    }

    fun exitToHub(targetTab: HubTab = HubTab.CITY) {
        voices.stop()
        _uiState.update {
            it.copy(
                runningMission = null,
                isInOpenWorld = false,
                lastResult = null,
                activeTab = targetTab
            )
        }
    }

    fun toggleSound() {
        updateProgress {
            val next = !it.soundEnabled
            sfx.enabled = next
            it.copy(soundEnabled = next)
        }
    }

    fun toggleHaptics() {
        updateProgress { it.copy(hapticsEnabled = !it.hapticsEnabled) }
    }

    fun setGuideSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showGuideSheet = visible) }
    }

    fun setSettingsVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettings = visible) }
    }

    fun finishIntro() {
        _uiState.update { it.copy(showIntro = false) }
    }

    fun setSfxVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        sfx.volume = clamped
        updateProgress { it.copy(sfxVolume = clamped) }
    }

    fun toggleMusic() {
        updateProgress {
            val next = !it.musicEnabled
            music.enabled = next
            it.copy(musicEnabled = next)
        }
    }

    fun setMusicVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        music.volume = clamped
        updateProgress { it.copy(musicVolume = clamped) }
    }

    fun toggleVoices() {
        updateProgress {
            val next = !it.voicesEnabled
            voices.enabled = next
            if (!next) voices.stop()
            it.copy(voicesEnabled = next)
        }
    }

    fun setVoicesVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        voices.volume = clamped
        updateProgress { it.copy(voicesVolume = clamped) }
    }

    fun playTestVoice() {
        voices.speakTestVoice(_uiState.value.progress.selectedHero)
    }

    fun previewVillainVoice(villain: com.example.game.model.VillainType) {
        voices.speakVillainPreview(villain)
    }

    fun previewSideVillainVoice(speakerKey: String, line: String) {
        voices.speakSideVillainPreview(speakerKey, line)
    }

    fun setGraphicsQuality(quality: com.example.game.model.GraphicsQuality) {
        updateProgress { it.copy(graphicsQualityId = quality.id) }
    }

    fun setTargetFps(fps: Int) {
        updateProgress { it.copy(targetFps = fps) }
    }

    fun setShowFpsCounter(enabled: Boolean) {
        updateProgress { it.copy(showFpsCounter = enabled) }
    }

    fun setParticlesEnabled(enabled: Boolean) {
        updateProgress { it.copy(particlesEnabled = enabled) }
    }

    fun setBloomEnabled(enabled: Boolean) {
        updateProgress { it.copy(bloomEnabled = enabled) }
    }

    fun setReduceMotion(enabled: Boolean) {
        updateProgress { it.copy(reduceMotion = enabled) }
    }

    fun setHighContrast(enabled: Boolean) {
        updateProgress { it.copy(highContrast = enabled) }
    }

    fun setLargeText(enabled: Boolean) {
        updateProgress { it.copy(largeText = enabled) }
    }

    fun setLargeControls(enabled: Boolean) {
        updateProgress { it.copy(largeControls = enabled) }
    }

    fun playTestSound() {
        sfx.playSuper()
    }

    fun resetSettings() {
        sfx.enabled = true
        sfx.volume = 0.85f
        music.enabled = true
        music.volume = 0.45f
        voices.enabled = true
        voices.volume = 0.90f
        updateProgress {
            it.copy(
                soundEnabled = true,
                sfxVolume = 0.85f,
                musicEnabled = true,
                musicVolume = 0.45f,
                voicesEnabled = true,
                voicesVolume = 0.90f,
                graphicsQualityId = com.example.game.model.GraphicsQuality.HIGH.id,
                targetFps = com.example.game.model.FpsOption.FPS_60.fps,
                showFpsCounter = false,
                particlesEnabled = true,
                bloomEnabled = true,
                hapticsEnabled = true,
                reduceMotion = false,
                highContrast = false,
                largeText = false,
                largeControls = false
            )
        }
    }

    fun unlockPower(power: PowerId) {
        val curr = _uiState.value.progress
        if (curr.hasPower(power)) return
        if (curr.level < power.requiredLevel || curr.powerPoints <= 0) return

        sfx.playUnlock()
        updateProgress {
            it.copy(
                powerPoints = (it.powerPoints - 1).coerceAtLeast(0),
                unlockedPowerIds = it.unlockedPowerIds + power.id
            )
        }
    }

    fun buyOrEquipOutfit(hero: HeroType, outfit: HeroOutfit) {
        if (outfit.heroId != hero.id) return
        val curr = _uiState.value.progress
        if (curr.hasOutfit(outfit)) {
            if (curr.equippedOutfitFor(hero).id == outfit.id) return
            sfx.playPickup()
            updateProgress {
                it.copy(equippedOutfits = it.equippedOutfits + (hero.id to outfit.id))
            }
            return
        }
        // Exclusive 100% outfits cannot be bought with toryllos
        if (outfit.requiresFullCompletion) return
        if (curr.tokens < outfit.priceTokens) return
        sfx.playUnlock()
        updateProgress {
            it.copy(
                tokens = (it.tokens - outfit.priceTokens).coerceAtLeast(0),
                unlockedOutfitIds = it.unlockedOutfitIds + outfit.id,
                equippedOutfits = it.equippedOutfits + (hero.id to outfit.id)
            )
        }
    }

    fun completeMission(
        mission: MissionDefinition,
        victory: Boolean,
        score: Int,
        enemiesDefeated: Int,
        maxCombo: Int
    ) {
        val curr = _uiState.value.progress
        val alreadyCompletedMain = mission.type == MissionType.MAIN && curr.completedMainIds.contains(mission.id)
        val xpEarned = if (victory) {
            if (alreadyCompletedMain) (mission.xpReward * 0.65f).toInt() else mission.xpReward + (enemiesDefeated * 3)
        } else {
            (enemiesDefeated * 6).coerceAtLeast(15)
        }
        val tokensEarned = if (victory) 5 else 0
        val newTokens = curr.tokens + tokensEarned

        var newLevel = curr.level
        var newXp = curr.xp + xpEarned
        var newPowerPoints = curr.powerPoints
        var leveledUp = false

        while (newLevel < PlayerProgress.MAX_LEVEL && newXp >= PlayerProgress.xpNeededForLevel(newLevel)) {
            newXp -= PlayerProgress.xpNeededForLevel(newLevel)
            newLevel++
            newPowerPoints++
            leveledUp = true
        }
        if (newLevel >= PlayerProgress.MAX_LEVEL) {
            newLevel = PlayerProgress.MAX_LEVEL
            newXp = newXp.coerceAtMost(PlayerProgress.xpNeededForLevel(newLevel))
        }

        val isNewRecord = score > curr.bestScore
        val newBest = maxOf(curr.bestScore, score)
        val newCompletedMain = if (victory && mission.type == MissionType.MAIN) {
            curr.completedMainIds + mission.id
        } else curr.completedMainIds
        val newSideCompleted = if (victory && mission.type == MissionType.SIDE) {
            curr.sideMissionsCompleted + 1
        } else curr.sideMissionsCompleted

        val nextProgress = curr.copy(
            level = newLevel,
            xp = newXp,
            powerPoints = newPowerPoints,
            tokens = newTokens,
            heroLevels = curr.heroLevels + (curr.selectedHeroId to newLevel),
            heroXps = curr.heroXps + (curr.selectedHeroId to newXp),
            completedMainIds = newCompletedMain,
            sideMissionsCompleted = newSideCompleted,
            bestScore = newBest
        )

        val result = MissionResult(
            mission = mission,
            hero = curr.selectedHero,
            victory = victory,
            score = score,
            bestScore = newBest,
            isNewRecord = isNewRecord,
            enemiesDefeated = enemiesDefeated,
            maxCombo = maxCombo,
            xpEarned = xpEarned,
            tokensEarned = tokensEarned,
            newTokens = newTokens,
            leveledUp = leveledUp,
            newLevel = newLevel,
            newPowerPoints = newPowerPoints
        )

        if (victory) sfx.playVictory()
        val story = com.example.game.model.MissionStoryCatalog.storyFor(mission, curr.selectedHero)
        voices.speakStoryLine(if (victory) story.victoryLine else story.defeatLine)

        _uiState.update { state ->
            val rotated = (victory && mission.type == MissionType.SIDE) || leveledUp
            val nextSeed = if (victory && mission.type == MissionType.SIDE) state.sideRotationSeed + 1 else state.sideRotationSeed
            val nextSides = if (rotated) {
                GameCatalog.activeSideMissions(nextSeed, nextProgress.level)
            } else state.activeSideMissions
            val nextSelected = if (rotated && state.selectedMission.type == MissionType.SIDE) {
                nextSides.first()
            } else if (victory && mission.type == MissionType.MAIN) {
                GameCatalog.nextRecommendedMission(newCompletedMain, nextProgress.level)
            } else {
                state.selectedMission
            }
            state.copy(
                progress = nextProgress,
                sideRotationSeed = nextSeed,
                activeSideMissions = nextSides,
                selectedMission = nextSelected,
                lastResult = result
            )
        }
        viewModelScope.launch { repo.saveProgress(nextProgress) }
    }

    private fun updateProgress(transform: (PlayerProgress) -> PlayerProgress) {
        val next = transform(_uiState.value.progress)
        _uiState.update { it.copy(progress = next) }
        viewModelScope.launch { repo.saveProgress(next) }
    }

    override fun onCleared() {
        music.release()
        voices.release()
        sfx.release()
        super.onCleared()
    }
}
