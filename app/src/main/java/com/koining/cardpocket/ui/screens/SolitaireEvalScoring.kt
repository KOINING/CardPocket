package com.koining.cardpocket.ui.screens
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.koining.cardpocket.R
import com.koining.cardpocket.data.SolitaireBgmPlayer
import com.koining.cardpocket.data.SolitaireBgmTrack
import com.koining.cardpocket.data.ClassicSolitaireEngine
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.data.SolitaireSfx
import com.koining.cardpocket.data.SolitaireSfxPlayer
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal data class SolitaireSellBurstData(
    val perk: SolitaireRoguelikeEngine.PerkId,
    val topLeft: Offset,
    val refund: Int
)

internal enum class EvalMetricColor { CHIPS, MULT, XMULT, GROWTH, GOLD }

internal sealed class EvalStep {
    data class StackStart(
        val anchorCardId: Int,
        val chainLen: Int,
        val startBonus: Double,
        val label: String
    ) : EvalStep()

    data class CardChips(
        val cardId: Int,
        val addChips: Double,
        val label: String,
        val isRetrigger: Boolean = false,
        val addBonus: Double = 0.0
    ) : EvalStep()

    data class CardTotem(
        val cardId: Int,
        val label: String,
        val metric: EvalMetricColor,
        val addChips: Double = 0.0,
        val addBonus: Double = 0.0,
        val multBonus: Double = 1.0
    ) : EvalStep()

    data class PerkTrigger(
        val perk: SolitaireRoguelikeEngine.PerkId,
        val label: String,
        val metric: EvalMetricColor,
        val addChips: Double = 0.0,
        val addBonus: Double = 0.0,
        val multBonus: Double = 1.0
    ) : EvalStep()

    data class StackFinish(
        val anchorCardId: Int,
        val stackPoints: Double,
        val stackBonus: Double,
        val stackScore: Double,
        val label: String
    ) : EvalStep()

    data class FinalMerge(
        val baseChips: Double,
        val bonusMult: Double,
        val totalScore: Double
    ) : EvalStep()
}

internal data class EvalPlaybackSnapshot(
    val tick: Int,
    val triggeredPerks: List<SolitaireRoguelikeEngine.PerkId>,
    val cardChips: Map<Int, Int>,
    val cardPositions: Map<Int, Offset> = emptyMap(),
    val steps: List<EvalStep> = emptyList(),
    val finalBaseChips: Double = 0.0,
    val finalBonusMult: Double = 1.0,
    val finalTotalScore: Double = 0.0
)

internal fun evalMetricColor(metric: EvalMetricColor): Color = when (metric) {
    EvalMetricColor.CHIPS -> Color(0xFF0284C7)
    EvalMetricColor.MULT -> Color(0xFFE11D48)
    EvalMetricColor.XMULT -> Color(0xFFD97706)
    EvalMetricColor.GROWTH -> Color(0xFF059669)
    EvalMetricColor.GOLD -> Color(0xFFB45309)
}

internal fun evalMetricFlashColor(metric: EvalMetricColor): Color = when (metric) {
    EvalMetricColor.CHIPS -> Color(0xFF38BDF8)
    EvalMetricColor.MULT -> Color(0xFFFB7185)
    EvalMetricColor.XMULT -> Color(0xFFFBBF24)
    EvalMetricColor.GROWTH -> Color(0xFF34D399)
    EvalMetricColor.GOLD -> Color(0xFFFDE047)
}

