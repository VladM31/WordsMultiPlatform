package vm.words.ua.words.ui.states

import vm.words.ua.words.domain.models.Word

data class WordLookupState(
    val query: String = "",
    val isLoading: Boolean = true,
    val words: List<Word> = emptyList(),
) {
    val hasExactMatch: Boolean get() = words.any { it.original.equals(query, ignoreCase = true) }
}
