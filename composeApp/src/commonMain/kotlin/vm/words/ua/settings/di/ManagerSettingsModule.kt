package vm.words.ua.settings.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.singleton
import vm.words.ua.settings.domain.managers.FeedbackSettingsManager
import vm.words.ua.settings.domain.managers.impls.FeedbackSettingsManagerImpl

internal val managerSettingsModule = DI.Module("managerSettingsModule") {
    bind<FeedbackSettingsManager>() with singleton { FeedbackSettingsManagerImpl() }
}
