package vm.words.ua.settings.ui.actions

import vm.words.ua.settings.domain.models.enums.VibrationStrength

sealed interface SoundSettingsAction {
    data class SetVibrationEnabled(val value: Boolean) : SoundSettingsAction
    data class SetInterfaceVibrationEnabled(val value: Boolean) : SoundSettingsAction
    data class SetExerciseVibrationEnabled(val value: Boolean) : SoundSettingsAction
    data class SetVibrationStrength(val value: VibrationStrength) : SoundSettingsAction
    data class SetWordVolume(val value: Int) : SoundSettingsAction
    data class SetExerciseVolume(val value: Int) : SoundSettingsAction
    data object TestVibration : SoundSettingsAction
}
