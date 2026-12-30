package vm.words.ua.core.di

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import okio.Path.Companion.toPath
import org.kodein.di.DI
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask
import platform.Foundation.numberWithBool
import vm.words.ua.database.AppDatabase

private const val KEPT_DIRECTORY = "offline"

actual val offlineStorageModule: DI.Module = fileStorageModule(
    createDriver = { NativeSqliteDriver(AppDatabase.Schema, DATABASE_NAME) },
    cacheDirectory = { systemDirectory(NSCachesDirectory).toPath() },
    filesDirectory = { keptDirectory().toPath() },
    dispatcher = Dispatchers.IO,
)

private fun systemDirectory(directory: NSSearchPathDirectory): String {
    val directories = NSSearchPathForDirectoriesInDomains(directory, NSUserDomainMask, true)
    return requireNotNull(directories.firstOrNull() as? String) { "No system directory $directory" }
}

/** Excluded from the iCloud backup: the files can be downloaded again. */
@OptIn(ExperimentalForeignApi::class)
private fun keptDirectory(): String {
    val path = "${systemDirectory(NSApplicationSupportDirectory)}/$KEPT_DIRECTORY"
    NSFileManager.defaultManager.createDirectoryAtPath(path, true, null, null)
    NSURL.fileURLWithPath(path, isDirectory = true)
        .setResourceValue(NSNumber.numberWithBool(true), NSURLIsExcludedFromBackupKey, null)
    return path
}
