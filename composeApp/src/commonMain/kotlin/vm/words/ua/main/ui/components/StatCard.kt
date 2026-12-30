package vm.words.ua.main.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberLabelFontSize

/** Sizes of a stat card, chosen once by the `compact` flag. */
internal data class StatCardSpec(
    val padding: Dp,
    val gap: Dp,
    val iconBoxScale: Float,
    val iconScale: Float,
    val valueScale: Float,
    val labelScale: Float,
    val letterSpacing: TextUnit,
)

private val CompactSpec = StatCardSpec(8.dp, 8.dp, 0.95f, 0.55f, 0.85f, 0.65f, 0.5.sp)
private val RegularSpec = StatCardSpec(12.dp, 10.dp, 1.6f, 1f, 1.2f, 0.75f, 1.sp)

internal fun statCardSpec(compact: Boolean): StatCardSpec {
    if (compact) {
        return CompactSpec
    }
    return RegularSpec
}

@Composable
fun StatCard(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val spec = statCardSpec(compact)
    Surface(
        modifier = modifier,
        shape = CardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(spec.padding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(rememberIconSize() * spec.iconBoxScale)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(rememberIconSize() * spec.iconScale)
                )
            }
            Spacer(Modifier.width(spec.gap))
            Column {
                Text(
                    text = value,
                    color = AppTheme.PrimaryText,
                    fontSize = rememberFontSize() * spec.valueScale,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = label.uppercase(),
                    color = AppTheme.SecondaryText,
                    fontSize = rememberLabelFontSize() * spec.labelScale,
                    letterSpacing = spec.letterSpacing,
                    maxLines = 2
                )
            }
        }
    }
}
