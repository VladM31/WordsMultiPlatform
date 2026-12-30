package vm.words.ua.settings.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vm.words.ua.media.domain.managers.HapticsManager
import vm.words.ua.media.domain.models.enums.HapticEffect
import vm.words.ua.settings.domain.managers.FeedbackSettingsManager
import vm.words.ua.settings.ui.actions.SoundSettingsAction
import vm.words.ua.settings.ui.states.SoundSettingsState

class SoundSettingsViewModel(
    private val feedbackSettingsManager: FeedbackSettingsManager,
    private val hapticsManager: HapticsManager,
) : ViewModel() {

    private val mutableState = MutableStateFlow(
        SoundSettingsState(
            settings = feedbackSettingsManager.settings.value,
            isHapticsSupported = hapticsManager.isSupported
        )
    )
    val state: StateFlow<SoundSettingsState> = mutableState

    init {
        observeSettings()
    }

    fun sent(action: SoundSettingsAction) {
        when (action) {
            is SoundSettingsAction.SetVibrationEnabled ->
                feedbackSettingsManager.update { it.copy(isVibrationEnabled = action.value) }

            is SoundSettingsAction.SetInterfaceVibrationEnabled ->
                feedbackSettingsManager.update { it.copy(isInterfaceVibrationEnabled = action.value) }

            is SoundSettingsAction.SetExerciseVibrationEnabled ->
                feedbackSettingsManager.update { it.copy(isExerciseVibrationEnabled = action.value) }

            is SoundSettingsAction.SetVibrationStrength ->
                feedbackSettingsManager.update { it.copy(vibrationStrength = action.value) }

            is SoundSettingsAction.SetWordVolume ->
                feedbackSettingsManager.update { it.copy(wordVolumePercent = action.value) }

            is SoundSettingsAction.SetExerciseVolume ->
                feedbackSettingsManager.update { it.copy(exerciseVolumePercent = action.value) }

            is SoundSettingsAction.TestVibration -> testVibration()
        }
    }

    /** The test ignores the interface and exercise switches: it only shows how the chosen strength feels. */
    private fun testVibration() {
        hapticsManager.perform(HapticEffect.SUCCESS, state.value.settings.vibrationStrength)
    }

    private fun observeSettings() {
        viewModelScope.launch {
            feedbackSettingsManager.settings.collect { settings ->
                mutableState.update { it.copy(settings = settings) }
            }
        }
    }
}
