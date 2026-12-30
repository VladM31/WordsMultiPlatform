package vm.words.ua.media.domain.managers.impl

import vm.words.ua.media.domain.managers.HapticFeedbackManager
import vm.words.ua.media.domain.managers.HapticsManager
import vm.words.ua.media.domain.models.enums.HapticEvent
import vm.words.ua.media.domain.models.enums.HapticScope
import vm.words.ua.settings.domain.managers.FeedbackSettingsManager

class HapticFeedbackManagerImpl(
    private val hapticsManager: HapticsManager,
    private val feedbackSettingsManager: FeedbackSettingsManager,
) : HapticFeedbackManager {

    override fun perform(event: HapticEvent) {
        val settings = feedbackSettingsManager.settings.value
        if (!hapticsManager.isSupported || !settings.isVibrationEnabled) {
            return
        }
        val isScopeEnabled = when (event.scope) {
            HapticScope.INTERFACE -> settings.isInterfaceVibrationEnabled
            HapticScope.EXERCISE -> settings.isExerciseVibrationEnabled
        }
        if (!isScopeEnabled) {
            return
        }
        hapticsManager.perform(event.effect, settings.vibrationStrength)
    }
}
