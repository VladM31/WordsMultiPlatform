package vm.words.ua.words.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import vm.words.ua.core.ui.AppColors
import vm.words.ua.core.ui.components.AppToolBar
import vm.words.ua.core.ui.components.ErrorMessageBox
import vm.words.ua.di.rememberInstance
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.navigation.rememberParam
import vm.words.ua.words.ui.actions.DefaultAddWordAction
import vm.words.ua.words.ui.bundles.DefaultAddWordBundle
import vm.words.ua.words.ui.components.addword.AddWordBottomBar
import vm.words.ua.words.ui.components.addword.AddWordForm
import vm.words.ua.words.ui.components.addword.rememberAddWordLayoutSpec
import vm.words.ua.words.ui.vms.DefaultAddWordViewModel

@Composable
fun DefaultAddWordScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier,
    viewModel: DefaultAddWordViewModel = rememberInstance()
) {

    val state by viewModel.state.collectAsState()
    val imagePicker = rememberFilePickerLauncher(
        type = FileKitType.File(setOf("jpg", "jpeg", "png", "webp", "gif")),
        onResult = { file -> viewModel.sent(DefaultAddWordAction.SetImage(file)) }
    )

    val soundPicker = rememberFilePickerLauncher(
        type = FileKitType.File(setOf("mp3", "wav")),
        onResult = { file -> viewModel.sent(DefaultAddWordAction.SetSound(file)) }
    )

    val prefill = navController.rememberParam<DefaultAddWordBundle>()

    LaunchedEffect(Unit) {
        viewModel.sent(DefaultAddWordAction.Init(null, prefill))
    }

    LaunchedEffect(state.isEnd) {
        if (state.isEnd) {
            navController.navigateAndClearCurrent(Screen.UserWords)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.primaryBack)
    ) {
        val spec = rememberAddWordLayoutSpec(maxWidth)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppToolBar(
                title = "Add word",
                onBackClick = { navController.popBackStack() },
            )

            if (state.isLoading) {
                CircularProgressIndicator(color = AppColors.primaryColor)
                return@Column
            }

            AddWordForm(
                state = state,
                spec = spec,
                onAction = viewModel::sent,
                onPickImage = { imagePicker.launch() },
                onPickSound = { soundPicker.launch() },
            )
            AddWordBottomBar(spec = spec, onAdd = { viewModel.sent(DefaultAddWordAction.Add) })
        }
    }

    state.errorMessage?.let {
        ErrorMessageBox(it)
    }
}
