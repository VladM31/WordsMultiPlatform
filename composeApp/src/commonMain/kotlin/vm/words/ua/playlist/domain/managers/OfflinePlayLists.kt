package vm.words.ua.playlist.domain.managers

import vm.words.ua.playlist.domain.models.OfflineUsage
import vm.words.ua.playlist.net.responds.PlayListCountRespond
import vm.words.ua.playlist.net.responds.PlayListRespond

/** The copies of the opened playlists that replace the server while it is unreachable. */
interface OfflinePlayLists {

    /**
     * Saves the playlists the user has just opened and downloads their media in the background.
     *
     * @param requestedIds the ids asked from the server, the ones it did not return are deleted
     */
    suspend fun remember(requestedIds: Collection<String>, playLists: List<PlayListRespond>)

    /** Opens the saved copies, all of them when [ids] is null. */
    suspend fun open(ids: Collection<String>?): List<PlayListRespond>

    suspend fun findSummaries(): List<PlayListCountRespond>

    /** Takes the fresh name, pin and counters of the playlists that are already saved. */
    suspend fun refresh(summaries: List<PlayListCountRespond>)

    suspend fun forget(ids: Collection<String>)

    suspend fun savedIds(): List<String>

    /**
     * Takes the fresh versions of saved playlists and waits for their media. Unlike [remember] it is not
     * an opening, so it does not change which playlists are dropped first.
     *
     * @param requestedIds the ids asked from the server, the ones it did not return are deleted
     */
    suspend fun update(requestedIds: Collection<String>, playLists: List<PlayListRespond>)

    /** Drops what no longer fits the limits chosen by the user. */
    suspend fun applyLimits()

    /** Deletes all saved playlists and media of the current user. */
    suspend fun clear()

    suspend fun usage(): OfflineUsage
}
