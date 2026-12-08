package com.example.audio

import android.content.Context
import com.example.update.UpdateChecker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.util.zip.ZipInputStream
import kotlin.coroutines.coroutineContext

sealed interface MusicPackUiState {
    data class NotInstalled(
        val bundledCount: Int,
        val extraAvailableCount: Int = MusicPackManager.EXPECTED_EXTRA_TRACKS,
        val estimatedSizeMb: Int = MusicPackManager.ESTIMATED_PACK_SIZE_MB
    ) : MusicPackUiState

    data class Downloading(
        val progress: Float?,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val phase: String
    ) : MusicPackUiState

    data class Installed(
        val bundledCount: Int,
        val extraCount: Int,
        val diskSizeBytes: Long
    ) : MusicPackUiState

    data class Error(
        val message: String,
        val isOffline: Boolean = false
    ) : MusicPackUiState
}

object MusicPackManager {
    const val PACK_DOWNLOAD_URL =
        "https://github.com/BullShieldTeck/ekho-games-audio/releases/download/v1.0.0/openlofi-extra-pack-v1.zip"
    const val EXPECTED_EXTRA_TRACKS = 151
    const val ESTIMATED_PACK_SIZE_MB = 163

    private const val PACK_DIR_NAME = "music_pack"
    private const val TEMP_ZIP_NAME = "music_pack_download.zip.part"
    private const val STAGING_DIR_NAME = "music_pack_staging"
    private const val MIN_VALID_OGG_BYTES = 1024L
    private const val BUFFER_BYTES = 32 * 1024
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000
    private const val MAX_REDIRECTS = 5
    private const val PROGRESS_INTERVAL_MS = 150L
    private const val PROGRESS_STEP_BYTES = 256L * 1024L

    private fun storageRoot(context: Context): File =
        (context.noBackupFilesDir ?: context.filesDir).apply { mkdirs() }

    fun getPackDirectory(context: Context): File =
        File(storageRoot(context), PACK_DIR_NAME)

