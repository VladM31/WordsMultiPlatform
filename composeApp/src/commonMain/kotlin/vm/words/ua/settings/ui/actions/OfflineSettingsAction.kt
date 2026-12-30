package vm.words.ua.settings.ui.actions

sealed interface OfflineSettingsAction {
    /** The screen is shown, the numbers on it may be outdated. */
    data object Resume : OfflineSettingsAction
    data class SetPinnedLimit(val value: Int?) : OfflineSettingsAction
    data class SetOtherLimit(val value: Int) : OfflineSettingsAction
    data class SetMediaDays(val value: Int?) : OfflineSettingsAction
    data object SyncNow : OfflineSettingsAction
    data object Clear : OfflineSettingsAction
    data object DismissErrorMessage : OfflineSettingsAction
}
