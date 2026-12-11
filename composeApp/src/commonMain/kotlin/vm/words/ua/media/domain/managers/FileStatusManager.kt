package vm.words.ua.media.domain.managers

import vm.words.ua.core.net.responds.FileStatus

interface FileStatusManager {

    /** One batch request for all files. Missing or inaccessible files are absent in the result. */
    suspend fun findStatuses(fileNames: Collection<String>): Map<String, FileStatus>
}
