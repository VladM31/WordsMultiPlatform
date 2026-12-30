package vm.words.ua.words.ui.vms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vm.words.ua.features.translation.domain.managers.TranslationManager
import vm.words.ua.features.translation.domain.mappers.TRANSLATION_FAILED_MESSAGE
import vm.words.ua.features.translation.domain.mappers.toMessage
import vm.words.ua.features.translation.domain.models.TranslationResult
import vm.words.ua.words.ui.actions.TextTranslationAction
import vm.words.ua.words.ui.states.TextTranslationState

/** Translates a text selected in a description. */
class TextTranslationViewModel(
    private val translationManager: TranslationManager,
) : ViewModel() {

    private val mutableState = MutableStateFlow(TextTranslationState())
    val state: StateFlow<TextTranslationState> = mutableState

    private var translationJob: Job? = null

    fun sent(action: TextTranslationAction) {
        when (action) {
            is TextTranslationAction.Translate -> translate(action)
        }
    }

    private fun translate(action: TextTranslationAction.Translate) {
        translationJob?.cancel()
        mutableState.update {
            TextTranslationState(text = action.text, from = action.from, to = action.to, isLoading = true)
        }
        translationJob = viewModelScope.launch(Dispatchers.Default) {
            try {
                val result = translationManager.translate(action.text, action.from, action.to)
                mutableState.update { it.withResult(result) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("TextTranslationViewModel - translate: ${e.message}")
                mutableState.update { it.copy(isLoading = false, errorMessage = TRANSLATION_FAILED_MESSAGE) }
            }
        }
    }

    private fun TextTranslationState.withResult(result: TranslationResult): TextTranslationState = when (result) {
        is TranslationResult.LimitReached -> copy(isLoading = false, errorMessage = result.toMessage())
        is TranslationResult.Success -> copy(isLoading = false, translation = result.text, usage = result.usage)
    }
}
