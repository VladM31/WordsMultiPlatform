package vm.words.ua.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vm.words.ua.core.domain.managers.SettingsFactory

/** Хранит, с какой стороны экрана (слева/справа) показывается боковая навигация. */
class NavPositionManager(
    private val settings: Settings
) {
    private val _onRight = MutableStateFlow(settings.getBoolean(NAV_ON_RIGHT_KEY, false))
    val onRight: StateFlow<Boolean> = _onRight.asStateFlow()

    fun toggle() {
        val value = !_onRight.value
        settings.putBoolean(NAV_ON_RIGHT_KEY, value)
        _onRight.value = value
    }

    companion object {
        private const val NAV_ON_RIGHT_KEY = "NAV_ON_RIGHT_KEY"

        val instance: NavPositionManager by lazy { NavPositionManager(SettingsFactory.create()) }
    }
}

/** true, если боковая навигация должна быть справа. */
@Composable
fun rememberNavOnRight(): State<Boolean> = NavPositionManager.instance.onRight.collectAsState()
