package vm.words.ua.main.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import vm.words.ua.core.ui.components.GridButtonItem
import vm.words.ua.main.ui.hints.HomeScreenHintController
import vm.words.ua.main.ui.hints.HomeScreenHintStep
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.utils.hints.ui.utils.viewHint

@Composable
fun rememberHomeButtons(
    isOnline: Boolean,
    hintController: HomeScreenHintController,
    navController: SimpleNavController
): List<GridButtonItem> = remember(isOnline, hintController.currentStep) {
    fun button(
        text: String,
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        step: HomeScreenHintStep,
        screen: Screen,
    ) = GridButtonItem(
        text = text,
        isAvailable = isOnline,
        icon = icon,
        modifier = Modifier.viewHint(step = step, current = hintController.currentStep)
    ) { navController.navigate(screen) }

    listOf(
        button("Fast start", Icons.Filled.RocketLaunch, HomeScreenHintStep.FAST_START_BUTTON, Screen.FastStart),
        button("Words", Icons.AutoMirrored.Filled.MenuBook, HomeScreenHintStep.WORDS_BUTTON, Screen.WordList),
        button("My Words", Icons.Outlined.Star, HomeScreenHintStep.MY_WORDS_BUTTON, Screen.UserWords),
        button("Add Word", Icons.Filled.Add, HomeScreenHintStep.ADD_WORD_BUTTON, Screen.DefaultAddWord),
        button("Instruction", Icons.Filled.Info, HomeScreenHintStep.INSTRUCTION_BUTTON, Screen.Instruction),
        button(
            "Explore Playlists",
            Icons.Filled.Explore,
            HomeScreenHintStep.EXPLORE_PLAYLISTS_BUTTON,
            Screen.ExplorePlayLists
        ),
    )
}
