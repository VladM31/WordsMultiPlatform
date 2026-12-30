package vm.words.ua.settings.domain.managers.impls

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import vm.words.ua.settings.domain.managers.FeedbackSettingsManager
import vm.words.ua.settings.domain.models.FeedbackSettings
import vm.words.ua.settings.domain.models.enums.VibrationStrength
import vm.words.ua.utils.storage.AppStorage
import vm.words.ua.utils.storage.managers.KeyValueStorage
import vm.words.ua.utils.storage.models.StorageSecurity

internal class FeedbackSettingsManagerImpl : FeedbackSettingsManager {

    private val storage: KeyValueStorage by lazy {
        AppStorage.create(STORAGE_NAME, StorageSecurity.NON_SECURITY)
    }

    private val mutableSettings = MutableStateFlow(load())
    override val settings: StateFlow<FeedbackSettings> = mutableSettings.asStateFlow()

    override fun update(transform: (FeedbackSettings) -> FeedbackSettings) {
        mutableSettings.update { current -> transform(current).normalized() }
        save(mutableSettings.value)
    }

    private fun FeedbackSettings.normalized() = copy(
        wordVolumePercent = wordVolumePercent.coerceIn(
            FeedbackSettings.MIN_VOLUME_PERCENT,
            FeedbackSettings.MAX_VOLUME_PERCENT
        ),
        exerciseVolumePercent = exerciseVolumePercent.coerceIn(
            FeedbackSettings.MIN_VOLUME_PERCENT,
            FeedbackSettings.MAX_VOLUME_PERCENT
        )
    )

    /** A broken or unavailable storage must not break the app: the defaults are used instead. */
    private fun load(): FeedbackSettings {
        val defaults = FeedbackSettings()
        return runCatching {
            FeedbackSettings(
                isVibrationEnabled = storage.getBoolean(KEY_VIBRATION, defaults.isVibrationEnabled),
                isInterfaceVibrationEnabled = storage.getBoolean(
                    KEY_INTERFACE_VIBRATION,
                    defaults.isInterfaceVibrationEnabled
                ),
                isExerciseVibrationEnabled = storage.getBoolean(
                    KEY_EXERCISE_VIBRATION,
                    defaults.isExerciseVibrationEnabled
                ),
                vibrationStrength = storage.getString(KEY_STRENGTH)
                    ?.let { name -> VibrationStrength.entries.firstOrNull { it.name == name } }
                    ?: defaults.vibrationStrength,
                wordVolumePercent = storage.getInt(KEY_WORD_VOLUME, defaults.wordVolumePercent),
                exerciseVolumePercent = storage.getInt(KEY_EXERCISE_VOLUME, defaults.exerciseVolumePercent)
            ).normalized()
        }.getOrDefault(defaults)
    }

    private fun save(settings: FeedbackSettings) {
        runCatching {
            storage.putBoolean(KEY_VIBRATION, settings.isVibrationEnabled)
            storage.putBoolean(KEY_INTERFACE_VIBRATION, settings.isInterfaceVibrationEnabled)
            storage.putBoolean(KEY_EXERCISE_VIBRATION, settings.isExerciseVibrationEnabled)
            storage.putString(KEY_STRENGTH, settings.vibrationStrength.name)
            storage.putInt(KEY_WORD_VOLUME, settings.wordVolumePercent)
            storage.putInt(KEY_EXERCISE_VOLUME, settings.exerciseVolumePercent)
        }
    }

    private companion object {
        const val STORAGE_NAME = "feedback_settings"
        const val KEY_VIBRATION = "vibration_enabled"
        const val KEY_INTERFACE_VIBRATION = "interface_vibration_enabled"
        const val KEY_EXERCISE_VIBRATION = "exercise_vibration_enabled"
        const val KEY_STRENGTH = "vibration_strength"
        const val KEY_WORD_VOLUME = "word_volume_percent"
        const val KEY_EXERCISE_VOLUME = "exercise_volume_percent"
    }
}
