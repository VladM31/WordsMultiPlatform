package vm.words.ua.playlist.ui.states

import kotlinx.datetime.Instant
import vm.words.ua.playlist.domain.models.PlayListCount
import vm.words.ua.playlist.domain.models.filters.PlayListCountFilter

data class PlayListState(
    val pinnedPlayList: Item = Item(),
    val otherPlayList: Item = Item(),
    val filter: PlayListCountFilter = PlayListCountFilter(),
    val error: String? = null,
    var canUsePin: Boolean = true
) {

    val hasPlayLists: Boolean
        get() = pinnedPlayList.content.isNotEmpty() || otherPlayList.content.isNotEmpty()

    /** Set when the list is built from the copies on the device, the date of the oldest of them. */
    val savedAt: Instant?
        get() = (pinnedPlayList.content + otherPlayList.content).mapNotNull { it.savedAt }.minOrNull()

    data class Item(
        val content: List<PlayListCount> = emptyList(),
        val isLoading: Boolean = false,
        val currentPage: Int = 0,
        val hasMore: Boolean = true,
        val totalElements: Long = 0
    )
}

