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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

    LaunchedEffect(evalPlayback?.tick) {
        val snap = evalPlayback ?: return@LaunchedEffect
        val steps = snap.steps
        if (steps.isEmpty()) return@LaunchedEffect
        onSetEvalRunning(true)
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

        onSetActiveCard(null, null, EvalMetricColor.CHIPS)
        onSetActivePerk(null, null, EvalMetricColor.MULT)
        onSetScorePopup(null)
        onClearFastHeld()
        onSetEvalRunning(false)
    }
}

@Composable
internal fun SolitaireTotemRippleWatcher(
    lastItemCast: Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>?,
    itemCardBoundsInRoot: Map<Int, androidx.compose.ui.geometry.Rect>,
    tableOriginInRoot: Offset,
    onRipple: (SolitaireTotemRipple) -> Unit
) {
    LaunchedEffect(lastItemCast?.third) {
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
    LaunchedEffect(cardId, faceUp) {
        if (justFlipped) {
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
