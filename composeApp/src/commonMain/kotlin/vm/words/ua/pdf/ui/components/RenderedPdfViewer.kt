package vm.words.ua.pdf.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.decodeToImageBitmap
import vm.words.ua.core.net.responds.RenderedPdfPageRespond
import vm.words.ua.core.ui.AppTheme

private const val MIN_SCALE = 0.5f
private const val DEFAULT_SCALE = 1f
private const val MAX_SCALE = 3f
private const val SCALE_STEP = 1.25f
private const val DEFAULT_PAGE_RATIO = 0.707f
private const val PANEL_ALPHA = 0.85f
private val PAGE_SPACING = 16.dp

/**
 * Shows a document as a vertical list of page images rendered by the server.
 *
 * @param pages already rendered pages by zero-based index
 * @param totalPages number of pages of the document
 * @param onPageShown called when a page enters the list, so the caller can load it
 */
@Composable
fun RenderedPdfViewer(
    pages: Map<Int, RenderedPdfPageRespond>,
    totalPages: Int,
    onPageShown: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var scale by remember { mutableFloatStateOf(DEFAULT_SCALE) }
    var pageRatio by remember { mutableFloatStateOf(DEFAULT_PAGE_RATIO) }
    val listState = rememberLazyListState()
    val horizontalScrollState = rememberScrollState()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val viewportWidth = maxWidth
        Box(
            Modifier
                .fillMaxSize()
                // Mouse drag does not scroll lists, so pan by hand; touch scrolling consumes events first.
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        horizontalScrollState.dispatchRawDelta(-drag.x)
                        listState.dispatchRawDelta(-drag.y)
                    }
                }
                .horizontalScroll(horizontalScrollState)
                .widthIn(min = viewportWidth),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.width(viewportWidth * scale).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(PAGE_SPACING),
                contentPadding = PaddingValues(PAGE_SPACING),
            ) {
                items(totalPages, key = { it }) { index ->
                    LaunchedEffect(index) { onPageShown(index) }
                    PdfPage(
                        page = pages[index],
                        placeholderRatio = pageRatio,
                        onRatioKnown = { pageRatio = it },
                    )
                }
            }
        }

        ViewMenu(
            scale = scale,
            currentPage = listState.firstVisibleItemIndex,
            totalPages = totalPages,
            onScaleChange = { scale = it.coerceIn(MIN_SCALE, MAX_SCALE) },
            modifier = Modifier.align(Alignment.TopEnd),
        )
    }
}

@Composable
private fun PdfPage(
    page: RenderedPdfPageRespond?,
    placeholderRatio: Float,
    onRatioKnown: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bytes = page?.content?.bytes
    val bitmap by produceState<ImageBitmap?>(null, bytes) {
        value = bytes?.let { runCatching { it.decodeToImageBitmap() }.getOrNull() }
    }
    val loaded = bitmap

    if (loaded == null) {
        Box(
            modifier = modifier.fillMaxWidth().aspectRatio(placeholderRatio),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = AppTheme.PrimaryColor)
        }
        return
    }

    // The ratio comes from the decoded image, so the page never leaves empty bars around it.
    val ratio = loaded.width.toFloat() / loaded.height
    LaunchedEffect(ratio) { onRatioKnown(ratio) }
    Image(
        bitmap = loaded,
        contentDescription = "Page ${(page?.pageNumber ?: 0) + 1}",
        contentScale = ContentScale.FillWidth,
        modifier = modifier.fillMaxWidth().aspectRatio(ratio),
    )
}

@Composable
private fun ViewMenu(
    scale: Float,
    currentPage: Int,
    totalPages: Int,
    onScaleChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(12.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            tonalElevation = 4.dp,
            color = MaterialTheme.colorScheme.surface.copy(alpha = PANEL_ALPHA),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { onScaleChange(scale / SCALE_STEP) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Zoom Out")
                }
                Text(
                    text = "${(scale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                IconButton(onClick = { onScaleChange(scale * SCALE_STEP) }) {
                    Icon(Icons.Default.Add, contentDescription = "Zoom In")
                }
                IconButton(onClick = { onScaleChange(DEFAULT_SCALE) }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset Zoom")
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Surface(
            shape = MaterialTheme.shapes.small,
            tonalElevation = 4.dp,
            color = MaterialTheme.colorScheme.surface.copy(alpha = PANEL_ALPHA),
        ) {
            Text(
                text = "Page ${currentPage + 1} / $totalPages",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}
