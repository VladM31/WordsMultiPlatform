package vm.words.ua.main.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.GridButtonItem
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberIsWide

private fun labelScale(isWide: Boolean): Float {
    if (isWide) {
        return 1f
    }
    return 0.8f
}

private fun cardAlpha(isAvailable: Boolean): Float {
    if (isAvailable) {
        return 1f
    }
    return 0.4f
}

@Composable
fun QuickActionCard(
    item: GridButtonItem,
    modifier: Modifier = Modifier,
    minHeight: Dp = 0.dp
) {
    val btnFontSize = rememberFontSize() * labelScale(rememberIsWide())
    Surface(
        modifier = modifier
            .then(item.modifier)
            .alpha(cardAlpha(item.isAvailable)),
        shape = BigCardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = 0.2f)),
        onClick = { if (item.isAvailable) item.onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(rememberIconSize() * 1.2f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppTheme.PrimaryColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    item.icon?.let {
                        Icon(
                            it,
                            contentDescription = null,
                            tint = AppTheme.PrimaryColor,
                            modifier = Modifier.size(rememberIconSize() * 0.9f)
                        )
                    }
                }
                Icon(
                    Icons.Filled.NorthEast,
                    contentDescription = null,
                    tint = AppTheme.PrimaryColor.copy(alpha = 0.5f),
                    modifier = Modifier.size(rememberIconSize() * 0.75f)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = item.text,
                color = AppTheme.PrimaryText,
                fontSize = btnFontSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )
        }
    }
}
