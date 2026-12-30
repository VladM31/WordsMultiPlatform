package vm.words.ua.features.translation.domain.models

/** Translations spent today out of the limit that the backend grants to the user. */
data class TranslationUsage(
    val usedToday: Long,
    val dailyLimit: Int,
)
