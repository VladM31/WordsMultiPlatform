package vm.words.ua.media.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import vm.words.ua.core.net.HttpClientFactory
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.FileStatusManager
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.managers.impl.ByteContentManagerImpl
import vm.words.ua.media.domain.managers.impl.FileStatusManagerImpl
import vm.words.ua.media.domain.managers.impl.SoundManagerImpl

/** Images and audio: downloading the bytes, the server-side validation status and the playback. */
val mediaModule = DI.Module("mediaModule") {
    bind<ByteContentManager>() with singleton {
        ByteContentManagerImpl(
            httpClient = HttpClientFactory.createHttpClient(),
            userCacheManager = instance()
        )
    }

    bind<FileStatusManager>() with singleton {
        FileStatusManagerImpl(fileClient = instance())
    }

    bind<SoundManager>() with singleton {
        SoundManagerImpl()
    }
}
