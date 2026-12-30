package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.koining.cardpocket.data.SolitaireRoguelikeEngine

internal fun computeMetaUpgradeLevel(meta: SolitaireRoguelikeEngine.MetaProgress): Int =
    meta.extraPerkSlotLevel.coerceIn(0, 2) +
        meta.starterFlipLevel.coerceIn(0, 2) +
        meta.starterCoinLevel.coerceIn(0, 3) +
        meta.starterHandLevel.coerceIn(0, 2) +
        meta.starterRerollDiscountLevel.coerceIn(0, 2) +
        meta.starterRankUpLevel.coerceIn(0, 2)

internal const val MAX_META_UPGRADE_LEVEL = 13

internal fun computeOverallProfileProgressPct(meta: SolitaireRoguelikeEngine.MetaProgress): Int {
    val perkRatio = meta.discoveredPerks.size.toFloat() /
        SolitaireRoguelikeEngine.PerkId.entries.size.coerceAtLeast(1)
    val achTotal = SolitaireAchievementCatalog.size.coerceAtLeast(1)
    val achRatio = SolitaireAchievementCatalog.count { it.id in meta.unlockedAchievements }.toFloat() / achTotal
    val upgRatio = computeMetaUpgradeLevel(meta).toFloat() / MAX_META_UPGRADE_LEVEL
    val stageRatio = (meta.bestStage.coerceIn(1, 18) - 1).toFloat() / 17f
    return (((perkRatio + achRatio + upgRatio + stageRatio) / 4f) * 100f).toInt().coerceIn(0, 100)
}

