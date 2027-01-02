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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.zIndex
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
    SolitaireAchievementDef("SHOP_BUY_6", "精打细算", "单局累计购买 ≥ 6 件商品", "经济"),
    SolitaireAchievementDef("SOLITAIRE_13", "完整接龙", "单叠达成 13 张及以上完整接龙（独立 1.5x）", "连链"),
    SolitaireAchievementDef("PERFECT_BOARD", "全盘清台", "单次结算达成全盘完美匹配（无散牌 1.25x）", "高分"),
    SolitaireAchievementDef("VIRTUAL_MASTER", "虚影大师", "单局累计计分 5 张及以上虚影牌", "收集"),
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
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId, List<SolitaireRoguelikeEngine.PerkId>) -> Unit,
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
    val pageSize = 16
    val totalPages = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    var currentPage by remember(selectedCat, selectedUnlockFilter, discovered.size) { mutableStateOf(0) }
    if (currentPage >= totalPages) currentPage = (totalPages - 1).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .stableStatusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 16.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header bar (unified dark translucent style matching SolitaireCollectionScene)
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .solitairePressable { previewAll = !previewAll }
                        .clip(CircleShape)
                        .background(if (previewAll) SolitaireGlowYellow.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.26f))
                        .border(
                            width = 1.dp,
                            color = if (previewAll) SolitaireGlowYellow else Color.White.copy(alpha = 0.18f),
                            shape = CircleShape
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (previewAll) "已翻开" else "全部翻转",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (previewAll) SolitaireGlowYellow else Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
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
        }

        // Collection completion progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(6.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.28f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((discovered.size.toFloat() / allPerks.size.coerceAtLeast(1)).coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(SolitaireGlowYellow)
            )
        }

        // Category pills (dark translucent glass style, gold active state)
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
                        .solitairePressable { selectedCat = cat }
                        .clip(CircleShape)
                        .background(if (active) SolitaireGlowYellow else Color.Black.copy(alpha = 0.26f))
                        .border(
                            width = 1.dp,
                            color = if (active) Color.Transparent else Color.White.copy(alpha = 0.16f),
                            shape = CircleShape
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$cat $got/$total",
                        fontSize = 11.5.sp,
                        fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        color = if (active) Color(0xFF141824) else Color.White.copy(alpha = 0.88f)
                    )
                }
            }
            Spacer(modifier = Modifier.width(9.dp))
        }

        // Pure unlock status filter row (left) + optional clear-new action (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                unlockFilters.forEach { filter ->
                    val active = selectedUnlockFilter == filter
                    Box(
                        modifier = Modifier
                            .solitairePressable { selectedUnlockFilter = filter }
                            .clip(CircleShape)
                            .background(if (active) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.22f))
                            .border(
                                width = 1.dp,
                                color = if (active) SolitaireGlowYellow.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.14f),
                                shape = CircleShape
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = filter,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (active) SolitaireGlowYellow else Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            if (recentlyDiscovered.isNotEmpty() && onClearAllNew != null) {
                Box(
                    modifier = Modifier
                        .solitairePressable(onClick = onClearAllNew)
                        .clip(CircleShape)
                        .background(Color(0xFFDC2626))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "全部已读",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Open borderless 4x4 card showcase directly on the tabletop theme
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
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
                            animationSpec = tween(240, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) { if (forward) it / 3 else -it / 3 } + fadeIn(tween(200))
                        val outSlide = slideOutHorizontally(
                            animationSpec = tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) { if (forward) -it / 3 else it / 3 } + fadeOut(tween(160))
                        (inSlide togetherWith outSlide) using androidx.compose.animation.SizeTransform(clip = true)
                    }
                },
                modifier = Modifier.fillMaxSize(),
                label = "solidex_page_flip"
            ) { (animCat, animUnlockFilter, animPage) ->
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
                if (animPagePerks.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (animUnlockFilter == "已解锁") "该分类暂无已解锁技能卡" else "该分类已全部解锁！",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                                            .solitairePressable { onInspectPerk(perk, animFiltered) }
                                            .then(
                                                if (isNewlyFound) {
                                                    Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .border(1.8.dp, SolitaireGlowYellow.copy(alpha = newGlowAlpha), RoundedCornerShape(10.dp))
                                                } else Modifier
                                            )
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

        // Bottom-pinned pagination controls
        if (totalPages > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val hasPrev = currentPage > 0
                val hasNext = currentPage < totalPages - 1
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .solitairePressable(enabled = hasPrev) { currentPage-- }
                        .clip(CircleShape)
                        .background(if (hasPrev) Color.Black.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.05f))
                        .border(
                            width = 1.dp,
                            color = if (hasPrev) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.10f),
                            shape = CircleShape
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "‹ 上一页",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hasPrev) Color.White.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.34f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (totalPages <= 7) {
                        repeat(totalPages) { idx ->
                            val active = idx == currentPage
                            Box(
                                modifier = Modifier
                                    .size(width = if (active) 18.dp else 6.dp, height = 6.dp)
                                    .solitairePressable { currentPage = idx }
                                    .clip(CircleShape)
                                    .background(
                                        if (active) SolitaireGlowYellow else Color.White.copy(alpha = 0.28f)
                                    )
                            )
                        }
                    } else {
                        Text(
                            text = "第 ${currentPage + 1} / $totalPages 页",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .solitairePressable(enabled = hasNext) { currentPage++ }
                        .clip(CircleShape)
                        .background(if (hasNext) Color.Black.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.05f))
                        .border(
                            width = 1.dp,
                            color = if (hasNext) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.10f),
                            shape = CircleShape
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "下一页 ›",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hasNext) Color.White.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.34f)
                    )
                }
            }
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
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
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

            // Current Rank & Fair-Start Summary Card (borderless dark-glass)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.30f))
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.09f),
                                    Color.Transparent
                                ),
                                center = Offset(340f, 0f),
                                radius = 440f
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Lv.${meta.xpRank} · ${meta.xpRankTitle}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFEF08A)
                            )
                            Text(
                                text = if (nextXp != null) {
                                    "距下一段位还需 ${(nextXp - meta.metaCoins).coerceAtLeast(0)} XP（${meta.metaCoins}/$nextXp）"
                                } else {
                                    "已达最高皇家段位（累计 ${meta.metaCoins} XP）"
                                },
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.74f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .padding(horizontal = 11.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${meta.xpRank} / ${SolitaireRoguelikeEngine.MAX_ROYAL_XP_RANK}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(rankProgress.coerceAtLeast(0.03f))
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B))
                                    )
                                )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = "公平开局制：标准牌组开局 5 技能槽 · 3 次结算 · 6 金币 · 3 种基础改牌卡各 1 张 + 1 张重洗（特殊牌组有专属调整）。闯关与每日目标自动累计 XP，解锁流派卡组与荣誉头衔。",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            Text(
                text = "段位解锁路线",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.64f),
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            // 10-Rank Content Unlock Track (borderless dark-glass)
            SolitaireRoguelikeEngine.ROYAL_XP_MILESTONES.forEach { milestone ->
                val unlocked = meta.xpRank >= milestone.rank
                val isCurrent = meta.xpRank == milestone.rank
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            when {
                                isCurrent -> Color.White.copy(alpha = 0.16f)
                                unlocked -> Color.White.copy(alpha = 0.08f)
                                else -> Color.Black.copy(alpha = 0.22f)
                            }
                        )
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isCurrent) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFDE047))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isCurrent -> Color.Black.copy(alpha = 0.36f)
                                    unlocked -> Color.Black.copy(alpha = 0.26f)
                                    else -> Color.White.copy(alpha = 0.06f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lv.${milestone.rank}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = when {
                                isCurrent -> Color(0xFFFEF08A)
                                unlocked -> Color.White.copy(alpha = 0.90f)
                                else -> Color.White.copy(alpha = 0.44f)
                            }
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = milestone.title,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (unlocked) Color.White else Color.White.copy(alpha = 0.56f)
                        )
                        Text(
                            text = milestone.unlockSummary,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = if (unlocked) Color.White.copy(alpha = 0.76f) else Color.White.copy(alpha = 0.42f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> Color.White.copy(alpha = 0.14f)
                                    unlocked -> Color(0xFF34D399).copy(alpha = 0.16f)
                                    else -> Color.White.copy(alpha = 0.07f)
                                }
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = when {
                                isCurrent -> "当前段位"
                                unlocked -> "已解锁"
                                else -> "${milestone.requiredXp} XP"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = when {
                                isCurrent -> Color(0xFFFEF08A)
                                unlocked -> Color(0xFF6EE7B7)
                                else -> Color.White.copy(alpha = 0.56f)
                            }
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
 * Dedicated full-screen Achievements scene with real ProgressiveBlurTopContainer,
 * unified progress & personal records card, and custom vector trophy medallion cards.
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

    val totalCount = SolitaireAchievementCatalog.size
    val achievedCount = SolitaireAchievementCatalog.count { it.id in meta.unlockedAchievements }
    val earnedXp = remember(meta.unlockedAchievements) {
        SolitaireAchievementCatalog
            .filter { it.id in meta.unlockedAchievements }
            .sumOf { SolitaireRoguelikeEngine.achievementRewardCoins(it.id) }
    }
    val totalXp = remember {
        SolitaireAchievementCatalog.sumOf { SolitaireRoguelikeEngine.achievementRewardCoins(it.id) }
    }
    val completionRatio = (achievedCount.toFloat() / totalCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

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
                    .padding(top = 14.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                            text = "$achievedCount / $totalCount",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireGlowYellow
                        )
                    }
                }

                // Single-row category filter strip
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
                                .solitairePressable { selectedCat = cat }
                                .clip(CircleShape)
                                .background(if (active) SolitaireGlowYellow else Color.Black.copy(alpha = 0.24f))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(
                modifier = Modifier
                    .stableStatusBarsPadding()
                    .height(114.dp)
            )

            // Unified overview & personal best records card (borderless translucent dark glass)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Overall achievement completion & XP summary
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "徽章进度",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "${(completionRatio * 100f).toInt()}%",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SolitaireGlowYellow
                            )
                        }
                        Text(
                            text = "已获 $earnedXp / $totalXp XP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.68f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(completionRatio)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFF59E0B), SolitaireGlowYellow)
                                    )
                                )
                        )
                    }
                }

                // Subtle hairline divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.6.dp)
                        .background(Color.White.copy(alpha = 0.08f))
                )

                // Personal best records header + segmented mode pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "个人最佳纪录",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        recordModes.forEach { mode ->
                            val active = selectedRecordMode == mode
                            Box(
                                modifier = Modifier
                                    .solitairePressable { selectedRecordMode = mode }
                                    .clip(CircleShape)
                                    .background(if (active) SolitaireGlowYellow else Color.Transparent)
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = mode,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) SolitaireDialogInkDark else Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }

                // Clean 3-column stat strip with vertical hairlines
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (selectedRecordMode) {
                        "奇旅" -> {
                            RecordStatTile("最高关卡", "第 ${meta.bestStage} 关", Modifier.weight(1f))
                            RecordStatDivider()
                            RecordStatTile("单轮最高", SolitaireRoguelikeEngine.formatScore(meta.bestSingleScore), Modifier.weight(1f))
                            RecordStatDivider()
                            RecordStatTile("最长牌链", "${meta.bestChainLength} 连", Modifier.weight(1f))
                        }
                        "每日" -> {
                            val dailyBestStage = maxOf(
                                meta.dailyBestStage,
                                meta.recentRuns.filter { it.isDaily }.maxOfOrNull { it.stage } ?: 0,
                                meta.dailyHistory.maxOfOrNull { it.stage } ?: 0
                            )
                            RecordStatTile("最高分", SolitaireRoguelikeEngine.formatScore(meta.dailyBestScore), Modifier.weight(1f))
                            RecordStatDivider()
                            RecordStatTile("最高关卡", if (dailyBestStage > 0) "第 $dailyBestStage 关" else "—", Modifier.weight(1f))
                            RecordStatDivider()
                            RecordStatTile("连续打卡", "${meta.dailyStreak} 天", Modifier.weight(1f))
                        }
                        else -> {
                            val bestTime = if (classicStats.bestTimeSec in 1 until Int.MAX_VALUE) {
                                String.format(java.util.Locale.US, "%d:%02d", classicStats.bestTimeSec / 60, classicStats.bestTimeSec % 60)
                            } else "—"
                            val bestMoves = if (classicStats.fewestMoves > 0) "${classicStats.fewestMoves} 步" else "—"
                            RecordStatTile("总胜场", "${classicStats.wins} 胜", Modifier.weight(1f))
                            RecordStatDivider()
                            RecordStatTile("最短用时", bestTime, Modifier.weight(1f))
                            RecordStatDivider()
                            RecordStatTile("最少步数", bestMoves, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Section header + inline unlock-state segmented filter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (selectedCat == "全部") "徽章列表" else "${selectedCat}徽章",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "${filtered.size} 项",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.56f)
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.24f))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    filters.forEach { f ->
                        val active = selectedFilter == f
                        Box(
                            modifier = Modifier
                                .solitairePressable { selectedFilter = f }
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 3.5.dp)
                        ) {
                            Text(
                                text = f,
                                fontSize = 10.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) SolitaireDialogInkDark else Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.18f))
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedFilter == "已解锁") "该分类暂无已解锁成就" else "该分类成就已全部达成！",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filtered.forEach { ach ->
                        val unlocked = ach.id in meta.unlockedAchievements
                        val reward = SolitaireRoguelikeEngine.achievementRewardCoins(ach.id)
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
                        AchievementMedalCard(
                            ach = ach,
                            unlocked = unlocked,
                            rewardXp = reward,
                            progressPair = progressPair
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

private fun achievementCategoryAccent(category: String): Color = when (category) {
    "闯关" -> Color(0xFFFACC15)
    "连链" -> Color(0xFF34D399)
    "高分" -> Color(0xFFFB7185)
    "收集" -> Color(0xFFA78BFA)
    "经济" -> Color(0xFFF59E0B)
    "经典" -> Color(0xFF38BDF8)
    else -> SolitaireGlowYellow
}

@Composable
private fun AchievementMedalCard(
    ach: SolitaireAchievementDef,
    unlocked: Boolean,
    rewardXp: Int,
    progressPair: Pair<Int, Int>?
) {
    val accent = achievementCategoryAccent(ach.category)
    val cardShape = RoundedCornerShape(18.dp)
    val backgroundBrush = if (unlocked) {
        Brush.horizontalGradient(
            colors = listOf(
                accent.copy(alpha = 0.16f),
                Color(0xCC121720),
                Color(0xC0121720)
            )
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.22f),
                Color.Black.copy(alpha = 0.18f)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(backgroundBrush)
            .then(
                if (unlocked) {
                    Modifier.border(
                        width = 0.8.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.45f),
                                Color.White.copy(alpha = 0.10f)
                            )
                        ),
                        shape = cardShape
                    )
                } else {
                    Modifier
                }
            )
    ) {
        // Subtle left accent bar for unlocked trophies
        if (unlocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(3.dp)
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.92f))
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 13.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AchievementMedalEmblem(
                category = ach.category,
                accent = accent,
                unlocked = unlocked
            )

            // Center title, category label, description, and optional progress bar
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = ach.title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (unlocked) Color.White else Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = ach.category,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (unlocked) accent.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.42f),
                        maxLines = 1
                    )
                }
                Text(
                    text = ach.desc,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = if (unlocked) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.52f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (progressPair != null && !unlocked) {
                    val cur = progressPair.first.coerceIn(0, progressPair.second)
                    val target = progressPair.second.coerceAtLeast(1)
                    val frac = (cur.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.86f))
                            )
                        }
                        Text(
                            text = "$cur / $target",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.58f)
                        )
                    }
                }
            }

            // Right reward & status column
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (unlocked) SolitaireGlowYellow.copy(alpha = 0.16f)
                            else Color.White.copy(alpha = 0.06f)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "+$rewardXp XP",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (unlocked) SolitaireGlowYellow else SolitaireGlowYellow.copy(alpha = 0.58f)
                    )
                }
                Text(
                    text = if (unlocked) "已达成" else "未解锁",
                    fontSize = 10.sp,
                    fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Medium,
                    color = if (unlocked) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.38f)
                )
            }
        }
    }
}

