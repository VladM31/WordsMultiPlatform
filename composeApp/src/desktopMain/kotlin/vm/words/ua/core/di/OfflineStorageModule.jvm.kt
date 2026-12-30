package vm.words.ua.core.di

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.kodein.di.DI
import vm.words.ua.database.AppDatabase
import java.io.File
import java.util.Properties

private const val APP_DIRECTORY = ".words"
private const val CACHE_DIRECTORY = "cache"

// The user home: an installed application may have no right to write next to itself
private val appDirectory: File
    get() = File(System.getProperty("user.home"), APP_DIRECTORY).apply { mkdirs() }

actual val offlineStorageModule: DI.Module = fileStorageModule(
    createDriver = {
        JdbcSqliteDriver(
            url = "jdbc:sqlite:${File(appDirectory, DATABASE_NAME).absolutePath}",
            properties = Properties(),
            schema = AppDatabase.Schema,
        )
    },
    cacheDirectory = { File(appDirectory, CACHE_DIRECTORY).toOkioPath() },
    filesDirectory = { appDirectory.toOkioPath() },
    dispatcher = Dispatchers.IO,
)
