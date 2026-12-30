package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import vm.words.ua.core.ui.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> OfflineSelect(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    enabled: Boolean,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember { mutableStateOf(false) }
    val style = rememberOfflineStyle()

    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = { isExpanded = it && enabled },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled)
                .height(style.fieldHeight)
                .alpha(if (enabled) 1f else OfflineStyle.DISABLED_ALPHA)
                .clip(style.controlShape)
                .border(OfflineStyle.BORDER_WIDTH, AppTheme.PrimaryColor, style.controlShape)
                .padding(horizontal = style.rowPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label(selected),
                color = AppTheme.PrimaryColor,
                fontSize = style.controlFontSize,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = AppTheme.PrimaryColor,
                modifier = Modifier.size(style.iconSize)
            )
        }
        ExposedDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
            containerColor = AppTheme.SecondaryBack
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label(option),
                            color = AppTheme.PrimaryColor,
                            fontSize = style.controlFontSize
                        )
                    },
                    onClick = {
                        isExpanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}
