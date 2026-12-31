package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.data.SolitaireSfx
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Dedicated between-stage Shop scene with compact visual-only card shelf,
 * click-to-open detail/buy/lock popup, blind-box booster packs (3-pick-1),
 * compact owned perk strip, and reroll/next-stage controls.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SolitaireShopScene(
    run: SolitaireRoguelikeEngine.RunState,
    fastMode: Boolean = false,
    reduceMotion: Boolean = false,
    onBuy: (String) -> Unit,
    onToggleLock: (String) -> Unit = {},
    onReroll: () -> Unit,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onSellPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit = {},
    onInspectOfferPerk: (SolitaireRoguelikeEngine.ShopOffer) -> Unit = { offer -> offer.perk?.let(onInspectPerk) },
    onApplyPackRun: (SolitaireRoguelikeEngine.RunState, SolitaireSfx) -> Unit = { _, _ -> },
    onPlaySfx: (SolitaireSfx) -> Unit = {},
    onNextStage: () -> Unit,
    onSkipStage: () -> Unit = {},
    onOpenDeckViewer: () -> Unit = {},
    onChooseCrownBlessing: (SolitaireRoguelikeEngine.CrownBlessing) -> Unit = {},
    onBackToLobby: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var selectedOfferId by remember { mutableStateOf<String?>(null) }
    var rerollAnimTick by remember { mutableStateOf(0) }
    var activePackType by remember { mutableStateOf<SolitaireRoguelikeEngine.BoosterPackType?>(null) }
    var activePackChoices by remember { mutableStateOf<List<SolitaireRoguelikeEngine.BoosterChoice>>(emptyList()) }
    var packOpenTick by remember { mutableStateOf(0) }

    val coinPulse = remember { Animatable(1f) }
    LaunchedEffect(run.coins, reduceMotion) {
        if (reduceMotion) {
            coinPulse.snapTo(1f)
        } else {
            coinPulse.snapTo(1.18f)
            coinPulse.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 360f))
        }
    }

    val density = LocalDensity.current
    val slotsFull = run.perks.size >= run.maxPerkSlots
    val nextLockCost = SolitaireRoguelikeEngine.lockCostFor(run)
    val totalHeldItems = run.items.values.sum()

    var draggingOffer by remember { mutableStateOf<SolitaireRoguelikeEngine.ShopOffer?>(null) }
    var draggingOwnedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var dragPosInRoot by remember { mutableStateOf(Offset.Zero) }
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var dropZoneTopY by remember { mutableStateOf(Float.MAX_VALUE) }
    var perkDockTargetInRoot by remember { mutableStateOf(Offset.Zero) }
    val offerCentersMap = remember { mutableStateMapOf<String, Offset>() }
    var flyingBoughtPerk by remember { mutableStateOf<Triple<SolitaireRoguelikeEngine.PerkId, Offset, Int>?>(null) }
    var flyingPerkTick by remember { mutableStateOf(0) }
    val perkDockBounce = remember { Animatable(1f) }
    val triggerPerkFlight: (SolitaireRoguelikeEngine.PerkId, Offset) -> Unit = { perkId, startOffset ->
        if (!reduceMotion && startOffset != Offset.Zero && perkDockTargetInRoot != Offset.Zero) {
            flyingPerkTick++
            flyingBoughtPerk = Triple(perkId, startOffset, flyingPerkTick)
        }
    }
    val latestDropZoneTopY by rememberUpdatedState(dropZoneTopY)
    val latestCoins by rememberUpdatedState(run.coins)
    val latestSlotsFull by rememberUpdatedState(slotsFull)
    val latestOnSellPerk by rememberUpdatedState(onSellPerk)
    val latestOnBuy by rememberUpdatedState(onBuy)
    val latestOnApplyPackRun by rememberUpdatedState(onApplyPackRun)
    val latestOnPlaySfx by rememberUpdatedState(onPlaySfx)
    val latestRun by rememberUpdatedState(run)
    var rawDragTilt by remember { mutableStateOf(0f) }
    val isDraggingAnything = draggingOffer != null || draggingOwnedPerk != null
    val isHoveringDropZone = isDraggingAnything && dragPosInRoot.y >= dropZoneTopY - with(density) { 28.dp.toPx() }

    LaunchedEffect(run.shopOffers) {
        val currentDrag = draggingOffer
        if (currentDrag != null && run.shopOffers.none { it.id == currentDrag.id && !it.purchased }) {
            draggingOffer = null
        }
    }
    LaunchedEffect(run.perks) {
        val currentPerk = draggingOwnedPerk
        if (currentPerk != null && currentPerk !in run.perks) {
            draggingOwnedPerk = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOriginInWindow = coords.positionInRoot()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .stableStatusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LobbyIconPill(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        desc = "返回",
                        onClick = onBackToLobby
                    )
                    Column {
                        Text("过关商店", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text("已通过第 ${run.stage} 关", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.72f))
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = onOpenDeckViewer)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("牌库", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Row(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = coinPulse.value
                                scaleY = coinPulse.value
                            }
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFACC15)))
                        Text("${run.coins} 金币", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }

            // Next-stage preview banner (highlights upcoming Boss rule before buying)
            val nextStagePreview = remember(run.stage, run.bossOrder) {
                SolitaireRoguelikeEngine.previewNextStage(run)
            }
            val nextChallenges = nextStagePreview.activeChallenges
            val nextBoss = nextChallenges.firstOrNull()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (nextBoss != null) Color(0xFF450A0A).copy(alpha = 0.72f)
                        else Color.Black.copy(alpha = 0.22f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (nextBoss != null) Color(0xFFFCA5A5).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (nextChallenges.isNotEmpty()) {
                            "♛ 下关国王 · 第 ${nextStagePreview.stage} 关 · " + nextChallenges.joinToString(" + ") { it.title }
                        } else {
                            "下一关 · 第 ${nextStagePreview.stage} 关（普通关）"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (nextBoss != null) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.90f),
                        maxLines = 1
                    )
                    if (nextChallenges.isNotEmpty()) {
                        Text(
                            text = nextChallenges.joinToString("；") { "${it.title}：${it.desc}" },
                            fontSize = 10.sp,
                            color = Color(0xFFFECACA),
                            maxLines = 2
                        )
                    }
                }
                Text(
                    text = "目标 ${SolitaireRoguelikeEngine.formatScore(nextStagePreview.targetScore)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (nextBoss != null) SolitaireGlowYellow else Color.White.copy(alpha = 0.80f),
                    maxLines = 1
                )
            }

            // Compact Owned Perks Row (48.dp × 66.dp)
            Column(
                modifier = Modifier
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        perkDockTargetInRoot = Offset(
                            pos.x + coords.size.width * 0.5f,
                            pos.y + coords.size.height * 0.5f
                        )
                    }
                    .graphicsLayer {
                        scaleX = perkDockBounce.value
                        scaleY = perkDockBounce.value
                    },
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "已装备技能卡（点击详情 · 拖到底部出售）",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    SolitairePerkCapacityPill(
                        current = run.perks.size,
                        max = run.maxPerkSlots,
                        fontSize = 11.5.sp
                    )
                }
                if (run.powerCards.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "破规能力",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF93C5FD)
                        )
                        run.powerCards.forEach { power ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E3A8A).copy(alpha = 0.65f))
                                    .border(1.dp, Color(0xFF93C5FD).copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onInspectPerk(power)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "✦ ${power.title}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDBEAFE)
                                )
                            }
                        }
                    }
                }
                if (run.perks.isEmpty()) {
                    Text("暂无技能卡，点击下方商品卡或盲盒选购", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.56f))
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        run.perks.forEach { perk ->
                            var perkCenterInRoot by remember(perk) { mutableStateOf(Offset.Zero) }
                            SolitairePerkArtCard(
                                perk = perk,
                                unlocked = true,
                                showLabel = false,
                                reduceMotion = reduceMotion,
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(66.dp)
                                    .graphicsLayer { alpha = if (draggingOwnedPerk == perk) 0.28f else 1f }
                                    .onGloballyPositioned { coords ->
                                        val pos = coords.positionInRoot()
                                        perkCenterInRoot = Offset(
                                            pos.x + coords.size.width / 2f,
                                            pos.y + coords.size.height / 2f
                                        )
                                    }
                                    .pointerInput(perk) {
                                        detectVerticalDragGestures(
                                            onDragStart = { _ ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                draggingOffer = null
                                                draggingOwnedPerk = perk
                                                dragPosInRoot = perkCenterInRoot
                                                rawDragTilt = 0f
                                            },
                                            onVerticalDrag = { change, dragAmountY ->
                                                change.consume()
                                                val dx = change.position.x - change.previousPosition.x
                                                dragPosInRoot += Offset(dx, dragAmountY)
                                                rawDragTilt = (dx * 1.15f).coerceIn(-16f, 16f)
                                            },
                                            onDragEnd = {
                                                val shouldSell = dragPosInRoot.y >= latestDropZoneTopY - 28.dp.toPx()
                                                val target = draggingOwnedPerk
                                                draggingOwnedPerk = null
                                                rawDragTilt = 0f
                                                if (shouldSell && target != null) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    latestOnSellPerk(target)
                                                }
                                            },
                                            onDragCancel = {
                                                draggingOwnedPerk = null
                                                rawDragTilt = 0f
                                            }
                                        )
                                    }
                                    .clickable { onInspectPerk(perk) }
                            )
                        }
                    }
                }
            }

            // Owned items chips
            val ownedItems = run.items.filter { it.value > 0 }
            if (ownedItems.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("已有道具 ×$totalHeldItems（可叠加）：", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.78f))
                    ownedItems.forEach { (item, count) ->
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.24f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.shortTitle, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            Text("×$count", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SolitaireGlowYellow)
                        }
                    }
                }
            }

            // Scrollable Shelf Content (compact visual-only card row + blind-box packs row)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Section 1: Shelf Offers (Visual Cards Only — tap for full detail/lock/buy dialog!)
            if ((run.stage + 1) % 3 == 0) {
                val (bossStage, upcomingChallenges) = SolitaireRoguelikeEngine.nextKingChallengesPreview(run.stage, run.bossOrder)
                upcomingChallenges.forEach { upcomingBoss ->
                    ShopUpcomingBossDecree(
                        bossStage = bossStage,
                        boss = upcomingBoss
                    )
                }
            }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "今日货架",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "点按详情 · 拖至底部购买",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.68f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        run.shopOffers.forEachIndexed { idx, offer ->
                            val animKey = if (offer.locked) offer.id else "${offer.id}_$rerollAnimTick"
                            val offerAlpha = remember(animKey) { Animatable(if (reduceMotion) 1f else 0f) }
                            val offerScale = remember(animKey) { Animatable(if (reduceMotion) 1f else 0.80f) }
                            val offerSlide = remember(animKey) { Animatable(if (reduceMotion) 0f else 26f) }
                            val puffProgress = remember(animKey) { Animatable(if (reduceMotion) 1f else 0f) }
                            LaunchedEffect(animKey, reduceMotion) {
                                if (reduceMotion) {
                                    offerAlpha.snapTo(1f)
                                    offerSlide.snapTo(0f)
                                    offerScale.snapTo(1f)
                                    puffProgress.snapTo(1f)
                                } else {
                                    delay(idx * if (fastMode) 20L else 35L)
                                    launch { offerAlpha.animateTo(1f, tween(if (fastMode) 100 else 160)) }
                                    launch { offerSlide.animateTo(0f, spring(dampingRatio = 0.66f, stiffness = 430f)) }
                                    launch { offerScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 410f)) }
                                    puffProgress.animateTo(1f, tween(if (fastMode) 220 else 420))
                                }
                            }
                            val blockedBySlotFull = offer.perk != null && slotsFull && !SolitaireRoguelikeEngine.isPowerCard(offer.perk)
                            val affordable = !offer.purchased && !blockedBySlotFull && run.coins >= offer.cost
                            val rarity = offer.perk?.let { SolitaireRoguelikeEngine.perkRarity(it) }
                            val rarityColor = rarity?.let { perkRarityColor(it) }

                            var offerCenterInRoot by remember(offer.id) { mutableStateOf(Offset.Zero) }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(126.dp)
                                    .graphicsLayer {
                                        alpha = offerAlpha.value * (if (draggingOffer?.id == offer.id) 0.28f else 1f)
                                        scaleX = offerScale.value
                                        scaleY = offerScale.value
                                        translationY = offerSlide.value
                                    }
                                    .onGloballyPositioned { coords ->
                                        val pos = coords.positionInRoot()
                                        val center = Offset(
                                            pos.x + coords.size.width / 2f,
                                            pos.y + coords.size.height / 2f
                                        )
                                        offerCenterInRoot = center
                                        offerCentersMap[offer.id] = center
                                    }
                                    .then(
                                        if (!offer.purchased) {
                                            Modifier.pointerInput(offer) {
                                                detectDragGestures(
                                                    onDragStart = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        draggingOwnedPerk = null
                                                        draggingOffer = offer
                                                        dragPosInRoot = offerCenterInRoot
                                                        rawDragTilt = 0f
                                                    },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        dragPosInRoot += dragAmount
                                                        rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                                    },
                                                    onDragEnd = {
                                                        val shouldBuy = dragPosInRoot.y >= latestDropZoneTopY - 28.dp.toPx()
                                                        val target = draggingOffer
                                                        draggingOffer = null
                                                        rawDragTilt = 0f
                                                        if (shouldBuy && target != null) {
                                                            val alreadyOwned = target.perk != null && target.perk in latestRun.allPerks
                                                            val blocked = target.perk != null && latestSlotsFull && !SolitaireRoguelikeEngine.isPowerCard(target.perk)
                                                            if (!alreadyOwned && !blocked && latestCoins >= target.cost) {
                                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                target.perk?.let { triggerPerkFlight(it, dragPosInRoot) }
                                                                latestOnBuy(target.id)
                                                            } else {
                                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                latestOnPlaySfx(SolitaireSfx.ERROR)
                                                            }
                                                        }
                                                    },
                                                    onDragCancel = {
                                                        draggingOffer = null
                                                        rawDragTilt = 0f
                                                    }
                                                )
                                            }
                                        } else Modifier
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (offer.perk != null) {
                                            onInspectOfferPerk(offer)
                                        } else {
                                            selectedOfferId = offer.id
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                // Pure Card Art
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(bottom = 10.dp)
                                        .graphicsLayer { alpha = if (offer.purchased) 0.42f else 1f }
                                        .then(
                                            if (offer.locked && !offer.purchased) {
                                                Modifier.border(2.dp, SolitaireGlowYellow, RoundedCornerShape(10.dp))
                                            } else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (offer.perk != null) {
                                        SolitairePerkArtCard(
                                            perk = offer.perk,
                                            unlocked = true,
                                            showLabel = false,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else if (offer.item != null) {
                                        SolitairePowerItemArtCard(
                                            item = offer.item,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                // Top-left rarity stars for perks
                                if (rarity != null && rarityColor != null && !offer.purchased) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 3.dp, top = 3.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(rarityColor)
                                            .border(0.7.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(5.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = perkRarityStars(rarity),
                                            fontSize = 6.5.sp,
                                            lineHeight = 7.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            style = LocalTextStyle.current.copy(
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            )
                                        )
                                    }
                                }

                                // Top-right lock stamp seal with bouncy entrance
                                if (offer.locked && !offer.purchased) {
                                    val lockStampScale = remember(offer.id, offer.locked) { Animatable(if (reduceMotion) 1f else 1.65f) }
                                    val lockStampRot = remember(offer.id, offer.locked) { Animatable(if (reduceMotion) -8f else -24f) }
                                    LaunchedEffect(offer.id, offer.locked, reduceMotion) {
                                        if (!reduceMotion) {
                                            launch {
                                                lockStampScale.animateTo(
                                                    1f,
                                                    spring(dampingRatio = 0.44f, stiffness = 500f)
                                                )
                                            }
                                            launch {
                                                lockStampRot.animateTo(
                                                    -8f,
                                                    spring(dampingRatio = 0.48f, stiffness = 420f)
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(end = 2.dp, top = 2.dp)
                                            .graphicsLayer {
                                                scaleX = lockStampScale.value
                                                scaleY = lockStampScale.value
                                                rotationZ = lockStampRot.value
                                            }
                                            .shadow(3.dp, CircleShape)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(SolitaireInkDark)
                                            .border(1.4.dp, SolitaireGlowYellow, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "已锁定",
                                            tint = SolitaireGlowYellow,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }

                                // Compact bottom price / status pill overlapping foot of card
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .shadow(3.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                offer.purchased -> Color(0xFF065F46)
                                                blockedBySlotFull -> Color(0xFF7F1D1D)
                                                affordable -> SolitaireInkDark
                                                else -> Color(0xFF57534E)
                                            }
                                        )
                                        .border(
                                            width = 0.9.dp,
                                            color = when {
                                                offer.purchased -> Color(0xFF34D399)
                                                affordable -> SolitaireGlowYellow
                                                else -> Color.White.copy(alpha = 0.35f)
                                            },
                                            shape = CircleShape
                                        )
                                        .padding(horizontal = 8.dp, vertical = 2.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (offer.purchased) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color(0xFFA7F3D0), modifier = Modifier.size(10.dp))
                                        Text("已购", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFA7F3D0))
                                    } else if (blockedBySlotFull) {
                                        Text("槽满", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFECACA))
                                    } else {
                                        Text(
                                            text = "${offer.cost} 金币",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (affordable) SolitaireGlowYellow else Color.White.copy(alpha = 0.80f)
                                        )
                                    }
                                }

                                // Fluffy white cloud puff burst on reroll / entry
                                val p = puffProgress.value
                                if (!reduceMotion && p < 0.99f) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val alpha = ((1f - p) * (1f - p) * 0.92f).coerceIn(0f, 1f)
                                        val spread = p * size.minDimension * 0.34f
                                        val cx = size.width * 0.5f
                                        val cy = size.height * 0.45f
                                        val baseR = size.minDimension * (0.30f + p * 0.16f)
                                        val puffs = listOf(
                                            Offset(cx, cy - spread * 0.72f) to baseR * 0.95f,
                                            Offset(cx - spread * 0.85f, cy - spread * 0.25f) to baseR * 0.82f,
                                            Offset(cx + spread * 0.85f, cy - spread * 0.20f) to baseR * 0.84f,
                                            Offset(cx - spread * 0.56f, cy + spread * 0.65f) to baseR * 0.88f,
                                            Offset(cx + spread * 0.58f, cy + spread * 0.62f) to baseR * 0.80f,
                                            Offset(cx, cy) to baseR * 1.05f
                                        )
                                        puffs.forEach { (center, r) ->
                                            drawCircle(
                                                color = Color.White.copy(alpha = alpha),
                                                radius = r * (1f - p * 0.35f),
                                                center = center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 2: Blind-Box Booster Packs (3-pick-1)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "盲盒卡包",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "翻开 3 张任选 1 张",
                            fontSize = 10.sp,
                            color = SolitaireGlowYellow.copy(alpha = 0.86f)
                        )
                    }
                    var dupNotice by remember(run.stage) { mutableStateOf<String?>(null) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BoosterPackTile(
                            packType = SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK,
                            gradient = listOf(Color(0xFF312E81), Color(0xFF1E1B4B)),
                            accentColor = Color(0xFFFDE047),
                            glyph = "✦",
                            canAfford = (!slotsFull || SolitaireRoguelikeEngine.PerkId.entries.any { SolitaireRoguelikeEngine.isPowerCard(it) && it !in run.allPerks }) && run.coins >= SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK.cost,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val res = SolitaireRoguelikeEngine.openBoosterPack(
                                    run,
                                    SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK
                                )
                                if (res != null) {
                                    val (paidRun, choices) = res
                                    onApplyPackRun(paidRun, SolitaireSfx.BUY)
                                    activePackType = SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK
                                    activePackChoices = choices
                                    packOpenTick++
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPlaySfx(SolitaireSfx.ERROR)
                                }
                            }
                        )
                        BoosterPackTile(
                            packType = SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK,
                            gradient = listOf(Color(0xFF065F46), Color(0xFF064E3B)),
                            accentColor = Color(0xFF6EE7B7),
                            glyph = "◆",
                            canAfford = run.coins >= SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK.cost,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val res = SolitaireRoguelikeEngine.openBoosterPack(
                                    run,
                                    SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK
                                )
                                if (res != null) {
                                    val (paidRun, choices) = res
                                    onApplyPackRun(paidRun, SolitaireSfx.BUY)
                                    activePackType = SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK
                                    activePackChoices = choices
                                    packOpenTick++
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPlaySfx(SolitaireSfx.ERROR)
                                }
                            }
                        )
                    }

                    // solitaire(ish) Point Card slot (permanent rank points/mult upgrade)
                    run.pointCardOffer?.let { ptOffer ->
                        val canBuyPt = !ptOffer.purchased && run.coins >= ptOffer.cost
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        if (canBuyPt) listOf(Color(0xFF0F766E), Color(0xFF115E59))
                                        else listOf(Color(0xFF1F2937).copy(alpha = 0.72f), Color(0xFF111827).copy(alpha = 0.72f))
                                    )
                                )
                                .border(
                                    1.dp,
                                    if (canBuyPt) Color(0xFF99F6E4).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    val nextRun = SolitaireRoguelikeEngine.buyPointCardOffer(run)
                                    if (nextRun != null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onApplyPackRun(nextRun, SolitaireSfx.BUY)
                                        dupNotice = "已强化：${ptOffer.title}（${ptOffer.desc}）"
                                    } else {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onPlaySfx(SolitaireSfx.ERROR)
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "◆ 点数强化 · ${ptOffer.title}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (canBuyPt) Color(0xFFF0FDFA) else Color.White.copy(alpha = 0.56f)
                                )
                                Text(
                                    text = if (ptOffer.purchased) "本轮已购，强化效果已永久生效" else ptOffer.desc,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.74f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.34f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (ptOffer.purchased) "已购" else "${ptOffer.cost} 金",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (canBuyPt) Color(0xFFFACC15) else Color.White.copy(alpha = 0.45f)
                                )
                            }
                        }
                    }

                    // solitaire(ish) Perk Duplicator Ticket (once per shop, bypasses 5-slot cap)
                    val canBuyDup = !run.duplicatorUsedThisShop &&
                        run.perks.isNotEmpty() &&
                        run.coins >= SolitaireRoguelikeEngine.PERK_DUPLICATOR_COST
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (canBuyDup) listOf(Color(0xFF4C1D95), Color(0xFF701A75))
                                    else listOf(Color(0xFF1F2937).copy(alpha = 0.72f), Color(0xFF111827).copy(alpha = 0.72f))
                                )
                            )
                            .border(
                                1.dp,
                                if (canBuyDup) Color(0xFFF5D0FE).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.14f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                val res = SolitaireRoguelikeEngine.buyPerkDuplicatorTicket(run)
                                if (res != null) {
                                    val (nextRun, dupPerk) = res
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onApplyPackRun(nextRun, SolitaireSfx.BUY)
                                    dupNotice = "已复制「${dupPerk.title}」并突破槽位上限！"
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPlaySfx(SolitaireSfx.ERROR)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "✦ 特权复制券（突破技能槽上限）",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (canBuyDup) Color(0xFFFDF4FF) else Color.White.copy(alpha = 0.56f)
                            )
                            Text(
                                text = dupNotice ?: when {
                                    run.duplicatorUsedThisShop -> "本轮商店已使用，下关刷新"
                                    run.perks.isEmpty() -> "先拥有至少 1 张常规技能卡后可复制"
                                    else -> "随机复制 1 张已有技能卡，同名效果叠加生效"
                                },
                                fontSize = 10.sp,
                                color = if (dupNotice != null) Color(0xFFFDE047) else Color.White.copy(alpha = 0.72f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.34f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (run.duplicatorUsedThisShop) "已购" else "${SolitaireRoguelikeEngine.PERK_DUPLICATOR_COST} 金",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (canBuyDup) Color(0xFFFACC15) else Color.White.copy(alpha = 0.45f)
                            )
                        }
                    }
                }

                // Clear space above floating bottom bar so nothing ever overlaps
                Spacer(modifier = Modifier.navigationBarsPadding().height(86.dp))
            }
        }

        // Floating bottom action bar
        val nextStage = run.stage + 1
        val nextIsBoss = nextStage % 3 == 0
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    dropZoneTopY = coords.positionInRoot().y
                }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = if (isDraggingAnything) 0.48f else 0.28f))
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (isDraggingAnything) {
                val activeOffer = draggingOffer
                val activePerk = draggingOwnedPerk
                val isSellMode = activePerk != null
                val sellRefund = activePerk?.let { (it.cost / 2).coerceAtLeast(2) } ?: 0
                val blockedByExtraSlot = activePerk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT &&
                    run.perks.size > (run.maxPerkSlots - 1).coerceAtLeast(1)
                val alreadyOwned = activeOffer?.perk != null && activeOffer.perk in run.allPerks
                val blockedBySlot = activeOffer != null && activeOffer.perk != null && slotsFull && !SolitaireRoguelikeEngine.isPowerCard(activeOffer.perk)
                val insufficientCoin = activeOffer != null && run.coins < activeOffer.cost
                val canExecute = if (isSellMode) !blockedByExtraSlot else (!alreadyOwned && !blockedBySlot && !insufficientCoin)
                val zoneAccent = when {
                    !canExecute -> Color(0xFFFB7185)
                    isSellMode -> SolitaireGlowYellow
                    else -> Color(0xFF34D399)
                }
                val zoneText = when {
                    blockedByExtraSlot -> "请先腾出槽位后再出售扩容腰包"
                    isSellMode -> if (isHoveringDropZone) "松手出售 +$sellRefund 金币" else "拖到此处出售 +$sellRefund 金币"
                    alreadyOwned -> "已拥有该技能卡"
                    blockedBySlot -> "技能卡槽已满（${run.perks.size}/${run.maxPerkSlots}）"
                    insufficientCoin -> "金币不足（需 ${activeOffer?.cost ?: 0} 金币）"
                    else -> if (isHoveringDropZone) "松手购买 -${activeOffer?.cost ?: 0} 金币" else "拖到此处购买 -${activeOffer?.cost ?: 0} 金币"
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            zoneAccent.copy(alpha = if (isHoveringDropZone && canExecute) 0.30f else 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            color = zoneAccent.copy(alpha = if (isHoveringDropZone) 1f else 0.72f),
                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                            style = Stroke(
                                width = if (isHoveringDropZone) 2.2.dp.toPx() else 1.4.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                            )
                        )
                    }
                    Text(
                        text = zoneText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isHoveringDropZone && canExecute) Color.White else zoneAccent
                    )
                }
            } else Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val rerollShape = RoundedCornerShape(16.dp)
                val canReroll = run.coins >= run.rerollCost
                Box(
                    modifier = Modifier
                        .clip(rerollShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.11f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.44f),
                                    Color.White.copy(alpha = 0.16f)
                                )
                            ),
                            shape = rerollShape
                        )
                        .clickable(enabled = canReroll) {
                            rerollAnimTick += 1
                            onReroll()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "刷新 (${run.rerollCost} 金币)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                if (!nextIsBoss) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF065F46).copy(alpha = 0.85f))
                            .border(1.dp, Color(0xFF34D399).copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                            .clickable(onClick = onSkipStage)
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "跳过 +4 金币",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFA7F3D0)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .shadow(6.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (nextIsBoss) Color(0xFF991B1B) else Color(0xFF1F2422))
                        .border(1.5.dp, if (nextIsBoss) Color(0xFFFCA5A5) else SolitaireGlowYellow, RoundedCornerShape(16.dp))
                        .clickable(onClick = onNextStage)
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (nextIsBoss) "迎战国王 · 第 $nextStage 关" else "第 $nextStage 关",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = if (nextIsBoss) Color(0xFFFDE047) else SolitaireGlowYellow, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Floating ghost card during shop drag-to-buy / drag-to-sell
        if (isDraggingAnything) {
            val ghostW = 74.dp
            val ghostH = 104.dp
            val ghostX = (dragPosInRoot.x - rootOriginInWindow.x - with(density) { ghostW.toPx() } / 2f).roundToInt()
            val ghostY = (dragPosInRoot.y - rootOriginInWindow.y - with(density) { ghostH.toPx() } / 2f).roundToInt()
            val ghostScale by animateFloatAsState(
                targetValue = if (isHoveringDropZone) 0.90f else 1.06f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 560f),
                label = "shop_ghost_scale"
            )
            val ghostTilt by animateFloatAsState(
                targetValue = if (reduceMotion || isHoveringDropZone) 0f else rawDragTilt,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 480f),
                label = "shop_ghost_tilt"
            )
            val activeGhostOffer = draggingOffer
            val activeGhostPerk = draggingOwnedPerk
            val ghostCanExec = if (activeGhostPerk != null) {
                !(activeGhostPerk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT &&
                    run.perks.size > (run.maxPerkSlots - 1).coerceAtLeast(1))
            } else if (activeGhostOffer != null) {
                val owned = activeGhostOffer.perk != null && activeGhostOffer.perk in run.allPerks
                val full = activeGhostOffer.perk != null && slotsFull && !SolitaireRoguelikeEngine.isPowerCard(activeGhostOffer.perk)
                !owned && !full && run.coins >= activeGhostOffer.cost
            } else false
            val ghostRingColor = when {
                !isHoveringDropZone -> Color.White.copy(alpha = 0.45f)
                !ghostCanExec -> Color(0xFFFB7185)
                activeGhostPerk != null -> SolitaireGlowYellow
                else -> Color(0xFF34D399)
            }
            Box(
                modifier = Modifier
                    .zIndex(90f)
                    .offset { IntOffset(ghostX, ghostY) }
                    .width(ghostW)
                    .height(ghostH)
                    .graphicsLayer {
                        scaleX = ghostScale
                        scaleY = ghostScale
                        rotationZ = ghostTilt
                        shadowElevation = 18f
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .border(if (isHoveringDropZone) 2.2.dp else 1.dp, ghostRingColor, RoundedCornerShape(10.dp))
            ) {
                val activeOffer = draggingOffer
                val activePerk = draggingOwnedPerk
                when {
                    activePerk != null -> SolitairePerkArtCard(
                        perk = activePerk,
                        unlocked = true,
                        showLabel = false,
                        modifier = Modifier.fillMaxSize()
                    )
                    activeOffer?.perk != null -> SolitairePerkArtCard(
                        perk = activeOffer.perk,
                        unlocked = true,
                        showLabel = false,
                        modifier = Modifier.fillMaxSize()
                    )
                    activeOffer?.item != null -> SolitairePowerItemArtCard(
                        item = activeOffer.item,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Click-to-inspect Shop Offer Detail / Buy / Lock Overlay (matches skill card inspector)
        // Bezier arc flying card when buying a perk in the shop
        flyingBoughtPerk?.let { (flyPerk, startInRoot, tick) ->
            val tAnim = remember(tick) { Animatable(0f) }
            LaunchedEffect(tick) {
                tAnim.snapTo(0f)
                tAnim.animateTo(1f, tween(if (fastMode) 180 else 270))
                flyingBoughtPerk = null
                perkDockBounce.snapTo(1.06f)
                perkDockBounce.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 520f))
            }
            val t = tAnim.value
            val p0 = startInRoot - rootOriginInWindow
            val p2 = perkDockTargetInRoot - rootOriginInWindow
            val p1 = Offset((p0.x + p2.x) * 0.5f + with(density) { 42.dp.toPx() }, minOf(p0.y, p2.y) - with(density) { 46.dp.toPx() })
            val inv = 1f - t
            val bx = inv * inv * p0.x + 2f * inv * t * p1.x + t * t * p2.x
            val by = inv * inv * p0.y + 2f * inv * t * p1.y + t * t * p2.y
            val flyW = 48.dp
            val flyH = 66.dp
            val fx = (bx - with(density) { flyW.toPx() } / 2f).roundToInt()
            val fy = (by - with(density) { flyH.toPx() } / 2f).roundToInt()
            Box(
                modifier = Modifier
                    .zIndex(95f)
                    .offset { IntOffset(fx, fy) }
                    .width(flyW)
                    .height(flyH)
                    .graphicsLayer {
                        val s = 1.12f - 0.36f * t
                        scaleX = s
                        scaleY = s
                        rotationZ = -10f + 16f * t
                        alpha = (1f - (t - 0.82f).coerceAtLeast(0f) * 4f).coerceIn(0f, 1f)
                        shadowElevation = 14f
                    }
            ) {
                SolitairePerkArtCard(
                    perk = flyPerk,
                    unlocked = true,
                    showLabel = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        val selectedOffer = selectedOfferId?.let { id -> run.shopOffers.firstOrNull { it.id == id } }
        var lastShownOffer by remember { mutableStateOf<SolitaireRoguelikeEngine.ShopOffer?>(null) }
        if (selectedOffer != null) {
            lastShownOffer = selectedOffer
        }
        AnimatedVisibility(
            visible = selectedOffer != null,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(100f),
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(180))
        ) {
            val shownOffer = lastShownOffer ?: return@AnimatedVisibility
            ShopOfferDetailDialog(
                offer = shownOffer,
                coins = run.coins,
                slotsFull = slotsFull,
                nextLockCost = nextLockCost,
                onBuy = {
                    shownOffer.perk?.let { p ->
                        val startPos = offerCentersMap[shownOffer.id] ?: Offset.Zero
                        triggerPerkFlight(p, startPos)
                    }
                    onBuy(shownOffer.id)
                    selectedOfferId = null
                },
                onToggleLock = {
                    onToggleLock(shownOffer.id)
                },
                onDismiss = { selectedOfferId = null }
            )
        }

        // Booster Pack 3-pick-1 Picker Dialog (restores pending paid pack after process death)
        if (run.pendingCrownBlessings.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .zIndex(90f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.90f)
                        .shadow(16.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFF8F4EC))
                        .border(1.5.dp, SolitaireGlowYellow.copy(alpha = 0.72f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "♛ 王冠祝福 · 三选一",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1F2422)
                    )
                    Text(
                        text = "击败国王奖励：任选 1 项永久局内强化",
                        fontSize = 12.sp,
                        color = Color(0xFF6B655D)
                    )
                    run.pendingCrownBlessings.forEach { blessing ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFFFFFFF))
                                .border(1.2.dp, Color(0xFFE5DCCB), RoundedCornerShape(16.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onChooseCrownBlessing(blessing)
                                }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1F2422))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = blessing.badge,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = SolitaireGlowYellow
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = blessing.title,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1F2422)
                                )
                                Text(
                                    text = blessing.desc,
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF57534E)
                                )
                            }
                        }
                    }
                }
            }
        }

        val openPackType = activePackType ?: run.pendingPackType
        val openPackChoices = if (activePackChoices.isNotEmpty()) activePackChoices else run.pendingPackChoices
        if (openPackType != null && openPackChoices.isNotEmpty()) {
            BoosterPackPickerDialog(
                packType = openPackType,
                choices = openPackChoices,
                tick = packOpenTick,
                slotsFull = slotsFull,
                fastMode = fastMode,
                onPick = { choice ->
                    val claimed = SolitaireRoguelikeEngine.claimBoosterChoice(run, choice)
                    if (claimed != null) {
                        onApplyPackRun(claimed, SolitaireSfx.ITEM)
                        activePackType = null
                        activePackChoices = emptyList()
                    } else {
                        onPlaySfx(SolitaireSfx.ERROR)
                    }
                },
                onSkip = {
                    val skipped = SolitaireRoguelikeEngine.skipBoosterPack(run, openPackType)
                    onApplyPackRun(skipped, SolitaireSfx.SELL)
                    activePackType = null
                    activePackChoices = emptyList()
                }
            )
        }
    }
}