internal fun buildEvalSteps(
    trace: List<SolitaireRoguelikeEngine.ScoreTraceEvent>,
    breakdown: SolitaireRoguelikeEngine.ScoreBreakdown
): List<EvalStep> {
    val raw = buildList {
    val multiStack = breakdown.stacks.size > 1
    for (ev in trace) {
        when (ev) {
            is SolitaireRoguelikeEngine.ScoreTraceEvent.StackStart -> {
                val label = "${ev.chainLen}连 ×${SolitaireRoguelikeEngine.formatMult(ev.startBonus)}"
                add(EvalStep.StackStart(ev.anchorCardId, ev.chainLen, ev.startBonus, label))
            }
            is SolitaireRoguelikeEngine.ScoreTraceEvent.CardScore -> {
                val prefix = if (ev.repeatIndex > 0) "复触 " else ""
                val bonusSuffix = if (ev.addBonus > 0.001) " · +${SolitaireRoguelikeEngine.formatMult(ev.addBonus)}" else ""
                add(
                    EvalStep.CardChips(
                        cardId = ev.cardId,
                        addChips = ev.addPoints,
                        label = "$prefix+${SolitaireRoguelikeEngine.formatScore(ev.addPoints)}$bonusSuffix",
                        isRetrigger = ev.repeatIndex > 0,
                        addBonus = ev.addBonus
                    )
                )
            }
            is SolitaireRoguelikeEngine.ScoreTraceEvent.CardTotemEffect -> {
                val metric = when (ev.kind) {
                    SolitaireRoguelikeEngine.TraceKind.POINTS -> EvalMetricColor.CHIPS
                    SolitaireRoguelikeEngine.TraceKind.ADD_BONUS -> EvalMetricColor.MULT
                    SolitaireRoguelikeEngine.TraceKind.MULT_BONUS -> EvalMetricColor.XMULT
                    SolitaireRoguelikeEngine.TraceKind.GROWTH -> EvalMetricColor.GROWTH
                    SolitaireRoguelikeEngine.TraceKind.GOLD -> EvalMetricColor.GOLD
                }
                add(
                    EvalStep.CardTotem(
                        cardId = ev.cardId,
                        label = ev.label,
                        metric = metric,
                        addChips = ev.addPoints,
                        addBonus = ev.addBonus,
                        multBonus = ev.multBonus
                    )
                )
            }
            is SolitaireRoguelikeEngine.ScoreTraceEvent.PerkEffect -> {
                val metric = when (ev.kind) {
                    SolitaireRoguelikeEngine.TraceKind.POINTS -> EvalMetricColor.CHIPS
                    SolitaireRoguelikeEngine.TraceKind.ADD_BONUS -> EvalMetricColor.MULT
                    SolitaireRoguelikeEngine.TraceKind.MULT_BONUS -> EvalMetricColor.XMULT
                    SolitaireRoguelikeEngine.TraceKind.GROWTH -> EvalMetricColor.GROWTH
                    SolitaireRoguelikeEngine.TraceKind.GOLD -> EvalMetricColor.GOLD
                }
                add(
                    EvalStep.PerkTrigger(
                        perk = ev.perk,
                        label = ev.label,
                        metric = metric,
                        addChips = ev.addPoints,
                        addBonus = ev.addBonus,
                        multBonus = ev.multBonus
                    )
                )
            }
            is SolitaireRoguelikeEngine.ScoreTraceEvent.StackFinish -> {
                if (multiStack) {
                    add(
                        EvalStep.StackFinish(
                            anchorCardId = ev.anchorCardId,
                            stackPoints = ev.stackPoints,
                            stackBonus = ev.stackBonus,
                            stackScore = ev.stackScore,
                            label = "+${SolitaireRoguelikeEngine.formatScore(ev.stackScore)}"
                        )
                    )
                }
            }
        }
    }
    add(
        EvalStep.FinalMerge(
            baseChips = breakdown.baseChips,
            bonusMult = breakdown.bonusMult,
            totalScore = breakdown.totalScore
        )
    )
    }
    if (raw.size <= 30) return raw
    // Adaptive step compression: coalesce consecutive CardChips on the same card into a single burst step
    val compressed = mutableListOf<EvalStep>()
    var i = 0
    while (i < raw.size) {
        val cur = raw[i]
        if (cur is EvalStep.CardChips) {
            var j = i + 1
            var sumChips = cur.addChips
            var sumBonus = cur.addBonus
            var count = 1
            while (j < raw.size) {
                val nxt = raw[j]
                if (nxt is EvalStep.CardChips && nxt.cardId == cur.cardId) {
                    sumChips += nxt.addChips
                    sumBonus += nxt.addBonus
                    count++
                    j++
                } else break
            }
            if (count > 1) {
                val bonusSuffix = if (sumBonus > 0.001) " · +${SolitaireRoguelikeEngine.formatMult(sumBonus)}" else ""
                compressed.add(
                    EvalStep.CardChips(
                        cardId = cur.cardId,
                        addChips = sumChips,
                        label = "×${count}连击 +${SolitaireRoguelikeEngine.formatScore(sumChips)}$bonusSuffix",
                        isRetrigger = true,
                        addBonus = sumBonus
                    )
                )
                i = j
                continue
            }
        }
        compressed.add(cur)
        i++
    }
    return compressed
}

