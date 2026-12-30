package vm.words.ua.exercise.domain.managers.impls

import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.utils.DeviceTimeZone
import vm.words.ua.exercise.domain.managers.LearningSnapshotStore
import vm.words.ua.exercise.domain.models.data.LearningSnapshot
import vm.words.ua.learning.domain.models.enums.LearningHistoryType
import vm.words.ua.learning.net.clients.LearningPlanClient
import vm.words.ua.learning.net.responds.LearningPlanDetailsResponse
import vm.words.ua.learning.net.responds.LearningPlanResponse
import kotlin.coroutines.cancellation.CancellationException

/** Takes the plan and its progress from the server, and from the last saved copy when it does not answer. */
class LearningSnapshotProvider(
    private val learningPlanClient: LearningPlanClient,
    private val userCacheManager: UserCacheManager,
    private val store: LearningSnapshotStore,
) {

    /** Also refreshes the saved copy. It never throws, apart from a cancellation. */
    suspend fun load(): LearningSnapshot {
        val userId = runCatching { userCacheManager.user.id }.getOrNull() ?: return LearningSnapshot()
        val saved = store.find(userId) ?: LearningSnapshot()
        // The client answers null for a broken answer too, so a saved copy is not dropped by it
        val snapshot = fetch()?.toSnapshot() ?: saved
        if (snapshot != saved) {
            store.save(userId, snapshot)
        }
        return snapshot
    }

    private suspend fun fetch(): LearningPlanDetailsResponse? {
        return try {
            val zone = DeviceTimeZone.current()
            learningPlanClient.getPlanDetails(userCacheManager.token.value, zone.zoneId, zone.utcOffsetMinutes)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun LearningPlanDetailsResponse.toSnapshot() = LearningSnapshot(
        plan = LearningPlanResponse(
            wordsPerDay = wordsPerDay,
            nativeLang = nativeLang,
            learningLang = learningLang,
            cefrs = cefrs,
            createdAt = createdAt,
            updatedAt = updatedAt,
        ),
        counts = mapOf(
            LearningHistoryType.CREATE to progress.createdTotal.toInt(),
            LearningHistoryType.UPDATE to progress.repeatedTotal.toInt(),
        ),
    )
}
