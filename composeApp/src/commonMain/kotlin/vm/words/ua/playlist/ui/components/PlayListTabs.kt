package vm.words.ua.playlist.ui.components

import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberLabelFontSize

internal enum class PlayListTab(val title: String) {
    OTHER("Playlists"),
    PINNED("Pinned"),
}

/** Switches between regular and pinned playlists; the pinned tab is off while there are none. */
@Composable
internal fun PlayListTabs(
    selected: PlayListTab,
    isPinnedEnabled: Boolean,
    onSelect: (PlayListTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    TabRow(
        selectedTabIndex = selected.ordinal,
        modifier = modifier,
        containerColor = Color.Transparent,
        contentColor = AppTheme.PrimaryColor,
    ) {
        PlayListTab.entries.forEach { tab ->
            val isEnabled = tab != PlayListTab.PINNED || isPinnedEnabled
            Tab(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                enabled = isEnabled,
                text = {
                    Text(
                        text = tab.title,
                        color = tabColor(isEnabled),
                        fontSize = rememberLabelFontSize() * 0.8f,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
            )
        }
    }
}

@Composable
private fun tabColor(isEnabled: Boolean): Color {
    if (isEnabled) {
        return AppTheme.PrimaryColor
    }
    return AppTheme.PrimaryDisable
}
