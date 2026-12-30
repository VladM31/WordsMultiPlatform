package vm.words.ua.words.ui.actions

import vm.words.ua.core.domain.models.enums.Language

sealed interface WordLookupAction {
    data class Search(
        val query: String,
        val language: Language,
        val translateLanguage: Language,
    ) : WordLookupAction
}
