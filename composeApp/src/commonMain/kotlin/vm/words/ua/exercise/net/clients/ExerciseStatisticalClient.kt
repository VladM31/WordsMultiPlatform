package vm.words.ua.exercise.net.clients

import vm.words.ua.exercise.net.responds.EndExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.StartExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.WordsCompletedRequest

interface ExerciseStatisticalClient {

    suspend fun startExercise(
        request: StartExerciseTransactionRequest,
        vararg additionalHeaders: Pair<String, String> = emptyArray()
    );

    suspend fun completeWords(
        request: WordsCompletedRequest,
        vararg additionalHeaders: Pair<String, String> = emptyArray()
    );

    suspend fun endExercise(
        request: EndExerciseTransactionRequest,
        vararg additionalHeaders: Pair<String, String> = emptyArray()
    );
}