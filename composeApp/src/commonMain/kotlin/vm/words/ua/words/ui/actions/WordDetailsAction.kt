package vm.words.ua.words.ui.actions

import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.words.domain.models.UserWord
import vm.words.ua.words.domain.models.Word

sealed interface WordDetailsAction {
    data class Init(val userWord: UserWord?, val word: Word) : WordDetailsAction
    data object Delete : WordDetailsAction
    data object PlaySound : WordDetailsAction
    data object Reload : WordDetailsAction
    data class SetTranslationLanguage(val value: Language) : WordDetailsAction
}

