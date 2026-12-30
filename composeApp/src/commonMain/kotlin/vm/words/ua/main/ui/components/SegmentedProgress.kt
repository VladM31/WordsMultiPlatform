package vm.words.ua.main.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme

private const val MAX_SEGMENTS = 12

private fun filledSegments(done: Int, total: Int, segments: Int): Int {
    if (total <= 0) {
        return 0
    }
    return ((done.toFloat() / total) * segments).toInt().coerceIn(0, segments)
}

@Composable
private fun segmentColor(isFilled: Boolean): Color {
    if (isFilled) {
        return AppTheme.PrimaryColor
    }
    return AppTheme.PrimaryColor.copy(alpha = 0.15f)
}

/** Segmented progress bar: at most [MAX_SEGMENTS] segments so that they stay readable. */
@Composable
internal fun SegmentedProgress(done: Int, total: Int) {
    val segments = total.coerceIn(1, MAX_SEGMENTS)
    val filled = filledSegments(done, total, segments)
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
                    .background(segmentColor(index < filled))
            )
        }
    }
}
