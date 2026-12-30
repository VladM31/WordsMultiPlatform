package vm.words.ua.settings.domain.managers

import kotlinx.coroutines.flow.StateFlow
import vm.words.ua.settings.domain.models.OfflineSettings

interface OfflineSettingsManager {

    val settings: StateFlow<OfflineSettings>

    /** Applies [transform] to the current settings and saves the result. */
    fun update(transform: (OfflineSettings) -> OfflineSettings)
}
