package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.audio.HapticHelper
import com.example.audio.MusicEngine
import com.example.audio.MusicPackManager
import com.example.audio.MusicPackUiState
import com.example.audio.MusicPlaybackState
import com.example.audio.SoundEngine
import com.example.audio.TiltController
import com.example.data.BadgeCatalog
import com.example.data.ControlMode
import com.example.data.CustomThemeSpec
import com.example.data.CustomThemeStore
import com.example.data.GameRepository
import com.example.data.PlayerProgress
import com.example.engine.GameEngine
import com.example.engine.GameRenderSnapshot
import com.example.engine.GameSoundEvent
import com.example.engine.GameStatus
import com.example.notifications.StreakReminderManager
import com.example.ui.components.UnlockCelebration
import com.example.ui.theme.GameTheme
import com.example.ui.theme.GameThemes
import com.example.ui.theme.SoundTimbre
import com.example.update.UpdateCheckUiState
import com.example.update.UpdateChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface AppScreen {
    data object Splash : AppScreen
    data object Home : AppScreen
    data object LevelSelect : AppScreen
    data object Game : AppScreen
    data object Themes : AppScreen
    data class ThemeEditor(val editingId: String? = null) : AppScreen
    data object StatsBadges : AppScreen
    data object Settings : AppScreen
    data object About : AppScreen
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(application)
    private val customThemeStore = CustomThemeStore(application)
    private val soundEngine = SoundEngine()
    private val musicEngine = MusicEngine(application)
    val musicState: StateFlow<MusicPlaybackState> = musicEngine.playbackState
    private val _musicPackState = MutableStateFlow(
        MusicPackManager.inspectState(application, musicEngine.bundledTrackCount)
    )
    val musicPackState: StateFlow<MusicPackUiState> = _musicPackState.asStateFlow()
    private var musicPackDownloadJob: Job? = null
    private val hapticHelper = HapticHelper(application)

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    val progress: StateFlow<PlayerProgress> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PlayerProgress()
    )

    val customThemes: StateFlow<List<CustomThemeSpec>> = customThemeStore.themes

    val activeTheme: StateFlow<GameTheme> = combine(progress, customThemes) { p, customs ->
        val customMatch = customs.firstOrNull { it.id == p.selectedThemeId }
        if (customMatch != null) {
            customMatch.toGameTheme()
        } else {
            val candidate = GameThemes.byId(p.selectedThemeId)
            if (p.isThemeUnlocked(candidate.id)) candidate else GameThemes.NeonCyber
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = GameThemes.NeonCyber
    )

    private val _activeBgBitmap = MutableStateFlow<ImageBitmap?>(null)
    val activeBgBitmap: StateFlow<ImageBitmap?> = _activeBgBitmap.asStateFlow()
    private var lastBgImageKey: String? = null
    private var lastWaveObserved: Int = 1

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _showReminderOnboardingDialog = MutableStateFlow(false)
    val showReminderOnboardingDialog: StateFlow<Boolean> = _showReminderOnboardingDialog.asStateFlow()

    private val _showStreakDialog = MutableStateFlow(false)
    val showStreakDialog: StateFlow<Boolean> = _showStreakDialog.asStateFlow()
    private val _showQuickTutorial = MutableStateFlow(false)
    val showQuickTutorial: StateFlow<Boolean> = _showQuickTutorial.asStateFlow()
    private var tutorialTriggeredAtStartup = false
    private var startupDialogsHandledThisSession = false

    private val _unlockCelebration = MutableStateFlow<UnlockCelebration?>(null)
    val unlockCelebration: StateFlow<UnlockCelebration?> = _unlockCelebration.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateCheckUiState>(UpdateCheckUiState.Idle)
    val updateState: StateFlow<UpdateCheckUiState> = _updateState.asStateFlow()
    private var updateCheckJob: Job? = null

    private var isAppForegrounded = true
    private var lastSyncedGameStatus: GameStatus? = null
    private val statsMutex = Mutex()
    private var runBaselineThemeIds: Set<String>? = null
    private var runBaselineBadgeIds: Set<String>? = null
    private var campaignGameOverProcessedForRun = false

    private val gameEngine = GameEngine(
        onSoundEvent = { event ->
            when (event) {
                GameSoundEvent.PaddleHit -> soundEngine.playPaddleHit()
                GameSoundEvent.WallHit -> soundEngine.playWallHit()
                is GameSoundEvent.BrickHit -> soundEngine.playBrickHit(event.combo, event.destroyed)
                GameSoundEvent.ArmorClang -> soundEngine.playArmorClang()
                GameSoundEvent.Explosion -> soundEngine.playExplosion()
                is GameSoundEvent.PowerUpCollected -> soundEngine.playPowerUp(event.isMalus)
                GameSoundEvent.LaserFired -> soundEngine.playLaser()
                GameSoundEvent.ShieldDeflect -> soundEngine.playShieldDeflect()
                GameSoundEvent.LifeLost -> soundEngine.playLifeLost()
                GameSoundEvent.Victory -> soundEngine.playVictory()
            }
        },
        onHapticLight = { hapticHelper.lightTap() },
        onHapticMedium = { hapticHelper.mediumImpact() },
        onHapticHeavy = { hapticHelper.heavyExplosion() },
        onLevelVictory = { level, stars, score, bricksBroken, maxCombo, powerUps, isBoss ->
            viewModelScope.launch {
                statsMutex.withLock {
                    repository.recordCampaignVictory(
                        levelNumber = level,
                        starsEarned = stars,
                        score = score,
                        bricksBroken = bricksBroken,
                        maxCombo = maxCombo,
                        powerUpsCollected = powerUps,
                        isBoss = isBoss
                    )
                    evaluatePostGameUnlocks(repository.progressFlow.first())
                }
            }
        },
        onEndlessGameOver = { score, wave, bricksBroken, maxCombo, powerUps ->
            viewModelScope.launch {
                statsMutex.withLock {
                    repository.recordEndlessRun(
                        score = score,
                        wave = wave,
                        bricksBroken = bricksBroken,
                        maxCombo = maxCombo,
                        powerUpsCollected = powerUps
                    )
                    evaluatePostGameUnlocks(repository.progressFlow.first())
                }
            }
        }
    )

    private val tiltController = TiltController(application) { normalizedX ->
        val mode = progress.value.controlMode
        if (mode == ControlMode.TILT && _screen.value == AppScreen.Game) {
            gameEngine.setTiltInput(normalizedX * progress.value.tiltSensitivity)
        } else {
            gameEngine.setTiltInput(0f)
        }
    }

    val isTiltAvailable: Boolean = tiltController.isAvailable

    private val _renderSnapshot = MutableStateFlow(gameEngine.snapshot())
    val renderSnapshot: StateFlow<GameRenderSnapshot> = _renderSnapshot.asStateFlow()

    private val initialDailyActivityJob: Job

    init {
        initialDailyActivityJob = viewModelScope.launch {
            repository.recordDailyActivity()
        }
        viewModelScope.launch {
            progress.collect { p ->
                soundEngine.enabled = p.soundEnabled
                soundEngine.masterVolume = p.soundVolume
                hapticHelper.enabled = p.hapticsEnabled
                soundEngine.activeTimbre = p.soundPackOverride ?: activeTheme.value.soundTimbre
                syncTiltSensorState()
                syncMusicState()
                StreakReminderManager.syncPreferencesAndSchedule(
                    context = getApplication(),
                    enabled = p.reminderPromptSeen && p.streakReminderEnabled,
                    hour = p.streakReminderHour,
                    minute = p.streakReminderMinute,
                    currentStreakDays = p.currentStreakDays
                )
            }
        }
        viewModelScope.launch {
            combine(activeTheme, customThemes) { t, customs ->
                t to customs.firstOrNull { it.id == t.id }
            }.collect { (t, customSpec) ->
                soundEngine.activeTimbre = progress.value.soundPackOverride ?: t.soundTimbre
                gameEngine.updateTheme(t)
                syncMusicState()
                if (customSpec != null) {
                    refreshBackgroundBitmapFor(customSpec)
                } else {
                    _activeBgBitmap.value = null
                    lastBgImageKey = null
                }
            }
        }
    }

    fun syncResolvedThemeForEngine(theme: GameTheme) {
        gameEngine.updateTheme(theme)
    }

    fun syncMusicState() {
        if (!isAppForegrounded) {
            musicEngine.pauseImmediately()
            return
        }
        val enabled = progress.value.musicEnabled && _screen.value != AppScreen.Splash
        val status = _renderSnapshot.value.status
        val isInActiveGame = _screen.value == AppScreen.Game &&
            (status == GameStatus.PLAYING || status == GameStatus.READY_TO_LAUNCH)
        musicEngine.setPlaybackContext(
            foreground = true,
            enabled = enabled,
            isInActiveGame = isInActiveGame,
            volume = progress.value.musicVolume
        )
    }

    fun onAppStarted() {
        isAppForegrounded = true
        syncMusicState()
    }

    fun onAppStopped() {
        isAppForegrounded = false
        musicEngine.pauseImmediately()
        tiltController.stop()
        flushPendingStats()
    }

    override fun onCleared() {
        super.onCleared()
        tiltController.stop()
        musicEngine.release()
    }

    fun syncTiltSensorState() {
        val shouldRun = _screen.value == AppScreen.Game &&
            progress.value.controlMode == ControlMode.TILT
        if (shouldRun) {
            tiltController.start()
        } else {
            tiltController.stop()
            gameEngine.setTiltInput(0f)
        }
    }

    private fun refreshBackgroundBitmapFor(spec: CustomThemeSpec) {
        viewModelScope.launch {
            val loaded = customThemeStore.loadRandomBackgroundBitmap(spec, lastBgImageKey)
            if (loaded != null) {
                lastBgImageKey = loaded.first
                _activeBgBitmap.value = loaded.second
            } else {
                _activeBgBitmap.value = null
                lastBgImageKey = null
            }
        }
    }

    private fun refreshBackgroundIfCustom() {
        val currentId = activeTheme.value.id
        val spec = customThemeStore.getById(currentId) ?: return
        refreshBackgroundBitmapFor(spec)
    }

    fun finishSplash() {
        if (_screen.value == AppScreen.Splash) {
            _screen.value = AppScreen.Home
            syncTiltSensorState()
            syncMusicState()
            if (!startupDialogsHandledThisSession) {
                startupDialogsHandledThisSession = true
                viewModelScope.launch {
                    initialDailyActivityJob.join()
                    val p = repository.progressFlow.first()
                    if (!p.tutorialSeen) {
                        tutorialTriggeredAtStartup = true
                        _showQuickTutorial.value = true
                    } else {
                        continueStartupDialogsAfterTutorial(p)
                    }
                }
            }
        }
    }

    private suspend fun continueStartupDialogsAfterTutorial(p: PlayerProgress) {
        if (!p.reminderPromptSeen) {
            _showReminderOnboardingDialog.value = true
        } else if (repository.consumeDailyStreakPopupIfDue()) {
            _showStreakDialog.value = true
            soundEngine.playStreakFanfare(p.currentStreakDays)
        }
    }

    fun openQuickTutorial() {
        tutorialTriggeredAtStartup = false
        _showQuickTutorial.value = true
    }

    fun dismissQuickTutorial() {
        val wasStartup = tutorialTriggeredAtStartup
        tutorialTriggeredAtStartup = false
        _showQuickTutorial.value = false
        viewModelScope.launch {
            repository.markTutorialSeen()
            if (wasStartup) {
                continueStartupDialogsAfterTutorial(repository.progressFlow.first())
            }
        }
    }

    fun onReminderOnboardingAccepted() {
        _showReminderOnboardingDialog.value = false
        viewModelScope.launch {
            repository.completeReminderOnboarding(acceptReminder = true)
        }
    }

    fun onReminderOnboardingDeclined() {
        _showReminderOnboardingDialog.value = false
        viewModelScope.launch {
            repository.completeReminderOnboarding(acceptReminder = false)
            showStreakDialogAfterOnboarding()
        }
    }

    fun showStreakDialogAfterOnboarding() {
        if (!_showStreakDialog.value) {
            viewModelScope.launch {
                if (!_showStreakDialog.value && repository.consumeDailyStreakPopupIfDue()) {
                    _showStreakDialog.value = true
                    soundEngine.playStreakFanfare(progress.value.currentStreakDays)
                }
            }
        }
    }

    fun dismissStreakDialog() {
        _showStreakDialog.value = false
    }

    fun navigateTo(target: AppScreen) {
        _screen.value = target
        syncTiltSensorState()
        syncMusicState()
    }

    fun navigateBack() {
        when (_screen.value) {
            AppScreen.Game -> {
                val snap = _renderSnapshot.value
                if (snap.status == GameStatus.PLAYING || snap.status == GameStatus.READY_TO_LAUNCH) {
                    gameEngine.pause()
                    _renderSnapshot.value = gameEngine.snapshot()
                } else {
                    _screen.value = if (snap.isEndlessMode) AppScreen.Home else AppScreen.LevelSelect
                }
            }
            is AppScreen.ThemeEditor -> {
                _screen.value = AppScreen.Themes
            }
            AppScreen.LevelSelect, AppScreen.Themes, AppScreen.StatsBadges, AppScreen.Settings, AppScreen.About -> {
                _screen.value = AppScreen.Home
            }
            else -> Unit
        }
        syncTiltSensorState()
        syncMusicState()
    }

    private var statsFlushCounter = 0

    fun flushPendingStats(
        countAsGamePlayed: Boolean = false,
        checkUnlocksAfter: Boolean = false
    ) {
        val delta = gameEngine.consumePendingStatsDelta()
        val hasDelta = delta.bricksBrokenDelta != 0 ||
            delta.powerUpsDelta != 0 ||
            delta.bossesDefeatedDelta != 0 ||
            delta.isEndless ||
            countAsGamePlayed
        if (!hasDelta && !checkUnlocksAfter) return

        viewModelScope.launch {
            statsMutex.withLock {
                if (hasDelta) {
                    repository.recordIncrementalStats(
                        bricksBrokenDelta = delta.bricksBrokenDelta,
                        maxCombo = delta.maxCombo,
                        powerUpsDelta = delta.powerUpsDelta,
                        bossesDefeatedDelta = delta.bossesDefeatedDelta,
                        isEndless = delta.isEndless,
                        endlessScore = delta.endlessScore,
                        endlessWave = delta.endlessWave,
                        countAsGamePlayed = countAsGamePlayed
                    )
                }
                if (checkUnlocksAfter) {
                    evaluatePostGameUnlocks(repository.progressFlow.first())
                }
            }
        }
    }

    private fun captureRunBaseline() {
        campaignGameOverProcessedForRun = false
        viewModelScope.launch {
            statsMutex.withLock {
                val base = repository.progressFlow.first()
                runBaselineThemeIds = GameThemes.unlockedByStars(base.totalStars).map { it.id }.toSet()
                runBaselineBadgeIds = BadgeCatalog.unlockedIds(base)
            }
        }
    }

    private fun evaluatePostGameUnlocks(updated: PlayerProgress) {
        val currentUnlockedThemes = GameThemes.unlockedByStars(updated.totalStars)
        val currentUnlockedBadgeIds = BadgeCatalog.unlockedIds(updated)

        val baseThemes = runBaselineThemeIds ?: currentUnlockedThemes.map { it.id }.toSet()
        val baseBadges = runBaselineBadgeIds ?: currentUnlockedBadgeIds

        val newThemes = currentUnlockedThemes.filter { it.id !in baseThemes }
        val newBadges = BadgeCatalog.all.filter { it.id in currentUnlockedBadgeIds && it.id !in baseBadges }

        runBaselineThemeIds = currentUnlockedThemes.map { it.id }.toSet()
        runBaselineBadgeIds = currentUnlockedBadgeIds

        if (newThemes.isNotEmpty() || newBadges.isNotEmpty()) {
            val existing = _unlockCelebration.value
            val mergedThemes = ((existing?.newThemes.orEmpty()) + newThemes).distinctBy { it.id }
            val mergedBadges = ((existing?.newBadges.orEmpty()) + newBadges).distinctBy { it.id }
            _unlockCelebration.value = UnlockCelebration(
                newThemes = mergedThemes,
                newBadges = mergedBadges
            )
            if (_screen.value == AppScreen.Game && gameEngine.snapshot().status == GameStatus.PLAYING) {
                gameEngine.pause()
                _renderSnapshot.value = gameEngine.snapshot()
            }
            soundEngine.playUnlockCelebration()
            hapticHelper.mediumImpact()
        }
    }

    fun dismissUnlockCelebration() {
        _unlockCelebration.value = null
    }

    fun activateUnlockedTheme(themeId: String) {
        selectTheme(themeId)
    }

    fun onAppBackgrounded() {
        if (_screen.value == AppScreen.Game) {
            pauseGame()
        } else {
            flushPendingStats()
        }
    }

    fun startCampaignLevel(levelNumber: Int) {
        flushPendingStats()
        captureRunBaseline()
        val best = progress.value.levelBestScores[levelNumber] ?: 0
        gameEngine.updateTheme(activeTheme.value)
        gameEngine.startCampaignLevel(levelNumber, best)
        _renderSnapshot.value = gameEngine.snapshot()
        lastWaveObserved = 1
        refreshBackgroundIfCustom()
        _screen.value = AppScreen.Game
        lastSyncedGameStatus = _renderSnapshot.value.status
        syncTiltSensorState()
        syncMusicState()
    }

    fun startEndlessMode() {
        flushPendingStats()
        captureRunBaseline()
        val best = progress.value.endlessHighScore
        gameEngine.updateTheme(activeTheme.value)
        gameEngine.startEndlessMode(best)
        _renderSnapshot.value = gameEngine.snapshot()
        lastWaveObserved = 1
        refreshBackgroundIfCustom()
        _screen.value = AppScreen.Game
        lastSyncedGameStatus = _renderSnapshot.value.status
        syncTiltSensorState()
        syncMusicState()
    }

    fun stepSimulation(deltaSeconds: Float) {
        gameEngine.step(deltaSeconds)
        val snap = gameEngine.snapshot()
        _renderSnapshot.value = snap
        if (snap.status != lastSyncedGameStatus) {
            lastSyncedGameStatus = snap.status
            syncMusicState()
        }
        statsFlushCounter++
        if (!snap.isEndlessMode && snap.status == GameStatus.GAME_OVER && !campaignGameOverProcessedForRun) {
            campaignGameOverProcessedForRun = true
            val delta = gameEngine.consumePendingStatsDelta()
            viewModelScope.launch {
                statsMutex.withLock {
                    repository.recordIncrementalStats(
                        bricksBrokenDelta = delta.bricksBrokenDelta,
                        maxCombo = delta.maxCombo,
                        powerUpsDelta = delta.powerUpsDelta,
                        bossesDefeatedDelta = delta.bossesDefeatedDelta,
                        isEndless = false,
                        endlessScore = 0,
                        endlessWave = 1,
                        countAsGamePlayed = true
                    )
                    evaluatePostGameUnlocks(repository.progressFlow.first())
                }
            }
        } else if (snap.isEndlessMode && snap.endlessWave != lastWaveObserved) {
            lastWaveObserved = snap.endlessWave
            refreshBackgroundIfCustom()
            flushPendingStats(checkUnlocksAfter = true)
        } else if (statsFlushCounter >= 120) {
            statsFlushCounter = 0
            flushPendingStats()
        }
    }

    fun movePaddleBy(deltaWorldX: Float) {
        val sensitivity = progress.value.paddleSensitivity
        gameEngine.movePaddleBy(deltaWorldX * sensitivity)
        _renderSnapshot.value = gameEngine.snapshot()
    }

    fun onArenaTap() {
        gameEngine.onTapAction()
        _renderSnapshot.value = gameEngine.snapshot()
    }

    fun pauseGame() {
        flushPendingStats()
        gameEngine.pause()
        _renderSnapshot.value = gameEngine.snapshot()
        lastSyncedGameStatus = _renderSnapshot.value.status
        syncMusicState()
    }

    fun resumeGame() {
        gameEngine.resume()
        _renderSnapshot.value = gameEngine.snapshot()
        lastSyncedGameStatus = _renderSnapshot.value.status
        syncMusicState()
    }

    fun restartCurrentGame() {
        flushPendingStats()
        val snap = _renderSnapshot.value
        if (snap.isEndlessMode) {
            startEndlessMode()
        } else {
            val lvl = snap.levelMeta?.number ?: 1
            startCampaignLevel(lvl)
        }
    }

    fun playNextLevel() {
        flushPendingStats()
        val current = _renderSnapshot.value.levelMeta?.number ?: 1
        val next = (current + 1).coerceAtMost(120)
        startCampaignLevel(next)
    }

    fun quitGameToMenu() {
        flushPendingStats()
        val snap = _renderSnapshot.value
        _screen.value = if (snap.isEndlessMode) AppScreen.Home else AppScreen.LevelSelect
        syncTiltSensorState()
        syncMusicState()
    }

    fun quitGameToHome() {
        flushPendingStats()
        _screen.value = AppScreen.Home
        syncTiltSensorState()
        syncMusicState()
    }

    fun selectTheme(themeId: String) {
        if (!progress.value.isThemeUnlocked(themeId)) return
        viewModelScope.launch { repository.selectTheme(themeId) }
    }

    fun getCustomTheme(id: String?): CustomThemeSpec? = id?.let { customThemeStore.getById(it) }

    fun countFolderImages(spec: CustomThemeSpec): Int = customThemeStore.countFolderImages(spec)

    suspend fun importPickedImage(uri: Uri): String? = customThemeStore.importPickedImage(uri)

    suspend fun persistFolderUri(treeUri: Uri): String? = customThemeStore.persistFolderPermission(treeUri)

    fun saveAndActivateCustomTheme(spec: CustomThemeSpec) {
        val isNew = customThemeStore.getById(spec.id) == null
        viewModelScope.launch {
            customThemeStore.saveTheme(spec)
            if (isNew) repository.recordCustomThemeCreated()
            repository.selectTheme(spec.id)
            _screen.value = AppScreen.Themes
            syncMusicState()
        }
    }

    fun deleteCustomTheme(themeId: String) {
        viewModelScope.launch {
            customThemeStore.deleteTheme(themeId)
            if (progress.value.selectedThemeId == themeId) {
                repository.selectTheme(GameThemes.NeonCyber.id)
            }
            _statusBanner.value = "Thème supprimé"
        }
    }

    fun exportCustomTheme(spec: CustomThemeSpec, destUri: Uri) {
        viewModelScope.launch {
            val ok = customThemeStore.exportThemeToUri(spec, destUri)
            _statusBanner.value = if (ok) "Thème « ${spec.name} » exporté (images incluses)" else "Échec de l'export"
        }
    }

    fun importCustomTheme(srcUri: Uri) {
        viewModelScope.launch {
            val imported = customThemeStore.importThemeFromUri(srcUri)
            if (imported != null) {
                repository.selectTheme(imported.id)
                _statusBanner.value = "Thème « ${imported.name} » importé et activé"
            } else {
                _statusBanner.value = "Fichier de thème invalide"
            }
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun previewSoundTimbre(timbre: SoundTimbre) {
        val prev = soundEngine.activeTimbre
        val prevEnabled = soundEngine.enabled
        soundEngine.enabled = true
        soundEngine.activeTimbre = timbre
        soundEngine.playBrickHit(combo = 4, destroyed = true)
        soundEngine.activeTimbre = prev
        soundEngine.enabled = prevEnabled
    }

    fun toggleSound() {
        val next = !progress.value.soundEnabled
        viewModelScope.launch { repository.setSoundEnabled(next) }
    }

    fun toggleMusic() {
        val next = !progress.value.musicEnabled
        viewModelScope.launch { repository.setMusicEnabled(next) }
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        musicEngine.setVolume(clamped)
        viewModelScope.launch { repository.setMusicVolume(clamped) }
    }

    fun setSoundVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        soundEngine.masterVolume = clamped
        viewModelScope.launch { repository.setSoundVolume(clamped) }
    }

    fun previewSfxVolume() {
        if (progress.value.soundEnabled && progress.value.soundVolume > 0.01f) {
            soundEngine.playPaddleHit()
        }
    }

    fun nextMusicTrack() {
        if (!progress.value.musicEnabled) {
            viewModelScope.launch { repository.setMusicEnabled(true) }
        }
        musicEngine.nextTrack()
    }

    fun previousMusicTrack() {
        if (!progress.value.musicEnabled) {
            viewModelScope.launch { repository.setMusicEnabled(true) }
        }
        musicEngine.previousTrack()
    }

    fun downloadFullMusicPack() {
        if (_musicPackState.value is MusicPackUiState.Downloading) return
        musicPackDownloadJob?.cancel()
        _musicPackState.value = MusicPackUiState.Downloading(
            progress = null,
            downloadedBytes = 0L,
            totalBytes = 0L,
            phase = "Connexion à GitHub…"
        )
        musicPackDownloadJob = viewModelScope.launch {
            val result = MusicPackManager.downloadAndInstallPack(
                context = getApplication(),
                bundledCount = musicEngine.bundledTrackCount,
                userAgent = "PrismBreak-Android/${BuildConfig.VERSION_NAME}",
                onProgress = { progressState ->
                    _musicPackState.value = progressState
                }
            )
            _musicPackState.value = result
            if (result is MusicPackUiState.Installed) {
                musicEngine.refreshCatalog()
            }
        }
    }

    fun cancelMusicPackDownload() {
        musicPackDownloadJob?.cancel()
        musicPackDownloadJob = null
        _musicPackState.value = MusicPackManager.inspectState(
            context = getApplication(),
            bundledCount = musicEngine.bundledTrackCount
        )
    }

    fun deleteFullMusicPack() {
        musicPackDownloadJob?.cancel()
        musicPackDownloadJob = null
        viewModelScope.launch {
            val updatedState = withContext(Dispatchers.IO) {
                MusicPackManager.deletePack(
                    context = getApplication(),
                    bundledCount = musicEngine.bundledTrackCount
                )
            }
            _musicPackState.value = updatedState
            musicEngine.refreshCatalog()
        }
    }

    fun toggleHaptics() {
        val next = !progress.value.hapticsEnabled
        viewModelScope.launch { repository.setHapticsEnabled(next) }
    }

    fun toggleScreenShake() {
        val next = !progress.value.screenShakeEnabled
        viewModelScope.launch { repository.setScreenShakeEnabled(next) }
    }

    fun setPaddleSensitivity(value: Float) {
        viewModelScope.launch { repository.setPaddleSensitivity(value) }
    }

    fun setControlMode(mode: ControlMode) {
        viewModelScope.launch { repository.setControlMode(mode) }
    }

    fun toggleControlModeQuick() {
        val next = if (progress.value.controlMode == ControlMode.TOUCH) ControlMode.TILT else ControlMode.TOUCH
        viewModelScope.launch { repository.setControlMode(next) }
    }

    fun setTiltSensitivity(value: Float) {
        viewModelScope.launch { repository.setTiltSensitivity(value) }
    }

    fun setSoundPackOverride(timbre: SoundTimbre?) {
        viewModelScope.launch { repository.setSoundPackOverride(timbre) }
    }

    fun setUnlockAllThemes(unlockAll: Boolean) {
        viewModelScope.launch { repository.setUnlockAllThemes(unlockAll) }
    }

    fun setStreakReminderEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setStreakReminderEnabled(enabled) }
    }

    fun setStreakReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch { repository.setStreakReminderTime(hour, minute) }
    }

    fun sendTestStreakReminder() {
        val p = progress.value
        StreakReminderManager.syncPreferencesAndSchedule(
            context = getApplication(),
            enabled = p.streakReminderEnabled,
            hour = p.streakReminderHour,
            minute = p.streakReminderMinute,
            currentStreakDays = p.currentStreakDays
        )
        StreakReminderManager.showReminderNow(getApplication(), isTest = true)
    }

    fun resetProgress() {
        _unlockCelebration.value = null
        runBaselineThemeIds = null
        runBaselineBadgeIds = null
        viewModelScope.launch {
            statsMutex.withLock {
                repository.resetAllProgress()
            }
        }
    }

    fun checkForUpdates() {
        if (_updateState.value is UpdateCheckUiState.Checking) return
        updateCheckJob?.cancel()
        _updateState.value = UpdateCheckUiState.Checking
        updateCheckJob = viewModelScope.launch {
            val result = UpdateChecker.checkForUpdate(getApplication())
            if (_updateState.value is UpdateCheckUiState.Checking) {
                _updateState.value = result
            }
        }
    }

    fun dismissUpdateDialog() {
        updateCheckJob?.cancel()
        updateCheckJob = null
        _updateState.value = UpdateCheckUiState.Idle
    }
}
