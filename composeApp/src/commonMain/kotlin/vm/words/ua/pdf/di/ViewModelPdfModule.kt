package vm.words.ua.pdf.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.factory
import org.kodein.di.instance
import vm.words.ua.pdf.ui.vms.PdfViewerViewModel

internal val viewModelPdfModule = DI.Module("viewModelPdfModule") {
    bind<PdfViewerViewModel>() with factory {
        PdfViewerViewModel(
            renderedPdfClient = instance(),
        )
    }
}
