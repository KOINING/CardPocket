package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import kotlin.math.sin

/**
 * Full-screen Stage Clear ("关卡 X 结果") summary inspired by solitaire(ish):
 * deep velvet plum background with gently drifting translucent cards, huge stage score,
 * itemized gold coin rewards (base clear, boss bounty, thrift, interest, bonus), and a Claim button.
 */
@Composable
internal fun SolitaireStageClearScene(
    reward: SolitaireRoguelikeEngine.StageRewardBreakdown,
    totalCoins: Int,
    fastMode: Boolean,
    reduceMotion: Boolean = false,
    showStage18VictoryChoice: Boolean = false,
    onClaim: () -> Unit,
    onFinishHonor: (() -> Unit)? = null,
    onContinueEndless: (() -> Unit)? = null
) {
    val popIn = remember { Animatable(if (reduceMotion) 1f else 0.86f) }
    LaunchedEffect(reward.stage, reduceMotion) {
        if (reduceMotion) {
            popIn.snapTo(1f)
        } else {
            popIn.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 360f))
        }
    }

    val effectivePhase = if (reduceMotion) {
        0f
    } else {
        val drift = rememberInfiniteTransition(label = "stage_clear_cards")
        val phase by drift.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (fastMode) 5000 else 8500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "drift_phase"
        )
        phase
    }

    val titlePink = Color(0xFFF472B6)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4D0F45),
                        Color(0xFF33082E),
                        Color(0xFF1D041A)
                    )
                )
            )
    ) {
        // Drifting translucent card silhouettes behind the victory card (static when reduceMotion is enabled)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cards = listOf(
                Triple(0.14f, 0.16f, -18f),
                Triple(0.82f, 0.14f, 22f),
                Triple(0.10f, 0.50f, 14f),
                Triple(0.88f, 0.44f, -24f),
                Triple(0.22f, 0.78f, -12f),
                Triple(0.76f, 0.76f, 18f),
                Triple(0.50f, 0.28f, -8f)
            )
            cards.forEachIndexed { idx, (fx, fy, deg) ->
                val cx = w * fx
                val cy = h * fy + if (reduceMotion) 0f else sin(effectivePhase + idx * 1.1f) * 14f
                val cw = 64.dp.toPx()
                val ch = 92.dp.toPx()
                val rot = deg + if (reduceMotion) 0f else sin(effectivePhase + idx) * 4f
                rotate(degrees = rot, pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (idx % 2 == 0) 0.08f else 0.055f),
                        topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
                        size = Size(cw, ch),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                    drawRoundRect(
                        color = titlePink.copy(alpha = 0.10f),
                        topLeft = Offset(cx - cw / 2f + 8.dp.toPx(), cy - ch / 2f + 8.dp.toPx()),
                        size = Size(cw - 16.dp.toPx(), 20.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .stableStatusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp)
                .graphicsLayer {
                    scaleX = popIn.value
                    scaleY = popIn.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top title ("关卡 X 结果")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                if (reward.isBoss) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFFDE047).copy(alpha = 0.18f))
                            .border(1.dp, Color(0xFFFDE047).copy(alpha = 0.65f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "国王挑战通关",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SolitaireGlowYellow
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("关卡", fontSize = 26.sp, fontWeight = FontWeight.Black, color = titlePink)
                    Text("${reward.stage}", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color.White, fontFamily = FontFamily.Monospace)
                    Text("结果", fontSize = 26.sp, fontWeight = FontWeight.Black, color = titlePink)
                }
            }

            // Center score & target + coin reward rows
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("关卡得分", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = titlePink.copy(alpha = 0.9f))
                    Text(
                        text = SolitaireRoguelikeEngine.formatScore(reward.stageScore),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("目标分数", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = titlePink.copy(alpha = 0.85f))
                    Text(
                        text = SolitaireRoguelikeEngine.formatScore(reward.targetScore),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.92f),
                        fontFamily = FontFamily.Monospace
                    )
                    GoldCoinStrip(count = reward.baseCoins.coerceIn(1, 6))
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Itemized Rewards Section ("奖励")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.24f))
                        .border(1.dp, titlePink.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "奖励",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = titlePink,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    if (reward.bossCoins > 0) {
                        RewardCoinRow(label = "国王赏金", coins = reward.bossCoins)
                    }
                    if (reward.thriftCoins > 0) {
                        RewardCoinRow(label = "剩余结算", coins = reward.thriftCoins)
                    }
                    if (reward.interestCoins > 0) {
                        RewardCoinRow(label = "利息", coins = reward.interestCoins)
                    }
                    if (reward.bonusCoins > 0) {
                        RewardCoinRow(label = "额外奖励", coins = reward.bonusCoins)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("皇家徽记", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.88f))
                        Text(
                            text = "+${reward.metaGain}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = SolitaireGlowYellow,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Bottom bar: Coin balance on left + prominent centered Claim button
            Box(modifier = Modifier.fillMaxWidth()) {
                val displayTotalCoins = remember { Animatable((totalCoins - reward.totalCoins).coerceAtLeast(0).toFloat()) }
                val displayRewardCoins = remember { Animatable(0f) }
                LaunchedEffect(reward.stage, totalCoins) {
                    val dur = if (fastMode) 280 else 650
                    displayTotalCoins.animateTo(totalCoins.toFloat(), tween(dur))
                    displayRewardCoins.animateTo(reward.totalCoins.toFloat(), tween(dur / 2 + 120))
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.34f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFFACC15)))
                    Text(
                        text = "${displayTotalCoins.value.toInt()}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (showStage18VictoryChoice && onFinishHonor != null && onContinueEndless != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color(0xFF1F2422))
                                .border(1.4.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                .clickable(onClick = onFinishHonor)
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "荣誉结算",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF3A1636), Color(0xFF5A1D50))
                                    )
                                )
                                .border(1.6.dp, SolitaireGlowYellow, CircleShape)
                                .clickable(onClick = onContinueEndless)
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "继续无尽模式",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = SolitaireGlowYellow
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF1F2422), Color(0xFF2E222D))
                                )
                            )
                            .border(1.6.dp, SolitaireGlowYellow, CircleShape)
                            .clickable(onClick = onClaim)
                            .padding(horizontal = 26.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "领取",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(0xFFFACC15)))
                        Text(
                            text = "+${if (displayRewardCoins.value > 0f) displayRewardCoins.value.toInt() else reward.totalCoins}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = SolitaireGlowYellow,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardCoinRow(label: String, coins: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.88f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GoldCoinStrip(count = coins.coerceIn(1, 6))
            Text(
                text = "+$coins",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SolitaireGlowYellow,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun GoldCoinStrip(count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) {
            Box(
                modifier = Modifier
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)))
                    )
                    .border(1.dp, Color(0xFF92400E).copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 2.dp, height = 7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFB45309).copy(alpha = 0.6f))
                )
            }
        }
    }
}
