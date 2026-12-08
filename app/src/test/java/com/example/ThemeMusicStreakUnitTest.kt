package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.MusicEngine
import com.example.audio.MusicMode
import com.example.data.CustomThemeSpec
import com.example.data.GameRepository
import com.example.ui.theme.GameThemes
import com.example.ui.theme.MusicTrack
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThemeMusicStreakUnitTest {

    @Test
    fun `material you theme resolves for dark and light modes with 5 brick colors`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val darkResolved = GameThemes.resolveForContext(
            GameThemes.MaterialYou,
            context,
            isSystemDark = true
        )
        assertEquals("material_you", darkResolved.id)
        assertFalse(darkResolved.isLight)
        assertEquals(5, darkResolved.brickPalette.size)

        val lightResolved = GameThemes.resolveForContext(
            GameThemes.MaterialYou,
            context,
            isSystemDark = false
        )
        assertEquals("material_you", lightResolved.id)
        assertTrue(lightResolved.isLight)
        assertEquals(5, lightResolved.brickPalette.size)
    }

    @Test
    fun `every music track renders audible PCM samples in both home and game modes`() {
        for (track in MusicTrack.entries) {
            for (mode in MusicMode.entries) {
                val samples = MusicEngine.renderPreviewSamples(track, mode, 4096)
                assertEquals(4096, samples.size)
                val peak = samples.maxOf { abs(it.toInt()) }
                assertTrue("Expected audible waveform for $track / $mode", peak > 200)
            }
        }
    }

    @Test
    fun `custom theme spec preserves selected music track`() {
        val spec = CustomThemeSpec(name = "Mon Thème Zen", musicTrack = MusicTrack.SAKURA_ZEN)
        val gameTheme = spec.toGameTheme()
        assertEquals(MusicTrack.SAKURA_ZEN, gameTheme.musicTrack)
    }

    @Test
    fun `daily streak popup shows once per calendar day`() {
        assertTrue(GameRepository.shouldShowStreakPopupToday(lastShownDayEpoch = 0L, todayDayEpoch = 20000L))
        assertTrue(GameRepository.shouldShowStreakPopupToday(lastShownDayEpoch = 19999L, todayDayEpoch = 20000L))
        assertFalse(GameRepository.shouldShowStreakPopupToday(lastShownDayEpoch = 20000L, todayDayEpoch = 20000L))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = GameRepository(context)
        runBlocking {
            val firstOpenToday = repo.consumeDailyStreakPopupIfDue()
            val secondOpenToday = repo.consumeDailyStreakPopupIfDue()
            val thirdOpenToday = repo.consumeDailyStreakPopupIfDue()
            assertTrue(firstOpenToday)
            assertFalse(secondOpenToday)
            assertFalse(thirdOpenToday)
        }
    }
}
