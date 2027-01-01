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
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.layout.safeDrawingPadding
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
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Path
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
    themeAccentBase: Color = Color(0xFF155E4B),
    cardBackColor: Color = SolitaireCardBackBlue,
    fastMode: Boolean = false,
    reduceMotion: Boolean = false,
    onBuy: (String) -> Unit,
    onBuyAndAttachToDeck: (String, Int) -> Unit = { _, _ -> },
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
    var pendingAttachOffer by remember { mutableStateOf<SolitaireRoguelikeEngine.ShopOffer?>(null) }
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
    val totalHeldItems = run.items.values.sum()

    var draggingOffer by remember { mutableStateOf<SolitaireRoguelikeEngine.ShopOffer?>(null) }
    var draggingSpecialCell by remember { mutableStateOf<ShopGridCell?>(null) }
    var inspectedSpecialCell by remember { mutableStateOf<ShopGridCell?>(null) }
    var draggingOwnedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var draggingOwnedPerkIndex by remember { mutableStateOf<Int?>(null) }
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
    val isDraggingAnything = draggingOffer != null || draggingSpecialCell != null || draggingOwnedPerk != null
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

    val priceTongueBg = remember(themeAccentBase) {
        lerp(themeAccentBase, Color.Black, 0.36f).copy(alpha = 0.92f)
    }
    val soldOutSilhouetteBg = remember(themeAccentBase) {
        lerp(themeAccentBase, Color.Black, 0.42f).copy(alpha = 0.72f)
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
                .navigationBarsPadding()
                .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // solitaire(ish) Shop Top Row: Far-left Deck Card Back + Horizontally Overlapping Owned Perks
            SolitaireShopTopRow(
                run = run,
                cardBackColor = cardBackColor,
                reduceMotion = reduceMotion,
                perkDockBounce = perkDockBounce.value,
                draggingOwnedPerk = draggingOwnedPerk,
                draggingOwnedPerkIndex = draggingOwnedPerkIndex,
                latestDropZoneTopY = latestDropZoneTopY,
                onDockPositioned = { offset -> perkDockTargetInRoot = offset },
                onOpenDeckViewer = onOpenDeckViewer,
                onInspectPerk = onInspectPerk,
                onDragStart = { idx, perk, center ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    draggingOffer = null
                    draggingSpecialCell = null
                    draggingOwnedPerk = perk
                    draggingOwnedPerkIndex = idx
                    dragPosInRoot = center
                    rawDragTilt = 0f
                },
                onDragDelta = { dx, dy ->
                    dragPosInRoot += Offset(dx, dy)
                    rawDragTilt = (dx * 1.15f).coerceIn(-16f, 16f)
                },
                onDragEnd = { shouldSell, target ->
                    draggingOwnedPerk = null
                    draggingOwnedPerkIndex = null
                    rawDragTilt = 0f
                    if (shouldSell && target != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        latestOnSellPerk(target)
                    }
                },
                onDragCancel = {
                    draggingOwnedPerk = null
                    draggingOwnedPerkIndex = null
                    rawDragTilt = 0f
                }
            )

            // Compact 1-line next-stage / Boss target strip
            val nextStagePreview = remember(run.stage, run.bossOrder) {
                SolitaireRoguelikeEngine.previewNextStage(run)
            }
            val nextChallenges = nextStagePreview.activeChallenges
            val nextBoss = nextChallenges.firstOrNull()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (nextBoss != null) Color(0xFF4C0519).copy(alpha = 0.52f)
                        else Color.Black.copy(alpha = 0.18f)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (nextChallenges.isNotEmpty()) {
                        "♛ 第 ${nextStagePreview.stage} 关 · " + nextChallenges.joinToString(" + ") { it.title }
                    } else {
                        val (upcomingBossStage, upcomingBossList) = SolitaireRoguelikeEngine.nextKingChallengesPreview(run.stage, run.bossOrder)
                        val bossShort = upcomingBossList.joinToString("+") { it.title }
                        "下一关 第${nextStagePreview.stage}关 · 距国王${upcomingBossStage - run.stage}关($bossShort)"
                    },
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (nextBoss != null) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "目标 ${SolitaireRoguelikeEngine.formatScore(nextStagePreview.targetScore)}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    color = if (nextBoss != null) SolitaireGlowYellow else Color.White.copy(alpha = 0.86f),
                    maxLines = 1,
                    softWrap = false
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
                        text = "破规",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFBFDBFE)
                    )
                    run.powerCards.forEach { power ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF1E3A8A).copy(alpha = 0.65f))
                                .border(1.dp, Color(0xFF93C5FD).copy(alpha = 0.55f), RoundedCornerShape(7.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onInspectPerk(power)
                                }
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "✦ ${power.title}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDBEAFE)
                            )
                        }
                    }
                }
            }

            // Unified 3-column pure-art Shop Grid (zero text headers, flush bottom theme-derived price tongues)
            var specialNotice by remember(run.stage) { mutableStateOf<String?>(null) }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val perkPackCost = SolitaireRoguelikeEngine.boosterPackCostFor(run, SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK)
                val itemPackCost = SolitaireRoguelikeEngine.boosterPackCostFor(run, SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK)
                val dupCost = SolitaireRoguelikeEngine.perkDuplicatorCostFor(run)

                val gridCells = buildList<ShopGridCell> {
                    run.shopOffers.forEachIndexed { idx, offer ->
                        add(ShopGridCell.Offer(idx, offer))
                    }
                    add(ShopGridCell.BoosterPack(SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK, perkPackCost))
                    add(ShopGridCell.BoosterPack(SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK, itemPackCost))
                    run.pointCardOffer?.let { add(ShopGridCell.PointCard(it)) }
                    add(ShopGridCell.Duplicator(dupCost, run.duplicatorUsedThisShop))
                }

                gridCells.chunked(3).forEach { rowCells ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        rowCells.forEach { cell ->
                            when (cell) {
                                is ShopGridCell.Offer -> {
                                    val idx = cell.index
                                    val offer = cell.offer
                                    val animKey = if (offer.locked) offer.id else "${offer.id}_$rerollAnimTick"
                                    val offerAlpha = remember(animKey) { Animatable(if (reduceMotion) 1f else 0f) }
                                    val offerScale = remember(animKey) { Animatable(if (reduceMotion) 1f else 0.80f) }
                                    val offerSlide = remember(animKey) { Animatable(if (reduceMotion) 0f else 22f) }
                                    val puffProgress = remember(animKey) { Animatable(if (reduceMotion) 1f else 0f) }
                                    LaunchedEffect(animKey, reduceMotion) {
                                        if (reduceMotion) {
                                            offerAlpha.snapTo(1f)
                                            offerSlide.snapTo(0f)
                                            offerScale.snapTo(1f)
                                            puffProgress.snapTo(1f)
                                        } else {
                                            delay(idx * if (fastMode) 18L else 32L)
                                            launch { offerAlpha.animateTo(1f, tween(if (fastMode) 100 else 160)) }
                                            launch { offerSlide.animateTo(0f, spring(dampingRatio = 0.66f, stiffness = 430f)) }
                                            launch { offerScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 410f)) }
                                            puffProgress.animateTo(1f, tween(if (fastMode) 220 else 420))
                                        }
                                    }
                                    val blockedBySlotFull = offer.perk != null && slotsFull && !SolitaireRoguelikeEngine.isPowerCard(offer.perk)
                                    val affordable = !offer.purchased && !blockedBySlotFull && run.coins >= offer.cost
                                    var offerCenterInRoot by remember(offer.id) { mutableStateOf(Offset.Zero) }

                                    if (offer.purchased) {
                                        SolitaireShopSoldOutSlot(
                                            silhouetteColor = soldOutSilhouetteBg,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .graphicsLayer {
                                                    alpha = offerAlpha.value * (if (draggingOffer?.id == offer.id) 0.25f else 1f)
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
                                                .pointerInput(offer) {
                                                    detectDragGestures(
                                                        onDragStart = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            draggingOwnedPerk = null
                                                            draggingSpecialCell = null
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
                                                                    if (SolitaireRoguelikeEngine.isDirectDeckAttachItem(target.item)) {
                                                                        pendingAttachOffer = target
                                                                    } else {
                                                                        target.perk?.let { triggerPerkFlight(it, dragPosInRoot) }
                                                                        latestOnBuy(target.id)
                                                                    }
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
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    if (offer.perk != null) {
                                                        onInspectOfferPerk(offer)
                                                    } else {
                                                        selectedOfferId = offer.id
                                                    }
                                                },
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(106.dp)
                                                    .shadow(5.dp, RoundedCornerShape(10.dp))
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .then(
                                                        if (offer.locked) {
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
                                                        cornerRadius = 10.dp,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else if (offer.item != null) {
                                                    SolitairePowerItemArtCard(
                                                        item = offer.item,
                                                        cornerRadius = 10.dp,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }

                                                if (offer.locked) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(end = 3.dp, top = 3.dp)
                                                            .shadow(3.dp, CircleShape)
                                                            .size(19.dp)
                                                            .clip(CircleShape)
                                                            .background(SolitaireInkDark)
                                                            .border(1.3.dp, SolitaireGlowYellow, CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Lock,
                                                            contentDescription = "已锁定",
                                                            tint = SolitaireGlowYellow,
                                                            modifier = Modifier.size(10.dp)
                                                        )
                                                    }
                                                }

                                                val p = puffProgress.value
                                                if (!reduceMotion && p < 0.99f) {
                                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                                        val a = ((1f - p) * (1f - p) * 0.92f).coerceIn(0f, 1f)
                                                        val spread = p * size.minDimension * 0.34f
                                                        val cx = size.width * 0.5f
                                                        val cy = size.height * 0.45f
                                                        val baseR = size.minDimension * (0.28f + p * 0.16f)
                                                        listOf(
                                                            Offset(cx, cy - spread * 0.7f) to baseR * 0.92f,
                                                            Offset(cx - spread * 0.8f, cy - spread * 0.2f) to baseR * 0.80f,
                                                            Offset(cx + spread * 0.8f, cy - spread * 0.2f) to baseR * 0.82f,
                                                            Offset(cx, cy) to baseR
                                                        ).forEach { (center, r) ->
                                                            drawCircle(
                                                                color = Color.White.copy(alpha = a),
                                                                radius = r * (1f - p * 0.35f),
                                                                center = center
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            SolitaireShopPriceTongue(
                                                cost = offer.cost,
                                                tongueColor = priceTongueBg,
                                                affordable = affordable,
                                                blockedLabel = if (blockedBySlotFull) "槽满" else null
                                            )
                                        }
                                    }
                                }

                                is ShopGridCell.BoosterPack -> {
                                    val isPerkPack = cell.packType == SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK
                                    val canAfford = if (isPerkPack) {
                                        (!slotsFull || SolitaireRoguelikeEngine.PerkId.entries.any { SolitaireRoguelikeEngine.isPowerCard(it) && it !in run.allPerks }) && run.coins >= cell.cost
                                    } else {
                                        run.coins >= cell.cost
                                    }
                                    var cellCenterInRoot by remember(cell.packType) { mutableStateOf(Offset.Zero) }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer {
                                                alpha = if (draggingSpecialCell == cell) 0.25f else 1f
                                            }
                                            .onGloballyPositioned { coords ->
                                                val pos = coords.positionInRoot()
                                                cellCenterInRoot = Offset(
                                                    pos.x + coords.size.width / 2f,
                                                    pos.y + coords.size.height / 2f
                                                )
                                            }
                                            .pointerInput(cell) {
                                                detectDragGestures(
                                                    onDragStart = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        draggingOffer = null
                                                        draggingOwnedPerk = null
                                                        draggingSpecialCell = cell
                                                        dragPosInRoot = cellCenterInRoot
                                                        rawDragTilt = 0f
                                                    },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        dragPosInRoot += dragAmount
                                                        rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                                    },
                                                    onDragEnd = {
                                                        val shouldBuy = dragPosInRoot.y >= latestDropZoneTopY - 28.dp.toPx()
                                                        draggingSpecialCell = null
                                                        rawDragTilt = 0f
                                                        if (shouldBuy) {
                                                            val res = SolitaireRoguelikeEngine.openBoosterPack(latestRun, cell.packType)
                                                            if (res != null) {
                                                                val (paidRun, choices) = res
                                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                latestOnApplyPackRun(paidRun, SolitaireSfx.BUY)
                                                                activePackType = cell.packType
                                                                activePackChoices = choices
                                                                packOpenTick++
                                                            } else {
                                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                latestOnPlaySfx(SolitaireSfx.ERROR)
                                                            }
                                                        }
                                                    },
                                                    onDragCancel = {
                                                        draggingSpecialCell = null
                                                        rawDragTilt = 0f
                                                    }
                                                )
                                            }
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                inspectedSpecialCell = cell
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        SolitaireBoosterPackArtCard(
                                            isPerkPack = isPerkPack,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(106.dp)
                                        )
                                        SolitaireShopPriceTongue(
                                            cost = cell.cost,
                                            tongueColor = priceTongueBg,
                                            affordable = canAfford
                                        )
                                    }
                                }

                                is ShopGridCell.PointCard -> {
                                    val ptOffer = cell.offer
                                    if (ptOffer.purchased) {
                                        SolitaireShopSoldOutSlot(
                                            silhouetteColor = soldOutSilhouetteBg,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        val canBuyPt = run.coins >= ptOffer.cost
                                        var cellCenterInRoot by remember(ptOffer.title) { mutableStateOf(Offset.Zero) }
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .graphicsLayer {
                                                    alpha = if (draggingSpecialCell == cell) 0.25f else 1f
                                                }
                                                .onGloballyPositioned { coords ->
                                                    val pos = coords.positionInRoot()
                                                    cellCenterInRoot = Offset(
                                                        pos.x + coords.size.width / 2f,
                                                        pos.y + coords.size.height / 2f
                                                    )
                                                }
                                                .pointerInput(cell) {
                                                    detectDragGestures(
                                                        onDragStart = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            draggingOffer = null
                                                            draggingOwnedPerk = null
                                                            draggingSpecialCell = cell
                                                            dragPosInRoot = cellCenterInRoot
                                                            rawDragTilt = 0f
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragPosInRoot += dragAmount
                                                            rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                                        },
                                                        onDragEnd = {
                                                            val shouldBuy = dragPosInRoot.y >= latestDropZoneTopY - 28.dp.toPx()
                                                            draggingSpecialCell = null
                                                            rawDragTilt = 0f
                                                            if (shouldBuy) {
                                                                val nextRun = SolitaireRoguelikeEngine.buyPointCardOffer(latestRun)
                                                                if (nextRun != null) {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    latestOnApplyPackRun(nextRun, SolitaireSfx.BUY)
                                                                    specialNotice = "已强化：${ptOffer.title}"
                                                                } else {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    latestOnPlaySfx(SolitaireSfx.ERROR)
                                                                }
                                                            }
                                                        },
                                                        onDragCancel = {
                                                            draggingSpecialCell = null
                                                            rawDragTilt = 0f
                                                        }
                                                    )
                                                }
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    inspectedSpecialCell = cell
                                                },
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            SolitaireSpecialTicketArtCard(
                                                title = ptOffer.title,
                                                badge = "+分",
                                                isTicket = false,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(106.dp)
                                            )
                                            SolitaireShopPriceTongue(
                                                cost = ptOffer.cost,
                                                tongueColor = priceTongueBg,
                                                affordable = canBuyPt
                                            )
                                        }
                                    }
                                }

                                is ShopGridCell.Duplicator -> {
                                    if (cell.used) {
                                        SolitaireShopSoldOutSlot(
                                            silhouetteColor = soldOutSilhouetteBg,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        val canBuyDup = run.perks.isNotEmpty() && run.coins >= cell.cost
                                        var cellCenterInRoot by remember(cell.cost) { mutableStateOf(Offset.Zero) }
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .graphicsLayer {
                                                    alpha = if (draggingSpecialCell == cell) 0.25f else 1f
                                                }
                                                .onGloballyPositioned { coords ->
                                                    val pos = coords.positionInRoot()
                                                    cellCenterInRoot = Offset(
                                                        pos.x + coords.size.width / 2f,
                                                        pos.y + coords.size.height / 2f
                                                    )
                                                }
                                                .pointerInput(cell) {
                                                    detectDragGestures(
                                                        onDragStart = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            draggingOffer = null
                                                            draggingOwnedPerk = null
                                                            draggingSpecialCell = cell
                                                            dragPosInRoot = cellCenterInRoot
                                                            rawDragTilt = 0f
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragPosInRoot += dragAmount
                                                            rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                                        },
                                                        onDragEnd = {
                                                            val shouldBuy = dragPosInRoot.y >= latestDropZoneTopY - 28.dp.toPx()
                                                            draggingSpecialCell = null
                                                            rawDragTilt = 0f
                                                            if (shouldBuy) {
                                                                val res = SolitaireRoguelikeEngine.buyPerkDuplicatorTicket(latestRun)
                                                                if (res != null) {
                                                                    val (nextRun, dupPerk) = res
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    latestOnApplyPackRun(nextRun, SolitaireSfx.BUY)
                                                                    specialNotice = "已复制「${dupPerk.title}」"
                                                                } else {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    latestOnPlaySfx(SolitaireSfx.ERROR)
                                                                }
                                                            }
                                                        },
                                                        onDragCancel = {
                                                            draggingSpecialCell = null
                                                            rawDragTilt = 0f
                                                        }
                                                    )
                                                }
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    inspectedSpecialCell = cell
                                                },
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            SolitaireSpecialTicketArtCard(
                                                title = "复制券",
                                                badge = "×2",
                                                isTicket = true,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(106.dp)
                                            )
                                            SolitaireShopPriceTongue(
                                                cost = cell.cost,
                                                tongueColor = priceTongueBg,
                                                affordable = canBuyDup
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        repeat(3 - rowCells.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                specialNotice?.let { msg ->
                    Text(
                        text = msg,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = SolitaireGlowYellow,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Always-visible dashed Buy / Sell Drop Zone (solitaire(ish) signature)
            SolitaireShopDropZone(
                run = run,
                themeAccentBase = themeAccentBase,
                draggingOffer = draggingOffer,
                draggingSpecialCell = draggingSpecialCell,
                draggingOwnedPerk = draggingOwnedPerk,
                slotsFull = slotsFull,
                isHoveringDropZone = isHoveringDropZone,
                onTopYChanged = { y -> dropZoneTopY = y }
            )

            // Shop Bottom Active Hand (with ×N kept) + 3 Switcher Preview Row
            SolitaireShopBottomHandPreview(run = run)

            // Minimalist Bottom System Bar: 🪙 coins | ← | ↻ 🪙 | (+4 skip) | ▶
            SolitaireShopBottomSystemBar(
                run = run,
                coinPulse = coinPulse.value,
                onBackToLobby = onBackToLobby,
                onReroll = {
                    rerollAnimTick += 1
                    onReroll()
                },
                onSkipStage = onSkipStage,
                onNextStage = onNextStage
            )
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
            val activeGhostSpecial = draggingSpecialCell
            val ghostCanExec = when {
                activeGhostPerk != null -> !(activeGhostPerk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT &&
                    run.perks.size > (run.maxPerkSlots - 1).coerceAtLeast(1))
                activeGhostOffer != null -> {
                    val owned = activeGhostOffer.perk != null && activeGhostOffer.perk in run.allPerks
                    val full = activeGhostOffer.perk != null && slotsFull && !SolitaireRoguelikeEngine.isPowerCard(activeGhostOffer.perk)
                    !owned && !full && run.coins >= activeGhostOffer.cost
                }
                activeGhostSpecial is ShopGridCell.BoosterPack -> {
                    val isPerkPack = activeGhostSpecial.packType == SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK
                    run.coins >= activeGhostSpecial.cost && (!isPerkPack || !slotsFull || SolitaireRoguelikeEngine.PerkId.entries.any { SolitaireRoguelikeEngine.isPowerCard(it) && it !in run.allPerks })
                }
                activeGhostSpecial is ShopGridCell.PointCard -> !activeGhostSpecial.offer.purchased && run.coins >= activeGhostSpecial.offer.cost
                activeGhostSpecial is ShopGridCell.Duplicator -> !activeGhostSpecial.used && run.perks.isNotEmpty() && run.coins >= activeGhostSpecial.cost
                else -> false
            }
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
                    activeGhostSpecial is ShopGridCell.BoosterPack -> SolitaireBoosterPackArtCard(
                        isPerkPack = activeGhostSpecial.packType == SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK,
                        modifier = Modifier.fillMaxSize()
                    )
                    activeGhostSpecial is ShopGridCell.PointCard -> SolitaireSpecialTicketArtCard(
                        title = activeGhostSpecial.offer.title,
                        badge = "+分",
                        isTicket = false,
                        modifier = Modifier.fillMaxSize()
                    )
                    activeGhostSpecial is ShopGridCell.Duplicator -> SolitaireSpecialTicketArtCard(
                        title = "复制券",
                        badge = "×2",
                        isTicket = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Click-to-inspect Shop Offer Detail / Buy / Lock Overlay (matches skill card inspector)
        inspectedSpecialCell?.let { specialCell ->
            SolitaireShopSpecialInspectOverlay(
                cell = specialCell,
                reduceMotion = reduceMotion,
                onDismiss = { inspectedSpecialCell = null }
            )
        }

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
                onDismiss = { selectedOfferId = null }
            )
        }

        pendingAttachOffer?.let { attachOffer ->
            SolitaireShopTotemAttachOverlay(
                run = run,
                offer = attachOffer,
                onAttach = { targetCardId ->
                    onBuyAndAttachToDeck(attachOffer.id, targetCardId)
                    pendingAttachOffer = null
                },
                onDismiss = { pendingAttachOffer = null }
            )
        }

        // Crown Blessing 3-pick-1 Full-Screen Borderless Enhancement Card Showcase (solitaire(ish) style)
        if (run.pendingCrownBlessings.isNotEmpty()) {
            BackHandler(enabled = true) {}
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(115f)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xF61A1713),
                                Color(0xFA0D1018)
                            )
                        )
                    )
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
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Frameless top header
                    Column(
                        modifier = Modifier.padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Canvas(modifier = Modifier.size(38.dp, 30.dp)) {
                            val w = size.width
                            val h = size.height
                            val crown = Path().apply {
                                moveTo(w * 0.10f, h * 0.78f)
                                lineTo(w * 0.06f, h * 0.24f)
                                lineTo(w * 0.32f, h * 0.50f)
                                lineTo(w * 0.50f, h * 0.12f)
                                lineTo(w * 0.68f, h * 0.50f)
                                lineTo(w * 0.94f, h * 0.24f)
                                lineTo(w * 0.90f, h * 0.78f)
                                close()
                            }
                            drawPath(crown, SolitaireGlowYellow)
                            drawRoundRect(
                                color = Color(0xFFF59E0B),
                                topLeft = Offset(w * 0.10f, h * 0.83f),
                                size = androidx.compose.ui.geometry.Size(w * 0.80f, h * 0.14f),
                                cornerRadius = CornerRadius(h * 0.07f, h * 0.07f)
                            )
                            drawCircle(SolitaireGlowYellow, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.08f))
                        }

                        Text(
                            text = "王冠祝福",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = Color.White
                        )

                        Text(
                            text = "击败国王奖励 · 任选 1 项本局永久生效",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.66f)
                        )
                    }

                    // Center 3 upright borderless enhancement cards floating directly on the dark overlay
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        run.pendingCrownBlessings.forEachIndexed { idx, blessing ->
                            val (accent, bgTop, bgBottom) = crownBlessingVisuals(blessing)
                            val popAnim = remember(blessing, reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
                            LaunchedEffect(blessing, reduceMotion) {
                                if (reduceMotion) {
                                    popAnim.snapTo(1f)
                                } else {
                                    delay(idx * if (fastMode) 45L else 80L)
                                    popAnim.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 380f))
                                }
                            }
                            val cardInteraction = remember(blessing) { MutableInteractionSource() }
                            val isPressed by cardInteraction.collectIsPressedAsState()
                            val pressScale by animateFloatAsState(
                                targetValue = if (isPressed && !reduceMotion) 0.94f else 1f,
                                animationSpec = spring(dampingRatio = 0.65f, stiffness = 560f),
                                label = "crownBlessingScale"
                            )
                            val artShape = RoundedCornerShape(16.dp)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer {
                                        val p = popAnim.value
                                        alpha = p.coerceIn(0f, 1f)
                                        val s = (0.86f + 0.14f * p) * pressScale
                                        scaleX = s
                                        scaleY = s
                                        translationY = (1f - p) * 32f
                                    }
                                    .clickable(
                                        interactionSource = cardInteraction,
                                        indication = null
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onChooseCrownBlessing(blessing)
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Borderless illustrated enhancement card
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.72f)
                                        .shadow(
                                            elevation = 18.dp,
                                            shape = artShape,
                                            ambientColor = accent.copy(alpha = 0.35f),
                                            spotColor = accent.copy(alpha = 0.45f)
                                        )
                                        .clip(artShape)
                                        .background(
                                            Brush.verticalGradient(listOf(bgTop, bgBottom))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SolitaireCrownBlessingGlyph(
                                        blessing = blessing,
                                        accent = accent,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Text(
                                    text = blessing.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = blessing.desc,
                                    fontSize = 11.sp,
                                    lineHeight = 14.5.sp,
                                    color = Color.White.copy(alpha = 0.72f),
                                    textAlign = TextAlign.Center,
                                    maxLines = 3
                                )
                            }
                        }
                    }

                    // Subtle bottom hint
                    Text(
                        text = "轻点任意一项立即生效",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.46f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
            }
        }

        val openPackType = activePackType ?: run.pendingPackType
        val openPackChoices = if (activePackChoices.isNotEmpty()) activePackChoices else run.pendingPackChoices
        if (openPackType != null && openPackChoices.isNotEmpty()) {
            var packActionHandled by remember(packOpenTick, openPackChoices) { mutableStateOf(false) }
            BoosterPackPickerDialog(
                packType = openPackType,
                choices = openPackChoices,
                tick = packOpenTick,
                slotsFull = slotsFull,
                fastMode = fastMode,
                reduceMotion = reduceMotion,
                onPick = { choice ->
                    if (packActionHandled) return@BoosterPackPickerDialog
                    val claimed = if (run.pendingPackChoices.isNotEmpty()) SolitaireRoguelikeEngine.claimBoosterChoice(run, choice) else null
                    if (claimed != null) {
                        packActionHandled = true
                        activePackType = null
                        activePackChoices = emptyList()
                        onApplyPackRun(claimed, SolitaireSfx.ITEM)
                    } else {
                        onPlaySfx(SolitaireSfx.ERROR)
                    }
                },
                onSkip = {
                    if (packActionHandled) return@BoosterPackPickerDialog
                    packActionHandled = true
                    val skipped = if (run.pendingPackChoices.isNotEmpty()) {
                        SolitaireRoguelikeEngine.skipBoosterPack(run, openPackType)
                    } else null
                    activePackType = null
                    activePackChoices = emptyList()
                    if (skipped != null) {
                        onApplyPackRun(skipped, SolitaireSfx.SELL)
                    }
                }
            )
        }
    }
}

