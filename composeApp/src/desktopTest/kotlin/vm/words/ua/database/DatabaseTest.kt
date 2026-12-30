package vm.words.ua.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import vm.words.ua.exercise.domain.managers.impls.DatabaseExerciseEventStore
import vm.words.ua.exercise.domain.models.enums.ExerciseEventType
import vm.words.ua.playlist.domain.managers.impl.DatabasePlayListStore
import vm.words.ua.playlist.domain.models.SavedPlayList
import vm.words.ua.playlist.net.responds.PlayListCountRespond
import vm.words.ua.playlist.playList
import kotlin.test.Test
import kotlin.test.assertEquals

class DatabaseTest {

    @Test
    fun migratesTheFirstVersion() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        driver.execute(
            null,
            "CREATE TABLE media_file (user_id TEXT NOT NULL, url TEXT NOT NULL, file_name TEXT NOT NULL, " +
                "size INTEGER NOT NULL, last_used_at INTEGER NOT NULL, PRIMARY KEY (user_id, url))",
            0,
        )
        driver.execute(null, "INSERT INTO media_file VALUES ('u', 'url', 'name', 1, 1)", 0)

        AppDatabase.Schema.migrate(driver, 1, AppDatabase.Schema.version).value
        val database = AppDatabase(driver)

        assertEquals(0L, database.mediaFileQueries.find("u", "url").executeAsOne().is_saved)
        assertEquals(emptyList(), database.savedPlayListQueries.findAll("u").executeAsList())
        assertEquals(emptyList(), database.exerciseEventQueries.findAll("u").executeAsList())
        driver.close()
    }

    @Test
    fun keepsTheQueueInOrder() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        AppDatabase.Schema.create(driver).value
        val store = DatabaseExerciseEventStore(AppDatabase(driver), Dispatchers.Default)

        store.add("u", ExerciseEventType.START, "t", "first", 1)
        store.add("u", ExerciseEventType.WORD, "t", "second", 2)
        store.add("u", ExerciseEventType.END, "t", "third", 3)
        val ids = store.findAll("u").map { it.id }
        store.remove(listOf(ids[0]))
        store.markFailed(listOf(ids[1]))

        val left = store.findAll("u")
        assertEquals(listOf("second", "third"), left.map { it.payload })
        assertEquals(listOf(true, false), left.map { it.isFailed })
        driver.close()
    }

    @Test
    fun readsBackASavedPlayList() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        AppDatabase.Schema.create(driver).value
        var user = "first"
        val store = DatabasePlayListStore(AppDatabase(driver), { user }, Dispatchers.Default)
        val details = playList("a", isPinned = true)
        val saved = SavedPlayList(
            summary = PlayListCountRespond(
                id = "a",
                userId = "first",
                name = "a",
                createdAt = details.createdAt,
                count = 1,
                tags = null,
                cefrs = null,
                language = null,
                translateLanguage = null,
                pinnedAt = details.pinnedAt,
            ),
            details = details,
            openedAt = 1,
            syncedAt = 1,
        )

        store.save(saved)

        assertEquals(listOf(saved), store.findAll())
        user = "second"
        assertEquals(emptyList(), store.findAll())
        driver.close()
    }
}
