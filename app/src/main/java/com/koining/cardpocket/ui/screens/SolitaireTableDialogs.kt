package com.koining.cardpocket.ui.screens
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.koining.cardpocket.R
import com.koining.cardpocket.data.SolitaireBgmPlayer
import com.koining.cardpocket.data.SolitaireBgmTrack
import com.koining.cardpocket.data.ClassicSolitaireEngine
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.data.SolitaireSfx
import com.koining.cardpocket.data.SolitaireSfxPlayer
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// SolitaireShopScene extracted to SolitaireShopScene.kt

// =========================================================================
@Composable
internal fun SolitaireGameOverScene(
    run: SolitaireRoguelikeEngine.RunState,
    meta: SolitaireRoguelikeEngine.MetaProgress,
    newlyDiscoveredPerks: Set<SolitaireRoguelikeEngine.PerkId> = emptySet(),
    onOpenSolidex: () -> Unit = {},
    onRestart: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onBackToLobby: () -> Unit
) {
    val context = LocalContext.current
    val shareRunSummary: () -> Unit = {
        val title = if (run.honorCleared18) "接龙奇旅 · 荣耀通关战绩" else "接龙奇旅 · 本局战绩"
        val summary = buildString {
            appendLine("【$title】")
            appendLine("抵达关卡：第 ${run.stage} 关（击败国王 ${run.bossesDefeated} 位）")
            appendLine("最高单轮：${SolitaireRoguelikeEngine.formatScore(run.bestSingleHandScore)}")
            appendLine("最长牌链：${run.bestChainLength} 连")
            appendLine("经济统计：获 ${run.totalCoinsEarned} 金币（利息 ${run.totalInterestEarned}）· 买 ${run.cardsBought} / 卖 ${run.cardsSold}")
            append("皇家经验：+${run.lastEarnedMeta} XP（Lv.${meta.xpRank} · 总计 ${meta.metaCoins}）")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "分享战绩"))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Minimalist top label
        Text(
            text = if (run.honorCleared18) "荣耀战报" else "本局结算",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.72f),
            letterSpacing = 1.sp
        )

        // Scrollable cardless editorial summary on global tabletop
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_game_solitaire),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(76.dp)
                )
                Text(
                    text = if (run.honorCleared18) "荣耀通关！" else "闯关结束",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = if (run.honorCleared18) SolitaireGlowYellow else Color.White,
                    letterSpacing = 1.sp
                )
            }

            // 3-KPI frameless headline strip directly on tabletop
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GameOverKpiItem(label = "抵达关卡", value = "第${run.stage}关", accent = Color.White)
                Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.16f)))
                GameOverKpiItem(
                    label = "最高单轮",
                    value = SolitaireRoguelikeEngine.formatScore(run.bestSingleHandScore),
                    accent = SolitaireGlowYellow
                )
                Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.16f)))
                GameOverKpiItem(label = "皇家经验", value = "+${run.lastEarnedMeta}", accent = Color(0xFF6EE7B7))
            }

            // Subtle hairline divider
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.14f))
            )

            // Clean floating detail rows (subtle scrim instead of heavy card block)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.20f))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                SummaryRow("本关得分", "${SolitaireRoguelikeEngine.formatScore(run.currentScore)} / ${SolitaireRoguelikeEngine.formatScore(run.targetScore)}")
                SummaryRow("最长牌链 / 击败国王", "${run.bestChainLength} 连 · ${run.bossesDefeated} 位")
                SummaryRow("累计金币 / 利息", "${run.totalCoinsEarned} 金 · ${run.totalInterestEarned} 利息")
                SummaryRow("购入 / 出售卡片", "买 ${run.cardsBought} 张 · 卖 ${run.cardsSold} 张")
                SummaryRow("历史最高单轮", SolitaireRoguelikeEngine.formatScore(meta.bestSingleScore))
                SummaryRow("当前皇家等级", "Lv.${meta.xpRank} · 累计 ${meta.metaCoins} XP", highlight = true)
                if (run.bestStackBonus > 1.01) {
                    SummaryRow("最高单叠倍率", "${SolitaireRoguelikeEngine.formatMult(run.bestStackBonus)}x")
                }
                if (run.crownBlessings.isNotEmpty()) {
                    SummaryRow("王冠祝福", run.crownBlessings.joinToString(" · ") { it.title })
                }
                if (run.rankBonusChips.isNotEmpty()) {
                    val forgedTxt = run.rankBonusChips.entries.sortedBy { it.key }.joinToString(" ") { (rk, b) ->
                        val l = when (rk) { 1 -> "A"; 11 -> "J"; 12 -> "Q"; 13 -> "K"; else -> rk.toString() }
                        "$l+$b"
                    }
                    SummaryRow("永久锻造", forgedTxt)
                }
                if (meta.dailyStreak > 0) {
                    SummaryRow("每日挑战连胜", "${meta.dailyStreak} 天 · 最高 ${SolitaireRoguelikeEngine.formatScore(meta.dailyBestScore)}")
                }
                if (run.runSeedCode.isNotBlank()) {
                    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
                    var seedCopied by remember(run.runSeedCode) { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable {
                                clipboard.setText(androidx.compose.ui.text.AnnotatedString(run.runSeedCode))
                                seedCopied = true
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("本局种子码", fontSize = 12.sp, color = Color.White.copy(alpha = 0.78f))
                        Text(
                            text = if (seedCopied) "${run.runSeedCode} · 已复制" else "${run.runSeedCode} · 点击复制",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireGlowYellow
                        )
                    }
                }
            }

            if (newlyDiscoveredPerks.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF141720).copy(alpha = 0.84f))
                        .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "◆ 本局新收录图鉴（${newlyDiscoveredPerks.size}）",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireGlowYellow
                        )
                        Text(
                            text = "查看图鉴 ›",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.82f),
                            modifier = Modifier.clickable(onClick = onOpenSolidex)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        newlyDiscoveredPerks.forEach { perk ->
                            SolitairePerkArtCard(
                                perk = perk,
                                unlocked = true,
                                showLabel = true,
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(66.dp)
                                    .clickable(onClick = onOpenSolidex)
                            )
                        }
                    }
                }
            }

            if (meta.recentRuns.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.16f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("最近对局", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.72f))
                    meta.recentRuns.take(4).forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${if (entry.isDaily) "[每日] " else ""}${entry.deckTitle} · 第${entry.stage}关",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                            Text(
                                text = "最高 ${SolitaireRoguelikeEngine.formatScore(entry.bestSingleScore)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SolitaireGlowYellow
                            )
                        }
                    }
                }
            }
        }

        // Minimalist 4-button bottom dock matching Lobby & Setup: [←] [⚡] [▶ 再战一局] [↗]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回大厅", onClick = onBackToLobby)
            LobbyIconPill(icon = Icons.Filled.Bolt, desc = "皇家等级", onClick = onOpenUpgrades)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFF1F2422))
                    .border(1.5.dp, SolitaireGlowYellow.copy(alpha = 0.72f), CircleShape)
                    .clickable(onClick = onRestart),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = SolitaireGlowYellow,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "再战一局",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 0.6.sp
                )
            }
            LobbyIconPill(icon = Icons.Filled.Share, desc = "分享战绩", onClick = shareRunSummary)
        }
    }
}

