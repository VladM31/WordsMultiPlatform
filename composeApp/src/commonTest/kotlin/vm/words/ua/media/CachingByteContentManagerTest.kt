package vm.words.ua.media

import kotlinx.coroutines.test.runTest
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.MediaCache
import vm.words.ua.media.domain.managers.impl.CachingByteContentManager
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val URL = "https://host/files/image.webp"

class CachingByteContentManagerTest {

    private class FakeNetwork(var failure: Exception? = null) : ByteContentManager {
        var calls = 0

        override suspend fun downloadByteContent(url: String, needAuth: Boolean): ByteContent {
            calls++
            failure?.let { throw it }
            return ByteContent(byteArrayOf(1, 2, 3))
        }
    }

    private class FakeCache(private val isBroken: Boolean = false) : MediaCache {
        val files = mutableMapOf<String, ByteContent>()

        override suspend fun read(url: String): ByteContent? {
            check(!isBroken) { "broken cache" }
            return files[url]
        }

        override suspend fun write(url: String, content: ByteContent) {
            check(!isBroken) { "broken cache" }
            files[url] = content
        }

        override suspend fun keep(url: String): Boolean = url in files

        override suspend fun usedBytes(): Long = 0

        override suspend fun clear() = files.clear()

        override suspend fun removeKeptExcept(urls: Set<String>) = Unit

        override suspend fun removeUnusedSince(threshold: Long) = Unit
    }

    @Test
    fun downloadsOnlyOnce() = runTest {
        val network = FakeNetwork()
        val manager = CachingByteContentManager(network, FakeCache())

        manager.downloadByteContent(URL)
        val second = manager.downloadByteContent(URL)

        assertEquals(1, network.calls)
        assertContentEquals(byteArrayOf(1, 2, 3), second.bytes)
    }

    @Test
    fun doesNotCacheAFailedDownload() = runTest {
        val cache = FakeCache()
        val manager = CachingByteContentManager(FakeNetwork(IllegalStateException("not ready")), cache)

        assertFailsWith<IllegalStateException> { manager.downloadByteContent(URL) }

        assertEquals(emptyMap(), cache.files)
    }

    @Test
    fun downloadsWhenTheCacheIsBroken() = runTest {
        val manager = CachingByteContentManager(FakeNetwork(), FakeCache(isBroken = true))

        val content = manager.downloadByteContent(URL)

        assertContentEquals(byteArrayOf(1, 2, 3), content.bytes)
    }
}
