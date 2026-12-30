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
import vm.words.ua.exercise.ui.actions.LettersMatchAction
import vm.words.ua.exercise.ui.states.LettersMatchState
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.HapticFeedbackManager
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.HapticEvent
import vm.words.ua.media.domain.models.enums.SoundCategory
import vm.words.ua.media.ui.utils.runSound

class LettersMatchVm(
    private val soundManager: SoundManager,
    private val hapticFeedbackManager: HapticFeedbackManager,
    private val contentManager: ByteContentManager,
    private val exerciseStatisticalManager: ExerciseStatisticalManager
) : ViewModel() {

    private val mutableState = MutableStateFlow(LettersMatchState())
    val state: StateFlow<LettersMatchState> = mutableState

    fun sent(action: LettersMatchAction) {
        when (action) {
            is LettersMatchAction.Init -> handleInit(action)
            is LettersMatchAction.ClickOnLetter -> handleClickOnLetter(action)
            is LettersMatchAction.Next -> handleNext()
            is LettersMatchAction.PlusOneLetter -> handlePlusOneLetter()
            else -> {}
        }
    }

    private fun handleInit(action: LettersMatchAction.Init) {
        if (state.value.isInited
            && state.value.exercise == action.exerciseType
            && state.value.transactionId == action.transactionId
        ) return
        val words = action.words.shuffled()

        mutableState.value = LettersMatchState(
            words = words,
            isInited = true,
            isActiveSubscribe = action.isActiveSubscribe,
            originalWord = words[0].original.trim(),
            transactionId = action.transactionId,
            exercise = action.exerciseType,
            letters = words[0].original.trim().map { LettersMatchState.Letter.from(it) }.shuffled()
        )
    }

    private fun handleClickOnLetter(action: LettersMatchAction.ClickOnLetter) {
        if (state.value.errorLetter != null) return

        val letter = state.value.currentLetterChar()
        if (action.letter != letter) {
            val errorLetter = LettersMatchState.ErrorLetter.from(action.letter, action.id)
            hapticFeedbackManager.perform(HapticEvent.ANSWER_WRONG)
            val grade = state.value.grade - 1

            mutableState.value = state.value.copy(
                errorLetter = errorLetter,
                attempts = state.value.attempts + 1,
                grade = if (grade < 0) 0 else grade
            )

            viewModelScope.launch {
                delay(1000)
                mutableState.value = state.value.copy(
                    errorLetter = null
                )
            }

            return
        }

        val newLetterIndex = state.value.letterIndex + 1
        val newResultWord = state.value.originalWord.substring(0, newLetterIndex)
        val isNext = newResultWord == state.value.originalWord
        val remoteLetter = LettersMatchState.Letter(action.letter, action.id)

        mutableState.value = state.value.copy(
            letterIndex = newLetterIndex,
            resultWord = newResultWord + if (isNext) "" else state.value.endLetter,
            letters = state.value.letters - remoteLetter,
            isNext = isNext
        )
        if (isNext) {
            hapticFeedbackManager.perform(HapticEvent.ANSWER_RIGHT)
        }
        playAudio()
    }

    private fun playAudio() {
        state.value.takeIf {
            it.isNext && it.isActiveSubscribe
        }?.let {
            runSound(
                soundLink = it.currentWord().soundLink,
                soundManager = soundManager,
                contentManager = contentManager,
                category = SoundCategory.EXERCISE
            )
        }
    }

    private fun handleNext() {
        val completedWord = state.value.toWordCompleted()
        viewModelScope.launch(Dispatchers.Default) {
            exerciseStatisticalManager.completeWord(completedWord)
        }

        val newIndex = state.value.wordIndex + 1
        val isEnd = newIndex == state.value.words.size


        if (isEnd) {
            onEnd()
            return
        }

        val word = state.value.words[newIndex]
        mutableState.value = state.value.copy(
            wordIndex = newIndex,
            originalWord = word.original.trim(),
            resultWord = state.value.endLetter,
            letters = word.original.trim().map { LettersMatchState.Letter.from(it) }.shuffled(),
            grades = state.value.let { it.grades + it.grade },
            letterIndex = 0,
            isNext = false,
            grade = 3,
            attempts = 0,
        )

    }

    private fun onEnd() {
        hapticFeedbackManager.perform(HapticEvent.EXERCISE_DONE)
        val grades = state.value.grades + state.value.grade

        mutableState.value = state.value.copy(
            isEnd = true,
            grades = grades
        )
    }

    private fun handlePlusOneLetter() {
        if (state.value.run { isInited.not() || isNext }) return

        val grade = state.value.grade - 1

        val letter = state.value.currentLetterChar()
        val plusLetter = state.value.letters.find { it.letter == letter } ?: return


        val newLetterIndex = state.value.letterIndex + 1
        val newResultWord = state.value.originalWord.substring(0, newLetterIndex)
        val isNext = newResultWord == state.value.originalWord

        mutableState.value = state.value.copy(
            grade = if (grade < 0) 0 else grade,
            letterIndex = newLetterIndex,
            resultWord = newResultWord + if (isNext) "" else state.value.endLetter,
            letters = state.value.letters - plusLetter,
            isNext = isNext
        )
        playAudio()
    }
}