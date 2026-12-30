package vm.words.ua.exercise.domain.models.data

import kotlinx.serialization.Serializable
import vm.words.ua.learning.domain.models.enums.LearningHistoryType
import vm.words.ua.learning.net.responds.LearningPlanResponse

/** The learning plan and the history counts which the start of an exercise reports to the server. */
@Serializable
data class LearningSnapshot(
    val plan: LearningPlanResponse? = null,
    val counts: Map<LearningHistoryType, Int> = emptyMap(),
)
