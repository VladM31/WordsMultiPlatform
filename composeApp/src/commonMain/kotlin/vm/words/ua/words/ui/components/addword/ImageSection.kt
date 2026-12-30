package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import vm.words.ua.core.ui.AppColors
import vm.words.ua.core.ui.components.ImageFromPlatformFile

@Composable
internal fun ImageSection(
    image: PlatformFile?,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FormSection(title = "Image", modifier = modifier) {
        Text(
            text = "Custom Image",
            color = AppColors.primaryText,
            style = bodyTextStyle(),
            fontWeight = FontWeight.SemiBold,
        )
        AttachmentRow(
            fileName = image?.name,
            pickText = imagePickText(image),
            onPick = onPick,
            onRemove = onRemove,
        ) {
            ImagePreview(image)
        }
    }
}

private fun imagePickText(image: PlatformFile?): String {
    if (image == null) {
        return "Select Image"
    }
    return "Change Image"
}

@Composable
private fun ImagePreview(image: PlatformFile?) {
    if (image == null) {
        Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = null,
            tint = AppColors.primaryColor,
            modifier = Modifier.size(32.dp.scaled()),
        )
        return
    }
    ImageFromPlatformFile(file = image, modifier = Modifier.fillMaxSize())
}
