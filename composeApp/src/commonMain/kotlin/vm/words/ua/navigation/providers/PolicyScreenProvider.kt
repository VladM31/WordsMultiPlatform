package vm.words.ua.navigation.providers

import androidx.compose.runtime.Composable
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.ScreenProvider
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.policy.ui.screen.PolicyScreen

class PolicyScreenProvider : ScreenProvider {
    @Composable
    override fun provide(
        route: String,
        navController: SimpleNavController
    ): Boolean {
        if (route != Screen.Policy.route) {
            return false
        }
        PolicyScreen(navController = navController)
        return true
    }
}
