package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Popup
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.data.SolitaireSfx
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

internal data class SolitaireFlyingOrb(
    val id: Int,
    val start: Offset,
    val end: Offset,
    val color: Color
)

internal data class SolitaireTotemRipple(
    val tick: Int,
    val center: Offset,
    val color: Color
)

@Composable
internal fun SolitaireFlyingOrbOverlay(
    orbs: List<SolitaireFlyingOrb>,
    fastMode: Boolean,
    onOrbFinished: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        for (orb in orbs) {
            key(orb.id) {
                val pAnim = remember(orb.id) { Animatable(0f) }
                LaunchedEffect(orb.id) {
                    pAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = if (fastMode) 190 else 320,
                            easing = androidx.compose.animation.core.CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                        )
                    )
                    onOrbFinished(orb.id)
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = pAnim.value
                    val inv = 1f - p
                    val ctrl = Offset(
                        x = (orb.start.x + orb.end.x) * 0.5f + (if (orb.id % 2 == 0) 34.dp.toPx() else -34.dp.toPx()),
                        y = minOf(orb.start.y, orb.end.y) - 24.dp.toPx()
                    )
                    val curX = inv * inv * orb.start.x + 2f * inv * p * ctrl.x + p * p * orb.end.x
                    val curY = inv * inv * orb.start.y + 2f * inv * p * ctrl.y + p * p * orb.end.y
                    val tailP = (p - 0.14f).coerceAtLeast(0f)
                    val tInv = 1f - tailP
                    val tailX = tInv * tInv * orb.start.x + 2f * tInv * tailP * ctrl.x + tailP * tailP * orb.end.x
                    val tailY = tInv * tInv * orb.start.y + 2f * tInv * tailP * ctrl.y + tailP * tailP * orb.end.y
                    val alpha = (1f - (p - 0.72f).coerceAtLeast(0f) / 0.28f).coerceIn(0f, 1f)
                    drawLine(
                        color = orb.color.copy(alpha = alpha * 0.45f),
                        start = Offset(tailX, tailY),
                        end = Offset(curX, curY),
                        strokeWidth = 5.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawCircle(
                        color = orb.color.copy(alpha = alpha * 0.32f),
                        radius = 12.dp.toPx() * (1f - 0.25f * p),
                        center = Offset(curX, curY)
                    )
                    drawCircle(
                        color = orb.color.copy(alpha = alpha),
                        radius = 5.5.dp.toPx(),
                        center = Offset(curX, curY)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.9f),
                        radius = 2.6.dp.toPx(),
                        center = Offset(curX, curY)
                    )
                }
            }
        }
    }
}

@Composable
internal fun SolitaireTotemRippleOverlay(
    ripple: SolitaireTotemRipple,
    fastMode: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember(ripple.tick) { Animatable(0f) }
    LaunchedEffect(ripple.tick) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (fastMode) 260 else 480,
                easing = androidx.compose.animation.core.FastOutSlowInEasing
            )
        )
        onFinished()
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.value
        val outerR = (16f + 62f * p).dp.toPx()
        val innerR = (10f + 40f * p).dp.toPx()
        val outerAlpha = (1f - p).coerceIn(0f, 1f) * 0.85f
        val innerAlpha = (1f - p * 1.15f).coerceIn(0f, 1f) * 0.65f
        drawCircle(
            color = ripple.color.copy(alpha = outerAlpha * 0.16f),
            radius = outerR * 0.78f,
            center = ripple.center
        )
        drawCircle(
            color = ripple.color.copy(alpha = outerAlpha),
            radius = outerR,
            center = ripple.center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = (3.6f * (1f - p * 0.6f)).dp.toPx())
        )
        drawCircle(
            color = Color.White.copy(alpha = innerAlpha),
            radius = innerR,
            center = ripple.center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = (2.2f * (1f - p * 0.5f)).dp.toPx())
        )
    }
}

@Composable
internal fun SolitaireClearSparkRainOverlay(
    triggerTick: Int,
    fastMode: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }
    var active by remember { mutableStateOf(false) }
    LaunchedEffect(triggerTick) {
        if (triggerTick > 0) {
            active = true
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = if (fastMode) 520 else 1080)
            )
            active = false
        }
    }
    if (!active) return

    val palette = remember {
        listOf(
            Color(0xFFFDE047),
            Color(0xFFF59E0B),
            Color(0xFFFEF08A),
            Color(0xFFFB7185),
            Color(0xFFFFFFFF)
        )
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.value
        val w = size.width
        val h = size.height
        val alpha = (1f - (p - 0.58f).coerceAtLeast(0f) / 0.42f).coerceIn(0f, 1f)
        val count = 34
        for (i in 0 until count) {
            val seed = (i * 61 + triggerTick * 29) % 100
            val startX = w * (0.04f + 0.92f * (seed / 100f))
            val sway = ((i % 2 * 2 - 1) * (16f + (i % 6) * 10f)) * p
            val y = -18.dp.toPx() + h * (0.34f + (i % 5) * 0.14f) * p + 110.dp.toPx() * p * p
            val sz = (4f + (i % 3) * 2f).dp.toPx()
            val col = palette[i % palette.size].copy(alpha = alpha)
            if (i % 3 == 0) {
                drawCircle(color = col, radius = sz * 0.5f, center = Offset(startX + sway, y))
            } else {
                drawRect(
                    color = col,
                    topLeft = Offset(startX + sway - sz * 0.6f, y - sz * 0.3f),
                    size = androidx.compose.ui.geometry.Size(sz * 1.25f, sz * 0.52f)
                )
            }
        }
    }
}

@Composable
internal fun SolitaireTableVfxOverlays(
    flyingOrbs: List<SolitaireFlyingOrb>,
    totemRipple: SolitaireTotemRipple?,
    clearSparkTick: Int,
    fastMode: Boolean,
    reduceMotion: Boolean = false,
    vfxEnabled: Boolean = true,
    isEvalFastHeld: Boolean,
    onOrbFinished: (Int) -> Unit,
    onRippleFinished: (Int) -> Unit
) {
    if (!vfxEnabled || reduceMotion) return
    if (flyingOrbs.isNotEmpty()) {
        SolitaireFlyingOrbOverlay(
            orbs = flyingOrbs,
            fastMode = fastMode || isEvalFastHeld,
            onOrbFinished = onOrbFinished,
            modifier = Modifier.zIndex(44f)
        )
    }
    totemRipple?.let { rip ->
        SolitaireTotemRippleOverlay(
            ripple = rip,
            fastMode = fastMode,
            onFinished = { onRippleFinished(rip.tick) },
            modifier = Modifier.zIndex(41f)
        )
    }
    SolitaireClearSparkRainOverlay(
        triggerTick = clearSparkTick,
        fastMode = fastMode,
        modifier = Modifier.zIndex(46f)
    )
}

