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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberLabelFontSize

@Composable
fun StatCard(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = CardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(if (compact) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(rememberIconSize() * (if (compact) 0.95f else 1.6f))
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(rememberIconSize() * (if (compact) 0.55f else 1f))
                )
            }
            Spacer(Modifier.width(if (compact) 8.dp else 10.dp))
            Column {
                Text(
                    text = value,
                    color = AppTheme.PrimaryText,
                    fontSize = rememberFontSize() * (if (compact) 0.85f else 1.2f),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = label.uppercase(),
                    color = AppTheme.SecondaryText,
                    fontSize = rememberLabelFontSize() * (if (compact) 0.65f else 0.75f),
                    letterSpacing = if (compact) 0.5.sp else 1.sp,
                    maxLines = 2
                )
            }
        }
    }
}
