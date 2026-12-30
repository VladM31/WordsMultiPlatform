package vm.words.ua.core.di

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.kodein.di.DI
import vm.words.ua.database.AppDatabase
import vm.words.ua.utils.storage.AndroidStorageConfig

actual val offlineStorageModule: DI.Module = fileStorageModule(
    createDriver = { AndroidSqliteDriver(AppDatabase.Schema, AndroidStorageConfig.appContext, DATABASE_NAME) },
    cacheDirectory = { AndroidStorageConfig.appContext.cacheDir.toOkioPath() },
    // Not backed up: the files can be downloaded again and would exceed the backup quota
    filesDirectory = { AndroidStorageConfig.appContext.noBackupFilesDir.toOkioPath() },
    dispatcher = Dispatchers.IO,
)
