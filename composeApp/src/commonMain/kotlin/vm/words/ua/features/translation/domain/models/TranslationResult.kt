package vm.words.ua.features.translation.domain.models

import kotlinx.datetime.Instant

sealed interface TranslationResult {
    data class Success(val text: String, val usage: TranslationUsage) : TranslationResult

    /** [retryAt] is when the backend accepts the next request; null if it did not say. */
    data class LimitReached(val retryAt: Instant?) : TranslationResult
}
