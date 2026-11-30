package vm.words.ua.words.ui.states

import io.github.vinceglb.filekit.PlatformFile
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.core.ui.states.EndetableState
import vm.words.ua.core.ui.states.ErrorableState

data class PinUserWordsState(
    val index: Int = 0,
    val words: List<Word> = emptyList(),

    val image: PlatformFile? = null,
    val sound: PlatformFile? = null,
    val updateId: String? = null,
    val currentUpdateId: String? = null,

    val isPlay: Boolean = false,
    val isLoading: Boolean = false,

    val isInited: Boolean = false,
    override val isEnd: Boolean = false,

    val showCompletionMenu: Boolean = false,
    val pinnedUserWordIds: List<String> = emptyList(),
    val navigateToPlayListId: String? = null,
    override val errorMessage: ErrorMessage? = null,
) : EndetableState, ErrorableState {

    val hasUpdate get() = updateId != currentUpdateId && updateId != null

    val hasPrevious get() = index > 0

    val hasNext get() = index < words.lastIndex

    val currentWord: Word?
        get() = words.getOrNull(index)

    data class Word(
        val wordId: String,
        val original: String,
        val lang: Language,
        val originalSound: ByteContent? = null,
        val originalImage: ByteContent? = null,
        val customSound: PlatformFile? = null,
        val customImage: PlatformFile? = null,
    ) {
        val hasImage get() = customImage != null

        val hasSound get() = customSound != null
    }
}