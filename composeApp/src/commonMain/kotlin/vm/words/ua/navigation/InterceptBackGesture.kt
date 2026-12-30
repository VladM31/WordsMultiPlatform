package vm.words.ua.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import org.kodein.di.instance
import vm.words.ua.di.DiContainer

/** Makes the back swipe and the system back gesture call [onBack] while [isEnabled]. */
@Composable
fun InterceptBackGesture(isEnabled: Boolean, onBack: () -> Unit) {
    val navController: SimpleNavController by DiContainer.di.instance()
    val currentOnBack by rememberUpdatedState(onBack)

    DisposableEffect(isEnabled) {
        if (isEnabled) {
            navController.backGestureInterceptor = { currentOnBack() }
        }
        onDispose { navController.backGestureInterceptor = null }
    }
}
