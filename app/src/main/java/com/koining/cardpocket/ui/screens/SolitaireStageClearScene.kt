package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import androidx.compose.ui.draw.clipToBounds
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
    nextChallenges: List<SolitaireRoguelikeEngine.KingChallenge> = emptyList(),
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
                    nextChallenges = nextChallenges,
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
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 11.dp, vertical = 3.dp)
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
                            .background(Color.Black.copy(alpha = 0.32f))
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
                    val haptic = LocalHapticFeedback.current
                    val honorInteraction = remember { MutableInteractionSource() }
                    val honorPressed by honorInteraction.collectIsPressedAsState()
                    val honorScale by animateFloatAsState(
                        targetValue = if (honorPressed) 0.95f else 1f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
                        label = "clear_honor_press"
                    )
                    val endlessInteraction = remember { MutableInteractionSource() }
                    val endlessPressed by endlessInteraction.collectIsPressedAsState()
                    val endlessScale by animateFloatAsState(
                        targetValue = if (endlessPressed) 0.95f else 1f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
                        label = "clear_endless_press"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = honorScale
                                    scaleY = honorScale
                                }
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color(0xFF1F2422))
                                .border(1.4.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                .clickable(
                                    interactionSource = honorInteraction,
                                    indication = null
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onFinishHonor()
                                }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = "荣誉结算",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "结算 XP 并记录通关",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.68f),
                                maxLines = 1
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = endlessScale
                                    scaleY = endlessScale
                                }
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF4C1D45), Color(0xFF6D2860))
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.26f), CircleShape)
                                .clickable(
                                    interactionSource = endlessInteraction,
                                    indication = null
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onContinueEndless()
                                }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = "继续无尽模式",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = SolitaireGlowYellow
                            )
                            Text(
                                text = "保留构筑继续冲层",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SolitaireGlowYellow.copy(alpha = 0.78f),
                                maxLines = 1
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
                            .background(Color.Black.copy(alpha = 0.32f))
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
                    val claimHaptic = LocalHapticFeedback.current
                    val claimInteraction = remember { MutableInteractionSource() }
                    val claimPressed by claimInteraction.collectIsPressedAsState()
                    val claimScale by animateFloatAsState(
                        targetValue = if (claimPressed && !isClaiming) 0.94f else 1f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
                        label = "clear_claim_press"
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .graphicsLayer {
                                scaleX = claimScale
                                scaleY = claimScale
                            }
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF242830), Color(0xFF322536))
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.26f), CircleShape)
                            .clickable(
                                enabled = !isClaiming,
                                interactionSource = claimInteraction,
                                indication = null
                            ) {
                                claimHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                triggerClaim()
                            }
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
    nextChallenges: List<SolitaireRoguelikeEngine.KingChallenge> = emptyList(),
    fastMode: Boolean,
    reduceMotion: Boolean,
    onFinish: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val nextStage = clearedStage + 1
    // Keep nextStage at index 2 and clearedStage at index 3 so the ladder scrolls
    // downward by 1 row height (-rowHeight -> 0) and lands nextStage in the center slot.
    val stages = remember(clearedStage) {
        (nextStage + 2 downTo (nextStage - 3).coerceAtLeast(1)).toList()
    }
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
            delay(1200L)
        } else {
            climbProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (fastMode) 320 else 600,
                    easing = FastOutSlowInEasing
                )
            )
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            delay(if (fastMode) 1100L else 1800L)
        }
        finishOnce()
    }

    val titlePink = Color(0xFFF472B6)
    val nextIsBoss = nextStage % 3 == 0
    val centerAccent = if (nextIsBoss) SolitaireGlowYellow else titlePink
    val rowHeight = 76.dp
    val visibleRows = 5
    val viewportHeight = rowHeight * visibleRows
    val nextIdxInList = stages.indexOf(nextStage).coerceAtLeast(0)
    val clearedIdxInList = stages.indexOf(clearedStage).coerceAtLeast(nextIdxInList)

    val roadmapSkipHaptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                roadmapSkipHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                finishOnce()
            }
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
                    text = if (nextIsBoss && nextChallenges.isNotEmpty()) {
                        "国王挑战 · ${nextChallenges.joinToString(" + ") { it.title }}"
                    } else if (nextIsBoss) {
                        "国王挑战 · 第 $nextStage 关"
                    } else {
                        "第 $nextStage 关"
                    },
                    fontSize = if (nextIsBoss && nextChallenges.isNotEmpty()) 21.sp else 24.sp,
                    fontWeight = FontWeight.Black,
                    color = if (nextIsBoss) SolitaireGlowYellow else Color.White
                )
                if (nextIsBoss && nextChallenges.isNotEmpty()) {
                    Text(
                        text = nextChallenges.joinToString("；") { it.desc },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 2,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            // Frameless vertical rolling ladder with a fixed center highlight slot.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(viewportHeight)
                    .padding(horizontal = 4.dp)
                    .clipToBounds()
            ) {
                val p = climbProgress.value
                // Fixed center highlight band (slot 2 of 0..4)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .align(Alignment.TopCenter)
                        .graphicsLayer {
                            translationY = rowHeight.toPx() * 2f
                        }
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    centerAccent.copy(alpha = 0.14f + 0.10f * p),
                                    centerAccent.copy(alpha = 0.08f + 0.08f * p),
                                    Color.Transparent
                                )
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val lineBrush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                centerAccent.copy(alpha = 0.35f + 0.25f * p),
                                Color.Transparent
                            )
                        )
                        drawLine(lineBrush, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 1.dp.toPx())
                        drawLine(lineBrush, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
                    }
                }

                // Scrolling ladder (spine + rows) translates downward 1 row height (-rowHeight -> 0)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight * stages.size)
                        .graphicsLayer {
                            val rowPx = rowHeight.toPx()
                            val deltaRows = (clearedIdxInList - nextIdxInList).toFloat()
                            translationY = -deltaRows * rowPx * (1f - p)
                        }
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val railX = 24.dp.toPx()
                        val rowPx = rowHeight.toPx()
                        val topY = rowPx * 0.5f
                        val botY = rowPx * (stages.size - 0.5f)
                        val nextY = rowPx * (nextIdxInList + 0.5f)
                        val clearedY = rowPx * (clearedIdxInList + 0.5f)
                        val activeTipY = clearedY + (nextY - clearedY) * p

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
                                    centerAccent,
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
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        stages.forEachIndexed { idx, st ->
                            val isCleared = st <= clearedStage
                            val isNext = st == nextStage
                            val isJustCleared = st == clearedStage
                            val isBoss = st % 3 == 0
                            val target = SolitaireRoguelikeEngine.targetScoreForStage(st)
                            val baseReward = if (isBoss) 10 else 4
                            val coinCount = if (isBoss) 5 else 4
                            val highlight = if (isNext) p else 0f
                            val accentColor = if (isBoss) SolitaireGlowYellow else titlePink

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(rowHeight),
                                contentAlignment = Alignment.Center
                            ) {
                                if (idx < stages.lastIndex && !isNext && stages[idx + 1] != nextStage) {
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
                                            when {
                                                isNext -> {
                                                    val sc = 0.92f + 0.08f * p
                                                    scaleX = sc
                                                    scaleY = sc
                                                    alpha = 0.78f + 0.22f * p
                                                }
                                                isJustCleared -> {
                                                    val sc = 1.0f - 0.06f * p
                                                    scaleX = sc
                                                    scaleY = sc
                                                    alpha = 0.92f - 0.34f * p
                                                }
                                                isCleared -> {
                                                    alpha = 0.56f
                                                }
                                                else -> {
                                                    alpha = 0.72f
                                                }
                                            }
                                        }
                                        .padding(horizontal = 4.dp),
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
                                                    radius = size.minDimension * (0.46f + 0.16f * highlight)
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

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        GoldCoinStrip(count = coinCount)
                                        Text(
                                            text = "+$baseReward",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SolitaireGlowYellow.copy(alpha = if (isNext) 1f else 0.78f),
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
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
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        roadmapSkipHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        finishOnce()
                    }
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
