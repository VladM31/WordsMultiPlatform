package vm.words.ua.settings.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.AppToolBar
import vm.words.ua.core.utils.isDesktopWidth
import vm.words.ua.core.utils.isWideWidth
import vm.words.ua.di.rememberInstance
import vm.words.ua.media.domain.managers.HapticFeedbackManager
import vm.words.ua.media.domain.models.enums.HapticEvent
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.settings.domain.models.OfflineSettings
import vm.words.ua.settings.ui.actions.OfflineSettingsAction
import vm.words.ua.settings.ui.components.offline.OfflineCard
import vm.words.ua.settings.ui.components.offline.OfflineDialog
import vm.words.ua.settings.ui.components.offline.OfflineDivider
import vm.words.ua.settings.ui.components.offline.OfflineFilledButton
import vm.words.ua.settings.ui.components.offline.OfflineOutlinedButton
import vm.words.ua.settings.ui.components.offline.OfflineSettingRow
import vm.words.ua.settings.ui.components.offline.OfflineStyle
import vm.words.ua.settings.ui.states.OfflineSettingsState
import vm.words.ua.settings.ui.vm.OfflineSettingsViewModel
import kotlin.math.roundToInt

private val ContentMaxWidth = 1200.dp
private val SideColumnWidth = 400.dp
private val UsageRowPadding = 13.dp
private val PhoneMargin = 20.dp
private val TabletMargin = 32.dp
private val DesktopMargin = 40.dp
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
            .background(AppTheme.PrimaryBack),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppToolBar(
            title = "Offline",
            showBackButton = true,
            onBackClick = { navController.popBackStack() },
            maxContentWidth = ContentMaxWidth + DesktopMargin * 2
        )

        OfflineSettingsContent(state = state, onAction = viewModel::sent)
    }

    state.errorMessage?.let { error ->
        val hapticFeedbackManager = rememberInstance<HapticFeedbackManager>()
        LaunchedEffect(error.id) { hapticFeedbackManager.perform(HapticEvent.UI_ERROR) }
        ErrorDialog(
            message = error.message,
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

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val margin = screenMargin(maxWidth)
        val isDesktop = isDesktopWidth(maxWidth)
        val isWide = isWideWidth(maxWidth)

        val settings: @Composable (Modifier) -> Unit = { cardModifier ->
            SettingsCard(state = state, isWide = isWide, onAction = onAction, modifier = cardModifier)
        }
        val device: @Composable (Modifier) -> Unit = { cardModifier ->
            DeviceCard(state = state, modifier = cardModifier)
        }
        val actions: @Composable (Modifier) -> Unit = { actionsModifier ->
            Actions(
                state = state,
                onSync = { onAction(OfflineSettingsAction.SyncNow) },
                onClear = { isClearRequested = true },
                modifier = actionsModifier
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            val contentModifier = Modifier
                .padding(horizontal = margin, vertical = OfflineStyle.SmallSpacing)
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
            when {
                isDesktop -> DesktopLayout(settings, device, actions, contentModifier)
                isWide -> TabletLayout(settings, device, actions, contentModifier)
                else -> PhoneLayout(settings, device, actions, contentModifier)
            }
        }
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

private fun screenMargin(maxWidth: Dp): Dp = when {
    isDesktopWidth(maxWidth) -> DesktopMargin
    isWideWidth(maxWidth) -> TabletMargin
    else -> PhoneMargin
}

@Composable
private fun PhoneLayout(
    settings: @Composable (Modifier) -> Unit,
    device: @Composable (Modifier) -> Unit,
    actions: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(OfflineStyle.Spacing)) {
        settings(Modifier)
        device(Modifier)
        actions(Modifier)
    }
}

@Composable
private fun TabletLayout(
    settings: @Composable (Modifier) -> Unit,
    device: @Composable (Modifier) -> Unit,
    actions: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(OfflineStyle.Spacing)) {
        settings(Modifier)
        Row(horizontalArrangement = Arrangement.spacedBy(OfflineStyle.Spacing)) {
            device(Modifier.weight(1f))
            actions(Modifier.weight(1f).padding(top = OfflineStyle.SmallSpacing / 2))
        }
    }
}

@Composable
private fun DesktopLayout(
    settings: @Composable (Modifier) -> Unit,
    device: @Composable (Modifier) -> Unit,
    actions: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(OfflineStyle.Spacing)) {
        settings(Modifier.weight(1f))
        Column(
            modifier = Modifier.width(SideColumnWidth),
            verticalArrangement = Arrangement.spacedBy(OfflineStyle.Spacing)
        ) {
            device(Modifier)
            actions(Modifier)
        }
    }
}

