package vm.words.ua.utils.hints.ui.controllers

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import vm.words.ua.utils.hints.domain.models.SimpleHint


class SimpleHintController {

    var currentHint by mutableStateOf<SimpleHint?>(null)
        private set

    // Прямоугольник области компонента, который не затемняем
    var anchorRect by mutableStateOf<Rect?>(null)
        private set

    fun showHint(hint: SimpleHint) {
        currentHint = hint
    }

    fun hideHint() {
        currentHint = null
        anchorRect = null
    }

    fun updateAnchor(rect: Rect?) {
        anchorRect = rect
    }
}
