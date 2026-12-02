package vm.words.ua.words.ui.states

/** Why the word image can not be shown yet (or at all). */
enum class WordImageIssue {
    /** The file is still being validated on the server, the screen polls its status. */
    PENDING,

    /** The content did not pass validation, the user must upload another image. */
    REJECTED,

    /** Validation failed technically or the file is not available, the user may upload it again. */
    FAILED
}
