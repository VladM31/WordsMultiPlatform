package vm.words.ua.settings.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.exercise.domain.managers.impls.ExerciseOutboxSync
import vm.words.ua.media.domain.managers.impl.MediaCacheCleaner
import vm.words.ua.playlist.domain.managers.OfflinePlayLists
import vm.words.ua.playlist.domain.usecases.SyncOfflinePlayListsUseCase
import vm.words.ua.settings.domain.managers.OfflineSettingsManager
import vm.words.ua.settings.domain.models.OfflineSettings
import vm.words.ua.settings.ui.actions.OfflineSettingsAction
import vm.words.ua.settings.ui.states.OfflineSettingsState

class OfflineSettingsViewModel(
    private val settingsManager: OfflineSettingsManager,
    private val offlinePlayLists: OfflinePlayLists,
    private val mediaCacheCleaner: MediaCacheCleaner,
    private val syncOfflinePlayLists: SyncOfflinePlayListsUseCase,
    private val exerciseOutboxSync: ExerciseOutboxSync,
) : ViewModel() {

    private val mutableState = MutableStateFlow(OfflineSettingsState(settings = settingsManager.settings.value))
    val state: StateFlow<OfflineSettingsState> = mutableState

    fun sent(action: OfflineSettingsAction) {
        when (action) {
            is OfflineSettingsAction.Resume -> launchAndRefresh("Failed to read offline data") {}
            is OfflineSettingsAction.SetPinnedLimit -> updateSettings { it.copy(pinnedLimit = action.value) }
            is OfflineSettingsAction.SetOtherLimit -> updateSettings { it.copy(otherLimit = action.value) }
            is OfflineSettingsAction.SetMediaDays -> updateSettings { it.copy(mediaDays = action.value) }
            is OfflineSettingsAction.SyncNow -> syncNow()
            is OfflineSettingsAction.Clear -> clear()
            is OfflineSettingsAction.DismissErrorMessage -> mutableState.update { it.copy(errorMessage = null) }
        }
    }

    /** A new limit takes effect at once, not at the next opening of a playlist. */
    private fun updateSettings(transform: (OfflineSettings) -> OfflineSettings) {
        settingsManager.update(transform)
        mutableState.update { it.copy(settings = settingsManager.settings.value) }
        launchAndRefresh("Failed to apply the settings") {
            offlinePlayLists.applyLimits()
            mediaCacheCleaner.clean()
        }
    }

    private fun syncNow() {
        if (state.value.isBusy) {
            return
        }
        mutableState.update { it.copy(isSyncing = true) }
        launchAndRefresh("Failed to synchronize, check the connection") {
            try {
                exerciseOutboxSync.sync()
                syncOfflinePlayLists.execute()
            } finally {
                mutableState.update { it.copy(isSyncing = false) }
            }
        }
    }

    private fun clear() {
        if (state.value.isBusy) {
            return
        }
        mutableState.update { it.copy(isClearing = true) }
        launchAndRefresh("Failed to clear offline data") {
            try {
                offlinePlayLists.clear()
            } finally {
                mutableState.update { it.copy(isClearing = false) }
            }
        }
    }

    /** Runs [work], then shows the numbers it may have changed. */
    private fun launchAndRefresh(failureMessage: String, work: suspend () -> Unit) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                work()
                val usage = offlinePlayLists.usage()
                val unsentCount = exerciseOutboxSync.unsentCount()
                mutableState.update { it.copy(usage = usage, unsentCount = unsentCount) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                mutableState.update { it.copy(errorMessage = ErrorMessage(failureMessage)) }
            }
        }
    }
}
