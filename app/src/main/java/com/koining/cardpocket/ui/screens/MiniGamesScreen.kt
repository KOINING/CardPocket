package com.koining.cardpocket.ui.screens

import android.content.Context
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.koining.cardpocket.R
import com.koining.cardpocket.data.MiniGamesEngine
import com.koining.cardpocket.data.SudokuEngine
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
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class MiniGameEntry(
    val title: String,
    val subtitle: String,
    val iconRes: Int,
    val accent: Color,
    val rules: List<String>
) {
    GAME_2048(
        title = "2048",
        subtitle = "滑块合并数字挑战",
        iconRes = R.drawable.ic_game_2048,
        accent = Color(0xFFF59E0B),
        rules = listOf(
            "【顶部数据区】左侧显示「当前分」，中间为历史「最高分」，右侧为已合成的「最大块」。",
            "【中央棋盘区】在 4×4 棋盘内上下左右滑动，所有方块会朝滑动方向移到底，相邻且数字相同的方块会合并并翻倍；每次有效移动后在空位随机生成 2 或 4。",
            "【底部操作栏】点击「撤销」可回退最近 3 步（误滑时可救场）；点击「新开一局」重置棋盘并自动保存最高分。",
            "【胜利与存档】合成 2048 即算通关，可继续冲更高分；棋盘填满且无相邻可合并方块时结束。退出页面会自动存档。"
        )
    ),
    SCHULTE(
        title = "舒尔特方格",
        subtitle = "按序快点练专注",
        iconRes = R.drawable.ic_game_schulte,
        accent = Color(0xFF0EA5E9),
        rules = listOf(
            "【顶部难度栏】可切换 4×4（1~16）或 5×5（1~25）规格，不同难度独立记录最佳成绩。",
            "【中间状态栏】显示当前需要寻找的「目标」数字、本局实时「用时」及该难度的历史「最佳」。",
            "【中央方格区】从 1 开始按从小到大的顺序依次点击；点击 1 的瞬间自动开始计时，点错会轻震提示但不中断计时。",
            "【底部操作区】点击「重新洗牌」可立即打乱数字重开一局。建议视线固定在中心，用余光扫视全盘提升专注力。"
        )
    ),
    MINES(
        title = "折光扫雷",
        subtitle = "首击安全与免死护盾",
        iconRes = R.drawable.ic_game_mines,
        accent = Color(0xFFEF4444),
        rules = listOf(
            "【顶部难度栏】切换初级 / 中级 / 高级棋盘尺寸与地雷数量；对局中切换会弹窗确认。",
            "【数据状态栏】显示「剩余雷数」（总雷数 − 已插旗数；允许超额插旗试探，超出后会显示负数并提示「多插旗数」）、实时「用时」与「最佳」。",
            "【模式与护盾栏】左侧胶囊在「翻开」与「插旗」间切换——插旗模式下可无限次标记疑似雷格（不受剩余雷数限制），再次点击已插旗格即可拔旗；在翻开模式下也可长按格子插旗。右侧「护盾」默认开启，可免死挡下 1 次误踩地雷并自动插旗。",
            "【中央雷区】首次点击必然安全（排除点击格及周围 8 格）。数字表示周围 8 格内隐藏的地雷总数；点击已翻开的数字格时，若其周围插旗数等于该数字，会自动翻开其余未插旗邻居（智能排雷）。",
            "【底部按钮区】点击「新开一局」随时重开；踩雷后红叉表示误插的旗帜。退出页面会自动存档。"
        )
    ),
    SUDOKU(
        title = "极简数独",
        subtitle = "含今日一题与草稿",
        iconRes = R.drawable.ic_game_sudoku,
        accent = Color(0xFF6366F1),
        rules = listOf(
            "【顶部模式栏】切换 6×6 入门、9×9 经典及「今日一题」（按日期生成固定题，通关可累计连续打卡天数）。",
            "【数据状态栏】显示「容错」剩余次数（每局 3 次）、本局「用时」以及「连续打卡 / 提示次数」。",
            "【中央棋盘区】点击任意空格选中（高亮同行、同列、同宫及相同数字）。每行、每列、每个粗线宫内 1~9（6×6 为 1~6）各出现一次；冲突数字以红色预警，题干数字不可修改。",
            "【功能工具栏】「撤销」回退上一步填写；「擦除」清空选中格的数字或草稿；「草稿」切换候选标记模式（键盘变为紫色），填入正确正式数字时会自动清除同行同列同宫的对应草稿；「提示」直接揭晓选中格正确答案（每局 3 次）。",
            "【底部数字键盘】点选数字即可填入当前格（正式填写或切换草稿）；若某个数字已在全盘填满会自动淡化。退出页面自动存档。"
        )
    ),
    SOLITAIRE(
        title = "接龙奇旅",
        subtitle = "竖屏肉鸽纸牌闯关",
        iconRes = R.drawable.ic_game_solitaire,
        accent = Color(0xFFD97706),
        rules = listOf(
            "【顶部状态栏】左侧返回；中间显示当前「关卡 / 国王挑战」、实时「进度条」与本关目标分；右侧显示「金币」、本局已购「特权卡」数量及徽章提示。",
            "【左侧牌库与道具栏】上方点击牌堆「发牌」到「手牌区」；选中牌后点击下方「变色刷 / 升点 / 降点 / 重洗」道具即可直接改造卡牌，帮助接出更长连锁。",
            "【中央 6 列牌桌】点击选中一张牌（或其下方的整条合法顺子链），再点击高亮绿框的目标列完成堆叠；基础规则为红黑交替、点数降序，空列可放 K（持有对应特权卡可改写规则）。",
            "【右侧算分与操作栏】上方实时拆解「基础分 × 倍率 × 乘区」三段公式；点击「结算本轮」立即计分并消耗 1 次结算机会（无牌可动时显示「弃牌重整」）；下方图标依次为：撤销、极速动画、牌卡图鉴（Solidex）、牌局菜单（重开/每日挑战/永久强化）、规则说明。",
            "【商店与国王挑战】每过 1 关进入商店购买特权卡（133 张）、图腾与道具，点击已拥有特权卡可半价出售；每 3 关迎来国王挑战（附带锁定列或特殊限制）。失败后保留「皇家徽记」，用于永久强化初始属性。"
        )
    )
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
    var activeGame by remember { mutableStateOf<MiniGameEntry?>(null) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var showRulesDialog by remember { mutableStateOf(false) }

    if (activeGame == MiniGameEntry.SOLITAIRE) {
        SolitaireRoguelikeScreen(
            prefs = prefs,
            onBack = {
                activeGame = null
                refreshTick++
            }
        )
        return
    }

    BackHandler(enabled = activeGame != null) {
        showRulesDialog = false
        activeGame = null
        refreshTick++
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(activeGame) {
        showRulesDialog = false
        scrollState.scrollTo(0)
    }
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = activeGame?.title ?: "轻松小游戏",
                    scrollFraction = scrollFraction,
                    onBack = {
                        if (activeGame != null) {
                            showRulesDialog = false
                            activeGame = null
                            refreshTick++
                        } else {
                            onBack()
                        }
                    },
                    actions = if (activeGame != null) {
                        {
                            IconButton(onClick = { showRulesDialog = true }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                    contentDescription = "游戏规则",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    } else null
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        state = scrollState,
                        enabled = activeGame != MiniGameEntry.GAME_2048
                    )
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .stableStatusBarsPadding()
                        .height(62.dp)
                )

                when (activeGame) {
                    null -> {
                        val todayKey = remember { SudokuEngine.todayKey() }
                        val best2048 = remember(refreshTick) { prefs.getInt(KEY_2048_BEST, 0) }
                        val bestSchulte5 = remember(refreshTick) { prefs.getLong("${KEY_SCHULTE_BEST_PREFIX}5", 0L) }
                        val bestMinesStd = remember(refreshTick) { prefs.getLong("${KEY_MINES_BEST_PREFIX}STANDARD", 0L) }
                        val minesInProgress = remember(refreshTick) {
                            com.koining.cardpocket.data.MinesEngine.decodeState(
                                prefs.getString(KEY_MINES_SAVED_STATE, null)
                            )?.status == com.koining.cardpocket.data.MinesEngine.GameStatus.PLAYING
                        }
                        val sudokuDailyDone = remember(refreshTick) {
                            prefs.getString(KEY_SUDOKU_DAILY_DONE_DATE, "") == todayKey
                        }
                        val sudokuStreak = remember(refreshTick) {
                            prefs.getInt(KEY_SUDOKU_DAILY_STREAK, 0)
                        }
                        val sudokuInProgress = remember(refreshTick) {
                            val saved = SudokuEngine.decodeState(prefs.getString(KEY_SUDOKU_SAVED_STATE, null))
                            saved != null && !saved.isCompleted && !saved.isFailed && saved.values != saved.puzzle
                        }
                        val has2048Saved = remember(refreshTick) {
                            !prefs.getString(KEY_2048_SAVED_STATE, null).isNullOrBlank()
                        }
                        val solitaireMeta = remember(refreshTick) {
                            com.koining.cardpocket.data.SolitaireRoguelikeEngine.decodeMeta(
                                prefs.getString(KEY_SOLITAIRE_META, null)
                            )
                        }

                        Text(
                            text = "离线轻脑力 · 碎片时间解压",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        MiniGameEntry.entries.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEach { entry ->
                                    val badge = when (entry) {
                                        MiniGameEntry.GAME_2048 -> when {
                                            best2048 > 0 -> "最高 $best2048"
                                            has2048Saved -> "进行中"
                                            else -> null
                                        }
                                        MiniGameEntry.SCHULTE -> if (bestSchulte5 > 0L) {
                                            "最佳 ${MiniGamesEngine.formatElapsedSeconds(bestSchulte5)}"
                                        } else null
                                        MiniGameEntry.MINES -> when {
                                            minesInProgress -> "进行中"
                                            bestMinesStd > 0L -> "最佳 ${MiniGamesEngine.formatElapsedSeconds(bestMinesStd)}"
                                            else -> null
                                        }
                                        MiniGameEntry.SUDOKU -> when {
                                            sudokuDailyDone && sudokuStreak > 1 -> "今日✓ · 连打${sudokuStreak}天"
                                            sudokuDailyDone -> "今日已完成"
                                            sudokuInProgress -> "进行中"
                                            else -> "今日一题"
                                        }
                                        MiniGameEntry.SOLITAIRE -> when {
                                            solitaireMeta.bestStage > 1 -> "最高第${solitaireMeta.bestStage}关"
                                            else -> "独立游戏"
                                        }
                                    }
                                    MiniGameHubTile(
                                        entry = entry,
                                        badgeText = badge,
                                        onClick = { activeGame = entry },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    MiniGameEntry.GAME_2048 -> Game2048Section(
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

                    MiniGameEntry.SCHULTE -> SchulteGridSection(
                        loadBestMs = { size -> prefs.getLong("$KEY_SCHULTE_BEST_PREFIX$size", 0L) },
                        saveBestMs = { size, ms -> prefs.edit().putLong("$KEY_SCHULTE_BEST_PREFIX$size", ms).apply() }
                    )

                    MiniGameEntry.MINES -> MinesGameSection(prefs = prefs)

                    MiniGameEntry.SUDOKU -> SudokuGameSection(prefs = prefs)

                    MiniGameEntry.SOLITAIRE -> Unit
                }

                Spacer(modifier = Modifier.height(36.dp))
            }
        }

        val currentGame = activeGame
        if (showRulesDialog && currentGame != null) {
            MiniGameRulesDialog(
                entry = currentGame,
                onDismiss = { showRulesDialog = false }
            )
        }
    }
}

@Composable
private fun MiniGameRulesDialog(
    entry: MiniGameEntry,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(entry.iconRes),
                        contentDescription = entry.title,
                        tint = entry.accent,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "${entry.title} · 游戏规则",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    entry.rules.forEachIndexed { idx, line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = entry.accent
                            )
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                lineHeight = 19.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    LuminousPillButton(
                        text = "知道了",
                        height = 38.dp,
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
internal fun MiniGameConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "放弃并继续",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 19.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "取消",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onDismiss() }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                    LuminousPillButton(
                        text = confirmText,
                        height = 38.dp,
                        onClick = onConfirm
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniGameHubTile(
    entry: MiniGameEntry,
    badgeText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(22.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(entry.iconRes),
                contentDescription = entry.title,
                tint = if (entry == MiniGameEntry.SOLITAIRE) Color.Unspecified else entry.accent,
                modifier = Modifier.size(if (entry == MiniGameEntry.SOLITAIRE) 38.dp else 32.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!badgeText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = entry.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(entry.accent.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

internal fun Modifier.luminousSurface(
    shape: Shape,
    isDark: Boolean,
    backgroundColor: Color,
    intensity: Float = 0.85f
): Modifier = this
    .shadow(
        elevation = 10.dp,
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
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val gap: Dp = 8.dp
                    val cellSize: Dp = (maxWidth - gap * 3) / 4
                    val stepPx = with(LocalDensity.current) { (cellSize + gap).toPx() }
                    val emptyBg = if (isDark) Color(0xFF25252B) else Color(0xFFDCE0EA)

                    // Base static 4x4 empty slots
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        for (r in 0 until 4) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(gap)
                            ) {
                                for (c in 0 until 4) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(emptyBg)
                                    )
                                }
                            }
                        }
                    }

                    // Moving tile layer (keyed per move & target slot so untouched tiles never jitter)
                    val moveMap = remember(gameState.lastMoveId, gameState.lastTileMoves) {
                        gameState.lastTileMoves.associateBy { it.toRow to it.toCol }
                    }
                    for (r in 0 until 4) {
                        for (c in 0 until 4) {
                            val value = gameState.board[r][c]
                            if (value > 0) {
                                val move = moveMap[r to c]
                                val isSpawned = gameState.lastSpawnedCell == (r to c)
                                val dxPx = if (move != null) (move.fromCol - move.toCol) * stepPx else 0f
                                val dyPx = if (move != null) (move.fromRow - move.toRow) * stepPx else 0f
                                val merged = move?.merged == true
                                val baseX = (cellSize + gap) * c
                                val baseY = (cellSize + gap) * r

                                Game2048Tile(
                                    value = value,
                                    isDark = isDark,
                                    moveId = gameState.lastMoveId,
                                    startOffsetX = dxPx,
                                    startOffsetY = dyPx,
                                    isMerged = merged,
                                    isSpawned = isSpawned,
                                    modifier = Modifier
                                        .offset(x = baseX, y = baseY)
                                        .size(cellSize)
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
    moveId: Int,
    startOffsetX: Float,
    startOffsetY: Float,
    isMerged: Boolean,
    isSpawned: Boolean,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = tileColors(value, isDark)
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }

    LaunchedEffect(moveId, value, startOffsetX, startOffsetY, isMerged, isSpawned) {
        val hasSlide = startOffsetX != 0f || startOffsetY != 0f
        if (hasSlide) {
            offsetX.snapTo(startOffsetX)
            offsetY.snapTo(startOffsetY)
            launch {
                offsetX.animateTo(0f, tween(durationMillis = 120, easing = FastOutSlowInEasing))
            }
            launch {
                offsetY.animateTo(0f, tween(durationMillis = 120, easing = FastOutSlowInEasing))
            }
        } else {
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)
        }

        when {
            isSpawned -> {
                scale.snapTo(0.25f)
                delay(if (moveId > 0) 65L else 0L)
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)
                )
            }
            isMerged -> {
                delay(if (hasSlide) 70L else 0L)
                scale.snapTo(1.13f)
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
                )
            }
            else -> scale.snapTo(1f)
        }
    }

    val fontSize = when {
        value >= 1024 -> 18.sp
        value >= 128 -> 22.sp
        else -> 26.sp
    }

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
            .scale(scale.value)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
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
    var isNewBest by remember(gridSize) { mutableStateOf(false) }
    var wrongTile by remember { mutableStateOf<Int?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(running) {
        while (running) {
            elapsedMs = (SystemClock.elapsedRealtime() - startElapsedMs).coerceAtLeast(0L)
            delay(80L)
        }
    }

    LaunchedEffect(wrongTile) {
        if (wrongTile != null) {
            shakeOffset.snapTo(0f)
            listOf(-10f, 10f, -7f, 7f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(durationMillis = 36))
            }
            delay(80L)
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
        isNewBest = false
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
                                        .offset {
                                            IntOffset(
                                                if (isError) shakeOffset.value.roundToInt() else 0,
                                                0
                                            )
                                        }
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
                                                        isNewBest = true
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
                val bestTag = if (isNewBest) " · 刷新最佳！" else ""
                "完成！用时 ${MiniGamesEngine.formatElapsedSeconds(elapsedMs)}$bestTag"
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
internal fun MiniStatCard(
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
