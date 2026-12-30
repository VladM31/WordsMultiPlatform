package vm.words.ua.features.translation.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import vm.words.ua.features.translation.domain.managers.TranslationManager
import vm.words.ua.features.translation.domain.managers.impls.TranslationManagerImpl

internal val managerTranslationModule = DI.Module("managerTranslationModule") {
    bind<TranslationManager>() with singleton {
        TranslationManagerImpl(
            translationClient = instance(),
            userCacheManager = instance()
        )
    }
}
