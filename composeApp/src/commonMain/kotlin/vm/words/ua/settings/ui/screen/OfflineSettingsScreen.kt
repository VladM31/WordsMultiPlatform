package vm.words.ua.settings.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.AppToolBar
import vm.words.ua.core.ui.components.CenteredContainer
import vm.words.ua.core.ui.components.ErrorMessageBox
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberInterfaceMaxWidth
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.di.rememberInstance
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.settings.domain.models.OfflineSettings
import vm.words.ua.settings.ui.actions.OfflineSettingsAction
import vm.words.ua.settings.ui.components.OptionChip
import vm.words.ua.settings.ui.states.OfflineSettingsState
import vm.words.ua.settings.ui.vm.OfflineSettingsViewModel
import kotlin.math.roundToInt

private val ScreenPadding = 16.dp
private val SectionSpacing = 24.dp
private val ItemSpacing = 8.dp
private val ButtonShape = RoundedCornerShape(12.dp)
private val ProgressSize = 20.dp
private const val BYTES_IN_MEGABYTE = 1024.0 * 1024.0

@Composable
fun OfflineSettingsScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val viewModel = rememberInstance<OfflineSettingsViewModel>()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.sent(OfflineSettingsAction.Resume)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.PrimaryBack)
    ) {
        AppToolBar(
            title = "Offline",
            showBackButton = true,
            onBackClick = { navController.popBackStack() }
        )

        CenteredContainer(maxWidth = rememberInterfaceMaxWidth() * 1.5f) {
            OfflineSettingsContent(state = state, onAction = viewModel::sent)
        }
    }

    state.errorMessage?.let { message ->
        ErrorMessageBox(
            message = message,
            onDismiss = { viewModel.sent(OfflineSettingsAction.DismissErrorMessage) }
        )
    }
}

@Composable
internal fun OfflineSettingsContent(
    state: OfflineSettingsState,
    onAction: (OfflineSettingsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var isClearRequested by remember { mutableStateOf(false) }
    val settings = state.settings
    val enabled = !state.isBusy

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing)
    ) {
        OptionSection(
            title = "Pinned playlists",
            options = OfflineSettings.PINNED_LIMITS,
            selected = settings.pinnedLimit,
            label = { it?.toString() ?: "All" },
            enabled = enabled,
            onSelect = { onAction(OfflineSettingsAction.SetPinnedLimit(it)) }
        )
        OptionSection(
            title = "Other playlists",
            options = OfflineSettings.OTHER_LIMITS,
            selected = settings.otherLimit,
            label = { it.toString() },
            enabled = enabled,
            onSelect = { onAction(OfflineSettingsAction.SetOtherLimit(it)) }
        )
        OptionSection(
            title = "Keep unused images and audio",
            options = OfflineSettings.MEDIA_DAYS,
            selected = settings.mediaDays,
            label = { daysTitle(it) },
            enabled = enabled,
            onSelect = { onAction(OfflineSettingsAction.SetMediaDays(it)) }
        )
        Text(
            text = "Playlists you open are saved on this device. The ones opened longest ago are removed first.",
            color = AppTheme.SecondaryText,
            fontSize = rememberLabelFontSize()
        )
        UsageSection(
            state = state,
            onSync = { onAction(OfflineSettingsAction.SyncNow) },
            onClear = { isClearRequested = true }
        )
    }

    if (isClearRequested) {
        ClearDialog(
            onConfirm = {
                isClearRequested = false
                onAction(OfflineSettingsAction.Clear)
            },
            onDismiss = { isClearRequested = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> OptionSection(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    enabled: Boolean,
    onSelect: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        SectionTitle(title)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(ItemSpacing)) {
            options.forEach { option ->
                OptionChip(
                    title = label(option),
                    isSelected = option == selected,
                    onClick = { onSelect(option) },
                    enabled = enabled
                )
            }
        }
    }
}

@Composable
private fun UsageSection(
    state: OfflineSettingsState,
    onSync: () -> Unit,
    onClear: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        SectionTitle("On this device")
        UsageRow(title = "Saved playlists", value = state.usage.playListCount.toString())
        UsageRow(title = "Images and audio", value = sizeTitle(state.usage.mediaBytes))
        UsageRow(title = "Unsent results", value = state.unsentCount.toString())
        Button(
            onClick = onSync,
            enabled = !state.isBusy,
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = AppTheme.PrimaryColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSyncing) {
                CircularProgressIndicator(color = AppTheme.PrimaryColor, modifier = Modifier.size(ProgressSize))
                return@Button
            }
            Text(text = "Sync now", fontSize = rememberFontSize(), fontWeight = FontWeight.SemiBold)
        }
        OutlinedButton(
            onClick = onClear,
            enabled = !state.isBusy,
            shape = ButtonShape,
            border = BorderStroke(width = 1.5.dp, color = AppTheme.PrimaryColor),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AppTheme.PrimaryColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Clear offline data", fontSize = rememberFontSize(), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun UsageRow(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = AppTheme.PrimaryText, fontSize = rememberFontSize())
        Text(text = value, color = AppTheme.SecondaryText, fontSize = rememberFontSize())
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

@Composable
private fun ClearDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "Clear", color = AppTheme.PrimaryColor, fontSize = rememberFontSize())
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = AppTheme.SecondaryText, fontSize = rememberFontSize())
            }
        },
        text = {
            Text(
                text = "Saved playlists, images and audio will be removed from this device.",
                color = AppTheme.PrimaryText,
                fontSize = rememberFontSize()
            )
        },
        containerColor = AppTheme.PrimaryBack
    )
}

private fun daysTitle(days: Int?): String = when (days) {
    null -> "Forever"
    1 -> "1 day"
    else -> "$days days"
}

/** Megabytes with one decimal, there is no common String.format. */
private fun sizeTitle(bytes: Long): String {
    val tenths = (bytes / BYTES_IN_MEGABYTE * 10).roundToInt()
    return "${tenths / 10}.${tenths % 10} MB"
}
