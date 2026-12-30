package vm.words.ua.playlist.domain.usecases

import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.playlist.domain.managers.OfflinePlayLists
import vm.words.ua.playlist.domain.models.filters.PlayListFilter
import vm.words.ua.playlist.net.clients.PlayListClient

private const val PAGE_SIZE = 20

/**
 * Refreshes every saved playlist from the server and downloads the missing media.
 *
 * @param client must be the plain server client: an answer from the saved copies would look like success
 */
class SyncOfflinePlayListsUseCase(
    private val client: PlayListClient,
    private val offline: OfflinePlayLists,
    private val userCacheManager: UserCacheManager,
) {

    suspend fun execute() {
        offline.savedIds().chunked(PAGE_SIZE).forEach { ids ->
            val filter = PlayListFilter(ids = ids, size = ids.size)
            val respond = client.findBy(userCacheManager.token.value, filter)
            offline.update(ids, respond.content)
        }
    }
}