@Composable
internal fun SolitaireTableEvalController(
    evalPlayback: EvalPlaybackSnapshot?,
    run: SolitaireRoguelikeEngine.RunState,
    fastMode: Boolean,
    reduceMotion: Boolean,
    vfxEnabled: Boolean = true,
    isEvalFastHeld: Boolean,
    skippedEvalTick: Int = -1,
    perkCentersInTable: Map<SolitaireRoguelikeEngine.PerkId, Offset>,
    formulaTargetInTable: Offset,
    onPlaySfx: (SolitaireSfx, Float) -> Unit,
    onSetHudChips: (Double) -> Unit,
    onSetHudBonus: (Double) -> Unit,
    onSetEvalStackTag: (String?) -> Unit = {},
    onSetEvalIsSummary: (Boolean) -> Unit = {},
    onSetHudDisplayedScore: (Double?) -> Unit = {},
    chipsPunch: Animatable<Float, *>,
    multPunch: Animatable<Float, *>,
    chipsFlash: Animatable<Float, *>,
    multFlash: Animatable<Float, *>,
    superFlash: Animatable<Float, *>,
    mergeScoreFlash: Animatable<Float, *>,
    evalPerkBounce: Animatable<Float, *>,
    scorePopupProgress: Animatable<Float, *>,
    screenShakeX: Animatable<Float, *>,
    screenShakeY: Animatable<Float, *>,
    onSetEvalRunning: (Boolean) -> Unit,
    onSetActiveCard: (Int?, String?, EvalMetricColor) -> Unit,
    onSetActivePerk: (SolitaireRoguelikeEngine.PerkId?, String?, EvalMetricColor) -> Unit,
    onSetScorePopup: (String?) -> Unit,
    onClearFastHeld: () -> Unit,
    onLaunchOrb: (Offset, EvalMetricColor, Color) -> Unit,
    onTriggerClearSparks: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val currentFastHeld by rememberUpdatedState(isEvalFastHeld)

    LaunchedEffect(evalPlayback?.tick, skippedEvalTick) {
        val snap = evalPlayback ?: return@LaunchedEffect
        if (skippedEvalTick == snap.tick) {
            onSetActiveCard(null, null, EvalMetricColor.CHIPS)
            onSetActivePerk(null, null, EvalMetricColor.MULT)
            onSetScorePopup(null)
            onSetEvalStackTag(null)
            onSetEvalIsSummary(false)
            onSetHudDisplayedScore(null)
            onClearFastHeld()
            onSetEvalRunning(false)
            return@LaunchedEffect
        }
        val steps = snap.steps
        if (steps.isEmpty()) {
            onSetEvalRunning(true)
            delay(16L)
            onSetEvalRunning(false)
            return@LaunchedEffect
        }
        onSetEvalRunning(true)
        try {
        onSetActiveCard(null, null, EvalMetricColor.CHIPS)
        onSetActivePerk(null, null, EvalMetricColor.MULT)
        onSetScorePopup(null)

        val totalStacks = steps.count { it is EvalStep.StackStart }
        var currentStackIndex = 0
        val firstStartBonus = steps.filterIsInstance<EvalStep.StackStart>().firstOrNull()?.startBonus ?: 1.0
        var runningChips = 0.0
        var runningBonus = firstStartBonus
        var runningTotalScore = snap.scoreBeforeEval
        val expectedFinalScore = snap.scoreBeforeEval + snap.finalTotalScore
        onSetHudDisplayedScore(runningTotalScore)
        onSetHudChips(0.0)
        onSetHudBonus(firstStartBonus)
        onSetEvalStackTag(if (totalStacks > 1) "第1/${totalStacks}叠" else null)
        onSetEvalIsSummary(false)

        val paceScale = when {
            steps.size > 60 -> 0.64f
            steps.size > 40 -> 0.76f
            steps.size > 26 -> 0.88f
            else -> 1.0f
        }
        var currentStepIdx = 0
        fun beat(baseMs: Long): Long {
            val ramp = when {
                currentStepIdx >= 48 -> 0.58f
                currentStepIdx >= 30 -> 0.74f
                currentStepIdx >= 18 -> 0.88f
                else -> 1.0f
            }
            return when {
                currentFastHeld -> (baseMs * 0.24f * ramp).toLong().coerceAtLeast(65L)
                fastMode -> (baseMs * 0.56f * paceScale * ramp).toLong().coerceAtLeast(180L)
                else -> (baseMs * paceScale * ramp).toLong().coerceAtLeast(290L)
            }
        }
        fun pulseMetric(metric: EvalMetricColor) {
            when (metric) {
                EvalMetricColor.CHIPS -> {
                    scope.launch {
                        chipsPunch.snapTo(1.34f)
                        chipsPunch.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 460f))
                    }
                    scope.launch {
                        chipsFlash.snapTo(1f)
                        chipsFlash.animateTo(0f, tween(240))
                    }
                }
                EvalMetricColor.MULT -> {
                    scope.launch {
                        multPunch.snapTo(1.34f)
                        multPunch.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 460f))
                    }
                    scope.launch {
                        multFlash.snapTo(1f)
                        multFlash.animateTo(0f, tween(240))
                    }
                }
                EvalMetricColor.XMULT, EvalMetricColor.GROWTH -> {
                    scope.launch {
                        multPunch.snapTo(1.44f)
                        multPunch.animateTo(1f, spring(dampingRatio = 0.44f, stiffness = 440f))
                    }
                    scope.launch {
                        superFlash.snapTo(1f)
                        superFlash.animateTo(0f, tween(280))
                    }
                }
                EvalMetricColor.GOLD -> Unit
            }
        }
        fun orbColorFor(metric: EvalMetricColor): Color = when (metric) {
            EvalMetricColor.CHIPS -> Color(0xFF38BDF8)
            EvalMetricColor.MULT -> Color(0xFFFB7185)
            EvalMetricColor.XMULT -> Color(0xFFFBBF24)
            EvalMetricColor.GROWTH -> Color(0xFF34D399)
            EvalMetricColor.GOLD -> Color(0xFFFDE047)
        }
        fun fireOrb(start: Offset?, metric: EvalMetricColor) {
            if (!vfxEnabled || reduceMotion || start == null || formulaTargetInTable == Offset.Zero) return
            onLaunchOrb(start, metric, orbColorFor(metric))
        }

        val denom = (steps.size - 1).coerceAtLeast(1).toFloat()
        for ((stepIdx, step) in steps.withIndex()) {
            currentStepIdx = stepIdx
            coroutineContext.ensureActive()
            val pitch = (1.0f + 0.48f * (stepIdx.toFloat() / denom)).coerceIn(1.0f, 1.48f)
            when (step) {
                is EvalStep.StackStart -> {
                    currentStackIndex += 1
                    onSetActivePerk(null, null, EvalMetricColor.MULT)
                    onSetEvalIsSummary(false)
                    onSetEvalStackTag(if (totalStacks > 1) "第${currentStackIndex}/${totalStacks}叠" else null)
                    runningChips = 0.0
                    runningBonus = step.startBonus
                    onSetHudChips(runningChips)
                    onSetHudBonus(runningBonus)
                    onSetActiveCard(step.anchorCardId, step.label, if (step.startBonus >= 2.5) EvalMetricColor.XMULT else EvalMetricColor.MULT)
                    onPlaySfx(SolitaireSfx.ITEM, pitch)
                    pulseMetric(if (step.startBonus >= 2.5) EvalMetricColor.XMULT else EvalMetricColor.MULT)
                    fireOrb(snap.cardPositions[step.anchorCardId], EvalMetricColor.XMULT)
                    delay(beat(500L))
                }
                is EvalStep.CardChips -> {
                    onSetActivePerk(null, null, EvalMetricColor.MULT)
                    val cardMetric = if (step.isRetrigger) EvalMetricColor.GROWTH else EvalMetricColor.CHIPS
                    onSetActiveCard(step.cardId, step.label, cardMetric)
                    runningChips += step.addChips
                    onSetHudChips(runningChips)
                    if (step.addBonus > 0.001) {
                        runningBonus += step.addBonus
                        onSetHudBonus(runningBonus)
                        pulseMetric(EvalMetricColor.MULT)
                    }
                    onPlaySfx(if (step.isRetrigger) SolitaireSfx.ITEM else SolitaireSfx.STACK, pitch)
                    if (!currentFastHeld) {
                        haptic.performHapticFeedback(
                            if (step.isRetrigger) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                        )
                    }
                    pulseMetric(EvalMetricColor.CHIPS)
                    fireOrb(snap.cardPositions[step.cardId], cardMetric)
                    delay(beat(if (step.isRetrigger) 440L else 480L))
                }
                is EvalStep.CardTotem -> {
                    onSetActivePerk(null, null, EvalMetricColor.MULT)
                    onSetActiveCard(step.cardId, step.label, step.metric)
                    if (step.addChips > 0.0) {
                        runningChips += step.addChips
                        onSetHudChips(runningChips)
                    }
                    if (step.addBonus > 0.001) {
                        runningBonus += step.addBonus
                        onSetHudBonus(runningBonus)
                    }
                    if (step.multBonus > 1.001) {
                        runningBonus *= step.multBonus
                        onSetHudBonus(runningBonus)
                    }
                    onPlaySfx(SolitaireSfx.ITEM, pitch)
                    if (!currentFastHeld) {
                        haptic.performHapticFeedback(
                            if (step.metric == EvalMetricColor.XMULT || step.metric == EvalMetricColor.GROWTH) {
                                HapticFeedbackType.LongPress
                            } else {
                                HapticFeedbackType.TextHandleMove
                            }
                        )
                    }
                    pulseMetric(step.metric)
                    fireOrb(snap.cardPositions[step.cardId], step.metric)
                    delay(beat(520L))
                }
                is EvalStep.PerkTrigger -> {
                    onSetActiveCard(null, null, EvalMetricColor.CHIPS)
                    onSetActivePerk(step.perk, step.label, step.metric)
                    evalPerkBounce.snapTo(1.26f)
                    scope.launch {
                        evalPerkBounce.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = if (currentFastHeld) 900f else 420f))
                    }
                    if (step.addChips > 0.0) {
                        runningChips += step.addChips
                        onSetHudChips(runningChips)
                    }
                    if (step.addBonus > 0.0) {
                        runningBonus += step.addBonus
                        onSetHudBonus(runningBonus)
                    }
                    if (step.multBonus > 1.001) {
                        runningBonus *= step.multBonus
                        onSetHudBonus(runningBonus)
                    }
                    onPlaySfx(if (step.metric == EvalMetricColor.GOLD) SolitaireSfx.SELL else SolitaireSfx.ITEM, pitch)
                    if (!currentFastHeld) {
                        haptic.performHapticFeedback(
                            if (step.metric == EvalMetricColor.XMULT || step.metric == EvalMetricColor.GROWTH) {
                                HapticFeedbackType.LongPress
                            } else {
                                HapticFeedbackType.TextHandleMove
                            }
                        )
                    }
                    pulseMetric(step.metric)
                    fireOrb(perkCentersInTable[step.perk], step.metric)
                    delay(beat(560L))
                }
                is EvalStep.StackFinish -> {
                    onSetActivePerk(null, null, EvalMetricColor.MULT)
                    onSetActiveCard(step.anchorCardId, step.label, EvalMetricColor.GOLD)
                    onSetHudChips(step.stackPoints)
                    onSetHudBonus(step.stackBonus)
                    runningTotalScore = (runningTotalScore + step.stackScore).coerceAtMost(expectedFinalScore)
                    fireOrb(snap.cardPositions[step.anchorCardId], EvalMetricColor.GOLD)
                    onSetHudDisplayedScore(runningTotalScore)
                    scope.launch {
                        mergeScoreFlash.snapTo(1f)
                        mergeScoreFlash.animateTo(0f, tween(380))
                    }
                    onPlaySfx(SolitaireSfx.SCORE, (pitch * 0.95f).coerceIn(1.0f, 1.35f))
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    pulseMetric(EvalMetricColor.XMULT)
                    delay(beat(560L))
                }
                is EvalStep.FinalMerge -> {
                    onSetActiveCard(null, null, EvalMetricColor.CHIPS)
                    onSetActivePerk(null, null, EvalMetricColor.MULT)
                    onSetEvalStackTag(if (totalStacks > 1) "合计" else null)
                    onSetEvalIsSummary(totalStacks > 1)
                    onSetHudChips(step.baseChips)
                    onSetHudBonus(step.bonusMult)
                    onSetHudDisplayedScore(expectedFinalScore)
                    pulseMetric(EvalMetricColor.CHIPS)
                    pulseMetric(if (step.bonusMult >= 4.0) EvalMetricColor.XMULT else EvalMetricColor.MULT)
                    val postTotalRatio = if (run.targetScore > 0) expectedFinalScore / run.targetScore else 0.0
                    val scorePitch = when {
                        postTotalRatio >= 3.0 -> 1.42f
                        postTotalRatio >= 2.0 -> 1.30f
                        postTotalRatio >= 1.0 -> 1.18f
                        else -> 1.08f
                    }
                    onPlaySfx(SolitaireSfx.SCORE, scorePitch)
                    val scoreRatio = if (run.targetScore > 0) step.totalScore / run.targetScore else 0.0
                    if (postTotalRatio >= 1.0) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } else if (scoreRatio >= 0.30) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    if (!reduceMotion && scoreRatio >= 0.30) {
                        val ampDp = when {
                            postTotalRatio >= 3.0 -> 9.dp
                            postTotalRatio >= 2.0 -> 7.5.dp
                            scoreRatio >= 1.0 || postTotalRatio >= 1.0 -> 6.dp
                            scoreRatio >= 0.50 -> 5.dp
                            else -> 4.dp
                        }
                        val ampPx = with(density) { ampDp.toPx() }
                        scope.launch {
                            val offsets = listOf(1f, -0.85f, 0.65f, -0.45f, 0.25f, 0f)
                            for ((i, k) in offsets.withIndex()) {
                                val signY = if (i % 2 == 0) 0.55f else -0.55f
                                launch { screenShakeX.animateTo(ampPx * k, tween(34)) }
                                launch { screenShakeY.animateTo(ampPx * k * signY, tween(34)) }
                                delay(36L)
                            }
                            screenShakeX.snapTo(0f)
                            screenShakeY.snapTo(0f)
                        }
                    }
                    if (vfxEnabled && !reduceMotion && expectedFinalScore >= run.targetScore && run.targetScore > 0) {
                        onTriggerClearSparks()
                    }
                    scope.launch {
                        mergeScoreFlash.snapTo(1f)
                        mergeScoreFlash.animateTo(0f, tween(520))
                    }
                    onSetScorePopup("总分 +${SolitaireRoguelikeEngine.formatScore(step.totalScore)}")
                    scorePopupProgress.snapTo(0f)
                    scorePopupProgress.animateTo(1f, tween(if (currentFastHeld) 280 else if (fastMode) 640 else 1150))
                    onSetScorePopup(null)
                    val willFinishStage = run.phase != SolitaireRoguelikeEngine.Phase.PLAYING ||
                        (run.targetScore > 0 && expectedFinalScore >= run.targetScore) ||
                        run.handsLeft <= 1
                    if (willFinishStage) {
                        delay(if (currentFastHeld) 180L else 450L)
                    }
                }
            }
        }

        } finally {
            onSetActiveCard(null, null, EvalMetricColor.CHIPS)
            onSetActivePerk(null, null, EvalMetricColor.MULT)
            onSetScorePopup(null)
            onSetEvalStackTag(null)
            onSetEvalIsSummary(false)
            onSetHudDisplayedScore(null)
            onClearFastHeld()
            onSetEvalRunning(false)
        }
    }
}

