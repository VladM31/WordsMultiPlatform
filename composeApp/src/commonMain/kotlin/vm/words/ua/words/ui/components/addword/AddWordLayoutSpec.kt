package vm.words.ua.words.ui.components.addword

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Sizes of the "Add word" screen, chosen once from the width of the window. */
internal data class AddWordLayoutSpec(
    val isWide: Boolean,
    val sidePadding: Dp,
    val maxWidth: Dp,
    val languageWidth: Dp,
    val cefrWidth: Dp,
)

private val WIDE_MIN_WIDTH = 700.dp
private val MAX_CONTENT_WIDTH = 902.dp

@Composable
internal fun rememberAddWordLayoutSpec(width: Dp): AddWordLayoutSpec {
    val isWide = width >= WIDE_MIN_WIDTH
    val sidePadding = 40.dp.takeIf { isWide } ?: 20.dp
    return AddWordLayoutSpec(
        isWide = isWide,
        sidePadding = sidePadding,
        maxWidth = MAX_CONTENT_WIDTH.scaled() + sidePadding * 2,
        languageWidth = 150.dp.scaled(),
        cefrWidth = 120.dp.scaled(),
    )
}
