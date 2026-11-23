package vm.words.ua.learning.ui.screans

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.ErrorMessageBox
import vm.words.ua.core.ui.components.SwipeListener
import vm.words.ua.core.utils.WideLayoutMinWidth
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.di.rememberInstance
import vm.words.ua.learning.domain.models.LearningPlanDetails
import vm.words.ua.learning.domain.models.enums.PlanStatus
import vm.words.ua.learning.ui.actions.LearningPlanAction
import vm.words.ua.learning.ui.components.*
import vm.words.ua.learning.ui.states.LearningPlanState
import vm.words.ua.learning.ui.vms.LearningPlanViewModel
import vm.words.ua.navigation.SimpleNavController

private val GapBetweenCards = 16.dp
private const val STREAK_GOAL_DAYS = 400
private val QuickWordCounts = listOf(1, 3, 5, 10)
private val SelectableLanguages = Language.entries.filter { it != Language.UNDEFINED }

/**
 * Экран плана обучения.
 * Нет плана: сразу форма создания. Есть план: просмотр, а кнопка Edit открывает ту же форму
 * с другими надписями. После сохранения показывается обновлённый план, а Home обновляется при возврате.
 */
@Composable
fun LearningPlanScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier,
) {
    val viewModel: LearningPlanViewModel = rememberInstance<LearningPlanViewModel>()
    val state by viewModel.state.collectAsState()

    val onBack: () -> Unit = {
        val current = viewModel.state.value
        // из формы редактирования возвращаемся к просмотру, из остальных случаев уходим с экрана
        if (current.detailsState != null && current.details != null) {
            viewModel.sent(LearningPlanAction.ClearDetailsState)
        } else {
            navController.popBackStack()
        }
    }
    SwipeListener(onSwipeRight = onBack)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wide = maxWidth >= WideLayoutMinWidth
        val contentWidth = maxWidth

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1100.dp)
                    .fillMaxWidth()
                    .padding(horizontal = if (wide) 24.dp else 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(GapBetweenCards)
            ) {
                val form = state.detailsState
                val details = state.details
                when {
                    state.isLoading -> {
                        PlanHeader("Learning plan", wide, onBack)
                        Box(Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AppTheme.PrimaryColor)
                        }
                    }

                    form != null -> PlanForm(
                        form = form,
                        isEdit = state.type == PlanStatus.EDIT,
                        isSaving = state.isSaving,
                        wide = wide,
                        onBack = onBack,
                        onAction = viewModel::sent
                    )

                    details != null -> {
                        PlanHeader(
                            title = "Learning plan",
                            wide = wide,
                            onBack = onBack,
                            onEdit = { viewModel.sent(LearningPlanAction.ModifyPlan) }
                        )
                        PlanView(details, wide, contentWidth)
                    }

                    else -> {
                        PlanHeader("Learning plan", wide, onBack)
                        TextButton(
                            onClick = { viewModel.sent(LearningPlanAction.ReFetchPlan) },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                "Couldn't load your plan. Tap to retry",
                                color = AppTheme.PrimaryColor,
                                fontSize = rememberFontSize() * 0.7f
                            )
                        }
                    }
                }
            }
        }

        state.errorMessage?.let { ErrorMessageBox(it) }
    }
}

@Composable
private fun PlanHeader(
    title: String,
    wide: Boolean,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null
) {
    Box(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        PlanRoundButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterStart),
            size = 48.dp
        )
        Text(
            text = title,
            color = AppTheme.PrimaryText,
            fontSize = rememberFontSize() * 1.2f,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        if (onEdit != null) {
            if (wide) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clip(CircleShape)
                        .border(1.5.dp, AppTheme.PrimaryColor, CircleShape)
                        .clickable(onClick = onEdit)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Edit, null, tint = AppTheme.PrimaryColor, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Edit",
                        color = AppTheme.PrimaryColor,
                        fontSize = rememberFontSize() * 0.7f,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                PlanRoundButton(
                    icon = Icons.Filled.Edit,
                    contentDescription = "Edit plan",
                    onClick = onEdit,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    size = 48.dp
                )
            }
        }
    }
}

