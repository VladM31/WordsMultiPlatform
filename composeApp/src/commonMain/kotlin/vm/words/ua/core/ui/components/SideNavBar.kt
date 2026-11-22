package vm.words.ua.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberScaleFactor
import vm.words.ua.navigation.Screen
import vm.words.ua.utils.hints.ui.utils.ViewHintStep
import vm.words.ua.utils.hints.ui.utils.viewHint

/** Боковая навигация для широких окон (десктоп), замена [BottomNavBar]. */
@Composable
fun SideNavBar(
    currentRoute: Screen,
    modifier: Modifier = Modifier,
    playListHintStep: ViewHintStep? = null,
    homeHintStep: ViewHintStep? = null,
    settingHintStep: ViewHintStep? = null,
    currentHintStep: ViewHintStep? = null,
    onNavigate: (Screen) -> Unit,
) {
    Row(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width((240 * rememberScaleFactor()).dp)
                .fillMaxHeight()
                .background(AppTheme.PrimaryBack)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Study Words",
                color = AppTheme.PrimaryColor,
                fontSize = rememberFontSize() * 0.8f,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(start = 8.dp, bottom = 24.dp)
            )
            SideItem(
                Icons.AutoMirrored.Filled.Article, "Playlists", Screen.PlayList, currentRoute,
                playListHintStep?.let { Modifier.viewHint(it, currentHintStep) } ?: Modifier, onNavigate
            )
            SideItem(
                Icons.Filled.Home, "Home", Screen.Home, currentRoute,
                homeHintStep?.let { Modifier.viewHint(it, currentHintStep) } ?: Modifier, onNavigate
            )
            SideItem(
                Icons.Filled.Settings, "Settings", Screen.Settings, currentRoute,
                settingHintStep?.let { Modifier.viewHint(it, currentHintStep) } ?: Modifier, onNavigate
            )
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(AppTheme.PrimaryColor.copy(alpha = 0.15f))
        )
    }
}

@Composable
private fun SideItem(
    icon: ImageVector,
    text: String,
    thisScreen: Screen,
    currentScreen: Screen,
    modifier: Modifier,
    onNavigate: (Screen) -> Unit
) {
    val isSelected = thisScreen == currentScreen
    val contentColor = if (isSelected) AppTheme.PrimaryBack else AppTheme.PrimaryText
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(if (isSelected) AppTheme.PrimaryColor else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(enabled = !isSelected) { onNavigate(thisScreen) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = text, tint = contentColor, modifier = Modifier.size(rememberIconSize() * 0.6f))
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            color = contentColor,
            fontSize = rememberFontSize() * 0.75f,
            maxLines = 1,
            softWrap = false,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
