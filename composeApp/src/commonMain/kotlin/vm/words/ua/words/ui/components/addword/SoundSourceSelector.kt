package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppColors

/** Two-segment switch between a generated sound and a sound file of the user. */
@Composable
internal fun SoundSourceSelector(
    isGenerated: Boolean,
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp.scaled())
            .clip(AddWordCornerShape)
            .background(AppColors.secondaryBack)
            .border(AddWordBorderWidth, AppColors.primaryColor, AddWordCornerShape),
    ) {
        Segment(
            text = "Generate",
            icon = Icons.Filled.GraphicEq,
            isSelected = isGenerated,
            onClick = { onSelect(true) },
        )
        Segment(
            text = "Custom file",
            icon = Icons.Filled.FileUpload,
            isSelected = !isGenerated,
            onClick = { onSelect(false) },
        )
    }
}

@Composable
private fun RowScope.Segment(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val background = AppColors.primaryColor.takeIf { isSelected } ?: Color.Transparent
    val content = AppColors.primaryBack.takeIf { isSelected } ?: AppColors.primaryColor

    Row(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .background(background)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp.scaled()))
        Text(text = text, color = content, style = bodyTextStyle(), fontWeight = FontWeight.SemiBold)
    }
}
