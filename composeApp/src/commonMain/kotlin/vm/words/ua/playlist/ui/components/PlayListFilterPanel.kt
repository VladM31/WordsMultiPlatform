package vm.words.ua.playlist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.PrimaryButton
import vm.words.ua.core.ui.components.TextInput
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.playlist.domain.models.enums.PlaylistSortField
import vm.words.ua.playlist.ui.actions.PlayListFilterAction
import vm.words.ua.playlist.ui.states.PlayListFilterState
import vm.words.ua.words.ui.components.ExpansionMode
import vm.words.ua.words.ui.components.SortSelector

private val PanelWidth = 320.dp

/** Поля фильтра плейлистов. Общие для отдельного экрана и боковой панели. */
@Composable
fun PlayListFilterFields(
    state: PlayListFilterState,
    onAction: (PlayListFilterAction) -> Unit,
    columns: Int,
    modifier: Modifier = Modifier,
    sortTextScale: Float = 1f,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            TextInput(
                label = "Playlist name",
                value = state.name
            ) { onAction(PlayListFilterAction.ChangeName(it.orEmpty())) }
        }

        item {
            TextInput(
                label = "Count from",
                value = state.startCount,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            ) { onAction(PlayListFilterAction.ChangeStartCount(it.orEmpty())) }
        }

        item {
            TextInput(
                label = "Count to",
                value = state.endCount,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            ) { onAction(PlayListFilterAction.ChangeEndCount(it.orEmpty())) }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            SortSelector(
                items = PlaylistSortField.entries.toList(),
                selected = state.sortField,
                toLabel = { it.toLabel() },
                showDefault = false,
                label = "Sort by",
                onSelect = { it?.let { field -> onAction(PlayListFilterAction.SetSortField(field)) } },
                asc = state.asc,
                onToggleAsc = { onAction(PlayListFilterAction.SetAsc(it)) },
                expansionMode = ExpansionMode.Dropdown,
                textScale = sortTextScale
            )
        }
    }
}

/**
 * Боковая панель фильтра для десктопа: показывается рядом со списком плейлистов.
 * [onRight] — панель справа от списка; [onSwapSide] переносит её на другую сторону.
 */
@Composable
fun PlayListFilterSidePanel(
    state: PlayListFilterState,
    onAction: (PlayListFilterAction) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
    onSwapSide: () -> Unit,
    onRight: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxHeight()) {
        if (onRight) PanelDivider()
        Column(
            modifier = Modifier
                .width(PanelWidth)
                .fillMaxHeight()
                .background(AppTheme.PrimaryBack)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter",
                    color = AppTheme.PrimaryText,
                    fontSize = rememberFontSize() * 0.8f,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                PanelIconButton(Icons.Filled.SwapHoriz, "Move filter to the other side", onSwapSide)
                PanelIconButton(Icons.Outlined.Delete, "Clear filter", onClear)
                PanelIconButton(Icons.Filled.Close, "Close filter", onClose)
            }
            PlayListFilterFields(
                state = state,
                onAction = onAction,
                columns = 1,
                modifier = Modifier.weight(1f),
                sortTextScale = 0.75f
            )
            PrimaryButton(
                text = "Find",
                onClick = onApply,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
        }
        if (!onRight) PanelDivider()
    }
}

@Composable
private fun PanelDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(AppTheme.PrimaryColor.copy(alpha = 0.15f))
    )
}

@Composable
private fun PanelIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = AppTheme.PrimaryText, modifier = Modifier.size(22.dp))
    }
}

private fun PlaylistSortField.toLabel(): String = when (this) {
    PlaylistSortField.NAME -> "Name"
    PlaylistSortField.CREATED_AT -> "Created at"
    PlaylistSortField.LAST_READ_DATE -> "Last practiced"
}