@Composable
internal fun SolitaireSellBurstOverlay(
    burst: SolitaireSellBurstData,
    tick: Int,
    fastMode: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val pAnim = remember(tick) { Animatable(0f) }
    LaunchedEffect(tick) {
        pAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = if (fastMode) 420 else 760, easing = FastOutSlowInEasing)
        )
        onFinished()
    }
    val p = pAnim.value
    // Phase 1 (0..0.24): swell & shiver before cracking apart; Phase 2 (0.24..1.0): card shatters into flying shards
    val cardAlpha = if (p < 0.20f) 1f else (1f - (p - 0.20f) / 0.16f).coerceIn(0f, 1f)
    val cardScale = if (p < 0.22f) 1.08f + (p / 0.22f) * 0.16f else 1.24f - (p - 0.22f) * 0.6f
    val cardRot = if (p < 0.24f) sin(p * 85f) * 8f else (p - 0.24f) * 32f
    val shardP = ((p - 0.18f) / 0.82f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .zIndex(35f)
            .offset { IntOffset(burst.topLeft.x.roundToInt(), burst.topLeft.y.roundToInt()) }
            .width(44.dp)
            .height(64.dp)
    ) {
        // Intact card swelling & shivering before shattering
        if (cardAlpha > 0.01f) {
            SolitairePerkArtCard(
                perk = burst.perk,
                unlocked = true,
                isTriggered = true,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = cardAlpha
                        scaleX = cardScale.coerceAtLeast(0.01f)
                        scaleY = cardScale.coerceAtLeast(0.01f)
                        rotationZ = cardRot
                    }
            )
        }

        // 10 rotating angular card shards + 12 radial golden sparks bursting outward
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            if (shardP > 0.001f) {
                val shardAlpha = (1f - shardP * shardP).coerceIn(0f, 1f)
                val easeOut = 1f - (1f - shardP) * (1f - shardP)
                val gravity = 28.dp.toPx() * shardP * shardP
                val shardColors = listOf(
                    Color(0xFFF5F2EB),
                    Color(0xFFFDE047),
                    Color(0xFFE7E0D3),
                    Color(0xFFF59E0B),
                    Color(0xFF38BDF8)
                )
                for (i in 0 until 10) {
                    val baseAngle = (i * 36.0 + 18.0) * PI / 180.0
                    val reach = (34f + (i % 3) * 18f) * density.density * easeOut
                    val sx = cx + (cos(baseAngle) * reach).toFloat()
                    val sy = cy + (sin(baseAngle) * reach).toFloat() + gravity
                    val sz = (7.5f - (i % 2) * 1.8f).dp.toPx() * (1f - shardP * 0.45f)
                    val spin = (i * 22f + shardP * (if (i % 2 == 0) 240f else -210f)) * (PI / 180.0)
                    val cosR = cos(spin).toFloat()
                    val sinR = sin(spin).toFloat()
                    val path = androidx.compose.ui.graphics.Path().apply {
                        val pts = listOf(
                            Offset(0f, -sz),
                            Offset(sz * 0.85f, sz * 0.35f),
                            Offset(-sz * 0.72f, sz * 0.75f)
                        )
                        pts.forEachIndexed { ptIdx, pt ->
                            val rx = sx + pt.x * cosR - pt.y * sinR
                            val ry = sy + pt.x * sinR + pt.y * cosR
                            if (ptIdx == 0) moveTo(rx, ry) else lineTo(rx, ry)
                        }
                        close()
                    }
                    drawPath(
                        path = path,
                        color = shardColors[i % shardColors.size].copy(alpha = shardAlpha)
                    )
                }
            }

            // 12 radial golden coin sparks
            val sparkP = ((p - 0.14f) / 0.86f).coerceIn(0f, 1f)
            if (sparkP > 0.001f) {
                val maxDist = 58.dp.toPx()
                val dist = maxDist * (1f - (1f - sparkP) * (1f - sparkP))
                val sparkAlpha = (1f - sparkP).coerceIn(0f, 1f)
                val sparkR = (4.2.dp.toPx() * (1f - sparkP * 0.6f)).coerceAtLeast(1.2f)
                for (i in 0 until 12) {
                    val angle = (i * 30.0) * PI / 180.0
                    val sx = cx + (cos(angle) * dist).toFloat()
                    val sy = cy + (sin(angle) * dist).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) SolitaireGlowYellow.copy(alpha = sparkAlpha)
                        else Color(0xFFF59E0B).copy(alpha = sparkAlpha),
                        radius = sparkR,
                        center = Offset(sx, sy)
                    )
                }
            }
        }

        // Slow rising "+refund 金币" cardless floating text
        SolitaireEvalFloatingText(
            text = "+${burst.refund} 金币",
            metric = EvalMetricColor.GOLD,
            overrideFontSizeSp = 19f,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .wrapContentWidth(unbounded = true)
                .graphicsLayer {
                    translationY = (-38f * p * density.density)
                    alpha = (1f - (p - 0.45f).coerceAtLeast(0f) / 0.55f).coerceIn(0f, 1f)
                    val pop = 0.88f + 0.30f * (1f - (p - 0.18f).coerceAtLeast(0f)).coerceIn(0f, 1f)
                    scaleX = pop
                    scaleY = pop
                }
        )
    }
}

