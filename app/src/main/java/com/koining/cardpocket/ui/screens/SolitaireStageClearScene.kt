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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.animation.core.animateFloatAsState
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
import com.koining.cardpocket.data.SolitaireSfx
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
    onContinueEndless: (() -> Unit)? = null,
    onPlaySfx: (SolitaireSfx) -> Unit = {}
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
    var showRoadmap by remember(reward.stage) { mutableStateOf(false) }
    var isClaiming by remember(reward.stage) { mutableStateOf(false) }
    val claimBurstProgress = remember(reward.stage) { Animatable(0f) }
    val coinPillPulse = remember(reward.stage) { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val itemizedRows = remember(reward) {
        buildList<Pair<String, Int>> {
            if (reward.baseCoins > 0) add("基础赏金" to reward.baseCoins)
            if (reward.bossCoins > 0) add("国王赏金" to reward.bossCoins)
            if (reward.thriftCoins > 0) add("剩余结算" to reward.thriftCoins)
            if (reward.interestCoins > 0) add("利息" to reward.interestCoins)
            if (reward.bonusCoins > 0) add("额外奖励" to reward.bonusCoins)
        }
    }
    val totalRevealSteps = itemizedRows.size + 1 // +1 for XP row
    var revealedCount by remember(reward.stage) { mutableIntStateOf(if (reduceMotion) totalRevealSteps else 0) }
    val startingBalance = (totalCoins - reward.totalCoins).coerceAtLeast(0)
    val displayTotalCoins = remember(reward.stage) { Animatable(startingBalance.toFloat()) }

    LaunchedEffect(reward.stage, reduceMotion, fastMode) {
        if (reduceMotion) {
            revealedCount = totalRevealSteps
            displayTotalCoins.snapTo(totalCoins.toFloat())
        } else {
            revealedCount = 0
            displayTotalCoins.snapTo(startingBalance.toFloat())
            delay(if (fastMode) 110L else 220L)
            for (i in itemizedRows.indices) {
                revealedCount = i + 1
                onPlaySfx(SolitaireSfx.SELL)
                delay(if (fastMode) 90L else 160L)
            }
            revealedCount = totalRevealSteps
            if (showStage18VictoryChoice) {
                displayTotalCoins.animateTo(
                    targetValue = totalCoins.toFloat(),
                    animationSpec = tween(durationMillis = if (fastMode) 220 else 380, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val triggerClaim: () -> Unit = {
        if (!isClaiming && !showRoadmap) {
            if (reduceMotion) {
                showRoadmap = true
            } else {
                isClaiming = true
                scope.launch {
                    onPlaySfx(SolitaireSfx.SELL)
                    claimBurstProgress.snapTo(0f)
                    val flightMs = if (fastMode) 300 else 520
                    launch {
                        delay(if (fastMode) 90L else 150L)
                        onPlaySfx(SolitaireSfx.SELL)
                        delay(if (fastMode) 90L else 150L)
                        onPlaySfx(SolitaireSfx.BUY)
                    }
                    launch {
                        delay((flightMs * 0.42f).toLong())
                        displayTotalCoins.animateTo(
                            targetValue = totalCoins.toFloat(),
                            animationSpec = tween(durationMillis = (flightMs * 0.65f).toInt(), easing = FastOutSlowInEasing)
                        )
                    }
                    claimBurstProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = flightMs, easing = FastOutSlowInEasing)
                    )
                    displayTotalCoins.snapTo(totalCoins.toFloat())
                    coinPillPulse.animateTo(1.22f, tween(90))
                    coinPillPulse.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
                    delay(if (fastMode) 80L else 150L)
                    showRoadmap = true
                }
            }
        }
    }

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

        AnimatedContent(
            targetState = showRoadmap,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                } else {
                    (fadeIn(tween(220)) + slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it / 6 }) togetherWith
                        (fadeOut(tween(180)) + slideOutVertically(tween(240, easing = FastOutSlowInEasing)) { -it / 6 })
                }
            },
            label = "stage_clear_roadmap_switch"
        ) { roadmapVisible ->
            if (roadmapVisible) {
                SolitaireStageRoadmapOverlay(
                    clearedStage = reward.stage,
                    fastMode = fastMode,
                    reduceMotion = reduceMotion,
                    onFinish = onClaim
                )
            } else {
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

            // Center score & target + cardless floating reward rows (solitaire(ish) editorial style)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("关卡得分", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = titlePink.copy(alpha = 0.90f))
                    Text(
                        text = SolitaireRoguelikeEngine.formatScore(reward.stageScore),
                        fontSize = 50.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "目标分数  ${SolitaireRoguelikeEngine.formatScore(reward.targetScore)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.80f),
                        fontFamily = FontFamily.Monospace
                    )
                    GoldCoinStrip(count = reward.baseCoins.coerceIn(1, 6))
                }

                // Subtle hairline separator (zero card box / zero border)
                Box(
                    modifier = Modifier
                        .width(104.dp)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.14f))
                )

                // Cardless floating itemized rewards directly on felt (staggered pop-in reveal)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "本关奖励",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = titlePink.copy(alpha = 0.92f)
                    )
                    itemizedRows.forEachIndexed { idx, (label, coins) ->
                        val rowVisible = revealedCount > idx
                        val rowAlpha by animateFloatAsState(
                            targetValue = if (rowVisible) 1f else 0f,
                            animationSpec = tween(if (fastMode) 150 else 240),
                            label = "reward_row_alpha_$idx"
                        )
                        val rowShift by animateFloatAsState(
                            targetValue = if (rowVisible) 0f else 18f,
                            animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
                            label = "reward_row_shift_$idx"
                        )
                        Box(
                            modifier = Modifier.graphicsLayer {
                                alpha = rowAlpha
                                translationY = rowShift
                            }
                        ) {
                            RewardCoinRow(label = label, coins = coins)
                        }
                    }
                    val xpVisible = revealedCount >= totalRevealSteps
                    val xpAlpha by animateFloatAsState(
                        targetValue = if (xpVisible) 1f else 0f,
                        animationSpec = tween(if (fastMode) 150 else 240),
                        label = "reward_xp_alpha"
                    )
                    val xpShift by animateFloatAsState(
                        targetValue = if (xpVisible) 0f else 16f,
                        animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
                        label = "reward_xp_shift"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = xpAlpha
                                translationY = xpShift
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("皇家经验", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.84f))
                        Text(
                            text = "+${reward.metaGain} XP",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Black,
                            color = SolitaireGlowYellow,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Bottom bar: Honor victory stacks coin pill cleanly above dual buttons; normal stages align pill left + Claim center
            if (showStage18VictoryChoice && onFinishHonor != null && onContinueEndless != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = coinPillPulse.value
                                scaleY = coinPillPulse.value
                            }
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.36f))
                            .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.40f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SolitaireCoinIcon(size = 18.dp)
                        Text(
                            text = "${displayTotalCoins.value.toInt()}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .graphicsLayer {
                                scaleX = coinPillPulse.value
                                scaleY = coinPillPulse.value
                            }
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.36f))
                            .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.40f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SolitaireCoinIcon(size = 18.dp)
                        Text(
                            text = "${displayTotalCoins.value.toInt()}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }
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
                            .clickable(enabled = !isClaiming) { triggerClaim() }
                            .padding(horizontal = 28.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isClaiming) "收集中…" else "领取",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        SolitaireCoinIcon(size = 17.dp)
                        Text(
                            text = "+${reward.totalCoins}",
                            fontSize = 14.5.sp,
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

        // Celebratory flying gold coins arcing from center reward area into bottom-left coin pill
        if (isClaiming && !showRoadmap && claimBurstProgress.value > 0f && claimBurstProgress.value < 1f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = claimBurstProgress.value
                val startX = size.width * 0.52f
                val startY = size.height * 0.56f
                val endX = 48.dp.toPx()
                val endY = size.height - 54.dp.toPx()
                val coinCount = reward.totalCoins.coerceIn(5, 9)
                for (i in 0 until coinCount) {
                    val stagger = i * 0.055f
                    val t = ((p - stagger) / (1f - stagger).coerceAtLeast(0.25f)).coerceIn(0f, 1f)
                    if (t <= 0f || t >= 1f) continue
                    val spreadX = ((i % 3) - 1) * 34.dp.toPx()
                    val spreadY = (i / 3) * 18.dp.toPx()
                    val p0x = startX + spreadX
                    val p0y = startY + spreadY
                    val ctrlX = (p0x + endX) * 0.5f + ((i % 2) * 2 - 1) * 46.dp.toPx()
                    val ctrlY = minOf(p0y, endY) - 72.dp.toPx()
                    val inv = 1f - t
                    val cx = inv * inv * p0x + 2f * inv * t * ctrlX + t * t * endX
                    val cy = inv * inv * p0y + 2f * inv * t * ctrlY + t * t * endY
                    val r = (8.5f - 2f * t).dp.toPx()
                    val alpha = (1f - (t - 0.8f).coerceAtLeast(0f) * 5f).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color(0xFFFDE047).copy(alpha = alpha * 0.35f),
                        radius = r * 1.45f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFFFACC15).copy(alpha = alpha),
                        radius = r,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFF92400E).copy(alpha = alpha * 0.65f),
                        radius = r * 0.42f,
                        center = Offset(cx, cy)
                    )
                }
            }
        }
    }
}

