package vm.words.ua.playlist.net.requests

import kotlinx.serialization.Serializable

@Serializable
data class PlayListGradeRequest(
    val wordId: String,
    val wordGrade: Long,
    /** When the user answered, ISO-8601; the server counts one answer only once by it. */
    val answeredAt: String? = null
)
