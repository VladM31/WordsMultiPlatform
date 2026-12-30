package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppColors

/** A preview tile with the file name, a button that picks the file and a button that removes it. */
@Composable
internal fun AttachmentRow(
    fileName: String?,
    pickText: String,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(92.dp.scaled())
                .clip(AddWordCornerShape)
                .background(AppColors.primaryColor.copy(alpha = ADD_WORD_TINT_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            preview()
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            fileName?.let {
                Text(
                    text = it,
                    color = AppColors.primaryText,
                    style = secondaryTextStyle(),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PickButton(text = pickText, onClick = onPick, modifier = Modifier.weight(1f))
                if (fileName != null) {
                    OutlinedSquareButton(
                        icon = Icons.Outlined.Delete,
                        contentDescription = "Remove",
                        onClick = onRemove,
                    )
                }
            }
        }
    }
}

@Composable
private fun PickButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(AddWordButtonHeight.scaled())
            .clip(AddWordCornerShape)
            .background(AppColors.secondaryBack)
            .border(AddWordBorderWidth, AppColors.primaryColor, AddWordCornerShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = AppColors.primaryColor,
            style = secondaryTextStyle(),
            fontWeight = FontWeight.SemiBold
        )
    }
}
