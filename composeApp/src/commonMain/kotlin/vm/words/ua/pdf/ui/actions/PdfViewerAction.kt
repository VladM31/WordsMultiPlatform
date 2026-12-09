package vm.words.ua.pdf.ui.actions

import vm.words.ua.core.domain.models.enums.PdfResource

sealed interface PdfViewerAction {

    /** Start showing [value]; repeated calls with the same resource do nothing. */
    data class Open(val value: PdfResource) : PdfViewerAction

    /** The page with this zero-based index appeared on screen and must be rendered. */
    data class LoadPage(val value: Int) : PdfViewerAction

    data object DismissErrorMessage : PdfViewerAction
}
