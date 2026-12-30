package vm.words.ua.words.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.features.translation.domain.models.TranslationUsage
import vm.words.ua.words.ui.states.TextTranslationState

private const val TINT_ALPHA = 0.14f
private const val SOURCE_FONT_SCALE = 0.85f
private const val TEXT_LINE_HEIGHT_SCALE = 1.1f
private const val BADGE_WIDTH_SCALE = 3.2f
private const val BADGE_HEIGHT_SCALE = 1.5f
private const val BADGE_ID = "language"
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
                    BadgedText(
                        text = state.text,
                        language = state.from,
                        badgeColor = AppTheme.PrimaryColor.copy(alpha = TINT_ALPHA),
                        color = AppTheme.PrimaryColor,
                        fontSize = rememberFontSize() * SOURCE_FONT_SCALE,
                    )
                    TranslationBlock(state)
                }
                Footer(usage = state.usage, onDismiss = onDismiss)
            }
        }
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
        TranslationContent(state)
    }
}

@Composable
private fun TranslationContent(state: TextTranslationState) {
    if (state.isLoading) {
        Badge(language = state.to, color = AppTheme.PrimaryBack)
        CircularProgressIndicator(color = AppTheme.PrimaryColor)
        return
    }
    state.errorMessage?.let {
        Badge(language = state.to, color = AppTheme.PrimaryBack)
        Text(text = it, color = AppTheme.Error, fontSize = rememberLabelFontSize())
        return
    }
    SelectionContainer {
        BadgedText(
            text = state.translation,
            language = state.to,
            badgeColor = AppTheme.PrimaryBack,
            color = AppTheme.PrimaryText,
            fontSize = rememberFontSize(),
        )
    }
}

/** The badge is a part of the first line, so the following lines take the whole width. */
@Composable
private fun BadgedText(
    text: String,
    language: Language,
    badgeColor: Color,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    val labelSize = rememberLabelFontSize()
    val badge = InlineTextContent(
        Placeholder(
            width = labelSize * BADGE_WIDTH_SCALE,
            height = labelSize * BADGE_HEIGHT_SCALE,
            placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(end = 8.dp), contentAlignment = Alignment.Center) {
            Surface(modifier = Modifier.fillMaxSize(), shape = BadgeShape, color = badgeColor) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = language.upperShortName,
                        color = AppTheme.PrimaryText,
                        fontSize = labelSize,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
    Text(
        text = buildAnnotatedString {
            // a space as the alternate text keeps the language code out of a copied translation
            appendInlineContent(BADGE_ID, " ")
            append(text)
        },
        inlineContent = mapOf(BADGE_ID to badge),
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        lineHeight = fontSize * TEXT_LINE_HEIGHT_SCALE,
    )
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