@Composable
internal fun SolitaireTotemRippleWatcher(
    lastItemCast: Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>?,
    itemCardBoundsInRoot: Map<Int, androidx.compose.ui.geometry.Rect>,
    tableOriginInRoot: Offset,
    reduceMotion: Boolean = false,
    vfxEnabled: Boolean = true,
    onRipple: (SolitaireTotemRipple) -> Unit
) {
    LaunchedEffect(lastItemCast?.third, reduceMotion, vfxEnabled) {
        if (!vfxEnabled || reduceMotion) return@LaunchedEffect
        val cast = lastItemCast ?: return@LaunchedEffect
        val bounds = itemCardBoundsInRoot[cast.second] ?: return@LaunchedEffect
        val center = bounds.center - tableOriginInRoot
        val rippleColor = when (cast.first) {
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD -> Color(0xFFFBBF24)
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_GLASS -> Color(0xFF38BDF8)
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO -> Color(0xFFA78BFA)
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_IRON -> Color(0xFF94A3B8)
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_MAGIC -> Color(0xFFE879F9)
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_CLONE -> Color(0xFF2DD4BF)
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_LUCKY -> Color(0xFF34D399)
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_REFRESHER -> Color(0xFF60A5FA)
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_MYSTERY -> Color(0xFFC084FC)
            SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> Color(0xFF38BDF8)
            SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> Color(0xFFFB7185)
            SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> Color(0xFFF472B6)
            SolitaireRoguelikeEngine.PowerItemType.WILD_CARD -> Color(0xFF10B981)
            SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL -> Color(0xFFE2E8F0)
            SolitaireRoguelikeEngine.PowerItemType.COATING_HOLO -> Color(0xFFC084FC)
            SolitaireRoguelikeEngine.PowerItemType.COATING_ELECTRIC -> Color(0xFF38BDF8)
            SolitaireRoguelikeEngine.PowerItemType.COATING_SHIFTER -> Color(0xFFFBBF24)
            SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE -> Color(0xFFF97316)
            SolitaireRoguelikeEngine.PowerItemType.SUIT_STAMP -> Color(0xFFEC4899)
            SolitaireRoguelikeEngine.PowerItemType.BURN_CARD -> Color(0xFFEF4444)
            else -> SolitaireGlowYellow
        }
        onRipple(SolitaireTotemRipple(tick = cast.third, center = center, color = rippleColor))
    }
}

@Composable
internal fun BoxScope.SolitaireTableFeedbackOverlays(
    activeScorePopupText: String?,
    scorePopupProgress: Float,
    activeEvalCardId: Int?,
    activeEvalCardLabel: String?,
    activeEvalCardMetric: EvalMetricColor,
    evalPlayback: EvalPlaybackSnapshot?,
    isPlaybackActive: Boolean,
    isEvalFastHeld: Boolean,
    reduceMotion: Boolean = false,
    onSkipPlayback: () -> Unit
) {
    val density = LocalDensity.current
    activeScorePopupText?.let { text ->
        val p = scorePopupProgress
        val popAlpha = (1f - (p - 0.45f).coerceAtLeast(0f) / 0.55f).coerceIn(0f, 1f)
        val popScale = if (reduceMotion) 1f else 0.85f + 0.35f * (1f - (p * 1.4f).coerceIn(0f, 1f))
        SolitaireEvalFloatingText(
            text = text,
            metric = EvalMetricColor.GOLD,
            overrideFontSizeSp = 30f,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(40f)
                .safeDrawingPadding()
                .padding(top = 16.dp)
                .graphicsLayer {
                    translationY = if (reduceMotion) 0f else -44f * p * density.density
                    alpha = popAlpha
                    scaleX = popScale
                    scaleY = popScale
                }
        )
    }

    activeEvalCardId?.let { cid ->
        val labelText = activeEvalCardLabel ?: evalPlayback?.cardChips?.get(cid)?.let { "+$it" }
        if (labelText != null) {
            SolitaireEvalCardPopupOverlay(
                cardId = cid,
                labelText = labelText,
                metric = activeEvalCardMetric,
                cardCenter = evalPlayback?.cardPositions?.get(cid),
                tick = evalPlayback?.tick ?: 0,
                fallbackAlignment = Alignment.Center,
                reduceMotion = reduceMotion,
                modifier = Modifier.zIndex(42f)
            )
        }
    }

    if (isPlaybackActive) {
        val skipHaptic = LocalHapticFeedback.current
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(45f)
                .navigationBarsPadding()
                .padding(bottom = 104.dp)
                .clip(CircleShape)
                .background(
                    if (isEvalFastHeld) Color(0xFF422006).copy(alpha = 0.72f)
                    else Color.Black.copy(alpha = 0.44f)
                )
                .border(
                    width = 1.dp,
                    color = if (isEvalFastHeld) Color(0xFFFDE047).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.22f),
                    shape = CircleShape
                )
                .pointerInput(onSkipPlayback) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downTime = down.uptimeMillis
                        val up = waitForUpOrCancellation()
                        if (up != null && (up.uptimeMillis - downTime) < 240L) {
                            skipHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSkipPlayback()
                        }
                    }
                }
                .padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Text(
                text = if (isEvalFastHeld) "3x 加速中 · 松开恢复" else "长按加速 · 轻触跳过",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isEvalFastHeld) Color(0xFFFDE047) else Color.White.copy(alpha = 0.92f),
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.80f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 5f
                    )
                )
            )
        }
    }
}