@Composable
private fun BoosterPackTile(
    packType: SolitaireRoguelikeEngine.BoosterPackType,
    cost: Int = packType.cost,
    gradient: List<Color>,
    accentColor: Color,
    glyph: String,
    canAfford: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .height(74.dp)
            .clip(shape)
            .background(Brush.verticalGradient(gradient))
            .border(
                width = 1.dp,
                color = if (canAfford) accentColor.copy(alpha = 0.52f) else Color.White.copy(alpha = 0.14f),
                shape = shape
            )
            .graphicsLayer { alpha = if (canAfford) 1f else 0.55f }
            .clickable(enabled = canAfford, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 8.dp)
    ) {
        Text(
            text = glyph,
            fontSize = 22.sp,
            color = accentColor.copy(alpha = 0.20f),
            modifier = Modifier.align(Alignment.BottomEnd)
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = packType.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    SolitaireCoinIcon(size = 12.dp)
                    Text(
                        text = "$cost",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = accentColor
                    )
                }
            }
            Text(
                text = packType.subtitle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShopOfferDetailDialog(
    offer: SolitaireRoguelikeEngine.ShopOffer,
    onDismiss: () -> Unit
) {
    val isTotemItem = offer.item?.name?.startsWith("TOTEM_") == true
    val isCoatingItem = offer.item?.name?.startsWith("COATING_") == true
    val ribbonText = when {
        isTotemItem -> "★ 图腾"
        isCoatingItem -> "★ 镀膜"
        else -> "★ 道具"
    }
    val ribbonColor = when {
        isTotemItem -> Color(0xFF7E22CE)
        isCoatingItem -> Color(0xFF2563EB)
        else -> Color(0xFF0F766E)
    }
    val categoryLabel = when {
        isTotemItem -> "图腾"
        isCoatingItem -> "镀膜"
        else -> "道具"
    }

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

                // Compact centered category badge (no redundant price text)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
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

                // Description with solitaire(ish)-style keyword highlighting
                Text(
                    text = buildHighlightedCardDesc(offer.perk?.desc ?: offer.item?.desc.orEmpty()),
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )

            }

            // Minimalist single centered 关闭 pill button (matching solitaire(ish) inspect overlay)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(top = 12.dp, bottom = 36.dp)
                    .height(46.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 36.dp),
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

@Composable
private fun BoosterPackPickerDialog(
    packType: SolitaireRoguelikeEngine.BoosterPackType,
    choices: List<SolitaireRoguelikeEngine.BoosterChoice>,
    tick: Int,
    slotsFull: Boolean,
    fastMode: Boolean,
    reduceMotion: Boolean = false,
    onPick: (SolitaireRoguelikeEngine.BoosterChoice) -> Unit,
    onSkip: () -> Unit
) {
    BackHandler(enabled = true) {}
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(115f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        val tearProgress = remember(tick, reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
        var packOpened by remember(tick, reduceMotion) { mutableStateOf(reduceMotion) }
        LaunchedEffect(tick, reduceMotion) {
            if (reduceMotion) {
                tearProgress.snapTo(1f)
                packOpened = true
            } else {
                packOpened = false
                tearProgress.snapTo(0f)
                val tearMs = if (fastMode) 220 else 420
                tearProgress.animateTo(1f, tween(durationMillis = tearMs, easing = LinearEasing))
                packOpened = true
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xEE14161D))
                .stableStatusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = if (packOpened) 1f else 0.08f },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text(
                        text = "${packType.title} · ${choices.size} 选 1",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "轻点任意一张卡片收入囊中",
                        fontSize = 12.5.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    choices.forEachIndexed { idx, choice ->
                        val popAnim = remember(tick, choice.id, reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
                        val fanStartRot = when (idx) {
                            0 -> -10f
                            2 -> 10f
                            else -> 0f
                        }
                        LaunchedEffect(tick, choice.id, packOpened, reduceMotion) {
                            if (!packOpened) {
                                popAnim.snapTo(0f)
                                return@LaunchedEffect
                            }
                            if (reduceMotion) {
                                popAnim.snapTo(1f)
                            } else {
                                delay(idx * if (fastMode) 35L else 70L)
                                popAnim.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 350f))
                            }
                        }
                        val blocked = choice.perk != null && slotsFull && !SolitaireRoguelikeEngine.isPowerCard(choice.perk)
                        val cardPressSource = remember { MutableInteractionSource() }
                        val isCardPressed by cardPressSource.collectIsPressedAsState()
                        val pressScale by animateFloatAsState(
                            targetValue = if (isCardPressed && !blocked && !reduceMotion) 0.95f else 1f,
                            animationSpec = spring(dampingRatio = 0.62f, stiffness = 520f),
                            label = "pack_choice_press"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    val p = popAnim.value
                                    alpha = p.coerceIn(0f, 1f)
                                    val s = (0.62f + 0.38f * p) * pressScale
                                    scaleX = s
                                    scaleY = s
                                    translationY = (1f - p) * 34f
                                    rotationZ = fanStartRot * (1f - p)
                                }
                                .clickable(
                                    interactionSource = cardPressSource,
                                    indication = null,
                                    enabled = packOpened && !blocked
                                ) { onPick(choice) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.70f)
                                    .shadow(14.dp, RoundedCornerShape(12.dp))
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (blocked) Modifier.border(1.6.dp, Color(0xFFFB7185), RoundedCornerShape(12.dp))
                                        else Modifier
                                    )
                            ) {
                                if (choice.perk != null) {
                                    SolitairePerkArtCard(
                                        perk = choice.perk,
                                        unlocked = true,
                                        showLabel = false,
                                        cornerRadius = 12.dp,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else if (choice.item != null) {
                                    SolitairePowerItemArtCard(
                                        item = choice.item,
                                        cornerRadius = 12.dp,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (blocked) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.55f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "槽位已满",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFFECACA)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = choice.perk?.title ?: choice.item?.title.orEmpty(),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = buildHighlightedCardDesc(choice.perk?.desc ?: choice.item?.desc.orEmpty()),
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                color = Color.White.copy(alpha = 0.84f),
                                minLines = 3,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        .clickable(onClick = onSkip)
                        .padding(horizontal = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "跳过 · 退回 +${packType.skipRefund} 金币",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Phase 1: Foil pack shake + horizontal tear-line glow + golden sparks
            if (!packOpened) {
                val tp = tearProgress.value
                val shake = kotlin.math.sin(tp * Math.PI.toFloat() * 10f) * (1f - tp * 0.35f) * 8f
                Box(
                    modifier = Modifier
                        .size(width = 166.dp, height = 228.dp)
                        .graphicsLayer {
                            translationX = shake
                            rotationZ = shake * 0.35f
                            val s = 1f + tp * 0.08f
                            scaleX = s
                            scaleY = s
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SolitaireBoosterPackArtCard(
                        isPerkPack = packType == SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK,
                        modifier = Modifier.fillMaxSize()
                    )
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

/**
 * solitaire(ish)-style Shop Totem / Coating direct deck attachment overlay:
 * Lets the player drag the purchased Totem badge directly onto any card in masterDeck
 * (or tap a card directly) to permanently stamp the Totem/Coating before closing.
 */
@Composable
private fun SolitaireShopTotemAttachOverlay(
    run: SolitaireRoguelikeEngine.RunState,
    offer: SolitaireRoguelikeEngine.ShopOffer,
    onAttach: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val item = offer.item ?: return
    val totem = SolitaireRoguelikeEngine.totemForItem(item)
    val coating = SolitaireRoguelikeEngine.coatingForItem(item)
    val deckCards = remember(run.masterDeck, run.stock, run.waste, run.holdCards, run.tableau) {
        if (run.masterDeck.isNotEmpty()) run.masterDeck
        else buildList {
            addAll(run.stock)
            addAll(run.waste)
            addAll(run.holdCards)
            run.tableau.forEach { addAll(it) }
        }
    }
    val cardBoundsMap = remember(offer.id, deckCards.size) { mutableStateMapOf<Int, androidx.compose.ui.geometry.Rect>() }
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var tokenOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var isDraggingToken by remember { mutableStateOf(false) }
    var dragPosInRoot by remember { mutableStateOf(Offset.Zero) }
    var hoveredCardId by remember { mutableStateOf<Int?>(null) }

    fun findHitCardId(posInRoot: Offset): Int? {
        // Prefer topmost z-order hit if overlapping (higher card id or latest vertical hit)
        var bestId: Int? = null
        var bestTop = Float.NEGATIVE_INFINITY
        cardBoundsMap.forEach { (id, rect) ->
            if (rect.contains(posInRoot) && rect.top >= bestTop) {
                bestTop = rect.top
                bestId = id
            }
        }
        return bestId
    }

    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(92f)
            .background(Color.Black.copy(alpha = 0.78f))
            .onGloballyPositioned { coords ->
                rootOriginInWindow = coords.positionInRoot()
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar: Title + Cost + Cancel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (totem != null) "图腾印刻 · 选择目标牌" else "镀层附着 · 选择目标牌",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "拖动徽章到任意牌上，或直接点选目标牌永久附着",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.76f)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B).copy(alpha = 0.22f))
                            .border(1.dp, Color(0xFFFACC15).copy(alpha = 0.65f), CircleShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SolitaireCoinIcon(size = 13.dp)
                        Text("${offer.cost}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFFFEF08A))
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text("取消", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Draggable Totem / Coating card dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 60.dp)
                        .onGloballyPositioned { coords ->
                            val p = coords.positionInRoot()
                            tokenOriginInRoot = Offset(p.x + coords.size.width * 0.5f, p.y + coords.size.height * 0.5f)
                        }
                        .pointerInput(offer.id) {
                            detectDragGestures(
                                onDragStart = { localOffset ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    isDraggingToken = true
                                    dragPosInRoot = Offset(
                                        tokenOriginInRoot.x - size.width * 0.5f + localOffset.x,
                                        tokenOriginInRoot.y - size.height * 0.5f + localOffset.y
                                    )
                                    hoveredCardId = findHitCardId(dragPosInRoot)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragPosInRoot = Offset(dragPosInRoot.x + dragAmount.x, dragPosInRoot.y + dragAmount.y)
                                    val nextHit = findHitCardId(dragPosInRoot)
                                    if (nextHit != hoveredCardId && nextHit != null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    hoveredCardId = nextHit
                                },
                                onDragEnd = {
                                    val targetId = hoveredCardId
                                    isDraggingToken = false
                                    hoveredCardId = null
                                    if (targetId != null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onAttach(targetId)
                                    }
                                },
                                onDragCancel = {
                                    isDraggingToken = false
                                    hoveredCardId = null
                                }
                            )
                        }
                        .shadow(4.dp, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isDraggingToken) Color.White.copy(alpha = 0.25f) else Color.White)
                        .border(1.5.dp, SolitaireGlowYellow, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (totem != null) {
                        Canvas(modifier = Modifier.size(30.dp)) {
                            drawTotemBadgeGlyph(totem, size.width * 0.5f, size.height * 0.5f, size.minDimension * 0.46f)
                        }
                    } else if (coating != null) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCardCoatingOverlay(coating)
                        }
                        Text(
                            text = coating.badge,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = item.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireGlowYellow
                    )
                    Text(
                        text = item.desc,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }

            // Scrollable Deck Cards stack browser
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                SolitaireDeckStackBrowser(
                    run = run,
                    cards = deckCards,
                    highlightTargetCardId = hoveredCardId,
                    onCardBoundsChanged = { id, rect -> cardBoundsMap[id] = rect },
                    onCardClick = { card ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAttach(card.id)
                    }
                )
            }
        }

        // Floating dragged Totem / Coating badge
        if (isDraggingToken) {
            val localX = (dragPosInRoot.x - rootOriginInWindow.x).roundToInt()
            val localY = (dragPosInRoot.y - rootOriginInWindow.y).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(localX - 28.dp.roundToPx(), localY - 34.dp.roundToPx()) }
                    .size(56.dp)
                    .shadow(12.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, SolitaireGlowYellow, CircleShape)
                    .zIndex(99f),
                contentAlignment = Alignment.Center
            ) {
                if (totem != null) {
                    Canvas(modifier = Modifier.size(38.dp)) {
                        drawTotemBadgeGlyph(totem, size.width * 0.5f, size.height * 0.5f, size.minDimension * 0.46f)
                    }
                } else if (coating != null) {
                    Text(
                        text = coating.badge,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                }
            }
        }
    }
}


@Composable
private fun SolitaireShopTopRow(
    run: SolitaireRoguelikeEngine.RunState,
    cardBackColor: Color,
    reduceMotion: Boolean,
    perkDockBounce: Float,
    draggingOwnedPerk: SolitaireRoguelikeEngine.PerkId?,
    draggingOwnedPerkIndex: Int?,
    latestDropZoneTopY: Float,
    onDockPositioned: (Offset) -> Unit,
    onOpenDeckViewer: () -> Unit,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onDragStart: (Int, SolitaireRoguelikeEngine.PerkId, Offset) -> Unit,
    onDragDelta: (Float, Float) -> Unit,
    onDragEnd: (Boolean, SolitaireRoguelikeEngine.PerkId?) -> Unit,
    onDragCancel: () -> Unit
) {
    val latestOnDragEnd by rememberUpdatedState(onDragEnd)
    val latestDropY by rememberUpdatedState(latestDropZoneTopY)
    val overlapSpacing = if (run.perks.size >= 6) (-8).dp else if (run.perks.size >= 4) (-2).dp else 5.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                onDockPositioned(
                    Offset(
                        pos.x + coords.size.width * 0.55f,
                        pos.y + coords.size.height * 0.5f
                    )
                )
            }
            .graphicsLayer {
                scaleX = perkDockBounce
                scaleY = perkDockBounce
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Far-left Deck Card Back (tap to open Deck Cards viewer)
        Box(
            modifier = Modifier
                .clickable(onClick = onOpenDeckViewer),
            contentAlignment = Alignment.Center
        ) {
            SolitaireBlueCardBack(
                modifier = Modifier.size(width = 40.dp, height = 56.dp),
                cornerRadius = 6.dp,
                stackLayers = 3,
                badgeCount = run.masterDeck.size,
                backColor = cardBackColor
            )
        }

        // Owned Perks strip (drag down to sell, tap to inspect)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (run.perks.isEmpty()) {
                Text(
                    text = "暂无技能卡 · 点按或拖至虚线框购买",
                    fontSize = 10.5.sp,
                    color = Color.White.copy(alpha = 0.62f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(overlapSpacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    run.perks.forEachIndexed { idx, perk ->
                        var perkCenterInRoot by remember(idx, perk) { mutableStateOf(Offset.Zero) }
                        var curDragY by remember(idx, perk) { mutableStateOf(0f) }
                        SolitairePerkArtCard(
                            perk = perk,
                            unlocked = true,
                            showLabel = false,
                            reduceMotion = reduceMotion,
                            modifier = Modifier
                                .width(44.dp)
                                .height(60.dp)
                                .graphicsLayer {
                                    alpha = if (draggingOwnedPerkIndex == idx && draggingOwnedPerk == perk) 0.25f else 1f
                                }
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    perkCenterInRoot = Offset(
                                        pos.x + coords.size.width / 2f,
                                        pos.y + coords.size.height / 2f
                                    )
                                }
                                .pointerInput(idx, perk) {
                                    detectVerticalDragGestures(
                                        onDragStart = { _ ->
                                            curDragY = perkCenterInRoot.y
                                            onDragStart(idx, perk, perkCenterInRoot)
                                        },
                                        onVerticalDrag = { change, dragAmountY ->
                                            change.consume()
                                            val dx = change.position.x - change.previousPosition.x
                                            curDragY += dragAmountY
                                            onDragDelta(dx, dragAmountY)
                                        },
                                        onDragEnd = {
                                            val shouldSell = curDragY >= latestDropY - 28.dp.toPx()
                                            latestOnDragEnd(shouldSell, perk)
                                        },
                                        onDragCancel = { onDragCancel() }
                                    )
                                }
                                .clickable { onInspectPerk(perk) }
                        )
                    }
                }
            }
        }

        SolitairePerkCapacityPill(
            current = run.perks.size,
            max = run.maxPerkSlots,
            fontSize = 10.5.sp
        )
    }
}

@Composable
private fun SolitaireShopDropZone(
    run: SolitaireRoguelikeEngine.RunState,
    themeAccentBase: Color,
    draggingOffer: SolitaireRoguelikeEngine.ShopOffer?,
    draggingSpecialCell: ShopGridCell?,
    draggingOwnedPerk: SolitaireRoguelikeEngine.PerkId?,
    slotsFull: Boolean,
    isHoveringDropZone: Boolean,
    onTopYChanged: (Float) -> Unit
) {
    val isDragging = draggingOffer != null || draggingSpecialCell != null || draggingOwnedPerk != null
    val isSellMode = draggingOwnedPerk != null
    val sellRefund = draggingOwnedPerk?.let { (it.cost / 2).coerceAtLeast(2) } ?: 0
    val blockedByExtraSlot = draggingOwnedPerk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT &&
        run.perks.size > (run.maxPerkSlots - 1).coerceAtLeast(1)
    val blockedByExtraHold = draggingOwnedPerk == SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL &&
        run.holdCards.size > (run.maxHoldSlots - 1).coerceAtLeast(0)
    val specialCost = when (draggingSpecialCell) {
        is ShopGridCell.BoosterPack -> draggingSpecialCell.cost
        is ShopGridCell.PointCard -> draggingSpecialCell.offer.cost
        is ShopGridCell.Duplicator -> draggingSpecialCell.cost
        else -> 0
    }
    val activeBuyCost = draggingOffer?.cost ?: specialCost
    val alreadyOwned = draggingOffer?.perk != null && draggingOffer.perk in run.allPerks
    val blockedBySlot = (draggingOffer != null && draggingOffer.perk != null && slotsFull && !SolitaireRoguelikeEngine.isPowerCard(draggingOffer.perk)) ||
        (draggingSpecialCell is ShopGridCell.BoosterPack && draggingSpecialCell.packType == SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK &&
            slotsFull && SolitaireRoguelikeEngine.PerkId.entries.none { SolitaireRoguelikeEngine.isPowerCard(it) && it !in run.allPerks })
    val blockedNoPerksForDup = draggingSpecialCell is ShopGridCell.Duplicator && run.perks.isEmpty()
    val insufficientCoin = (draggingOffer != null || draggingSpecialCell != null) && run.coins < activeBuyCost
    val canExecute = if (isSellMode) (!blockedByExtraSlot && !blockedByExtraHold) else (!alreadyOwned && !blockedBySlot && !blockedNoPerksForDup && !insufficientCoin)

    val idleDashColor = remember(themeAccentBase) {
        lerp(themeAccentBase, Color.Black, 0.52f).copy(alpha = 0.85f)
    }
    val idleSurfaceColor = remember(themeAccentBase) {
        lerp(themeAccentBase, Color.Black, 0.24f).copy(alpha = 0.42f)
    }
    val zoneAccent = when {
        !isDragging -> idleDashColor
        !canExecute -> Color(0xFFFB7185)
        isSellMode -> SolitaireGlowYellow
        else -> Color(0xFF34D399)
    }
    val zoneSurface = when {
        !isDragging -> idleSurfaceColor
        !canExecute -> Color(0xFF3B1220).copy(alpha = 0.88f)
        isSellMode -> if (isHoveringDropZone) Color(0xFF4A370E).copy(alpha = 0.94f) else Color(0xFF2E240B).copy(alpha = 0.84f)
        else -> if (isHoveringDropZone) Color(0xFF0C4634).copy(alpha = 0.94f) else Color(0xFF0A2E23).copy(alpha = 0.84f)
    }
    val zoneText = when {
        !isDragging -> "拖到此处购买或出售"
        blockedByExtraSlot -> "请先腾出槽位后再出售扩容腰包"
        blockedByExtraHold -> "请先取出暂存格中的牌后再出售"
        isSellMode -> if (isHoveringDropZone) "松手立即出售 · +$sellRefund 金币" else "拖入此处出售 · +$sellRefund 金币"
        alreadyOwned -> "已拥有该技能卡"
        blockedBySlot -> "技能卡槽已满（${run.perks.size}/${run.maxPerkSlots}）"
        blockedNoPerksForDup -> "需先拥有技能卡才能使用复制券"
        insufficientCoin -> "金币不足（需 $activeBuyCost 金币）"
        else -> if (isHoveringDropZone) "松手立即购买 · -$activeBuyCost 金币" else "拖入此处购买 · -$activeBuyCost 金币"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isDragging) 60.dp else 52.dp)
            .onGloballyPositioned { coords ->
                onTopYChanged(coords.positionInRoot().y)
            }
            .clip(RoundedCornerShape(14.dp))
            .background(zoneSurface),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = zoneAccent.copy(alpha = if (isDragging && isHoveringDropZone) 1f else if (isDragging) 0.92f else 0.78f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(
                    width = if (isDragging && isHoveringDropZone) 2.6.dp.toPx() else 1.8.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
                )
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 18.dp, height = 20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (!isDragging) Color.White.copy(alpha = 0.28f)
                        else zoneAccent.copy(alpha = 0.26f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "↓",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (!isDragging) Color.White.copy(alpha = 0.82f) else zoneAccent
                )
            }
            Text(
                text = zoneText,
                fontSize = if (isDragging) 13.sp else 11.sp,
                fontWeight = if (isDragging) FontWeight.Black else FontWeight.SemiBold,
                color = if (!isDragging) Color.White.copy(alpha = 0.68f) else if (isHoveringDropZone && canExecute) Color.White else zoneAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SolitaireShopBottomHandPreview(
    run: SolitaireRoguelikeEngine.RunState
) {
    val switcherSet = setOf(
        SolitaireRoguelikeEngine.PowerItemType.RANK_UP,
        SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP,
        SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN
    )
    val heldHandItems = run.items.entries.filter { it.value > 0 && it.key !in switcherSet }
    val switchers = listOf(
        SolitaireRoguelikeEngine.PowerItemType.RANK_UP,
        SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP,
        SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN
    )
    val cardShape = RoundedCornerShape(6.dp)
    val tabShape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 5.dp, bottomEnd = 5.dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Left: Held active cards & totems (top-aligned with right Switchers)
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (heldHandItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 46.dp)
                        .clip(cardShape)
                        .background(Color.Black.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("—", fontSize = 12.sp, color = Color.White.copy(alpha = 0.24f))
                }
            } else {
                heldHandItems.forEach { (item, count) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 46.dp)
                                .shadow(2.dp, cardShape)
                                .clip(cardShape)
                                .background(Color.White)
                                .border(0.7.dp, Color.Black.copy(alpha = 0.08f), cardShape)
                        ) {
                            SolitaireActiveCardFaceCanvas(
                                item = item,
                                enabled = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .height(16.dp)
                                .clip(tabShape)
                                .background(Color.Black.copy(alpha = 0.30f))
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "×$count",
                                fontSize = 9.5.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right: 3 Switcher mini-decks mirroring gameplay table bottom-right
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Top
        ) {
            switchers.forEach { action ->
                val freeStock = run.items[action] ?: 0
                val hasFreeCard = freeStock > 0
                val coinCost = SolitaireRoguelikeEngine.switcherCoinCost(run, action)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Box(
                        modifier = Modifier.size(width = 36.dp, height = 46.dp)
                    ) {
                        if (hasFreeCard) {
                            if (freeStock > 1) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .offset(y = 2.dp)
                                        .clip(cardShape)
                                        .background(Color(0xFFE2E8F0))
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .shadow(2.dp, cardShape)
                                    .clip(cardShape)
                                    .background(Color.White)
                                    .border(0.7.dp, Color.Black.copy(alpha = 0.08f), cardShape)
                            ) {
                                SolitaireActiveCardFaceCanvas(
                                    item = action,
                                    enabled = true,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(cardShape)
                                    .background(Color.Black.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center
                            ) {
                                // Match gameplay table empty switcher slot: uniform subtle white debossed icon
                                Canvas(modifier = Modifier.size(22.dp, 30.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val debossed = Color.White.copy(alpha = 0.15f)
                                    when (action) {
                                        SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> {
                                            val top = Path().apply {
                                                moveTo(w * 0.10f, h * 0.44f)
                                                lineTo(w * 0.50f, h * 0.08f)
                                                lineTo(w * 0.90f, h * 0.44f)
                                                lineTo(w * 0.90f, h * 0.60f)
                                                lineTo(w * 0.50f, h * 0.25f)
                                                lineTo(w * 0.10f, h * 0.60f)
                                                close()
                                            }
                                            val bot = Path().apply {
                                                moveTo(w * 0.10f, h * 0.76f)
                                                lineTo(w * 0.50f, h * 0.40f)
                                                lineTo(w * 0.90f, h * 0.76f)
                                                lineTo(w * 0.90f, h * 0.92f)
                                                lineTo(w * 0.50f, h * 0.57f)
                                                lineTo(w * 0.10f, h * 0.92f)
                                                close()
                                            }
                                            drawPath(top, debossed)
                                            drawPath(bot, debossed)
                                        }
                                        SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> {
                                            val redHalf = Path().apply {
                                                moveTo(w * 0.14f, h * 0.10f)
                                                lineTo(w * 0.86f, h * 0.10f)
                                                lineTo(w * 0.14f, h * 0.64f)
                                                close()
                                            }
                                            val blackHalf = Path().apply {
                                                moveTo(w * 0.86f, h * 0.36f)
                                                lineTo(w * 0.86f, h * 0.90f)
                                                lineTo(w * 0.14f, h * 0.90f)
                                                close()
                                            }
                                            drawPath(redHalf, debossed)
                                            drawPath(blackHalf, debossed)
                                        }
                                        SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> {
                                            val top = Path().apply {
                                                moveTo(w * 0.10f, h * 0.24f)
                                                lineTo(w * 0.50f, h * 0.60f)
                                                lineTo(w * 0.90f, h * 0.24f)
                                                lineTo(w * 0.90f, h * 0.08f)
                                                lineTo(w * 0.50f, h * 0.43f)
                                                lineTo(w * 0.10f, h * 0.08f)
                                                close()
                                            }
                                            val bot = Path().apply {
                                                moveTo(w * 0.10f, h * 0.56f)
                                                lineTo(w * 0.50f, h * 0.92f)
                                                lineTo(w * 0.90f, h * 0.56f)
                                                lineTo(w * 0.90f, h * 0.40f)
                                                lineTo(w * 0.50f, h * 0.75f)
                                                lineTo(w * 0.10f, h * 0.40f)
                                                close()
                                            }
                                            drawPath(top, debossed)
                                            drawPath(bot, debossed)
                                        }
                                        else -> Unit
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .height(16.dp)
                            .clip(tabShape)
                            .background(Color.Black.copy(alpha = if (hasFreeCard) 0.36f else 0.28f))
                            .padding(horizontal = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (hasFreeCard) {
                            Box(
                                modifier = Modifier
                                    .size(4.5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80))
                            )
                            Text(
                                text = "免$freeStock",
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF86EFAC)
                            )
                        } else {
                            SolitaireCoinIcon(size = 9.5.dp)
                            Text(
                                text = "$coinCost",
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SolitaireShopBottomSystemBar(
    run: SolitaireRoguelikeEngine.RunState,
    coinPulse: Float,
    onBackToLobby: () -> Unit,
    onReroll: () -> Unit,
    onSkipStage: () -> Unit,
    onNextStage: () -> Unit
) {
    val nextStage = run.stage + 1
    val nextIsBoss = nextStage % 3 == 0
    val canReroll = run.coins >= run.rerollCost

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Frameless solitaire(ish) gold coin counter (matches gameplay table bottom-left)
        Row(
            modifier = Modifier.graphicsLayer {
                scaleX = coinPulse
                scaleY = coinPulse
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SolitaireCoinIcon(size = 24.dp)
            Text(
                text = "${run.coins}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFDE047)
            )
        }

        // Right: Reroll pill + optional +4 skip + Wide ▶ Next Stage pill
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(if (canReroll) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.22f))
                    .border(1.2.dp, Color.White.copy(alpha = if (canReroll) 0.58f else 0.22f), CircleShape)
                    .clickable(enabled = canReroll, onClick = onReroll)
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "刷新",
                    tint = if (canReroll) Color.White else Color.White.copy(alpha = 0.40f),
                    modifier = Modifier.size(17.dp)
                )
                SolitaireCoinIcon(size = 14.dp, alpha = if (canReroll) 1f else 0.40f)
                Text(
                    text = "${run.rerollCost}",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (canReroll) Color(0xFFFDE047) else Color.White.copy(alpha = 0.40f)
                )
            }

            if (!nextIsBoss) {
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF065F46).copy(alpha = 0.82f))
                        .border(1.2.dp, Color(0xFF34D399).copy(alpha = 0.72f), CircleShape)
                        .clickable(onClick = onSkipStage)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "跳过+${SolitaireRoguelikeEngine.skipStageRewardCoins(run.stage)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFA7F3D0)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .height(42.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(if (nextIsBoss) Color(0xFF991B1B) else Color(0xFF1F2422))
                    .border(1.6.dp, if (nextIsBoss) Color(0xFFFCA5A5) else SolitaireGlowYellow, CircleShape)
                    .clickable(onClick = onNextStage)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (nextIsBoss) "♛ 第${nextStage}关" else "第${nextStage}关",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "下一关",
                    tint = if (nextIsBoss) Color(0xFFFDE047) else SolitaireGlowYellow,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}


private sealed interface ShopGridCell {
    data class Offer(val index: Int, val offer: SolitaireRoguelikeEngine.ShopOffer) : ShopGridCell
    data class BoosterPack(val packType: SolitaireRoguelikeEngine.BoosterPackType, val cost: Int) : ShopGridCell
    data class PointCard(val offer: SolitaireRoguelikeEngine.PointCardOffer) : ShopGridCell
    data class Duplicator(val cost: Int, val used: Boolean) : ShopGridCell
}

/**
 * Flush bottom price tongue directly attached to the card foot (solitaire(ish) signature),
 * colored dynamically from the active tabletop theme rather than a fixed blue.
 */
@Composable
private fun SolitaireShopPriceTongue(
    cost: Int,
    tongueColor: Color,
    affordable: Boolean,
    blockedLabel: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(0.70f)
            .height(22.dp)
            .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(
                if (blockedLabel != null) Color(0xFF7F1D1D).copy(alpha = 0.90f)
                else tongueColor
            )
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (blockedLabel != null) {
            Text(
                text = blockedLabel,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFECACA),
                maxLines = 1
            )
        } else {
            SolitaireCoinIcon(
                size = 14.dp,
                alpha = if (affordable) 1f else 0.45f
            )
            Text(
                text = "$cost",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = if (affordable) Color.White else Color.White.copy(alpha = 0.48f),
                maxLines = 1
            )
        }
    }
}

/**
 * Recessed T-silhouette empty slot shown when a shop offer/ticket has been purchased,
 * inheriting a theme-darkened tint so it blends naturally with any tabletop theme.
 */
@Composable
private fun SolitaireShopSoldOutSlot(
    silhouetteColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(silhouetteColor)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.70f)
                .height(22.dp)
                .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(silhouetteColor)
        )
    }
}

/**
 * Pure-art vertical Booster Pack card matching solitaire(ish) rainbow star pack / emerald pack.
 */
@Composable
internal fun SolitaireBoosterPackArtCard(
    isPerkPack: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(5.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(if (isPerkPack) Color(0xFFF8FAFC) else Color(0xFF065F46))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (isPerkPack) {
                // Rainbow horizontal bands across middle of white pack box
                val bands = listOf(
                    Color(0xFF38BDF8),
                    Color(0xFF4ADE80),
                    Color(0xFFFACC15),
                    Color(0xFFEF4444),
                    Color(0xFFF472B6)
                )
                val bandTop = h * 0.24f
                val bandH = (h * 0.56f) / bands.size
                bands.forEachIndexed { i, c ->
                    drawRect(
                        color = c,
                        topLeft = Offset(0f, bandTop + i * bandH),
                        size = androidx.compose.ui.geometry.Size(w, bandH + 1f)
                    )
                }
                // Top thumb notch
                drawCircle(
                    color = Color(0xFFE2E8F0),
                    radius = w * 0.14f,
                    center = Offset(w * 0.5f, 0f)
                )
                // Centered bold white 5-point star
                val cx = w * 0.5f
                val cy = h * 0.52f
                val outerR = w * 0.27f
                val innerR = outerR * 0.44f
                val starPath = Path()
                for (i in 0 until 10) {
                    val angle = Math.toRadians(-90.0 + i * 36.0)
                    val r = if (i % 2 == 0) outerR else innerR
                    val px = cx + (r * kotlin.math.cos(angle)).toFloat()
                    val py = cy + (r * kotlin.math.sin(angle)).toFloat()
                    if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                }
                starPath.close()
                drawPath(starPath, Color.White)
            } else {
                // Emerald / teal item booster pack with diagonal sheen and bright diamond emblem
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0D9488), Color(0xFF065F46), Color(0xFF064E3B))
                    )
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = w * 0.14f,
                    center = Offset(w * 0.5f, 0f)
                )
                val cx = w * 0.5f
                val cy = h * 0.50f
                val rx = w * 0.24f
                val ry = h * 0.22f
                val diamond = Path().apply {
                    moveTo(cx, cy - ry)
                    lineTo(cx + rx, cy)
                    lineTo(cx, cy + ry)
                    lineTo(cx - rx, cy)
                    close()
                }
                drawPath(diamond, Color(0xFF6EE7B7))
                drawPath(diamond, Color.White, style = Stroke(width = 2.dp.toPx()))
            }
        }
        Text(
            text = if (isPerkPack) "技能包" else "道具包",
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Black,
            color = if (isPerkPack) Color(0xFF1E293B) else Color(0xFFECFDF5),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
        )
    }
}

/**
 * Pure-art vertical Point Card / Duplicator Ticket card matching solitaire(ish) shop items.
 */
@Composable
private fun SolitaireSpecialTicketArtCard(
    title: String,
    badge: String,
    isTicket: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(5.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(if (isTicket) Color(0xFFFDE68A) else Color(0xFF1D4ED8))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (isTicket) {
                // Warm gold perforated ticket stub
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))
                    )
                )
                drawLine(
                    color = Color(0xFFB45309).copy(alpha = 0.45f),
                    start = Offset(w * 0.12f, h * 0.72f),
                    end = Offset(w * 0.88f, h * 0.72f),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
                )
            } else {
                // Cobalt blue upward point-boost card
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF2563EB), Color(0xFF1E3A8A))
                    )
                )
                val cx = w * 0.5f
                val cy = h * 0.44f
                val arrow = Path().apply {
                    moveTo(cx, cy - h * 0.20f)
                    lineTo(cx + w * 0.22f, cy + h * 0.04f)
                    lineTo(cx + w * 0.09f, cy + h * 0.04f)
                    lineTo(cx + w * 0.09f, cy + h * 0.20f)
                    lineTo(cx - w * 0.09f, cy + h * 0.20f)
                    lineTo(cx - w * 0.09f, cy + h * 0.04f)
                    lineTo(cx - w * 0.22f, cy + h * 0.04f)
                    close()
                }
                drawPath(arrow, Color(0xFF93C5FD))
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = badge,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = if (isTicket) Color(0xFF92400E) else Color.White
            )
            Text(
                text = title,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isTicket) Color(0xFF78350F) else Color(0xFFDBEAFE),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Highlights key gameplay mechanics and numeric bonuses in card descriptions
 * (inspired by solitaire(ish) green/gold keyword emphasis in the card inspect overlay).
 */
