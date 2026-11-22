package vm.words.ua.main.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.GridButtonItem
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.learning.domain.models.LearningPlanDetails

private val CardShape = RoundedCornerShape(16.dp)
private val BigCardShape = RoundedCornerShape(24.dp)

@Composable
fun HomeHeader(
    dateLabel: String,
    greeting: String,
    initials: String,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false
) {
    val greetingFontSize = rememberFontSize() * (if (isWide) 1.5f else 1.3f);

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dateLabel,
                color = AppTheme.PrimaryColor,
                fontSize = rememberLabelFontSize(),
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = greeting,
                color = AppTheme.PrimaryText,
                fontSize = greetingFontSize,
                lineHeight = greetingFontSize * 1.1,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(rememberIconSize() * (if (isWide) 1.5f else 1.25f))
                .clip(CircleShape)
                .background(AppTheme.PrimaryColor)
                .clickable(onClick = onAvatarClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = AppTheme.PrimaryBack,
                fontSize = rememberFontSize() * 0.75f,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StatCard(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(rememberIconSize() * 1.6f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(rememberIconSize()))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    color = AppTheme.PrimaryText,
                    fontSize = rememberFontSize() * 1.2f,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = label.uppercase(),
                    color = AppTheme.SecondaryText,
                    fontSize = rememberLabelFontSize() * 0.85f,
                    letterSpacing = 1.sp,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Карточка плана: языки, уровни, статистика и прогресс за сегодня.
 * На широких экранах слева сводка и статистика, справа карточка TODAY.
 */
@Composable
fun PlanCard(
    details: LearningPlanDetails,
    onOpenPlan: () -> Unit,
    onFindPlaylists: () -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false
) {
    if (isWide) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PlanSummary(details, onOpenPlan)
                PlanStats(details)
            }
            Box(modifier = Modifier.weight(1f)) {
                TodayCard(details, onFindPlaylists)
            }
        }
    } else {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PlanSummary(details, onOpenPlan)
            PlanStats(details)
            TodayCard(details, onFindPlaylists)
        }
    }
}

@Composable
private fun PlanSummary(details: LearningPlanDetails, onOpenPlan: () -> Unit) {
    val plan = details.plan
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .clickable(onClick = onOpenPlan),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${plan.nativeLang.titleCase} → ${plan.learningLang.titleCase}",
            color = AppTheme.PrimaryText,
            fontSize = rememberFontSize(),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        plan.cefrs.sorted().forEach { cefr ->
            Text(
                text = cefr.name,
                color = AppTheme.PrimaryColor,
                fontSize = rememberLabelFontSize(),
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AppTheme.PrimaryColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = "Plan details",
            tint = AppTheme.SecondaryText
        )
    }
}

@Composable
private fun PlanStats(details: LearningPlanDetails) {
    val progress = details.progress
    val perDay = details.plan.wordsPerDay
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(
                icon = Icons.Filled.LocalFireDepartment,
                iconTint = AppTheme.PrimaryOrange,
                value = details.dayStreak.toString(),
                label = "Day streak",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Filled.Check,
                iconTint = AppTheme.PrimaryGreen,
                value = progress.repeatedTotalByPlan.toString(),
                label = "Mastered",
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(
                icon = Icons.Filled.Add,
                iconTint = AppTheme.PrimaryBlue,
                value = "${progress.createdTodayByPlan} / $perDay",
                label = "Added today",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Filled.Repeat,
                iconTint = AppTheme.PrimaryViolet,
                value = "${progress.repeatedNewTodayByPlan} / $perDay",
                label = "Repeated today",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TodayCard(details: LearningPlanDetails, onFindPlaylists: () -> Unit) {
    val perDay = details.plan.wordsPerDay
    val learned = details.progress.learnedToday

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = BigCardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "TODAY",
                color = AppTheme.PrimaryColor,
                fontSize = rememberLabelFontSize(),
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "$learned / $perDay",
                color = AppTheme.PrimaryText,
                fontSize = rememberFontSize() * 2f,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "words learned today",
                color = AppTheme.SecondaryText,
                fontSize = rememberFontSize()
            )
            Spacer(Modifier.height(14.dp))
            SegmentedProgress(done = learned, total = perDay)
            Spacer(Modifier.height(14.dp))

            if (details.completedToday || learned >= perDay) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = AppTheme.PrimaryGreen,
                        modifier = Modifier.size(rememberIconSize())
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Plan completed for today",
                        color = AppTheme.PrimaryGreen,
                        fontSize = rememberFontSize()
                    )
                }
            } else {
                Button(
                    onClick = onFindPlaylists,
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.PrimaryColor,
                        contentColor = AppTheme.PrimaryBack
                    )
                ) {
                    Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(rememberIconSize()))
                    Spacer(Modifier.width(8.dp))
                    Text("Find playlists for my plan", fontSize = rememberFontSize())
                }
            }
        }
    }
}