@Composable
private fun SettingsCard(
    state: OfflineSettingsState,
    isWide: Boolean,
    onAction: (OfflineSettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = state.settings
    val enabled = !state.isBusy

    OfflineCard(title = "Settings", modifier = modifier) {
        OfflineSettingRow(
            title = "Pinned playlists",
            hint = "How many pinned playlists to keep",
            options = OfflineSettings.PINNED_LIMITS,
            selected = settings.pinnedLimit,
            label = { it?.toString() ?: "All" },
            enabled = enabled,
            isWide = isWide,
            onSelect = { onAction(OfflineSettingsAction.SetPinnedLimit(it)) }
        )
        OfflineDivider()
        OfflineSettingRow(
            title = "Other playlists",
            hint = "How many other playlists to keep",
            options = OfflineSettings.OTHER_LIMITS,
            selected = settings.otherLimit,
            label = { it.toString() },
            enabled = enabled,
            isWide = isWide,
            onSelect = { onAction(OfflineSettingsAction.SetOtherLimit(it)) }
        )
        OfflineDivider()
        OfflineSettingRow(
            title = "Keep unused images and audio",
            hint = "How long to keep files that are not in saved playlists, counted from last use",
            options = OfflineSettings.MEDIA_DAYS,
            selected = settings.mediaDays,
            label = { daysTitle(it) },
            enabled = enabled,
            isWide = isWide,
            onSelect = { onAction(OfflineSettingsAction.SetMediaDays(it)) }
        )
        OfflineDivider()
        Row(
            modifier = Modifier.padding(top = OfflineStyle.CardPadding),
            horizontalArrangement = Arrangement.spacedBy(OfflineStyle.SmallSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = AppTheme.PrimaryColor,
                modifier = Modifier.size(OfflineStyle.IconSize)
            )
            Text(
                text = "Opened playlists are saved on this device. " +
                    "The ones opened longest ago are removed first.",
                color = AppTheme.SecondaryText,
                fontSize = OfflineStyle.HintFontSize
            )
        }
    }
}

@Composable
private fun DeviceCard(state: OfflineSettingsState, modifier: Modifier = Modifier) {
    OfflineCard(title = "On this device", modifier = modifier) {
        UsageRow(title = "Saved playlists", value = state.usage.playListCount.toString())
        OfflineDivider()
        UsageRow(title = "Images and audio", value = sizeTitle(state.usage.mediaBytes))
        OfflineDivider()
        UsageRow(title = "Unsent results", value = state.unsentCount.toString())
    }
}

@Composable
private fun UsageRow(title: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = UsageRowPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = AppTheme.SecondaryText, fontSize = OfflineStyle.ControlFontSize)
        Text(
            text = value,
            color = AppTheme.PrimaryText,
            fontSize = OfflineStyle.ValueFontSize,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun Actions(
    state: OfflineSettingsState,
    onSync: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(OfflineStyle.SmallSpacing)) {
        OfflineFilledButton(
            text = "Sync now",
            icon = Icons.Outlined.Sync,
            onClick = onSync,
            enabled = !state.isBusy,
            isLoading = state.isSyncing
        )
        OfflineOutlinedButton(
            text = "Clear offline data",
            icon = Icons.Outlined.Delete,
            color = AppTheme.PrimaryRed,
            onClick = onClear,
            enabled = !state.isBusy,
            isLoading = state.isClearing
        )
    }
}

@Composable
private fun ClearDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    OfflineDialog(
        message = "Saved playlists, images and audio will be removed from this device.",
        onDismiss = onDismiss
    ) {
        OfflineOutlinedButton(text = "Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
        OfflineFilledButton(
            text = "Clear",
            onClick = onConfirm,
            color = AppTheme.PrimaryRed,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ErrorDialog(message: String, onDismiss: () -> Unit) {
    OfflineDialog(message = message, onDismiss = onDismiss) {
        OfflineFilledButton(text = "OK", onClick = onDismiss, modifier = Modifier.weight(1f))
    }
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