@Composable
internal fun SolitaireLiveScoreFormulaRow(
    baseChips: Double,
    bonusMult: Double,
    chipsScale: Float,
    bonusScale: Float,
    chipsFlash: Float,
    bonusFlash: Float,
    superFlash: Float = 0f,
    stackTag: String? = null,
    bonusLabel: String = "倍率"
) {
    val baseHudTextColor = Color.White.copy(alpha = 0.88f)
    val chipsColor = androidx.compose.ui.graphics.lerp(baseHudTextColor, evalMetricFlashColor(EvalMetricColor.CHIPS), chipsFlash)
    val bonusFlashTarget = if (superFlash > bonusFlash) evalMetricFlashColor(EvalMetricColor.XMULT) else evalMetricFlashColor(EvalMetricColor.MULT)
    val bonusColor = androidx.compose.ui.graphics.lerp(baseHudTextColor, bonusFlashTarget, maxOf(bonusFlash, superFlash))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (!stackTag.isNullOrBlank()) {
            val isSummary = stackTag == "合计"
            Text(
                text = stackTag,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSummary) Color(0xFF2B1B00) else SolitaireGlowYellow,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isSummary) SolitaireGlowYellow else Color.White.copy(alpha = 0.14f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
        Text("底分", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = baseHudTextColor)
        Text(
            text = SolitaireRoguelikeEngine.formatScore(baseChips),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = chipsColor,
            modifier = Modifier.graphicsLayer { scaleX = chipsScale; scaleY = chipsScale }
        )
        Text("×", fontSize = 11.sp, fontWeight = FontWeight.Black, color = SolitaireGlowYellow)
        Text(bonusLabel, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = baseHudTextColor)
        Text(
            text = SolitaireRoguelikeEngine.formatMult(bonusMult),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = bonusColor,
            modifier = Modifier.graphicsLayer { scaleX = bonusScale; scaleY = bonusScale }
        )
    }
}

