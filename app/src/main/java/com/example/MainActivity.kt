package com.example

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.game.audio.MusicTrack
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.HalftoneOverlay
import com.example.ui.screens.CityPatrolScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.GtaIntroScreen
import com.example.ui.screens.HeroGuideDialog
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.OpenWorldScreen
import com.example.ui.screens.PowersScreen
import com.example.ui.screens.SettingsOverlay
import com.example.ui.screens.VillainsScreen
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NightSkyBase
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TitanesTheme
import com.example.ui.theme.ViceBackdropBrush
import com.example.ui.theme.ViceSunsetGold
import com.example.ui.theme.ViceSunsetHorizontalBrush
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.HubTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        applyCutoutMode()
        setContent {
            val vm: GameViewModel = viewModel()
            val appState by vm.uiState.collectAsStateWithLifecycle()
            val isActiveGameplay = appState.showIntro ||
                ((appState.runningMission != null || appState.isInOpenWorld) && !appState.showSettings)
            LaunchedEffect(appState.progress.targetFps, isActiveGameplay) {
                applyDisplayPreferences(
                    targetFps = appState.progress.targetFps,
                    immersiveGameplay = isActiveGameplay
                )
            }
            TitanesTheme(
                highContrast = appState.progress.highContrast,
                largeText = appState.progress.largeText
            ) {
                TitanesApp(viewModel = vm)
            }
        }
    }

    private fun applyCutoutMode() {
        val attrs = window.attributes
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            attrs.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            attrs.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        window.attributes = attrs
    }

    @Suppress("DEPRECATION")
    private fun applyDisplayPreferences(targetFps: Int, immersiveGameplay: Boolean) {
        if (immersiveGameplay) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (immersiveGameplay) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }

        // Request optimal native-resolution refresh rate mode (unlocks 120Hz on HyperOS / Android 16)
        val currentDisplay: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            windowManager.defaultDisplay
        }
        val attrs = window.attributes
        if (currentDisplay != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val activeMode = currentDisplay.mode
            val sameResModes = currentDisplay.supportedModes.filter {
                it.physicalWidth == activeMode.physicalWidth && it.physicalHeight == activeMode.physicalHeight
            }.ifEmpty { currentDisplay.supportedModes.toList() }

            val desiredMode = when (targetFps) {
                30 -> sameResModes.filter { it.refreshRate >= 29f }.minByOrNull { kotlin.math.abs(it.refreshRate - 30f) }
                    ?: sameResModes.minByOrNull { it.refreshRate }
                60 -> sameResModes.minByOrNull { kotlin.math.abs(it.refreshRate - 60f) }
                else -> sameResModes.maxByOrNull { it.refreshRate }
            }
            if (desiredMode != null) {
                attrs.preferredDisplayModeId = desiredMode.modeId
                attrs.preferredRefreshRate = desiredMode.refreshRate
            } else {
                attrs.preferredRefreshRate = targetFps.toFloat()
            }
        } else {
            attrs.preferredRefreshRate = targetFps.toFloat()
        }
        window.attributes = attrs
    }
}

