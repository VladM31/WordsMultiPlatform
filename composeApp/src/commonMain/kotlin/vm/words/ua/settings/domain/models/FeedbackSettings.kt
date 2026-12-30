package vm.words.ua.settings.domain.models

import vm.words.ua.settings.domain.models.enums.VibrationStrength

/** Vibration and volume preferences of the user, shared by every screen of the app. */
data class FeedbackSettings(
    val isVibrationEnabled: Boolean = false,
    val isInterfaceVibrationEnabled: Boolean = true,
    val isExerciseVibrationEnabled: Boolean = true,
    val vibrationStrength: VibrationStrength = VibrationStrength.MEDIUM,
    val wordVolumePercent: Int = MAX_VOLUME_PERCENT,
    val exerciseVolumePercent: Int = MAX_VOLUME_PERCENT,
) {
    companion object {
        const val MIN_VOLUME_PERCENT = 0
        const val MAX_VOLUME_PERCENT = 100
    }
}
