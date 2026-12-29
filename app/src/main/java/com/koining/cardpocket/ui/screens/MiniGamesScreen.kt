package com.koining.cardpocket.ui.screens

import android.content.Context
import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.data.MiniGamesEngine
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.LuminousRadius
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlin.math.abs

private enum class MiniGameTab(val label: String) {
    GAME_2048("2048"),
    SCHULTE("舒尔特方格")
}

private const val MINI_GAMES_PREFS = "cardpocket_mini_games_prefs"
private const val KEY_2048_BEST = "best_2048_score"
private const val KEY_2048_SAVED_STATE = "saved_2048_state"
private const val KEY_SCHULTE_BEST_PREFIX = "best_schulte_ms_"
private const val MAX_2048_UNDO = 3

@Composable
fun MiniGamesScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(MINI_GAMES_PREFS, Context.MODE_PRIVATE) }
    var activeTab by remember { mutableStateOf(MiniGameTab.GAME_2048) }

    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = "轻松小游戏",
                    scrollFraction = scrollFraction,
                    onBack = onBack
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .stableStatusBarsPadding()
                        .height(62.dp)
                )

                // Instant segmented tab bar
                MiniGameSegmentedBar(
                    activeTab = activeTab,
                    onSelect = { activeTab = it }
                )

                when (activeTab) {
                    MiniGameTab.GAME_2048 -> Game2048Section(
                        initialState = remember {
                            MiniGamesEngine.decode2048State(prefs.getString(KEY_2048_SAVED_STATE, null))
                        },
                        onSaveState = { state ->
                            prefs.edit().putString(KEY_2048_SAVED_STATE, MiniGamesEngine.encode2048State(state)).apply()
                        },
                        bestScore = prefs.getInt(KEY_2048_BEST, 0),
                        onBestScoreUpdated = { score ->
                            prefs.edit().putInt(KEY_2048_BEST, score).apply()
                        }
                    )
                    MiniGameTab.SCHULTE -> SchulteGridSection(
                        loadBestMs = { size -> prefs.getLong("$KEY_SCHULTE_BEST_PREFIX$size", 0L) },
                        saveBestMs = { size, ms -> prefs.edit().putLong("$KEY_SCHULTE_BEST_PREFIX$size", ms).apply() }
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))
            }
        }
    }
}

private fun Modifier.luminousSurface(
    shape: Shape,
    isDark: Boolean,
    backgroundColor: Color,
    intensity: Float = 0.85f
): Modifier = this
    .shadow(
        elevation = if (isDark) 10.dp else 10.dp,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = if (isDark) 0.40f else 0.08f),
        spotColor = Color.Black.copy(alpha = if (isDark) 0.46f else 0.10f)
    )
    .shadow(
        elevation = 3.dp,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = if (isDark) 0.24f else 0.05f),
        spotColor = Color.Black.copy(alpha = if (isDark) 0.28f else 0.06f)
    )
    .background(backgroundColor, shape)
    .luminousContourGlow(shape = shape, isDark = isDark, intensity = intensity)
    .clip(shape)

@Composable
private fun MiniGameSegmentedBar(
    activeTab: MiniGameTab,
    onSelect: (MiniGameTab) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val containerBg = if (isDark) Color(0xFF1C1C1E).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.88f)
    val selectedBg = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFF18181B)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .luminousSurface(shape = CircleShape, isDark = isDark, backgroundColor = containerBg, intensity = 0.9f)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MiniGameTab.entries.forEach { tab ->
            val selected = tab == activeTab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (selected) {
                            Modifier.luminousSurface(
                                shape = CircleShape,
                                isDark = true,
                                backgroundColor = selectedBg,
                                intensity = 0.55f
                            )
                        } else {
                            Modifier.clip(CircleShape)
                        }
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelect(tab) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        selected -> Color.White
                        isDark -> Color(0xFFE4E4E7)
                        else -> Color(0xFF3F3F46)
                    }
                )
            }
        }
    }
}

