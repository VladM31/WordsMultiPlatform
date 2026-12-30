package vm.words.ua.playlist.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.datetime.Instant
import vm.words.ua.core.ui.AppColors
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.core.utils.toFormatDate
import vm.words.ua.core.utils.toFormatTime

@Composable
fun LastPracticedText(
    date: Instant,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "Last practiced: ${date.toFormatDate()} ${date.toFormatTime()}",
        color = AppColors.primaryText,
        fontSize = rememberLabelFontSize() * 0.9,
        modifier = modifier
    )
}
