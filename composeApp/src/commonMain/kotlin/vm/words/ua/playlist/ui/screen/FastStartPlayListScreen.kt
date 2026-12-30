package vm.words.ua.playlist.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.AppToolBar
import vm.words.ua.core.ui.components.ErrorMessageBox
import vm.words.ua.core.ui.components.Items
import vm.words.ua.core.ui.components.SwipeListener
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberInterfaceMaxWidth
import vm.words.ua.di.rememberInstance
import vm.words.ua.exercise.ui.bundles.ExerciseSelectionBundle
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.playlist.domain.models.enums.PlayListType
import vm.words.ua.playlist.domain.models.filters.PlayListCountFilter
import vm.words.ua.playlist.domain.models.filters.PublicPlayListCountFilter
import vm.words.ua.playlist.ui.actions.FastStartPlayListAction
import vm.words.ua.playlist.ui.components.FastStartPlayListItem
import vm.words.ua.playlist.ui.hints.FastStartScreenHintStep
import vm.words.ua.playlist.ui.hints.createFastStartScreenHintController
import vm.words.ua.playlist.ui.states.FastStartPlayListState
import vm.words.ua.playlist.ui.vms.FastStartPlayListViewModel
import vm.words.ua.utils.hints.ui.components.SimpleHintHost
import vm.words.ua.utils.hints.ui.utils.ViewHintStep
import vm.words.ua.utils.hints.ui.utils.viewHint


@Composable
fun FastStartPlayListScreen(
    navController: SimpleNavController,
) {
    val viewModel = rememberInstance<FastStartPlayListViewModel>()
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()
    val hintController = createFastStartScreenHintController()

    // Load more when reaching end of list
    LaunchedEffect(listState.canScrollForward, state.isLoading) {
        if (!listState.canScrollForward && !state.isLoading && state.hasMorePlayLists()) {
            viewModel.send(FastStartPlayListAction.LoadMore)
        }
    }

    LaunchedEffect(state.selectedPlayListId) {
        if (state.selectedPlayListId.isNullOrBlank()) {
            return@LaunchedEffect
        }
        navController.navigateAndClearCurrent(
            Screen.ExerciseSelection,
            ExerciseSelectionBundle(
                playListId = state.selectedPlayListId,
                words = state.words(state.selectedPlayListId.orEmpty())
                    .map { it.userWord }
            )
        )
    }

    LaunchedEffect(navController.currentRoute) {
        val returnValue = navController.getReturnParam<Any>() ?: return@LaunchedEffect
        (returnValue as? PublicPlayListCountFilter)?.let {
            viewModel.send(FastStartPlayListAction.UpdatePublicPLFilter(it))
        }
        (returnValue as? PlayListCountFilter)?.let {
            viewModel.send(FastStartPlayListAction.UpdatePlayListFilter(it))
        }
    }


    SimpleHintHost(
        stepNumber = hintController.stepNumber,
        totalSteps = hintController.totalSteps,
        onNext = hintController.doNext,
        onBack = hintController.doBack,
        onClose = hintController.doClose,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppToolBar(
                title = "Playlists",
                showBackButton = true,
                onBackClick = { navController.popBackStack() },
                showAdditionalButton = state.isLoading.not(),
                additionalButtonVector = if (state.visibility == PlayListType.RANDOM) Icons.Filled.Autorenew else Icons.Filled.Search,
                onAdditionalClick = {
                    navigateAdditionalClick(state, navController, viewModel)
                },
                currentStepHint = hintController.currentStep,
                additionalButtonStepHint = FastStartScreenHintStep.ADDITIONAL_BUTTON,
            )

            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppTheme.PrimaryColor
                )
                return@Column
            }
            Items(
                content = state.playLists(),
                listState = listState,
                isLoading = state.isLoadingPlayListType(),
                toKey = { list, index -> list[index].id },
                toItem = { index, item ->
                    FastStartPlayListItem(
                        playList = item,
                        isLoading = state.isLoadingWords(item.id),
                        isExpanded = state.isExpandedByPlayListId[item.id] ?: false,
                        words = state.words(item.id),
                        onStartClick = {
                            viewModel.send(FastStartPlayListAction.Start(item.id))
                        },
                        onExpandClick = {
                            viewModel.send(FastStartPlayListAction.ToggleExpand(item.id))
                        },
                        startButtonModifier = firstItemHint(
                            index = index,
                            step = FastStartScreenHintStep.START_BUTTON,
                            current = hintController.currentStep,
                        ),
                        expandButtonModifier = firstItemHint(
                            index = index,
                            step = FastStartScreenHintStep.EXPAND_BUTTON,
                            current = hintController.currentStep,
                        ),
                    )
                },
                modifier = Modifier.padding(4.dp)
            )

            BottomMenu(
                state = state,
                currentStepHint = hintController.currentStep,
                onClick = { newVisibility ->
                    viewModel.send(FastStartPlayListAction.ChangeType(newVisibility))
                }
            )
        }
    }


    state.errorMessage?.let {
        ErrorMessageBox(it)
    }

    SwipeListener(
        onSwipeRight = {
            if (changeVisibility(state, viewModel, true)) {
                return@SwipeListener
            }
            navController.popBackStack()
        },
        onSwipeLeft = {
            changeVisibility(state, viewModel, false)
        },
        onSwipeDown = {
            if (state.visibility == PlayListType.RANDOM) {
                viewModel.send(FastStartPlayListAction.ReloadRandom)
            }
        }
    )

}

