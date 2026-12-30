package vm.words.ua.features.translation.net.clients

import vm.words.ua.features.translation.net.requests.TranslationRequest
import vm.words.ua.features.translation.net.responds.TranslationRespond

/** Text translation of the utility service. The daily limit of a user is counted by the backend. */
interface TranslationClient {

    /** `POST /utility-api/translation`. Responds with 429 when the limit is used up. */
    suspend fun translate(token: String, request: TranslationRequest): TranslationRespond
}
