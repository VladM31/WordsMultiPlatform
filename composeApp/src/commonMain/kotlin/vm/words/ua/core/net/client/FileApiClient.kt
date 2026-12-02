package vm.words.ua.core.net.client

import vm.words.ua.core.net.requests.AudioGenerationRequest
import vm.words.ua.core.net.requests.SaveFileRequest
import vm.words.ua.core.net.responds.FileStatusRespond
import vm.words.ua.core.net.responds.UploadRespond

interface FileApiClient {
    suspend fun uploadFile(request: SaveFileRequest): UploadRespond

    suspend fun textToAudioFile(request: AudioGenerationRequest): UploadRespond

    /** One batch request for many files. Missing or inaccessible files are absent in the result. */
    suspend fun getStatuses(fileNames: Collection<String>): List<FileStatusRespond>
}
