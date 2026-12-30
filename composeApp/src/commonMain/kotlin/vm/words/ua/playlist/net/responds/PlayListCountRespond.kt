package vm.words.ua.playlist.net.responds

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language

@Serializable
data class PlayListCountRespond(
    val id: String,
    val userId: String,
    val name: String,
    val createdAt: String,
    val count: Long,
    val tags: Set<String>?,
    val cefrs: Set<CEFR>?,
    val language: Language?,
    val translateLanguage: Language?,
    val pinnedAt: Instant?,
    val lastReadDate: Instant? = null,
    /** When the copy on the device came from the server; null for an answer of the server itself. */
    @Transient
    val savedAt: Instant? = null,
)