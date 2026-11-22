package vm.words.ua.learning.domain.managers

import vm.words.ua.learning.domain.models.LearningPlan
import vm.words.ua.learning.domain.models.LearningPlanDetails

interface LearningPlanManager {

    suspend fun fetchLearningPlan(): LearningPlan?

    /** План вместе с прогрессом за сегодня и серией дней, `null` если плана нет */
    suspend fun fetchLearningPlanDetails(): LearningPlanDetails?

    suspend fun createLearningPlan(learningPlan: LearningPlan): LearningPlan

    suspend fun updateLearningPlan(learningPlan: LearningPlan)
}
