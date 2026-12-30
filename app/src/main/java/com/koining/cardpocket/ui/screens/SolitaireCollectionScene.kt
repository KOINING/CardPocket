package com.koining.cardpocket.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.BoosterPackType
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.KingChallenge
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.PerkId
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.PowerItemType
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.StarterDeck
import com.koining.cardpocket.data.SolitaireRoguelikeEngine.Totem

internal enum class SolitaireCollectionCategory(
    val title: String,
    val subtitle: String,
    val pageSize: Int,
    val accent: Color
) {
    DECKS("牌组", "起始构筑风格", 6, Color(0xFF0F766E)),
    TOTEMS("图腾", "卡牌附加强化", 9, Color(0xFFB45309)),
    ITEMS("消耗道具", "单次局内干预", 9, Color(0xFF2563EB)),
    PACKS("盲盒卡包", "商店 3 选 1 盲包", 6, Color(0xFF9333EA)),
    BOSSES("国王挑战", "首领关特殊规则", 6, Color(0xFFBE123C))
}

private data class CollectionDetailItem(
    val title: String,
    val badge: String,
    val accent: Color,
    val desc: String,
    val extra: String? = null,
    val quote: String? = null,
    val bossRank: Int? = null,
    val itemType: PowerItemType? = null,
    val totem: Totem? = null
)

@Composable
internal fun SolitaireCollectionScene(
    discoveredPerks: Set<PerkId>,
    onOpenPerkSolidex: () -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<SolitaireCollectionCategory?>(null) }
    var currentPage by remember { mutableIntStateOf(0) }
    var detailItem by remember { mutableStateOf<CollectionDetailItem?>(null) }

    BackHandler {
        when {
            detailItem != null -> detailItem = null
            selectedCategory != null -> {
                selectedCategory = null
                currentPage = 0
            }
            else -> onBack()
        }
    }

    val totalPerkCount = PerkId.entries.size
    val unlockedPerkCount = discoveredPerks.size.coerceAtMost(totalPerkCount)
    val totalItemsAll = totalPerkCount +
        StarterDeck.entries.size +
        Totem.entries.size +
        PowerItemType.entries.size +
        BoosterPackType.entries.size +
        KingChallenge.entries.size
    val unlockedItemsAll = unlockedPerkCount +
        StarterDeck.entries.size +
        Totem.entries.size +
        PowerItemType.entries.size +
        BoosterPackType.entries.size +
        KingChallenge.entries.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6EFE0))
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2D9C8), CircleShape)
                    .clickable {
                        if (selectedCategory != null) {
                            selectedCategory = null
                            currentPage = 0
                        } else {
                            onBack()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = SolitaireDialogInkDark,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedCategory?.title ?: "收藏图鉴",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = SolitaireDialogInkDark
                )
                Text(
                    text = selectedCategory?.subtitle ?: "总收录 $unlockedItemsAll / $totalItemsAll",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = SolitaireDialogMutedInk
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SolitaireDialogInkDark)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                val badgeText = when (val cat = selectedCategory) {
                    null -> "${(unlockedItemsAll * 100 / totalItemsAll.coerceAtLeast(1))}%"
                    SolitaireCollectionCategory.DECKS -> "${StarterDeck.entries.size} 种"
                    SolitaireCollectionCategory.TOTEMS -> "${Totem.entries.size} 种"
                    SolitaireCollectionCategory.ITEMS -> "${PowerItemType.entries.size} 种"
                    SolitaireCollectionCategory.PACKS -> "${BoosterPackType.entries.size} 种"
                    SolitaireCollectionCategory.BOSSES -> "${KingChallenge.entries.size} 位"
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
                val spec = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
                fadeIn(spec) togetherWith fadeOut(tween(140, easing = FastOutSlowInEasing))
            },
            label = "collection_hub_switch"
        ) { animCategory ->
            if (animCategory == null) {
                CollectionHubGrid(
                    unlockedPerkCount = unlockedPerkCount,
                    totalPerkCount = totalPerkCount,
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
                    onPageChange = { currentPage = it },
                    onSelectDetail = { detailItem = it }
                )
            }
        }

        // Bottom Return Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .shadow(3.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(SolitaireDialogInkDark)
                .clickable {
                    if (selectedCategory != null) {
                        selectedCategory = null
                        currentPage = 0
                    } else {
                        onBack()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (selectedCategory != null) "返回收藏总览" else "返回大厅",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SolitaireGlowYellow
            )
        }
    }

    detailItem?.let { item ->
        CollectionDetailDialog(
            item = item,
            onDismiss = { detailItem = null }
        )
    }
}

