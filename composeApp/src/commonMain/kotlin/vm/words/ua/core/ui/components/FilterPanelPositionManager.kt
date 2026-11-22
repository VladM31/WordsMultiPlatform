package vm.words.ua.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import vm.words.ua.core.domain.managers.SettingsFactory

/** Хранит, с какой стороны списка (слева/справа) показывается панель фильтра на десктопе. */
class FilterPanelPositionManager(
    private val settings: Settings
) {
    // По умолчанию справа от списка
    private val _onRight = MutableStateFlow(settings.getBoolean(KEY, true))
    val onRight: StateFlow<Boolean> = _onRight.asStateFlow()

    fun toggle() {
        val value = !_onRight.value
        settings.putBoolean(KEY, value)
        _onRight.value = value
    }

    companion object {
        private const val KEY = "FILTER_PANEL_ON_RIGHT_KEY"

        val instance: FilterPanelPositionManager by lazy { FilterPanelPositionManager(SettingsFactory.create()) }
    }
}

@Composable
fun rememberFilterPanelOnRight(): State<Boolean> = FilterPanelPositionManager.instance.onRight.collectAsState()
