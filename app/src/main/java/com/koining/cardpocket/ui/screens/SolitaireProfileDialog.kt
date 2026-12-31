package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
    slotClassicWins: Map<Int, Int>,
    onSwitchSlot: (Int) -> Unit,
    onResetSlot: (Int) -> Unit,
    onUnlockAllPerks: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var viewingSlot by remember(activeSlot) { mutableIntStateOf(activeSlot.coerceIn(1, 3)) }
    var confirmResetSlot by remember { mutableStateOf<Int?>(null) }
    var confirmUnlockAllSlot by remember { mutableStateOf<Int?>(null) }

    val meta = slotMetas[viewingSlot] ?: SolitaireRoguelikeEngine.MetaProgress()
    val classicWins = slotClassicWins[viewingSlot] ?: 0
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
    val awaitingUnlockConfirm = confirmUnlockAllSlot == viewingSlot

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SolitaireDialogCard(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .heightIn(max = 620.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Standard Header aligned with SolitaireDeckViewerDialog & Glossary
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
                                text = "存档配置",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SolitaireDialogInkDark
                            )
                            Text(
                                text = if (isCurrent) "当前 P$viewingSlot" else "预览 P$viewingSlot",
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
                            text = "3 个槽位独立保存进度与局内状态",
                            fontSize = 11.sp,
                            color = SolitaireDialogMutedInk
                        )
                    }
                    Text(
                        text = "关闭",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SolitaireDialogMutedInk,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SolitaireDialogChipSoft)
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Slot Segmented Control: P1 | P2 | P3
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SolitaireDialogChipSoft)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    (1..3).forEach { slot ->
                        val selected = slot == viewingSlot
                        val slotIsActive = slot == activeSlot
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (selected) SolitaireDialogInkDark else Color.Transparent
                                )
                                .clickable {
                                    viewingSlot = slot
                                    confirmResetSlot = null
                                    confirmUnlockAllSlot = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "P$slot",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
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

                // 3-Column Summary Pills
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

                // Progress Breakdown Panel (soft paper tone matching other dialogs)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.72f))
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "总进度",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireDialogInkDark,
                            modifier = Modifier.width(42.dp)
                        )
                        ProfileFillBar(
                            pct = overallPct,
                            barColor = SolitaireDialogInkDark,
                            trackColor = SolitaireDialogChipSoft,
                            heightDp = 10,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$overallPct%",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireDialogInkDark,
                            modifier = Modifier.width(36.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.Black.copy(alpha = 0.05f))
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

                // Slot Action Buttons
                if (!isCurrent) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(SolitaireDialogInkDark)
                            .clickable {
                                onSwitchSlot(viewingSlot)
                                confirmResetSlot = null
                                confirmUnlockAllSlot = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "切换至 P$viewingSlot",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireGlowYellow
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                if (awaitingConfirm) SolitaireCardRed else SolitaireDialogChipSoft
                            )
                            .clickable {
                                if (awaitingConfirm) {
                                    onResetSlot(viewingSlot)
                                    confirmResetSlot = null
                                } else {
                                    confirmResetSlot = viewingSlot
                                    confirmUnlockAllSlot = null
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (awaitingConfirm) "确认重设？" else "重设配置",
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
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                when {
                                    allPerksUnlocked -> SolitaireDialogChipSoft
                                    awaitingUnlockConfirm -> Color(0xFFB45309)
                                    else -> SolitaireDialogInkDark
                                }
                            )
                            .clickable(enabled = !allPerksUnlocked) {
                                if (awaitingUnlockConfirm) {
                                    onUnlockAllPerks(viewingSlot)
                                    confirmUnlockAllSlot = null
                                } else {
                                    confirmUnlockAllSlot = viewingSlot
                                    confirmResetSlot = null
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                allPerksUnlocked -> "技能已全解锁"
                                awaitingUnlockConfirm -> "确认全解锁？"
                                else -> "解锁全部技能"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                allPerksUnlocked -> SolitaireDialogMutedInk
                                awaitingUnlockConfirm -> Color.White
                                else -> SolitaireGlowYellow
                            },
                            maxLines = 1
                        )
                    }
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
            .background(SolitaireDialogChipSoft)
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
            fontSize = 13.5.sp,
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
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = SolitaireDialogInkDark,
            modifier = Modifier.width(34.dp)
        )
        ProfileFillBar(
            pct = pct,
            barColor = barColor,
            trackColor = SolitaireDialogChipSoft,
            heightDp = 8,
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
