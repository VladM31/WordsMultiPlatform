package vm.words.ua.main.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme

/** Прогресс из сегментов: не больше 12, чтобы полоски оставались читаемыми. */
@Composable
internal fun SegmentedProgress(done: Int, total: Int) {
    val segments = total.coerceIn(1, 12)
    val filled = if (total <= 0) 0 else ((done.toFloat() / total) * segments).toInt().coerceIn(0, segments)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(segments) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (index < filled) AppTheme.PrimaryColor
                        else AppTheme.PrimaryColor.copy(alpha = 0.15f)
                    )
            )
        }
    }
}