internal fun buildHighlightedCardDesc(desc: String): AnnotatedString {
    val greenKeywords = listOf(
        "虚拟牌", "百搭牌", "回响", "金边", "幸运", "玻璃", "铁盾", "魔术", "复制", "刷新", "谜题",
        "锻造", "电击", "全息", "箔金", "蜕变", "图腾", "最短牌列", "最长牌列", "空列", "牌列",
        "重触发", "再次触发", "双倍", "永久", "突破槽位上限", "改牌卡", "切换器", "国王", "王冠祝福", "王冠"
    )
    val regex = Regex(
        "(" + greenKeywords.joinToString("|") { Regex.escape(it) } + "|[+×xX]\\d+(?:\\.\\d+)?%?)"
    )
    return buildAnnotatedString {
        var lastIdx = 0
        regex.findAll(desc).forEach { match ->
            if (match.range.first > lastIdx) {
                append(desc.substring(lastIdx, match.range.first))
            }
            val token = match.value
            val isNumericBonus = token.startsWith("+") || token.startsWith("×") || token.startsWith("x") || token.startsWith("X")
            pushStyle(
                SpanStyle(
                    color = if (isNumericBonus) Color(0xFFFDE047) else Color(0xFF4ADE80),
                    fontWeight = FontWeight.ExtraBold
                )
            )
            append(token)
            pop()
            lastIdx = match.range.last + 1
        }
        if (lastIdx < desc.length) {
            append(desc.substring(lastIdx))
        }
    }
}


