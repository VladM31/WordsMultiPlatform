package vm.words.ua.main.ui.states

import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.core.ui.states.ErrorableState
import vm.words.ua.learning.domain.models.LearningPlanDetails

data class HomeState(
    val firstName: String = "",
    val lastName: String = "",
    val planDetails: LearningPlanDetails? = null,
    val isLoading: Boolean = true,
    /** The first plan load has succeeded */
    val isLoaded: Boolean = false,
    val isLoggingOut: Boolean = false,
    /** Set while the user is asked whether to sign out and lose this many results. */
    val unsentResults: Int? = null,
    override val errorMessage: ErrorMessage? = null
) : ErrorableState {

    /** Avatar initials, e.g. `JD` */
    val initials: String
        get() {
            val first = firstName.trim().firstOrNull()
            val last = lastName.trim().firstOrNull()
            return listOfNotNull(first, last).joinToString("").uppercase().ifEmpty { "?" }
        }
}
