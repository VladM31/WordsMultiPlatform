package vm.words.ua.settings.ui.states

import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.core.ui.states.ErrorableState
import vm.words.ua.playlist.domain.models.OfflineUsage
import vm.words.ua.settings.domain.models.OfflineSettings

data class OfflineSettingsState(
    val settings: OfflineSettings = OfflineSettings(),
    val usage: OfflineUsage = OfflineUsage(),
    /** Results of the exercises that are not on the server yet. */
    val unsentCount: Int = 0,
    val isSyncing: Boolean = false,
    val isClearing: Boolean = false,
    override val errorMessage: ErrorMessage? = null,
) : ErrorableState {
    val isBusy: Boolean get() = isSyncing || isClearing
}
