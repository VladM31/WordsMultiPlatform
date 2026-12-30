package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import vm.words.ua.core.ui.AppTheme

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
    val style = rememberOfflineStyle()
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
    val rowModifier = modifier.fillMaxWidth().padding(vertical = style.rowPadding)

    if (isWide) {
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(style.spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingText(title = title, hint = hint, modifier = Modifier.weight(1f))
            select(Modifier.width(style.fieldWidth))
        }
        return
    }

    Column(
        modifier = rowModifier,
        verticalArrangement = Arrangement.spacedBy(style.smallSpacing)
    ) {
        SettingText(title = title, hint = hint)
        select(Modifier.fillMaxWidth())
    }
}

@Composable
private fun SettingText(title: String, hint: String, modifier: Modifier = Modifier) {
    val style = rememberOfflineStyle()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(style.textSpacing)) {
        Text(
            text = title,
            color = AppTheme.PrimaryText,
            fontSize = style.controlFontSize,
            fontWeight = FontWeight.SemiBold
        )
        Text(text = hint, color = AppTheme.SecondaryText, fontSize = style.hintFontSize)
    }
}
