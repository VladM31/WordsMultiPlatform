package vm.words.ua.media.domain.managers

import kotlinx.coroutines.CancellationException
import vm.words.ua.core.domain.models.ByteContent

interface ByteContentManager {

    /**
     * @throws vm.words.ua.core.net.exceptions.FileNotReadyException the file is still being validated (202)
     * @throws vm.words.ua.core.net.exceptions.ApiException the file is rejected or not available (404 and others)
     */
    suspend fun downloadByteContent(url: String, needAuth: Boolean = true): ByteContent
}

/** A missing or not ready file must not break the screen that can work without it. */
suspend fun ByteContentManager.downloadByteContentOrNull(url: String, needAuth: Boolean = true): ByteContent? {
    return try {
        downloadByteContent(url, needAuth)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