@Composable
internal fun BoxScope.SolitairePerkDragOverlays(
    draggedPerk: SolitaireRoguelikeEngine.PerkId?,
    isOverSellZone: Boolean,
    dragCardStartInTable: Offset,
    dragDelta: Offset,
    dragCardSize: androidx.compose.ui.unit.IntSize,
    smoothDragScale: Float,
    smoothDragTilt: Float
) {
    val density = LocalDensity.current
    draggedPerk?.let { perk ->
        val refund = (perk.cost / 2).coerceAtLeast(2)
        val zoneScale by animateFloatAsState(
            targetValue = if (isOverSellZone) 1.04f else 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
            label = "sell_zone_scale"
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(25f)
                .safeDrawingPadding()
                .padding(top = 6.dp, start = 14.dp, end = 14.dp)
                .fillMaxWidth()
                .height(54.dp)
                .scale(zoneScale)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = if (isOverSellZone) {
                            listOf(Color(0xFFA44A4D), Color(0xFF84373B))
                        } else {
                            listOf(Color(0xFF1F2422).copy(alpha = 0.88f), Color(0xFF2B2523).copy(alpha = 0.88f))
                        }
                    )
                )
                .border(
                    width = if (isOverSellZone) 1.6.dp else 1.2.dp,
                    color = if (isOverSellZone) SolitaireGlowYellow.copy(alpha = 0.86f) else Color.White.copy(alpha = 0.34f),
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SolitaireCoinIcon(size = 13.dp)
                Text(
                    text = if (isOverSellZone) "松手出售 +$refund 金币" else "拖至此处出售 +$refund 金币",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isOverSellZone) SolitaireGlowYellow else Color.White
                )
            }
        }

        val pos = dragCardStartInTable + dragDelta
        val wDp = if (dragCardSize.width > 0) with(density) { dragCardSize.width.toDp() } else 44.dp
        val hDp = if (dragCardSize.height > 0) with(density) { dragCardSize.height.toDp() } else 64.dp
        SolitairePerkArtCard(
            perk = perk,
            unlocked = true,
            isTriggered = isOverSellZone,
            modifier = Modifier
                .zIndex(30f)
                .width(wDp)
                .height(hDp)
                .graphicsLayer {
                    translationX = pos.x
                    translationY = pos.y
                    scaleX = smoothDragScale
                    scaleY = smoothDragScale
                    rotationZ = smoothDragTilt
                }
        )
    }
}

@Composable
internal fun SolitaireReturningPerkOverlay(
    returningPerk: SolitaireRoguelikeEngine.PerkId?,
    returnTick: Int,
    returnStart: Offset,
    returnEnd: Offset,
    returnStartScale: Float,
    returnStartRot: Float,
    returnEndRot: Float,
    returnCardSize: androidx.compose.ui.unit.IntSize,
    fastMode: Boolean,
    onFinished: () -> Unit
) {
    val density = LocalDensity.current
    returningPerk?.let { perk ->
        val retX = remember(returnTick) { Animatable(returnStart.x) }
        val retY = remember(returnTick) { Animatable(returnStart.y) }
        val retScale = remember(returnTick) { Animatable(returnStartScale) }
        val retRot = remember(returnTick) { Animatable(returnStartRot) }
        LaunchedEffect(returnTick) {
            val stiff = if (fastMode) 900f else 520f
            val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
            val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
            val rotSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.15f)
            val jx = launch { retX.animateTo(returnEnd.x, posSpec) }
            val jy = launch { retY.animateTo(returnEnd.y, posSpec) }
            val js = launch { retScale.animateTo(1f, scaleSpec) }
            val jr = launch { retRot.animateTo(returnEndRot, rotSpec) }
            jx.join()
            jy.join()
            js.join()
            jr.join()
            onFinished()
        }
        val curX = retX.value
        val curY = retY.value
        val s = retScale.value
        val rot = retRot.value
        val wDp = if (returnCardSize.width > 0) with(density) { returnCardSize.width.toDp() } else 44.dp
        val hDp = if (returnCardSize.height > 0) with(density) { returnCardSize.height.toDp() } else 64.dp
        SolitairePerkArtCard(
            perk = perk,
            unlocked = true,
            modifier = Modifier
                .zIndex(28f)
                .width(wDp)
                .height(hDp)
                .graphicsLayer {
                    translationX = curX
                    translationY = curY
                    scaleX = s
                    scaleY = s
                    rotationZ = rot
                }
        )
    }
}

internal enum class BossMood { CALM, SURPRISED, SMUG }

