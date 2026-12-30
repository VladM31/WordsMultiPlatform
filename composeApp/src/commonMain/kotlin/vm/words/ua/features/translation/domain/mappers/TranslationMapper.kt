package vm.words.ua.features.translation.domain.mappers

import kotlinx.datetime.Instant
import kotlinx.serialization.json.Json
import vm.words.ua.core.net.exceptions.ApiException
import vm.words.ua.features.translation.net.responds.TranslationLimitRespond
import kotlin.time.Duration.Companion.seconds

private val json = Json { ignoreUnknownKeys = true }

/**
 * The moment from the body of a 429 answer; the waiting time of the body or of the `Retry-After` header
 * counted from [now] when the moment itself is absent.
 */
internal fun ApiException.toRetryAt(now: Instant): Instant? {
    val limit = body.toTranslationLimit()
    limit?.retryAt?.let { return it }
    val waitSeconds = limit?.retryAfterSeconds ?: retryAfterSeconds ?: return null
    return now + waitSeconds.seconds
}

// a proxy may answer 429 with a text or an empty body, then only the header is left
private fun String.toTranslationLimit(): TranslationLimitRespond? = try {
    json.decodeFromString<TranslationLimitRespond>(this)
} catch (_: IllegalArgumentException) {
    null
}
