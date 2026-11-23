package vm.words.ua.learning.domain.models

import kotlinx.datetime.Instant
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language

data class LearningPlan(
    val wordsPerDay: Int,
    val nativeLang: Language,
    val learningLang: Language,
    val cefrs: Set<CEFR>,
    val createdAt: Instant,
    val updatedAt: Instant? = null
)

data class LearningProgress(
    val createdTodayByPlan: Int = 0,
    val createdTotal: Int = 0,
    val createdTotalByPlan: Int = 0,
    val repeatedNewTodayByPlan: Int = 0,
    val repeatedTotal: Int = 0,
    val repeatedTotalByPlan: Int = 0
) {
    /** Слов, которые сегодня и добавлены, и повторены */
    val learnedToday: Int get() = minOf(createdTodayByPlan, repeatedNewTodayByPlan)
}

data class LearningPlanDetails(
    val plan: LearningPlan,
    val progress: LearningProgress,
    val dayStreak: Int,
    val completedToday: Boolean
)
