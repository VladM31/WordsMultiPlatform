package vm.words.ua.playlist.domain.managers

import vm.words.ua.playlist.domain.models.SavedPlayList

/** The playlists of the current user on the device; empty and read only while nobody is logged in. */
interface PlayListStore {

    suspend fun findAll(): List<SavedPlayList>

    suspend fun save(playList: SavedPlayList)

    suspend fun remove(ids: Collection<String>)
}
