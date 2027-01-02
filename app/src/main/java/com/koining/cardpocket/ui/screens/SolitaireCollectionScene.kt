package com.koining.cardpocket.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.DialogProperties
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.BoosterPackType
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.KingChallenge
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.PerkId
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.PowerItemType
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.StarterDeck
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.Totem
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.CardCoating
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.CrownBlessing

internal enum class SolitaireCollectionCategory(
    val title: String,
    val subtitle: String,
    val pageSize: Int,
    val accent: Color
) {
    DECKS("牌组", "起始构筑风格", 6, Color(0xFF0F766E)),
    TOTEMS("卡牌强化", "图腾与镀膜", 9, Color(0xFFB45309)),
    ITEMS("道具", "单次牌桌干预", 9, Color(0xFF2563EB)),
    PACKS("盲盒卡包", "商店 3 选 1 补给", 6, Color(0xFF312E81)),
    BOSSES("国王挑战", "首领关特殊规则", 6, Color(0xFFBE123C)),
    BLESSINGS("王冠祝福", "击败国王全局增益", 9, Color(0xFFF59E0B))
}

private val collectionPureItems: List<PowerItemType> = PowerItemType.entries.filterNot {
    it.name.startsWith("TOTEM_") || it.name.startsWith("COATING_")
}

private data class CollectionDetailItem(
    val title: String,
    val badge: String,
    val ribbonLabel: String = badge.substringBefore(" · "),
    val accent: Color,
    val desc: String,
    val extra: String? = null,
    val quote: String? = null,
    val bossRank: Int? = null,
    val bossType: KingChallenge? = null,
    val itemType: PowerItemType? = null,
    val totem: Totem? = null,
    val coating: CardCoating? = null,
    val blessing: CrownBlessing? = null
)

private fun collectionDetailItems(category: SolitaireCollectionCategory): List<CollectionDetailItem> = when (category) {
    SolitaireCollectionCategory.DECKS -> {
        StarterDeck.entries
            .sortedBy { SolitaireRoguelikeEngine.requiredRankForDeck(it) }
            .map { deck ->
                CollectionDetailItem(
                    title = deck.title,
                    badge = "起始牌组",
                    accent = collectionDeckAccent(deck),
                    desc = deck.desc
                )
            }
    }
    SolitaireCollectionCategory.TOTEMS -> {
        val totems = Totem.entries.map { totem ->
            CollectionDetailItem(
                title = "${totem.title}图腾",
                badge = "牌面图腾 · ${collectionTotemTag(totem)}",
                ribbonLabel = "图腾",
                accent = collectionTotemColors(totem).first,
                desc = collectionTotemDesc(totem),
                extra = "印刻在单张扑克牌上，跨关永久保留",
                totem = totem
            )
        }
        val coatings = CardCoating.entries.map { coating ->
            CollectionDetailItem(
                title = "${coating.title}镀膜",
                badge = "牌面镀膜 · 与图腾共存",
                ribbonLabel = "镀膜",
                accent = collectionCoatingColors(coating).first,
                desc = coating.desc,
                extra = "独立镀层，可与任意图腾叠加生效",
                coating = coating
            )
        }
        totems + coatings
    }
    SolitaireCollectionCategory.ITEMS -> {
        collectionPureItems.map { item ->
            CollectionDetailItem(
                title = item.title,
                badge = "道具 · ${item.cost} 金币",
                accent = Color(0xFF2563EB),
                desc = item.desc,
                itemType = item
            )
        }
    }
    SolitaireCollectionCategory.PACKS -> {
        BoosterPackType.entries.map { pack ->
            CollectionDetailItem(
                title = pack.title,
                badge = "盲盒卡包 · ${pack.cost} 金币",
                ribbonLabel = pack.title,
                accent = if (pack == BoosterPackType.PERK_PACK) Color(0xFF312E81) else Color(0xFF065F46),
                desc = pack.subtitle,
                extra = "跳过未选可返还 +${pack.skipRefund} 金币"
            )
        }
    }
    SolitaireCollectionCategory.BOSSES -> {
        KingChallenge.entries.map { boss ->
            val (rank, accent, quote) = collectionBossMeta(boss)
            CollectionDetailItem(
                title = boss.title,
                badge = if (rank == 13) "国王首领 · K" else "王后首领 · Q",
                accent = accent,
                desc = boss.desc,
                quote = quote,
                bossRank = rank,
                bossType = boss
            )
        }
    }
    SolitaireCollectionCategory.BLESSINGS -> {
        CrownBlessing.entries.map { blessing ->
            val (accent, _, _) = crownBlessingVisuals(blessing)
            CollectionDetailItem(
                title = blessing.title,
                badge = "王冠祝福",
                ribbonLabel = "王冠祝福",
                accent = accent,
                desc = blessing.desc,
                extra = "每 3 关击败国王后 3 选 1 获得",
                blessing = blessing
            )
        }
    }
}

@Composable
internal fun SolitaireCollectionScene(
    discoveredPerks: Set<PerkId>,
    meta: SolitaireRoguelikeEngine.MetaProgress = SolitaireRoguelikeEngine.MetaProgress(),
    newPerkCount: Int = 0,
    reduceMotion: Boolean = false,
    onOpenPerkSolidex: () -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<SolitaireCollectionCategory?>(null) }
    var currentPage by remember { mutableIntStateOf(0) }
    var detailIndex by remember { mutableStateOf<Int?>(null) }

    BackHandler {
        when {
            detailIndex != null -> detailIndex = null
            selectedCategory != null -> {
                selectedCategory = null
                currentPage = 0
            }
            else -> onBack()
        }
    }

    val totalPerkCount = PerkId.entries.size
    val unlockedPerkCount = discoveredPerks.size.coerceAtMost(totalPerkCount)
    val unlockedDeckCount = StarterDeck.entries.count { SolitaireRoguelikeEngine.isDeckUnlocked(it, meta) }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Bar aligned with SolitaireUpgradesScene (theme felt + LobbyIconPill + white title)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LobbyIconPill(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                desc = "返回",
                onClick = {
                    if (selectedCategory != null) {
                        selectedCategory = null
                        currentPage = 0
                    } else {
                        onBack()
                    }
                }
            )
            Text(
                text = selectedCategory?.title ?: "收藏图鉴",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                val badgeText = when (val cat = selectedCategory) {
                    null -> "总图鉴 ${((unlockedPerkCount + unlockedDeckCount) * 100 / (totalPerkCount + StarterDeck.entries.size).coerceAtLeast(1))}%"
                    SolitaireCollectionCategory.DECKS -> "$unlockedDeckCount/${StarterDeck.entries.size} (${unlockedDeckCount * 100 / StarterDeck.entries.size.coerceAtLeast(1)}%)"
                    SolitaireCollectionCategory.TOTEMS -> "${Totem.entries.size + CardCoating.entries.size} 种"
                    SolitaireCollectionCategory.ITEMS -> "${collectionPureItems.size} 种"
                    SolitaireCollectionCategory.PACKS -> "${BoosterPackType.entries.size} 种"
                    SolitaireCollectionCategory.BOSSES -> "${KingChallenge.entries.size} 位"
                    SolitaireCollectionCategory.BLESSINGS -> "${CrownBlessing.entries.size} 种"
                }
                Text(
                    text = badgeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SolitaireGlowYellow
                )
            }
        }

        // Main Area with flicker-free state transition
        AnimatedContent(
            targetState = selectedCategory,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    val spec = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
                    fadeIn(spec) togetherWith fadeOut(tween(140, easing = FastOutSlowInEasing))
                }
            },
            label = "collection_hub_switch"
        ) { animCategory ->
            if (animCategory == null) {
                CollectionHubGrid(
                    unlockedPerkCount = unlockedPerkCount,
                    totalPerkCount = totalPerkCount,
                    unlockedDeckCount = unlockedDeckCount,
                    newPerkCount = newPerkCount,
                    reduceMotion = reduceMotion,
                    onOpenPerkSolidex = onOpenPerkSolidex,
                    onSelectCategory = { cat ->
                        currentPage = 0
                        selectedCategory = cat
                    }
                )
            } else {
                CollectionCategoryBrowser(
                    category = animCategory,
                    currentPage = currentPage,
                    reduceMotion = reduceMotion,
                    onPageChange = { currentPage = it },
                    onSelectIndex = { detailIndex = it }
                )
            }
        }

    }

    val activeCategory = selectedCategory
    val activeDetailIdx = detailIndex
    if (activeCategory != null && activeDetailIdx != null) {
        val detailPool = remember(activeCategory) { collectionDetailItems(activeCategory) }
        if (detailPool.isNotEmpty()) {
            val safeIdx = activeDetailIdx.coerceIn(0, detailPool.lastIndex)
            CollectionDetailDialog(
                items = detailPool,
                currentIndex = safeIdx,
                reduceMotion = reduceMotion,
                onSelectIndex = { nextIdx ->
                    detailIndex = nextIdx
                    currentPage = nextIdx / activeCategory.pageSize
                },
                onDismiss = { detailIndex = null }
            )
        }
    }
    }
}

