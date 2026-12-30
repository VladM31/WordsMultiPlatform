package vm.words.ua.words.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.words.domain.models.Word
import vm.words.ua.words.ui.states.WordLookupState

/** Search result for a selected word; offers to create the word when the dictionary lacks it. */
@Composable
fun WordLookupDialog(
    state: WordLookupState,
    onAddFound: (Word) -> Unit,
    onCreate: () -> Unit,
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
                Text(
                    text = state.query,
                    color = AppTheme.PrimaryText,
                    fontSize = rememberFontSize(),
                    fontWeight = FontWeight.Bold,
                )
                LookupResult(state, onAddFound, onCreate, Modifier.weight(1f, fill = false))
                TextButton(onClick = onDismiss) {
                    Text(text = "Close", color = AppTheme.SecondaryText, fontSize = rememberLabelFontSize())
                }
            }
        }
    }
}

@Composable
private fun LookupResult(
    state: WordLookupState,
    onAddFound: (Word) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isLoading) {
        CircularProgressIndicator(modifier = modifier, color = AppTheme.PrimaryColor)
        return
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.words, key = { it.id }) { word -> FoundWordRow(word, onAddFound) }
        }
        if (state.hasExactMatch) {
            return@Column
        }
        Text(
            text = "There is no such word yet. Would you like to add it?",
            color = AppTheme.SecondaryText,
            fontSize = rememberLabelFontSize(),
        )
        Button(
            onClick = onCreate,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppTheme.PrimaryColor,
                contentColor = AppTheme.PrimaryBack,
            ),
        ) {
            Text(text = "Add word", fontSize = rememberLabelFontSize())
        }
    }
}

@Composable
private fun FoundWordRow(
    word: Word,
    onAdd: (Word) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = AppTheme.SecondaryBack,
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = word.original, color = AppTheme.PrimaryText, fontSize = rememberLabelFontSize())
                Text(text = word.translate, color = AppTheme.SecondaryText, fontSize = rememberLabelFontSize())
            }
            TextButton(onClick = { onAdd(word) }) {
                Text(text = "Add", color = AppTheme.PrimaryColor, fontSize = rememberLabelFontSize())
            }
        }
    }
}
