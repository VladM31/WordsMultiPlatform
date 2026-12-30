package vm.words.ua.media.domain.managers.impl

import kotlinx.coroutines.CancellationException
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.MediaCache

/**
 * Takes a file from [cache] and downloads it only when it is not there. The content behind a link never
 * changes (a new image or sound gets a new link), so a cached file is not revalidated.
 *
 * A broken cache must not break the screen: its errors are logged and the file is downloaded.
 */
class CachingByteContentManager(
    private val delegate: ByteContentManager,
    private val cache: MediaCache,
) : ByteContentManager {

    override suspend fun downloadByteContent(url: String, needAuth: Boolean): ByteContent {
        val cached = ignoringCacheError { cache.read(url) }
        if (cached != null) {
            return cached
        }
        // A failed or not yet validated file throws here, so it never gets into the cache
        val content = delegate.downloadByteContent(url, needAuth)
        ignoringCacheError { cache.write(url, content) }
        return content
    }

    private suspend fun <T> ignoringCacheError(block: suspend () -> T): T? {
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
