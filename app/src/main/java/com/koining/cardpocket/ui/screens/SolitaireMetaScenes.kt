package com.koining.cardpocket.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.components.stableStatusBarsPadding

internal data class SolitaireAchievementDef(
    val id: String,
    val title: String,
    val desc: String,
    val category: String
)

internal val SolitaireAchievementCatalog = listOf(
    SolitaireAchievementDef("FIRST_STAGE", "初战告捷", "通关第 1 关", "闯关"),
    SolitaireAchievementDef("STAGE_5", "牌桌老手", "突破第 5 关", "闯关"),
    SolitaireAchievementDef("STAGE_10", "传奇接龙", "突破第 10 关", "闯关"),
    SolitaireAchievementDef("BOSS_1", "弑王勇士", "击败 1 位国王", "闯关"),
    SolitaireAchievementDef("BOSS_3", "屠龙宗师", "单局击败 3 位国王", "闯关"),
    SolitaireAchievementDef("CHAIN_6", "六连高手", "达成 6 连牌链", "连链"),
    SolitaireAchievementDef("CHAIN_8", "八连神迹", "达成 8 连牌链", "连链"),
    SolitaireAchievementDef("CHAIN_10", "通天长龙", "达成 10 连牌链", "连链"),
    SolitaireAchievementDef("SCORE_1000", "千分破局", "单轮得分 ≥ 1000", "高分"),
    SolitaireAchievementDef("SCORE_3000", "爆分大师", "单轮得分 ≥ 3000", "高分"),
    SolitaireAchievementDef("PERKS_10", "初窥门径", "累计发现 10 张技能卡", "收集"),
    SolitaireAchievementDef("PERKS_30", "战术收藏家", "累计发现 30 张技能卡", "收集"),
    SolitaireAchievementDef("RICH_25", "小有积蓄", "单局持有 ≥ 25 金币", "经济"),
    SolitaireAchievementDef("FULL_LOCK", "精打细算", "同时锁定 ≥ 2 张商店商品", "经济"),
    SolitaireAchievementDef("CLASSIC_FIRST_WIN", "经典首胜", "在经典接龙模式赢得 1 局", "经典"),
    SolitaireAchievementDef("CLASSIC_SPEED_3M", "疾风收牌", "经典接龙 3 分钟内获胜", "经典"),
    SolitaireAchievementDef("CLASSIC_DRAW3_WIN", "抽三达人", "使用抽 3 规则赢得经典接龙", "经典"),
    SolitaireAchievementDef("CLASSIC_WIN_5", "接龙名家", "经典接龙累计赢得 5 局", "经典")
)

/**
 * Full-screen collectible perk encyclopedia (Solidex) with category progress counts
 * and unlock-state filtering (全部 / 已解锁 / 未发现).
 */