@Composable
private fun CollectionHubGrid(
    unlockedPerkCount: Int,
    totalPerkCount: Int,
    unlockedDeckCount: Int,
    newPerkCount: Int,
    reduceMotion: Boolean = false,
    onOpenPerkSolidex: () -> Unit,
    onSelectCategory: (SolitaireCollectionCategory) -> Unit
) {
    val perkPct = (unlockedPerkCount * 100) / totalPerkCount.coerceAtLeast(1)
    val deckPct = (unlockedDeckCount * 100) / StarterDeck.entries.size.coerceAtLeast(1)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Column (Balatro-inspired balanced 2-column illustrated hierarchy)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CollectionHubTile(
                    title = "技能卡",
                    countLabel = "$unlockedPerkCount/$totalPerkCount · $perkPct%",
                    subtitle = "翻页图鉴",
                    artKind = CollectionHubArtKind.PERKS,
                    accent = Color(0xFFEF3455),
                    cardBg = Color(0xDF1A1F26),
                    titleColor = Color.White,
                    subColor = SolitaireGlowYellow,
                    showNewBadge = newPerkCount > 0,
                    reduceMotion = reduceMotion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                    onClick = onOpenPerkSolidex
                )
                CollectionHubTile(
                    title = "牌组",
                    countLabel = "$unlockedDeckCount/${StarterDeck.entries.size} · $deckPct%",
                    subtitle = "起始构筑",
                    artKind = CollectionHubArtKind.DECKS,
                    accent = Color(0xFF14B8A6),
                    cardBg = Color(0xCC151B22),
                    titleColor = Color.White,
                    subColor = Color(0xFF5EEAD4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.DECKS) }
                )
                CollectionHubTile(
                    title = "盲盒卡包",
                    countLabel = "${BoosterPackType.entries.size} / ${BoosterPackType.entries.size}",
                    subtitle = "3 选 1 补给",
                    artKind = CollectionHubArtKind.PACKS,
                    accent = Color(0xFFA855F7),
                    cardBg = Color(0xCC151B22),
                    titleColor = Color.White,
                    subColor = Color(0xFFD8B4FE),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.PACKS) }
                )
            }

            // Right Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CollectionHubTile(
                    title = "卡牌强化",
                    countLabel = "${Totem.entries.size + CardCoating.entries.size} / ${Totem.entries.size + CardCoating.entries.size}",
                    subtitle = "图腾与镀膜",
                    artKind = CollectionHubArtKind.TOTEMS,
                    accent = Color(0xFFF59E0B),
                    cardBg = Color(0xCC151B22),
                    titleColor = Color.White,
                    subColor = Color(0xFFFCD34D),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.TOTEMS) }
                )
                CollectionHubTile(
                    title = "道具",
                    countLabel = "${collectionPureItems.size} / ${collectionPureItems.size}",
                    subtitle = "单次牌桌干预",
                    artKind = CollectionHubArtKind.ITEMS,
                    accent = Color(0xFF3B82F6),
                    cardBg = Color(0xCC151B22),
                    titleColor = Color.White,
                    subColor = Color(0xFF93C5FD),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.ITEMS) }
                )
                CollectionHubTile(
                    title = "国王挑战",
                    countLabel = "${KingChallenge.entries.size} / ${KingChallenge.entries.size}",
                    subtitle = "Boss 规则与台词",
                    artKind = CollectionHubArtKind.BOSSES,
                    accent = Color(0xFFE11D48),
                    cardBg = Color(0xDF33131E),
                    titleColor = Color.White,
                    subColor = Color(0xFFFDE047),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.BOSSES) }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        CollectionHubTile(
            title = "王冠祝福",
            countLabel = "${CrownBlessing.entries.size} / ${CrownBlessing.entries.size}",
            subtitle = "击败国王全局增益",
            artKind = CollectionHubArtKind.BLESSINGS,
            accent = Color(0xFFF59E0B),
            cardBg = Color(0xDF261D12),
            titleColor = Color.White,
            subColor = SolitaireGlowYellow,
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp),
            onClick = { onSelectCategory(SolitaireCollectionCategory.BLESSINGS) }
        )
        }
    }
}

private enum class CollectionHubArtKind {
    PERKS, DECKS, PACKS, TOTEMS, ITEMS, BOSSES, BLESSINGS
}

