package com.koining.cardpocket.ui.screens

import android.content.SharedPreferences
import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.data.MiniGamesEngine
import com.koining.cardpocket.data.SudokuEngine
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.LuminousRadius
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import java.time.LocalDate

internal const val KEY_SUDOKU_SAVED_STATE = "saved_sudoku_state"
internal const val KEY_SUDOKU_DAILY_DONE_DATE = "sudoku_daily_done_date"
internal const val KEY_SUDOKU_DAILY_STREAK = "sudoku_daily_streak"

@Composable
internal fun SudokuGameSection(
    prefs: SharedPreferences
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val today = remember { SudokuEngine.todayKey() }

    var state by remember {
        val saved = SudokuEngine.decodeState(prefs.getString(KEY_SUDOKU_SAVED_STATE, null))
        val valid = when {
            saved == null -> null
            saved.mode.isDaily && saved.dateKey != today -> SudokuEngine.newGame(SudokuEngine.Mode.DAILY)
            else -> saved
        }
        mutableStateOf(valid ?: SudokuEngine.newGame(SudokuEngine.Mode.EASY_9))
    }
    var sessionId by remember { mutableIntStateOf(0) }
    var selectedIndex by remember { mutableIntStateOf(state.values.indexOfFirst { it == 0 }.coerceAtLeast(0)) }
    var noteMode by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(state.elapsedMs) }
    var flashCells by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var dailyStreak by remember { mutableIntStateOf(prefs.getInt(KEY_SUDOKU_DAILY_STREAK, 0)) }
    var dailyDoneToday by remember { mutableStateOf(prefs.getString(KEY_SUDOKU_DAILY_DONE_DATE, "") == today) }
    var pendingMode by remember { mutableStateOf<SudokuEngine.Mode?>(null) }
    var pendingConfirmNewPuzzle by remember { mutableStateOf(false) }

    val startAnchor = remember(sessionId, state.isCompleted, state.isFailed) {
        if (!state.isCompleted && !state.isFailed) {
            SystemClock.elapsedRealtime() - elapsedMs
        } else {
            0L
        }
    }

    fun persist(next: SudokuEngine.SudokuState, currentElapsed: Long = elapsedMs) {
        val withTime = next.copy(elapsedMs = currentElapsed)
        prefs.edit().putString(KEY_SUDOKU_SAVED_STATE, SudokuEngine.encodeState(withTime)).apply()
    }

    val latestState by rememberUpdatedState(state)
    val latestElapsed by rememberUpdatedState(elapsedMs)
    DisposableEffect(Unit) {
        onDispose {
            if (!latestState.isCompleted && !latestState.isFailed) {
                persist(latestState, latestElapsed)
            }
        }
    }

    LaunchedEffect(sessionId, state.isCompleted, state.isFailed, startAnchor) {
        while (!state.isCompleted && !state.isFailed && startAnchor > 0L) {
            elapsedMs = (SystemClock.elapsedRealtime() - startAnchor).coerceAtLeast(0L)
            delay(250L)
        }
    }

    LaunchedEffect(flashCells) {
        if (flashCells.isNotEmpty()) {
            delay(520L)
            flashCells = emptySet()
        }
    }

    fun recordDailyComplete() {
        if (!state.mode.isDaily || dailyDoneToday) return
        val lastDate = prefs.getString(KEY_SUDOKU_DAILY_DONE_DATE, "")
        val yesterday = SudokuEngine.todayKey(LocalDate.now().minusDays(1))
        val newStreak = if (lastDate == yesterday) dailyStreak + 1 else 1
        dailyStreak = newStreak
        dailyDoneToday = true
        prefs.edit()
            .putString(KEY_SUDOKU_DAILY_DONE_DATE, today)
            .putInt(KEY_SUDOKU_DAILY_STREAK, newStreak)
            .apply()
    }

    fun startMode(mode: SudokuEngine.Mode) {
        elapsedMs = 0L
        sessionId++
        noteMode = false
        flashCells = emptySet()
        val fresh = SudokuEngine.newGame(mode)
        state = fresh
        selectedIndex = fresh.values.indexOfFirst { it == 0 }.coerceAtLeast(0)
        persist(fresh, 0L)
    }

    fun handleDigit(digit: Int) {
        if (state.isCompleted || state.isFailed) return
        if (noteMode) {
            val next = SudokuEngine.toggleNote(state, selectedIndex, digit)
            if (next != state) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                state = next
                persist(next)
            }
            return
        }
        val (next, isCorrect) = SudokuEngine.placeDigit(state, selectedIndex, digit)
        if (next == state) return
        if (isCorrect) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val completedGroup = SudokuEngine.completedGroupsAfterMove(next, selectedIndex)
            if (completedGroup.isNotEmpty()) {
                flashCells = completedGroup
            }
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        state = next
        if (next.isCompleted) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            recordDailyComplete()
        }
        persist(next)
    }

    val conflicts = remember(state.values, state.solution, state.mode) {
        SudokuEngine.conflictIndices(state) + SudokuEngine.wrongIndices(state)
    }
    val peers = remember(selectedIndex, state.mode) { SudokuEngine.peerIndices(selectedIndex, state.mode) }
    val selectedValue = state.values.getOrNull(selectedIndex) ?: 0
    val n = state.size

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Mode chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SudokuEngine.Mode.entries.forEach { mode ->
                val selected = state.mode == mode
                val bg = when {
                    selected -> Color(0xFF6366F1)
                    isDark -> Color(0xFF232328)
                    else -> Color.White
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .luminousSurface(
                            shape = CircleShape,
                            isDark = if (selected) true else isDark,
                            backgroundColor = bg,
                            intensity = if (selected) 0.65f else 0.78f
                        )
                        .clickable {
                            if (state.mode != mode) {
                                val hasProgress = !state.isCompleted && !state.isFailed &&
                                    (state.values != state.puzzle || state.notes.any { it.isNotEmpty() })
                                if (hasProgress) pendingMode = mode else startMode(mode)
                            }
                        }
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (mode.isDaily && dailyDoneToday) "今日✓" else mode.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }

        // Compact status bar (mistakes / timer / streak)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniStatCard(
                label = "容错",
                value = "${(state.maxMistakes - state.mistakes).coerceAtLeast(0)}/${state.maxMistakes}",
                accent = if (state.mistakes > 0) Color(0xFFEF4444) else Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                label = "用时",
                value = MiniGamesEngine.formatElapsedSeconds(elapsedMs),
                accent = if (!state.isCompleted && !state.isFailed) Color(0xFF6366F1) else null,
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                label = if (state.mode.isDaily) "连续打卡" else "提示",
                value = if (state.mode.isDaily) "${dailyStreak}天" else "${state.hintsLeft}次",
                accent = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f)
            )
        }

        // Sudoku Board
        val boardLineColor = if (isDark) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.22f)
        val thinLineColor = if (isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.07f)

        LiquidGlassCard(shape = RoundedCornerShape(LuminousRadius.Card)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF18181D) else Color.White)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    for (r in 0 until n) {
                        val isThickTop = r > 0 && r % state.mode.boxRows == 0
                        if (r > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (isThickTop) 1.6.dp else 0.7.dp)
                                    .background(if (isThickTop) boardLineColor else thinLineColor)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            for (c in 0 until n) {
                                val isThickLeft = c > 0 && c % state.mode.boxCols == 0
                                if (c > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(if (isThickLeft) 1.6.dp else 0.7.dp)
                                            .background(if (isThickLeft) boardLineColor else thinLineColor)
                                    )
                                }
                                val idx = r * n + c
                                val value = state.values[idx]
                                val isSelected = idx == selectedIndex
                                val isSameValue = selectedValue != 0 && value == selectedValue
                                val isPeer = idx in peers
                                val isConflict = idx in conflicts
                                val isFlashing = idx in flashCells
                                val isGiven = state.isGiven(idx)

                                val targetBg = when {
                                    isFlashing -> Color(0xFF10B981).copy(alpha = if (isDark) 0.34f else 0.24f)
                                    isSelected -> Color(0xFF6366F1).copy(alpha = if (isDark) 0.38f else 0.22f)
                                    isSameValue -> Color(0xFF6366F1).copy(alpha = if (isDark) 0.22f else 0.12f)
                                    isPeer -> if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFF6366F1).copy(alpha = 0.05f)
                                    else -> Color.Transparent
                                }
                                val animatedBg by animateColorAsState(
                                    targetValue = targetBg,
                                    animationSpec = tween(140),
                                    label = "sudoku_cell_bg"
                                )
                                val textColor = when {
                                    isConflict -> Color(0xFFEF4444)
                                    isGiven -> MaterialTheme.colorScheme.onSurface
                                    else -> if (isDark) Color(0xFF93C5FD) else Color(0xFF2563EB)
                                }

                                val cellShape = RoundedCornerShape(
                                    topStart = if (r == 0 && c == 0) 12.dp else 0.dp,
                                    topEnd = if (r == 0 && c == n - 1) 12.dp else 0.dp,
                                    bottomStart = if (r == n - 1 && c == 0) 12.dp else 0.dp,
                                    bottomEnd = if (r == n - 1 && c == n - 1) 12.dp else 0.dp
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(cellShape)
                                        .background(animatedBg)
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(
                                                    width = 1.5.dp,
                                                    color = Color(0xFF6366F1).copy(alpha = if (isDark) 0.85f else 0.72f),
                                                    shape = cellShape
                                                )
                                            } else Modifier
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { selectedIndex = idx },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (value != 0) {
                                        Text(
                                            text = value.toString(),
                                            fontSize = if (n == 6) 22.sp else 17.sp,
                                            fontWeight = if (isGiven) FontWeight.Bold else FontWeight.SemiBold,
                                            fontFamily = FontFamily.Monospace,
                                            color = textColor
                                        )
                                    } else {
                                        val noteSet = state.notes[idx]
                                        if (noteSet.isNotEmpty()) {
                                            SudokuNotesGrid(
                                                size = n,
                                                notes = noteSet,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action row: Undo / Erase / Note / Hint
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SudokuActionPill(
                icon = Icons.AutoMirrored.Filled.Undo,
                label = "撤销",
                enabled = state.undoStack.isNotEmpty() && !state.isCompleted && !state.isFailed,
                modifier = Modifier.weight(1f),
                onClick = {
                    val next = SudokuEngine.undo(state)
                    if (next != state) {
                        state = next
                        persist(next)
                    }
                }
            )
            SudokuActionPill(
                icon = Icons.AutoMirrored.Filled.Backspace,
                label = "擦除",
                enabled = !state.isCompleted && !state.isFailed,
                modifier = Modifier.weight(1f),
                onClick = {
                    val next = SudokuEngine.eraseCell(state, selectedIndex)
                    if (next != state) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        state = next
                        persist(next)
                    }
                }
            )
            SudokuActionPill(
                icon = Icons.Filled.Edit,
                label = if (noteMode) "草稿开" else "草稿",
                active = noteMode,
                enabled = !state.isCompleted && !state.isFailed,
                modifier = Modifier.weight(1f),
                onClick = { noteMode = !noteMode }
            )
            SudokuActionPill(
                icon = Icons.Filled.Lightbulb,
                label = "提示(${state.hintsLeft})",
                enabled = state.hintsLeft > 0 && !state.isCompleted && !state.isFailed,
                modifier = Modifier.weight(1f),
                onClick = {
                    val (next, filledIdx) = SudokuEngine.applyHint(state, selectedIndex)
                    if (filledIdx != null) {
                        selectedIndex = filledIdx
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        state = next
                        if (next.isCompleted) recordDailyComplete()
                        persist(next)
                    }
                }
            )
        }

        // Number keypad (spacious 2 rows of 5+4 for 9x9, single row for 6x6)
        val keypadRows = remember(n) {
            if (n == 9) listOf(1..5, 6..9) else listOf(1..n)
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            keypadRows.forEach { range ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    range.forEach { digit ->
                        val left = state.remainingCount(digit)
                        val completedDigit = left == 0 && !noteMode
                        val keyShape = RoundedCornerShape(12.dp)
                        val keyBg = when {
                            noteMode -> if (isDark) Color(0xFF28263A) else Color(0xFFF3F1FF)
                            isDark -> Color(0xFF232328)
                            else -> Color.White
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .luminousSurface(
                                    shape = keyShape,
                                    isDark = isDark,
                                    backgroundColor = keyBg,
                                    intensity = if (completedDigit) 0.28f else 0.85f
                                )
                                .then(
                                    if (noteMode) {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = Color(0xFF6366F1).copy(alpha = 0.48f),
                                            shape = keyShape
                                        )
                                    } else Modifier
                                )
                                .clickable(enabled = !state.isCompleted && !state.isFailed && (!completedDigit || noteMode)) {
                                    handleDigit(digit)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = digit.toString(),
                                    fontSize = if (noteMode) 16.sp else 18.sp,
                                    fontWeight = if (noteMode) FontWeight.Medium else FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = when {
                                        noteMode -> Color(0xFF6366F1)
                                        else -> MaterialTheme.colorScheme.onSurface.copy(
                                            alpha = if (completedDigit) 0.25f else 0.95f
                                        )
                                    }
                                )
                                if (noteMode) {
                                    Text(
                                        text = "草稿",
                                        fontSize = 8.sp,
                                        color = Color(0xFF6366F1).copy(alpha = 0.72f),
                                        lineHeight = 9.sp
                                    )
                                } else if (left > 0) {
                                    Text(
                                        text = left.toString(),
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        lineHeight = 9.sp
                                    )
                                }
                            }
                        }
                    }
                    if (n == 9 && range.count() == 4) {
                        Spacer(modifier = Modifier.weight(0.5f))
                    }
                }
            }
        }

        // Restart / New puzzle row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.isFailed) {
                LuminousPillButton(
                    text = "重开本局",
                    height = 40.dp,
                    onClick = {
                        elapsedMs = 0L
                        sessionId++
                        val reset = SudokuEngine.restartCurrentPuzzle(state)
                        state = reset
                        persist(reset, 0L)
                    }
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            LuminousPillButton(
                text = if (state.mode.isDaily) "重玩今日题" else "换一题",
                leadingIcon = Icons.Filled.Refresh,
                height = 40.dp,
                onClick = {
                    val hasProgress = !state.isCompleted && !state.isFailed &&
                        (state.values != state.puzzle || state.notes.any { it.isNotEmpty() })
                    if (hasProgress) {
                        pendingConfirmNewPuzzle = true
                    } else if (state.mode.isDaily) {
                        elapsedMs = 0L
                        sessionId++
                        val reset = SudokuEngine.restartCurrentPuzzle(state)
                        state = reset
                        persist(reset, 0L)
                    } else {
                        startMode(state.mode)
                    }
                }
            )
        }

        Text(
            text = when {
                state.isCompleted -> if (state.mode.isDaily) {
                    "今日一题完成！用时 ${MiniGamesEngine.formatElapsedSeconds(elapsedMs)} · 已连续 $dailyStreak 天"
                } else {
                    "通关成功！用时 ${MiniGamesEngine.formatElapsedSeconds(elapsedMs)}"
                }
                state.isFailed -> "容错次数已用尽，可重开本局或换一题"
                noteMode -> "草稿模式：点数字标记候选，填正式数时自动清理同行同列同宫"
                else -> "点击格子填入数字，相同数字与同行同列同宫自动高亮"
            },
            style = MaterialTheme.typography.bodySmall,
            color = when {
                state.isCompleted -> Color(0xFF10B981)
                state.isFailed -> Color(0xFFEF4444)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        val confirmTargetMode = pendingMode
        if (confirmTargetMode != null) {
            MiniGameConfirmDialog(
                title = "切换模式？",
                message = "当前题目尚未完成，切换到「${confirmTargetMode.label}」将放弃当前进度。",
                onConfirm = {
                    pendingMode = null
                    startMode(confirmTargetMode)
                },
                onDismiss = { pendingMode = null }
            )
        }

        if (pendingConfirmNewPuzzle) {
            MiniGameConfirmDialog(
                title = if (state.mode.isDaily) "重玩今日一题？" else "换一题？",
                message = "当前填写进度和草稿将被清空，确定继续吗？",
                onConfirm = {
                    pendingConfirmNewPuzzle = false
                    if (state.mode.isDaily) {
                        elapsedMs = 0L
                        sessionId++
                        val reset = SudokuEngine.restartCurrentPuzzle(state)
                        state = reset
                        persist(reset, 0L)
                    } else {
                        startMode(state.mode)
                    }
                },
                onDismiss = { pendingConfirmNewPuzzle = false }
            )
        }
    }
}

@Composable
private fun SudokuNotesGrid(
    size: Int,
    notes: Set<Int>,
    color: Color
) {
    val rows = if (size == 6) 2 else 3
    val cols = 3
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(2.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        for (r in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (c in 0 until cols) {
                    val d = r * cols + c + 1
                    Text(
                        text = if (d in notes) d.toString() else " ",
                        fontSize = if (size == 6) 9.sp else 7.sp,
                        lineHeight = if (size == 6) 10.sp else 8.sp,
                        fontFamily = FontFamily.Monospace,
                        color = color
                    )
                }
            }
        }
    }
}

@Composable
private fun SudokuActionPill(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val bg = when {
        active -> Color(0xFF6366F1)
        isDark -> Color(0xFF232328)
        else -> Color.White
    }
    val fg = when {
        active -> Color.White
        enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
    }
    Column(
        modifier = modifier
            .height(50.dp)
            .luminousSurface(
                shape = RoundedCornerShape(14.dp),
                isDark = if (active) true else isDark,
                backgroundColor = bg,
                intensity = if (enabled) 0.8f else 0.35f
            )
            .clickable(enabled = enabled) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            color = fg,
            maxLines = 1
        )
    }
}
