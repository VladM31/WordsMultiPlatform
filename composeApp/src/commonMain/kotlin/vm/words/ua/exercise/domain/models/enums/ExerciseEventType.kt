package vm.words.ua.exercise.domain.models.enums

enum class ExerciseEventType {
    START,
    WORD,
    END,

    /** The grade of a word in the playlists, it does not belong to the transaction on the server. */
    GRADE,
}