@Composable
private fun CollectionHubTile(
    title: String,
    countLabel: String,
    subtitle: String,
    artKind: CollectionHubArtKind,
    accent: Color,
    cardBg: Color,
    titleColor: Color,
    subColor: Color,
    showNewBadge: Boolean = false,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.97f else 1f,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.62f, stiffness = 520f),
        label = "hub_card_scale"
    )
    val artScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 1.04f else 1f,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.58f, stiffness = 460f),
        label = "hub_art_scale"
    )
    val textScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.99f else 1f,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.65f, stiffness = 520f),
        label = "hub_text_scale"
    )
    val newPulseAlpha = if (showNewBadge && !reduceMotion) {
        val inf = rememberInfiniteTransition(label = "hub_new_pulse")
        inf.animateFloat(
            initialValue = 0.52f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hub_new_alpha"
        ).value
    } else if (showNewBadge) 0.9f else 0f

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(
                width = if (showNewBadge) 1.6.dp else 1.dp,
                color = if (showNewBadge) SolitaireGlowYellow.copy(alpha = newPulseAlpha) else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Subtle thematic glow + bespoke miniature illustration on the right side
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = accent.copy(alpha = 0.22f),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width * 0.84f, size.height * 0.34f)
            )
            drawCircle(
                color = accent.copy(alpha = 0.11f),
                radius = size.minDimension * 0.88f,
                center = Offset(size.width * 0.90f, size.height * 0.28f)
            )
        }

        CollectionHubIllustration(
            kind = artKind,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 6.dp)
                .graphicsLayer {
                    scaleX = artScale
                    scaleY = artScale
                }
                .size(
                    width = 76.dp,
                    height = if (artKind == CollectionHubArtKind.PERKS || artKind == CollectionHubArtKind.BOSSES) 84.dp else 68.dp
                )
        )

        if (showNewBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 10.dp)
                    .graphicsLayer { alpha = newPulseAlpha }
                    .clip(CircleShape)
                    .background(Color(0xFFEF3455))
                    .border(1.dp, SolitaireGlowYellow, CircleShape)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "NEW!",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .graphicsLayer {
                    scaleX = textScale
                    scaleY = textScale
                }
                .padding(start = 14.dp, end = 12.dp, bottom = 13.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = titleColor
            )
            Text(
                text = countLabel,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = subColor
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = titleColor.copy(alpha = 0.66f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CollectionHubIllustration(
    kind: CollectionHubArtKind,
    modifier: Modifier = Modifier
) {
    when (kind) {
        CollectionHubArtKind.PERKS -> {
            // 3 fanned miniature skill cards (gold, crimson, cream) with crisp emblem dots
            Box(modifier = modifier) {
                MiniArtCardShell(
                    bg = Color(0xFF0EA5E9),
                    rotation = -17f,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 2.dp, y = 4.dp)
                        .size(34.dp, 48.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(Color.White.copy(alpha = 0.90f), radius = size.minDimension * 0.22f)
                    }
                }
                MiniArtCardShell(
                    bg = Color(0xFFEF3455),
                    rotation = 16f,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-2).dp, y = 6.dp)
                        .size(34.dp, 48.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width * 0.5f, size.height * 0.5f)
                        val r = size.minDimension * 0.24f
                        val p = Path().apply {
                            moveTo(c.x, c.y - r)
                            lineTo(c.x + r, c.y)
                            lineTo(c.x, c.y + r)
                            lineTo(c.x - r, c.y)
                            close()
                        }
                        drawPath(p, Color(0xFFFDE047))
                    }
                }
                MiniArtCardShell(
                    bg = Color(0xFFFEF9E7),
                    rotation = -1f,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-3).dp)
                        .size(38.dp, 54.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        drawRect(Color(0xFFB91C1C), topLeft = Offset(cx - 2.dp.toPx(), 0f), size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height))
                        drawCircle(Color(0xFFB91C1C), radius = 10.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(Color(0xFFFDE047), radius = 5.5.dp.toPx(), center = Offset(cx, cy))
                    }
                }
            }
        }

        CollectionHubArtKind.DECKS -> {
            // 3 fanned diamond-lattice card backs matching the table decks
            Box(modifier = modifier) {
                MiniDeckBackCard(Color(0xFFBE123C), -18f, Modifier.align(Alignment.CenterStart).offset(x = 2.dp, y = 5.dp).size(30.dp, 42.dp))
                MiniDeckBackCard(Color(0xFFB45309), 15f, Modifier.align(Alignment.CenterEnd).offset(x = (-3).dp, y = 4.dp).size(30.dp, 42.dp))
                MiniDeckBackCard(Color(0xFF0F766E), -2f, Modifier.align(Alignment.Center).offset(y = (-2).dp).size(32.dp, 45.dp))
            }
        }

        CollectionHubArtKind.PACKS -> {
            // Foil booster pack pouch with golden peeking card & sparkle dots
            Box(modifier = modifier) {
                MiniArtCardShell(
                    bg = Color(0xFFFDE047),
                    rotation = 12f,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(x = 6.dp, y = 0.dp)
                        .size(28.dp, 38.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(Color(0xFF9333EA), radius = 5.dp.toPx())
                    }
                }
                Canvas(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = (-2).dp, y = (-2).dp)
                        .size(44.dp, 50.dp)
                        .graphicsLayer { rotationZ = -6f }
                ) {
                    val w = size.width
                    val h = size.height
                    // Foil pouch body
                    val body = Path().apply {
                        moveTo(0f, 5f); lineTo(w * 0.2f, 0f); lineTo(w * 0.4f, 5f)
                        lineTo(w * 0.6f, 0f); lineTo(w * 0.8f, 5f); lineTo(w, 0f)
                        lineTo(w, h); lineTo(w * 0.8f, h - 5f); lineTo(w * 0.6f, h)
                        lineTo(w * 0.4f, h - 5f); lineTo(w * 0.2f, h); lineTo(0f, h - 5f)
                        close()
                    }
                    drawPath(body, Color(0xFF7E22CE))
                    // Gloss stripe
                    val gloss = Path().apply {
                        moveTo(0f, h * 0.72f)
                        lineTo(w, h * 0.28f)
                        lineTo(w, h * 0.44f)
                        lineTo(0f, h * 0.88f)
                        close()
                    }
                    drawPath(gloss, Color.White.copy(alpha = 0.22f))
                    // Emblem circle
                    drawCircle(Color(0xFFFDE047), radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.52f))
                    drawCircle(Color(0xFF7E22CE), radius = w * 0.11f, center = Offset(w * 0.5f, h * 0.52f))
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(Color(0xFFF59E0B), radius = 2.6.dp.toPx(), center = Offset(size.width * 0.88f, size.height * 0.24f))
                    drawCircle(Color(0xFFC084FC), radius = 2.dp.toPx(), center = Offset(size.width * 0.16f, size.height * 0.20f))
                }
            }
        }

        CollectionHubArtKind.TOTEMS -> {
            // 3 layered totem emblems: gold diamond, glass prism, purple magic orb
            Canvas(modifier = modifier) {
                val cx = size.width * 0.54f
                val cy = size.height * 0.48f
                // Left glass prism
                val prism = Path().apply {
                    val px = cx - 18.dp.toPx(); val py = cy + 6.dp.toPx(); val r = 13.dp.toPx()
                    moveTo(px, py - r); lineTo(px + r * 0.9f, py); lineTo(px, py + r); lineTo(px - r * 0.9f, py); close()
                }
                drawPath(prism, Color(0xFF38BDF8))
                drawCircle(Color.White.copy(alpha = 0.55f), radius = 4.dp.toPx(), center = Offset(cx - 21.dp.toPx(), cy + 2.dp.toPx()))
                // Right magic orb
                drawCircle(Color(0xFFA855F7), radius = 12.5.dp.toPx(), center = Offset(cx + 16.dp.toPx(), cy + 8.dp.toPx()))
                drawCircle(Color.White.copy(alpha = 0.45f), radius = 3.5.dp.toPx(), center = Offset(cx + 12.dp.toPx(), cy + 4.dp.toPx()))
                // Center gold crest
                drawCircle(Color(0xFFF59E0B), radius = 16.dp.toPx(), center = Offset(cx, cy - 6.dp.toPx()))
                drawCircle(Color(0xFFFEF08A), radius = 10.5.dp.toPx(), center = Offset(cx, cy - 6.dp.toPx()))
                val star = Path().apply {
                    val r = 6.5.dp.toPx()
                    moveTo(cx, cy - 6.dp.toPx() - r)
                    lineTo(cx + r, cy - 6.dp.toPx())
                    lineTo(cx, cy - 6.dp.toPx() + r)
                    lineTo(cx - r, cy - 6.dp.toPx())
                    close()
                }
                drawPath(star, Color(0xFFB45309))
            }
        }

        CollectionHubArtKind.ITEMS -> {
            // 3 fanned miniature consumable cards matching in-game diagonal accent cards
            Box(modifier = modifier) {
                MiniItemArtCard(Color(0xFF0EA5E9), -16f, Modifier.align(Alignment.CenterStart).offset(x = 2.dp, y = 5.dp).size(29.dp, 40.dp))
                MiniItemArtCard(Color(0xFF10B981), 15f, Modifier.align(Alignment.CenterEnd).offset(x = (-3).dp, y = 4.dp).size(29.dp, 40.dp))
                MiniItemArtCard(Color(0xFF2563EB), -1f, Modifier.align(Alignment.Center).offset(y = (-2).dp).size(32.dp, 44.dp))
            }
        }

        CollectionHubArtKind.BOSSES -> {
            // Frameless crowned geometric King portrait emblem
            Canvas(modifier = modifier) {
                val cx = size.width * 0.56f
                val cy = size.height * 0.56f
                // Subtle golden halo ring
                drawCircle(Color(0xFFFDE047).copy(alpha = 0.16f), radius = 32.dp.toPx(), center = Offset(cx, cy - 4.dp.toPx()))
                // Cape shoulders
                val cape = Path().apply {
                    moveTo(cx - 24.dp.toPx(), cy + 24.dp.toPx())
                    lineTo(cx - 12.dp.toPx(), cy + 4.dp.toPx())
                    lineTo(cx + 12.dp.toPx(), cy + 4.dp.toPx())
                    lineTo(cx + 24.dp.toPx(), cy + 24.dp.toPx())
                    close()
                }
                drawPath(cape, Color(0xFFDC2626))
                // Collar
                drawCircle(Color.White, radius = 9.dp.toPx(), center = Offset(cx, cy + 6.dp.toPx()))
                // Beard & face
                drawRoundRect(
                    color = Color(0xFF8C7056),
                    topLeft = Offset(cx - 13.dp.toPx(), cy - 12.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(26.dp.toPx(), 20.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFFE7C7A5),
                    topLeft = Offset(cx - 10.dp.toPx(), cy - 10.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(20.dp.toPx(), 11.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
                // Eyes
                drawCircle(Color(0xFF1F2422), radius = 2.dp.toPx(), center = Offset(cx - 4.dp.toPx(), cy - 4.5.dp.toPx()))
                drawCircle(Color(0xFF1F2422), radius = 2.dp.toPx(), center = Offset(cx + 4.dp.toPx(), cy - 4.5.dp.toPx()))
                // 3-point golden crown
                val crown = Path().apply {
                    val base = cy - 11.dp.toPx()
                    moveTo(cx - 14.dp.toPx(), base)
                    lineTo(cx - 16.dp.toPx(), base - 13.dp.toPx())
                    lineTo(cx - 7.dp.toPx(), base - 6.dp.toPx())
                    lineTo(cx, base - 16.dp.toPx())
                    lineTo(cx + 7.dp.toPx(), base - 6.dp.toPx())
                    lineTo(cx + 16.dp.toPx(), base - 13.dp.toPx())
                    lineTo(cx + 14.dp.toPx(), base)
                    close()
                }
                drawPath(crown, Color(0xFFFBBF24))
                drawCircle(Color(0xFFEF4444), radius = 3.dp.toPx(), center = Offset(cx, cy - 16.dp.toPx()))
            }
        }

        CollectionHubArtKind.BLESSINGS -> {
            Canvas(modifier = modifier) {
                val cx = size.width * 0.54f
                val cy = size.height * 0.54f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SolitaireGlowYellow.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = 34.dp.toPx()
                    ),
                    radius = 34.dp.toPx(),
                    center = Offset(cx, cy)
                )
                val crown = Path().apply {
                    moveTo(cx - 22.dp.toPx(), cy + 12.dp.toPx())
                    lineTo(cx - 25.dp.toPx(), cy - 14.dp.toPx())
                    lineTo(cx - 10.dp.toPx(), cy - 1.dp.toPx())
                    lineTo(cx, cy - 20.dp.toPx())
                    lineTo(cx + 10.dp.toPx(), cy - 1.dp.toPx())
                    lineTo(cx + 25.dp.toPx(), cy - 14.dp.toPx())
                    lineTo(cx + 22.dp.toPx(), cy + 12.dp.toPx())
                    close()
                }
                drawPath(crown, SolitaireGlowYellow)
                drawRoundRect(
                    color = Color(0xFFF59E0B),
                    topLeft = Offset(cx - 22.dp.toPx(), cy + 14.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(44.dp.toPx(), 7.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx())
                )
                drawCircle(Color(0xFFFFFBEB), radius = 3.dp.toPx(), center = Offset(cx, cy - 21.dp.toPx()))
            }
        }
    }
}

@Composable
private fun MiniArtCardShell(
    bg: Color,
    rotation: Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = rotation }
            .shadow(3.dp, RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .background(bg),
        content = content
    )
}

