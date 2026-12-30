package vm.words.ua.features.translation.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import vm.words.ua.features.translation.net.clients.TranslationClient
import vm.words.ua.features.translation.net.clients.impls.KtorTranslationClient

internal val clientTranslationModule = DI.Module("clientTranslationModule") {
    bind<TranslationClient>() with singleton {
        KtorTranslationClient(client = instance())
    }
}
