package vm.words.ua.media.domain.managers.impl

import platform.UIKit.*
import platform.UIKit.UIUserInterfaceIdiomPhone
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import vm.words.ua.media.domain.managers.HapticsManager
import vm.words.ua.media.domain.models.enums.HapticEffect
import vm.words.ua.settings.domain.models.enums.VibrationStrength

/**
 * Taptic Engine feedback. Only iPhone has it, an iPad has no vibration at all.
 * The system fixes the pattern of success and error, so the strength changes only the tap.
 */
actual class HapticsManagerImpl actual constructor() : HapticsManager {

    override val isSupported: Boolean
        get() = UIDevice.currentDevice.userInterfaceIdiom == UIUserInterfaceIdiomPhone

    override fun perform(effect: HapticEffect, strength: VibrationStrength) {
        if (!isSupported) {
            return
        }
        // UIKit feedback generators must be used on the main thread
        dispatch_async(dispatch_get_main_queue()) {
            when (effect) {
                HapticEffect.TAP -> impact(strength)
                HapticEffect.SUCCESS -> notify(UINotificationFeedbackType.UINotificationFeedbackTypeSuccess)
                HapticEffect.ERROR -> notify(UINotificationFeedbackType.UINotificationFeedbackTypeError)
            }
        }
    }

    private fun impact(strength: VibrationStrength) {
        val style = when (strength) {
            VibrationStrength.LOW -> UIImpactFeedbackStyle.UIImpactFeedbackStyleLight
            VibrationStrength.MEDIUM -> UIImpactFeedbackStyle.UIImpactFeedbackStyleMedium
            VibrationStrength.HIGH -> UIImpactFeedbackStyle.UIImpactFeedbackStyleHeavy
        }
        UIImpactFeedbackGenerator(style = style).impactOccurred()
    }

    private fun notify(type: UINotificationFeedbackType) {
        UINotificationFeedbackGenerator().notificationOccurred(type)
    }
}