@Composable
private fun GameOverKpiItem(label: String, value: String, accent: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = accent,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.72f)
        )
    }
}

@Composable
internal fun SummaryRow(label: String, value: String, highlight: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.78f))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (highlight) SolitaireGlowYellow else Color.White)
    }
}

// SolitaireSolidexScene and SolitaireUpgradesScene extracted to SolitaireMetaScenes.kt


// =========================================================================
// DARK BOTTOM-SHEET PAUSE MENU OVERLAY (Unified with Lobby Settings & Theme Sheet)
// =========================================================================
@Composable
internal fun SolitairePauseMenuOverlay(
    fastMode: Boolean,
    instantSkipEval: Boolean = false,
    onSelectScoringPace: (fast: Boolean, instantSkip: Boolean) -> Unit,
    vfxEnabled: Boolean = true,
    reducedVfx: Boolean = false,
    onSelectVisualMotion: (vfx: Boolean, reduced: Boolean) -> Unit,
    onResume: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenRules: () -> Unit,
    onResetGuides: () -> Unit,
    onRestart: () -> Unit,
    onBackToLobby: () -> Unit,
    onExitAppGame: () -> Unit
) {
    val paceIndex = when {
        instantSkipEval -> 2
        fastMode -> 1
        else -> 0
    }
    val motionIndex = when {
        reducedVfx -> 2
        !vfxEnabled -> 1
        else -> 0
    }

    BackHandler(onBack = onResume)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(110f)
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onResume
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(sheetShape)
                .background(Color(0xFF171A21))
                .border(1.dp, Color.White.copy(alpha = 0.14f), sheetShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "暂停菜单",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SolitaireGlowYellow)
                        .clickable(onClick = onResume)
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "继续牌局",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireInkDark
                    )
                }
            }

            // Quick entrances: Theme & Audio
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("外观主题", Color.White.copy(alpha = 0.08f), Color.White, onOpenTheme)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("音频设置", Color.White.copy(alpha = 0.08f), Color.White, onOpenMusic)
                }
            }

            // Unified compact preferences card (6 scattered toggles -> 3 clean rows)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                PauseMenuSegmentedRow(
                    label = "计分节奏",
                    options = listOf("标准", "快速", "跳过"),
                    selectedIndex = paceIndex,
                    onSelect = { idx ->
                        when (idx) {
                            0 -> onSelectScoringPace(false, false)
                            1 -> onSelectScoringPace(true, false)
                            else -> onSelectScoringPace(true, true)
                        }
                    }
                )
                PauseMenuSegmentedRow(
                    label = "画面动效",
                    options = listOf("完整", "精简", "极简"),
                    selectedIndex = motionIndex,
                    onSelect = { idx ->
                        when (idx) {
                            0 -> onSelectVisualMotion(true, false)
                            1 -> onSelectVisualMotion(false, false)
                            else -> onSelectVisualMotion(false, true)
                        }
                    }
                )
            }

            // Rules & Guides (Glossary removed as it already lives inside Rules)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("规则说明", Color.White.copy(alpha = 0.08f), Color.White, onOpenRules)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("重看引导", Color.White.copy(alpha = 0.08f), Color.White, onResetGuides)
                }
            }

            // Run exit actions
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("重开新局", Color(0xFFEF4444).copy(alpha = 0.16f), Color(0xFFFCA5A5), onRestart)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("返回大厅", Color.White.copy(alpha = 0.08f), Color.White, onBackToLobby)
                }
            }

            Text(
                text = "退出返回 CardPocket",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.48f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onExitAppGame)
                    .padding(vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun PauseMenuSegmentedRow(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.86f)
        )
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.34f))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            options.forEachIndexed { idx, title ->
                val selected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) SolitaireGlowYellow else Color.Transparent)
                        .clickable { onSelect(idx) }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                        color = if (selected) SolitaireInkDark else Color.White.copy(alpha = 0.68f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PauseMenuButton(text: String, bg: Color, textColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(0.7.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}

/**
 * Solitaire(ish)-faithful full-screen cardless dark overlay.
 * Replaces legacy cream modal cards with a spacious full-screen dark surface,
 * crisp white typography, and translucent bottom pill actions.
 */
@Composable
internal fun SolitaireFullScreenOverlay(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    topColor: Color = Color(0xF6141824),
    bottomColor: Color = Color(0xFA0B0E16),
    headerTrailing: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable androidx.compose.foundation.layout.RowScope.() -> Unit)? = null,
    zIndex: Float = 115f,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(zIndex)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .stableStatusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Cardless centered/clean header
                if (headerTrailing != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = title,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 0.4.sp
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.64f)
                                )
                            }
                        }
                        headerTrailing()
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.64f)
                            )
                        }
                    }
                }

                // Main content area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )

                // Solitaire(ish) translucent bottom action dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (bottomBar != null) {
                        bottomBar()
                    } else {
                        SolitaireOverlayPillButton(
                            text = "关闭",
                            primary = false,
                            onClick = onDismiss
                        )
                    }
                }
            }
        }
}

