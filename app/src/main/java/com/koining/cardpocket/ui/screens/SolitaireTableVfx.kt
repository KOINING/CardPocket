package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
    isEvalFastHeld: Boolean,
    onOrbFinished: (Int) -> Unit,
    onRippleFinished: (Int) -> Unit
) {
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
    isEvalFastHeld: Boolean,
    skippedEvalTick: Int = -1,
    perkCentersInTable: Map<SolitaireRoguelikeEngine.PerkId, Offset>,
    formulaTargetInTable: Offset,
    onPlaySfx: (SolitaireSfx, Float) -> Unit,
    hudChipsAnim: Animatable<Float, *>,
    hudMultAnim: Animatable<Float, *>,
    hudXMultAnim: Animatable<Float, *>,
    chipsPunch: Animatable<Float, *>,
    multPunch: Animatable<Float, *>,
    xMultPunch: Animatable<Float, *>,
    chipsFlash: Animatable<Float, *>,
    multFlash: Animatable<Float, *>,
    xMultFlash: Animatable<Float, *>,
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
    val currentFastHeld by rememberUpdatedState(isEvalFastHeld)

    LaunchedEffect(evalPlayback?.tick, skippedEvalTick) {
        val snap = evalPlayback ?: return@LaunchedEffect
        if (skippedEvalTick == snap.tick) {
            onSetActiveCard(null, null, EvalMetricColor.CHIPS)
            onSetActivePerk(null, null, EvalMetricColor.MULT)
            onSetScorePopup(null)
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

        var runningChips = 0.0
        var runningMult = snap.startMult
        var runningXMult = 1.0
        hudChipsAnim.snapTo(0f)
        hudMultAnim.snapTo(runningMult.toFloat())
        hudXMultAnim.snapTo(1f)

        val paceScale = when {
            steps.size > 16 -> 0.68f
            steps.size > 12 -> 0.80f
            else -> 1.0f
        }
        fun beat(baseMs: Long): Long = when {
            currentFastHeld -> (baseMs * 0.30f).toLong().coerceAtLeast(55L)
            fastMode -> (baseMs * 0.52f * paceScale).toLong().coerceAtLeast(95L)
            else -> (baseMs * paceScale).toLong().coerceAtLeast(130L)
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
                EvalMetricColor.MULT, EvalMetricColor.GROWTH -> {
                    scope.launch {
                        multPunch.snapTo(1.34f)
                        multPunch.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 460f))
                    }
                    scope.launch {
                        multFlash.snapTo(1f)
                        multFlash.animateTo(0f, tween(240))
                    }
                }
                EvalMetricColor.XMULT -> {
                    scope.launch {
                        xMultPunch.snapTo(1.38f)
                        xMultPunch.animateTo(1f, spring(dampingRatio = 0.46f, stiffness = 440f))
                    }
                    scope.launch {
                        xMultFlash.snapTo(1f)
                        xMultFlash.animateTo(0f, tween(260))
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
            if (reduceMotion || start == null || formulaTargetInTable == Offset.Zero) return
            onLaunchOrb(start, metric, orbColorFor(metric))
        }

        val denom = (steps.size - 1).coerceAtLeast(1).toFloat()
        for ((stepIdx, step) in steps.withIndex()) {
            coroutineContext.ensureActive()
            val pitch = (1.0f + 0.45f * (stepIdx.toFloat() / denom)).coerceIn(1.0f, 1.45f)
            when (step) {
                is EvalStep.CardChips -> {
                    onSetActivePerk(null, null, EvalMetricColor.MULT)
                    onSetActiveCard(step.cardId, step.label, EvalMetricColor.CHIPS)
                    runningChips += step.addChips
                    onPlaySfx(SolitaireSfx.STACK, pitch)
                    pulseMetric(EvalMetricColor.CHIPS)
                    fireOrb(snap.cardPositions[step.cardId], EvalMetricColor.CHIPS)
                    scope.launch {
                        hudChipsAnim.animateTo(runningChips.toFloat(), tween(beat(110L).toInt()))
                    }
                    delay(beat(220L))
                }
                is EvalStep.CardTotem -> {
                    onSetActivePerk(null, null, EvalMetricColor.MULT)
                    onSetActiveCard(step.cardId, step.label, step.metric)
                    if (step.addChips > 0.0) {
                        runningChips += step.addChips
                        scope.launch {
                            hudChipsAnim.animateTo(runningChips.toFloat(), tween(beat(120L).toInt()))
                        }
                    }
                    if (step.xMultFactor > 1.001) {
                        runningXMult *= step.xMultFactor
                        scope.launch {
                            hudXMultAnim.animateTo(runningXMult.toFloat(), tween(beat(130L).toInt()))
                        }
                    }
                    onPlaySfx(SolitaireSfx.ITEM, pitch)
                    pulseMetric(step.metric)
                    fireOrb(snap.cardPositions[step.cardId], step.metric)
                    delay(beat(260L))
                }
                is EvalStep.ChainBonus -> {
                    onSetActivePerk(null, null, EvalMetricColor.MULT)
                    onSetActiveCard(step.anchorCardId, step.label, EvalMetricColor.CHIPS)
                    runningChips += step.addChips
                    onPlaySfx(SolitaireSfx.ITEM, pitch)
                    pulseMetric(EvalMetricColor.CHIPS)
                    fireOrb(snap.cardPositions[step.anchorCardId], EvalMetricColor.CHIPS)
                    scope.launch {
                        hudChipsAnim.animateTo(runningChips.toFloat(), tween(beat(120L).toInt()))
                    }
                    delay(beat(270L))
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
                        scope.launch {
                            hudChipsAnim.animateTo(runningChips.toFloat(), tween(beat(130L).toInt()))
                        }
                    }
                    if (step.addMult > 0.0) {
                        runningMult += step.addMult
                        scope.launch {
                            hudMultAnim.animateTo(runningMult.toFloat(), tween(beat(130L).toInt()))
                        }
                    }
                    if (step.xMultFactor > 1.001) {
                        runningXMult *= step.xMultFactor
                        scope.launch {
                            hudXMultAnim.animateTo(runningXMult.toFloat(), tween(beat(140L).toInt()))
                        }
                    }
                    onPlaySfx(if (step.metric == EvalMetricColor.GOLD) SolitaireSfx.SELL else SolitaireSfx.ITEM, pitch)
                    pulseMetric(step.metric)
                    fireOrb(perkCentersInTable[step.perk], step.metric)
                    delay(beat(340L))
                }
                is EvalStep.FinalMerge -> {
                    onSetActiveCard(null, null, EvalMetricColor.CHIPS)
                    onSetActivePerk(null, null, EvalMetricColor.MULT)
                    hudChipsAnim.snapTo(step.baseChips.toFloat())
                    hudMultAnim.snapTo(step.flatMult.toFloat())
                    hudXMultAnim.snapTo(step.xMult.toFloat())
                    pulseMetric(EvalMetricColor.CHIPS)
                    pulseMetric(EvalMetricColor.MULT)
                    if (step.xMult > 1.001) pulseMetric(EvalMetricColor.XMULT)
                    onPlaySfx(SolitaireSfx.SCORE, 1.18f)
                    val scoreRatio = if (run.targetScore > 0) step.totalScore / run.targetScore.toDouble() else 0.0
                    if (!reduceMotion && scoreRatio >= 0.30) {
                        val ampDp = when {
                            scoreRatio >= 1.0 -> 6.dp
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
                    if (!reduceMotion && run.currentScore >= run.targetScore && run.targetScore > 0) {
                        onTriggerClearSparks()
                    }
                    scope.launch {
                        mergeScoreFlash.snapTo(1f)
                        mergeScoreFlash.animateTo(0f, tween(520))
                    }
                    onSetScorePopup("总分 +${SolitaireRoguelikeEngine.formatScore(step.totalScore)}")
                    scorePopupProgress.snapTo(0f)
                    scorePopupProgress.animateTo(1f, tween(if (currentFastHeld) 220 else if (fastMode) 480 else 860))
                    onSetScorePopup(null)
                }
            }
        }

        } finally {
            onSetActiveCard(null, null, EvalMetricColor.CHIPS)
            onSetActivePerk(null, null, EvalMetricColor.MULT)
            onSetScorePopup(null)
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
    onRipple: (SolitaireTotemRipple) -> Unit
) {
    LaunchedEffect(lastItemCast?.third, reduceMotion) {
        if (reduceMotion) return@LaunchedEffect
        val cast = lastItemCast ?: return@LaunchedEffect
        if (cast.first.name.startsWith("TOTEM_")) {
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
                else -> SolitaireGlowYellow
            }
            onRipple(SolitaireTotemRipple(tick = cast.third, center = center, color = rippleColor))
        }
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
    onSkipPlayback: () -> Unit
) {
    val density = LocalDensity.current
    activeScorePopupText?.let { text ->
        val p = scorePopupProgress
        val popAlpha = (1f - (p - 0.45f).coerceAtLeast(0f) / 0.55f).coerceIn(0f, 1f)
        val popScale = 0.85f + 0.35f * (1f - (p * 1.4f).coerceIn(0f, 1f))
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(40f)
                .safeDrawingPadding()
                .padding(top = 18.dp)
                .graphicsLayer {
                    translationY = -44f * p * density.density
                    alpha = popAlpha
                    scaleX = popScale
                    scaleY = popScale
                }
                .clip(CircleShape)
                .background(Color(0xFF1F2422).copy(alpha = 0.92f))
                .border(1.4.dp, SolitaireGlowYellow, CircleShape)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = SolitaireGlowYellow
            )
        }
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
                modifier = Modifier.zIndex(42f)
            )
        }
    }

    if (isPlaybackActive) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(45f)
                .padding(bottom = 112.dp)
                .clip(CircleShape)
                .background(Color(0xE81F2422))
                .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.72f), CircleShape)
                .clickable(onClick = onSkipPlayback)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = if (isEvalFastHeld) "×3 加速中 · 松开恢复" else "长按加速 · 点此跳过",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SolitaireGlowYellow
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
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(SolitaireGlowYellow)
                )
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
        val pAnim = remember(returnTick) { Animatable(0f) }
        LaunchedEffect(returnTick) {
            pAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (fastMode) 130 else 200,
                    easing = androidx.compose.animation.core.CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                )
            )
            onFinished()
        }
        val p = pAnim.value
        val curX = returnStart.x + (returnEnd.x - returnStart.x) * p
        val curY = returnStart.y + (returnEnd.y - returnStart.y) * p
        val s = returnStartScale + (1f - returnStartScale) * p
        val rot = returnStartRot + (returnEndRot - returnStartRot) * p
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
internal fun SolitaireIdleNudgeWatcher(
    run: SolitaireRoguelikeEngine.RunState,
    hasValidMove: Boolean,
    isPlaybackActive: Boolean,
    hasActiveHint: Boolean,
    reduceMotion: Boolean,
    onNudgeCard: (Int?) -> Unit
) {
    LaunchedEffect(run.tableau, run.waste, run.stock, hasValidMove, isPlaybackActive, hasActiveHint, reduceMotion) {
        onNudgeCard(null)
        if (!hasValidMove || isPlaybackActive || hasActiveHint || reduceMotion) return@LaunchedEffect
        delay(6800L)
        val hint = SolitaireRoguelikeEngine.findHintMove(run) ?: return@LaunchedEffect
        val sel = hint.selection
        val targetCardId = if (sel.fromWaste) {
            run.waste.lastOrNull()?.id
        } else {
            run.tableau.getOrNull(sel.colIndex)?.getOrNull(sel.startRow)?.id
        } ?: return@LaunchedEffect
        onNudgeCard(targetCardId)
        delay(720L)
        onNudgeCard(null)
    }
}

