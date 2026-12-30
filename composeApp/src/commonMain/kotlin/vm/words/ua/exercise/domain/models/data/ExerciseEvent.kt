package vm.words.ua.exercise.domain.models.data

import vm.words.ua.exercise.domain.models.enums.ExerciseEventType

/**
 * A result of an exercise waiting to be sent.
 *
 * @param id grows with every added event
 * @param payload the request as JSON
 * @param createdAt when it was added, epoch milliseconds
 * @param isFailed the server refused it, so it is not sent any more
 */
data class ExerciseEvent(
    val id: Long,
    val userId: String,
    val type: ExerciseEventType,
    val transactionId: String,
    val payload: String,
    val createdAt: Long,
    val isFailed: Boolean = false,
)
