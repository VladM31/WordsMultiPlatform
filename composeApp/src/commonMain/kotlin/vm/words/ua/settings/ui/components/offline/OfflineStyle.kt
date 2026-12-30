package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sizes of the "Offline" screen as they are in its design, the same on every screen width. */
internal object OfflineStyle {
    val CardShape = RoundedCornerShape(16.dp)
    val ControlShape = RoundedCornerShape(12.dp)
    val CardPadding = 20.dp
    val Spacing = 24.dp
    val SmallSpacing = 12.dp
    val ControlHeight = 52.dp
    val FieldHeight = 48.dp
    val FieldWidth = 220.dp
    val BorderWidth = 2.dp
    val IconSize = 20.dp

    val SectionFontSize = 13.sp
    val TitleFontSize = 17.sp
    val HintFontSize = 13.sp
    val ControlFontSize = 16.sp
    val ValueFontSize = 18.sp
    val SectionLetterSpacing = 1.sp

    const val LINE_ALPHA = 0.2f
    const val DISABLED_ALPHA = 0.5f
}