@Composable
private fun MiniDeckBackCard(
    accent: Color,
    rotation: Float,
    modifier: Modifier = Modifier
) {
    MiniArtCardShell(bg = Color.White, rotation = rotation, modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize().padding(2.5.dp)) {
            drawRoundRect(
                color = accent,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val r = size.minDimension * 0.30f
            val d = Path().apply {
                moveTo(cx, cy - r); lineTo(cx + r, cy); lineTo(cx, cy + r); lineTo(cx - r, cy); close()
            }
            drawPath(d, Color.White.copy(alpha = 0.88f))
            val d2 = Path().apply {
                val r2 = r * 0.50f
                moveTo(cx, cy - r2); lineTo(cx + r2, cy); lineTo(cx, cy + r2); lineTo(cx - r2, cy); close()
            }
            drawPath(d2, accent)
        }
    }
}

@Composable
private fun MiniItemArtCard(
    accent: Color,
    rotation: Float,
    modifier: Modifier = Modifier
) {
    MiniArtCardShell(bg = Color.White, rotation = rotation, modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tri = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width, size.height * 0.38f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(tri, accent.copy(alpha = 0.88f))
            drawCircle(Color.White, radius = 8.5.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.48f))
            drawCircle(accent, radius = 5.5.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.48f))
            drawCircle(Color.White, radius = 2.6.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.48f))
        }
    }
}

