package vm.words.ua.playlist.domain.models

import vm.words.ua.playlist.net.responds.PlayListCountRespond
import vm.words.ua.playlist.net.responds.PlayListRespond

/**
 * A playlist kept on the device as the server returned it.
 *
 * @param openedAt when the user opened it for the last time, epoch milliseconds
 * @param syncedAt when [details] came from the server, epoch milliseconds
 */
data class SavedPlayList(
    val summary: PlayListCountRespond,
    val details: PlayListRespond,
    val openedAt: Long,
    val syncedAt: Long,
) {
    val id: String get() = details.id

    val isPinned: Boolean get() = summary.pinnedAt != null

    val mediaLinks: List<String>
        get() = details.words
            .flatMap { listOfNotNull(it.word.word.imageLink, it.word.word.soundLink) }
            .filter { it.isNotBlank() }
}
