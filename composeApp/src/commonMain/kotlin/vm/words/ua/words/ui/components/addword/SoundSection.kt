package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.vinceglb.filekit.name
import vm.words.ua.core.ui.AppColors
import vm.words.ua.words.ui.actions.DefaultAddWordAction
import vm.words.ua.words.ui.states.DefaultAddWordState

@Composable
internal fun SoundSection(
    state: DefaultAddWordState,
    onAction: (DefaultAddWordAction) -> Unit,
    onPickSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FormSection(title = "Sound", modifier = modifier) {
        SoundSourceSelector(
            isGenerated = state.needSound,
            onSelect = { onAction(DefaultAddWordAction.SetNeedSound(it)) },
        )
        if (state.needSound) {
            GeneratedSoundHint()
            return@FormSection
        }
        AttachmentRow(
            fileName = state.sound?.name,
            pickText = soundPickText(state),
            onPick = onPickSound,
            onRemove = { onAction(DefaultAddWordAction.SetSound(null)) },
        ) {
            SoundPreview(state = state, onPlayClick = { onAction(DefaultAddWordAction.PlaySound) })
        }
    }
}

private fun soundPickText(state: DefaultAddWordState): String {
    if (state.sound == null) {
        return "Select Sound"
    }
    return "Change Sound"
}

@Composable
private fun SoundPreview(
    state: DefaultAddWordState,
    onPlayClick: () -> Unit,
) {
    val color = AppColors.primaryColor
    if (state.sound == null) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(32.dp.scaled()),
        )
        return
    }
    val icon = Icons.Filled.Stop.takeIf { state.isPlaying } ?: Icons.Filled.PlayArrow
    Icon(
        imageVector = icon,
        contentDescription = "Play or stop sound",
        tint = color,
        modifier = Modifier.fillMaxSize().clickable(onClick = onPlayClick).padding(24.dp.scaled()),
    )
}

@Composable
private fun GeneratedSoundHint() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.primaryColor.copy(alpha = ADD_WORD_TINT_ALPHA), AddWordCornerShape)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
            contentDescription = null,
            tint = AppColors.primaryColor,
            modifier = Modifier.size(24.dp.scaled()),
        )
        Text(
            text = "Sound will be generated automatically for this word.",
            color = AppColors.primaryText,
            style = secondaryTextStyle(),
        )
    }
}
