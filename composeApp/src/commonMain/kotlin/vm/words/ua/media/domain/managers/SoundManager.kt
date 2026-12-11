package vm.words.ua.media.domain.managers

import kotlinx.coroutines.flow.StateFlow
import vm.words.ua.core.domain.models.ByteContent

interface SoundManager {

    /** True from the moment the playback starts until it finishes, fails or is stopped. */
    val isPlaying: StateFlow<Boolean>

    suspend fun playSound(byteContent: ByteContent)

    suspend fun stopSound()
}
