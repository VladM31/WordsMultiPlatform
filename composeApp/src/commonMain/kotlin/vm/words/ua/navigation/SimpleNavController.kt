package vm.words.ua.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import kotlinx.coroutines.*

class SimpleNavController {
    var currentRoute by mutableStateOf("loader")
        private set

    private val backStack = mutableListOf<String>()
    private val navigateListeners = mutableListOf<(String) -> Unit>()
    private val navigateParams = mutableMapOf<String, Any?>()
    private val returnParams = mutableMapOf<String, Any?>()

    // Keep a ViewModelStore per route
    private val viewModelOwners = mutableMapOf<String, RouteViewModelStoreOwner>()

    // Scope for delayed cleanup operations
    private val cleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    var isLastScreen by mutableStateOf(true)
        private set

    var isNavigatingBack by mutableStateOf(false)
        private set

    /** While set, a back gesture runs it instead of leaving the screen. */
    var backGestureInterceptor by mutableStateOf<(() -> Unit)?>(null)

    private fun updateIsLastScreen() {
        isLastScreen = backStack.isEmpty()
//        println("BackStack: ${backStack.joinToString(" -> ")} | Current: $currentRoute | isLastScreen: $isLastScreen, backStack = ${backStack}")
    }

    private class RouteViewModelStoreOwner : ViewModelStoreOwner {
        private val store = ViewModelStore()
        override val viewModelStore: ViewModelStore get() = store
        fun clear() = store.clear()
    }

    fun viewModelStoreOwner(route: String = currentRoute): ViewModelStoreOwner =
        viewModelOwners.getOrPut(route) { RouteViewModelStoreOwner() }

    private fun clearViewModelStoreOwner(route: String) {
        val owner = viewModelOwners.remove(route) ?: return
        cleanupScope.launch {
            delay(5000)
            try {
                owner.clear()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun navigate(screen: Screen) {
        this.navigate(screen.route)
    }

    fun navigate(screen: Screen, param: Any?) {
        this.navigate(screen.route, param)
    }


    fun navigate(route: String) {
        navigate(route, null)
    }

    private fun navigate(route: String, param: Any?) {
        isNavigatingBack = false
        backStack.add(currentRoute)
        currentRoute = route
        navigateParams[route] = param

        returnParams.remove(currentRoute)
        navigateListeners.forEach { it(route) }
        updateIsLastScreen()
    }

    fun navigateAndClearCurrent(screen: Screen, param: Any? = null) {
        this.navigateAndClearCurrent(screen.route, param)
    }

    fun navigateAndClearCurrent(route: String, param: Any? = null) {

        val poppedRoute = currentRoute
        isNavigatingBack = false
        currentRoute = route
        navigateParams[route] = param

        returnParams.remove(currentRoute)
        navigateListeners.forEach { it(route) }
        clearViewModelStoreOwner(poppedRoute)
    }

    fun navigateAndClear(route: String) {
        isNavigatingBack = false
        backStack.clear()
        navigateParams.clear()
        returnParams.clear()
        currentRoute = route
        navigateListeners.forEach { it(route) }

        val owners = viewModelOwners.keys.toList()
        owners.forEach { clearViewModelStoreOwner(it) }
        updateIsLastScreen()
    }

    fun navigateAndClear(screen: Screen) {
        this.navigateAndClear(screen.route)
    }

    fun popBackStack(returnParam: Any? = null): Boolean {
        return if (backStack.isNotEmpty()) {
            val poppedRoute = currentRoute
            val previousRoute = backStack.last()

            isNavigatingBack = true
            returnParams[previousRoute] = returnParam
            currentRoute = backStack.removeAt(backStack.lastIndex)

            clearViewModelStoreOwner(poppedRoute)
            updateIsLastScreen()
            true
        } else {
            false
        }
    }

    fun popBackStackTo(route: String, inclusive: Boolean = false, returnParam: Any? = null): Boolean {
        val index = backStack.lastIndexOf(route)
        if (index == -1) return false

        val targetIndexExclusive = if (inclusive) index - 1 else index

        val removedRoutes = mutableListOf<String>()
        while (backStack.size - 1 > targetIndexExclusive) {
            removedRoutes += backStack.removeAt(backStack.lastIndex)
        }

        return if (backStack.size > 1) {
            val poppedRoute = currentRoute
            val previousRoute = backStack.last()
            // Store return parameter for target screen
            if (returnParam != null) {
                returnParams[previousRoute] = returnParam
            }
            isNavigatingBack = true
            currentRoute = backStack.removeAt(backStack.lastIndex)
            // Clear VMs for removed history routes and the popped current route
            removedRoutes.forEach { clearViewModelStoreOwner(it) }
            clearViewModelStoreOwner(poppedRoute)
            updateIsLastScreen()
            true
        } else {
            val poppedRoute = currentRoute
            isNavigatingBack = true
            currentRoute = "loader"
            backStack.clear()
            // Clear all VM stores including the previously current and any removed
            removedRoutes.forEach { clearViewModelStoreOwner(it) }
            val owners = viewModelOwners.keys.toList()
            owners.forEach { clearViewModelStoreOwner(it) }
            clearViewModelStoreOwner(poppedRoute)
            updateIsLastScreen()
            true
        }
    }

    fun popBackStackTo(screen: Screen, inclusive: Boolean = false, returnParam: Any? = null): Boolean {
        return this.popBackStackTo(screen.route, inclusive, returnParam)
    }


    fun <T> getParam(route: String = currentRoute): T? {
        @Suppress("UNCHECKED_CAST")
        return navigateParams[route] as? T
    }


    fun <T> getParamOrThrow(route: String = currentRoute): T {
        return getParam<T>(route)
            ?: throw IllegalStateException("No navigation parameter for route: ${'$'}route")
    }

    inline fun <reified T> getReturnParam(screen: Screen): T? {
        return getRawReturnParam(screen.route) as? T
    }

    inline fun <reified T> getReturnParam(route: String = currentRoute): T? {
        return getRawReturnParam(route) as? T
    }

    fun getRawReturnParam(route: String): Any? {
        return returnParams.remove(route)
    }


    fun clearParam(route: String = currentRoute) {
        navigateParams.remove(route)
        returnParams.remove(route)
    }

    fun addNavigateListener(listener: (String) -> Unit) {
        navigateListeners.add(listener)
    }

    fun removeNavigateListener(listener: (String) -> Unit) {
        navigateListeners.remove(listener)
    }

    fun navigateAndClear(screen: Screen, until: Screen, include: Boolean = false) {
        val untilRoute = until.route

        if (untilRoute == currentRoute) {
            if (include) {
                navigateAndClear(screen)
            } else {
                navigate(screen)
            }
            return
        }

        val index = backStack.lastIndexOf(untilRoute)
        if (index == -1) {
            navigateAndClear(screen)
            return
        }

        val preservedCount = if (include) index else index + 1
        val preserved = backStack.take(preservedCount).toMutableList()

        val removed = backStack.drop(preservedCount).toMutableList().apply { add(currentRoute) }

        removed.forEach { r ->
            navigateParams.remove(r)
            returnParams.remove(r)
            clearViewModelStoreOwner(r)
        }

        backStack.clear()
        backStack.addAll(preserved)

        currentRoute = screen.route
        navigateParams[screen.route] = null
        returnParams.remove(currentRoute)
        navigateListeners.forEach { it(screen.route) }
        updateIsLastScreen()
    }
}