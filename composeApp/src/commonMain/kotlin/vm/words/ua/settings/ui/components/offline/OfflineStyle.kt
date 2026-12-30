package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberScaleFactor

/**
 * Sizes of the "Offline" screen for the current window.
 *
 * @param scale scale factor of the window, applied to the sizes of the design
 * @param fontSize app font size of the window, the text sizes are its fractions
 */
internal class OfflineStyle(scale: Float, fontSize: TextUnit) {
    val cardShape = RoundedCornerShape(16.dp * scale)
    val controlShape = RoundedCornerShape(12.dp * scale)
    val cardPadding = 20.dp * scale
    val spacing = 24.dp * scale
    val smallSpacing = 12.dp * scale
    val textSpacing = 4.dp * scale
    val rowPadding = 16.dp * scale
    val usageRowPadding = 13.dp * scale
    val controlHeight = 52.dp * scale
    val fieldHeight = 48.dp * scale
    val fieldWidth = 220.dp * scale
    val dialogMaxWidth = 360.dp * scale
    val iconSize = 20.dp * scale

    val hintFontSize = fontSize * 0.55f
    val controlFontSize = fontSize * 0.7f
    val valueFontSize = fontSize * 0.75f
    val sectionLetterSpacing = 1.sp * scale

    companion object {
        val BORDER_WIDTH = 2.dp
        const val LINE_ALPHA = 0.2f
        const val DISABLED_ALPHA = 0.5f
    }
}

@Composable
internal fun rememberOfflineStyle(): OfflineStyle {
    val scale = rememberScaleFactor()
    val fontSize = rememberFontSize()
    return remember(scale, fontSize) { OfflineStyle(scale, fontSize) }
}
