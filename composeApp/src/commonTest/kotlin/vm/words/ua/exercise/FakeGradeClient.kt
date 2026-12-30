package vm.words.ua.exercise

import vm.words.ua.playlist.domain.models.filters.DeletePlayListFilter
import vm.words.ua.playlist.domain.models.filters.PlayListCountFilter
import vm.words.ua.playlist.domain.models.filters.PlayListFilter
import vm.words.ua.playlist.net.clients.PlayListClient
import vm.words.ua.playlist.net.requests.*

/** A playlist server that only takes grades. */
class FakeGradeClient : PlayListClient {
    val sent = mutableListOf<PlayListGradeRequest>()
    var failure: Exception? = null

    override suspend fun updateGrades(token: String, grades: List<PlayListGradeRequest>) {
        failure?.let { throw it }
        sent += grades
    }

    override suspend fun countBy(token: String, filter: PlayListCountFilter) = error("not used")

    override suspend fun countBy(token: String, filter: PublicPlayListCountRequest) = error("not used")

    override suspend fun countRandom(token: String) = error("not used")

    override suspend fun findBy(token: String, filter: PlayListFilter) = error("not used")

    override suspend fun findBy(token: String, filter: PublicPlayListGetRequest) = error("not used")

    override suspend fun getAssignedPlaylists(token: String) = error("not used")

    override suspend fun assignPlayLists(token: String, req: AssignPlayListsRequest) = error("not used")

    override suspend fun save(token: String, playLists: List<SavePlayListRequest>) = Unit

    override suspend fun delete(token: String, filter: DeletePlayListFilter) = Unit

    override suspend fun update(token: String, playLists: List<UpdatePlayListRequest>) = Unit
}
