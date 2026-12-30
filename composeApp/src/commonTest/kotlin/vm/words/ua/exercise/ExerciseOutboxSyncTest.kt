package vm.words.ua.exercise

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.domain.models.Token
import vm.words.ua.core.domain.models.User
import vm.words.ua.core.net.exceptions.ApiException
import vm.words.ua.exercise.domain.managers.impls.ExerciseOutboxSync
import vm.words.ua.exercise.domain.managers.impls.InMemoryExerciseEventStore
import vm.words.ua.exercise.domain.models.enums.ExerciseEventType
import vm.words.ua.exercise.net.clients.ExerciseStatisticalClient
import vm.words.ua.exercise.net.responds.EndExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.StartExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.WordCompletedRequest
import vm.words.ua.exercise.net.responds.WordsCompletedRequest
import vm.words.ua.playlist.net.requests.PlayListGradeRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days

class ExerciseOutboxSyncTest {

    /** Records the calls; [failures] are thrown by the call with the same name. */
    private class FakeServer : ExerciseStatisticalClient {
        val calls = mutableListOf<String>()
        val failures = mutableMapOf<String, Exception>()

        private fun call(name: String, details: String) {
            failures[name]?.let { throw it }
            calls += "$name $details"
        }

        override suspend fun startExercise(
            request: StartExerciseTransactionRequest,
            vararg additionalHeaders: Pair<String, String>
        ) = call("start", request.transactionId)

        override suspend fun completeWords(
            request: WordsCompletedRequest,
            vararg additionalHeaders: Pair<String, String>
        ) = call("words", "${request.transactionId} ${request.words.size}")

        override suspend fun endExercise(
            request: EndExerciseTransactionRequest,
            vararg additionalHeaders: Pair<String, String>
        ) = call("end", request.transactionId)
    }

    private class FakeUser : UserCacheManager {
        var id = "first"
        override val user: User get() = User(id, null, "", "", null, "", 0)
        override val token = Token("token", Long.MAX_VALUE)
        override val isExpired = false
        override val tokenFlow: StateFlow<Token?> = MutableStateFlow(token)
        override fun saveUser(user: User) = Unit
        override fun saveToken(token: Token) = Unit
        override fun clear() = Unit
    }

    private val server = FakeServer()
    private val grades = FakeGradeClient()
    private val user = FakeUser()
    private val store = InMemoryExerciseEventStore()
    private var now = Instant.parse("2026-12-01T10:00:00Z")

    private val clock = object : Clock {
        override fun now(): Instant = this@ExerciseOutboxSyncTest.now
    }

    private fun TestScope.outbox() = ExerciseOutboxSync(store, server, grades, user, this, clock)

    private suspend fun ExerciseOutboxSync.start(transaction: String) {
        val request = StartExerciseTransactionRequest(
            transaction, emptyList(), emptyList(), 0, null,
            StartExerciseTransactionRequest.WordCountRequest(0, 0), null
        )
        add(ExerciseEventType.START, transaction, Json.encodeToString(request))
    }

    private suspend fun ExerciseOutboxSync.word(transaction: String, wordId: String = "word") {
        val request = WordCompletedRequest(transaction, wordId, "user-word", 1, 1, true, 0)
        add(ExerciseEventType.WORD, transaction, Json.encodeToString(request))
    }

    private suspend fun ExerciseOutboxSync.end(transaction: String) {
        add(ExerciseEventType.END, transaction, Json.encodeToString(EndExerciseTransactionRequest(transaction, 0)))
    }

    @Test
    fun sendsTheStartFirstAndTheEndLast() = runTest {
        val outbox = outbox()
        server.failures["start"] = IllegalStateException("no network")
        outbox.end("t")
        outbox.word("t")
        outbox.start("t")
        advanceUntilIdle()

        server.failures.clear()
        server.calls.clear()
        outbox.sync()

        assertEquals(listOf("start t", "words t 1", "end t"), server.calls)
        assertEquals(0, outbox.unsentCount())
    }

    @Test
    fun splitsTheWordsIntoBatches() = runTest {
        val outbox = outbox()
        server.failures["words"] = IllegalStateException("no network")
        repeat(150) { outbox.word("t") }
        advanceUntilIdle()

        server.failures.clear()
        outbox.sync()

        assertEquals(listOf("words t 100", "words t 50"), server.calls)
    }

    @Test
    fun keepsEverythingWhileTheServerIsDown() = runTest {
        val outbox = outbox()
        server.failures["start"] = ApiException(503, "")
        outbox.start("t")
        outbox.word("t")
        advanceUntilIdle()

        assertEquals(2, outbox.unsentCount())
        assertEquals(emptyList(), server.calls)
    }

    @Test
    fun waitsForAnUnknownTransactionButNotForever() = runTest {
        val outbox = outbox()
        server.failures["words"] = ApiException(404, "")
        outbox.word("t")
        advanceUntilIdle()
        assertEquals(1, outbox.unsentCount())

        now += 8.days
        outbox.sync()

        assertEquals(0, outbox.unsentCount())
    }

    @Test
    fun givesUpOnATransactionWithARefusedStart() = runTest {
        val outbox = outbox()
        server.failures["start"] = ApiException(400, "")
        outbox.start("bad")
        advanceUntilIdle()
        outbox.word("bad")
        outbox.word("good")
        advanceUntilIdle()

        assertEquals(listOf("words good 1"), server.calls)
        assertEquals(0, outbox.unsentCount())
    }

    @Test
    fun leavesOutAWordWithoutAnId() = runTest {
        val outbox = outbox()
        server.failures["words"] = IllegalStateException("no network")
        outbox.word("t", wordId = "")
        outbox.word("t")
        advanceUntilIdle()

        server.failures.clear()
        outbox.sync()

        assertEquals(listOf("words t 1"), server.calls)
        assertEquals(0, outbox.unsentCount())
    }

    @Test
    fun sendsOnlyTheResultsOfTheCurrentUser() = runTest {
        val outbox = outbox()
        server.failures["words"] = IllegalStateException("no network")
        outbox.word("t")
        advanceUntilIdle()
        server.failures.clear()

        user.id = "second"
        outbox.sync()

        assertEquals(emptyList(), server.calls)
        user.id = "first"
        assertEquals(1, outbox.unsentCount())
    }

    @Test
    fun sendsGradesWithTheTimeOfTheAnswer() = runTest {
        val outbox = outbox()
        val grade = PlayListGradeRequest("user-word", 2, "2026-12-01T09:00:00Z")

        outbox.add(ExerciseEventType.GRADE, "t", Json.encodeToString(grade))
        advanceUntilIdle()

        assertEquals(listOf(grade), grades.sent)
    }
}
