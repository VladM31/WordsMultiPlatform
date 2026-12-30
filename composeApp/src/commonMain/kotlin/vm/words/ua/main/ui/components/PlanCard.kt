package vm.words.ua.main.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vm.words.ua.learning.domain.models.LearningPlanDetails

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
    isWide: Boolean = false,
    compactStats: Boolean = false
) {
    if (!isWide) {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PlanSummary(details, onOpenPlan)
            PlanStats(details, Modifier.height(IntrinsicSize.Min), compact = true)
            TodayCard(details, onFindPlaylists, isWide)
        }
        return
    }

    val gap = if (compactStats) 8.dp else 16.dp
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        PlanSummary(details, onOpenPlan)
        // высота по содержимому: weight(1f) внутри прокручиваемой колонки дал бы нулевую высоту
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            PlanStats(details, Modifier.weight(1f).fillMaxHeight(), compact = compactStats)
            TodayCard(
                details, onFindPlaylists, isWide,
                Modifier.weight(1f).fillMaxHeight(),
                compact = compactStats
            )
        }
    }
}
