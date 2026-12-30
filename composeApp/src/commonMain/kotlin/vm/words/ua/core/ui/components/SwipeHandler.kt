package vm.words.ua.core.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import kotlin.math.abs

private const val SWIPE_THRESHOLD = 50f
private const val WHOLE_WIDTH = 1f

/**
 * Detects swipes over [content].
 *
 * A drag that starts after a long press is not a swipe: that is how a text is selected.
 * With a mouse a text is selected by a plain drag, so a mouse never swipes right (back).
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
                var isHeldBeforeDrag: Boolean? = null

                var change = down
                while (change.pressed) {
                    // Consumed changes are counted too: nested scrollables consume them,
                    // positionChange() would return 0 and the swipe would be missed.
                    total += change.positionChangeIgnoreConsumed()
                    // decided once, by the moment the finger leaves the place where it was put
                    isHeldBeforeDrag = isHeldBeforeDrag
                        ?: (change.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis)
                            .takeIf { total.getDistance() > viewConfiguration.touchSlop }
                    change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                }

                if (isHeldBeforeDrag == true) {
                    return@awaitEachGesture
                }

                val isBackSwipeAllowed = down.type != PointerType.Mouse &&
                        down.position.x <= size.width * swipeRightZone
                val action = swipeAction(
                    total = total,
                    onSwipeLeft = onSwipeLeft,
                    onSwipeRight = onSwipeRight.takeIf { isBackSwipeAllowed },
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
