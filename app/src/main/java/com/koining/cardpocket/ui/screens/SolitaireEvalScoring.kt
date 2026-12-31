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
    data class CardChips(
        val cardId: Int,
        val addChips: Double,
        val label: String
    ) : EvalStep()

    data class CardTotem(
        val cardId: Int,
        val label: String,
        val metric: EvalMetricColor,
        val addChips: Double = 0.0,
        val xMultFactor: Double = 1.0
    ) : EvalStep()

    data class ChainBonus(
        val anchorCardId: Int,
        val chainLen: Int,
        val addChips: Double,
        val label: String
    ) : EvalStep()

    data class PerkTrigger(
        val perk: SolitaireRoguelikeEngine.PerkId,
        val label: String,
        val metric: EvalMetricColor,
        val addChips: Double = 0.0,
        val addMult: Double = 0.0,
        val xMultFactor: Double = 1.0
    ) : EvalStep()

    data class FinalMerge(
        val baseChips: Double,
        val flatMult: Double,
        val xMult: Double,
        val totalScore: Double
    ) : EvalStep()
}

internal data class EvalPlaybackSnapshot(
    val tick: Int,
    val triggeredPerks: List<SolitaireRoguelikeEngine.PerkId>,
    val cardChips: Map<Int, Int>,
    val cardPositions: Map<Int, Offset> = emptyMap(),
    val steps: List<EvalStep> = emptyList(),
    val startMult: Double = 1.0,
    val finalBaseChips: Double = 0.0,
    val finalFlatMult: Double = 1.0,
    val finalXMult: Double = 1.0,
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
    run: SolitaireRoguelikeEngine.RunState,
    preChains: List<List<SolitaireRoguelikeEngine.Card>>,
    breakdown: SolitaireRoguelikeEngine.ScoreBreakdown
): List<EvalStep> = buildList {
    for (chain in preChains) {
        if (chain.isEmpty()) continue
        val redHalved = run.kingChallenge == SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT
        val blackHalved = run.kingChallenge == SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT
        for (card in chain) {
            var base = card.baseChipValue
            if ((redHalved && card.isRed) || (blackHalved && !card.isRed)) {
                base *= 0.5
            }
            add(EvalStep.CardChips(card.id, base, "+${SolitaireRoguelikeEngine.formatScore(base)}"))
            when (card.totem) {
                SolitaireRoguelikeEngine.Totem.GOLD ->
                    add(EvalStep.CardTotem(card.id, "金边 +10", EvalMetricColor.CHIPS, addChips = 10.0))
                SolitaireRoguelikeEngine.Totem.IRON ->
                    add(EvalStep.CardTotem(card.id, "铁盾 +20", EvalMetricColor.CHIPS, addChips = 20.0))
                SolitaireRoguelikeEngine.Totem.GLASS ->
                    add(EvalStep.CardTotem(card.id, "玻璃 ×1.35", EvalMetricColor.XMULT, xMultFactor = 1.35))
                SolitaireRoguelikeEngine.Totem.ECHO ->
                    add(EvalStep.CardTotem(card.id, "回响 +${SolitaireRoguelikeEngine.formatScore(base)}", EvalMetricColor.CHIPS, addChips = base))
                SolitaireRoguelikeEngine.Totem.MAGIC ->
                    add(EvalStep.CardTotem(card.id, "魔法 +8", EvalMetricColor.CHIPS, addChips = 8.0))
                SolitaireRoguelikeEngine.Totem.CLONE ->
                    add(EvalStep.CardTotem(card.id, "分身", EvalMetricColor.GROWTH))
                SolitaireRoguelikeEngine.Totem.LUCKY ->
                    add(EvalStep.CardTotem(card.id, "幸运", EvalMetricColor.GOLD))
                null -> Unit
            }
        }
        val chainBonus = when {
            chain.size >= 8 -> chain.size * 18.0
            chain.size >= 5 -> chain.size * 12.0
            chain.size >= 3 -> chain.size * 7.0
            else -> 6.0
        }
        val heightBonus = SolitaireRoguelikeEngine.heightBonusForLength(chain.size)
        val totalChainBonus = chainBonus + heightBonus
        val label = if (heightBonus > 0.0) {
            "${chain.size}连 +${SolitaireRoguelikeEngine.formatScore(chainBonus)} · 虚线+${SolitaireRoguelikeEngine.formatScore(heightBonus)}"
        } else {
            "${chain.size}连 +${SolitaireRoguelikeEngine.formatScore(chainBonus)}"
        }
        add(EvalStep.ChainBonus(chain.last().id, chain.size, totalChainBonus, label))
    }

    val flatCards = preChains.flatten()
    val orderedTriggered = run.perks.filter { it in breakdown.triggeredPerks }
    for (perk in orderedTriggered) {
        val desc = perk.desc
        when {
            perk.category == "成长" -> {
                val growthMatch = Regex("\\+\\d+(?:\\.\\d+)?").find(desc)?.value
                val count = when (perk) {
                    SolitaireRoguelikeEngine.PerkId.ACE_COLLECTOR -> flatCards.count { it.rank == 1 }
                    SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS -> flatCards.count { it.rank == 7 }
                    SolitaireRoguelikeEngine.PerkId.TWO_GROWER -> flatCards.count { it.rank == 2 }
                    SolitaireRoguelikeEngine.PerkId.THREE_GROWER -> flatCards.count { it.rank == 3 }
                    SolitaireRoguelikeEngine.PerkId.FOUR_GROWER -> flatCards.count { it.rank == 4 }
                    SolitaireRoguelikeEngine.PerkId.FIVE_GROWER -> flatCards.count { it.rank == 5 }
                    SolitaireRoguelikeEngine.PerkId.SIX_GROWER -> flatCards.count { it.rank == 6 }
                    SolitaireRoguelikeEngine.PerkId.EIGHT_GROWER -> flatCards.count { it.rank == 8 }
                    SolitaireRoguelikeEngine.PerkId.NINE_GROWER -> flatCards.count { it.rank == 9 }
                    SolitaireRoguelikeEngine.PerkId.TEN_GROWER -> flatCards.count { it.rank == 10 }
                    SolitaireRoguelikeEngine.PerkId.FACE_GROWER -> flatCards.count { it.rank in 11..13 }
                    else -> 1
                }.coerceAtLeast(1)
                val unit = growthMatch?.removePrefix("+")?.toDoubleOrNull() ?: 0.1
                val totalGrow = unit * count
                add(
                    EvalStep.PerkTrigger(
                        perk = perk,
                        label = "永久 +${SolitaireRoguelikeEngine.formatMult(totalGrow)} 倍",
                        metric = EvalMetricColor.GROWTH
                    )
                )
            }
            perk.category == "乘区" -> {
                val factor = Regex("×\\s*(\\d+(?:\\.\\d+)?)").find(desc)?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 1.25
                add(
                    EvalStep.PerkTrigger(
                        perk = perk,
                        label = "×${SolitaireRoguelikeEngine.formatMult(factor)}",
                        metric = EvalMetricColor.XMULT,
                        xMultFactor = factor
                    )
                )
            }
            perk.category == "倍率" -> {
                val multAdd = Regex("\\+(\\d+(?:\\.\\d+)?)").find(desc)?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 0.5
                add(
                    EvalStep.PerkTrigger(
                        perk = perk,
                        label = "+${SolitaireRoguelikeEngine.formatMult(multAdd)} 倍",
                        metric = EvalMetricColor.MULT,
                        addMult = multAdd
                    )
                )
            }
            perk.category == "经济" -> {
                add(
                    EvalStep.PerkTrigger(
                        perk = perk,
                        label = "+金币",
                        metric = EvalMetricColor.GOLD
                    )
                )
            }
            else -> {
                val chipAdd = Regex("\\+(\\d+(?:\\.\\d+)?)").find(desc)?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 10.0
                add(
                    EvalStep.PerkTrigger(
                        perk = perk,
                        label = "+${SolitaireRoguelikeEngine.formatScore(chipAdd)}",
                        metric = EvalMetricColor.CHIPS,
                        addChips = chipAdd
                    )
                )
            }
        }
    }

    add(
        EvalStep.FinalMerge(
            baseChips = breakdown.baseChips,
            flatMult = breakdown.flatMult,
            xMult = breakdown.xMult,
            totalScore = breakdown.totalScore
        )
    )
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

        // Slow rising "+refund 金币" pop badge
        Text(
            text = "+${burst.refund} 金币",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF78350F),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .wrapContentWidth(unbounded = true)
                .graphicsLayer {
                    translationY = (-36f * p * density.density)
                    alpha = (1f - (p - 0.45f).coerceAtLeast(0f) / 0.55f).coerceIn(0f, 1f)
                    val pop = 0.88f + 0.30f * (1f - (p - 0.18f).coerceAtLeast(0f)).coerceIn(0f, 1f)
                    scaleX = pop
                    scaleY = pop
                }
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Color(0xFFFDE68A))
                .border(1.dp, Color(0xFFF59E0B), CircleShape)
                .padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