/** Прогресс из сегментов: не больше 12, чтобы полоски оставались читаемыми. */
@Composable
private fun SegmentedProgress(done: Int, total: Int) {
    val segments = total.coerceIn(1, 12)
    val filled = if (total <= 0) 0 else ((done.toFloat() / total) * segments).toInt().coerceIn(0, segments)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(segments) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (index < filled) AppTheme.PrimaryColor
                        else AppTheme.PrimaryColor.copy(alpha = 0.15f)
                    )
            )
        }
    }
}

/** Карточка «нет плана»: на телефоне кнопка под текстом, на широких экранах справа в строке. */
@Composable
fun CreatePlanCard(
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false
) {
    val iconBox: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(rememberIconSize() * 1.5f)
                .clip(RoundedCornerShape(14.dp))
                .background(AppTheme.PrimaryColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.TrackChanges,
                contentDescription = null,
                tint = AppTheme.PrimaryColor,
                modifier = Modifier.size(rememberIconSize() * 1.2f)
            )
        }
    }
    val texts: @Composable (Modifier) -> Unit = { m ->
        Column(modifier = m) {
            Text(
                text = "No learning plan yet",
                color = AppTheme.PrimaryText,
                fontSize = rememberFontSize() * 1.2f,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Pick languages, level and daily goal to track your progress and streak",
                color = AppTheme.SecondaryText,
                fontSize = rememberFontSize() * 0.85,
                lineHeight = rememberFontSize() * 0.95,
                textAlign = TextAlign.Start
            )
        }
    }
    val button: @Composable (Modifier) -> Unit = { m ->
        Button(
            onClick = onCreate,
            modifier = m,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppTheme.PrimaryColor,
                contentColor = AppTheme.PrimaryBack
            )
        ) {
            Box(
                modifier = Modifier
                    .size(rememberIconSize() * 0.9f)
                    .clip(CircleShape)
                    .background(AppTheme.PrimaryBack.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(rememberIconSize() * 0.6f))
            }
            Spacer(Modifier.width(10.dp))
            Text("Create plan", fontSize = rememberFontSize() * 0.75f, fontWeight = FontWeight.SemiBold)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = BigCardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = 0.2f))
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                iconBox()
                Spacer(Modifier.width(20.dp))
                texts(Modifier.weight(1f))
                Spacer(Modifier.width(20.dp))
                button(Modifier)
            }
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    iconBox()
                    Spacer(Modifier.width(14.dp))
                    texts(Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                button(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun QuickActionCard(
    item: GridButtonItem,
    modifier: Modifier = Modifier,
    minHeight: Dp = 0.dp
) {
    Surface(
        modifier = modifier
            .then(item.modifier)
            .alpha(if (item.isAvailable) 1f else 0.4f),
        shape = BigCardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = 0.2f)),
        onClick = { if (item.isAvailable) item.onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(rememberIconSize() * 1.8f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AppTheme.PrimaryColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    item.icon?.let {
                        Icon(
                            it,
                            contentDescription = null,
                            tint = AppTheme.PrimaryColor,
                            modifier = Modifier.size(rememberIconSize())
                        )
                    }
                }
                Icon(
                    Icons.Filled.NorthEast,
                    contentDescription = null,
                    tint = AppTheme.PrimaryColor.copy(alpha = 0.5f),
                    modifier = Modifier.size(rememberIconSize() * 0.8f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = item.text,
                color = AppTheme.PrimaryText,
                fontSize = rememberFontSize() * 1.0f,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )
        }
    }
}
