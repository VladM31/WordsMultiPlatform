package vm.words.ua.main.ui.actions

sealed interface HomeAction {

    /** Reload the plan (retry button) */
    data object Refresh : HomeAction

    /**
     * Home is shown again, e.g. after returning from the plan screen.
     * Refreshes the plan only if the first load has already finished.
     */
    data object Resume : HomeAction
}
