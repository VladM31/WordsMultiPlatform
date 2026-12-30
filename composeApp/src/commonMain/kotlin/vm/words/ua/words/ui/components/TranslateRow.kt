package vm.words.ua.words.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppColors
import vm.words.ua.features.translation.domain.models.TranslationUsage
import vm.words.ua.words.ui.components.addword.*

private const val DISABLED_ALPHA = 0.4f

/** The button that fills the translation, with the daily usage once the backend has reported it. */
@Composable
internal fun TranslateRow(
    isEnabled: Boolean,
    isTranslating: Boolean,
    usage: TranslationUsage?,
    onTranslate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TranslateButton(isEnabled = isEnabled, isTranslating = isTranslating, onClick = onTranslate)
        usage?.let {
            Text(
                text = "Used today: ${it.usedToday} of ${it.dailyLimit}",
                color = AppColors.primaryText,
                style = secondaryTextStyle(),
            )
        }
    }
}

@Composable
private fun TranslateButton(
    isEnabled: Boolean,
    isTranslating: Boolean,
    onClick: () -> Unit,
) {
    val color = AppColors.primaryColor
    Box(
        modifier = Modifier
            .alpha(1f.takeIf { isEnabled || isTranslating } ?: DISABLED_ALPHA)
            .height(AddWordButtonHeight.scaled())
            .clip(AddWordCornerShape)
            .border(AddWordBorderWidth, color, AddWordCornerShape)
            .clickable(enabled = isEnabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isTranslating) {
            CircularProgressIndicator(color = color, modifier = Modifier.size(20.dp.scaled()))
            return@Box
        }
        Text(text = "Translate", color = color, style = bodyTextStyle(), fontWeight = FontWeight.SemiBold)
    }
}
