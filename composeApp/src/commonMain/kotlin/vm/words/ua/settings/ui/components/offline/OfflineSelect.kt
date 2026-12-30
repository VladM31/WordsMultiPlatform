package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme

private val ContentPadding = 16.dp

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

    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = { isExpanded = it && enabled },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled)
                .height(OfflineStyle.FieldHeight)
                .alpha(if (enabled) 1f else OfflineStyle.DISABLED_ALPHA)
                .clip(OfflineStyle.ControlShape)
                .border(OfflineStyle.BorderWidth, AppTheme.PrimaryColor, OfflineStyle.ControlShape)
                .padding(horizontal = ContentPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label(selected),
                color = AppTheme.PrimaryColor,
                fontSize = OfflineStyle.ControlFontSize,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = AppTheme.PrimaryColor,
                modifier = Modifier.size(OfflineStyle.IconSize)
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
                            fontSize = OfflineStyle.ControlFontSize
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
