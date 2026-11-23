package vm.words.ua.main.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.utils.rememberIsDesktop
import vm.words.ua.core.utils.rememberIsWide

/**
 * Параметры адаптивной раскладки Home.
 * Классы ширины: телефон < 600dp, планшет < 960dp, десктоп (боковая панель) >= 960dp.
 */
@Immutable
data class HomeLayoutSpec(
    val isDesktop: Boolean,
    val isWide: Boolean,
    /** Широкий layout, но область контента узкая (например, телефон в альбомной с боковой панелью). */
    val compactStats: Boolean,
    val columns: Int,
    val gap: Dp,
    val sidePadding: Dp,
    val verticalPadding: Dp,
    val sectionSpacing: Dp,
    val cardMinHeight: Dp,
)

val HomeMaxContentWidth = 1200.dp

/** [areaWidth] — ширина области контента (уже без боковой навигации). */
@Composable
fun rememberHomeLayoutSpec(areaWidth: Dp): HomeLayoutSpec {
    val isDesktop = rememberIsDesktop()
    val isWide = rememberIsWide()
    return remember(isDesktop, isWide, areaWidth) {
        val columns = if (isWide) 3 else 2
        val gap = if (isWide) 16.dp else 12.dp
        val cardRatio = when {
            isDesktop -> 1.7f
            isWide -> 1.5f
            else -> 1.3f
        }
        val sidePadding = when {
            isDesktop -> 32.dp
            isWide -> 24.dp
            else -> 16.dp
        }
        // Минимальная высота карточки по соотношению сторон; при длинном названии карточка растёт
        val contentWidth = areaWidth.coerceAtMost(HomeMaxContentWidth) - sidePadding * 2
        val compactStats = isWide && areaWidth < 800.dp
        HomeLayoutSpec(
            isDesktop = isDesktop,
            isWide = isWide,
            compactStats = compactStats,
            columns = columns,
            gap = gap,
            sidePadding = sidePadding,
            verticalPadding = if (compactStats) 12.dp else if (isWide) 24.dp else 16.dp,
            sectionSpacing = if (compactStats) 12.dp else if (isWide) 24.dp else 16.dp,
            cardMinHeight = (contentWidth - gap * (columns - 1)) / columns / cardRatio * 0.8f,
        )
    }
}
