package vm.words.ua.settings.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kodein.di.instance
import vm.words.ua.core.config.AppRemoteConfig
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.GridButtonItem
import vm.words.ua.core.ui.components.NavScaffold
import vm.words.ua.core.ui.components.SwipeListener
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIsWide
import vm.words.ua.di.DiContainer
import vm.words.ua.main.ui.components.QuickActionCard
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController

@Composable
fun SettingScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val userCacheManager: UserCacheManager by DiContainer.di.instance()

    val buttons = remember {
        listOf(
            GridButtonItem("History", icon = Icons.Outlined.Schedule) {
                navController.navigate(Screen.StatisticLearningHistory)
            },
            GridButtonItem("Theme", icon = Icons.Outlined.Palette) {
                navController.navigate(Screen.Theme)
            },
            GridButtonItem("Policy", icon = Icons.Outlined.PrivacyTip) {
                navController.navigate(Screen.Policy)
            },
            GridButtonItem("Log Out", icon = Icons.AutoMirrored.Filled.ExitToApp) {
                userCacheManager.clear()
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
            val columns = 2 // максимум 2 колонки
            // телефон в альбомной с боковой панелью: экран «широкий», но область контента узкая и низкая
            val compact = isWide && maxWidth < 800.dp
            val gap = if (compact) 8.dp else if (isWide) 16.dp else 12.dp
            val sidePadding = if (compact) 16.dp else if (isWide) 24.dp else 16.dp
            val ratio = if (compact) 3.4f else if (isWide) 1.9f else 1.3f
            val contentWidth = maxWidth.coerceAtMost(SettingsMaxContentWidth) - sidePadding * 2
            val cardMinHeight = (contentWidth - gap * (columns - 1)) / columns / ratio

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = SettingsMaxContentWidth)
                        .fillMaxWidth()
                        .padding(
                            horizontal = sidePadding,
                            vertical = if (compact) 8.dp else if (isWide) 24.dp else 16.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    Text(
                        text = "Settings",
                        color = AppTheme.PrimaryText,
                        fontSize = rememberFontSize() * (if (isWide) 1.5f else 1.3f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    buttons.chunked(columns).forEach { row ->
                        Row(
                            modifier = Modifier.height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(gap)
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


/** Две колонки на очень широком экране растягивались в огромные карточки — ограничиваем ширину. */
private val SettingsMaxContentWidth = 760.dp