@Composable
internal fun SolitaireOverlayPillButton(
    text: String,
    primary: Boolean = false,
    accentBg: Color? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = accentBg ?: if (primary) SolitaireGlowYellow else Color.White.copy(alpha = 0.12f)
    val borderColor = if (primary || accentBg != null) Color.Transparent else Color.White.copy(alpha = 0.24f)
    val textColor = when {
        accentBg != null -> Color.White
        primary -> Color(0xFF141824)
        else -> Color.White
    }
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
        label = "overlay_pill_press"
    )
    Box(
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
internal fun SolitaireDialogButton(
    text: String,
    onClick: () -> Unit
) {
    SolitaireOverlayPillButton(text = text, primary = true, onClick = onClick)
}

@Composable
internal fun ScoreDetailLine(label: String, value: String, accent: Color? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.72f)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent ?: Color.White
        )
    }
}

@Composable
internal fun SolitaireTableThemeSwatches(
    tableTheme: SolitaireTableTheme,
    onSelectTableTheme: (SolitaireTableTheme) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SolitaireTableTheme.entries.forEach { t ->
            val active = tableTheme == t
            val scale by animateFloatAsState(
                targetValue = if (active) 1.08f else 1f,
                animationSpec = tween(140),
                label = "table_swatch_scale"
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .then(
                        if (active) Modifier
                            .border(2.5.dp, Color(0xFF1F2422), CircleShape)
                            .padding(3.dp)
                            .border(1.5.dp, Color.White, CircleShape)
                        else Modifier.padding(2.dp)
                    )
                    .clip(CircleShape)
                    .background(
                        if (t == SolitaireTableTheme.AUTO) {
                            Brush.sweepGradient(
                                listOf(
                                    SolitaireTableTheme.EMERALD.swatch,
                                    SolitaireTableTheme.ROYAL_BLUE.swatch,
                                    SolitaireTableTheme.CRIMSON.swatch,
                                    SolitaireTableTheme.CARAMEL.swatch,
                                    SolitaireTableTheme.DUSK_PEAKS.swatch,
                                    SolitaireTableTheme.STARRY_FELT.swatch,
                                    SolitaireTableTheme.EMERALD.swatch
                                )
                            )
                        } else {
                            Brush.linearGradient(listOf(t.top, t.bottom))
                        }
                    )
                    .border(
                        width = if (active) 0.dp else 1.dp,
                        color = Color.Black.copy(alpha = 0.14f),
                        shape = CircleShape
                    )
                    .clickable { onSelectTableTheme(t) },
                contentAlignment = Alignment.Center
            ) {
                if (active) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.42f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "已选中",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SolitaireCardBackSwatches(
    cardBackTheme: SolitaireCardBackTheme,
    onSelectCardBackTheme: (SolitaireCardBackTheme) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SolitaireCardBackTheme.entries.forEach { b ->
            val active = cardBackTheme == b
            val scale by animateFloatAsState(
                targetValue = if (active) 1.08f else 1f,
                animationSpec = tween(140),
                label = "back_swatch_scale"
            )
            Box(
                modifier = Modifier
                    .size(34.dp, 44.dp)
                    .scale(scale)
                    .then(
                        if (active) Modifier
                            .border(2.5.dp, Color(0xFF1F2422), RoundedCornerShape(8.dp))
                            .padding(2.dp)
                        else Modifier.padding(1.dp)
                    )
                    .clip(RoundedCornerShape(6.dp))
                    .border(
                        width = if (active) 0.dp else 0.8.dp,
                        color = Color.Black.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onSelectCardBackTheme(b) },
                contentAlignment = Alignment.Center
            ) {
                if (b == SolitaireCardBackTheme.FOLLOW_TABLE) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(SolitaireCardBackBlue, SolitaireCardRed))),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!active) {
                            Text("自动", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                } else {
                    SolitaireBlueCardBack(
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 5.dp,
                        stackLayers = 0,
                        backColor = b.color
                    )
                }
                if (active) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFF1F2422))
                            .border(1.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "已选中",
                            tint = SolitaireGlowYellow,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SolitaireCoachMarkBanner(
    step: SolitaireGuideStep,
    reduceMotion: Boolean = false,
    onGotIt: () -> Unit,
    onSkipAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse = if (reduceMotion) {
        0.92f
    } else {
        val animated by rememberInfiniteTransition(label = "guide_pulse").animateFloat(
            initialValue = 0.65f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "guide_pulse_alpha"
        )
        animated
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1F2422))
            .border(1.8.dp, SolitaireGlowYellow.copy(alpha = pulse), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SolitaireGlowYellow)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = step.badge,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1F2422)
                )
            }
            Text(
                text = step.message,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "跳过引导",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.62f),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onSkipAll)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SolitaireGlowYellow)
                    .clickable(onClick = onGotIt)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "知道了",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2422)
                )
            }
        }
    }
}