@Composable
private fun TitanesApp(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppResumed by remember { mutableStateOf(true) }

    // Pause/resume dynamic music and simulation cleanly when app moves to/from background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isAppResumed = false
                    viewModel.music.setPaused(true)
                    viewModel.voices.stop()
                }
                Lifecycle.Event.ON_RESUME -> {
                    isAppResumed = true
                    viewModel.music.setPaused(false)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Dynamic soundtrack switching across Intro, Menus, Open World, and Combat
    val activeTrack = when {
        state.showIntro -> MusicTrack.INTRO
        state.runningMission != null -> MusicTrack.COMBAT
        state.isInOpenWorld -> MusicTrack.OPEN_WORLD
        else -> MusicTrack.MENU
    }
    LaunchedEffect(activeTrack) {
        viewModel.music.setTrack(activeTrack)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val runningMission = state.runningMission
        if (state.showIntro) {
            GtaIntroScreen(
                sfx = viewModel.sfx,
                voices = viewModel.voices,
                reduceMotion = state.progress.reduceMotion,
                onFinished = viewModel::finishIntro
            )
        } else if (runningMission != null) {
            GameScreen(
                mission = runningMission,
                runAttempt = state.runAttempt,
                progress = state.progress,
                sfx = viewModel.sfx,
                voices = viewModel.voices,
                lastResult = state.lastResult,
                isAppPaused = !isAppResumed,
                onMissionFinished = { victory, score, enemiesDefeated, maxCombo ->
                    viewModel.completeMission(runningMission, victory, score, enemiesDefeated, maxCombo)
                },
                onReplay = { viewModel.startMission(runningMission) },
                onExitToCity = { viewModel.exitToHub(HubTab.CITY) },
                onOpenPowers = { viewModel.exitToHub(HubTab.POWERS) },
                onOpenSettings = { viewModel.setSettingsVisible(true) },
                onToggleSound = viewModel::toggleSound,
                onToggleHaptics = viewModel::toggleHaptics
            )
        } else if (state.isInOpenWorld) {
            OpenWorldScreen(
                progress = state.progress,
                sideMissions = state.activeSideMissions,
                collectedOrbIds = state.collectedOrbIds,
                lastPlayerPos = state.lastOpenWorldPos,
                sfx = viewModel.sfx,
                voices = viewModel.voices,
                isPaused = state.showSettings || !isAppResumed,
                onExitToHub = { lastPos -> viewModel.exitOpenWorld(lastPos) },
                onEnterMission = { mission, lastPos -> viewModel.enterMissionFromWorld(mission, lastPos) },
                onOpenSettings = { viewModel.setSettingsVisible(true) },
                onOrbCollected = { orbId, xp -> viewModel.grantWorldXp(xp, orbId) },
                onDroneDefeated = { xp -> viewModel.grantWorldXp(xp, null) }
            )
        } else {

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(com.example.ui.theme.ViceBackdropBrush)
    ) {
        HalftoneOverlay(modifier = Modifier.fillMaxSize())
        val isExpanded = maxWidth >= 700.dp

        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = NightSkyDeep.copy(alpha = 0.90f),
                    modifier = Modifier.fillMaxHeight()
                ) {
                    HubTab.entries.forEach { tab ->
                        val selected = state.activeTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = { TabIcon(tab, state.progress.powerPoints) },
                            label = { Text(tabLabel(tab), style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ComicInk,
                                selectedTextColor = com.example.ui.theme.ViceSunsetGold,
                                indicatorColor = com.example.ui.theme.ViceSunsetGold,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    HubContent(state, viewModel)
                }
            }
        } else {
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.5.dp)
                                .background(ViceSunsetHorizontalBrush)
                        )
                        NavigationBar(containerColor = NightSkyDeep.copy(alpha = 0.94f)) {
                            HubTab.entries.forEach { tab ->
                                val selected = state.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { TabIcon(tab, state.progress.powerPoints) },
                                    label = { Text(tabLabel(tab), style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ComicInk,
                                        selectedTextColor = ViceSunsetGold,
                                        indicatorColor = ViceSunsetGold,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    HubContent(state, viewModel)
                }
            }
        }

        if (state.showGuideSheet) {
            HeroGuideDialog(onDismiss = { viewModel.setGuideSheetVisible(false) })
        }
    }
        }

        if (state.showSettings) {
            SettingsOverlay(
                progress = state.progress,
                onDismiss = { viewModel.setSettingsVisible(false) },
                onToggleSound = viewModel::toggleSound,
                onSfxVolumeChange = viewModel::setSfxVolume,
                onTestSound = viewModel::playTestSound,
                onToggleMusic = viewModel::toggleMusic,
                onMusicVolumeChange = viewModel::setMusicVolume,
                onToggleVoices = viewModel::toggleVoices,
                onVoicesVolumeChange = viewModel::setVoicesVolume,
                onTestVoice = viewModel::playTestVoice,
                onGraphicsQualityChange = viewModel::setGraphicsQuality,
                onTargetFpsChange = viewModel::setTargetFps,
                onShowFpsCounterChange = viewModel::setShowFpsCounter,
                onParticlesChange = viewModel::setParticlesEnabled,
                onBloomChange = viewModel::setBloomEnabled,
                onToggleHaptics = viewModel::toggleHaptics,
                onReduceMotionChange = viewModel::setReduceMotion,
                onHighContrastChange = viewModel::setHighContrast,
                onLargeTextChange = viewModel::setLargeText,
                onLargeControlsChange = viewModel::setLargeControls,
                onResetDefaults = viewModel::resetSettings
            )
        }
    }
}

@Composable
private fun HubContent(
    state: com.example.ui.viewmodel.AppUiState,
    viewModel: GameViewModel
) {
    when (state.activeTab) {
        HubTab.CITY -> CityPatrolScreen(
            progress = state.progress,
            sideMissions = state.activeSideMissions,
            selectedMission = state.selectedMission,
            onSelectMission = viewModel::selectMission,
            onLaunchMission = viewModel::startMission,
            onEnterOpenWorld = viewModel::enterOpenWorld,
            onOpenPowers = { viewModel.selectTab(HubTab.POWERS) },
            onOpenGuide = { viewModel.setGuideSheetVisible(true) },
            onOpenSettings = { viewModel.setSettingsVisible(true) },
            onToggleSound = viewModel::toggleSound,
            onToggleHaptics = viewModel::toggleHaptics
        )
        HubTab.MISSIONS -> MissionsScreen(
            progress = state.progress,
            sideMissions = state.activeSideMissions,
            onLaunchMission = viewModel::startMission,
            onRefreshSideMissions = viewModel::refreshSideMissions
        )
        HubTab.POWERS -> PowersScreen(
            progress = state.progress,
            onSelectHero = viewModel::selectHero,
            onUnlockPower = viewModel::unlockPower,
            onUpgradeStat = viewModel::upgradeHeroStat,
            onBuyOrEquipOutfit = viewModel::buyOrEquipOutfit
        )
        HubTab.VILLAINS -> VillainsScreen(
            progress = state.progress,
            onPreviewVillainVoice = viewModel::previewVillainVoice,
            onPreviewSideVoice = viewModel::previewSideVillainVoice,
            onLaunchMission = viewModel::startMission
        )
    }
}

@Composable
private fun TabIcon(tab: HubTab, powerPoints: Int) {
    val icon = when (tab) {
        HubTab.CITY -> Icons.Filled.Map
        HubTab.MISSIONS -> Icons.Filled.Assignment
        HubTab.POWERS -> Icons.Filled.AutoAwesome
        HubTab.VILLAINS -> Icons.Filled.Whatshot
    }
    if (tab == HubTab.POWERS && powerPoints > 0) {
        BadgedBox(badge = { Badge(containerColor = EmeraldHero, contentColor = ComicInk) { Text("$powerPoints") } }) {
            Icon(icon, contentDescription = tabLabel(tab))
        }
    } else {
        Icon(icon, contentDescription = tabLabel(tab))
    }
}

@Composable
private fun tabLabel(tab: HubTab): String = when (tab) {
    HubTab.CITY -> stringResource(R.string.nav_city)
    HubTab.MISSIONS -> stringResource(R.string.nav_missions)
    HubTab.POWERS -> stringResource(R.string.nav_powers)
    HubTab.VILLAINS -> stringResource(R.string.nav_villains)
}
