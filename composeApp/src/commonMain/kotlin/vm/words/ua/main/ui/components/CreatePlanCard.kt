package vm.words.ua.main.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize

private const val TITLE = "No learning plan yet"
private const val DESCRIPTION = "Pick languages, level and daily goal to track your progress and streak"

/** "No plan" card: the button goes below the text on phones and to the right on wide screens. */
@Composable
fun CreatePlanCard(
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = BigCardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = 0.2f)),
    ) {
        if (isWide) {
            WideCreatePlanContent(onCreate)
            return@Surface
        }
        PhoneCreatePlanContent(onCreate)
    }
}

@Composable
private fun WideCreatePlanContent(onCreate: () -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlanIcon(
            boxSize = rememberIconSize() * 1.5f,
            iconSize = rememberIconSize() * 1.2f,
            corner = 14.dp,
        )
        Spacer(Modifier.width(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = TITLE,
                color = AppTheme.PrimaryText,
                fontSize = rememberFontSize() * 1.2f,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = DESCRIPTION,
                color = AppTheme.SecondaryText,
                fontSize = rememberFontSize() * 0.85f,
                lineHeight = rememberFontSize() * 0.95f,
            )
        }
        Spacer(Modifier.width(20.dp))
        CreatePlanButton(onCreate)
    }
}

/** Phone design: icon and title in a row, full-width description, pill button on the left. */
@Composable
private fun PhoneCreatePlanContent(onCreate: () -> Unit) {
    Column(modifier = Modifier.padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PlanIcon(
                boxSize = rememberIconSize() * 1.1f,
                iconSize = rememberIconSize() * 0.8f,
                corner = 10.dp,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = TITLE,
                color = AppTheme.PrimaryText,
                fontSize = rememberFontSize() * 0.95f,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = DESCRIPTION,
            color = AppTheme.SecondaryText,
            fontSize = rememberFontSize() * 0.75f,
            lineHeight = rememberFontSize() * 0.9f,
        )
        Spacer(Modifier.height(10.dp))
        CreatePlanButton(onCreate)
    }
}

@Composable
private fun PlanIcon(
    boxSize: Dp,
    iconSize: Dp,
    corner: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(boxSize)
            .clip(RoundedCornerShape(corner))
            .background(AppTheme.PrimaryColor.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Filled.TrackChanges,
            contentDescription = null,
            tint = AppTheme.PrimaryColor,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun CreatePlanButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppTheme.PrimaryColor,
            contentColor = AppTheme.PrimaryBack,
        ),
    ) {
        Box(
            modifier = Modifier
                .size(rememberIconSize() * 0.9f)
                .clip(CircleShape)
                .background(AppTheme.PrimaryBack.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(rememberIconSize() * 0.6f))
        }
        Spacer(Modifier.width(10.dp))
        Text("Create plan", fontSize = rememberFontSize() * 0.75f, fontWeight = FontWeight.SemiBold)
    }
}
