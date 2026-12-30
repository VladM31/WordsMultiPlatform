package vm.words.ua.playlist.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.di.rememberInstance
import vm.words.ua.playlist.domain.models.PlayListCount
import vm.words.ua.playlist.ui.actions.PlayListAction
import vm.words.ua.playlist.ui.vms.PlayListViewModel

/**
 * Dialog component to select an existing playlist and confirm with Create.
 * Displays playlist name and word count. Supports infinite scroll via PlayListViewModel.
 *
 * @param onDismiss called when dialog should close without creating
 * @param onPin called with selected playlist id when user presses Create
 * @param viewModel optional injection, defaults to resolved PlayListViewModel
 */
@Suppress("FrequentlyChangingValue")
@Composable
fun SelectPlayListDialog(
    onDismiss: () -> Unit,
    onPin: (String) -> Unit,
    viewModel: PlayListViewModel = rememberInstance()
) {
    val state by viewModel.state.collectAsState()
    var selectedId by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf(PlayListTab.OTHER) }

    val isPinnedEnabled = state.pinnedPlayList.content.isNotEmpty()
    // The pinned list is emptied while it reloads, so fall back to the regular one
    val tab = selectedTab.takeIf { isPinnedEnabled } ?: PlayListTab.OTHER
    val isPinnedTab = tab == PlayListTab.PINNED
    val section = state.pinnedPlayList.takeIf { isPinnedTab } ?: state.otherPlayList

    val listState = key(tab) { rememberLazyListState() }
    val playlists = section.content
    val isLoading = state.pinnedPlayList.isLoading || state.otherPlayList.isLoading
    val hasMore = section.hasMore

    // Trigger loading more when nearing end
    LaunchedEffect(tab, listState.firstVisibleItemIndex, isLoading, hasMore) {
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        val total = playlists.size
        if (!isLoading && hasMore && total > 0 && lastVisible >= total - 3) {
            viewModel.sent(PlayListAction.LoadMore(isPinnedTab))
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.medium) {
            Column(
                modifier = Modifier
                    .widthIn(min = 280.dp, max = 420.dp)
                    .heightIn(min = 300.dp, max = 600.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {


                // Create new playlist section
                TopBar(viewModel, onCreate = { selectedTab = PlayListTab.OTHER })

                PlayListTabs(
                    selected = tab,
                    isPinnedEnabled = isPinnedEnabled,
                    onSelect = { selectedTab = it }
                )

                if (state.error != null) {
                    Text(
                        text = state.error ?: "Error",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (playlists.isEmpty() && isLoading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        return@Box
                    }
                    if (playlists.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "No playlists found",
                                color = AppTheme.PrimaryColor,
                                fontSize = rememberFontSize()
                            )
                        }
                        return@Box
                    }
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(playlists, key = { it.id }) { item ->
                            PlayListItem(item, selectedId) {
                                selectedId = item.id
                            }
                        }
                        if (isLoading) {
                            item("loading_more") {
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            }
                        }
                    }
                }

                validationError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(onClick = onDismiss) { Text("Dismiss") }
                    Spacer(Modifier.width(12.dp))
                    Button(onClick = {
                        val id = selectedId
                        if (id == null) {
                            validationError = "Please select a playlist"
                            return@Button
                        }
                        onPin(id)
                        onDismiss()
                    }, enabled = playlists.isNotEmpty() || selectedId != null) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(
    viewModel: PlayListViewModel,
    onCreate: () -> Unit
) {
    var showCreateField by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var createError by remember { mutableStateOf<String?>(null) }

    val labelFontSize = rememberLabelFontSize() * 0.65
    val labelFontHeight = labelFontSize * 1.1

    val headerFontSize = rememberLabelFontSize() * 0.8
    val headerFontHeight = labelFontSize * 1.1

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Select Playlist",
                color = AppTheme.PrimaryColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = headerFontSize,
                lineHeight = headerFontHeight,
            )

            AnimatedVisibility(
                visible = !showCreateField,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                TextButton(
                    onClick = { showCreateField = true },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = AppTheme.PrimaryColor
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Create New",
                        fontSize = labelFontSize,
                        lineHeight = labelFontHeight
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showCreateField,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = AppTheme.SecondaryBack,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = {
                        newPlaylistName = it
                        createError = null
                    },
                    placeholder = {
                        Text(
                            text = "Enter playlist name",
                            color = AppTheme.SecondaryText
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = createError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AppTheme.PrimaryText,
                        unfocusedTextColor = AppTheme.PrimaryText,
                        cursorColor = AppTheme.PrimaryColor,
                        focusedBorderColor = AppTheme.PrimaryColor,
                        unfocusedBorderColor = AppTheme.PrimaryDisable,
                        errorBorderColor = AppTheme.Error,
                        focusedContainerColor = AppTheme.PrimaryBack,
                        unfocusedContainerColor = AppTheme.PrimaryBack
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                AnimatedVisibility(visible = createError != null) {
                    Text(
                        text = createError ?: "",
                        color = AppTheme.Error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            showCreateField = false
                            newPlaylistName = ""
                            createError = null
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = AppTheme.SecondaryText
                        )
                    ) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (newPlaylistName.isBlank()) {
                                createError = "Name cannot be empty"
                            } else {
                                viewModel.sent(PlayListAction.Create(newPlaylistName.trim()))
                                onCreate()
                                newPlaylistName = ""
                                showCreateField = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.PrimaryColor,
                            contentColor = AppTheme.PrimaryBack
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Save",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayListItem(
    item: PlayListCount,
    selectedId: String?,
    onClick: () -> Unit = {}
) {
    val selected = item.id == selectedId
    val isNotPinned = remember(item.id) {
        item.pinnedAt == null
    }
    val iconSize = rememberIconSize() * 0.6f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                color = if (selected) AppTheme.PrimaryColor.copy(alpha = 0.15f)
                else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = if (selected) AppTheme.PrimaryColor.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,

        ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = item.name,
                color = AppTheme.PrimaryColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                fontSize = rememberLabelFontSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${item.count} words",
                    color = AppTheme.PrimaryColor,
                    fontSize = rememberLabelFontSize() * 0.85f
                )
                if (isNotPinned) {
                    return@Row
                }
                Icon(
                    imageVector = Icons.Filled.PushPin,
                    contentDescription = "Pinned playlist",
                    modifier = Modifier.size(iconSize),
                    tint = AppTheme.PrimaryColor,
                )
            }
        }
    }
}
