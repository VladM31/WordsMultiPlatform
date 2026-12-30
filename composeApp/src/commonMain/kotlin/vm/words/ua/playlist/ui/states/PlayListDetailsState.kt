package vm.words.ua.playlist.ui.states

import kotlinx.datetime.Instant
import vm.words.ua.playlist.domain.models.PlayList
import vm.words.ua.words.domain.models.UserWord

data class PlayListDetailsState(
    val name: String = "Loading...",
    val id: String = "",
    val selectedWords: Map<String, Int> = emptyMap(),
    val words: List<PlayList.PinnedWord> = emptyList(),
    val isEnd: Boolean = false,
    /** Set when the words are the copy from the device. */
    val savedAt: Instant? = null,
    /** Neither the server nor the device has the playlist. */
    val isMissing: Boolean = false
) {

    fun getSelectedWords(): List<UserWord> {
        if (selectedWords.isEmpty()) {
            return words.map { it.userWord }
        }
        return words
            .filter { selectedWords.containsKey(it.userWord.id) }
            .map { it.userWord }
    }
}

