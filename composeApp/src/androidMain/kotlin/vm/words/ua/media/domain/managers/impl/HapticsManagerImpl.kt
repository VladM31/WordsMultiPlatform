package vm.words.ua.media.domain.managers.impl

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import vm.words.ua.media.domain.managers.HapticsManager
import vm.words.ua.media.domain.models.enums.HapticEffect
import vm.words.ua.settings.domain.models.enums.VibrationStrength
import vm.words.ua.utils.storage.AndroidStorageConfig

actual class HapticsManagerImpl actual constructor() : HapticsManager {

    private val vibrator: Vibrator? by lazy { findVibrator() }

    /**
     * Without attributes the system treats the vibration as "unknown" and some firmwares (MIUI on Xiaomi) silently
     * drop it when the touch feedback or the sound mode of the phone is off. The user already allowed vibration in
     * the settings of the app, so it is played as an alarm-like vibration that these filters let through.
     */
    private val vibrationAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    override val isSupported: Boolean
        get() = vibrator?.hasVibrator() == true

    override fun perform(effect: HapticEffect, strength: VibrationStrength) {
        val device = vibrator ?: return
        if (!device.hasVibrator()) {
            return
        }
        val timings = effect.timings(strength)
        try {
            vibrate(device, effect, strength, timings)
        } catch (e: Exception) {
            println("HapticsManager: vibration failed: ${e.message}")
        }
    }

    private fun vibrate(device: Vibrator, effect: HapticEffect, strength: VibrationStrength, timings: LongArray) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            // Before Android 8 only the duration can be set, so the strength changes the length instead
            @Suppress("DEPRECATION")
            device.vibrate(timings, NO_REPEAT, vibrationAttributes)
            return
        }
        // The phone's own tuned effects feel right even on weak motors, where a short custom pulse is barely felt
        val predefined = predefinedEffect(device, effect, strength)
        if (predefined != null) {
            @Suppress("DEPRECATION")
            device.vibrate(predefined, vibrationAttributes)
            return
        }
        // A motor without amplitude control rejects or ignores the amplitudes, so only the timings are sent to it
        val vibration = if (device.hasAmplitudeControl()) {
            VibrationEffect.createWaveform(timings, effect.amplitudes(strength, timings), NO_REPEAT)
        } else {
            VibrationEffect.createWaveform(timings, NO_REPEAT)
        }
        @Suppress("DEPRECATION")
        device.vibrate(vibration, vibrationAttributes)
    }

    /** Only Android 11+ can tell which effects the motor really supports, older versions use the pulses. */
    private fun predefinedEffect(
        device: Vibrator,
        effect: HapticEffect,
        strength: VibrationStrength
    ): VibrationEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return null
        }
        val id = when (effect) {
            HapticEffect.TAP -> when (strength) {
                VibrationStrength.LOW -> VibrationEffect.EFFECT_TICK
                VibrationStrength.MEDIUM -> VibrationEffect.EFFECT_CLICK
                VibrationStrength.HIGH -> VibrationEffect.EFFECT_HEAVY_CLICK
            }

            HapticEffect.SUCCESS -> VibrationEffect.EFFECT_DOUBLE_CLICK
            HapticEffect.ERROR -> VibrationEffect.EFFECT_HEAVY_CLICK
        }
        val isSupported = device.areEffectsSupported(id).firstOrNull() == Vibrator.VIBRATION_EFFECT_SUPPORT_YES
        return if (isSupported) VibrationEffect.createPredefined(id) else null
    }

    private fun findVibrator(): Vibrator? {
        val context = runCatching { AndroidStorageConfig.appContext }.getOrNull() ?: return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            return manager?.defaultVibrator
        }
        @Suppress("DEPRECATION")
        return context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    /** Pauses and pulses in milliseconds, starting with a pause: the first number is the delay. */
    private fun HapticEffect.timings(strength: VibrationStrength): LongArray {
        val pulses = when (this) {
            HapticEffect.TAP -> longArrayOf(0, 60)
            HapticEffect.SUCCESS -> longArrayOf(0, 80, 70, 110)
            HapticEffect.ERROR -> longArrayOf(0, 120, 90, 120, 90, 180)
        }
        val factor = when (strength) {
            VibrationStrength.LOW -> LOW_DURATION_FACTOR
            VibrationStrength.MEDIUM -> MEDIUM_DURATION_FACTOR
            VibrationStrength.HIGH -> HIGH_DURATION_FACTOR
        }
        return LongArray(pulses.size) { index ->
            // Only the pulses (odd positions) get longer or shorter, the pauses keep their length
            if (index % 2 == 1) (pulses[index] * factor).toLong().coerceAtLeast(MIN_PULSE_MS) else pulses[index]
        }
    }

    /** Zero for every pause and the strength amplitude for every pulse. */
    private fun HapticEffect.amplitudes(strength: VibrationStrength, timings: LongArray): IntArray {
        val amplitude = when (strength) {
            VibrationStrength.LOW -> LOW_AMPLITUDE
            VibrationStrength.MEDIUM -> MEDIUM_AMPLITUDE
            VibrationStrength.HIGH -> HIGH_AMPLITUDE
        }
        return IntArray(timings.size) { index -> if (index % 2 == 1) amplitude else 0 }
    }

    private companion object {
        const val NO_REPEAT = -1
        const val MIN_PULSE_MS = 30L
        const val LOW_DURATION_FACTOR = 0.8f
        const val MEDIUM_DURATION_FACTOR = 1f
        const val HIGH_DURATION_FACTOR = 1.4f
        const val LOW_AMPLITUDE = 70
        const val MEDIUM_AMPLITUDE = 150
        const val HIGH_AMPLITUDE = 255
    }
}
