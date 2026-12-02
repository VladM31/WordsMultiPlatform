package vm.words.ua.core.net.exceptions

/** Base of file errors whose message is ready to be shown to the user. */
sealed class FileException(message: String) : Exception(message)

/** The file is still being validated (download returned 202 or the wait timed out). */
class FileNotReadyException(val fileName: String) : FileException("File is not ready yet: $fileName")

/** The file content did not pass validation. The user must upload another file. */
class FileRejectedException(val fileName: String) : FileException("Image did not pass the check")

/** Validation failed for technical reasons or the file is not available. The user may upload it again. */
class FileFailedException(val fileName: String) : FileException("Image check failed, please upload the file again")
