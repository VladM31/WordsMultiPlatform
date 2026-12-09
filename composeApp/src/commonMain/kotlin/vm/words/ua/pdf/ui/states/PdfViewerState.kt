package vm.words.ua.pdf.ui.states

import vm.words.ua.core.domain.models.enums.PdfResource
import vm.words.ua.core.net.responds.RenderedPdfPageRespond
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.core.ui.states.ErrorableState

data class PdfViewerState(
    val resource: PdfResource? = null,
    val pages: Map<Int, RenderedPdfPageRespond> = emptyMap(),
    val loadingPages: Set<Int> = emptySet(),
    val totalPages: Int = 0,
    override val errorMessage: ErrorMessage? = null,
) : ErrorableState {

    /** True until the first page tells how many pages the document has. */
    val isLoading: Boolean get() = totalPages == 0 && errorMessage == null
}
