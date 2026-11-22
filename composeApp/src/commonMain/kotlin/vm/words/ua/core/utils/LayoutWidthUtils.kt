package vm.words.ua.core.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.platform.currentPlatform
import vm.words.ua.core.platform.isPhone

/** Ширина окна, начиная с которой нижняя навигация заменяется боковой панелью. */
val SideNavMinWidth = 960.dp

/** Ширина, начиная с которой используется "широкий" (двухколоночный) layout. */
val WideLayoutMinWidth = 600.dp

/** true, если при такой ширине нужно показывать боковую навигацию (desktop-режим). */
fun isDesktopWidth(maxWidth: Dp): Boolean = maxWidth >= SideNavMinWidth

/** true, если при такой ширине нужно использовать широкий layout. */
fun isWideWidth(maxWidth: Dp): Boolean = maxWidth >= WideLayoutMinWidth

/** Запоминает [isDesktopWidth] для ширины окна [appWidthDp]; пересчитывается только при её смене. */
@Composable
fun rememberIsDesktop(): Boolean {
    val width = appWidthDp()
    return remember(width) { isDesktopWidth(width) }
}

/** Вариант навигации: снизу, компактная боковая (иконки) или полная боковая панель. */
enum class NavMode { BOTTOM, SIDE_COMPACT, SIDE_FULL }

/**
 * Полная боковая панель — на широких окнах (десктоп/большой планшет).
 * Компактная боковая — на телефонах и планшетах в альбомной ориентации, чтобы не съедать высоту.
 */
@Composable
fun rememberNavMode(): NavMode {
    val width = appWidthDp()
    val height = appHeightDp()
    val isMobile = currentPlatform().isPhone
    return remember(width, height, isMobile) {
        when {
            isDesktopWidth(width) -> NavMode.SIDE_FULL
            isMobile && width > height -> NavMode.SIDE_COMPACT
            else -> NavMode.BOTTOM
        }
    }
}

/** Запоминает [isWideWidth] для ширины окна [appWidthDp]; пересчитывается только при её смене. */
@Composable
fun rememberIsWide(): Boolean {
    val width = appWidthDp()
    return remember(width) { isWideWidth(width) }
}
