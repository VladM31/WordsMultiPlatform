package vm.words.ua.features.translation.domain.managers

import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.features.translation.domain.models.TranslationResult

interface TranslationManager {

    suspend fun translate(text: String, from: Language, to: Language): TranslationResult
}