    fun getInstalledTrackFiles(context: Context): List<File> {
        val dir = getPackDirectory(context)
        if (!dir.isDirectory) return emptyList()
        return dir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".ogg", ignoreCase = true) && it.length() > MIN_VALID_OGG_BYTES }
            ?.sortedBy { it.name }
            .orEmpty()
    }

    fun inspectState(context: Context, bundledCount: Int): MusicPackUiState {
        val files = getInstalledTrackFiles(context)
        return if (files.isNotEmpty()) {
            MusicPackUiState.Installed(
                bundledCount = bundledCount,
                extraCount = files.size,
                diskSizeBytes = files.sumOf { it.length() }
            )
        } else {
            MusicPackUiState.NotInstalled(bundledCount = bundledCount)
        }
    }

    fun extractOggZip(
        zipFile: File,
        targetDir: File,
        onProgress: (extractedCount: Int) -> Unit = {}
    ): Int {
        if (targetDir.exists()) {
            targetDir.deleteRecursively()
        }
        targetDir.mkdirs()

        val canonicalTarget = targetDir.canonicalFile
        var extractedCount = 0
        val buffer = ByteArray(BUFFER_BYTES)

        ZipInputStream(BufferedInputStream(FileInputStream(zipFile), BUFFER_BYTES)).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                try {
                    if (entry.isDirectory) continue
                    val rawName = entry.name
                    if (rawName.contains("..")) continue
                    val safeName = rawName.substringAfterLast('/').substringAfterLast('\\').trim()
                    if (safeName.isBlank() || !safeName.endsWith(".ogg", ignoreCase = true)) continue

                    val outFile = File(canonicalTarget, safeName)
                    val outCanonical = outFile.canonicalFile
                    if (outCanonical.parentFile != canonicalTarget) continue

                    BufferedOutputStream(FileOutputStream(outCanonical), BUFFER_BYTES).use { bos ->
                        while (true) {
                            val read = zis.read(buffer)
                            if (read < 0) break
                            bos.write(buffer, 0, read)
                        }
                    }

                    if (outCanonical.length() > MIN_VALID_OGG_BYTES) {
                        extractedCount++
                        onProgress(extractedCount)
                    } else {
                        outCanonical.delete()
                    }
                } finally {
                    zis.closeEntry()
                }
            }
        }
        return extractedCount
    }

    suspend fun downloadAndInstallPack(
        context: Context,
        bundledCount: Int,
        userAgent: String,
        onProgress: (MusicPackUiState.Downloading) -> Unit
    ): MusicPackUiState = withContext(Dispatchers.IO) {
        if (!UpdateChecker.hasInternetConnection(context)) {
            return@withContext MusicPackUiState.Error(
                message = "Aucune connexion Internet détectée. Connectez-vous pour télécharger le pack audio complet.",
                isOffline = true
            )
        }

        val root = storageRoot(context)
        val tempZip = File(root, TEMP_ZIP_NAME)
        val stagingDir = File(root, STAGING_DIR_NAME)
        val packDir = getPackDirectory(context)
        var connection: HttpURLConnection? = null

        try {
            if (tempZip.exists()) tempZip.delete()
            if (stagingDir.exists()) stagingDir.deleteRecursively()

            var currentUrl = URL(PACK_DOWNLOAD_URL)
            var redirects = 0
            while (true) {
                coroutineContext.ensureActive()
                connection?.disconnect()
                val candidate = (currentUrl.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("Accept", "application/octet-stream, */*")
                    setRequestProperty("User-Agent", userAgent)
                }
                connection = candidate

                val code = candidate.responseCode
                if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                    code == HttpURLConnection.HTTP_MOVED_TEMP ||
                    code == HttpURLConnection.HTTP_SEE_OTHER ||
                    code == 307 ||
                    code == 308
                ) {
                    val location = candidate.getHeaderField("Location")?.trim()
                    if (location.isNullOrBlank() || redirects >= MAX_REDIRECTS) {
                        return@withContext MusicPackUiState.Error(
                            "Redirection GitHub invalide lors du téléchargement du pack audio."
                        )
                    }
                    currentUrl = URL(currentUrl, location)
                    redirects++
                    continue
                }

                if (code != HttpURLConnection.HTTP_OK) {
                    return@withContext MusicPackUiState.Error(
                        "Impossible de télécharger le pack audio (erreur HTTP $code). Réessayez plus tard."
                    )
                }
                break
            }

            val okConn = connection ?: return@withContext MusicPackUiState.Error(
                "Connexion GitHub interrompue."
            )
            val totalBytes = okConn.contentLengthLong.takeIf { it > 0L } ?: 0L
            var downloadedBytes = 0L
            var lastReportedBytes = 0L
            var lastReportedAtMs = 0L

            onProgress(
                MusicPackUiState.Downloading(
                    progress = if (totalBytes > 0L) 0f else null,
                    downloadedBytes = 0L,
                    totalBytes = totalBytes,
                    phase = "Téléchargement du pack…"
                )
            )

            val buffer = ByteArray(BUFFER_BYTES)
            BufferedInputStream(okConn.inputStream, BUFFER_BYTES).use { input ->
                BufferedOutputStream(FileOutputStream(tempZip), BUFFER_BYTES).use { output ->
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloadedBytes += read

                        val now = System.currentTimeMillis()
                        if (downloadedBytes - lastReportedBytes >= PROGRESS_STEP_BYTES ||
                            now - lastReportedAtMs >= PROGRESS_INTERVAL_MS
                        ) {
                            lastReportedBytes = downloadedBytes
                            lastReportedAtMs = now
                            onProgress(
                                MusicPackUiState.Downloading(
                                    progress = if (totalBytes > 0L) {
                                        (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                    } else null,
                                    downloadedBytes = downloadedBytes,
                                    totalBytes = totalBytes,
                                    phase = "Téléchargement du pack…"
                                )
                            )
                        }
                    }
                }
            }

            okConn.disconnect()
            connection = null

            coroutineContext.ensureActive()
            onProgress(
                MusicPackUiState.Downloading(
                    progress = 1f,
                    downloadedBytes = downloadedBytes,
                    totalBytes = if (totalBytes > 0L) totalBytes else downloadedBytes,
                    phase = "Extraction des pistes…"
                )
            )

            val callContext = coroutineContext
            val extractedCount = extractOggZip(tempZip, stagingDir) { count ->
                callContext.ensureActive()
                if (count % 15 == 0 || count == EXPECTED_EXTRA_TRACKS) {
                    onProgress(
                        MusicPackUiState.Downloading(
                            progress = (count.toFloat() / EXPECTED_EXTRA_TRACKS.toFloat()).coerceIn(0f, 1f),
                            downloadedBytes = downloadedBytes,
                            totalBytes = if (totalBytes > 0L) totalBytes else downloadedBytes,
                            phase = "Extraction des pistes ($count/$EXPECTED_EXTRA_TRACKS)…"
                        )
                    )
                }
            }

            if (extractedCount <= 0) {
                stagingDir.deleteRecursively()
                return@withContext MusicPackUiState.Error(
                    "L'archive téléchargée ne contient aucune piste audio valide."
                )
            }

            if (packDir.exists()) {
                packDir.deleteRecursively()
            }
            val swapped = stagingDir.renameTo(packDir)
            if (!swapped) {
                packDir.mkdirs()
                stagingDir.listFiles()?.forEach { src ->
                    if (src.isFile) {
                        src.copyTo(File(packDir, src.name), overwrite = true)
                    }
                }
                stagingDir.deleteRecursively()
            }

            tempZip.delete()
            inspectState(context, bundledCount)
        } catch (cancel: CancellationException) {
            tempZip.delete()
            stagingDir.deleteRecursively()
            throw cancel
        } catch (_: UnknownHostException) {
            tempZip.delete()
            stagingDir.deleteRecursively()
            MusicPackUiState.Error(
                message = "Connexion Internet indisponible pendant le téléchargement.",
                isOffline = true
            )
        } catch (_: ConnectException) {
            tempZip.delete()
            stagingDir.deleteRecursively()
            MusicPackUiState.Error(
                message = "Connexion Internet indisponible pendant le téléchargement.",
                isOffline = true
            )
        } catch (_: SocketTimeoutException) {
            tempZip.delete()
            stagingDir.deleteRecursively()
            MusicPackUiState.Error(
                message = "Délai d'attente réseau dépassé pendant le téléchargement.",
                isOffline = true
            )
        } catch (_: NoRouteToHostException) {
            tempZip.delete()
            stagingDir.deleteRecursively()
            MusicPackUiState.Error(
                message = "Connexion Internet indisponible pendant le téléchargement.",
                isOffline = true
            )
        } catch (_: Exception) {
            tempZip.delete()
            stagingDir.deleteRecursively()
            MusicPackUiState.Error(
                message = "Erreur lors de l'installation du pack audio. Réessayez plus tard."
            )
        } finally {
            connection?.disconnect()
        }
    }

    fun deletePack(context: Context, bundledCount: Int): MusicPackUiState {
        val root = storageRoot(context)
        File(root, PACK_DIR_NAME).deleteRecursively()
        File(root, STAGING_DIR_NAME).deleteRecursively()
        File(root, TEMP_ZIP_NAME).delete()
        return MusicPackUiState.NotInstalled(bundledCount = bundledCount)
    }
}
