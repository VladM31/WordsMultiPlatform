package vm.words.ua.words.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppColors
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberInterfaceMaxWidth
import vm.words.ua.core.utils.rememberLabelFontSize

/**
 * Bottom action menu shown when items are selected.
 *
 * @param visible show/hide the menu
 * @param onUnselect called when Unselect is pressed
 * @param onApply called when Apply is pressed
 * @param onPlay starts exercises with the selection; the button is hidden when null
 * @param selectedCount shown as a badge above the show button; no badge when zero
 */
@Composable
fun SelectionBottomMenu(

    onUnselect: () -> Unit,
    applyLabel: String = "Apply",
    onApply: () -> Unit,

    enableShowBtn: Boolean = false,
    onShow: () -> Unit = {},
    selectedCount: Int = 0,

    onPlay: (() -> Unit)? = null,

    modifier: Modifier = Modifier,

    ) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.PrimaryBack)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Buttons wrap to the next line when the screen is too narrow for all of them
        FlowRow(
            modifier = Modifier
                .widthIn(max = rememberInterfaceMaxWidth())
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onUnselect,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.PrimaryBack,
                    contentColor = AppTheme.PrimaryColor
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 1.dp,
                    hoveredElevation = 4.dp
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(text = "Dismiss", fontSize = rememberLabelFontSize())
            }

            if (enableShowBtn) {
                ShowButton(count = selectedCount, onClick = onShow)
            }

            onPlay?.let {
                MenuIconButton(
                    icon = Icons.Filled.PlayArrow,
                    contentDescription = "Play exercises",
                    onClick = it,
                    containerColor = AppTheme.PrimaryColor,
                    contentColor = AppTheme.PrimaryBack
                )
            }

            Button(
                onClick = onApply,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.PrimaryColor,
                    contentColor = AppTheme.PrimaryBack
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(text = applyLabel, fontSize = rememberLabelFontSize(), maxLines = 1)
            }
        }
    }
}

@Composable
private fun ShowButton(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BadgedBox(
        modifier = modifier,
        badge = {
            if (count == 0) {
                return@BadgedBox
            }
            Badge(
                containerColor = AppTheme.SecondaryColor,
                contentColor = AppTheme.PrimaryBack
            ) {
                Text(text = count.toString())
            }
        }
    ) {
        MenuIconButton(
            icon = Icons.Outlined.Fullscreen,
            contentDescription = "Open word",
            onClick = onClick
        )
    }
}

@Composable
private fun MenuIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = AppColors.primaryColor.copy(alpha = 0.15f),
    contentColor: Color = AppColors.primaryColor,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(rememberIconSize() * 0.8f),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(rememberIconSize() * 0.5f)
        )
    }
}
