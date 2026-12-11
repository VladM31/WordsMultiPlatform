package vm.words.ua.utils.net

import dev.jordond.connectivity.Connectivity
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import vm.words.ua.core.config.AppRemoteConfig

actual fun createConnectivity(): Connectivity {
    val httpClient = HttpClient(OkHttp)

    return Connectivity(httpClient = httpClient) {
        autoStart = true
        urls("cloudflare.com", AppRemoteConfig.host)
        port = 443
        pollingIntervalMs = 15.seconds
        timeoutMs = 5.seconds
    }
}
