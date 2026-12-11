package vm.words.ua.exercise.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import vm.words.ua.exercise.domain.managers.ExerciseRecommendationManager
import vm.words.ua.exercise.domain.managers.ExerciseStatisticalManager
import vm.words.ua.exercise.domain.mappers.toExerciseWordDetails
import vm.words.ua.exercise.domain.mappers.toStartExerciseTransaction
import vm.words.ua.exercise.domain.models.data.ExerciseSelection
import vm.words.ua.exercise.domain.models.data.ExerciseWordDetails
import vm.words.ua.exercise.domain.models.data.RecommendationOptions
import vm.words.ua.exercise.domain.models.enums.Exercise
import vm.words.ua.exercise.ui.actions.ExerciseSelectAction
import vm.words.ua.exercise.ui.states.ExerciseSelectState
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.downloadByteContentOrNull
import vm.words.ua.subscribes.domain.managers.SubscribeCacheManager

class ExerciseSelectionViewModel(
    private val exerciseStatisticalManager: ExerciseStatisticalManager,
    private val subscribeCacheManager: SubscribeCacheManager,
    private val byteContentManager: ByteContentManager,
    private val exerciseRecommendationManager: ExerciseRecommendationManager
) : ViewModel() {

    private val mutableState = MutableStateFlow(ExerciseSelectState())
    val state: StateFlow<ExerciseSelectState> = mutableState

    fun sent(action: ExerciseSelectAction) {
        when (action) {
            is ExerciseSelectAction.AddExercise -> addExercise(action.exercise)
            is ExerciseSelectAction.RemoveExercise -> removeExercise(action.exercise)
            is ExerciseSelectAction.ConfirmSelection -> handleConfirmSelection()
            is ExerciseSelectAction.Init -> init(action)
            is ExerciseSelectAction.RecommendExercises -> handleRecommendExercises()
        }
    }

    private fun handleRecommendExercises() {
        if (state.value.recommendationId != null) {
            return
        }
        viewModelScope.launch(Dispatchers.Default) {
            val options = RecommendationOptions(
                wordIds = state.value.words.map { it.wordId }.toSet(),
            )
            val recommendation = exerciseRecommendationManager.recommendExercises(options) ?: return@launch
            mutableState.value = state.value.copy(
                recommendationId = recommendation.recommendationId,
                exercises = Exercise.entries.map {
                    ExerciseSelection(it)
                },
                selectedExercises = mapOf(),
                number = 0,
            )
            recommendation.exercises.forEach {
                addExercise(it)
            }

        }
    }

    private fun init(action: ExerciseSelectAction.Init) {
        if (state.value.isInited && state.value.transactionId == action.transactionId) {
            return
        }
        mutableState.value = ExerciseSelectState(
            isInited = true,
            isLoading = true,
            transactionId = action.transactionId,
            words = action.words.map { it.toExerciseWordDetails(action.transactionId) }
        )
        viewModelScope.launch(Dispatchers.Default) {
            val options = RecommendationOptions(
                wordIds = action.words.map { it.word.id }
            )
            try {
                val canRecommend = exerciseRecommendationManager.canRecommendExercises(options)
                mutableState.value = state.value.copy(
                    isLoading = false,
                    canRecommendExercises = canRecommend
                )
            } catch (e: Exception) {
                e.printStackTrace()
                mutableState.value = state.value.copy(
                    isLoading = false,
                    canRecommendExercises = false
                )
            }

        }
    }

    private fun addExercise(exercise: Exercise) {
        if (state.value.selectedExercises.containsKey(exercise)) {
            return
        }
        val newNumber = state.value.number + 1
        val exerciseSelectionIndexed = state.value.exercises.withIndex().first { it.value.exercise == exercise }

        val newExercises = state.value.exercises.toMutableList().apply {
            removeAt(exerciseSelectionIndexed.index)
            add(
                ExerciseSelection(
                    exercise,
                    newNumber
                )
            )
        }.sorted()
        mutableState.value = state.value.copy(
            exercises = newExercises,
            selectedExercises = state.value.selectedExercises + (exercise to newNumber),
            number = newNumber
        )
    }

    private fun removeExercise(exercise: Exercise) {
        val numberExercise = state.value.selectedExercises[exercise] ?: return
        val newNumber = state.value.number - 1
        val newSelectedExercises = state.value.selectedExercises.toMutableMap().apply {
            remove(exercise)
        }

        val newExercises = state.value.exercises.toMutableList().apply {
            removeAt(numberExercise - 1)
            add(ExerciseSelection(exercise))
        }

        for (i in 0 until newNumber) {
            newExercises[i] = newExercises[i].copy(number = i + 1)
            newSelectedExercises[newExercises[i].exercise] = i + 1
        }


        mutableState.value = state.value.copy(
            exercises = newExercises.sorted(),
            selectedExercises = newSelectedExercises,
            number = newNumber
        )
    }

    private fun handleConfirmSelection() {
        if (state.value.isConfirmed) {
            return
        }

        if (state.value.number == 0) {
            return
        }
        mutableState.value = state.value.copy(
            isLoading = true
        )

        viewModelScope.launch(Dispatchers.Default) {
            val isActiveSubscribe = subscribeCacheManager.isActiveSubscribe()
            if (isActiveSubscribe.not()) {
                mutableState.value = state.value.copy(
                    isLoading = false,
                    isConfirmed = true,
                    isActiveSubscribe = false
                )
                return@launch
            }

            val newWords = state.value.words.map {
                async {
                    getByteContent(it)
                }
            }.awaitAll()
            exerciseStatisticalManager.startExercise(
                state.value.toStartExerciseTransaction(
                    state.value.recommendationId
                )
            )

            mutableState.value = state.value.copy(
                isConfirmed = true,
                isActiveSubscribe = true,
                isLoading = false,
                words = newWords
            )
        }
    }

    private suspend fun getByteContent(word: ExerciseWordDetails): ExerciseWordDetails {
        val imageContent =
            if (word.imageLink.isNullOrBlank()) null else byteContentManager.downloadByteContentOrNull(word.imageLink)
        val soundContent =
            if (word.soundLink.isNullOrBlank()) null else byteContentManager.downloadByteContentOrNull(word.soundLink)
        return word.copy(
            imageContent = imageContent,
            soundContent = soundContent
        )
    }

}



