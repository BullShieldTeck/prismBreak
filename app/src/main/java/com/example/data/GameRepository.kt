package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.GameThemes
import com.example.ui.theme.SoundTimbre
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import kotlin.math.max

private val Context.prismDataStore: DataStore<Preferences> by preferencesDataStore(name = "prismbreak_local_save")

enum class ControlMode {
    TOUCH,
    TILT
}

data class PlayerProgress(
    val highestUnlockedLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val levelBestScores: Map<Int, Int> = emptyMap(),
    val endlessHighScore: Int = 0,
    val endlessBestWave: Int = 1,
    val totalBricksBroken: Int = 0,
    val selectedThemeId: String = GameThemes.NeonCyber.id,
    val unlockAllThemes: Boolean = false,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val soundVolume: Float = 0.85f,
    val musicVolume: Float = 0.7f,
    val hapticsEnabled: Boolean = true,
    val screenShakeEnabled: Boolean = true,
    val paddleSensitivity: Float = 1.0f,
    val controlMode: ControlMode = ControlMode.TOUCH,
    val tiltSensitivity: Float = 1.0f,
    val soundPackOverride: SoundTimbre? = null,
    val currentStreakDays: Int = 1,
    val bestStreakDays: Int = 1,
    val lastPlayedDayEpoch: Long = 0L,
    val gamesPlayed: Int = 0,
    val bossesDefeated: Int = 0,
    val maxComboEver: Int = 0,
    val totalPowerUpsCollected: Int = 0,
    val customThemesCreated: Int = 0,
    val reminderPromptSeen: Boolean = false,
    val tutorialSeen: Boolean = false,
    val lastStreakPopupDayEpoch: Long = 0L,
    val streakReminderEnabled: Boolean = false,
    val streakReminderHour: Int = 19,
    val streakReminderMinute: Int = 0
) {
    val totalStars: Int
        get() = levelStars.values.sum()

    fun isThemeUnlocked(themeId: String): Boolean {
        if (unlockAllThemes || themeId.startsWith("custom_")) return true
        val theme = GameThemes.byId(themeId)
        return totalStars >= theme.requiredStars
    }
}

class GameRepository(private val context: Context) {

    private object Keys {
        val HIGHEST_LEVEL = intPreferencesKey("highest_level")
        val LEVEL_STARS = stringPreferencesKey("level_stars_csv")
        val LEVEL_SCORES = stringPreferencesKey("level_scores_csv")
        val ENDLESS_HIGH_SCORE = intPreferencesKey("endless_high_score")
        val ENDLESS_BEST_WAVE = intPreferencesKey("endless_best_wave")
        val TOTAL_BRICKS_BROKEN = intPreferencesKey("total_bricks_broken")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val UNLOCK_ALL_THEMES = booleanPreferencesKey("unlock_all_themes")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SCREEN_SHAKE_ENABLED = booleanPreferencesKey("screen_shake_enabled")
        val PADDLE_SENSITIVITY = floatPreferencesKey("paddle_sensitivity")
        val CONTROL_MODE = stringPreferencesKey("control_mode")
        val TILT_SENSITIVITY = floatPreferencesKey("tilt_sensitivity")
        val SOUND_PACK_OVERRIDE = stringPreferencesKey("sound_pack_override")
        val CURRENT_STREAK = intPreferencesKey("current_streak_days")
        val BEST_STREAK = intPreferencesKey("best_streak_days")
        val LAST_PLAYED_DAY = longPreferencesKey("last_played_day_epoch")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val BOSSES_DEFEATED = intPreferencesKey("bosses_defeated")
        val MAX_COMBO_EVER = intPreferencesKey("max_combo_ever")
        val POWERUPS_COLLECTED = intPreferencesKey("total_powerups_collected")
        val CUSTOM_THEMES_CREATED = intPreferencesKey("custom_themes_created")
        val REMINDER_PROMPT_SEEN = booleanPreferencesKey("reminder_prompt_seen")
        val TUTORIAL_SEEN = booleanPreferencesKey("tutorial_seen")
        val LAST_STREAK_POPUP_DAY = longPreferencesKey("last_streak_popup_day_epoch")
        val STREAK_REMINDER_ENABLED = booleanPreferencesKey("streak_reminder_enabled")
        val STREAK_REMINDER_HOUR = intPreferencesKey("streak_reminder_hour")
        val STREAK_REMINDER_MINUTE = intPreferencesKey("streak_reminder_minute")
    }

