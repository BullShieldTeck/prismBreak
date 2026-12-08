package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileInputStream
import kotlin.random.Random

enum class MusicSource {
    BUNDLED,
    PACK
}

data class AudioTrackItem(
    val id: String,
    val fileName: String,
    val title: String,
    val source: MusicSource
)

data class MusicPlaybackState(
    val isEnabled: Boolean = true,
    val isPlaying: Boolean = false,
    val currentTrackTitle: String = "",
    val isCurrentTrackFromPack: Boolean = false,
    val totalTracks: Int = 15
)

private val UPPERCASE_TITLE_TOKENS = setOf("am", "pm", "bpm", "vhs")

fun formatTrackTitle(fileName: String): String {
    val base = fileName.substringBeforeLast('.')
    val tokens = base.split('-', '_').filter { it.isNotBlank() }
    if (tokens.isEmpty()) return base
    return tokens.joinToString(" ") { raw ->
        val lower = raw.lowercase()
        if (lower in UPPERCASE_TITLE_TOKENS) {
            lower.uppercase()
        } else {
            lower.replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase() else ch.toString()
            }
        }
    }
}

class ShufflePlaylistController(
    private val random: Random = Random.Default
) {
    private var catalog: List<AudioTrackItem> = emptyList()
    private val history = mutableListOf<AudioTrackItem>()
    private var historyIndex: Int = -1
    private val shuffleBag = ArrayDeque<AudioTrackItem>()

    fun updateCatalog(newCatalog: List<AudioTrackItem>): AudioTrackItem? {
        val oldIds = catalog.map { it.id }.toSet()
        val oldCurrent = currentTrack()
        val oldHistoryIndex = historyIndex
        catalog = newCatalog

        if (catalog.isEmpty()) {
            history.clear()
            historyIndex = -1
            shuffleBag.clear()
            return null
        }

        val newById = catalog.associateBy { it.id }

        val remainingBag = shuffleBag.mapNotNull { newById[it.id] }
        val newlyAdded = catalog.filter { it.id !in oldIds }
        shuffleBag.clear()
        val combinedBag = (remainingBag + newlyAdded).shuffled(random)
        shuffleBag.addAll(combinedBag)

        val rebuiltHistory = mutableListOf<AudioTrackItem>()
        var updatedIndex = -1
        history.forEachIndexed { idx, item ->
            val mapped = newById[item.id]
            if (mapped != null) {
                rebuiltHistory.add(mapped)
                if (idx == oldHistoryIndex) {
                    updatedIndex = rebuiltHistory.lastIndex
                }
            }
        }
        history.clear()
        history.addAll(rebuiltHistory)

        if (oldCurrent != null && updatedIndex >= 0) {
            historyIndex = updatedIndex
            return history[historyIndex]
        }

        historyIndex = history.lastIndex
        return next()
    }

    fun ensureCurrent(): AudioTrackItem? = currentTrack() ?: next()

    fun next(): AudioTrackItem? {
        if (catalog.isEmpty()) return null
        if (historyIndex >= 0 && historyIndex < history.lastIndex) {
            historyIndex++
            return history[historyIndex]
        }
        val picked = drawFromBag(avoidTrack = currentTrack())
        history.add(picked)
        if (history.size > MAX_HISTORY) {
            history.removeAt(0)
        }
        historyIndex = history.lastIndex
        return picked
    }

    fun previous(): AudioTrackItem? {
        if (catalog.isEmpty()) return null
        if (historyIndex > 0) {
            historyIndex--
            return history[historyIndex]
        }
        if (history.isEmpty()) {
            return ensureCurrent()
        }
        if (catalog.size == 1) {
            return history[0]
        }
        val picked = drawFromBag(avoidTrack = history[0])
        history.add(0, picked)
        if (history.size > MAX_HISTORY) {
            history.removeAt(history.lastIndex)
        }
        historyIndex = 0
        return picked
    }

    fun currentTrack(): AudioTrackItem? =
        if (historyIndex in history.indices) history[historyIndex] else null

    fun totalTrackCount(): Int = catalog.size

    private fun drawFromBag(avoidTrack: AudioTrackItem?): AudioTrackItem {
        if (shuffleBag.isEmpty()) {
            val fresh = catalog.shuffled(random)
            shuffleBag.addAll(fresh)
        }
        if (catalog.size > 1 && avoidTrack != null && shuffleBag.first().id == avoidTrack.id) {
            val duplicate = shuffleBag.removeFirst()
            shuffleBag.addLast(duplicate)
        }
        return shuffleBag.removeFirst()
    }

    private companion object {
        const val MAX_HISTORY = 50
    }
}

