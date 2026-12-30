package vm.words.ua.main.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberLabelFontSize

/** Scales of the header, chosen once by the screen width. */
private data class HeaderSpec(
    val greetingScale: Float,
    val avatarScale: Float,
)

private fun headerSpec(isWide: Boolean): HeaderSpec {
    if (isWide) {
        return HeaderSpec(greetingScale = 0.9f, avatarScale = 1.5f)
    }
    return HeaderSpec(greetingScale = 0.65f, avatarScale = 1.25f)
}

@Composable
fun HomeHeader(
    dateLabel: String,
    greeting: String,
    initials: String,
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false
) {
    val spec = headerSpec(isWide)
    var menuExpanded by remember { mutableStateOf(false) }
    val greetingFontSize = rememberFontSize() * spec.greetingScale

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dateLabel,
                color = AppTheme.PrimaryColor,
                fontSize = rememberLabelFontSize(),
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = greeting,
                color = AppTheme.PrimaryText,
                fontSize = greetingFontSize,
                lineHeight = greetingFontSize * 1.1,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
        }
        Spacer(Modifier.width(12.dp))
        Box {
            Box(
                modifier = Modifier
                    .size(rememberIconSize() * spec.avatarScale)
                    .clip(CircleShape)
                    .background(AppTheme.PrimaryColor)
                    .clickable { menuExpanded = true },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = AppTheme.PrimaryBack,
                    fontSize = rememberFontSize() * 0.75f,
                    fontWeight = FontWeight.Bold
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = AppTheme.SecondaryBack
            ) {
                DropdownMenuItem(
                    text = { Text("Profile", color = AppTheme.PrimaryText, fontSize = rememberFontSize() * 0.7f) },
                    leadingIcon = { Icon(Icons.Filled.Person, null, tint = AppTheme.PrimaryColor) },
                    onClick = {
                        menuExpanded = false
                        onProfileClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Logout", color = AppTheme.PrimaryText, fontSize = rememberFontSize() * 0.7f) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = AppTheme.PrimaryColor) },
                    onClick = {
                        menuExpanded = false
                        onLogoutClick()
                    }
                )
            }
        }
    }
}
