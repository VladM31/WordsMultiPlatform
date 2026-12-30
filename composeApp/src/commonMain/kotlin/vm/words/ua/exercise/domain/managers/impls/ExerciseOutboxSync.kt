package vm.words.ua.exercise.domain.managers.impls

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.net.exceptions.ApiException
import vm.words.ua.core.utils.toPair
import vm.words.ua.exercise.domain.managers.ExerciseEventStore
import vm.words.ua.exercise.domain.models.data.ExerciseEvent
import vm.words.ua.exercise.domain.models.enums.ExerciseEventType
import vm.words.ua.exercise.net.clients.ExerciseStatisticalClient
import vm.words.ua.exercise.net.responds.EndExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.StartExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.WordCompletedRequest
import vm.words.ua.exercise.net.responds.WordsCompletedRequest
import vm.words.ua.playlist.net.clients.PlayListClient
import vm.words.ua.playlist.net.requests.PlayListGradeRequest
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val BATCH_SIZE = 100
private const val UNAUTHORIZED = 401
private const val NOT_FOUND = 404
private const val TIMEOUT = 408
private const val TOO_MANY_REQUESTS = 429
private val CLIENT_ERRORS = 400..499

/**
 * Pauses between the attempts after a failed sending. The first ones are short: right after the network
 * comes back the host may not resolve yet.
 */
private val RETRY_DELAYS = listOf(3.seconds, 10.seconds, 30.seconds, 1.minutes, 5.minutes, 15.minutes)

/** A transaction the server still does not know after this time will never appear there. */
private val UNKNOWN_TRANSACTION_TIME_TO_LIVE = 7.days

/**
 * Sends the queued results of the exercises. An event leaves the queue only after the server accepted it,
 * and the server ignores repeats, so anything may be sent again.
 */
