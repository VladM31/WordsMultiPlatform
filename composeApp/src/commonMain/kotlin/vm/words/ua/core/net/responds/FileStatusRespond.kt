package vm.words.ua.core.net.responds

import kotlinx.serialization.Serializable

/** Item of `GET /files/status`. [reason] is filled only for REJECTED and must not be shown to the user as is. */
@Serializable
data class FileStatusRespond(
    val fileName: String,
    val status: FileStatus,
    val reason: String? = null
)
