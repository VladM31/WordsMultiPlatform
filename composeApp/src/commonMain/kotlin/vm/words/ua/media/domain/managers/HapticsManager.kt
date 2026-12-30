package vm.words.ua.media.domain.managers

import vm.words.ua.media.domain.models.enums.HapticEffect
import vm.words.ua.settings.domain.models.enums.VibrationStrength

/** The vibration of the device itself: no settings are checked here, see [HapticFeedbackManager]. */
interface HapticsManager {

    /** False when the platform has no vibration: the settings hide everything about it then. */
    val isSupported: Boolean

    fun perform(effect: HapticEffect, strength: VibrationStrength)
}
