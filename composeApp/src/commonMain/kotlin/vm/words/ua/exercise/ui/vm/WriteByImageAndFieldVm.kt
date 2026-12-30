package vm.words.ua.exercise.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import vm.words.ua.exercise.domain.managers.ExerciseStatisticalManager
import vm.words.ua.exercise.domain.mappers.toWordCompleted
import vm.words.ua.exercise.ui.actions.WriteByImageAndFieldAction
import vm.words.ua.exercise.ui.states.WriteByImageAndFieldState
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.HapticFeedbackManager
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.HapticEvent
import vm.words.ua.media.domain.models.enums.SoundCategory
import vm.words.ua.media.ui.utils.runSound

class WriteByImageAndFieldVm(
    private val soundManager: SoundManager,
    private val hapticFeedbackManager: HapticFeedbackManager,
    private val contentManager: ByteContentManager,
    private val exerciseStatisticalManager: ExerciseStatisticalManager
) : ViewModel() {


    private val mutableState = MutableStateFlow(WriteByImageAndFieldState())
    val state: StateFlow<WriteByImageAndFieldState> = mutableState

    fun sent(action: WriteByImageAndFieldAction) {
        when (action) {
            is WriteByImageAndFieldAction.Init -> handleInit(action)
            is WriteByImageAndFieldAction.UpdateText -> handleUpdateText(action)
            is WriteByImageAndFieldAction.Confirm -> handleConfirm()
            is WriteByImageAndFieldAction.NextWord -> handleNextWord()
            is WriteByImageAndFieldAction.AddLetter -> handleAddLetter()
        }
    }

    private fun handleAddLetter() {
        if (state.value.isEditEnable.not()) return

        val currentWord = state.value.currentWord()
        val textBuilder = StringBuilder()
        val textNow = state.value.wordText?.trim() ?: ""

        if (textNow.isEmpty()) {
            mutableState.value = state.value.copy(wordText = currentWord.original.first().toString())
            return
        }

        val textNowList = textNow.toCharArray().toMutableList()
        val originalList = currentWord.original.toCharArray().toMutableList()

        for (i in 0 until originalList.size) {
            textBuilder.append(originalList[i])
            if (originalList[i].isWhitespace()) {
                continue
            }

            if (originalList[i] != textNowList.getOrNull(i)) {
                break
            }
        }

        // Увеличиваем attempts при каждой подсказке (кроме первой, которая обрабатывается выше)
        val mistakeCount = state.value.attempts + 1

        mutableState.value = state.value.copy(wordText = textBuilder.toString(), attempts = mistakeCount)
    }

    private fun handleInit(action: WriteByImageAndFieldAction.Init) {
        if (state.value.isInited
            && state.value.transactionId == action.transactionId
            && state.value.exercise == action.exercise
        ) return

        mutableState.value = WriteByImageAndFieldState(
            words = action.words.shuffled(),
            isInited = true,
            isActiveSubscribe = action.isActiveSubscribe,
            transactionId = action.transactionId,
            exercise = action.exercise
        )
    }

    private fun handleUpdateText(action: WriteByImageAndFieldAction.UpdateText) {
        mutableState.value = mutableState.value.copy(wordText = action.text)
    }

    private fun handleConfirm() {
        val word = runCatching {
            state.value.currentWord()
        }.getOrNull() ?: return
        val original = word.original.lowercase().trim()
        val inputWord = state.value.wordText?.trim()?.lowercase()

        val isNotConfirm = original != inputWord

        if (isNotConfirm) {
            hapticFeedbackManager.perform(HapticEvent.ANSWER_WRONG)
            mutableState.value = mutableState.value.copy(
                isConfirm = false,
                isEditEnable = false,
                attempts = state.value.attempts + 1
            )

            viewModelScope.launch {
                delay(1000)
                mutableState.value = mutableState.value.copy(isEditEnable = true, isConfirm = null)
            }
            return
        }
        val grade = if (3 - state.value.attempts > 0) 3 - state.value.attempts else 0

        // Сохраняем WordCompleted ДО обнуления attempts
        val wordCompleted = state.value.toWordCompleted()
        viewModelScope.launch(Dispatchers.Default) {
            exerciseStatisticalManager.completeWord(wordCompleted)
        }

        mutableState.value = state.value.copy(
            isEditEnable = false,
            isConfirm = true,
            attempts = 0,
            grades = state.value.grades + grade
        )
        hapticFeedbackManager.perform(HapticEvent.ANSWER_RIGHT)
        playAudio()
    }

    private fun playAudio() {
        state.value.takeIf {
            it.isConfirm == true && it.isActiveSubscribe
        }?.let {
            runSound(
                soundLink = it.currentWord().soundLink,
                soundManager = soundManager,
                contentManager = contentManager,
                category = SoundCategory.EXERCISE
            )
        }
    }

    private fun handleNextWord() {
        val nextIndex = state.value.wordIndex + 1
        if (nextIndex >= state.value.words.size) {
            hapticFeedbackManager.perform(HapticEvent.EXERCISE_DONE)
            mutableState.value = state.value.copy(isEnd = true)
            return
        }
        mutableState.value = state.value.copy(
            wordIndex = nextIndex,
            wordText = null,
            isConfirm = null,
            isEditEnable = true
        )
    }
}