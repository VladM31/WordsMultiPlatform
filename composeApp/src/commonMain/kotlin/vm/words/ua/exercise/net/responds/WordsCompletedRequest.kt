package vm.words.ua.exercise.net.responds

import kotlinx.serialization.Serializable

/** Up to 100 results of one transaction; the server skips the ones it already has. */
@Serializable
data class WordsCompletedRequest(
    val transactionId: String,
    val words: List<Word>,
) {
    @Serializable
    data class Word(
        val wordId: String,
        val userWordId: String,
        val exerciseId: Int,
        val attempts: Int,
        val isCorrect: Boolean,
        val completedAt: Long,
    )
}
