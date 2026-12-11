package vm.words.ua.media.domain.managers.impl

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.core.net.exceptions.FileNotReadyException
import vm.words.ua.core.net.utils.throwIfError
import vm.words.ua.media.domain.managers.ByteContentManager

class ByteContentManagerImpl(
    private val httpClient: HttpClient,
    private val userCacheManager: UserCacheManager
) : ByteContentManager {
    override suspend fun downloadByteContent(url: String, needAuth: Boolean): ByteContent {
        val respond = httpClient.get(url) {
            if (needAuth) {
                header("Authorization", "Bearer ${userCacheManager.token.value}")
            }

        }
        // 202 is a 1x1 placeholder for a file that is still validated, it must never be shown as the image
        if (respond.status == HttpStatusCode.Accepted) {
            throw FileNotReadyException(url.substringAfterLast('/'))
        }
        respond.throwIfError()
        return ByteContent(respond.bodyAsBytes())
    }
}
