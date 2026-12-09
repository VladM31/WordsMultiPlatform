package vm.words.ua.pdf.ui.vms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vm.words.ua.core.net.client.RenderedPdfClient
import vm.words.ua.core.net.requests.RenderedPdfRequest
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.pdf.ui.actions.PdfViewerAction
import vm.words.ua.pdf.ui.states.PdfViewerState

class PdfViewerViewModel(
    private val renderedPdfClient: RenderedPdfClient,
) : ViewModel() {

    private val mutableState = MutableStateFlow(PdfViewerState())
    val state: StateFlow<PdfViewerState> = mutableState

    fun sent(action: PdfViewerAction) {
        when (action) {
            is PdfViewerAction.Open -> open(action)
            is PdfViewerAction.LoadPage -> loadPage(action.value)
            is PdfViewerAction.DismissErrorMessage -> mutableState.update { it.copy(errorMessage = null) }
        }
    }

    private fun open(action: PdfViewerAction.Open) {
        val previous = mutableState.getAndUpdate {
            if (it.resource == action.value) it else PdfViewerState(resource = action.value)
        }
        if (previous.resource == action.value) {
            return
        }
        loadPage(FIRST_PAGE_INDEX)
    }

    private fun loadPage(index: Int) {
        val resource = mutableState.value.resource ?: return
        val previous = mutableState.getAndUpdate {
            if (index in it.pages || index in it.loadingPages) it else it.copy(loadingPages = it.loadingPages + index)
        }
        if (index in previous.pages || index in previous.loadingPages) {
            return
        }
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val page = renderedPdfClient.renderPage(RenderedPdfRequest(resource, index))
                mutableState.update {
                    it.copy(
                        pages = it.pages + (index to page),
                        loadingPages = it.loadingPages - index,
                        totalPages = page.totalPages,
                    )
                }
            } catch (e: Exception) {
                mutableState.update {
                    it.copy(
                        loadingPages = it.loadingPages - index,
                        errorMessage = ErrorMessage(e.message ?: "Unknown error occurred while loading PDF."),
                    )
                }
            }
        }
    }

    private companion object {
        const val FIRST_PAGE_INDEX = 0
    }
}
