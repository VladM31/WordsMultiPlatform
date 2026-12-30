package vm.words.ua.features.translation.net.requests

import kotlinx.serialization.Serializable

@Serializable
data class TranslationRequest(
    val from: String,
    val to: String,
    val text: String,
)
