package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import vm.words.ua.core.ui.AppColors

private const val PLACEHOLDER_ALPHA = 0.65f

@Composable
internal fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    maxLength: Int = 255,
    singleLine: Boolean = true,
) {
    val color = AppColors.primaryColor
    val textStyle = bodyTextStyle().copy(color = color)

    // the whole box is the decoration of the text field, so a tap anywhere in it focuses the input
    BasicTextField(
        value = value,
        onValueChange = { onValueChange(it.take(maxLength)) },
        modifier = modifier,
        textStyle = textStyle,
        singleLine = singleLine,
        cursorBrush = SolidColor(color),
        decorationBox = { innerTextField ->
            FieldBox(label = label, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle.copy(color = color.copy(alpha = PLACEHOLDER_ALPHA)),
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}
