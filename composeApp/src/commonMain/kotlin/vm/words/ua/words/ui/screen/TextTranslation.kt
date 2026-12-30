package vm.words.ua.words.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import vm.words.ua.di.rememberInstance
import vm.words.ua.words.domain.models.Word
import vm.words.ua.words.ui.actions.TextTranslationAction
import vm.words.ua.words.ui.components.TextTranslationDialog
import vm.words.ua.words.ui.vms.TextTranslationViewModel

/** Translates [text] from the language of [source] into the language of its translation. */
@Composable
internal fun TextTranslation(
    text: String,
    source: Word,
    onDismiss: () -> Unit,
) {
    val viewModel = rememberInstance<TextTranslationViewModel>()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(text) {
        viewModel.sent(TextTranslationAction.Translate(text, source.lang, source.translateLang))
    }

    TextTranslationDialog(state = state, onDismiss = onDismiss)
}