class MusicEngine(private val context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val playlist = ShufflePlaylistController()

    private var mediaPlayer: MediaPlayer? = null
    private var currentLoadedId: String? = null
    private var isPrepared: Boolean = false
    private var isForeground: Boolean = true
    private var isEnabled: Boolean = false
    private var isInActiveGame: Boolean = false
    private var userVolume: Float = 0.7f
    private var playbackGeneration: Long = 0L
    private var consecutiveErrors: Int = 0
    private var isReleased: Boolean = false

    val bundledTrackCount: Int

    private val _playbackState: MutableStateFlow<MusicPlaybackState>
    val playbackState: StateFlow<MusicPlaybackState>

    init {
        val bundled = scanBundledTracks()
        bundledTrackCount = bundled.size
        val initialCatalog = bundled + scanPackTracks()
        playlist.updateCatalog(initialCatalog)
        val initialTrack = playlist.currentTrack()
        _playbackState = MutableStateFlow(
            MusicPlaybackState(
                isEnabled = false,
                isPlaying = false,
                currentTrackTitle = initialTrack?.title.orEmpty(),
                isCurrentTrackFromPack = initialTrack?.source == MusicSource.PACK,
                totalTracks = playlist.totalTrackCount()
            )
        )
        playbackState = _playbackState.asStateFlow()
    }

    fun setPlaybackContext(
        foreground: Boolean,
        enabled: Boolean,
        isInActiveGame: Boolean,
        volume: Float = userVolume
    ) {
        runOnMain {
            val clampedVol = volume.coerceIn(0f, 1f)
            val volumeChanged = this.isInActiveGame != isInActiveGame || this.userVolume != clampedVol
            this.isForeground = foreground
            this.isEnabled = enabled
            this.isInActiveGame = isInActiveGame
            this.userVolume = clampedVol

            val shouldPlay = foreground && enabled && playlist.totalTrackCount() > 0
            if (!shouldPlay) {
                pauseInternal()
            } else {
                if (volumeChanged && isPrepared) {
                    val v = targetVolume()
                    runCatching { mediaPlayer?.setVolume(v, v) }
                }
                startOrResumeCurrentInternal()
            }
            publishState()
        }
    }

    fun setVolume(volume: Float) {
        runOnMain {
            userVolume = volume.coerceIn(0f, 1f)
            if (isPrepared) {
                val v = targetVolume()
                runCatching { mediaPlayer?.setVolume(v, v) }
            }
        }
    }

    fun nextTrack() {
        runOnMain {
            val next = playlist.next()
            if (next != null) {
                consecutiveErrors = 0
                if (isForeground && isEnabled) {
                    loadAndPrepareInternal(next)
                } else if (currentLoadedId != next.id) {
                    releasePlayerInternal()
                }
            }
            publishState()
        }
    }

    fun previousTrack() {
        runOnMain {
            val prev = playlist.previous()
            if (prev != null) {
                consecutiveErrors = 0
                if (isForeground && isEnabled) {
                    loadAndPrepareInternal(prev)
                } else if (currentLoadedId != prev.id) {
                    releasePlayerInternal()
                }
            }
            publishState()
        }
    }

    fun refreshCatalog() {
        runOnMain {
            val newCatalog = scanBundledTracks() + scanPackTracks()
            val active = playlist.updateCatalog(newCatalog)
            val shouldPlay = isForeground && isEnabled && active != null
            if (!shouldPlay) {
                if (active == null || currentLoadedId != active.id) {
                    releasePlayerInternal()
                }
                pauseInternal()
            } else if (active != null && currentLoadedId != active.id) {
                consecutiveErrors = 0
                loadAndPrepareInternal(active)
            }
            publishState()
        }
    }

    fun pauseImmediately() {
        runOnMain {
            isForeground = false
            pauseInternal()
            publishState()
        }
    }

    fun release() {
        isReleased = true
        if (Looper.myLooper() == mainHandler.looper) {
            releasePlayerInternal()
        } else {
            mainHandler.post { releasePlayerInternal() }
        }
    }

    private fun scanBundledTracks(): List<AudioTrackItem> {
        val names = runCatching { context.assets.list("music")?.toList().orEmpty() }.getOrDefault(emptyList())
        return names
            .filter { it.endsWith(".ogg", ignoreCase = true) }
            .sorted()
            .map { fileName ->
                AudioTrackItem(
                    id = "bundled:$fileName",
                    fileName = fileName,
                    title = formatTrackTitle(fileName),
                    source = MusicSource.BUNDLED
                )
            }
    }

    private fun scanPackTracks(): List<AudioTrackItem> {
        return MusicPackManager.getInstalledTrackFiles(context)
            .map { file ->
                AudioTrackItem(
                    id = "pack:${file.name}",
                    fileName = file.name,
                    title = formatTrackTitle(file.name),
                    source = MusicSource.PACK
                )
            }
    }

    private fun targetVolume(): Float =
        ((if (isInActiveGame) VOLUME_GAME_MAX else VOLUME_HOME_MAX) * userVolume).coerceIn(0f, 1f)

    private fun runOnMain(block: () -> Unit) {
        if (isReleased) return
        if (Looper.myLooper() == mainHandler.looper) {
            block()
        } else {
            mainHandler.post {
                if (!isReleased) block()
            }
        }
    }

    private fun startOrResumeCurrentInternal() {
        val track = playlist.ensureCurrent() ?: return
        val mp = mediaPlayer
        if (mp != null && currentLoadedId == track.id) {
            if (isPrepared) {
                val v = targetVolume()
                runCatching {
                    mp.setVolume(v, v)
                    if (!mp.isPlaying) {
                        mp.start()
                    }
                }
            }
        } else {
            loadAndPrepareInternal(track)
        }
    }

    private fun pauseInternal() {
        val mp = mediaPlayer ?: return
        if (isPrepared) {
            runCatching {
                if (mp.isPlaying) mp.pause()
            }
        }
    }

    private fun releasePlayerInternal() {
        playbackGeneration++
        currentLoadedId = null
        isPrepared = false
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching { mp.setOnPreparedListener(null) }
            runCatching { mp.setOnCompletionListener(null) }
            runCatching { mp.setOnErrorListener(null) }
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
    }

    private fun loadAndPrepareInternal(track: AudioTrackItem) {
        releasePlayerInternal()
        val gen = ++playbackGeneration
        val mp = runCatching { MediaPlayer() }.getOrNull() ?: return
        mediaPlayer = mp
        currentLoadedId = track.id
        isPrepared = false

        val opened = runCatching {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            when (track.source) {
                MusicSource.BUNDLED -> {
                    context.assets.openFd("music/${track.fileName}").use { afd ->
                        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    }
                }
                MusicSource.PACK -> {
                    val file = File(MusicPackManager.getPackDirectory(context), track.fileName)
                    if (!file.isFile) error("Missing audio file")
                    FileInputStream(file).use { fis ->
                        mp.setDataSource(fis.fd)
                    }
                }
            }
            mp.setOnPreparedListener { preparedMp ->
                if (isReleased || gen != playbackGeneration || mediaPlayer !== preparedMp) {
                    runCatching { preparedMp.release() }
                    return@setOnPreparedListener
                }
                isPrepared = true
                consecutiveErrors = 0
                val v = targetVolume()
                runCatching {
                    preparedMp.setVolume(v, v)
                    if (isForeground && isEnabled) {
                        preparedMp.start()
                    }
                }
                publishState()
            }
            mp.setOnCompletionListener { completedMp ->
                if (isReleased || gen != playbackGeneration || mediaPlayer !== completedMp) {
                    return@setOnCompletionListener
                }
                val nextItem = playlist.next()
                if (nextItem != null && isForeground && isEnabled) {
                    loadAndPrepareInternal(nextItem)
                }
                publishState()
            }
            mp.setOnErrorListener { erroredMp, _, _ ->
                if (isReleased || gen != playbackGeneration || mediaPlayer !== erroredMp) {
                    return@setOnErrorListener true
                }
                releasePlayerInternal()
                consecutiveErrors++
                if (consecutiveErrors < MAX_CONSECUTIVE_ERRORS &&
                    isForeground &&
                    isEnabled &&
                    playlist.totalTrackCount() > 1
                ) {
                    val fallback = playlist.next()
                    if (fallback != null) {
                        loadAndPrepareInternal(fallback)
                    }
                }
                publishState()
                true
            }
            mp.prepareAsync()
            true
        }.getOrDefault(false)

        if (!opened) {
            releasePlayerInternal()
        }
    }

    private fun publishState() {
        val track = playlist.currentTrack()
        val isActuallyPlaying = isForeground && isEnabled && track != null && (
            if (isPrepared) {
                runCatching { mediaPlayer?.isPlaying == true }.getOrDefault(false)
            } else {
                currentLoadedId == track.id
            }
        )
        _playbackState.value = MusicPlaybackState(
            isEnabled = isEnabled,
            isPlaying = isActuallyPlaying,
            currentTrackTitle = track?.title.orEmpty(),
            isCurrentTrackFromPack = track?.source == MusicSource.PACK,
            totalTracks = playlist.totalTrackCount()
        )
    }

    private companion object {
        const val VOLUME_HOME_MAX = 0.85f
        const val VOLUME_GAME_MAX = 0.65f
        const val MAX_CONSECUTIVE_ERRORS = 3
    }
}
