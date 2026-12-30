package vm.words.ua.playlist.ui.hints

import androidx.compose.runtime.Composable
import vm.words.ua.core.ui.hints.DefaultHintController
import vm.words.ua.core.ui.hints.createDefaultHintController
import vm.words.ua.utils.hints.ui.utils.ViewHintStep

private const val VALUE_KEY = "fast_start_screen_v1"

enum class FastStartScreenHintStep(
    override val title: String,
    override val text: String,
) : ViewHintStep {
    YOUR_TAB(
        title = "Your playlists",
        text = "Playlists you have created or follow.",
    ),
    RANDOM_TAB(
        title = "Random",
        text = "A random set to practice when you do not want to choose.",
    ),
    PUBLIC_TAB(
        title = "Public",
        text = "Playlists shared by other users.",
    ),
    ADDITIONAL_BUTTON(
        title = "Search",
        text = "Filter the list of playlists. On the Random tab this button loads a new set.",
    ),

    // the steps below need a loaded playlist, so they go last and do not block the rest of the tour
    START_BUTTON(
        title = "Start",
        text = "Start an exercise with all words of this playlist.",
    ),
    EXPAND_BUTTON(
        title = "Words",
        text = "Show the words of the playlist before you start.",
    ),

    UNDEFINED(
        title = "",
        text = "",
    );
}

@Composable
fun createFastStartScreenHintController(): DefaultHintController {
    return createDefaultHintController(
        key = VALUE_KEY,
        lastIndex = FastStartScreenHintStep.UNDEFINED.ordinal,
        undefinedStep = FastStartScreenHintStep.UNDEFINED,
    ) {
        FastStartScreenHintStep.entries[it]
    }
}