@Composable
internal fun SolitaireSolidexScene(
    discovered: Set<SolitaireRoguelikeEngine.PerkId>,
    recentlyDiscovered: Set<SolitaireRoguelikeEngine.PerkId> = emptySet(),
    reduceMotion: Boolean = false,
    feltTopColor: Color = Color(0xFF0F3D2E),
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onClearAllNew: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val allPerks = SolitaireRoguelikeEngine.PerkId.entries
    val categories = listOf("全部", "筹码", "倍率", "乘区", "成长", "复触", "规则", "经济")
    val unlockFilters = listOf("全部", "已解锁", "未发现")
    var selectedCat by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("全部") }
    var selectedUnlockFilter by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("全部") }
    var previewAll by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }

    val catCounts = remember(discovered) {
        categories.associateWith { cat ->
            val pool = if (cat == "全部") allPerks else allPerks.filter { it.category == cat }
            val got = pool.count { it in discovered }
            got to pool.size
        }
    }

    val filtered = remember(selectedCat, selectedUnlockFilter, discovered) {
        allPerks.filter { perk ->
            val catOk = selectedCat == "全部" || perk.category == selectedCat
            val unlockOk = when (selectedUnlockFilter) {
                "已解锁" -> perk in discovered
                "未发现" -> perk !in discovered
                else -> true
            }
            catOk && unlockOk
        }
    }
    val pct = (discovered.size * 100 / allPerks.size.coerceAtLeast(1))
    val pageSize = 12
    val totalPages = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    var currentPage by remember(selectedCat, selectedUnlockFilter, discovered.size) { mutableStateOf(0) }
    if (currentPage >= totalPages) currentPage = (totalPages - 1).coerceAtLeast(0)
    val pagePerks = remember(filtered, currentPage) {
        val from = (currentPage * pageSize).coerceAtMost(filtered.size)
        val to = (from + pageSize).coerceAtMost(filtered.size)
        filtered.subList(from, to)
    }
    val gridScroll = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (gridScroll.value / 72f).coerceIn(0f, 1f) }
    }
    ProgressiveBlurTopContainer(
        blurStrength = scrollFraction,
        scrollSignal = { gridScroll.value },
        tintColor = feltTopColor,
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .stableStatusBarsPadding()
                    .padding(top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LobbyIconPill(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        desc = "返回",
                        onClick = onBack
                    )
                    Text("技能图鉴", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$pct% · ${discovered.size}/${allPerks.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireGlowYellow
                    )
                }
            }

            // Category pills with live progress counts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(9.dp))
                categories.forEach { cat ->
                    val active = selectedCat == cat
                    val (got, total) = catCounts[cat] ?: (0 to 0)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) SolitaireDialogInkDark else Color.White.copy(alpha = 0.86f))
                            .border(
                                width = 0.8.dp,
                                color = if (active) Color.Transparent else Color.Black.copy(alpha = 0.08f),
                                shape = CircleShape
                            )
                            .clickable { selectedCat = cat }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "$cat $got/$total",
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            color = if (active) SolitaireGlowYellow else SolitaireDialogInkDark
                        )
                    }
                }
                Spacer(modifier = Modifier.width(9.dp))
            }

            // Unlock status quick filter row + flip-all preview toggle for art testing
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    unlockFilters.forEach { filter ->
                        val active = selectedUnlockFilter == filter
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) SolitaireDialogInkDark else Color.White.copy(alpha = 0.84f))
                                .clickable { selectedUnlockFilter = filter }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = filter,
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (active) SolitaireGlowYellow else SolitaireDialogInkDark,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (previewAll) SolitaireDialogInkDark else Color.White.copy(alpha = 0.78f))
                        .border(
                            width = 0.9.dp,
                            color = if (previewAll) SolitaireGlowYellow else Color.Black.copy(alpha = 0.10f),
                            shape = CircleShape
                        )
                        .clickable { previewAll = !previewAll }
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (previewAll) "已翻转预览" else "全部翻转",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (previewAll) SolitaireGlowYellow else SolitaireDialogInkDark,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (recentlyDiscovered.isNotEmpty() && onClearAllNew != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626))
                            .clickable(onClick = onClearAllNew)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "全部已读",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(gridScroll)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(
                modifier = Modifier
                    .stableStatusBarsPadding()
                    .height(128.dp)
            )
            // Open storybook spread container with center spine crease & gilded edges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = Color(0xFF3E2C1A).copy(alpha = 0.22f),
                        spotColor = Color(0xFF3E2C1A).copy(alpha = 0.28f)
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFFCFAF2))
                    .border(2.dp, Color(0xFFD6C3A0), RoundedCornerShape(18.dp))
            ) {
                AnimatedContent(
                    targetState = Triple(selectedCat, selectedUnlockFilter, currentPage),
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            val sameFilter = targetState.first == initialState.first && targetState.second == initialState.second
                            val forward = if (sameFilter) targetState.third >= initialState.third else true
                            val inSlide = slideInHorizontally(
                                animationSpec = tween(260, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                            ) { if (forward) it / 3 else -it / 3 } + fadeIn(tween(220))
                            val outSlide = slideOutHorizontally(
                                animationSpec = tween(240, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                            ) { if (forward) -it / 3 else it / 3 } + fadeOut(tween(180))
                            (inSlide togetherWith outSlide) using androidx.compose.animation.SizeTransform(clip = true)
                        }
                    },
                    label = "solidex_page_flip"
                ) { (animCat, animUnlockFilter, animPage) ->
                    // Snapshot cards from AnimatedContent's targetState so exiting page never flashes the new page
                    val animFiltered = remember(animCat, animUnlockFilter, discovered) {
                        allPerks.filter { perk ->
                            val catOk = animCat == "全部" || perk.category == animCat
                            val unlockOk = when (animUnlockFilter) {
                                "已解锁" -> perk in discovered
                                "未发现" -> perk !in discovered
                                else -> true
                            }
                            catOk && unlockOk
                        }
                    }
                    val animPagePerks = remember(animFiltered, animPage) {
                        val from = (animPage * pageSize).coerceAtMost(animFiltered.size)
                        val to = (from + pageSize).coerceAtMost(animFiltered.size)
                        animFiltered.subList(from, to)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (animPagePerks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (animUnlockFilter == "已解锁") "该分类暂无已解锁技能卡" else "该分类已全部解锁！",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SolitaireDialogMutedInk
                                )
                            }
                        } else {
                            animPagePerks.chunked(4).forEach { rowPerks ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowPerks.forEach { perk ->
                                        val unlocked = previewAll || (perk in discovered)
                                        val isNewlyFound = perk in recentlyDiscovered
                                        val newGlowAlpha = if (isNewlyFound && !reduceMotion) {
                                            val inf = androidx.compose.animation.core.rememberInfiniteTransition(label = "solidex_new_${perk.name}")
                                            inf.animateFloat(
                                                initialValue = 0.42f,
                                                targetValue = 1f,
                                                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                                                    animation = tween(durationMillis = 780, easing = FastOutSlowInEasing),
                                                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                                                ),
                                                label = "solidex_new_alpha_${perk.name}"
                                            ).value
                                        } else if (isNewlyFound) 0.85f else 0f
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.72f)
                                                .then(
                                                    if (isNewlyFound) {
                                                        Modifier
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .border(1.8.dp, SolitaireGlowYellow.copy(alpha = newGlowAlpha), RoundedCornerShape(10.dp))
                                                    } else Modifier
                                                )
                                                .clickable { onInspectPerk(perk) }
                                        ) {
                                            SolitairePerkArtCard(
                                                perk = perk,
                                                unlocked = unlocked,
                                                showLabel = true,
                                                cornerRadius = 10.dp,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            if (isNewlyFound) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(top = 3.dp, end = 3.dp)
                                                        .graphicsLayer { alpha = newGlowAlpha }
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFEF3455))
                                                        .border(0.8.dp, SolitaireGlowYellow, CircleShape)
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = "NEW",
                                                        fontSize = 6.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat(4 - rowPerks.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Storybook page-flip controls & page indicator dots
            if (totalPages > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val hasPrev = currentPage > 0
                    val hasNext = currentPage < totalPages - 1
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (hasPrev) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.06f))
                            .border(
                                width = 0.8.dp,
                                color = if (hasPrev) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f),
                                shape = CircleShape
                            )
                            .clickable(enabled = hasPrev) { currentPage-- }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "‹ 上一页",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasPrev) Color.White.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.35f)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (totalPages <= 9) {
                            repeat(totalPages) { idx ->
                                val active = idx == currentPage
                                Box(
                                    modifier = Modifier
                                        .size(width = if (active) 16.dp else 6.dp, height = 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) SolitaireDialogInkDark else Color(0xFFBFA880).copy(alpha = 0.55f)
                                        )
                                        .clickable { currentPage = idx }
                                )
                            }
                        } else {
                            Text(
                                text = "第 ${currentPage + 1} / $totalPages 页",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (hasNext) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.06f))
                            .border(
                                width = 0.8.dp,
                                color = if (hasNext) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f),
                                shape = CircleShape
                            )
                            .clickable(enabled = hasNext) { currentPage++ }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "下一页 ›",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasNext) Color.White.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.35f)
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(20.dp)
            )
        }
    }
}