@Composable
internal fun SolitaireConfettiOverlay(
    triggerTick: Int,
    fastMode: Boolean,
    reduceMotion: Boolean = false
) {
    if (reduceMotion) return
    val progress = remember { Animatable(1f) }
    var active by remember { mutableStateOf(false) }
    LaunchedEffect(triggerTick) {
        if (triggerTick > 0) {
            active = true
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = if (fastMode) 420 else 860)
            )
            active = false
        }
    }
    if (!active) return

    val colors = remember {
        listOf(
            Color(0xFFFDE047),
            Color(0xFFF59E0B),
            Color(0xFFEF3455),
            Color(0xFF10B981),
            Color(0xFF38BDF8),
            Color(0xFFF5F2EB)
        )
    }
    Canvas(modifier = Modifier.fillMaxSize().zIndex(45f)) {
        val p = progress.value
        val w = size.width
        val h = size.height
        val count = 26
        val alpha = (1f - (p - 0.55f).coerceAtLeast(0f) / 0.45f).coerceIn(0f, 1f)
        for (i in 0 until count) {
            val seed = (i * 73 + triggerTick * 17) % 100
            val startX = w * (0.12f + 0.76f * (seed / 100f))
            val driftX = ((i % 2 * 2 - 1) * (24f + (i % 5) * 18f)) * p
            val y = (-24f + (h * (0.36f + (i % 4) * 0.14f) * p) + 120f * p * p)
            val r = (4f + (i % 3) * 2.2f).dp.toPx()
            val col = colors[i % colors.size].copy(alpha = alpha)
            if (i % 3 == 0) {
                drawCircle(color = col, radius = r * 0.55f, center = Offset(startX + driftX, y))
            } else {
                drawRect(
                    color = col,
                    topLeft = Offset(startX + driftX - r * 0.5f, y - r * 0.35f),
                    size = androidx.compose.ui.geometry.Size(r * 1.1f, r * 0.55f)
                )
            }
        }
    }
}



