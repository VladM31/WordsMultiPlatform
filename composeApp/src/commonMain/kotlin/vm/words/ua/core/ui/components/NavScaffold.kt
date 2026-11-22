package vm.words.ua.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.NavMode
import vm.words.ua.core.utils.rememberNavMode
import vm.words.ua.navigation.Screen
import vm.words.ua.utils.hints.ui.utils.ViewHintStep

/**
 * Каркас экрана верхнего уровня.
 * - портрет / узкое окно: [BottomNavBar] снизу;
 * - телефон/планшет в альбомной ориентации: компактная [SideNavBar] (иконки);
 * - широкое окно: полная [SideNavBar].
 * Сторону боковой панели (слева/справа) можно менять мини-кнопкой, выбор сохраняется.
 * [content] занимает всё оставшееся место.
 */
@Composable
fun NavScaffold(
    currentRoute: Screen,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    playListHintStep: ViewHintStep? = null,
    homeHintStep: ViewHintStep? = null,
    settingHintStep: ViewHintStep? = null,
    currentHintStep: ViewHintStep? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val navMode = rememberNavMode()
    val onRight by rememberNavOnRight()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.PrimaryBack)
    ) {
        if (navMode == NavMode.BOTTOM) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.weight(1f).fillMaxWidth(), content = content)
                BottomNavBar(
                    currentRoute = currentRoute,
                    playListHintStep = playListHintStep,
                    homeHintStep = homeHintStep,
                    settingHintStep = settingHintStep,
                    currentHintStep = currentHintStep,
                    onNavigate = onNavigate
                )
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                if (!onRight) {
                    SideNav(
                        navMode,
                        onRight,
                        currentRoute,
                        onNavigate,
                        playListHintStep,
                        homeHintStep,
                        settingHintStep,
                        currentHintStep
                    )
                }
                Column(modifier = Modifier.weight(1f).fillMaxHeight(), content = content)
                if (onRight) {
                    SideNav(
                        navMode,
                        onRight,
                        currentRoute,
                        onNavigate,
                        playListHintStep,
                        homeHintStep,
                        settingHintStep,
                        currentHintStep
                    )
                }
            }
        }
    }
}

@Composable
private fun SideNav(
    navMode: NavMode,
    onRight: Boolean,
    currentRoute: Screen,
    onNavigate: (Screen) -> Unit,
    playListHintStep: ViewHintStep?,
    homeHintStep: ViewHintStep?,
    settingHintStep: ViewHintStep?,
    currentHintStep: ViewHintStep?,
) {
    SideNavBar(
        currentRoute = currentRoute,
        compact = navMode == NavMode.SIDE_COMPACT,
        onRight = onRight,
        onSwapSide = { NavPositionManager.instance.toggle() },
        playListHintStep = playListHintStep,
        homeHintStep = homeHintStep,
        settingHintStep = settingHintStep,
        currentHintStep = currentHintStep,
        onNavigate = onNavigate
    )
}
