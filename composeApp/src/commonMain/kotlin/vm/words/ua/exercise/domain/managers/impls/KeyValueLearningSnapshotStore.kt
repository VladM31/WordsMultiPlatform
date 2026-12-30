package vm.words.ua.exercise.domain.managers.impls

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import vm.words.ua.exercise.domain.managers.LearningSnapshotStore
import vm.words.ua.exercise.domain.models.data.LearningSnapshot
import vm.words.ua.utils.storage.AppStorage
import vm.words.ua.utils.storage.managers.KeyValueStorage
import vm.words.ua.utils.storage.models.StorageSecurity

private const val STORAGE_NAME = "learning_snapshot"

/** A broken or unavailable storage only means there is nothing saved. */
internal class KeyValueLearningSnapshotStore : LearningSnapshotStore {

    private val storage: KeyValueStorage by lazy {
        AppStorage.create(STORAGE_NAME, StorageSecurity.NON_SECURITY)
    }
    private val json = Json { ignoreUnknownKeys = true }

    override fun find(userId: String): LearningSnapshot? = runCatching {
        storage.getString(userId)?.let { json.decodeFromString<LearningSnapshot>(it) }
    }.getOrNull()

    override fun save(userId: String, snapshot: LearningSnapshot) {
        runCatching { storage.putString(userId, json.encodeToString(snapshot)) }
            .onFailure { it.printStackTrace() }
    }

    override fun remove(userId: String) {
        runCatching { storage.remove(userId) }.onFailure { it.printStackTrace() }
    }
}
