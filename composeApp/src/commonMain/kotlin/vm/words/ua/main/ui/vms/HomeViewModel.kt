package vm.words.ua.main.ui.vms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.domain.usecases.LogoutUseCase
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.learning.domain.managers.LearningPlanManager
import vm.words.ua.main.ui.actions.HomeAction
import vm.words.ua.main.ui.states.HomeState
import kotlin.time.Duration.Companion.milliseconds

class HomeViewModel(
    private val learningPlanManager: LearningPlanManager,
    private val userCacheManager: UserCacheManager,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val mutableState = MutableStateFlow(initialState())
    val state: StateFlow<HomeState> = mutableState

    init {
        // Do not load while the transition to Home is animating: otherwise the state change
        // (spinner -> plan card) recomposes a heavy screen in the middle of the animation.
        fetch(startDelayMs = NAV_ANIMATION_MS)
    }

    fun sent(action: HomeAction) {
        when (action) {
            is HomeAction.Refresh -> fetch()
            // init does the first load, so only an already loaded Home is refreshed
            is HomeAction.Resume -> if (state.value.isLoaded) fetch()
            is HomeAction.Logout -> requestLogout()
            is HomeAction.ConfirmLogout -> logout()
            is HomeAction.CancelLogout -> mutableState.update { it.copy(unsentResults = null) }
        }
    }

    private fun requestLogout() {
        if (state.value.isLoggingOut) {
            return
        }
        mutableState.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch(Dispatchers.Default) {
            val unsent = logoutUseCase.sendResults()
            if (unsent > 0) {
                mutableState.update { it.copy(isLoggingOut = false, unsentResults = unsent) }
                return@launch
            }
            logoutUseCase.execute()
            mutableState.update { it.copy(isLoggingOut = false) }
        }
    }

    private fun logout() {
        mutableState.update { it.copy(isLoggingOut = true, unsentResults = null) }
        viewModelScope.launch(Dispatchers.Default) {
            logoutUseCase.execute()
            mutableState.update { it.copy(isLoggingOut = false) }
        }
    }

    private fun initialState(): HomeState {
        val user = runCatching { userCacheManager.user }.getOrNull()
        return HomeState(
            firstName = user?.firstName.orEmpty(),
            lastName = user?.lastName.orEmpty()
        )
    }

    private fun fetch(startDelayMs: Long = 0) {
        viewModelScope.launch(Dispatchers.Default) {
            if (startDelayMs > 0) delay(startDelayMs.milliseconds)
            mutableState.value = mutableState.value.copy(isLoading = true, errorMessage = null)
            try {
                val details = learningPlanManager.fetchLearningPlanDetails()
                mutableState.value = mutableState.value.copy(
                    planDetails = details,
                    isLoading = false,
                    isLoaded = true
                )
            } catch (e: Exception) {
                e.printStackTrace()
                mutableState.value = mutableState.value.copy(
                    isLoading = false,
                    errorMessage = ErrorMessage(message = e.message ?: "Failed to load learning plan")
                )
            }
        }
    }
}

private const val NAV_ANIMATION_MS = 350L