    val progressFlow: Flow<PlayerProgress> = context.prismDataStore.data.map { prefs ->
        val controlMode = runCatching {
            ControlMode.valueOf(prefs[Keys.CONTROL_MODE] ?: ControlMode.TOUCH.name)
        }.getOrDefault(ControlMode.TOUCH)

        val soundOverride = prefs[Keys.SOUND_PACK_OVERRIDE]?.let { raw ->
            if (raw.isBlank()) null else runCatching { SoundTimbre.valueOf(raw) }.getOrNull()
        }

        PlayerProgress(
            highestUnlockedLevel = (prefs[Keys.HIGHEST_LEVEL] ?: 1).coerceIn(1, 120),
            levelStars = parseIntMap(prefs[Keys.LEVEL_STARS]),
            levelBestScores = parseIntMap(prefs[Keys.LEVEL_SCORES]),
            endlessHighScore = prefs[Keys.ENDLESS_HIGH_SCORE] ?: 0,
            endlessBestWave = prefs[Keys.ENDLESS_BEST_WAVE] ?: 1,
            totalBricksBroken = prefs[Keys.TOTAL_BRICKS_BROKEN] ?: 0,
            selectedThemeId = prefs[Keys.SELECTED_THEME] ?: GameThemes.NeonCyber.id,
            unlockAllThemes = prefs[Keys.UNLOCK_ALL_THEMES] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            soundVolume = (prefs[Keys.SOUND_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.7f).coerceIn(0f, 1f),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            screenShakeEnabled = prefs[Keys.SCREEN_SHAKE_ENABLED] ?: true,
            paddleSensitivity = (prefs[Keys.PADDLE_SENSITIVITY] ?: 1.0f).coerceIn(0.75f, 1.5f),
            controlMode = controlMode,
            tiltSensitivity = (prefs[Keys.TILT_SENSITIVITY] ?: 1.0f).coerceIn(0.6f, 1.8f),
            soundPackOverride = soundOverride,
            currentStreakDays = prefs[Keys.CURRENT_STREAK] ?: 1,
            bestStreakDays = prefs[Keys.BEST_STREAK] ?: 1,
            lastPlayedDayEpoch = prefs[Keys.LAST_PLAYED_DAY] ?: 0L,
            gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
            bossesDefeated = prefs[Keys.BOSSES_DEFEATED] ?: 0,
            maxComboEver = prefs[Keys.MAX_COMBO_EVER] ?: 0,
            totalPowerUpsCollected = prefs[Keys.POWERUPS_COLLECTED] ?: 0,
            customThemesCreated = prefs[Keys.CUSTOM_THEMES_CREATED] ?: 0,
            reminderPromptSeen = prefs[Keys.REMINDER_PROMPT_SEEN] ?: false,
            tutorialSeen = prefs[Keys.TUTORIAL_SEEN] ?: false,
            lastStreakPopupDayEpoch = prefs[Keys.LAST_STREAK_POPUP_DAY] ?: 0L,
            streakReminderEnabled = prefs[Keys.STREAK_REMINDER_ENABLED] ?: false,
            streakReminderHour = (prefs[Keys.STREAK_REMINDER_HOUR] ?: 19).coerceIn(0, 23),
            streakReminderMinute = (prefs[Keys.STREAK_REMINDER_MINUTE] ?: 0).coerceIn(0, 59)
        )
    }

    suspend fun recordDailyActivity() {
        context.prismDataStore.edit { prefs ->
            updateStreakLocked(prefs)
        }
    }

    suspend fun recordCampaignVictory(
        levelNumber: Int,
        starsEarned: Int,
        score: Int,
        bricksBroken: Int,
        maxCombo: Int = 1,
        powerUpsCollected: Int = 0,
        isBoss: Boolean = false
    ) {
        context.prismDataStore.edit { prefs ->
            updateStreakLocked(prefs)
            val currentMax = prefs[Keys.HIGHEST_LEVEL] ?: 1
            if (levelNumber >= currentMax && levelNumber < 120) {
                prefs[Keys.HIGHEST_LEVEL] = levelNumber + 1
            }
            val starsMap = parseIntMap(prefs[Keys.LEVEL_STARS]).toMutableMap()
            val prevStars = starsMap[levelNumber] ?: 0
            if (starsEarned > prevStars) {
                starsMap[levelNumber] = starsEarned.coerceIn(1, 3)
            }
            prefs[Keys.LEVEL_STARS] = serializeIntMap(starsMap)

            val scoresMap = parseIntMap(prefs[Keys.LEVEL_SCORES]).toMutableMap()
            val prevScore = scoresMap[levelNumber] ?: 0
            if (score > prevScore) {
                scoresMap[levelNumber] = score
            }
            prefs[Keys.LEVEL_SCORES] = serializeIntMap(scoresMap)

            prefs[Keys.TOTAL_BRICKS_BROKEN] = (prefs[Keys.TOTAL_BRICKS_BROKEN] ?: 0) + bricksBroken
            prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            if (isBoss) {
                prefs[Keys.BOSSES_DEFEATED] = (prefs[Keys.BOSSES_DEFEATED] ?: 0) + 1
            }
            prefs[Keys.MAX_COMBO_EVER] = max(prefs[Keys.MAX_COMBO_EVER] ?: 0, maxCombo)
            prefs[Keys.POWERUPS_COLLECTED] = (prefs[Keys.POWERUPS_COLLECTED] ?: 0) + powerUpsCollected
        }
    }

    suspend fun recordEndlessRun(
        score: Int,
        wave: Int,
        bricksBroken: Int,
        maxCombo: Int = 1,
        powerUpsCollected: Int = 0
    ) {
        context.prismDataStore.edit { prefs ->
            updateStreakLocked(prefs)
            val prevBest = prefs[Keys.ENDLESS_HIGH_SCORE] ?: 0
            if (score > prevBest) {
                prefs[Keys.ENDLESS_HIGH_SCORE] = score
            }
            val prevWave = prefs[Keys.ENDLESS_BEST_WAVE] ?: 1
            if (wave > prevWave) {
                prefs[Keys.ENDLESS_BEST_WAVE] = wave
            }
            prefs[Keys.TOTAL_BRICKS_BROKEN] = (prefs[Keys.TOTAL_BRICKS_BROKEN] ?: 0) + bricksBroken
            prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            prefs[Keys.MAX_COMBO_EVER] = max(prefs[Keys.MAX_COMBO_EVER] ?: 0, maxCombo)
            prefs[Keys.POWERUPS_COLLECTED] = (prefs[Keys.POWERUPS_COLLECTED] ?: 0) + powerUpsCollected
        }
    }

    suspend fun recordIncrementalStats(
        bricksBrokenDelta: Int,
        maxCombo: Int,
        powerUpsDelta: Int,
        bossesDefeatedDelta: Int,
        isEndless: Boolean,
        endlessScore: Int,
        endlessWave: Int,
        countAsGamePlayed: Boolean
    ) {
        if (bricksBrokenDelta <= 0 &&
            powerUpsDelta <= 0 &&
            bossesDefeatedDelta <= 0 &&
            maxCombo <= 0 &&
            !isEndless &&
            !countAsGamePlayed
        ) return

        context.prismDataStore.edit { prefs ->
            updateStreakLocked(prefs)
            if (bricksBrokenDelta > 0) {
                prefs[Keys.TOTAL_BRICKS_BROKEN] = (prefs[Keys.TOTAL_BRICKS_BROKEN] ?: 0) + bricksBrokenDelta
            }
            if (powerUpsDelta > 0) {
                prefs[Keys.POWERUPS_COLLECTED] = (prefs[Keys.POWERUPS_COLLECTED] ?: 0) + powerUpsDelta
            }
            if (bossesDefeatedDelta > 0) {
                prefs[Keys.BOSSES_DEFEATED] = (prefs[Keys.BOSSES_DEFEATED] ?: 0) + bossesDefeatedDelta
            }
            if (maxCombo > 0) {
                prefs[Keys.MAX_COMBO_EVER] = max(prefs[Keys.MAX_COMBO_EVER] ?: 0, maxCombo)
            }
            if (isEndless) {
                val prevBest = prefs[Keys.ENDLESS_HIGH_SCORE] ?: 0
                if (endlessScore > prevBest) {
                    prefs[Keys.ENDLESS_HIGH_SCORE] = endlessScore
                }
                val prevWave = prefs[Keys.ENDLESS_BEST_WAVE] ?: 1
                if (endlessWave > prevWave) {
                    prefs[Keys.ENDLESS_BEST_WAVE] = endlessWave
                }
            }
            if (countAsGamePlayed) {
                prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            }
        }
    }

    suspend fun recordCustomThemeCreated() {
        context.prismDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_THEMES_CREATED] = (prefs[Keys.CUSTOM_THEMES_CREATED] ?: 0) + 1
        }
    }

    suspend fun selectTheme(themeId: String) {
        context.prismDataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME] = themeId
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.prismDataStore.edit { prefs -> prefs[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.prismDataStore.edit { prefs -> prefs[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.prismDataStore.edit { prefs -> prefs[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.prismDataStore.edit { prefs -> prefs[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun consumeDailyStreakPopupIfDue(): Boolean {
        var shouldShow = false
        context.prismDataStore.edit { prefs ->
            val today = currentLocalDayIndex()
            val lastShown = prefs[Keys.LAST_STREAK_POPUP_DAY] ?: 0L
            if (shouldShowStreakPopupToday(lastShown, today)) {
                prefs[Keys.LAST_STREAK_POPUP_DAY] = today
                shouldShow = true
            }
        }
        return shouldShow
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.prismDataStore.edit { prefs -> prefs[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setScreenShakeEnabled(enabled: Boolean) {
        context.prismDataStore.edit { prefs -> prefs[Keys.SCREEN_SHAKE_ENABLED] = enabled }
    }

    suspend fun setPaddleSensitivity(sensitivity: Float) {
        context.prismDataStore.edit { prefs -> prefs[Keys.PADDLE_SENSITIVITY] = sensitivity }
    }

    suspend fun setControlMode(mode: ControlMode) {
        context.prismDataStore.edit { prefs -> prefs[Keys.CONTROL_MODE] = mode.name }
    }

    suspend fun setTiltSensitivity(sensitivity: Float) {
        context.prismDataStore.edit { prefs -> prefs[Keys.TILT_SENSITIVITY] = sensitivity }
    }

    suspend fun setSoundPackOverride(timbre: SoundTimbre?) {
        context.prismDataStore.edit { prefs ->
            prefs[Keys.SOUND_PACK_OVERRIDE] = timbre?.name ?: ""
        }
    }

    suspend fun setUnlockAllThemes(unlockAll: Boolean) {
        context.prismDataStore.edit { prefs -> prefs[Keys.UNLOCK_ALL_THEMES] = unlockAll }
    }

    suspend fun markTutorialSeen() {
        context.prismDataStore.edit { prefs ->
            prefs[Keys.TUTORIAL_SEEN] = true
        }
    }

    suspend fun completeReminderOnboarding(acceptReminder: Boolean) {
        context.prismDataStore.edit { prefs ->
            prefs[Keys.REMINDER_PROMPT_SEEN] = true
            prefs[Keys.STREAK_REMINDER_ENABLED] = acceptReminder
        }
    }

    suspend fun setStreakReminderEnabled(enabled: Boolean) {
        context.prismDataStore.edit { prefs ->
            prefs[Keys.REMINDER_PROMPT_SEEN] = true
            prefs[Keys.STREAK_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setStreakReminderTime(hour: Int, minute: Int) {
        context.prismDataStore.edit { prefs ->
            prefs[Keys.STREAK_REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.STREAK_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun resetAllProgress() {
        context.prismDataStore.edit { prefs ->
            val keepSound = prefs[Keys.SOUND_ENABLED] ?: true
            val keepMusic = prefs[Keys.MUSIC_ENABLED] ?: true
            val keepSoundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.85f
            val keepMusicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.7f
            val keepHaptics = prefs[Keys.HAPTICS_ENABLED] ?: true
            val keepShake = prefs[Keys.SCREEN_SHAKE_ENABLED] ?: true
            val keepControl = prefs[Keys.CONTROL_MODE] ?: ControlMode.TOUCH.name
            val keepPromptSeen = prefs[Keys.REMINDER_PROMPT_SEEN] ?: false
            val keepTutorialSeen = prefs[Keys.TUTORIAL_SEEN] ?: false
            val keepReminderEnabled = prefs[Keys.STREAK_REMINDER_ENABLED] ?: false
            val keepReminderHour = prefs[Keys.STREAK_REMINDER_HOUR] ?: 19
            val keepReminderMinute = prefs[Keys.STREAK_REMINDER_MINUTE] ?: 0
            prefs.clear()
            prefs[Keys.SOUND_ENABLED] = keepSound
            prefs[Keys.MUSIC_ENABLED] = keepMusic
            prefs[Keys.SOUND_VOLUME] = keepSoundVolume
            prefs[Keys.MUSIC_VOLUME] = keepMusicVolume
            prefs[Keys.HAPTICS_ENABLED] = keepHaptics
            prefs[Keys.SCREEN_SHAKE_ENABLED] = keepShake
            prefs[Keys.CONTROL_MODE] = keepControl
            prefs[Keys.REMINDER_PROMPT_SEEN] = keepPromptSeen
            prefs[Keys.TUTORIAL_SEEN] = keepTutorialSeen
            prefs[Keys.STREAK_REMINDER_ENABLED] = keepReminderEnabled
            prefs[Keys.STREAK_REMINDER_HOUR] = keepReminderHour
            prefs[Keys.STREAK_REMINDER_MINUTE] = keepReminderMinute
        }
    }

    private fun updateStreakLocked(prefs: androidx.datastore.preferences.core.MutablePreferences) {
        val today = currentLocalDayIndex()
        val lastDay = prefs[Keys.LAST_PLAYED_DAY] ?: 0L
        val current = prefs[Keys.CURRENT_STREAK] ?: 1
        val best = prefs[Keys.BEST_STREAK] ?: 1

        val nextStreak = when {
            lastDay == 0L -> 1
            today == lastDay -> current
            today == lastDay + 1L -> current + 1
            else -> 1
        }
        prefs[Keys.CURRENT_STREAK] = nextStreak
        prefs[Keys.BEST_STREAK] = max(best, nextStreak)
        prefs[Keys.LAST_PLAYED_DAY] = today
    }

    private fun currentLocalDayIndex(): Long {
        val cal = Calendar.getInstance()
        val tzOffset = cal.timeZone.getOffset(cal.timeInMillis)
        return (cal.timeInMillis + tzOffset) / 86_400_000L
    }

    private fun parseIntMap(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val k = parts[0].toIntOrNull()
                val v = parts[1].toIntOrNull()
                if (k != null && v != null) k to v else null
            } else null
        }.toMap()
    }

    private fun serializeIntMap(map: Map<Int, Int>): String {
        return map.entries.sortedBy { it.key }.joinToString(";") { "${it.key}:${it.value}" }
    }

    companion object {
        fun shouldShowStreakPopupToday(lastShownDayEpoch: Long, todayDayEpoch: Long): Boolean =
            lastShownDayEpoch != todayDayEpoch
    }
}
