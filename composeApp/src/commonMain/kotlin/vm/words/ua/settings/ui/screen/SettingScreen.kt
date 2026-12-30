package vm.words.ua.settings.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.config.AppRemoteConfig
import vm.words.ua.core.platform.currentPlatform
import vm.words.ua.core.platform.isWeb
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.GridButtonItem
import vm.words.ua.core.ui.components.NavScaffold
import vm.words.ua.core.ui.components.SwipeListener
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIsWide
import vm.words.ua.main.ui.components.PhoneMaxCardHeight
import vm.words.ua.main.ui.components.QuickActionCard
import vm.words.ua.main.ui.components.WideMaxCardHeight
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController

@Composable
fun SettingScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val buttons = remember {
        listOfNotNull(
            GridButtonItem("History", icon = Icons.Outlined.Schedule) {
                navController.navigate(Screen.StatisticLearningHistory)
            },
            GridButtonItem("Theme", icon = Icons.Outlined.Palette) {
                navController.navigate(Screen.Theme)
            },
            GridButtonItem("Sound & Vibration", icon = Icons.Outlined.VolumeUp) {
                navController.navigate(Screen.SoundSettings)
            },
            GridButtonItem("Offline", icon = Icons.Outlined.CloudOff) {
                navController.navigate(Screen.OfflineSettings)
            }.takeUnless { currentPlatform().isWeb },
            GridButtonItem("Policy", icon = Icons.Outlined.PrivacyTip) {
                navController.navigate(Screen.Policy)
            }
        )
    }

    NavScaffold(
        currentRoute = Screen.Settings,
        onNavigate = { route -> navController.navigateAndClear(route) },
        modifier = modifier
    ) {
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isWide = rememberIsWide()
            val spec = settingsSpec(isWide, maxWidth)
            val columns = 2 // at most 2 columns
            val contentWidth = maxWidth.coerceAtMost(SettingsMaxContentWidth) - spec.sidePadding * 2
            val ratioHeight = (contentWidth - spec.gap * (columns - 1)) / columns / spec.cardRatio
            val cardMinHeight = ratioHeight.coerceAtMost(spec.maxCardHeight)

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = SettingsMaxContentWidth)
                        .fillMaxWidth()
                        .padding(horizontal = spec.sidePadding, vertical = spec.verticalPadding),
                    verticalArrangement = Arrangement.spacedBy(spec.gap)
                ) {
                    Text(
                        text = "Settings",
                        color = AppTheme.PrimaryText,
                        fontSize = rememberFontSize() * spec.titleScale,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    buttons.chunked(columns).forEach { row ->
                        Row(
                            modifier = Modifier.height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(spec.gap)
                        ) {
                            row.forEach { item ->
                                QuickActionCard(item, Modifier.weight(1f).fillMaxHeight(), cardMinHeight)
                            }
                            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    Text(
                        text = "Version " + AppRemoteConfig.currentVersion,
                        color = AppTheme.PrimaryDisable,
                        fontSize = rememberFontSize() * 0.5,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    SwipeListener(
        onSwipeRight = { navController.navigate(Screen.Home) },
        onSwipeLeft = { navController.navigate(Screen.PlayList) }
    )
}


/** Limits the width: two columns on a very wide screen would stretch into huge cards. */
private val SettingsMaxContentWidth = 760.dp
private val CompactMaxWidth = 800.dp

/** Layout values of the settings screen, chosen once by the screen size. */
private data class SettingsSpec(
    val gap: Dp,
    val sidePadding: Dp,
    val verticalPadding: Dp,
    val cardRatio: Float,
    val titleScale: Float,
    val maxCardHeight: Dp,
)

private val PhoneSpec = SettingsSpec(12.dp, 16.dp, 16.dp, 1.3f, 1.3f, PhoneMaxCardHeight)
private val WideSpec = SettingsSpec(16.dp, 24.dp, 24.dp, 1.9f, 1.5f, WideMaxCardHeight)

/** A landscape phone with the side panel: the screen is wide, but the content area is narrow and low. */
private val CompactSpec = SettingsSpec(8.dp, 16.dp, 8.dp, 3.4f, 1.5f, Dp.Infinity)

private fun settingsSpec(isWide: Boolean, areaWidth: Dp): SettingsSpec {
    if (!isWide) {
        return PhoneSpec
    }
    if (areaWidth < CompactMaxWidth) {
        return CompactSpec
    }
    return WideSpec
}
