package vm.words.ua.main.ui.hints

import androidx.compose.runtime.Composable
import vm.words.ua.core.ui.hints.DefaultHintController
import vm.words.ua.core.ui.hints.createDefaultHintController
import vm.words.ua.utils.hints.ui.utils.ViewHintStep

private const val LAST_INDEX = 9
private const val VALUE_KEY = "home_screen_v3"

enum class HomeScreenHintStep(
    override val title: String,
    override val text: String,
) : ViewHintStep {
    FAST_START_BUTTON(
        title = "Fast start",
        text = "Quickly start learning with a playlist.",
    ),
    WORDS_BUTTON(
        title = "Words",
        text = "Opens the standard word library.",
    ),
    MY_WORDS_BUTTON(
        title = "My words",
        text = "Shows the words you are currently learning.",
    ),
    ADD_WORD_BUTTON(
        title = "Add word",
        text = "Add new words manually.",
    ),
    INSTRUCTION_BUTTON(
        title = "Instruction",
        text = "Opens the instruction page.",
    ),
    EXPLORE_PLAYLISTS_BUTTON(
        title = "Explore playlists",
        text = "Discover and follow public playlists.",
    ),

    PLAY_LIST_BUTTON(
        title = "Playlists",
        text = "Create and view your personal playlists.",
    ),
    HOME_BUTTON(
        title = "Home",
        text = "The start page of the app.",
    ),
    SETTINGS_BUTTON(
        title = "Settings",
        text = "Adjust your profile and app preferences.",
    ),

    UNDEFINED(
        title = "",
        text = "",
    );
}

@Composable
fun createHomeScreenHintController(): DefaultHintController {
    return createDefaultHintController(
        key = VALUE_KEY,
        lastIndex = LAST_INDEX,
        undefinedStep = HomeScreenHintStep.UNDEFINED,
    ) {
        HomeScreenHintStep.entries[it]
    }
}
