package vm.words.ua.policy.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import vm.words.ua.core.config.AppRemoteConfig
import vm.words.ua.core.domain.models.enums.PdfResource
import vm.words.ua.core.platform.AppPlatform
import vm.words.ua.core.platform.currentPlatform
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.pdf.ui.screen.PdfViewerScreen

/** The privacy policy document, reachable before sign-in as well as from the settings. */
@Composable
fun PolicyScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    PdfViewerScreen(
        navController = navController,
        title = "Privacy Policy",
        resource = PdfResource.PRIVACY_POLICY,
        downloadLink = policyDownloadLink(),
        modifier = modifier
    )
}

private fun policyDownloadLink(): String = when (currentPlatform()) {
    AppPlatform.WASM -> AppRemoteConfig.defaultPolicy.link
    else -> AppRemoteConfig.policy.link
}
