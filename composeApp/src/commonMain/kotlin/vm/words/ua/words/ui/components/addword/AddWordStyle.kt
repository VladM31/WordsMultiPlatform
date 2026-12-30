package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.core.utils.rememberScaleFactor

internal val AddWordCornerShape = RoundedCornerShape(12.dp)
internal val AddWordBorderWidth = 1.5.dp
internal val AddWordFieldHeight = 58.dp
internal val AddWordButtonHeight = 44.dp
internal const val ADD_WORD_TINT_ALPHA = 0.06f

private const val LINE_HEIGHT_SCALE = 1.3f
private const val CAPTION_SCALE = 0.75f
private const val SECONDARY_SCALE = 0.85f
private const val BUTTON_SCALE = 1.1f

/** A size designed for a phone, enlarged together with the fonts on bigger screens. */
@Composable
internal fun Dp.scaled(): Dp = this * rememberScaleFactor()

/** Labels inside the fields. */
@Composable
internal fun captionTextStyle(): TextStyle = textStyle(rememberLabelFontSize() * CAPTION_SCALE)

/** Section titles, hints, file names and small buttons. */
@Composable
internal fun secondaryTextStyle(): TextStyle = textStyle(rememberLabelFontSize() * SECONDARY_SCALE)

/** Values of the fields and switches. */
@Composable
internal fun bodyTextStyle(): TextStyle = textStyle(rememberLabelFontSize())

@Composable
internal fun buttonTextStyle(): TextStyle = textStyle(rememberLabelFontSize() * BUTTON_SCALE)

// the line height follows the font, otherwise the fixed one of the theme clips large texts
private fun textStyle(fontSize: TextUnit) = TextStyle(fontSize = fontSize, lineHeight = fontSize * LINE_HEIGHT_SCALE)
