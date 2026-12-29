package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.ui.components.LiquidGlassChip
import com.koining.cardpocket.ui.components.LuminousDialog
import com.koining.cardpocket.ui.components.LuminousRadius
import com.koining.cardpocket.ui.components.LuminousSwitch
import com.koining.cardpocket.ui.components.bleedHorizontal
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import java.util.Locale

@Composable
internal fun CountdownTimePickerDialog(
    initialTotalSeconds: Int,
    initialTaskLabel: String,
    initialAutoPomodoro: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (totalSeconds: Int, taskLabel: String, autoPomodoro: Boolean) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var hours by remember { mutableIntStateOf((initialTotalSeconds / 3600).coerceIn(0, 23)) }
    var minutes by remember { mutableIntStateOf(((initialTotalSeconds % 3600) / 60).coerceIn(0, 59)) }
    var seconds by remember { mutableIntStateOf((initialTotalSeconds % 60).coerceIn(0, 59)) }
    var taskText by remember { mutableStateOf(initialTaskLabel) }
    var autoPomodoro by remember { mutableStateOf(initialAutoPomodoro) }

    val presets = listOf(5 to "5分", 15 to "15分", 25 to "25分", 45 to "45分", 60 to "60分")
    val taskPresets = listOf("阅读", "写代码", "学习", "运动", "冥想", "工作")

    LuminousDialog(
        title = "设置倒计时",
        onDismissRequest = onDismiss,
        confirmText = "确定",
        confirmEnabled = (hours * 3600 + minutes * 60 + seconds) >= 10,
        dismissText = "取消",
        onConfirm = {
            onConfirm(hours * 3600 + minutes * 60 + seconds, taskText, autoPomodoro)
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .bleedHorizontal(20.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { (mins, label) ->
                    val selected = hours == mins / 60 && minutes == mins % 60 && seconds == 0
                    LiquidGlassChip(
                        label = label,
                        selected = selected,
                        onClick = {
                            hours = mins / 60
                            minutes = mins % 60
                            seconds = 0
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TimeUnitStepper("时", hours, 0, 23) { hours = it }
                TimeUnitStepper("分", minutes, 0, 59) { minutes = it }
                TimeUnitStepper("秒", seconds, 0, 59) { seconds = it }
            }

            // Task label presets (edge-to-edge scrolling) + custom short input
            Row(
                modifier = Modifier
                    .bleedHorizontal(20.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                taskPresets.forEach { label ->
                    val selected = taskText == label
                    LiquidGlassChip(
                        label = label,
                        selected = selected,
                        onClick = {
                            taskText = if (selected) "" else label
                        }
                    )
                }
            }

            val fieldBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF3F4F8)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(LuminousRadius.Inner))
                    .background(fieldBg)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (taskText.isEmpty()) {
                    Text(
                        text = "自定义任务名（可选，同步到实况通知）",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                BasicTextField(
                    value = taskText,
                    onValueChange = { if (it.length <= 10) taskText = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(Color(0xFF0066FF)),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Auto Pomodoro loop toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "自动循环番茄钟（25 / 5 分）",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LuminousSwitch(
                    checked = autoPomodoro,
                    onCheckedChange = { autoPomodoro = it }
                )
            }
        }
    }
}

@Composable
private fun TimeUnitStepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = { onChange(if (value >= max) min else value + 1) },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "增加$label",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
        Box(
            modifier = Modifier
                .width(56.dp)
                .clip(RoundedCornerShape(LuminousRadius.Inner))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = String.format(Locale.US, "%02d", value),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IconButton(
            onClick = { onChange(if (value <= min) max else value - 1) },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = "减少$label",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
