package vm.words.ua.utils.net

import dev.jordond.connectivity.Connectivity
import vm.words.ua.core.config.AppRemoteConfig

actual fun createConnectivity(): Connectivity =
    Connectivity {
        autoStart = true
        urls(AppRemoteConfig.host)
        port = 443
        pollingIntervalMs = 15.seconds
        timeoutMs = 5.seconds
    }