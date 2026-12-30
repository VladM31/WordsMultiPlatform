package vm.words.ua.main.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.utils.rememberIsDesktop
import vm.words.ua.core.utils.rememberIsWide

/**
 * Adaptive layout parameters of Home.
 * Width classes: phone < 600dp, tablet < 960dp, desktop (side panel) >= 960dp.
 */
@Immutable
data class HomeLayoutSpec(
    val isDesktop: Boolean,
    val isWide: Boolean,
    /** Wide layout with a narrow content area (e.g. a landscape phone with the side panel). */
    val compactStats: Boolean,
    val columns: Int,
    val gap: Dp,
    val sidePadding: Dp,
    val verticalPadding: Dp,
    val sectionSpacing: Dp,
    val cardMinHeight: Dp,
)

val HomeMaxContentWidth = 1200.dp

private val CompactStatsMaxWidth = 800.dp
private val CompactStatsSpacing = 12.dp

/** Values that depend only on the width class. */
private data class WidthClass(
    val columns: Int,
    val gap: Dp,
    val cardRatio: Float,
    val sidePadding: Dp,
    val spacing: Dp,
    val maxCardHeight: Dp,
)

/** Keeps quick action cards low on wide phones. */
internal val PhoneMaxCardHeight = 110.dp

/** Keeps quick action cards low on tablets. */
internal val WideMaxCardHeight = 130.dp

private val DesktopClass = WidthClass(3, 16.dp, 1.7f, 32.dp, 24.dp, Dp.Infinity)
private val TabletClass = WidthClass(3, 16.dp, 1.5f, 24.dp, 24.dp, WideMaxCardHeight)
private val PhoneClass = WidthClass(2, 12.dp, 1.3f, 16.dp, 16.dp, PhoneMaxCardHeight)

private fun widthClass(isDesktop: Boolean, isWide: Boolean): WidthClass = when {
    isDesktop -> DesktopClass
    isWide -> TabletClass
    else -> PhoneClass
}

/** Vertical padding and section spacing are always equal. */
private fun verticalSpacing(widthClass: WidthClass, compactStats: Boolean): Dp {
    if (compactStats) {
        return CompactStatsSpacing
    }
    return widthClass.spacing
}

/** [areaWidth] is the width of the content area, without the side navigation. */
@Composable
fun rememberHomeLayoutSpec(areaWidth: Dp): HomeLayoutSpec {
    val isDesktop = rememberIsDesktop()
    val isWide = rememberIsWide()
    return remember(isDesktop, isWide, areaWidth) {
        val widthClass = widthClass(isDesktop, isWide)
        val columns = widthClass.columns
        val gap = widthClass.gap
        val compactStats = isWide && areaWidth < CompactStatsMaxWidth
        val spacing = verticalSpacing(widthClass, compactStats)
        // Minimum card height comes from the aspect ratio, up to the class limit; a long title makes the card grow
        val contentWidth = areaWidth.coerceAtMost(HomeMaxContentWidth) - widthClass.sidePadding * 2
        val ratioHeight = (contentWidth - gap * (columns - 1)) / columns / widthClass.cardRatio * 0.8f
        HomeLayoutSpec(
            isDesktop = isDesktop,
            isWide = isWide,
            compactStats = compactStats,
            columns = columns,
            gap = gap,
            sidePadding = widthClass.sidePadding,
            verticalPadding = spacing,
            sectionSpacing = spacing,
            cardMinHeight = ratioHeight.coerceAtMost(widthClass.maxCardHeight),
        )
    }
}
