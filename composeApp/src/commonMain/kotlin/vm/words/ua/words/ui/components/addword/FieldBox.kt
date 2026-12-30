package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppColors

/** Outlined box with a small label above its value. */
@Composable
internal fun FieldBox(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .heightIn(min = AddWordFieldHeight.scaled())
            .background(AppColors.secondaryBack, AddWordCornerShape)
            .border(AddWordBorderWidth, AppColors.primaryColor, AddWordCornerShape)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = AppColors.primaryColor,
            style = captionTextStyle(),
            fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}
