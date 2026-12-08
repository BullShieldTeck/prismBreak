package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notifications.StreakReminderManager
import com.example.ui.AppScreen
import com.example.ui.MainViewModel
import com.example.ui.components.QuickTutorialDialog
import com.example.ui.components.UnlockCelebrationDialog
import com.example.ui.components.UpdateCheckDialog
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsBadgesScreen
import com.example.ui.screens.ThemeEditorScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.theme.GameThemes
import com.example.ui.theme.PrismBreakTheme
import com.example.update.UpdateCheckUiState

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        enterImmersiveFullscreen()

        setContent {
            val screen by vm.screen.collectAsStateWithLifecycle()
            val progress by vm.progress.collectAsStateWithLifecycle()
            val customThemes by vm.customThemes.collectAsStateWithLifecycle()
            val activeTheme by vm.activeTheme.collectAsStateWithLifecycle()
            val activeBgBitmap by vm.activeBgBitmap.collectAsStateWithLifecycle()
            val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()
            val showReminderOnboarding by vm.showReminderOnboardingDialog.collectAsStateWithLifecycle()
            val showStreakDialog by vm.showStreakDialog.collectAsStateWithLifecycle()
            val showQuickTutorial by vm.showQuickTutorial.collectAsStateWithLifecycle()
            val unlockCelebration by vm.unlockCelebration.collectAsStateWithLifecycle()
            val updateState by vm.updateState.collectAsStateWithLifecycle()
            val musicState by vm.musicState.collectAsStateWithLifecycle()
            val musicPackState by vm.musicPackState.collectAsStateWithLifecycle()
            val snapshot by vm.renderSnapshot.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val isSystemDark = isSystemInDarkTheme()
            val resolvedTheme = remember(activeTheme, isSystemDark) {
                GameThemes.resolveForContext(activeTheme, context, isSystemDark)
            }

            LaunchedEffect(resolvedTheme) {
                vm.syncResolvedThemeForEngine(resolvedTheme)
            }

            var pendingStreakAfterPerm by remember { mutableStateOf(false) }
            val notifPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { _ ->
                if (pendingStreakAfterPerm) {
                    pendingStreakAfterPerm = false
                    vm.showStreakDialogAfterOnboarding()
                }
            }

            LaunchedEffect(resolvedTheme.isLight) {
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                controller.isAppearanceLightStatusBars = resolvedTheme.isLight
                controller.isAppearanceLightNavigationBars = resolvedTheme.isLight
            }

            PrismBreakTheme(activeGameTheme = resolvedTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = screen,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "screen_nav"
                    ) { current ->
                        when (current) {
                            AppScreen.Splash -> SplashScreen(
                                theme = resolvedTheme,
                                onFinished = vm::finishSplash
                            )

                            AppScreen.Home -> HomeScreen(
                                theme = resolvedTheme,
                                progress = progress,
                                showReminderOnboardingDialog = showReminderOnboarding,
                                showStreakDialog = showStreakDialog,
                                onAcceptReminderOnboarding = {
                                    vm.onReminderOnboardingAccepted()
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !StreakReminderManager.hasNotificationPermission(context)
                                    ) {
                                        pendingStreakAfterPerm = true
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        vm.showStreakDialogAfterOnboarding()
                                    }
                                },
                                onDeclineReminderOnboarding = {
                                    vm.onReminderOnboardingDeclined()
                                },
                                onDismissStreakDialog = vm::dismissStreakDialog,
                                onPlayCampaign = { vm.navigateTo(AppScreen.LevelSelect) },
                                onPlayEndless = vm::startEndlessMode,
                                onOpenThemes = { vm.navigateTo(AppScreen.Themes) },
                                onOpenStats = { vm.navigateTo(AppScreen.StatsBadges) },
                                onOpenSettings = { vm.navigateTo(AppScreen.Settings) },
                                onOpenAbout = { vm.navigateTo(AppScreen.About) },
                                onToggleMusic = vm::toggleMusic,
                                musicState = musicState,
                                onPreviousMusic = vm::previousMusicTrack,
                                onNextMusic = vm::nextMusicTrack,
                                onExitApp = { finishAndRemoveTask() }
                            )

                            AppScreen.LevelSelect -> LevelSelectScreen(
                                theme = resolvedTheme,
                                progress = progress,
                                onSelectLevel = vm::startCampaignLevel,
                                onBack = vm::navigateBack
                            )

                            AppScreen.Game -> GameScreen(
                                snapshot = snapshot,
                                theme = resolvedTheme,
                                progress = progress,
                                backgroundBitmap = activeBgBitmap,
                                isTiltAvailable = vm.isTiltAvailable,
                                onStepSimulation = vm::stepSimulation,
                                onMovePaddleBy = vm::movePaddleBy,
                                onArenaTap = vm::onArenaTap,
                                onPause = vm::pauseGame,
                                onResume = vm::resumeGame,
                                onRestart = vm::restartCurrentGame,
                                onNextLevel = vm::playNextLevel,
                                onQuitToMenu = vm::quitGameToMenu,
                                onPlayEndless = vm::startEndlessMode,
                                onReturnHome = vm::quitGameToHome,
                                onToggleSound = vm::toggleSound,
                                onToggleHaptics = vm::toggleHaptics,
                                onSetControlMode = vm::setControlMode,
                                onSetPaddleSensitivity = vm::setPaddleSensitivity,
                                onSetTiltSensitivity = vm::setTiltSensitivity,
                                musicState = musicState,
                                onToggleMusic = vm::toggleMusic,
                                onPreviousMusic = vm::previousMusicTrack,
                                onNextMusic = vm::nextMusicTrack,
                                onSetMusicVolume = vm::setMusicVolume,
                                onSetSoundVolume = vm::setSoundVolume,
                                onPreviewSfxVolume = vm::previewSfxVolume
                            )

                            AppScreen.Themes -> ThemesScreen(
                                activeTheme = resolvedTheme,
                                progress = progress,
                                customThemes = customThemes,
                                statusBanner = statusBanner,
                                onDismissBanner = vm::clearStatusBanner,
                                onSelectTheme = vm::selectTheme,
                                onCreateTheme = { vm.navigateTo(AppScreen.ThemeEditor(null)) },
                                onEditTheme = { id -> vm.navigateTo(AppScreen.ThemeEditor(id)) },
                                onDeleteTheme = vm::deleteCustomTheme,
                                onExportTheme = vm::exportCustomTheme,
                                onImportTheme = vm::importCustomTheme,
                                onBack = vm::navigateBack
                            )

                            is AppScreen.ThemeEditor -> ThemeEditorScreen(
                                activeTheme = resolvedTheme,
                                initialSpec = vm.getCustomTheme(current.editingId),
                                onImportImage = vm::importPickedImage,
                                onPersistFolder = vm::persistFolderUri,
                                onCountFolderImages = vm::countFolderImages,
                                onPreviewSound = vm::previewSoundTimbre,
                                onSaveTheme = vm::saveAndActivateCustomTheme,
                                onDeleteTheme = vm::deleteCustomTheme,
                                onBack = vm::navigateBack
                            )

                            AppScreen.StatsBadges -> StatsBadgesScreen(
                                theme = resolvedTheme,
                                progress = progress,
                                onBack = vm::navigateBack
                            )

                            AppScreen.Settings -> SettingsScreen(
                                theme = resolvedTheme,
                                progress = progress,
                                isTiltAvailable = vm.isTiltAvailable,
                                onToggleSound = vm::toggleSound,
                                onToggleMusic = vm::toggleMusic,
                                musicState = musicState,
                                onPreviousMusic = vm::previousMusicTrack,
                                onNextMusic = vm::nextMusicTrack,
                                onSetMusicVolume = vm::setMusicVolume,
                                onSetSoundVolume = vm::setSoundVolume,
                                onPreviewSfxVolume = vm::previewSfxVolume,
                                musicPackState = musicPackState,
                                onDownloadMusicPack = vm::downloadFullMusicPack,
                                onCancelMusicPackDownload = vm::cancelMusicPackDownload,
                                onDeleteMusicPack = vm::deleteFullMusicPack,
                                onToggleHaptics = vm::toggleHaptics,
                                onToggleScreenShake = vm::toggleScreenShake,
                                onSetSensitivity = vm::setPaddleSensitivity,
                                onSetControlMode = vm::setControlMode,
                                onSetTiltSensitivity = vm::setTiltSensitivity,
                                onSetSoundPackOverride = vm::setSoundPackOverride,
                                onPreviewSound = vm::previewSoundTimbre,
                                onSetUnlockAllThemes = vm::setUnlockAllThemes,
                                onSetStreakReminderEnabled = vm::setStreakReminderEnabled,
                                onSetStreakReminderTime = vm::setStreakReminderTime,
                                onTestStreakReminder = vm::sendTestStreakReminder,
                                onResetProgress = vm::resetProgress,
                                isCheckingUpdate = updateState is UpdateCheckUiState.Checking,
                                onCheckUpdate = vm::checkForUpdates,
                                onOpenTutorial = vm::openQuickTutorial,
                                onBack = vm::navigateBack
                            )

                            AppScreen.About -> AboutScreen(
                                theme = resolvedTheme,
                                isCheckingUpdate = updateState is UpdateCheckUiState.Checking,
                                onCheckUpdate = vm::checkForUpdates,
                                onOpenTutorial = vm::openQuickTutorial,
                                onBack = vm::navigateBack
                            )
                        }
                    }

                    val activeCelebration = unlockCelebration
                    if (activeCelebration != null) {
                        UnlockCelebrationDialog(
                            celebration = activeCelebration,
                            activeTheme = resolvedTheme,
                            onActivateTheme = vm::activateUnlockedTheme,
                            onDismiss = vm::dismissUnlockCelebration
                        )
                    }

                    UpdateCheckDialog(
                        state = updateState,
                        theme = resolvedTheme,
                        onRetry = vm::checkForUpdates,
                        onDismiss = vm::dismissUpdateDialog
                    )

                    if (showQuickTutorial) {
                        QuickTutorialDialog(
                            theme = resolvedTheme,
                            onFinish = vm::dismissQuickTutorial
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        vm.onAppStarted()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        vm.onAppBackgrounded()
    }

    override fun onStop() {
        super.onStop()
        vm.onAppStopped()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enterImmersiveFullscreen()
        }
    }

    private fun enterImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
