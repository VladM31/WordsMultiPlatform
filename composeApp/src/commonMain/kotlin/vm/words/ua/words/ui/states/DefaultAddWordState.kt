package vm.words.ua.words.ui.states

import io.github.vinceglb.filekit.PlatformFile
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.core.ui.states.EndetableState
import vm.words.ua.core.ui.states.ErrorableState
import vm.words.ua.features.translation.domain.models.TranslationUsage

data class DefaultAddWordState(
    val originalWord: String = "",
    val language: Language = Language.ENGLISH,
    val translationLanguage: Language = Language.UKRAINIAN,
    val translation: String = "",
    val category: String = "",
    val description: String = "",
    val cefr: CEFR = CEFR.A1,
    val image: PlatformFile? = null,
    val sound: PlatformFile? = null,
    val needSound: Boolean = true,
    val isSubscribe: Boolean? = null,
    var isLoading: Boolean = false,
    val isPlaying: Boolean = false,
    override val errorMessage: ErrorMessage? = null,
    override val isEnd: Boolean = false,
    val isInited: Boolean = false,
    val isTranslating: Boolean = false,
    val translationUsage: TranslationUsage? = null
) : EndetableState, ErrorableState {

    val canTranslate: Boolean
        get() = originalWord.isNotBlank() && language != translationLanguage && isTranslating.not()
}