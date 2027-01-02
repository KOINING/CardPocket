package com.koining.cardpocket.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.koining.cardpocket.R
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import kotlinx.coroutines.launch
import kotlin.math.abs

// =========================================================================
// 2. RUN SETUP SCENE (Horizontal Big-Card Carousel: Starter Decks + Daily + Classic)
// =========================================================================
private data class SetupChallengeRule(
    val id: String,
    val title: String,
    val shortTag: String,
    val desc: String,
    val enabled: Boolean,
    val onToggle: () -> Unit
)

private sealed interface SetupCarouselEntry {
    data class Starter(val deck: SolitaireRoguelikeEngine.StarterDeck) : SetupCarouselEntry
    data object Daily : SetupCarouselEntry
    data object Classic : SetupCarouselEntry
}

@Composable
internal fun SolitaireSetupScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    cardBackColor: Color,
    feltTopColor: Color,
    selectedDeck: SolitaireRoguelikeEngine.StarterDeck,
    limitReshuffles: Boolean,
    onToggleLimitReshuffles: () -> Unit,
    onSelectDeck: (SolitaireRoguelikeEngine.StarterDeck) -> Unit,
    customSeed: String = "",
    onCustomSeedChange: (String) -> Unit = {},
    onStart: () -> Unit,
    onStartDaily: () -> Unit = onStart,
    onStartClassic: () -> Unit = {},
    classicWins: Int = 0,
    onBack: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var showRulesSheet by remember { mutableStateOf(false) }

    val entries = remember {
        buildList<SetupCarouselEntry> {
            SolitaireRoguelikeEngine.StarterDeck.entries.sortedBy { SolitaireRoguelikeEngine.requiredRankForDeck(it) }.forEach { add(SetupCarouselEntry.Starter(it)) }
            add(SetupCarouselEntry.Daily)
            add(SetupCarouselEntry.Classic)
        }
    }
    val dailyIndex = remember(entries) { entries.indexOfFirst { it is SetupCarouselEntry.Daily } }
    val classicIndex = remember(entries) { entries.indexOfFirst { it is SetupCarouselEntry.Classic } }
    val initialPage = remember(selectedDeck) {
        entries.indexOfFirst { it is SetupCarouselEntry.Starter && it.deck == selectedDeck }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { entries.size })

    // Keep selectedDeck in sync when swiping across unlocked StarterDecks
    LaunchedEffect(pagerState.currentPage, meta.metaCoins, meta.discoveredPerks.size) {
        val current = entries.getOrNull(pagerState.currentPage)
        if (current is SetupCarouselEntry.Starter && SolitaireRoguelikeEngine.isDeckUnlocked(current.deck, meta)) {
            onSelectDeck(current.deck)
        }
    }

    val challengeRules = listOf(
        SetupChallengeRule(
            id = "limit_reshuffles",
            title = "限制重洗",
            shortTag = "限制重洗",
            desc = "每关前 2 次重洗免费，之后每次递增 1 金币（1、2、3…）",
            enabled = limitReshuffles,
            onToggle = onToggleLimitReshuffles
        )
    )
    val activeRules = challengeRules.filter { it.enabled }
    val hasCustomOptions = activeRules.isNotEmpty() || customSeed.isNotEmpty()

    val currentEntry = entries[pagerState.currentPage]
    val isCurrentUnlocked = when (currentEntry) {
        is SetupCarouselEntry.Starter -> SolitaireRoguelikeEngine.isDeckUnlocked(currentEntry.deck, meta)
        SetupCarouselEntry.Daily, SetupCarouselEntry.Classic -> true
    }
    val currentReqRank = when (currentEntry) {
        is SetupCarouselEntry.Starter -> SolitaireRoguelikeEngine.requiredRankForDeck(currentEntry.deck)
        else -> 1
    }

    val dailyGoals = remember(meta) {
        SolitaireRoguelikeEngine.dailyGoalsForDate(
            dateKey = SolitaireRoguelikeEngine.todaySeedKey(),
            run = null,
            meta = meta
        )
    }
    val dailyDone = remember(meta.dailyCompletedDate) {
        meta.dailyCompletedDate == SolitaireRoguelikeEngine.todaySeedKey()
    }

    BackHandler(enabled = showRulesSheet) {
        showRulesSheet = false
    }

    // Sits directly on the global SolitaireTabletopBackground (no hardcoded backdrop color)
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .stableStatusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Minimalist Centered Header + Quick Mode Jump Pills
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "选择牌组",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SetupModeChip(
                        label = "起始牌组",
                        selected = currentEntry is SetupCarouselEntry.Starter,
                        onClick = {
                            val idx = entries.indexOfFirst { it is SetupCarouselEntry.Starter && it.deck == selectedDeck }.coerceAtLeast(0)
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        }
                    )
                    SetupModeChip(
                        label = if (dailyDone) "每日挑战 ✓" else "每日挑战",
                        selected = currentEntry is SetupCarouselEntry.Daily,
                        accent = SolitaireGlowYellow,
                        onClick = {
                            if (dailyIndex >= 0) scope.launch { pagerState.animateScrollToPage(dailyIndex) }
                        }
                    )
                    SetupModeChip(
                        label = "经典接龙",
                        selected = currentEntry is SetupCarouselEntry.Classic,
                        accent = Color(0xFF34D399),
                        onClick = {
                            if (classicIndex >= 0) scope.launch { pagerState.animateScrollToPage(classicIndex) }
                        }
                    )
                }
            }

            // 2. Centerpiece Horizontal Big-Card Carousel + Cardless Info Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val pagerHeight = (maxHeight * 0.92f).coerceIn(210.dp, 316.dp)
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 82.dp),
                    pageSpacing = 14.dp,
                    beyondViewportPageCount = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(pagerHeight)
                ) { page ->
                    val entry = entries[page]
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                        .coerceIn(-1.5f, 1.5f)
                    val absOffset = abs(pageOffset).coerceAtMost(1f)
                    val scale = 1f - 0.14f * absOffset
                    val tiltDeg = -pageOffset * 6f
                    val cardAlpha = 1f - 0.28f * absOffset

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                rotationZ = tiltDeg
                                alpha = cardAlpha
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        SetupBigDeckCard(
                            entry = entry,
                            meta = meta,
                            cardBackColor = cardBackColor,
                            dailyDone = dailyDone,
                            classicWins = classicWins,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.68f)
                                .clickable {
                                    if (page != pagerState.currentPage) {
                                        scope.launch { pagerState.animateScrollToPage(page) }
                                    }
                                }
                        )
                    }
                }

                // Clean centered title + status badge + description directly on tabletop
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val title = when (currentEntry) {
                        is SetupCarouselEntry.Starter -> currentEntry.deck.title
                        SetupCarouselEntry.Daily -> "每日挑战"
                        SetupCarouselEntry.Classic -> "经典接龙"
                    }
                    val badgeText = when (currentEntry) {
                        is SetupCarouselEntry.Starter -> if (isCurrentUnlocked) "公平开局 · 5槽 3牌 6金" else "皇家 Lv.$currentReqRank 解锁"
                        SetupCarouselEntry.Daily -> when {
                            meta.dailyStreak >= 2 -> "连胜 ${meta.dailyStreak} 天 · 每日固定种子"
                            dailyDone -> "今日已通关 · 可重复冲分"
                            else -> "全球同种子 · 每日 3 项微目标"
                        }
                        SetupCarouselEntry.Classic -> if (classicWins > 0) "4 槽收牌 · 已胜 $classicWins 局" else "传统克朗代克 · 抽1/抽3"
                    }
                    val desc = when (currentEntry) {
                        is SetupCarouselEntry.Starter -> currentEntry.deck.desc
                        SetupCarouselEntry.Daily -> "每日固定牌序，完成目标领额外经验"
                        SetupCarouselEntry.Classic -> "经典四花色收牌，支持抽1/抽3与自动收尾"
                    }

                    Text(
                        text = title,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                            .border(
                                1.dp,
                                if (!isCurrentUnlocked) Color(0xFFFF6B81).copy(alpha = 0.55f)
                                else SolitaireGlowYellow.copy(alpha = 0.40f),
                                CircleShape
                            )
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isCurrentUnlocked) Color(0xFFFFB4BE) else SolitaireGlowYellow,
                            softWrap = false
                        )
                    }

                    Text(
                        text = desc,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Show today's 3 micro-goals cleanly when Daily card is focused
                    if (currentEntry is SetupCarouselEntry.Daily) {
                        Row(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.24f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dailyGoals.forEach { goal ->
                                Text(
                                    text = "${if (goal.isCompleted) "✓" else "○"} ${
                                        goal.title
                                            .replace("当日推进到", "到")
                                            .replace("单局凑出 ", "")
                                            .replace("单次结算 ", "")
                                            .replace("同时装备 ", "")
                                    }",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (goal.isCompleted) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.82f),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Minimalist page dots
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        entries.forEachIndexed { idx, entry ->
                            val isSelected = idx == pagerState.currentPage
                            val dotColor = when {
                                isSelected && entry is SetupCarouselEntry.Daily -> SolitaireGlowYellow
                                isSelected && entry is SetupCarouselEntry.Classic -> Color(0xFF34D399)
                                isSelected -> Color.White
                                else -> Color.White.copy(alpha = 0.28f)
                            }
                            Box(
                                modifier = Modifier
                                    .width(if (isSelected) 16.dp else 6.dp)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(idx) }
                                    }
                            )
                        }
                    }
                }
            }

            // 3. Bottom Action Bar: [←] [▶ 开始] [⚙ 挑战/种子]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SetupCircleActionButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    desc = "返回",
                    onClick = onBack
                )

                val startInteraction = remember { MutableInteractionSource() }
                val startPressed by startInteraction.collectIsPressedAsState()
                val startScale by animateFloatAsState(
                    targetValue = if (startPressed && isCurrentUnlocked) 0.96f else 1f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
                    label = "setup_start_press"
                )
                val startBg = when {
                    !isCurrentUnlocked -> Color(0xFF1F2422).copy(alpha = 0.55f)
                    currentEntry is SetupCarouselEntry.Classic -> Color(0xFF144535)
                    else -> Color(0xFF1F2422)
                }
                val startAccent = when {
                    !isCurrentUnlocked -> Color.White.copy(alpha = 0.45f)
                    currentEntry is SetupCarouselEntry.Classic -> Color(0xFF34D399)
                    else -> SolitaireGlowYellow
                }
                val startLabel = when {
                    !isCurrentUnlocked -> "Lv.$currentReqRank 解锁"
                    currentEntry is SetupCarouselEntry.Daily -> "开始每日挑战"
                    currentEntry is SetupCarouselEntry.Classic -> "进入经典接龙"
                    else -> "开始"
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .graphicsLayer {
                            scaleX = startScale
                            scaleY = startScale
                        }
                        .shadow(if (isCurrentUnlocked) 8.dp else 0.dp, CircleShape)
                        .clip(CircleShape)
                        .background(startBg)
                        .border(
                            1.5.dp,
                            if (isCurrentUnlocked) startAccent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f),
                            CircleShape
                        )
                        .clickable(
                            enabled = isCurrentUnlocked,
                            interactionSource = startInteraction,
                            indication = null
                        ) {
                            when (currentEntry) {
                                is SetupCarouselEntry.Starter -> {
                                    onSelectDeck(currentEntry.deck)
                                    onStart()
                                }
                                SetupCarouselEntry.Daily -> onStartDaily()
                                SetupCarouselEntry.Classic -> onStartClassic()
                            }
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isCurrentUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = startAccent,
                        modifier = Modifier.size(if (isCurrentUnlocked) 24.dp else 18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = startLabel,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isCurrentUnlocked) Color.White else Color.White.copy(alpha = 0.60f),
                        letterSpacing = 0.6.sp
                    )
                }

                // Right circular button: Challenge Rules & Seed Code sheet
                Box {
                    SetupCircleActionButton(
                        icon = Icons.Filled.Tune,
                        desc = "挑战规则与种子码",
                        highlighted = hasCustomOptions,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showRulesSheet = true
                        }
                    )
                    if (hasCustomOptions) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-1).dp, y = 1.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SolitaireGlowYellow)
                                .border(1.5.dp, Color(0xFF14171A), CircleShape)
                        )
                    }
                }
            }
        }

        // Extensible Challenge Rules + Seed Code Bottom Sheet Overlay
        AnimatedVisibility(
            visible = showRulesSheet,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(50f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showRulesSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1F232C), Color(0xFF13161C))
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.24f))
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "挑战规则与种子码",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            if (activeRules.isNotEmpty()) {
                                Text(
                                    text = "${activeRules.size}/${challengeRules.size}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = SolitaireGlowYellow
                                )
                            }
                        }
                        Text(
                            text = "自定义挑战词条或输入固定种子码复现同局",
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.62f)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.055f))
                            .verticalScroll(rememberScrollState())
                    ) {
                        challengeRules.forEach { rule ->
                            val thumbOffset by animateFloatAsState(
                                targetValue = if (rule.enabled) 1f else 0f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
                                label = "rule_toggle_${rule.id}"
                            )
                            val rowInteraction = remember(rule.id) { MutableInteractionSource() }
                            val rowPressed by rowInteraction.collectIsPressedAsState()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (rowPressed) Color.White.copy(alpha = 0.07f) else Color.Transparent)
                                    .clickable(
                                        interactionSource = rowInteraction,
                                        indication = null
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        rule.onToggle()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = rule.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (rule.enabled) SolitaireGlowYellow else Color.White
                                    )
                                    Text(
                                        text = rule.desc,
                                        fontSize = 12.sp,
                                        lineHeight = 16.5.sp,
                                        color = Color.White.copy(alpha = 0.58f)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(44.dp)
                                        .height(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (rule.enabled) SolitaireGlowYellow
                                            else Color.White.copy(alpha = 0.20f)
                                        )
                                        .padding(3.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = (20f * thumbOffset).dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (rule.enabled) SolitaireInkDark else Color.White
                                            )
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .height(0.6.dp)
                                    .background(Color.White.copy(alpha = 0.08f))
                            )
                        }

                        // Seed code input moved cleanly into the grouped borderless sheet
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "种子码",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SolitaireGlowYellow
                            )
                            BasicTextField(
                                value = customSeed,
                                onValueChange = { raw ->
                                    onCustomSeedChange(SolitaireRoguelikeEngine.normalizeSeedCode(raw))
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                cursorBrush = SolidColor(SolitaireGlowYellow),
                                modifier = Modifier.weight(1f),
                                decorationBox = { innerTextField ->
                                    if (customSeed.isEmpty()) {
                                        Text(
                                            text = "留空随机 · 输入复现同局",
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.45f)
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                            if (customSeed.isNotEmpty()) {
                                Text(
                                    text = "清空",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.80f),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .clickable { onCustomSeedChange("") }
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SolitaireGlowYellow)
                            .clickable { showRulesSheet = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "完成",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireInkDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupModeChip(
    label: String,
    selected: Boolean,
    accent: Color = Color.White,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) Color.Black.copy(alpha = 0.42f)
                else Color.Black.copy(alpha = 0.18f)
            )
            .border(
                width = 1.dp,
                color = if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.16f),
                shape = CircleShape
            )
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (selected) accent else Color.White.copy(alpha = 0.75f),
            softWrap = false
        )
    }
}

