package vm.words.ua.words.ui.states

import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.features.translation.domain.models.TranslationUsage

data class TextTranslationState(
    val text: String = "",
    val translation: String = "",
    val from: Language = Language.ENGLISH,
    val to: Language = Language.UKRAINIAN,
    val usage: TranslationUsage? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
