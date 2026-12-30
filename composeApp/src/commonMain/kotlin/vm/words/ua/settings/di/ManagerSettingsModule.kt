package vm.words.ua.settings.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.singleton
import vm.words.ua.settings.domain.managers.FeedbackSettingsManager
import vm.words.ua.settings.domain.managers.OfflineSettingsManager
import vm.words.ua.settings.domain.managers.impls.FeedbackSettingsManagerImpl
import vm.words.ua.settings.domain.managers.impls.OfflineSettingsManagerImpl

internal val managerSettingsModule = DI.Module("managerSettingsModule") {
    bind<FeedbackSettingsManager>() with singleton { FeedbackSettingsManagerImpl() }
    bind<OfflineSettingsManager>() with singleton { OfflineSettingsManagerImpl() }
}