/**
 * Full-screen Royal Upgrades scene with 6 permanent meta upgrades.
 */
@Composable
internal fun SolitaireUpgradesScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    feltTopColor: Color,
    onUpgrade: (String) -> Unit,
    onBack: () -> Unit
) {
    val listScroll = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (listScroll.value / 72f).coerceIn(0f, 1f) }
    }

    ProgressiveBlurTopContainer(
        blurStrength = scrollFraction,
        scrollSignal = { listScroll.value },
        tintColor = feltTopColor,
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .stableStatusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onBack)
                    Text("皇家强化", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("徽记 ${meta.metaCoins}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = SolitaireGlowYellow)
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(listScroll)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(
                modifier = Modifier
                    .stableStatusBarsPadding()
                    .height(66.dp)
            )

            UpgradeCardRow(
                title = "技能卡槽扩容",
                desc = "开局可同时装备更多技能卡（当前上限 ${meta.maxPerkSlots} 张）",
                level = "${meta.extraPerkSlotLevel}/2",
                cost = if (meta.extraPerkSlotLevel >= 2) null else 20 + meta.extraPerkSlotLevel * 20,
                metaCoins = meta.metaCoins,
                onClick = { onUpgrade("slot") }
            )
            UpgradeCardRow(
                title = "额外结算次数",
                desc = "每局开局自带更多结算机会（当前 +${meta.starterExtraHands} 次）",
                level = "${meta.starterHandLevel}/2",
                cost = if (meta.starterHandLevel >= 2) null else 14 + meta.starterHandLevel * 16,
                metaCoins = meta.metaCoins,
                onClick = { onUpgrade("hand") }
            )
            UpgradeCardRow(
                title = "商店贵宾折扣",
                desc = "每局商店初始刷新费用降低（当前省 ${meta.starterRerollDiscount} 金币，最低 1）",
                level = "${meta.starterRerollDiscountLevel}/2",
                cost = if (meta.starterRerollDiscountLevel >= 2) null else 10 + meta.starterRerollDiscountLevel * 12,
                metaCoins = meta.metaCoins,
                onClick = { onUpgrade("reroll") }
            )
            UpgradeCardRow(
                title = "初始变色刷",
                desc = "每局开局自带的变色刷道具数量（当前 ${meta.starterFlips} 个）",
                level = "${meta.starterFlipLevel}/2",
                cost = if (meta.starterFlipLevel >= 2) null else 15 + meta.starterFlipLevel * 15,
                metaCoins = meta.metaCoins,
                onClick = { onUpgrade("flip") }
            )
            UpgradeCardRow(
                title = "初始升点卡",
                desc = "每局开局自带的升点道具数量（当前 ${meta.starterRankUps} 个）",
                level = "${meta.starterRankUpLevel}/2",
                cost = if (meta.starterRankUpLevel >= 2) null else 8 + meta.starterRankUpLevel * 10,
                metaCoins = meta.metaCoins,
                onClick = { onUpgrade("rankup") }
            )
            UpgradeCardRow(
                title = "初始启动金币",
                desc = "每局开局自带的金币数量（当前 ${meta.starterCoins} 金币）",
                level = "${meta.starterCoinLevel}/3",
                cost = if (meta.starterCoinLevel >= 3) null else 12 + meta.starterCoinLevel * 12,
                metaCoins = meta.metaCoins,
                onClick = { onUpgrade("coin") }
            )

            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(28.dp)
            )
        }
    }
}