@Composable
internal fun SolitaireProfileDialog(
    activeSlot: Int,
    slotMetas: Map<Int, SolitaireRoguelikeEngine.MetaProgress>,
    classicWins: Int,
    onSwitchSlot: (Int) -> Unit,
    onResetSlot: (Int) -> Unit,
    onUnlockAllPerks: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var viewingSlot by remember(activeSlot) { mutableIntStateOf(activeSlot.coerceIn(1, 3)) }
    var confirmResetSlot by remember { mutableStateOf<Int?>(null) }

    val meta = slotMetas[viewingSlot] ?: SolitaireRoguelikeEngine.MetaProgress()
    val perkTotal = SolitaireRoguelikeEngine.PerkId.entries.size.coerceAtLeast(1)
    val perkCount = meta.discoveredPerks.size.coerceAtMost(perkTotal)
    val perkPct = (perkCount * 100) / perkTotal

    val achTotal = SolitaireAchievementCatalog.size.coerceAtLeast(1)
    val achCount = SolitaireAchievementCatalog.count { it.id in meta.unlockedAchievements }
    val achPct = (achCount * 100) / achTotal

    val upgCount = computeMetaUpgradeLevel(meta)
    val upgPct = (upgCount * 100) / MAX_META_UPGRADE_LEVEL

    val stageDone = meta.bestStage.coerceIn(1, 18)
    val stagePct = ((stageDone - 1) * 100) / 17

    val overallPct = computeOverallProfileProgressPct(meta)
    val isCurrent = viewingSlot == activeSlot
    val allPerksUnlocked = perkCount >= perkTotal
    val awaitingConfirm = confirmResetSlot == viewingSlot

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = Color(0xFF3E2C1A).copy(alpha = 0.28f),
                    spotColor = Color(0xFF3E2C1A).copy(alpha = 0.34f)
                )
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFFFCFAF2))
                .border(2.dp, Color(0xFFD6C3A0), RoundedCornerShape(22.dp))
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Title + Close text
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "存档配置",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireDialogInkDark
                    )
                    Text(
                        text = "独立保存进度",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = SolitaireDialogMutedInk
                    )
                }

                // Merged Top Slot Tabs: P1 (当前) | P2 | P3
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEDE4D3))
                        .border(1.dp, Color(0xFFD6C3A0), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (1..3).forEach { slot ->
                        val selected = slot == viewingSlot
                        val slotIsActive = slot == activeSlot
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (selected) SolitaireDialogInkDark else Color.Transparent
                                )
                                .clickable {
                                    viewingSlot = slot
                                    confirmResetSlot = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "P$slot",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (selected) SolitaireGlowYellow else SolitaireDialogInkDark
                                )
                                if (slotIsActive) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) SolitaireGlowYellow else SolitaireCardRed
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                // 3-Column Summary Stat Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileSummaryPill(
                        label = "最高关",
                        value = "第${meta.bestStage}关",
                        valueColor = SolitaireCardRed,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileSummaryPill(
                        label = "皇家徽记",
                        value = "${meta.metaCoins}",
                        valueColor = Color(0xFFB45309),
                        modifier = Modifier.weight(1f)
                    )
                    ProfileSummaryPill(
                        label = "经典胜局",
                        value = "$classicWins",
                        valueColor = Color(0xFF047857),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Full-Width Warm-Paper Progress Panel (labels strictly outside bars)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF6EFE0))
                        .border(1.2.dp, Color(0xFFD6C3A0), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Overall Progress Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "总进度",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = SolitaireDialogInkDark,
                            modifier = Modifier.width(42.dp)
                        )
                        ProfileFillBar(
                            pct = overallPct,
                            barColor = SolitaireDialogInkDark,
                            trackColor = Color(0xFFE7E0D3),
                            heightDp = 12,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$overallPct%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = SolitaireDialogInkDark,
                            modifier = Modifier.width(38.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFFD6C3A0).copy(alpha = 0.65f))
                    )

                    ProfileStatRow(
                        title = "收藏",
                        pct = perkPct,
                        valueText = "$perkCount/$perkTotal",
                        barColor = Color(0xFF0284C7)
                    )
                    ProfileStatRow(
                        title = "成就",
                        pct = achPct,
                        valueText = "$achCount/$achTotal",
                        barColor = Color(0xFFD97706)
                    )
                    ProfileStatRow(
                        title = "强化",
                        pct = upgPct,
                        valueText = "$upgCount/$MAX_META_UPGRADE_LEVEL",
                        barColor = Color(0xFF7E22CE)
                    )
                    ProfileStatRow(
                        title = "闯关",
                        pct = stagePct,
                        valueText = "第$stageDone/18关",
                        barColor = Color(0xFF059669)
                    )
                }

                // Primary Switch / Current Action
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isCurrent) SolitaireDialogChipSoft else SolitaireDialogInkDark)
                        .clickable(enabled = !isCurrent) {
                            onSwitchSlot(viewingSlot)
                            confirmResetSlot = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isCurrent) "当前使用 P$viewingSlot" else "切换至 P$viewingSlot",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isCurrent) SolitaireDialogMutedInk else SolitaireGlowYellow
                    )
                }

                // Secondary Actions Side-by-Side (consistent palette)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (awaitingConfirm) SolitaireCardRed else SolitaireDialogChipSoft
                            )
                            .border(
                                width = 1.dp,
                                color = if (awaitingConfirm) Color(0xFFB91C1C) else Color(0xFFD6C3A0),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                if (awaitingConfirm) {
                                    onResetSlot(viewingSlot)
                                    confirmResetSlot = null
                                } else {
                                    confirmResetSlot = viewingSlot
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (awaitingConfirm) "确认重设 P$viewingSlot？" else "重设配置",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (awaitingConfirm) Color.White else Color(0xFFB91C1C),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (allPerksUnlocked) SolitaireDialogChipSoft else SolitaireDialogInkDark.copy(alpha = 0.90f)
                            )
                            .clickable(enabled = !allPerksUnlocked) {
                                onUnlockAllPerks(viewingSlot)
                                confirmResetSlot = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (allPerksUnlocked) "技能已全解锁" else "解锁全部技能",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (allPerksUnlocked) SolitaireDialogMutedInk else SolitaireGlowYellow,
                            maxLines = 1
                        )
                    }
                }

                // Bottom Return Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEDE4D3))
                        .border(1.dp, Color(0xFFD6C3A0), RoundedCornerShape(12.dp))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "返回",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireDialogInkDark
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileSummaryPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(Color(0xFFF6EFE0))
            .border(1.dp, Color(0xFFD6C3A0), RoundedCornerShape(11.dp))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = SolitaireDialogMutedInk,
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileStatRow(
    title: String,
    pct: Int,
    valueText: String,
    barColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = SolitaireDialogInkDark,
            modifier = Modifier.width(34.dp)
        )
        ProfileFillBar(
            pct = pct,
            barColor = barColor,
            trackColor = Color(0xFFE7E0D3),
            heightDp = 9,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valueText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SolitaireDialogMutedInk,
            maxLines = 1,
            modifier = Modifier.width(64.dp)
        )
    }
}

@Composable
private fun ProfileFillBar(
    pct: Int,
    barColor: Color,
    trackColor: Color,
    heightDp: Int,
    modifier: Modifier = Modifier
) {
    val clamped = pct.coerceIn(0, 100) / 100f
    Box(
        modifier = modifier
            .height(heightDp.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(0.6.dp, Color(0xFFD6C3A0).copy(alpha = 0.8f), CircleShape)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}
