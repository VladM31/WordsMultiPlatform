package vm.words.ua.pdf.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import vm.words.ua.core.domain.models.enums.PdfResource
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.AppToolBar
import vm.words.ua.core.ui.components.ErrorMessageBox
import vm.words.ua.di.rememberInstance
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.pdf.ui.actions.PdfViewerAction
import vm.words.ua.pdf.ui.components.RenderedPdfViewer
import vm.words.ua.pdf.ui.vms.PdfViewerViewModel

/**
 * Shows the server-rendered [resource]; [downloadLink] is opened by the toolbar download button.
 */
@Composable
fun PdfViewerScreen(
    navController: SimpleNavController,
    title: String,
    resource: PdfResource,
    downloadLink: String,
    modifier: Modifier = Modifier,
) {
    val viewModel = rememberInstance<PdfViewerViewModel>()
    val state by viewModel.state.collectAsState()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(resource) {
        viewModel.sent(PdfViewerAction.Open(resource))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.PrimaryBack)
    ) {
        AppToolBar(
            title = title,
            showBackButton = true,
            onBackClick = { navController.popBackStack() },
            additionalButtonVector = Icons.Outlined.Download,
            showAdditionalButton = true,
            onAdditionalClick = { uriHandler.openUri(downloadLink) },
        )

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppTheme.PrimaryColor)
            }
        }

        if (state.totalPages > 0) {
            RenderedPdfViewer(
                pages = state.pages,
                totalPages = state.totalPages,
                onPageShown = { viewModel.sent(PdfViewerAction.LoadPage(it)) },
            )
        }

        state.errorMessage?.let {
            ErrorMessageBox(
                message = it,
                onDismiss = { viewModel.sent(PdfViewerAction.DismissErrorMessage) },
            )
        }
    }
}
