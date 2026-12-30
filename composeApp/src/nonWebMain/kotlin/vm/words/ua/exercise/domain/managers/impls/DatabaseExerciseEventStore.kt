package vm.words.ua.exercise.domain.managers.impls

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import vm.words.ua.database.AppDatabase
import vm.words.ua.exercise.domain.managers.ExerciseEventStore
import vm.words.ua.exercise.domain.models.data.ExerciseEvent
import vm.words.ua.exercise.domain.models.enums.ExerciseEventType

private const val FAILED = 1L

/** @param dispatcher runs the blocking database calls */
class DatabaseExerciseEventStore(
    database: AppDatabase,
    private val dispatcher: CoroutineDispatcher,
) : ExerciseEventStore {

    private val queries = database.exerciseEventQueries

    override suspend fun add(
        userId: String,
        type: ExerciseEventType,
        transactionId: String,
        payload: String,
        createdAt: Long,
    ): Unit = withContext(dispatcher) {
        queries.add(userId, type.name, transactionId, payload, createdAt)
    }

    override suspend fun findAll(userId: String): List<ExerciseEvent> = withContext(dispatcher) {
        queries.findAll(userId).executeAsList().map {
            ExerciseEvent(
                id = it.id,
                userId = it.user_id,
                type = ExerciseEventType.valueOf(it.type),
                transactionId = it.transaction_id,
                payload = it.payload,
                createdAt = it.created_at,
                isFailed = it.is_failed == FAILED,
            )
        }
    }

    override suspend fun remove(ids: Collection<Long>): Unit = withContext(dispatcher) {
        queries.transaction { ids.forEach { queries.remove(it) } }
    }

    override suspend fun markFailed(ids: Collection<Long>): Unit = withContext(dispatcher) {
        queries.transaction { ids.forEach { queries.markFailed(it) } }
    }
}
