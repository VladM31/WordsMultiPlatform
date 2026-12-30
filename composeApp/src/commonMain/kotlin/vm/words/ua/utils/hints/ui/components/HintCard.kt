package vm.words.ua.utils.hints.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppColors
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.utils.hints.domain.models.SimpleHint

internal val HINT_CARD_CORNER = 20.dp

private const val TITLE_FONT_SCALE = 0.85f
private const val LINE_HEIGHT_SCALE = 1.35f
private const val BACK_BUTTON_ALPHA = 0.6f

@Composable
fun HintCard(
    hint: SimpleHint,
    stepNumber: Int,
    totalSteps: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = AppColors.primaryText
    val titleSize = rememberFontSize() * TITLE_FONT_SCALE
    val textSize = rememberLabelFontSize()

    Column(
        modifier = modifier
            .background(AppColors.secondaryBack, RoundedCornerShape(HINT_CARD_CORNER))
            .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 16.dp),
    ) {
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.End),
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Close hints",
                tint = textColor,
            )
        }

        // only the texts scroll, so the buttons stay reachable on small screens
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = hint.title,
                color = textColor,
                fontSize = titleSize,
                lineHeight = titleSize * LINE_HEIGHT_SCALE,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = hint.text,
                color = textColor,
                fontSize = textSize,
                lineHeight = textSize * LINE_HEIGHT_SCALE,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$stepNumber/$totalSteps",
                color = textColor,
                fontSize = textSize,
            )
            Spacer(modifier = Modifier.weight(1f))
            if (stepNumber > 1) {
                HintButton(
                    text = "Back",
                    color = AppColors.primaryColor.copy(alpha = BACK_BUTTON_ALPHA),
                    fontSize = textSize,
                    onClick = onBack,
                )
            }
            HintButton(
                text = nextButtonText(stepNumber, totalSteps),
                color = AppColors.primaryColor,
                fontSize = textSize,
                onClick = onNext,
            )
        }
    }
}

private fun nextButtonText(stepNumber: Int, totalSteps: Int): String {
    if (stepNumber == totalSteps) {
        return "Done"
    }
    return "Next"
}

@Composable
private fun HintButton(
    text: String,
    color: Color,
    fontSize: TextUnit,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = AppColors.primaryBack,
        ),
    ) {
        Text(text = text, fontSize = fontSize, fontWeight = FontWeight.Bold)
    }
}