@Composable
internal fun SolitaireMiniBossPortrait(
    mood: BossMood,
    modifier: Modifier = Modifier
) {
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(mood) {
        popScale.snapTo(1.28f)
        popScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 460f))
    }
    Canvas(
        modifier = modifier
            .size(16.dp)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        // Crown
        val crownPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.18f, h * 0.36f)
            lineTo(w * 0.24f, h * 0.08f)
            lineTo(w * 0.40f, h * 0.24f)
            lineTo(cx, h * 0.04f)
            lineTo(w * 0.60f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.08f)
            lineTo(w * 0.82f, h * 0.36f)
            close()
        }
        drawPath(crownPath, color = Color(0xFFFDE047))
        // Face circle
        drawCircle(
            color = Color(0xFFFFE4C4),
            radius = w * 0.34f,
            center = Offset(cx, h * 0.64f)
        )
        val eyeColor = Color(0xFF1F2422)
        when (mood) {
            BossMood.CALM -> {
                drawCircle(eyeColor, radius = w * 0.055f, center = Offset(w * 0.38f, h * 0.60f))
                drawCircle(eyeColor, radius = w * 0.055f, center = Offset(w * 0.62f, h * 0.60f))
                drawLine(eyeColor, Offset(w * 0.40f, h * 0.77f), Offset(w * 0.60f, h * 0.77f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
            }
            BossMood.SURPRISED -> {
                // Furrowed brows + wide eyes + open 'O' mouth
                drawLine(eyeColor, Offset(w * 0.29f, h * 0.48f), Offset(w * 0.45f, h * 0.54f), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
                drawLine(eyeColor, Offset(w * 0.71f, h * 0.48f), Offset(w * 0.55f, h * 0.54f), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(eyeColor, radius = w * 0.068f, center = Offset(w * 0.38f, h * 0.62f))
                drawCircle(eyeColor, radius = w * 0.068f, center = Offset(w * 0.62f, h * 0.62f))
                drawCircle(Color(0xFFDC2626), radius = w * 0.08f, center = Offset(cx, h * 0.80f))
            }
            BossMood.SMUG -> {
                // Raised eyebrow + half-lidded eyes + smirk
                drawLine(eyeColor, Offset(w * 0.55f, h * 0.48f), Offset(w * 0.72f, h * 0.44f), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
                drawLine(eyeColor, Offset(w * 0.30f, h * 0.54f), Offset(w * 0.45f, h * 0.54f), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(eyeColor, radius = w * 0.052f, center = Offset(w * 0.38f, h * 0.62f))
                drawCircle(eyeColor, radius = w * 0.052f, center = Offset(w * 0.62f, h * 0.62f))
                drawLine(eyeColor, Offset(w * 0.38f, h * 0.79f), Offset(w * 0.64f, h * 0.73f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
internal fun SolitaireCardMicroPhysicsEffect(
    cardId: Int,
    faceUp: Boolean,
    justFlipped: Boolean,
    isFlying: Boolean,
    fastMode: Boolean,
    reduceMotion: Boolean,
    flyY: Animatable<Float, *>,
    flyRot: Animatable<Float, *>,
    flyScale: Animatable<Float, *>,
    flipY: Animatable<Float, *>
) {
    val density = LocalDensity.current
    LaunchedEffect(cardId, faceUp, reduceMotion) {
        if (justFlipped) {
            if (reduceMotion) {
                flyRot.snapTo(0f)
                flyScale.snapTo(1f)
                flipY.snapTo(0f)
                return@LaunchedEffect
            }
            flyRot.snapTo(-5f)
            flyScale.snapTo(0.90f)
            launch {
                flyRot.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = 420f))
            }
            launch {
                flyScale.animateTo(1.06f, tween(durationMillis = if (fastMode) 75 else 130))
                flyScale.animateTo(1f, spring(dampingRatio = 0.54f, stiffness = 440f))
            }
            flipY.animateTo(
                0f,
                spring(dampingRatio = 0.62f, stiffness = if (fastMode) 720f else 440f)
            )
        }
    }
}

@Composable
internal fun SolitaireStageOrBossBadge(
    run: SolitaireRoguelikeEngine.RunState,
    hasValidMove: Boolean,
    previewTotalScore: Double,
    maxChainLength: Int,
    onOpenStageInfo: () -> Unit
) {
    Row(
        modifier = Modifier
            .solitairePressable(scaleDown = 0.94f, onClick = onOpenStageInfo)
            .padding(horizontal = 4.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (run.kingChallenge != null) {
            val bossMood = when {
                !hasValidMove && previewTotalScore <= 0.0 -> BossMood.SMUG
                maxChainLength >= 4 -> BossMood.SURPRISED
                else -> BossMood.CALM
            }
            SolitaireMiniBossPortrait(mood = bossMood)
        }
        Text(
            text = if (run.activeChallenges.isNotEmpty()) {
                "国王 · " + run.activeChallenges.joinToString(" + ") { it.title }
            } else if (run.isEndless) {
                "无尽 · 第 ${run.stage} 关"
            } else {
                "第 ${run.stage} 关"
            },
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (run.kingChallenge != null) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.94f),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.72f),
                    offset = Offset(0f, 1.8f),
                    blurRadius = 4f
                ),
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
        if (run.powerCards.isNotEmpty()) {
            Text(
                text = "✦${run.powerCards.size}",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFDBEAFE),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF1E3A8A).copy(alpha = 0.62f))
                    .border(0.8.dp, Color(0xFF93C5FD).copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
        Text(
            text = "›",
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (run.kingChallenge != null) Color(0xFFFCA5A5).copy(alpha = 0.75f) else Color.White.copy(alpha = 0.58f),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.65f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 3f
                ),
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}

@Composable
internal fun SolitairePerkCapacityPill(
    current: Int,
    max: Int,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 10.5.sp
) {
    val full = current >= max
    val label = buildAnnotatedString {
        if (full) {
            withStyle(
                SpanStyle(
                    color = SolitaireGlowYellow.copy(alpha = 0.88f),
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize * 0.88f
                )
            ) {
                append("已满 ")
            }
        }
        withStyle(
            SpanStyle(
                color = if (full) SolitaireGlowYellow else Color.White,
                fontWeight = FontWeight.Black
            )
        ) {
            append("$current")
        }
        withStyle(
            SpanStyle(
                color = if (full) SolitaireGlowYellow.copy(alpha = 0.68f) else Color.White.copy(alpha = 0.56f),
                fontWeight = FontWeight.SemiBold
            )
        ) {
            append("/$max")
        }
    }
    Text(
        text = label,
        modifier = modifier.padding(horizontal = 2.dp),
        fontSize = fontSize,
        lineHeight = fontSize,
        style = TextStyle(
            platformStyle = PlatformTextStyle(includeFontPadding = false),
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.65f),
                offset = Offset(0f, 1.5f),
                blurRadius = 3f
            )
        ),
        maxLines = 1,
        softWrap = false
    )
}

@Composable
internal fun SolitaireDockPreviewTooltipPopup(
    visible: Boolean,
    progress: Float,
    tipTitle: String,
    tipDesc: String,
    alignEnd: Boolean,
    offsetYPx: Int,
    onDismiss: () -> Unit
) {
    Popup(
        alignment = if (alignEnd) Alignment.BottomEnd else Alignment.BottomStart,
        offset = IntOffset(0, offsetYPx),
        onDismissRequest = onDismiss
    ) {
        SolitaireAnchoredTooltipMotion(
            visible = visible,
            progress = progress,
            pivotFractionX = if (alignEnd) 0.85f else 0.15f,
            belowAnchor = false
        ) {
            Column(
                modifier = Modifier
                    .solitairePressable(scaleDown = 0.95f, onClick = onDismiss)
                    .shadow(6.dp, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1F2422))
                    .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = tipTitle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SolitaireGlowYellow
                )
                Text(
                    text = tipDesc,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SolitaireSwitcherDecksRow(
    run: SolitaireRoguelikeEngine.RunState,
    isPlaybackActive: Boolean,
    draggingItem: SolitaireRoguelikeEngine.PowerItemType?,
    returningItem: SolitaireRoguelikeEngine.PowerItemType?,
    fastMode: Boolean,
    reduceMotion: Boolean,
    onUseSwitcher: (SolitaireRoguelikeEngine.PowerItemType) -> Unit,
    onShowTooltip: (String, String) -> Unit,
    onDragStart: (SolitaireRoguelikeEngine.PowerItemType, Offset) -> Unit,
    onDragMove: (SolitaireRoguelikeEngine.PowerItemType, Offset) -> Unit,
    onDragEnd: (SolitaireRoguelikeEngine.PowerItemType, Offset, Offset) -> Unit,
    onDragCancel: (SolitaireRoguelikeEngine.PowerItemType, Offset, Offset) -> Unit
) {
    val scope = rememberCoroutineScope()
    val switchers = listOf(
        SolitaireRoguelikeEngine.PowerItemType.RANK_UP,
        SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP,
        SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        switchers.forEach { action ->
            val freeStock = run.items[action] ?: 0
            val coinCost = SolitaireRoguelikeEngine.switcherCoinCost(run, action)
            val canUse = !isPlaybackActive && SolitaireRoguelikeEngine.canUseSwitcher(run, action)
            val isBeingDragged = draggingItem == action || returningItem == action
            val topBounceY = remember(action) { Animatable(0f) }
            val topScale = remember(action) { Animatable(1f) }
            var cardCenterInRoot by remember(action) { mutableStateOf(Offset.Zero) }
            var dragAccum by remember(action) { mutableStateOf(Offset.Zero) }
            val curCanUse by rememberUpdatedState(canUse)
            val curOnUseSwitcher by rememberUpdatedState(onUseSwitcher)
            val curOnDragStart by rememberUpdatedState(onDragStart)
            val curOnDragMove by rememberUpdatedState(onDragMove)
            val curOnDragEnd by rememberUpdatedState(onDragEnd)
            val curOnDragCancel by rememberUpdatedState(onDragCancel)
            val hasHeldCard = freeStock > 0
            val cardShape = RoundedCornerShape(6.dp)
            val switcherHaptic = LocalHapticFeedback.current
            val tabShape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 5.dp, bottomEnd = 5.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .combinedClickable(
                        enabled = !isPlaybackActive,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (canUse && !reduceMotion) {
                                scope.launch {
                                    topBounceY.snapTo(-14f)
                                    topBounceY.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = if (fastMode) 820f else 420f))
                                }
                                scope.launch {
                                    topScale.snapTo(1.12f)
                                    topScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = if (fastMode) 820f else 420f))
                                }
                            }
                            onUseSwitcher(action)
                        },
                        onLongClick = {
                            switcherHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onShowTooltip(action.title, action.desc)
                        }
                    )
            ) {
                // solitaire(ish)-style Switcher slot:
                // - freeStock == 0: borderless recessed dark matte empty slot with uniform debossed icon + flush attached price tab
                // - freeStock > 0: crisp white held card(s) sitting directly on the slot (stacked thickness when freeStock > 1)
                val stackLift = if (freeStock > 1) 4.dp else 0.dp
                Box(
                    modifier = Modifier
                        .size(width = 38.dp, height = 50.dp + stackLift)
                        .pointerInput(action) {
                            var dragActive = false
                            detectDragGestures(
                                onDragStart = {
                                    if (!curCanUse) {
                                        dragActive = false
                                        switcherHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        curOnUseSwitcher(action)
                                        return@detectDragGestures
                                    }
                                    switcherHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    dragActive = true
                                    dragAccum = Offset.Zero
                                    curOnDragStart(action, cardCenterInRoot)
                                },
                                onDrag = { change, dragAmount ->
                                    if (!dragActive) return@detectDragGestures
                                    change.consume()
                                    dragAccum += dragAmount
                                    curOnDragMove(action, cardCenterInRoot + dragAccum)
                                },
                                onDragEnd = {
                                    if (!dragActive) return@detectDragGestures
                                    dragActive = false
                                    val start = cardCenterInRoot
                                    val end = cardCenterInRoot + dragAccum
                                    dragAccum = Offset.Zero
                                    curOnDragEnd(action, start, end)
                                },
                                onDragCancel = {
                                    if (!dragActive) return@detectDragGestures
                                    dragActive = false
                                    val start = cardCenterInRoot
                                    val end = cardCenterInRoot + dragAccum
                                    dragAccum = Offset.Zero
                                    curOnDragCancel(action, start, end)
                                }
                            )
                        }
                        .graphicsLayer {
                            translationY = topBounceY.value
                            scaleX = topScale.value
                            scaleY = topScale.value
                        }
                ) {
                    if (freeStock > 1) {
                        // Subtle thin 2-layer white paper deck thickness along bottom when multiple free cards are stacked
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(50.dp)
                                .graphicsLayer {
                                    alpha = if (isBeingDragged) 0.25f else 1f
                                }
                                .shadow(if (isBeingDragged) 0.dp else 2.dp, cardShape)
                                .clip(cardShape)
                                .background(Color(0xFFCBD5E1))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 2.dp)
                                .fillMaxWidth()
                                .height(50.dp)
                                .graphicsLayer {
                                    alpha = if (isBeingDragged) 0.25f else 1f
                                }
                                .clip(cardShape)
                                .background(Color(0xFFE2E8F0))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(50.dp)
                            .onGloballyPositioned { coords ->
                                val pos = coords.positionInRoot()
                                cardCenterInRoot = Offset(
                                    pos.x + coords.size.width / 2f,
                                    pos.y + coords.size.height / 2f
                                )
                            }
                            .graphicsLayer {
                                alpha = if (isBeingDragged) 0.25f else 1f
                            }
                            .then(
                                if (hasHeldCard) {
                                    Modifier
                                        .shadow(if (isBeingDragged) 0.dp else 2.dp, cardShape)
                                        .clip(cardShape)
                                        .background(Color.White)
                                        .border(0.7.dp, Color.Black.copy(alpha = 0.08f), cardShape)
                                } else {
                                    Modifier
                                        .clip(cardShape)
                                        .background(Color.Black.copy(alpha = if (canUse) 0.28f else 0.20f))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.size(24.dp, 32.dp)) {
                            val w = size.width
                            val h = size.height
                            val debossed = Color.White.copy(alpha = if (canUse) 0.15f else 0.09f)
                            val red = if (hasHeldCard) Color(0xFFEF3455) else debossed
                            val ink = if (hasHeldCard) Color(0xFF1F2422) else debossed
                            when (action) {
                                SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> {
                                    val top = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(w * 0.10f, h * 0.44f)
                                        lineTo(w * 0.50f, h * 0.08f)
                                        lineTo(w * 0.90f, h * 0.44f)
                                        lineTo(w * 0.90f, h * 0.60f)
                                        lineTo(w * 0.50f, h * 0.25f)
                                        lineTo(w * 0.10f, h * 0.60f)
                                        close()
                                    }
                                    val bot = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(w * 0.10f, h * 0.76f)
                                        lineTo(w * 0.50f, h * 0.40f)
                                        lineTo(w * 0.90f, h * 0.76f)
                                        lineTo(w * 0.90f, h * 0.92f)
                                        lineTo(w * 0.50f, h * 0.57f)
                                        lineTo(w * 0.10f, h * 0.92f)
                                        close()
                                    }
                                    drawPath(top, red)
                                    drawPath(bot, ink)
                                }
                                SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> {
                                    val redHalf = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(w * 0.14f, h * 0.10f)
                                        lineTo(w * 0.86f, h * 0.10f)
                                        lineTo(w * 0.14f, h * 0.64f)
                                        close()
                                    }
                                    val blackHalf = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(w * 0.86f, h * 0.36f)
                                        lineTo(w * 0.86f, h * 0.90f)
                                        lineTo(w * 0.14f, h * 0.90f)
                                        close()
                                    }
                                    drawPath(redHalf, red)
                                    drawPath(blackHalf, ink)
                                }
                                SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> {
                                    val top = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(w * 0.10f, h * 0.24f)
                                        lineTo(w * 0.50f, h * 0.60f)
                                        lineTo(w * 0.90f, h * 0.24f)
                                        lineTo(w * 0.90f, h * 0.08f)
                                        lineTo(w * 0.50f, h * 0.43f)
                                        lineTo(w * 0.10f, h * 0.08f)
                                        close()
                                    }
                                    val bot = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(w * 0.10f, h * 0.56f)
                                        lineTo(w * 0.50f, h * 0.92f)
                                        lineTo(w * 0.90f, h * 0.56f)
                                        lineTo(w * 0.90f, h * 0.40f)
                                        lineTo(w * 0.50f, h * 0.75f)
                                        lineTo(w * 0.10f, h * 0.40f)
                                        close()
                                    }
                                    drawPath(top, ink)
                                    drawPath(bot, red)
                                }
                                else -> Unit
                            }
                        }
                    }
                }

                // Flush attached bottom price tab (solitaire(ish)-style 🪙 2) or free stock indicator
                Row(
                    modifier = Modifier
                        .widthIn(min = 30.dp)
                        .height(17.dp)
                        .clip(tabShape)
                        .background(Color.Black.copy(alpha = if (canUse) 0.36f else 0.20f))
                        .padding(horizontal = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
                ) {
                    if (freeStock > 0) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (canUse) Color(0xFF4ADE80) else Color(0xFF4ADE80).copy(alpha = 0.35f))
                        )
                        Text(
                            text = "免$freeStock",
                            fontSize = 9.sp,
                            lineHeight = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = if (canUse) Color.White else Color.White.copy(alpha = 0.38f),
                            fontFamily = FontFamily.Monospace,
                            style = LocalTextStyle.current.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    } else {
                        SolitaireCoinIcon(
                            size = 11.dp,
                            alpha = if (canUse) 1f else 0.32f
                        )
                        Text(
                            text = "$coinCost",
                            fontSize = 10.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = if (canUse) Color.White else Color.White.copy(alpha = 0.34f),
                            fontFamily = FontFamily.Monospace,
                            style = LocalTextStyle.current.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SolitaireHoldSlotIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(24.dp, 32.dp)
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidthPx = (w * 0.105f).coerceIn(1.8.dp.toPx(), 2.6.dp.toPx())
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = strokeWidthPx,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = StrokeJoin.Round
        )
        // Upper down-chevron ∨ (narrower than the center bar, matching solitaire(ish))
        val down = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.24f, h * 0.12f)
            lineTo(w * 0.50f, h * 0.31f)
            lineTo(w * 0.76f, h * 0.12f)
        }
        drawPath(down, tint, style = stroke)
        // Wide center bar — (wider than chevrons with generous vertical breathing room)
        drawLine(
            color = tint,
            start = Offset(w * 0.08f, h * 0.50f),
            end = Offset(w * 0.92f, h * 0.50f),
            strokeWidth = strokeWidthPx,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        // Lower up-chevron ∧ (vertical mirror of upper chevron)
        val up = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.24f, h * 0.88f)
            lineTo(w * 0.50f, h * 0.69f)
            lineTo(w * 0.76f, h * 0.88f)
        }
        drawPath(up, tint, style = stroke)
    }
}

