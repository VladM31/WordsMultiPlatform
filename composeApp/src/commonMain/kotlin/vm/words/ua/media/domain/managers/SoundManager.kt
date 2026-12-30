package vm.words.ua.media.domain.managers

import kotlinx.coroutines.flow.StateFlow
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.media.domain.models.enums.SoundCategory

interface SoundManager {

    /** True from the moment the playback starts until it finishes, fails or is stopped. */
    val isPlaying: StateFlow<Boolean>

    /** Plays the sound with the volume the user chose for [category]; it is read when the playback starts. */
    suspend fun playSound(byteContent: ByteContent, category: SoundCategory)

    suspend fun stopSound()
}
