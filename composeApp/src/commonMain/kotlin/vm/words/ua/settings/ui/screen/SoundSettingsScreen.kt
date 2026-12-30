package vm.words.ua.settings.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.AppToolBar
import vm.words.ua.core.ui.components.CenteredContainer
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberInterfaceMaxWidth
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.di.rememberInstance
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.settings.domain.models.FeedbackSettings
import vm.words.ua.settings.domain.models.enums.VibrationStrength
import vm.words.ua.settings.ui.actions.SoundSettingsAction
import vm.words.ua.settings.ui.vm.SoundSettingsViewModel
import kotlin.math.roundToInt

private val ScreenPadding = 16.dp
private val SectionSpacing = 24.dp
private val ControlShape = RoundedCornerShape(12.dp)
private const val SELECTED_CHIP_ALPHA = 0.16f
private const val DISABLED_ALPHA = 0.4f
private const val INACTIVE_TRACK_ALPHA = 0.2f
private val TRACK_HEIGHT = 6.dp
private val THUMB_SIZE = 22.dp
private val THUMB_BORDER = 2.dp

@Composable
fun SoundSettingsScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val viewModel = rememberInstance<SoundSettingsViewModel>()
    val state by viewModel.state.collectAsState()
    val settings = state.settings

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.PrimaryBack)
    ) {
        AppToolBar(
            title = "Sound & Vibration",
            showBackButton = true,
            onBackClick = { navController.popBackStack() }
        )

        CenteredContainer(maxWidth = rememberInterfaceMaxWidth() * 1.5f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(SectionSpacing)
            ) {
                VolumeSection(
                    settings = settings,
                    onWordVolume = { viewModel.sent(SoundSettingsAction.SetWordVolume(it)) },
                    onExerciseVolume = { viewModel.sent(SoundSettingsAction.SetExerciseVolume(it)) }
                )

                if (state.isHapticsSupported) {
                    VibrationSection(
                        settings = settings,
                        onVibration = { viewModel.sent(SoundSettingsAction.SetVibrationEnabled(it)) },
                        onInterface = { viewModel.sent(SoundSettingsAction.SetInterfaceVibrationEnabled(it)) },
                        onExercises = { viewModel.sent(SoundSettingsAction.SetExerciseVibrationEnabled(it)) },
                        onStrength = { viewModel.sent(SoundSettingsAction.SetVibrationStrength(it)) },
                        onTest = { viewModel.sent(SoundSettingsAction.TestVibration) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VolumeSection(
    settings: FeedbackSettings,
    onWordVolume: (Int) -> Unit,
    onExerciseVolume: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Volume")
        VolumeSlider(
            title = "Word audio",
            percent = settings.wordVolumePercent,
            onChange = onWordVolume
        )
        VolumeSlider(
            title = "Exercise audio",
            percent = settings.exerciseVolumePercent,
            onChange = onExerciseVolume
        )
        Text(
            text = "The app volume is multiplied by the volume of the device.",
            color = AppTheme.SecondaryText,
            fontSize = rememberLabelFontSize()
        )
    }
}

@Composable
private fun VibrationSection(
    settings: FeedbackSettings,
    onVibration: (Boolean) -> Unit,
    onInterface: (Boolean) -> Unit,
    onExercises: (Boolean) -> Unit,
    onStrength: (VibrationStrength) -> Unit,
    onTest: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Vibration")
        SwitchRow(title = "Vibration", checked = settings.isVibrationEnabled, onChange = onVibration)
        SwitchRow(
            title = "Interface",
            checked = settings.isInterfaceVibrationEnabled,
            enabled = settings.isVibrationEnabled,
            onChange = onInterface
        )
        SwitchRow(
            title = "Exercises",
            checked = settings.isExerciseVibrationEnabled,
            enabled = settings.isVibrationEnabled,
            onChange = onExercises
        )
        StrengthRow(
            selected = settings.vibrationStrength,
            enabled = settings.isVibrationEnabled,
            onSelect = onStrength
        )
        OutlinedButton(
            onClick = onTest,
            enabled = settings.isVibrationEnabled,
            shape = ControlShape,
            border = BorderStroke(
                width = 1.5.dp,
                color = AppTheme.PrimaryColor.copy(alpha = if (settings.isVibrationEnabled) 1f else DISABLED_ALPHA)
            ),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AppTheme.PrimaryColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Filled.Vibration, contentDescription = null, modifier = Modifier.size(22.dp))
            Text(
                text = "Test vibration",
                fontSize = rememberFontSize(),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = AppTheme.PrimaryColor,
        fontSize = rememberFontSize() * 1.2f,
        fontWeight = FontWeight.Bold
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VolumeSlider(
    title: String,
    percent: Int,
    onChange: (Int) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, color = AppTheme.PrimaryText, fontSize = rememberFontSize())
            Text(text = "$percent%", color = AppTheme.SecondaryText, fontSize = rememberFontSize())
        }
        Slider(
            value = percent.toFloat(),
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = FeedbackSettings.MIN_VOLUME_PERCENT.toFloat()..FeedbackSettings.MAX_VOLUME_PERCENT.toFloat(),
            thumb = { VolumeThumb() },
            track = { sliderState -> VolumeTrack(sliderState) }
        )
    }
}

/** A round thumb in the accent color instead of the default vertical bar. */
@Composable
private fun VolumeThumb() {
    Box(
        modifier = Modifier
            .size(THUMB_SIZE)
            .background(AppTheme.PrimaryColor, CircleShape)
            .border(THUMB_BORDER, AppTheme.PrimaryBack, CircleShape)
    )
}

/** A thin rounded track: the passed part in the accent color, the rest in a faded one. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VolumeTrack(sliderState: SliderState) {
    val range = sliderState.valueRange
    val fraction = ((sliderState.value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(TRACK_HEIGHT)
            .clip(CircleShape)
            .background(AppTheme.PrimaryColor.copy(alpha = INACTIVE_TRACK_ALPHA))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .background(AppTheme.PrimaryColor)
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = if (enabled) AppTheme.PrimaryText else AppTheme.SecondaryText,
            fontSize = rememberFontSize()
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(checkedTrackColor = AppTheme.PrimaryColor)
        )
    }
}

@Composable
private fun StrengthRow(
    selected: VibrationStrength,
    enabled: Boolean,
    onSelect: (VibrationStrength) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Strength",
            color = if (enabled) AppTheme.PrimaryText else AppTheme.SecondaryText,
            fontSize = rememberFontSize()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VibrationStrength.entries.forEach { strength ->
                val isSelected = strength == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(strength) },
                    enabled = enabled,
                    shape = ControlShape,
                    label = { Text(text = strength.title(), fontSize = rememberLabelFontSize()) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = AppTheme.PrimaryColor,
                        selectedContainerColor = AppTheme.PrimaryColor.copy(alpha = SELECTED_CHIP_ALPHA),
                        selectedLabelColor = AppTheme.PrimaryColor,
                        disabledContainerColor = Color.Transparent,
                        disabledLabelColor = AppTheme.PrimaryColor.copy(alpha = DISABLED_ALPHA),
                        disabledSelectedContainerColor = AppTheme.PrimaryColor.copy(alpha = SELECTED_CHIP_ALPHA / 2)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = enabled,
                        selected = isSelected,
                        borderColor = AppTheme.PrimaryColor.copy(alpha = 0.5f),
                        selectedBorderColor = AppTheme.PrimaryColor,
                        disabledBorderColor = AppTheme.PrimaryColor.copy(alpha = DISABLED_ALPHA),
                        disabledSelectedBorderColor = AppTheme.PrimaryColor.copy(alpha = DISABLED_ALPHA)
                    )
                )
            }
        }
    }
}

private fun VibrationStrength.title(): String = when (this) {
    VibrationStrength.LOW -> "Low"
    VibrationStrength.MEDIUM -> "Medium"
    VibrationStrength.HIGH -> "High"
}
