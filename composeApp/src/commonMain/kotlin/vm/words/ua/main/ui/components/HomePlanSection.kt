package vm.words.ua.main.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.learning.domain.models.LearningPlanDetails
import vm.words.ua.main.ui.states.HomeState
import vm.words.ua.playlist.domain.models.enums.PublicPlaylistSortField
import vm.words.ua.playlist.domain.models.filters.PublicPlayListCountFilter
import vm.words.ua.words.domain.models.filters.WordFilter

/** Learning plan block: loading, plan card, error or an offer to create a plan. */
@Composable
fun HomePlanSection(
    state: HomeState,
    isWide: Boolean,
    compactStats: Boolean,
    onOpenPlan: () -> Unit,
    onFindWords: (WordFilter) -> Unit,
    onFindPlaylists: (PublicPlayListCountFilter) -> Unit,
    onRetry: () -> Unit,
) {
    val details = state.planDetails
    when {
        state.isLoading && details == null -> Box(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AppTheme.PrimaryColor)
        }

        details != null -> PlanWithStartDialog(
            details = details,
            isWide = isWide,
            compactStats = compactStats,
            onOpenPlan = onOpenPlan,
            onFindWords = onFindWords,
            onFindPlaylists = onFindPlaylists
        )

        state.errorMessage != null -> TextButton(onClick = onRetry) {
            Text(
                "Couldn't load your plan. Tap to retry",
                color = AppTheme.PrimaryColor,
                fontSize = rememberFontSize()
            )
        }

        else -> CreatePlanCard(isWide = isWide, onCreate = onOpenPlan)
    }
}

@Composable
private fun PlanWithStartDialog(
    details: LearningPlanDetails,
    isWide: Boolean,
    compactStats: Boolean,
    onOpenPlan: () -> Unit,
    onFindWords: (WordFilter) -> Unit,
    onFindPlaylists: (PublicPlayListCountFilter) -> Unit,
) {
    var isDialogShown by remember { mutableStateOf(false) }

    PlanCard(
        details = details,
        isWide = isWide,
        compactStats = compactStats,
        onOpenPlan = onOpenPlan,
        onStartLearning = { isDialogShown = true }
    )

    if (!isDialogShown) {
        return
    }
    StartLearningDialog(
        onFindWords = {
            isDialogShown = false
            onFindWords(details.toWordFilter())
        },
        onFindPlaylists = {
            isDialogShown = false
            onFindPlaylists(details.toPlaylistFilter())
        },
        onDismiss = { isDialogShown = false }
    )
}

private fun LearningPlanDetails.toWordFilter() = WordFilter(
    cefrs = plan.cefrs.takeIf { it.isNotEmpty() },
    languages = setOf(plan.learningLang),
    translateLanguages = setOf(plan.nativeLang)
)

private fun LearningPlanDetails.toPlaylistFilter() = PublicPlayListCountFilter(
    cefrs = plan.cefrs.takeIf { it.isNotEmpty() },
    language = plan.learningLang,
    translateLanguage = plan.nativeLang,
    sortField = PublicPlaylistSortField.CEFR,
    asc = true
)