internal fun solitaireTooltipEnterSpec() = spring<Float>(dampingRatio = 0.68f, stiffness = 460f)

internal fun solitaireTooltipExitSpec() = tween<Float>(
    durationMillis = 110,
    easing = androidx.compose.animation.core.FastOutLinearInEasing
)

@Composable
internal fun SolitaireAnchoredTooltipMotion(
    visible: Boolean,
    progress: Float,
    pivotFractionX: Float,
    belowAnchor: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val slidePx = with(density) { 6.dp.toPx() }
    val clamped = progress.coerceIn(0f, 1f)
    val startScale = if (visible) 0.82f else 0.90f
    val tipScale = startScale + (1f - startScale) * progress
    val shiftMag = (1f - clamped) * (if (visible) slidePx else slidePx * 0.67f)
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = tipScale
            scaleY = tipScale
            alpha = clamped
            translationY = if (belowAnchor) -shiftMag else shiftMag
            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(
                pivotFractionX = pivotFractionX,
                pivotFractionY = if (belowAnchor) 0f else 1f
            )
        }
    ) {
        content()
    }
}

@Composable
internal fun SolitaireGuideSpotlightOverlay(
    step: SolitaireGuideStep,
    reduceMotion: Boolean = false
) {
    val (fx, fy, rFrac) = when (step) {
        SolitaireGuideStep.DRAW -> Triple(0.16f, 0.24f, 0.14f)
        SolitaireGuideStep.STACK -> Triple(0.50f, 0.46f, 0.22f)
        SolitaireGuideStep.SUBMIT -> Triple(0.84f, 0.92f, 0.13f)
        SolitaireGuideStep.PERKS -> Triple(0.32f, 0.24f, 0.16f)
        SolitaireGuideStep.SHOP -> Triple(0.50f, 0.42f, 0.24f)
    }
    val ringPhase = if (reduceMotion) {
        0.5f
    } else {
        val t by rememberInfiniteTransition(label = "spotlight_ring").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400),
                repeatMode = RepeatMode.Restart
            ),
            label = "spotlight_ring_phase"
        )
        t
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width * fx
        val cy = size.height * fy
        val baseR = size.minDimension * rFrac
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.62f to Color.Black.copy(alpha = 0.08f),
                    1.0f to Color.Black.copy(alpha = 0.44f)
                ),
                center = Offset(cx, cy),
                radius = baseR * 1.9f
            )
        )
        val r1 = baseR * (0.86f + ringPhase * 0.34f)
        val a1 = ((1f - ringPhase) * 0.85f).coerceIn(0f, 1f)
        drawCircle(
            color = SolitaireGlowYellow.copy(alpha = a1),
            radius = r1,
            center = Offset(cx, cy),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.2f)
        )
        val r2 = baseR * (0.86f + ((ringPhase + 0.5f) % 1f) * 0.34f)
        val a2 = ((1f - ((ringPhase + 0.5f) % 1f)) * 0.65f).coerceIn(0f, 1f)
        drawCircle(
            color = Color.White.copy(alpha = a2),
            radius = r2,
            center = Offset(cx, cy),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.0f)
        )
    }
}


