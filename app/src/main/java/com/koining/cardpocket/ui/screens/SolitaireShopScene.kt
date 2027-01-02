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
import androidx.compose.foundation.layout.BoxWithConstraints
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
private data class ReturningShopGhost(
    val offer: SolitaireRoguelikeEngine.ShopOffer? = null,
    val specialCell: ShopGridCell? = null,
    val ownedPerk: SolitaireRoguelikeEngine.PerkId? = null,
    val ownedPerkIndex: Int? = null,
    val startInRoot: Offset,
    val endInRoot: Offset,
    val startTilt: Float,
    val tick: Int
)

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
    onReorderPerk: (Int, Int) -> Unit = { _, _ -> },
    onInspectOfferPerk: (SolitaireRoguelikeEngine.ShopOffer) -> Unit = { offer -> offer.perk?.let(onInspectPerk) },
    onApplyPackRun: (SolitaireRoguelikeEngine.RunState, SolitaireSfx) -> Unit = { _, _ -> },
    onPlaySfx: (SolitaireSfx) -> Unit = {},
    onShowBanner: (String) -> Unit = {},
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
    var showSkipStageConfirm by remember { mutableStateOf(false) }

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
    var dragStartInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragPosInRoot by remember { mutableStateOf(Offset.Zero) }
    var returningShopGhost by remember { mutableStateOf<ReturningShopGhost?>(null) }
    var returningShopTick by remember { mutableStateOf(0) }
    val triggerShopReturn: (
        SolitaireRoguelikeEngine.ShopOffer?,
        ShopGridCell?,
        SolitaireRoguelikeEngine.PerkId?,
        Int?,
        Offset,
        Offset,
        Float
    ) -> Unit = { rOffer, rSpecial, rPerk, rPerkIdx, startPos, endPos, startTilt ->
        if (!reduceMotion && startPos != Offset.Zero && endPos != Offset.Zero) {
            val dx = startPos.x - endPos.x
            val dy = startPos.y - endPos.y
            if (dx * dx + dy * dy > 36f) {
                returningShopTick++
                returningShopGhost = ReturningShopGhost(
                    offer = rOffer,
                    specialCell = rSpecial,
                    ownedPerk = rPerk,
                    ownedPerkIndex = rPerkIdx,
                    startInRoot = startPos,
                    endInRoot = endPos,
                    startTilt = startTilt,
                    tick = returningShopTick
                )
            }
        }
    }
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var dropZoneTopY by remember { mutableStateOf(Float.MAX_VALUE) }
    var perkDockTargetInRoot by remember { mutableStateOf(Offset.Zero) }
    val offerCentersMap = remember { mutableStateMapOf<String, Offset>() }
    var flyingBoughtPerk by remember { mutableStateOf<Triple<SolitaireRoguelikeEngine.PerkId, Offset, Int>?>(null) }
    var flyingPerkTick by remember { mutableStateOf(0) }
    var perkDockBounceTick by remember { mutableStateOf(0) }
    val perkDockBounce = remember { Animatable(1f) }
    LaunchedEffect(perkDockBounceTick) {
        if (perkDockBounceTick > 0) {
            perkDockBounce.snapTo(1.06f)
            perkDockBounce.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 520f))
        }
    }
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
    val latestOnShowBanner by rememberUpdatedState(onShowBanner)
    val latestRun by rememberUpdatedState(run)
    var rawDragTilt by remember { mutableStateOf(0f) }
    val isDraggingAnything = draggingOffer != null || draggingSpecialCell != null || draggingOwnedPerk != null
    val isHoveringDropZone = isDraggingAnything && dragPosInRoot.y >= dropZoneTopY - with(density) { 28.dp.toPx() }
    LaunchedEffect(isHoveringDropZone) {
        if (isHoveringDropZone) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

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
                returningOwnedPerk = returningShopGhost?.ownedPerk,
                returningOwnedPerkIndex = returningShopGhost?.ownedPerkIndex,
                latestDropZoneTopY = latestDropZoneTopY,
                onDockPositioned = { offset -> perkDockTargetInRoot = offset },
                onOpenDeckViewer = onOpenDeckViewer,
                onInspectPerk = onInspectPerk,
                onDragStart = { idx, perk, center ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    returningShopGhost = null
                    draggingOffer = null
                    draggingSpecialCell = null
                    draggingOwnedPerk = perk
                    draggingOwnedPerkIndex = idx
                    dragStartInRoot = center
                    dragPosInRoot = center
                    rawDragTilt = 0f
                },
                onDragDelta = { dx, dy ->
                    dragPosInRoot += Offset(dx, dy)
                    rawDragTilt = (dx * 1.15f).coerceIn(-16f, 16f)
                },
                onReorderPerk = { fromIdx, toIdx ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onReorderPerk(fromIdx, toIdx)
                },
                onDragEnd = { shouldSell, didReorder, target ->
                    val endPos = dragPosInRoot
                    val originPos = dragStartInRoot
                    val startTilt = rawDragTilt
                    val prevIdx = draggingOwnedPerkIndex
                    draggingOwnedPerk = null
                    draggingOwnedPerkIndex = null
                    rawDragTilt = 0f
                    if (shouldSell && target != null) {
                        val blockedSlotSell = target == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT &&
                            latestRun.perks.size > (latestRun.maxPerkSlots - 1).coerceAtLeast(1)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        latestOnSellPerk(target)
                        if (blockedSlotSell) {
                            triggerShopReturn(null, null, target, prevIdx, endPos, originPos, startTilt)
                        }
                    } else if (!didReorder && target != null) {
                        triggerShopReturn(null, null, target, prevIdx, endPos, originPos, startTilt)
                    }
                },
                onDragCancel = {
                    val target = draggingOwnedPerk
                    val prevIdx = draggingOwnedPerkIndex
                    val endPos = dragPosInRoot
                    val originPos = dragStartInRoot
                    val startTilt = rawDragTilt
                    draggingOwnedPerk = null
                    draggingOwnedPerkIndex = null
                    rawDragTilt = 0f
                    if (target != null) {
                        triggerShopReturn(null, null, target, prevIdx, endPos, originPos, startTilt)
                    }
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
                                .solitairePressable(scaleDown = 0.94f) { onInspectPerk(power) }
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF1E3A8A).copy(alpha = 0.65f))
                                .border(1.dp, Color(0xFF93C5FD).copy(alpha = 0.55f), RoundedCornerShape(7.dp))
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

            // Adaptive portrait-card Shop Grid (solitaire(ish)-style spacing & item-count sizing)
            var specialNotice by remember(run.stage) { mutableStateOf<String?>(null) }
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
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

                val totalCount = gridCells.size.coerceAtLeast(1)
                val cols = when {
                    totalCount <= 2 -> totalCount
                    totalCount == 4 -> 2
                    else -> 3
                }
                val rows = ((totalCount + cols - 1) / cols).coerceAtLeast(1)
                val hGap = when {
                    totalCount <= 2 -> 24.dp
                    totalCount == 3 -> 20.dp
                    totalCount == 4 -> 26.dp
                    totalCount <= 6 -> 18.dp
                    else -> 16.dp
                }
                val vGap = if (rows <= 2) 14.dp else 10.dp
                val priceTongueH = 22.dp
                val cardAspect = 0.74f
                val maxWByCol = ((maxWidth - hGap * (cols - 1)) / cols).coerceAtLeast(56.dp)
                val maxHByRow = ((maxHeight - vGap * (rows - 1) - 8.dp) / rows - priceTongueH).coerceAtLeast(72.dp)
                val cardW = minOf(maxWByCol, maxHByRow * cardAspect).coerceIn(66.dp, 124.dp)
                val cardH = cardW / cardAspect

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(vGap, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                gridCells.chunked(cols).forEach { rowCells ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(hGap, Alignment.CenterHorizontally),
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
                                            cardHeight = cardH,
                                            modifier = Modifier.width(cardW)
                                        )
                                    } else {
                                        val offerInteraction = remember(offer.id) { MutableInteractionSource() }
                                        val isOfferPressed by offerInteraction.collectIsPressedAsState()
                                        val isOfferLifted = draggingOffer?.id == offer.id || returningShopGhost?.offer?.id == offer.id
                                        val offerPressScale by animateFloatAsState(
                                            targetValue = if (isOfferPressed && !isOfferLifted) 0.94f else 1f,
                                            animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.58f, stiffness = 520f),
                                            label = "shop_offer_press"
                                        )
                                        Column(
                                            modifier = Modifier
                                                .width(cardW)
                                                .graphicsLayer {
                                                    alpha = offerAlpha.value * (if (isOfferLifted) 0.25f else 1f)
                                                    scaleX = offerScale.value * offerPressScale
                                                    scaleY = offerScale.value * offerPressScale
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
                                                            returningShopGhost = null
                                                            draggingOwnedPerk = null
                                                            draggingSpecialCell = null
                                                            draggingOffer = offer
                                                            dragStartInRoot = offerCenterInRoot
                                                            dragPosInRoot = offerCenterInRoot
                                                            rawDragTilt = 0f
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragPosInRoot += dragAmount
                                                            rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                                        },
                                                        onDragEnd = {
                                                            val endPos = dragPosInRoot
                                                            val startTilt = rawDragTilt
                                                            val shouldBuy = endPos.y >= latestDropZoneTopY - 28.dp.toPx()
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
                                                                        target.perk?.let { triggerPerkFlight(it, endPos) }
                                                                        latestOnBuy(target.id)
                                                                    }
                                                                } else {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    latestOnPlaySfx(SolitaireSfx.ERROR)
                                                                    latestOnShowBanner(
                                                                        when {
                                                                            alreadyOwned -> "已拥有该技能卡"
                                                                            blocked -> "技能槽位已满（${latestRun.perks.size}/${latestRun.maxPerkSlots}），请先出售一张"
                                                                            else -> "金币不足，购买需要 ${target.cost} 金币"
                                                                        }
                                                                    )
                                                                    triggerShopReturn(target, null, null, null, endPos, offerCenterInRoot, startTilt)
                                                                }
                                                            } else if (target != null) {
                                                                triggerShopReturn(target, null, null, null, endPos, offerCenterInRoot, startTilt)
                                                            }
                                                        },
                                                        onDragCancel = {
                                                            val target = draggingOffer
                                                            val endPos = dragPosInRoot
                                                            val startTilt = rawDragTilt
                                                            draggingOffer = null
                                                            rawDragTilt = 0f
                                                            if (target != null) {
                                                                triggerShopReturn(target, null, null, null, endPos, offerCenterInRoot, startTilt)
                                                            }
                                                        }
                                                    )
                                                }
                                                .clickable(
                                                    interactionSource = offerInteraction,
                                                    indication = null
                                                ) {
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
                                                    .height(cardH)
                                                    .shadow(5.dp, RoundedCornerShape(10.dp))
                                                    .clip(RoundedCornerShape(10.dp)),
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
                                    val cellInteraction = remember(cell.packType) { MutableInteractionSource() }
                                    val isCellPressed by cellInteraction.collectIsPressedAsState()
                                    val isCellLifted = draggingSpecialCell == cell || returningShopGhost?.specialCell == cell
                                    val cellPressScale by animateFloatAsState(
                                        targetValue = if (isCellPressed && !isCellLifted) 0.94f else 1f,
                                        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.58f, stiffness = 520f),
                                        label = "shop_booster_press"
                                    )
                                    Column(
                                        modifier = Modifier
                                            .width(cardW)
                                            .graphicsLayer {
                                                alpha = if (isCellLifted) 0.25f else 1f
                                                scaleX = cellPressScale
                                                scaleY = cellPressScale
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
                                                        returningShopGhost = null
                                                        draggingOffer = null
                                                        draggingOwnedPerk = null
                                                        draggingSpecialCell = cell
                                                        dragStartInRoot = cellCenterInRoot
                                                        dragPosInRoot = cellCenterInRoot
                                                        rawDragTilt = 0f
                                                    },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        dragPosInRoot += dragAmount
                                                        rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                                    },
                                                    onDragEnd = {
                                                        val endPos = dragPosInRoot
                                                        val startTilt = rawDragTilt
                                                        val shouldBuy = endPos.y >= latestDropZoneTopY - 28.dp.toPx()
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
                                                                latestOnShowBanner(
                                                                    when {
                                                                        latestCoins < cell.cost -> "金币不足，卡包需要 ${cell.cost} 金币"
                                                                        latestRun.perks.size >= latestRun.maxPerkSlots -> "技能槽位已满，请先出售一张技能卡"
                                                                        else -> "当前已无更多可获取的技能卡"
                                                                    }
                                                                )
                                                                triggerShopReturn(null, cell, null, null, endPos, cellCenterInRoot, startTilt)
                                                            }
                                                        } else {
                                                            triggerShopReturn(null, cell, null, null, endPos, cellCenterInRoot, startTilt)
                                                        }
                                                    },
                                                    onDragCancel = {
                                                        val endPos = dragPosInRoot
                                                        val startTilt = rawDragTilt
                                                        draggingSpecialCell = null
                                                        rawDragTilt = 0f
                                                        triggerShopReturn(null, cell, null, null, endPos, cellCenterInRoot, startTilt)
                                                    }
                                                )
                                            }
                                            .clickable(
                                                interactionSource = cellInteraction,
                                                indication = null
                                            ) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                inspectedSpecialCell = cell
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        SolitaireBoosterPackArtCard(
                                            isPerkPack = isPerkPack,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(cardH)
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
                                            cardHeight = cardH,
                                            modifier = Modifier.width(cardW)
                                        )
                                    } else {
                                        val canBuyPt = run.coins >= ptOffer.cost
                                        var cellCenterInRoot by remember(ptOffer.title) { mutableStateOf(Offset.Zero) }
                                        val ptInteraction = remember(ptOffer.title) { MutableInteractionSource() }
                                        val isPtPressed by ptInteraction.collectIsPressedAsState()
                                        val isPtLifted = draggingSpecialCell == cell || returningShopGhost?.specialCell == cell
                                        val ptPressScale by animateFloatAsState(
                                            targetValue = if (isPtPressed && !isPtLifted) 0.94f else 1f,
                                            animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.58f, stiffness = 520f),
                                            label = "shop_pt_press"
                                        )
                                        Column(
                                            modifier = Modifier
                                                .width(cardW)
                                                .graphicsLayer {
                                                    alpha = if (isPtLifted) 0.25f else 1f
                                                    scaleX = ptPressScale
                                                    scaleY = ptPressScale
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
                                                            returningShopGhost = null
                                                            draggingOffer = null
                                                            draggingOwnedPerk = null
                                                            draggingSpecialCell = cell
                                                            dragStartInRoot = cellCenterInRoot
                                                            dragPosInRoot = cellCenterInRoot
                                                            rawDragTilt = 0f
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragPosInRoot += dragAmount
                                                            rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                                        },
                                                        onDragEnd = {
                                                            val endPos = dragPosInRoot
                                                            val startTilt = rawDragTilt
                                                            val shouldBuy = endPos.y >= latestDropZoneTopY - 28.dp.toPx()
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
                                                                    latestOnShowBanner(
                                                                        if (latestCoins < ptOffer.cost) "金币不足，点数强化需要 ${ptOffer.cost} 金币"
                                                                        else "该点数强化已购买"
                                                                    )
                                                                    triggerShopReturn(null, cell, null, null, endPos, cellCenterInRoot, startTilt)
                                                                }
                                                            } else {
                                                                triggerShopReturn(null, cell, null, null, endPos, cellCenterInRoot, startTilt)
                                                            }
                                                        },
                                                        onDragCancel = {
                                                            val endPos = dragPosInRoot
                                                            val startTilt = rawDragTilt
                                                            draggingSpecialCell = null
                                                            rawDragTilt = 0f
                                                            triggerShopReturn(null, cell, null, null, endPos, cellCenterInRoot, startTilt)
                                                        }
                                                    )
                                                }
                                                .clickable(
                                                    interactionSource = ptInteraction,
                                                    indication = null
                                                ) {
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
                                                    .height(cardH)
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
                                            cardHeight = cardH,
                                            modifier = Modifier.width(cardW)
                                        )
                                    } else {
                                        val canBuyDup = run.perks.isNotEmpty() && run.coins >= cell.cost
                                        var cellCenterInRoot by remember(cell.cost) { mutableStateOf(Offset.Zero) }
                                        val dupInteraction = remember(cell.cost) { MutableInteractionSource() }
                                        val isDupPressed by dupInteraction.collectIsPressedAsState()
                                        val isDupLifted = draggingSpecialCell == cell || returningShopGhost?.specialCell == cell
                                        val dupPressScale by animateFloatAsState(
                                            targetValue = if (isDupPressed && !isDupLifted) 0.94f else 1f,
                                            animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.58f, stiffness = 520f),
                                            label = "shop_dup_press"
                                        )
                                        Column(
                                            modifier = Modifier
                                                .width(cardW)
                                                .graphicsLayer {
                                                    alpha = if (isDupLifted) 0.25f else 1f
                                                    scaleX = dupPressScale
                                                    scaleY = dupPressScale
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
                                                            returningShopGhost = null
                                                            draggingOffer = null
                                                            draggingOwnedPerk = null
                                                            draggingSpecialCell = cell
                                                            dragStartInRoot = cellCenterInRoot
                                                            dragPosInRoot = cellCenterInRoot
                                                            rawDragTilt = 0f
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragPosInRoot += dragAmount
                                                            rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                                        },
                                                        onDragEnd = {
                                                            val endPos = dragPosInRoot
                                                            val startTilt = rawDragTilt
                                                            val shouldBuy = endPos.y >= latestDropZoneTopY - 28.dp.toPx()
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
                                                                    latestOnShowBanner(
                                                                        when {
                                                                            latestRun.perks.isEmpty() -> "当前没有可复制的技能卡"
                                                                            latestCoins < cell.cost -> "金币不足，复制券需要 ${cell.cost} 金币"
                                                                            else -> "本轮商店已使用过复制券"
                                                                        }
                                                                    )
                                                                    triggerShopReturn(null, cell, null, null, endPos, cellCenterInRoot, startTilt)
                                                                }
                                                            } else {
                                                                triggerShopReturn(null, cell, null, null, endPos, cellCenterInRoot, startTilt)
                                                            }
                                                        },
                                                        onDragCancel = {
                                                            val endPos = dragPosInRoot
                                                            val startTilt = rawDragTilt
                                                            draggingSpecialCell = null
                                                            rawDragTilt = 0f
                                                            triggerShopReturn(null, cell, null, null, endPos, cellCenterInRoot, startTilt)
                                                        }
                                                    )
                                                }
                                                .clickable(
                                                    interactionSource = dupInteraction,
                                                    indication = null
                                                ) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    inspectedSpecialCell = cell
                                                },
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            SolitaireSpecialTicketArtCard(
                                                title = "复制券",
                                                badge = "2x",
                                                isTicket = true,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(cardH)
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

            // Minimalist Bottom System Bar: 🪙 coins | ↻ 🪙 | (+4 skip) | ▶
            SolitaireShopBottomSystemBar(
                run = run,
                coinPulse = coinPulse.value,
                onReroll = {
                    if (run.coins >= run.rerollCost) {
                        rerollAnimTick += 1
                    }
                    onReroll()
                },
                onSkipStage = { showSkipStageConfirm = true },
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
                        badge = "2x",
                        isTicket = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Spring-return flying ghost when shop drag is cancelled or fails validation
        val activeReturn = returningShopGhost
        if (activeReturn != null && !isDraggingAnything) {
            val returnProgress = remember(activeReturn.tick) { Animatable(0f) }
            LaunchedEffect(activeReturn.tick) {
                returnProgress.snapTo(0f)
                returnProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f)
                )
                if (returningShopGhost?.tick == activeReturn.tick) {
                    returningShopGhost = null
                }
            }
            val t = returnProgress.value.coerceIn(0f, 1f)
            val ghostW = if (activeReturn.ownedPerk != null) 44.dp else 74.dp
            val ghostH = if (activeReturn.ownedPerk != null) 60.dp else 104.dp
            val curX = activeReturn.startInRoot.x + (activeReturn.endInRoot.x - activeReturn.startInRoot.x) * t
            val curY = activeReturn.startInRoot.y + (activeReturn.endInRoot.y - activeReturn.startInRoot.y) * t
            val gx = (curX - rootOriginInWindow.x - with(density) { ghostW.toPx() } / 2f).roundToInt()
            val gy = (curY - rootOriginInWindow.y - with(density) { ghostH.toPx() } / 2f).roundToInt()
            val rScale = 1.05f - 0.05f * t
            val rTilt = activeReturn.startTilt * (1f - t)
            Box(
                modifier = Modifier
                    .zIndex(90f)
                    .offset { IntOffset(gx, gy) }
                    .width(ghostW)
                    .height(ghostH)
                    .graphicsLayer {
                        scaleX = rScale
                        scaleY = rScale
                        rotationZ = rTilt
                        shadowElevation = 14f * (1f - t)
                    }
                    .clip(RoundedCornerShape(10.dp))
            ) {
                val rOffer = activeReturn.offer
                val rPerk = activeReturn.ownedPerk
                val rSpecial = activeReturn.specialCell
                when {
                    rPerk != null -> SolitairePerkArtCard(
                        perk = rPerk,
                        unlocked = true,
                        showLabel = false,
                        modifier = Modifier.fillMaxSize()
                    )
                    rOffer?.perk != null -> SolitairePerkArtCard(
                        perk = rOffer.perk,
                        unlocked = true,
                        showLabel = false,
                        modifier = Modifier.fillMaxSize()
                    )
                    rOffer?.item != null -> SolitairePowerItemArtCard(
                        item = rOffer.item,
                        modifier = Modifier.fillMaxSize()
                    )
                    rSpecial is ShopGridCell.BoosterPack -> SolitaireBoosterPackArtCard(
                        isPerkPack = rSpecial.packType == SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK,
                        modifier = Modifier.fillMaxSize()
                    )
                    rSpecial is ShopGridCell.PointCard -> SolitaireSpecialTicketArtCard(
                        title = rSpecial.offer.title,
                        badge = "+分",
                        isTicket = false,
                        modifier = Modifier.fillMaxSize()
                    )
                    rSpecial is ShopGridCell.Duplicator -> SolitaireSpecialTicketArtCard(
                        title = "复制券",
                        badge = "2x",
                        isTicket = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Click-to-inspect Shop Offer Detail / Buy / Lock Overlay (matches skill card inspector)
        var lastInspectedSpecialCell by remember { mutableStateOf<ShopGridCell?>(null) }
        if (inspectedSpecialCell != null) lastInspectedSpecialCell = inspectedSpecialCell
        SolitaireAnimatedOverlay(visible = inspectedSpecialCell != null, zIndex = 95f) {
            val specialCell = lastInspectedSpecialCell ?: return@SolitaireAnimatedOverlay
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
                perkDockBounceTick++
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

        var lastPendingAttachOffer by remember { mutableStateOf<SolitaireRoguelikeEngine.ShopOffer?>(null) }
        if (pendingAttachOffer != null) lastPendingAttachOffer = pendingAttachOffer
        SolitaireAnimatedOverlay(visible = pendingAttachOffer != null, zIndex = 110f) {
            val attachOffer = lastPendingAttachOffer ?: return@SolitaireAnimatedOverlay
            SolitaireShopTotemAttachOverlay(
                run = run,
                offer = attachOffer,
                fastMode = fastMode,
                reduceMotion = reduceMotion,
                onAttach = { targetCardId ->
                    onBuyAndAttachToDeck(attachOffer.id, targetCardId)
                    pendingAttachOffer = null
                },
                onDismiss = { pendingAttachOffer = null }
            )
        }

        // Crown Blessing 3-pick-1 Full-Screen Borderless Enhancement Card Showcase (solitaire(ish) style)
        var lastCrownBlessings by remember { mutableStateOf<List<SolitaireRoguelikeEngine.CrownBlessing>>(emptyList()) }
        if (run.pendingCrownBlessings.isNotEmpty()) lastCrownBlessings = run.pendingCrownBlessings
        SolitaireAnimatedOverlay(visible = run.pendingCrownBlessings.isNotEmpty(), zIndex = 115f) {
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
                        lastCrownBlessings.forEachIndexed { idx, blessing ->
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

        SolitaireAnimatedOverlay(visible = showSkipStageConfirm, zIndex = 115f) {
            val skipStageNum = run.stage + 1
            val destStageNum = skipStageNum + 1
            val destIsBoss = destStageNum % 3 == 0
            val bossOrder = if (run.bossOrder.size == SolitaireRoguelikeEngine.KingChallenge.entries.size) {
                run.bossOrder
            } else {
                SolitaireRoguelikeEngine.KingChallenge.entries
            }
            val destChallenges = if (destIsBoss) {
                SolitaireRoguelikeEngine.kingChallengesForStage(destStageNum, bossOrder)
            } else {
                emptyList()
            }
            val skipCoins = SolitaireRoguelikeEngine.skipStageRewardCoins(skipStageNum)
            SolitaireFullScreenOverlay(
                title = "跳过第 $skipStageNum 关？",
                subtitle = if (destIsBoss && destChallenges.isNotEmpty()) {
                    "领取 +$skipCoins 金币，直入第 $destStageNum 关国王战（${destChallenges.joinToString(" + ") { it.title }}）"
                } else {
                    "直接领取 +$skipCoins 金币并进入第 $destStageNum 关"
                },
                onDismiss = { showSkipStageConfirm = false },
                bottomBar = {
                    SolitaireOverlayPillButton(
                        text = "取消",
                        onClick = { showSkipStageConfirm = false }
                    )
                    SolitaireOverlayPillButton(
                        text = if (destIsBoss) "确认直入国王关" else "确认跳过",
                        accentBg = if (destIsBoss) Color(0xFF991B1B) else Color(0xFF065F46),
                        onClick = {
                            showSkipStageConfirm = false
                            onSkipStage()
                        }
                    )
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "跳过后第 $skipStageNum 关不进行牌桌结算，也不会触发成长型技能卡加成或翻牌奖励。",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    if (destIsBoss && destChallenges.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFEF4444).copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "⚠ 跳过后将直接面对第 $destStageNum 关国王挑战",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFCA5A5)
                            )
                            destChallenges.forEach { ch ->
                                Text(
                                    text = "· ${ch.title}：${ch.desc}",
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }
            }
        }

        val openPackType = activePackType ?: run.pendingPackType
        val openPackChoices = if (activePackChoices.isNotEmpty()) activePackChoices else run.pendingPackChoices
        var lastOpenPackType by remember { mutableStateOf<SolitaireRoguelikeEngine.BoosterPackType?>(null) }
        var lastOpenPackChoices by remember { mutableStateOf<List<SolitaireRoguelikeEngine.BoosterChoice>>(emptyList()) }
        if (openPackType != null && openPackChoices.isNotEmpty()) {
            lastOpenPackType = openPackType
            lastOpenPackChoices = openPackChoices
        }
        SolitaireAnimatedOverlay(visible = openPackType != null && openPackChoices.isNotEmpty(), zIndex = 120f) {
            val shownPackType = lastOpenPackType ?: return@SolitaireAnimatedOverlay
            val shownPackChoices = lastOpenPackChoices
            if (shownPackChoices.isEmpty()) return@SolitaireAnimatedOverlay
            var packActionHandled by remember(packOpenTick, shownPackChoices) { mutableStateOf(false) }
            BoosterPackPickerDialog(
                packType = shownPackType,
                choices = shownPackChoices,
                tick = packOpenTick,
                slotsFull = slotsFull,
                fastMode = fastMode,
                reduceMotion = reduceMotion,
                onBlockedPick = {
                    onPlaySfx(SolitaireSfx.ERROR)
                    onShowBanner("技能槽位已满（${run.perks.size}/${run.maxPerkSlots}），可选择跳过退币")
                },
                onPick = { choice ->
                    if (packActionHandled) return@BoosterPackPickerDialog
                    val claimed = if (run.pendingPackChoices.isNotEmpty()) SolitaireRoguelikeEngine.claimBoosterChoice(run, choice) else null
                    if (claimed != null) {
                        packActionHandled = true
                        activePackType = null
                        activePackChoices = emptyList()
                        onApplyPackRun(claimed, SolitaireSfx.ITEM)
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPlaySfx(SolitaireSfx.ERROR)
                        onShowBanner("无法领取该奖励，请确认技能槽位未满")
                    }
                },
                onSkip = {
                    if (packActionHandled) return@BoosterPackPickerDialog
                    packActionHandled = true
                    val skipped = if (run.pendingPackChoices.isNotEmpty()) {
                        SolitaireRoguelikeEngine.skipBoosterPack(run, shownPackType)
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
                    .solitairePressable(scaleDown = 0.95f, onClick = onDismiss)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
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
    onBlockedPick: () -> Unit = {},
    onPick: (SolitaireRoguelikeEngine.BoosterChoice) -> Unit,
    onSkip: () -> Unit
) {
    val packHaptic = LocalHapticFeedback.current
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
                                    enabled = packOpened
                                ) {
                                    if (blocked) {
                                        packHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBlockedPick()
                                    } else {
                                        packHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onPick(choice)
                                    }
                                },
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

                val skipPackHaptic = LocalHapticFeedback.current
                val skipPackInteraction = remember { MutableInteractionSource() }
                val skipPackPressed by skipPackInteraction.collectIsPressedAsState()
                val skipPackScale by animateFloatAsState(
                    targetValue = if (skipPackPressed && packOpened && !reduceMotion) 0.95f else 1f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
                    label = "pack_skip_press"
                )
                Box(
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .height(44.dp)
                        .graphicsLayer {
                            scaleX = skipPackScale
                            scaleY = skipPackScale
                            alpha = if (packOpened) 1f else 0.45f
                        }
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        .clickable(
                            enabled = packOpened,
                            interactionSource = skipPackInteraction,
                            indication = null
                        ) {
                            skipPackHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSkip()
                        }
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

/**
 * Shop Totem / Coating direct deck attachment overlay:
 * Tap-only selection with clean dark backdrop, fixed single-line header,
 * and a celebratory fly-to-center stamp animation before committing the imprint.
 */
@Composable
private fun SolitaireShopTotemAttachOverlay(
    run: SolitaireRoguelikeEngine.RunState,
    offer: SolitaireRoguelikeEngine.ShopOffer,
    fastMode: Boolean = false,
    reduceMotion: Boolean = false,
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
    var imprintingCard by remember { mutableStateOf<SolitaireRoguelikeEngine.Card?>(null) }
    var imprintStartRect by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    val flyProgress = remember { Animatable(0f) }
    val stampProgress = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(0f) }
    var stampCommitted by remember { mutableStateOf(false) }
    var attachHint by remember(offer.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(attachHint) {
        if (attachHint != null) {
            delay(1800)
            attachHint = null
        }
    }

    val cancelInteraction = remember { MutableInteractionSource() }
    val cancelPressed by cancelInteraction.collectIsPressedAsState()
    val cancelScale by animateFloatAsState(
        targetValue = if (cancelPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
        label = "totem_cancel_press"
    )

    LaunchedEffect(imprintingCard?.id, fastMode, reduceMotion) {
        val target = imprintingCard ?: return@LaunchedEffect
        if (reduceMotion) {
            flyProgress.snapTo(1f)
            stampCommitted = true
            stampProgress.snapTo(1f)
            burstProgress.snapTo(1f)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(160)
            onAttach(target.id)
            return@LaunchedEffect
        }
        stampCommitted = false
        flyProgress.snapTo(0f)
        stampProgress.snapTo(0f)
        burstProgress.snapTo(0f)
        // Phase 1: Fly target card from its deck column to screen center
        val flyMs = if (fastMode) 160 else 320
        val burstMs = if (fastMode) 260 else 520
        val holdMs = if (fastMode) 220L else 480L
        flyProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = flyMs, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        )
        // Phase 2: Stamp the totem/coating badge onto the centered card
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        stampCommitted = true
        launch {
            burstProgress.animateTo(1f, tween(durationMillis = burstMs))
        }
        stampProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.56f, stiffness = 420f)
        )
        // Phase 3: Hold briefly so player clearly sees the imprinted card
        delay(holdMs)
        onAttach(target.id)
    }

    BackHandler(enabled = imprintingCard == null, onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(92f)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF6141824), Color(0xFA0B0E16))
                )
            )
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: weighted Title + single-line Cancel button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (totem != null) "图腾印刻 · 选择目标牌" else "镀膜附着 · 选择目标牌",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "点选目标牌永久附魔 · 标「换」将替换原效果",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = cancelScale
                            scaleY = cancelScale
                        }
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (imprintingCard == null) 0.16f else 0.08f))
                        .border(1.dp, Color.White.copy(alpha = if (imprintingCard == null) 0.28f else 0.14f), CircleShape)
                        .clickable(
                            enabled = imprintingCard == null,
                            interactionSource = cancelInteraction,
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "取消",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = if (imprintingCard == null) 1f else 0.45f),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Frameless Totem / Coating preview row with embedded price pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 56.dp)
                        .shadow(4.dp, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .border(1.4.dp, SolitaireGlowYellow, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (totem != null) {
                        Canvas(modifier = Modifier.size(28.dp)) {
                            drawTotemBadgeGlyph(totem, size.width * 0.5f, size.height * 0.5f, size.minDimension * 0.46f)
                        }
                    } else if (coating != null) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCardCoatingOverlay(coating)
                        }
                        Text(
                            text = coating.badge,
                            fontSize = 14.sp,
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
                        color = SolitaireGlowYellow,
                        maxLines = 1
                    )
                    Text(
                        text = item.desc,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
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
                    Text(
                        text = "${offer.cost}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFEF08A),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            attachHint?.let { hint ->
                Text(
                    text = hint,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFDE68A),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF7F1D1D).copy(alpha = 0.72f))
                        .border(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }

            // Scrollable Deck Cards stack browser (tap-only)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                SolitaireDeckStackBrowser(
                    run = run,
                    cards = deckCards,
                    highlightTargetCardId = imprintingCard?.id,
                    isCardDisabled = { card ->
                        (totem != null && card.totem == totem) ||
                            (coating != null && card.coating == coating)
                    },
                    cardBadgeText = { card ->
                        val same = (totem != null && card.totem == totem) ||
                            (coating != null && card.coating == coating)
                        val replace = !same && (
                            (totem != null && card.totem != null) ||
                                (coating != null && card.coating != null)
                            )
                        if (replace) "换" else null
                    },
                    onCardBoundsChanged = { id, rect -> cardBoundsMap[id] = rect },
                    onCardClick = { card ->
                        if (imprintingCard == null) {
                            val same = (totem != null && card.totem == totem) ||
                                (coating != null && card.coating == coating)
                            if (same) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                attachHint = if (totem != null) {
                                    "该牌已有「${totem.title}」图腾，请选择其他牌"
                                } else {
                                    "该牌已有「${coating?.title}」镀膜，请选择其他牌"
                                }
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                imprintStartRect = cardBoundsMap[card.id]
                                imprintingCard = card
                            }
                        }
                    }
                )
            }
        }

        // Fly-to-center stamp/imprint celebration overlay
        val targetCard = imprintingCard
        if (targetCard != null) {
            val fp = flyProgress.value.coerceIn(0f, 1f)
            val sp = stampProgress.value.coerceIn(0f, 1f)
            val bp = burstProgress.value.coerceIn(0f, 1f)
            val displayCard = remember(targetCard, stampCommitted, totem, coating) {
                val base = targetCard.copy(faceUp = true)
                if (stampCommitted) {
                    base.copy(
                        totem = totem ?: base.totem,
                        coating = coating ?: base.coating
                    )
                } else {
                    base
                }
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(96f)
                    .background(Color.Black.copy(alpha = 0.72f * fp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                val density = LocalDensity.current
                val centerW = 124.dp
                val centerH = 172.dp
                val rootW = with(density) { maxWidth.toPx() }
                val rootH = with(density) { maxHeight.toPx() }
                val startRect = imprintStartRect
                val startCenterX = if (startRect != null) {
                    startRect.center.x - rootOriginInWindow.x
                } else {
                    rootW * 0.5f
                }
                val startCenterY = if (startRect != null) {
                    startRect.center.y - rootOriginInWindow.y
                } else {
                    rootH * 0.65f
                }
                val endCenterX = rootW * 0.5f
                val endCenterY = rootH * 0.46f
                val curX = startCenterX + (endCenterX - startCenterX) * fp
                val curY = startCenterY + (endCenterY - startCenterY) * fp
                val cardScale = 0.36f + (1f - 0.36f) * fp + if (stampCommitted && bp < 0.35f) (1f - bp / 0.35f) * 0.08f else 0f

                // Golden expanding shockwave ring at stamp impact
                if (stampCommitted && !reduceMotion && bp < 1f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val fade = (1f - bp).coerceIn(0f, 1f)
                        drawCircle(
                            color = SolitaireGlowYellow.copy(alpha = fade * 0.72f),
                            radius = 52.dp.toPx() + 108.dp.toPx() * bp,
                            center = Offset(endCenterX, endCenterY),
                            style = Stroke(width = 5.dp.toPx() * fade + 1f)
                        )
                        for (i in 0 until 8) {
                            val angle = i * (kotlin.math.PI / 4.0)
                            val dist = 64.dp.toPx() + 86.dp.toPx() * bp
                            val px = endCenterX + (kotlin.math.cos(angle) * dist).toFloat()
                            val py = endCenterY + (kotlin.math.sin(angle) * dist).toFloat()
                            val d = (6.5.dp.toPx() * fade).coerceAtLeast(1f)
                            val p = androidx.compose.ui.graphics.Path().apply {
                                moveTo(px, py - d)
                                lineTo(px + d, py)
                                lineTo(px, py + d)
                                lineTo(px - d, py)
                                close()
                            }
                            drawPath(p, color = SolitaireGlowYellow.copy(alpha = fade))
                        }
                    }
                }

                // Flying target card
                val forgedBonus = (run.rankBonusChips[targetCard.rank] ?: 0)
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (curX - with(density) { centerW.toPx() } * 0.5f).roundToInt(),
                                (curY - with(density) { centerH.toPx() } * 0.5f).roundToInt()
                            )
                        }
                        .size(width = centerW, height = centerH)
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            rotationZ = (1f - fp) * -6f
                        }
                        .shadow(if (stampCommitted) 20.dp else 12.dp, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    SolitairePlayingCardFace(
                        card = displayCard,
                        isSelected = stampCommitted,
                        modifier = Modifier.fillMaxSize(),
                        headerFraction = 0.34f,
                        cornerRadius = 14.dp,
                        forgedBonus = forgedBonus
                    )
                    // Stamp slam glyph flash
                    if (stampCommitted && sp < 1f) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .graphicsLayer {
                                    val s = 2.0f - 1.0f * sp
                                    scaleX = s
                                    scaleY = s
                                    alpha = (1f - sp * 0.55f).coerceIn(0f, 1f)
                                }
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                                .border(2.5.dp, SolitaireGlowYellow, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (totem != null) {
                                Canvas(modifier = Modifier.size(44.dp)) {
                                    drawTotemBadgeGlyph(totem, size.width * 0.5f, size.height * 0.5f, size.minDimension * 0.46f)
                                }
                            } else if (coating != null) {
                                Text(
                                    text = coating.badge,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }
                    }
                }

                // Success caption under centered card
                if (stampCommitted) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    0,
                                    (endCenterY + with(density) { centerH.toPx() } * 0.5f + with(density) { 24.dp.toPx() }).roundToInt()
                                )
                            }
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = sp.coerceIn(0f, 1f)
                                translationY = (1f - sp) * 14f
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (totem != null) "✦ ${item.title} 印刻成功" else "✦ ${item.title} 附着成功",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = SolitaireGlowYellow,
                            letterSpacing = 0.6.sp
                        )
                    }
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
    returningOwnedPerk: SolitaireRoguelikeEngine.PerkId?,
    returningOwnedPerkIndex: Int?,
    latestDropZoneTopY: Float,
    onDockPositioned: (Offset) -> Unit,
    onOpenDeckViewer: () -> Unit,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onDragStart: (Int, SolitaireRoguelikeEngine.PerkId, Offset) -> Unit,
    onDragDelta: (Float, Float) -> Unit,
    onReorderPerk: (Int, Int) -> Unit,
    onDragEnd: (Boolean, Boolean, SolitaireRoguelikeEngine.PerkId?) -> Unit,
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
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Far-left Deck Card Back (tap to open Deck Cards viewer)
        Box(
            modifier = Modifier
                .solitairePressable(scaleDown = 0.92f, onClick = onOpenDeckViewer),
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
            modifier = Modifier
                .weight(1f)
                .graphicsLayer {
                    scaleX = perkDockBounce
                    scaleY = perkDockBounce
                },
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
                    val topBarHaptic = LocalHapticFeedback.current
                    val perkCenterXs = remember { mutableMapOf<Int, Float>() }
                    val latestPerksSize by rememberUpdatedState(run.perks.size)
                    val latestOnReorder by rememberUpdatedState(onReorderPerk)
                    run.perks.forEachIndexed { idx, perk ->
                        var perkCenterInRoot by remember(idx, perk) { mutableStateOf(Offset.Zero) }
                        var curDragX by remember(idx, perk) { mutableStateOf(0f) }
                        var curDragY by remember(idx, perk) { mutableStateOf(0f) }
                        val ownedPerkInteraction = remember(idx, perk) { MutableInteractionSource() }
                        val isOwnedPerkPressed by ownedPerkInteraction.collectIsPressedAsState()
                        val isOwnedPerkLifted = (draggingOwnedPerkIndex == idx && draggingOwnedPerk == perk) ||
                            (returningOwnedPerkIndex == idx && returningOwnedPerk == perk)
                        val ownedPerkPressScale by animateFloatAsState(
                            targetValue = if (isOwnedPerkPressed && !isOwnedPerkLifted) 0.94f else 1f,
                            animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.58f, stiffness = 520f),
                            label = "shop_owned_perk_press"
                        )
                        SolitairePerkArtCard(
                            perk = perk,
                            unlocked = true,
                            showLabel = false,
                            reduceMotion = reduceMotion,
                            modifier = Modifier
                                .width(44.dp)
                                .height(60.dp)
                                .graphicsLayer {
                                    alpha = if (isOwnedPerkLifted) 0.25f else 1f
                                    scaleX = ownedPerkPressScale
                                    scaleY = ownedPerkPressScale
                                }
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    val cx = pos.x + coords.size.width / 2f
                                    perkCenterInRoot = Offset(cx, pos.y + coords.size.height / 2f)
                                    perkCenterXs[idx] = cx
                                }
                                .pointerInput(idx, perk) {
                                    detectDragGestures(
                                        onDragStart = { _ ->
                                            curDragX = perkCenterInRoot.x
                                            curDragY = perkCenterInRoot.y
                                            onDragStart(idx, perk, perkCenterInRoot)
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            curDragX += dragAmount.x
                                            curDragY += dragAmount.y
                                            onDragDelta(dragAmount.x, dragAmount.y)
                                        },
                                        onDragEnd = {
                                            val shouldSell = curDragY >= latestDropY - 28.dp.toPx()
                                            var didReorder = false
                                            if (!shouldSell && latestPerksSize >= 2 && kotlin.math.abs(curDragX - perkCenterInRoot.x) > 16.dp.toPx()) {
                                                val toIdx = (0 until latestPerksSize).minByOrNull { slot ->
                                                    kotlin.math.abs((perkCenterXs[slot] ?: perkCenterInRoot.x) - curDragX)
                                                } ?: idx
                                                if (toIdx != idx) {
                                                    didReorder = true
                                                    latestOnReorder(idx, toIdx)
                                                }
                                            }
                                            latestOnDragEnd(shouldSell, didReorder, perk)
                                        },
                                        onDragCancel = { onDragCancel() }
                                    )
                                }
                                .clickable(
                                    interactionSource = ownedPerkInteraction,
                                    indication = null
                                ) {
                                    topBarHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onInspectPerk(perk)
                                }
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
        lerp(themeAccentBase, Color.Black, 0.34f).copy(alpha = 0.92f)
    }
    val idleSurfaceColor = remember(themeAccentBase) {
        lerp(themeAccentBase, Color.Black, 0.28f).copy(alpha = 0.46f)
    }
    val idleTextColor = remember(themeAccentBase) {
        lerp(themeAccentBase, Color.White, 0.72f).copy(alpha = 0.58f)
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

    val zoneCorner = 10.dp
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isDragging) 72.dp else 66.dp)
            .onGloballyPositioned { coords ->
                onTopYChanged(coords.positionInRoot().y)
            }
            .clip(RoundedCornerShape(zoneCorner))
            .background(zoneSurface),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = if (isDragging && isHoveringDropZone) 2.8.dp.toPx() else 2.2.dp.toPx()
            val inset = strokePx / 2f
            val r = (zoneCorner.toPx() - inset).coerceAtLeast(0f)
            drawRoundRect(
                color = if (!isDragging) {
                    zoneAccent
                } else {
                    zoneAccent.copy(alpha = if (isHoveringDropZone) 1f else 0.92f)
                },
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(
                    width = strokePx,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 16.dp, height = 22.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (!isDragging) Color.White.copy(alpha = 0.20f)
                        else zoneAccent.copy(alpha = 0.26f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "↓",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (!isDragging) idleTextColor.copy(alpha = 0.85f) else zoneAccent
                )
            }
            Text(
                text = zoneText,
                fontSize = if (isDragging) 13.sp else 11.5.sp,
                fontWeight = if (isDragging) FontWeight.Black else FontWeight.Medium,
                color = if (!isDragging) idleTextColor else if (isHoveringDropZone && canExecute) Color.White else zoneAccent,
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
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .solitairePressable(
                        scaleDown = if (canReroll) 0.94f else 0.98f,
                        hapticType = null,
                        onClick = onReroll
                    )
                    .clip(CircleShape)
                    .background(if (canReroll) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.22f))
                    .border(1.2.dp, Color.White.copy(alpha = if (canReroll) 0.58f else 0.22f), CircleShape)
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

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(20.dp)
                    .background(Color.White.copy(alpha = 0.18f))
            )

            if (!nextIsBoss) {
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .solitairePressable(
                            scaleDown = 0.94f,
                            hapticType = HapticFeedbackType.TextHandleMove,
                            onClick = onSkipStage
                        )
                        .clip(CircleShape)
                        .background(Color(0xFF065F46).copy(alpha = 0.82f))
                        .border(1.2.dp, Color(0xFF34D399).copy(alpha = 0.72f), CircleShape)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "跳过+${SolitaireRoguelikeEngine.skipStageRewardCoins(run.stage + 1)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFA7F3D0)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .height(42.dp)
                    .solitairePressable(
                        scaleDown = 0.94f,
                        hapticType = HapticFeedbackType.LongPress,
                        onClick = onNextStage
                    )
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(if (nextIsBoss) Color(0xFF991B1B) else Color(0xFF1F2422))
                    .border(
                        width = if (nextIsBoss) 1.5.dp else 1.dp,
                        color = if (nextIsBoss) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.28f),
                        shape = CircleShape
                    )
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
            .fillMaxWidth(0.76f)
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
    cardHeight: androidx.compose.ui.unit.Dp = 106.dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .clip(RoundedCornerShape(10.dp))
                .background(silhouetteColor)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.76f)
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
                .padding(horizontal = 5.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = badge,
                fontSize = 20.sp,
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
        "虚影牌", "百搭牌", "回响", "金边", "幸运", "玻璃", "铁盾", "魔术", "复制", "刷新", "谜题",
        "锻造", "电击", "全息", "箔金", "蜕变", "图腾", "最短牌列", "最长牌列", "空列", "牌列",
        "重触发", "再次触发", "双倍", "永久", "突破槽位上限", "改牌卡", "切换器", "国王", "王冠祝福", "王冠"
    )
    val regex = Regex(
        "(" + greenKeywords.joinToString("|") { Regex.escape(it) } + "|[+×xX]\\d+(?:\\.\\d+)?[xX%]?|\\d+(?:\\.\\d+)?[xX%])"
    )
    return buildAnnotatedString {
        var lastIdx = 0
        regex.findAll(desc).forEach { match ->
            if (match.range.first > lastIdx) {
                append(desc.substring(lastIdx, match.range.first))
            }
            val token = match.value
            val isNumericBonus = token.startsWith("+") || token.startsWith("×") || token.startsWith("x") || token.startsWith("X") || token.firstOrNull()?.isDigit() == true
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
            "2x 特权券",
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
                        badge = "2x",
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
                .solitairePressable(scaleDown = 0.95f, onClick = onDismiss)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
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