@Composable
private fun CollectionHubGrid(
    unlockedPerkCount: Int,
    totalPerkCount: Int,
    onOpenPerkSolidex: () -> Unit,
    onSelectCategory: (SolitaireCollectionCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = Color(0xFF3E2C1A).copy(alpha = 0.22f),
                spotColor = Color(0xFF3E2C1A).copy(alpha = 0.28f)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFFCFAF2))
            .border(2.dp, Color(0xFFD6C3A0), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Column (Balatro-inspired balanced 2-column hierarchy)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CollectionHubTile(
                    title = "技能卡",
                    countLabel = "$unlockedPerkCount / $totalPerkCount",
                    subtitle = "翻页图鉴",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accent = Color(0xFFEF3455),
                    cardBg = Color(0xFF1F2422),
                    titleColor = Color.White,
                    subColor = SolitaireGlowYellow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp),
                    onClick = onOpenPerkSolidex
                )
                CollectionHubTile(
                    title = "牌组",
                    countLabel = "${StarterDeck.entries.size} / ${StarterDeck.entries.size}",
                    subtitle = "起始构筑",
                    icon = Icons.Filled.Style,
                    accent = Color(0xFF0F766E),
                    cardBg = Color(0xFFF6EFE0),
                    titleColor = SolitaireDialogInkDark,
                    subColor = Color(0xFF0F766E),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.DECKS) }
                )
                CollectionHubTile(
                    title = "盲盒卡包",
                    countLabel = "${BoosterPackType.entries.size} / ${BoosterPackType.entries.size}",
                    subtitle = "3 选 1 补给",
                    icon = Icons.Filled.CardGiftcard,
                    accent = Color(0xFF9333EA),
                    cardBg = Color(0xFFF6EFE0),
                    titleColor = SolitaireDialogInkDark,
                    subColor = Color(0xFF9333EA),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.PACKS) }
                )
            }

            // Right Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CollectionHubTile(
                    title = "图腾",
                    countLabel = "${Totem.entries.size} / ${Totem.entries.size}",
                    subtitle = "数值与衍生",
                    icon = Icons.Filled.AutoAwesome,
                    accent = Color(0xFFB45309),
                    cardBg = Color(0xFFF6EFE0),
                    titleColor = SolitaireDialogInkDark,
                    subColor = Color(0xFFB45309),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.TOTEMS) }
                )
                CollectionHubTile(
                    title = "消耗道具",
                    countLabel = "${PowerItemType.entries.size} / ${PowerItemType.entries.size}",
                    subtitle = "单次牌桌干预",
                    icon = Icons.Filled.Layers,
                    accent = Color(0xFF2563EB),
                    cardBg = Color(0xFFF6EFE0),
                    titleColor = SolitaireDialogInkDark,
                    subColor = Color(0xFF2563EB),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.ITEMS) }
                )
                CollectionHubTile(
                    title = "国王挑战",
                    countLabel = "${KingChallenge.entries.size} / ${KingChallenge.entries.size}",
                    subtitle = "Boss 规则与台词",
                    icon = Icons.Filled.Shield,
                    accent = Color(0xFFBE123C),
                    cardBg = Color(0xFF3B1520),
                    titleColor = Color.White,
                    subColor = Color(0xFFFDE047),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp),
                    onClick = { onSelectCategory(SolitaireCollectionCategory.BOSSES) }
                )
            }
        }

        // Compact footer note
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SolitaireDialogPaperSurface.copy(alpha = 0.8f))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "点击任意类别卡片，翻页浏览完整效果与图鉴数据",
                fontSize = 11.sp,
                color = SolitaireDialogMutedInk,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "共 6 大类",
                fontSize = 11.sp,
                color = SolitaireDialogInkDark,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CollectionHubTile(
    title: String,
    countLabel: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    cardBg: Color,
    titleColor: Color,
    subColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(3.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        // Decorative top accent strip
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(30.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (cardBg == Color(0xFFF6EFE0)) accent else SolitaireGlowYellow,
                modifier = Modifier.size(16.dp)
            )
        }

        Column(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = titleColor
            )
            Text(
                text = countLabel,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = subColor
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = titleColor.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CollectionCategoryBrowser(
    category: SolitaireCollectionCategory,
    currentPage: Int,
    onPageChange: (Int) -> Unit,
    onSelectDetail: (CollectionDetailItem) -> Unit
) {
    val totalEntries = when (category) {
        SolitaireCollectionCategory.DECKS -> StarterDeck.entries.size
        SolitaireCollectionCategory.TOTEMS -> Totem.entries.size
        SolitaireCollectionCategory.ITEMS -> PowerItemType.entries.size
        SolitaireCollectionCategory.PACKS -> BoosterPackType.entries.size
        SolitaireCollectionCategory.BOSSES -> KingChallenge.entries.size
    }
    val pageCount = ((totalEntries + category.pageSize - 1) / category.pageSize).coerceAtLeast(1)
    val safePage = currentPage.coerceIn(0, pageCount - 1)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Warm paper card tray (mirroring 10757.jpg grid frame)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = Color(0xFF3E2C1A).copy(alpha = 0.22f),
                    spotColor = Color(0xFF3E2C1A).copy(alpha = 0.28f)
                )
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFFCFAF2))
                .border(2.dp, Color(0xFFD6C3A0), RoundedCornerShape(18.dp))
                .padding(12.dp)
        ) {
            AnimatedContent(
                targetState = Triple(category, safePage, pageCount),
                transitionSpec = {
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
                },
                label = "collection_page_flip"
            ) { (animCat, animPage, _) ->
                val startIdx = animPage * animCat.pageSize
                val endIdx = (startIdx + animCat.pageSize).coerceAtMost(
                    when (animCat) {
                        SolitaireCollectionCategory.DECKS -> StarterDeck.entries.size
                        SolitaireCollectionCategory.TOTEMS -> Totem.entries.size
                        SolitaireCollectionCategory.ITEMS -> PowerItemType.entries.size
                        SolitaireCollectionCategory.PACKS -> BoosterPackType.entries.size
                        SolitaireCollectionCategory.BOSSES -> KingChallenge.entries.size
                    }
                )
                val cols = if (animCat == SolitaireCollectionCategory.BOSSES ||
                    animCat == SolitaireCollectionCategory.DECKS ||
                    animCat == SolitaireCollectionCategory.PACKS
                ) 2 else 3
                val rows = ((endIdx - startIdx) + cols - 1) / cols

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (c in 0 until cols) {
                                val idx = startIdx + r * cols + c
                                if (idx < endIdx) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        when (animCat) {
                                            SolitaireCollectionCategory.DECKS -> {
                                                val deck = StarterDeck.entries[idx]
                                                CollectionDeckCard(deck) {
                                                    onSelectDetail(
                                                        CollectionDetailItem(
                                                            title = deck.title,
                                                            badge = "起始牌组",
                                                            accent = collectionDeckAccent(deck),
                                                            desc = deck.desc
                                                        )
                                                    )
                                                }
                                            }
                                            SolitaireCollectionCategory.TOTEMS -> {
                                                val totem = Totem.entries[idx]
                                                CollectionTotemCard(totem) {
                                                    onSelectDetail(
                                                        CollectionDetailItem(
                                                            title = "${totem.title}图腾",
                                                            badge = "徽标：${totem.badge}",
                                                            accent = collectionTotemColors(totem).first,
                                                            desc = collectionTotemDesc(totem),
                                                            extra = collectionTotemTag(totem),
                                                            totem = totem
                                                        )
                                                    )
                                                }
                                            }
                                            SolitaireCollectionCategory.ITEMS -> {
                                                val item = PowerItemType.entries[idx]
                                                CollectionPowerItemCard(item) {
                                                    onSelectDetail(
                                                        CollectionDetailItem(
                                                            title = item.title,
                                                            badge = "消耗道具 · ${item.cost} 金币",
                                                            accent = Color(0xFF2563EB),
                                                            desc = item.desc,
                                                            extra = "拖拽至牌面即可直接使用（重洗抽屉拖入牌桌即可）",
                                                            itemType = item
                                                        )
                                                    )
                                                }
                                            }
                                            SolitaireCollectionCategory.PACKS -> {
                                                val pack = BoosterPackType.entries[idx]
                                                CollectionPackCard(pack) {
                                                    onSelectDetail(
                                                        CollectionDetailItem(
                                                            title = pack.title,
                                                            badge = "盲盒卡包 · ${pack.cost} 金币",
                                                            accent = if (pack == BoosterPackType.PERK_PACK) Color(0xFF312E81) else Color(0xFF065F46),
                                                            desc = pack.subtitle,
                                                            extra = "跳过未选可返还 +${pack.skipRefund} 金币"
                                                        )
                                                    )
                                                }
                                            }
                                            SolitaireCollectionCategory.BOSSES -> {
                                                val boss = KingChallenge.entries[idx]
                                                val (rank, accent, quote) = collectionBossMeta(boss)
                                                CollectionBossCard(boss, rank, accent) {
                                                    onSelectDetail(
                                                        CollectionDetailItem(
                                                            title = boss.title,
                                                            badge = if (rank == 13) "国王首领 · K" else "王后首领 · Q",
                                                            accent = accent,
                                                            desc = boss.desc,
                                                            quote = quote,
                                                            bossRank = rank
                                                        )
                                                    )
                                                }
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

        // Pagination Bar (mirroring 10757.jpg bottom nav in warm paper theme)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val canPrev = safePage > 0
            val canNext = safePage < pageCount - 1
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (canPrev) SolitaireDialogInkDark else SolitaireDialogChipSoft)
                    .clickable(enabled = canPrev) { onPageChange(safePage - 1) }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    text = "‹ 上一页",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canPrev) SolitaireGlowYellow else SolitaireDialogMutedInk.copy(alpha = 0.6f)
                )
            }
            Text(
                text = "第 ${safePage + 1} / $pageCount 页",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SolitaireDialogInkDark
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (canNext) SolitaireDialogInkDark else SolitaireDialogChipSoft)
                    .clickable(enabled = canNext) { onPageChange(safePage + 1) }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    text = "下一页 ›",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canNext) SolitaireGlowYellow else SolitaireDialogMutedInk.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun CollectionDeckCard(deck: StarterDeck, onClick: () -> Unit) {
    val accent = collectionDeckAccent(deck)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.94f))
            .border(1.2.dp, Color(0xFFD6C3A0), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        SolitaireBlueCardBack(
            modifier = Modifier
                .width(44.dp)
                .height(60.dp),
            stackLayers = 1,
            backColor = accent
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = deck.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SolitaireDialogInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = deck.desc,
                fontSize = 9.5.sp,
                color = SolitaireDialogMutedInk,
                lineHeight = 12.sp,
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.2.dp, c1.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(0.74f)
                .shadow(2.dp, RoundedCornerShape(9.dp))
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xFFFCFAF2))
                .border(1.8.dp, c1, RoundedCornerShape(9.dp))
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
            // Corner Totem Badge (matches in-game table card corner badge)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(c1, c2)))
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = totem.badge,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
            // Center emblem
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 8.dp)
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.verticalGradient(listOf(c1, c2))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = totem.badge,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
        Text(
            text = "${totem.title}图腾",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = SolitaireDialogInkDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = collectionTotemTag(totem),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = c1,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CollectionPowerItemCard(item: PowerItemType, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE2D9C8), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(6.dp),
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
            color = SolitaireDialogInkDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${item.cost} 金币",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFB45309)
        )
    }
}

