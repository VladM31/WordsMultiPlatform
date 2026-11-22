package vm.words.ua.learning.net.responds

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language

@Serializable
data class LearningPlanResponse(
    val wordsPerDay: Int,
    val nativeLang: Language,
    val learningLang: Language,
    val cefrs: Set<CEFR> = emptySet(),
    val createdAt: Instant,
    val updatedAt: Instant
)

@Serializable
data class LearningProgressResponse(
    val createdTodayByPlan: Long = 0,
    val createdTotal: Long = 0,
    val createdTotalByPlan: Long = 0,
    val repeatedNewTodayByPlan: Long = 0,
    val repeatedTotal: Long = 0,
    val repeatedTotalByPlan: Long = 0
)

@Serializable
data class LearningPlanDetailsResponse(
    val wordsPerDay: Int,
    val nativeLang: Language,
    val learningLang: Language,
    val cefrs: Set<CEFR> = emptySet(),
    val createdAt: Instant,
    val updatedAt: Instant,
    val progress: LearningProgressResponse = LearningProgressResponse(),
    val dayStreak: Int = 0,
    val completedToday: Boolean = false
)
