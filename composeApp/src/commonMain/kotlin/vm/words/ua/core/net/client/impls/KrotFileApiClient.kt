package vm.words.ua.core.net.client.impls

import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import vm.words.ua.core.config.AppRemoteConfig
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.net.client.FileApiClient
import vm.words.ua.core.net.requests.AudioGenerationRequest
import vm.words.ua.core.net.requests.SaveFileRequest
import vm.words.ua.core.net.responds.FileStatusRespond
import vm.words.ua.core.net.responds.UploadRespond
import vm.words.ua.core.net.utils.throwIfError

private const val FILE_NAMES_PARAM = "fileNames"

class KrotFileApiClient(
    private val userCacheManager: UserCacheManager,
    private val httpClient: HttpClient,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : FileApiClient {

    private val saveFileUrl by lazy { "${AppRemoteConfig.baseUrl}/files/upload" }
    private val textToAudioUrl by lazy { "${AppRemoteConfig.baseUrl}/files/text-to-audio" }
    private val statusUrl by lazy { "${AppRemoteConfig.baseUrl}/files/status" }

    override suspend fun uploadFile(request: SaveFileRequest): UploadRespond {
        return upload(request.content, request.fileName)
    }

    override suspend fun textToAudioFile(request: AudioGenerationRequest): UploadRespond {
        val response: HttpResponse = httpClient.post(textToAudioUrl) {
            header(HttpHeaders.Authorization, "Bearer ${userCacheManager.token.value}")
            contentType(ContentType.Application.Json)
            // Per-request timeout: 60 seconds
            timeout {
                requestTimeoutMillis = 60_000
                connectTimeoutMillis = 60_000
                socketTimeoutMillis = 60_000
            }
            setBody(json.encodeToString(request))
        }

        if (!response.status.isSuccess()) {
            throw RuntimeException("Error: ${response.status.value} ${response.status.description}")
        }

        val bodyString = response.bodyAsText()
        return json.decodeFromString(bodyString)
    }

    override suspend fun getStatuses(fileNames: Collection<String>): List<FileStatusRespond> {
        if (fileNames.isEmpty()) {
            return emptyList()
        }
        val response: HttpResponse = httpClient.get(statusUrl) {
            header(HttpHeaders.Authorization, "Bearer ${userCacheManager.token.value}")
            fileNames.forEach { parameter(FILE_NAMES_PARAM, it) }
        }
        response.throwIfError()
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun upload(fileContent: ByteArray, filename: String): UploadRespond {
        val mimeType = guessMimeType(filename)

        val response: HttpResponse = httpClient.submitFormWithBinaryData(
            url = saveFileUrl,
            formData = formData {
                append("file", fileContent, Headers.build {
                    append(HttpHeaders.ContentType, mimeType)
                    append(HttpHeaders.ContentDisposition, "filename=$filename")
                })
            }
        ) {
            header(HttpHeaders.Authorization, "Bearer ${userCacheManager.token.value}")
            // Per-request timeout: 60 seconds
            timeout {
                requestTimeoutMillis = 60_000
                connectTimeoutMillis = 60_000
                socketTimeoutMillis = 60_000
            }
        }

        if (!response.status.isSuccess()) {
            throw RuntimeException("Error: ${response.status.value} ${response.status.description}")
        }

        val bodyString = response.bodyAsText()
        return json.decodeFromString(bodyString)
    }

    private fun guessMimeType(filename: String): String {
        val lower = filename.lowercase()
        return when {
            lower.endsWith(".webp") -> "image/webp"
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".gif") -> "image/gif"
            lower.endsWith(".wav") -> "audio/wav"
            lower.endsWith(".mp3") -> "audio/mpeg"
            else -> "application/octet-stream"
        }
    }
}