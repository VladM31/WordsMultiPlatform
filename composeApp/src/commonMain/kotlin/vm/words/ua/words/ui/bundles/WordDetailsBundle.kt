package vm.words.ua.words.ui.bundles

import vm.words.ua.words.domain.models.UserWord
import vm.words.ua.words.domain.models.Word

data class WordDetailsBundle(
    val word: Word,
    val userWord: UserWord? = null,
    /** The word comes from the copy on the device, so it cannot be edited or deleted. */
    val isReadOnly: Boolean = false
)