@Composable
private fun BoosterPackTile(
    packType: SolitaireRoguelikeEngine.BoosterPackType,
    gradient: List<Color>,
    accentColor: Color,
    glyph: String,
    canAfford: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(112.dp)
            .shadow(if (canAfford) 6.dp else 2.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(gradient))
            .border(
                width = 1.6.dp,
                color = if (canAfford) accentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.24f),
                shape = shape
            )
            .graphicsLayer { alpha = if (canAfford) 1f else 0.58f }
            .clickable(enabled = canAfford, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Decorative foil corners
        Text(
            text = glyph,
            fontSize = 26.sp,
            color = accentColor.copy(alpha = 0.22f),
            modifier = Modifier.align(Alignment.TopEnd)
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = packType.title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = packType.subtitle,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.34f))
                    .border(0.8.dp, accentColor.copy(alpha = 0.65f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accentColor))
                Text(
                    text = "${packType.cost} 金币开包",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
            }
        }
    }
}

@Composable
private fun ShopOfferDetailDialog(
    offer: SolitaireRoguelikeEngine.ShopOffer,
    coins: Int,
    slotsFull: Boolean,
    nextLockCost: Int,
    onBuy: () -> Unit,
    onToggleLock: () -> Unit,
    onDismiss: () -> Unit
) {
    val blockedBySlotFull = offer.perk != null && slotsFull && !SolitaireRoguelikeEngine.isPowerCard(offer.perk)
    val affordable = !offer.purchased && !blockedBySlotFull && coins >= offer.cost
    val canAffordLock = offer.locked || coins >= nextLockCost
    val isTotemItem = offer.item?.name?.startsWith("TOTEM_") == true
    val ribbonText = if (isTotemItem) "★ 图腾" else "★ 道具"
    val ribbonColor = if (isTotemItem) Color(0xFF7E22CE) else Color(0xFF0F766E)
    val categoryLabel = if (isTotemItem) "图腾" else "道具"

    val cardEnterScale = remember { Animatable(0.86f) }
    LaunchedEffect(Unit) {
        cardEnterScale.snapTo(0.86f)
        cardEnterScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE14161D))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        // Diagonal top-left category ribbon matching skill card inspector
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-38).dp, y = 24.dp)
                .graphicsLayer { rotationZ = -45f }
                .width(148.dp)
                .background(ribbonColor)
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ribbonText,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 1.sp
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .padding(bottom = 36.dp)
                .graphicsLayer {
                    scaleX = cardEnterScale.value
                    scaleY = cardEnterScale.value
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero card preview matching skill card inspector (204x288.dp, 16.dp radius, 24.dp shadow)
            Box(
                modifier = Modifier
                    .size(width = 204.dp, height = 288.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = Color.Black.copy(alpha = 0.55f),
                        spotColor = Color.Black.copy(alpha = 0.65f)
                    )
            ) {
                if (offer.perk != null) {
                    SolitairePerkArtCard(
                        perk = offer.perk,
                        unlocked = true,
                        showLabel = false,
                        cornerRadius = 16.dp,
                        useFitImage = true,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (offer.item != null) {
                    SolitairePowerItemArtCard(
                        item = offer.item,
                        cornerRadius = 16.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

                // Title
                Text(
                    text = offer.perk?.title ?: offer.item?.title.orEmpty(),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                // Category pill + Price
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ribbonColor)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = categoryLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "价值 ${offer.cost} 金币",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }

                // Description
                Text(
                    text = offer.perk?.desc ?: offer.item?.desc.orEmpty(),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )

            }

            // Unified bottom floating pill bar matching the skill card inspector overlay
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(top = 12.dp, bottom = 36.dp),
                horizontalArrangement = if (!offer.purchased) Arrangement.spacedBy(10.dp) else Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!offer.purchased) {
                    Row(
                        modifier = Modifier
                            .height(46.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    offer.locked -> SolitaireInkDark
                                    canAffordLock -> Color.White.copy(alpha = 0.16f)
                                    else -> Color.White.copy(alpha = 0.08f)
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (offer.locked) SolitaireGlowYellow else Color.White.copy(alpha = 0.30f),
                                shape = CircleShape
                            )
                            .clickable(onClick = onToggleLock)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (offer.locked) SolitaireGlowYellow else Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (offer.locked) "已锁定" else "锁定 $nextLockCost",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (offer.locked) SolitaireGlowYellow else Color.White
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (affordable) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                1.dp,
                                if (affordable) Color.White.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.14f),
                                CircleShape
                            )
                            .clickable(enabled = affordable, onClick = onBuy)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = when {
                                blockedBySlotFull -> "槽位已满"
                                coins < offer.cost -> "金币不足"
                                else -> "购买"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (affordable) Color.White else Color.White.copy(alpha = 0.48f)
                        )
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (affordable) Color(0xFFFBBF24) else Color(0xFF94A3B8).copy(alpha = 0.4f))
                                .border(1.2.dp, if (affordable) Color(0xFFF59E0B) else Color.Transparent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${offer.cost}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (affordable) Color(0xFF78350F) else Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "关闭",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
}

@Composable
private fun BoosterPackPickerDialog(
    packType: SolitaireRoguelikeEngine.BoosterPackType,
    choices: List<SolitaireRoguelikeEngine.BoosterChoice>,
    tick: Int,
    slotsFull: Boolean,
    fastMode: Boolean,
    onPick: (SolitaireRoguelikeEngine.BoosterChoice) -> Unit,
    onSkip: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        val tearProgress = remember(tick) { Animatable(0f) }
        var packOpened by remember(tick) { mutableStateOf(false) }
        LaunchedEffect(tick) {
            packOpened = false
            tearProgress.snapTo(0f)
            val tearMs = if (fastMode) 220 else 420
            tearProgress.animateTo(1f, tween(durationMillis = tearMs, easing = LinearEasing))
            packOpened = true
        }
        SolitaireDialogCard(modifier = Modifier.fillMaxWidth(0.94f)) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .graphicsLayer { alpha = if (packOpened) 1f else 0.12f },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${packType.title} · 3 选 1",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireInkDark
                    )
                    Text(
                        text = "轻触下方任意一张卡片收入囊中",
                        fontSize = 11.5.sp,
                        color = SolitaireMutedInk
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        choices.forEachIndexed { idx, choice ->
                            val popAnim = remember(tick, choice.id) { Animatable(0f) }
                            val fanStartRot = when (idx) {
                                0 -> -10f
                                2 -> 10f
                                else -> 0f
                            }
                            LaunchedEffect(tick, choice.id, packOpened) {
                                if (!packOpened) {
                                    popAnim.snapTo(0f)
                                    return@LaunchedEffect
                                }
                                delay(idx * if (fastMode) 35L else 70L)
                                popAnim.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 350f))
                            }
                            val blocked = choice.perk != null && slotsFull && choice.perk != SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer {
                                        val p = popAnim.value
                                        alpha = p.coerceIn(0f, 1f)
                                        val s = 0.55f + 0.45f * p
                                        scaleX = s
                                        scaleY = s
                                        translationY = (1f - p) * 34f
                                        rotationZ = fanStartRot * (1f - p)
                                    }
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(
                                    width = 1.4.dp,
                                    color = if (blocked) Color(0xFFDC2626).copy(alpha = 0.55f) else SolitaireInkDark.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = packOpened && !blocked) { onPick(choice) }
                                .padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(modifier = Modifier.size(width = 66.dp, height = 92.dp)) {
                                if (choice.perk != null) {
                                    SolitairePerkArtCard(
                                        perk = choice.perk,
                                        unlocked = true,
                                        showLabel = false,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else if (choice.item != null) {
                                    SolitairePowerItemArtCard(
                                        item = choice.item,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Text(
                                text = choice.perk?.title ?: choice.item?.title.orEmpty(),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SolitaireInkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = choice.perk?.desc ?: choice.item?.desc.orEmpty(),
                                fontSize = 9.sp,
                                lineHeight = 12.sp,
                                color = SolitaireMutedInk,
                                minLines = 3,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(30.dp)
                                    .clip(CircleShape)
                                    .background(if (blocked) Color(0xFFFEE2E2) else SolitaireInkDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (blocked) "槽位已满" else "选择",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (blocked) Color(0xFFB91C1C) else SolitaireGlowYellow
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(SolitaireDialogChipSoft)
                        .border(0.8.dp, Color.Black.copy(alpha = 0.08f), CircleShape)
                        .clickable(onClick = onSkip),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "跳过 · 退回 +${packType.skipRefund} 金币",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireInkDark
                    )
                }
                }
                // Phase 1: Foil pack shake + horizontal tear-line glow + golden sparks
                if (!packOpened) {
                    val tp = tearProgress.value
                    val shake = kotlin.math.sin(tp * Math.PI.toFloat() * 10f) * (1f - tp * 0.35f) * 8f
                    val packColorA = if (packType == SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK) Color(0xFF0EA5E9) else Color(0xFF8B5CF6)
                    val packColorB = if (packType == SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK) Color(0xFF0369A1) else Color(0xFF5B21B6)
                    Box(
                        modifier = Modifier
                            .size(width = 160.dp, height = 216.dp)
                            .graphicsLayer {
                                translationX = shake
                                rotationZ = shake * 0.35f
                                val s = 1f + tp * 0.08f
                                scaleX = s
                                scaleY = s
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .shadow(14.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(packColorA, packColorB, Color(0xFF1E1B4B))
                                    )
                                )
                                .border(2.dp, SolitaireGlowYellow, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = packType.title,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = SolitaireGlowYellow
                                )
                                Text(
                                    text = "撕开卡包中...",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        // Glowing horizontal tear slit & golden sparks
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val slitY = size.height * 0.24f
                            val slitHalfW = size.width * 0.52f * tp.coerceIn(0f, 1f)
                            val cx = size.width * 0.5f
                            if (slitHalfW > 2f) {
                                drawLine(
                                    color = SolitaireGlowYellow.copy(alpha = 0.95f),
                                    start = Offset(cx - slitHalfW, slitY),
                                    end = Offset(cx + slitHalfW, slitY),
                                    strokeWidth = (3f + 4f * tp).dp.toPx(),
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.92f),
                                    start = Offset(cx - slitHalfW * 0.72f, slitY),
                                    end = Offset(cx + slitHalfW * 0.72f, slitY),
                                    strokeWidth = 2.dp.toPx(),
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                )
                                for (i in 0 until 8) {
                                    val ang = (i / 7f - 0.5f) * 2.2f
                                    val dist = (14f + 46f * tp).dp.toPx()
                                    val sx = cx + kotlin.math.sin(ang) * dist
                                    val sy = slitY - kotlin.math.cos(ang).let { kotlin.math.abs(it) } * dist * 0.55f
                                    drawCircle(
                                        color = SolitaireGlowYellow.copy(alpha = (1f - tp * 0.45f).coerceIn(0f, 1f)),
                                        radius = (2.5f + (i % 2) * 1.5f).dp.toPx(),
                                        center = Offset(sx, sy)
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


@Composable
private fun ShopUpcomingBossDecree(
    bossStage: Int,
    boss: SolitaireRoguelikeEngine.KingChallenge
) {
    // Royal decree banner (chamfered hairline gold frame, non-capsule)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF450A0A), Color(0xFF2A0812), Color(0xFF3B0718))
                )
            )
            .border(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val inset = 4.dp.toPx()
            drawRect(
                color = SolitaireGlowYellow.copy(alpha = 0.28f),
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - inset * 2f, size.height - inset * 2f),
                style = Stroke(width = 0.7.dp.toPx())
            )
            // Corner diamond filigree
            val d = 3.dp.toPx()
            listOf(
                Offset(inset, inset),
                Offset(size.width - inset, inset),
                Offset(inset, size.height - inset),
                Offset(size.width - inset, size.height - inset)
            ).forEach { pt ->
                val p = androidx.compose.ui.graphics.Path().apply {
                    moveTo(pt.x, pt.y - d)
                    lineTo(pt.x + d, pt.y)
                    lineTo(pt.x, pt.y + d)
                    lineTo(pt.x - d, pt.y)
                    close()
                }
                drawPath(p, color = SolitaireGlowYellow.copy(alpha = 0.65f))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SolitaireMiniBossPortrait(
                mood = BossMood.SMUG,
                modifier = Modifier.size(34.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "第 $bossStage 关 · 国王预告",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFCA5A5),
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "◆ ${boss.title}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireGlowYellow
                    )
                }
                Text(
                    text = boss.desc,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    color = Color.White.copy(alpha = 0.90f),
                    maxLines = 2
                )
            }
        }
    }
}
