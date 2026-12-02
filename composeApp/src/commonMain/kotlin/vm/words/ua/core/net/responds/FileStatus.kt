package vm.words.ua.core.net.responds

import kotlinx.serialization.Serializable

/** Lifecycle of an uploaded file. Only [DONE] files may be used in words and cards. */
@Serializable
enum class FileStatus {
    PENDING,
    VALIDATING,
    DONE,
    REJECTED,
    FAILED;

    val isWaiting: Boolean get() = this == PENDING || this == VALIDATING
}
