package vm.words.ua.media.domain.managers.impl

import vm.words.ua.core.net.client.FileApiClient
import vm.words.ua.core.net.responds.FileStatus
import vm.words.ua.media.domain.managers.FileStatusManager

class FileStatusManagerImpl(
    private val fileClient: FileApiClient
) : FileStatusManager {

    override suspend fun findStatuses(fileNames: Collection<String>): Map<String, FileStatus> {
        return fileClient.getStatuses(fileNames).associate { it.fileName to it.status }
    }
}
