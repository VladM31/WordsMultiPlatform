package vm.words.ua.words.ui.components.addword

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppColors

private val BUTTON_HEIGHT = 37.dp
private val WIDE_BUTTON_WIDTH = 260.dp
private const val DIVIDER_ALPHA = 0.15f

/** The divider and the "Add" button: full width on phones, at the end of the content on wide windows. */
@Composable
internal fun AddWordBottomBar(
    spec: AddWordLayoutSpec,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalDivider(color = AppColors.primaryColor.copy(alpha = DIVIDER_ALPHA))
        Box(
            modifier = Modifier
                .widthIn(max = spec.maxWidth)
                .fillMaxWidth()
                .padding(horizontal = spec.sidePadding, vertical = 14.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Button(
                onClick = onAdd,
                modifier = buttonWidth(spec).height(BUTTON_HEIGHT.scaled()),
                // the default vertical padding would clip the label of a button this low
                contentPadding = PaddingValues(horizontal = 24.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.primaryColor,
                    contentColor = AppColors.primaryBack,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp.scaled())
                )
                Text(
                    text = "Add",
                    style = buttonTextStyle(),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun buttonWidth(spec: AddWordLayoutSpec): Modifier {
    if (spec.isWide) {
        return Modifier.width(WIDE_BUTTON_WIDTH.scaled())
    }
    return Modifier.fillMaxWidth()
}
