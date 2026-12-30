package vm.words.ua.utils.hints.ui.utils

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.toSize
import vm.words.ua.utils.hints.domain.models.SimpleHint

interface ViewHintStep {
    val title: String
    val text: String
}

fun Modifier.viewHint(
    step: ViewHintStep,
    current: ViewHintStep?,
): Modifier {
    return viewHint(
        step = step,
        visible = current == step,
    )
}

fun Modifier.viewHint(
    step: ViewHintStep,
    visible: Boolean,
): Modifier = composed {
    val controller = LocalSimpleHintController.current
    val hostOffset = LocalSimpleHintHostOffset.current
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var lastRect by remember { mutableStateOf<Rect?>(null) }
    val hint = SimpleHint(step.title, step.text)

    LaunchedEffect(hint, visible) {
        if (visible) {
            controller?.showHint(hint)
            controller?.updateAnchor(lastRect)
            // the target can be below the fold of a scrollable screen
            bringIntoViewRequester.bringIntoView()
        } else if (controller != null && controller.currentHint == hint) {
            // hide only if this very hint is the active one
            controller.hideHint()
        }
    }

    this
        .bringIntoViewRequester(bringIntoViewRequester)
        .onGloballyPositioned { coordinates ->
            // position in window minus the host offset gives the position inside the host
            val absolutePosition = coordinates.positionInWindow()
            val size = coordinates.size.toSize()
            val rect = Rect(
                left = absolutePosition.x - hostOffset.x,
                top = absolutePosition.y - hostOffset.y,
                right = absolutePosition.x - hostOffset.x + size.width,
                bottom = absolutePosition.y - hostOffset.y + size.height,
            )
            lastRect = rect
            if (visible) {
                controller?.updateAnchor(rect)
            }
        }
}
