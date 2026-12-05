package com.muzrc.caturmy.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class ChessSoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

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
