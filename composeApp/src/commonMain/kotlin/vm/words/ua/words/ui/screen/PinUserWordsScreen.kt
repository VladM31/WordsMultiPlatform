package vm.words.ua.words.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.PickerResultLauncher
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import kotlinx.coroutines.launch
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.AppToolBar
import vm.words.ua.core.ui.components.ErrorMessageBox
import vm.words.ua.core.utils.*
import vm.words.ua.di.rememberInstance
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.navigation.rememberParamOrThrow
import vm.words.ua.playlist.domain.models.bundles.PlayListDetailsBundle
import vm.words.ua.playlist.ui.components.SelectPlayListDialog
import vm.words.ua.words.ui.actions.PinUserWordsAction
import vm.words.ua.words.ui.bundles.PinUserWordsBundle
import vm.words.ua.words.ui.components.*
import vm.words.ua.words.ui.states.PinUserWordsState
import vm.words.ua.words.ui.vms.PinUserWordsViewModel

private val ScreenPadding = 16.dp
private val ButtonShape = RoundedCornerShape(18.dp)
private val ButtonContentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
private const val BUTTON_HEIGHT = 52
private const val WHEEL_SCROLL_STEP = 60f
private val WORD_CHIP_MAX_WIDTH = 260.dp
private const val WIDE_CONTENT_WIDTH_FACTOR = 2
private const val WORDS_LIST_WEIGHT = 0.35f
private const val EDITOR_WEIGHT = 0.65f
private const val PIN_BUTTON_ALPHA = 0.12f
private const val DISABLED_ALPHA = 0.4f

@Composable
fun PinUserWordsScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val viewModel = rememberInstance<PinUserWordsViewModel>()
    val state by viewModel.state.collectAsState()

    val bundle = navController.rememberParamOrThrow<PinUserWordsBundle>()

    var showPlayListSelector by remember { mutableStateOf(false) }

    val imagePicker = rememberFilePickerLauncher(
        type = FileKitType.File(setOf("jpg", "jpeg", "png", "webp", "gif")),
        onResult = { file -> viewModel.sent(PinUserWordsAction.SetImage(file)) }
    )

    val soundPicker = rememberFilePickerLauncher(
        type = FileKitType.File(setOf("mp3", "wav")),
        onResult = { file -> viewModel.sent(PinUserWordsAction.SetSound(file)) }
    )

    LaunchedEffect(Unit) {
        viewModel.sent(PinUserWordsAction.Load(bundle.words))
    }

    LaunchedEffect(state.isEnd) {
        if (state.isEnd) {
            navController.navigateAndClear(Screen.UserWords, Screen.Home)
        }
    }

    LaunchedEffect(state.navigateToPlayListId) {
        state.navigateToPlayListId?.let { playListId ->
            navController.navigateAndClear(Screen.Home)
            navController.navigate(
                Screen.PlayListDetails,
                PlayListDetailsBundle(playListId)
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.PrimaryBack)
    ) {
        AppToolBar(
            title = "Pin Words",
            showBackButton = true,
            onBackClick = { navController.popBackStack() }
        )

        if (state.showCompletionMenu) {
            CompletionMenuDialog(
                onGoToUserWords = { viewModel.sent(PinUserWordsAction.GoToUserWords) },
                onAddToPlaylist = { showPlayListSelector = true }
            )
        }

        if (showPlayListSelector) {
            SelectPlayListDialog(
                onDismiss = { showPlayListSelector = false },
                onPin = { playlistId ->
                    viewModel.sent(PinUserWordsAction.AddToPlayList(playlistId))
                    showPlayListSelector = false
                }
            )
        }

        state.errorMessage?.let { error ->
            ErrorMessageBox(
                message = error,
                onDismiss = { viewModel.sent(PinUserWordsAction.DismissErrorMessage) }
            )
        }

        if (state.isLoading || state.isInited.not()) {
            CenteredBox { CircularProgressIndicator(color = AppTheme.PrimaryColor) }
            return@Column
        }

        if (state.words.isEmpty()) {
            CenteredBox {
                Text(
                    text = "No words to pin",
                    color = AppTheme.PrimaryColor,
                    fontSize = rememberFontSize()
                )
            }
            return@Column
        }

        Content(
            state = state,
            viewModel = viewModel,
            imagePicker = imagePicker,
            soundPicker = soundPicker
        )
    }
}

@Composable
private fun CenteredBox(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        content()
    }
}

