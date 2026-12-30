package vm.words.ua.core.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme

private const val CORNER_FRACTION = 0.25f

/** The "back" button of all screens: an outlined rounded square with an arrow. */
@Composable
fun AppBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    icon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack
) {
    // The parent can limit one side only (a toolbar lower than the button), and size() would then
    // shrink the sides independently, so the smaller one is used for both.
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val side = minOf(size, maxWidth, maxHeight)
        val shape = RoundedCornerShape(side * CORNER_FRACTION)
        Box(
            modifier = Modifier
                .size(side)
                .clip(shape)
                .border(1.5.dp, AppTheme.PrimaryColor, shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Back",
                tint = AppTheme.PrimaryColor,
                modifier = Modifier.size(side * 0.5f)
            )
        }
    }
}