@Composable
private fun Game2048Section(
    initialState: MiniGamesEngine.Game2048State?,
    onSaveState: (MiniGamesEngine.Game2048State) -> Unit,
    bestScore: Int,
    onBestScoreUpdated: (Int) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current

    var gameState by remember { mutableStateOf(initialState ?: MiniGamesEngine.new2048Game()) }
    var undoStack by remember { mutableStateOf<List<MiniGamesEngine.Game2048State>>(emptyList()) }
    var currentBest by remember { mutableIntStateOf(bestScore) }
    var continueAfterWin by remember { mutableStateOf(initialState?.hasWon == true && initialState.isGameOver.not()) }

    fun applyMove(direction: MiniGamesEngine.MoveDirection) {
        if (gameState.isGameOver) return
        val next = MiniGamesEngine.move2048(gameState, direction)
        if (next.board != gameState.board) {
            undoStack = (undoStack + gameState).takeLast(MAX_2048_UNDO)
            gameState = next
            onSaveState(next)
            if (next.lastMerged) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            if (next.score > currentBest) {
                currentBest = next.score
                onBestScoreUpdated(currentBest)
            }
        }
    }

    fun restartGame() {
        undoStack = emptyList()
        continueAfterWin = false
        val fresh = MiniGamesEngine.new2048Game()
        gameState = fresh
        onSaveState(fresh)
    }

    val currentApplyMove by rememberUpdatedState(::applyMove)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Score & actions header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniStatCard(
                label = "当前得分",
                value = gameState.score.toString(),
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                label = "历史最高",
                value = currentBest.toString(),
                accent = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val undoEnabled = undoStack.isNotEmpty()
            val undoBg = if (isDark) Color(0xFF232328) else Color.White
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .luminousSurface(
                        shape = CircleShape,
                        isDark = isDark,
                        backgroundColor = undoBg,
                        intensity = if (undoEnabled) 0.85f else 0.4f
                    )
                    .clickable(enabled = undoEnabled) {
                        undoStack.lastOrNull()?.let { prev ->
                            gameState = prev
                            undoStack = undoStack.dropLast(1)
                            onSaveState(prev)
                        }
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "撤销",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (undoEnabled) 0.9f else 0.35f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (undoEnabled) "撤销 (${undoStack.size})" else "撤销",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (undoEnabled) 0.9f else 0.35f)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .luminousSurface(
                        shape = CircleShape,
                        isDark = true,
                        backgroundColor = Color(0xFF0066FF),
                        intensity = 0.65f
                    )
                    .clickable { restartGame() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "新开一局",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "新开一局",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        // Swipeable 4x4 board
        val boardBg = if (isDark) Color(0xFF1A1A1E) else Color(0xFFE7E9F0)
        LiquidGlassCard(shape = RoundedCornerShape(LuminousRadius.Card)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(boardBg)
                    .pointerInput(Unit) {
                        var totalDx = 0f
                        var totalDy = 0f
                        var triggered = false
                        detectDragGestures(
                            onDragStart = {
                                totalDx = 0f
                                totalDy = 0f
                                triggered = false
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (triggered) return@detectDragGestures
                                totalDx += dragAmount.x
                                totalDy += dragAmount.y
                                val threshold = 42f
                                if (abs(totalDx) >= threshold || abs(totalDy) >= threshold) {
                                    triggered = true
                                    val dir = if (abs(totalDx) > abs(totalDy)) {
                                        if (totalDx > 0) MiniGamesEngine.MoveDirection.RIGHT
                                        else MiniGamesEngine.MoveDirection.LEFT
                                    } else {
                                        if (totalDy > 0) MiniGamesEngine.MoveDirection.DOWN
                                        else MiniGamesEngine.MoveDirection.UP
                                    }
                                    currentApplyMove(dir)
                                }
                            }
                        )
                    }
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (r in 0 until 4) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0 until 4) {
                                val value = gameState.board[r][c]
                                Game2048Tile(
                                    value = value,
                                    isDark = isDark,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            }
                        }
                    }
                }

                // Win or Game Over overlay
                val showWinOverlay = gameState.hasWon && !continueAfterWin
                if (gameState.isGameOver || showWinOverlay) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isDark) Color.Black.copy(alpha = 0.72f)
                                else Color.White.copy(alpha = 0.84f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (showWinOverlay) "达成 2048" else "本局结束",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "得分 ${gameState.score}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (showWinOverlay) {
                                    LuminousPillButton(
                                        text = "继续挑战",
                                        height = 40.dp,
                                        onClick = { continueAfterWin = true }
                                    )
                                }
                                LuminousPillButton(
                                    text = "再来一局",
                                    height = 40.dp,
                                    onClick = { restartGame() }
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "在棋盘内上下左右滑动合并相同数字",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun Game2048Tile(
    value: Int,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = tileColors(value, isDark)
    val animatedBg by animateColorAsState(
        targetValue = bgColor,
        animationSpec = tween(durationMillis = 120),
        label = "tile_bg"
    )
    val popScale = remember { Animatable(if (value > 0) 1f else 0.96f) }
    LaunchedEffect(value) {
        if (value > 0) {
            popScale.snapTo(0.86f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.55f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        } else {
            popScale.snapTo(0.96f)
        }
    }
    val fontSize = when {
        value >= 1024 -> 18.sp
        value >= 128 -> 22.sp
        else -> 26.sp
    }

    Box(
        modifier = modifier
            .scale(popScale.value)
            .clip(RoundedCornerShape(12.dp))
            .background(animatedBg),
        contentAlignment = Alignment.Center
    ) {
        if (value > 0) {
            Text(
                text = value.toString(),
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

private fun tileColors(value: Int, isDark: Boolean): Pair<Color, Color> = when (value) {
    0 -> (if (isDark) Color(0xFF25252B) else Color(0xFFDCE0EA)) to Color.Transparent
    2 -> (if (isDark) Color(0xFF32323A) else Color(0xFFF9FAFC)) to (if (isDark) Color(0xFFF4F4F5) else Color(0xFF27272A))
    4 -> (if (isDark) Color(0xFF3C3848) else Color(0xFFEDE9FE)) to (if (isDark) Color(0xFFEDE9FE) else Color(0xFF4C1D95))
    8 -> Color(0xFFF59E0B) to Color.White
    16 -> Color(0xFFEA580C) to Color.White
    32 -> Color(0xFFE11D48) to Color.White
    64 -> Color(0xFFDB2777) to Color.White
    128 -> Color(0xFF0EA5E9) to Color.White
    256 -> Color(0xFF2563EB) to Color.White
    512 -> Color(0xFF4F46E5) to Color.White
    1024 -> Color(0xFF7C3AED) to Color.White
    else -> Color(0xFF10B981) to Color.White
}

@Composable
private fun SchulteGridSection(
    loadBestMs: (Int) -> Long,
    saveBestMs: (Int, Long) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current

    var gridSize by remember { mutableIntStateOf(5) }
    var board by remember(gridSize) { mutableStateOf(MiniGamesEngine.generateSchulteBoard(gridSize)) }
    var nextTarget by remember(gridSize) { mutableIntStateOf(1) }
    var startElapsedMs by remember(gridSize) { mutableLongStateOf(0L) }
    var elapsedMs by remember(gridSize) { mutableLongStateOf(0L) }
    var running by remember(gridSize) { mutableStateOf(false) }
    var finished by remember(gridSize) { mutableStateOf(false) }
    var bestMs by remember(gridSize) { mutableLongStateOf(loadBestMs(gridSize)) }
    var wrongTile by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(running) {
        while (running) {
            elapsedMs = (SystemClock.elapsedRealtime() - startElapsedMs).coerceAtLeast(0L)
            delay(80L)
        }
    }

    LaunchedEffect(wrongTile) {
        if (wrongTile != null) {
            delay(220L)
            wrongTile = null
        }
    }

    fun restart(newSize: Int = gridSize) {
        gridSize = newSize
        board = MiniGamesEngine.generateSchulteBoard(newSize)
        nextTarget = 1
        startElapsedMs = 0L
        elapsedMs = 0L
        running = false
        finished = false
        wrongTile = null
        bestMs = loadBestMs(newSize)
    }

    val totalCells = gridSize * gridSize

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Difficulty switch (4x4 / 5x5)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(4 to "4×4 进阶", 5 to "5×5 标准").forEach { (sz, label) ->
                val selected = gridSize == sz
                val pillBg = when {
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
                            backgroundColor = pillBg,
                            intensity = if (selected) 0.65f else 0.85f
                        )
                        .clickable { if (gridSize != sz) restart(sz) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Timer / Best / Next Target HUD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniStatCard(
                label = "用时",
                value = MiniGamesEngine.formatElapsedSeconds(elapsedMs),
                accent = if (running) Color(0xFF0EA5E9) else null,
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                label = "最佳",
                value = if (bestMs > 0L) MiniGamesEngine.formatElapsedSeconds(bestMs) else "--",
                accent = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                label = "下一个",
                value = if (finished) "完成" else nextTarget.toString(),
                accent = Color(0xFF8B5CF6),
                modifier = Modifier.weight(1f)
            )
        }

        // Schulte Grid Card
        LiquidGlassCard(shape = RoundedCornerShape(LuminousRadius.Card)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(if (gridSize == 5) 6.dp else 8.dp)
                ) {
                    for (r in 0 until gridSize) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(if (gridSize == 5) 6.dp else 8.dp)
                        ) {
                            for (c in 0 until gridSize) {
                                val num = board[r * gridSize + c]
                                val cleared = num < nextTarget
                                val isError = wrongTile == num
                                val tileBg = when {
                                    isError -> Color(0xFFEF4444).copy(alpha = 0.85f)
                                    cleared -> if (isDark) Color(0xFF10B981).copy(alpha = 0.16f) else Color(0xFF10B981).copy(alpha = 0.12f)
                                    isDark -> Color(0xFF282830)
                                    else -> Color(0xFFF3F4F8)
                                }
                                val numColor = when {
                                    isError -> Color.White
                                    cleared -> Color(0xFF10B981).copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(tileBg)
                                        .clickable(enabled = !finished && !cleared) {
                                            if (!running && nextTarget == 1) {
                                                startElapsedMs = SystemClock.elapsedRealtime()
                                                running = true
                                            }
                                            if (num == nextTarget) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (nextTarget >= totalCells) {
                                                    val finalMs = (SystemClock.elapsedRealtime() - startElapsedMs).coerceAtLeast(1L)
                                                    elapsedMs = finalMs
                                                    running = false
                                                    finished = true
                                                    nextTarget += 1
                                                    if (bestMs == 0L || finalMs < bestMs) {
                                                        bestMs = finalMs
                                                        saveBestMs(gridSize, finalMs)
                                                    }
                                                } else {
                                                    nextTarget += 1
                                                }
                                            } else {
                                                wrongTile = num
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = num.toString(),
                                        fontSize = if (gridSize == 5) 18.sp else 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = numColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            LuminousPillButton(
                text = if (finished) "再挑战一次" else "重新洗牌",
                leadingIcon = Icons.Filled.Refresh,
                height = 42.dp,
                onClick = { restart() }
            )
        }

        Text(
            text = if (finished) {
                "完成！用时 ${MiniGamesEngine.formatElapsedSeconds(elapsedMs)}"
            } else {
                "按顺序从 1 点击到 $totalCells，锻炼专注与视野"
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (finished) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    accent: Color? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF1C1C1E).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.92f)
    Column(
        modifier = modifier
            .luminousSurface(
                shape = RoundedCornerShape(14.dp),
                isDark = isDark,
                backgroundColor = cardBg,
                intensity = 0.85f
            )
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = accent ?: MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
