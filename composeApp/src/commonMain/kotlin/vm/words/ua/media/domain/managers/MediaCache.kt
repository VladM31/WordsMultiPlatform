package vm.words.ua.media.domain.managers

import vm.words.ua.core.domain.models.ByteContent

/** Images and audio kept on the device, separately for every user. */
interface MediaCache {

    /** Returns the cached file and marks it as used, or null if there is none. */
    suspend fun read(url: String): ByteContent?

    suspend fun write(url: String, content: ByteContent)

    /**
     * Moves a cached file to the permanent storage, where it does not expire.
     *
     * @return false if the file is not cached and has to be downloaded first
     */
    suspend fun keep(url: String): Boolean

    /** Size of all files of the current user. */
    suspend fun usedBytes(): Long

    /** Deletes all files of the current user. */
    suspend fun clear()

    /** Deletes the kept files of the current user whose links are not in [urls]. */
    suspend fun removeKeptExcept(urls: Set<String>)

    /** Deletes the files of all users that were not used since [threshold] and are not kept. */
    suspend fun removeUnusedSince(threshold: Long)
}
