package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.words.ui.actions.DefaultAddWordAction
import vm.words.ua.words.ui.components.TranslateRow
import vm.words.ua.words.ui.states.DefaultAddWordState

private val FIELD_GAP = 10.dp
private val SECTION_GAP = 24.dp
private val DESCRIPTION_HEIGHT = 110.dp
private const val DESCRIPTION_MAX_LENGTH = 1000

private val SelectableLanguages = Language.entries.filter { it != Language.UNDEFINED }

/** The "Original", "Translation" and "Details" sections. */
@Composable
internal fun WordSections(
    state: DefaultAddWordState,
    spec: AddWordLayoutSpec,
    onAction: (DefaultAddWordAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SECTION_GAP)) {
        FormSection(title = "Original") {
            WordRow(
                label = "Original word",
                word = state.originalWord,
                language = state.language,
                spec = spec,
                onWordChange = { onAction(DefaultAddWordAction.SetOriginalWord(it)) },
                onLanguageChange = { onAction(DefaultAddWordAction.SetOriginalLang(it)) },
            )
        }
        FormSection(title = "Translation") {
            WordRow(
                label = "Translate",
                word = state.translation,
                language = state.translationLanguage,
                spec = spec,
                onWordChange = { onAction(DefaultAddWordAction.SetTranslation(it)) },
                onLanguageChange = { onAction(DefaultAddWordAction.SetTranslationLanguage(it)) },
            )
            TranslateRow(
                isEnabled = state.canTranslate,
                isTranslating = state.isTranslating,
                usage = state.translationUsage,
                onTranslate = { onAction(DefaultAddWordAction.Translate) },
            )
        }
        FormSection(title = "Details") {
            FormTextField(
                label = "Description",
                value = state.description,
                onValueChange = { onAction(DefaultAddWordAction.SetDescription(it)) },
                placeholder = "Optional, up to $DESCRIPTION_MAX_LENGTH characters",
                maxLength = DESCRIPTION_MAX_LENGTH,
                singleLine = false,
                modifier = Modifier.fillMaxWidth().height(DESCRIPTION_HEIGHT.scaled()),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(FIELD_GAP)) {
                FormTextField(
                    label = "Category",
                    value = state.category,
                    onValueChange = { onAction(DefaultAddWordAction.SetCategory(it)) },
                    modifier = Modifier.weight(1f),
                )
                FormSelectField(
                    label = "CEFR Level",
                    value = state.cefr,
                    items = CEFR.entries,
                    toLabel = { it.name },
                    onSelect = { onAction(DefaultAddWordAction.SetCefr(it)) },
                    modifier = Modifier.width(spec.cefrWidth),
                )
            }
        }
    }
}

@Composable
private fun WordRow(
    label: String,
    word: String,
    language: Language,
    spec: AddWordLayoutSpec,
    onWordChange: (String) -> Unit,
    onLanguageChange: (Language) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(FIELD_GAP)) {
        FormTextField(
            label = label,
            value = word,
            onValueChange = onWordChange,
            modifier = Modifier.weight(1f),
        )
        FormSelectField(
            label = "Language",
            value = language,
            items = SelectableLanguages,
            toLabel = { it.titleCase },
            onSelect = onLanguageChange,
            modifier = Modifier.width(spec.languageWidth),
        )
    }
}
