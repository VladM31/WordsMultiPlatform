package vm.words.ua.core.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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

/** Единая кнопка «назад» для всех экранов: круг с контуром и стрелкой. */
@Composable
fun AppBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    icon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack
) {
    // Родитель может ограничить одну из сторон (например, тулбар в контейнере ниже своей высоты).
    // size() сжимал бы ширину и высоту независимо и давал овал, поэтому берём меньшую сторону.
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val diameter = minOf(size, maxWidth, maxHeight)
        Box(
            modifier = Modifier
                .size(diameter)
                .clip(CircleShape)
                .border(1.5.dp, AppTheme.PrimaryColor, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Back",
                tint = AppTheme.PrimaryColor,
                modifier = Modifier.size(diameter * 0.5f)
            )
        }
    }
}
