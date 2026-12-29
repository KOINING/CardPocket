package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.ui.components.LuminousDialog
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

data class DailyFocusPoint(
    val date: LocalDate,
    val minutes: Int
)

data class FocusStatsSummary(
    val todayMinutes: Int,
    val streakDays: Int,
    val monthTotalMinutes: Int,
    val last7Days: List<DailyFocusPoint>
)

/**
 * Pure calculator reading date-keyed focus minutes (LocalDate -> minutes)
 * so FocusStatsDialog and unit tests share exact computation logic.
 */
object FocusStatsCalculator {

    const val KEY_FOCUS_MINUTES_PREFIX = "focus_minutes_"

    fun parseMinutesMap(allPrefs: Map<String, *>): Map<LocalDate, Int> {
        val result = mutableMapOf<LocalDate, Int>()
        for ((key, value) in allPrefs) {
            if (!key.startsWith(KEY_FOCUS_MINUTES_PREFIX)) continue
            val dateStr = key.removePrefix(KEY_FOCUS_MINUTES_PREFIX)
            val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: continue
            val mins = (value as? Number)?.toInt() ?: continue
            if (mins > 0) {
                result[date] = mins
            }
        }
        return result
    }

    fun summarize(
        minutesByDate: Map<LocalDate, Int>,
        today: LocalDate = LocalDate.now(),
        displayMonth: YearMonth = YearMonth.from(today)
    ): FocusStatsSummary {
        val todayMinutes = minutesByDate[today] ?: 0

        // Current consecutive streak ending today (or yesterday if today is still 0)
        var cursor = if (todayMinutes > 0) today else today.minusDays(1)
        var streak = 0
        while ((minutesByDate[cursor] ?: 0) > 0) {
            streak += 1
            cursor = cursor.minusDays(1)
        }

        val monthTotal = minutesByDate.entries
            .filter { YearMonth.from(it.key) == displayMonth }
            .sumOf { it.value }

        val last7 = (6 downTo 0).map { daysAgo ->
            val d = today.minusDays(daysAgo.toLong())
            DailyFocusPoint(date = d, minutes = minutesByDate[d] ?: 0)
        }

        return FocusStatsSummary(
            todayMinutes = todayMinutes,
            streakDays = streak,
            monthTotalMinutes = monthTotal,
            last7Days = last7
        )
    }

    fun heatLevel(minutes: Int): Int = when {
        minutes <= 0 -> 0
        minutes < 25 -> 1
        minutes < 60 -> 2
        minutes < 120 -> 3
        else -> 4
    }
}

@Composable
fun FocusStatsDialog(
    minutesByDate: Map<LocalDate, Int>,
    today: LocalDate = LocalDate.now(),
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var displayMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(today) }
    val summary = remember(minutesByDate, today, displayMonth) {
        FocusStatsCalculator.summarize(minutesByDate, today = today, displayMonth = displayMonth)
    }

    val accentColor = Color(0xFF0EA5E9)
    val surfaceMuted = if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.05f)

    LuminousDialog(
        title = "专注统计",
        onDismissRequest = onDismiss,
        confirmText = "完成",
        dismissText = "",
        onConfirm = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 3 compact summary metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPillCard(
                    label = "今日",
                    value = "${summary.todayMinutes} 分",
                    bg = surfaceMuted,
                    modifier = Modifier.weight(1f)
                )
                StatPillCard(
                    label = "连续",
                    value = "${summary.streakDays} 天",
                    bg = surfaceMuted,
                    modifier = Modifier.weight(1f)
                )
                StatPillCard(
                    label = "本月",
                    value = "${summary.monthTotalMinutes} 分",
                    bg = surfaceMuted,
                    modifier = Modifier.weight(1f)
                )
            }

            // Last 7 days bar chart
            val max7 = (summary.last7Days.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(30)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "近 7 天",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    summary.last7Days.forEach { point ->
                        val ratio = (point.minutes.toFloat() / max7.toFloat()).coerceIn(0f, 1f)
                        val isToday = point.date == today
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(surfaceMuted),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (ratio > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(ratio.coerceAtLeast(0.10f))
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (isToday) accentColor else accentColor.copy(alpha = 0.65f)
                                            )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isToday) "今" else point.date.dayOfWeek.getDisplayName(
                                    TextStyle.NARROW,
                                    Locale.SIMPLIFIED_CHINESE
                                ),
                                fontSize = 10.sp,
                                color = if (isToday) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Monthly heatmap header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${displayMonth.year} 年 ${displayMonth.monthValue} 月",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { displayMonth = displayMonth.minusMonths(1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "上个月",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { displayMonth = displayMonth.plusMonths(1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "下个月",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Weekday labels (Mon..Sun)
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach { wd ->
                    Text(
                        text = wd,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Calendar heatmap grid
            val firstDay = displayMonth.atDay(1)
            val startOffset = firstDay.dayOfWeek.value - 1 // Mon = 0 .. Sun = 6
            val daysInMonth = displayMonth.lengthOfMonth()
            val totalCells = ((startOffset + daysInMonth + 6) / 7) * 7

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (rowStart in 0 until totalCells step 7) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until 7) {
                            val idx = rowStart + col
                            val dayNum = idx - startOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val cellDate = displayMonth.atDay(dayNum)
                                val mins = minutesByDate[cellDate] ?: 0
                                val level = FocusStatsCalculator.heatLevel(mins)
                                val cellBg = when (level) {
                                    0 -> surfaceMuted
                                    1 -> accentColor.copy(alpha = if (isDark) 0.28f else 0.22f)
                                    2 -> accentColor.copy(alpha = if (isDark) 0.50f else 0.44f)
                                    3 -> accentColor.copy(alpha = if (isDark) 0.72f else 0.68f)
                                    else -> accentColor
                                }
                                val textColor = when {
                                    level >= 3 -> Color.White
                                    cellDate == today -> accentColor
                                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                }
                                val isSelected = cellDate == selectedDate
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(cellBg)
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(
                                                    width = 1.4.dp,
                                                    color = accentColor,
                                                    shape = RoundedCornerShape(7.dp)
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable { selectedDate = cellDate },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        fontSize = 10.sp,
                                        fontWeight = if (cellDate == today || isSelected || level >= 2) FontWeight.SemiBold else FontWeight.Normal,
                                        color = textColor
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            selectedDate?.let { d ->
                val mins = minutesByDate[d] ?: 0
                val summaryLine = if (mins > 0) {
                    "${d.monthValue}月${d.dayOfMonth}日 · 专注 $mins 分钟"
                } else {
                    "${d.monthValue}月${d.dayOfMonth}日 · 未记录专注"
                }
                Text(
                    text = summaryLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun StatPillCard(
    label: String,
    value: String,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
