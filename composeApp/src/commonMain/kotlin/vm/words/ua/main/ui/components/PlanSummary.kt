package vm.words.ua.main.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.learning.domain.models.LearningPlanDetails

@Composable
internal fun PlanSummary(details: LearningPlanDetails, onOpenPlan: () -> Unit) {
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
            fontSize = rememberFontSize() * 0.6,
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
