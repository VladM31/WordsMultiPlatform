package vm.words.ua.learning.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import vm.words.ua.core.domain.models.enums.CEFR
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.utils.rememberFontSize

private val PlanCardShape = RoundedCornerShape(24.dp)
private val PlanTileShape = RoundedCornerShape(16.dp)

/** Базовая карточка экрана плана. */
@Composable
fun PlanSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = PlanCardShape,
        color = AppTheme.SecondaryBack,
        border = BorderStroke(1.dp, AppTheme.PrimaryColor.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), content = content)
    }
}

/** Заголовок карточки: иконка и название. */
@Composable
fun PlanCardTitle(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = AppTheme.PrimaryColor, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            color = AppTheme.PrimaryColor,
            fontSize = rememberFontSize() * 0.7f,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Круглая кнопка с контуром (назад, +, −). */
@Composable
fun PlanRoundButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    enabled: Boolean = true
) {
    val color = if (enabled) AppTheme.PrimaryColor else AppTheme.PrimaryDisable
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, color, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = color, modifier = Modifier.size(size * 0.5f))
    }
}

enum class PillStyle { OUTLINED, FILLED, TINTED }

/** Скруглённая «таблетка» с текстом: язык, уровень, быстрый выбор числа слов. */
@Composable
fun PlanPill(
    text: String,
    style: PillStyle,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    fontSize: TextUnit = rememberFontSize() * 0.65f
) {
    val styled = when (style) {
        PillStyle.OUTLINED -> modifier.clip(CircleShape).border(1.5.dp, AppTheme.PrimaryColor, CircleShape)
        PillStyle.FILLED -> modifier.clip(CircleShape).background(AppTheme.PrimaryColor)
        PillStyle.TINTED -> modifier.clip(CircleShape).background(AppTheme.PrimaryColor.copy(alpha = 0.12f))
    }
    Text(
        text = text,
        color = if (style == PillStyle.FILLED) AppTheme.PrimaryBack else AppTheme.PrimaryText,
        fontSize = fontSize,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        modifier = styled
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 18.dp, vertical = 8.dp)
    )
}

/** Кольцо прогресса за сегодня с подписью «done/total» внутри. */
@Composable
fun PlanGoalRing(
    done: Int,
    total: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    ringSize: Dp = 200.dp
) {
    val progress = if (total <= 0) 0f else (done.toFloat() / total).coerceIn(0f, 1f)
    val track = accent.copy(alpha = 0.15f)
    Box(modifier = modifier.size(ringSize), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = size.minDimension * 0.09f
            val topLeft = Offset(stroke / 2, stroke / 2)
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke)
            )
            if (progress > 0f) {
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$done/$total",
                color = AppTheme.PrimaryText,
                fontSize = (ringSize.value * 0.22f).sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "words today",
                color = AppTheme.SecondaryText,
                fontSize = (ringSize.value * 0.075f).sp
            )
        }
    }
}

/** Плитка статистики: иконка, число и подпись. */
@Composable
fun PlanStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    PlanSurface(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppTheme.PrimaryColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = AppTheme.PrimaryColor, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = value,
            color = AppTheme.PrimaryText,
            fontSize = rememberFontSize() * 1.1f,
            fontWeight = FontWeight.Bold
        )
        Text(text = label, color = AppTheme.SecondaryText, fontSize = rememberFontSize() * 0.55f)
    }
}

/** Плитка уровня CEFR с описанием; выбранная заливается акцентным цветом. */
@Composable
fun PlanLevelTile(
    cefr: CEFR,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = if (selected) AppTheme.PrimaryBack else AppTheme.PrimaryText
    Row(
        modifier = modifier
            .clip(PlanTileShape)
            .background(if (selected) AppTheme.PrimaryColor else Color.Transparent)
            .border(
                1.5.dp,
                if (selected) AppTheme.PrimaryColor else AppTheme.PrimaryColor.copy(alpha = 0.25f),
                PlanTileShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = cefr.name,
                color = textColor,
                fontSize = rememberFontSize() * 0.9f,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = cefr.description(),
                color = textColor.copy(alpha = 0.85f),
                fontSize = rememberFontSize() * 0.55f,
                maxLines = 1
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AppTheme.PrimaryBack.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = AppTheme.PrimaryBack,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/** Выпадающий список с подписью над ним. */
@Composable
fun <T> PlanDropdown(
    label: String,
    value: T,
    items: List<T>,
    toLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        Text(
            text = label,
            color = AppTheme.SecondaryText,
            fontSize = rememberFontSize() * 0.55f,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .border(1.5.dp, AppTheme.PrimaryColor, CircleShape)
                    .clickable { expanded = true }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = toLabel(value),
                    color = AppTheme.PrimaryText,
                    fontSize = rememberFontSize() * 0.8f,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = AppTheme.PrimaryColor)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(AppTheme.SecondaryBack)
            ) {
                items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(toLabel(item), color = AppTheme.PrimaryText) },
                        onClick = {
                            expanded = false
                            onSelect(item)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Сетка из [columns] колонок строками одинаковой высоты. Если [stretchLast], одинокий элемент
 * в последней строке занимает всю ширину, иначе остаётся пустое место справа.
 */
@Composable
fun <T> PlanGrid(
    items: List<T>,
    columns: Int,
    gap: Dp,
    modifier: Modifier = Modifier,
    stretchLast: Boolean = false,
    itemContent: @Composable (item: T, modifier: Modifier) -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        items.chunked(columns).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                row.forEach { item -> itemContent(item, Modifier.weight(1f).fillMaxHeight()) }
                if (!stretchLast) {
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

private fun CEFR.description(): String = when (this) {
    CEFR.A1 -> "Beginner"
    CEFR.A2 -> "Elementary"
    CEFR.B1 -> "Intermediate"
    CEFR.B2 -> "Upper-intermediate"
    CEFR.C1 -> "Advanced"
    CEFR.C2 -> "Proficient"
}

/** «Nov 22, 2026» */
fun Instant.toPlanDate(): String {
    val date = toLocalDateTime(TimeZone.currentSystemDefault()).date
    val month = date.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
    return "$month ${date.dayOfMonth}, ${date.year}"
}
