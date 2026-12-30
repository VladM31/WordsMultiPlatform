package vm.words.ua.playlist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberLabelFontSize
import vm.words.ua.core.utils.toFormatDateTime

private const val BACKGROUND_ALPHA = 0.1f
private val IconSize = 18.dp

/** Tells that the screen shows data of the device and cannot change anything. */
@Composable
fun OfflineNotice(
    savedAt: Instant?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.PrimaryColor.copy(alpha = BACKGROUND_ALPHA))
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.CloudOff,
            contentDescription = null,
            tint = AppTheme.PrimaryColor,
            modifier = Modifier.size(IconSize)
        )
        Text(
            text = savedAt?.let { "Offline copy of ${it.toFormatDateTime()}" } ?: "Offline",
            color = AppTheme.PrimaryColor,
            fontSize = rememberLabelFontSize()
        )
    }
}
