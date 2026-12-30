package vm.words.ua.exercise.domain.managers.impls

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import vm.words.ua.exercise.domain.managers.ExerciseEventStore
import vm.words.ua.exercise.domain.models.data.ExerciseEvent
import vm.words.ua.exercise.domain.models.enums.ExerciseEventType

/** For the web, which keeps nothing: the queue lives as long as the page. */
class InMemoryExerciseEventStore : ExerciseEventStore {

    private val mutex = Mutex()
    private val events = mutableListOf<ExerciseEvent>()
    private var lastId = 0L

    override suspend fun add(
        userId: String,
        type: ExerciseEventType,
        transactionId: String,
        payload: String,
        createdAt: Long,
    ): Unit = mutex.withLock {
        events += ExerciseEvent(++lastId, userId, type, transactionId, payload, createdAt)
    }

    override suspend fun findAll(userId: String): List<ExerciseEvent> = mutex.withLock {
        events.filter { it.userId == userId }
    }

    override suspend fun remove(ids: Collection<Long>): Unit = mutex.withLock {
        events.removeAll { it.id in ids }
    }

    override suspend fun markFailed(ids: Collection<Long>): Unit = mutex.withLock {
        val failed = events.map { if (it.id in ids) it.copy(isFailed = true) else it }
        events.clear()
        events.addAll(failed)
    }
}
