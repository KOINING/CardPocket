package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.ui.res.vectorResource
import com.koining.cardpocket.R
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.AiConfig
import com.koining.cardpocket.data.LedgerEntry
import com.koining.cardpocket.data.LedgerType
import com.koining.cardpocket.data.PrepaidCardItem
import com.koining.cardpocket.data.SubscriptionItem
import com.koining.cardpocket.data.ToolsAiHelper
import com.koining.cardpocket.security.ToolsCalculator
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.FloatingGlassIconButton
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassChip
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousConfirmBottomSheet
import com.koining.cardpocket.ui.components.LuminousDialog
import com.koining.cardpocket.ui.components.LuminousDivider
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.LuminousTextField
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

private val EXPENSE_CATEGORIES = listOf("餐饮", "购物", "交通", "日用", "娱乐", "医疗", "住房", "其他")
private val INCOME_CATEGORIES = listOf("工资", "兼职", "理财", "红包", "其他")

@Composable
fun LedgerScreen(
    entries: List<LedgerEntry>,
    subscriptions: List<SubscriptionItem>,
    prepaidCards: List<PrepaidCardItem>,
    bankCardTitles: List<String>,
    onBack: () -> Unit,
    onSave: (LedgerEntry) -> Unit,
    onDelete: (String) -> Unit,
    onOpenSubscriptions: () -> Unit,
    onOpenPrepaidCards: () -> Unit,
    aiConfig: AiConfig = AiConfig(),
    onOpenAiSettings: () -> Unit = {}
) {
    val listState = rememberLazyListState()
    val isDark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val aiReady = remember(aiConfig) { ToolsAiHelper.isAiReady(aiConfig) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var editingEntry by remember { mutableStateOf<LedgerEntry?>(null) }
    var isAiDraftEntry by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<LedgerEntry?>(null) }

    // AI quick entry state
    var aiQuickInput by remember { mutableStateOf("") }
    var aiParsing by remember { mutableStateOf(false) }
    var aiQuickError by remember { mutableStateOf<String?>(null) }

    // AI monthly analysis state (cached per month with data snapshot signature)
    var aiAnalysisMap by remember { mutableStateOf<Map<YearMonth, Pair<String, String>>>(emptyMap()) }
    var aiAnalyzing by remember { mutableStateOf(false) }
    var aiAnalysisError by remember { mutableStateOf<String?>(null) }

    val scrollFraction by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 90f).coerceIn(0f, 1f)
        }
    }
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 76.dp

    val monthEntries = remember(entries, currentMonth) {
        ToolsCalculator.filterLedgerByMonth(entries, currentMonth)
    }
    val expenseTotal = remember(monthEntries) { ToolsCalculator.ledgerExpenseTotal(monthEntries) }
    val incomeTotal = remember(monthEntries) { ToolsCalculator.ledgerIncomeTotal(monthEntries) }
    val subMonthlyTotal = remember(subscriptions) { ToolsCalculator.monthlyTotal(subscriptions) }
    val prepaidBalanceTotal = remember(prepaidCards) { ToolsCalculator.totalPrepaidBalance(prepaidCards) }
    val realExpenseTotal = expenseTotal + subMonthlyTotal
    val netBalance = incomeTotal - realExpenseTotal
    val categoryStats = remember(monthEntries) {
        ToolsCalculator.ledgerExpenseByCategory(monthEntries).take(5)
    }
    val groupedByDate = remember(monthEntries) {
        monthEntries.groupBy { it.date.ifBlank { "未填日期" } }
    }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = if (monthEntries.isEmpty()) 0f else scrollFraction,
            scrollSignal = { listState.firstVisibleItemIndex * 100000 + listState.firstVisibleItemScrollOffset },
            topBar = {
                CollapsingBlurTopBar(
                    title = "极简记账",
                    scrollFraction = if (monthEntries.isEmpty()) 0f else scrollFraction,
                    onBack = onBack,
                    actions = {
                        FloatingGlassIconButton(
                            icon = Icons.Filled.Add,
                            contentDescription = "记一笔",
                            onClick = {
                                editingEntry = null
                                isAiDraftEntry = false
                                showEditor = true
                            }
                        )
                    }
                )
            }
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topPadding,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Month selector + summary card
                item(key = "summary") {
                    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                                    Icon(
                                        imageVector = Icons.Filled.ChevronLeft,
                                        contentDescription = "上个月",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "${currentMonth.year}年${currentMonth.monthValue}月",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = "下个月",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                LedgerStatColumn(
                                    label = if (subMonthlyTotal > 0.0) "总支出(含订阅)" else "本月支出",
                                    value = "¥${ToolsCalculator.formatMoney(realExpenseTotal)}",
                                    color = Color(0xFFEF4444)
                                )
                                LedgerStatColumn(
                                    label = "本月收入",
                                    value = "¥${ToolsCalculator.formatMoney(incomeTotal)}",
                                    color = Color(0xFF10B981)
                                )
                                LedgerStatColumn(
                                    label = "本月结余",
                                    value = "${if (netBalance < 0) "-" else ""}¥${ToolsCalculator.formatMoney(kotlin.math.abs(netBalance))}",
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Linked Subscriptions & Prepaid Cards strip
                item(key = "linked_strip") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiquidGlassCard(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(22.dp),
                            onClick = onOpenSubscriptions
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Autorenew,
                                    contentDescription = null,
                                    tint = Color(0xFF0066FF),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "订阅固定/月",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "¥${ToolsCalculator.formatMoney(subMonthlyTotal)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        LiquidGlassCard(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(22.dp),
                            onClick = onOpenPrepaidCards
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "储值总余额",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "¥${ToolsCalculator.formatMoney(prepaidBalanceTotal)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // AI section: collapse into a single subtle banner when AI is disabled
                if (!aiReady) {
                    item(key = "ai_disabled_banner") {
                        LiquidGlassCard(
                            shape = RoundedCornerShape(com.koining.cardpocket.ui.components.LuminousRadius.Card),
                            onClick = onOpenAiSettings
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFF0066FF),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "开启 AI 后支持一句话记账与月度消费分析",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = "前往 AI 设置",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                } else {
                    // AI Quick Entry card (only sends the single typed sentence)
                    item(key = "ai_quick_entry") {
                        LiquidGlassCard(shape = RoundedCornerShape(com.koining.cardpocket.ui.components.LuminousRadius.Card)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color(0xFF0066FF),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "一句话 AI 记账",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "已连接 AI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF10B981)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val quickFieldBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF3F4F8)
                                    val quickFieldBorder = if (isDark) {
                                        Color.White.copy(alpha = 0.08f)
                                    } else {
                                        Color.Black.copy(alpha = 0.06f)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(com.koining.cardpocket.ui.components.LuminousRadius.Inner))
                                            .background(quickFieldBg)
                                            .then(
                                                Modifier.border(
                                                    width = 0.8.dp,
                                                    color = quickFieldBorder,
                                                    shape = RoundedCornerShape(com.koining.cardpocket.ui.components.LuminousRadius.Inner)
                                                )
                                            )
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (aiQuickInput.isEmpty()) {
                                            Text(
                                                text = "例：午饭牛肉面 28 微信",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        androidx.compose.foundation.text.BasicTextField(
                                            value = aiQuickInput,
                                            onValueChange = {
                                                aiQuickInput = it
                                                aiQuickError = null
                                            },
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF0066FF)),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    LuminousPillButton(
                                        text = if (aiParsing) "解析中" else "识别",
                                        height = 44.dp,
                                        onClick = {
                                            if (aiParsing) return@LuminousPillButton
                                            if (aiQuickInput.isBlank()) {
                                                aiQuickError = "请先输入一句消费或收入描述"
                                                return@LuminousPillButton
                                            }
                                            aiQuickError = null
                                            aiParsing = true
                                            scope.launch {
                                                val result = ToolsAiHelper.parseLedgerEntry(
                                                    config = aiConfig,
                                                    userText = aiQuickInput,
                                                    today = LocalDate.now(),
                                                    expenseCategories = EXPENSE_CATEGORIES,
                                                    incomeCategories = INCOME_CATEGORIES
                                                )
                                                aiParsing = false
                                                result.onSuccess { draft ->
                                                    editingEntry = LedgerEntry(
                                                        type = draft.type,
                                                        amount = draft.amount,
                                                        category = draft.category,
                                                        date = draft.date,
                                                        note = draft.note
                                                    )
                                                    isAiDraftEntry = true
                                                    showEditor = true
                                                    aiQuickInput = ""
                                                }.onFailure { err ->
                                                    aiQuickError = err.message ?: "识别失败，请检查 AI 设置"
                                                }
                                            }
                                        }
                                    )
                                }

                                aiQuickError?.let { msg ->
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFEF4444)
                                    )
                                }
                            }
                        }
                    }

                    // AI Monthly Analysis card (only sends anonymized category totals)
                    if (monthEntries.isNotEmpty() || subMonthlyTotal > 0.0) {
                        item(key = "ai_monthly_analysis") {
                            val currentSnapshot = "${monthEntries.size}_${expenseTotal}_${incomeTotal}_${subMonthlyTotal}"
                            val cachedEntry = aiAnalysisMap[currentMonth]
                            val analysisText = cachedEntry?.second
                            val isAnalysisStale = cachedEntry != null && cachedEntry.first != currentSnapshot
                            LiquidGlassCard(shape = RoundedCornerShape(com.koining.cardpocket.ui.components.LuminousRadius.Card)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = Color(0xFF8B5CF6),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "AI 月度消费分析",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (aiAnalyzing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = Color(0xFF8B5CF6)
                                            )
                                        } else {
                                            Text(
                                                text = if (analysisText != null) "重新分析" else "生成分析",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF0066FF),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(com.koining.cardpocket.ui.components.LuminousRadius.Chip))
                                                    .clickable {
                                                        aiAnalysisError = null
                                                        aiAnalyzing = true
                                                        val snapshotAtRequest = currentSnapshot
                                                        scope.launch {
                                                            val res = ToolsAiHelper.analyzeMonthlyLedger(
                                                                config = aiConfig,
                                                                yearMonth = currentMonth,
                                                                incomeTotal = incomeTotal,
                                                                expenseTotal = expenseTotal,
                                                                subMonthlyTotal = subMonthlyTotal,
                                                                categoryStats = categoryStats
                                                            )
                                                            aiAnalyzing = false
                                                            res.onSuccess { text ->
                                                                aiAnalysisMap = aiAnalysisMap + (currentMonth to (snapshotAtRequest to text))
                                                            }.onFailure { err ->
                                                                aiAnalysisError = err.message ?: "分析失败，请稍后重试"
                                                            }
                                                        }
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    when {
                                        analysisText != null -> {
                                            Text(
                                                text = analysisText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                lineHeight = MaterialTheme.typography.bodySmall.lineHeight
                                            )
                                            if (isAnalysisStale) {
                                                Text(
                                                    text = "本月数据已更新，可点「重新分析」刷新结论。",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFF59E0B)
                                                )
                                            }
                                        }
                                        aiAnalysisError != null -> Text(
                                            text = aiAnalysisError!!,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFEF4444)
                                        )
                                        else -> Text(
                                            text = "仅上传脱敏后的分类汇总数字，不发送明细备注或任何卡号密码。",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Category breakdown card
                if (categoryStats.isNotEmpty() && expenseTotal > 0.0) {
                    item(key = "categories") {
                        LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "支出分类排行",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                categoryStats.forEach { (cat, sum) ->
                                    val ratio = (sum / expenseTotal).toFloat().coerceIn(0f, 1f)
                                    val (catIcon, catTint) = categoryIconAndColor(cat, LedgerType.EXPENSE)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = catIcon,
                                                    contentDescription = null,
                                                    tint = catTint,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = cat,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Text(
                                                text = "¥${ToolsCalculator.formatMoney(sum)} (${(ratio * 100).toInt()}%)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(ratio)
                                                    .height(5.dp)
                                                    .clip(CircleShape)
                                                    .background(catTint)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Entries list or empty state
                if (monthEntries.isEmpty()) {
                    item(key = "empty") {
                        LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "本月暂无收支记录",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "点击右上角 + 随手记一笔，纯本地加密存储",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    groupedByDate.forEach { (dateLabel, dayList) ->
                        item(key = "date_$dateLabel") {
                            val dayExpense = ToolsCalculator.ledgerExpenseTotal(dayList)
                            val dayIncome = ToolsCalculator.ledgerIncomeTotal(dayList)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dateLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val summaryParts = buildList {
                                        if (dayIncome > 0.0) add("收 ¥${ToolsCalculator.formatMoney(dayIncome)}")
                                        if (dayExpense > 0.0) add("支 ¥${ToolsCalculator.formatMoney(dayExpense)}")
                                    }.joinToString("  ")
                                    Text(
                                        text = summaryParts,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        dayList.forEachIndexed { idx, entry ->
                                            val (icon, tint) = categoryIconAndColor(entry.category, entry.type)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        editingEntry = entry
                                                        isAiDraftEntry = false
                                                        showEditor = true
                                                    }
                                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    tint = tint,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = entry.category,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Medium,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    val sub = listOfNotNull(
                                                        entry.note.takeIf { it.isNotBlank() },
                                                        entry.linkedCardTitle.takeIf { it.isNotBlank() }
                                                    ).joinToString(" · ")
                                                    if (sub.isNotBlank()) {
                                                        Text(
                                                            text = sub,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "${if (entry.type == LedgerType.EXPENSE) "-" else "+"}¥${ToolsCalculator.formatMoney(entry.amount)}",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (entry.type == LedgerType.EXPENSE) {
                                                        MaterialTheme.colorScheme.onSurface
                                                    } else {
                                                        Color(0xFF10B981)
                                                    }
                                                )
                                                IconButton(
                                                    onClick = { pendingDelete = entry },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = ImageVector.vectorResource(id = R.drawable.ic_remove_circle),
                                                        contentDescription = "删除",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }
                                            }
                                            if (idx < dayList.lastIndex) {
                                                LuminousDivider()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        LedgerEditorDialog(
            initial = editingEntry,
            isAiDraft = isAiDraftEntry,
            bankCardTitles = bankCardTitles,
            onDismiss = {
                showEditor = false
                isAiDraftEntry = false
            },
            onSave = { entry ->
                onSave(entry)
                showEditor = false
                isAiDraftEntry = false
            }
        )
    }

    pendingDelete?.let { entry ->
        LuminousConfirmBottomSheet(
            title = "删除这笔${entry.type.displayName}？",
            message = "${entry.category} · ¥${ToolsCalculator.formatMoney(entry.amount)}，删除后无法恢复。",
            confirmText = "删除",
            isDestructive = true,
            onConfirm = {
                onDelete(entry.id)
                pendingDelete = null
            },
            onDismissRequest = { pendingDelete = null }
        )
    }
}

@Composable
private fun LedgerStatColumn(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LedgerEditorDialog(
    initial: LedgerEntry?,
    isAiDraft: Boolean = false,
    bankCardTitles: List<String>,
    onDismiss: () -> Unit,
    onSave: (LedgerEntry) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var type by remember { mutableStateOf(initial?.type ?: LedgerType.EXPENSE) }
    var amountText by remember {
        mutableStateOf(initial?.let { ToolsCalculator.formatMoney(it.amount) }.orEmpty())
    }
    var category by remember {
        mutableStateOf(initial?.category ?: "餐饮")
    }
    var date by remember {
        mutableStateOf(initial?.date?.ifBlank { LocalDate.now().toString() } ?: LocalDate.now().toString())
    }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var linkedCard by remember { mutableStateOf(initial?.linkedCardTitle.orEmpty()) }

    val categories = if (type == LedgerType.EXPENSE) EXPENSE_CATEGORIES else INCOME_CATEGORIES
    val parsedAmount = amountText.toDoubleOrNull()
    val canSave = parsedAmount != null && parsedAmount > 0.0

    LuminousDialog(
        title = when {
            isAiDraft -> "确认 AI 账目"
            initial == null -> "记一笔"
            else -> "编辑账目"
        },
        onDismissRequest = onDismiss,
        confirmText = "保存",
        confirmEnabled = canSave,
        dismissText = "取消",
        onConfirm = {
            if (canSave) {
                onSave(
                    LedgerEntry(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        type = type,
                        amount = parsedAmount!!,
                        category = category,
                        date = date.trim().ifBlank { LocalDate.now().toString() },
                        note = note.trim(),
                        linkedCardTitle = linkedCard.trim(),
                        createdAt = initial?.createdAt ?: System.currentTimeMillis()
                    )
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val trackBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE6E6EC)
            val activeBg = if (isDark) Color(0xFF48484A) else Color.White
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(trackBg)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                LedgerType.entries.forEach { option ->
                    val selected = type == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) activeBg else Color.Transparent)
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null
                            ) {
                                type = option
                                val nextCats = if (option == LedgerType.EXPENSE) EXPENSE_CATEGORIES else INCOME_CATEGORIES
                                if (category !in nextCats) category = nextCats.first()
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            LuminousTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = "金额（元）*",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                onCard = isDark
            )

            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    LiquidGlassChip(
                        label = cat,
                        selected = category == cat,
                        onClick = { category = cat }
                    )
                }
            }

            var showDatePicker by remember { mutableStateOf(false) }
            com.koining.cardpocket.ui.components.LuminousDateField(
                label = "日期",
                value = date,
                onClick = { showDatePicker = true },
                onCard = isDark
            )
            if (showDatePicker) {
                com.koining.cardpocket.ui.components.LuminousDatePickerDialog(
                    title = "选择账目日期",
                    initialDate = date,
                    onDismissRequest = { showDatePicker = false },
                    onDateSelected = {
                        date = it
                        showDatePicker = false
                    }
                )
            }

            LuminousTextField(
                value = note,
                onValueChange = { note = it },
                label = "备注（可选）",
                onCard = isDark
            )
        }
    }
}

private fun categoryIconAndColor(category: String, type: LedgerType): Pair<ImageVector, Color> {
    if (type == LedgerType.INCOME) {
        return when (category) {
            "工资" -> Icons.Filled.Work to Color(0xFF10B981)
            "兼职" -> Icons.Filled.AccountBalanceWallet to Color(0xFF0EA5E9)
            "理财" -> Icons.AutoMirrored.Filled.TrendingUp to Color(0xFF0066FF)
            "红包" -> Icons.Filled.CardGiftcard to Color(0xFFEF4444)
            else -> Icons.Filled.MoreHoriz to Color(0xFF64748B)
        }
    }
    return when (category) {
        "餐饮" -> Icons.Filled.Restaurant to Color(0xFFF59E0B)
        "购物" -> Icons.Filled.ShoppingBag to Color(0xFFEC4899)
        "交通" -> Icons.Filled.DirectionsBus to Color(0xFF0EA5E9)
        "日用" -> Icons.AutoMirrored.Filled.ReceiptLong to Color(0xFF6366F1)
        "娱乐" -> Icons.Filled.Movie to Color(0xFF8B5CF6)
        "医疗" -> Icons.Filled.LocalHospital to Color(0xFFEF4444)
        "住房" -> Icons.Filled.Home to Color(0xFF10B981)
        else -> Icons.Filled.MoreHoriz to Color(0xFF64748B)
    }
}
