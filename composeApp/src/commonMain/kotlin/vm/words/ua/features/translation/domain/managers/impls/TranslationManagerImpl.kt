package vm.words.ua.features.translation.domain.managers.impls

import kotlinx.datetime.Clock
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.net.exceptions.ApiException
import vm.words.ua.features.translation.domain.managers.TranslationManager
import vm.words.ua.features.translation.domain.mappers.toRetryAt
import vm.words.ua.features.translation.domain.models.TranslationResult
import vm.words.ua.features.translation.domain.models.TranslationUsage
import vm.words.ua.features.translation.net.clients.TranslationClient
import vm.words.ua.features.translation.net.requests.TranslationRequest

class TranslationManagerImpl(
    private val translationClient: TranslationClient,
    private val userCacheManager: UserCacheManager
) : TranslationManager {

    override suspend fun translate(text: String, from: Language, to: Language): TranslationResult {
        val request = TranslationRequest(from = from.name, to = to.name, text = text.trim())

        return try {
            val respond = translationClient.translate(userCacheManager.token.value, request)
            TranslationResult.Success(
                text = respond.text,
                usage = TranslationUsage(usedToday = respond.usedToday, dailyLimit = respond.dailyLimit)
            )
        } catch (e: ApiException) {
            if (e.isTooManyRequests.not()) {
                throw e
            }
            TranslationResult.LimitReached(retryAt = e.toRetryAt(Clock.System.now()))
        }
    }
}