/**
 * Dedicated full-screen Achievements scene with real ProgressiveBlurTopContainer
 * and unlock / category filtering.
 */
@Composable
internal fun SolitaireAchievementsScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    classicStats: com.koining.cardpocket.data.ClassicSolitaireEngine.Stats = com.koining.cardpocket.data.ClassicSolitaireEngine.Stats(),
    feltTopColor: Color,
    onBack: () -> Unit
) {
    val filters = listOf("全部", "已解锁", "未解锁")
    val categories = listOf("全部", "闯关", "连链", "高分", "收集", "经济", "经典")
    val recordModes = listOf("奇旅", "每日", "经典")
    var selectedRecordMode by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("奇旅") }
    var selectedFilter by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("全部") }
    var selectedCat by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("全部") }

    val achievedCount = SolitaireAchievementCatalog.count { it.id in meta.unlockedAchievements }
    val filtered = remember(selectedFilter, selectedCat, meta.unlockedAchievements) {
        SolitaireAchievementCatalog.filter { ach ->
            val unlocked = ach.id in meta.unlockedAchievements
            val filterOk = when (selectedFilter) {
                "已解锁" -> unlocked
                "未解锁" -> !unlocked
                else -> true
            }
            val catOk = selectedCat == "全部" || ach.category == selectedCat
            filterOk && catOk
        }
    }

    val listScroll = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (listScroll.value / 72f).coerceIn(0f, 1f) }
    }

    ProgressiveBlurTopContainer(
        blurStrength = scrollFraction,
        scrollSignal = { listScroll.value },
        tintColor = feltTopColor,
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .stableStatusBarsPadding()
                    .padding(top = 12.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onBack)
                        Text("成就徽章", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "已达成 $achievedCount/${SolitaireAchievementCatalog.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireGlowYellow
                        )
                    }
                }

                // Category filter row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val active = selectedCat == cat
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) SolitaireGlowYellow else Color.Black.copy(alpha = 0.24f))
                                .clickable { selectedCat = cat }
                                .padding(horizontal = 11.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) SolitaireDialogInkDark else Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }

                // Unlock state filter row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filters.forEach { f ->
                        val active = selectedFilter == f
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.White.copy(alpha = 0.16f))
                                .clickable { selectedFilter = f }
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = f,
                                fontSize = 10.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) SolitaireDialogInkDark else Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(listScroll)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(
                modifier = Modifier
                    .stableStatusBarsPadding()
                    .height(136.dp)
            )

            // Local personal records card filterable by mode (奇旅 / 每日 / 经典)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "个人最佳纪录",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        recordModes.forEach { mode ->
                            val active = selectedRecordMode == mode
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) SolitaireGlowYellow else Color.White.copy(alpha = 0.12f))
                                    .clickable { selectedRecordMode = mode }
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = mode,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) SolitaireDialogInkDark else Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (selectedRecordMode) {
                        "奇旅" -> {
                            RecordStatTile("最高关卡", "第 ${meta.bestStage} 关", Modifier.weight(1f))
                            RecordStatTile("单轮最高", SolitaireRoguelikeEngine.formatScore(meta.bestSingleScore), Modifier.weight(1f))
                            RecordStatTile("最长牌链", "${meta.bestChainLength} 连", Modifier.weight(1f))
                        }
                        "每日" -> {
                            val dailyBestStage = maxOf(
                                meta.dailyBestStage,
                                meta.recentRuns.filter { it.isDaily }.maxOfOrNull { it.stage } ?: 0,
                                meta.dailyHistory.maxOfOrNull { it.stage } ?: 0
                            )
                            RecordStatTile("最高分", SolitaireRoguelikeEngine.formatScore(meta.dailyBestScore), Modifier.weight(1f))
                            RecordStatTile("最高关卡", if (dailyBestStage > 0) "第 $dailyBestStage 关" else "—", Modifier.weight(1f))
                            RecordStatTile("连续打卡", "${meta.dailyStreak} 天", Modifier.weight(1f))
                        }
                        else -> {
                            val bestTime = if (classicStats.bestTimeSec in 1 until Int.MAX_VALUE) {
                                String.format(java.util.Locale.US, "%d:%02d", classicStats.bestTimeSec / 60, classicStats.bestTimeSec % 60)
                            } else "—"
                            val bestMoves = if (classicStats.fewestMoves > 0) "${classicStats.fewestMoves} 步" else "—"
                            RecordStatTile("总胜场", "${classicStats.wins} 胜", Modifier.weight(1f))
                            RecordStatTile("最短用时", bestTime, Modifier.weight(1f))
                            RecordStatTile("最少步数", bestMoves, Modifier.weight(1f))
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedFilter == "已解锁") "该分类暂无已解锁成就" else "该分类成就已全部达成！",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            } else {
                filtered.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { ach ->
                            val unlocked = ach.id in meta.unlockedAchievements
                            val reward = SolitaireRoguelikeEngine.achievementRewardCoins(ach.id)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 162.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (unlocked) SolitaireDialogPaperSurface else Color.Black.copy(alpha = 0.24f))
                                    .border(
                                        width = if (unlocked) 1.3.dp else 0.8.dp,
                                        color = if (unlocked) SolitaireGlowYellow else Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Top emblem + category tag
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (unlocked) SolitaireDialogInkDark else Color.White.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (unlocked) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = SolitaireGlowYellow, modifier = Modifier.size(20.dp))
                                        } else {
                                            Text(
                                                text = ach.category.take(1),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White.copy(alpha = 0.62f)
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .clip(CircleShape)
                                            .background(if (unlocked) Color(0xFFE7DFCF) else Color.White.copy(alpha = 0.12f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = ach.category,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (unlocked) SolitaireDialogMutedInk else Color.White.copy(alpha = 0.65f)
                                        )
                                    }
                                }

                                // Title + desc
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = ach.title,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (unlocked) SolitaireDialogInkDark else Color.White.copy(alpha = 0.88f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = ach.desc,
                                        fontSize = 10.sp,
                                        lineHeight = 13.sp,
                                        color = if (unlocked) SolitaireDialogMutedInk else Color.White.copy(alpha = 0.60f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Progress bar for trackable achievements
                                val progressPair: Pair<Int, Int>? = when (ach.id) {
                                    "STAGE_5" -> meta.bestStage to 5
                                    "STAGE_10" -> meta.bestStage to 10
                                    "CHAIN_6" -> meta.bestChainLength to 6
                                    "CHAIN_8" -> meta.bestChainLength to 8
                                    "CHAIN_10" -> meta.bestChainLength to 10
                                    "SCORE_1000" -> meta.bestSingleScore.toInt() to 1000
                                    "SCORE_3000" -> meta.bestSingleScore.toInt() to 3000
                                    "PERKS_10" -> meta.discoveredPerks.size to 10
                                    "PERKS_30" -> meta.discoveredPerks.size to 30
                                    "CLASSIC_WIN_5" -> classicStats.wins to 5
                                    else -> null
                                }
                                if (progressPair != null && !unlocked) {
                                    val cur = progressPair.first.coerceIn(0, progressPair.second)
                                    val target = progressPair.second.coerceAtLeast(1)
                                    val frac = (cur.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                                    Column(
                                        modifier = Modifier.fillMaxWidth(0.86f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.14f))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(frac)
                                                    .height(4.dp)
                                                    .clip(CircleShape)
                                                    .background(SolitaireGlowYellow.copy(alpha = 0.85f))
                                            )
                                        }
                                        Text(
                                            text = "$cur / $target",
                                            fontSize = 8.5.sp,
                                            color = Color.White.copy(alpha = 0.56f)
                                        )
                                    }
                                }

                                // Bottom status + reward pill
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (unlocked) Color(0xFF047857).copy(alpha = 0.14f) else Color.White.copy(alpha = 0.10f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (unlocked) "已达成" else "未解锁",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (unlocked) Color(0xFF047857) else Color.White.copy(alpha = 0.56f)
                                        )
                                    }
                                    Text(
                                        text = "+$reward 徽记",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (unlocked) SolitaireDialogInkDark.copy(alpha = 0.68f) else SolitaireGlowYellow.copy(alpha = 0.82f)
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(28.dp)
            )
        }
    }
}

