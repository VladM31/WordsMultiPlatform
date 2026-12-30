package vm.words.ua.core.ui.hints

import androidx.compose.runtime.*
import vm.words.ua.utils.hints.ui.utils.ViewHintStep
import vm.words.ua.utils.storage.AppStorage
import vm.words.ua.utils.storage.managers.KeyValueStorage

private val STORE = AppStorage.create(
    name = "hint_controller_2"
)

data class DefaultHintController(
    val currentStep: ViewHintStep,
    val stepNumber: Int,
    val totalSteps: Int,
    val doNext: () -> Unit,
    val doBack: () -> Unit,
    val doClose: () -> Unit,
)

@Composable
fun createDefaultHintController(
    storage: KeyValueStorage = STORE,
    key: String,
    lastIndex: Int,
    undefinedStep: ViewHintStep,
    toStep: (Int) -> ViewHintStep,
): DefaultHintController {
    var currentIndex by remember {
        mutableStateOf(storage.getInt(key, 0))
    }
    val currentState by remember(currentIndex) {
        if (currentIndex >= lastIndex) {
            mutableStateOf(undefinedStep)
        } else {
            mutableStateOf(toStep(currentIndex))
        }
    }


    fun moveTo(index: Int) {
        currentIndex = index
        storage.putInt(key, index)
    }

    return DefaultHintController(
        currentStep = currentState,
        stepNumber = currentIndex + 1,
        totalSteps = lastIndex,
        doNext = { moveTo((currentIndex + 1).coerceAtMost(lastIndex)) },
        doBack = { moveTo((currentIndex - 1).coerceAtLeast(0)) },
        doClose = { moveTo(lastIndex) },
    )
}
