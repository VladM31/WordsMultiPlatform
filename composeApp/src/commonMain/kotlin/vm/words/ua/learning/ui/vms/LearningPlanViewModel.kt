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
                    val newWordsPerDay = (detailsState.wordsPerDay + 1).coerceAtMost(MAX_WORDS_PER_DAY)
                    it.copy(
                        detailsState = detailsState.copy(wordsPerDay = newWordsPerDay)
                    )
                }
            }

            is LearningPlanAction.SetWordsPerDay -> {
                mutableState.update {
                    val detailsState = it.detailsState ?: return@update it
                    it.copy(
                        detailsState = detailsState.copy(
                            wordsPerDay = action.count.coerceIn(1, MAX_WORDS_PER_DAY)
                        )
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
        val current = state.value
        val form = current.detailsState ?: return
        if (current.isSaving) return

        val newPlan = LearningPlan(
            wordsPerDay = form.wordsPerDay,
            nativeLang = form.nativeLang,
            learningLang = form.learningLang,
            cefrs = form.cefrs,
            createdAt = Clock.System.now()
        )

        mutableState.update { it.copy(isSaving = true) }
        viewModelScope.launch(Dispatchers.Default) {
            try {
                if (current.type == PlanStatus.EDIT) {
                    learningPlanManager.updateLearningPlan(newPlan)
                } else {
                    learningPlanManager.createLearningPlan(newPlan)
                }
                // fetch закрывает форму и показывает обновлённый план
                fetch()
            } catch (e: Exception) {
                e.printStackTrace()
                // форма остаётся открытой, чтобы пользователь не потерял введённое
                mutableState.update {
                    it.copy(
                        errorMessage = ErrorMessage(message = e.message.orEmpty()),
                        isSaving = false
                    )
                }
            }
        }
    }

    private fun handleModifyPlan() {
        mutableState.update { it.copy(detailsState = formFor(it.learningPlan)) }
    }

    /** Форма для существующего плана или значения по умолчанию для нового. */
    private fun formFor(plan: LearningPlan?) = LearningPlanState.DetailsState(
        nativeLang = plan?.nativeLang ?: Language.UKRAINIAN,
        learningLang = plan?.learningLang ?: Language.ENGLISH,
        cefrs = plan?.cefrs?.takeIf { it.isNotEmpty() } ?: setOf(CEFR.A1),
        wordsPerDay = plan?.wordsPerDay ?: DEFAULT_WORDS_PER_DAY
    )

    private fun fetch() {
        viewModelScope.launch(Dispatchers.Default) {
            // спиннер только когда на экране ещё ничего нет
            mutableState.update {
                if (it.details == null && it.detailsState == null) it.copy(isLoading = true) else it
            }
            try {
                val details = learningPlanManager.fetchLearningPlanDetails()
                mutableState.update {
                    if (details == null) {
                        // плана нет: сразу открываем форму создания
                        it.copy(
                            type = PlanStatus.CREATE,
                            details = null,
                            detailsState = it.detailsState ?: formFor(null),
                            isLoading = false,
                            isSaving = false
                        )
                    } else {
                        it.copy(
                            type = PlanStatus.EDIT,
                            details = details,
                            detailsState = null,
                            isLoading = false,
                            isSaving = false
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                mutableState.update {
                    it.copy(
                        errorMessage = ErrorMessage(message = e.message.orEmpty()),
                        isLoading = false,
                        isSaving = false
                    )
                }
            }
        }
    }

    private companion object {
        const val DEFAULT_WORDS_PER_DAY = 3
        const val MAX_WORDS_PER_DAY = 100
    }
}
