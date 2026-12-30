package vm.words.ua.playlist.domain.managers.impl

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.MediaCache
import vm.words.ua.playlist.domain.managers.OfflinePlayLists
import vm.words.ua.playlist.domain.managers.PlayListStore
import vm.words.ua.playlist.domain.models.OfflineUsage
import vm.words.ua.playlist.domain.models.SavedPlayList
import vm.words.ua.playlist.net.responds.PlayListCountRespond
import vm.words.ua.playlist.net.responds.PlayListRespond
import vm.words.ua.settings.domain.managers.OfflineSettingsManager

private const val PARALLEL_DOWNLOADS = 4

class OfflinePlayListsImpl(
    private val store: PlayListStore,
    private val cache: MediaCache,
    private val contentManager: ByteContentManager,
    private val settingsManager: OfflineSettingsManager,
    private val scope: CoroutineScope,
    private val clock: Clock = Clock.System,
) : OfflinePlayLists {

    /** Keeps the saved playlists and the kept files consistent with each other. */
    private val mutex = Mutex()

    /** Background downloads, stopped before the data is cleared. Guarded by [mutex]. */
    private val downloads = mutableListOf<Job>()

    override suspend fun remember(requestedIds: Collection<String>, playLists: List<PlayListRespond>): Unit =
        mutex.withLock {
            val links = store(requestedIds, playLists, isOpening = true)
            downloads.removeAll { it.isCompleted }
            downloads += scope.launch { download(links) }
        }

    override suspend fun update(requestedIds: Collection<String>, playLists: List<PlayListRespond>) {
        val job = mutex.withLock {
            val links = store(requestedIds, playLists, isOpening = false)
            downloads.removeAll { it.isCompleted }
            scope.launch { download(links) }.also { downloads += it }
        }
        // The download goes on even if the caller stops waiting for it
        job.join()
    }

    /** Saves the playlists and returns the links of the media that have to be on the device. */
    private suspend fun store(
        requestedIds: Collection<String>,
        playLists: List<PlayListRespond>,
        isOpening: Boolean,
    ): List<String> {
        val saved = store.findAll().associateBy { it.id }
        playLists.forEach {
            val previous = saved[it.id]
            val playList = toSaved(it, previous)
            val openedAt = previous?.openedAt?.takeUnless { isOpening } ?: playList.openedAt
            store.save(playList.copy(openedAt = openedAt))
        }
        val received = playLists.map { it.id }.toSet()
        store.remove(requestedIds - received)
        removeOverLimit()
        removeUnusedMedia()
        return store.findAll().filter { it.id in received }.flatMap { it.mediaLinks }.distinct()
    }

    override suspend fun open(ids: Collection<String>?): List<PlayListRespond> = mutex.withLock {
        val found = store.findAll().filter { ids == null || it.id in ids }
        // Only an explicit request is an opening of a playlist
        if (ids != null) {
            found.forEach { store.save(it.copy(openedAt = now())) }
        }
        found.map { it.details.copy(savedAt = Instant.fromEpochMilliseconds(it.syncedAt)) }
    }

    override suspend fun findSummaries(): List<PlayListCountRespond> =
        store.findAll().map { it.summary.copy(savedAt = Instant.fromEpochMilliseconds(it.syncedAt)) }

    override suspend fun refresh(summaries: List<PlayListCountRespond>): Unit = mutex.withLock {
        val saved = store.findAll().associateBy { it.id }
        summaries.forEach { summary ->
            val playList = saved[summary.id] ?: return@forEach
            val details = playList.details.copy(name = summary.name, pinnedAt = summary.pinnedAt)
            store.save(playList.copy(summary = summary, details = details))
        }
    }

    override suspend fun forget(ids: Collection<String>): Unit = mutex.withLock {
        store.remove(ids)
        removeUnusedMedia()
    }

    override suspend fun savedIds(): List<String> = store.findAll().map { it.id }

    override suspend fun applyLimits(): Unit = mutex.withLock {
        removeOverLimit()
        removeUnusedMedia()
    }

    override suspend fun clear(): Unit = mutex.withLock {
        downloads.forEach { it.cancelAndJoin() }
        downloads.clear()
        store.remove(savedIds())
        cache.clear()
    }

    override suspend fun usage(): OfflineUsage = OfflineUsage(
        playListCount = store.findAll().size,
        mediaBytes = cache.usedBytes(),
    )

    private fun toSaved(details: PlayListRespond, previous: SavedPlayList?): SavedPlayList {
        val now = now()
        val summary = PlayListCountRespond(
            id = details.id,
            userId = details.userId,
            name = details.name,
            createdAt = details.createdAt,
            count = details.words.size.toLong(),
            tags = details.tags,
            cefrs = details.cefrs,
            language = details.language,
            translateLanguage = details.translateLanguage,
            pinnedAt = details.pinnedAt,
            lastReadDate = previous?.summary?.lastReadDate
                ?: details.words.maxOfOrNull { Instant.parse(it.word.lastReadDate) },
        )
        return SavedPlayList(summary = summary, details = details, openedAt = now, syncedAt = now)
    }

    /** Pinned and other playlists have separate limits; the longest unopened ones go first. */
    private suspend fun removeOverLimit() {
        val settings = settingsManager.settings.value
        val (pinned, others) = store.findAll().sortedByDescending { it.openedAt }.partition { it.isPinned }
        val extraPinned = settings.pinnedLimit?.let { pinned.drop(it) }.orEmpty()
        store.remove((extraPinned + others.drop(settings.otherLimit)).map { it.id })
    }

    private suspend fun removeUnusedMedia() {
        cache.removeKeptExcept(store.findAll().flatMap { it.mediaLinks }.toSet())
    }

    private suspend fun download(links: List<String>) {
        links.chunked(PARALLEL_DOWNLOADS).forEach { chunk ->
            coroutineScope {
                chunk.map { async { download(it) } }.awaitAll()
            }
        }
    }

    /** A failed file is skipped, it is tried again when the playlist is opened next time. */
    private suspend fun download(link: String) {
        try {
            if (cache.keep(link)) {
                return
            }
            // Puts the file into the cache, from where it is moved to the permanent storage
            contentManager.downloadByteContent(link)
            cache.keep(link)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun now(): Long = clock.now().toEpochMilliseconds()
}
