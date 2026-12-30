package vm.words.ua.exercise

import kotlinx.datetime.Instant
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.exercise.domain.models.data.ExerciseWordDetails
import vm.words.ua.exercise.domain.models.enums.Exercise
import vm.words.ua.exercise.ui.utils.toChoices
import vm.words.ua.words.domain.models.enums.WordType
import kotlin.test.Test
import kotlin.test.assertEquals

class ExerciseChoicesTest {

    private fun word(id: String, original: String, translate: String) = ExerciseWordDetails(
        userWordId = id,
        wordId = id,
        transactionId = "t",
        grade = 0,
        createdAt = Instant.fromEpochMilliseconds(0),
        lastReadDate = Instant.fromEpochMilliseconds(0),
        original = original,
        translate = translate,
        lang = Language.entries.first(),
        translateLang = Language.entries.last(),
        cefr = CEFR.entries.first(),
        description = null,
        category = null,
        soundLink = null,
        imageLink = null,
        type = WordType.entries.first(),
    )

    private fun choices(asked: ExerciseWordDetails, words: List<ExerciseWordDetails>, exercise: Exercise) =
        asked.toChoices(words, exercise, 3).map { it.wordId }.sorted()

    @Test
    fun doesNotOfferTheSameTranslationTwice() {
        val asked = word("1", "cat", "kit")
        val words = listOf(asked, word("2", "dog", "pes"), word("3", "hound", " Pes "), word("4", "puss", "KIT"))

        val offered = asked.toChoices(words, Exercise.WORD_BY_TRANSLATES, 3).map { it.translate.trim().lowercase() }

        assertEquals(listOf("kit", "pes"), offered.sorted())
    }

    @Test
    fun doesNotOfferASecondRightAnswer() {
        val asked = word("1", "cat", "kit")
        val words = listOf(asked, word("2", "tomcat", "kit"), word("3", "dog", "pes"))

        assertEquals(listOf("1", "3"), choices(asked, words, Exercise.WORD_BY_ORIGINALS))
    }

    @Test
    fun offersThreeDifferentWords() {
        val asked = word("1", "cat", "kit")
        val words = listOf(asked, word("2", "dog", "pes"), word("3", "cow", "korova"))

        assertEquals(listOf("1", "2", "3"), choices(asked, words, Exercise.WORD_BY_ORIGINALS))
    }
}
