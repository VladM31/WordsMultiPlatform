package vm.words.ua.main.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize

private val ProgressSize = 36.dp

/** Warns that signing out loses the results which are not on the server yet. */
@Composable
fun UnsentResultsDialog(
    count: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "Logout", color = AppTheme.PrimaryColor, fontSize = rememberFontSize())
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = AppTheme.SecondaryText, fontSize = rememberFontSize())
            }
        },
        text = {
            Text(
                text = "Unsent exercise results: $count. They will be lost if you log out now. " +
                    "Connect to the internet and try again to keep them.",
                color = AppTheme.PrimaryText,
                fontSize = rememberFontSize()
            )
        },
        containerColor = AppTheme.PrimaryBack
    )
}

/** Blocks the screen while the results are sent and the data is removed. */
@Composable
fun LogoutProgressDialog(modifier: Modifier = Modifier) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = {},
        confirmButton = {},
        text = {
            CircularProgressIndicator(color = AppTheme.PrimaryColor, modifier = Modifier.size(ProgressSize))
        },
        containerColor = AppTheme.PrimaryBack
    )
}