// ───────────────────────────── Просмотр ─────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanView(details: LearningPlanDetails, wide: Boolean, contentWidth: Dp) {
    val plan = details.plan
    val progress = details.progress
    val perDay = plan.wordsPerDay
    val done = progress.learnedToday
    val completed = details.completedToday || done >= perDay
    val accent = if (completed) AppTheme.PrimaryGreen else AppTheme.PrimaryColor
    val textSize = rememberFontSize()

    val goalCard: @Composable (Modifier) -> Unit = { m ->
        PlanSurface(m) {
            PlanCardTitle(Icons.Filled.TrackChanges, "Today's goal")
            Spacer(Modifier.height(12.dp))
            PlanGoalRing(
                done = done,
                total = perDay,
                accent = accent,
                ringSize = if (wide) 220.dp else 200.dp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Repeat $perDay new words per day",
                color = AppTheme.SecondaryText,
                fontSize = textSize * 0.65f,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (completed) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (completed) "Completed today" else "Not completed today",
                    color = AppTheme.PrimaryText,
                    fontSize = textSize * 0.65f,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    val languagesCard: @Composable (Modifier) -> Unit = { m ->
        PlanSurface(m) {
            PlanCardTitle(Icons.Filled.Public, "Languages")
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlanPill(plan.nativeLang.titleCase, PillStyle.OUTLINED)
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = AppTheme.PrimaryColor,
                    modifier = Modifier.padding(horizontal = 10.dp).size(20.dp)
                )
                PlanPill(plan.learningLang.titleCase, PillStyle.FILLED)
            }
            Spacer(Modifier.height(20.dp))
            PlanCardTitle(Icons.Filled.Layers, "Word levels")
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                plan.cefrs.sorted().forEach { PlanPill(it.name, PillStyle.TINTED) }
            }
        }
    }

    val streakCard: @Composable (Modifier) -> Unit = { m ->
        PlanSurface(m) {
            PlanCardTitle(Icons.Filled.LocalFireDepartment, "Day streak")
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = details.dayStreak.toString(),
                    color = AppTheme.PrimaryText,
                    fontSize = textSize * 1.8f,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "  of $STREAK_GOAL_DAYS days",
                    color = AppTheme.SecondaryText,
                    fontSize = textSize * 0.7f,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(AppTheme.PrimaryColor.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((details.dayStreak.toFloat() / STREAK_GOAL_DAYS).coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(AppTheme.PrimaryColor)
                )
            }
        }
    }

    if (wide) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(GapBetweenCards)
        ) {
            goalCard(Modifier.weight(1f).fillMaxHeight())
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(GapBetweenCards)
            ) {
                languagesCard(Modifier.fillMaxWidth())
                streakCard(Modifier.fillMaxWidth().weight(1f))
            }
        }
    } else {
        goalCard(Modifier.fillMaxWidth())
        streakCard(Modifier.fillMaxWidth())
        languagesCard(Modifier.fillMaxWidth())
    }

    Text(
        text = "Progress",
        color = AppTheme.PrimaryText,
        fontSize = textSize * 0.8f,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 4.dp)
    )

    val tiles = listOf(
        Triple(Icons.Filled.Add, progress.createdTodayByPlan, "Added today"),
        Triple(Icons.Filled.Description, progress.createdTotal, "Added in total"),
        Triple(Icons.Filled.TrackChanges, progress.createdTotalByPlan, "Added by plan"),
        Triple(Icons.Filled.Repeat, progress.repeatedTotal, "Repeated in total"),
        Triple(Icons.Filled.Repeat, progress.repeatedTotalByPlan, "Repeated by plan"),
    )
    val tileColumns = when {
        contentWidth >= 900.dp -> 5
        wide -> 3
        else -> 2
    }
    PlanGrid(
        items = tiles,
        columns = tileColumns,
        gap = 12.dp,
        stretchLast = tileColumns == 2
    ) { (icon, value, label), m ->
        PlanStatTile(icon = icon, value = value.toString(), label = label, modifier = m)
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.CalendarToday, null, tint = AppTheme.SecondaryText, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Created ${plan.createdAt.toPlanDate()} · Updated ${(plan.updatedAt ?: plan.createdAt).toPlanDate()}",
            color = AppTheme.SecondaryText,
            fontSize = textSize * 0.55f
        )
    }
}

// ───────────────────── Создание и редактирование ─────────────────────

