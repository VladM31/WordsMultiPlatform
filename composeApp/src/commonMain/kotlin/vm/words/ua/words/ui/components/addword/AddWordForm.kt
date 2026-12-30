package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vm.words.ua.words.ui.actions.DefaultAddWordAction
import vm.words.ua.words.ui.states.DefaultAddWordState

private val COLUMN_GAP = 32.dp
private val SECTION_GAP = 24.dp

/** Scrollable body of the screen: one column on phones, two on tablets and desktops. */
@Composable
internal fun ColumnScope.AddWordForm(
    state: DefaultAddWordState,
    spec: AddWordLayoutSpec,
    onAction: (DefaultAddWordAction) -> Unit,
    onPickImage: () -> Unit,
    onPickSound: () -> Unit,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val contentModifier = Modifier
            .widthIn(max = spec.maxWidth)
            .fillMaxWidth()
            .padding(horizontal = spec.sidePadding)
            .padding(bottom = SECTION_GAP)

        if (spec.isWide) {
            Row(modifier = contentModifier, horizontalArrangement = Arrangement.spacedBy(COLUMN_GAP)) {
                WordSections(state, spec, onAction, Modifier.weight(1f))
                MediaSections(state, onAction, onPickImage, onPickSound, Modifier.weight(1f))
            }
            return@Column
        }

        Column(modifier = contentModifier, verticalArrangement = Arrangement.spacedBy(SECTION_GAP)) {
            WordSections(state, spec, onAction)
            MediaSections(state, onAction, onPickImage, onPickSound)
        }
    }
}

@Composable
private fun MediaSections(
    state: DefaultAddWordState,
    onAction: (DefaultAddWordAction) -> Unit,
    onPickImage: () -> Unit,
    onPickSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SECTION_GAP)) {
        SoundSection(state = state, onAction = onAction, onPickSound = onPickSound)
        ImageSection(
            image = state.image,
            onPick = onPickImage,
            onRemove = { onAction(DefaultAddWordAction.SetImage(null)) },
        )
    }
}