internal fun scoreTierColor(score: Double): Color = when {
    score >= 10_000_000.0 -> Color(0xFFF5D0FE) // Scientific eXX prismatic violet-gold
    score >= 1_000_000.0 -> Color(0xFFFDBA74)  // Million radiant ember-orange
    score >= 10_000.0 -> Color(0xFFFDE68A)     // 10k+ warm champagne gold
    else -> Color.White
}

@Composable
internal fun SolitaireTargetProgressStrip(
    currentScore: Double,
    previewScore: Double,
    targetScore: Double,
    reduceMotion: Boolean,
    vfxEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val safeTarget = targetScore.coerceAtLeast(1.0)
    val baseRatio = (currentScore / safeTarget).toFloat().coerceIn(0f, 1f)
    val projectedTotal = currentScore + previewScore
    val previewRatio = (projectedTotal / safeTarget).toFloat().coerceIn(0f, 1f)
    val effectiveOverkillScore = maxOf(currentScore, if (previewScore > 0.0) projectedTotal else currentScore)
    val overkillMult = if (effectiveOverkillScore >= safeTarget * 2.0) {
        (effectiveOverkillScore / safeTarget).toInt().coerceAtLeast(2)
    } else 0
    val isOverkill = overkillMult >= 2
    val animBase by animateFloatAsState(
        targetValue = baseRatio,
        animationSpec = tween(if (reduceMotion) 0 else 280),
        label = "target_base_ratio"
    )
    val animPreview by animateFloatAsState(
        targetValue = previewRatio,
        animationSpec = tween(if (reduceMotion) 0 else 220),
        label = "target_preview_ratio"
    )
    val tremorX = remember { Animatable(0f) }
    LaunchedEffect(overkillMult, reduceMotion) {
        if (isOverkill && !reduceMotion) {
            repeat(4) { i ->
                tremorX.animateTo(if (i % 2 == 0) 3.5f else -3.5f, tween(34))
            }
            tremorX.animateTo(0f, tween(50))
        } else {
            tremorX.snapTo(0f)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .graphicsLayer { translationX = tremorX.value },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val isFeverLit = (previewRatio >= 1f || baseRatio >= 1f) && vfxEnabled && !reduceMotion
        val flamePhase = if (isFeverLit) {
            val inf = androidx.compose.animation.core.rememberInfiniteTransition(label = "progress_flame")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = tween(durationMillis = if (isOverkill) 640 else 920, easing = LinearEasing)
                ),
                label = "progress_flame_phase"
            ).value
        } else 0f

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isOverkill) 5.5.dp else 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
            ) {
                if (animPreview > animBase) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animPreview)
                            .fillMaxHeight()
                            .background(
                                if (isOverkill) Color(0xFFF59E0B).copy(alpha = 0.55f)
                                else SolitaireGlowYellow.copy(alpha = 0.36f)
                            )
                    )
                }
                if (animBase > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animBase)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (isOverkill) {
                                        listOf(Color(0xFFF59E0B), Color(0xFFFDE047), Color(0xFFF97316))
                                    } else {
                                        listOf(Color(0xFF34D399), SolitaireGlowYellow)
                                    }
                                )
                            )
                    )
                }
            }
            if (isFeverLit) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                ) {
                    val tipX = size.width * maxOf(animBase, animPreview).coerceIn(0.05f, 1f)
                    val emberCount = if (isOverkill) 7 else 4
                    for (i in 0 until emberCount) {
                        val t = (flamePhase + i.toFloat() / emberCount) % 1f
                        val driftX = sin((t * 4.5f + i * 1.3f)) * (if (isOverkill) 6.dp.toPx() else 3.5.dp.toPx())
                        val riseY = size.height * 0.55f - t * (if (isOverkill) 11.dp.toPx() else 7.dp.toPx())
                        val radius = (if (isOverkill) 2.6.dp.toPx() else 1.8.dp.toPx()) * (1f - t * 0.65f)
                        val emberColor = when {
                            isOverkill && i % 2 == 0 -> Color(0xFFF97316)
                            isOverkill -> Color(0xFFFDE047)
                            else -> Color(0xFFFEF08A)
                        }
                        drawCircle(
                            color = emberColor.copy(alpha = (1f - t) * 0.90f),
                            radius = radius.coerceAtLeast(0.8f),
                            center = Offset((tipX - 2.dp.toPx() + driftX).coerceIn(2f, size.width - 2f), riseY)
                        )
                    }
                }
            }
        }
        if (isOverkill) {
            // Angled royal diamond-crest stamp (non-capsule)
            Box(
                modifier = Modifier
                    .graphicsLayer { rotationZ = -3f }
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFFB45309), Color(0xFFD97706))),
                        RoundedCornerShape(3.dp)
                    )
                    .border(0.9.dp, Color(0xFFFEF08A), RoundedCornerShape(3.dp))
                    .padding(horizontal = 6.dp, vertical = 1.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "◆ 爆分 ${overkillMult}x",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFFFBEB),
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}

