package vm.words.ua.settings.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberLabelFontSize

private val ChipShape = RoundedCornerShape(12.dp)
private const val SELECTED_ALPHA = 0.16f
private const val DISABLED_ALPHA = 0.4f
private const val BORDER_ALPHA = 0.5f

/** One of the mutually exclusive values of a setting. */
@Composable
fun OptionChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = ChipShape,
        label = { Text(text = title, fontSize = rememberLabelFontSize()) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.Transparent,
            labelColor = AppTheme.PrimaryColor,
            selectedContainerColor = AppTheme.PrimaryColor.copy(alpha = SELECTED_ALPHA),
            selectedLabelColor = AppTheme.PrimaryColor,
            disabledContainerColor = Color.Transparent,
            disabledLabelColor = AppTheme.PrimaryColor.copy(alpha = DISABLED_ALPHA),
            disabledSelectedContainerColor = AppTheme.PrimaryColor.copy(alpha = SELECTED_ALPHA / 2)
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = isSelected,
            borderColor = AppTheme.PrimaryColor.copy(alpha = BORDER_ALPHA),
            selectedBorderColor = AppTheme.PrimaryColor,
            disabledBorderColor = AppTheme.PrimaryColor.copy(alpha = DISABLED_ALPHA),
            disabledSelectedBorderColor = AppTheme.PrimaryColor.copy(alpha = DISABLED_ALPHA)
        )
    )
}
