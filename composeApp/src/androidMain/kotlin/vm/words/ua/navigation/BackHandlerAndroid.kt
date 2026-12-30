package vm.words.ua.navigation

import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler as AndroidBackHandler

@Composable
actual fun registerBackHandler(navController: SimpleNavController) {
    val interceptor = navController.backGestureInterceptor
    AndroidBackHandler(enabled = interceptor != null || navController.isLastScreen.not()) {
        if (interceptor != null) {
            interceptor()
            return@AndroidBackHandler
        }
        navController.popBackStack()
    }
}

actual fun getBackHandlerCleanup(navController: SimpleNavController): () -> Unit {
    // Android BackHandler is managed by Compose, no cleanup needed
    return { }
}
