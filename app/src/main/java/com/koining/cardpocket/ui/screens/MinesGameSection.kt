package com.koining.cardpocket.ui.screens

import android.content.SharedPreferences
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.R
import com.koining.cardpocket.data.MinesEngine
import com.koining.cardpocket.data.MiniGamesEngine
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.LuminousRadius
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay

internal const val KEY_MINES_SAVED_STATE = "saved_mines_state"
internal const val KEY_MINES_BEST_PREFIX = "best_mines_ms_"
internal const val KEY_MINES_SHIELD_ENABLED = "mines_shield_enabled"

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MinesGameSection(
    prefs: SharedPreferences
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current

    var shieldEnabled by remember {
        mutableStateOf(prefs.getBoolean(KEY_MINES_SHIELD_ENABLED, true))
    }
    var state by remember {
        mutableStateOf(
            MinesEngine.decodeState(prefs.getString(KEY_MINES_SAVED_STATE, null))
                ?: MinesEngine.newGame(MinesEngine.Difficulty.STANDARD, shieldEnabled)
        )
    }
    var sessionId by remember { mutableIntStateOf(0) }
    var flagMode by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(state.elapsedMs) }
    var bestMs by remember(state.difficulty) {
        mutableLongStateOf(prefs.getLong("$KEY_MINES_BEST_PREFIX${state.difficulty.name}", 0L))
    }
    var shieldToastVisible by remember { mutableStateOf(false) }
    var isNewBest by remember { mutableStateOf(false) }
    var pendingDifficulty by remember { mutableStateOf<MinesEngine.Difficulty?>(null) }

    val startAnchor = remember(sessionId, state.status) {
        if (state.status == MinesEngine.GameStatus.PLAYING) {
            SystemClock.elapsedRealtime() - elapsedMs
        } else {
            0L
        }
    }

    fun persist(next: MinesEngine.MinesState, currentElapsed: Long = elapsedMs) {
        val withTime = next.copy(elapsedMs = currentElapsed)
        prefs.edit().putString(KEY_MINES_SAVED_STATE, MinesEngine.encodeState(withTime)).apply()
    }

    val latestState by rememberUpdatedState(state)
    val latestElapsed by rememberUpdatedState(elapsedMs)
    DisposableEffect(Unit) {
        onDispose {
            if (latestState.status == MinesEngine.GameStatus.PLAYING) {
                persist(latestState, latestElapsed)
            }
        }
    }

    LaunchedEffect(sessionId, state.status, startAnchor) {
        while (state.status == MinesEngine.GameStatus.PLAYING && startAnchor > 0L) {
            elapsedMs = (SystemClock.elapsedRealtime() - startAnchor).coerceAtLeast(0L)
            delay(120L)
        }
    }

    LaunchedEffect(shieldToastVisible) {
        if (shieldToastVisible) {
            delay(2000L)
            shieldToastVisible = false
        }
    }

    fun restart(
        difficulty: MinesEngine.Difficulty = state.difficulty,
        withShield: Boolean = shieldEnabled
    ) {
        elapsedMs = 0L
        sessionId++
        flagMode = false
        shieldToastVisible = false
        isNewBest = false
        val fresh = MinesEngine.newGame(difficulty, withShield)
        state = fresh
        bestMs = prefs.getLong("$KEY_MINES_BEST_PREFIX${difficulty.name}", 0L)
        persist(fresh, 0L)
    }

    fun handleReveal(index: Int) {
        val next = MinesEngine.revealCell(state, index)
        if (next == state) return
        if (next.lastShieldTriggered) {
            shieldToastVisible = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else if (next.status == MinesEngine.GameStatus.LOST) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else if (next.status == MinesEngine.GameStatus.WON) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val finalMs = elapsedMs.coerceAtLeast(100L)
            if (bestMs == 0L || finalMs < bestMs) {
                bestMs = finalMs
                isNewBest = true
                prefs.edit().putLong("$KEY_MINES_BEST_PREFIX${next.difficulty.name}", finalMs).apply()
            }
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        state = next
        persist(next)
    }

    fun handleFlag(index: Int) {
        val next = MinesEngine.toggleFlag(state, index)
        if (next == state) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        state = next
        persist(next)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Difficulty row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MinesEngine.Difficulty.entries.forEach { diff ->
                val selected = state.difficulty == diff
                val bg = when {
                    selected -> Color(0xFF0EA5E9)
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
                            intensity = if (selected) 0.65f else 0.8f
                        )
                        .clickable {
                            if (state.difficulty != diff) {
                                if (state.status == MinesEngine.GameStatus.PLAYING) {
                                    pendingDifficulty = diff
                                } else {
                                    restart(diff)
                                }
                            }
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = diff.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }

        // HUD stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val mineDelta = state.totalMines - state.flaggedCount
            MiniStatCard(
                label = if (mineDelta < 0) "多插旗数" else "剩余雷数",
                value = mineDelta.toString(),
                accent = if (mineDelta < 0) Color(0xFFF59E0B) else Color(0xFFEF4444),
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                label = "用时",
                value = MiniGamesEngine.formatElapsedSeconds(elapsedMs),
                accent = if (state.status == MinesEngine.GameStatus.PLAYING) Color(0xFF0EA5E9) else null,
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                label = "最佳",
                value = if (bestMs > 0L) MiniGamesEngine.formatElapsedSeconds(bestMs) else "--",
                accent = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
        }

        // Mode & shield controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reveal / Flag switch
            val barBg = if (isDark) Color(0xFF1C1C1E).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.88f)
            Row(
                modifier = Modifier
                    .weight(1.35f)
                    .luminousSurface(CircleShape, isDark, barBg, intensity = 0.85f)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                listOf(false to "翻开", true to "插旗").forEach { (isFlag, label) ->
                    val selected = flagMode == isFlag
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (selected) {
                                    Modifier.luminousSurface(
                                        shape = CircleShape,
                                        isDark = true,
                                        backgroundColor = if (isFlag) Color(0xFFF59E0B) else Color(0xFF0066FF),
                                        intensity = 0.55f
                                    )
                                } else {
                                    Modifier.clip(CircleShape)
                                }
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { flagMode = isFlag }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Shield toggle pill
            val shieldActiveColor = if (state.shieldAvailable && shieldEnabled) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
            val shieldBg = if (isDark) Color(0xFF232328) else Color.White
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .luminousSurface(CircleShape, isDark, shieldBg, intensity = 0.8f)
                    .clickable {
                        val nextEnabled = !shieldEnabled
                        shieldEnabled = nextEnabled
                        prefs.edit().putBoolean(KEY_MINES_SHIELD_ENABLED, nextEnabled).apply()
                        if (state.status == MinesEngine.GameStatus.READY) {
                            restart(state.difficulty, nextEnabled)
                        } else {
                            state = state.copy(
                                shieldEnabled = nextEnabled,
                                shieldAvailable = nextEnabled && state.shieldAvailable
                            )
                            persist(state)
                        }
                    }
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = "护盾",
                    tint = shieldActiveColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = when {
                        !shieldEnabled -> "护盾关"
                        state.shieldAvailable -> "护盾×1"
                        else -> "已触发"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = shieldActiveColor,
                    maxLines = 1
                )
            }
        }

        // Board
        val boardBg = if (isDark) Color(0xFF16161A) else Color(0xFFE7E9F0)
        val cellGap = if (state.size >= 10) 3.dp else 4.dp
        val cellShape = RoundedCornerShape(if (state.size >= 10) 6.dp else 8.dp)
        val flagIcon = ImageVector.vectorResource(R.drawable.ic_mine_flag)
        val mineIcon = ImageVector.vectorResource(R.drawable.ic_game_mines)

        LiquidGlassCard(shape = RoundedCornerShape(LuminousRadius.Card)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(boardBg)
                    .padding(6.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(cellGap)
                ) {
                    for (r in 0 until state.size) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(cellGap)
                        ) {
                            for (c in 0 until state.size) {
                                val idx = r * state.size + c
                                val cell = state.cells[idx]
                                val waveDist = state.lastRevealWave[idx] ?: 0
                                val exploded = state.explodedIndex == idx
                                val popScale = remember(sessionId, idx) { Animatable(1f) }
                                LaunchedEffect(sessionId, cell.isRevealed) {
                                    if (cell.isRevealed && !cell.isMine && waveDist > 0) {
                                        delay((waveDist * 18L).coerceAtMost(140L))
                                        popScale.snapTo(0.84f)
                                        popScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
                                    } else {
                                        popScale.snapTo(1f)
                                    }
                                }

                                val cellBg = when {
                                    exploded -> Color(0xFFEF4444)
                                    cell.isRevealed && cell.isMine -> Color(0xFFEF4444).copy(alpha = 0.24f)
                                    cell.isRevealed -> if (isDark) Color(0xFF212127) else Color(0xFFF6F7FB)
                                    isDark -> Color(0xFF2F2F38)
                                    else -> Color.White
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .scale(popScale.value)
                                        .clip(cellShape)
                                        .background(cellBg)
                                        .combinedClickable(
                                            enabled = !state.isFinished,
                                            onClick = {
                                                if (flagMode && !cell.isRevealed) handleFlag(idx)
                                                else handleReveal(idx)
                                            },
                                            onLongClick = {
                                                if (!cell.isRevealed) handleFlag(idx)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        cell.isFlagged && state.status == MinesEngine.GameStatus.LOST && !cell.isMine -> {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = flagIcon,
                                                    contentDescription = "错旗",
                                                    tint = Color(0xFFF59E0B).copy(alpha = 0.45f),
                                                    modifier = Modifier.size(if (state.size >= 10) 14.dp else 18.dp)
                                                )
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "标记错误",
                                                    tint = Color(0xFFEF4444),
                                                    modifier = Modifier.size(if (state.size >= 10) 16.dp else 20.dp)
                                                )
                                            }
                                        }
                                        cell.isFlagged -> {
                                            Icon(
                                                imageVector = flagIcon,
                                                contentDescription = "旗帜",
                                                tint = Color(0xFFF59E0B),
                                                modifier = Modifier.size(if (state.size >= 10) 14.dp else 18.dp)
                                            )
                                        }
                                        cell.isRevealed && cell.isMine -> {
                                            Icon(
                                                imageVector = mineIcon,
                                                contentDescription = "地雷",
                                                tint = if (exploded) Color.White else Color(0xFFEF4444),
                                                modifier = Modifier.size(if (state.size >= 10) 15.dp else 19.dp)
                                            )
                                        }
                                        cell.isRevealed && cell.adjacentMines > 0 -> {
                                            Text(
                                                text = cell.adjacentMines.toString(),
                                                fontSize = if (state.size >= 10) 12.sp else 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = mineNumberColor(cell.adjacentMines, isDark)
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

        // Bottom actions & hint
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            LuminousPillButton(
                text = when (state.status) {
                    MinesEngine.GameStatus.WON -> "再来一局"
                    MinesEngine.GameStatus.LOST -> "重新挑战"
                    else -> "新开一局"
                },
                leadingIcon = Icons.Filled.Refresh,
                height = 42.dp,
                onClick = { restart() }
            )
        }

        Text(
            text = when {
                shieldToastVisible -> "护盾已为你挡下一颗地雷，并自动插旗标记"
                state.status == MinesEngine.GameStatus.WON -> {
                    val bestTag = if (isNewBest) " · 刷新最佳！" else ""
                    "全部排雷完成！用时 ${MiniGamesEngine.formatElapsedSeconds(elapsedMs)}$bestTag"
                }
                state.status == MinesEngine.GameStatus.LOST -> "踩到地雷了（红叉为误插旗帜），点击上方按钮重新开始"
                else -> "首击必安全 · 插旗模式可无限标记（再点拔旗）· 点已开数字智能排雷"
            },
            style = MaterialTheme.typography.bodySmall,
            color = when {
                shieldToastVisible || state.status == MinesEngine.GameStatus.WON -> Color(0xFF10B981)
                state.status == MinesEngine.GameStatus.LOST -> Color(0xFFEF4444)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        val confirmDiff = pendingDifficulty
        if (confirmDiff != null) {
            MiniGameConfirmDialog(
                title = "切换难度？",
                message = "当前对局仍在进行中，切换到「${confirmDiff.label}」将放弃当前进度。",
                onConfirm = {
                    pendingDifficulty = null
                    restart(confirmDiff)
                },
                onDismiss = { pendingDifficulty = null }
            )
        }
    }
}

private fun mineNumberColor(n: Int, isDark: Boolean): Color = when (n) {
    1 -> if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
    2 -> if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    3 -> if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
    4 -> if (isDark) Color(0xFFA78BFA) else Color(0xFF4F46E5)
    else -> if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
}