/**
 * Custom vector medallion for each achievement category:
 * metallic double-ring sheen + corner check seal when unlocked;
 * recessed etched silhouette when locked.
 */
@Composable
private fun AchievementMedalEmblem(
    category: String,
    accent: Color,
    unlocked: Boolean
) {
    Box(
        modifier = Modifier.size(50.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) / 2f

            // Outer medallion disc
            if (unlocked) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.30f),
                            accent.copy(alpha = 0.09f),
                            Color(0xFF10151E).copy(alpha = 0.72f)
                        ),
                        center = Offset(cx, cy * 0.85f),
                        radius = r * 1.15f
                    ),
                    radius = r - 1.dp.toPx(),
                    center = Offset(cx, cy)
                )
                // Metallic outer ring
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.92f),
                            accent.copy(alpha = 0.32f),
                            accent.copy(alpha = 0.72f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    ),
                    radius = r - 1.5.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                // Inner delicate ring
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = r - 5.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 0.7.dp.toPx())
                )
            } else {
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = r - 1.dp.toPx(),
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = r - 1.5.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            val iconColor = if (unlocked) accent else Color.White.copy(alpha = 0.36f)
            val strokePx = 1.9.dp.toPx()

            when (category) {
                "闯关" -> {
                    // Royal 3-point crown
                    val crown = Path().apply {
                        moveTo(cx - r * 0.44f, cy + r * 0.24f)
                        lineTo(cx - r * 0.50f, cy - r * 0.20f)
                        lineTo(cx - r * 0.20f, cy + r * 0.02f)
                        lineTo(cx, cy - r * 0.34f)
                        lineTo(cx + r * 0.20f, cy + r * 0.02f)
                        lineTo(cx + r * 0.50f, cy - r * 0.20f)
                        lineTo(cx + r * 0.44f, cy + r * 0.24f)
                        close()
                    }
                    if (unlocked) {
                        drawPath(crown, color = iconColor.copy(alpha = 0.24f))
                    }
                    drawPath(
                        crown,
                        color = iconColor,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawLine(
                        color = iconColor,
                        start = Offset(cx - r * 0.40f, cy + r * 0.38f),
                        end = Offset(cx + r * 0.40f, cy + r * 0.38f),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                }
                "连链" -> {
                    // Interlocking twin diamond links
                    val leftDiamond = Path().apply {
                        moveTo(cx - r * 0.16f, cy - r * 0.34f)
                        lineTo(cx + r * 0.14f, cy)
                        lineTo(cx - r * 0.16f, cy + r * 0.34f)
                        lineTo(cx - r * 0.46f, cy)
                        close()
                    }
                    val rightDiamond = Path().apply {
                        moveTo(cx + r * 0.16f, cy - r * 0.34f)
                        lineTo(cx + r * 0.46f, cy)
                        lineTo(cx + r * 0.16f, cy + r * 0.34f)
                        lineTo(cx - r * 0.14f, cy)
                        close()
                    }
                    if (unlocked) {
                        drawPath(leftDiamond, color = iconColor.copy(alpha = 0.16f))
                        drawPath(rightDiamond, color = iconColor.copy(alpha = 0.16f))
                    }
                    drawPath(leftDiamond, color = iconColor, style = Stroke(width = strokePx, join = StrokeJoin.Round))
                    drawPath(rightDiamond, color = iconColor, style = Stroke(width = strokePx, join = StrokeJoin.Round))
                }
                "高分" -> {
                    // Radiant 4-point starburst
                    val star = Path().apply {
                        moveTo(cx, cy - r * 0.48f)
                        quadraticTo(cx + r * 0.08f, cy - r * 0.08f, cx + r * 0.48f, cy)
                        quadraticTo(cx + r * 0.08f, cy + r * 0.08f, cx, cy + r * 0.48f)
                        quadraticTo(cx - r * 0.08f, cy + r * 0.08f, cx - r * 0.48f, cy)
                        quadraticTo(cx - r * 0.08f, cy - r * 0.08f, cx, cy - r * 0.48f)
                        close()
                    }
                    if (unlocked) {
                        drawPath(star, color = iconColor.copy(alpha = 0.28f))
                    }
                    drawPath(star, color = iconColor, style = Stroke(width = strokePx, join = StrokeJoin.Round))
                }
                "收集" -> {
                    // Stacked playing cards emblem
                    val backCardTopLeft = Offset(cx - r * 0.38f, cy - r * 0.34f)
                    val frontCardTopLeft = Offset(cx - r * 0.18f, cy - r * 0.22f)
                    val cardSize = Size(r * 0.56f, r * 0.72f)
                    val cr = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    drawRoundRect(
                        color = iconColor.copy(alpha = if (unlocked) 0.55f else 0.28f),
                        topLeft = backCardTopLeft,
                        size = cardSize,
                        cornerRadius = cr,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    if (unlocked) {
                        drawRoundRect(
                            color = iconColor.copy(alpha = 0.22f),
                            topLeft = frontCardTopLeft,
                            size = cardSize,
                            cornerRadius = cr
                        )
                    }
                    drawRoundRect(
                        color = iconColor,
                        topLeft = frontCardTopLeft,
                        size = cardSize,
                        cornerRadius = cr,
                        style = Stroke(width = strokePx)
                    )
                    // Small diamond pip inside front card
                    val px = frontCardTopLeft.x + cardSize.width / 2f
                    val py = frontCardTopLeft.y + cardSize.height / 2f
                    val pip = Path().apply {
                        moveTo(px, py - r * 0.13f)
                        lineTo(px + r * 0.10f, py)
                        lineTo(px, py + r * 0.13f)
                        lineTo(px - r * 0.10f, py)
                        close()
                    }
                    drawPath(pip, color = iconColor)
                }
                "经济" -> {
                    // Embossed royal coin
                    drawCircle(
                        color = if (unlocked) iconColor.copy(alpha = 0.22f) else Color.Transparent,
                        radius = r * 0.42f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = iconColor,
                        radius = r * 0.42f,
                        center = Offset(cx, cy),
                        style = Stroke(width = strokePx)
                    )
                    val innerGem = Path().apply {
                        moveTo(cx, cy - r * 0.20f)
                        lineTo(cx + r * 0.16f, cy)
                        lineTo(cx, cy + r * 0.20f)
                        lineTo(cx - r * 0.16f, cy)
                        close()
                    }
                    drawPath(innerGem, color = iconColor)
                }
                else -> {
                    // Classic spade crest
                    val spade = Path().apply {
                        moveTo(cx, cy - r * 0.44f)
                        cubicTo(
                            cx + r * 0.48f, cy - r * 0.04f,
                            cx + r * 0.42f, cy + r * 0.30f,
                            cx + r * 0.08f, cy + r * 0.16f
                        )
                        lineTo(cx + r * 0.18f, cy + r * 0.42f)
                        lineTo(cx - r * 0.18f, cy + r * 0.42f)
                        lineTo(cx - r * 0.08f, cy + r * 0.16f)
                        cubicTo(
                            cx - r * 0.42f, cy + r * 0.30f,
                            cx - r * 0.48f, cy - r * 0.04f,
                            cx, cy - r * 0.44f
                        )
                        close()
                    }
                    if (unlocked) {
                        drawPath(spade, color = iconColor.copy(alpha = 0.28f))
                    }
                    drawPath(spade, color = iconColor, style = Stroke(width = strokePx, join = StrokeJoin.Round))
                }
            }
        }

        // Tiny emerald check seal on unlocked medallions
        if (unlocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981))
                    .border(1.4.dp, Color(0xFF0E131B), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

@Composable
private fun RecordStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = value,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Black,
            color = SolitaireGlowYellow,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.65f),
            maxLines = 1
        )
    }
}

