package com.muzrc.caturmy.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.muzrc.caturmy.mario.MarioBgmStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

class ChessSoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    // Enjin Bunyi Tema 8-Bit 2 Saluran (Pulse + Triangle) - Sekali Main Tanpa Loop
    private val bgmLock = Any()
    @Volatile
    private var bgmRunning = false
    private var bgmJob: Job? = null
    private var activeBgmTrack: AudioTrack? = null

    fun playMove(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateWoodClick(baseFreq = 320.0, durationMs = 55, gain = 0.65))
        if (vibrationEnabled) vibrate(15L)
    }

    fun playCapture(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateWoodClick(baseFreq = 190.0, durationMs = 95, gain = 0.90))
        if (vibrationEnabled) vibrate(35L)
    }

    fun playCheck(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(660.0, 880.0), noteMs = 70, gain = 0.7))
        if (vibrationEnabled) vibrate(60L)
    }

    fun playGameOver(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(523.25, 659.25, 783.99), noteMs = 110, gain = 0.75))
        if (vibrationEnabled) vibrate(90L)
    }

    // Bunyi khas Dam Ular
    fun playDiceRoll(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateDiceRattle())
        if (vibrationEnabled) vibrate(25L)
    }

    fun playStepHop(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateWoodClick(baseFreq = 460.0, durationMs = 38, gain = 0.55))
        if (vibrationEnabled) vibrate(10L)
    }

    fun playLadderUp(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(392.0, 493.88, 587.33, 783.99), noteMs = 75, gain = 0.75))
        if (vibrationEnabled) vibrate(45L)
    }

    fun playSnakeDown(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateSlideDown(startFreq = 620.0, endFreq = 160.0, durationMs = 320, gain = 0.75))
        if (vibrationEnabled) vibrate(70L)
    }

    // Bunyi khas Cari Kata
    fun playWordTick(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateWoodClick(baseFreq = 580.0, durationMs = 24, gain = 0.35))
        if (vibrationEnabled) vibrate(8L)
    }

    fun playWordFound(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(587.33, 880.0), noteMs = 80, gain = 0.70))
        if (vibrationEnabled) vibrate(30L)
    }

    fun playWordWrong(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateWoodClick(baseFreq = 140.0, durationMs = 80, gain = 0.50))
        if (vibrationEnabled) vibrate(20L)
    }

    // Bunyi khas Laga Lidi (Stickman Fight)
    fun playFightWhoosh(soundEnabled: Boolean) {
        if (soundEnabled) playPcm(generateWhoosh(durationMs = 95, gain = 0.48))
    }

    fun playFightHit(heavy: Boolean, soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) {
            playPcm(
                generateImpact(
                    startFreq = if (heavy) 170.0 else 250.0,
                    endFreq = if (heavy) 48.0 else 80.0,
                    durationMs = if (heavy) 145 else 95,
                    gain = if (heavy) 0.95 else 0.78
                )
            )
        }
        if (vibrationEnabled) vibrate(if (heavy) 45L else 22L)
    }

    fun playFightBlock(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(920.0, 1240.0), noteMs = 38, gain = 0.55))
        if (vibrationEnabled) vibrate(15L)
    }

    fun playSpecialFire(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateLaserCharge(startFreq = 320.0, endFreq = 1180.0, durationMs = 210, gain = 0.80))
        if (vibrationEnabled) vibrate(40L)
    }

    fun playSpecialBoom(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateExplosion(durationMs = 310, gain = 0.95))
        if (vibrationEnabled) vibrate(85L)
    }

    fun playFightKO(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateSlideDown(startFreq = 420.0, endFreq = 65.0, durationMs = 460, gain = 0.95))
        if (vibrationEnabled) vibrate(120L)
    }

    // Bunyi retro 8-bit khas Super Mario
    fun playMarioJump(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateSlideDown(startFreq = 260.0, endFreq = 690.0, durationMs = 140, gain = 0.65))
        if (vibrationEnabled) vibrate(12L)
    }

    fun playMarioCoin(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(987.77, 1318.51), noteMs = 68, gain = 0.72))
        if (vibrationEnabled) vibrate(15L)
    }

    fun playMarioPowerUp(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(392.0, 523.25, 659.25, 783.99, 1046.5), noteMs = 58, gain = 0.78))
        if (vibrationEnabled) vibrate(35L)
    }

    fun playMarioStomp(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateImpact(startFreq = 280.0, endFreq = 95.0, durationMs = 90, gain = 0.80))
        if (vibrationEnabled) vibrate(22L)
    }

    fun playMarioBrickBreak(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateExplosion(durationMs = 120, gain = 0.72))
        if (vibrationEnabled) vibrate(26L)
    }

    fun playMarioFireball(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateLaserCharge(startFreq = 620.0, endFreq = 1240.0, durationMs = 95, gain = 0.60))
        if (vibrationEnabled) vibrate(14L)
    }

    fun playMarioHurt(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateSlideDown(startFreq = 480.0, endFreq = 110.0, durationMs = 340, gain = 0.85))
        if (vibrationEnabled) vibrate(75L)
    }

    fun playMarioStageClear(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(523.25, 659.25, 783.99, 1046.5, 783.99, 1046.5), noteMs = 85, gain = 0.82))
        if (vibrationEnabled) vibrate(90L)
    }

    fun playMario1Up(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(659.25, 783.99, 1318.51, 1046.5, 1174.66, 1567.98), noteMs = 70, gain = 0.80))
        if (vibrationEnabled) vibrate(55L)
    }

    fun playMarioLocked(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateWoodClick(baseFreq = 155.0, durationMs = 75, gain = 0.55))
        if (vibrationEnabled) vibrate(18L)
    }

    fun playMarioCheckpoint(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(587.33, 739.99, 880.0, 1174.66), noteMs = 55, gain = 0.78))
        if (vibrationEnabled) vibrate(30L)
    }

    fun playMarioBossHit(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateImpact(startFreq = 340.0, endFreq = 85.0, durationMs = 135, gain = 0.90))
        if (vibrationEnabled) vibrate(38L)
    }

    fun playMarioBossRoar(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateSlideDown(startFreq = 320.0, endFreq = 78.0, durationMs = 420, gain = 0.92))
        if (vibrationEnabled) vibrate(85L)
    }

    fun playMarioBossDefeat(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) {
            playPcm(generateExplosion(durationMs = 360, gain = 0.92))
            playPcm(generateChime(listOf(523.25, 659.25, 783.99, 1046.5, 1318.51, 1567.98), noteMs = 78, gain = 0.85))
        }
        if (vibrationEnabled) vibrate(130L)
    }

    // =========================================================================
    // PENJANA TEMA 8-BIT SUPER MARIO (8 GAYA • SATU PUSINGAN PENUH, TANPA LOOP)
    // =========================================================================
    fun startMarioBgm(style: MarioBgmStyle, enabled: Boolean = true) {
        if (!enabled) {
            stopMarioBgm()
            return
        }
        synchronized(bgmLock) {
            stopMarioBgmLocked()
            bgmRunning = true

            bgmJob = scope.launch {
                val pattern = buildMarioBgmPattern(style)
                val stepMs = when (style) {
                    MarioBgmStyle.OVERWORLD -> 132   // 144 langkah ≈ 19.0 saat
                    MarioBgmStyle.UNDERGROUND -> 142 // 96 langkah  ≈ 13.6 saat
                    MarioBgmStyle.CASTLE -> 109      // 128 langkah ≈ 14.0 saat
                    MarioBgmStyle.GALAXY -> 114      // 128 langkah ≈ 14.6 saat
                    MarioBgmStyle.BOSS_FINALE -> 105    // 144 langkah ≈ 15.1 saat
                    MarioBgmStyle.OMEGA_BOSS -> 107     // 144 langkah ≈ 15.4 saat
                    MarioBgmStyle.COSMIC_EMPEROR -> 108 // 144 langkah ≈ 15.6 saat
                    MarioBgmStyle.MARATHON_BOSS -> 104  // 144 langkah ≈ 15.0 saat
                }
                val stepSamples = (sampleRate * stepMs) / 1000
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufBytes = maxOf(minBuf, stepSamples * 4)

                var track: AudioTrack? = null
                var finishedNaturally = false
                try {
                    track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(bufBytes)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()

                    synchronized(bgmLock) {
                        if (!bgmRunning) {
                            try { track.release() } catch (_: Exception) {}
                            return@launch
                        }
                        activeBgmTrack = track
                    }

                    track.play()

                    val leadNotes = pattern.first
                    val bassNotes = pattern.second
                    val totalSteps = leadNotes.size
                    val buffer = ShortArray(stepSamples)
                    var leadPhase = 0.0
                    var bassPhase = 0.0
                    val bgmGain = 0.24
                    val dutyCycle = when (style) {
                        MarioBgmStyle.GALAXY -> 0.50
                        MarioBgmStyle.BOSS_FINALE -> 0.125
                        MarioBgmStyle.OMEGA_BOSS -> 0.30
                        MarioBgmStyle.COSMIC_EMPEROR -> 0.38
                        MarioBgmStyle.MARATHON_BOSS -> 0.20
                        else -> 0.25
                    }

                    for (stepIdx in 0 until totalSteps) {
                        if (!isActive || !bgmRunning) break

                        val leadMidi = leadNotes[stepIdx]
                        val bassMidi = bassNotes[stepIdx]
                        val leadFreq = midiToHz(leadMidi)
                        val bassFreq = midiToHz(bassMidi)
                        val leadInc = leadFreq / sampleRate
                        val bassInc = bassFreq / sampleRate

                        for (i in 0 until stepSamples) {
                            val pos = i.toDouble() / stepSamples
                            val env = when {
                                pos < 0.05 -> pos / 0.05
                                pos > 0.84 -> ((1.0 - pos) / 0.16).coerceAtLeast(0.0)
                                else -> 1.0 - (pos * 0.22)
                            }

                            var mix = 0.0
                            if (leadFreq > 0.0) {
                                leadPhase += leadInc
                                if (leadPhase >= 1.0) leadPhase -= 1.0
                                val pulse = if (leadPhase < dutyCycle) 1.0 else -1.0
                                mix += pulse * 0.62 * env
                            } else {
                                leadPhase = 0.0
                            }

                            if (bassFreq > 0.0) {
                                bassPhase += bassInc
                                if (bassPhase >= 1.0) bassPhase -= 1.0
                                val tri = 4.0 * abs(bassPhase - 0.5) - 1.0
                                mix += tri * 0.52 * (0.45 + 0.55 * env)
                            } else {
                                bassPhase = 0.0
                            }

                            val sample = (mix * bgmGain * Short.MAX_VALUE).toInt()
                                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            buffer[i] = sample.toShort()
                        }

                        if (!isActive || !bgmRunning) break
                        val written = try {
                            track.write(buffer, 0, buffer.size)
                        } catch (_: Exception) {
                            break
                        }
                        if (written < 0) break
                    }

                    if (isActive && bgmRunning) {
                        finishedNaturally = true
                        try {
                            track.stop()
                            Thread.sleep(220L)
                        } catch (_: Exception) {
                        }
                    }
                } catch (_: Exception) {
                } finally {
                    synchronized(bgmLock) {
                        if (activeBgmTrack === track) {
                            activeBgmTrack = null
                            bgmRunning = false
                        }
                    }
                    try {
                        if (!finishedNaturally) {
                            track?.pause()
                            track?.flush()
                            track?.stop()
                        }
                        track?.release()
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    fun stopMarioBgm() {
        synchronized(bgmLock) {
            stopMarioBgmLocked()
        }
    }

    private fun stopMarioBgmLocked() {
        bgmRunning = false
        bgmJob?.cancel()
        bgmJob = null
        val t = activeBgmTrack
        activeBgmTrack = null
        if (t != null) {
            try {
                t.pause()
                t.flush()
                t.stop()
                t.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun midiToHz(midi: Int): Double {
        if (midi <= 0) return 0.0
        return 440.0 * 2.0.pow((midi - 69.0) / 12.0)
    }

    private fun buildMarioBgmPattern(style: MarioBgmStyle): Pair<IntArray, IntArray> {
        return when (style) {
            // Tema Klasik Overworld (144 langkah ≈ 19.0 saat)
            MarioBgmStyle.OVERWORLD -> {
                val lead = intArrayOf(
                    76, 76, 0, 76, 0, 72, 76, 0, 79, 0, 0, 0, 67, 0, 0, 0,
                    72, 0, 0, 67, 0, 0, 64, 0, 0, 69, 0, 71, 0, 70, 69, 0,
                    67, 76, 79, 81, 0, 77, 79, 0, 76, 0, 72, 74, 71, 0, 0, 0,
                    72, 0, 0, 67, 0, 0, 64, 0, 0, 69, 0, 71, 0, 70, 69, 0,
                    67, 76, 79, 81, 0, 77, 79, 0, 76, 0, 72, 74, 71, 0, 0, 0,
                    0, 0, 79, 78, 77, 75, 0, 76, 0, 68, 69, 72, 0, 69, 72, 74,
                    0, 0, 79, 78, 77, 75, 0, 76, 0, 84, 0, 84, 84, 0, 0, 0,
                    0, 0, 79, 78, 77, 75, 0, 76, 0, 68, 69, 72, 0, 69, 72, 74,
                    0, 0, 75, 0, 0, 74, 0, 0, 72, 0, 0, 0, 0, 0, 0, 0
                )
                val bass = intArrayOf(
                    50, 50, 0, 50, 0, 50, 50, 0, 55, 0, 0, 0, 43, 0, 0, 0,
                    48, 0, 0, 43, 0, 0, 48, 0, 0, 53, 0, 55, 0, 54, 53, 0,
                    52, 60, 64, 65, 0, 62, 64, 0, 60, 0, 53, 55, 50, 0, 43, 0,
                    48, 0, 0, 43, 0, 0, 48, 0, 0, 53, 0, 55, 0, 54, 53, 0,
                    52, 60, 64, 65, 0, 62, 64, 0, 60, 0, 53, 55, 50, 0, 43, 0,
                    48, 0, 0, 52, 0, 0, 55, 0, 53, 0, 0, 60, 0, 53, 0, 0,
                    48, 0, 0, 52, 0, 0, 55, 0, 0, 55, 0, 55, 55, 0, 43, 0,
                    48, 0, 0, 52, 0, 0, 55, 0, 53, 0, 0, 60, 0, 53, 0, 0,
                    48, 0, 56, 0, 0, 58, 0, 0, 48, 0, 0, 55, 48, 0, 0, 0
                )
                lead to bass
            }

            // Tema Gua, Lautan, Kilang & Paya (96 langkah ≈ 13.6 saat)
            MarioBgmStyle.UNDERGROUND -> {
                val lead = intArrayOf(
                    60, 72, 57, 69, 58, 70, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                    60, 72, 57, 69, 58, 70, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                    53, 65, 50, 62, 51, 63, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                    53, 65, 50, 62, 51, 63, 0, 0, 63, 62, 61, 60, 0, 63, 0, 62,
                    60, 56, 55, 61, 60, 66, 65, 64, 70, 69, 68, 63, 59, 58, 57, 56,
                    0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
                )
                val bass = intArrayOf(
                    48, 60, 45, 57, 46, 58, 0, 0, 0, 0, 0, 0, 43, 0, 46, 0,
                    48, 60, 45, 57, 46, 58, 0, 0, 0, 0, 0, 0, 43, 0, 46, 0,
                    41, 53, 38, 50, 39, 51, 0, 0, 0, 0, 0, 0, 41, 0, 43, 0,
                    41, 53, 38, 50, 39, 51, 0, 0, 51, 50, 49, 48, 0, 51, 0, 50,
                    48, 44, 43, 49, 48, 54, 53, 52, 58, 57, 56, 51, 47, 46, 45, 44,
                    43, 0, 0, 43, 0, 0, 46, 0, 48, 0, 0, 0, 43, 0, 0, 0
                )
                lead to bass
            }

            // Tema Kubu Lava, Istana Akhir, Kubu Naga & Menara Ribut (128 langkah ≈ 14.0 saat)
            MarioBgmStyle.CASTLE -> {
                val lead = intArrayOf(
                    62, 61, 62, 60, 62, 61, 62, 60, 62, 61, 62, 64, 65, 64, 62, 61,
                    63, 62, 63, 61, 63, 62, 63, 61, 63, 62, 63, 65, 66, 65, 63, 62,
                    67, 66, 67, 65, 67, 66, 67, 65, 67, 66, 67, 69, 70, 69, 67, 66,
                    69, 68, 69, 67, 69, 68, 69, 67, 74, 0, 73, 0, 72, 0, 69, 0,
                    74, 73, 74, 72, 74, 73, 74, 72, 74, 75, 74, 72, 70, 69, 67, 65,
                    70, 69, 70, 68, 70, 69, 70, 68, 70, 72, 70, 69, 67, 65, 64, 62,
                    72, 71, 72, 70, 72, 71, 72, 70, 72, 74, 75, 74, 72, 70, 69, 67,
                    69, 0, 70, 0, 73, 0, 74, 0, 74, 73, 72, 70, 69, 0, 62, 0
                )
                val bass = intArrayOf(
                    50, 0, 45, 0, 50, 0, 45, 0, 50, 0, 45, 0, 53, 0, 52, 0,
                    51, 0, 46, 0, 51, 0, 46, 0, 51, 0, 46, 0, 54, 0, 53, 0,
                    55, 0, 50, 0, 55, 0, 50, 0, 55, 0, 50, 0, 58, 0, 57, 0,
                    57, 0, 52, 0, 57, 0, 52, 0, 50, 0, 49, 0, 48, 0, 45, 0,
                    50, 0, 57, 0, 50, 0, 57, 0, 50, 0, 58, 0, 57, 0, 53, 0,
                    46, 0, 53, 0, 46, 0, 53, 0, 46, 0, 55, 0, 53, 0, 50, 0,
                    48, 0, 55, 0, 48, 0, 55, 0, 48, 0, 57, 0, 55, 0, 52, 0,
                    45, 0, 46, 0, 49, 0, 50, 0, 50, 0, 45, 0, 45, 0, 38, 0
                )
                lead to bass
            }

            // MELODI BARU: Tema Kosmik / Siber / Galaksi (128 langkah ≈ 14.6 saat)
            // Nada A Minor Epik dengan arpeggio bintang & klimaks heroik
            MarioBgmStyle.GALAXY -> {
                val lead = intArrayOf(
                    // Intro arpeggio kosmik berkilau
                    69, 72, 76, 81, 0, 79, 76, 0, 74, 72, 74, 76, 0, 72, 69, 0,
                    69, 72, 76, 81, 0, 83, 84, 0, 83, 79, 76, 79, 0, 76, 0, 0,
                    // Frasa A: Melodi heroik angkasa
                    81, 0, 79, 76, 72, 0, 74, 76, 77, 0, 76, 74, 72, 0, 0, 0,
                    79, 0, 77, 74, 71, 0, 72, 74, 76, 0, 79, 81, 76, 0, 0, 0,
                    // Frasa B: Lonjakan bintang tinggi
                    84, 0, 83, 81, 79, 0, 76, 79, 81, 0, 83, 84, 88, 0, 0, 0,
                    86, 0, 84, 83, 81, 0, 79, 76, 79, 0, 77, 76, 74, 0, 71, 0,
                    // Frasa C: Klimaks & resolusi galaksi
                    81, 76, 72, 76, 81, 0, 83, 0, 84, 79, 76, 79, 84, 0, 86, 0,
                    88, 0, 86, 84, 83, 0, 81, 79, 81, 0, 0, 0, 0, 0, 0, 0
                )
                val bass = intArrayOf(
                    // Bes Intro
                    45, 52, 57, 52, 45, 52, 57, 52, 43, 50, 55, 50, 43, 50, 55, 50,
                    41, 48, 53, 48, 41, 48, 53, 48, 40, 47, 52, 47, 40, 47, 52, 0,
                    // Bes Frasa A
                    45, 0, 57, 0, 45, 0, 52, 0, 41, 0, 53, 0, 41, 0, 48, 0,
                    43, 0, 55, 0, 43, 0, 50, 0, 40, 0, 52, 0, 40, 47, 52, 0,
                    // Bes Frasa B
                    48, 0, 55, 0, 48, 0, 55, 0, 45, 0, 52, 0, 45, 0, 57, 0,
                    50, 0, 57, 0, 50, 0, 53, 0, 43, 0, 50, 0, 43, 47, 55, 0,
                    // Bes Frasa C: Arpeggio klimaks
                    41, 48, 53, 48, 41, 48, 53, 48, 48, 55, 60, 55, 48, 55, 60, 55,
                    40, 47, 52, 47, 43, 50, 55, 50, 45, 0, 52, 0, 45, 0, 0, 0
                )
                lead to bass
            }

            // MELODI BARU: Tema Bos Akhir Dramatik (144 langkah ≈ 15.1 saat)
            // Nada E Minor Harmonik garang & rancak khas Puncak Gunung Berapi, Kayangan & Maharaja Bayang
            MarioBgmStyle.BOSS_FINALE -> {
                val lead = intArrayOf(
                    // Intro amaran bos (E5 - F5 - E5 - D#5 - E5 - G5 - B5)
                    76, 0, 77, 76, 75, 0, 76, 0, 79, 0, 78, 76, 75, 0, 71, 0,
                    76, 0, 77, 76, 79, 0, 81, 0, 83, 0, 81, 79, 78, 0, 0, 0,
                    // Frasa A: Serangan pantas minor garang
                    88, 88, 0, 86, 84, 83, 81, 0, 79, 78, 79, 83, 76, 0, 0, 0,
                    84, 84, 0, 83, 81, 79, 78, 0, 79, 81, 83, 86, 83, 0, 75, 0,
                    // Frasa B: Arpeggio kilat menaik (C -> D -> E -> B7)
                    72, 76, 79, 84, 0, 83, 79, 76, 74, 78, 81, 86, 0, 84, 81, 78,
                    76, 79, 83, 88, 0, 86, 83, 79, 87, 83, 78, 83, 87, 0, 0, 0,
                    // Frasa C: Pertarungan kemuncak oktaf tinggi
                    88, 0, 87, 88, 91, 0, 88, 0, 86, 0, 84, 83, 81, 0, 79, 0,
                    81, 83, 84, 86, 88, 0, 87, 0, 88, 0, 91, 0, 95, 0, 0, 0,
                    // Penutup kemenangan / amaran gema akhir
                    88, 83, 79, 76, 88, 0, 87, 0, 88, 0, 0, 0, 0, 0, 0, 0
                )
                val bass = intArrayOf(
                    // Bes Intro berentak garang
                    40, 40, 52, 40, 47, 40, 52, 40, 40, 40, 52, 40, 47, 0, 39, 0,
                    40, 40, 52, 40, 43, 40, 45, 40, 47, 47, 51, 47, 47, 0, 35, 0,
                    // Bes Frasa A
                    40, 52, 40, 52, 43, 55, 43, 55, 45, 57, 45, 57, 40, 47, 52, 0,
                    48, 60, 48, 60, 45, 57, 45, 57, 47, 54, 59, 54, 47, 0, 39, 0,
                    // Bes Frasa B
                    48, 48, 55, 48, 48, 48, 55, 48, 50, 50, 57, 50, 50, 50, 57, 50,
                    52, 52, 59, 52, 52, 52, 59, 52, 47, 51, 54, 59, 47, 0, 39, 0,
                    // Bes Frasa C (Ostinato pantas)
                    40, 47, 52, 47, 40, 47, 52, 47, 43, 50, 55, 50, 45, 52, 57, 52,
                    48, 55, 60, 55, 47, 54, 59, 54, 40, 47, 52, 55, 59, 0, 47, 0,
                    // Bes Penutup
                    40, 47, 52, 47, 40, 0, 47, 0, 40, 0, 0, 0, 40, 0, 0, 0
                )
                lead to bass
            }

            // MELODI BARU KE-6: Derap Bos Armada / Kubu Omega (144 langkah ≈ 15.4 saat)
            // Nada D Minor berentak derap perang staccato & klimaks bos epik
            MarioBgmStyle.OMEGA_BOSS -> {
                val lead = intArrayOf(
                    // Intro derap armada (D5 - F5 - A5 - Bb5 - A5 - G5 - F5 - E5)
                    74, 0, 74, 74, 77, 0, 81, 0, 82, 0, 81, 79, 77, 0, 76, 0,
                    74, 0, 74, 74, 81, 0, 84, 0, 85, 0, 81, 79, 76, 0, 0, 0,
                    // Frasa A: Serangan kapal perang udara
                    86, 0, 86, 84, 82, 0, 81, 79, 77, 79, 81, 0, 74, 0, 0, 0,
                    82, 0, 82, 81, 79, 0, 77, 76, 77, 79, 81, 82, 81, 0, 76, 0,
                    // Frasa B: Derap kuasa Omega menaik (Bb -> C -> Dm -> A7)
                    70, 74, 77, 82, 0, 81, 77, 74, 72, 76, 79, 84, 0, 82, 79, 76,
                    74, 77, 81, 86, 0, 84, 81, 77, 85, 81, 76, 81, 85, 0, 0, 0,
                    // Frasa C: Klimaks pertempuran teras Omega
                    86, 86, 0, 85, 86, 0, 89, 0, 88, 0, 86, 84, 82, 0, 81, 0,
                    82, 84, 86, 88, 89, 0, 88, 0, 86, 0, 85, 0, 86, 0, 0, 0,
                    // Penutup gema perang
                    86, 81, 77, 74, 86, 0, 85, 0, 86, 0, 0, 0, 0, 0, 0, 0
                )
                val bass = intArrayOf(
                    // Bes derap perang (D2 / A2 / Bb2)
                    38, 38, 50, 38, 45, 38, 50, 38, 46, 46, 58, 46, 45, 0, 40, 0,
                    38, 38, 50, 38, 41, 38, 43, 38, 45, 45, 57, 45, 45, 0, 33, 0,
                    // Bes Frasa A
                    38, 50, 38, 50, 46, 58, 46, 58, 41, 53, 41, 53, 38, 45, 50, 0,
                    43, 55, 43, 55, 48, 60, 48, 60, 45, 52, 57, 52, 45, 0, 37, 0,
                    // Bes Frasa B
                    46, 46, 53, 46, 46, 46, 53, 46, 48, 48, 55, 48, 48, 48, 55, 48,
                    50, 50, 57, 50, 50, 50, 57, 50, 45, 49, 52, 57, 45, 0, 37, 0,
                    // Bes Frasa C (Derap pantas)
                    38, 45, 50, 45, 38, 45, 50, 45, 43, 50, 55, 50, 41, 48, 53, 48,
                    46, 53, 58, 53, 45, 52, 57, 52, 38, 45, 50, 45, 38, 0, 45, 0,
                    // Bes Penutup
                    38, 45, 50, 45, 38, 0, 45, 0, 38, 0, 0, 0, 38, 0, 0, 0
                )
                lead to bass
            }

            // MELODI BARU KE-7: Maharaja Kosmos / World 5 Bos (144 langkah ≈ 15.6 saat)
            // Nada C Minor Dramatik Epik dengan alunan fanfare diraja & arpeggio kosmik
            MarioBgmStyle.COSMIC_EMPEROR -> {
                val lead = intArrayOf(
                    // Intro Fanfare Maharaja Kosmos (C5 - G5 - Ab5 - G5 - F5 - Eb5 - D5 - B4)
                    72, 0, 79, 0, 80, 0, 79, 77, 75, 0, 74, 72, 71, 0, 79, 0,
                    72, 0, 79, 0, 84, 0, 82, 80, 79, 0, 77, 75, 74, 0, 0, 0,
                    // Frasa A: Serangan teras kosmos (C6 - B5 - C6 - Eb6 - D6 - C6 - Bb5 - G5)
                    84, 83, 84, 0, 87, 0, 86, 84, 82, 0, 80, 79, 77, 0, 79, 0,
                    80, 79, 80, 0, 84, 0, 82, 80, 79, 0, 77, 75, 74, 0, 71, 0,
                    // Frasa B: Arpeggio Lohong Hitam menaik (Ab -> Bb -> Cm -> G7)
                    68, 72, 75, 80, 0, 79, 75, 72, 70, 74, 77, 82, 0, 80, 77, 74,
                    72, 75, 79, 84, 0, 82, 79, 75, 83, 79, 74, 79, 83, 0, 0, 0,
                    // Frasa C: Pertarungan Akhir Maharaja Kosmos oktaf tinggi
                    84, 0, 83, 84, 87, 0, 86, 0, 84, 0, 82, 80, 79, 0, 77, 0,
                    80, 82, 84, 86, 87, 0, 86, 0, 84, 0, 83, 0, 84, 0, 0, 0,
                    // Penutup Gema Istana Kosmos
                    84, 79, 75, 72, 84, 0, 83, 0, 84, 0, 0, 0, 0, 0, 0, 0
                )
                val bass = intArrayOf(
                    // Bes Fanfare (C2 / G2 / Ab2)
                    36, 36, 48, 36, 43, 36, 48, 36, 44, 44, 56, 44, 43, 0, 35, 0,
                    36, 36, 48, 36, 39, 36, 41, 36, 43, 43, 55, 43, 43, 0, 31, 0,
                    // Bes Frasa A
                    36, 48, 36, 48, 39, 51, 39, 51, 41, 53, 41, 53, 43, 55, 43, 0,
                    44, 56, 44, 56, 41, 53, 41, 53, 43, 50, 55, 50, 43, 0, 35, 0,
                    // Bes Frasa B
                    44, 44, 51, 44, 44, 44, 51, 44, 46, 46, 53, 46, 46, 46, 53, 46,
                    48, 48, 55, 48, 48, 48, 55, 48, 43, 47, 50, 55, 43, 0, 35, 0,
                    // Bes Frasa C (Ostinato Kosmik)
                    36, 43, 48, 43, 36, 43, 48, 43, 39, 46, 51, 46, 41, 48, 53, 48,
                    44, 51, 56, 51, 43, 50, 55, 50, 36, 43, 48, 43, 36, 0, 43, 0,
                    // Bes Penutup
                    36, 43, 48, 43, 36, 0, 43, 0, 36, 0, 0, 0, 36, 0, 0, 0
                )
                lead to bass
            }

            // MELODI BARU KE-8: Tema Bos Maraton World 6 (144 langkah ≈ 15.0 saat)
            // Nada F# Minor Pantas & Berkuasa khas Arena Mini Boss 6-5 & Big Boss 6-9
            MarioBgmStyle.MARATHON_BOSS -> {
                val lead = intArrayOf(
                    // Intro amaran arena (F#5 - A5 - C#6 - D6 - C#6 - B5 - A5 - G#5)
                    78, 0, 78, 81, 85, 0, 86, 0, 85, 0, 83, 81, 80, 0, 73, 0,
                    78, 0, 78, 81, 85, 0, 88, 0, 90, 0, 88, 86, 85, 0, 0, 0,
                    // Frasa A: Serangan bertalu-talu F# minor
                    90, 90, 0, 88, 86, 85, 83, 0, 81, 80, 81, 85, 78, 0, 0, 0,
                    86, 86, 0, 85, 83, 81, 80, 0, 81, 83, 85, 88, 85, 0, 77, 0,
                    // Frasa B: Arpeggio kilat menaik (D -> E -> F#m -> C#7)
                    74, 78, 81, 86, 0, 85, 81, 78, 76, 80, 83, 88, 0, 86, 83, 80,
                    78, 81, 85, 90, 0, 88, 85, 81, 89, 85, 80, 85, 89, 0, 0, 0,
                    // Frasa C: Pertarungan kemuncak oktaf tinggi
                    90, 0, 89, 90, 93, 0, 90, 0, 88, 0, 86, 85, 83, 0, 81, 0,
                    83, 85, 86, 88, 90, 0, 89, 0, 90, 0, 93, 0, 97, 0, 0, 0,
                    // Penutup gema arena bos
                    90, 85, 81, 78, 90, 0, 89, 0, 90, 0, 0, 0, 0, 0, 0, 0
                )
                val bass = intArrayOf(
                    // Bes Intro berentak perang (F#2 / C#3 / D3)
                    42, 42, 54, 42, 49, 42, 54, 42, 50, 50, 62, 50, 49, 0, 41, 0,
                    42, 42, 54, 42, 45, 42, 47, 42, 49, 49, 61, 49, 49, 0, 37, 0,
                    // Bes Frasa A
                    42, 54, 42, 54, 45, 57, 45, 57, 47, 59, 47, 59, 42, 49, 54, 0,
                    50, 62, 50, 62, 47, 59, 47, 59, 49, 56, 61, 56, 49, 0, 41, 0,
                    // Bes Frasa B
                    50, 50, 57, 50, 50, 50, 57, 50, 52, 52, 59, 52, 52, 52, 59, 52,
                    54, 54, 61, 54, 54, 54, 61, 54, 49, 53, 56, 61, 49, 0, 41, 0,
                    // Bes Frasa C (Ostinato pantas)
                    42, 49, 54, 49, 42, 49, 54, 49, 45, 52, 57, 52, 47, 54, 59, 54,
                    50, 57, 62, 57, 49, 56, 61, 56, 42, 49, 54, 57, 61, 0, 49, 0,
                    // Bes Penutup
                    42, 49, 54, 49, 42, 0, 49, 0, 42, 0, 0, 0, 42, 0, 0, 0
                )
                lead to bass
            }
        }
    }

    // Bunyi ceria khas Cabaran Matematik
    fun playMathCorrect(streak: Int, soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) {
            val pitchBoost = (streak.coerceAtMost(8) - 1) * 45.0
            playPcm(generateChime(listOf(587.33 + pitchBoost, 880.0 + pitchBoost), noteMs = 62, gain = 0.72))
        }
        if (vibrationEnabled) vibrate(16L)
    }

    fun playMathWrong(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateSlideDown(startFreq = 260.0, endFreq = 135.0, durationMs = 190, gain = 0.70))
        if (vibrationEnabled) vibrate(42L)
    }

    fun playMathClaim(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(523.25, 659.25, 783.99, 1046.5, 1318.51), noteMs = 75, gain = 0.82))
        if (vibrationEnabled) vibrate(65L)
    }

    fun playMathFinish(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (soundEnabled) playPcm(generateChime(listOf(523.25, 659.25, 783.99, 1046.5), noteMs = 95, gain = 0.78))
        if (vibrationEnabled) vibrate(80L)
    }

    private fun generateWoodClick(baseFreq: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 55.0)
            val tone = sin(2.0 * PI * baseFreq * t) * 0.65 +
                sin(2.0 * PI * (baseFreq * 2.4) * t) * 0.25 +
                (Random.nextDouble(-1.0, 1.0) * 0.20 * exp(-t * 140.0))
            val sample = (tone * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun generateWhoosh(durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var last = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val env = sin(PI * p)
            val noise = Random.nextDouble(-1.0, 1.0)
            last = last * 0.72 + noise * 0.28
            val sample = (last * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun generateImpact(startFreq: Double, endFreq: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * p
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-p * 6.0)
            val snap = Random.nextDouble(-1.0, 1.0) * exp(-p * 18.0) * 0.65
            val thud = sin(phase) * 0.85
            val sample = ((thud + snap) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun generateLaserCharge(startFreq: Double, endFreq: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * (p * p)
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * p) * 0.9 + 0.1
            val wave = sin(phase) * 0.7 + sin(phase * 2.0) * 0.3
            val sample = (wave * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun generateExplosion(durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        var lowNoise = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = 140.0 * (1.0 - p * 0.75)
            phase += 2.0 * PI * freq / sampleRate
            lowNoise = lowNoise * 0.82 + Random.nextDouble(-1.0, 1.0) * 0.18
            val env = exp(-p * 4.2)
            val mix = sin(phase) * 0.65 + lowNoise * 0.75
            val sample = (mix * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun generateDiceRattle(): ShortArray {
        val durationMs = 240
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val clicks = listOf(0, count / 5, (count * 2) / 5, (count * 3) / 5, (count * 4) / 5)
        for (i in 0 until count) {
            var mix = 0.0
            for (c in clicks) {
                val dt = i - c
                if (dt >= 0) {
                    val t = dt.toDouble() / sampleRate
                    val env = exp(-t * 110.0)
                    mix += (sin(2.0 * PI * 680.0 * t) * 0.4 + Random.nextDouble(-1.0, 1.0) * 0.6) * env
                }
            }
            val sample = (mix * 0.55 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun generateSlideDown(startFreq: Double, endFreq: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * progress
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - progress * 0.7) * exp(-progress * 1.2)
            val sample = (sin(phase) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun generateChime(freqs: List<Double>, noteMs: Int, gain: Double): ShortArray {
        val noteSamples = (sampleRate * noteMs) / 1000
        val out = ShortArray(noteSamples * freqs.size)
        freqs.forEachIndexed { idx, freq ->
            val offset = idx * noteSamples
            for (i in 0 until noteSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 16.0)
                val wave = sin(2.0 * PI * freq * t) * 0.8 + sin(2.0 * PI * (freq * 2.0) * t) * 0.2
                val sample = (wave * env * gain * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                out[offset + i] = sample.toShort()
            }
        }
        return out
    }

    private fun playPcm(samples: ShortArray) {
        scope.launch {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufSize = maxOf(minBuf, samples.size * 2)

                track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val sleepMs = (samples.size * 1000L / sampleRate) + 40L
                Thread.sleep(sleepMs)
            } catch (_: Exception) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate(ms: Long) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(ms)
            }
        } catch (_: Exception) {
        }
    }
}
