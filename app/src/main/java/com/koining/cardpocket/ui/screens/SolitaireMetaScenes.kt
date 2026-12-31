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
    SolitaireAchievementDef("SOLITAIRE_13", "完整接龙", "单叠达成 13 张及以上完整接龙（独立 ×1.5）", "连击"),
    SolitaireAchievementDef("PERFECT_BOARD", "全盘清台", "单次结算达成全盘完美匹配（无散牌 ×1.25）", "高分"),
    SolitaireAchievementDef("VIRTUAL_MASTER", "虚影大师", "单局累计计分 5 张及以上实体虚拟牌", "构筑"),
    SolitaireAchievementDef("POINT_INVESTOR", "点数宗师", "单局在商店购买 2 张及以上点数强化卡", "经济"),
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
    val categories = listOf("全部", "筹码", "倍率", "倍乘", "成长", "复触", "规则", "经济")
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
    onBack: () -> Unit
) {
    val listScroll = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (listScroll.value / 72f).coerceIn(0f, 1f) }
    }
    val nextXp = meta.nextRankRequiredXp
    val rankProgress = if (nextXp == null) {
        1f
    } else {
        val span = (nextXp - meta.currentRankBaseXp).coerceAtLeast(1)
        ((meta.metaCoins - meta.currentRankBaseXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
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
                    Text("皇家等级", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "Lv.${meta.xpRank} · ${meta.metaCoins} XP",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireGlowYellow
                    )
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

            // Current Rank & Fair-Start Summary Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF1F2422).copy(alpha = 0.92f))
                    .border(1.5.dp, SolitaireGlowYellow.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Lv.${meta.xpRank} · ${meta.xpRankTitle}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = SolitaireGlowYellow
                        )
                        Text(
                            text = if (nextXp != null) {
                                "距下一段位还需 ${(nextXp - meta.metaCoins).coerceAtLeast(0)} XP（${meta.metaCoins}/$nextXp）"
                            } else {
                                "已达最高皇家段位（累计 ${meta.metaCoins} XP）"
                            },
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SolitaireGlowYellow.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${meta.xpRank}/${SolitaireRoguelikeEngine.MAX_ROYAL_XP_RANK}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireGlowYellow
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(rankProgress.coerceAtLeast(0.03f))
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(SolitaireGlowYellow)
                    )
                }
                Text(
                    text = "公平开局制：每局固定 5 技能槽 · 3 出牌 · 6 金币 · 3 种基础切换牌各 1 张。闯关与每日目标自动累计 XP，解锁流派卡组与荣誉头衔。",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = Color.White.copy(alpha = 0.70f)
                )
            }

            // 10-Rank Content Unlock Track
            SolitaireRoguelikeEngine.ROYAL_XP_MILESTONES.forEach { milestone ->
                val unlocked = meta.xpRank >= milestone.rank
                val isCurrent = meta.xpRank == milestone.rank
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (unlocked) Color.White.copy(alpha = 0.94f)
                            else Color.White.copy(alpha = 0.62f)
                        )
                        .border(
                            width = if (isCurrent) 2.dp else 0.dp,
                            color = if (isCurrent) SolitaireGlowYellow else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (unlocked) Color(0xFF1F2422) else Color(0xFF78716C).copy(alpha = 0.35f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lv.${milestone.rank}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = if (unlocked) SolitaireGlowYellow else Color(0xFF57534E)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = milestone.title,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (unlocked) Color(0xFF1F2422) else Color(0xFF57534E)
                        )
                        Text(
                            text = milestone.unlockSummary,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = if (unlocked) Color(0xFF44403C) else Color(0xFF78716C)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (unlocked) Color(0xFF047857).copy(alpha = 0.14f)
                                else Color.Black.copy(alpha = 0.08f)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (unlocked) "已解锁" else "${milestone.requiredXp} XP",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (unlocked) Color(0xFF047857) else Color(0xFF57534E)
                        )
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
                                        text = "+$reward XP",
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
        Triple("底分（筹码）", Color(0xFF0EA5E9), "单叠内各张牌的基础点数、点数锻造与筹码技能之和。A=15，J/Q/K=12，2~10=点数+2。"),
        Triple("倍率", Color(0xFFEF4444), "逐叠独立结算：总分 = Σ (单叠底分 × 单叠倍率)。牌链越长起手叠牌倍率越高（4/6/8连达 ×2.5/×7/×16），+倍率类技能直接累加其上。"),
        Triple("倍乘", Color(0xFF7C3AED), "直接对当前单叠倍率执行乘法放大（×倍率），多张倍乘与成长卡连乘是爆分核心。"),
        Triple("复触", Color(0xFFF59E0B), "让符合条件的牌额外再次结算，不仅重复加底分，还会反复触发成长卡连乘与自增。"),
        Triple("金边图腾", Color(0xFFD97706), "挂载在单张牌上的金边图腾：结算该牌时额外 +10 底分并 +1 金币。"),
        Triple("铁盾图腾", Color(0xFF475569), "挂载在单张牌上的铁盾图腾：结算该牌时额外 +20 底分，厚重稳定。"),
        Triple("玻璃图腾", Color(0xFF0284C7), "挂载在单张牌上的玻璃图腾：结算该牌时使当前牌叠倍率 ×1.35。"),
        Triple("回响图腾", Color(0xFF7E22CE), "挂载在单张牌上的回响图腾：让该牌在计分阶段额外复触 1 次。"),
        Triple("魔术图腾", Color(0xFF9333EA), "衍生图腾：结算该牌 +8 底分，并有 30% 概率往左下角道具栏塞 1 张随机道具。"),
        Triple("复制图腾", Color(0xFF0D9488), "衍生图腾：结算该牌 +10 底分；若为本列长链终点，额外复制 1 张背面且无图腾的同点数牌进牌库。"),
        Triple("幸运图腾", Color(0xFFE11D48), "衍生图腾：结算该牌 +6 底分，并有 35% 概率额外 +3 金币且永久强化本局所有同点数牌 +4 底分。"),
        Triple("暂存槽（HOLD）", Color(0xFF14B8A6), "位于第二行右侧的黄金暂存位，默认 1 格。可拖入或点击暂存单张顶牌，随时取回破局。"),
        Triple("爆分（×N）", Color(0xFFD97706), "本关累计或预览得分达到目标分数的 2 倍及以上时在进度条右侧出现的视觉提示，×N 为达到目标分的整数倍（纯爽感反馈，无额外金币奖励）。"),
        Triple("百搭牌（「百」）", Color(0xFF059669), "经百搭改造并带翡翠绿边框的牌：可叠放在任意牌或空列上，也可承接任意牌，轻松衔接长链。"),
        Triple("改色牌（「换」）", Color(0xFFEC4899), "经「反转红黑」改造后带「换」角标的牌：红黑接龙属性永久反转，但保留原本花色判定。"),
        Triple("弃牌重整", Color(0xFFEA580C), "当前牌面无任何合法计分链（预览 0 分）时，右下角结算按钮变为「弃牌重整」，消耗 1 次出牌机会重洗当前牌桌。"),
        Triple("虚拟牌（「虚」）", Color(0xFF0891B2), "带有青蓝幽灵边框与「虚」角标的本关临时牌：可正常叠牌计分或丢入 DROP 弃置，本关结束后自动消散，不污染永久牌库。"),
        Triple("完整接龙与全盘完美", Color(0xFFD97706), "单叠链长达到 13 张触发「完整接龙 ×1.5」（多条叠加赏金币）；结算时至少 8 张计分牌且全桌无任何暗牌和散牌触发「全盘完美 ×1.25 与 +3 金币」。"),
        Triple("点数强化卡", Color(0xFF0F766E), "商店专属永久成长货位，购买后永久提升指定点数牌的底分或计分倍率，持续整局生效。"),
        Triple("焚毁删牌", Color(0xFFDC2626), "消耗道具将选中牌永久移出本局牌库，精简卡组以提高核心牌上手率（牌库不少于 6 张时可用）。"),
        Triple("皇冠赐福", Color(0xFFB45309), "每 3 关击败国王首领后触发的 3 选 1 永久局内强化（如扩容暂存/弃置格、商店刷新减价等）。"),
        Triple("商店盲包与锁定", Color(0xFF6366F1), "商店可购买 3 选 1 技能盲包或道具盲包（放弃领取可返还部分金币），也可花金币锁定商品留到下一关商店（手动解锁不退费）。"),
        Triple("皇家经验（XP）", Color(0xFFB45309), "每局结算与每日目标累计的局外经验值，自动提升「皇家等级」（Lv.1–10），用于解锁流派卡组与段位称号，不破坏单局公平开局数值。")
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
    val lockedCardIds = remember(run.tableau, run.lockedColumnIndex, run.kingChallenge, run.extraKingChallenges) {
        if (run.hasChallenge(SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN) &&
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
    val hasCardLevelBossRestriction = run.activeChallenges.any {
        it in setOf(
            SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT,
            SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT,
            SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN,
            SolitaireRoguelikeEngine.KingChallenge.SHADOW_TABLE
        )
    }
    val bossRestrictedCount = allEntries.count { (card, _) ->
        (run.hasChallenge(SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT) && card.isRed) ||
            (run.hasChallenge(SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT) && !card.isRed) ||
            (run.hasChallenge(SolitaireRoguelikeEngine.KingChallenge.SHADOW_TABLE) && !card.faceUp) ||
            card.id in lockedCardIds
    }
    var deckFilter by remember { mutableStateOf("ALL") }
    val forgedCount = allEntries.count { (run.rankBonusChips[it.first.rank] ?: 0) > 0 }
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

                if (run.rankBonusChips.isNotEmpty()) {
                    val forgedSummary = run.rankBonusChips.entries
                        .sortedBy { it.key }
                        .joinToString(" · ") { (rk, bonus) ->
                            val lbl = when (rk) { 1 -> "A"; 11 -> "J"; 12 -> "Q"; 13 -> "K"; else -> rk.toString() }
                            "$lbl+$bonus"
                        }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEF3C7))
                            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "⚒ 永久锻造底分：$forgedSummary",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF92400E)
                        )
                    }
                }

                // Quick filter chips for suits, totems, and forged cards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val filterOptions = listOf(
                        "ALL" to "全部",
                        "SPADES" to "♠黑桃",
                        "HEARTS" to "♥红桃",
                        "CLUBS" to "♣梅花",
                        "DIAMONDS" to "♦方块",
                        "TOTEM" to "图腾($totemCount)",
                        "FORGED" to "已锻造($forgedCount)"
                    )
                    filterOptions.forEach { (key, label) ->
                        val active = deckFilter == key
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) SolitaireDialogInkDark else SolitaireDialogChipSoft)
                                .clickable { deckFilter = key }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) SolitaireGlowYellow else SolitaireDialogInkDark
                            )
                        }
                    }
                }

                if (run.activeChallenges.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEE2E2))
                            .border(1.dp, Color(0xFFFCA5A5), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        run.activeChallenges.forEach { challenge ->
                            Text(
                                text = "当前国王限制「${challenge.title}」：${challenge.desc}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF991B1B)
                            )
                        }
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

                    val visibleSuits = suitOrder.filter { suit ->
                        when (deckFilter) {
                            "SPADES" -> suit == SolitaireRoguelikeEngine.Suit.SPADES
                            "HEARTS" -> suit == SolitaireRoguelikeEngine.Suit.HEARTS
                            "CLUBS" -> suit == SolitaireRoguelikeEngine.Suit.CLUBS
                            "DIAMONDS" -> suit == SolitaireRoguelikeEngine.Suit.DIAMONDS
                            else -> true
                        }
                    }
                    val totalMatchedInFilter = visibleSuits.sumOf { suit ->
                        allEntries.count { (card, _) ->
                            card.suit == suit && when (deckFilter) {
                                "TOTEM" -> card.totem != null
                                "FORGED" -> (run.rankBonusChips[card.rank] ?: 0) > 0
                                else -> true
                            }
                        }
                    }
                    if (totalMatchedInFilter == 0 && deckFilter != "ALL") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 22.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "当前筛选条件下暂无卡牌",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SolitaireDialogMutedInk
                            )
                        }
                    }
                    visibleSuits.forEach { suit ->
                        val suitCards = allEntries
                            .filter { (card, _) ->
                                card.suit == suit && when (deckFilter) {
                                    "TOTEM" -> card.totem != null
                                    "FORGED" -> (run.rankBonusChips[card.rank] ?: 0) > 0
                                    else -> true
                                }
                            }
                            .sortedBy { it.first.rank }
                        if (suitCards.isEmpty() && deckFilter != "ALL") return@forEach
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
                                        val isRestricted = (run.hasChallenge(SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT) && card.isRed) ||
                                            (run.hasChallenge(SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT) && !card.isRed) ||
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
                                            card.isVirtual -> "虚拟"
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
