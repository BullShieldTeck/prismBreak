package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioTrackItem
import com.example.audio.MusicEngine
import com.example.audio.MusicPackManager
import com.example.audio.MusicPackUiState
import com.example.audio.MusicSource
import com.example.audio.ShufflePlaylistController
import com.example.audio.SoundEngine
import com.example.audio.formatTrackTitle
import com.example.data.GameRepository
import com.example.data.PlayerProgress
import androidx.compose.ui.graphics.toArgb
import com.example.engine.GameEngine
import com.example.engine.LevelCatalog
import com.example.engine.PowerUpType
import com.example.ui.theme.GameThemes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.random.Random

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
    fun `formatTrackTitle normalizes file names and uppercase tokens`() {
        assertEquals("2 AM Debug Loop", formatTrackTitle("2-am-debug-loop.ogg"))
        assertEquals("Candlelit At 70 BPM", formatTrackTitle("candlelit-at-70-bpm.ogg"))
        assertEquals("VHS Heartbeat", formatTrackTitle("vhs-heartbeat.ogg"))
        assertEquals("Pixel Quest Save Point", formatTrackTitle("pixel-quest-save-point.ogg"))
    }

    @Test
    fun `bundled assets directory contains exactly 15 ogg tracks`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val oggs = context.assets.list("music")?.filter { it.endsWith(".ogg") }.orEmpty()
        assertEquals(15, oggs.size)
    }

    @Test
    fun `shuffle playlist plays 15 bundled tracks without repeats, supports prev next, and preserves or falls back on pack updates`() {
        val bundled = (1..15).map { idx ->
            AudioTrackItem(
                id = "bundled:$idx",
                fileName = "bundled-$idx.ogg",
                title = "Bundled $idx",
                source = MusicSource.BUNDLED
            )
        }
        val pack = (1..151).map { idx ->
            AudioTrackItem(
                id = "pack:$idx",
                fileName = "pack-$idx.ogg",
                title = "Pack $idx",
                source = MusicSource.PACK
            )
        }

        val controller = ShufflePlaylistController(Random(42))
        val first = controller.updateCatalog(bundled)
        assertNotNull(first)

        val firstCycleIds = mutableListOf(first!!.id)
        repeat(14) {
            firstCycleIds.add(controller.next()!!.id)
        }
        assertEquals(15, firstCycleIds.toSet().size)

        val curAtEnd = controller.currentTrack()!!
        val back1 = controller.previous()!!
        val back2 = controller.previous()!!
        assertEquals(firstCycleIds[13], back1.id)
        assertEquals(firstCycleIds[12], back2.id)
        assertEquals(back1.id, controller.next()!!.id)
        assertEquals(curAtEnd.id, controller.next()!!.id)

        // Adding 151 pack tracks preserves current bundled track
        val activeBeforePack = controller.currentTrack()!!
        val afterAdd = controller.updateCatalog(bundled + pack)
        assertEquals(activeBeforePack.id, afterAdd?.id)
        assertEquals(166, controller.totalTrackCount())

        // Advance until we land on a pack track
        var onPack: AudioTrackItem? = null
        for (attempt in 1..200) {
            val candidate = controller.next()!!
            if (candidate.source == MusicSource.PACK) {
                onPack = candidate
                break
            }
        }
        assertNotNull(onPack)

        // Removing pack tracks while a pack track is active switches cleanly back to a bundled track
        val afterDelete = controller.updateCatalog(bundled)
        assertNotNull(afterDelete)
        assertEquals(MusicSource.BUNDLED, afterDelete!!.source)
        assertEquals(15, controller.totalTrackCount())

        // Removing pack tracks while already on a bundled track preserves it
        val packAddedAgain = controller.updateCatalog(bundled + pack)
        assertEquals(afterDelete.id, packAddedAgain?.id)
        assertNotEquals(MusicSource.PACK, controller.currentTrack()?.source)
    }

    @Test
    fun `music pack manager extracts only valid oggs rejects zip slip and cleans on delete`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        MusicPackManager.deletePack(context, bundledCount = 15)

        val tempZip = File.createTempFile("test-lofi-pack", ".zip", context.cacheDir)
        val escapedFile = File(context.noBackupFilesDir ?: context.filesDir, "escape.ogg").apply { delete() }
        try {
            val dummyOggPayload = ByteArray(2048) { (it % 251).toByte() }
            ZipOutputStream(FileOutputStream(tempZip)).use { zos ->
                zos.putNextEntry(ZipEntry("valid-track-1.ogg"))
                zos.write(dummyOggPayload)
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("subfolder/valid-track-2.ogg"))
                zos.write(dummyOggPayload)
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("../escape.ogg"))
                zos.write(dummyOggPayload)
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("readme.txt"))
                zos.write("ignored".toByteArray())
                zos.closeEntry()
            }

            val packDir = MusicPackManager.getPackDirectory(context)
            val extracted = MusicPackManager.extractOggZip(tempZip, packDir)
            assertEquals(2, extracted)
            assertFalse("Zip-slip entry must not be written outside pack dir", escapedFile.exists())

            val installedState = MusicPackManager.inspectState(context, bundledCount = 15)
            assertTrue(installedState is MusicPackUiState.Installed)
            installedState as MusicPackUiState.Installed
            assertEquals(15, installedState.bundledCount)
            assertEquals(2, installedState.extraCount)
            assertTrue(installedState.diskSizeBytes >= 4096L)

            val afterDelete = MusicPackManager.deletePack(context, bundledCount = 15)
            assertTrue(afterDelete is MusicPackUiState.NotInstalled)
            assertEquals(0, MusicPackManager.getInstalledTrackFiles(context).size)
        } finally {
            tempZip.delete()
            escapedFile.delete()
            MusicPackManager.deletePack(context, bundledCount = 15)
        }
    }

    @Test
    fun `independent music and sound volumes persist and clamp in repository and sound engine`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = GameRepository(context)
        val soundEngine = SoundEngine()

        runBlocking {
            repo.setMusicVolume(0.25f)
            repo.setSoundVolume(0.95f)
            val first = repo.progressFlow.first()
            assertEquals(0.25f, first.musicVolume, 0.001f)
            assertEquals(0.95f, first.soundVolume, 0.001f)

            repo.setMusicVolume(1.75f)
            repo.setSoundVolume(-0.4f)
            val clamped = repo.progressFlow.first()
            assertEquals(1.0f, clamped.musicVolume, 0.001f)
            assertEquals(0.0f, clamped.soundVolume, 0.001f)
        }

        soundEngine.masterVolume = 0.42f
        assertEquals(0.42f, soundEngine.masterVolume, 0.001f)
    }

    @Test
    fun `default audio volumes are 40 percent music and 85 percent sfx`() {
        val defaults = PlayerProgress()
        assertEquals(0.4f, defaults.musicVolume, 0.001f)
        assertEquals(0.85f, defaults.soundVolume, 0.001f)

        val soundEngine = SoundEngine()
        assertEquals(0.85f, soundEngine.masterVolume, 0.001f)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val musicEngine = MusicEngine(context)
        assertEquals(15, musicEngine.bundledTrackCount)
        musicEngine.release()
    }

    @Test
    fun `positive powerups avoid red hues while malus powerups stay unmistakably red`() {
        val hsv = FloatArray(3)
        PowerUpType.entries.forEach { powerUp ->
            android.graphics.Color.colorToHSV(powerUp.badgeColor.toArgb(), hsv)
            val hue = hsv[0]
            if (powerUp.isMalus) {
                assertTrue(
                    "Malus ${powerUp.name} hue ($hue) must stay unmistakably red",
                    hue <= 15f || hue >= 340f
                )
            } else {
                assertTrue(
                    "Bonus ${powerUp.name} hue ($hue) must stay outside red hues",
                    hue in 35f..315f
                )
            }
        }
        assertTrue(PowerUpType.SHRINK_PADDLE.isMalus)
        assertTrue(PowerUpType.SPEED_SURGE.isMalus)
    }

    @Test
    fun `tutorial flag starts false, persists once marked seen, and survives progress reset`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = GameRepository(context)
        runBlocking {
            assertFalse(repo.progressFlow.first().tutorialSeen)
            repo.markTutorialSeen()
            assertTrue(repo.progressFlow.first().tutorialSeen)
            repo.resetAllProgress()
            assertTrue(repo.progressFlow.first().tutorialSeen)
        }
    }

    @Test
    fun `prismbreak awards 3 stars on flawless run and uses reachable score thresholds`() {
        val meta = LevelCatalog.getLevel(1).meta
        val (s1, s2, s3) = meta.starThresholds
        assertTrue("Level 1 3-star threshold ($s3) should be reachable <= 7000", s3 in 1000..7000)

        assertEquals(3, GameEngine.computeStarsForCampaign(meta, finalScore = s1 + 100, livesLost = 0))
        assertEquals(3, GameEngine.computeStarsForCampaign(meta, finalScore = s3, livesLost = 2))
        assertEquals(2, GameEngine.computeStarsForCampaign(meta, finalScore = s1, livesLost = 1))
        assertEquals(2, GameEngine.computeStarsForCampaign(meta, finalScore = s2, livesLost = 2))
        assertEquals(1, GameEngine.computeStarsForCampaign(meta, finalScore = s2 - 1, livesLost = 2))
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
