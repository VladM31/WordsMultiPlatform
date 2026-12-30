package vm.words.ua.playlist.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import vm.words.ua.core.ui.components.*
import vm.words.ua.core.utils.rememberIsDesktop
import vm.words.ua.di.rememberInstance
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.playlist.domain.models.bundles.PlayListDetailsBundle
import vm.words.ua.playlist.domain.models.filters.PlayListCountFilter
import vm.words.ua.playlist.ui.actions.PlayListAction
import vm.words.ua.playlist.ui.actions.PlayListFilterAction
import vm.words.ua.playlist.ui.components.CreatePlayListDialog
import vm.words.ua.playlist.ui.components.OfflineNotice
import vm.words.ua.playlist.ui.components.PlayListFilterSidePanel
import vm.words.ua.playlist.ui.components.PlayListItems
import vm.words.ua.playlist.ui.vms.PlayListFilterViewModel
import vm.words.ua.playlist.ui.vms.PlayListViewModel
import vm.words.ua.utils.net.hasInternet

@Composable
fun PlayListScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val viewModel = rememberInstance<PlayListViewModel>()
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()
    var showCreateDialog by remember { mutableStateOf(false) }

    // На десктопе фильтр открывается панелью рядом со списком, на остальных — отдельным экраном
    val isDesktop = rememberIsDesktop()
    val filterViewModel = rememberInstance<PlayListFilterViewModel>()
    val filterState by filterViewModel.state.collectAsState()
    val filterOnRight by rememberFilterPanelOnRight()
    var showFilterPanel by remember { mutableStateOf(false) }
    LaunchedEffect(showFilterPanel) {
        if (showFilterPanel) filterViewModel.send(PlayListFilterAction.Init(state.filter))
    }

    // Check for returned filter from PlayListFilterScreen
    LaunchedEffect(navController.currentRoute) {
        val returnValue = navController.getReturnParam<Any>() ?: return@LaunchedEffect
        (returnValue as? PlayListCountFilter)?.let {
            viewModel.sent(PlayListAction.UpdateFilter(it))
        }
        (returnValue as? PlayListAction)?.let {
            viewModel.sent(action = it)
        }
    }

    // Load more when reaching end of list
    LaunchedEffect(
        listState.canScrollForward,
        state.pinnedPlayList.isLoading,
        state.otherPlayList.isLoading
    ) {
        if (listState.canScrollForward) return@LaunchedEffect
        if (!state.pinnedPlayList.isLoading && state.pinnedPlayList.hasMore) {
            viewModel.sent(PlayListAction.LoadMore(pinned = true))
        } else if (!state.otherPlayList.isLoading && state.otherPlayList.hasMore) {
            viewModel.sent(PlayListAction.LoadMore(pinned = false))
        }
    }

    val isOnline = hasInternet()
    val isReadOnly = !isOnline || state.savedAt != null

    // Reload on a change of the network: without it only the saved playlists stay, with it the server answers
    LaunchedEffect(isOnline) {
        val isCopyOutdated = isOnline && state.savedAt != null
        val isServerListShownOffline = !isOnline && state.savedAt == null && state.hasPlayLists
        if (isCopyOutdated || isServerListShownOffline) {
            viewModel.sent(PlayListAction.ReFetch)
        }
    }

    NavScaffold(
        currentRoute = Screen.PlayList,
        onNavigate = { route -> navController.navigateAndClear(route) },
        modifier = modifier
    ) {
        AppToolBar(
            title = "Your Playlists",
            // The "back" button of this screen creates a playlist, which needs the server
            showBackButton = !isReadOnly,
            onBackClick = { showCreateDialog = true },
            onRightSwipe = null,
            backButtonVector = Icons.Outlined.Add,
            showAdditionalButton = true,
            onAdditionalClick = {
                if (isDesktop) {
                    showFilterPanel = !showFilterPanel
                } else {
                    navController.navigate(Screen.PlayListFilter, state.filter)
                }
            },
            additionalButtonVector = Icons.Outlined.Search,

        )

        if (isReadOnly) {
            OfflineNotice(savedAt = state.savedAt)
        }

        if (showCreateDialog) {
            CreatePlayListDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { name ->
                    viewModel.sent(PlayListAction.Create(name))
                }
            )
        }

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val panel = @Composable {
                PlayListFilterSidePanel(
                    state = filterState,
                    onAction = filterViewModel::send,
                    onApply = { viewModel.sent(PlayListAction.UpdateFilter(filterViewModel.toFilter())) },
                    onClear = {
                        filterViewModel.send(PlayListFilterAction.Clear)
                        viewModel.sent(PlayListAction.UpdateFilter(filterViewModel.toFilter()))
                    },
                    onClose = { showFilterPanel = false },
                    onSwapSide = { FilterPanelPositionManager.instance.toggle() },
                    onRight = filterOnRight
                )
            }
            val showPanel = isDesktop && showFilterPanel
            if (showPanel && !filterOnRight) panel()
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                PlayListItems(
                    state = state,
                    listState = listState,
                    isReadOnly = isReadOnly,
                    onPlayListClick = { playListId ->
                        navController.navigate(Screen.PlayListDetails, PlayListDetailsBundle(playListId))
                    },
                    onPin = { playListId -> viewModel.sent(PlayListAction.Pin(playListId)) },
                    onUnPin = { playListId -> viewModel.sent(PlayListAction.UnPin(playListId)) }
                )
            }
            if (showPanel && filterOnRight) panel()
        }
    }

    SwipeListener(
        onSwipeRight = { navController.navigate(Screen.Settings) },
        onSwipeLeft = { navController.navigate(Screen.Home) }
    )
}
