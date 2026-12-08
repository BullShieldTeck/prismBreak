package com.example.update

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

sealed interface UpdateCheckUiState {
    data object Idle : UpdateCheckUiState
    data object Checking : UpdateCheckUiState
    data object NoInternet : UpdateCheckUiState
    data class UpToDate(val currentVersion: String) : UpdateCheckUiState
    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        val releaseTitle: String,
        val releaseNotes: String,
        val downloadUrl: String,
        val releasePageUrl: String,
        val highlights: List<String> = emptyList()
    ) : UpdateCheckUiState
    data class Error(val message: String) : UpdateCheckUiState
}

object UpdateChecker {
    const val GITHUB_OWNER = "BullShieldTeck"
    const val GITHUB_REPO = "prismBreak"
    const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
    const val RELEASES_PAGE_URL =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases"

    private const val TIMEOUT_MS = 7_000

    fun normalizeVersion(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V")

    fun compareVersions(v1: String, v2: String): Int {
        val parts1 = normalizeVersion(v1).split("-", limit = 2)
        val parts2 = normalizeVersion(v2).split("-", limit = 2)

        val core1 = parts1[0].split(".").map { it.toIntOrNull() ?: 0 }
        val core2 = parts2[0].split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(core1.size, core2.size)

        for (i in 0 until maxLen) {
            val a = core1.getOrElse(i) { 0 }
            val b = core2.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }

        val pre1 = parts1.getOrNull(1)?.takeIf { it.isNotBlank() }
        val pre2 = parts2.getOrNull(1)?.takeIf { it.isNotBlank() }
        return when {
            pre1 == null && pre2 == null -> 0
            pre1 == null -> 1
            pre2 == null -> -1
            else -> pre1.compareTo(pre2)
        }
    }

    fun isNewerVersion(currentVersion: String, latestTag: String): Boolean =
        compareVersions(currentVersion, latestTag) < 0

    fun extractBriefHighlights(markdownBody: String, maxItems: Int = 5): List<String> {
        if (markdownBody.isBlank() || maxItems <= 0) return emptyList()

        val bulletItems = mutableListOf<String>()
        val fallbackLines = mutableListOf<String>()

        for (rawLine in markdownBody.lines()) {
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) continue

            if (trimmed.startsWith("#")) {
                val headingLower = trimmed.trimStart('#').trim().lowercase()
                if (headingLower.contains("installation") ||
                    headingLower.contains("informations techniques") ||
                    headingLower.contains("empreintes")
                ) {
                    break
                }
                continue
            }

            if (trimmed.startsWith("|") || trimmed.startsWith("---")) {
                if (bulletItems.isNotEmpty() && trimmed.startsWith("|")) break
                continue
            }

            val isBullet = trimmed.startsWith("- ") ||
                trimmed.startsWith("* ") ||
                trimmed.startsWith("• ")
            if (isBullet) {
                val cleaned = cleanMarkdownInline(trimmed.drop(2))
                if (cleaned.isNotBlank()) {
                    bulletItems.add(cleaned)
                    if (bulletItems.size >= maxItems) break
                }
            } else if (bulletItems.isEmpty() && fallbackLines.size < 3) {
                val cleaned = cleanMarkdownInline(trimmed)
                if (cleaned.isNotBlank()) {
                    fallbackLines.add(cleaned)
                }
            }
        }

        return if (bulletItems.isNotEmpty()) bulletItems else fallbackLines
    }

    private fun cleanMarkdownInline(text: String): String {
        val withoutLinks = text.replace(Regex("""\[([^\]]+)]\([^)]+\)"""), "$1")
        val withoutFormatting = withoutLinks
            .replace("**", "")
            .replace("__", "")
            .replace("`", "")
            .replace("*", "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return if (withoutFormatting.length > 140) {
            withoutFormatting.take(139).trimEnd() + "…"
        } else {
            withoutFormatting
        }
    }

    fun hasInternetConnection(context: Context): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }

    fun parseReleaseJson(
        jsonBody: String,
        currentVersion: String,
        fallbackReleasePageUrl: String = RELEASES_PAGE_URL
    ): UpdateCheckUiState {
        return runCatching {
            val root = JSONObject(jsonBody)
            val tagName = root.optString("tag_name", "").trim()
            if (tagName.isBlank()) {
                return UpdateCheckUiState.Error("Réponse GitHub invalide.")
            }

            val rawHtmlUrl = root.optString("html_url", "").trim()
            val releasePageUrl = if (rawHtmlUrl.startsWith("https://")) {
                rawHtmlUrl
            } else {
                fallbackReleasePageUrl
            }

            val latestNormalized = normalizeVersion(tagName)
            val currentNormalized = normalizeVersion(currentVersion)

            if (!isNewerVersion(currentNormalized, latestNormalized)) {
                return UpdateCheckUiState.UpToDate(currentNormalized)
            }

            val releaseTitle = root.optString("name", "").trim().ifBlank { "v$latestNormalized" }
            val releaseNotes = root.optString("body", "").trim()

            var apkDownloadUrl: String? = null
            val assets = root.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val assetName = asset.optString("name", "").trim()
                    val browserUrl = asset.optString("browser_download_url", "").trim()
                    if (assetName.endsWith(".apk", ignoreCase = true) && browserUrl.startsWith("https://")) {
                        apkDownloadUrl = browserUrl
                        break
                    }
                }
            }

            UpdateCheckUiState.UpdateAvailable(
                currentVersion = currentNormalized,
                latestVersion = latestNormalized,
                releaseTitle = releaseTitle,
                releaseNotes = releaseNotes,
                downloadUrl = apkDownloadUrl ?: releasePageUrl,
                releasePageUrl = releasePageUrl,
                highlights = extractBriefHighlights(releaseNotes)
            )
        }.getOrElse {
            UpdateCheckUiState.Error("Impossible de lire les informations de version GitHub.")
        }
    }

    suspend fun checkForUpdate(
        context: Context,
        currentVersion: String = BuildConfig.VERSION_NAME
    ): UpdateCheckUiState = withContext(Dispatchers.IO) {
        if (!hasInternetConnection(context)) {
            return@withContext UpdateCheckUiState.NoInternet
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL(LATEST_RELEASE_API_URL)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "PrismBreak-Android/$currentVersion")
            }

            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> {
                    val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    parseReleaseJson(body, currentVersion)
                }
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    UpdateCheckUiState.UpToDate(normalizeVersion(currentVersion))
                }
                HttpURLConnection.HTTP_FORBIDDEN, 429 -> {
                    UpdateCheckUiState.Error(
                        "Limite temporaire de l'API GitHub atteinte. Réessayez dans quelques minutes."
                    )
                }
                else -> {
                    UpdateCheckUiState.Error(
                        "Impossible de vérifier les mises à jour (erreur HTTP $code). Réessayez plus tard."
                    )
                }
            }
        } catch (_: UnknownHostException) {
            UpdateCheckUiState.NoInternet
        } catch (_: ConnectException) {
            UpdateCheckUiState.NoInternet
        } catch (_: SocketTimeoutException) {
            UpdateCheckUiState.NoInternet
        } catch (_: NoRouteToHostException) {
            UpdateCheckUiState.NoInternet
        } catch (_: Exception) {
            UpdateCheckUiState.Error(
                "Impossible de contacter GitHub pour le moment. Réessayez plus tard."
            )
        } finally {
            connection?.disconnect()
        }
    }
}
