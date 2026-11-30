package vm.words.ua.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberScaleFactor

private const val MENU_TEXT_SCALE = 0.7f
private const val BUTTON_SIZE = 40
private const val BUTTON_SIZE_SCALE = 1.2f

data class PopupMenuItem(
    val text: String,
    val icon: ImageVector? = null,
    val onClick: () -> Unit
)

/** Icon button that opens a dropdown list styled like the profile menu on the home screen. */
@Composable
fun PopupMenuButton(
    items: List<PopupMenuItem>,
    modifier: Modifier = Modifier,
    buttonVector: ImageVector = Icons.Filled.Settings
) {
    var expanded by remember { mutableStateOf(false) }

    val iconSize = (BUTTON_SIZE * rememberScaleFactor()).dp
    val buttonSize = iconSize * BUTTON_SIZE_SCALE

    Box(modifier) {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.size(buttonSize)
        ) {
            Icon(
                imageVector = buttonVector,
                contentDescription = "Menu",
                tint = AppTheme.PrimaryColor,
                modifier = Modifier.size(iconSize)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = AppTheme.SecondaryBack
        ) {
            items.forEach { item ->
                PopupMenuRow(
                    item = item,
                    onDismiss = { expanded = false }
                )
            }
        }
    }
}

@Composable
private fun PopupMenuRow(
    item: PopupMenuItem,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    DropdownMenuItem(
        modifier = modifier,
        text = {
            Text(
                text = item.text,
                color = AppTheme.PrimaryText,
                fontSize = rememberFontSize() * MENU_TEXT_SCALE
            )
        },
        leadingIcon = item.icon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AppTheme.PrimaryColor
                )
            }
        },
        onClick = {
            onDismiss()
            item.onClick()
        }
    )
}
