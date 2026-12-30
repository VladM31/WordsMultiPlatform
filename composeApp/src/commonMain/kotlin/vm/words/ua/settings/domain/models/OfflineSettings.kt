package vm.words.ua.settings.domain.models

/**
 * How much the device keeps for the work without network.
 *
 * @param pinnedLimit saved pinned playlists, null keeps all of them
 * @param otherLimit saved playlists without a pin
 * @param mediaDays how long an unused file outside the saved playlists lives, null keeps it forever
 */
data class OfflineSettings(
    val pinnedLimit: Int? = DEFAULT_LIMIT,
    val otherLimit: Int = DEFAULT_LIMIT,
    val mediaDays: Int? = DEFAULT_MEDIA_DAYS,
) {
    companion object {
        const val DEFAULT_LIMIT = 10
        const val DEFAULT_MEDIA_DAYS = 30

        val PINNED_LIMITS: List<Int?> = listOf(0, 5, 10, 20, null)
        val OTHER_LIMITS: List<Int> = listOf(0, 5, 10, 20)
        val MEDIA_DAYS: List<Int?> = listOf(1, 7, 30, 90, null)
    }
}
