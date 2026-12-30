package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme

private val IconSpacing = 12.dp

/** A button filled with [color]; while [isLoading] a progress indicator replaces its content. */
@Composable
internal fun OfflineFilledButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    color: Color = AppTheme.PrimaryColor,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    // Light themes keep a light label on the fill, dark themes a dark one
    val contentColor = AppTheme.PrimaryBack
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = OfflineStyle.ControlShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = contentColor,
            disabledContainerColor = color.copy(alpha = OfflineStyle.DISABLED_ALPHA),
            disabledContentColor = contentColor
        ),
        modifier = modifier.fillMaxWidth().height(OfflineStyle.ControlHeight)
    ) {
        ButtonContent(text = text, icon = icon, color = contentColor, isLoading = isLoading)
    }
}

@Composable
internal fun OfflineOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    color: Color = AppTheme.PrimaryColor,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val shownColor = if (enabled) color else color.copy(alpha = OfflineStyle.DISABLED_ALPHA)
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = OfflineStyle.ControlShape,
        border = BorderStroke(OfflineStyle.BorderWidth, shownColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color, disabledContentColor = shownColor),
        modifier = modifier.fillMaxWidth().height(OfflineStyle.ControlHeight)
    ) {
        ButtonContent(text = text, icon = icon, color = shownColor, isLoading = isLoading)
    }
}

@Composable
private fun ButtonContent(text: String, icon: ImageVector?, color: Color, isLoading: Boolean) {
    if (isLoading) {
        CircularProgressIndicator(color = color, modifier = Modifier.size(OfflineStyle.IconSize))
        return
    }
    icon?.let {
        Icon(imageVector = it, contentDescription = null, modifier = Modifier.size(OfflineStyle.IconSize))
        Spacer(modifier = Modifier.width(IconSpacing))
    }
    Text(text = text, fontSize = OfflineStyle.ControlFontSize, fontWeight = FontWeight.SemiBold)
}
