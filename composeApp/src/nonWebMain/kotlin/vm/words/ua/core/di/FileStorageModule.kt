package vm.words.ua.core.di

import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CoroutineDispatcher
import okio.FileSystem
import okio.Path
import okio.SYSTEM
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.database.AppDatabase
import vm.words.ua.exercise.domain.managers.ExerciseEventStore
import vm.words.ua.exercise.domain.managers.impls.DatabaseExerciseEventStore
import vm.words.ua.media.domain.managers.MediaCache
import vm.words.ua.media.domain.managers.impl.FileMediaCache
import vm.words.ua.playlist.domain.managers.OfflinePlayLists
import vm.words.ua.playlist.domain.managers.PlayListStore
import vm.words.ua.playlist.domain.managers.impl.DatabasePlayListStore
import vm.words.ua.playlist.domain.managers.impl.OfflinePlayListsImpl

internal const val DATABASE_NAME = "words.db"
internal const val MEDIA_DIRECTORY = "media"

/** The part of the offline storage shared by Android, iOS and desktop; they differ only in the arguments. */
internal fun fileStorageModule(
    createDriver: () -> SqlDriver,
    cacheDirectory: () -> Path,
    filesDirectory: () -> Path,
    dispatcher: CoroutineDispatcher,
) = DI.Module("fileStorageModule") {
    bind<AppDatabase>() with singleton { AppDatabase(createDriver()) }

    bind<MediaCache>() with singleton {
        val userCacheManager = instance<UserCacheManager>()
        FileMediaCache(
            database = instance(),
            fileSystem = FileSystem.SYSTEM,
            cacheDirectory = cacheDirectory() / MEDIA_DIRECTORY,
            keptDirectory = filesDirectory() / MEDIA_DIRECTORY,
            userId = userCacheManager::userIdOrNull,
            dispatcher = dispatcher,
        )
    }

    bind<ExerciseEventStore>() with singleton {
        DatabaseExerciseEventStore(database = instance(), dispatcher = dispatcher)
    }

    bind<PlayListStore>() with singleton {
        val userCacheManager = instance<UserCacheManager>()
        DatabasePlayListStore(
            database = instance(),
            userId = userCacheManager::userIdOrNull,
            dispatcher = dispatcher,
        )
    }

    bind<OfflinePlayLists>() with singleton {
        OfflinePlayListsImpl(
            store = instance(),
            cache = instance(),
            contentManager = instance(),
            settingsManager = instance(),
            scope = instance("appScope"),
        )
    }
}

private fun UserCacheManager.userIdOrNull(): String? = runCatching { user.id }.getOrNull()
