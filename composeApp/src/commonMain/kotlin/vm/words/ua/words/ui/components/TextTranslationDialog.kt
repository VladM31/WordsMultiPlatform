package vm.words.ua.words.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.features.translation.domain.models.TranslationUsage
import vm.words.ua.words.ui.states.TextTranslationState

private const val TINT_ALPHA = 0.14f
private val CardShape = RoundedCornerShape(28.dp)
private val BlockShape = RoundedCornerShape(16.dp)
private val BadgeShape = RoundedCornerShape(10.dp)
private val FooterHeight = 56.dp

/** The selected text, its translation and the daily usage. */
@Composable
fun TextTranslationDialog(
    state: TextTranslationState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier,
            shape = CardShape,
            color = AppTheme.PrimaryBack,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth().heightIn(max = 620.dp).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    SourceText(text = state.text, language = state.from)
                    TranslationBlock(state)
                }
                Footer(usage = state.usage, onDismiss = onDismiss)
            }
        }
    }
}

@Composable
private fun SourceText(text: String, language: Language) {
    val fonrSize = rememberFontSize() * 0.85
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Badge(language = language, color = AppTheme.PrimaryColor.copy(alpha = TINT_ALPHA))
        Text(text = text, color = AppTheme.PrimaryColor, fontSize = fonrSize, lineHeight = fonrSize * 1.1)
    }
}

@Composable
private fun TranslationBlock(state: TextTranslationState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.PrimaryColor.copy(alpha = TINT_ALPHA), BlockShape)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Badge(language = state.to, color = AppTheme.PrimaryBack)
        TranslationContent(state)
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
    val fontSize = rememberFontSize()
    SelectionContainer {
        Text(
            text = state.translation,
            color = AppTheme.PrimaryText,
            fontSize = fontSize,
            lineHeight = fontSize * 1.1
        )
    }
}

@Composable
private fun Badge(language: Language, color: Color) {
    Surface(shape = BadgeShape, color = color) {
        Text(
            text = language.upperShortName,
            color = AppTheme.PrimaryText,
            fontSize = rememberLabelFontSize(),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun Footer(usage: TranslationUsage?, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(FooterHeight),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        usage?.let { UsageCounter(it) }
        Button(
            onClick = onDismiss,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = BlockShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppTheme.PrimaryColor,
                contentColor = AppTheme.PrimaryBack,
            ),
        ) {
            Text(text = "Close", fontSize = rememberFontSize(), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun UsageCounter(usage: TranslationUsage) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .background(AppTheme.PrimaryColor.copy(alpha = TINT_ALPHA), BlockShape)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(usage.usedToday.toString()) }
                append(" / ${usage.dailyLimit}")
            },
            color = AppTheme.PrimaryText,
            fontSize = rememberLabelFontSize(),
        )
    }
}
