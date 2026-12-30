package vm.words.ua.media.domain.managers.impl

import vm.words.ua.media.domain.managers.HapticsManager
import vm.words.ua.media.domain.models.enums.HapticEffect
import vm.words.ua.settings.domain.models.enums.VibrationStrength

@JsFun(
    "() => typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function' " +
            "&& /Android|Mobi/i.test(navigator.userAgent)"
)
private external fun isVibrationAvailable(): Boolean

/** [pattern] is a comma separated list of pulse and pause lengths in milliseconds. */
@JsFun("(pattern) => navigator.vibrate(pattern.split(',').map(Number))")
private external fun vibrate(pattern: String): Boolean

/**
 * Web vibration through `navigator.vibrate`: it exists on Chrome and Firefox for Android only, a browser
 * on a desktop or an iPhone has none. The browser may also ignore a call that is not a reaction to a tap.
 * The amplitude cannot be set, so the strength changes the length of the pulses.
 */
actual class HapticsManagerImpl actual constructor() : HapticsManager {

    override val isSupported: Boolean = checkSupported()

    override fun perform(effect: HapticEffect, strength: VibrationStrength) {
        if (!isSupported) {
            return
        }
        try {
            vibrate(webPattern(effect, strength).joinToString(","))
        } catch (_: Throwable) {
            // A blocked or failed vibration is not an error for the user
        }
    }

    private fun checkSupported(): Boolean {
        return try {
            isVibrationAvailable()
        } catch (_: Throwable) {
            false
        }
    }
}

/** Pulse and pause lengths in milliseconds, starting with a pulse as `navigator.vibrate` expects. */
private fun webPattern(effect: HapticEffect, strength: VibrationStrength): List<Int> {
    val pattern = when (effect) {
        HapticEffect.TAP -> listOf(15)
        HapticEffect.SUCCESS -> listOf(20, 50, 30)
        HapticEffect.ERROR -> listOf(40, 60, 40, 60, 60)
    }
    val factor = when (strength) {
        VibrationStrength.LOW -> 0.7f
        VibrationStrength.MEDIUM -> 1f
        VibrationStrength.HIGH -> 1.4f
    }
    // Only the pulses (even positions) get longer or shorter, the pauses keep their length
    return pattern.mapIndexed { index, value ->
        if (index % 2 == 0) (value * factor).toInt().coerceAtLeast(10) else value
    }
}
