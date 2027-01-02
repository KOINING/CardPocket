package com.koining.cardpocket.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import androidx.compose.ui.zIndex
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import kotlinx.coroutines.delay

internal fun computeMetaUpgradeLevel(meta: SolitaireRoguelikeEngine.MetaProgress): Int =
    meta.xpRank.coerceIn(1, SolitaireRoguelikeEngine.MAX_ROYAL_XP_RANK)

internal const val MAX_META_UPGRADE_LEVEL = SolitaireRoguelikeEngine.MAX_ROYAL_XP_RANK

internal fun computeOverallProfileProgressPct(meta: SolitaireRoguelikeEngine.MetaProgress): Int {
    val perkRatio = meta.discoveredPerks.size.toFloat() /
        SolitaireRoguelikeEngine.PerkId.entries.size.coerceAtLeast(1)
    val achTotal = SolitaireAchievementCatalog.size.coerceAtLeast(1)
    val achRatio = SolitaireAchievementCatalog.count { it.id in meta.unlockedAchievements }.toFloat() / achTotal
    val upgRatio = (computeMetaUpgradeLevel(meta) - 1).toFloat() / (MAX_META_UPGRADE_LEVEL - 1).coerceAtLeast(1).toFloat()
    val stageRatio = (meta.bestStage.coerceIn(1, SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE) - 1).toFloat() / (SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE - 1).toFloat()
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
    var profileToast by remember { mutableStateOf<Pair<String, Color>?>(null) }
    var lastProfileToast by remember { mutableStateOf<Pair<String, Color>?>(null) }
    var profileToastTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(profileToastTick) {
        if (profileToast != null) {
            delay(1800L)
            profileToast = null
        }
    }

    val meta = slotMetas[viewingSlot] ?: SolitaireRoguelikeEngine.MetaProgress()
    val classicWins = slotClassicWins[viewingSlot] ?: 0
    val perkTotal = SolitaireRoguelikeEngine.PerkId.entries.size.coerceAtLeast(1)
    val perkCount = meta.discoveredPerks.size.coerceAtMost(perkTotal)
    val perkPct = (perkCount * 100) / perkTotal

    val achTotal = SolitaireAchievementCatalog.size.coerceAtLeast(1)
    val achCount = SolitaireAchievementCatalog.count { it.id in meta.unlockedAchievements }
    val achPct = (achCount * 100) / achTotal

    val upgCount = computeMetaUpgradeLevel(meta)
    val upgPct = ((upgCount - 1) * 100) / (MAX_META_UPGRADE_LEVEL - 1).coerceAtLeast(1)

    val stageDone = meta.bestStage.coerceIn(1, SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE)
    val stagePct = ((stageDone - 1) * 100) / (SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE - 1)

    val overallPct = computeOverallProfileProgressPct(meta)
    val isCurrent = viewingSlot == activeSlot
    val allPerksUnlocked = perkCount >= perkTotal
    val awaitingConfirm = confirmResetSlot == viewingSlot
    val awaitingUnlockConfirm = confirmUnlockAllSlot == viewingSlot

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(115f)
    ) {
    SolitaireFullScreenOverlay(
        title = "存档配置",
        zIndex = 0f,
        subtitle = if (isCurrent) "当前使用 P$viewingSlot · 3 个槽位独立保存进度" else "预览 P$viewingSlot · 3 个槽位独立保存进度",
        onDismiss = onDismiss,
        bottomBar = {
            if (!isCurrent) {
                SolitaireOverlayPillButton(
                    text = "切换至 P$viewingSlot",
                    primary = true,
                    onClick = {
                        onSwitchSlot(viewingSlot)
                        confirmResetSlot = null
                        confirmUnlockAllSlot = null
                    }
                )
            }
            SolitaireOverlayPillButton(
                text = "关闭",
                primary = false,
                onClick = onDismiss
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Slot Segmented Control: P1 | P2 | P3 (borderless dark-glass capsule)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                (1..3).forEach { slot ->
                    val selected = slot == viewingSlot
                    val slotIsActive = slot == activeSlot
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .solitairePressable(scaleDown = 0.95f) {
                                viewingSlot = slot
                                confirmResetSlot = null
                                confirmUnlockAllSlot = null
                            }
                            .clip(CircleShape)
                            .background(
                                if (selected) SolitaireGlowYellow else Color.Transparent
                            ),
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
                                color = if (selected) Color(0xFF141824) else Color.White.copy(alpha = 0.85f)
                            )
                            if (slotIsActive) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) Color(0xFF141824) else SolitaireGlowYellow
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Unified borderless 3-Column Summary KPI strip with hairline dividers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.055f))
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileSummaryPill(
                    label = "最高关",
                    value = "第${meta.bestStage}关",
                    valueColor = Color(0xFFFB7185),
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(0.6.dp).height(26.dp).background(Color.White.copy(alpha = 0.10f)))
                ProfileSummaryPill(
                    label = "皇家等级",
                    value = "Lv.${meta.xpRank}",
                    valueColor = SolitaireGlowYellow,
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(0.6.dp).height(26.dp).background(Color.White.copy(alpha = 0.10f)))
                ProfileSummaryPill(
                    label = "经典胜局",
                    value = "$classicWins",
                    valueColor = Color(0xFF34D399),
                    modifier = Modifier.weight(1f)
                )
            }

            // Progress Breakdown Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "总进度",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.width(46.dp)
                    )
                    ProfileFillBar(
                        pct = overallPct,
                        barColor = SolitaireGlowYellow,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        heightDp = 10,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$overallPct%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireGlowYellow,
                        modifier = Modifier.width(38.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.10f))
                )

                ProfileStatRow(
                    title = "收藏",
                    pct = perkPct,
                    valueText = "$perkCount/$perkTotal",
                    barColor = Color(0xFF38BDF8)
                )
                ProfileStatRow(
                    title = "成就",
                    pct = achPct,
                    valueText = "$achCount/$achTotal",
                    barColor = Color(0xFFFBBF24)
                )
                ProfileStatRow(
                    title = "等级",
                    pct = upgPct,
                    valueText = "Lv.$upgCount/$MAX_META_UPGRADE_LEVEL",
                    barColor = Color(0xFFC084FC)
                )
                ProfileStatRow(
                    title = "闯关",
                    pct = stagePct,
                    valueText = "第$stageDone/${SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE}关",
                    barColor = Color(0xFF34D399)
                )
            }

            // Slot Danger / Utility Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .solitairePressable(
                            scaleDown = 0.95f,
                            hapticType = if (awaitingConfirm) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                        ) {
                            if (awaitingConfirm) {
                                onResetSlot(viewingSlot)
                                confirmResetSlot = null
                                val toast = "已重设 P$viewingSlot 存档配置" to Color(0xFFFCA5A5)
                                profileToast = toast
                                lastProfileToast = toast
                                profileToastTick++
                            } else {
                                confirmResetSlot = viewingSlot
                                confirmUnlockAllSlot = null
                            }
                        }
                        .clip(CircleShape)
                        .background(
                            if (awaitingConfirm) Color(0xFFDC2626) else Color(0xFFF87171).copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (awaitingConfirm) "确认重设？" else "重设配置",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (awaitingConfirm) Color.White else Color(0xFFFCA5A5),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .solitairePressable(
                            enabled = !allPerksUnlocked,
                            scaleDown = 0.95f,
                            hapticType = if (awaitingUnlockConfirm) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                        ) {
                            if (awaitingUnlockConfirm) {
                                onUnlockAllPerks(viewingSlot)
                                confirmUnlockAllSlot = null
                                val toast = "已解锁 P$viewingSlot 全部技能" to SolitaireGlowYellow
                                profileToast = toast
                                lastProfileToast = toast
                                profileToastTick++
                            } else {
                                confirmUnlockAllSlot = viewingSlot
                                confirmResetSlot = null
                            }
                        }
                        .clip(CircleShape)
                        .background(
                            when {
                                allPerksUnlocked -> Color.White.copy(alpha = 0.05f)
                                awaitingUnlockConfirm -> Color(0xFFD97706)
                                else -> SolitaireGlowYellow.copy(alpha = 0.14f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            allPerksUnlocked -> "技能已全解锁"
                            awaitingUnlockConfirm -> "确认全解锁？"
                            else -> "解锁全部技能"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            allPerksUnlocked -> Color.White.copy(alpha = 0.42f)
                            awaitingUnlockConfirm -> Color.White
                            else -> SolitaireGlowYellow
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }

    // Centered floating confirmation toast
    AnimatedVisibility(
        visible = profileToast != null,
        enter = fadeIn(tween(150)) + scaleIn(tween(170), initialScale = 0.90f),
        exit = fadeOut(tween(150)),
        modifier = Modifier
            .align(Alignment.Center)
            .zIndex(10f)
    ) {
        lastProfileToast?.let { (msg, accent) ->
            Row(
                modifier = Modifier
                    .shadow(14.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xEE14171F))
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = msg,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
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
        modifier = modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.62f),
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 15.sp,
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
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.86f),
            modifier = Modifier.width(36.dp)
        )
        ProfileFillBar(
            pct = pct,
            barColor = barColor,
            trackColor = Color.White.copy(alpha = 0.12f),
            heightDp = 8,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valueText,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1,
            modifier = Modifier.width(68.dp)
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


