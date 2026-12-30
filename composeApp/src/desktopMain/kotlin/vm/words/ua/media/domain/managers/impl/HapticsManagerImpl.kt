package vm.words.ua.media.domain.managers.impl

import vm.words.ua.media.domain.managers.HapticsManager
import vm.words.ua.media.domain.models.enums.HapticEffect
import vm.words.ua.settings.domain.models.enums.VibrationStrength

/** Placeholder until the platform vibration is implemented: nothing vibrates and the settings hide it. */
actual class HapticsManagerImpl actual constructor() : HapticsManager {
    override val isSupported: Boolean = false

    override fun perform(effect: HapticEffect, strength: VibrationStrength) = Unit
}