@Composable
private fun UpgradeCardRow(
    title: String,
    desc: String,
    level: String,
    cost: Int?,
    metaCoins: Int,
    onClick: () -> Unit
) {
    val canBuy = cost != null && metaCoins >= cost
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(SolitaireDialogPaperSurface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = SolitaireDialogInkDark)
                Text(level, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
            }
            Text(desc, fontSize = 11.sp, color = SolitaireDialogMutedInk, lineHeight = 16.sp)
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (canBuy) SolitaireDialogInkDark else Color(0xFFD6CEC0))
                .clickable(enabled = canBuy, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (cost == null) "已满级" else "$cost 徽记",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (canBuy) SolitaireGlowYellow else SolitaireDialogMutedInk
            )
        }
    }
}

@Composable
private fun RecordStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            color = SolitaireGlowYellow,
            maxLines = 1
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1
        )
    }
}


@Composable
internal fun SolitaireGlossaryDialog(
    onDismiss: () -> Unit
) {
    val entries = listOf(
        Triple("底分（筹码）", Color(0xFF0EA5E9), "单牌点数、牌链长度奖励与高度虚线奖励之和。A=15，J/Q/K=12，2~10=点数+2。"),
        Triple("倍率", Color(0xFFEF4444), "加法叠加的倍率基数（+倍率）。最终公式：总分 = 底分 × 倍率 × 乘区。"),
        Triple("乘区", Color(0xFF7C3AED), "独立乘法放大器（×乘区）。多张乘区技能卡相乘计算，是高分爆炸的核心。"),
        Triple("复触", Color(0xFFF59E0B), "让符合条件的牌或技能卡额外触发 1 次计分效果，可与金边/玻璃图腾叠加。"),
        Triple("金边图腾", Color(0xFFD97706), "挂载在单张牌上的金边图腾：结算该牌时额外 +10 底分并 +1 金币。"),
        Triple("铁盾图腾", Color(0xFF475569), "挂载在单张牌上的铁盾图腾：结算该牌时额外 +20 底分，厚重稳定。"),
        Triple("玻璃图腾", Color(0xFF0284C7), "挂载在单张牌上的玻璃图腾：结算该牌时提供 ×1.35 独立乘区。"),
        Triple("回响图腾", Color(0xFF7E22CE), "挂载在单张牌上的回响图腾：让该牌在计分阶段额外复触 1 次。"),
        Triple("魔术图腾", Color(0xFF9333EA), "衍生图腾：结算该牌时有 30% 概率往左下角道具栏塞 1 张随机道具。"),
        Triple("复制图腾", Color(0xFF0D9488), "衍生图腾：结算该牌 +10 底分；若为本列长链终点，额外复制 1 张背面且无图腾的同点数牌进牌库。"),
        Triple("幸运图腾", Color(0xFFE11D48), "衍生图腾：结算该牌时有 35% 概率额外 +3 金币并永久 +0.35 倍率。"),
        Triple("暂存槽（HOLD）", Color(0xFF14B8A6), "位于第二行右侧的黄金暂存位，默认 1 格。可拖入或点击暂存单张顶牌，随时取回破局。")
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SolitaireDialogCard(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .heightIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "术语速查表",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SolitaireDialogInkDark
                )
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    entries.forEach { (term, accent, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.72f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = term,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accent
                                )
                                Text(
                                    text = desc,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = SolitaireDialogInkDark.copy(alpha = 0.86f)
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    SolitaireDialogButton(text = "知道了", onClick = onDismiss)
                }
            }
        }
    }
}


