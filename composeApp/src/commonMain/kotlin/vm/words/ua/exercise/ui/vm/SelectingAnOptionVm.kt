package vm.words.ua.exercise.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import vm.words.ua.exercise.domain.managers.ExerciseStatisticalManager
import vm.words.ua.exercise.domain.mappers.toWordCompleted
import vm.words.ua.exercise.domain.models.data.ExerciseWordDetails
import vm.words.ua.exercise.domain.models.enums.Exercise
import vm.words.ua.exercise.ui.actions.SelectingAnOptionAction
import vm.words.ua.exercise.ui.states.SelectingAnOptionState
import vm.words.ua.exercise.ui.utils.toChoices
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.HapticFeedbackManager
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.HapticEvent
import vm.words.ua.media.domain.models.enums.SoundCategory
import vm.words.ua.media.ui.utils.runSound

class SelectingAnOptionVm(
    private val soundManager: SoundManager,
    private val hapticFeedbackManager: HapticFeedbackManager,
    private val contentManager: ByteContentManager,
    private val exerciseStatisticalManager: ExerciseStatisticalManager
) : ViewModel() {

    private val mutableState = MutableStateFlow(SelectingAnOptionState())
    val state: StateFlow<SelectingAnOptionState> = mutableState

    fun sent(action: SelectingAnOptionAction) {
        when (action) {
            is SelectingAnOptionAction.Init -> handleInit(action)
            is SelectingAnOptionAction.ChooseWord -> handleChooseWord(action)
            is SelectingAnOptionAction.Next -> handleNext()
            else -> {}
        }
    }

    private fun handleChooseWord(action: SelectingAnOptionAction.ChooseWord) {
        val word = state.value.let { it.words[it.wordIndex] }
        // The offered words have no second right answer, see toChoices
        val isCorrect = word.wordId == action.word.wordId
        if (!isCorrect) {
            hapticFeedbackManager.perform(HapticEvent.ANSWER_WRONG)
        }

        runSound(isNeedSound = { it.isSoundAfterAnswer })

        mutableState.value = state.value.copy(
            grades = state.value.grades + if (isCorrect) 1 else 0,
            waitNext = true,
            isCorrect = isCorrect
        )

        val wordCompleted = state.value.toWordCompleted()
        viewModelScope.launch(Dispatchers.Default) {
            exerciseStatisticalManager.completeWord(wordCompleted)
        }
    }

    private fun handleNext() {
        val newIndex = state.value.wordIndex + 1
        val isEnd = newIndex == state.value.words.size
        val wordsToChoose =
            if (isEnd) emptyList() else getChoiceWords(newIndex, state.value.words, state.value.exercise)

        mutableState.value = state.value.copy(
            wordIndex = if (isEnd) newIndex - 1 else newIndex,
            wordsToChoose = wordsToChoose,
            isEnd = isEnd,
            waitNext = false,
            isCorrect = null
        )
        if (isEnd.not()) {
            runSound(isNeedSound = { it.isSoundBeforeAnswer })
        }
    }

    private fun runSound(isNeedSound: (SelectingAnOptionState) -> Boolean) {
        state.value.takeIf { it.isActiveSubscribe && isNeedSound(it) }?.let {
            runSound(
                soundLink = it.currentWord().soundLink,
                soundManager = soundManager,
                contentManager = contentManager,
                category = SoundCategory.EXERCISE
            )
        }
    }

    private fun handleInit(action: SelectingAnOptionAction.Init) {
        if (state.value.isInited
            && state.value.exercise == action.exerciseType
            && state.value.transactionId == action.transactionId
        ) return
        val words = action.words.shuffled()


        mutableState.value = SelectingAnOptionState(
            isInited = true,
            words = words,
            isActiveSubscribe = action.isActiveSubscribe,
            wordsToChoose = getChoiceWords(0, words, action.exerciseType),
            exercise = action.exerciseType,
            transactionId = action.transactionId,
            isSoundBeforeAnswer = action.isSoundBeforeAnswer,
            isSoundAfterAnswer = action.isSoundAfterAnswer
        )
        runSound(isNeedSound = { it.isSoundBeforeAnswer })
    }

    private fun getChoiceWords(
        index: Int,
        words: List<ExerciseWordDetails>,
        exercise: Exercise,
    ): List<ExerciseWordDetails> = words[index].toChoices(words, exercise, CHOICES_COUNT)
}

private const val CHOICES_COUNT = 3
