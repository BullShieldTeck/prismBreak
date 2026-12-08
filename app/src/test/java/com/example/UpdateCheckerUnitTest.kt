package com.example

import android.content.Context
import android.net.ConnectivityManager
import androidx.test.core.app.ApplicationProvider
import com.example.update.UpdateCheckUiState
import com.example.update.UpdateChecker
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UpdateCheckerUnitTest {

    @Test
    fun `compareVersions handles semver, multi-digit segments, and prereleases`() {
        assertEquals(0, UpdateChecker.compareVersions("1.0.0", "v1.0.0"))
        assertEquals(0, UpdateChecker.compareVersions("1.2", "1.2.0"))
        assertTrue(UpdateChecker.isNewerVersion("1.0.0", "v1.0.1"))
        assertTrue(UpdateChecker.isNewerVersion("1.2.0", "v1.10.0"))
        assertTrue(UpdateChecker.isNewerVersion("1.0.0-beta.1", "1.0.0"))
        assertFalse(UpdateChecker.isNewerVersion("1.1.0", "v1.0.0"))
        assertFalse(UpdateChecker.isNewerVersion("1.0.0", "v1.0.0"))
    }

    @Test
    fun `parseReleaseJson detects newer release with apk asset`() {
        val json = """
            {
              "tag_name": "v1.1.0",
              "name": "PrismBreak v1.1.0",
              "body": "Nouveaux niveaux et corrections",
              "html_url": "https://github.com/BullShieldTeck/prismBreak/releases/tag/v1.1.0",
              "assets": [
                {
                  "name": "checksums.txt",
                  "browser_download_url": "https://github.com/BullShieldTeck/prismBreak/releases/download/v1.1.0/checksums.txt"
                },
                {
                  "name": "PrismBreak-1.1.0.apk",
                  "browser_download_url": "https://github.com/BullShieldTeck/prismBreak/releases/download/v1.1.0/PrismBreak-1.1.0.apk"
                }
              ]
            }
        """.trimIndent()

        val result = UpdateChecker.parseReleaseJson(json, "1.0.0")
        assertTrue(result is UpdateCheckUiState.UpdateAvailable)
        val available = result as UpdateCheckUiState.UpdateAvailable
        assertEquals("1.0.0", available.currentVersion)
        assertEquals("1.1.0", available.latestVersion)
        assertEquals("PrismBreak v1.1.0", available.releaseTitle)
        assertEquals("Nouveaux niveaux et corrections", available.releaseNotes)
        assertEquals(
            "https://github.com/BullShieldTeck/prismBreak/releases/download/v1.1.0/PrismBreak-1.1.0.apk",
            available.downloadUrl
        )
        assertEquals(
            "https://github.com/BullShieldTeck/prismBreak/releases/tag/v1.1.0",
            available.releasePageUrl
        )
    }

    @Test
    fun `parseReleaseJson falls back to html_url when apk asset missing or non-https`() {
        val noApkJson = """
            {
              "tag_name": "v1.1.0",
              "name": "",
              "body": "",
              "html_url": "https://github.com/BullShieldTeck/prismBreak/releases/tag/v1.1.0",
              "assets": [
                {
                  "name": "PrismBreak-1.1.0.apk",
                  "browser_download_url": "http://insecure.example.com/app.apk"
                }
              ]
            }
        """.trimIndent()

        val result = UpdateChecker.parseReleaseJson(noApkJson, "1.0.0")
        assertTrue(result is UpdateCheckUiState.UpdateAvailable)
        val available = result as UpdateCheckUiState.UpdateAvailable
        assertEquals("v1.1.0", available.releaseTitle)
        assertEquals(
            "https://github.com/BullShieldTeck/prismBreak/releases/tag/v1.1.0",
            available.downloadUrl
        )
    }

    @Test
    fun `parseReleaseJson returns UpToDate for same version and Error for malformed json`() {
        val sameJson = """
            {
              "tag_name": "v1.0.0",
              "html_url": "https://github.com/BullShieldTeck/prismBreak/releases/tag/v1.0.0"
            }
        """.trimIndent()
        assertEquals(UpdateCheckUiState.UpToDate("1.0.0"), UpdateChecker.parseReleaseJson(sameJson, "1.0.0"))

        val badResult = UpdateChecker.parseReleaseJson("{invalid json", "1.0.0")
        assertTrue(badResult is UpdateCheckUiState.Error)
    }

    @Test
    fun `checkForUpdate returns NoInternet when device has no internet capability`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val shadowCm = Shadows.shadowOf(cm)
        @Suppress("DEPRECATION")
        shadowCm.setActiveNetworkInfo(null)
        cm.activeNetwork?.let { active ->
            shadowCm.setNetworkCapabilities(active, null)
        }

        assertFalse(UpdateChecker.hasInternetConnection(context))
        val state = runBlocking { UpdateChecker.checkForUpdate(context, "1.0.0") }
        assertEquals(UpdateCheckUiState.NoInternet, state)
    }

    @Test
    fun `extractBriefHighlights cleans markdown and stops before installation or tables`() {
        val md = """
            # PrismBreak v1.2.0

            ## Nouveautés & Améliorations
            - **Logo créateur** : affiché sur [ekho.re](https://ekho.re) en `webp`
            - **Popup améliorée** : affiche les changements
            * Correction mineure de mise en page

            ## Installation sur Android
            - Téléchargez l'APK
        """.trimIndent()

        val highlights = UpdateChecker.extractBriefHighlights(md, maxItems = 5)
        assertEquals(
            listOf(
                "Logo créateur : affiché sur ekho.re en webp",
                "Popup améliorée : affiche les changements",
                "Correction mineure de mise en page"
            ),
            highlights
        )

        val plainOnly = UpdateChecker.extractBriefHighlights(
            "Première ligne **propre**\nDeuxième ligne `v1.2.0`",
            maxItems = 5
        )
        assertEquals(listOf("Première ligne propre", "Deuxième ligne v1.2.0"), plainOnly)
    }

    @Test
    fun `parseReleaseJson populates highlights on UpdateAvailable`() {
        val json = """
            {
              "tag_name": "v1.2.0",
              "name": "PrismBreak v1.2.0",
              "body": "## Nouveautés\n- **Logo transparent** intégré\n- Popup de mise à jour refondue",
              "html_url": "https://github.com/BullShieldTeck/prismBreak/releases/tag/v1.2.0",
              "assets": []
            }
        """.trimIndent()

        val available = UpdateChecker.parseReleaseJson(json, "1.1.0") as UpdateCheckUiState.UpdateAvailable
        assertEquals(
            listOf("Logo transparent intégré", "Popup de mise à jour refondue"),
            available.highlights
        )
    }
}