/**
 * Full-deck inspector dialog accessible from both the table stage info sheet and the shop header.
 * Groups all cards by suit sorted by rank, highlighting totems, color/wild modifications, and Boss-affected cards.
 */
@Composable
internal fun SolitaireDeckViewerDialog(
    run: SolitaireRoguelikeEngine.RunState,
    onDismiss: () -> Unit
) {
    val lockedCardIds = remember(run.tableau, run.lockedColumnIndex, run.kingChallenge) {
        if (run.kingChallenge == SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN &&
            run.lockedColumnIndex in run.tableau.indices
        ) {
            run.tableau[run.lockedColumnIndex].map { it.id }.toSet()
        } else emptySet()
    }
    val allEntries = remember(run.stock, run.waste, run.holdCards, run.tableau, lockedCardIds) {
        buildList {
            run.stock.forEach { add(it to "牌库") }
            run.waste.forEach { add(it to "废牌") }
            run.holdCards.forEach { add(it to "暂存") }
            run.tableau.forEachIndexed { colIdx, col ->
                col.forEach { card ->
                    add(card to if (card.id in lockedCardIds) "锁${colIdx + 1}" else "列${colIdx + 1}")
                }
            }
        }
    }
    val redCount = allEntries.count { it.first.isRed }
    val blackCount = (allEntries.size - redCount).coerceAtLeast(0)
    val redRatio = if (allEntries.isEmpty()) 0.5f else (redCount.toFloat() / allEntries.size.toFloat()).coerceIn(0f, 1f)
    val suitCounts = remember(allEntries) {
        SolitaireRoguelikeEngine.Suit.entries.associateWith { suit -> allEntries.count { it.first.suit == suit } }
    }
    val totemCount = allEntries.count { it.first.totem != null }
    val modifiedCount = allEntries.count { it.first.colorFlipped || it.first.wild }
    val hasCardLevelBossRestriction = run.kingChallenge in setOf(
        SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT,
        SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT,
        SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN,
        SolitaireRoguelikeEngine.KingChallenge.SHADOW_TABLE
    )
    val bossRestrictedCount = allEntries.count { (card, _) ->
        (run.kingChallenge == SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT && card.isRed) ||
            (run.kingChallenge == SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT && !card.isRed) ||
            (run.kingChallenge == SolitaireRoguelikeEngine.KingChallenge.SHADOW_TABLE && !card.faceUp) ||
            card.id in lockedCardIds
    }
    val suitOrder = listOf(
        SolitaireRoguelikeEngine.Suit.SPADES,
        SolitaireRoguelikeEngine.Suit.HEARTS,
        SolitaireRoguelikeEngine.Suit.CLUBS,
        SolitaireRoguelikeEngine.Suit.DIAMONDS
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SolitaireDialogCard(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 610.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header aligned with SolitaireGlossaryDialog & StageInfo, with refined circular close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "牌组检查器",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SolitaireDialogInkDark
                            )
                            Text(
                                text = "共 ${allEntries.size} 张",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SolitaireDialogMutedInk,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SolitaireDialogChipSoft)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "牌库 ${run.stock.size} · 废牌 ${run.waste.size} · 牌桌 ${run.tableau.sumOf { it.size }} · 暂存 ${run.holdCards.size}",
                            fontSize = 11.sp,
                            color = SolitaireDialogMutedInk
                        )
                    }
                }

                if (totemCount > 0 || modifiedCount > 0 || hasCardLevelBossRestriction) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (totemCount > 0) {
                            DeckStatBadge(
                                label = "图腾牌",
                                value = "$totemCount",
                                color = Color(0xFF7E22CE)
                            )
                        }
                        if (modifiedCount > 0) {
                            DeckStatBadge(
                                label = "改装牌",
                                value = "$modifiedCount",
                                color = Color(0xFF047857)
                            )
                        }
                        if (hasCardLevelBossRestriction) {
                            DeckStatBadge(
                                label = "Boss受限",
                                value = "$bossRestrictedCount",
                                color = Color(0xFFB91C1C)
                            )
                        }
                    }
                }

                if (run.kingChallenge != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEE2E2))
                            .border(1.dp, Color(0xFFFCA5A5), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "当前国王限制「${run.kingChallenge.title}」：${run.kingChallenge.desc}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF991B1B)
                        )
                    }
                }

                // 4-suit mini-card grid matching the game's two-tone card aesthetic
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 4.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                // Geometric Red/Black Deck Balance & Suit Telemetry Strip (non-capsule)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF3ECE1))
                        .border(0.8.dp, Color(0xFFD6CBB8), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "红牌 $redCount · 黑牌 $blackCount",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireDialogInkDark
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("♠${suitCounts[SolitaireRoguelikeEngine.Suit.SPADES] ?: 0}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                            Text("♥${suitCounts[SolitaireRoguelikeEngine.Suit.HEARTS] ?: 0}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                            Text("♣${suitCounts[SolitaireRoguelikeEngine.Suit.CLUBS] ?: 0}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                            Text("♦${suitCounts[SolitaireRoguelikeEngine.Suit.DIAMONDS] ?: 0}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF1E293B))
                    ) {
                        if (redRatio > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(redRatio)
                                    .fillMaxHeight()
                                    .background(Color(0xFFDC2626))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .width(1.5.dp)
                                .fillMaxHeight()
                                .background(Color.White.copy(alpha = 0.85f))
                        )
                    }
                }

                    suitOrder.forEach { suit ->
                        val suitCards = allEntries
                            .filter { it.first.suit == suit }
                            .sortedBy { it.first.rank }
                        val suitColor = if (suit.isRedDefault) SolitaireCardRed else SolitaireCardBlack
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = suit.symbol,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = suitColor
                                )
                                Text(
                                    text = when (suit) {
                                        SolitaireRoguelikeEngine.Suit.SPADES -> "黑桃"
                                        SolitaireRoguelikeEngine.Suit.HEARTS -> "红桃"
                                        SolitaireRoguelikeEngine.Suit.CLUBS -> "梅花"
                                        SolitaireRoguelikeEngine.Suit.DIAMONDS -> "方块"
                                    } + "（${suitCards.size}）",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SolitaireDialogInkDark
                                )
                            }
                            suitCards.chunked(7).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    rowItems.forEach { (card, zone) ->
                                        val isRestricted = (run.kingChallenge == SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT && card.isRed) ||
            (run.kingChallenge == SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT && !card.isRed) ||
                                            card.id in lockedCardIds
                                        val cardHeaderColor = if (card.isRed) SolitaireCardRed else SolitaireCardBlack
                                        val borderColor = when {
                                            card.totem == SolitaireRoguelikeEngine.Totem.GOLD -> Color(0xFFD97706)
                                            card.totem == SolitaireRoguelikeEngine.Totem.GLASS -> Color(0xFF0284C7)
                                            card.totem == SolitaireRoguelikeEngine.Totem.ECHO -> Color(0xFF7E22CE)
                                            card.totem == SolitaireRoguelikeEngine.Totem.IRON -> Color(0xFF475569)
                                            card.totem == SolitaireRoguelikeEngine.Totem.MAGIC -> Color(0xFF9333EA)
                                            card.totem == SolitaireRoguelikeEngine.Totem.CLONE -> Color(0xFF0D9488)
                                            card.totem == SolitaireRoguelikeEngine.Totem.LUCKY -> Color(0xFFE11D48)
                                            card.wild -> Color(0xFF059669)
                                            card.colorFlipped -> Color(0xFF0D9488)
                                            isRestricted -> Color(0xFFDC2626)
                                            else -> Color.Black.copy(alpha = 0.14f)
                                        }
                                        val bodyBg = when {
                                            isRestricted -> Color(0xFFFEE2E2)
                                            card.totem != null -> Color(0xFFFFFBEB)
                                            card.colorFlipped || card.wild -> Color(0xFFECFDF5)
                                            else -> Color.White
                                        }
                                        val tagText = when {
                                            card.totem != null -> card.totem.badge
                                            card.wild -> "百搭"
                                            card.colorFlipped -> "变色"
                                            card.id in lockedCardIds -> "锁定"
                                            else -> zone
                                        }
                                        val tagColor = when {
                                            card.totem == SolitaireRoguelikeEngine.Totem.GOLD -> Color(0xFFB45309)
                                            card.totem == SolitaireRoguelikeEngine.Totem.GLASS -> Color(0xFF0369A1)
                                            card.totem == SolitaireRoguelikeEngine.Totem.ECHO -> Color(0xFF6B21A8)
                                            card.totem == SolitaireRoguelikeEngine.Totem.IRON -> Color(0xFF334155)
                                            card.totem == SolitaireRoguelikeEngine.Totem.MAGIC -> Color(0xFF7E22CE)
                                            card.totem == SolitaireRoguelikeEngine.Totem.CLONE -> Color(0xFF0F766E)
                                            card.totem == SolitaireRoguelikeEngine.Totem.LUCKY -> Color(0xFFBE123C)
                                            card.wild || card.colorFlipped -> Color(0xFF047857)
                                            isRestricted -> Color(0xFFDC2626)
                                            else -> SolitaireDialogMutedInk
                                        }
                                        val shape = RoundedCornerShape(6.dp)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(shape)
                                                .background(bodyBg)
                                                .border(
                                                    width = if (card.totem != null || card.colorFlipped || card.wild || isRestricted) 1.5.dp else 0.8.dp,
                                                    color = borderColor,
                                                    shape = shape
                                                ),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            // Colored suit header bar matching SolitairePlayingCardFace
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(cardHeaderColor)
                                                    .padding(vertical = 2.5.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${card.rankLabel}${if (card.wild) "*" else ""}",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.5.dp, horizontal = 1.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = tagText,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    color = tagColor
                                                )
                                            }
                                        }
                                    }
                                    repeat(7 - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    SolitaireDialogButton(text = "知道了", onClick = onDismiss)
                }
            }
        }
    }
}

@Composable
private fun DeckStatBadge(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .border(0.8.dp, color.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = color, maxLines = 1, softWrap = false)
        Text(value, fontSize = 10.5.sp, fontWeight = FontWeight.Black, color = color, maxLines = 1, softWrap = false)
    }
}
