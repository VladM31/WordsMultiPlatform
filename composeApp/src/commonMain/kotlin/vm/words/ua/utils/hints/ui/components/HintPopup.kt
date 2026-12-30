package vm.words.ua.utils.hints.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppColors
import vm.words.ua.utils.hints.domain.models.SimpleHint
import kotlin.math.roundToInt

private val SCREEN_MARGIN = 12.dp
private val ANCHOR_GAP = 8.dp
private val CARD_MAX_WIDTH = 440.dp
private val CARD_MIN_HEIGHT = 220.dp
private val ARROW_WIDTH = 28.dp
private val ARROW_HEIGHT = 14.dp

/**
 * Places the [HintCard] next to [anchorRect]: above a target from the lower half of the host, below otherwise,
 * with an arrow pointing at the target. Without an anchor the card is centered.
 */
@Composable
fun HintPopup(
    hint: SimpleHint,
    anchorRect: Rect?,
    stepNumber: Int,
    totalSteps: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arrowColor = AppColors.secondaryBack

    BoxWithConstraints(modifier = modifier) {
        val side = cardSide(anchorRect, constraints.maxHeight)

        Layout(
            content = {
                HintCard(
                    hint = hint,
                    stepNumber = stepNumber,
                    totalSteps = totalSteps,
                    onNext = onNext,
                    onBack = onBack,
                    onClose = onClose,
                    // swallow taps so they do not reach the dimmed screen
                    modifier = Modifier.clickable(interactionSource = null, indication = null) {},
                )
                HintArrow(color = arrowColor, side = side)
            },
        ) { measurables, constraints ->
            val margin = SCREEN_MARGIN.roundToPx()
            val width = constraints.maxWidth
            val height = constraints.maxHeight
            val cardWidth = minOf(width - margin * 2, CARD_MAX_WIDTH.roundToPx()).coerceAtLeast(0)
            val maxHeight = (height - margin * 2).coerceAtLeast(0)
            val cardConstraints = Constraints(minWidth = cardWidth, maxWidth = cardWidth, maxHeight = maxHeight)

            if (anchorRect == null) {
                val card = measurables[0].measure(cardConstraints)
                return@Layout layout(width, height) {
                    card.place((width - card.width) / 2, (height - card.height) / 2)
                }
            }

            val arrow = measurables[1].measure(Constraints())
            val offset = ANCHOR_GAP.roundToPx() + arrow.height
            val sideSpace = side.space(anchorRect, height) - offset - margin
            val card = measurables[0].measure(
                cardConstraints.copy(
                    maxHeight = sideSpace.coerceAtLeast(CARD_MIN_HEIGHT.roundToPx()).coerceAtMost(maxHeight),
                )
            )

            val anchorX = anchorRect.center.x.roundToInt()
            val maxCardX = (width - card.width - margin).coerceAtLeast(margin)
            val cardX = (anchorX - card.width / 2).coerceIn(margin, maxCardX)
            val maxCardY = (height - card.height - margin).coerceAtLeast(margin)
            val cardY = side.cardTop(anchorRect, card.height, offset).coerceIn(margin, maxCardY)

            // keep the arrow off the rounded corners of the card
            val corner = HINT_CARD_CORNER.roundToPx()
            val minArrowX = cardX + corner
            val maxArrowX = (cardX + card.width - corner - arrow.width).coerceAtLeast(minArrowX)
            val arrowX = (anchorX - arrow.width / 2).coerceIn(minArrowX, maxArrowX)

            layout(width, height) {
                card.place(cardX, cardY)
                arrow.place(arrowX, side.arrowTop(cardY, card.height, arrow.height))
            }
        }
    }
}

private fun cardSide(anchorRect: Rect?, hostHeight: Int): CardSide {
    val anchorY = anchorRect?.center?.y ?: return CardSide.BELOW
    if (anchorY > hostHeight / 2) {
        return CardSide.ABOVE
    }
    return CardSide.BELOW
}

@Composable
private fun HintArrow(
    color: Color,
    side: CardSide,
) {
    Canvas(modifier = Modifier.size(ARROW_WIDTH, ARROW_HEIGHT)) {
        val baseY = side.arrowBase(size.height)
        val path = Path().apply {
            moveTo(0f, baseY)
            lineTo(size.width, baseY)
            lineTo(size.width / 2, size.height - baseY)
            close()
        }
        drawPath(path, color)
    }
}
