package vm.words.ua.features.translation.net.clients.impls

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import vm.words.ua.core.config.AppRemoteConfig
import vm.words.ua.core.net.utils.throwIfError
import vm.words.ua.features.translation.net.clients.TranslationClient
import vm.words.ua.features.translation.net.requests.TranslationRequest
import vm.words.ua.features.translation.net.responds.TranslationRespond

class KtorTranslationClient(
    private val client: HttpClient
) : TranslationClient {

    private val url by lazy { "${AppRemoteConfig.baseUrl}/utility-api/translation" }

    override suspend fun translate(token: String, request: TranslationRequest): TranslationRespond {
        return client.post(url) {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(request)
        }.throwIfError().body()
    }
}
