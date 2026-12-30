package vm.words.ua.settings.domain.managers

import kotlinx.coroutines.flow.StateFlow
import vm.words.ua.settings.domain.models.FeedbackSettings

interface FeedbackSettingsManager {

    val settings: StateFlow<FeedbackSettings>

    /** Applies [transform] to the current settings and saves the result. */
    fun update(transform: (FeedbackSettings) -> FeedbackSettings)
}
