package vm.words.ua.learning.ui.states

import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.core.ui.states.ErrorableState
import vm.words.ua.learning.domain.models.LearningPlan
import vm.words.ua.learning.domain.models.LearningPlanDetails
import vm.words.ua.learning.domain.models.enums.PlanStatus

data class LearningPlanState(
    /** [PlanStatus.CREATE] пока плана нет, [PlanStatus.EDIT] когда план уже создан */
    val type: PlanStatus = PlanStatus.UNDEFINED,
    /** Загруженный план с прогрессом, `null` если плана ещё нет */
    val details: LearningPlanDetails? = null,
    /** Данные формы создания/редактирования; не `null` пока открыта форма */
    val detailsState: DetailsState? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    override val errorMessage: ErrorMessage? = null
) : ErrorableState {

    val learningPlan: LearningPlan? get() = details?.plan

    data class DetailsState(
        val wordsPerDay: Int,
        val nativeLang: Language,
        val learningLang: Language,
        val cefrs: Set<CEFR>
    )
}
