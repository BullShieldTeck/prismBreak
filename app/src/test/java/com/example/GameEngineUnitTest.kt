package com.example

import com.example.data.BadgeCatalog
import com.example.data.PlayerProgress
import com.example.engine.BrickType
import com.example.engine.GameConstants
import com.example.engine.GameEngine
import com.example.engine.GameStatus
import com.example.engine.LevelCatalog
import com.example.notifications.StreakReminderManager
import com.example.ui.theme.GameThemes
import com.example.ui.theme.MusicTrack
import com.example.ui.theme.SoundTimbre
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import kotlin.math.abs
import kotlin.random.Random

class GameEngineUnitTest {

    @Test
    fun allOneHundredTwentyCampaignLevelsAreValidAndBossesAtTens() {
        assertEquals(120, LevelCatalog.allMetadata.size)
        for (lvl in 1..120) {
            val def = LevelCatalog.getLevel(lvl)
            assertEquals(lvl, def.meta.number)
            val isBoss = lvl % 10 == 0
            assertEquals(isBoss, def.meta.isBoss)
            assertTrue("Level $lvl must contain breakable bricks", def.bricks.any { it.isRequiredToClear })
            if (isBoss) {
                assertTrue("Boss level $lvl must contain BOSS_CORE", def.bricks.any { it.type == BrickType.BOSS_CORE })
            }
        }
    }

    @Test
    fun endlessWavesScaleAndHaveMiniBossEveryFiveWaves() {
        val rnd = Random(123)
        val w1 = LevelCatalog.generateEndlessWave(1, rnd)
        val w5 = LevelCatalog.generateEndlessWave(5, rnd)
        assertTrue(w1.bricks.isNotEmpty())
        assertTrue(w5.meta.isBoss)
        assertTrue(w5.bricks.any { it.type == BrickType.BOSS_CORE })
    }

    @Test
    fun fifteenVisualThemesScaleUpToThreeSixtyStarsAndFiveAtLaunch() {
        assertEquals(15, GameThemes.all.size)
        assertEquals(15, GameThemes.all.map { it.id }.toSet().size)
        assertEquals(9, SoundTimbre.entries.size)
        assertEquals(10, MusicTrack.entries.size)

        val starterIds = GameThemes.all.filter { it.requiredStars == 0 }.map { it.id }.toSet()
        assertEquals(
            setOf("neon_cyber", "obsidian_glass", "amoled_pure", "pure_light", "material_you"),
            starterIds
        )
        assertEquals(360, GameThemes.all.maxOf { it.requiredStars })
        assertEquals(15, GameThemes.unlockedByStarsCount(360))
        assertTrue(GameThemes.PureLight.isLight)
        assertEquals(androidx.compose.ui.graphics.Color.White, GameThemes.PureLight.bgTop)
        assertEquals(androidx.compose.ui.graphics.Color.White, GameThemes.PureLight.bgBottom)
        assertTrue(GameThemes.all.none { it.id == "mica_liquid_glass" })
    }

    @Test
    fun badgeCatalogTracksStreaksThemesAndAchievementsCorrectly() {
        assertEquals(28, BadgeCatalog.all.size)
        assertEquals(28, BadgeCatalog.all.map { it.id }.toSet().size)

        val emptyBadges = BadgeCatalog.unlockedIds(PlayerProgress())
        assertTrue(emptyBadges.isEmpty())

        val activePlayer = PlayerProgress(
            totalBricksBroken = 10500,
            bestStreakDays = 7,
            maxComboEver = 9,
            bossesDefeated = 12,
            highestUnlockedLevel = 90,
            levelStars = (1..120).associateWith { 3 },
            totalPowerUpsCollected = 120,
            customThemesCreated = 1
        )
        val unlocked = BadgeCatalog.unlockedIds(activePlayer)
        assertTrue(unlocked.contains("first_break"))
        assertTrue(unlocked.contains("brick_hunter"))
        assertTrue(unlocked.contains("titan_slayer"))
        assertTrue(unlocked.contains("streak_3"))
        assertTrue(unlocked.contains("streak_7"))
        assertTrue(unlocked.contains("combo_master"))
        assertTrue(unlocked.contains("power_collector"))
        assertTrue(unlocked.contains("boss_slayer"))
        assertTrue(unlocked.contains("boss_legend"))
        assertTrue(unlocked.contains("boss_emperor"))
        assertTrue(unlocked.contains("campaign_40"))
        assertTrue(unlocked.contains("campaign_60"))
        assertTrue(unlocked.contains("campaign_80"))
        assertTrue(unlocked.contains("campaign_100"))
        assertTrue(unlocked.contains("campaign_120"))
        assertTrue(unlocked.contains("stars_360"))
        assertTrue(unlocked.contains("theme_architect"))
        assertTrue(unlocked.contains("themes_6"))
        assertTrue(unlocked.contains("themes_9"))
        assertTrue(unlocked.contains("themes_12"))
        assertTrue(unlocked.contains("themes_14"))
    }

    @Test
    fun firstLaunchProgressDisablesReminderUntilOnboardingAnswered() {
        val fresh = PlayerProgress()
        assertTrue(!fresh.reminderPromptSeen)
        assertTrue(!fresh.streakReminderEnabled)
    }

    @Test
    fun streakReminderSchedulesFutureTimestampAtTargetHourMinute() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.MAY, 12, 20, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val nextMillis = StreakReminderManager.computeNextTriggerMillis(
            hour = 19,
            minute = 0,
            nowMillis = now
        )
        assertTrue(nextMillis > now)
        val cal = Calendar.getInstance().apply { timeInMillis = nextMillis }
        assertEquals(19, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
        assertEquals(Calendar.MAY, cal.get(Calendar.MONTH))
        assertEquals(13, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun engineLaunchesBallMovesPaddleAndSupportsTiltSteer() {
        val engine = GameEngine()
        engine.startCampaignLevel(1, 0)
        var snap = engine.snapshot()
        assertEquals(GameStatus.READY_TO_LAUNCH, snap.status)
        assertEquals(1, snap.balls.size)
        assertTrue(snap.balls.first().isAttachedToPaddle)

        val initialPaddleX = snap.paddle.x
        engine.setTiltInput(1.0f)
        repeat(20) { engine.step(1f / 60f) }
        snap = engine.snapshot()
        assertTrue(snap.paddle.x > initialPaddleX)

        engine.setTiltInput(0f)
        engine.movePaddleBy(50f)
        engine.onTapAction()
        snap = engine.snapshot()
        assertEquals(GameStatus.PLAYING, snap.status)
        assertTrue(!snap.balls.first().isAttachedToPaddle)

        repeat(180) {
            engine.step(1f / 60f)
        }
        snap = engine.snapshot()
        val ball = snap.balls.firstOrNull()
        if (ball != null) {
            assertTrue(ball.x in 0f..GameConstants.WORLD_WIDTH)
            assertTrue(abs(ball.vy) > 10f)
        }
    }

    @Test
    fun incrementalStatsDeltaFlushesWithoutDoubleCounting() {
        val engine = GameEngine()
        engine.startEndlessMode(0)
        engine.onTapAction()
        repeat(240) { engine.step(1f / 60f) }

        val firstFlush = engine.consumePendingStatsDelta()
        assertTrue(firstFlush.isEndless)
        val secondFlush = engine.consumePendingStatsDelta()
        assertEquals(0, secondFlush.bricksBrokenDelta)
        assertEquals(0, secondFlush.powerUpsDelta)
    }
}
