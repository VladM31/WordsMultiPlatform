package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import vm.words.ua.core.ui.AppTheme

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
    val style = rememberOfflineStyle()
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = style.controlShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = contentColor,
            disabledContainerColor = color.copy(alpha = OfflineStyle.DISABLED_ALPHA),
            disabledContentColor = contentColor
        ),
        modifier = modifier.fillMaxWidth().height(style.controlHeight)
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
    val style = rememberOfflineStyle()
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = style.controlShape,
        border = BorderStroke(OfflineStyle.BORDER_WIDTH, shownColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color, disabledContentColor = shownColor),
        modifier = modifier.fillMaxWidth().height(style.controlHeight)
    ) {
        ButtonContent(text = text, icon = icon, color = shownColor, isLoading = isLoading)
    }
}

@Composable
private fun ButtonContent(text: String, icon: ImageVector?, color: Color, isLoading: Boolean) {
    val style = rememberOfflineStyle()
    if (isLoading) {
        CircularProgressIndicator(color = color, modifier = Modifier.size(style.iconSize))
        return
    }
    icon?.let {
        Icon(imageVector = it, contentDescription = null, modifier = Modifier.size(style.iconSize))
        Spacer(modifier = Modifier.width(style.smallSpacing))
    }
    Text(text = text, fontSize = style.controlFontSize, fontWeight = FontWeight.SemiBold)
}
