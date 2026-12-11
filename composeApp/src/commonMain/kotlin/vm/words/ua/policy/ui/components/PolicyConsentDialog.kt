package vm.words.ua.policy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize

/** Blocking dialog shown before the first sign-in: it cannot be dismissed, only accepted. */
@Composable
fun PolicyConsentDialog(
    onOpenPolicy: () -> Unit,
    onAccept: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            color = AppTheme.PrimaryBack
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(min = 280.dp, max = 400.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Privacy Policy",
                    color = AppTheme.PrimaryColor,
                    fontSize = rememberFontSize() * 1.2f,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "To sign in or create an account you need to agree with our Privacy Policy.",
                    color = AppTheme.PrimaryText,
                    fontSize = rememberLabelFontSize(),
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onOpenPolicy) {
                    Text(
                        text = "Read the Privacy Policy",
                        color = AppTheme.PrimaryColor,
                        fontSize = rememberLabelFontSize()
                    )
                }
                Button(
                    onClick = onAccept,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppTheme.PrimaryColor),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "I agree",
                        color = AppTheme.PrimaryBack,
                        fontSize = rememberFontSize()
                    )
                }
            }
        }
    }
}
