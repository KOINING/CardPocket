package com.koining.cardpocket.ui.screens

import android.content.Context
import androidx.compose.foundation.background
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
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import com.koining.cardpocket.R
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.LedgerEntry
import com.koining.cardpocket.data.MiniGamesEngine
import com.koining.cardpocket.data.PrepaidCardItem
import com.koining.cardpocket.data.SubscriptionItem
import com.koining.cardpocket.security.ToolsCalculator
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import java.time.YearMonth

@Composable
fun ToolsHubScreen(
    subscriptions: List<SubscriptionItem>,
    prepaidCards: List<PrepaidCardItem>,
    ledgerEntries: List<LedgerEntry> = emptyList(),
    onOpenSubscriptions: () -> Unit,
    onOpenPrepaidCards: () -> Unit,
    onOpenLedger: () -> Unit = {},
    onOpenStressToy: () -> Unit = {},
    onOpenDailyFortune: () -> Unit = {},
    onOpenFocusTimer: () -> Unit = {},
    onOpenMiniGames: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    val monthlySubTotal = remember(subscriptions) {
        ToolsCalculator.formatMoney(ToolsCalculator.monthlyTotal(subscriptions))
    }
    val prepaidBalance = remember(prepaidCards) {
        ToolsCalculator.formatMoney(ToolsCalculator.totalPrepaidBalance(prepaidCards))
    }
    val prepaidCounts = remember(prepaidCards) {
        ToolsCalculator.totalPrepaidCounts(prepaidCards)
    }
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var summaryRefreshTick by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                summaryRefreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val miniGamesSummary = remember(context, summaryRefreshTick) {
        val prefs = context.getSharedPreferences("cardpocket_mini_games_prefs", Context.MODE_PRIVATE)
        val best2048 = prefs.getInt("best_2048_score", 0)
        val bestSchulte5 = prefs.getLong("best_schulte_ms_5", 0L)
        val bestMinesStd = prefs.getLong("best_mines_ms_STANDARD", 0L)
        val sudokuDailyDone = prefs.getString("sudoku_daily_done_date", "") ==
            com.koining.cardpocket.data.SudokuEngine.todayKey()
        val parts = buildList {
            if (best2048 > 0) add("2048 $best2048")
            if (bestSchulte5 > 0L) add("舒尔特 ${MiniGamesEngine.formatElapsedSeconds(bestSchulte5)}")
            if (bestMinesStd > 0L) add("扫雷 ${MiniGamesEngine.formatElapsedSeconds(bestMinesStd)}")
            if (sudokuDailyDone) add("今日数独✓")
        }
        parts.take(2).joinToString(" · ").ifBlank { null }
    }
    val currentMonthExpense = remember(ledgerEntries) {
        val monthItems = ToolsCalculator.filterLedgerByMonth(ledgerEntries, YearMonth.now())
        ToolsCalculator.ledgerExpenseTotal(monthItems)
    }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = "工具",
                    scrollFraction = scrollFraction,
                    onBack = null
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .stableStatusBarsPadding()
                        .height(62.dp)
                )

                Text(
                    text = "日常实用工具",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ToolGridTile(
                        icon = Icons.Filled.Autorenew,
                        iconTint = Color(0xFF0066FF),
                        title = "订阅管家",
                        subtitle = "自动续费与周期账单",
                        badgeText = if (subscriptions.isEmpty()) {
                            null
                        } else {
                            "${subscriptions.size} 项 · ¥$monthlySubTotal/月"
                        },
                        onClick = onOpenSubscriptions,
                        modifier = Modifier.weight(1f)
                    )

                    ToolGridTile(
                        icon = Icons.Filled.ConfirmationNumber,
                        iconTint = Color(0xFF10B981),
                        title = "储值次卡",
                        subtitle = "余额与次数消费追踪",
                        badgeText = when {
                            prepaidCards.isEmpty() -> null
                            prepaidCounts > 0 -> "¥$prepaidBalance · ${prepaidCounts}次"
                            else -> "${prepaidCards.size} 张 · ¥$prepaidBalance"
                        },
                        onClick = onOpenPrepaidCards,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ToolGridTile(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        iconTint = Color(0xFFF59E0B),
                        title = "极简记账",
                        subtitle = "随手记账与收支汇总",
                        badgeText = if (currentMonthExpense <= 0.0) {
                            null
                        } else {
                            "本月 ¥${ToolsCalculator.formatMoney(currentMonthExpense)}"
                        },
                        onClick = onOpenLedger,
                        modifier = Modifier.weight(1f)
                    )

                    ToolGridTile(
                        icon = androidx.compose.ui.graphics.vector.ImageVector.vectorResource(R.drawable.ic_stress_toy),
                        iconTint = Color(0xFF8B5CF6),
                        title = "解压玩具",
                        subtitle = "木鱼、骰子与抛硬币",
                        badgeText = null,
                        onClick = onOpenStressToy,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ToolGridTile(
                        icon = ImageVector.vectorResource(id = R.drawable.ic_daily_fortune),
                        iconTint = Color(0xFFEC4899),
                        title = "每日一签",
                        subtitle = "翻卡抽取今日签文",
                        badgeText = null,
                        onClick = onOpenDailyFortune,
                        modifier = Modifier.weight(1f)
                    )

                    ToolGridTile(
                        icon = ImageVector.vectorResource(id = R.drawable.ic_focus_clock),
                        iconTint = Color(0xFF0EA5E9),
                        title = "专注时钟",
                        subtitle = "翻页时钟与专注计时",
                        badgeText = null,
                        onClick = onOpenFocusTimer,
                        modifier = Modifier.weight(1f)
                    )
                }

                ToolBannerCard(
                    icon = ImageVector.vectorResource(id = R.drawable.ic_mini_games),
                    iconTint = Color(0xFF6366F1),
                    title = "轻松小游戏",
                    subtitle = "2048、舒尔特、扫雷、数独与接龙奇旅",
                    badgeText = miniGamesSummary,
                    onClick = onOpenMiniGames
                )

                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }
}

@Composable
private fun ToolGridTile(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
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
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(30.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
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
                        color = iconTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(iconTint.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolBannerCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!badgeText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = iconTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(iconTint.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
