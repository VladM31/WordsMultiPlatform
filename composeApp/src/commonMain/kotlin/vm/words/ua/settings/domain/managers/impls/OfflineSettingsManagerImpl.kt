package vm.words.ua.settings.domain.managers.impls

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vm.words.ua.settings.domain.managers.OfflineSettingsManager
import vm.words.ua.settings.domain.models.OfflineSettings
import vm.words.ua.utils.storage.AppStorage
import vm.words.ua.utils.storage.managers.KeyValueStorage
import vm.words.ua.utils.storage.models.StorageSecurity

private const val STORAGE_NAME = "offline_settings"
private const val KEY_PINNED_LIMIT = "pinned_limit"
private const val KEY_OTHER_LIMIT = "other_limit"
private const val KEY_MEDIA_DAYS = "media_days"

/** The stored form of "no limit". */
private const val UNLIMITED = -1

internal class OfflineSettingsManagerImpl : OfflineSettingsManager {

    private val storage: KeyValueStorage by lazy {
        AppStorage.create(STORAGE_NAME, StorageSecurity.NON_SECURITY)
    }

    private val mutableSettings = MutableStateFlow(load())
    override val settings: StateFlow<OfflineSettings> = mutableSettings.asStateFlow()

    override fun update(transform: (OfflineSettings) -> OfflineSettings) {
        mutableSettings.update(transform)
        save(mutableSettings.value)
    }

    /** A broken or unavailable storage must not break the app: the defaults are used instead. */
    private fun load(): OfflineSettings {
        val defaults = OfflineSettings()
        return try {
            OfflineSettings(
                pinnedLimit = storage.getInt(KEY_PINNED_LIMIT, defaults.pinnedLimit ?: UNLIMITED).toLimit(),
                otherLimit = storage.getInt(KEY_OTHER_LIMIT, defaults.otherLimit),
                mediaDays = storage.getInt(KEY_MEDIA_DAYS, defaults.mediaDays ?: UNLIMITED).toLimit(),
            )
        } catch (e: Exception) {
            e.printStackTrace()
            defaults
        }
    }

    private fun save(settings: OfflineSettings) {
        try {
            storage.putInt(KEY_PINNED_LIMIT, settings.pinnedLimit ?: UNLIMITED)
            storage.putInt(KEY_OTHER_LIMIT, settings.otherLimit)
            storage.putInt(KEY_MEDIA_DAYS, settings.mediaDays ?: UNLIMITED)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun Int.toLimit(): Int? = takeIf { it != UNLIMITED }
}
