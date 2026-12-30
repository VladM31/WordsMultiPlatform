package vm.words.ua.words.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.levelName
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize

private val CardShape = RoundedCornerShape(24.dp)
private val BadgeShape = RoundedCornerShape(8.dp)
private const val BORDER_ALPHA = 0.2f
private const val ON_ACCENT_BADGE_ALPHA = 0.2f
private const val ACCENT_SELECTION_ALPHA = 0.35f
private const val COLLAPSED_DESCRIPTION_LINES = 6
private const val WORD_FONT_SCALE = 1.3
private const val LINE_HEIGHT_SCALE = 1.2

/** Accent card with the original word, its language and an optional play-sound button. */
@Composable
fun OriginalWordCard(
    word: String,
    language: Language,
    hasSound: Boolean,
    isPlayingSound: Boolean,
    onPlaySound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CardShape,
        color = AppTheme.PrimaryColor
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LanguageHeader(
                    language = language,
                    badgeColor = AppTheme.White.copy(alpha = ON_ACCENT_BADGE_ALPHA),
                    badgeTextColor = AppTheme.White,
                    titleColor = AppTheme.White.copy(alpha = 0.85f)
                )
                AccentSelectionContainer {
                    Text(
                        text = word,
                        color = AppTheme.White,
                        fontSize = rememberFontSize() * WORD_FONT_SCALE,
                        lineHeight = rememberFontSize() * WORD_FONT_SCALE * LINE_HEIGHT_SCALE,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (hasSound) {
                PlaySoundButton(isPlaying = isPlayingSound, onClick = onPlaySound)
            }
        }
    }
}

/** Outlined card with the translation of the word and its language. */
@Composable
fun TranslationCard(
    translation: String,
    language: Language,
    modifier: Modifier = Modifier,
) {
    BorderedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LanguageHeader(
                language = language,
                badgeColor = AppTheme.PrimaryColor.copy(alpha = ON_ACCENT_BADGE_ALPHA),
                badgeTextColor = AppTheme.PrimaryText,
                titleColor = AppTheme.SecondaryText
            )
            SelectionContainer {
                Text(
                    text = translation,
                    color = AppTheme.PrimaryColor,
                    fontSize = rememberFontSize() * WORD_FONT_SCALE,
                    lineHeight = rememberFontSize() * WORD_FONT_SCALE * LINE_HEIGHT_SCALE,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** Small card with the CEFR code and its name. */
@Composable
fun LevelCard(
    cefr: CEFR,
    modifier: Modifier = Modifier,
) {
    BorderedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CardLabel(text = "Level")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = BadgeShape, color = AppTheme.PrimaryColor) {
                    Text(
                        text = cefr.name,
                        color = AppTheme.White,
                        fontSize = rememberLabelFontSize(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = cefr.levelName,
                    color = AppTheme.PrimaryText,
                    fontSize = rememberLabelFontSize(),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/** Small card with the word category. */
@Composable
fun CategoryCard(
    category: String,
    modifier: Modifier = Modifier,
) {
    IconValueCard(
        label = "Category",
        value = category,
        icon = Icons.AutoMirrored.Outlined.Label,
        modifier = modifier
    )
}

/** Small card with the date and time the user added the word. */
@Composable
fun CreatedDateCard(
    date: String,
    time: String,
    modifier: Modifier = Modifier,
) {
    DateTimeCard(
        label = "Created at",
        date = date,
        time = time,
        modifier = modifier
    )
}

/** Small card with the date and time the user last read the word. */
@Composable
fun LastReadDateCard(
    date: String,
    time: String,
    modifier: Modifier = Modifier,
) {
    DateTimeCard(
        label = "Last read at",
        date = date,
        time = time,
        modifier = modifier
    )
}

/** Card with a long description that can be collapsed to a few lines. */
@Composable
fun DescriptionCard(
    description: String,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember(description) { mutableStateOf(false) }
    var isOverflowing by remember(description) { mutableStateOf(false) }

    BorderedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CardLabel(text = "Description")
            SelectionContainer {
                Text(
                    text = description,
                    color = AppTheme.PrimaryText,
                    fontSize = rememberLabelFontSize() * 1.15,
                    lineHeight = rememberLabelFontSize() * 1.15 * LINE_HEIGHT_SCALE,
                    maxLines = if (isExpanded) Int.MAX_VALUE else COLLAPSED_DESCRIPTION_LINES,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = {
                        // Only a collapsed layout can tell whether the text is cut; keep the flag once it is known.
                        isOverflowing = isOverflowing || it.hasVisualOverflow
                    }
                )
            }

            if (isOverflowing) {
                TextButton(onClick = { isExpanded = isExpanded.not() }) {
                    Text(
                        text = if (isExpanded) "Show less" else "Show more",
                        color = AppTheme.PrimaryColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/** Selection on the accent card: the default highlight would blend into its background. */
@Composable
private fun AccentSelectionContainer(content: @Composable () -> Unit) {
    val colors = TextSelectionColors(
        handleColor = AppTheme.White,
        backgroundColor = AppTheme.White.copy(alpha = ACCENT_SELECTION_ALPHA),
    )
    CompositionLocalProvider(LocalTextSelectionColors provides colors) {
        SelectionContainer(content = content)
    }
}

@Composable
private fun BorderedCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = CardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = BORDER_ALPHA)),
        content = content
    )
}

@Composable
private fun CardLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier,
        text = text,
        color = AppTheme.SecondaryText,
        fontSize = rememberLabelFontSize()
    )
}

@Composable
private fun LanguageHeader(
    language: Language,
    badgeColor: Color,
    badgeTextColor: Color,
    titleColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(shape = BadgeShape, color = badgeColor) {
            Text(
                text = language.upperShortName,
                color = badgeTextColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        Text(
            text = language.titleCase,
            color = titleColor,
            fontSize = rememberLabelFontSize()
        )
    }
}

@Composable
private fun PlaySoundButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(60.dp),
        shape = RoundedCornerShape(16.dp),
        color = AppTheme.White.copy(alpha = 0.9f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Outlined.PlayArrow,
                contentDescription = if (isPlaying) "Stop sound" else "Play sound",
                tint = AppTheme.PrimaryColor,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun IconValueCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    BorderedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CardLabel(text = label)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AppTheme.PrimaryColor,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = value,
                    color = AppTheme.PrimaryText,
                    fontSize = rememberLabelFontSize(),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DateTimeCard(
    label: String,
    date: String,
    time: String,
    modifier: Modifier = Modifier,
) {
    // Label above the value: side by side the label was squeezed to one letter per line in narrow cards,
    // and a width-dependent choice is impossible here (BoxWithConstraints breaks the parent's intrinsic height).
    BorderedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CardLabel(text = label)
            DateTimeValue(date = date, time = time, horizontalAlignment = Alignment.Start)
        }
    }
}

@Composable
private fun DateTimeValue(
    date: String,
    time: String,
    horizontalAlignment: Alignment.Horizontal,
) {
    Column(horizontalAlignment = horizontalAlignment) {
        Text(
            text = date,
            color = AppTheme.PrimaryText,
            fontSize = rememberLabelFontSize(),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = time,
            color = AppTheme.SecondaryText,
            fontSize = rememberLabelFontSize(),
            maxLines = 1,
            softWrap = false
        )
    }
}
