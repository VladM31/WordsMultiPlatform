package vm.words.ua.main.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.learning.domain.models.LearningPlanDetails

private fun planGap(compactStats: Boolean): Dp {
    if (compactStats) {
        return 8.dp
    }
    return 16.dp
}

/**
 * Plan card: languages, levels, statistics and today's progress.
 * On wide screens the statistics are on the left and the TODAY card is on the right.
 */
@Composable
fun PlanCard(
    details: LearningPlanDetails,
    onOpenPlan: () -> Unit,
    onStartLearning: () -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false,
    compactStats: Boolean = false
) {
    if (!isWide) {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PlanSummary(details, onOpenPlan)
            PlanStats(details, Modifier.height(IntrinsicSize.Min), compact = true)
            TodayCard(details, onStartLearning, isWide)
        }
        return
    }

    val gap = planGap(compactStats)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        PlanSummary(details, onOpenPlan)
        // height follows the content: weight(1f) inside a scrollable column would give zero height
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            PlanStats(details, Modifier.weight(1f).fillMaxHeight(), compact = compactStats)
            TodayCard(
                details, onStartLearning, isWide,
                Modifier.weight(1f).fillMaxHeight(),
                compact = compactStats
            )
        }
    }
}
