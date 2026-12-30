package vm.words.ua.media.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import vm.words.ua.core.net.HttpClientFactory
import vm.words.ua.media.domain.managers.*
import vm.words.ua.media.domain.managers.impl.*
import vm.words.ua.media.domain.mappers.volumeOf
import vm.words.ua.settings.domain.managers.FeedbackSettingsManager

/** Images and audio: downloading the bytes, the server-side validation status and the playback. */
val mediaModule = DI.Module("mediaModule") {
    bind<ByteContentManager>() with singleton {
        CachingByteContentManager(
            delegate = ByteContentManagerImpl(
                httpClient = HttpClientFactory.createHttpClient(),
                userCacheManager = instance()
            ),
            cache = instance()
        )
    }

    bind<MediaCacheCleaner>() with singleton {
        MediaCacheCleaner(cache = instance(), settingsManager = instance(), scope = instance("appScope"))
    }

    bind<FileStatusManager>() with singleton {
        FileStatusManagerImpl(fileClient = instance())
    }

    bind<SoundManager>() with singleton {
        val feedbackSettingsManager = instance<FeedbackSettingsManager>()
        SoundManagerImpl(volumeOf = { category -> feedbackSettingsManager.settings.value.volumeOf(category) })
    }

    bind<HapticsManager>() with singleton {
        HapticsManagerImpl()
    }

    bind<HapticFeedbackManager>() with singleton {
        HapticFeedbackManagerImpl(
            hapticsManager = instance(),
            feedbackSettingsManager = instance()
        )
    }
}
