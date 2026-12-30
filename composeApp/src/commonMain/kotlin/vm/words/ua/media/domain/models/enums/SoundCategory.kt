package vm.words.ua.media.domain.models.enums

/** Kinds of audio the app plays; each one has its own volume in the settings. */
enum class SoundCategory {
    /** Pronunciation of a word on the word screens, including the preview of the user's own audio. */
    WORD,

    /** Pronunciation played while an exercise is running. */
    EXERCISE
}
