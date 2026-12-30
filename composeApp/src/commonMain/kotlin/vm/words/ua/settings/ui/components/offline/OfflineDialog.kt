package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import vm.words.ua.core.ui.AppTheme

private val DialogMaxWidth = 360.dp

/** A message with its buttons, which share the width equally when each takes a weight. */
@Composable
internal fun OfflineDialog(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    buttons: @Composable RowScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier.widthIn(max = DialogMaxWidth).fillMaxWidth(),
            shape = OfflineStyle.CardShape,
            color = AppTheme.SecondaryBack
        ) {
            Column(
                modifier = Modifier.padding(OfflineStyle.Spacing),
                verticalArrangement = Arrangement.spacedBy(OfflineStyle.Spacing)
            ) {
                Text(text = message, color = AppTheme.PrimaryText, fontSize = OfflineStyle.TitleFontSize)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(OfflineStyle.SmallSpacing),
                    content = buttons
                )
            }
        }
    }
}
