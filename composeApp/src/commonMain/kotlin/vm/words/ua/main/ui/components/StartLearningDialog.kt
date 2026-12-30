package vm.words.ua.main.ui.components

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
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize

/** Asks what to search for before starting to learn: single words or ready playlists. */
@Composable
fun StartLearningDialog(
    onFindWords: () -> Unit,
    onFindPlaylists: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier,
            shape = BigCardShape,
            color = AppTheme.PrimaryBack,
        ) {
            Column(
                modifier = Modifier.widthIn(min = 260.dp, max = 360.dp).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Start learning",
                    color = AppTheme.PrimaryText,
                    fontSize = rememberFontSize(),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Search by the level and languages of your plan",
                    color = AppTheme.SecondaryText,
                    fontSize = rememberLabelFontSize(),
                    textAlign = TextAlign.Center,
                )
                ChoiceButton("Find words", onFindWords)
                ChoiceButton("Find playlists", onFindPlaylists)
                TextButton(onClick = onDismiss) {
                    Text(text = "Cancel", color = AppTheme.SecondaryText, fontSize = rememberLabelFontSize())
                }
            }
        }
    }
}

@Composable
private fun ChoiceButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppTheme.PrimaryColor,
            contentColor = AppTheme.PrimaryBack,
        ),
    ) {
        Text(text = text, fontSize = rememberFontSize() * 0.75f, fontWeight = FontWeight.SemiBold)
    }
}
