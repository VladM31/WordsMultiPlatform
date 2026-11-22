package vm.words.ua.main.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.BottomNavBar
import vm.words.ua.core.ui.components.GridButtonItem
import vm.words.ua.core.ui.components.SideNavBar
import vm.words.ua.core.ui.components.SwipeListener
import vm.words.ua.core.utils.getScaleFactor
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIsDesktop
import vm.words.ua.core.utils.rememberIsWide
import vm.words.ua.di.rememberInstance
import vm.words.ua.main.ui.components.CreatePlanCard
import vm.words.ua.main.ui.components.HomeHeader
import vm.words.ua.main.ui.components.PlanCard
import vm.words.ua.main.ui.components.QuickActionCard
import vm.words.ua.main.ui.hints.HomeScreenHintController
import vm.words.ua.main.ui.hints.HomeScreenHintStep
import vm.words.ua.main.ui.hints.createHomeScreenHintController
import vm.words.ua.main.ui.vms.HomeViewModel
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.Screen.WordList
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.playlist.domain.models.enums.PublicPlaylistSortField
import vm.words.ua.playlist.domain.models.filters.PublicPlayListCountFilter
import vm.words.ua.utils.hints.ui.components.SimpleHintHost
import vm.words.ua.utils.hints.ui.utils.viewHint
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

    val buttons = rememberButtons(isOnline, hintController, navController)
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
            // Классы ширины: телефон < 600dp, планшет < 960dp, десктоп (боковая панель) >= 960dp
            val isDesktop = rememberIsDesktop()
            val isWide = rememberIsWide()
            val columns = if (isWide) 3 else 2
            val gap = if (isWide) 16.dp else 12.dp
            val cardRatio = when {
                isDesktop -> 1.7f
                isWide -> 1.5f
                else -> 1.3f
            }
            val sidePadding = when {
                isDesktop -> 32.dp
                isWide -> 24.dp
                else -> 16.dp
            }

            // Минимальная высота карточки по соотношению сторон; при длинном названии карточка растёт
            val contentWidth =
                (if (isDesktop) maxWidth - (241 * getScaleFactor(maxWidth)).dp else maxWidth).coerceAtMost(1200.dp) - sidePadding * 2
            val cardMinHeight = (contentWidth - gap * (columns - 1)) / columns / cardRatio

            val navigate: (Screen) -> Unit = { route -> navController.navigateAndClear(route) }

            Row(modifier = Modifier.fillMaxSize()) {
                if (isDesktop) {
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
                                .widthIn(max = 1200.dp)
                                .fillMaxWidth()
                                .padding(horizontal = sidePadding, vertical = if (isWide) 24.dp else 16.dp),
                            verticalArrangement = Arrangement.spacedBy(if (isWide) 24.dp else 16.dp)
                        ) {
                            HomeHeader(
                                dateLabel = dateLabel,
                                greeting = greeting,
                                initials = state.initials,
                                isWide = isWide,
                                onAvatarClick = { navController.navigate(Screen.Profile) }
                            )

                            val details = state.planDetails
                            when {
                                state.isLoading && details == null -> Box(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = AppTheme.PrimaryColor)
                                }

                                details != null -> PlanCard(
                                    details = details,
                                    isWide = isWide,
                                    onOpenPlan = { navController.navigate(Screen.LeaningPlan) },
                                    onFindPlaylists = {
                                        navController.navigate(
                                            Screen.ExplorePlayLists,
                                            PublicPlayListCountFilter(
                                                cefrs = details.plan.cefrs.takeIf { it.isNotEmpty() },
                                                language = details.plan.learningLang,
                                                translateLanguage = details.plan.nativeLang,
                                                sortField = PublicPlaylistSortField.CEFR,
                                                asc = true
                                            )
                                        )
                                    }
                                )

                                state.errorMessage != null -> TextButton(onClick = { viewModel.refresh() }) {
                                    Text(
                                        "Couldn't load your plan. Tap to retry",
                                        color = AppTheme.PrimaryColor,
                                        fontSize = rememberFontSize()
                                    )
                                }

                                else -> CreatePlanCard(
                                    isWide = isWide,
                                    onCreate = { navController.navigate(Screen.LeaningPlan) }
                                )
                            }

                            val quickFontSize = rememberFontSize() * if (isWide) 1.1f else 0.7f

                            Text(
                                text = "Quick actions",
                                color = AppTheme.PrimaryText,
                                fontSize = quickFontSize,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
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
                            }
                        }
                    }

                    if (!isDesktop) {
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

@Composable
private fun rememberButtons(
    isOnline: Boolean,
    hintController: HomeScreenHintController,
    navController: SimpleNavController
): List<GridButtonItem> = remember(isOnline, hintController.currentStep) {
    listOf(
        GridButtonItem(
            text = "Fast start",
            isAvailable = isOnline,
            icon = Icons.Filled.RocketLaunch,
            modifier = Modifier.viewHint(
                step = HomeScreenHintStep.FAST_START_BUTTON,
                current = hintController.currentStep
            )
        ) { navController.navigate(Screen.FastStart) },
        GridButtonItem(
            text = "Words",
            isAvailable = isOnline,
            icon = Icons.AutoMirrored.Filled.MenuBook,
            modifier = Modifier.viewHint(
                step = HomeScreenHintStep.WORDS_BUTTON,
                current = hintController.currentStep
            )
        ) { navController.navigate(WordList) },
        GridButtonItem(
            text = "My Words",
            isAvailable = isOnline,
            icon = Icons.Outlined.Star,
            modifier = Modifier.viewHint(
                step = HomeScreenHintStep.MY_WORDS_BUTTON,
                current = hintController.currentStep
            )
        ) { navController.navigate(Screen.UserWords) },
        GridButtonItem(
            text = "Add Word",
            isAvailable = isOnline,
            icon = Icons.Filled.Add,
            modifier = Modifier.viewHint(
                step = HomeScreenHintStep.ADD_WORD_BUTTON,
                current = hintController.currentStep
            )
        ) { navController.navigate(Screen.DefaultAddWord) },

        GridButtonItem(
            text = "Instruction",
            isAvailable = isOnline,
            icon = Icons.Filled.Info,
            modifier = Modifier.viewHint(
                step = HomeScreenHintStep.INSTRUCTION_BUTTON,
                current = hintController.currentStep
            )
        ) {
            navController.navigate(Screen.Instruction)
        },
        GridButtonItem(
            text = "Explore Playlists",
            isAvailable = isOnline,
            icon = Icons.Filled.Explore,
            modifier = Modifier.viewHint(
                step = HomeScreenHintStep.EXPLORE_PLAYLISTS_BUTTON,
                current = hintController.currentStep
            )
        ) { navController.navigate(Screen.ExplorePlayLists) },

        )
}
