package vm.words.ua.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.navigation.Screen

/** Ширина окна, начиная с которой нижняя навигация заменяется боковой панелью. */
val SideNavMinWidth = 960.dp

/**
 * Каркас экрана верхнего уровня: на широких окнах слева [SideNavBar], на узких снизу [BottomNavBar].
 * [content] занимает всё оставшееся место.
 */
@Composable
fun NavScaffold(
    currentRoute: Screen,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.PrimaryBack)
    ) {
        if (maxWidth >= SideNavMinWidth) {
            Row(modifier = Modifier.fillMaxSize()) {
                SideNavBar(currentRoute = currentRoute, onNavigate = onNavigate)
                Column(modifier = Modifier.weight(1f).fillMaxHeight(), content = content)
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.weight(1f).fillMaxWidth(), content = content)
                BottomNavBar(currentRoute = currentRoute, onNavigate = onNavigate)
            }
        }
    }
}
