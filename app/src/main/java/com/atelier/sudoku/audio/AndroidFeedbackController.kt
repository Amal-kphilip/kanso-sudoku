package com.atelier.sudoku.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.atelier.sudoku.R
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

/**
 * Production SoundPool + Vibrator implementation of [FeedbackController].
 *
 * - Respects system ringer mode (`RINGER_MODE_NORMAL` required for audio playback)
 * - Respects live user preference flags ([soundEnabled], [hapticsEnabled])
 * - Applies subtle pitch variation (±2.5%) on repetitive taps to prevent ear fatigue,
 *   and a gentle pentatonic pitch curve on consecutive valid placements.
 */
class AndroidFeedbackController(
    context: Context
) : FeedbackController {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    private val loadedSoundIds = ConcurrentHashMap<Int, Boolean>()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
        .apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    loadedSoundIds[sampleId] = true
                }
            }
        }

    private val tapWoodId: Int = soundPool.load(appContext, R.raw.tap_wood, 1)
    private val pluckMarimbaId: Int = soundPool.load(appContext, R.raw.pluck_marimba, 1)
    private val thudMistakeId: Int = soundPool.load(appContext, R.raw.thud_mistake, 1)
    private val chimeCompleteId: Int = soundPool.load(appContext, R.raw.chime_complete, 1)
    private val tickPaperId: Int = soundPool.load(appContext, R.raw.tick_paper, 1)

    // Pentatonic frequency ratios (C, D, E, G, A, C') for subtle musical streak feedback
    private val pentatonicRates = floatArrayOf(1.00f, 1.06f, 1.122f, 1.189f, 1.26f, 1.335f)

    override fun onCellSelect() {
        val rate = 0.98f + Random.nextFloat() * 0.045f
        playSound(tapWoodId, volume = 0.42f, rate = rate)
        vibrateTick(amplitude = 45, durationMs = 8L)
    }

    override fun onValidPlacement(streakIndex: Int) {
        val scaleStep = streakIndex.coerceIn(0, pentatonicRates.lastIndex)
        val jitter = (Random.nextFloat() - 0.5f) * 0.012f
        val rate = (pentatonicRates[scaleStep] + jitter).coerceIn(0.85f, 1.5f)
        playSound(pluckMarimbaId, volume = 0.68f, rate = rate)
        vibrateClick()
    }

    override fun onMistake() {
        val rate = 0.96f + Random.nextFloat() * 0.05f
        playSound(thudMistakeId, volume = 0.72f, rate = rate)
        vibrateMistakeShake()
    }

    override fun onPencilOrUndo() {
        val rate = 0.96f + Random.nextFloat() * 0.08f
        playSound(tickPaperId, volume = 0.48f, rate = rate)
        vibrateTick(amplitude = 35, durationMs = 6L)
    }

    override fun onUnitComplete() {
        playSound(chimeCompleteId, volume = 0.65f, rate = 1.0f)
        vibrateDoublePulse()
    }

    override fun onPuzzleSolved() {
        playSound(chimeCompleteId, volume = 0.85f, rate = 1.122f) // Warm major-second lift
        vibrateCelebration()
    }

    override fun release() {
        soundPool.release()
    }

    private fun canPlayAudio(): Boolean {
        if (!soundEnabled) return false
        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        return ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    private fun playSound(soundId: Int, volume: Float, rate: Float) {
        if (!canPlayAudio()) return
        if (loadedSoundIds[soundId] == true) {
            soundPool.play(soundId, volume, volume, 1, 0, rate)
        }
    }

    private fun canVibrate(): Boolean {
        return hapticsEnabled && vibrator?.hasVibrator() == true
    }

    private fun vibrateTick(amplitude: Int, durationMs: Long) {
        if (!canVibrate()) return
        val vib = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else {
            vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        }
    }

    private fun vibrateClick() {
        if (!canVibrate()) return
        val vib = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else {
            vib.vibrate(VibrationEffect.createOneShot(14L, 90))
        }
    }

    private fun vibrateMistakeShake() {
        if (!canVibrate()) return
        val vib = vibrator ?: return
        val timings = longArrayOf(0L, 24L, 36L, 28L)
        val amplitudes = intArrayOf(0, 140, 0, 95)
        if (vib.hasAmplitudeControl()) {
            vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            vib.vibrate(VibrationEffect.createWaveform(timings, -1))
        }
    }

    private fun vibrateDoublePulse() {
        if (!canVibrate()) return
        val vib = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK))
        } else {
            vib.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 16L, 45L, 20L), -1))
        }
    }

    private fun vibrateCelebration() {
        if (!canVibrate()) return
        val vib = vibrator ?: return
        val timings = longArrayOf(0L, 18L, 42L, 22L, 48L, 34L)
        val amplitudes = intArrayOf(0, 70, 0, 110, 0, 165)
        if (vib.hasAmplitudeControl()) {
            vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            vib.vibrate(VibrationEffect.createWaveform(timings, -1))
        }
    }
}
