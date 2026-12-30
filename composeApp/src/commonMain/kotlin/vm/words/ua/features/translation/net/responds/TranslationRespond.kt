package vm.words.ua.features.translation.net.responds

import kotlinx.serialization.Serializable

@Serializable
data class TranslationRespond(
    val text: String = "",
    val usedToday: Long = 0,
    val dailyLimit: Int = 0,
)
