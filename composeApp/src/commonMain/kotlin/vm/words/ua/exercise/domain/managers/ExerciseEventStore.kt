package vm.words.ua.exercise.domain.managers

import vm.words.ua.exercise.domain.models.data.ExerciseEvent
import vm.words.ua.exercise.domain.models.enums.ExerciseEventType

/** The queue of the results that are not on the server yet. */
interface ExerciseEventStore {

    suspend fun add(userId: String, type: ExerciseEventType, transactionId: String, payload: String, createdAt: Long)

    /** All events of the user in the order they were added, the failed ones too. */
    suspend fun findAll(userId: String): List<ExerciseEvent>

    suspend fun remove(ids: Collection<Long>)

    suspend fun markFailed(ids: Collection<Long>)
}