@Composable
private fun CollectionCategoryBrowser(
    category: SolitaireCollectionCategory,
    currentPage: Int,
    reduceMotion: Boolean = false,
    onPageChange: (Int) -> Unit,
    onSelectIndex: (Int) -> Unit
) {
    val totalEntries = when (category) {
        SolitaireCollectionCategory.DECKS -> StarterDeck.entries.size
        SolitaireCollectionCategory.TOTEMS -> Totem.entries.size + CardCoating.entries.size
        SolitaireCollectionCategory.ITEMS -> collectionPureItems.size
        SolitaireCollectionCategory.PACKS -> BoosterPackType.entries.size
        SolitaireCollectionCategory.BOSSES -> KingChallenge.entries.size
        SolitaireCollectionCategory.BLESSINGS -> CrownBlessing.entries.size
    }
    val pageCount = ((totalEntries + category.pageSize - 1) / category.pageSize).coerceAtLeast(1)
    val safePage = currentPage.coerceIn(0, pageCount - 1)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Top)
    ) {
        // Open borderless showcase directly on the tabletop theme (matches Skill Solidex)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AnimatedContent(
                targetState = Triple(category, safePage, pageCount),
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        val forward = targetState.second >= initialState.second
                        val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
                            durationMillis = 240,
                            easing = FastOutSlowInEasing
                        )
                        val fadeInSpec = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)
                        val fadeOutSpec = tween<Float>(durationMillis = 150, easing = FastOutSlowInEasing)
                        val enter = slideInHorizontally(slideSpec) { w -> if (forward) w / 3 else -w / 3 } +
                            fadeIn(fadeInSpec)
                        val exit = slideOutHorizontally(slideSpec) { w -> if (forward) -w / 3 else w / 3 } +
                            fadeOut(fadeOutSpec)
                        (enter togetherWith exit) using SizeTransform(clip = true)
                    }
                },
                label = "collection_page_flip"
            ) { (animCat, animPage, _) ->
                val startIdx = animPage * animCat.pageSize
                val endIdx = (startIdx + animCat.pageSize).coerceAtMost(
                    when (animCat) {
                        SolitaireCollectionCategory.DECKS -> StarterDeck.entries.size
                        SolitaireCollectionCategory.TOTEMS -> Totem.entries.size + CardCoating.entries.size
                        SolitaireCollectionCategory.ITEMS -> collectionPureItems.size
                        SolitaireCollectionCategory.PACKS -> BoosterPackType.entries.size
                        SolitaireCollectionCategory.BOSSES -> KingChallenge.entries.size
        SolitaireCollectionCategory.BLESSINGS -> CrownBlessing.entries.size
                    }
                )
                val cols = if (animCat == SolitaireCollectionCategory.BOSSES ||
                    animCat == SolitaireCollectionCategory.DECKS ||
                    animCat == SolitaireCollectionCategory.PACKS
                ) 2 else 3
                val rows = ((endIdx - startIdx) + cols - 1) / cols

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (c in 0 until cols) {
                                val idx = startIdx + r * cols + c
                                if (idx < endIdx) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        when (animCat) {
                                            SolitaireCollectionCategory.DECKS -> {
                                                val deck = StarterDeck.entries.sortedBy { SolitaireRoguelikeEngine.requiredRankForDeck(it) }[idx]
                                                CollectionDeckCard(deck) { onSelectIndex(idx) }
                                            }
                                            SolitaireCollectionCategory.TOTEMS -> {
                                                if (idx < Totem.entries.size) {
                                                    val totem = Totem.entries[idx]
                                                    CollectionTotemCard(totem) { onSelectIndex(idx) }
                                                } else {
                                                    val coating = CardCoating.entries[idx - Totem.entries.size]
                                                    CollectionCoatingCard(coating) { onSelectIndex(idx) }
                                                }
                                            }
                                            SolitaireCollectionCategory.ITEMS -> {
                                                val item = collectionPureItems[idx]
                                                CollectionPowerItemCard(item) { onSelectIndex(idx) }
                                            }
                                            SolitaireCollectionCategory.PACKS -> {
                                                val pack = BoosterPackType.entries[idx]
                                                CollectionPackCard(pack) { onSelectIndex(idx) }
                                            }
                                            SolitaireCollectionCategory.BOSSES -> {
                                                val boss = KingChallenge.entries[idx]
                                                val (rank, accent, _) = collectionBossMeta(boss)
                                                CollectionBossCard(boss, rank, accent) { onSelectIndex(idx) }
                                            }
                                            SolitaireCollectionCategory.BLESSINGS -> {
                                                val blessing = CrownBlessing.entries[idx]
                                                CollectionBlessingCard(blessing) { onSelectIndex(idx) }
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom-pinned dark translucent pagination bar (matching Skill Solidex)
        if (pageCount > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val canPrev = safePage > 0
                val canNext = safePage < pageCount - 1
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(if (canPrev) Color.Black.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.05f))
                        .border(
                            width = 1.dp,
                            color = if (canPrev) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.10f),
                            shape = CircleShape
                        )
                        .clickable(enabled = canPrev) { onPageChange(safePage - 1) }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "‹ 上一页",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (canPrev) Color.White.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.34f)
                    )
                }
                Text(
                    text = "第 ${safePage + 1} / $pageCount 页",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(if (canNext) Color.Black.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.05f))
                        .border(
                            width = 1.dp,
                            color = if (canNext) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.10f),
                            shape = CircleShape
                        )
                        .clickable(enabled = canNext) { onPageChange(safePage + 1) }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "下一页 ›",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (canNext) Color.White.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.34f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionDeckCard(deck: StarterDeck, onClick: () -> Unit) {
    val accent = collectionDeckAccent(deck)
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        SolitaireBlueCardBack(
            modifier = Modifier
                .width(46.dp)
                .height(64.dp),
            stackLayers = 1,
            backColor = accent
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = deck.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = deck.desc,
                fontSize = 9.5.sp,
                color = Color.White.copy(alpha = 0.72f),
                lineHeight = 13.sp,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CollectionTotemCard(totem: Totem, onClick: () -> Unit) {
    val (c1, c2) = collectionTotemColors(totem)
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(0.74f)
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xFFF6EFE0))
        ) {
            // Top-left rank & suit preview
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 5.dp, top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "A",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = SolitaireDialogInkDark,
                    lineHeight = 11.sp
                )
                Text(
                    text = "♠",
                    fontSize = 10.sp,
                    color = SolitaireDialogInkDark,
                    lineHeight = 10.sp
                )
            }
            // Corner Totem Badge — unified vector Canvas emblem matching gameplay cards
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(20.dp)
            ) {
                drawTotemBadgeGlyph(
                    totem = totem,
                    cx = size.width * 0.5f,
                    cy = size.height * 0.5f,
                    radius = size.minDimension * 0.48f
                )
            }
            // Center enlarged vector emblem preview
            Canvas(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 8.dp)
                    .size(34.dp)
            ) {
                drawTotemBadgeGlyph(
                    totem = totem,
                    cx = size.width * 0.5f,
                    cy = size.height * 0.5f,
                    radius = size.minDimension * 0.48f
                )
            }
        }
        Text(
            text = "${totem.title}图腾",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = collectionTotemTag(totem),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = SolitaireGlowYellow,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun collectionCoatingColors(coating: CardCoating): Pair<Color, Color> = when (coating) {
    CardCoating.FOIL -> Color(0xFFF59E0B) to Color(0xFFFEF08A)
    CardCoating.HOLO -> Color(0xFF8B5CF6) to Color(0xFFEC4899)
    CardCoating.ELECTRIC -> Color(0xFF0EA5E9) to Color(0xFF38BDF8)
    CardCoating.SHIFTER -> Color(0xFF10B981) to Color(0xFF34D399)
}

@Composable
private fun CoatingVectorGlyph(
    coating: CardCoating,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.44f
        when (coating) {
            CardCoating.FOIL -> {
                // Crisp centered 4-point star
                val star = Path().apply {
                    moveTo(cx, cy - r)
                    quadraticTo(cx + r * 0.16f, cy - r * 0.16f, cx + r, cy)
                    quadraticTo(cx + r * 0.16f, cy + r * 0.16f, cx, cy + r)
                    quadraticTo(cx - r * 0.16f, cy + r * 0.16f, cx - r, cy)
                    quadraticTo(cx - r * 0.16f, cy - r * 0.16f, cx, cy - r)
                    close()
                }
                drawPath(star, color = Color.White)
            }
            CardCoating.HOLO -> {
                // Centered nested prism diamond
                val outer = Path().apply {
                    moveTo(cx, cy - r * 0.94f)
                    lineTo(cx + r * 0.94f, cy)
                    lineTo(cx, cy + r * 0.94f)
                    lineTo(cx - r * 0.94f, cy)
                    close()
                }
                val inner = Path().apply {
                    moveTo(cx, cy - r * 0.40f)
                    lineTo(cx + r * 0.40f, cy)
                    lineTo(cx, cy + r * 0.40f)
                    lineTo(cx - r * 0.40f, cy)
                    close()
                }
                drawPath(
                    outer,
                    color = Color.White,
                    style = Stroke(width = (r * 0.24f).coerceAtLeast(1.6.dp.toPx()), join = StrokeJoin.Miter)
                )
                drawPath(inner, color = Color.White)
            }
            CardCoating.ELECTRIC -> {
                // Centered pure-white lightning bolt
                val bolt = Path().apply {
                    moveTo(cx + r * 0.12f, cy - r * 0.96f)
                    lineTo(cx - r * 0.58f, cy + r * 0.08f)
                    lineTo(cx - r * 0.02f, cy + r * 0.08f)
                    lineTo(cx - r * 0.16f, cy + r * 0.96f)
                    lineTo(cx + r * 0.58f, cy - r * 0.12f)
                    lineTo(cx + r * 0.02f, cy - r * 0.12f)
                    close()
                }
                drawPath(bolt, color = Color.White)
            }
            CardCoating.SHIFTER -> {
                // Centered circular refresh arrow
                val arcR = r * 0.72f
                val strokeW = (r * 0.26f).coerceAtLeast(1.8.dp.toPx())
                drawArc(
                    color = Color.White,
                    startAngle = -55f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(cx - arcR, cy - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                // Arrowhead at top-right tip of the arc (-55 deg)
                val tipX = cx + arcR * kotlin.math.cos(Math.toRadians(-55.0)).toFloat()
                val tipY = cy + arcR * kotlin.math.sin(Math.toRadians(-55.0)).toFloat()
                val arrow = Path().apply {
                    moveTo(tipX + r * 0.14f, tipY + r * 0.10f)
                    lineTo(tipX + r * 0.20f, tipY - r * 0.34f)
                    lineTo(tipX - r * 0.24f, tipY - r * 0.14f)
                    close()
                }
                drawPath(arrow, color = Color.White)
            }
        }
    }
}

private fun collectionCoatingTag(coating: CardCoating): String = when (coating) {
    CardCoating.FOIL -> "+15底分"
    CardCoating.HOLO -> "+0.35倍率"
    CardCoating.ELECTRIC -> "邻牌+12"
    CardCoating.SHIFTER -> "点数+1"
}

@Composable
private fun CollectionCoatingCard(
    coating: CardCoating,
    onClick: () -> Unit
) {
    val (c1, c2) = collectionCoatingColors(coating)
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.24f))
            .border(1.dp, c1.copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(0.74f)
                .clip(RoundedCornerShape(9.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFF6EFE0), c2.copy(alpha = 0.28f), Color(0xFFF6EFE0))))
                .border(1.4.dp, Brush.linearGradient(listOf(c1, c2)), RoundedCornerShape(9.dp))
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 5.dp, top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "A",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = SolitaireDialogInkDark,
                    lineHeight = 11.sp
                )
                Text(
                    text = "♠",
                    fontSize = 10.sp,
                    color = SolitaireDialogInkDark,
                    lineHeight = 10.sp
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 8.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(c1, c2))),
                contentAlignment = Alignment.Center
            ) {
                CoatingVectorGlyph(
                    coating = coating,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = "${coating.title}镀膜",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = collectionCoatingTag(coating),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = c2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CollectionPowerItemCard(item: PowerItemType, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick)
            .padding(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        SolitairePowerItemArtCard(
            item = item,
            cornerRadius = 8.dp,
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .aspectRatio(0.72f)
        )
        Text(
            text = item.shortTitle,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            SolitaireCoinIcon(size = 11.dp)
            Text(
                text = "${item.cost}",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SolitaireGlowYellow
            )
        }
    }
}

@Composable
private fun CollectionPackCard(pack: BoosterPackType, onClick: () -> Unit) {
    val isPerk = pack == BoosterPackType.PERK_PACK
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SolitaireBoosterPackArtCard(
            isPerkPack = isPerk,
            modifier = Modifier
                .width(74.dp)
                .height(102.dp)
        )
        Text(
            text = pack.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            maxLines = 1
        )
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.32f))
                .padding(horizontal = 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SolitaireCoinIcon(size = 12.dp)
            Text(
                text = "${pack.cost}",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SolitaireGlowYellow
            )
            Text(
                text = "· 跳过 +${pack.skipRefund}",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun CollectionBossCard(
    boss: KingChallenge,
    rank: Int,
    accent: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
        ) {
            BossUniquePortrait(
                boss = boss,
                rank = rank,
                accent = accent,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(accent)
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (rank == 13) "K" else "Q",
                    fontSize = 9.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = boss.title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = boss.desc,
                fontSize = 9.5.sp,
                color = Color.White.copy(alpha = 0.72f),
                lineHeight = 13.sp,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CollectionDetailDialog(
    items: List<CollectionDetailItem>,
    currentIndex: Int,
    reduceMotion: Boolean,
    onSelectIndex: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val safeIndex = currentIndex.coerceIn(0, items.lastIndex)
    val item = items[safeIndex]
    val haptic = LocalHapticFeedback.current
    val cardEnterScale = remember { Animatable(1f) }
    val cardSlideX = remember { Animatable(0f) }
    var swipeDirection by remember { mutableIntStateOf(0) }
    var liveDragX by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(safeIndex, reduceMotion) {
        if (reduceMotion) {
            cardEnterScale.snapTo(1f)
            cardSlideX.snapTo(0f)
            swipeDirection = 0
        } else {
            val dir = swipeDirection
            swipeDirection = 0
            cardEnterScale.snapTo(if (dir == 0) 0.86f else 0.92f)
            cardSlideX.snapTo(dir * 64f)
            launch {
                cardSlideX.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.76f,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            cardEnterScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(115f)
            .background(Color(0xEE14161D))
            .pointerInput(safeIndex, items.size, reduceMotion) {
                if (items.size > 1) {
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = {
                            totalDrag = 0f
                            liveDragX = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            totalDrag += dragAmount
                            if (!reduceMotion) {
                                liveDragX = totalDrag.coerceIn(-90f, 90f)
                            }
                        },
                        onDragCancel = {
                            liveDragX = 0f
                        },
                        onDragEnd = {
                            liveDragX = 0f
                            val threshold = 56.dp.toPx()
                            if (kotlin.math.abs(totalDrag) > threshold) {
                                val nextIdx = if (totalDrag < 0f) {
                                    swipeDirection = 1
                                    (safeIndex + 1) % items.size
                                } else {
                                    swipeDirection = -1
                                    (safeIndex - 1 + items.size) % items.size
                                }
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectIndex(nextIdx)
                            }
                        }
                    )
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        // Top-left diagonal category ribbon matching Skill Card inspect overlay
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-42).dp, y = 34.dp)
                .rotate(-38f)
                .width(196.dp)
                .background(item.accent)
                .padding(vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.ribbonLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 0.8.sp,
                maxLines = 1
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Centered enlarged card + title + badge + desc + prev/next controls (animated identically to Skill Card overlay)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .graphicsLayer {
                        scaleX = cardEnterScale.value
                        scaleY = cardEnterScale.value
                        translationX = cardSlideX.value + liveDragX * 0.45f
                        rotationZ = if (reduceMotion) 0f else (liveDragX / 90f) * 4.5f
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                when {
                    item.bossType != null && item.bossRank != null -> {
                        BossUniquePortrait(
                            boss = item.bossType,
                            rank = item.bossRank,
                            accent = item.accent,
                            modifier = Modifier
                                .size(144.dp, 156.dp)
                                .shadow(16.dp, RoundedCornerShape(18.dp))
                        )
                    }
                    item.itemType != null -> {
                        SolitairePowerItemArtCard(
                            item = item.itemType,
                            cornerRadius = 16.dp,
                            modifier = Modifier
                                .size(140.dp, 196.dp)
                                .shadow(18.dp, RoundedCornerShape(16.dp))
                        )
                    }
                    item.totem != null -> {
                        val (c1, _) = collectionTotemColors(item.totem)
                        Box(
                            modifier = Modifier
                                .size(134.dp, 184.dp)
                                .shadow(18.dp, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFFF6EFE0))
                                .border(2.dp, c1.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 12.dp, top = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "A",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = SolitaireDialogInkDark,
                                    lineHeight = 18.sp
                                )
                                Text(
                                    text = "♠",
                                    fontSize = 16.sp,
                                    color = SolitaireDialogInkDark,
                                    lineHeight = 16.sp
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .size(30.dp)
                            ) {
                                drawTotemBadgeGlyph(
                                    totem = item.totem,
                                    cx = size.width * 0.5f,
                                    cy = size.height * 0.5f,
                                    radius = size.minDimension * 0.48f
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(top = 14.dp)
                                    .size(62.dp)
                            ) {
                                drawTotemBadgeGlyph(
                                    totem = item.totem,
                                    cx = size.width * 0.5f,
                                    cy = size.height * 0.5f,
                                    radius = size.minDimension * 0.48f
                                )
                            }
                        }
                    }
                    item.coating != null -> {
                        val (c1, c2) = collectionCoatingColors(item.coating)
                        Box(
                            modifier = Modifier
                                .size(134.dp, 184.dp)
                                .shadow(18.dp, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFFF6EFE0), c2.copy(alpha = 0.30f), Color(0xFFF6EFE0))))
                                .border(2.2.dp, Brush.linearGradient(listOf(c1, c2)), RoundedCornerShape(18.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 12.dp, top = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "A",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = SolitaireDialogInkDark,
                                    lineHeight = 18.sp
                                )
                                Text(
                                    text = "♠",
                                    fontSize = 16.sp,
                                    color = SolitaireDialogInkDark,
                                    lineHeight = 16.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(top = 14.dp)
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(c1, c2))),
                                contentAlignment = Alignment.Center
                            ) {
                                CoatingVectorGlyph(
                                    coating = item.coating,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                    item.badge.startsWith("盲盒卡包") -> {
                        SolitaireBoosterPackArtCard(
                            isPerkPack = item.title.contains("技能"),
                            modifier = Modifier.size(164.dp, 224.dp)
                        )
                    }
                    item.badge == "起始牌组" -> {
                        SolitaireBlueCardBack(
                            modifier = Modifier.size(148.dp, 206.dp),
                            cornerRadius = 14.dp,
                            stackLayers = 2,
                            backColor = item.accent
                        )
                    }
                    item.blessing != null -> {
                        val (accent, bgTop, bgBottom) = crownBlessingVisuals(item.blessing)
                        Box(
                            modifier = Modifier
                                .size(134.dp, 184.dp)
                                .shadow(18.dp, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.verticalGradient(listOf(bgTop, bgBottom))),
                            contentAlignment = Alignment.Center
                        ) {
                            SolitaireCrownBlessingGlyph(
                                blessing = item.blessing,
                                accent = accent,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(134.dp, 184.dp)
                                .shadow(18.dp, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(item.accent, item.accent.copy(alpha = 0.65f))
                                    )
                                )
                                .border(2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.title.take(1),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = item.title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(item.accent.copy(alpha = 0.88f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = item.badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                item.quote?.let { quote ->
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "「${quote.trim().removePrefix("「").removeSuffix("」")}」",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SolitaireGlowYellow.copy(alpha = 0.90f),
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = buildHighlightedCardDesc(item.desc),
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                    lineHeight = 23.sp
                )

                item.extra?.let { extra ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = extra,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.62f),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }

                if (items.size > 1) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "‹ 上一张",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                .clickable {
                                    swipeDirection = -1
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectIndex((safeIndex - 1 + items.size) % items.size)
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                        Text(
                            text = "${safeIndex + 1} / ${items.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.62f)
                        )
                        Text(
                            text = "下一张 ›",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                .clickable {
                                    swipeDirection = 1
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectIndex((safeIndex + 1) % items.size)
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Single centered bottom Close pill
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 36.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "关闭",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

private fun collectionDeckAccent(deck: StarterDeck): Color = when (deck) {
    StarterDeck.CLASSIC -> Color(0xFF0F766E)
    StarterDeck.ALCHEMIST -> Color(0xFFB45309)
    StarterDeck.TRICKSTER -> Color(0xFF7E22CE)
    StarterDeck.GAMBLER -> Color(0xFFBE123C)
    StarterDeck.ROYAL -> Color(0xFFCA8A04)
    StarterDeck.ECHO -> Color(0xFF2563EB)
    StarterDeck.HALF_DECK -> Color(0xFF059669)
    StarterDeck.FACE_DOWN -> Color(0xFF4338CA)
}

private fun collectionTotemColors(totem: Totem): Pair<Color, Color> = when (totem) {
    Totem.GOLD -> Color(0xFFD97706) to Color(0xFF92400E)
    Totem.GLASS -> Color(0xFF0284C7) to Color(0xFF0369A1)
    Totem.ECHO -> Color(0xFF059669) to Color(0xFF065F46)
    Totem.IRON -> Color(0xFF475569) to Color(0xFF1E293B)
    Totem.MAGIC -> Color(0xFF9333EA) to Color(0xFF6B21A8)
    Totem.CLONE -> Color(0xFF0D9488) to Color(0xFF115E59)
    Totem.LUCKY -> Color(0xFF16A34A) to Color(0xFF166534)
    Totem.REFRESHER -> Color(0xFF0891B2) to Color(0xFF155E75)
    Totem.MYSTERY -> Color(0xFF334155) to Color(0xFF0F172A)
}

private fun collectionTotemTag(totem: Totem): String = when (totem) {
    Totem.GOLD -> "+10 分 / +1 金币"
    Totem.GLASS -> "倍率 ×1.35"
    Totem.ECHO -> "额外结算 1 次"
    Totem.IRON -> "+20 底分"
    Totem.MAGIC -> "30% 产随机道具"
    Totem.CLONE -> "链尾复制同点数"
    Totem.LUCKY -> "35% +3金/同点+4"
    Totem.REFRESHER -> "返重洗 / 翻暗牌"
    Totem.MYSTERY -> "随机复刻 4 图腾"
}

private fun collectionTotemDesc(totem: Totem): String = when (totem) {
    Totem.GOLD -> "挂载后，结算该牌时额外提供 +10 基础底分并产出 +1 金币。"
    Totem.GLASS -> "挂载后，结算该牌时使当前牌叠倍率 ×1.35。"
    Totem.ECHO -> "挂载后，该牌在一次结算中额外重新触发 1 次。"
    Totem.IRON -> "挂载后，结算该牌时稳定提供 +20 基础底分。"
    Totem.MAGIC -> "挂载后，结算该牌时基础 +8 底分，并有 30% 概率向道具栏塞入 1 张随机道具。"
    Totem.CLONE -> "挂载后，结算该牌时基础 +10 底分；若它是本列长链终点，则额外复制 1 张同点数背面牌入牌库。"
    Totem.LUCKY -> "挂载后，结算该牌时基础 +6 底分，并有 35% 概率立刻获得 +3 金币，并永久强化同点数牌 +4 底分。"
    Totem.REFRESHER -> "挂载后，结算该牌时基础 +6 底分，返还 1 次免费重洗额度并额外翻开牌桌 1 张暗牌。"
    Totem.MYSTERY -> "挂载后，结算该牌时触发惊喜效果，随机复刻金边、玻璃、铁盾或幸运图腾的强力加成。"
}

private fun collectionBossMeta(boss: KingChallenge): Triple<Int, Color, String> = when (boss) {
    KingChallenge.RED_TYRANT -> Triple(
        13,
        SolitaireCardRed,
        "「红牌未免太嚣张了，本关所有红色牌的基础底分通通减半！」"
    )
    KingChallenge.SHADOW_TABLE -> Triple(
        12,
        SolitaireCardBlack,
        "「全翻明牌哪有悬念？开局每列最底下给你扣上暗牌！」"
    )
    KingChallenge.SHORT_CHAIN_TAX -> Triple(
        13,
        SolitaireCardBlack,
        "「小打小闹可不算本事——长度不足 4 张的牌链不计分！」"
    )
    KingChallenge.LOCKED_COLUMN -> Triple(
        12,
        SolitaireCardRed,
        "「先别碰第 6 列！乖乖结算 1 次，本宫才帮你解锁。」"
    )
    KingChallenge.HIGH_ULTIMATUM -> Triple(
        13,
        Color(0xFFB45309),
        "「想要额外 +8 金币？先把本关目标分提高到 ×1.4 吧！」"
    )
    KingChallenge.NO_TENS -> Triple(
        13,
        Color(0xFF475569),
        "「我觉得数字 10 太碍眼了——本关把牌库里的 10 全部拿走！」"
    )
    KingChallenge.BLACK_TYRANT -> Triple(
        13,
        SolitaireCardBlack,
        "「黑桃和梅花风头太盛了，本关所有黑色牌基础底分减半！」"
    )
    KingChallenge.ASCENDING_ORDER -> Triple(
        12,
        Color(0xFF0F766E),
        "「倒着叠牌玩腻了吧？本关改成点数升序（5→6→7）！」"
    )
    KingChallenge.SAME_COLOR_OATH -> Triple(
        12,
        Color(0xFF7E22CE),
        "「异色太乱了，本关必须红叠红、黑叠黑！」"
    )
    KingChallenge.MISER_TAX -> Triple(
        13,
        Color(0xFF9A3412),
        "「结算机会先扣你 1 次！不过撑过去的话额外赏你 +6 金币。」"
    )
    KingChallenge.BAN_ACES -> Triple(
        13,
        Color(0xFFB91C1C),
        "「本王已没收所有 A！想保住王牌？提前用变点卡藏好吧！」"
    )
    KingChallenge.SEALED_PERK -> Triple(
        12,
        Color(0xFF6D28D9),
        "「头号技能卡太耀眼了——本关先由本宫替你封印起来！」"
    )
}


@Composable
private fun BossSpeechBubble(
    quote: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = -1.2f }
            .padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Seamless upward pointer tail aimed at the Boss portrait
        Canvas(
            modifier = Modifier
                .size(width = 18.dp, height = 9.dp)
        ) {
            val tail = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width * 0.44f, 0f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(tail, color = Color.White)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = accent.copy(alpha = 0.16f),
                    spotColor = accent.copy(alpha = 0.22f)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "“",
                fontSize = 36.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Black,
                color = accent.copy(alpha = 0.22f),
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                modifier = Modifier.align(Alignment.TopStart)
            )
            Text(
                text = quote,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = SolitaireDialogInkDark,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            )
            Text(
                text = "”",
                fontSize = 28.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Black,
                color = accent.copy(alpha = 0.18f),
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
private fun BossUniquePortrait(
    boss: KingChallenge,
    rank: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val bgTop = accent.copy(alpha = 0.20f)
    val bgBot = Color(0xFFF6EFE0)
    val propGlyph = when (boss) {
        KingChallenge.RED_TYRANT -> "♥"
        KingChallenge.SHADOW_TABLE -> "☾"
        KingChallenge.SHORT_CHAIN_TAX -> "✂"
        KingChallenge.LOCKED_COLUMN -> "锁"
        KingChallenge.HIGH_ULTIMATUM -> "★"
        KingChallenge.NO_TENS -> "⊘"
        KingChallenge.BLACK_TYRANT -> "♠"
        KingChallenge.ASCENDING_ORDER -> "↗"
        KingChallenge.SAME_COLOR_OATH -> "◆"
        KingChallenge.MISER_TAX -> "−1"
        KingChallenge.BAN_ACES -> "⊘A"
        KingChallenge.SEALED_PERK -> "封"
    }
    val crownTint = when (boss) {
        KingChallenge.RED_TYRANT -> Color(0xFFE11D48)
        KingChallenge.SHADOW_TABLE -> Color(0xFF334155)
        KingChallenge.SHORT_CHAIN_TAX -> Color(0xFF475569)
        KingChallenge.LOCKED_COLUMN -> Color(0xFFBE123C)
        KingChallenge.HIGH_ULTIMATUM -> Color(0xFFD97706)
        KingChallenge.NO_TENS -> Color(0xFF64748B)
        KingChallenge.BLACK_TYRANT -> Color(0xFF1F2422)
        KingChallenge.ASCENDING_ORDER -> Color(0xFF0F766E)
        KingChallenge.SAME_COLOR_OATH -> Color(0xFF7E22CE)
        KingChallenge.MISER_TAX -> Color(0xFF9A3412)
        KingChallenge.BAN_ACES -> Color(0xFFB91C1C)
        KingChallenge.SEALED_PERK -> Color(0xFF6D28D9)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
    ) {
        // Signature faded background motif per boss
        Text(
            text = propGlyph,
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            color = accent.copy(alpha = 0.16f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 6.dp, top = 2.dp)
        )
        // Court portrait base
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f

            // Unique cape matching boss color
            val cape = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.14f, h)
                lineTo(w * 0.30f, h * 0.72f)
                lineTo(w * 0.70f, h * 0.72f)
                lineTo(w * 0.86f, h)
                close()
            }
            drawPath(cape, color = accent)

            // Crisp white collar
            val collar = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.28f, h * 0.72f)
                lineTo(w * 0.72f, h * 0.72f)
                lineTo(w * 0.60f, h * 0.84f)
                lineTo(cx, h * 0.76f)
                lineTo(w * 0.40f, h * 0.84f)
                close()
            }
            drawPath(collar, color = Color.White.copy(alpha = 0.94f))

            // Beard / jaw
            val faceColor = Color(0xFFD6B99A)
            val shadowBeard = Color(0xFF7B634B)
            drawRoundRect(
                color = if (rank == 13) shadowBeard else faceColor,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.31f, h * 0.36f),
                size = androidx.compose.ui.geometry.Size(w * 0.38f, h * 0.38f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f)
            )
            // Face interior
            drawRoundRect(
                color = Color(0xFFF3DEC6),
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.38f),
                size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.26f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f, w * 0.05f)
            )

            // Expressive eyes
            val eyeY = h * 0.48f
            val eyeR = w * 0.048f
            drawCircle(Color.White, radius = eyeR, center = androidx.compose.ui.geometry.Offset(w * 0.43f, eyeY))
            drawCircle(Color.White, radius = eyeR, center = androidx.compose.ui.geometry.Offset(w * 0.57f, eyeY))
            val pupilShift = when (boss) {
                KingChallenge.SHADOW_TABLE, KingChallenge.BLACK_TYRANT -> -w * 0.012f
                KingChallenge.ASCENDING_ORDER, KingChallenge.HIGH_ULTIMATUM -> w * 0.012f
                else -> 0f
            }
            drawCircle(Color(0xFF1F2422), radius = eyeR * 0.52f, center = androidx.compose.ui.geometry.Offset(w * 0.43f + pupilShift, eyeY))
            drawCircle(Color(0xFF1F2422), radius = eyeR * 0.52f, center = androidx.compose.ui.geometry.Offset(w * 0.57f + pupilShift, eyeY))

            // Distinct brow / mustache per rank & mood
            if (rank == 13) {
                drawLine(
                    color = Color(0xFF3E2C1A),
                    start = androidx.compose.ui.geometry.Offset(w * 0.41f, h * 0.59f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.59f, h * 0.59f),
                    strokeWidth = w * 0.045f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            } else {
                drawLine(
                    color = accent,
                    start = androidx.compose.ui.geometry.Offset(w * 0.44f, h * 0.59f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.56f, h * 0.59f),
                    strokeWidth = w * 0.03f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }

            // Distinct Crown shape (tall spikes for K, curved tiara for Q)
            val crownPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.28f, h * 0.37f)
                lineTo(w * 0.25f, h * 0.19f)
                lineTo(w * 0.39f, h * 0.28f)
                lineTo(cx, if (rank == 13) h * 0.12f else h * 0.16f)
                lineTo(w * 0.61f, h * 0.28f)
                lineTo(w * 0.75f, h * 0.19f)
                lineTo(w * 0.72f, h * 0.37f)
                close()
            }
            drawPath(crownPath, color = Color(0xFFF59E0B))
            drawCircle(color = crownTint, radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(cx, h * 0.29f))
        }
        // Bottom-right tiny signature rule glyph badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(5.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(accent)
                .padding(horizontal = 5.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = propGlyph,
                fontSize = 9.sp,
                lineHeight = 9.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
        }
    }
}

@Composable
private fun CollectionBlessingCard(
    blessing: CrownBlessing,
    onClick: () -> Unit
) {
    val (accent, bgTop, bgBottom) = crownBlessingVisuals(blessing)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.76f)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom))),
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
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1
        )
    }
}
