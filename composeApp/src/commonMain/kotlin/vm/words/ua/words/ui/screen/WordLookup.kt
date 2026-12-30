package vm.words.ua.words.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import vm.words.ua.di.rememberInstance
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.words.domain.models.Word
import vm.words.ua.words.ui.actions.WordLookupAction
import vm.words.ua.words.ui.bundles.DefaultAddWordBundle
import vm.words.ua.words.ui.bundles.PinUserWordsBundle
import vm.words.ua.words.ui.components.WordLookupDialog
import vm.words.ua.words.ui.vms.WordLookupViewModel

/** Searches [query] in the languages of [source] and leads to the screens that add the result. */
@Composable
internal fun WordLookup(
    query: String,
    source: Word,
    navController: SimpleNavController,
    onDismiss: () -> Unit,
) {
    val viewModel = rememberInstance<WordLookupViewModel>()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(query) {
        viewModel.sent(WordLookupAction.Search(query, source.lang, source.translateLang))
    }

    WordLookupDialog(
        state = state,
        onAddFound = { word ->
            onDismiss()
            navController.navigate(Screen.PinUserWords, PinUserWordsBundle(words = listOf(word)))
        },
        onCreate = {
            onDismiss()
            navController.navigate(
                Screen.DefaultAddWord,
                DefaultAddWordBundle(query, source.lang, source.translateLang),
            )
        },
        onDismiss = onDismiss,
    )
}
