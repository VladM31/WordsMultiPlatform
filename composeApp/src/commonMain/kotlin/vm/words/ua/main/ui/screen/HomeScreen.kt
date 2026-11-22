package vm.words.ua.main.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.BottomNavBar
import vm.words.ua.core.ui.components.SideNavBar
import vm.words.ua.core.ui.components.SwipeListener
import vm.words.ua.di.rememberInstance
import vm.words.ua.main.ui.components.*
import vm.words.ua.main.ui.hints.HomeScreenHintStep
import vm.words.ua.main.ui.hints.createHomeScreenHintController
import vm.words.ua.main.ui.vms.HomeViewModel
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.utils.hints.ui.components.SimpleHintHost
import vm.words.ua.utils.net.hasInternet

@Composable
fun HomeScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val viewModel = rememberInstance<HomeViewModel>()
    val state by viewModel.state.collectAsState()
    val hintController = createHomeScreenHintController()
    val isOnline = hasInternet()

    val buttons = rememberHomeButtons(isOnline, hintController, navController)
    val now = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) }
    val dateLabel = remember(now) {
        "${now.dayOfWeek.name} · ${now.month.name.take(3)} ${now.dayOfMonth}"
    }
    val greeting = remember(now, state.firstName) {
        val hello = when (now.hour) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
        if (state.firstName.isBlank()) hello else "$hello, ${state.firstName}"
    }

    SimpleHintHost(
        onNext = hintController.doNext,
    ) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(AppTheme.PrimaryBack)
        ) {
            val layout = rememberHomeLayoutSpec(maxWidth)
            val navigate: (Screen) -> Unit = { route -> navController.navigateAndClear(route) }

            Row(modifier = Modifier.fillMaxSize()) {
                if (layout.isDesktop) {
                    SideNavBar(
                        currentRoute = Screen.Home,
                        playListHintStep = HomeScreenHintStep.PLAY_LIST_BUTTON,
                        homeHintStep = HomeScreenHintStep.HOME_BUTTON,
                        settingHintStep = HomeScreenHintStep.SETTINGS_BUTTON,
                        currentHintStep = hintController.currentStep,
                        onNavigate = navigate
                    )
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = HomeMaxContentWidth)
                                .fillMaxWidth()
                                .padding(horizontal = layout.sidePadding, vertical = layout.verticalPadding),
                            verticalArrangement = Arrangement.spacedBy(layout.sectionSpacing)
                        ) {
                            HomeHeader(
                                dateLabel = dateLabel,
                                greeting = greeting,
                                initials = state.initials,
                                isWide = layout.isWide,
                                onAvatarClick = { navController.navigate(Screen.Profile) }
                            )

                            HomePlanSection(
                                state = state,
                                isWide = layout.isWide,
                                onOpenPlan = { navController.navigate(Screen.LeaningPlan) },
                                onFindPlaylists = { filter ->
                                    navController.navigate(Screen.ExplorePlayLists, filter)
                                },
                                onRetry = { viewModel.refresh() }
                            )

                            HomeQuickActions(
                                buttons = buttons,
                                columns = layout.columns,
                                gap = layout.gap,
                                cardMinHeight = layout.cardMinHeight,
                                spacing = layout.sectionSpacing
                            )
                        }
                    }

                    if (!layout.isDesktop) {
                        BottomNavBar(
                            currentRoute = Screen.Home,
                            playListHintStep = HomeScreenHintStep.PLAY_LIST_BUTTON,
                            homeHintStep = HomeScreenHintStep.HOME_BUTTON,
                            settingHintStep = HomeScreenHintStep.SETTINGS_BUTTON,
                            currentHintStep = hintController.currentStep,
                            onNavigate = navigate
                        )
                    }
                }
            }
        }
    }
    SwipeListener(
        onSwipeRight = { navController.navigate(Screen.PlayList) },
        onSwipeLeft = { navController.navigate(Screen.Settings) }
    )
}