@Composable
internal fun SolitaireEvalFloatingText(
    text: String,
    metric: EvalMetricColor,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    isEmphasis: Boolean = false,
    overrideFontSizeSp: Float? = null
) {
    val density = LocalDensity.current
    val (baseSizeSp, fontFamily, fontStyle, tiltDeg, fillBrush, outlineColor) = when (metric) {
        EvalMetricColor.CHIPS -> EvalTextStyleSpec(
            sizeSp = if (compact) 18.5f else if (isEmphasis) 24.5f else 21.5f,
            fontFamily = FontFamily.SansSerif,
            fontStyle = FontStyle.Normal,
            tiltDeg = -3.5f,
            fillBrush = Brush.verticalGradient(listOf(Color(0xFFF0F9FF), Color(0xFF38BDF8))),
            outlineColor = Color(0xFF082F49)
        )
        EvalMetricColor.MULT -> EvalTextStyleSpec(
            sizeSp = if (compact) 20.5f else 24.5f,
            fontFamily = FontFamily.SansSerif,
            fontStyle = FontStyle.Italic,
            tiltDeg = 5.5f,
            fillBrush = Brush.verticalGradient(listOf(Color(0xFFFFE4E6), Color(0xFFFF3358))),
            outlineColor = Color(0xFF4C0519)
        )
        EvalMetricColor.XMULT -> EvalTextStyleSpec(
            sizeSp = if (compact) 22.5f else 28.5f,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            tiltDeg = -4.5f,
            fillBrush = Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFDE047), Color(0xFFF97316))),
            outlineColor = Color(0xFF431407)
        )
        EvalMetricColor.GROWTH -> EvalTextStyleSpec(
            sizeSp = if (compact) 19.5f else 23.0f,
            fontFamily = FontFamily.Monospace,
            fontStyle = FontStyle.Normal,
            tiltDeg = 0f,
            fillBrush = Brush.verticalGradient(listOf(Color(0xFFECFDF5), Color(0xFF10B981))),
            outlineColor = Color(0xFF022C22)
        )
        EvalMetricColor.GOLD -> EvalTextStyleSpec(
            sizeSp = if (compact) 20.5f else 24.5f,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Normal,
            tiltDeg = 3.0f,
            fillBrush = Brush.verticalGradient(listOf(Color(0xFFFFFEF0), Color(0xFFFACC15), Color(0xFFD97706))),
            outlineColor = Color(0xFF422006)
        )
    }
    val finalSizeSp = overrideFontSizeSp ?: baseSizeSp
    val strokeWidthPx = with(density) { (if (finalSizeSp >= 26f) 4.4.dp else 3.6.dp).toPx() }
    val shadowOffsetPx = with(density) { 2.dp.toPx() }
    val shadowBlurPx = with(density) { 6.dp.toPx() }

    Box(
        modifier = modifier.graphicsLayer { rotationZ = tiltDeg },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontSize = finalSizeSp.sp,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                fontStyle = fontStyle,
                color = outlineColor,
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.70f),
                    offset = Offset(0f, shadowOffsetPx),
                    blurRadius = shadowBlurPx
                ),
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontSize = finalSizeSp.sp,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                fontStyle = fontStyle,
                brush = fillBrush,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}

private data class EvalTextStyleSpec(
    val sizeSp: Float,
    val fontFamily: FontFamily,
    val fontStyle: FontStyle,
    val tiltDeg: Float,
    val fillBrush: Brush,
    val outlineColor: Color
)

@Composable
internal fun BoxScope.SolitaireEvalCardPopupOverlay(
    cardId: Int,
    labelText: String,
    metric: EvalMetricColor,
    cardCenter: Offset?,
    tick: Int,
    fallbackAlignment: Alignment,
    modifier: Modifier = Modifier
) {
    val popAnim = remember(cardId, labelText, tick) { Animatable(0f) }
    LaunchedEffect(cardId, labelText, tick) {
        popAnim.animateTo(1f, spring(dampingRatio = 0.46f, stiffness = 360f))
    }
    var measuredWidthPx by remember(cardId, labelText, tick) { mutableIntStateOf(0) }
    val isChainOrBig = labelText.contains("连") || metric == EvalMetricColor.XMULT
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val edgePadPx = with(density) { 12.dp.toPx() }
        val anchoredMod = if (cardCenter != null) {
            Modifier.offset {
                val halfW = if (measuredWidthPx > 0) measuredWidthPx * 0.5f else 36.dp.toPx()
                val rawX = cardCenter.x - halfW
                val maxX = (maxWidthPx - (halfW * 2f) - edgePadPx).coerceAtLeast(edgePadPx)
                val clampedX = rawX.coerceIn(edgePadPx, maxX)
                IntOffset(
                    clampedX.roundToInt(),
                    (cardCenter.y - 24.dp.toPx() - (22.dp.toPx() * popAnim.value)).roundToInt()
                )
            }
        } else {
            Modifier.align(fallbackAlignment)
        }
        SolitaireEvalFloatingText(
            text = labelText,
            metric = metric,
            isEmphasis = isChainOrBig,
            modifier = anchoredMod
                .onSizeChanged { measuredWidthPx = it.width }
                .graphicsLayer {
                    val baseScale = if (metric == EvalMetricColor.XMULT) 0.68f else 0.72f
                    val targetBump = if (metric == EvalMetricColor.XMULT) 0.44f else 0.34f
                    val s = baseScale + targetBump * popAnim.value
                    scaleX = s
                    scaleY = s
                }
        )
    }
}
