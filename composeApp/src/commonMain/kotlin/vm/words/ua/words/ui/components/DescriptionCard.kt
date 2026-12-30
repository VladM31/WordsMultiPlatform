package vm.words.ua.words.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.navigation.InterceptBackGesture

private const val COLLAPSED_DESCRIPTION_LINES = 6
private const val FONT_SCALE = 1.15f

/** The system toolbar would cover [SelectionPopup], so the description field has none. */
private object NoTextToolbar : TextToolbar {
    override val status: TextToolbarStatus = TextToolbarStatus.Hidden

    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?,
    ) = Unit

    override fun hide() = Unit
}

/**
 * Card with a long description that can be collapsed to a few lines.
 * A selected word or phrase gets a popup above it and can be passed to [onSearch] or [onTranslate].
 */
@Composable
fun DescriptionCard(
    description: String,
    onSearch: (String) -> Unit,
    onTranslate: (String) -> Unit,
    translationLanguage: Language,
    translationLanguages: List<Language>,
    onTranslationLanguageChange: (Language) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember(description) { mutableStateOf(false) }
    var layout by remember(description) { mutableStateOf<TextLayoutResult?>(null) }
    // A read-only text field, unlike SelectionContainer, reports what is selected
    var value by remember(description) { mutableStateOf(TextFieldValue(description)) }
    val isOverflowing = (layout?.lineCount ?: 0) > COLLAPSED_DESCRIPTION_LINES

    // dragging the selection must not leave the screen; a back gesture only drops the selection
    InterceptBackGesture(isEnabled = value.selection.collapsed.not()) {
        value = value.copy(selection = value.selection.collapsed())
    }

    BorderedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CardLabel(text = "Description")
            // The box cuts the text instead of maxLines: the field must not scroll inside,
            // otherwise the popup would not know where the selection is.
            Box(modifier = Modifier.heightIn(max = maxTextHeight(layout, isExpanded)).clipToBounds()) {
                CompositionLocalProvider(LocalTextToolbar provides NoTextToolbar) {
                    BasicTextField(
                        value = value,
                        onValueChange = { value = it },
                        readOnly = true,
                        textStyle = TextStyle(
                            color = AppTheme.PrimaryText,
                            fontSize = rememberLabelFontSize() * FONT_SCALE,
                            lineHeight = rememberLabelFontSize() * FONT_SCALE * LINE_HEIGHT_SCALE,
                        ),
                        onTextLayout = { layout = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.Top, unbounded = true),
                    )
                }
                SelectionPopup(
                    value = value,
                    layout = layout,
                    onSearch = onSearch,
                    onTranslate = onTranslate,
                    translationLanguage = translationLanguage,
                    translationLanguages = translationLanguages,
                    onTranslationLanguageChange = onTranslationLanguageChange,
                    onDone = { value = value.copy(selection = value.selection.collapsed()) },
                )
            }

            if (isOverflowing) {
                TextButton(onClick = { isExpanded = isExpanded.not() }) {
                    Text(
                        text = expandLabel(isExpanded),
                        color = AppTheme.PrimaryColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun maxTextHeight(layout: TextLayoutResult?, isExpanded: Boolean): Dp {
    if (isExpanded || layout == null) {
        return Dp.Infinity
    }
    if (layout.lineCount <= COLLAPSED_DESCRIPTION_LINES) {
        return Dp.Infinity
    }
    return with(LocalDensity.current) { layout.getLineBottom(COLLAPSED_DESCRIPTION_LINES - 1).toDp() }
}

private fun expandLabel(isExpanded: Boolean): String {
    if (isExpanded) {
        return "Show less"
    }
    return "Show more"
}
