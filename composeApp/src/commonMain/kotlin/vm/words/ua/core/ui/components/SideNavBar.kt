package vm.words.ua.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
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
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize
import vm.words.ua.core.utils.rememberIconSize
import vm.words.ua.core.utils.rememberScaleFactor
import vm.words.ua.navigation.Screen
import vm.words.ua.utils.hints.ui.utils.ViewHintStep
import vm.words.ua.utils.hints.ui.utils.viewHint

private val CompactRailWidth = 84.dp

/**
 * Боковая навигация, замена [BottomNavBar].
 * [compact] — узкая панель только с иконками (телефон/планшет в альбомной ориентации).
 * [onRight] — панель справа от контента (разделитель рисуется с внутренней стороны).
 * [onSwapSide] — если задан, внизу показывается мини-кнопка смены стороны.
 */
@Composable
fun SideNavBar(
    currentRoute: Screen,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onRight: Boolean = false,
    onSwapSide: (() -> Unit)? = null,
    playListHintStep: ViewHintStep? = null,
    homeHintStep: ViewHintStep? = null,
    settingHintStep: ViewHintStep? = null,
    currentHintStep: ViewHintStep? = null,
    onNavigate: (Screen) -> Unit,
) {
    val width = if (compact) CompactRailWidth else (200 * rememberScaleFactor().coerceAtMost(1.2f)).dp
    val horizontalPadding = if (compact) 8.dp else 16.dp
    val verticalPadding = if (compact) 8.dp else 24.dp

    Row(modifier = modifier.fillMaxHeight()) {
        if (onRight) Divider()
        Column(
            modifier = Modifier
                .width(width)
                .fillMaxHeight()
                .background(AppTheme.PrimaryBack)
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start
        ) {
            if (!compact) {
                Text(
                    text = "Study Words",
                    color = AppTheme.PrimaryColor,
                    fontSize = rememberFontSize() * 0.6f,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(start = 8.dp, bottom = 24.dp)
                )
            }
            // Пункты прокручиваются, если высоты (альбомная ориентация) не хватает
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(
                    8.dp,
                    if (compact) Alignment.CenterVertically else Alignment.Top
                ),
                horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start
            ) {
                SideItem(
                    Icons.AutoMirrored.Filled.Article, "Playlists", Screen.PlayList, currentRoute, compact,
                    playListHintStep?.let { Modifier.viewHint(it, currentHintStep) } ?: Modifier, onNavigate
                )
                SideItem(
                    Icons.Filled.Home, "Home", Screen.Home, currentRoute, compact,
                    homeHintStep?.let { Modifier.viewHint(it, currentHintStep) } ?: Modifier, onNavigate
                )
                SideItem(
                    Icons.Filled.Settings, "Settings", Screen.Settings, currentRoute, compact,
                    settingHintStep?.let { Modifier.viewHint(it, currentHintStep) } ?: Modifier, onNavigate
                )
            }
            if (onSwapSide != null) {
                SwapSideButton(
                    onClick = onSwapSide,
                    modifier = Modifier.align(if (compact) Alignment.CenterHorizontally else Alignment.End)
                )
            }
        }
        if (!onRight) Divider()
    }
}

@Composable
private fun Divider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(AppTheme.PrimaryColor.copy(alpha = 0.15f))
    )
}

/** Мини-кнопка: переносит панель навигации на другую сторону экрана. */
@Composable
private fun SwapSideButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.SwapHoriz,
            contentDescription = "Move navigation to the other side",
            tint = AppTheme.PrimaryDisable,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun SideItem(
    icon: ImageVector,
    text: String,
    thisScreen: Screen,
    currentScreen: Screen,
    compact: Boolean,
    modifier: Modifier,
    onNavigate: (Screen) -> Unit
) {
    val isSelected = thisScreen == currentScreen
    val contentColor = if (isSelected) AppTheme.PrimaryBack else AppTheme.PrimaryText
    val background = if (isSelected) AppTheme.PrimaryColor else Color.Transparent

    if (compact) {
        Box(
            modifier = modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(background)
                .clickable(enabled = !isSelected) { onNavigate(thisScreen) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = text,
                tint = contentColor,
                modifier = Modifier.size(rememberIconSize() * 0.75f)
            )
        }
        return
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = !isSelected) { onNavigate(thisScreen) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = text, tint = contentColor, modifier = Modifier.size(rememberIconSize() * 0.5f))
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            color = contentColor,
            fontSize = rememberFontSize() * 0.6f,
            maxLines = 1,
            softWrap = false,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