@Composable
private fun RecordStatDivider() {
    Box(
        modifier = Modifier
            .width(0.6.dp)
            .height(26.dp)
            .background(Color.White.copy(alpha = 0.10f))
    )
}


@Composable
internal fun SolitaireGlossaryDialog(
    onDismiss: () -> Unit
) {
    val entries = listOf(
        Triple("底分（筹码）", Color(0xFF0EA5E9), "单叠内各张牌的基础点数、点数锻造与筹码技能之和。A=15，J/Q/K=12，2~10=点数+2。"),
        Triple("倍率", Color(0xFFEF4444), "逐叠独立结算：总分 = Σ (单叠底分 × 单叠倍率)。起手 1x，单列每越过右侧 5 档虚线（4/6/8/10/12 张）依次累加 +1.2x/+1.5x/+2x/+4x/+8x，+倍率类技能同步累加其上。"),
        Triple("倍乘", Color(0xFF7C3AED), "直接对当前单叠倍率执行乘法放大（×倍率），多张倍乘与成长卡连乘是爆分核心。"),
        Triple("复触", Color(0xFFF59E0B), "让符合条件的牌额外再次结算，不仅重复加底分，还会多次触发单牌图腾与成长卡永久自增。"),
        Triple("金边图腾", Color(0xFFD97706), "挂载在单张牌上的金边图腾：结算该牌时额外 +10 底分并 +1 金币。"),
        Triple("铁盾图腾", Color(0xFF475569), "挂载在单张牌上的铁盾图腾：结算该牌时额外 +20 底分，厚重稳定。"),
        Triple("玻璃图腾", Color(0xFF0284C7), "挂载在单张牌上的玻璃图腾：结算该牌时使当前牌叠倍率 1.35x。"),
        Triple("回响图腾", Color(0xFF7E22CE), "挂载在单张牌上的回响图腾：让该牌在计分阶段额外复触 1 次。"),
        Triple("魔术图腾", Color(0xFF9333EA), "衍生图腾：结算该牌 +8 底分，并有 30% 概率往左下角道具栏塞 1 张随机道具。"),
        Triple("复制图腾", Color(0xFF0D9488), "衍生图腾：结算该牌 +10 底分；若为本列长链终点，额外复制 1 张背面且无图腾的同点数牌进牌库。"),
        Triple("幸运图腾", Color(0xFFE11D48), "衍生图腾：结算该牌 +6 底分，并有 35% 概率额外 +3 金币且永久强化本局所有同点数牌 +4 底分。"),
        Triple("刷新图腾", Color(0xFF06B6D4), "衍生图腾：结算该牌 +6 底分，返还 1 次免费牌库重洗，并自动翻开牌桌 1 张暗牌。"),
        Triple("谜题图腾", Color(0xFFA855F7), "衍生图腾：结算该牌时随机复刻金边、玻璃、铁盾或幸运图腾效果。"),
        Triple("独立镀膜（4 种）", Color(0xFF38BDF8), "与图腾独立共存的牌面强化：箔金（+15 底分）、全息（+0.35x 倍率）、电击（相邻计分牌各 +12 底分）、蜕变（每次结算后点数永久 +1，K→A）。"),
        Triple("暂存槽（HOLD）", Color(0xFF14B8A6), "位于牌桌顶栏右侧的暂存位（默认未解锁，可通过「暂存扩容」技能卡或「黄金暗袋」王冠祝福解锁，最多 3 格）。每格可暂存 1 张顶牌，随时取回破局。"),
        Triple("爆分（Nx）", Color(0xFFD97706), "本关累计或预览得分达到目标分数的 2 倍及以上时在进度条右侧出现的视觉提示，Nx 为达到目标分的整数倍（纯爽感反馈，不参与计分乘法）。"),
        Triple("百搭牌（「百」）", Color(0xFF059669), "经百搭改造并带翡翠绿边框的牌：可叠放在任意牌或空列上，也可承接任意牌，轻松衔接长链。"),
        Triple("改色牌（「换」）", Color(0xFFEC4899), "经右下「变色刷」改牌卡改造后的牌：本关临时反转红黑接龙属性（保留原本花色判定），过关后恢复原貌，不污染下关永久牌库。"),
        Triple("重发", Color(0xFFEA580C), "当前牌面无任何合法计分链（预览 0 分）时，右下角结算按钮变为「重发」，消耗 1 次结算机会重洗当前牌桌；若仅剩最后 1 次结算机会，按钮变为红色「结束」，确认后直接结束本局。"),
        Triple("虚影牌（「虚」）", Color(0xFF0891B2), "带有青蓝幽灵边框与「虚」角标的本关临时实体牌：可正常叠牌计分，本关结束后自动消散，不可施加永久图腾或镀膜。"),
        Triple("完整接龙与全盘完美", Color(0xFFD97706), "单叠链长达到 13 张触发「完整接龙（该列倍率 1.5x）」（多条叠加赏金币）；结算时至少 8 张计分牌且全桌无任何暗牌和散牌触发「全盘完美（本次全桌总分 1.25x 与 +3 金币）」。"),
        Triple("点数强化卡", Color(0xFF0F766E), "商店专属永久成长货位，购买后永久提升指定点数牌的底分或计分倍率，持续整局生效。"),
        Triple("焚毁删牌", Color(0xFFDC2626), "消耗道具将选中牌永久移出本局牌库，精简卡组以提高核心牌上手率（牌库不少于 6 张时可用，不可用于虚影牌）。"),
        Triple("王冠祝福", Color(0xFFB45309), "每 3 关击败国王首领后触发的 3 选 1 永久局内强化（如解锁或扩容暂存槽/翻牌落位格、商店刷新减价等）。"),
        Triple("盲盒卡包", Color(0xFF6366F1), "商店可购买 3 选 1 盲盒卡包，放弃领取可返还部分金币。"),
        Triple("皇家经验（XP）", Color(0xFFB45309), "每局结算与每日目标累计的局外经验值，自动提升「皇家等级」（Lv.1–10），用于解锁流派卡组与段位称号，不破坏单局公平开局数值。")
    )
    SolitaireFullScreenOverlay(
        title = "术语速查表",
        subtitle = "图腾、词条与核心计分机制",
        onDismiss = onDismiss,
        bottomBar = {
            SolitaireOverlayPillButton(text = "知道了", primary = false, onClick = onDismiss)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            entries.forEach { (term, accent, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 5.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = term,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent
                        )
                        Text(
                            text = desc,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }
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
    val allCards = remember(run.phase, run.masterDeck, run.stock, run.waste, run.holdCards, run.tableau) {
        if (run.phase == SolitaireRoguelikeEngine.Phase.SHOP) {
            run.masterDeck
        } else {
            buildList {
                addAll(run.stock)
                addAll(run.waste)
                addAll(run.holdCards)
                run.tableau.forEach { addAll(it) }
            }
        }
    }
    var inspectedCardInfo by remember { mutableStateOf<SolitaireRoguelikeEngine.CardInspectionInfo?>(null) }
    val subtitleText = if (run.phase == SolitaireRoguelikeEngine.Phase.SHOP) {
        "共 ${allCards.size} 张 · 轻点卡牌查看详情"
    } else {
        buildString {
            append("共 ${allCards.size} 张 · 牌库 ${run.stock.size} · 废牌 ${run.waste.size} · 牌桌 ${run.tableau.sumOf { it.size }}")
            if (run.holdCards.isNotEmpty()) append(" · 暂存 ${run.holdCards.size}")
        }
    }

    SolitaireFullScreenOverlay(
        title = "牌组",
        subtitle = subtitleText,
        onDismiss = onDismiss,
        bottomBar = {
            SolitaireOverlayPillButton(text = "知道了", primary = false, onClick = onDismiss)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 6.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SolitaireDeckStackBrowser(
                run = run,
                cards = allCards,
                onCardClick = { card ->
                    inspectedCardInfo = SolitaireRoguelikeEngine.inspectCardBreakdown(run, card)
                }
            )
        }
    }
    inspectedCardInfo?.let { info ->
        SolitaireCardInspectDialog(
            info = info,
            onDismiss = { inspectedCardInfo = null }
        )
    }
}

/**
 * solitaire(ish)-style Deck Cards overlapping stack browser:
 * - 4 compact vertical overlapping suit columns (♠ ♥ ♣ ♦) exposing every card's header
 *   (rank + circular Totem badge or suit) with live per-card base points right beside it.
 * - Dedicated Wild '*' stack section underneath when Wild cards exist.
 * - Reusable in both SolitaireDeckViewerDialog (tap to inspect) and Shop Totem Attachment (drag or tap to stamp).
 */
@Composable
internal fun SolitaireDeckStackBrowser(
    run: SolitaireRoguelikeEngine.RunState,
    cards: List<SolitaireRoguelikeEngine.Card>,
    modifier: Modifier = Modifier,
    highlightTargetCardId: Int? = null,
    isCardDisabled: (SolitaireRoguelikeEngine.Card) -> Boolean = { false },
    cardBadgeText: ((SolitaireRoguelikeEngine.Card) -> String?)? = null,
    onCardBoundsChanged: ((Int, androidx.compose.ui.geometry.Rect) -> Unit)? = null,
    onCardClick: (SolitaireRoguelikeEngine.Card) -> Unit
) {
    val wildCards = remember(cards) { cards.filter { it.wild }.sortedByDescending { it.rank } }
    val normalCards = remember(cards) { cards.filter { !it.wild } }
    val suitOrder = listOf(
        SolitaireRoguelikeEngine.Suit.SPADES,
        SolitaireRoguelikeEngine.Suit.HEARTS,
        SolitaireRoguelikeEngine.Suit.CLUBS,
        SolitaireRoguelikeEngine.Suit.DIAMONDS
    )
    val columns = remember(normalCards) {
        suitOrder.map { suit ->
            suit to normalCards.filter { it.suit == suit }.sortedByDescending { it.rank }
        }.filter { it.second.isNotEmpty() }
    }

    val cardW = 42.dp
    val cardH = 58.dp
    val stepY = 22.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (columns.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top
            ) {
                columns.forEach { (suit, colCards) ->
                    val stackH = cardH + stepY * (colCards.size - 1).coerceAtLeast(0)
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${suit.symbol} ${colCards.size}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (suit.isRedDefault) Color(0xFFFB7185) else Color(0xFFCBD5E1),
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(cardW + 24.dp)
                                .height(stackH)
                        ) {
                            colCards.forEachIndexed { idx, card ->
                                val yOff = stepY * idx
                                val pts = SolitaireRoguelikeEngine.cardDisplayPoints(run, card)
                                val isHover = highlightTargetCardId == card.id
                                val disabled = isCardDisabled(card)
                                val badge = cardBadgeText?.invoke(card)
                                Row(
                                    modifier = Modifier
                                        .offset(y = yOff)
                                        .zIndex(if (isHover) 100f else idx.toFloat())
                                        .graphicsLayer { alpha = if (disabled) 0.34f else 1f }
                                        .onGloballyPositioned { coords ->
                                            onCardBoundsChanged?.invoke(card.id, coords.boundsInRoot())
                                        }
                                        .solitairePressable { onCardClick(card) },
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    SolitairePlayingCardFace(
                                        card = card.copy(faceUp = true),
                                        isSelected = isHover,
                                        modifier = Modifier.size(width = cardW, height = cardH),
                                        headerFraction = 0.37f,
                                        cornerRadius = 5.5.dp,
                                        reduceMotion = true,
                                        forgedBonus = 0
                                    )
                                    Column(
                                        modifier = Modifier.padding(top = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "$pts",
                                            fontSize = 9.5.sp,
                                            lineHeight = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isHover) SolitaireGlowYellow else Color.White.copy(alpha = 0.92f),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        if (badge != null) {
                                            Text(
                                                text = badge,
                                                fontSize = 7.5.sp,
                                                lineHeight = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF0F172A),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(Color(0xFFFBBF24))
                                                    .padding(horizontal = 3.dp, vertical = 0.5.dp)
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

        if (wildCards.isNotEmpty()) {
            val wildStackH = cardH + stepY * (wildCards.size - 1).coerceAtLeast(0)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "* 百搭牌 (${wildCards.size})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFB7185),
                    modifier = Modifier.padding(start = 2.dp)
                )
                Box(
                    modifier = Modifier
                        .width(cardW + 34.dp)
                        .height(wildStackH)
                ) {
                    wildCards.forEachIndexed { idx, card ->
                        val yOff = stepY * idx
                        val pts = SolitaireRoguelikeEngine.cardDisplayPoints(run, card)
                        val isHover = highlightTargetCardId == card.id
                        val disabled = isCardDisabled(card)
                        val badge = cardBadgeText?.invoke(card)
                        Row(
                            modifier = Modifier
                                .offset(y = yOff)
                                .zIndex(if (isHover) 100f else idx.toFloat())
                                .graphicsLayer { alpha = if (disabled) 0.34f else 1f }
                                .onGloballyPositioned { coords ->
                                    onCardBoundsChanged?.invoke(card.id, coords.boundsInRoot())
                                }
                                .solitairePressable { onCardClick(card) },
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            SolitairePlayingCardFace(
                                card = card.copy(faceUp = true),
                                isSelected = isHover,
                                modifier = Modifier.size(width = cardW, height = cardH),
                                headerFraction = 0.37f,
                                cornerRadius = 5.5.dp,
                                reduceMotion = true,
                                forgedBonus = 0
                            )
                            Column(
                                modifier = Modifier.padding(top = 3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "$pts",
                                    fontSize = 9.5.sp,
                                    lineHeight = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isHover) SolitaireGlowYellow else Color.White.copy(alpha = 0.92f),
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (badge != null) {
                                    Text(
                                        text = badge,
                                        fontSize = 7.5.sp,
                                        lineHeight = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF0F172A),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color(0xFFFBBF24))
                                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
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
