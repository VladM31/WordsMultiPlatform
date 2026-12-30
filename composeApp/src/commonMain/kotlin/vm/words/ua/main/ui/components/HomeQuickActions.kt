package vm.words.ua.main.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.GridButtonItem
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIsWide

private fun titleScale(isWide: Boolean): Float {
    if (isWide) {
        return 1.1f
    }
    return 0.7f
}

/** The "Quick actions" title and the grid of quick actions. */
@Composable
fun HomeQuickActions(
    buttons: List<GridButtonItem>,
    columns: Int,
    gap: Dp,
    cardMinHeight: Dp,
    spacing: Dp,
) {
    val quickFontSize = rememberFontSize() * titleScale(rememberIsWide())
    Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
        Text(
            text = "Quick actions",
            color = AppTheme.PrimaryText,
            fontSize = quickFontSize,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            buttons.chunked(columns).forEach { row ->
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    row.forEach { item ->
                        QuickActionCard(item, Modifier.weight(1f).fillMaxHeight(), cardMinHeight)
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