@Composable
private fun Content(
    state: PinUserWordsState,
    viewModel: PinUserWordsViewModel,
    imagePicker: PickerResultLauncher,
    soundPicker: PickerResultLauncher,
    modifier: Modifier = Modifier
) {
    val isWide = isNotPhoneFormat()
    val singleColumnWidth = rememberInterfaceMaxWidth()
    val maxWidth = if (isWide) singleColumnWidth * WIDE_CONTENT_WIDTH_FACTOR else singleColumnWidth

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(ScreenPadding)
        ) {
            if (isWide) {
                TableView(state, viewModel, imagePicker, soundPicker)
            } else {
                PhoneView(state, viewModel, imagePicker, soundPicker)
            }

            ActionBar(state = state, isWide = isWide, viewModel = viewModel)
        }
    }
}

@Composable
private fun TableView(
    state: PinUserWordsState,
    viewModel: PinUserWordsViewModel,
    imagePicker: PickerResultLauncher,
    soundPicker: PickerResultLauncher
) {
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(ScreenPadding)
    ) {
        val hasList = state.words.size > 1
        if (hasList) {
            WordsListCard(
                state = state,
                onSelect = { viewModel.sent(PinUserWordsAction.SelectWord(it)) },
                modifier = Modifier
                    .weight(WORDS_LIST_WEIGHT)
                    .fillMaxHeight()
            )
        }
        WordEditor(
            state = state,
            viewModel = viewModel,
            imagePicker = imagePicker,
            soundPicker = soundPicker,
            modifier = if (hasList) Modifier.weight(EDITOR_WEIGHT) else Modifier.weight(1f)
        )
    }
}

@Composable
private fun PhoneView(
    state: PinUserWordsState,
    viewModel: PinUserWordsViewModel,
    imagePicker: PickerResultLauncher,
    soundPicker: PickerResultLauncher
) {
    if (state.words.size > 1) {
        WordsRow(
            state = state,
            onSelect = { viewModel.sent(PinUserWordsAction.SelectWord(it)) }
        )
    }
    WordEditor(
        state = state,
        viewModel = viewModel,
        imagePicker = imagePicker,
        soundPicker = soundPicker,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun WordsListCard(
    state: PinUserWordsState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    PinCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Words  · ${state.words.size}",
                color = AppTheme.PrimaryText,
                fontSize = rememberLabelFontSize(),
                fontWeight = FontWeight.SemiBold
            )
            state.words.forEachIndexed { index, word ->
                PinWordChip(
                    text = word.original,
                    isSelected = index == state.index,
                    hasImage = word.hasImage,
                    hasSound = word.hasSound,
                    onClick = { onSelect(index) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun WordsRow(
    state: PinUserWordsState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // keep the selected word visible when it changes through the arrows
    LaunchedEffect(state.index) {
        listState.animateScrollToItem(state.index)
    }

    LazyRow(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            // a mouse neither flings nor wheel-scrolls a LazyRow by itself, so both are added here
            .pointerInput(listState) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type != PointerEventType.Scroll) continue
                        val delta = event.changes.first().scrollDelta
                        scope.launch { listState.scrollBy((delta.x + delta.y) * WHEEL_SCROLL_STEP) }
                        event.changes.forEach { it.consume() }
                    }
                }
            }
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta -> scope.launch { listState.scrollBy(-delta) } }
            ),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(state.words) { index, word ->
            PinWordChip(
                text = word.original,
                isSelected = index == state.index,
                hasImage = word.hasImage,
                hasSound = word.hasSound,
                onClick = { onSelect(index) },
                modifier = Modifier.widthIn(max = WORD_CHIP_MAX_WIDTH)
            )
        }
    }
}

@Composable
private fun WordEditor(
    state: PinUserWordsState,
    viewModel: PinUserWordsViewModel,
    imagePicker: PickerResultLauncher,
    soundPicker: PickerResultLauncher,
    modifier: Modifier = Modifier
) {
    val word = state.currentWord ?: return

    PinCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PinWordHeader(
                word = word.original,
                language = word.lang,
                position = state.index + 1,
                total = state.words.size,
                hasPrevious = state.hasPrevious,
                hasNext = state.hasNext,
                onPrevious = { viewModel.sent(PinUserWordsAction.PreviousWord) },
                onNext = { viewModel.sent(PinUserWordsAction.NextWord) }
            )

            PinSoundSection(
                sound = state.sound,
                isPlaying = state.isPlay,
                hasOriginal = word.originalSound != null,
                onPlay = { viewModel.sent(PinUserWordsAction.PlaySound) },
                onPick = { soundPicker.launch() },
                onRemove = { viewModel.sent(PinUserWordsAction.SetSound(null)) }
            )

            PinImageSection(
                image = state.image,
                hasOriginal = word.originalImage != null,
                onPick = { imagePicker.launch() },
                onRemove = { viewModel.sent(PinUserWordsAction.SetImage(null)) }
            )
        }
    }
}