internal fun SolitaireLiveScoreFormulaRow(
    baseChips: Double,
    flatMult: Double,
    xMult: Double,
    chipsScale: Float,
    multScale: Float,
    xMultScale: Float,
    chipsFlash: Float,
    multFlash: Float,
    xMultFlash: Float
) {
    val baseHudTextColor = Color.White.copy(alpha = 0.88f)
    val chipsColor = androidx.compose.ui.graphics.lerp(baseHudTextColor, evalMetricFlashColor(EvalMetricColor.CHIPS), chipsFlash)
    val multColor = androidx.compose.ui.graphics.lerp(baseHudTextColor, evalMetricFlashColor(EvalMetricColor.MULT), multFlash)
    val xMultColor = androidx.compose.ui.graphics.lerp(baseHudTextColor, evalMetricFlashColor(EvalMetricColor.XMULT), xMultFlash)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text("(底分 ", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = baseHudTextColor)
        Text(
            text = SolitaireRoguelikeEngine.formatScore(baseChips),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = chipsColor,
            modifier = Modifier.graphicsLayer { scaleX = chipsScale; scaleY = chipsScale }
        )
        Text(" × 倍率 ", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = baseHudTextColor)
        Text(
            text = SolitaireRoguelikeEngine.formatMult(flatMult),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = multColor,
            modifier = Modifier.graphicsLayer { scaleX = multScale; scaleY = multScale }
        )
        Text(" ", fontSize = 10.5.sp, color = baseHudTextColor)
        Text(
            text = "×${String.format(java.util.Locale.US, "%.2f", xMult)}",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = xMultColor,
            modifier = Modifier.graphicsLayer { scaleX = xMultScale; scaleY = xMultScale }
        )
        Text(")", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = baseHudTextColor)
    }
}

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
        popAnim.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 460f))
    }
    val pillBg = evalMetricColor(metric)
    val anchoredMod = if (cardCenter != null) {
        modifier.offset {
            IntOffset(
                (cardCenter.x - 28.dp.toPx()).roundToInt(),
                (cardCenter.y - 18.dp.toPx() - (14.dp.toPx() * popAnim.value)).roundToInt()
            )
        }
    } else {
        modifier.align(fallbackAlignment)
    }
    Box(
        modifier = anchoredMod
            .graphicsLayer {
                val s = 0.70f + 0.36f * popAnim.value
                scaleX = s
                scaleY = s
            }
            .shadow(10.dp, RoundedCornerShape(9.dp))
            .clip(RoundedCornerShape(9.dp))
            .background(pillBg)
            .border(1.2.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(9.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = labelText,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            maxLines = 1,
            softWrap = false
        )
    }
}