@Composable
internal fun SolitaireColumnDropRibbon(
    projectedChainLen: Int,
    crossesTier: Boolean,
    tierBadge: String?,
    isHovered: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        crossesTier -> Color(0xFFB45309)
        isHovered -> Color(0xFF0F172A)
        else -> Color(0xD8111827)
    }
    val borderColor = when {
        crossesTier -> Color(0xFFFEF08A)
        isHovered -> SolitaireGlowYellow
        else -> SolitaireGlowYellow.copy(alpha = 0.62f)
    }
    val label = if (crossesTier && tierBadge != null) "▲$tierBadge" else "连$projectedChainLen"

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .background(bgColor, RoundedCornerShape(3.dp))
                .border(if (crossesTier || isHovered) 1.dp else 0.7.dp, borderColor, RoundedCornerShape(3.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 8.5.sp,
                lineHeight = 9.5.sp,
                fontWeight = FontWeight.Black,
                color = if (crossesTier) Color(0xFFFFFBEB) else SolitaireGlowYellow,
                maxLines = 1
            )
        }
        Canvas(modifier = Modifier.size(width = 7.dp, height = 4.dp)) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width * 0.5f, size.height)
                close()
            }
            drawPath(path, color = borderColor)
        }
    }
}

@Composable
internal fun SolitaireCardFoilSheenOverlay(
    progress: Float,
    modifier: Modifier = Modifier
) {
    if (progress <= 0.01f || progress >= 0.99f) return
    Canvas(modifier = modifier.clip(RoundedCornerShape(8.dp))) {
        val bandW = size.width * 0.42f
        val startX = -bandW + (size.width + bandW * 2.2f) * progress
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(startX, 0f)
            lineTo(startX + bandW, 0f)
            lineTo(startX + bandW * 0.45f, size.height)
            lineTo(startX - bandW * 0.55f, size.height)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xCCFFFBEB),
                    Color(0x99FDE047),
                    Color.Transparent
                ),
                startX = startX - bandW * 0.55f,
                endX = startX + bandW
            )
        )
    }
}


