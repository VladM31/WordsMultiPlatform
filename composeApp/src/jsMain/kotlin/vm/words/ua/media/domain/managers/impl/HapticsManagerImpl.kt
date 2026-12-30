package vm.words.ua.media.domain.managers.impl

import vm.words.ua.media.domain.managers.HapticsManager
import vm.words.ua.media.domain.models.enums.HapticEffect
import vm.words.ua.settings.domain.models.enums.VibrationStrength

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
        val pattern = webPattern(effect, strength).toTypedArray()
        try {
            val navigator: dynamic = js("navigator")
            navigator.vibrate(pattern)
        } catch (_: dynamic) {
            // A blocked or failed vibration is not an error for the user
        }
    }

    private fun checkSupported(): Boolean {
        return try {
            js("typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function' && /Android|Mobi/i.test(navigator.userAgent)") as Boolean
        } catch (_: dynamic) {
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
