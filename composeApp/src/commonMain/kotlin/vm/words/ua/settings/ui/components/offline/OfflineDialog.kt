package vm.words.ua.settings.ui.components.offline

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import vm.words.ua.core.ui.AppTheme

/** A message with its buttons, which share the width equally when each takes a weight. */
@Composable
internal fun OfflineDialog(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    buttons: @Composable RowScope.() -> Unit,
) {
    val style = rememberOfflineStyle()
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier.widthIn(max = style.dialogMaxWidth).fillMaxWidth(),
            shape = style.cardShape,
            color = AppTheme.SecondaryBack
        ) {
            Column(
                modifier = Modifier.padding(style.spacing),
                verticalArrangement = Arrangement.spacedBy(style.spacing)
            ) {
                Text(text = message, color = AppTheme.PrimaryText, fontSize = style.controlFontSize)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(style.smallSpacing),
                    content = buttons
                )
            }
        }
    }
}
