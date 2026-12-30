package vm.words.ua.media.domain.managers.impl

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import okio.ByteString.Companion.encodeUtf8
import okio.FileSystem
import okio.Path
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.database.AppDatabase
import vm.words.ua.database.Media_file
import vm.words.ua.media.domain.managers.MediaCache
import kotlin.random.Random

private const val NOT_SAVED = 0L

/**
 * Files indexed by the database: the kept ones in [keptDirectory], the rest in [cacheDirectory]. The system
 * may delete the files of a cache directory at any moment, so a record without a file is simply dropped.
 *
 * @param userId the current user, null when nobody is logged in and nothing has to be cached
 * @param dispatcher runs the blocking file and database calls
 */
class FileMediaCache(
    database: AppDatabase,
    private val fileSystem: FileSystem,
    private val cacheDirectory: Path,
    private val keptDirectory: Path,
    private val userId: () -> String?,
    private val dispatcher: CoroutineDispatcher,
    private val clock: Clock = Clock.System,
) : MediaCache {

    private val queries = database.mediaFileQueries

    override suspend fun read(url: String): ByteContent? = withContext(dispatcher) {
        val user = userId() ?: return@withContext null
        val file = findExisting(user, url) ?: return@withContext null
        val bytes = fileSystem.read(pathOf(file)) { readByteArray() }
        queries.touch(now(), user, url)
        ByteContent(bytes)
    }

    override suspend fun write(url: String, content: ByteContent): Unit = withContext(dispatcher) {
        val user = userId() ?: return@withContext
        val fileName = "$user $url".encodeUtf8().sha256().hex()
        val isSaved = queries.find(user, url).executeAsOneOrNull()?.is_saved ?: NOT_SAVED
        writeFile(directoryOf(isSaved), fileName, content.bytes)
        queries.save(user, url, fileName, content.bytes.size.toLong(), now(), isSaved)
    }

    override suspend fun keep(url: String): Boolean = withContext(dispatcher) {
        val user = userId() ?: return@withContext false
        val file = findExisting(user, url) ?: return@withContext false
        if (file.is_saved == NOT_SAVED) {
            fileSystem.createDirectories(keptDirectory)
            fileSystem.atomicMove(pathOf(file), keptDirectory / file.file_name)
            queries.markSaved(user, url)
        }
        true
    }

    override suspend fun usedBytes(): Long = withContext(dispatcher) {
        val user = userId() ?: return@withContext 0L
        queries.usedBytes(user).executeAsOne()
    }

    override suspend fun clear(): Unit = withContext(dispatcher) {
        val user = userId() ?: return@withContext
        queries.findByUser(user).executeAsList().forEach { delete(it) }
    }

    override suspend fun removeKeptExcept(urls: Set<String>): Unit = withContext(dispatcher) {
        val user = userId() ?: return@withContext
        queries.findSaved(user).executeAsList()
            .filterNot { it.url in urls }
            .forEach { delete(it) }
    }

    override suspend fun removeUnusedSince(threshold: Long): Unit = withContext(dispatcher) {
        queries.findUnusedSince(threshold).executeAsList().forEach { delete(it) }
    }

    /** The record of a file that is still on the disk. */
    private fun findExisting(user: String, url: String): Media_file? {
        val file = queries.find(user, url).executeAsOneOrNull() ?: return null
        if (fileSystem.exists(pathOf(file))) {
            return file
        }
        queries.remove(user, url)
        return null
    }

    private fun delete(file: Media_file) {
        fileSystem.delete(pathOf(file), mustExist = false)
        queries.remove(file.user_id, file.url)
    }

    private fun directoryOf(isSaved: Long): Path = if (isSaved == NOT_SAVED) cacheDirectory else keptDirectory

    private fun pathOf(file: Media_file): Path = directoryOf(file.is_saved) / file.file_name

    /** Goes through a temporary file, so an interrupted write never leaves a half of an image behind. */
    private fun writeFile(directory: Path, fileName: String, bytes: ByteArray) {
        fileSystem.createDirectories(directory)
        val temporary = directory / "$fileName.${Random.nextLong()}.tmp"
        try {
            fileSystem.write(temporary) { write(bytes) }
            fileSystem.atomicMove(temporary, directory / fileName)
        } finally {
            fileSystem.delete(temporary, mustExist = false)
        }
    }

    private fun now(): Long = clock.now().toEpochMilliseconds()
}