@Composable
private fun ActionBar(
    state: PinUserWordsState,
    isWide: Boolean,
    viewModel: PinUserWordsViewModel,
    modifier: Modifier = Modifier
) {
    if (isWide) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            UnsavedChanges(
                isVisible = state.hasUpdate,
                onDiscard = { viewModel.sent(PinUserWordsAction.DiscardChanges) }
            )
            ActionButtons(
                hasUpdate = state.hasUpdate,
                onSave = { viewModel.sent(PinUserWordsAction.SaveFiles) },
                onPin = { viewModel.sent(PinUserWordsAction.Pin) }
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        UnsavedChanges(
            isVisible = state.hasUpdate,
            onDiscard = { viewModel.sent(PinUserWordsAction.DiscardChanges) }
        )
        ActionButtons(
            hasUpdate = state.hasUpdate,
            onSave = { viewModel.sent(PinUserWordsAction.SaveFiles) },
            onPin = { viewModel.sent(PinUserWordsAction.Pin) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun UnsavedChanges(
    isVisible: Boolean,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isVisible.not()) {
        Box(modifier = modifier.height(1.dp))
        return
    }

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "Unsaved changes",
            color = AppTheme.PrimaryText,
            fontSize = rememberLabelFontSize()
        )
        TextButton(onClick = onDiscard) {
            Text(
                text = "Discard",
                color = AppTheme.PrimaryColor,
                fontSize = rememberLabelFontSize(),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ActionButtons(
    hasUpdate: Boolean,
    onSave: () -> Unit,
    onPin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonHeight = (BUTTON_HEIGHT * rememberScaleFactor()).dp
    val saveBorderAlpha = if (hasUpdate) 1f else DISABLED_ALPHA

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(
            onClick = onSave,
            enabled = hasUpdate,
            shape = ButtonShape,
            border = BorderStroke(1.5.dp, AppTheme.PrimaryColor.copy(alpha = saveBorderAlpha)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AppTheme.PrimaryColor),
            contentPadding = ButtonContentPadding,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = buttonHeight)
        ) {
            ButtonContent(text = "Save", icon = Icons.Outlined.Save)
        }

        Button(
            onClick = onPin,
            shape = ButtonShape,
            // Opaque tonal color and no elevation: a translucent container turns muddy under the hover shadow.
            colors = ButtonDefaults.buttonColors(
                containerColor = AppTheme.PrimaryColor.copy(alpha = PIN_BUTTON_ALPHA)
                    .compositeOver(AppTheme.PrimaryBack),
                contentColor = AppTheme.PrimaryText
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                hoveredElevation = 0.dp,
                focusedElevation = 0.dp
            ),
            contentPadding = ButtonContentPadding,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = buttonHeight)
        ) {
            ButtonContent(text = "Pin words", icon = Icons.Outlined.PushPin)
        }
    }
}

@Composable
private fun ButtonContent(
    text: String,
    icon: ImageVector
) {
    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(22.dp))
    Text(
        text = text,
        fontSize = rememberFontSize() * 0.85f,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 8.dp)
    )
}

@Composable
private fun CompletionMenuDialog(
    onGoToUserWords: () -> Unit,
    onAddToPlaylist: () -> Unit
) {
    Dialog(onDismissRequest = { }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AppTheme.PrimaryBack
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(min = 280.dp, max = 400.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Words Pinned Successfully!",
                    color = AppTheme.PrimaryColor,
                    fontSize = rememberFontSize() * 1.2f,
                    lineHeight = rememberFontSize() * 1.3,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "What would you like to do next?",
                    color = AppTheme.PrimaryColor,
                    fontSize = rememberFontSize(),
                    lineHeight = rememberFontSize() * 1.1,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onAddToPlaylist,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.PrimaryColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Add to Playlist",
                            color = AppTheme.PrimaryBack,
                            fontSize = rememberFontSize()
                        )
                    }

                    OutlinedButton(
                        onClick = onGoToUserWords,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AppTheme.PrimaryColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Go to My Words",
                            fontSize = rememberFontSize()
                        )
                    }
                }
            }
        }
    }
}
