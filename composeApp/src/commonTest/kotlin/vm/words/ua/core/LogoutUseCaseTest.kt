package vm.words.ua.core

import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import vm.words.ua.core.domain.usecases.LogoutUseCase
import vm.words.ua.exercise.FakeGradeClient
import vm.words.ua.exercise.FakeUser
import vm.words.ua.exercise.domain.managers.LearningSnapshotStore
import vm.words.ua.exercise.domain.managers.impls.ExerciseOutboxSync
import vm.words.ua.exercise.domain.managers.impls.InMemoryExerciseEventStore
import vm.words.ua.exercise.domain.models.data.LearningSnapshot
import vm.words.ua.exercise.domain.models.enums.ExerciseEventType
import vm.words.ua.exercise.net.clients.ExerciseStatisticalClient
import vm.words.ua.exercise.net.responds.EndExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.StartExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.WordsCompletedRequest
import vm.words.ua.playlist.domain.managers.OfflinePlayLists
import vm.words.ua.playlist.domain.managers.impl.NoOpOfflinePlayLists
import kotlin.test.Test
import kotlin.test.assertEquals

class LogoutUseCaseTest {

    private val offlineServer = object : ExerciseStatisticalClient {
        override suspend fun startExercise(
            request: StartExerciseTransactionRequest,
            vararg additionalHeaders: Pair<String, String>
        ) = error("no network")

        override suspend fun completeWords(
            request: WordsCompletedRequest,
            vararg additionalHeaders: Pair<String, String>
        ) = error("no network")

        override suspend fun endExercise(
            request: EndExerciseTransactionRequest,
            vararg additionalHeaders: Pair<String, String>
        ) = error("no network")
    }

    private var isPlayListsCleared = false
    private val playLists = object : OfflinePlayLists by NoOpOfflinePlayLists() {
        override suspend fun clear() {
            isPlayListsCleared = true
        }
    }

    private val snapshots = object : LearningSnapshotStore {
        val removed = mutableListOf<String>()

        override fun find(userId: String): LearningSnapshot? = null

        override fun save(userId: String, snapshot: LearningSnapshot) = Unit

        override fun remove(userId: String) {
            removed += userId
        }
    }

    private val events = InMemoryExerciseEventStore()
    private val user = FakeUser()

    private fun TestScope.logout() = LogoutUseCase(
        outbox = ExerciseOutboxSync(events, offlineServer, FakeGradeClient(), user, this),
        eventStore = events,
        learningSnapshotStore = snapshots,
        offlinePlayLists = playLists,
        userCacheManager = user,
    )

    private suspend fun addResult(userId: String) {
        val payload = """{"transactionId":"t","endedAt":0}"""
        events.add(userId, ExerciseEventType.END, "t", payload, 0)
    }

    @Test
    fun countsTheResultsThatCannotBeSent() = runTest {
        addResult(user.id)

        assertEquals(1, logout().sendResults())
    }

    @Test
    fun removesOnlyTheDataOfTheCurrentUser() = runTest {
        addResult(user.id)
        addResult("other")

        logout().execute()

        assertEquals(true, isPlayListsCleared)
        assertEquals(listOf("first"), snapshots.removed)
        assertEquals(emptyList(), events.findAll("first"))
        assertEquals(1, events.findAll("other").size)
    }
}
