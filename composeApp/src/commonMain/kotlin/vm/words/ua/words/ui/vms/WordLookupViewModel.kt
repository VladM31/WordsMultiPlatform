package vm.words.ua.words.ui.vms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vm.words.ua.words.domain.managers.WordManager
import vm.words.ua.words.domain.models.filters.WordFilter
import vm.words.ua.words.ui.actions.WordLookupAction
import vm.words.ua.words.ui.states.WordLookupState

/** Looks up in the dictionary a word selected in a description. */
class WordLookupViewModel(
    private val wordManager: WordManager,
) : ViewModel() {

    private val mutableState = MutableStateFlow(WordLookupState())
    val state: StateFlow<WordLookupState> = mutableState

    private var searchJob: Job? = null

    fun sent(action: WordLookupAction) {
        when (action) {
            is WordLookupAction.Search -> search(action)
        }
    }

    private fun search(action: WordLookupAction.Search) {
        searchJob?.cancel()
        mutableState.update { WordLookupState(query = action.query) }
        searchJob = viewModelScope.launch(Dispatchers.Default) {
            // The manager returns an empty page on a failed request
            val found = wordManager.findBy(
                WordFilter(
                    original = action.query,
                    languages = setOf(action.language),
                    translateLanguages = setOf(action.translateLanguage),
                ),
            )
            mutableState.update { it.copy(isLoading = false, words = found.content) }
        }
    }
}
