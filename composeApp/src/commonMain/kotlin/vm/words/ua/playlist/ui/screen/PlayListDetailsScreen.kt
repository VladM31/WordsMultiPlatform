package vm.words.ua.playlist.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vm.words.ua.core.ui.AppColors
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.AppToolBar
import vm.words.ua.core.ui.components.PopupMenuButton
import vm.words.ua.core.ui.components.PopupMenuItem
import vm.words.ua.core.utils.*
import vm.words.ua.di.rememberInstance
import vm.words.ua.exercise.ui.bundles.ExerciseSelectionBundle
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.playlist.domain.models.bundles.PlayListDetailsBundle
import vm.words.ua.playlist.ui.actions.PlayListAction
import vm.words.ua.playlist.ui.actions.PlayListDetailsAction
import vm.words.ua.playlist.ui.components.OfflineNotice
import vm.words.ua.playlist.ui.vms.PlayListDetailsViewModel
import vm.words.ua.utils.net.hasInternet
import vm.words.ua.words.ui.bundles.WordDetailsBundle
import vm.words.ua.words.ui.components.WordItem


@Composable
fun PlayListDetailsScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val viewModel = rememberInstance<PlayListDetailsViewModel>()
    val state by viewModel.state.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }

    // Get playListId from navigation params or use the one already stored in state
    val playListId = navController.getParam<PlayListDetailsBundle>(Screen.PlayListDetails.route)?.playListId
        ?: state.id.takeIf { it.isNotEmpty() }

    if (playListId == null) {
        navController.popBackStack()
        return
    }

    LaunchedEffect(playListId) {
        // Only fetch if we don't have this playlist loaded yet
        if (state.id != playListId) {
            viewModel.sent(PlayListDetailsAction.Fetch(playListId))
        }
    }

    val isOnline = hasInternet()
    val isReadOnly = !isOnline || state.savedAt != null

    // The network is back: replace the copy with the fresh playlist
    LaunchedEffect(isOnline) {
        if (isOnline && (state.savedAt != null || state.isMissing)) {
            viewModel.sent(PlayListDetailsAction.Fetch(playListId))
        }
    }

    LaunchedEffect(state.isEnd) {
        if (state.isEnd) {
            navController.popBackStack(PlayListAction.ReFetch)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.PrimaryBack)
            .padding(top = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = rememberInterfaceMaxWidth())
                .fillMaxWidth()
                .height(40.dp * rememberScaleFactor())
        ) {
            AppToolBar(
                title = state.name,
                showBackButton = true,
                onBackClick = { navController.popBackStack() },
                showAdditionalButton = false
            )

            if (!isReadOnly) {
                // Popup menu positioned at top right
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(end = 10.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {

                    PopupMenuButton(
                        items = listOf(
                            PopupMenuItem(
                                text = "Edit",
                                icon = Icons.Filled.Edit,
                                onClick = { showEditDialog = true }
                            ),
                            PopupMenuItem(
                                text = "Delete",
                                icon = Icons.Filled.Delete,
                                onClick = { viewModel.sent(PlayListDetailsAction.Delete) }
                            )
                        )
                    )
                }
            }
        }

        if (isReadOnly) {
            OfflineNotice(savedAt = state.savedAt)
        }

        if (state.isMissing) {
            Text(
                text = if (isOnline) "Playlist not found" else "This playlist is not saved on this device",
                color = AppTheme.SecondaryText,
                fontSize = rememberFontSize(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier

                    .widthIn(max = rememberInterfaceMaxWidth())
                    .padding(horizontal = 5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                itemsIndexed(
                    items = state.words,
                    key = { _, word -> word.userWord.id }
                ) { index, pinnedWord ->
                    WordItem(
                        word = pinnedWord.userWord.word,
                        isSelected = state.selectedWords.containsKey(pinnedWord.userWord.id),
                        notSelectedIcon = Icons.Filled.CheckBoxOutlineBlank,
                        selectedIcon = Icons.Filled.CheckBox,
                        onSelect = {
                            viewModel.sent(
                                PlayListDetailsAction.SelectWord(
                                    pinnedWord.userWord.id,
                                    index
                                )
                            )
                        },
                        onOpen = {
                            navController.navigate(
                                Screen.WordDetails,
                                WordDetailsBundle(
                                    userWord = pinnedWord.userWord,
                                    word = pinnedWord.userWord.word,
                                    isReadOnly = isReadOnly
                                )
                            )
                        }
                    )
                }
            }
        }

        // Bottom control panel
        BottomControlPanel(
            selectedWordsCount = state.selectedWords.size,
            totalWordsCount = state.words.size,
            isReadOnly = isReadOnly,
            onUnselect = { viewModel.sent(PlayListDetailsAction.UnSelect) },
            onUnpin = { viewModel.sent(PlayListDetailsAction.UnPin) },
            onPlay = {
                navController.navigate(
                    Screen.ExerciseSelection,
                    ExerciseSelectionBundle(
                        playListId = state.id,
                        words = state.getSelectedWords()
                    )
                )
            }
        )
    }

    if (showEditDialog.not()) {
        return
    }
    EditPlayListDialog(
        currentName = state.name,
        onDismiss = { showEditDialog = false },
        onConfirm = { newName ->
            viewModel.sent(PlayListDetailsAction.HandleEdit(newName))
            showEditDialog = false
        }
    )
}

@Composable
private fun EditPlayListDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Playlist",
                color = AppTheme.PrimaryColor,
                fontSize = 20.sp
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Playlist Name") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppTheme.PrimaryColor,
                    unfocusedBorderColor = AppTheme.PrimaryGray,
                    focusedLabelColor = AppTheme.PrimaryColor,
                    unfocusedLabelColor = AppTheme.PrimaryGray,
                    focusedTextColor = AppTheme.PrimaryColor,
                    unfocusedTextColor = AppTheme.PrimaryColor
                ),
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.PrimaryColor
                )
            ) {
                Text("Save", color = AppTheme.PrimaryBack)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AppTheme.PrimaryColor)
            }
        },
        containerColor = AppTheme.SecondaryBack
    )
}

