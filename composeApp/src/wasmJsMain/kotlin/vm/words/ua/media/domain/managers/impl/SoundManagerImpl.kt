package vm.words.ua.media.domain.managers.impl

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.w3c.dom.Audio
import org.w3c.dom.HTMLAudioElement
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.SoundCategory
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

actual class SoundManagerImpl actual constructor(
    private val volumeOf: (SoundCategory) -> Float
) : SoundManager {

    private var audioElement: HTMLAudioElement? = null

    private val playing = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = playing.asStateFlow()

    @OptIn(ExperimentalEncodingApi::class)
    override suspend fun playSound(byteContent: ByteContent, category: SoundCategory) {
        stopSound()
        try {
            val base64 = Base64.encode(byteContent.bytes)
            val src = "data:audio/mpeg;base64,$base64"

            val audio = Audio()
            audio.src = src
            audio.preload = "auto"
            audio.volume = volumeOf(category).toDouble()
            audio.onended = {
                finishPlayback(audio)
                null
            }
            audio.play()

            audioElement = audio
            playing.value = true
        } catch (e: Throwable) {
            playing.value = false
            // console.error("WASM audio play error", e)
        }
    }

    override suspend fun stopSound() {
        val audio = audioElement ?: return
        try {
            audio.onended = null
            audio.pause()
            audio.currentTime = 0.0
        } catch (_: Throwable) {
        } finally {
            audioElement = null
            playing.value = false
        }
    }

    /** Ignores a stale element, so a finished old sound cannot reset the state of a newer one. */
    private fun finishPlayback(audio: HTMLAudioElement) {
        if (audioElement !== audio) {
            return
        }
        audioElement = null
        playing.value = false
    }
}
