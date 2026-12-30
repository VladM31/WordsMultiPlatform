package vm.words.ua.playlist.net.clients.impls

import kotlinx.coroutines.CancellationException
import vm.words.ua.core.net.exceptions.ApiException
import vm.words.ua.core.net.responds.PagedRespond
import vm.words.ua.playlist.domain.managers.OfflinePlayLists
import vm.words.ua.playlist.domain.models.enums.PlaylistSortField
import vm.words.ua.playlist.domain.models.filters.DeletePlayListFilter
import vm.words.ua.playlist.domain.models.filters.PlayListCountFilter
import vm.words.ua.playlist.domain.models.filters.PlayListFilter
import vm.words.ua.playlist.net.clients.PlayListClient
import vm.words.ua.playlist.net.responds.PlayListCountRespond
import vm.words.ua.playlist.net.responds.PlayListRespond

private const val SERVER_ERROR = 500

/**
 * Asks the server first and answers from the saved copies when it is unreachable or broken. A refusal
 * (4xx) is passed on: an expired session must not look like a successful answer.
 */
class OfflinePlayListClient(
    private val delegate: PlayListClient,
    private val offline: OfflinePlayLists,
) : PlayListClient by delegate {

    override suspend fun countBy(token: String, filter: PlayListCountFilter): PagedRespond<PlayListCountRespond> {
        return orSaved(
            request = {
                delegate.countBy(token, filter).also { respond -> quietly { offline.refresh(respond.content) } }
            },
            saved = { offline.findSummaries().filterBy(filter).toPage(filter.page, filter.size) },
        )
    }

    override suspend fun findBy(token: String, filter: PlayListFilter): PagedRespond<PlayListRespond> {
        return orSaved(
            request = {
                delegate.findBy(token, filter).also { respond ->
                    val ids = filter.ids ?: return@also
                    quietly { offline.remember(ids, respond.content) }
                }
            },
            saved = {
                offline.open(filter.ids)
                    .filter { filter.name == null || it.name.contains(filter.name, ignoreCase = true) }
                    .toPage(filter.page, filter.size)
            },
        )
    }

    override suspend fun delete(token: String, filter: DeletePlayListFilter) {
        delegate.delete(token, filter)
        quietly { offline.forget(filter.ids) }
    }

    private suspend fun <T> orSaved(request: suspend () -> T, saved: suspend () -> T): T {
        return try {
            request()
        } catch (e: CancellationException) {
            throw e
        } catch (e: ApiException) {
            if (e.status < SERVER_ERROR) {
                throw e
            }
            saved()
        } catch (e: Exception) {
            e.printStackTrace()
            saved()
        }
    }

    /** A failure of the local copy must not spoil an answer of the server. */
    private suspend fun quietly(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun List<PlayListCountRespond>.filterBy(filter: PlayListCountFilter): List<PlayListCountRespond> {
        val matched = filter { playList ->
            (filter.ids == null || playList.id in filter.ids) &&
                (filter.name == null || playList.name.contains(filter.name, ignoreCase = true)) &&
                (filter.hasPin == null || (playList.pinnedAt != null) == filter.hasPin) &&
                (filter.count?.from == null || playList.count >= filter.count.from) &&
                (filter.count?.to == null || playList.count <= filter.count.to)
        }
        val order: Comparator<PlayListCountRespond> = when (filter.sortField) {
            PlaylistSortField.NAME -> compareBy { it.name.lowercase() }
            PlaylistSortField.CREATED_AT -> compareBy { it.createdAt }
            PlaylistSortField.LAST_READ_DATE -> compareBy { it.lastReadDate }
        }
        return matched.sortedWith(if (filter.asc) order else order.reversed())
    }

    private fun <T> List<T>.toPage(page: Int, size: Int): PagedRespond<T> {
        val pageSize = size.coerceAtLeast(1)
        return PagedRespond(
            content = drop(page * pageSize).take(pageSize),
            page = PagedRespond.PageInfo(
                number = page.toLong(),
                size = pageSize.toLong(),
                totalElements = this.size.toLong(),
                // At least one page, otherwise an empty result is never the last one
                totalPages = ((this.size + pageSize - 1) / pageSize).coerceAtLeast(1).toLong(),
            ),
        )
    }
}