@Composable
private fun SetupCircleActionButton(
    icon: ImageVector,
    desc: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 520f),
        label = "setup_circle_btn"
    )
    Box(
        modifier = Modifier
            .size(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(
                if (highlighted) Color(0xFF1F2422).copy(alpha = 0.85f)
                else Color.White.copy(alpha = 0.18f)
            )
            .border(
                width = 1.2.dp,
                color = if (highlighted) SolitaireGlowYellow.copy(alpha = 0.75f)
                else Color.White.copy(alpha = 0.34f),
                shape = CircleShape
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (highlighted) SolitaireGlowYellow else Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun SetupBigDeckCard(
    entry: SetupCarouselEntry,
    meta: SolitaireRoguelikeEngine.MetaProgress,
    cardBackColor: Color,
    dailyDone: Boolean,
    classicWins: Int,
    modifier: Modifier = Modifier
) {
    val unlocked = when (entry) {
        is SetupCarouselEntry.Starter -> SolitaireRoguelikeEngine.isDeckUnlocked(entry.deck, meta)
        else -> true
    }
    val reqRank = when (entry) {
        is SetupCarouselEntry.Starter -> SolitaireRoguelikeEngine.requiredRankForDeck(entry.deck)
        else -> 1
    }

    val (topColor, bottomColor, accentColor) = when (entry) {
        is SetupCarouselEntry.Starter -> when (entry.deck) {
            SolitaireRoguelikeEngine.StarterDeck.CLASSIC -> Triple(cardBackColor, Color(0xFF12233E), SolitaireGlowYellow)
            SolitaireRoguelikeEngine.StarterDeck.ALCHEMIST -> Triple(Color(0xFF0F4C3A), Color(0xFF08261D), Color(0xFFFDE047))
            SolitaireRoguelikeEngine.StarterDeck.TRICKSTER -> Triple(Color(0xFF4C1D95), Color(0xFF230A4D), Color(0xFFF472B6))
            SolitaireRoguelikeEngine.StarterDeck.GAMBLER -> Triple(Color(0xFF881337), Color(0xFF3F0718), Color(0xFFFBBF24))
            SolitaireRoguelikeEngine.StarterDeck.ROYAL -> Triple(Color(0xFF581C4F), Color(0xFF260922), SolitaireGlowYellow)
            SolitaireRoguelikeEngine.StarterDeck.ECHO -> Triple(Color(0xFF0E4B68), Color(0xFF082032), Color(0xFF38BDF8))
            SolitaireRoguelikeEngine.StarterDeck.HALF_DECK -> Triple(Color(0xFFB91C3C), Color(0xFF18181B), Color(0xFFFDA4AF))
            SolitaireRoguelikeEngine.StarterDeck.FACE_DOWN -> Triple(Color(0xFF1E293B), Color(0xFF090D16), Color(0xFFA78BFA))
        }
        SetupCarouselEntry.Daily -> Triple(Color(0xFFB45309), Color(0xFF7C2D12), Color(0xFFFEF08A))
        SetupCarouselEntry.Classic -> Triple(Color(0xFF166534), Color(0xFF064E3B), Color(0xFF6EE7B7))
    }

    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(14.dp, shape)
            .clip(shape)
            .background(Color(0xFFFBF8F1))
            .padding(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(1.5.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
        ) {
            // Custom vector artwork per deck/mode
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f

                // Subtle inner hairline frame
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.16f),
                    topLeft = Offset(12.dp.toPx(), 12.dp.toPx()),
                    size = Size(w - 24.dp.toPx(), h - 24.dp.toPx()),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )

                when (entry) {
                    is SetupCarouselEntry.Starter -> when (entry.deck) {
                        SolitaireRoguelikeEngine.StarterDeck.HALF_DECK -> {
                            // Split diagonal red / dark half
                            val p = Path().apply {
                                moveTo(w, 0f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(p, color = Color(0xFF14161D))
                            drawCircle(
                                color = Color.White.copy(alpha = 0.14f),
                                radius = w * 0.28f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                        SolitaireRoguelikeEngine.StarterDeck.ECHO -> {
                            listOf(0.14f, 0.24f, 0.34f).forEachIndexed { i, r ->
                                drawCircle(
                                    color = accentColor.copy(alpha = 0.42f - i * 0.10f),
                                    radius = w * r,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                            }
                        }
                        SolitaireRoguelikeEngine.StarterDeck.ALCHEMIST -> {
                            listOf(-18f, 0f, 18f).forEach { dy ->
                                drawCircle(
                                    color = accentColor.copy(alpha = 0.28f),
                                    radius = w * 0.22f,
                                    center = Offset(cx, cy + dy.dp.toPx())
                                )
                            }
                        }
                        else -> {
                            // Crisp central diamond motif
                            val d = w * 0.26f
                            val diamond = Path().apply {
                                moveTo(cx, cy - d * 1.25f)
                                lineTo(cx + d, cy)
                                lineTo(cx, cy + d * 1.25f)
                                lineTo(cx - d, cy)
                                close()
                            }
                            drawPath(diamond, color = accentColor.copy(alpha = 0.16f))
                            drawPath(diamond, color = accentColor.copy(alpha = 0.55f), style = Stroke(width = 2.dp.toPx()))
                        }
                    }
                    SetupCarouselEntry.Daily -> {
                        // Sunburst rings
                        drawCircle(color = accentColor.copy(alpha = 0.16f), radius = w * 0.34f, center = Offset(cx, cy))
                        drawCircle(color = accentColor.copy(alpha = 0.26f), radius = w * 0.22f, center = Offset(cx, cy))
                    }
                    SetupCarouselEntry.Classic -> {
                        // 4 foundation slot outlines
                        val slotW = w * 0.16f
                        val slotH = slotW * 1.38f
                        val gap = w * 0.04f
                        val totalW = slotW * 4 + gap * 3
                        val startX = cx - totalW / 2f
                        repeat(4) { i ->
                            drawRoundRect(
                                color = accentColor.copy(alpha = 0.32f),
                                topLeft = Offset(startX + i * (slotW + gap), cy - slotH / 2f),
                                size = Size(slotW, slotH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }
                    }
                }
            }

            // Center emblem overlay
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when (entry) {
                    is SetupCarouselEntry.Starter -> when (entry.deck) {
                        SolitaireRoguelikeEngine.StarterDeck.ROYAL -> {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.ic_solitaire_crown),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                        SolitaireRoguelikeEngine.StarterDeck.HALF_DECK -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("♥", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD1DA))
                                Text("♠", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Color.White)
                            }
                        }
                        SolitaireRoguelikeEngine.StarterDeck.ALCHEMIST -> {
                            SolitaireCoinIcon(size = 56.dp)
                        }
                        SolitaireRoguelikeEngine.StarterDeck.TRICKSTER -> {
                            Text("✦", fontSize = 54.sp, fontWeight = FontWeight.Black, color = accentColor)
                        }
                        SolitaireRoguelikeEngine.StarterDeck.GAMBLER -> {
                            Text("×3", fontSize = 44.sp, fontWeight = FontWeight.Black, color = accentColor, fontFamily = FontFamily.Monospace)
                        }
                        SolitaireRoguelikeEngine.StarterDeck.ECHO -> {
                            Text("◎", fontSize = 54.sp, fontWeight = FontWeight.Black, color = accentColor)
                        }
                        SolitaireRoguelikeEngine.StarterDeck.FACE_DOWN -> {
                            Text("☾", fontSize = 52.sp, fontWeight = FontWeight.Black, color = accentColor)
                        }
                        SolitaireRoguelikeEngine.StarterDeck.CLASSIC -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("♠", fontSize = 26.sp, color = Color.White)
                                    Text("♥", fontSize = 26.sp, color = Color(0xFFFF6B81))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("♣", fontSize = 26.sp, color = Color.White)
                                    Text("♦", fontSize = 26.sp, color = Color(0xFFFF6B81))
                                }
                            }
                        }
                    }
                    SetupCarouselEntry.Daily -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = SolitaireGlowYellow,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = SolitaireRoguelikeEngine.todaySeedKey().takeLast(5),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                            if (dailyDone) {
                                Text("✓ 已完成", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6EE7B7))
                            }
                        }
                    }
                    SetupCarouselEntry.Classic -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("A", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Color.White, fontFamily = FontFamily.Monospace)
                            Text(
                                text = if (classicWins > 0) "已胜 $classicWins 局" else "经典 4 槽",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }
                }
            }

            // Corner pip markers
            val cornerGlyph = when (entry) {
                is SetupCarouselEntry.Starter -> "★"
                SetupCarouselEntry.Daily -> "☀"
                SetupCarouselEntry.Classic -> "♠"
            }
            Text(
                text = cornerGlyph,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
            )
            Text(
                text = cornerGlyph,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
            )

            // Locked overlay for unreached Royal Rank decks
            if (!unlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.56f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF14171A).copy(alpha = 0.90f))
                                .border(1.5.dp, SolitaireGlowYellow.copy(alpha = 0.75f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "未解锁",
                                tint = SolitaireGlowYellow,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF14171A).copy(alpha = 0.90f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "皇家 Lv.$reqRank 解锁",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = SolitaireGlowYellow
                            )
                        }
                    }
                }
            }
        }
    }
}
