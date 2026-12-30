package vm.words.ua.media.domain.models.enums

/** Moments of the app that may vibrate. A screen reports an event, the settings decide whether it vibrates. */
enum class HapticEvent(val scope: HapticScope, val effect: HapticEffect) {
    UI_TAP(HapticScope.INTERFACE, HapticEffect.TAP),
    PIN_DONE(HapticScope.INTERFACE, HapticEffect.SUCCESS),
    UI_ERROR(HapticScope.INTERFACE, HapticEffect.ERROR),
    ANSWER_RIGHT(HapticScope.EXERCISE, HapticEffect.SUCCESS),
    ANSWER_WRONG(HapticScope.EXERCISE, HapticEffect.ERROR),
    EXERCISE_DONE(HapticScope.EXERCISE, HapticEffect.SUCCESS)
}