@Composable
private fun BottomControlPanel(
    selectedWordsCount: Int,
    totalWordsCount: Int,
    isReadOnly: Boolean,
    onUnselect: () -> Unit,
    onUnpin: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasSelected = selectedWordsCount > 0
    // Both need the server: unpinning changes the playlist, the training saves its results there
    val canUnpin = hasSelected && !isReadOnly
    val canPlay = totalWordsCount > 0 && !isReadOnly
    val iconSize = rememberIconSize()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(iconSize * 1.1f),
        color = AppTheme.PrimaryBack,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = rememberInterfaceMaxWidth())
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left side: Two buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Unpin button
                    IconButton(
                        onClick = onUnpin,
                        enabled = canUnpin,
                        modifier = Modifier.size(iconSize)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Unpin selected words",
                            tint = if (canUnpin) AppColors.primaryRed else Color.Gray,
                            modifier = Modifier.size(iconSize)
                        )
                    }

                    // Unselect button
                    Button(
                        onClick = onUnselect,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasSelected) AppTheme.PrimaryColor else AppTheme.PrimaryGray
                        ),
                        shape = CircleShape,
                        enabled = hasSelected
                    ) {
                        Text(
                            text = "Unselect",
                            color = AppTheme.PrimaryBack,
                            fontSize = rememberLabelFontSize()
                        )
                    }
                }

                // Center: Words count
                Text(
                    text = if (selectedWordsCount == 0) "All" else "$selectedWordsCount",
                    color = AppTheme.PrimaryColor,
                    fontSize = rememberFontSize()
                )

                // Right side: Play button
                IconButton(
                    onClick = onPlay,
                    enabled = canPlay,
                    modifier = Modifier.size(iconSize)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Start training",
                        tint = if (canPlay) AppColors.primaryColor else Color.Gray,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}
