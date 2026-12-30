package vm.words.ua.media.domain.managers.impl

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.khronos.webgl.Uint8Array
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.SoundCategory

actual class SoundManagerImpl actual constructor(
    private val volumeOf: (SoundCategory) -> Float
) : SoundManager {

    private var audioElement: dynamic = null
    private var currentUrl: String? = null

    private val playing = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = playing.asStateFlow()

    override suspend fun playSound(byteContent: ByteContent, category: SoundCategory) {
        stopSound()
        try {
            // Create Uint8Array from ByteArray
            val bytes = byteContent.bytes
            val uint8 = Uint8Array(byteContent.bytes.toTypedArray())

            // Создаём Blob url
            @Suppress("UNCHECKED_CAST_TO_EXTERNAL_INTERFACE")
            val url: String = js(
                "URL.createObjectURL(new Blob([uint8], {type: 'audio/mpeg'}))"
            ) as String
            currentUrl = url

            val audio: dynamic = js("new Audio()")
            audio.src = url
            audio.volume = volumeOf(category)
            audioElement = audio

            try {
                audio.onended = { _: dynamic ->
                    if (audioElement == audio) {
                        playing.value = false
                    }
                    try {
                        val urlToRevoke = currentUrl
                        if (urlToRevoke != null) {
                            js("URL.revokeObjectURL")(urlToRevoke)
                        }
                    } catch (_: dynamic) {
                        // ignore
                    } finally {
                        currentUrl = null
                    }
                }
            } catch (_: dynamic) {
                // ignore if setting handler fails
            }

            audio.play()
            playing.value = true
        } catch (e: dynamic) {
            playing.value = false
            console.error("Failed to play sound: ", e)
        }
    }

    override suspend fun stopSound() {
        val element = audioElement
        if (element != null) {
            try {
                element.pause()
                element.currentTime = 0.0
            } catch (e: dynamic) {
                console.error("Failed to stop sound: ", e)
            }
        }

        // Revoke URL if we created one
        val urlToRevoke = currentUrl
        if (urlToRevoke != null) {
            try {
                js("URL.revokeObjectURL")(urlToRevoke)
            } catch (e: dynamic) {
                console.error("Failed to revoke object URL: ", e)
            } finally {
                currentUrl = null
            }
        }
        audioElement = null
        playing.value = false
    }
}
