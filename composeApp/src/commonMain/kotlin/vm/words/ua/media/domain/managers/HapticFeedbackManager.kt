package vm.words.ua.media.domain.managers

import vm.words.ua.media.domain.models.enums.HapticEvent

/** The single entry point for screens: vibrates only if the user allowed this kind of event. */
interface HapticFeedbackManager {

    fun perform(event: HapticEvent)
}
