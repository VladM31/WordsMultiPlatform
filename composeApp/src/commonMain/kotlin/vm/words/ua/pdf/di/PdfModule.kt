package vm.words.ua.pdf.di

import org.kodein.di.DI

val pdfModule = DI.Module("pdfModule") {
    import(viewModelPdfModule)
}
