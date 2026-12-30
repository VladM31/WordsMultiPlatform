package vm.words.ua.words.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberLabelFontSize

private const val MAX_QUERY_LENGTH = 50
private const val MAX_TRANSLATION_LENGTH = 1000

internal fun TextRange.collapsed(): TextRange = TextRange(max)

/**
 * "Find | Translate | Copy" menu above the selected part of a text field; below it when there is no room.
 * Must be placed in the same box as the field, at its top-left corner.
 */
@Composable
internal fun SelectionPopup(
    value: TextFieldValue,
    layout: TextLayoutResult?,
    onSearch: (String) -> Unit,
    onTranslate: (String) -> Unit,
    onDone: () -> Unit,
) {
    if (layout == null || value.selection.collapsed) {
        return
    }
    val clipboard = LocalClipboardManager.current
    val gap = with(LocalDensity.current) { 8.dp.roundToPx() }
    val selected = value.text.substring(value.selection.min, value.selection.max)
    val target = layout.getBoundingBox(value.selection.min)
    val position = remember(target, gap) { AboveSelectionPosition(target, gap) }
    val query = selected.toQuery()
    val translatable = selected.toTranslatable()

    Popup(popupPositionProvider = position) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AppTheme.SecondaryBack,
            border = BorderStroke(1.dp, AppTheme.PrimaryColor),
            shadowElevation = 6.dp,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (query.isNotEmpty()) {
                    PopupAction("Find", Icons.Outlined.Search, onClick = {
                        onDone()
                        onSearch(query)
                    })
                }
                if (translatable.isNotEmpty()) {
                    PopupAction("Translate", Icons.Outlined.Translate, onClick = {
                        onDone()
                        onTranslate(translatable)
                    })
                }
                PopupAction("Copy", Icons.Outlined.ContentCopy, onClick = {
                    clipboard.setText(AnnotatedString(selected))
                    onDone()
                })
            }
        }
    }
}

/** The selection without surrounding punctuation; empty when it is too long to be searched. */
private fun String.toQuery(): String = trim { !it.isLetterOrDigit() }
    .takeIf { it.length <= MAX_QUERY_LENGTH }
    .orEmpty()

/** The trimmed selection; empty when it is longer than the translation service accepts. */
private fun String.toTranslatable(): String = trim()
    .takeIf { it.length <= MAX_TRANSLATION_LENGTH }
    .orEmpty()

@Composable
private fun PopupAction(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(onClick = onClick, modifier = modifier) {
        Icon(icon, contentDescription = null, tint = AppTheme.PrimaryColor, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            color = AppTheme.PrimaryColor,
            fontSize = rememberLabelFontSize() * 0.8f,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Centers the popup over [target], a rectangle relative to the anchor. */
private class AboveSelectionPosition(
    private val target: Rect,
    private val gap: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
        val x = (anchorBounds.left + target.center.x.toInt() - popupContentSize.width / 2).coerceIn(0, maxX)
        val above = anchorBounds.top + target.top.toInt() - popupContentSize.height - gap
        val below = anchorBounds.top + target.bottom.toInt() + gap
        return IntOffset(x, above.takeIf { it >= 0 } ?: below)
    }
}
