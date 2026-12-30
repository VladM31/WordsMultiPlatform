package vm.words.ua.words.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.di.rememberInstance
import vm.words.ua.words.ui.actions.TextTranslationAction
import vm.words.ua.words.ui.components.TextTranslationDialog
import vm.words.ua.words.ui.vms.TextTranslationViewModel

/** Translates [text] and shows the result in a dialog. */
@Composable
internal fun TextTranslation(
    text: String,
    from: Language,
    to: Language,
    onDismiss: () -> Unit,
) {
    val viewModel = rememberInstance<TextTranslationViewModel>()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(text) {
        viewModel.sent(TextTranslationAction.Translate(text, from, to))
    }

    TextTranslationDialog(state = state, onDismiss = onDismiss)
}
