package vm.words.ua.core.domain.usecases

import kotlinx.coroutines.withTimeoutOrNull
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.exercise.domain.managers.ExerciseEventStore
import vm.words.ua.exercise.domain.managers.LearningSnapshotStore
import vm.words.ua.exercise.domain.managers.impls.ExerciseOutboxSync
import vm.words.ua.playlist.domain.managers.OfflinePlayLists
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds

private val SEND_TIMEOUT = 10.seconds

/**
 * Signing out by the user's own choice, which removes what the device keeps for them.
 * An expired session does not go through here, so its data waits for the next login.
 */
class LogoutUseCase(
    private val outbox: ExerciseOutboxSync,
    private val eventStore: ExerciseEventStore,
    private val learningSnapshotStore: LearningSnapshotStore,
    private val offlinePlayLists: OfflinePlayLists,
    private val userCacheManager: UserCacheManager,
) {

    /** Tries to send the results first and answers how many would be lost by signing out now. */
    suspend fun sendResults(): Int {
        withTimeoutOrNull(SEND_TIMEOUT) { outbox.sync() }
        return attempt { outbox.unsentCount() } ?: 0
    }

    /** A failure to remove the data does not keep the user signed in. */
    suspend fun execute() {
        // Everything saved is looked up by the user, so it goes before the user is forgotten
        val userId = runCatching { userCacheManager.user.id }.getOrNull()
        if (userId != null) {
            attempt { offlinePlayLists.clear() }
            attempt { eventStore.remove(eventStore.findAll(userId).map { it.id }) }
            attempt { learningSnapshotStore.remove(userId) }
        }
        userCacheManager.clear()
    }

    private suspend fun <T> attempt(action: suspend () -> T): T? {
        return try {
            action()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
