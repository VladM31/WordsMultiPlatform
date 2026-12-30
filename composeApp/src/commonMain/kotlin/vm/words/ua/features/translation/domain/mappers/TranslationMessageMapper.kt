package vm.words.ua.features.translation.domain.mappers

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import vm.words.ua.core.utils.toFormatTime
import vm.words.ua.features.translation.domain.models.TranslationResult
import kotlin.time.Duration.Companion.minutes

internal const val TRANSLATION_FAILED_MESSAGE = "Translation failed. Please try again"

private const val MINUTES_IN_HOUR = 60L

/** Says when the next translation is allowed. */
internal fun TranslationResult.LimitReached.toMessage(): String {
    val retryAt = retryAt ?: return "Translation limit is reached. Try again later"
    return "Translation limit is reached. Try again in ${formatWaitUntil(retryAt)}, at ${retryAt.toFormatTime()}"
}

private fun formatWaitUntil(retryAt: Instant): String {
    // rounded up, so the message never promises a moment that is earlier than the real one
    val totalMinutes = (retryAt - Clock.System.now() + 1.minutes).inWholeMinutes.coerceAtLeast(1)
    val hours = totalMinutes / MINUTES_IN_HOUR
    val minutes = totalMinutes % MINUTES_IN_HOUR
    if (hours == 0L) {
        return "$minutes min"
    }
    return "$hours h $minutes min"
}
