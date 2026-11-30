package vm.words.ua.words.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.ImageFromPlatformFile
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.core.utils.rememberScaleFactor

private val CardShape = RoundedCornerShape(24.dp)
private val InnerShape = RoundedCornerShape(16.dp)
private val ButtonShape = RoundedCornerShape(14.dp)
private const val BORDER_ALPHA = 0.2f
private const val TINT_ALPHA = 0.08f
private const val DISABLED_ALPHA = 0.4f
private const val SQUARE_BUTTON_SIZE = 44
private const val PLAY_BUTTON_SIZE = 52
private const val IMAGE_HEIGHT = 200

/** Card with a light border, shared by the word list and the editor of a word. */
@Composable
fun PinCard(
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

/** Chip of a word in the list; shows which custom files are already saved for it. */
@Composable
fun PinWordChip(
    text: String,
    isSelected: Boolean,
    hasImage: Boolean,
    hasSound: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (isSelected) AppTheme.White else AppTheme.PrimaryText

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = InnerShape,
        color = if (isSelected) AppTheme.PrimaryColor else AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = BORDER_ALPHA))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = text,
                color = contentColor,
                fontSize = rememberFontSize() * 0.8f,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (hasImage) {
                Icon(
                    Icons.Outlined.Image,
                    contentDescription = "Has image",
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (hasSound) {
                Icon(
                    Icons.Filled.GraphicEq,
                    contentDescription = "Has sound",
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/** Header of the editor: previous / next buttons around the language, position and the word itself. */
@Composable
fun PinWordHeader(
    word: String,
    language: Language,
    position: Int,
    total: Int,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SquareIconButton(
            icon = Icons.Filled.ChevronLeft,
            contentDescription = "Previous word",
            enabled = hasPrevious,
            onClick = onPrevious
        )

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = AppTheme.PrimaryColor.copy(alpha = 0.15f)) {
                    Text(
                        text = language.upperShortName,
                        color = AppTheme.PrimaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Word  $position  of  $total",
                    color = AppTheme.PrimaryColor,
                    fontSize = rememberLabelFontSize()
                )
            }
            Text(
                text = word,
                color = AppTheme.PrimaryText,
                fontSize = rememberFontSize() * 1.2f,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        SquareIconButton(
            icon = Icons.Filled.ChevronRight,
            contentDescription = "Next word",
            enabled = hasNext,
            onClick = onNext
        )
    }

    HorizontalDivider(color = AppTheme.PrimaryColor.copy(alpha = BORDER_ALPHA))
}

/** Optional audio of a word: a picker button when empty, a player row when a file is chosen. */
@Composable
fun PinSoundSection(
    sound: PlatformFile?,
    isPlaying: Boolean,
    hasOriginal: Boolean,
    onPlay: () -> Unit,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(title = "Audio", hint = originalHint(hasOriginal, "original audio"))

        if (sound == null) {
            PickButton(text = "Select audio", icon = Icons.Filled.GraphicEq, onClick = onPick)
            return@Column
        }

        Surface(
            shape = InnerShape,
            color = AppTheme.PrimaryColor.copy(alpha = TINT_ALPHA),
            border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = BORDER_ALPHA))
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onPlay,
                    enabled = isPlaying.not(),
                    shape = ButtonShape,
                    color = AppTheme.PrimaryColor,
                    modifier = Modifier.size((PLAY_BUTTON_SIZE * rememberScaleFactor()).dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.AutoMirrored.Filled.VolumeUp else Icons.Outlined.PlayArrow,
                            contentDescription = "Play sound",
                            tint = AppTheme.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = sound.name,
                    color = AppTheme.PrimaryText,
                    fontSize = rememberLabelFontSize(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                SquareIconButton(Icons.Outlined.Edit, "Change audio", onClick = onPick)
                SquareIconButton(Icons.Outlined.Delete, "Remove audio", onClick = onRemove)
            }
        }
    }
}

/** Optional image of a word: a tappable placeholder when empty, the preview with a remove button otherwise. */
@Composable
fun PinImageSection(
    image: PlatformFile?,
    hasOriginal: Boolean,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFullscreen by remember { mutableStateOf(false) }

    if (image != null && isFullscreen) {
        FullscreenImageDialog(image = image, onDismiss = { isFullscreen = false })
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(title = "Image", hint = originalHint(hasOriginal, "original image"))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((IMAGE_HEIGHT * rememberScaleFactor()).dp)
                .clip(InnerShape)
                .background(AppTheme.PrimaryColor.copy(alpha = TINT_ALPHA))
                .clickable(onClick = onPick),
            contentAlignment = Alignment.Center
        ) {
            if (image == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = AppTheme.PrimaryColor,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("Select image", color = AppTheme.PrimaryColor, fontSize = rememberLabelFontSize())
                }
                return@Box
            }

            ImageFromPlatformFile(
                file = image,
                modifier = Modifier.fillMaxSize(),
                contentDescription = "Selected image"
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SquareIconButton(Icons.Outlined.Fullscreen, "Show fullscreen", onClick = { isFullscreen = true })
                SquareIconButton(Icons.Outlined.Delete, "Remove image", onClick = onRemove)
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    hint: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = AppTheme.PrimaryText,
            fontSize = rememberLabelFontSize(),
            fontWeight = FontWeight.SemiBold
        )
        Text(text = "· $hint", color = AppTheme.SecondaryText, fontSize = rememberLabelFontSize())
    }
}

private fun originalHint(hasOriginal: Boolean, name: String): String {
    return if (hasOriginal) "optional, $name available" else "optional"
}

@Composable
private fun PickButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = InnerShape,
        border = BorderStroke(1.5.dp, AppTheme.PrimaryColor)
    ) {
        Icon(icon, contentDescription = null, tint = AppTheme.PrimaryColor, modifier = Modifier.size(20.dp))
        Text(
            text = text,
            color = AppTheme.PrimaryColor,
            fontSize = rememberFontSize() * 0.8f,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

/** Outlined rounded-square button with a single icon. */
@Composable
fun SquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val color = if (enabled) AppTheme.PrimaryColor else AppTheme.PrimaryColor.copy(alpha = DISABLED_ALPHA)

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size((SQUARE_BUTTON_SIZE * rememberScaleFactor()).dp),
        shape = ButtonShape,
        color = AppTheme.SecondaryBack.copy(alpha = if (enabled) 1f else 0.6f),
        border = BorderStroke(1.5.dp, color)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