/**
 * Vertical Stage Roadmap transition inspired by solitaire(ish):
 * shows the player's climb from the just-cleared stage toward the next target and upcoming Boss node.
 */
@Composable
private fun SolitaireStageRoadmapOverlay(
    clearedStage: Int,
    fastMode: Boolean,
    reduceMotion: Boolean,
    onFinish: () -> Unit
) {
    val startStage = (clearedStage - 1).coerceAtLeast(1)
    val stages = remember(clearedStage) { (startStage + 4 downTo startStage).toList() }
    val nextStage = clearedStage + 1
    val climbProgress = remember(clearedStage) { Animatable(if (reduceMotion) 1f else 0f) }
    var finished by remember(clearedStage) { mutableStateOf(false) }
    val finishOnce: () -> Unit = {
        if (!finished) {
            finished = true
            onFinish()
        }
    }

    LaunchedEffect(clearedStage, reduceMotion) {
        if (reduceMotion) {
            climbProgress.snapTo(1f)
            delay(650L)
        } else {
            climbProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (fastMode) 360 else 720,
                    easing = FastOutSlowInEasing
                )
            )
            delay(if (fastMode) 340L else 560L)
        }
        finishOnce()
    }

    val titlePink = Color(0xFFF472B6)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = finishOnce)
            .stableStatusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text(
                    text = "下一站",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = titlePink.copy(alpha = 0.90f)
                )
                Text(
                    text = if (nextStage % 3 == 0) "国王挑战 · 第 $nextStage 关" else "第 $nextStage 关",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = if (nextStage % 3 == 0) SolitaireGlowYellow else Color.White
                )
            }

            // Frameless vertical progression rail (solitaire(ish)-inspired open ladder, zero boxed cards)
            val nextIdxInList = stages.indexOf(nextStage).coerceAtLeast(0)
            val clearedIdxInList = stages.indexOf(clearedStage).coerceAtLeast(nextIdxInList)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                // Continuous vertical spine connecting stage nodes
                Canvas(modifier = Modifier.matchParentSize()) {
                    val railX = 24.dp.toPx()
                    val n = stages.size.coerceAtLeast(2)
                    val topY = size.height * (0.5f / n)
                    val botY = size.height * ((n - 0.5f) / n)
                    val nextY = size.height * ((nextIdxInList + 0.5f) / n)
                    val clearedY = size.height * ((clearedIdxInList + 0.5f) / n)
                    val activeTipY = clearedY + (nextY - clearedY) * climbProgress.value

                    // Full subtle future dashed track
                    drawLine(
                        color = Color.White.copy(alpha = 0.18f),
                        start = Offset(railX, topY),
                        end = Offset(railX, botY),
                        strokeWidth = 1.6.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                    // Completed + climbing luminous track from bottom up to active stage
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                if (nextStage % 3 == 0) SolitaireGlowYellow else titlePink,
                                Color(0xFF34D399)
                            ),
                            startY = activeTipY,
                            endY = botY
                        ),
                        start = Offset(railX, botY),
                        end = Offset(railX, activeTipY),
                        strokeWidth = 2.6.dp.toPx()
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    stages.forEachIndexed { idx, st ->
                        val isCleared = st <= clearedStage
                        val isNext = st == nextStage
                        val isBoss = st % 3 == 0
                        val target = SolitaireRoguelikeEngine.targetScoreForStage(st)
                        val coinCount = (2 + (if (isBoss) 2 else 0) + (st / 6)).coerceIn(1, 5)
                        val highlight = if (isNext) climbProgress.value else 0f
                        val accentColor = if (isBoss) SolitaireGlowYellow else titlePink

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isNext) {
                                        Modifier.background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    accentColor.copy(alpha = 0.16f + 0.08f * highlight),
                                                    accentColor.copy(alpha = 0.10f + 0.06f * highlight),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                    } else Modifier
                                )
                        ) {
                            if (isNext) {
                                // Delicate fading top & bottom hairlines (no rigid card frame)
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val lineBrush = Brush.horizontalGradient(
                                        listOf(Color.Transparent, accentColor.copy(alpha = 0.55f * highlight), Color.Transparent)
                                    )
                                    drawLine(lineBrush, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 1.dp.toPx())
                                    drawLine(lineBrush, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
                                }
                            } else if (idx < stages.lastIndex && stages[idx + 1] != nextStage) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .fillMaxWidth()
                                        .padding(start = 58.dp, end = 8.dp)
                                        .height(0.6.dp)
                                        .background(Color.White.copy(alpha = 0.08f))
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        if (isNext) {
                                            val sc = 0.96f + 0.05f * highlight
                                            scaleX = sc
                                            scaleY = sc
                                        } else if (isCleared) {
                                            alpha = 0.58f
                                        } else {
                                            alpha = 0.72f
                                        }
                                    }
                                    .padding(horizontal = 4.dp, vertical = if (isNext) 16.dp else 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Stage node centered at x = 24.dp on the vertical spine
                                Box(
                                    modifier = Modifier.size(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isNext) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            drawCircle(
                                                color = accentColor.copy(alpha = 0.24f * highlight),
                                                radius = size.minDimension * (0.48f + 0.14f * highlight)
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(if (isNext) 36.dp else 26.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isCleared -> Color(0xFF065F46)
                                                    isNext && isBoss -> Color(0xFFB45309)
                                                    isNext -> titlePink
                                                    isBoss -> Color(0xFF5C2610)
                                                    else -> Color(0xFF2B1028)
                                                }
                                            )
                                            .border(
                                                width = if (isNext) 1.8.dp else 1.dp,
                                                color = when {
                                                    isNext -> Color.White
                                                    isCleared -> Color(0xFF6EE7B7).copy(alpha = 0.70f)
                                                    isBoss -> SolitaireGlowYellow.copy(alpha = 0.65f)
                                                    else -> Color.White.copy(alpha = 0.28f)
                                                },
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isCleared) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "已通关",
                                                tint = Color(0xFFA7F3D0),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "$st",
                                                fontSize = if (isNext) 15.sp else 11.5.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (isNext || isBoss) Color.White else Color.White.copy(alpha = 0.80f),
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                }

                                // Target score & subtle inline status
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = when {
                                            isNext && isBoss -> "◆ 国王关 · 即将开始"
                                            isNext -> "◆ 即将开始"
                                            isBoss -> "国王挑战"
                                            isCleared -> "已达成"
                                            else -> "目标分数"
                                        },
                                        fontSize = if (isNext) 11.sp else 10.sp,
                                        fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = when {
                                            isNext -> accentColor
                                            isCleared -> Color(0xFF6EE7B7)
                                            isBoss -> SolitaireGlowYellow.copy(alpha = 0.80f)
                                            else -> titlePink.copy(alpha = 0.72f)
                                        },
                                        letterSpacing = 0.4.sp
                                    )
                                    Text(
                                        text = SolitaireRoguelikeEngine.formatScore(target),
                                        fontSize = if (isNext) 26.sp else 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isNext) Color.White else Color.White.copy(alpha = 0.86f),
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                GoldCoinStrip(count = coinCount)
                            }
                        }
                    }
                }
            }

            // Plain floating text prompt (no card, no pill, no border)
            Text(
                text = "点击任意处前往商店 →",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.76f),
                letterSpacing = 0.6.sp,
                modifier = Modifier
                    .clickable(onClick = finishOnce)
                    .padding(vertical = 10.dp)
            )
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
            SolitaireCoinIcon(size = 16.dp)
        }
    }
}
