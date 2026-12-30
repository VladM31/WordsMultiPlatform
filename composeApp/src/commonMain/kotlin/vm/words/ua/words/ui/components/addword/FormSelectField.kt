package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppColors

@Composable
internal fun <T> FormSelectField(
    label: String,
    value: T,
    items: List<T>,
    toLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember { mutableStateOf(false) }
    val color = AppColors.primaryColor

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AddWordCornerShape)
                .clickable { isExpanded = true },
        ) {
            FieldBox(label = label, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = toLabel(value),
                    color = color,
                    style = bodyTextStyle(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = color,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).size(24.dp.scaled()),
            )
        }
        DropdownMenu(expanded = isExpanded, onDismissRequest = { isExpanded = false }) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(toLabel(item), color = color, style = bodyTextStyle()) },
                    onClick = {
                        onSelect(item)
                        isExpanded = false
                    },
                )
            }
        }
    }
}
