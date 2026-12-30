package vm.words.ua.media

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.database.AppDatabase
import vm.words.ua.media.domain.managers.impl.FileMediaCache
import java.nio.file.Files
import java.util.Properties
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val URL = "https://host/files/image.webp"

class FileMediaCacheTest {

    private val directory = Files.createTempDirectory("media-cache").toOkioPath()
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, Properties(), AppDatabase.Schema)
    private var user: String? = "first"
    private var time = 1_000L

    private val clock = object : Clock {
        override fun now(): Instant = Instant.fromEpochMilliseconds(time)
    }

    private val cache = FileMediaCache(
        database = AppDatabase(driver),
        fileSystem = FileSystem.SYSTEM,
        cacheDirectory = directory / "cache",
        keptDirectory = directory / "kept",
        userId = { user },
        dispatcher = Dispatchers.Default,
        clock = clock,
    )

    private val content = ByteContent(byteArrayOf(1, 2, 3))

    @AfterTest
    fun tearDown() {
        driver.close()
        FileSystem.SYSTEM.deleteRecursively(directory)
    }

    @Test
    fun returnsTheWrittenFile() = runTest {
        cache.write(URL, content)
        cache.write(URL, content)

        assertContentEquals(content.bytes, cache.read(URL)?.bytes)
    }

    @Test
    fun keepsUsersApart() = runTest {
        cache.write(URL, content)

        user = "second"

        assertNull(cache.read(URL))
    }

    @Test
    fun cachesNothingWithoutAUser() = runTest {
        user = null

        cache.write(URL, content)

        assertNull(cache.read(URL))
    }

    @Test
    fun forgetsAFileDeletedByTheSystem() = runTest {
        cache.write(URL, content)

        FileSystem.SYSTEM.deleteRecursively(directory / "cache")

        assertNull(cache.read(URL))
    }

    @Test
    fun aKeptFileDoesNotExpire() = runTest {
        cache.write(URL, content)

        assertTrue(cache.keep(URL))
        FileSystem.SYSTEM.deleteRecursively(directory / "cache")
        cache.removeUnusedSince(threshold = 10_000L)

        assertContentEquals(content.bytes, cache.read(URL)?.bytes)
    }

    @Test
    fun removesAKeptFileThatNoPlayListNeeds() = runTest {
        cache.write(URL, content)
        cache.keep(URL)

        cache.removeKeptExcept(setOf(URL))
        assertContentEquals(content.bytes, cache.read(URL)?.bytes)

        cache.removeKeptExcept(emptySet())
        assertNull(cache.read(URL))
    }

    @Test
    fun countsAndClearsOnlyTheFilesOfTheUser() = runTest {
        cache.write(URL, content)
        user = "second"
        cache.write(URL, content)

        cache.clear()

        assertEquals(0L, cache.usedBytes())
        user = "first"
        assertEquals(3L, cache.usedBytes())
    }

    @Test
    fun cannotKeepAMissingFile() = runTest {
        assertFalse(cache.keep(URL))
    }

    @Test
    fun countsTheAgeFromTheLastUse() = runTest {
        cache.write(URL, content)
        time = 5_000L
        cache.read(URL)

        cache.removeUnusedSince(threshold = 4_000L)
        assertContentEquals(content.bytes, cache.read(URL)?.bytes)

        cache.removeUnusedSince(threshold = 6_000L)
        assertNull(cache.read(URL))
    }
}