class ExerciseOutboxSync(
    private val store: ExerciseEventStore,
    private val statisticalClient: ExerciseStatisticalClient,
    private val playListClient: PlayListClient,
    private val userCacheManager: UserCacheManager,
    private val scope: CoroutineScope,
    private val clock: Clock = Clock.System,
) {

    private enum class Outcome { SENT, REFUSED, UNKNOWN_TRANSACTION, UNAVAILABLE }

    /** One sending at a time keeps the order of the events. */
    private val mutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true }

    private var watching: Job? = null
    private var retrying: Job? = null

    /** Sends at once, when the network comes back and when the user logs in. Repeated calls do nothing. */
    fun start(isOnline: Flow<Boolean>) {
        if (watching != null) {
            return
        }
        watching = scope.launch {
            combine(isOnline, userCacheManager.tokenFlow) { _, _ -> }.collect { sendWithRetries() }
        }
    }

    /** Queues the event and sends the queue in the background. */
    suspend fun add(type: ExerciseEventType, transactionId: String, payload: String) {
        val userId = userId() ?: return
        store.add(userId, type, transactionId, payload, clock.now().toEpochMilliseconds())
        scope.launch { sendWithRetries() }
    }

    suspend fun unsentCount(): Int {
        val userId = userId() ?: return 0
        return store.findAll(userId).count { !it.isFailed }
    }

    /**
     * Sends everything that can be sent now; it never throws.
     *
     * @return false when something is left that another attempt may send
     */
    suspend fun sync(): Boolean {
        return try {
            mutex.withLock { sendPending() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /** A new failure starts the pauses over, so there is one series of attempts at a time. */
    private suspend fun sendWithRetries() {
        if (sync()) {
            return
        }
        retrying?.cancel()
        retrying = scope.launch {
            for (pause in RETRY_DELAYS) {
                delay(pause)
                if (sync()) {
                    return@launch
                }
            }
        }
    }

    private suspend fun sendPending(): Boolean {
        val userId = userId() ?: return true
        if (userCacheManager.isExpired) {
            return true
        }
        val events = store.findAll(userId)
        // Without its start a transaction would be unknown to the server forever
        val refused = events
            .filter { it.isFailed && it.type == ExerciseEventType.START }
            .map { it.transactionId }
            .toSet()
        val (hopeless, pending) = events
            .filterNot { it.isFailed }
            .partition { it.type != ExerciseEventType.GRADE && it.transactionId in refused }
        store.markFailed(hopeless.map { it.id })

        val (grades, results) = pending.partition { it.type == ExerciseEventType.GRADE }
        // Independent requests: a failure of the grades must not hold back the results, nor the other way round
        val areResultsSent = sendTransactions(results)
        val areGradesSent = grades.chunked(BATCH_SIZE).all { sendGrades(it) != Outcome.UNAVAILABLE }
        return areResultsSent && areGradesSent
    }

    /** Stops at the first transaction the server cannot take now. */
    private suspend fun sendTransactions(events: List<ExerciseEvent>): Boolean {
        var isAllSent = true
        for (transaction in events.groupBy { it.transactionId }.values) {
            val outcome = sendTransaction(transaction)
            if (outcome == Outcome.UNAVAILABLE) {
                return false
            }
            isAllSent = isAllSent && outcome != Outcome.UNKNOWN_TRANSACTION
        }
        return isAllSent
    }

    /** The start goes first, then the words in batches, the end goes last. */
    private suspend fun sendTransaction(events: List<ExerciseEvent>): Outcome {
        val byType = events.groupBy { it.type }
        for (event in byType[ExerciseEventType.START].orEmpty()) {
            val outcome = send(listOf(event)) {
                statisticalClient.startExercise(decode<StartExerciseTransactionRequest>(event), authorization())
            }
            if (outcome == Outcome.REFUSED) {
                store.markFailed(events.map { it.id })
            }
            if (outcome != Outcome.SENT) {
                return outcome
            }
        }
        for (batch in byType[ExerciseEventType.WORD].orEmpty().chunked(BATCH_SIZE)) {
            val outcome = sendWords(batch)
            if (outcome == Outcome.UNAVAILABLE || outcome == Outcome.UNKNOWN_TRANSACTION) {
                return outcome
            }
        }
        for (event in byType[ExerciseEventType.END].orEmpty()) {
            val outcome = send(listOf(event)) {
                statisticalClient.endExercise(decode<EndExerciseTransactionRequest>(event), authorization())
            }
            if (outcome != Outcome.SENT) {
                return outcome
            }
        }
        return Outcome.SENT
    }

    private suspend fun sendWords(events: List<ExerciseEvent>): Outcome = send(events) {
        val words = events.map { decode<WordCompletedRequest>(it) }
        val request = WordsCompletedRequest(
            transactionId = events.first().transactionId,
            // The server refuses the whole batch because of one word without an id
            words = words.filter { it.wordId.isNotBlank() }.map { it.toBatchWord() },
        )
        if (request.words.isNotEmpty()) {
            statisticalClient.completeWords(request, authorization())
        }
    }

    private suspend fun sendGrades(events: List<ExerciseEvent>): Outcome = send(events) {
        playListClient.updateGrades(userCacheManager.token.value, events.map { decode<PlayListGradeRequest>(it) })
    }

    private suspend fun send(events: List<ExerciseEvent>, request: suspend () -> Unit): Outcome {
        return try {
            request()
            store.remove(events.map { it.id })
            Outcome.SENT
        } catch (e: CancellationException) {
            throw e
        } catch (e: ApiException) {
            onRefusal(events, e.status)
        } catch (e: SerializationException) {
            e.printStackTrace()
            store.markFailed(events.map { it.id })
            Outcome.REFUSED
        } catch (e: Exception) {
            e.printStackTrace()
            Outcome.UNAVAILABLE
        }
    }

    private suspend fun onRefusal(events: List<ExerciseEvent>, status: Int): Outcome {
        if (status == NOT_FOUND) {
            val oldest = (clock.now() - UNKNOWN_TRANSACTION_TIME_TO_LIVE).toEpochMilliseconds()
            store.markFailed(events.filter { it.createdAt < oldest }.map { it.id })
            return Outcome.UNKNOWN_TRANSACTION
        }
        val isTemporary = status == UNAUTHORIZED || status == TIMEOUT || status == TOO_MANY_REQUESTS
        if (isTemporary || status !in CLIENT_ERRORS) {
            return Outcome.UNAVAILABLE
        }
        store.markFailed(events.map { it.id })
        return Outcome.REFUSED
    }

    private inline fun <reified T> decode(event: ExerciseEvent): T = json.decodeFromString<T>(event.payload)

    private fun authorization() = userCacheManager.toPair()

    private fun userId(): String? = runCatching { userCacheManager.user.id }.getOrNull()

    private fun WordCompletedRequest.toBatchWord() = WordsCompletedRequest.Word(
        wordId = wordId,
        userWordId = userWordId,
        exerciseId = exerciseId,
        attempts = attempts,
        isCorrect = isCorrect,
        completedAt = completedAt,
    )
}
