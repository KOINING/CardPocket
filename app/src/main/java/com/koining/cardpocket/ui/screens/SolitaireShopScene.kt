package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Dedicated between-stage Shop scene with escalating coin-cost offer locks,
 * perk/item shelf cards, owned perk strip, and reroll/next-stage controls.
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
    onInspectOfferPerk: (SolitaireRoguelikeEngine.ShopOffer) -> Unit = { offer -> offer.perk?.let(onInspectPerk) },
    onNextStage: () -> Unit,
    onSkipStage: () -> Unit = {},
    onOpenDeckViewer: () -> Unit = {},
    onBackToLobby: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var quickTooltipPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    val coinPulse = remember { Animatable(1f) }
    LaunchedEffect(run.coins, reduceMotion) {
        if (reduceMotion) {
            coinPulse.snapTo(1f)
        } else {
            coinPulse.snapTo(1.16f)
            coinPulse.animateTo(1f, spring(dampingRatio = 0.54f, stiffness = 380f))
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .stableStatusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "回大厅", onClick = onBackToLobby)
                Column {
                    Text("过关商店", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("已通过第 ${run.stage} 关", fontSize = 11.sp, color = Color.White.copy(alpha = 0.78f))
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(0.9.dp, Color.White.copy(alpha = 0.30f), CircleShape)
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

        // Owned perks row (tap to sell!)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "已装备技能卡（${run.perks.size}/${run.maxPerkSlots}，点击可半价出售）",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.85f)
            )
            if (run.perks.isEmpty()) {
                Text("暂无技能卡，快从下方货架选购吧", fontSize = 11.sp, color = Color.White.copy(alpha = 0.55f))
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    run.perks.forEach { perk ->
                        SolitairePerkArtCard(
                            perk = perk,
                            unlocked = true,
                            showLabel = true,
                            modifier = Modifier
                                .width(62.dp)
                                .height(86.dp)
                                .clickable { onInspectPerk(perk) }
                        )
                    }
                }
            }
        }

        // Owned items row (so players can see what consumables they already hold)
        val ownedItems = run.items.filter { it.value > 0 }
        if (ownedItems.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("已有道具：", fontSize = 10.sp, color = Color.White.copy(alpha = 0.72f))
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

        // Shelf Offers
        val slotsFull = run.perks.size >= run.maxPerkSlots
        val nextLockCost = SolitaireRoguelikeEngine.lockCostFor(run)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            run.shopOffers.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEachIndexed { colIdx, offer ->
                        val cardOrder = rowIdx * 2 + colIdx
                        val offerAlpha = remember(offer.id) { Animatable(if (reduceMotion) 1f else 0f) }
                        val offerScale = remember(offer.id) { Animatable(if (reduceMotion) 1f else 0.84f) }
                        val offerSlide = remember(offer.id) { Animatable(if (reduceMotion) 0f else 24f) }
                        val puffProgress = remember(offer.id) { Animatable(if (reduceMotion) 1f else 0f) }
                        LaunchedEffect(offer.id, reduceMotion) {
                            if (reduceMotion) {
                                offerAlpha.snapTo(1f)
                                offerSlide.snapTo(0f)
                                offerScale.snapTo(1f)
                                puffProgress.snapTo(1f)
                            } else {
                                delay(cardOrder * if (fastMode) 22L else 56L)
                                launch { offerAlpha.animateTo(1f, tween(if (fastMode) 110 else 180)) }
                                launch { offerSlide.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = 420f)) }
                                launch { offerScale.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 400f)) }
                                puffProgress.animateTo(1f, tween(if (fastMode) 240 else 440))
                            }
                        }
                        val blockedBySlotFull = offer.perk != null && slotsFull && offer.perk != SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT
                        val affordable = !offer.purchased && !blockedBySlotFull && run.coins >= offer.cost
                        val canAffordLock = offer.locked || run.coins >= nextLockCost
                        val cardShape = RoundedCornerShape(16.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(248.dp)
                        ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = offerAlpha.value
                                    scaleX = offerScale.value
                                    scaleY = offerScale.value
                                    translationY = offerSlide.value
                                }
                                .then(
                                    if (!offer.purchased) {
                                        Modifier.shadow(
                                            elevation = 3.dp,
                                            shape = cardShape,
                                            ambientColor = Color.Black.copy(alpha = 0.14f),
                                            spotColor = Color.Black.copy(alpha = 0.18f)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(cardShape)
                                .background(
                                    when {
                                        offer.purchased -> Color(0xFFECE6D9)
                                        offer.item != null -> Color(0xFFF1FBF8)
                                        else -> SolitairePaperSurface
                                    }
                                )
                                .border(
                                    width = when {
                                        offer.locked && !offer.purchased -> 1.8.dp
                                        offer.purchased -> 1.2.dp
                                        offer.perk != null && SolitaireRoguelikeEngine.perkRarity(offer.perk) == SolitaireRoguelikeEngine.PerkRarity.LEGENDARY -> 1.5.dp
                                        offer.perk != null && SolitaireRoguelikeEngine.perkRarity(offer.perk) == SolitaireRoguelikeEngine.PerkRarity.RARE -> 1.2.dp
                                        offer.item != null -> 1.1.dp
                                        else -> 0.8.dp
                                    },
                                    color = when {
                                        offer.locked && !offer.purchased -> SolitaireGlowYellow
                                        offer.purchased -> Color(0xFF10B981).copy(alpha = 0.42f)
                                        offer.perk != null && SolitaireRoguelikeEngine.perkRarity(offer.perk) == SolitaireRoguelikeEngine.PerkRarity.LEGENDARY -> perkRarityColor(SolitaireRoguelikeEngine.PerkRarity.LEGENDARY).copy(alpha = 0.72f)
                                        offer.perk != null && SolitaireRoguelikeEngine.perkRarity(offer.perk) == SolitaireRoguelikeEngine.PerkRarity.RARE -> perkRarityColor(SolitaireRoguelikeEngine.PerkRarity.RARE).copy(alpha = 0.55f)
                                        offer.item != null -> Color(0xFF0D9488).copy(alpha = 0.45f)
                                        else -> Color.Black.copy(alpha = 0.05f)
                                    },
                                    shape = cardShape
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Top row: type + rarity pill (left) + escalating-cost Lock toggle (right)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(22.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val rarity = offer.perk?.let { SolitaireRoguelikeEngine.perkRarity(it) }
                                if (rarity != null && !offer.purchased) {
                                    val rarityBg = perkRarityColor(rarity)
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(rarityBg.copy(alpha = 0.14f))
                                            .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    ) {
                                        Text(
                                            text = "技能·${rarity.label}",
                                            fontSize = 8.5.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = rarityBg,
                                            style = LocalTextStyle.current.copy(
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            )
                                        )
                                    }
                                } else if (offer.item != null && !offer.purchased) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFF0F766E).copy(alpha = 0.14f))
                                            .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    ) {
                                        Text(
                                            text = "道具卡",
                                            fontSize = 8.5.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF0F766E),
                                            style = LocalTextStyle.current.copy(
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            )
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                if (!offer.purchased) {
                                    Row(
                                        modifier = Modifier
                                            .height(20.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    offer.locked -> SolitaireInkDark
                                                    canAffordLock -> Color(0xFFE7DFCF)
                                                    else -> Color(0xFFEDE7DC).copy(alpha = 0.72f)
                                                }
                                            )
                                            .border(
                                                width = if (offer.locked) 1.dp else 0.dp,
                                                color = if (offer.locked) SolitaireGlowYellow else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { onToggleLock(offer.id) }
                                            .padding(horizontal = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = if (offer.locked) "解除锁定" else "锁定商品",
                                            tint = when {
                                                offer.locked -> SolitaireGlowYellow
                                                canAffordLock -> SolitaireInkDark
                                                else -> SolitaireMutedInk.copy(alpha = 0.55f)
                                            },
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = if (offer.locked) "已锁定" else "锁定 ${nextLockCost} 金币",
                                            fontSize = 9.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            style = LocalTextStyle.current.copy(
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            ),
                                            color = when {
                                                offer.locked -> SolitaireGlowYellow
                                                canAffordLock -> SolitaireInkDark
                                                else -> SolitaireMutedInk.copy(alpha = 0.55f)
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            if (offer.perk != null) {
                                val cardRarity = SolitaireRoguelikeEngine.perkRarity(offer.perk)
                                val rarityColor = perkRarityColor(cardRarity)
                                val rarityStars = perkRarityStars(cardRarity)
                                Box(
                                    modifier = (if (offer.purchased) Modifier.graphicsLayer { alpha = 0.62f } else Modifier)
                                        .combinedClickable(
                                            onClick = {
                                                quickTooltipPerk = null
                                                onInspectOfferPerk(offer)
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                quickTooltipPerk = offer.perk
                                            }
                                        )
                                ) {
                                    SolitairePerkArtCard(
                                        perk = offer.perk,
                                        unlocked = true,
                                        modifier = Modifier.width(64.dp).height(88.dp)
                                    )
                                    // Corner rarity mark stamped directly on the card corner
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 3.dp, top = 3.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(rarityColor)
                                            .border(0.8.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(5.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = rarityStars,
                                            fontSize = 7.sp,
                                            lineHeight = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            style = LocalTextStyle.current.copy(
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = offer.perk.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (offer.purchased) SolitaireInkDark.copy(alpha = 0.56f) else SolitaireInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "技能卡 · 永久生效",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (offer.purchased) SolitaireMutedInk.copy(alpha = 0.48f) else Color(0xFF475569),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = offer.perk.desc,
                                    fontSize = 10.sp,
                                    color = if (offer.purchased) SolitaireMutedInk.copy(alpha = 0.58f) else SolitaireMutedInk,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 13.sp
                                )
                            } else if (offer.item != null) {
                                SolitairePowerItemArtCard(
                                    item = offer.item,
                                    dimmed = offer.purchased,
                                    modifier = Modifier.width(64.dp).height(88.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = offer.item.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (offer.purchased) SolitaireInkDark.copy(alpha = 0.56f) else SolitaireInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "消耗道具 · 单次使用",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (offer.purchased) SolitaireMutedInk.copy(alpha = 0.48f) else Color(0xFF0F766E),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = offer.item.desc,
                                    fontSize = 10.sp,
                                    color = if (offer.purchased) SolitaireMutedInk.copy(alpha = 0.58f) else SolitaireMutedInk,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            offer.purchased -> Color(0xFF10B981).copy(alpha = 0.14f)
                                            blockedBySlotFull -> Color(0xFF991B1B).copy(alpha = 0.16f)
                                            affordable -> SolitaireInkDark
                                            else -> Color(0xFFD6CEC0)
                                        }
                                    )
                                    .clickable(enabled = affordable) { onBuy(offer.id) }
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (offer.purchased) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = when {
                                        offer.purchased -> "已购入"
                                        blockedBySlotFull -> "槽位已满"
                                        else -> "${offer.cost} 金币"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        offer.purchased -> Color(0xFF059669)
                                        blockedBySlotFull -> Color(0xFFB91C1C)
                                        affordable -> SolitaireGlowYellow
                                        else -> SolitaireMutedInk
                                    }
                                )
                            }
                        }
                        // Fluffy white cloud puff burst overlay on shop entry / reroll
                        val p = puffProgress.value
                        if (!reduceMotion && p < 0.99f) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val alpha = ((1f - p) * (1f - p) * 0.92f).coerceIn(0f, 1f)
                                val spread = p * size.minDimension * 0.34f
                                val cx = size.width * 0.5f
                                val cy = size.height * 0.48f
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
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
            // Dashed sell/browse hint strip inspired by solitaire(ish) shop drop zone
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(42.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.26f),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(
                            width = 1.4.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)
                        )
                    )
                }
                Text(
                    text = "点击上方已拥有技能卡可查看或出售 · 点击商品卡放大详情",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
            // Extra space so the bottom card row scrolls fully clear of the floating action bar
            Spacer(modifier = Modifier.navigationBarsPadding().height(88.dp))
        }
    }

    // Floating bottom action bar
    val nextStage = run.stage + 1
    val nextIsBoss = nextStage % 3 == 0
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.24f)
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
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
                            colors = if (canReroll) {
                                listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.11f))
                            } else {
                                listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f))
                            }
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = if (canReroll) {
                                listOf(Color.White.copy(alpha = 0.44f), Color.White.copy(alpha = 0.16f))
                            } else {
                                listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.06f))
                            }
                        ),
                        shape = rerollShape
                    )
                    .clickable(enabled = canReroll, onClick = onReroll)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "刷新 (${run.rerollCost} 金币)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canReroll) Color.White else Color.White.copy(alpha = 0.42f)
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
        quickTooltipPerk?.let { tipPerk ->
            val catColor = perkCategoryColor(tipPerk.category)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .clickable { quickTooltipPerk = null },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .shadow(16.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xF51A1D24))
                        .border(1.2.dp, catColor.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = tipPerk.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(catColor)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tipPerk.category,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = tipPerk.desc,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                    Text(
                        text = "点按空白处关闭 · 单击卡片可放大查看",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.55f)
                    )
                }
            }
        }
    }
}

// =========================================================================
// 5. DEDICATED GAME OVER / RUN SUMMARY SCENE
