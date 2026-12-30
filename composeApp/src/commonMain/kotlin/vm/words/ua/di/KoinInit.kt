package vm.words.ua.di

import org.kodein.di.direct
import org.kodein.di.instance
import vm.words.ua.media.domain.managers.impl.MediaCacheCleaner

private var diInitialized = false

/**
 * Initialize Kodein DI once per process.
 */
fun initDi() {
    if (!diInitialized) {
        DiContainer.di.direct.instance<MediaCacheCleaner>().start()
        diInitialized = true
    }
}
