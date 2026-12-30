package vm.words.ua.main.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.learning.domain.models.LearningPlanDetails

/** Sizes of the wide TODAY card, chosen once by the `compact` flag. */
private data class TodayCardSpec(
    val padding: Dp,
    val titleSpacing: Dp,
    val titleScale: Float,
    val buttonSpacing: Dp,
    val buttonScale: Float,
    val progressTopSpacing: Dp,
    val progressBottomSpacing: Dp,
)

private val CompactSpec = TodayCardSpec(10.dp, 2.dp, 0.8f, 8.dp, 1.1f, 6.dp, 4.dp)
private val RegularSpec = TodayCardSpec(16.dp, 6.dp, 1.3f, 12.dp, 1.6f, 14.dp, 8.dp)

private fun todayCardSpec(compact: Boolean): TodayCardSpec {
    if (compact) {
        return CompactSpec
    }
    return RegularSpec
}

/** Today's plan state shown by the card. */
private data class TodayProgress(
    val learned: Int,
    val perDay: Int,
    val isDone: Boolean,
) {
    val left: Int get() = (perDay - learned).coerceAtLeast(0)
    val counter: String get() = "$learned / $perDay DONE"
}

@Composable
private fun accentColor(isDone: Boolean): Color {
    if (isDone) {
        return AppTheme.PrimaryGreen
    }
    return AppTheme.PrimaryColor
}

private fun statusLabel(progress: TodayProgress): String {
    if (progress.isDone) {
        return "COMPLETED"
    }
    return "CONTINUE"
}

private fun wideTitle(progress: TodayProgress): String {
    if (progress.isDone) {
        return "Plan done\nfor today"
    }
    return "${progress.left} words\nto learn today"
}

private fun phoneTitle(progress: TodayProgress): String {
    if (progress.isDone) {
        return "Plan done for today"
    }
    return "${progress.left} words to learn today"
}

@Composable
internal fun TodayCard(
    details: LearningPlanDetails,
    onFindPlaylists: () -> Unit,
    isWide: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val perDay = details.plan.wordsPerDay
    val learned = details.progress.learnedToday
    val progress = TodayProgress(learned, perDay, details.completedToday || learned >= perDay)

    if (!isWide) {
        PhoneTodayCard(progress, onFindPlaylists, modifier)
        return
    }
    WideTodayCard(progress, todayCardSpec(compact), onFindPlaylists, modifier)
}

@Composable
private fun WideTodayCard(
    progress: TodayProgress,
    spec: TodayCardSpec,
    onFindPlaylists: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = accentColor(progress.isDone)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = BigCardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.fillMaxHeight().padding(spec.padding),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusLabel(progress),
                        color = accent,
                        fontSize = rememberLabelFontSize(),
                        letterSpacing = 2.sp,
                    )
                    Spacer(Modifier.height(spec.titleSpacing))
                    Text(
                        text = wideTitle(progress),
                        color = AppTheme.PrimaryText,
                        fontSize = rememberFontSize() * spec.titleScale,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(spec.buttonSpacing))
                RunButton(
                    isDone = progress.isDone,
                    size = rememberIconSize() * spec.buttonScale,
                    iconSize = rememberIconSize() * 0.8f,
                    onClick = onFindPlaylists,
                )
            }
            Spacer(Modifier.height(spec.progressTopSpacing))
            SegmentedProgress(done = progress.learned, total = progress.perDay)
            Spacer(Modifier.height(spec.progressBottomSpacing))
            Text(
                text = progress.counter,
                color = AppTheme.SecondaryText,
                fontSize = rememberLabelFontSize(),
                letterSpacing = 1.sp,
            )
        }
    }
}

/** Low variant of the TODAY card for phones: text and progress on the left, button on the right. */
@Composable
private fun PhoneTodayCard(
    progress: TodayProgress,
    onFindPlaylists: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, accentColor(progress.isDone).copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = phoneTitle(progress),
                    color = AppTheme.PrimaryText,
                    fontSize = rememberFontSize() * 0.75f,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                SegmentedProgress(done = progress.learned, total = progress.perDay)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = progress.counter,
                    color = AppTheme.SecondaryText,
                    fontSize = rememberLabelFontSize() * 0.75f,
                    letterSpacing = 1.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            RunButton(
                isDone = progress.isDone,
                size = rememberIconSize(),
                iconSize = rememberIconSize() * 0.7f,
                onClick = onFindPlaylists,
            )
        }
    }
}

/** Round Run button; a plain check mark once the daily plan is done. */
@Composable
private fun RunButton(
    isDone: Boolean,
    size: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val circle = modifier
        .size(size)
        .clip(CircleShape)
        .background(accentColor(isDone))

    if (isDone) {
        Box(modifier = circle, contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, "Done", Modifier.size(iconSize), AppTheme.PrimaryBack)
        }
        return
    }
    Box(modifier = circle.clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(Icons.Filled.PlayArrow, "Run", Modifier.size(iconSize), AppTheme.PrimaryBack)
    }
}