@Composable
private fun SolitaireShopSpecialInspectOverlay(
    cell: ShopGridCell,
    reduceMotion: Boolean,
    onDismiss: () -> Unit
) {
    val enterScale = remember(cell) { Animatable(if (reduceMotion) 1f else 0.86f) }
    LaunchedEffect(cell, reduceMotion) {
        if (reduceMotion) enterScale.snapTo(1f)
        else enterScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
    }
    val (ribbonText, ribbonColor, title, categoryLabel, desc) = when (cell) {
        is ShopGridCell.BoosterPack -> {
            val isPerk = cell.packType == SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK
            listOf(
                if (isPerk) "✦ 盲盒卡包" else "◆ 盲盒卡包",
                if (isPerk) Color(0xFF7C3AED) else Color(0xFF0D9488),
                cell.packType.title,
                "盲盒卡包",
                if (isPerk) "从 3 张随机技能卡中任选 1 张收入槽位（也可跳过退回 +${cell.packType.skipRefund} 金币）。"
                else "从 3 张随机图腾或主动道具卡中任选 1 张（也可跳过退回 +${cell.packType.skipRefund} 金币）。"
            )
        }
        is ShopGridCell.PointCard -> listOf(
            "▲ 点数强化",
            Color(0xFF2563EB),
            cell.offer.title,
            "永久强化",
            cell.offer.desc
        )
        is ShopGridCell.Duplicator -> listOf(
            "×2 特权券",
            Color(0xFFD97706),
            "特权复制券",
            "稀有券",
            "随机复制 1 张已装备技能卡并突破槽位上限（每轮商店限购 1 次）。"
        )
        is ShopGridCell.Offer -> return
    }
    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(95f)
            .background(Color(0xEE14161D))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-38).dp, y = 24.dp)
                .graphicsLayer { rotationZ = -45f }
                .width(148.dp)
                .background(ribbonColor as Color)
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ribbonText as String,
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
                    scaleX = enterScale.value
                    scaleY = enterScale.value
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 196.dp, height = 274.dp)
                    .shadow(24.dp, RoundedCornerShape(16.dp))
            ) {
                when (cell) {
                    is ShopGridCell.BoosterPack -> SolitaireBoosterPackArtCard(
                        isPerkPack = cell.packType == SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK,
                        modifier = Modifier.fillMaxSize()
                    )
                    is ShopGridCell.PointCard -> SolitaireSpecialTicketArtCard(
                        title = cell.offer.title,
                        badge = "+分",
                        isTicket = false,
                        modifier = Modifier.fillMaxSize()
                    )
                    is ShopGridCell.Duplicator -> SolitaireSpecialTicketArtCard(
                        title = "复制券",
                        badge = "×2",
                        isTicket = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    is ShopGridCell.Offer -> Unit
                }
            }
            Text(
                text = title as String,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ribbonColor as Color)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = categoryLabel as String,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
            Text(
                text = buildHighlightedCardDesc(desc as String),
                fontSize = 14.5.sp,
                lineHeight = 22.sp,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(top = 12.dp, bottom = 36.dp)
                .height(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                .clickable(onClick = onDismiss)
                .padding(horizontal = 36.dp),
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

internal fun crownBlessingVisuals(
    blessing: SolitaireRoguelikeEngine.CrownBlessing
): Triple<Color, Color, Color> = when (blessing) {
    SolitaireRoguelikeEngine.CrownBlessing.EXTRA_HOLD ->
        Triple(Color(0xFF38BDF8), Color(0xFF0369A1), Color(0xFF0C4A6E))
    SolitaireRoguelikeEngine.CrownBlessing.ROYAL_POCKET ->
        Triple(Color(0xFF34D399), Color(0xFF047857), Color(0xFF064E3B))
    SolitaireRoguelikeEngine.CrownBlessing.EXTRA_DROP ->
        Triple(Color(0xFF60A5FA), Color(0xFF1D4ED8), Color(0xFF1E3A8A))
    SolitaireRoguelikeEngine.CrownBlessing.EXTRA_HAND ->
        Triple(Color(0xFFC084FC), Color(0xFF7E22CE), Color(0xFF4C1D95))
    SolitaireRoguelikeEngine.CrownBlessing.ROYAL_STIPEND ->
        Triple(SolitaireGlowYellow, Color(0xFFB45309), Color(0xFF78350F))
    SolitaireRoguelikeEngine.CrownBlessing.THRIFT_SHOP ->
        Triple(Color(0xFFFB923C), Color(0xFFC2410C), Color(0xFF7C2D12))
    SolitaireRoguelikeEngine.CrownBlessing.CROWN_FORGE ->
        Triple(Color(0xFFF472B6), Color(0xFFBE185D), Color(0xFF701A75))
}

@Composable
internal fun SolitaireCrownBlessingGlyph(
    blessing: SolitaireRoguelikeEngine.CrownBlessing,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.49f
        val u = minOf(w, h)

        // 1. Soft frameless radial spotlight behind the main emblem
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.40f), Color.Transparent),
                center = Offset(cx, cy),
                radius = u * 0.64f
            ),
            radius = u * 0.64f,
            center = Offset(cx, cy)
        )

        // 2. Subtle diagonal satin sheen band
        val sheen = Path().apply {
            moveTo(0f, h * 0.18f)
            lineTo(w * 0.48f, 0f)
            lineTo(w * 0.82f, 0f)
            lineTo(0f, h * 0.44f)
            close()
        }
        drawPath(sheen, Color.White.copy(alpha = 0.11f))

        // 3. Delicate royal diamond lattice pips in upper-left & lower-right
        val pipR = u * 0.042f
        listOf(
            Offset(w * 0.16f, h * 0.14f),
            Offset(w * 0.84f, h * 0.14f),
            Offset(w * 0.16f, h * 0.86f),
            Offset(w * 0.84f, h * 0.86f)
        ).forEach { p ->
            val diamond = Path().apply {
                moveTo(p.x, p.y - pipR)
                lineTo(p.x + pipR, p.y)
                lineTo(p.x, p.y + pipR)
                lineTo(p.x - pipR, p.y)
                close()
            }
            drawPath(diamond, SolitaireGlowYellow.copy(alpha = 0.36f))
        }

        // 4. Subtle bottom royal gold glow band & top specular lift (borderless depth)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, SolitaireGlowYellow.copy(alpha = 0.14f)),
                startY = h * 0.72f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.72f),
            size = androidx.compose.ui.geometry.Size(w, h * 0.28f)
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                startY = 0f,
                endY = h * 0.07f
            ),
            topLeft = Offset.Zero,
            size = androidx.compose.ui.geometry.Size(w, h * 0.07f)
        )

        val r = u * 0.30f
        val sw = (u * 0.056f).coerceAtLeast(2.dp.toPx())
        val shadowCol = Color.Black.copy(alpha = 0.22f)
        when (blessing) {
            SolitaireRoguelikeEngine.CrownBlessing.ROYAL_POCKET -> {
                // Fanned perk cards + crisp shadow + bold emerald plus
                drawRoundRect(
                    color = accent.copy(alpha = 0.38f),
                    topLeft = Offset(cx - r * 0.96f, cy - r * 0.70f),
                    size = androidx.compose.ui.geometry.Size(r * 1.32f, r * 1.66f),
                    cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
                )
                drawRoundRect(
                    color = shadowCol,
                    topLeft = Offset(cx - r * 0.46f, cy - r * 0.78f),
                    size = androidx.compose.ui.geometry.Size(r * 1.38f, r * 1.72f),
                    cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.97f),
                    topLeft = Offset(cx - r * 0.52f, cy - r * 0.88f),
                    size = androidx.compose.ui.geometry.Size(r * 1.38f, r * 1.72f),
                    cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
                )
                drawLine(
                    color = Color(0xFF047857),
                    start = Offset(cx + r * 0.17f, cy - r * 0.38f),
                    end = Offset(cx + r * 0.17f, cy + r * 0.34f),
                    strokeWidth = sw * 1.30f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF047857),
                    start = Offset(cx - r * 0.19f, cy - r * 0.02f),
                    end = Offset(cx + r * 0.53f, cy - r * 0.02f),
                    strokeWidth = sw * 1.30f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
            SolitaireRoguelikeEngine.CrownBlessing.EXTRA_HOLD -> {
                // Golden reserve diamond tray holding a bright radiant gem
                val tray = Path().apply {
                    moveTo(cx, cy - r * 1.06f)
                    lineTo(cx + r * 1.04f, cy)
                    lineTo(cx, cy + r * 1.06f)
                    lineTo(cx - r * 1.04f, cy)
                    close()
                }
                drawPath(tray, accent.copy(alpha = 0.36f))
                val innerShadow = Path().apply {
                    moveTo(cx, cy - r * 0.56f)
                    lineTo(cx + r * 0.64f, cy + r * 0.08f)
                    lineTo(cx, cy + r * 0.72f)
                    lineTo(cx - r * 0.64f, cy + r * 0.08f)
                    close()
                }
                drawPath(innerShadow, shadowCol)
                val inner = Path().apply {
                    moveTo(cx, cy - r * 0.66f)
                    lineTo(cx + r * 0.64f, cy)
                    lineTo(cx, cy + r * 0.66f)
                    lineTo(cx - r * 0.64f, cy)
                    close()
                }
                drawPath(inner, Color.White.copy(alpha = 0.97f))
                drawCircle(SolitaireGlowYellow, radius = r * 0.25f, center = Offset(cx, cy))
                drawCircle(Color(0xFFFFFBEB), radius = r * 0.10f, center = Offset(cx - r * 0.07f, cy - r * 0.07f))
            }
            SolitaireRoguelikeEngine.CrownBlessing.EXTRA_DROP -> {
                // Clearly staggered deck cards with drop shadow and crisp downward flip chevron
                drawRoundRect(
                    color = accent.copy(alpha = 0.44f),
                    topLeft = Offset(cx - r * 0.94f, cy - r * 0.96f),
                    size = androidx.compose.ui.geometry.Size(r * 1.24f, r * 0.98f),
                    cornerRadius = CornerRadius(r * 0.20f, r * 0.20f)
                )
                drawRoundRect(
                    color = shadowCol,
                    topLeft = Offset(cx - r * 0.34f, cy - r * 0.06f),
                    size = androidx.compose.ui.geometry.Size(r * 1.28f, r * 1.04f),
                    cornerRadius = CornerRadius(r * 0.20f, r * 0.20f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.97f),
                    topLeft = Offset(cx - r * 0.40f, cy - r * 0.16f),
                    size = androidx.compose.ui.geometry.Size(r * 1.28f, r * 1.04f),
                    cornerRadius = CornerRadius(r * 0.20f, r * 0.20f)
                )
                val arrow = Path().apply {
                    moveTo(cx + r * 0.24f, cy + r * 0.08f)
                    lineTo(cx + r * 0.24f, cy + r * 0.58f)
                }
                drawPath(
                    arrow,
                    Color(0xFF1D4ED8),
                    style = Stroke(width = sw * 1.22f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )
                val tip = Path().apply {
                    moveTo(cx - r * 0.02f, cy + r * 0.38f)
                    lineTo(cx + r * 0.24f, cy + r * 0.62f)
                    lineTo(cx + r * 0.50f, cy + r * 0.38f)
                }
                drawPath(
                    tip,
                    Color(0xFF1D4ED8),
                    style = Stroke(
                        width = sw * 1.22f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round
                    )
                )
            }
            SolitaireRoguelikeEngine.CrownBlessing.EXTRA_HAND -> {
                // Fanned trio of turn/hand cards + golden star spark (unmistakably +1 hand)
                drawRoundRect(
                    color = accent.copy(alpha = 0.42f),
                    topLeft = Offset(cx - r * 0.98f, cy - r * 0.62f),
                    size = androidx.compose.ui.geometry.Size(r * 1.08f, r * 1.46f),
                    cornerRadius = CornerRadius(r * 0.18f, r * 0.18f)
                )
                drawRoundRect(
                    color = shadowCol,
                    topLeft = Offset(cx - r * 0.50f, cy - r * 0.72f),
                    size = androidx.compose.ui.geometry.Size(r * 1.12f, r * 1.50f),
                    cornerRadius = CornerRadius(r * 0.18f, r * 0.18f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.80f),
                    topLeft = Offset(cx - r * 0.56f, cy - r * 0.80f),
                    size = androidx.compose.ui.geometry.Size(r * 1.12f, r * 1.50f),
                    cornerRadius = CornerRadius(r * 0.18f, r * 0.18f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.98f),
                    topLeft = Offset(cx - r * 0.16f, cy - r * 0.66f),
                    size = androidx.compose.ui.geometry.Size(r * 1.12f, r * 1.50f),
                    cornerRadius = CornerRadius(r * 0.18f, r * 0.18f)
                )
                // Bright golden "+1" mini star badge burst on front card
                val sx = cx + r * 0.40f
                val sy = cy + r * 0.08f
                val star = Path().apply {
                    moveTo(sx, sy - r * 0.40f)
                    lineTo(sx + r * 0.11f, sy - r * 0.11f)
                    lineTo(sx + r * 0.40f, sy)
                    lineTo(sx + r * 0.11f, sy + r * 0.11f)
                    lineTo(sx, sy + r * 0.40f)
                    lineTo(sx - r * 0.11f, sy + r * 0.11f)
                    lineTo(sx - r * 0.40f, sy)
                    lineTo(sx - r * 0.11f, sy - r * 0.11f)
                    close()
                }
                drawPath(star, Color(0xFF7E22CE))
                drawCircle(SolitaireGlowYellow, radius = r * 0.13f, center = Offset(sx, sy))
            }
            SolitaireRoguelikeEngine.CrownBlessing.ROYAL_STIPEND -> {
                // Layered royal gold coin stack with crisp sheen
                for (i in 2 downTo 0) {
                    val yOff = (i - 1) * r * 0.44f
                    drawOval(
                        color = shadowCol,
                        topLeft = Offset(cx - r * 0.80f, cy + yOff - r * 0.24f),
                        size = androidx.compose.ui.geometry.Size(r * 1.64f, r * 0.68f)
                    )
                    drawOval(
                        color = if (i == 0) SolitaireGlowYellow else Color(0xFFF59E0B),
                        topLeft = Offset(cx - r * 0.82f, cy + yOff - r * 0.34f),
                        size = androidx.compose.ui.geometry.Size(r * 1.64f, r * 0.68f)
                    )
                    if (i == 0) {
                        drawOval(
                            color = Color(0xFFFFFBEB).copy(alpha = 0.85f),
                            topLeft = Offset(cx - r * 0.54f, cy + yOff - r * 0.20f),
                            size = androidx.compose.ui.geometry.Size(r * 1.08f, r * 0.40f),
                            style = Stroke(width = sw * 0.65f)
                        )
                    }
                }
            }
            SolitaireRoguelikeEngine.CrownBlessing.THRIFT_SHOP -> {
                // Sleek tilted discount tag with drop shadow
                val tagShadow = Path().apply {
                    moveTo(cx - r * 0.80f, cy - r * 0.18f)
                    lineTo(cx - r * 0.10f, cy - r * 0.84f)
                    lineTo(cx + r * 0.92f, cy + r * 0.16f)
                    lineTo(cx + r * 0.16f, cy + r * 0.94f)
                    lineTo(cx - r * 0.84f, cy - r * 0.04f)
                    close()
                }
                drawPath(tagShadow, shadowCol)
                val tag = Path().apply {
                    moveTo(cx - r * 0.84f, cy - r * 0.28f)
                    lineTo(cx - r * 0.14f, cy - r * 0.94f)
                    lineTo(cx + r * 0.88f, cy + r * 0.06f)
                    lineTo(cx + r * 0.12f, cy + r * 0.84f)
                    lineTo(cx - r * 0.88f, cy - r * 0.14f)
                    close()
                }
                drawPath(tag, Color.White.copy(alpha = 0.97f))
                drawCircle(Color(0xFFC2410C), radius = r * 0.14f, center = Offset(cx - r * 0.38f, cy - r * 0.38f))
                drawLine(
                    color = accent,
                    start = Offset(cx - r * 0.06f, cy + r * 0.36f),
                    end = Offset(cx + r * 0.40f, cy - r * 0.12f),
                    strokeWidth = sw * 1.18f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                drawCircle(Color(0xFFC2410C), radius = r * 0.11f, center = Offset(cx - r * 0.08f, cy - r * 0.06f))
                drawCircle(Color(0xFFC2410C), radius = r * 0.11f, center = Offset(cx + r * 0.36f, cy + r * 0.26f))
            }
            SolitaireRoguelikeEngine.CrownBlessing.CROWN_FORGE -> {
                // Stylized royal anvil + golden forge spark (distinct from EXTRA_HOLD diamond)
                val anvilShadow = Path().apply {
                    moveTo(cx - r * 0.88f, cy + r * 0.22f)
                    lineTo(cx + r * 0.94f, cy + r * 0.22f)
                    lineTo(cx + r * 0.56f, cy + r * 0.56f)
                    lineTo(cx + r * 0.72f, cy + r * 0.88f)
                    lineTo(cx - r * 0.66f, cy + r * 0.88f)
                    lineTo(cx - r * 0.50f, cy + r * 0.56f)
                    close()
                }
                drawPath(anvilShadow, shadowCol)
                val anvil = Path().apply {
                    moveTo(cx - r * 0.94f, cy + r * 0.12f)
                    lineTo(cx + r * 0.90f, cy + r * 0.12f)
                    lineTo(cx + r * 0.52f, cy + r * 0.46f)
                    lineTo(cx + r * 0.68f, cy + r * 0.80f)
                    lineTo(cx - r * 0.72f, cy + r * 0.80f)
                    lineTo(cx - r * 0.54f, cy + r * 0.46f)
                    close()
                }
                drawPath(anvil, Color.White.copy(alpha = 0.97f))
                // Rising golden crown-spark burst above the anvil
                val sy = cy - r * 0.36f
                val spark = Path().apply {
                    moveTo(cx, sy - r * 0.54f)
                    lineTo(cx + r * 0.14f, sy - r * 0.14f)
                    lineTo(cx + r * 0.54f, sy)
                    lineTo(cx + r * 0.14f, sy + r * 0.14f)
                    lineTo(cx, sy + r * 0.54f)
                    lineTo(cx - r * 0.14f, sy + r * 0.14f)
                    lineTo(cx - r * 0.54f, sy)
                    lineTo(cx - r * 0.14f, sy - r * 0.14f)
                    close()
                }
                drawPath(spark, SolitaireGlowYellow)
                drawCircle(Color(0xFFFFFBEB), radius = r * 0.12f, center = Offset(cx, sy))
                // Side embers
                drawCircle(SolitaireGlowYellow.copy(alpha = 0.85f), radius = r * 0.08f, center = Offset(cx - r * 0.64f, sy - r * 0.18f))
                drawCircle(SolitaireGlowYellow.copy(alpha = 0.85f), radius = r * 0.07f, center = Offset(cx + r * 0.62f, sy + r * 0.16f))
            }
        }
    }
}
