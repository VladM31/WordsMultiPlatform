package vm.words.ua.playlist.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import vm.words.ua.core.ui.components.AppToolBar
import vm.words.ua.core.ui.components.CenteredContainer
import vm.words.ua.core.ui.components.PrimaryButton
import vm.words.ua.core.utils.isNotPhoneFormat
import vm.words.ua.core.utils.rememberInterfaceMaxWidth
import vm.words.ua.di.rememberInstance
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.playlist.domain.models.filters.PlayListCountFilter
import vm.words.ua.playlist.ui.actions.PlayListFilterAction
import vm.words.ua.playlist.ui.components.PlayListFilterFields
import vm.words.ua.playlist.ui.vms.PlayListFilterViewModel

@Composable
fun PlayListFilterScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val viewModel = rememberInstance<PlayListFilterViewModel>()
    val state by viewModel.state.collectAsState()

    // Track if we already navigated back to prevent multiple triggers
    val hasNavigatedBack = remember { mutableStateOf(false) }

    // Get current filter from navigation params
    val currentFilter = navController.getParam<PlayListCountFilter>() ?: PlayListCountFilter()


    // Initialize with current filter
    LaunchedEffect(Unit) {
        viewModel.send(PlayListFilterAction.Init(currentFilter))
    }

    // Navigate back when filter is applied - only once
    LaunchedEffect(state.isEnd) {
        if (state.isEnd && !hasNavigatedBack.value) {
            hasNavigatedBack.value = true
            try {
                val filter = viewModel.toFilter()
                navController.popBackStack(returnParam = filter)
            } catch (e: Exception) {
                e.printStackTrace()
                navController.popBackStack()
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppToolBar(
            title = "Playlist Filter",
            showBackButton = true,
            onBackClick = {
                navController.popBackStack()
            },
            showAdditionalButton = true,
            additionalButtonVector = Icons.Outlined.Delete,
            onAdditionalClick = {
                viewModel.send(PlayListFilterAction.Clear)
            }
        )
        val columns = if (isNotPhoneFormat()) 2 else 1

        CenteredContainer(
            maxWidth = rememberInterfaceMaxWidth(),
            modifier = Modifier.weight(1f).fillMaxSize()
        ) {
            PlayListFilterFields(
                state = state,
                onAction = viewModel::send,
                columns = columns
            )
        }

        PrimaryButton(
            text = "Find",
            onClick = {
                viewModel.send(PlayListFilterAction.Find)
            }
        )
    }
}
