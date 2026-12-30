package vm.words.ua.playlist.domain.managers.impl

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import vm.words.ua.database.AppDatabase
import vm.words.ua.database.Saved_playlist
import vm.words.ua.playlist.domain.managers.PlayListStore
import vm.words.ua.playlist.domain.models.SavedPlayList
import vm.words.ua.playlist.net.responds.PlayListCountRespond
import vm.words.ua.playlist.net.responds.PlayListRespond

/**
 * @param userId the current user, null when nobody is logged in
 * @param dispatcher runs the blocking database calls
 */
class DatabasePlayListStore(
    database: AppDatabase,
    private val userId: () -> String?,
    private val dispatcher: CoroutineDispatcher,
) : PlayListStore {

    private val queries = database.savedPlayListQueries
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun findAll(): List<SavedPlayList> = withContext(dispatcher) {
        val user = userId() ?: return@withContext emptyList()
        queries.findAll(user).executeAsList().mapNotNull { toSavedPlayList(it) }
    }

    override suspend fun save(playList: SavedPlayList): Unit = withContext(dispatcher) {
        val user = userId() ?: return@withContext
        queries.save(
            user_id = user,
            id = playList.id,
            summary = json.encodeToString(PlayListCountRespond.serializer(), playList.summary),
            details = json.encodeToString(PlayListRespond.serializer(), playList.details),
            opened_at = playList.openedAt,
            synced_at = playList.syncedAt,
        )
    }

    override suspend fun remove(ids: Collection<String>): Unit = withContext(dispatcher) {
        val user = userId() ?: return@withContext
        ids.forEach { queries.remove(user, it) }
    }

    /** A copy saved by an older version of the application may not be readable any more. */
    private fun toSavedPlayList(row: Saved_playlist): SavedPlayList? {
        return try {
            SavedPlayList(
                summary = json.decodeFromString(PlayListCountRespond.serializer(), row.summary),
                details = json.decodeFromString(PlayListRespond.serializer(), row.details),
                openedAt = row.opened_at,
                syncedAt = row.synced_at,
            )
        } catch (e: SerializationException) {
            e.printStackTrace()
            null
        }
    }
}
