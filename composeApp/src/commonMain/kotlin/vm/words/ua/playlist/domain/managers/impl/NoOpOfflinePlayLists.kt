package vm.words.ua.playlist.domain.managers.impl

import vm.words.ua.playlist.domain.managers.OfflinePlayLists
import vm.words.ua.playlist.domain.models.OfflineUsage
import vm.words.ua.playlist.net.responds.PlayListCountRespond
import vm.words.ua.playlist.net.responds.PlayListRespond

/** For the web, which has no offline mode: nothing is saved or downloaded. */
class NoOpOfflinePlayLists : OfflinePlayLists {

    override suspend fun remember(requestedIds: Collection<String>, playLists: List<PlayListRespond>) = Unit

    override suspend fun open(ids: Collection<String>?): List<PlayListRespond> = emptyList()

    override suspend fun findSummaries(): List<PlayListCountRespond> = emptyList()

    override suspend fun refresh(summaries: List<PlayListCountRespond>) = Unit

    override suspend fun forget(ids: Collection<String>) = Unit

    override suspend fun savedIds(): List<String> = emptyList()

    override suspend fun update(requestedIds: Collection<String>, playLists: List<PlayListRespond>) = Unit

    override suspend fun applyLimits() = Unit

    override suspend fun clear() = Unit

    override suspend fun usage(): OfflineUsage = OfflineUsage()
}
