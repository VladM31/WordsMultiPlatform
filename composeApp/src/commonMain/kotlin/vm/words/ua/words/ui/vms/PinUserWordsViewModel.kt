package vm.words.ua.words.ui.vms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.HapticFeedbackManager
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.HapticEvent
import vm.words.ua.media.domain.models.enums.SoundCategory
import vm.words.ua.playlist.domain.managers.PinWordPlayListManager
import vm.words.ua.playlist.domain.models.PinPlayList
import vm.words.ua.subscribes.domain.managers.SubscribeCacheManager
import vm.words.ua.words.domain.managers.UserWordManager
import vm.words.ua.words.domain.models.PinUserWord
import vm.words.ua.words.domain.models.WordByteContent
import vm.words.ua.words.domain.utils.downloadWordByteContent
import vm.words.ua.words.ui.actions.PinUserWordsAction
import vm.words.ua.words.ui.states.PinUserWordsState
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class PinUserWordsViewModel(
    private val userWordManager: UserWordManager,
    private val subscribeCacheManager: SubscribeCacheManager,
    private val byteContentManager: ByteContentManager,
    private val soundManager: SoundManager,
    private val hapticFeedbackManager: HapticFeedbackManager,
    private val pinWordPlayListManager: PinWordPlayListManager
) : ViewModel() {

    private val mutableState: MutableStateFlow<PinUserWordsState> =
        MutableStateFlow(
            PinUserWordsState(
                index = 0
            )
        )

    val state: StateFlow<PinUserWordsState> = mutableState

    init {
        observePlayback()
    }

    private fun setNewValue(factory: (PinUserWordsState) -> PinUserWordsState) {
        mutableState.value = factory(state.value)
    }

    fun sent(action: PinUserWordsAction) {
        when (action) {
            is PinUserWordsAction.Load -> {
                loadWords(action)
            }

            is PinUserWordsAction.Pin -> {
                handlePin()
            }

            is PinUserWordsAction.NextWord -> {
                nextWord()
            }

            is PinUserWordsAction.PreviousWord -> {
                previousWord()
            }

            is PinUserWordsAction.SaveFiles -> {
                saveFiles()
            }

            is PinUserWordsAction.SetImage -> {
                handleSetImage(action)
            }

            is PinUserWordsAction.SetSound -> {
                handleSetSound(action)
            }

            is PinUserWordsAction.PlaySound -> {
                handlePlaySound()
            }

            is PinUserWordsAction.AddToPlayList -> {
                handleAddToPlayList(action.playListId)
            }

            is PinUserWordsAction.GoToUserWords -> {
                handleGoToUserWords()
            }

            is PinUserWordsAction.SelectWord -> {
                moveToWord(action.value)
            }

            is PinUserWordsAction.DiscardChanges -> {
                discardChanges()
            }

            is PinUserWordsAction.DismissErrorMessage -> {
                mutableState.update { it.copy(errorMessage = null) }
            }
        }
    }

    /** The play button is a toggle: a second tap while the sound is playing stops it. */
    private fun handlePlaySound() {
        val soundUri = state.value.sound ?: return
        hapticFeedbackManager.perform(HapticEvent.UI_TAP)

        viewModelScope.launch(Dispatchers.Default) {
            try {
                if (soundManager.isPlaying.value) {
                    withContext(Dispatchers.Main) { soundManager.stopSound() }
                    return@launch
                }
                val content = soundUri.readBytes()

                withContext(Dispatchers.Main) {
                    soundManager.playSound(ByteContent(content), SoundCategory.WORD)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("PinUserWordsViewModel - handlePlaySound: ${e.message}")
            }
        }
    }

    /** The flag follows the real playback, so the button can turn into "stop" until the sound ends. */
    private fun observePlayback() {
        viewModelScope.launch {
            soundManager.isPlaying.collect { isPlaying ->
                mutableState.update { it.copy(isPlay = isPlaying) }
            }
        }
    }

    private fun handlePin() {
        // повторное нажатие во время запроса или после него дублировало бы слова пользователя
        if (state.value.words.isEmpty() || state.value.isLoading || state.value.showCompletionMenu) return
        if (rejectUnsavedChanges()) return

        setNewValue {
            it.copy(
                isLoading = true
            )
        }

        viewModelScope.launch(Dispatchers.Default) {
            val pinnedWords = try {
                userWordManager.pin(state.value.words.toPinWords())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("PinUserWordsViewModel - handlePin: ${e.message}")
                mutableState.update {
                    it.copy(
                        errorMessage = ErrorMessage(e.message ?: "Failed to pin words"),
                        isLoading = false
                    )
                }
                return@launch
            }

            hapticFeedbackManager.perform(HapticEvent.PIN_DONE)
            mutableState.value = state.value.copy(
                showCompletionMenu = true,
                pinnedUserWordIds = pinnedWords.map { it.id },
                isLoading = false
            )
        }
    }

    private fun Collection<PinUserWordsState.Word>.toPinWords(): Collection<PinUserWord> {
        return map {
            PinUserWord(
                wordId = it.wordId,
                sound = it.customSound,
                image = it.customImage
            )
        }
    }

    private fun handleAddToPlayList(playListId: String) {
        if (state.value.pinnedUserWordIds.isEmpty()) return

        setNewValue { it.copy(isLoading = true) }

        viewModelScope.launch(Dispatchers.Default) {
            try {
                val pins = state.value.pinnedUserWordIds.map { wordId ->
                    PinPlayList(
                        playListId = playListId,
                        wordId = wordId
                    )
                }
                pinWordPlayListManager.pin(pins)

                mutableState.value = state.value.copy(
                    navigateToPlayListId = playListId,
                    isLoading = false
                )
            } catch (e: Exception) {
                println("PinUserWordsViewModel - handleAddToPlayList: ${e.message}")
                mutableState.value = state.value.copy(isLoading = false)
            }
        }
    }

    private fun handleGoToUserWords() {
        mutableState.value = state.value.copy(isEnd = true)
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun handleSetImage(action: PinUserWordsAction.SetImage) {
        setNewValue {
            it.copy(
                image = action.image,
                updateId = Uuid.random().toString()

            )
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun handleSetSound(action: PinUserWordsAction.SetSound) {
        setNewValue {
            it.copy(
                sound = action.sound,
                updateId = Uuid.random().toString()
            )
        }
    }

    private fun loadWords(action: PinUserWordsAction.Load) {
        // isLoading выставляется синхронно, до запуска корутины: повторный Load (пересоздание
        // композиции, например поворот экрана) не должен закрепить слова второй раз
        if (state.value.isInited || state.value.isLoading) return
        setNewValue { it.copy(isLoading = true) }

        viewModelScope.launch(Dispatchers.Default) {
            val isSubscribed = subscribeCacheManager.isActiveSubscribe()

            val contentByWordId = getFileContent(action, isSubscribed)

            val words = action.words.map { word ->
                PinUserWordsState.Word(
                    wordId = word.id,
                    original = word.original,
                    lang = word.lang,
                    customImage = null,
                    customSound = null,
                    originalImage = contentByWordId[word.id]?.imageContent,
                    originalSound = contentByWordId[word.id]?.soundContent
                )
            }

            if (subscribeCacheManager.isActiveSubscribe()) {
                mutableState.value = state.value.copy(words = words, isInited = true, isLoading = false)
                return@launch
            }

            words.toPinWords().runCatching {
                userWordManager.pin(this@runCatching)
            }.onFailure {
                println("PinUserWordsViewModel - handlePin: ${it.message}")
            }

            mutableState.value = state.value.copy(
                isEnd = true,
                isLoading = false
            )
        }
    }

    private suspend fun CoroutineScope.getFileContent(
        action: PinUserWordsAction.Load,
        isSubscribed: Boolean
    ): Map<String, WordByteContent> {
        if (isSubscribed.not()) {
            return mapOf()
        }
        return action.words.map {
            async {
                byteContentManager.downloadWordByteContent(word = it)
            }
        }.awaitAll().associateBy { it.wordId }
    }

    private fun nextWord() {
        moveToWord(state.value.index + 1)
    }

    private fun previousWord() {
        moveToWord(state.value.index - 1)
    }

    /** Opens the word at [newIndex], but never drops an image or sound that was picked and not saved. */
    private fun moveToWord(newIndex: Int) {
        val word = state.value.words.getOrNull(newIndex) ?: return
        if (newIndex == state.value.index) return
        if (rejectUnsavedChanges()) return

        mutableState.update {
            it.copy(
                index = newIndex,
                sound = word.customSound,
                image = word.customImage,
                currentUpdateId = null,
                updateId = null
            )
        }
    }

    /** Returns true and shows a message when the current word has changes that are neither saved nor discarded. */
    private fun rejectUnsavedChanges(): Boolean {
        if (state.value.hasUpdate.not()) return false

        mutableState.update { it.copy(errorMessage = ErrorMessage(UNSAVED_CHANGES_MESSAGE)) }
        return true
    }

    private fun discardChanges() {
        val word = state.value.currentWord ?: return

        mutableState.update {
            it.copy(
                sound = word.customSound,
                image = word.customImage,
                currentUpdateId = null,
                updateId = null
            )
        }
    }

    private fun saveFiles() {
        mutableState.update { current ->
            val word = current.currentWord ?: return@update current
            val saved = word.copy(customImage = current.image, customSound = current.sound)

            current.copy(
                words = current.words.toMutableList().apply { set(current.index, saved) },
                currentUpdateId = current.updateId
            )
        }
    }

    companion object {
        private const val UNSAVED_CHANGES_MESSAGE =
            "You have unsaved changes. Save them or discard them before moving to another word or pinning."
    }
}