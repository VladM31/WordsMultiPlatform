package vm.words.ua.navigation.providers

import androidx.compose.runtime.Composable
import vm.words.ua.core.config.AppRemoteConfig
import vm.words.ua.core.domain.models.enums.PdfResource
import vm.words.ua.core.platform.AppPlatform
import vm.words.ua.core.platform.currentPlatform
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.ScreenProvider
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.pdf.ui.screen.PdfViewerScreen
import vm.words.ua.settings.ui.screen.ProfileScreen
import vm.words.ua.settings.ui.screen.SettingScreen
import vm.words.ua.settings.ui.screen.ThemeScreen

class SettingScreenProvider : ScreenProvider {
    @Composable
    override fun provide(
        route: String,
        navController: SimpleNavController
    ): Boolean {
        when (route) {
            Screen.Settings.route -> {
                SettingScreen(navController = navController)
            }

            Screen.Policy.route -> {
                PdfViewerScreen(
                    navController = navController,
                    title = "Privacy Policy",
                    resource = PdfResource.PRIVACY_POLICY,
                    downloadLink = policyDownloadLink(),
                )
            }

            Screen.Profile.route -> {
                ProfileScreen(navController = navController)
            }

            Screen.Theme.route -> {
                ThemeScreen(navController = navController)
            }

            else -> {
                return false
            }
        }
        return true
    }

    private fun policyDownloadLink(): String = when (currentPlatform()) {
        AppPlatform.WASM -> AppRemoteConfig.defaultPolicy.link
        else -> AppRemoteConfig.policy.link
    }
}