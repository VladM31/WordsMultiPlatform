package vm.words.ua.core.domain.managers.impl

import vm.words.ua.core.domain.managers.FileStatusManager
import vm.words.ua.core.net.client.FileApiClient
import vm.words.ua.core.net.responds.FileStatus

class FileStatusManagerImpl(
    private val fileClient: FileApiClient
) : FileStatusManager {

    override suspend fun findStatuses(fileNames: Collection<String>): Map<String, FileStatus> {
        return fileClient.getStatuses(fileNames).associate { it.fileName to it.status }
    }
}
