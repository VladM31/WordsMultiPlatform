package vm.words.ua.learning.ui.vms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.learning.domain.managers.LearningPlanManager
import vm.words.ua.learning.domain.models.LearningPlan
import vm.words.ua.learning.domain.models.enums.PlanStatus
import vm.words.ua.learning.ui.actions.LearningPlanAction
import vm.words.ua.learning.ui.states.LearningPlanState

class LearningPlanViewModel(
    private val learningPlanManager: LearningPlanManager
) : ViewModel() {

    private val mutableState = MutableStateFlow(LearningPlanState())
    val state: StateFlow<LearningPlanState> = mutableState

    init {
        fetch()
    }

    fun sent(action: LearningPlanAction) {
        when (action) {
            is LearningPlanAction.ClearDetailsState -> {
                mutableState.update {
                    it.copy(detailsState = null)
                }
            }

            is LearningPlanAction.ReFetchPlan -> fetch()
            is LearningPlanAction.ModifyPlan -> handleModifyPlan()
            is LearningPlanAction.UpdateLearningLang -> {
                mutableState.update {
                    val detailsState = it.detailsState ?: return@update it
                    it.copy(
                        detailsState = detailsState.copy(learningLang = action.learningLang)
                    )
                }
            }

            is LearningPlanAction.UpdateNativeLang -> {
                mutableState.update {
                    val detailsState = it.detailsState ?: return@update it
                    it.copy(
                        detailsState = detailsState.copy(nativeLang = action.nativeLang)
                    )
                }
            }

            is LearningPlanAction.ToggleCefr -> {
                mutableState.update {
                    val detailsState = it.detailsState ?: return@update it
                    val cefrs = detailsState.cefrs
                    val newCefrs = if (cefrs.contains(action.cefr)) {
                        // должен остаться хотя бы один уровень
                        if (cefrs.size == 1) cefrs else cefrs - action.cefr
                    } else {
                        cefrs + action.cefr
                    }
                    it.copy(detailsState = detailsState.copy(cefrs = newCefrs))
                }
            }

            is LearningPlanAction.IncreaseWordsPerDay -> {
                mutableState.update {
                    val detailsState = it.detailsState ?: return@update it
                    val newWordsPerDay = (detailsState.wordsPerDay + 1).coerceAtMost(100)
                    it.copy(
                        detailsState = detailsState.copy(wordsPerDay = newWordsPerDay)
                    )
                }
            }

            is LearningPlanAction.DecreaseWordsPerDay -> {
                mutableState.update {
                    val detailsState = it.detailsState ?: return@update it
                    val newWordsPerDay = (detailsState.wordsPerDay - 1).coerceAtLeast(1)
                    it.copy(
                        detailsState = detailsState.copy(wordsPerDay = newWordsPerDay)
                    )
                }
            }

            is LearningPlanAction.SubmitPlan -> handleSubmitPlan()
        }
    }

    private fun handleSubmitPlan() {
        val details = state.value.detailsState ?: return

        val newPlan = LearningPlan(
            wordsPerDay = details.wordsPerDay,
            nativeLang = details.nativeLang,
            learningLang = details.learningLang,
            cefrs = details.cefrs,
            createdAt = Clock.System.now()
        )

        viewModelScope.launch(Dispatchers.Default) {
            try {
                if (state.value.type == PlanStatus.CREATE) {
                    learningPlanManager.createLearningPlan(newPlan)
                } else if (state.value.type == PlanStatus.EDIT) {
                    learningPlanManager.updateLearningPlan(newPlan)
                }
                fetch()
            } catch (e: Exception) {
                e.printStackTrace()
                mutableState.value = mutableState.value.copy(
                    errorMessage = ErrorMessage(message = e.message.orEmpty()),
                    isLoading = false,
                    detailsState = null
                )
            }
        }

    }

    private fun handleModifyPlan() {
        val plan = state.value.learningPlan
        val detailsState = LearningPlanState.DetailsState(
            nativeLang = plan?.nativeLang ?: Language.UKRAINIAN,
            learningLang = plan?.learningLang ?: Language.ENGLISH,
            cefrs = plan?.cefrs?.takeIf { it.isNotEmpty() } ?: setOf(CEFR.A1),
            wordsPerDay = plan?.wordsPerDay ?: 1
        )

        mutableState.update {
            it.copy(detailsState = detailsState)
        }
    }

    private fun fetch() {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val details = learningPlanManager.fetchLearningPlanDetails()
                if (details == null) {
                    mutableState.value = mutableState.value.copy(
                        type = PlanStatus.CREATE,
                        learningPlan = null,
                        isLoading = false,
                        detailsState = null
                    )
                    return@launch
                }

                mutableState.value = state.value.copy(
                    type = PlanStatus.EDIT,
                    learningPlan = details.plan,
                    learnedWordsToDay = details.progress.learnedToday,
                    addedWords = details.progress.createdTotalByPlan,
                    learnedWords = details.progress.repeatedTotalByPlan,
                    dayStreak = details.dayStreak,
                    isLoading = false,
                    detailsState = null
                )
            } catch (e: Exception) {
                mutableState.value =
                    mutableState.value.copy(
                        errorMessage = ErrorMessage(message = e.message.orEmpty()),
                        isLoading = false
                    )
            }
        }
    }
}
