package vm.words.ua.features.translation.net.responds

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

/** Body of the 429 answer of the translation: the moment the daily counter starts over. */
@Serializable
data class TranslationLimitRespond(
    val retryAt: Instant? = null,
    val retryAfterSeconds: Long? = null,
)
