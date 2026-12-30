package vm.words.ua.exercise.domain.managers.impls

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.utils.toPair
import vm.words.ua.exercise.domain.managers.ExerciseStatisticalManager
import vm.words.ua.exercise.domain.models.data.EndExerciseTransaction
import vm.words.ua.exercise.domain.models.data.StartExerciseTransaction
import vm.words.ua.exercise.domain.models.data.WordCompleted
import vm.words.ua.exercise.domain.models.enums.Exercise
import vm.words.ua.exercise.domain.models.enums.ExerciseEventType
import vm.words.ua.exercise.net.responds.EndExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.StartExerciseTransactionRequest
import vm.words.ua.exercise.net.responds.WordCompletedRequest
import vm.words.ua.learning.domain.models.enums.LearningHistoryType
import vm.words.ua.learning.net.clients.LearningHistoryClient
import vm.words.ua.learning.net.clients.LearningPlanClient
import vm.words.ua.learning.net.responds.LearningPlanResponse
import vm.words.ua.playlist.net.requests.PlayListGradeRequest

class ExerciseStatisticalManagerImpl(
    private val outbox: ExerciseOutboxSync,
    private val userManager: UserCacheManager,
    private val learningPlanClient: LearningPlanClient,
    private val learningHistoryClient: LearningHistoryClient
) : ExerciseStatisticalManager {
    private val gradeMapper = mapOf(
        Exercise.WORD_BY_TRANSLATES.id to 1L,
        Exercise.WORD_BY_ORIGINALS.id to 1L,
        Exercise.WORD_BY_DESCRIPTIONS.id to 1L,
        Exercise.DESCRIPTION_BY_WORDS.id to 1L,

        Exercise.MATCH_WORDS.id to 3L,
        Exercise.LETTERS_MATCH_BY_TRANSLATION.id to 3L,
        Exercise.LETTERS_MATCH_BY_DESCRIPTION.id to 3L,
        Exercise.WORD_BY_WRITE_TRANSLATE.id to 3L,
        Exercise.WORD_BY_WRITE_DESCRIPTION.id to 3L
    )


    override suspend fun startExercise(data: StartExerciseTransaction) {
        val request = data.toRequest(
            plan = runCatching { learningPlanClient.getPlan(userManager.token.value) }.getOrNull(),
            countMap = runCatching {
                learningHistoryClient.getCount(userManager.token.value)
                    .content
                    .associate { it.type to it.count }
            }.getOrDefault(emptyMap())
        )
        queue(ExerciseEventType.START, data.transactionId, request)
    }

    override suspend fun completeWord(data: WordCompleted) {
        queue(ExerciseEventType.WORD, data.transactionId, data.toRequest())
        queue(ExerciseEventType.GRADE, data.transactionId, data.toGradeRequest())
    }

    override suspend fun endExercise(data: EndExerciseTransaction) {
        queue(ExerciseEventType.END, data.transactionId, data.toRequest())
    }

    /** A broken storage must not stop the exercise. */
    private suspend inline fun <reified T> queue(type: ExerciseEventType, transactionId: String, request: T) {
        try {
            outbox.add(type, transactionId, Json.encodeToString(request))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun StartExerciseTransaction.toRequest(
        countMap: Map<LearningHistoryType, Int> = emptyMap(),
        plan: LearningPlanResponse? = null
    ): StartExerciseTransactionRequest {
        return StartExerciseTransactionRequest(
            transactionId = this.transactionId,
            exercises = this.exercises,
            createdAt = this.createdAt,
            recommendationId = this.recommendationId,
            words = this.words.map { it.toRequest() },
            wordCount = StartExerciseTransactionRequest.WordCountRequest(
                addedToLearning = countMap[LearningHistoryType.CREATE] ?: 0,
                repetitions = countMap[LearningHistoryType.UPDATE] ?: 0
            ),
            learningPlan = plan?.toRequest()
        )
    }

    private fun LearningPlanResponse.toRequest(): StartExerciseTransactionRequest.LearningPlan {
        return StartExerciseTransactionRequest.LearningPlan(
            wordsPerDay = this.wordsPerDay,
            nativeLang = this.nativeLang.shortName,
            learningLang = this.learningLang.shortName,
            cefr = this.cefrs.minOrNull()?.name.orEmpty(),
            dateOfCreation = this.createdAt.toLocalDateTime(
                TimeZone.currentSystemDefault()
            ).toString()
        )
    }

    private fun StartExerciseTransaction.Word.toRequest(): StartExerciseTransactionRequest.WordRequest {
        return StartExerciseTransactionRequest.WordRequest(
            wordId = this.wordId,
            userWordId = this.userWordId,
            grade = this.grade,
            dateOfAdded = this.dateOfAdded,
            lastReadDate = this.lastReadDate,
            original = this.original,
            translate = this.translate,
            lang = this.lang,
            translateLang = this.translateLang,
            cefr = this.cefr,
            hasDescription = this.hasDescription,
            category = this.category,
            hasSound = this.hasSound,
            hasImage = this.hasImage
        )
    }

    private fun EndExerciseTransaction.toRequest(): EndExerciseTransactionRequest {
        return EndExerciseTransactionRequest(
            transactionId = this.transactionId,
            endedAt = this.endedAt
        )
    }

    private fun WordCompleted.toRequest(): WordCompletedRequest {
        return WordCompletedRequest(
            transactionId = this.transactionId,
            wordId = this.wordId,
            userWordId = this.userWordId,
            exerciseId = this.exerciseId,
            attempts = this.attempts,
            isCorrect = this.isCorrect,
            completedAt = this.completedAt
        )
    }


    private fun WordCompleted.toGradeRequest(): PlayListGradeRequest {
        val grade = gradeMapper.getOrElse(exerciseId) { 0 }

        return PlayListGradeRequest(
            // The server looks the record up in user_words by its id (PUT /play-list/grades), so it needs
            // userWordId: with the id of the word nothing is updated and the repetition is not recorded.
            wordId = this.userWordId,
            wordGrade = if (isCorrect) {
                (grade - attempts).coerceAtLeast(0)
            } else {
                0L
            },
            answeredAt = Instant.fromEpochMilliseconds(completedAt).toString()
        )
    }
}