@Composable
internal fun SolitaireBossRuleIntroOverlay(
    stage: Int,
    runSeedCode: String = "",
    kingChallenge: SolitaireRoguelikeEngine.KingChallenge?,
    lockedColumnIndex: Int,
    fastMode: Boolean,
    reduceMotion: Boolean,
    vfxEnabled: Boolean,
    shouldPlayIntro: Boolean = true,
    onIntroPlayed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!vfxEnabled || reduceMotion) return

    // 1. Boss stage entry physicalized destruction / lock / rule shockwave
    val introProgress = remember { Animatable(1f) }
    var activeIntroChallenge by remember { mutableStateOf<SolitaireRoguelikeEngine.KingChallenge?>(null) }
    var activeIntroLockedCol by remember { mutableIntStateOf(-1) }
    LaunchedEffect(runSeedCode, stage, kingChallenge, shouldPlayIntro) {
        if (kingChallenge != null && shouldPlayIntro) {
            activeIntroChallenge = kingChallenge
            activeIntroLockedCol = lockedColumnIndex
            introProgress.snapTo(0f)
            onIntroPlayed()
            introProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(if (fastMode) 760 else 1320, easing = LinearEasing)
            )
            activeIntroChallenge = null
        } else {
            activeIntroChallenge = null
            introProgress.snapTo(1f)
        }
    }

    // 2. LOCKED_COLUMN chain-shatter unlock celebration when column unlocks mid-stage
    var prevLockedCol by remember(stage) { mutableIntStateOf(lockedColumnIndex) }
    var unlockBurstCol by remember(stage) { mutableIntStateOf(-1) }
    val unlockProgress = remember(stage) { Animatable(1f) }
    LaunchedEffect(lockedColumnIndex, stage) {
        if (prevLockedCol >= 0 && lockedColumnIndex == -1) {
            unlockBurstCol = prevLockedCol
            unlockProgress.snapTo(0f)
            unlockProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(if (fastMode) 520 else 880, easing = LinearEasing)
            )
            unlockBurstCol = -1
        }
        prevLockedCol = lockedColumnIndex
    }

    val pIntro = introProgress.value
    val pUnlock = unlockProgress.value
    if (pIntro >= 0.99f && pUnlock >= 0.99f) return

    Box(modifier = modifier) {
        val challenge = activeIntroChallenge
        if (pIntro < 0.99f && challenge != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                when (challenge) {
                    SolitaireRoguelikeEngine.KingChallenge.NO_TENS -> {
                        // Four "10" cards burst out from upper-left stock and shatter into spinning shards
                        val origin = Offset(w * 0.14f, h * 0.22f)
                        val targets = listOf(
                            Offset(w * 0.25f, h * 0.34f),
                            Offset(w * 0.44f, h * 0.31f),
                            Offset(w * 0.62f, h * 0.35f),
                            Offset(w * 0.78f, h * 0.39f)
                        )
                        val cardW = 34.dp.toPx()
                        val cardH = 48.dp.toPx()
                        targets.forEachIndexed { idx, tgt ->
                            val isRed = idx == 1 || idx == 3
                            val accent = if (isRed) Color(0xFFE11D48) else Color(0xFF1F2937)
                            if (pIntro < 0.46f) {
                                val t = (pIntro / 0.46f).coerceIn(0f, 1f)
                                val ease = 1f - (1f - t) * (1f - t)
                                val pos = Offset(
                                    origin.x + (tgt.x - origin.x) * ease,
                                    origin.y + (tgt.y - origin.y) * ease - sin(t * PI.toFloat()) * 42.dp.toPx()
                                )
                                val rot = (idx - 1.5f) * 26f * ease + t * 180f
                                rotate(rot, pivot = pos) {
                                    drawRoundRect(
                                        color = Color(0xFFFDFBF7),
                                        topLeft = Offset(pos.x - cardW * 0.5f, pos.y - cardH * 0.5f),
                                        size = Size(cardW, cardH),
                                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                    )
                                    drawRoundRect(
                                        color = Color(0xFFEF4444).copy(alpha = 0.85f),
                                        topLeft = Offset(pos.x - cardW * 0.5f, pos.y - cardH * 0.5f),
                                        size = Size(cardW, cardH),
                                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                        style = Stroke(width = 1.6.dp.toPx())
                                    )
                                    drawCircle(
                                        color = accent,
                                        radius = 5.dp.toPx(),
                                        center = pos
                                    )
                                }
                            } else {
                                val st = ((pIntro - 0.46f) / 0.54f).coerceIn(0f, 1f)
                                val fade = (1f - st).coerceIn(0f, 1f)
                                // Crimson shatter flash ring
                                if (st < 0.35f) {
                                    val rf = st / 0.35f
                                    drawCircle(
                                        color = Color(0xFFFCA5A5).copy(alpha = (1f - rf) * 0.78f),
                                        radius = (12.dp.toPx() + 34.dp.toPx() * rf),
                                        center = tgt,
                                        style = Stroke(width = 2.4.dp.toPx())
                                    )
                                }
                                // 6 spinning shards per shattered 10 card
                                for (sIdx in 0 until 6) {
                                    val angle = (idx * 0.9f + sIdx * 1.05f)
                                    val dist = (18.dp.toPx() + 72.dp.toPx() * st) * (0.7f + (sIdx % 3) * 0.25f)
                                    val gravity = 64.dp.toPx() * st * st
                                    val sx = tgt.x + cos(angle) * dist
                                    val sy = tgt.y + sin(angle) * dist + gravity
                                    val sw = (7.dp.toPx() + (sIdx % 3) * 2.5.dp.toPx()) * (1f - st * 0.4f)
                                    val sh = sw * 1.25f
                                    rotate(st * (220f + sIdx * 55f), pivot = Offset(sx, sy)) {
                                        drawRoundRect(
                                            color = (if (sIdx % 2 == 0) Color(0xFFFDFBF7) else accent).copy(alpha = fade),
                                            topLeft = Offset(sx - sw * 0.5f, sy - sh * 0.5f),
                                            size = Size(sw, sh),
                                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN -> {
                        val colIdx = activeIntroLockedCol.coerceIn(0, 5)
                        val colW = w / 6f
                        val colCenterX = colW * (colIdx + 0.5f)
                        val colTopY = h * 0.30f
                        val colBottomY = h * 0.72f
                        val slamT = (pIntro / 0.34f).coerceIn(0f, 1f)
                        val easeSlam = slamT * slamT
                        val holdFade = if (pIntro < 0.72f) 1f else (1f - (pIntro - 0.72f) / 0.28f).coerceIn(0f, 1f)
                        val leftX = colCenterX - colW * 0.44f
                        val rightX = colCenterX + colW * 0.44f
                        val startOffset = (1f - easeSlam) * 120.dp.toPx()
                        // Crossed iron chain bars slamming in
                        val chainColor = Color(0xFF94A3B8).copy(alpha = 0.92f * holdFade)
                        val chainDark = Color(0xFF334155).copy(alpha = 0.92f * holdFade)
                        for (band in 0..2) {
                            val y = colTopY + (colBottomY - colTopY) * (0.20f + band * 0.30f)
                            val y1 = y - 16.dp.toPx() - startOffset
                            val y2 = y + 16.dp.toPx() - startOffset
                            drawLine(chainDark, Offset(leftX, y1), Offset(rightX, y2), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                            drawLine(chainColor, Offset(leftX, y1), Offset(rightX, y2), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
                            drawLine(chainDark, Offset(rightX, y1), Offset(leftX, y2), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                            drawLine(chainColor, Offset(rightX, y1), Offset(leftX, y2), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        }
                        // Impact sparks when chains slam shut
                        if (pIntro >= 0.30f && pIntro <= 0.75f) {
                            val sp = ((pIntro - 0.30f) / 0.45f).coerceIn(0f, 1f)
                            val center = Offset(colCenterX, (colTopY + colBottomY) * 0.5f)
                            for (i in 0 until 10) {
                                val a = i * (2f * PI.toFloat() / 10f) + 0.25f
                                val r = 14.dp.toPx() + 56.dp.toPx() * sp
                                drawCircle(
                                    color = SolitaireGlowYellow.copy(alpha = (1f - sp) * 0.9f),
                                    radius = 3.dp.toPx() * (1f - sp * 0.5f),
                                    center = Offset(center.x + cos(a) * r, center.y + sin(a) * r)
                                )
                            }
                        }
                    }

                    else -> {
                        // Royal crimson-gold shockwave ring sweeping across the felt
                        val ringCenter = Offset(w * 0.5f, h * 0.36f)
                        val maxR = maxOf(w, h) * 0.62f
                        val ringAlpha = (sin(pIntro * PI.toFloat()) * 0.55f).coerceIn(0f, 1f)
                        drawCircle(
                            color = Color(0xFFFCA5A5).copy(alpha = ringAlpha),
                            radius = 24.dp.toPx() + maxR * pIntro,
                            center = ringCenter,
                            style = Stroke(width = (4.5.dp.toPx() * (1f - pIntro * 0.65f)).coerceAtLeast(1.dp.toPx()))
                        )
                        if (pIntro > 0.14f) {
                            val p2 = ((pIntro - 0.14f) / 0.86f).coerceIn(0f, 1f)
                            drawCircle(
                                color = SolitaireGlowYellow.copy(alpha = sin(p2 * PI.toFloat()) * 0.42f),
                                radius = 16.dp.toPx() + maxR * 0.82f * p2,
                                center = ringCenter,
                                style = Stroke(width = 2.2.dp.toPx())
                            )
                        }
                    }
                }
            }

            // Cardless outlined floating rule-impact headline for boss entry
            val bannerAlpha = when {
                pIntro < 0.16f -> (pIntro / 0.16f).coerceIn(0f, 1f)
                pIntro < 0.72f -> 1f
                else -> (1f - (pIntro - 0.72f) / 0.28f).coerceIn(0f, 1f)
            }
            val bannerScale = if (pIntro < 0.20f) {
                1.28f - 0.28f * (pIntro / 0.20f)
            } else {
                1f
            }
            val density = LocalDensity.current
            val outlinePx = with(density) { 4.2.dp.toPx() }
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 148.dp)
                    .graphicsLayer {
                        alpha = bannerAlpha
                        scaleX = bannerScale
                        scaleY = bannerScale
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "♛ ${challenge.title}",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2A0810),
                            drawStyle = Stroke(width = outlinePx, join = StrokeJoin.Round),
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.78f),
                                offset = Offset(0f, 4f),
                                blurRadius = 10f
                            )
                        )
                    )
                    Text(
                        text = "♛ ${challenge.title}",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            brush = Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFCA5A5)))
                        )
                    )
                }
                Text(
                    text = challenge.desc,
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFDE68A),
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.85f),
                            offset = Offset(0f, 2f),
                            blurRadius = 6f
                        )
                    )
                )
            }
        }

        // Chain-shatter burst when LOCKED_COLUMN unlocks after 1st score hand
        if (pUnlock < 0.99f && unlockBurstCol >= 0) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val colW = size.width / 6f
                val origin = Offset(colW * (unlockBurstCol + 0.5f), size.height * 0.48f)
                val fade = (1f - pUnlock).coerceIn(0f, 1f)
                // Golden liberation shockwave
                drawCircle(
                    color = SolitaireGlowYellow.copy(alpha = fade * 0.72f),
                    radius = 18.dp.toPx() + 92.dp.toPx() * pUnlock,
                    center = origin,
                    style = Stroke(width = 3.dp.toPx() * fade)
                )
                // 14 broken metallic links & sparks flying outward
                for (i in 0 until 14) {
                    val angle = i * (2f * PI.toFloat() / 14f) + 0.18f
                    val speed = 46.dp.toPx() + (i % 4) * 26.dp.toPx()
                    val gravity = 82.dp.toPx() * pUnlock * pUnlock
                    val px = origin.x + cos(angle) * speed * pUnlock
                    val py = origin.y + sin(angle) * speed * pUnlock + gravity
                    if (i % 2 == 0) {
                        rotate(pUnlock * (260f + i * 35f), pivot = Offset(px, py)) {
                            drawRoundRect(
                                color = Color(0xFFCBD5E1).copy(alpha = fade),
                                topLeft = Offset(px - 6.dp.toPx(), py - 3.dp.toPx()),
                                size = Size(12.dp.toPx(), 6.dp.toPx()),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    } else {
                        drawCircle(
                            color = SolitaireGlowYellow.copy(alpha = fade),
                            radius = 3.2.dp.toPx() * (1f - pUnlock * 0.4f),
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }
    }
}


@Composable
internal fun SolitaireReshuffleArcOverlay(
    reshuffleTick: Int,
    cardBackColor: Color,
    fastMode: Boolean,
    reduceMotion: Boolean,
    vfxEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!vfxEnabled || reduceMotion || reshuffleTick <= 0) return
    val progress = remember { Animatable(1f) }
    LaunchedEffect(reshuffleTick) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(if (fastMode) 280 else 480, easing = LinearEasing)
        )
    }
    val p = progress.value
    if (p >= 0.99f) return

    Canvas(modifier = modifier) {
        val start = Offset(size.width * 0.25f, size.height * 0.23f)
        val end = Offset(size.width * 0.11f, size.height * 0.23f)
        val cardW = 30.dp.toPx()
        val cardH = 42.dp.toPx()
        val count = 5
        for (i in 0 until count) {
            val localT = ((p - i * 0.08f) / 0.68f).coerceIn(0f, 1f)
            if (localT <= 0.01f || localT >= 0.99f) continue
            val ease = 1f - (1f - localT) * (1f - localT)
            val arcLift = sin(localT * PI.toFloat()) * (34.dp.toPx() + i * 5.dp.toPx())
            val cx = start.x + (end.x - start.x) * ease
            val cy = start.y + (end.y - start.y) * ease - arcLift
            val rot = -18f * sin(localT * PI.toFloat()) + (i - 2) * 5f
            val alpha = sin(localT * PI.toFloat()).coerceIn(0.25f, 1f)
            rotate(rot, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = Color.White.copy(alpha = alpha),
                    topLeft = Offset(cx - cardW * 0.5f, cy - cardH * 0.5f),
                    size = Size(cardW, cardH),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                )
                drawRoundRect(
                    color = cardBackColor.copy(alpha = alpha),
                    topLeft = Offset(cx - cardW * 0.5f + 2.dp.toPx(), cy - cardH * 0.5f + 2.dp.toPx()),
                    size = Size(cardW - 4.dp.toPx(), cardH - 4.dp.toPx()),
                    cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx())
                )
            }
        }
        // Soft arrival puff ring at Stock
        if (p > 0.55f) {
            val rt = ((p - 0.55f) / 0.45f).coerceIn(0f, 1f)
            drawCircle(
                color = SolitaireGlowYellow.copy(alpha = (1f - rt) * 0.55f),
                radius = 12.dp.toPx() + 26.dp.toPx() * rt,
                center = end,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}
