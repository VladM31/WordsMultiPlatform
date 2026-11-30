package vm.words.ua.core.utils

import vm.words.ua.core.domain.models.enums.CEFR

/** Human readable name of a CEFR level, shown next to its code. */
val CEFR.levelName: String
    get() = when (this) {
        CEFR.A1 -> "Beginner"
        CEFR.A2 -> "Elementary"
        CEFR.B1 -> "Intermediate"
        CEFR.B2 -> "Upper-intermediate"
        CEFR.C1 -> "Advanced"
        CEFR.C2 -> "Proficiency"
    }
