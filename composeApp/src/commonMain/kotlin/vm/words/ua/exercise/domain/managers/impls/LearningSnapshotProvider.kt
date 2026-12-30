package vm.words.ua.exercise.domain.managers.impls

import kotlin.coroutines.cancellation.CancellationException
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.exercise.domain.managers.LearningSnapshotStore
import vm.words.ua.exercise.domain.models.data.LearningSnapshot
import vm.words.ua.learning.net.clients.LearningHistoryClient
import vm.words.ua.learning.net.clients.LearningPlanClient

/** Takes the plan and the counts from the server, and from the last saved copy when it does not answer. */
class LearningSnapshotProvider(
    private val learningPlanClient: LearningPlanClient,
    private val learningHistoryClient: LearningHistoryClient,
    private val userCacheManager: UserCacheManager,
    private val store: LearningSnapshotStore,
) {

    /** Also refreshes the saved copy. It never throws, apart from a cancellation. */
    suspend fun load(): LearningSnapshot {
        val userId = runCatching { userCacheManager.user.id }.getOrNull() ?: return LearningSnapshot()
        val saved = store.find(userId) ?: LearningSnapshot()
        val token = userCacheManager.token.value
        val snapshot = LearningSnapshot(
            // The client answers null for a broken answer too, so a saved plan is not dropped by it
            plan = request { learningPlanClient.getPlan(token) } ?: saved.plan,
            counts = request {
                learningHistoryClient.getCount(token).content.associate { it.type to it.count }
            } ?: saved.counts,
        )
        if (snapshot != saved) {
            store.save(userId, snapshot)
        }
        return snapshot
    }

    private suspend fun <T> request(call: suspend () -> T): T? {
        return try {
            call()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
