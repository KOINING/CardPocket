package com.koining.cardpocket.ui.screens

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

private data class SolitaireAchievementDef(
    val id: String,
    val title: String,
    val desc: String
)

private val SolitaireAchievementCatalog = listOf(
    SolitaireAchievementDef("FIRST_STAGE", "初战告捷", "通关第 1 关"),
    SolitaireAchievementDef("CHAIN_6", "六连高手", "达成 6 连牌链"),
    SolitaireAchievementDef("CHAIN_8", "八连神迹", "达成 8 连牌链"),
    SolitaireAchievementDef("SCORE_1000", "千分破局", "单轮得分 ≥ 1000"),
    SolitaireAchievementDef("BOSS_1", "弑王勇士", "击败 1 位国王"),
    SolitaireAchievementDef("PERKS_10", "收藏新秀", "解锁 10 张技能卡")
)

/**
 * Full-screen collectible perk encyclopedia (Solidex) with category progress counts
 * and unlock-state filtering (全部 / 已解锁 / 未发现).
 */
@Composable
internal fun SolitaireSolidexScene(
    discovered: Set<SolitaireRoguelikeEngine.PerkId>,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onBack: () -> Unit
) {
    val allPerks = SolitaireRoguelikeEngine.PerkId.entries
    val categories = listOf("全部", "筹码", "倍率", "乘区", "成长", "复触", "规则", "经济")
    val unlockFilters = listOf("全部", "已解锁", "未发现")
    var selectedCat by remember { mutableStateOf("全部") }
    var selectedUnlockFilter by remember { mutableStateOf("全部") }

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
    val gridScroll = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (gridScroll.value / 72f).coerceIn(0f, 1f) }
    }
    val cream = SolitaireDialogPaperSurface

    ProgressiveBlurTopContainer(
        blurStrength = scrollFraction,
        scrollSignal = { gridScroll.value },
        tintColor = cream,
        modifier = Modifier
            .fillMaxSize()
            .background(cream),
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(
                                elevation = 6.dp,
                                shape = CircleShape,
                                ambientColor = Color.Black.copy(alpha = 0.10f),
                                spotColor = Color.Black.copy(alpha = 0.14f)
                            )
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.94f))
                            .luminousContourGlow(
                                shape = CircleShape,
                                isDark = false,
                                intensity = 0.85f,
                                strokeWidth = 1.dp
                            )
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = SolitaireDialogInkDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text("技能图鉴", fontSize = 20.sp, fontWeight = FontWeight.Black, color = SolitaireDialogInkDark)
                }
                Text(
                    text = "($pct% 已发现 · ${discovered.size}/${allPerks.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SolitaireDialogMutedInk
                )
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
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            color = if (active) SolitaireGlowYellow else SolitaireDialogInkDark
                        )
                    }
                }
                Spacer(modifier = Modifier.width(9.dp))
            }

            // Unlock status quick filter row
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                unlockFilters.forEach { filter ->
                    val active = selectedUnlockFilter == filter
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) Color(0xFF059669).copy(alpha = 0.16f) else Color.White.copy(alpha = 0.68f))
                            .border(
                                width = 0.8.dp,
                                color = if (active) Color(0xFF059669).copy(alpha = 0.48f) else Color.Black.copy(alpha = 0.06f),
                                shape = CircleShape
                            )
                            .clickable { selectedUnlockFilter = filter }
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = filter,
                            fontSize = 10.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color(0xFF047857) else SolitaireDialogMutedInk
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
            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedUnlockFilter == "已解锁") "该分类暂无已解锁技能卡" else "该分类已全部解锁！",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SolitaireDialogMutedInk
                    )
                }
            } else {
                filtered.chunked(4).forEach { rowPerks ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowPerks.forEach { perk ->
                            val unlocked = perk in discovered
                            SolitairePerkArtCard(
                                perk = perk,
                                unlocked = unlocked,
                                showLabel = true,
                                cornerRadius = 10.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.72f)
                                    .clickable { onInspectPerk(perk) }
                            )
                        }
                        repeat(4 - rowPerks.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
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
 * Full-screen Royal Upgrades & Local Achievements scene.
 */
@Composable
internal fun SolitaireUpgradesScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    feltTopColor: Color,
    onUpgrade: (String) -> Unit,
    onBack: () -> Unit
) {
    val achievedCount = SolitaireAchievementCatalog.count { it.id in meta.unlockedAchievements }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(
                modifier = Modifier
                    .stableStatusBarsPadding()
                    .height(66.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                UpgradeCardRow(
                    title = "特权卡槽扩容",
                    desc = "开局可同时装备更多特权卡（当前上限 ${meta.maxPerkSlots} 张）",
                    level = "${meta.extraPerkSlotLevel}/2",
                    cost = if (meta.extraPerkSlotLevel >= 2) null else 10 + meta.extraPerkSlotLevel * 12,
                    metaCoins = meta.metaCoins,
                    onClick = { onUpgrade("slot") }
                )
                UpgradeCardRow(
                    title = "初始变色刷",
                    desc = "每局开局自带的变色刷道具数量（当前 ${meta.starterFlips} 个）",
                    level = "${meta.starterFlipLevel}/2",
                    cost = if (meta.starterFlipLevel >= 2) null else 8 + meta.starterFlipLevel * 10,
                    metaCoins = meta.metaCoins,
                    onClick = { onUpgrade("flip") }
                )
                UpgradeCardRow(
                    title = "初始启动金币",
                    desc = "每局开局自带的金币数量（当前 ${meta.starterCoins} 金币）",
                    level = "${meta.starterCoinLevel}/3",
                    cost = if (meta.starterCoinLevel >= 3) null else 6 + meta.starterCoinLevel * 8,
                    metaCoins = meta.metaCoins,
                    onClick = { onUpgrade("coin") }
                )
            }

            // Local achievements badges section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("成就徽章", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("$achievedCount/${SolitaireAchievementCatalog.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SolitaireGlowYellow)
                }
                SolitaireAchievementCatalog.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { ach ->
                            val unlocked = ach.id in meta.unlockedAchievements
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (unlocked) SolitaireDialogPaperSurface else Color.Black.copy(alpha = 0.22f))
                                    .border(
                                        width = if (unlocked) 1.dp else 0.8.dp,
                                        color = if (unlocked) SolitaireGlowYellow.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) SolitaireDialogInkDark else Color.White.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (unlocked) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = SolitaireGlowYellow, modifier = Modifier.size(13.dp))
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = ach.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (unlocked) SolitaireDialogInkDark else Color.White.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = ach.desc,
                                        fontSize = 9.5.sp,
                                        color = if (unlocked) SolitaireDialogMutedInk else Color.White.copy(alpha = 0.50f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                    .height(24.dp)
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
