package vm.words.ua.words.ui.actions

import vm.words.ua.words.domain.models.Word
import vm.words.ua.words.domain.models.filters.WordFilter

sealed interface WordsAction {
    /** First load of the screen; [filter] is the one passed on navigation, if any. */
    data class Init(val filter: WordFilter?) : WordsAction

    data class SelectWord(val word: Word) : WordsAction
    data object Clear : WordsAction
    data class UpdateFilter(val filter: WordFilter) : WordsAction
    data object LoadMore : WordsAction

    data object ShowWordsDialog : WordsAction
    data object HideWordsDialog : WordsAction
    data class UnselectWord(val wordId: String) : WordsAction
}