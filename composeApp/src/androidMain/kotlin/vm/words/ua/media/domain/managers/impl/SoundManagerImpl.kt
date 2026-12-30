package vm.words.ua.media.domain.managers.impl

import android.media.AudioAttributes
import android.media.MediaDataSource
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.SoundCategory

actual class SoundManagerImpl actual constructor(
    private val volumeOf: (SoundCategory) -> Float
) : SoundManager {

    private var mediaPlayer: MediaPlayer? = null
    private var dataSource: ByteArrayMediaDataSource? = null

    private val playing = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = playing.asStateFlow()

    override suspend fun playSound(byteContent: ByteContent, category: SoundCategory) {
        stopSound()

        try {
            val mp = MediaPlayer()
            mediaPlayer = mp
            volumeOf(category).let { volume -> mp.setVolume(volume, volume) }

            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )

            val ds = ByteArrayMediaDataSource(byteContent.bytes)
            dataSource = ds

            mp.setOnErrorListener { _, what, extra ->
                println("MediaPlayer Error: what=$what, extra=$extra")
                cleanup()
                true
            }
            mp.setOnCompletionListener {
                println("Sound playback completed")
                cleanup()
            }
            mp.setOnPreparedListener { player ->
                println("Sound prepared, duration: ${player.duration} ms")
                player.start()
                playing.value = true
            }

            mp.setDataSource(ds)
            mp.prepareAsync()
        } catch (e: Exception) {
            e.printStackTrace()
            println("Error playing sound: ${e.message}")
            cleanup()
        }
    }

    override suspend fun stopSound() {
        try {
            mediaPlayer?.let { mp ->
                try { mp.setOnCompletionListener(null) } catch (_: Exception) {}
                try { mp.setOnPreparedListener(null) } catch (_: Exception) {}
                try { mp.setOnErrorListener(null) } catch (_: Exception) {}
                try { if (mp.isPlaying) mp.stop() } catch (_: Exception) {}
                try { mp.reset() } catch (_: Exception) {}
                try { mp.release() } catch (_: Exception) {}
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            playing.value = false
            try { dataSource?.close() } catch (_: Exception) {}
            dataSource = null
        }
    }

    private fun cleanup() {
        try {
            mediaPlayer?.let { mp ->
                try { mp.setOnCompletionListener(null) } catch (_: Exception) {}
                try { mp.setOnPreparedListener(null) } catch (_: Exception) {}
                try { mp.setOnErrorListener(null) } catch (_: Exception) {}
                try { if (mp.isPlaying) mp.stop() } catch (_: Exception) {}
                try { mp.reset() } catch (_: Exception) {}
                try { mp.release() } catch (_: Exception) {}
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            playing.value = false
            try { dataSource?.close() } catch (_: Exception) {}
            dataSource = null
        }
    }

    private class ByteArrayMediaDataSource(private val bytes: ByteArray) : MediaDataSource() {
        override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
            if (position >= bytes.size) return -1
            val pos = position.toInt()
            val available = bytes.size - pos
            val toCopy = minOf(size, available)
            if (toCopy <= 0) return -1
            System.arraycopy(bytes, pos, buffer, offset, toCopy)
            return toCopy
        }

        override fun getSize(): Long = bytes.size.toLong()

        override fun close() {
            // nothing to release
        }
    }
}
