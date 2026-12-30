package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme

private val TextSpacing = 4.dp
private val RowPadding = 16.dp

/**
 * A setting with its explanation and the choice of a value.
 *
 * @param isWide puts the choice to the right of the text instead of under it
 */
@Composable
internal fun <T> OfflineSettingRow(
    title: String,
    hint: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    enabled: Boolean,
    isWide: Boolean,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val select: @Composable (Modifier) -> Unit = { selectModifier ->
        OfflineSelect(
            options = options,
            selected = selected,
            label = label,
            enabled = enabled,
            onSelect = onSelect,
            modifier = selectModifier
        )
    }
    val rowModifier = modifier.fillMaxWidth().padding(vertical = RowPadding)

    if (isWide) {
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(OfflineStyle.Spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingText(title = title, hint = hint, modifier = Modifier.weight(1f))
            select(Modifier.width(OfflineStyle.FieldWidth))
        }
        return
    }

    Column(
        modifier = rowModifier,
        verticalArrangement = Arrangement.spacedBy(OfflineStyle.SmallSpacing)
    ) {
        SettingText(title = title, hint = hint)
        select(Modifier.fillMaxWidth())
    }
}

@Composable
private fun SettingText(title: String, hint: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TextSpacing)) {
        Text(
            text = title,
            color = AppTheme.PrimaryText,
            fontSize = OfflineStyle.TitleFontSize,
            fontWeight = FontWeight.SemiBold
        )
        Text(text = hint, color = AppTheme.SecondaryText, fontSize = OfflineStyle.HintFontSize)
    }
}