@Composable
internal fun SolitaireCardMicroPhysicsEffect(
    cardId: Int,
    faceUp: Boolean,
    justFlipped: Boolean,
    idleNudgeCardId: Int?,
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
    LaunchedEffect(idleNudgeCardId) {
        if (idleNudgeCardId == cardId && !reduceMotion && !isFlying) {
            val liftPx = with(density) { (-7).dp.toPx() }
            launch {
                flyY.animateTo(liftPx, tween(160))
                flyY.animateTo(0f, spring(dampingRatio = 0.52f, stiffness = 360f))
            }
            flyRot.animateTo(-4f, tween(110))
            flyRot.animateTo(4f, tween(140))
            flyRot.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 420f))
        }
    }
}

@Composable
internal fun SolitaireStageOrBossBadge(
    run: SolitaireRoguelikeEngine.RunState,
    hasValidMove: Boolean,
    previewTotalScore: Double,
    maxChainLength: Int,
    hintMessage: String?,
    onOpenStageInfo: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (run.kingChallenge != null) Color(0xFFDC2626) else Color.Black.copy(alpha = 0.25f))
            .clickable(onClick = onOpenStageInfo)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (run.kingChallenge != null) {
            val bossMood = when {
                !hasValidMove && previewTotalScore <= 0.0 -> BossMood.SMUG
                hintMessage?.let { it.contains("不足") || it.contains("无法") } == true -> BossMood.SMUG
                maxChainLength >= 4 -> BossMood.SURPRISED
                else -> BossMood.CALM
            }
            SolitaireMiniBossPortrait(mood = bossMood)
        }
        Text(
            text = run.kingChallenge?.let { "国王 · ${it.title}" }
                ?: if (run.isEndless) "无尽 · 第 ${run.stage} 关" else "第 ${run.stage} 关",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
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
                    .shadow(6.dp, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1F2422))
                    .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onDismiss)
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
internal fun SolitairePaidActionDecksRow(
    coins: Int,
    fastMode: Boolean,
    reduceMotion: Boolean,
    onUsePaidAction: (SolitaireRoguelikeEngine.PaidTableAction) -> Unit,
    onShowTooltip: (String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                SolitaireRoguelikeEngine.PaidTableAction.entries.forEach { action ->
                    val canAfford = coins >= action.cost
                    val cardAlpha = if (canAfford) 1f else 0.52f
                    val topBounceY = remember(action) { Animatable(0f) }
                    val topScale = remember(action) { Animatable(1f) }
                    val switchDesc = when (action) {
                        SolitaireRoguelikeEngine.PaidTableAction.RANK_UP -> "花 ${action.cost} 金币，将选中牌点数 +1（K→A）"
                        SolitaireRoguelikeEngine.PaidTableAction.COLOR_FLIP -> "花 ${action.cost} 金币，翻转选中牌红/黑属性"
                        SolitaireRoguelikeEngine.PaidTableAction.RANK_DOWN -> "花 ${action.cost} 金币，将选中牌点数 -1（A→K）"
                    }
                    @OptIn(ExperimentalFoundationApi::class)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .combinedClickable(
                                onClick = {
                                    
                                    if (!reduceMotion) {
                                        scope.launch {
                                            topBounceY.snapTo(-16f)
                                            topBounceY.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = if (fastMode) 820f else 420f))
                                        }
                                        scope.launch {
                                            topScale.snapTo(1.14f)
                                            topScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = if (fastMode) 820f else 420f))
                                        }
                                    }
                                    onUsePaidAction(action)
                                },
                                onLongClick = {
                                    onShowTooltip(action.title, switchDesc)
                                }
                            )
                    ) {
                        // White stacked card deck silhouette
                        Box(
                            modifier = Modifier
                                .size(width = 38.dp, height = 50.dp)
                                .graphicsLayer { alpha = cardAlpha }
                        ) {
                            // Bottom stacked layer 2
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .align(Alignment.BottomCenter)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFD5D2CE))
                                    .border(0.6.dp, Color.Black.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                            )
                            // Middle stacked layer 1
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .align(Alignment.BottomCenter)
                                    .offset(y = (-3).dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFEAE8E4))
                                    .border(0.6.dp, Color.Black.copy(alpha = 0.10f), RoundedCornerShape(6.dp))
                            )
                            // Top white crisp Switcher face (bounces up briefly when tapped)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .align(Alignment.TopCenter)
                                    .graphicsLayer {
                                        translationY = topBounceY.value
                                        scaleX = topScale.value
                                        scaleY = topScale.value
                                    }
                                    .shadow(2.dp, RoundedCornerShape(6.dp))
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                                    .border(0.7.dp, Color.Black.copy(alpha = 0.08f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Canvas(modifier = Modifier.size(22.dp, 28.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val red = Color(0xFFEF3455)
                                    val ink = Color(0xFF1F2422)
                                    when (action) {
                                        SolitaireRoguelikeEngine.PaidTableAction.RANK_UP -> {
                                            // Red upper chevron + black lower chevron pointing UP
                                            val top = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.12f, h * 0.44f)
                                                lineTo(w * 0.50f, h * 0.10f)
                                                lineTo(w * 0.88f, h * 0.44f)
                                                lineTo(w * 0.88f, h * 0.58f)
                                                lineTo(w * 0.50f, h * 0.25f)
                                                lineTo(w * 0.12f, h * 0.58f)
                                                close()
                                            }
                                            val bot = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.12f, h * 0.72f)
                                                lineTo(w * 0.50f, h * 0.38f)
                                                lineTo(w * 0.88f, h * 0.72f)
                                                lineTo(w * 0.88f, h * 0.86f)
                                                lineTo(w * 0.50f, h * 0.53f)
                                                lineTo(w * 0.12f, h * 0.86f)
                                                close()
                                            }
                                            drawPath(top, red)
                                            drawPath(bot, ink)
                                        }
                                        SolitaireRoguelikeEngine.PaidTableAction.COLOR_FLIP -> {
                                            // Bold red/black diagonal split card emblem
                                            val redHalf = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.16f, h * 0.12f)
                                                lineTo(w * 0.84f, h * 0.12f)
                                                lineTo(w * 0.16f, h * 0.62f)
                                                close()
                                            }
                                            val blackHalf = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.84f, h * 0.38f)
                                                lineTo(w * 0.84f, h * 0.88f)
                                                lineTo(w * 0.16f, h * 0.88f)
                                                close()
                                            }
                                            drawPath(redHalf, red)
                                            drawPath(blackHalf, ink)
                                        }
                                        SolitaireRoguelikeEngine.PaidTableAction.RANK_DOWN -> {
                                            // Black upper chevron + red lower chevron pointing DOWN
                                            val top = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.12f, h * 0.28f)
                                                lineTo(w * 0.50f, h * 0.62f)
                                                lineTo(w * 0.88f, h * 0.28f)
                                                lineTo(w * 0.88f, h * 0.14f)
                                                lineTo(w * 0.50f, h * 0.47f)
                                                lineTo(w * 0.12f, h * 0.14f)
                                                close()
                                            }
                                            val bot = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.12f, h * 0.56f)
                                                lineTo(w * 0.50f, h * 0.90f)
                                                lineTo(w * 0.88f, h * 0.56f)
                                                lineTo(w * 0.88f, h * 0.42f)
                                                lineTo(w * 0.50f, h * 0.75f)
                                                lineTo(w * 0.12f, h * 0.42f)
                                                close()
                                            }
                                            drawPath(top, ink)
                                            drawPath(bot, red)
                                        }
                                    }
                                }
                            }
                        }

                        // Dark rounded coin price pill cleanly BELOW each stack
                        Row(
                            modifier = Modifier
                                .height(16.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = if (canAfford) 0.42f else 0.24f))
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.5.dp)
                                    .clip(CircleShape)
                                    .background(if (canAfford) Color(0xFFFACC15) else Color.White.copy(alpha = 0.35f))
                            )
                            Text(
                                text = "${action.cost}",
                                fontSize = 9.5.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (canAfford) Color.White else Color.White.copy(alpha = 0.45f),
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
        Box(
            modifier = Modifier
                .weight(1f)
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
                    text = "◆ 过杀 ×$overkillMult",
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