@Composable
private fun CollectionPackCard(pack: BoosterPackType, onClick: () -> Unit) {
    val isPerk = pack == BoosterPackType.PERK_PACK
    val gradient = if (isPerk) {
        listOf(Color(0xFF312E81), Color(0xFF1E1B4B))
    } else {
        listOf(Color(0xFF065F46), Color(0xFF064E3B))
    }
    val accentColor = if (isPerk) Color(0xFFFDE047) else Color(0xFF6EE7B7)
    val glyph = if (isPerk) "✦" else "◆"
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(gradient))
            .border(1.6.dp, accentColor.copy(alpha = 0.85f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(
            text = glyph,
            fontSize = 32.sp,
            color = accentColor.copy(alpha = 0.24f),
            modifier = Modifier.align(Alignment.TopEnd)
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = pack.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = pack.subtitle,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.80f),
                    lineHeight = 14.sp
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.34f))
                        .border(0.8.dp, accentColor.copy(alpha = 0.65f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accentColor))
                    Text(
                        text = "${pack.cost} 金币",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                Text(
                    text = "跳过返还 +${pack.skipRefund} 金币",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor.copy(alpha = 0.90f)
                )
            }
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.3.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFF6EFE0))
                .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawGeometricCourtPortrait(rank = rank, accent = accent)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(accent)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = if (rank == 13) "K" else "Q",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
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
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = SolitaireDialogInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = boss.desc,
                fontSize = 9.sp,
                color = SolitaireDialogMutedInk,
                lineHeight = 12.sp,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CollectionDetailDialog(
    item: CollectionDetailItem,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        SolitaireDialogCard {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(SolitaireDialogChipSoft)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "关闭",
                        tint = SolitaireDialogInkDark,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when {
                        item.bossRank != null -> {
                            Box(
                                modifier = Modifier
                                    .size(92.dp, 114.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF6EFE0))
                                    .border(1.5.dp, item.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawGeometricCourtPortrait(rank = item.bossRank, accent = item.accent)
                                }
                            }
                        }
                        item.itemType != null -> {
                            SolitairePowerItemArtCard(
                                item = item.itemType,
                                cornerRadius = 10.dp,
                                modifier = Modifier.size(84.dp, 116.dp)
                            )
                        }
                        item.totem != null -> {
                            val (c1, c2) = collectionTotemColors(item.totem)
                            Box(
                                modifier = Modifier
                                    .size(82.dp, 108.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.verticalGradient(listOf(c1, c2))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.totem.badge,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(item.accent.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = item.badge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = item.accent
                        )
                    }

                    Text(
                        text = item.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireDialogInkDark,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = item.desc,
                        fontSize = 13.sp,
                        color = SolitaireDialogInkDark,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )

                    item.quote?.let { quote ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SolitaireDialogChipSoft)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = quote,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = SolitaireDialogInkDark,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    item.extra?.let { extra ->
                        Text(
                            text = extra,
                            fontSize = 11.sp,
                            color = SolitaireDialogMutedInk,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        SolitaireDialogButton(
                            text = "知道了",
                            onClick = onDismiss
                        )
                    }
                }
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
}

private fun collectionTotemColors(totem: Totem): Pair<Color, Color> = when (totem) {
    Totem.GOLD -> Color(0xFFD97706) to Color(0xFF92400E)
    Totem.GLASS -> Color(0xFF0284C7) to Color(0xFF0369A1)
    Totem.ECHO -> Color(0xFF7E22CE) to Color(0xFF581C87)
    Totem.IRON -> Color(0xFF475569) to Color(0xFF1E293B)
    Totem.MAGIC -> Color(0xFF9333EA) to Color(0xFF6B21A8)
    Totem.CLONE -> Color(0xFF0D9488) to Color(0xFF115E59)
    Totem.LUCKY -> Color(0xFFE11D48) to Color(0xFF9F1239)
}

private fun collectionTotemTag(totem: Totem): String = when (totem) {
    Totem.GOLD -> "+10 分 / +1 金币"
    Totem.GLASS -> "×1.35 乘区"
    Totem.ECHO -> "额外结算 1 次"
    Totem.IRON -> "+20 底分"
    Totem.MAGIC -> "30% 产随机道具"
    Totem.CLONE -> "链尾复制同点数"
    Totem.LUCKY -> "35% +3金/+0.35倍"
}

private fun collectionTotemDesc(totem: Totem): String = when (totem) {
    Totem.GOLD -> "挂载后，结算该牌时额外提供 +10 基础底分并产出 +1 金币。"
    Totem.GLASS -> "挂载后，结算该牌时整条牌链乘区 ×1.35。"
    Totem.ECHO -> "挂载后，该牌在一次结算中额外重新触发 1 次。"
    Totem.IRON -> "挂载后，结算该牌时稳定提供 +20 基础底分。"
    Totem.MAGIC -> "挂载后，结算该牌时基础 +8 底分，并有 30% 概率向道具栏塞入 1 张随机消耗道具。"
    Totem.CLONE -> "挂载后，结算该牌时基础 +10 底分；若它是本列长链终点，则额外复制 1 张同点数背面牌入牌库。"
    Totem.LUCKY -> "挂载后，结算该牌时基础 +6 底分，并有 35% 概率立刻获得 +3 金币与 +0.35 永久倍率。"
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
}
