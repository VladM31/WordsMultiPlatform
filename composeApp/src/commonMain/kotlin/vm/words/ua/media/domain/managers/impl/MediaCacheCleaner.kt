package vm.words.ua.media.domain.managers.impl

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import vm.words.ua.media.domain.managers.MediaCache
import vm.words.ua.settings.domain.managers.OfflineSettingsManager
import kotlin.time.Duration.Companion.days

/** Removes the media that were not used for longer than the user wants to keep them. */
class MediaCacheCleaner(
    private val cache: MediaCache,
    private val settingsManager: OfflineSettingsManager,
    private val scope: CoroutineScope,
    private val clock: Clock = Clock.System,
) {

    /** Cleans in the background, once per application start. */
    fun start() {
        scope.launch {
            try {
                clean()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun clean() {
        val days = settingsManager.settings.value.mediaDays ?: return
        cache.removeUnusedSince((clock.now() - days.days).toEpochMilliseconds())
    }
}
