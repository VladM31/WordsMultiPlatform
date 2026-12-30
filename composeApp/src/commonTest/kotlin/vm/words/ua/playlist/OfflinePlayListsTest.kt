package vm.words.ua.playlist

import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import vm.words.ua.playlist.domain.managers.impl.OfflinePlayListsImpl
import kotlin.test.Test
import kotlin.test.assertEquals

class OfflinePlayListsTest {

    private val store = FakeStore()
    private val media = FakeMedia()
    private var time = 0L
    private val settings = FakeSettings()

    private val clock = object : Clock {
        override fun now(): Instant = Instant.fromEpochMilliseconds(time++)
    }

    private fun TestScope.offlinePlayLists() = OfflinePlayListsImpl(store, media, media, settings, this, clock)

    @Test
    fun keepsAllTheMediaOfAnOpenedPlayList() = runTest {
        offlinePlayLists().remember(listOf("a"), listOf(playList("a")))
        advanceUntilIdle()

        assertEquals(setOf("image-a", "sound-a"), media.kept)
    }

    @Test
    fun removesTheLongestUnopenedOverTheLimit() = runTest {
        val offline = offlinePlayLists()
        val ids = (1..11).map { "p$it" }
        ids.forEach { offline.remember(listOf(it), listOf(playList(it))) }
        advanceUntilIdle()

        assertEquals(ids.drop(1).toSet(), store.ids)
    }

    @Test
    fun countsPinnedAndOtherPlayListsSeparately() = runTest {
        val offline = offlinePlayLists()
        (1..10).forEach { offline.remember(listOf("p$it"), listOf(playList("p$it", isPinned = true))) }
        (1..10).forEach { offline.remember(listOf("o$it"), listOf(playList("o$it"))) }
        advanceUntilIdle()

        assertEquals(20, store.ids.size)
    }

    @Test
    fun aSavedPlayListOpenedOfflineStaysLonger() = runTest {
        val offline = offlinePlayLists()
        (1..10).forEach { offline.remember(listOf("p$it"), listOf(playList("p$it"))) }

        offline.open(listOf("p1"))
        offline.remember(listOf("p11"), listOf(playList("p11")))
        advanceUntilIdle()

        assertEquals((listOf(1) + (3..11)).map { "p$it" }.toSet(), store.ids)
    }

    @Test
    fun forgetsAPlayListTheServerNoLongerHasAndItsMedia() = runTest {
        val offline = offlinePlayLists()
        offline.remember(listOf("a"), listOf(playList("a")))
        advanceUntilIdle()

        offline.remember(listOf("a"), emptyList())

        assertEquals(emptySet(), store.ids)
        assertEquals(emptySet(), media.kept)
    }

    @Test
    fun aLoweredLimitAppliesAtOnce() = runTest {
        val offline = offlinePlayLists()
        (1..3).forEach { offline.remember(listOf("p$it"), listOf(playList("p$it"))) }
        advanceUntilIdle()

        settings.update { it.copy(otherLimit = 1) }
        offline.applyLimits()

        assertEquals(setOf("p3"), store.ids)
        assertEquals(setOf("image-p3", "sound-p3"), media.kept)
    }

    @Test
    fun downloadsNothingForAPlayListOverTheLimit() = runTest {
        settings.update { it.copy(otherLimit = 0) }

        offlinePlayLists().remember(listOf("a"), listOf(playList("a")))
        advanceUntilIdle()

        assertEquals(emptySet(), media.cached)
    }

    @Test
    fun synchronizationDoesNotCountAsOpening() = runTest {
        val offline = offlinePlayLists()
        offline.remember(listOf("old"), listOf(playList("old")))
        offline.remember(listOf("new"), listOf(playList("new")))

        offline.update(listOf("old"), listOf(playList("old", name = "renamed")))
        settings.update { it.copy(otherLimit = 1) }
        offline.applyLimits()

        assertEquals(setOf("new"), store.ids)
    }

    @Test
    fun clearRemovesEverything() = runTest {
        val offline = offlinePlayLists()
        offline.remember(listOf("a"), listOf(playList("a")))

        offline.clear()
        advanceUntilIdle()

        assertEquals(emptySet(), store.ids)
        assertEquals(emptySet(), media.cached)
    }
}
