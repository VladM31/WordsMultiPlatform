package vm.words.ua.media.domain.managers.impl

import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.media.domain.managers.MediaCache

/** For the web, which has no offline mode: nothing is stored. */
class NoOpMediaCache : MediaCache {

    override suspend fun read(url: String): ByteContent? = null

    override suspend fun write(url: String, content: ByteContent) = Unit

    override suspend fun keep(url: String): Boolean = false

    override suspend fun usedBytes(): Long = 0

    override suspend fun clear() = Unit

    override suspend fun removeKeptExcept(urls: Set<String>) = Unit

    override suspend fun removeUnusedSince(threshold: Long) = Unit
}
