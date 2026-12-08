package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.ui.theme.SoundTimbre
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * 100% offline procedural audio synthesizer using Android AudioTrack.
 * Generates 9 distinct sound packs (modern, zen, lo-fi, crystal, retro, hyper, etc.).
 */
class SoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var masterVolume: Float = 0.85f

    @Volatile
    var activeTimbre: SoundTimbre = SoundTimbre.CYBER_PURE

    private val zenScale = floatArrayOf(261.63f, 293.66f, 329.63f, 392.00f, 440.00f, 523.25f, 587.33f, 659.25f, 783.99f)

    fun playPaddleHit() {
        val base = when (activeTimbre) {
            SoundTimbre.CYBER_PURE -> 440f
            SoundTimbre.MODERN_SOFT -> 290f
            SoundTimbre.ZEN_BAMBOO -> 392f
            SoundTimbre.CRYSTAL_GLASS -> 620f
            SoundTimbre.LOFI_CHILL -> 250f
            SoundTimbre.RETRO_SYNTH -> 360f
            SoundTimbre.ANALOG_WARM -> 310f
            SoundTimbre.ETHEREAL_CHIME -> 540f
            SoundTimbre.HYPER_PULSE -> 210f
        }
        playTone(startFreq = base, endFreq = base * 1.15f, durationMs = 60, volume = 0.24f)
    }

    fun playWallHit() {
        val base = when (activeTimbre) {
            SoundTimbre.CRYSTAL_GLASS -> 480f
            SoundTimbre.ZEN_BAMBOO -> 330f
            SoundTimbre.MODERN_SOFT -> 240f
            SoundTimbre.RETRO_SYNTH -> 260f
            SoundTimbre.HYPER_PULSE -> 180f
            else -> 300f
        }
        playTone(startFreq = base, endFreq = base * 0.88f, durationMs = 38, volume = 0.14f)
    }

    fun playBrickHit(combo: Int, destroyed: Boolean) {
        val clampedCombo = combo.coerceIn(1, 14)
        val freq = if (activeTimbre == SoundTimbre.ZEN_BAMBOO || activeTimbre == SoundTimbre.ETHEREAL_CHIME) {
            zenScale[(clampedCombo - 1) % zenScale.size] * (if (destroyed) 1f else 0.75f)
        } else {
            val semitoneRatio = Math.pow(1.059463, clampedCombo.toDouble()).toFloat()
            val root = when (activeTimbre) {
                SoundTimbre.CYBER_PURE -> 480f
                SoundTimbre.MODERN_SOFT -> 360f
                SoundTimbre.CRYSTAL_GLASS -> 720f
                SoundTimbre.LOFI_CHILL -> 310f
                SoundTimbre.RETRO_SYNTH -> 400f
                SoundTimbre.ANALOG_WARM -> 340f
                SoundTimbre.HYPER_PULSE -> 420f
                else -> 520f
            }
            (root * semitoneRatio).coerceAtMost(1950f)
        }

        val dur = when (activeTimbre) {
            SoundTimbre.ZEN_BAMBOO, SoundTimbre.ETHEREAL_CHIME -> if (destroyed) 115 else 65
            SoundTimbre.MODERN_SOFT, SoundTimbre.LOFI_CHILL -> if (destroyed) 90 else 55
            else -> if (destroyed) 75 else 45
        }
        val endMul = when {
            activeTimbre == SoundTimbre.ZEN_BAMBOO -> 1.0f
            activeTimbre == SoundTimbre.MODERN_SOFT -> if (destroyed) 1.08f else 0.94f
            destroyed -> 1.3f
            else -> 0.88f
        }
        playTone(startFreq = freq, endFreq = freq * endMul, durationMs = dur, volume = 0.25f)
    }

    fun playArmorClang() {
        playTone(startFreq = 220f, endFreq = 180f, durationMs = 55, volume = 0.22f, metallic = true)
    }

    fun playExplosion() {
        if (!enabled) return
        scope.launch {
            val count = (sampleRate * 0.22f).toInt()
            val pcm = ShortArray(count)
            val rnd = Random(System.nanoTime())
            for (i in 0 until count) {
                val t = i / sampleRate.toFloat()
                val env = exp(-t * 14f)
                val rumble = sin(2.0 * PI * (95.0 - t * 210.0).coerceAtLeast(32.0) * t).toFloat()
                val noise = (rnd.nextFloat() * 2f - 1f) * 0.65f
                val mixed = (rumble * 0.55f + noise * 0.45f) * env * 0.34f
                pcm[i] = (mixed.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
            writeAudio(pcm)
        }
    }

    fun playPowerUp(isMalus: Boolean) {
        if (isMalus) {
            playSequence(floatArrayOf(390f, 310f, 220f), stepMs = 55, volume = 0.24f)
        } else {
            val notes = when (activeTimbre) {
                SoundTimbre.ZEN_BAMBOO -> floatArrayOf(392f, 440f, 523.25f, 659.25f)
                SoundTimbre.LOFI_CHILL -> floatArrayOf(349f, 440f, 523f, 659f)
                else -> floatArrayOf(523f, 659f, 784f, 1046f)
            }
            playSequence(notes, stepMs = 45, volume = 0.22f)
        }
    }

    fun playLaser() {
        playTone(startFreq = 1280f, endFreq = 320f, durationMs = 60, volume = 0.14f)
    }

    fun playShieldDeflect() {
        playTone(startFreq = 320f, endFreq = 780f, durationMs = 95, volume = 0.22f)
    }

    fun playLifeLost() {
        playSequence(floatArrayOf(420f, 315f, 210f), stepMs = 95, volume = 0.28f)
    }

    fun playVictory() {
        playSequence(floatArrayOf(523f, 659f, 784f, 1046f, 1318f), stepMs = 75, volume = 0.25f)
    }

    /**
     * Synthesizes a bright, motivating ascending fanfare + shimmering chord when opening the app.
     */
    fun playStreakFanfare(streakDays: Int) {
        if (!enabled) return
        scope.launch {
            val arpeggio = if (streakDays >= 7) {
                floatArrayOf(523.25f, 659.25f, 783.99f, 987.77f, 1174.66f, 1567.98f)
            } else {
                floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f, 1318.51f)
            }
            val stepSamples = (sampleRate * 0.085f).toInt()
            val chordSamples = (sampleRate * 0.58f).toInt()
            val totalSamples = stepSamples * arpeggio.size + chordSamples
            val pcm = ShortArray(totalSamples)

            var phase = 0.0
            for (n in arpeggio.indices) {
                val freq = arpeggio[n]
                for (i in 0 until stepSamples) {
                    val idx = n * stepSamples + i
                    val progress = i / stepSamples.toFloat()
                    phase += 2.0 * PI * freq / sampleRate
                    val attack = if (progress < 0.08f) progress / 0.08f else 1f
                    val env = attack * (1f - progress * 0.35f)
                    val tone = (sin(phase) * 0.68 + sin(phase * 2.0) * 0.22 + sin(phase * 3.0) * 0.10).toFloat()
                    pcm[idx] = ((tone * env * 0.28f).coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
                }
            }

            // Warm sustained celebratory major chord (C5 + E5 + G5 + D6)
            val offset = stepSamples * arpeggio.size
            val c5 = 523.25f
            val e5 = 659.25f
            val g5 = 783.99f
            val d6 = 1174.66f
            for (i in 0 until chordSamples) {
                val t = i / sampleRate.toFloat()
                val progress = i / chordSamples.toFloat()
                val attack = if (progress < 0.06f) progress / 0.06f else 1f
                val env = attack * exp(-t * 3.6f)
                val mix = (
                    sin(2.0 * PI * c5 * t) * 0.34 +
                        sin(2.0 * PI * e5 * t) * 0.26 +
                        sin(2.0 * PI * g5 * t) * 0.24 +
                        sin(2.0 * PI * d6 * t) * 0.16
                    ).toFloat()
                pcm[offset + i] = ((mix * env * 0.32f).coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }

            writeAudio(pcm)
        }
    }

    /**
     * Synthesizes a bright crystal celebration fanfare for newly unlocked themes and badges.
     */
    fun playUnlockCelebration() {
        if (!enabled) return
        scope.launch {
            val notes = floatArrayOf(587.33f, 739.99f, 880.00f, 1174.66f, 1479.98f, 1760.00f)
            val stepSamples = (sampleRate * 0.068f).toInt()
            val tailSamples = (sampleRate * 0.52f).toInt()
            val totalSamples = stepSamples * notes.size + tailSamples
            val pcm = ShortArray(totalSamples)

            var phase = 0.0
            for (n in notes.indices) {
                val f = notes[n]
                for (i in 0 until stepSamples) {
                    val idx = n * stepSamples + i
                    val progress = i / stepSamples.toFloat()
                    phase += 2.0 * PI * f / sampleRate
                    val attack = if (progress < 0.07f) progress / 0.07f else 1f
                    val env = attack * (1f - progress * 0.3f)
                    val tone = (sin(phase) * 0.62 + sin(phase * 2.0) * 0.26 + sin(phase * 3.0) * 0.12).toFloat()
                    pcm[idx] = ((tone * env * 0.28f).coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
                }
            }

            // Shimmering D major 9th chord (D5 + F#5 + A5 + E6)
            val offset = stepSamples * notes.size
            val freqs = floatArrayOf(587.33f, 739.99f, 880.00f, 1318.51f)
            for (i in 0 until tailSamples) {
                val t = i / sampleRate.toFloat()
                val progress = i / tailSamples.toFloat()
                val attack = if (progress < 0.05f) progress / 0.05f else 1f
                val env = attack * exp(-t * 3.8f)
                val mix = (
                    sin(2.0 * PI * freqs[0] * t) * 0.30 +
                        sin(2.0 * PI * freqs[1] * t) * 0.26 +
                        sin(2.0 * PI * freqs[2] * t) * 0.24 +
                        sin(2.0 * PI * freqs[3] * t) * 0.20
                    ).toFloat()
                pcm[offset + i] = ((mix * env * 0.30f).coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }

            writeAudio(pcm)
        }
    }

    private fun playTone(
        startFreq: Float,
        endFreq: Float,
        durationMs: Int,
        volume: Float,
        metallic: Boolean = false
    ) {
        if (!enabled) return
        val timbre = activeTimbre
        scope.launch {
            val count = (sampleRate * (durationMs / 1000f)).toInt().coerceAtLeast(120)
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val progress = i / count.toFloat()
                val freq = startFreq + (endFreq - startFreq) * progress
                phase += 2.0 * PI * freq / sampleRate
                // Soft attack envelope for modern/zen/lofi sounds to eliminate clicks
                val attack = if (progress < 0.08f) progress / 0.08f else 1f
                val decay = (1f - progress) * (1f - progress * 0.35f)
                val env = attack * decay

                val wave = when {
                    metallic -> (sin(phase) + 0.55 * sin(phase * 2.41) + 0.3 * sin(phase * 3.87)).toFloat() * 0.55f
                    timbre == SoundTimbre.RETRO_SYNTH -> if (sin(phase) >= 0) 0.72f else -0.72f
                    timbre == SoundTimbre.ZEN_BAMBOO -> {
                        val woody = sin(phase + 0.35 * sin(phase * 2.0) * exp(-progress * 6.0))
                        woody.toFloat() * 0.9f
                    }
                    timbre == SoundTimbre.MODERN_SOFT -> {
                        (sin(phase) * 0.78 + sin(phase * 0.5) * 0.22).toFloat()
                    }
                    timbre == SoundTimbre.LOFI_CHILL -> {
                        tanh(sin(phase) * 1.45).toFloat() * 0.85f
                    }
                    timbre == SoundTimbre.HYPER_PULSE -> {
                        val sub = sin(phase) * 0.65 + sin(phase * 2.0) * 0.35
                        tanh(sub * 1.9).toFloat()
                    }
                    timbre == SoundTimbre.ANALOG_WARM -> (sin(phase) * 0.75 + sin(phase * 2.0) * 0.25).toFloat()
                    timbre == SoundTimbre.CRYSTAL_GLASS -> (sin(phase) * 0.7 + sin(phase * 3.0) * 0.3).toFloat()
                    timbre == SoundTimbre.ETHEREAL_CHIME -> (sin(phase) * 0.65 + sin(phase * 1.5) * 0.35).toFloat()
                    else -> (sin(phase) * 0.8 + sin(phase * 2.0) * 0.2).toFloat()
                }
                val sample = wave * env * volume
                pcm[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
            writeAudio(pcm)
        }
    }

    private fun playSequence(freqs: FloatArray, stepMs: Int, volume: Float) {
        if (!enabled) return
        val timbre = activeTimbre
        scope.launch {
            val stepSamples = (sampleRate * (stepMs / 1000f)).toInt()
            val pcm = ShortArray(stepSamples * freqs.size)
            var phase = 0.0
            for (n in freqs.indices) {
                val f = freqs[n]
                for (i in 0 until stepSamples) {
                    val idx = n * stepSamples + i
                    val progress = i / stepSamples.toFloat()
                    phase += 2.0 * PI * f / sampleRate
                    val attack = if (progress < 0.06f) progress / 0.06f else 1f
                    val env = attack * (1f - progress * 0.55f)
                    val wave = when (timbre) {
                        SoundTimbre.RETRO_SYNTH -> if (sin(phase) >= 0) 0.65f else -0.65f
                        SoundTimbre.ZEN_BAMBOO -> sin(phase + 0.25 * sin(phase * 2.0)).toFloat()
                        else -> (sin(phase) * 0.75 + sin(phase * 2.0) * 0.25).toFloat()
                    }
                    pcm[idx] = ((wave * env * volume).coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
                }
            }
            writeAudio(pcm)
        }
    }

    private fun writeAudio(pcm: ShortArray) {
        val vol = masterVolume.coerceIn(0f, 1f)
        if (vol <= 0.001f) return
        try {
            val bufferSize = (pcm.size * 2).coerceAtLeast(
                AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.setNotificationMarkerPosition(pcm.size)
            track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(audioTrack: AudioTrack?) {
                    try {
                        audioTrack?.stop()
                        audioTrack?.release()
                    } catch (_: Throwable) {
                    }
                }

                override fun onPeriodicNotification(audioTrack: AudioTrack?) {}
            })
            track.setVolume(vol)
            track.play()
        } catch (_: Throwable) {
            // Gracefully ignore audio hardware unavailability on headless/test devices
        }
    }
}
