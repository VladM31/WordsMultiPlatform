package vm.words.ua.core.net.utils

import kotlinx.coroutines.delay
import vm.words.ua.core.net.client.FileApiClient
import vm.words.ua.core.net.exceptions.FileFailedException
import vm.words.ua.core.net.exceptions.FileNotReadyException
import vm.words.ua.core.net.exceptions.FileRejectedException
import vm.words.ua.core.net.responds.FileStatus
import vm.words.ua.core.net.responds.UploadRespond
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

private const val FAST_POLL_COUNT = 3
private val FAST_POLL_DELAY = 2.seconds
private val SLOW_POLL_DELAY = 10.seconds
private val WAIT_TIMEOUT = 2.minutes

/**
 * Waits until the uploaded file is validated and returns its name.
 * The first polls are frequent because validation usually takes seconds, then the server period (10 sec) is used.
 *
 * @throws FileRejectedException the content did not pass validation
 * @throws FileFailedException validation failed technically or the file is not available
 * @throws FileNotReadyException the file is still not validated after the timeout
 */
suspend fun FileApiClient.awaitDone(uploaded: UploadRespond): String {
    val fileName = uploaded.fileName
    val startedAt = TimeSource.Monotonic.markNow()
    var status = uploaded.status
    var attempt = 0
    while (status.isWaiting) {
        if (startedAt.elapsedNow() > WAIT_TIMEOUT) {
            throw FileNotReadyException(fileName)
        }
        delay(if (attempt < FAST_POLL_COUNT) FAST_POLL_DELAY else SLOW_POLL_DELAY)
        attempt++
        // A file that is absent in the answer is not available for this user
        status = getStatuses(listOf(fileName))
            .firstOrNull { it.fileName == fileName }
            ?.status
            ?: FileStatus.FAILED
    }
    return when (status) {
        FileStatus.DONE -> fileName
        FileStatus.REJECTED -> throw FileRejectedException(fileName)
        else -> throw FileFailedException(fileName)
    }
}
