package vm.words.ua.words.ui.actions

import vm.words.ua.core.domain.models.enums.Language

sealed interface TextTranslationAction {
    data class Translate(val text: String, val from: Language, val to: Language) : TextTranslationAction
}
