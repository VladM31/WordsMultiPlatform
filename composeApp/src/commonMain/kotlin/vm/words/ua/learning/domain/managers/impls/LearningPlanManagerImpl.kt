package vm.words.ua.learning.domain.managers.impls

import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.utils.DeviceTimeZone
import vm.words.ua.learning.domain.managers.LearningPlanManager
import vm.words.ua.learning.domain.models.LearningPlan
import vm.words.ua.learning.domain.models.LearningPlanDetails
import vm.words.ua.learning.domain.models.LearningProgress
import vm.words.ua.learning.net.clients.LearningPlanClient
import vm.words.ua.learning.net.requests.LearningPlanRequest
import vm.words.ua.learning.net.responds.LearningPlanDetailsResponse
import vm.words.ua.learning.net.responds.LearningPlanResponse


class LearningPlanManagerImpl(
    private val userCacheManager: UserCacheManager,
    private val learningPlanClient: LearningPlanClient
) : LearningPlanManager {
    private val token: String
        get() = userCacheManager.token.value

    override suspend fun fetchLearningPlan(): LearningPlan? {
        return try {
            learningPlanClient.getPlan(token)?.toModel()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun fetchLearningPlanDetails(): LearningPlanDetails? {
        val zone = DeviceTimeZone.current()
        return learningPlanClient.getPlanDetails(token, zone.zoneId, zone.utcOffsetMinutes)?.toModel()
    }

    override suspend fun createLearningPlan(learningPlan: LearningPlan): LearningPlan {
        return learningPlanClient.createPlan(token, learningPlan.toRequest()).toModel()
    }

    override suspend fun updateLearningPlan(learningPlan: LearningPlan) {
        learningPlanClient.updatePlan(token, learningPlan.toRequest())
    }

    private fun LearningPlanResponse.toModel(): LearningPlan {
        return LearningPlan(
            wordsPerDay = wordsPerDay,
            nativeLang = nativeLang,
            learningLang = learningLang,
            cefrs = cefrs,
            createdAt = createdAt
        )
    }

    private fun LearningPlanDetailsResponse.toModel(): LearningPlanDetails {
        return LearningPlanDetails(
            plan = LearningPlan(
                wordsPerDay = wordsPerDay,
                nativeLang = nativeLang,
                learningLang = learningLang,
                cefrs = cefrs,
                createdAt = createdAt,
                updatedAt = updatedAt
            ),
            progress = LearningProgress(
                createdTodayByPlan = progress.createdTodayByPlan.toInt(),
                createdTotal = progress.createdTotal.toInt(),
                createdTotalByPlan = progress.createdTotalByPlan.toInt(),
                repeatedNewTodayByPlan = progress.repeatedNewTodayByPlan.toInt(),
                repeatedTotal = progress.repeatedTotal.toInt(),
                repeatedTotalByPlan = progress.repeatedTotalByPlan.toInt()
            ),
            dayStreak = dayStreak,
            completedToday = completedToday
        )
    }

    private fun LearningPlan.toRequest(): LearningPlanRequest {
        val zone = DeviceTimeZone.current()
        return LearningPlanRequest(
            wordsPerDay = wordsPerDay,
            nativeLang = nativeLang,
            learningLang = learningLang,
            cefrs = cefrs,
            zoneId = zone.zoneId,
            utcOffsetMinutes = zone.utcOffsetMinutes
        )
    }
}
