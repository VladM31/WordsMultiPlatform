package vm.words.ua.words.ui.vms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.core.net.exceptions.ApiException
import vm.words.ua.core.net.exceptions.FileNotReadyException
import vm.words.ua.core.net.responds.FileStatus
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.FileStatusManager
import vm.words.ua.media.domain.managers.HapticFeedbackManager
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.HapticEvent
import vm.words.ua.media.domain.models.enums.SoundCategory
import vm.words.ua.subscribes.domain.managers.SubscribeCacheManager
import vm.words.ua.words.domain.managers.UserWordManager
import vm.words.ua.words.domain.models.DeleteUserWord
import vm.words.ua.words.domain.models.filters.UserWordFilter
import vm.words.ua.words.ui.actions.WordDetailsAction
import vm.words.ua.words.ui.states.WordDetailsState
import vm.words.ua.words.ui.states.WordImageIssue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val FAST_POLL_COUNT = 3
private val FAST_POLL_DELAY = 2.seconds
private val SLOW_POLL_DELAY = 10.seconds

class WordDetailsViewModel(
    private val byteContentManager: ByteContentManager,
    private val fileStatusManager: FileStatusManager,
    private val soundManager: SoundManager,
    private val hapticFeedbackManager: HapticFeedbackManager,
    private val userWordManager: UserWordManager,
    private val subscribeManager: SubscribeCacheManager
) : ViewModel() {

    private val mutableState = MutableStateFlow(WordDetailsState())
    val state: StateFlow<WordDetailsState> = mutableState

    private var imagePollJob: Job? = null

    init {
        observePlayback()
    }

    fun sent(action: WordDetailsAction) {
        when (action) {
            is WordDetailsAction.Init -> fetchUserWord(action)
            is WordDetailsAction.Delete -> handleDelete()
            is WordDetailsAction.PlaySound -> playSound()
            is WordDetailsAction.Reload -> handleReload()
            is WordDetailsAction.SetTranslationLanguage -> mutableState.update {
                it.copy(translationLanguage = action.value)
            }
        }
    }

    private fun handleReload() {
        val userWord = state.value.userWord ?: return
        mutableState.update { it.copy(isLoading = true, isReloaded = true) }
        viewModelScope.launch(Dispatchers.Default) {
            val newUserWord = userWordManager.findBy(
                UserWordFilter(
                    userWordIds = listOf(userWord.id),
                )
            ).content.firstOrNull() ?: return@launch
            mutableState.update { it.copy(isInited = false) }
            fetchUserWord(WordDetailsAction.Init(newUserWord, newUserWord.word))
        }.invokeOnCompletion {
            if (it != null) {
                mutableState.value = mutableState.value.copy(
                    errorMessage = ErrorMessage(it.message ?: "Error reloading word")
                )
                it.printStackTrace()
            }
            mutableState.update { s -> s.copy(isLoading = false) }
        }
    }

    private fun fetchUserWord(action: WordDetailsAction.Init) {
        if (state.value.isInited){
            return
        }
        val isLoading = action.word.imageLink.isNullOrBlank().not()
                || action.word.soundLink.isNullOrBlank().not()

        val previousWord = state.value.word

        // Слово показываем сразу: картинка и аудио догружаются отдельно и не блокируют экран
        mutableState.value = mutableState.value.copy(
            isLoading = false,
            isInited = true,
            userWord = action.userWord,
            word = action.word
        )

        if (isLoading.not()) {
            return
        }

        mutableState.value = mutableState.value.copy(isLoading = true)

        viewModelScope.launch(Dispatchers.Default) {
            try {
                val isActiveSubscribe = subscribeManager.isActiveSubscribe()
                if (isActiveSubscribe.not()) {
                    return@launch
                }

                val imageTask = async {
                    if (previousWord?.imageLink != action.word.imageLink) {
                        getImage(action.word.imageLink)
                    } else {
                        state.value.image
                    }
                }
                val soundTask = async {
                    if (previousWord?.soundLink != action.word.soundLink) {
                        getContent(action.word.soundLink)
                    } else {
                        state.value.sound
                    }
                }

                mutableState.update {
                    it.copy(
                        image = imageTask.await(),
                        sound = soundTask.await(),
                        isActiveSubscribe = isActiveSubscribe
                    )
                }
                if (state.value.imageIssue == WordImageIssue.PENDING) {
                    startImagePolling(action.word.imageLink)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                mutableState.update {
                    it.copy(errorMessage = ErrorMessage(e.message ?: "Error loading image"))
                }
            } finally {
                mutableState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * The image is validated on the server for minutes, so a pending file is shown as a loader and polled.
     * Rejected and failed files are shown as an error placeholder.
     */
    private suspend fun getImage(link: String?): ByteContent? {
        mutableState.update { it.copy(imageIssue = null) }
        if (link.isNullOrBlank()) {
            return null
        }
        return try {
            byteContentManager.downloadByteContent(link)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FileNotReadyException) {
            mutableState.update { it.copy(imageIssue = WordImageIssue.PENDING) }
            null
        } catch (e: ApiException) {
            e.printStackTrace()
            resolveMissingImage(link)
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /** An error for a validated file is not a plain absence, the status tells whether it is waiting or rejected. */
    private suspend fun resolveMissingImage(link: String) {
        val status = requestStatus(fileNameOf(link))
        val issue = when {
            status.isWaiting -> WordImageIssue.PENDING
            status == FileStatus.REJECTED -> WordImageIssue.REJECTED
            status == FileStatus.FAILED -> WordImageIssue.FAILED
            else -> null
        }
        mutableState.update { it.copy(imageIssue = issue) }
    }

    private fun startImagePolling(link: String?) {
        imagePollJob?.cancel()
        if (link.isNullOrBlank()) {
            return
        }
        val fileName = fileNameOf(link)
        imagePollJob = viewModelScope.launch(Dispatchers.Default) {
            var attempt = 0
            while (state.value.imageIssue == WordImageIssue.PENDING) {
                delay(pollDelay(attempt))
                attempt++
                applyImageStatus(link, requestStatus(fileName))
            }
        }
    }

    private suspend fun applyImageStatus(link: String, status: FileStatus) {
        when (status) {
            FileStatus.DONE -> showReadyImage(link)
            FileStatus.REJECTED -> mutableState.update { it.copy(imageIssue = WordImageIssue.REJECTED) }
            FileStatus.FAILED -> mutableState.update { it.copy(imageIssue = WordImageIssue.FAILED) }
            else -> Unit
        }
    }

    /** DONE with a failed download is an error on the server side, the next poll just repeats the request. */
    private suspend fun showReadyImage(link: String) {
        val content = getContent(link) ?: return
        mutableState.update { it.copy(image = content, imageIssue = null) }
    }

    /** A network error must not stop the polling, so it is treated as "still pending". */
    private suspend fun requestStatus(fileName: String): FileStatus {
        return try {
            // A file that is absent in the answer is not available for this user
            fileStatusManager.findStatuses(listOf(fileName))[fileName] ?: FileStatus.FAILED
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            FileStatus.PENDING
        }
    }

    private fun pollDelay(attempt: Int): Duration {
        return if (attempt < FAST_POLL_COUNT) FAST_POLL_DELAY else SLOW_POLL_DELAY
    }

    private fun fileNameOf(link: String): String = link.substringAfterLast('/')

    /** Ошибка загрузки одного файла не должна отбрасывать второй, поэтому возвращаем null */
    private suspend fun getContent(link: String?): ByteContent? {
        if (link.isNullOrBlank()) {
            return null
        }
        return try {
            byteContentManager.downloadByteContent(link)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    private fun handleDelete() {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                userWordManager.delete(
                    listOf(
                        DeleteUserWord(
                            state.value.userWord?.id.orEmpty(),
                            state.value.word?.id.orEmpty()
                        )
                    )
                )
                mutableState.value = mutableState.value.copy(isDeleted = true)
            } catch (e: Exception) {
                e.printStackTrace()
                mutableState.value = mutableState.value.copy(
                    errorMessage = ErrorMessage(e.message ?: "Error deleting word")
                )
            }
        }
    }

    private fun playSound() {
        if (mutableState.value.sound == null) {
            return
        }
        val sound = mutableState.value.sound ?: return
        hapticFeedbackManager.perform(HapticEvent.UI_TAP)
        viewModelScope.launch {
            try {
                // The play button is a toggle: a second tap while the sound is playing stops it
                if (soundManager.isPlaying.value) {
                    soundManager.stopSound()
                    return@launch
                }
                soundManager.playSound(sound, SoundCategory.WORD)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutableState.update {
                    it.copy(errorMessage = ErrorMessage(e.message ?: "Error playing sound"))
                }
                e.printStackTrace()
            }
        }
    }

    /** The flag follows the real playback, so it is reset when the sound ends, not after a fixed delay. */
    private fun observePlayback() {
        viewModelScope.launch {
            soundManager.isPlaying.collect { isPlaying ->
                mutableState.update { it.copy(isPlayingSound = isPlaying) }
            }
        }
    }
}