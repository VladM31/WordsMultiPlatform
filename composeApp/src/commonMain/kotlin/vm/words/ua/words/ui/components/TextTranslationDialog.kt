package vm.words.ua.words.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.words.ui.states.TextTranslationState

@Composable
fun TextTranslationDialog(
    state: TextTranslationState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(24.dp),
            color = AppTheme.PrimaryBack,
        ) {
            Column(
                modifier = Modifier.widthIn(min = 280.dp, max = 420.dp).heightIn(max = 520.dp).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(text = state.text, color = AppTheme.SecondaryText, fontSize = rememberLabelFontSize())
                    TranslationContent(state)
                }
                TextButton(onClick = onDismiss) {
                    Text(text = "Close", color = AppTheme.SecondaryText, fontSize = rememberLabelFontSize())
                }
            }
        }
    }
}

@Composable
private fun TranslationContent(state: TextTranslationState) {
    if (state.isLoading) {
        CircularProgressIndicator(color = AppTheme.PrimaryColor)
        return
    }
    state.errorMessage?.let {
        Text(text = it, color = AppTheme.Error, fontSize = rememberLabelFontSize())
        return
    }
    SelectionContainer {
        Text(
            text = state.translation,
            color = AppTheme.PrimaryText,
            fontSize = rememberFontSize(),
            fontWeight = FontWeight.Bold,
        )
    }
    state.usage?.let {
        Text(
            text = "Used today: ${it.usedToday} of ${it.dailyLimit}",
            color = AppTheme.SecondaryText,
            fontSize = rememberLabelFontSize(),
        )
    }
}
