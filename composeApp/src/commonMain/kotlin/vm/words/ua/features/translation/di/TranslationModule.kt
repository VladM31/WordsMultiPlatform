package vm.words.ua.features.translation.di

import org.kodein.di.DI

val translationModule = DI.Module("translation") {
    import(clientTranslationModule)
    import(managerTranslationModule)
}
