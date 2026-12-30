package vm.words.ua.learning.domain.managers

import vm.words.ua.core.domain.models.PagedModels
import vm.words.ua.learning.domain.models.LearningHistory
import vm.words.ua.learning.domain.models.LearningHistoryFilter
import vm.words.ua.learning.domain.models.StatisticsLearningHistory
import vm.words.ua.learning.domain.models.StatisticsLearningHistoryFilter

interface LearningHistoryManager {

    suspend fun getLearningHistory(filter: LearningHistoryFilter): PagedModels<LearningHistory>

    suspend fun getLearningHistoryStatistic(filter: StatisticsLearningHistoryFilter): PagedModels<StatisticsLearningHistory>
}