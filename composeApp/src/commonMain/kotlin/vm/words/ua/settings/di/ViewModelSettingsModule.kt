package vm.words.ua.settings.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.factory
import org.kodein.di.instance
import vm.words.ua.settings.ui.vm.OfflineSettingsViewModel
import vm.words.ua.settings.ui.vm.ProfileViewModel
import vm.words.ua.settings.ui.vm.SoundSettingsViewModel

internal val viewModelSettingsModule = DI.Module("viewModelSettingsModule") {
    bind<ProfileViewModel>() with factory {
        ProfileViewModel(
            userCacheManager = instance(),
            userManager = instance(),
            telegramWebAppManager = instance(),
            logoutUseCase = instance()
        )
    }

    bind<OfflineSettingsViewModel>() with factory {
        OfflineSettingsViewModel(
            settingsManager = instance(),
            offlinePlayLists = instance(),
            mediaCacheCleaner = instance(),
            syncOfflinePlayLists = instance(),
            exerciseOutboxSync = instance()
        )
    }

    bind<SoundSettingsViewModel>() with factory {
        SoundSettingsViewModel(
            feedbackSettingsManager = instance(),
            hapticsManager = instance()
        )
    }
}