@Composable
private fun PlanForm(
    form: LearningPlanState.DetailsState,
    isEdit: Boolean,
    isSaving: Boolean,
    wide: Boolean,
    onBack: () -> Unit,
    onAction: (LearningPlanAction) -> Unit
) {
    val textSize = rememberFontSize()

    PlanHeader(if (isEdit) "Edit plan" else "Create plan", wide, onBack)

    val wordsCard: @Composable (Modifier) -> Unit = { m ->
        PlanSurface(m) {
            PlanCardTitle(Icons.Filled.TrackChanges, "Words per day")
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlanRoundButton(
                    icon = Icons.Filled.Remove,
                    contentDescription = "Decrease",
                    onClick = { onAction(LearningPlanAction.DecreaseWordsPerDay) },
                    size = 52.dp,
                    enabled = form.wordsPerDay > 1
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = form.wordsPerDay.toString(),
                        color = AppTheme.PrimaryText,
                        fontSize = textSize * 2.2f,
                        fontWeight = FontWeight.Bold
                    )
                    Text("words", color = AppTheme.SecondaryText, fontSize = textSize * 0.6f)
                }
                PlanRoundButton(
                    icon = Icons.Filled.Add,
                    contentDescription = "Increase",
                    onClick = { onAction(LearningPlanAction.IncreaseWordsPerDay) },
                    size = 52.dp,
                    enabled = form.wordsPerDay < 100
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                QuickWordCounts.forEach { count ->
                    PlanPill(
                        text = count.toString(),
                        style = if (form.wordsPerDay == count) PillStyle.FILLED else PillStyle.OUTLINED,
                        onClick = { onAction(LearningPlanAction.SetWordsPerDay(count)) }
                    )
                }
            }
        }
    }

    val languagesCard: @Composable (Modifier) -> Unit = { m ->
        PlanSurface(m) {
            PlanCardTitle(Icons.Filled.Public, "Languages")
            Spacer(Modifier.height(12.dp))
            val native: @Composable (Modifier) -> Unit = { dm ->
                PlanDropdown(
                    label = "I speak",
                    value = form.nativeLang,
                    items = SelectableLanguages,
                    toLabel = { it.titleCase },
                    onSelect = { onAction(LearningPlanAction.UpdateNativeLang(it)) },
                    modifier = dm
                )
            }
            val learning: @Composable (Modifier) -> Unit = { dm ->
                PlanDropdown(
                    label = "I want to learn",
                    value = form.learningLang,
                    items = SelectableLanguages,
                    toLabel = { it.titleCase },
                    onSelect = { onAction(LearningPlanAction.UpdateLearningLang(it)) },
                    modifier = dm
                )
            }
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    native(Modifier.weight(1f))
                    learning(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    native(Modifier.fillMaxWidth())
                    learning(Modifier.fillMaxWidth())
                }
            }
        }
    }

    if (wide) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(GapBetweenCards)
        ) {
            wordsCard(Modifier.weight(1f).fillMaxHeight())
            languagesCard(Modifier.weight(1f).fillMaxHeight())
        }
    } else {
        wordsCard(Modifier.fillMaxWidth())
        languagesCard(Modifier.fillMaxWidth())
    }

    PlanSurface(Modifier.fillMaxWidth()) {
        PlanCardTitle(Icons.Filled.Layers, "Word levels")
        Spacer(Modifier.height(12.dp))
        PlanGrid(items = CEFR.entries.toList(), columns = if (wide) 3 else 2, gap = 12.dp) { cefr, m ->
            PlanLevelTile(
                cefr = cefr,
                selected = cefr in form.cefrs,
                onClick = { onAction(LearningPlanAction.ToggleCefr(cefr)) },
                modifier = m
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (wide) Arrangement.End else Arrangement.Center
    ) {
        Button(
            onClick = { onAction(LearningPlanAction.SubmitPlan) },
            enabled = !isSaving,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppTheme.PrimaryColor,
                contentColor = AppTheme.PrimaryBack,
                disabledContainerColor = AppTheme.PrimaryColor.copy(alpha = 0.5f),
                disabledContentColor = AppTheme.PrimaryBack
            ),
            modifier = (if (wide) Modifier.widthIn(min = 280.dp) else Modifier.fillMaxWidth()).height(56.dp)
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    color = AppTheme.PrimaryBack,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Icon(if (isEdit) Icons.Filled.Check else Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (isEdit) "Save changes" else "Create plan",
                    fontSize = textSize * 0.8f,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
