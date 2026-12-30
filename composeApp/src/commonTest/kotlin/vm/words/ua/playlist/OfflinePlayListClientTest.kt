package vm.words.ua.playlist

import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import vm.words.ua.core.net.exceptions.ApiException
import vm.words.ua.core.net.responds.PagedRespond
import vm.words.ua.playlist.domain.managers.impl.OfflinePlayListsImpl
import vm.words.ua.playlist.domain.models.filters.DeletePlayListFilter
import vm.words.ua.playlist.domain.models.filters.PlayListCountFilter
import vm.words.ua.playlist.domain.models.filters.PlayListFilter
import vm.words.ua.playlist.net.clients.PlayListClient
import vm.words.ua.playlist.net.clients.impls.OfflinePlayListClient
import vm.words.ua.playlist.net.requests.AssignPlayListsRequest
import vm.words.ua.playlist.net.requests.PlayListGradeRequest
import vm.words.ua.playlist.net.requests.PublicPlayListCountRequest
import vm.words.ua.playlist.net.requests.PublicPlayListGetRequest
import vm.words.ua.playlist.net.requests.SavePlayListRequest
import vm.words.ua.playlist.net.requests.UpdatePlayListRequest
import vm.words.ua.playlist.net.responds.PlayListRespond
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OfflinePlayListClientTest {

    private class FakeServer : PlayListClient {
        var failure: Exception? = null

        override suspend fun findBy(token: String, filter: PlayListFilter): PagedRespond<PlayListRespond> {
            failure?.let { throw it }
            val content = filter.ids.orEmpty().map { playList(it, isPinned = it == "pinned") }
            return PagedRespond(content, PagedRespond.PageInfo(0, 20, content.size.toLong(), 1))
        }

        override suspend fun countBy(token: String, filter: PlayListCountFilter) =
            failure?.let { throw it } ?: error("not used")

        override suspend fun countBy(token: String, filter: PublicPlayListCountRequest) = error("not used")

        override suspend fun countRandom(token: String) = error("not used")

        override suspend fun findBy(token: String, filter: PublicPlayListGetRequest) = error("not used")

        override suspend fun getAssignedPlaylists(token: String) = error("not used")

        override suspend fun assignPlayLists(token: String, req: AssignPlayListsRequest) = error("not used")

        override suspend fun save(token: String, playLists: List<SavePlayListRequest>) = Unit

        override suspend fun delete(token: String, filter: DeletePlayListFilter) = Unit

        override suspend fun update(token: String, playLists: List<UpdatePlayListRequest>) = Unit

        override suspend fun updateGrades(token: String, grades: List<PlayListGradeRequest>) = Unit
    }

    private val server = FakeServer()

    private fun TestScope.client(): OfflinePlayListClient {
        val media = FakeMedia()
        return OfflinePlayListClient(server, OfflinePlayListsImpl(FakeStore(), media, media, FakeSettings(), this))
    }

    private suspend fun OfflinePlayListClient.openOnline(id: String) {
        findBy("token", PlayListFilter(ids = listOf(id)))
    }

    @Test
    fun answersFromTheCopyWithoutNetwork() = runTest {
        val client = client()
        client.openOnline("a")

        server.failure = IllegalStateException("no network")

        assertEquals(listOf("a"), client.findBy("token", PlayListFilter(ids = listOf("a"))).content.map { it.id })
    }

    @Test
    fun marksOnlyTheCopyWithItsDate() = runTest {
        val client = client()
        val filter = PlayListFilter(ids = listOf("a"))

        assertNull(client.findBy("token", filter).content.single().savedAt)
        server.failure = IllegalStateException("no network")

        assertNotNull(client.findBy("token", filter).content.single().savedAt)
    }

    @Test
    fun doesNotHideARefusalOfTheServer() = runTest {
        val client = client()
        client.openOnline("a")

        server.failure = ApiException(401, "")

        assertFailsWith<ApiException> { client.findBy("token", PlayListFilter(ids = listOf("a"))) }
    }

    @Test
    fun listsOnlySavedPlayListsByPinWithoutNetwork() = runTest {
        val client = client()
        client.openOnline("pinned")
        client.openOnline("other")

        server.failure = ApiException(503, "")
        val pinned = client.countBy("token", PlayListCountFilter(hasPin = true))
        val others = client.countBy("token", PlayListCountFilter(hasPin = false))

        assertEquals(listOf("pinned"), pinned.content.map { it.id })
        assertEquals(listOf("other"), others.content.map { it.id })
    }

    @Test
    fun forgetsADeletedPlayList() = runTest {
        val client = client()
        client.openOnline("a")

        client.delete("token", DeletePlayListFilter(listOf("a")))
        server.failure = IllegalStateException("no network")

        assertEquals(emptyList(), client.findBy("token", PlayListFilter(ids = listOf("a"))).content)
    }
}
