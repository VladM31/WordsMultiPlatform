package vm.words.ua.playlist

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.Instant
import vm.words.ua.settings.domain.managers.OfflineSettingsManager
import vm.words.ua.settings.domain.models.OfflineSettings
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.MediaCache
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.playlist.domain.managers.PlayListStore
import vm.words.ua.playlist.domain.models.SavedPlayList
import vm.words.ua.playlist.net.responds.PlayListRespond
import vm.words.ua.words.domain.models.enums.WordType

private const val DATE = "2026-12-01T10:00:00Z"

fun playList(id: String, isPinned: Boolean = false, name: String = id): PlayListRespond = PlayListRespond(
    id = id,
    userId = "user",
    name = name,
    createdAt = DATE,
    words = listOf(
        PlayListRespond.PinnedWordResponse(
            learningGrade = 0,
            createdAt = DATE,
            lastReadDate = DATE,
            word = PlayListRespond.UserWordResponse(
                id = "user-word-$id",
                userId = "user",
                learningGrade = 0,
                createdAt = DATE,
                lastReadDate = DATE,
                word = PlayListRespond.WordResponse(
                    id = "word-$id",
                    original = "cat",
                    lang = Language.entries.first(),
                    translate = "kit",
                    translateLang = Language.entries.last(),
                    cefr = CEFR.entries.first(),
                    description = null,
                    category = null,
                    soundLink = "sound-$id",
                    imageLink = "image-$id",
                    type = WordType.entries.first(),
                    createdAt = DATE,
                ),
            ),
        ),
    ),
    tags = null,
    cefrs = null,
    language = null,
    translateLanguage = null,
    pinnedAt = if (isPinned) Instant.parse(DATE) else null,
)

class FakeStore : PlayListStore {
    private val saved = mutableMapOf<String, SavedPlayList>()

    val ids: Set<String> get() = saved.keys.toSet()

    override suspend fun findAll(): List<SavedPlayList> = saved.values.toList()

    override suspend fun save(playList: SavedPlayList) {
        saved[playList.id] = playList
    }

    override suspend fun remove(ids: Collection<String>) {
        ids.forEach { saved.remove(it) }
    }
}

/** A cache and a network in one: a downloaded file appears in the cache, like with the real manager. */
class FakeMedia : MediaCache, ByteContentManager {
    val cached = mutableSetOf<String>()
    val kept = mutableSetOf<String>()

    override suspend fun downloadByteContent(url: String, needAuth: Boolean): ByteContent {
        cached += url
        return ByteContent(byteArrayOf(1))
    }

    override suspend fun read(url: String): ByteContent? = null

    override suspend fun write(url: String, content: ByteContent) = Unit

    override suspend fun keep(url: String): Boolean {
        if (url !in cached) {
            return false
        }
        kept += url
        return true
    }

    override suspend fun usedBytes(): Long = cached.size.toLong()

    override suspend fun clear() {
        cached.clear()
        kept.clear()
    }

    override suspend fun removeKeptExcept(urls: Set<String>) {
        kept.retainAll(urls)
    }

    override suspend fun removeUnusedSince(threshold: Long) = Unit
}

class FakeSettings(initial: OfflineSettings = OfflineSettings()) : OfflineSettingsManager {
    private val mutableSettings = MutableStateFlow(initial)
    override val settings: StateFlow<OfflineSettings> = mutableSettings

    override fun update(transform: (OfflineSettings) -> OfflineSettings) {
        mutableSettings.value = transform(mutableSettings.value)
    }
}
