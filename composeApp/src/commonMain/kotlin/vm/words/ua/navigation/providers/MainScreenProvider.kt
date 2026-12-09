package vm.words.ua.navigation.providers

import androidx.compose.runtime.Composable
import vm.words.ua.core.config.AppRemoteConfig
import vm.words.ua.core.domain.models.enums.PdfResource
import vm.words.ua.core.platform.AppPlatform
import vm.words.ua.core.platform.currentPlatform
import vm.words.ua.main.ui.screen.HomeScreen
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.ScreenProvider
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.pdf.ui.screen.PdfViewerScreen

class MainScreenProvider : ScreenProvider {
    @Composable
    override fun provide(
        route: String,
        navController: SimpleNavController
    ): Boolean {
        when (route) {
            Screen.Home.route -> {
                HomeScreen(navController = navController)
            }
            Screen.Instruction.route -> {
                PdfViewerScreen(
                    navController = navController,
                    title = "Instruction",
                    resource = instructionResource(),
                    downloadLink = instructionDownloadLink(),
                )
            }
            else -> {
                return false
            }
        }
        return true
    }

    private fun instructionResource(): PdfResource = when (currentPlatform()) {
        AppPlatform.ANDROID -> PdfResource.INSTRUCTION_ANDROID
        else -> PdfResource.INSTRUCTION_MULTIPLATFORM
    }

    private fun instructionDownloadLink(): String = when (currentPlatform()) {
        AppPlatform.WASM -> AppRemoteConfig.defaultInstruction.link
        else -> AppRemoteConfig.instruction.link
    }
}
