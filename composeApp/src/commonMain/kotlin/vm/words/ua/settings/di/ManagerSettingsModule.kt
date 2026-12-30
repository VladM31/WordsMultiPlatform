package vm.words.ua.settings.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import vm.words.ua.core.domain.usecases.LogoutUseCase
import vm.words.ua.settings.domain.managers.FeedbackSettingsManager
import vm.words.ua.settings.domain.managers.OfflineSettingsManager
import vm.words.ua.settings.domain.managers.impls.FeedbackSettingsManagerImpl
import vm.words.ua.settings.domain.managers.impls.OfflineSettingsManagerImpl

internal val managerSettingsModule = DI.Module("managerSettingsModule") {
    bind<FeedbackSettingsManager>() with singleton { FeedbackSettingsManagerImpl() }
    bind<OfflineSettingsManager>() with singleton { OfflineSettingsManagerImpl() }

    bind<LogoutUseCase>() with singleton {
        LogoutUseCase(
            outbox = instance(),
            eventStore = instance(),
            learningSnapshotStore = instance(),
            offlinePlayLists = instance(),
            userCacheManager = instance()
        )
    }
}
