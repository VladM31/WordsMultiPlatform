package vm.words.ua.main.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import vm.words.ua.core.ui.components.NavScaffold
import vm.words.ua.core.ui.components.SwipeListener
import vm.words.ua.di.rememberInstance
import vm.words.ua.main.ui.actions.HomeAction
import vm.words.ua.main.ui.components.*
import vm.words.ua.main.ui.hints.HomeScreenHintStep
import vm.words.ua.main.ui.hints.createHomeScreenHintController
import vm.words.ua.main.ui.vms.HomeViewModel
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.utils.hints.ui.components.SimpleHintHost
import vm.words.ua.utils.net.hasInternet

private fun greetingText(hour: Int, firstName: String): String {
    val hello = when (hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
    if (firstName.isBlank()) {
        return hello
    }
    return "$hello, $firstName"
}

@Composable
fun HomeScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val viewModel = rememberInstance<HomeViewModel>()
    val state by viewModel.state.collectAsState()
    // back from the plan screen: pick up the created or changed plan
    LaunchedEffect(viewModel) { viewModel.sent(HomeAction.Resume) }
    val hintController = createHomeScreenHintController()
    val isOnline = hasInternet()

    val buttons = rememberHomeButtons(isOnline, hintController, navController)
    val now = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) }
    val dateLabel = remember(now) {
        "${now.dayOfWeek.name} · ${now.month.name.take(3)} ${now.dayOfMonth}"
    }
    val greeting = remember(now, state.firstName) {
        greetingText(now.hour, state.firstName)
    }

    SimpleHintHost(
        stepNumber = hintController.stepNumber,
        totalSteps = hintController.totalSteps,
        onNext = hintController.doNext,
        onBack = hintController.doBack,
        onClose = hintController.doClose,
    ) {
        NavScaffold(
            currentRoute = Screen.Home,
            onNavigate = { route -> navController.navigateAndClear(route) },
            modifier = modifier,
            playListHintStep = HomeScreenHintStep.PLAY_LIST_BUTTON,
            homeHintStep = HomeScreenHintStep.HOME_BUTTON,
            settingHintStep = HomeScreenHintStep.SETTINGS_BUTTON,
            currentHintStep = hintController.currentStep
        ) {
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                // maxWidth is the content area without the side navigation
                val layout = rememberHomeLayoutSpec(maxWidth)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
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
                            onProfileClick = { navController.navigate(Screen.Profile) },
                            onLogoutClick = { viewModel.sent(HomeAction.Logout) }
                        )

                        HomePlanSection(
                            state = state,
                            isWide = layout.isWide,
                            compactStats = layout.compactStats,
                            onOpenPlan = { navController.navigate(Screen.LeaningPlan) },
                            onFindWords = { filter ->
                                navController.navigate(Screen.WordList, filter)
                            },
                            onFindPlaylists = { filter ->
                                navController.navigate(Screen.ExplorePlayLists, filter)
                            },
                            onRetry = { viewModel.sent(HomeAction.Refresh) }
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
            }
        }
    }
    if (state.isLoggingOut) {
        LogoutProgressDialog()
    }
    state.unsentResults?.let { count ->
        UnsentResultsDialog(
            count = count,
            onConfirm = { viewModel.sent(HomeAction.ConfirmLogout) },
            onDismiss = { viewModel.sent(HomeAction.CancelLogout) }
        )
    }
    SwipeListener(
        onSwipeRight = { navController.navigate(Screen.PlayList) },
        onSwipeLeft = { navController.navigate(Screen.Settings) }
    )
}
