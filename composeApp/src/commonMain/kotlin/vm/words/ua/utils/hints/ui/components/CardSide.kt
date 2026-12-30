package vm.words.ua.utils.hints.ui.components

import androidx.compose.ui.geometry.Rect
import kotlin.math.roundToInt

/** Side of the highlighted target where the hint card is placed; all values are in pixels. */
internal enum class CardSide {
    ABOVE {
        override fun space(anchor: Rect, hostHeight: Int) = anchor.top.roundToInt()

        override fun cardTop(anchor: Rect, cardHeight: Int, offset: Int) =
            anchor.top.roundToInt() - offset - cardHeight

        override fun arrowTop(cardTop: Int, cardHeight: Int, arrowHeight: Int) = cardTop + cardHeight

        override fun arrowBase(arrowHeight: Float) = 0f
    },
    BELOW {
        override fun space(anchor: Rect, hostHeight: Int) = hostHeight - anchor.bottom.roundToInt()

        override fun cardTop(anchor: Rect, cardHeight: Int, offset: Int) = anchor.bottom.roundToInt() + offset

        override fun arrowTop(cardTop: Int, cardHeight: Int, arrowHeight: Int) = cardTop - arrowHeight

        override fun arrowBase(arrowHeight: Float) = arrowHeight
    };

    /** Free height between the target and the host edge. */
    abstract fun space(anchor: Rect, hostHeight: Int): Int

    abstract fun cardTop(anchor: Rect, cardHeight: Int, offset: Int): Int

    abstract fun arrowTop(cardTop: Int, cardHeight: Int, arrowHeight: Int): Int

    /** Y of the arrow base inside its canvas; the tip is on the opposite edge. */
    abstract fun arrowBase(arrowHeight: Float): Float
}
