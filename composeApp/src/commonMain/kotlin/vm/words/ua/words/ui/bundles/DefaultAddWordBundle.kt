package vm.words.ua.words.ui.bundles

import vm.words.ua.core.domain.models.enums.Language

/** Values that pre-fill the "Add word" screen. */
data class DefaultAddWordBundle(
    val original: String,
    val language: Language,
    val translationLanguage: Language,
)
