package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme

/** A white block of the screen with a capitalized heading. */
@Composable
internal fun OfflineCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val style = rememberOfflineStyle()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = style.cardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = OfflineStyle.LINE_ALPHA))
    ) {
        Column(modifier = Modifier.padding(style.cardPadding)) {
            Text(
                text = title.uppercase(),
                color = AppTheme.PrimaryColor,
                fontSize = style.hintFontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = style.sectionLetterSpacing
            )
            content()
        }
    }
}

@Composable
internal fun OfflineDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        color = AppTheme.PrimaryColor.copy(alpha = OfflineStyle.LINE_ALPHA)
    )
}
