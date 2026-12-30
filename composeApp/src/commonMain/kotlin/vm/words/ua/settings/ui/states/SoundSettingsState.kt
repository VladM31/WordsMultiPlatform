package vm.words.ua.settings.ui.states

import vm.words.ua.settings.domain.models.FeedbackSettings

data class SoundSettingsState(
    val settings: FeedbackSettings = FeedbackSettings(),
    val isHapticsSupported: Boolean = false,
)
