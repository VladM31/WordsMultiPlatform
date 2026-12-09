package vm.words.ua.core.net.responds

import kotlinx.serialization.Serializable

@Serializable
data class UploadRespond(
    val fileName: String,
    // Old backend versions do not send the status, such files are ready
    val status: FileStatus = FileStatus.DONE
)
