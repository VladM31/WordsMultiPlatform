package vm.words.ua.core.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.kodein.di.instance
import vm.words.ua.di.DiContainer
import vm.words.ua.navigation.*

/** A back swipe has to start in the left quarter of the screen. */
private const val BACK_SWIPE_ZONE = 0.25f

@Composable
fun SwipeProvider(
    route: String,
    swipeRightZone: Float = BACK_SWIPE_ZONE,
    content: @Composable () -> Unit
) {
    val navController: SimpleNavController by DiContainer.di.instance()

    val swipeRightOverride = remember { mutableStateOf<(() -> Unit)?>(null) }
    val swipeLeftOverride = remember { mutableStateOf<(() -> Unit)?>(null) }
    val swipeUpOverride = remember { mutableStateOf<(() -> Unit)?>(null) }
    val swipeDownOverride = remember { mutableStateOf<(() -> Unit)?>(null) }

    LaunchedEffect(route) {
        swipeRightOverride.value = null
        swipeLeftOverride.value = null
        swipeUpOverride.value = null
        swipeDownOverride.value = null
    }

    val onSwipeRight: (() -> Unit)? = navController.backGestureInterceptor
        ?: swipeRightOverride.value
        ?: if (!navController.isLastScreen) ({ navController.popBackStack() }) else null

    CompositionLocalProvider(
        LocalSwipeRightOverride provides swipeRightOverride,
        LocalSwipeLeftOverride provides swipeLeftOverride,
        LocalSwipeUpOverride provides swipeUpOverride,
        LocalSwipeDownOverride provides swipeDownOverride,
    ) {
        SwipeHandler(
            modifier = Modifier.fillMaxSize(),
            onSwipeRight = onSwipeRight,
            onSwipeLeft = swipeLeftOverride.value,
            onSwipeUp = swipeUpOverride.value,
            onSwipeDown = swipeDownOverride.value,
            swipeRightZone = swipeRightZone,
            content = { content() }
        )
    }
}