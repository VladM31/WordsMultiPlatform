package vm.words.ua.main.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.learning.domain.models.LearningPlanDetails

@Composable
internal fun PlanStats(details: LearningPlanDetails, modifier: Modifier = Modifier, compact: Boolean = false) {
    val progress = details.progress
    val perDay = details.plan.wordsPerDay
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            StatCard(
                icon = Icons.Filled.LocalFireDepartment,
                iconTint = AppTheme.PrimaryOrange,
                value = details.dayStreak.toString(),
                label = "Day streak",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                compact = compact
            )
            StatCard(
                icon = Icons.Filled.Check,
                iconTint = AppTheme.PrimaryGreen,
                value = progress.repeatedTotalByPlan.toString(),
                label = "Mastered",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                compact = compact
            )
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            StatCard(
                icon = Icons.Filled.Add,
                iconTint = AppTheme.PrimaryBlue,
                value = "${progress.createdTodayByPlan} / $perDay",
                label = "Added today",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                compact = compact
            )
            StatCard(
                icon = Icons.Filled.Repeat,
                iconTint = AppTheme.PrimaryViolet,
                value = "${progress.repeatedNewTodayByPlan} / $perDay",
                label = "Repeated today",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                compact = compact
            )
        }
    }
}