// Only the first item is a hint target: viewHint on the other items would dismiss the active hint
private fun firstItemHint(
    index: Int,
    step: FastStartScreenHintStep,
    current: ViewHintStep,
): Modifier {
    if (index != 0) {
        return Modifier
    }
    return Modifier.viewHint(step, current)
}

private fun changeVisibility(
    state: FastStartPlayListState,
    viewModel: FastStartPlayListViewModel,
    toRight: Boolean
): Boolean {
    val maxIndex = if (toRight) {
        0
    } else {
        PlayListType.entries.size - 1
    }
    val currentIndex = state.visibility.ordinal
    val nextIndex = if (toRight) {
        (currentIndex - 1).coerceAtLeast(maxIndex)
    } else {
        (currentIndex + 1).coerceAtMost(maxIndex)
    }
    if (nextIndex == currentIndex) {
        return false
    }
    val visibility = PlayListType.entries[nextIndex]
    val isDisabled = state.disabledTypes.contains(visibility)
    if (isDisabled) {
        return false
    }
    viewModel.send(FastStartPlayListAction.ChangeType(visibility))
    return true
}

private fun navigateAdditionalClick(
    state: FastStartPlayListState,
    navController: SimpleNavController,
    viewModel: FastStartPlayListViewModel
) {
    when (state.visibility) {
        PlayListType.PUBLIC -> {
            navController.navigate(Screen.ExplorePlayListsFilter, state.publicFilter)
        }

        PlayListType.YOUR -> {
            navController.navigate(Screen.PlayListFilter, state.yourFilter)
        }

        PlayListType.RANDOM -> {
            viewModel.send(FastStartPlayListAction.ReloadRandom)
        }
    }
}

@Composable
fun ColumnScope.BottomMenu(
    state: FastStartPlayListState,
    currentStepHint: ViewHintStep,
    onClick: (PlayListType) -> Unit,
) {
    val iconSize = rememberIconSize() * 1.2f
    val iconModifier = Modifier.size(iconSize)
    val textSize = rememberFontSize() * 0.7
    val maxWidth = rememberInterfaceMaxWidth() * 1.15f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.PrimaryBack)
            .align(Alignment.End)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxWidth()
                .background(AppTheme.PrimaryBack),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {


            Item(
                imageVector = Icons.AutoMirrored.Filled.Article,
                thisType = PlayListType.YOUR,
                currentType = state.visibility,
                text = "Your",
                onClick = onClick,
                iconModifier = iconModifier,
                textSize = textSize,
                isDisabled = state.disabledTypes.contains(PlayListType.YOUR),
                modifier = Modifier.viewHint(FastStartScreenHintStep.YOUR_TAB, currentStepHint),
            )

            Item(
                imageVector = Icons.Filled.Casino,
                thisType = PlayListType.RANDOM,
                currentType = state.visibility,
                text = "Random",
                onClick = onClick,
                iconModifier = iconModifier,
                textSize = textSize,
                isDisabled = state.disabledTypes.contains(PlayListType.RANDOM),
                modifier = Modifier.viewHint(FastStartScreenHintStep.RANDOM_TAB, currentStepHint),
            )

            Item(
                imageVector = Icons.Filled.Explore,
                thisType = PlayListType.PUBLIC,
                currentType = state.visibility,
                text = "Public",
                onClick = onClick,
                iconModifier = iconModifier,
                textSize = textSize,
                isDisabled = state.disabledTypes.contains(PlayListType.PUBLIC),
                modifier = Modifier.viewHint(FastStartScreenHintStep.PUBLIC_TAB, currentStepHint),
            )
        }
    }
}

@Composable
fun Item(
    imageVector: ImageVector,
    thisType: PlayListType,
    currentType: PlayListType,
    text: String,
    onClick: (PlayListType) -> Unit,
    iconModifier: Modifier = Modifier,
    isDisabled: Boolean = false,
    textSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    val isSelected = thisType == currentType
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            enabled = isSelected.not() && isDisabled.not(),
            onClick = { onClick(thisType) },
            modifier = iconModifier,
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = text,
                modifier = Modifier.fillMaxSize(),
                tint = getColor(isSelected, isDisabled)
            )
        }
        Text(
            text = text,
            color = getColor(isSelected, isDisabled),
            fontSize = textSize,
            textAlign = TextAlign.Center
        )
    }
}

private fun getColor(isSelected: Boolean, isDisabled: Boolean): Color {
    if (isDisabled) {
        return AppTheme.PrimaryDisable
    }

    return if (isSelected) AppTheme.PrimaryColor else AppTheme.PrimaryColorDark
}
