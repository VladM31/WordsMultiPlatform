package vm.words.ua.core.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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

/** Запоминает [isWideWidth] для ширины окна [appWidthDp]; пересчитывается только при её смене. */
@Composable
fun rememberIsWide(): Boolean {
    val width = appWidthDp()
    return remember(width) { isWideWidth(width) }
}
