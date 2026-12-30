package vm.words.ua.core.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import kotlin.math.abs

private const val SWIPE_THRESHOLD = 50f
private const val WHOLE_WIDTH = 1f

/**
 * Detects swipes over [content].
 *
 * @param swipeRightZone part of the width, counted from the left edge, where a right swipe
 * has to start: `0.25f` is the left quarter, `1f` is the whole width.
 */
@Composable
fun SwipeHandler(
    modifier: Modifier = Modifier,
    onSwipeLeft: (() -> Unit)? = null,
    onSwipeRight: (() -> Unit)? = null,
    onSwipeUp: (() -> Unit)? = null,
    onSwipeDown: (() -> Unit)? = null,
    swipeRightZone: Float = WHOLE_WIDTH,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.pointerInput(onSwipeLeft, onSwipeRight, onSwipeUp, onSwipeDown, swipeRightZone) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var total = Offset.Zero

                var change = down
                while (change.pressed) {
                    // Consumed changes are counted too: nested scrollables consume them,
                    // positionChange() would return 0 and the swipe would be missed.
                    total += change.positionChangeIgnoreConsumed()
                    change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                }

                val isFromRightZone = down.position.x <= size.width * swipeRightZone
                val action = swipeAction(
                    total = total,
                    onSwipeLeft = onSwipeLeft,
                    onSwipeRight = onSwipeRight.takeIf { isFromRightZone },
                    onSwipeUp = onSwipeUp,
                    onSwipeDown = onSwipeDown,
                )
                action?.invoke()
            }
        },
        content = content,
    )
}

/** Picks the callback that matches the dominant direction of the drag. */
private fun swipeAction(
    total: Offset,
    onSwipeLeft: (() -> Unit)?,
    onSwipeRight: (() -> Unit)?,
    onSwipeUp: (() -> Unit)?,
    onSwipeDown: (() -> Unit)?,
): (() -> Unit)? {
    val absX = abs(total.x)
    val absY = abs(total.y)

    if (absX > absY && absX > SWIPE_THRESHOLD) {
        return onSwipeRight.takeIf { total.x > 0 } ?: onSwipeLeft.takeIf { total.x < 0 }
    }
    if (absY > absX && absY > SWIPE_THRESHOLD) {
        return onSwipeDown.takeIf { total.y > 0 } ?: onSwipeUp.takeIf { total.y < 0 }
    }
    return null
}
