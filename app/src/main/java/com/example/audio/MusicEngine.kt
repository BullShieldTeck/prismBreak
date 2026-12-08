package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.ui.theme.MusicTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

enum class MusicMode {
    HOME,
    GAME
}

private enum class LeadTimbre {
    CYBER_BELL,
    MARIMBA,
    CRYSTAL_PLUCK,
    RETRO_LEAD,
    KALIMBA,
    FORGE_BRASS,
    AURORA_PAD,
    KOTO,
    LOFI_EP,
    IMPERIAL_HARP
}

private data class TrackRecipe(
    val baseMidi: Int,
    val chordRoots: IntArray,
    val chordIntervals: List<IntArray>,
    val homePattern: IntArray,
    val gamePattern: IntArray,
    val leadTimbre: LeadTimbre,
    val padBrightness: Float,
    val bassPresence: Float,
    val masterGain: Float
)

/**
 * 100% offline procedural ambient music synthesizer using streaming PCM AudioTrack.
 * Generates 10 distinct theme-matched soundtracks with distinct HOME (chill) and GAME (energetic) arrangements.
 */
class MusicEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val stateLock = Any()

    private var playbackJob: Job? = null
    private var activeAudioTrack: AudioTrack? = null

    @Volatile
    private var targetEnabled: Boolean = false

    @Volatile
    private var currentTrack: MusicTrack = MusicTrack.CYBER_PULSE

    @Volatile
    private var currentMode: MusicMode = MusicMode.HOME

    fun updatePlayback(enabled: Boolean, track: MusicTrack, mode: MusicMode) {
        synchronized(stateLock) {
            val changed = targetEnabled != enabled || currentTrack != track || currentMode != mode
            if (!changed && playbackJob?.isActive == true) return

            targetEnabled = enabled
            currentTrack = track
            currentMode = mode

            if (!enabled) {
                if (playbackJob?.isActive != true) {
                    stopAudioTrackLocked()
                }
                return
            }

            if (playbackJob?.isActive == true) return

            playbackJob = scope.launch {
                runStreamingLoop()
            }
        }
    }

    fun stopImmediately() {
        synchronized(stateLock) {
            targetEnabled = false
            playbackJob?.cancel()
            playbackJob = null
            stopAudioTrackLocked()
        }
    }

    fun release() {
        stopImmediately()
        scope.cancel()
    }

    private fun stopAudioTrackLocked() {
        val t = activeAudioTrack
        activeAudioTrack = null
        if (t != null) {
            runCatching { t.pause() }
            runCatching { t.flush() }
            runCatching { t.stop() }
            runCatching { t.release() }
        }
    }

    private fun CoroutineScope.runStreamingLoop() {
        val minBufBytes = runCatching {
            AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
        }.getOrDefault(CHUNK_SAMPLES * 2)

        if (minBufBytes <= 0) return

        val bufferBytes = (minBufBytes * 2).coerceAtLeast(CHUNK_SAMPLES * 4)
        val audioTrack = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        synchronized(stateLock) {
            if (!targetEnabled) {
                runCatching { audioTrack.release() }
                return
            }
            activeAudioTrack = audioTrack
        }

        val started = runCatching { audioTrack.play() }.isSuccess
        if (!started) {
            synchronized(stateLock) {
                if (activeAudioTrack === audioTrack) activeAudioTrack = null
            }
            runCatching { audioTrack.release() }
            return
        }

        val synth = SynthState()
        val chunk = ShortArray(CHUNK_SAMPLES)
        var masterGain = 0f
        val gainStepPerSample = 1f / (SAMPLE_RATE * 0.16f)

        try {
            while (isActive) {
                val wantPlay = targetEnabled
                val track = currentTrack
                val mode = currentMode

                synth.renderBlock(
                    out = chunk,
                    track = track,
                    mode = mode,
                    wantPlay = wantPlay,
                    gainStepPerSample = gainStepPerSample,
                    currentGain = masterGain
                ).also { masterGain = it }

                val written = runCatching {
                    audioTrack.write(chunk, 0, chunk.size, AudioTrack.WRITE_BLOCKING)
                }.getOrDefault(-1)

                if (written < 0) break

                if (!wantPlay && masterGain <= 0.0005f) {
                    break
                }
            }
        } finally {
            synchronized(stateLock) {
                if (activeAudioTrack === audioTrack) {
                    activeAudioTrack = null
                }
            }
            runCatching { audioTrack.pause() }
            runCatching { audioTrack.flush() }
            runCatching { audioTrack.stop() }
            runCatching { audioTrack.release() }
        }
    }

    private class SynthState {
        private var sampleClock: Long = 0L
        private var padPhases = DoubleArray(4)
        private var padDetunePhases = DoubleArray(4)
        private var bassPhase = 0.0
        private var leadPhase = 0.0
        private var kickPhase = 0.0
        private var lastStepIndex = -1
        private var stepSampleAge = 0
        private var currentLeadFreq = 440.0
        private var activeLeadTriggered = false
        private var kickTriggered = false
        private var hiHatTriggered = false
        private var lowPassPad = 0.0
        private var noiseState = 13374219

        fun renderBlock(
            out: ShortArray,
            track: MusicTrack,
            mode: MusicMode,
            wantPlay: Boolean,
            gainStepPerSample: Float,
            currentGain: Float
        ): Float {
            val recipe = recipeFor(track)
            val bpm = if (mode == MusicMode.HOME) track.bpmHome else track.bpmGame
            val samplesPerStep = ((SAMPLE_RATE * 60.0) / (bpm * 4.0)).toInt().coerceAtLeast(1600)
            var gain = currentGain

            for (i in out.indices) {
                gain = if (wantPlay) {
                    (gain + gainStepPerSample).coerceAtMost(1f)
                } else {
                    (gain - gainStepPerSample).coerceAtLeast(0f)
                }

                val stepIndex = ((sampleClock / samplesPerStep) % 64L).toInt()
                if (stepIndex != lastStepIndex) {
                    lastStepIndex = stepIndex
                    stepSampleAge = 0
                    val bar = stepIndex / 16
                    val stepInBar = stepIndex % 16
                    val chordRoot = recipe.chordRoots[bar % recipe.chordRoots.size]
                    val pattern = if (mode == MusicMode.HOME) recipe.homePattern else recipe.gamePattern
                    val patternIdx = if (bar % 2 == 1 && stepInBar == 12) (stepInBar + 2) % 16 else stepInBar
                    val degreeOffset = pattern[patternIdx]

                    if (degreeOffset >= 0) {
                        val octaveLift = if (mode == MusicMode.GAME && bar == 3 && stepInBar >= 8) 12 else 0
                        currentLeadFreq = midiToFreq(recipe.baseMidi + chordRoot + degreeOffset + octaveLift)
                        activeLeadTriggered = true
                    } else {
                        activeLeadTriggered = false
                    }

                    kickTriggered = mode == MusicMode.GAME && (stepInBar % 4 == 0)
                    hiHatTriggered = mode == MusicMode.GAME && (stepInBar % 2 == 1)
                    if (kickTriggered) kickPhase = 0.0
                }

                val bar = stepIndex / 16
                val chordRoot = recipe.chordRoots[bar % recipe.chordRoots.size]
                val chordIntervals = recipe.chordIntervals[bar % recipe.chordIntervals.size]
                val tSec = sampleClock / SAMPLE_RATE.toDouble()
                val stepSec = stepSampleAge / SAMPLE_RATE.toDouble()

                // Warm breathing pad chord
                var padSum = 0.0
                val lfo = 0.72 + 0.28 * sin(2.0 * PI * 0.18 * tSec)
                for (c in 0 until minOf(4, chordIntervals.size)) {
                    val f = midiToFreq(recipe.baseMidi - 12 + chordRoot + chordIntervals[c])
                    padPhases[c] = (padPhases[c] + 2.0 * PI * f / SAMPLE_RATE) % (2.0 * PI)
                    padDetunePhases[c] = (padDetunePhases[c] + 2.0 * PI * (f * 1.0035) / SAMPLE_RATE) % (2.0 * PI)
                    val rawPad = sin(padPhases[c]) * 0.65 + sin(padDetunePhases[c]) * 0.35
                    padSum += rawPad
                }
                val padAlpha = 0.025 + recipe.padBrightness * 0.06
                lowPassPad += padAlpha * ((padSum * 0.25 * lfo) - lowPassPad)

                // Bass pulse on root
                val bassFreq = midiToFreq(recipe.baseMidi - 24 + chordRoot)
                bassPhase = (bassPhase + 2.0 * PI * bassFreq / SAMPLE_RATE) % (2.0 * PI)
                val stepInBar = stepIndex % 16
                val bassEnv = if (mode == MusicMode.GAME) {
                    if (stepInBar % 4 == 0 || stepInBar == 10) exp(-stepSec * 5.2) else 0.35
                } else {
                    0.55 + 0.45 * sin(2.0 * PI * 0.5 * tSec)
                }
                val bassWave = (sin(bassPhase) * 0.78 + sin(bassPhase * 2.0) * 0.22) * bassEnv * recipe.bassPresence

                // Lead voice
                var leadSample = 0.0
                if (activeLeadTriggered) {
                    leadPhase = (leadPhase + 2.0 * PI * currentLeadFreq / SAMPLE_RATE) % (2.0 * PI)
                    val env = when (recipe.leadTimbre) {
                        LeadTimbre.AURORA_PAD -> (1.0 - exp(-stepSec * 14.0)) * exp(-stepSec * 2.8)
                        LeadTimbre.KOTO, LeadTimbre.KALIMBA -> (1.0 - exp(-stepSec * 120.0)) * exp(-stepSec * 8.5)
                        LeadTimbre.RETRO_LEAD -> (1.0 - exp(-stepSec * 90.0)) * exp(-stepSec * 6.0)
                        else -> (1.0 - exp(-stepSec * 70.0)) * exp(-stepSec * 5.2)
                    }
                    val tone = when (recipe.leadTimbre) {
                        LeadTimbre.CYBER_BELL -> sin(leadPhase) * 0.68 + sin(leadPhase * 2.0) * 0.22 + sin(leadPhase * 3.0) * 0.10
                        LeadTimbre.MARIMBA -> sin(leadPhase) * 0.85 + sin(leadPhase * 4.0) * 0.15 * exp(-stepSec * 16.0)
                        LeadTimbre.CRYSTAL_PLUCK -> sin(leadPhase) * 0.62 + sin(leadPhase * 3.0) * 0.26 + sin(leadPhase * 5.0) * 0.12
                        LeadTimbre.RETRO_LEAD -> {
                            val sq = if (sin(leadPhase) >= 0.0) 0.55 else -0.55
                            sq * 0.55 + sin(leadPhase) * 0.45
                        }
                        LeadTimbre.KALIMBA -> sin(leadPhase + 0.3 * sin(leadPhase * 2.0) * exp(-stepSec * 9.0))
                        LeadTimbre.FORGE_BRASS -> tanh(sin(leadPhase) * 1.45 + sin(leadPhase * 2.0) * 0.45) * 0.72
                        LeadTimbre.AURORA_PAD -> sin(leadPhase) * 0.72 + sin(leadPhase * 1.5) * 0.28
                        LeadTimbre.KOTO -> sin(leadPhase) * 0.65 + sin(leadPhase * 2.0) * 0.25 + sin(leadPhase * 3.01) * 0.10
                        LeadTimbre.LOFI_EP -> tanh(sin(leadPhase) * 1.25) * 0.78 + sin(leadPhase * 2.0) * 0.14
                        LeadTimbre.IMPERIAL_HARP -> sin(leadPhase) * 0.70 + sin(leadPhase * 2.0) * 0.22 + sin(leadPhase * 4.0) * 0.08
                    }
                    val leadScale = if (mode == MusicMode.HOME) 0.20 else 0.26
                    leadSample = tone * env * leadScale
                }

                // Gentle GAME percussion
                var percSample = 0.0
                if (kickTriggered && stepSec < 0.14) {
                    val kickFreq = 115.0 * exp(-stepSec * 24.0) + 46.0
                    kickPhase += 2.0 * PI * kickFreq / SAMPLE_RATE
                    percSample += sin(kickPhase) * exp(-stepSec * 18.0) * 0.22
                }
                if (hiHatTriggered && stepSec < 0.045) {
                    noiseState = noiseState * 1664525 + 1013904223
                    val white = ((noiseState ushr 16) and 0xFFFF) / 32768.0 - 1.0
                    percSample += white * exp(-stepSec * 75.0) * 0.045
                }

                val mix = (lowPassPad * 0.44 + bassWave * 0.26 + leadSample + percSample) * recipe.masterGain
                val limited = tanh(mix * 1.15) * gain
                out[i] = (limited.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()

                sampleClock++
                stepSampleAge++
            }
            return gain
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
        private const val CHUNK_SAMPLES = 2048

        fun renderPreviewSamples(track: MusicTrack, mode: MusicMode, sampleCount: Int): ShortArray {
            val out = ShortArray(sampleCount.coerceAtLeast(1))
            SynthState().renderBlock(
                out = out,
                track = track,
                mode = mode,
                wantPlay = true,
                gainStepPerSample = 1f,
                currentGain = 1f
            )
            return out
        }

        private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

        private fun recipeFor(track: MusicTrack): TrackRecipe = when (track) {
            MusicTrack.CYBER_PULSE -> TrackRecipe(
                baseMidi = 60,
                chordRoots = intArrayOf(0, -4, -2, -5),
                chordIntervals = listOf(
                    intArrayOf(0, 3, 7, 10),
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(0, 3, 7, 10),
                    intArrayOf(0, 4, 7, 10)
                ),
                homePattern = intArrayOf(0, -1, 7, -1, 10, -1, 7, -1, 3, -1, 7, -1, 12, -1, -1, -1),
                gamePattern = intArrayOf(0, 7, 10, 7, 12, 7, 10, 3, 0, 7, 10, 12, 15, 12, 10, 7),
                leadTimbre = LeadTimbre.CYBER_BELL,
                padBrightness = 0.65f,
                bassPresence = 0.85f,
                masterGain = 0.72f
            )
            MusicTrack.MATERIAL_FLOW -> TrackRecipe(
                baseMidi = 62,
                chordRoots = intArrayOf(0, 5, 7, 4),
                chordIntervals = listOf(
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(0, 4, 7, 9),
                    intArrayOf(0, 3, 7, 10)
                ),
                homePattern = intArrayOf(4, -1, 7, -1, 11, -1, 7, -1, 4, -1, 9, -1, 7, -1, -1, -1),
                gamePattern = intArrayOf(0, 4, 7, 11, 7, 4, 12, 11, 0, 4, 7, 9, 11, 9, 7, 4),
                leadTimbre = LeadTimbre.MARIMBA,
                padBrightness = 0.50f,
                bassPresence = 0.65f,
                masterGain = 0.74f
            )
            MusicTrack.CRYSTAL_GLASS -> TrackRecipe(
                baseMidi = 64,
                chordRoots = intArrayOf(0, -3, 2, -5),
                chordIntervals = listOf(
                    intArrayOf(0, 3, 7, 14),
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(0, 2, 7, 10),
                    intArrayOf(0, 4, 7, 14)
                ),
                homePattern = intArrayOf(7, -1, -1, 12, -1, 14, -1, -1, 7, -1, 10, -1, 12, -1, -1, -1),
                gamePattern = intArrayOf(0, 7, 12, 14, 7, 12, 15, 14, 0, 7, 10, 14, 12, 10, 7, 3),
                leadTimbre = LeadTimbre.CRYSTAL_PLUCK,
                padBrightness = 0.70f,
                bassPresence = 0.55f,
                masterGain = 0.70f
            )
            MusicTrack.SYNTHWAVE_86 -> TrackRecipe(
                baseMidi = 57,
                chordRoots = intArrayOf(0, -2, -4, -5),
                chordIntervals = listOf(
                    intArrayOf(0, 3, 7, 10),
                    intArrayOf(0, 4, 7, 9),
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(0, 4, 7, 10)
                ),
                homePattern = intArrayOf(0, -1, 3, -1, 7, -1, 10, -1, 12, -1, 7, -1, 3, -1, -1, -1),
                gamePattern = intArrayOf(0, 0, 7, 12, 10, 7, 3, 7, 0, 3, 7, 12, 15, 12, 10, 7),
                leadTimbre = LeadTimbre.RETRO_LEAD,
                padBrightness = 0.80f,
                bassPresence = 0.95f,
                masterGain = 0.70f
            )
            MusicTrack.JUNGLE_TRIBAL -> TrackRecipe(
                baseMidi = 60,
                chordRoots = intArrayOf(0, 2, -2, 0),
                chordIntervals = listOf(
                    intArrayOf(0, 2, 7, 9),
                    intArrayOf(0, 3, 7, 10),
                    intArrayOf(0, 4, 7, 9),
                    intArrayOf(0, 2, 7, 12)
                ),
                homePattern = intArrayOf(0, -1, 4, 7, -1, 9, -1, 7, 4, -1, 2, -1, 7, -1, -1, -1),
                gamePattern = intArrayOf(0, 4, 7, 9, 7, 4, 9, 12, 0, 2, 7, 9, 12, 9, 7, 4),
                leadTimbre = LeadTimbre.KALIMBA,
                padBrightness = 0.45f,
                bassPresence = 0.75f,
                masterGain = 0.76f
            )
            MusicTrack.MAGMA_FORGE -> TrackRecipe(
                baseMidi = 55,
                chordRoots = intArrayOf(0, 1, -2, -4),
                chordIntervals = listOf(
                    intArrayOf(0, 3, 7, 10),
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(0, 3, 7, 10),
                    intArrayOf(0, 3, 6, 10)
                ),
                homePattern = intArrayOf(0, -1, 7, -1, 8, -1, 7, -1, 3, -1, 7, -1, 0, -1, -1, -1),
                gamePattern = intArrayOf(0, 7, 0, 10, 12, 10, 7, 3, 0, 7, 8, 12, 15, 12, 10, 7),
                leadTimbre = LeadTimbre.FORGE_BRASS,
                padBrightness = 0.75f,
                bassPresence = 1.0f,
                masterGain = 0.70f
            )
            MusicTrack.AURORA_DRIFT -> TrackRecipe(
                baseMidi = 62,
                chordRoots = intArrayOf(0, 7, 5, 2),
                chordIntervals = listOf(
                    intArrayOf(0, 4, 7, 14),
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(0, 4, 7, 14),
                    intArrayOf(0, 3, 7, 10)
                ),
                homePattern = intArrayOf(7, -1, -1, 11, -1, -1, 14, -1, 12, -1, -1, 7, -1, -1, -1, -1),
                gamePattern = intArrayOf(0, 7, 11, 14, 11, 7, 12, 14, 0, 4, 7, 11, 14, 11, 9, 7),
                leadTimbre = LeadTimbre.AURORA_PAD,
                padBrightness = 0.60f,
                bassPresence = 0.60f,
                masterGain = 0.74f
            )
            MusicTrack.SAKURA_ZEN -> TrackRecipe(
                baseMidi = 64,
                chordRoots = intArrayOf(0, 5, 3, 0),
                chordIntervals = listOf(
                    intArrayOf(0, 2, 7, 12),
                    intArrayOf(0, 4, 7, 9),
                    intArrayOf(0, 2, 7, 9),
                    intArrayOf(0, 5, 7, 12)
                ),
                homePattern = intArrayOf(0, -1, 5, -1, 7, -1, 9, -1, 12, -1, -1, 7, 5, -1, -1, -1),
                gamePattern = intArrayOf(0, 5, 7, 12, 9, 7, 5, 2, 0, 5, 7, 9, 12, 14, 12, 7),
                leadTimbre = LeadTimbre.KOTO,
                padBrightness = 0.40f,
                bassPresence = 0.55f,
                masterGain = 0.75f
            )
            MusicTrack.NEBULA_LOFI -> TrackRecipe(
                baseMidi = 58,
                chordRoots = intArrayOf(0, 5, 3, -2),
                chordIntervals = listOf(
                    intArrayOf(0, 3, 7, 10),
                    intArrayOf(0, 4, 7, 10),
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(0, 3, 7, 14)
                ),
                homePattern = intArrayOf(3, -1, 7, -1, 10, -1, 14, -1, 10, -1, 7, -1, 3, -1, -1, -1),
                gamePattern = intArrayOf(0, 3, 7, 10, 14, 10, 7, 3, 0, 7, 10, 12, 14, 10, 7, 5),
                leadTimbre = LeadTimbre.LOFI_EP,
                padBrightness = 0.35f,
                bassPresence = 0.80f,
                masterGain = 0.74f
            )
            MusicTrack.IMPERIAL_PRISM -> TrackRecipe(
                baseMidi = 60,
                chordRoots = intArrayOf(0, 4, 7, 5),
                chordIntervals = listOf(
                    intArrayOf(0, 4, 7, 11),
                    intArrayOf(0, 3, 7, 10),
                    intArrayOf(0, 4, 7, 14),
                    intArrayOf(0, 4, 7, 11)
                ),
                homePattern = intArrayOf(0, -1, 7, -1, 11, -1, 12, -1, 7, -1, 4, -1, 11, -1, -1, -1),
                gamePattern = intArrayOf(0, 4, 7, 11, 12, 11, 7, 4, 0, 7, 11, 14, 16, 14, 11, 7),
                leadTimbre = LeadTimbre.IMPERIAL_HARP,
                padBrightness = 0.65f,
                bassPresence = 0.75f,
                masterGain = 0.74f
            )
        }
    }
}
