package vm.words.ua.words.ui.vms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vm.words.ua.core.domain.managers.ByteContentManager
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.subscribes.domain.managers.SubscribeCacheManager
import vm.words.ua.words.domain.managers.SoundManager
import vm.words.ua.words.domain.managers.UserWordManager
import vm.words.ua.words.domain.models.DeleteUserWord
import vm.words.ua.words.domain.models.filters.UserWordFilter
import vm.words.ua.words.ui.actions.WordDetailsAction
import vm.words.ua.words.ui.states.WordDetailsState
import kotlin.time.Duration.Companion.milliseconds

class WordDetailsViewModel(
    private val byteContentManager: ByteContentManager,
    private val soundManager: SoundManager,
    private val userWordManager: UserWordManager,
    private val subscribeManager: SubscribeCacheManager
) : ViewModel() {

    private val mutableState = MutableStateFlow(WordDetailsState())
    val state: StateFlow<WordDetailsState> = mutableState

    fun sent(action: WordDetailsAction) {
        when (action) {
            is WordDetailsAction.Init -> fetchUserWord(action)
            is WordDetailsAction.Delete -> handleDelete()
            is WordDetailsAction.PlaySound -> playSound()
            is WordDetailsAction.Reload -> handleReload()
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
                        getContent(action.word.imageLink)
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
        mutableState.value = mutableState.value.copy(isPlayingSound = true)
        viewModelScope.launch {
            try {
                mutableState.value.sound?.let {
                    soundManager.playSound(it)
                    delay(1500.milliseconds)
                }

            } catch (e: Exception) {
                mutableState.value = mutableState.value.copy(
                    errorMessage = ErrorMessage(e.message ?: "Error playing sound")
                )
                e.printStackTrace()
            } finally {
                mutableState.value = mutableState.value.copy(isPlayingSound = false)
            }
        }
    }
}