@Composable
internal fun SolitaireCardInspectDialog(
    info: SolitaireRoguelikeEngine.CardInspectionInfo,
    onDismiss: () -> Unit
) {
    val c = info.card
    val suitColor = if (c.isRed) Color(0xFFFF6B7A) else Color.White
    SolitaireFullScreenOverlay(
        title = "${c.suit.symbol}${c.rankLabel} 卡牌详情",
        subtitle = if (info.tyrantHalved) "当前受国王减益影响" else "局内单牌属性与预期触发",
        onDismiss = onDismiss,
        zIndex = 125f,
        bottomBar = {
            SolitaireOverlayPillButton(text = "知道了", primary = false, onClick = onDismiss)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            // Hero rank & suit medallion
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.5.dp, suitColor.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${c.suit.symbol}${c.rankLabel}",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = suitColor
                )
            }
            Text(
                text = "预计触发 ${info.expectedRepeats} 次",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF5EEAD4),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF0F766E).copy(alpha = 0.35f))
                    .border(1.dp, Color(0xFF2DD4BF).copy(alpha = 0.45f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ScoreDetailLine("基础底分", "+${SolitaireRoguelikeEngine.formatScore(info.baseChips)}")
                if (info.rankBonusChips > 0) {
                    ScoreDetailLine("点数卡永久底分", "+${info.rankBonusChips}", Color(0xFF38BDF8))
                }
                if (info.rankMultBonus > 0.001) {
                    ScoreDetailLine("点数卡永久倍率", "+${SolitaireRoguelikeEngine.formatMult(info.rankMultBonus)}", Color(0xFFFB7185))
                }
                if (info.tyrantHalved) {
                    ScoreDetailLine("国王减益", "本关基础底分减半", Color(0xFFF87171))
                }
            }
            if (info.tags.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    info.tags.forEach { tag ->
                        Text(
                            text = "• $tag",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.90f),
                            lineHeight = 19.sp
                        )
                    }
                }
            } else {
                Text(
                    text = "普通卡牌 · 可使用图腾、镀膜或变点道具强化",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.60f)
                )
            }
        }
    }
}
