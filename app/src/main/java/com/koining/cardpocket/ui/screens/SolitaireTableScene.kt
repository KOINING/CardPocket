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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Shadow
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

// =========================================================================
// 3. PURE PORTRAIT GAME TABLE SCENE (5-layer solitaire(ish) layout)
// =========================================================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SolitaireTableScene(
    run: SolitaireRoguelikeEngine.RunState,
    cardBackColor: Color,
    selection: SolitaireRoguelikeEngine.Selection?,
    compactStacks: Boolean,
    fastMode: Boolean,
    lastItemCast: Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>? = null,
    perkPulseTick: Int = 0,
    lastScorePopup: Pair<String, Int>? = null,
    onToggleCompact: () -> Unit,
    onDrawCard: () -> Unit,
    onSelectWaste: () -> Unit,
    onSelectWasteIndex: (Int) -> Unit = { onSelectWaste() },
    onColumnTap: (Int, Int?) -> Unit,
    onOpenScoreDetail: () -> Unit,
    onOpenStageInfo: () -> Unit,
    onUseItem: (SolitaireRoguelikeEngine.PowerItemType) -> Unit,
    onDrawMysteryCard: () -> Unit = {},
    onUseItemAtSelection: (SolitaireRoguelikeEngine.PowerItemType, SolitaireRoguelikeEngine.Selection?) -> Unit = { _, _ -> },
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onSellPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onToggleFast: () -> Unit,
    onSubmit: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenRules: () -> Unit,
    bgmMuted: Boolean = false,
    onToggleMute: () -> Unit = {},
    onDirectMove: (SolitaireRoguelikeEngine.Selection, Int) -> Unit = { _, _ -> },
    scoreStepSequence: Pair<List<String>, Int>? = null,
    evalPlayback: EvalPlaybackSnapshot? = null,
    cardPositions: MutableMap<Int, Offset> = mutableMapOf(),
    reduceMotion: Boolean = false,
    vfxEnabled: Boolean = true,
    onReorderPerk: (Int, Int) -> Unit = { _, _ -> },
    selectedHoldIndex: Int? = null,
    onHoldSlotTap: () -> Unit = {},
    onHoldDragToCol: (Int, Int) -> Unit = { _, _ -> },
    shouldPlayDealIntro: Boolean = true,
    onDealIntroPlayed: () -> Unit = {},
    shouldPlayBossIntro: Boolean = true,
    onBossIntroPlayed: () -> Unit = {},
    rejectedColIndex: Int? = null,
    rejectedColTick: Int = 0,
    onPlaySfx: (SolitaireSfx, Float) -> Unit = { _, _ -> },
    onPlaybackFinished: () -> Unit = {}
) {
    val rejectedShakeX = remember { Animatable(0f) }
    LaunchedEffect(rejectedColTick) {
        if (rejectedColTick > 0 && rejectedColIndex != null && !reduceMotion) {
            rejectedShakeX.snapTo(0f)
            val seq = listOf(-1f, 1f, -0.7f, 0.5f, 0f)
            seq.forEach { dir ->
                rejectedShakeX.animateTo(dir * 7f, tween(34))
            }
        }
    }
    val preview = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
    val hasValidMove = remember(run) { SolitaireRoguelikeEngine.hasAnyValidMove(run) }
    val scoringCardIds = remember(run) {
        SolitaireRoguelikeEngine.extractScoringChains(run).flatten().map { it.id }.toSet()
    }
    val selectedCard = remember(run, selection) {
        when {
            selection == null -> null
            selection.fromWaste -> run.waste.lastOrNull()
            selection.colIndex in run.tableau.indices -> run.tableau[selection.colIndex].getOrNull(selection.startRow)
            else -> null
        }
    }
    val canSubmit = preview.totalScore > 0.0
    var tableauLeftPx by remember { mutableStateOf(0f) }
    var tableauWidthPx by remember { mutableStateOf(0f) }
    var wasteLeftPx by remember { mutableStateOf(0f) }
    var wasteWidthPx by remember { mutableStateOf(0f) }
    var isAnyWasteDragging by remember { mutableStateOf(false) }
    var activeDragCol by remember { mutableStateOf<Int?>(null) }
    var activeDragStartRow by remember { mutableStateOf<Int?>(null) }
    var draggingCard by remember { mutableStateOf<SolitaireRoguelikeEngine.Card?>(null) }
    var hoverDropCol by remember { mutableStateOf<Int?>(null) }
    val sharedStackDragX = remember { Animatable(0f) }
    val sharedStackDragY = remember { Animatable(0f) }
    val sharedStackDragScale = remember { Animatable(1f) }
    val itemCardBoundsInRoot = remember { mutableMapOf<Int, androidx.compose.ui.geometry.Rect>() }
    val itemCardSelectionById = remember { mutableMapOf<Int, SolitaireRoguelikeEngine.Selection>() }
    var dockTopInRootY by remember { mutableStateOf(Float.MAX_VALUE) }
    var draggingItem by remember { mutableStateOf<SolitaireRoguelikeEngine.PowerItemType?>(null) }
    var draggingItemStartInRoot by remember { mutableStateOf(Offset.Zero) }
    var draggingItemPosInRoot by remember { mutableStateOf(Offset.Zero) }
    var hoverItemTargetCardId by remember { mutableStateOf<Int?>(null) }
    var hoverReshuffleTable by remember { mutableStateOf(false) }
    var returningItem by remember { mutableStateOf<SolitaireRoguelikeEngine.PowerItemType?>(null) }
    var returningItemStart by remember { mutableStateOf(Offset.Zero) }
    var returningItemEnd by remember { mutableStateOf(Offset.Zero) }
    var returningItemStartRot by remember { mutableStateOf(0f) }
    var returningItemTick by remember { mutableStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    // --- P0: Double-safe Rolling Score Counter (supports e100+ without Float Infinity overflow) ---
    var evalHudDisplayedScore by remember(run.stage) { mutableStateOf<Double?>(null) }
    val targetDisplayScore = evalHudDisplayedScore ?: run.currentScore
    var rollFromScore by remember(run.stage) { mutableStateOf(targetDisplayScore) }
    var rollToScore by remember(run.stage) { mutableStateOf(targetDisplayScore) }
    val scoreRollProgress = remember(run.stage) { Animatable(1f) }
    val animatedScoreDouble = remember(rollFromScore, rollToScore, scoreRollProgress.value) {
        val p = scoreRollProgress.value.toDouble().coerceIn(0.0, 1.0)
        when {
            p >= 1.0 -> rollToScore
            p <= 0.0 -> rollFromScore
            rollToScore > 1e12 && rollFromScore > 1.0 -> {
                val logStart = kotlin.math.ln(rollFromScore.coerceAtLeast(1.0))
                val logEnd = kotlin.math.ln(rollToScore.coerceAtLeast(1.0))
                kotlin.math.exp(logStart + (logEnd - logStart) * p)
            }
            else -> rollFromScore + (rollToScore - rollFromScore) * p
        }
    }
    val scorePulseScale = remember { Animatable(1f) }
    LaunchedEffect(targetDisplayScore) {
        if (targetDisplayScore != rollToScore) {
            rollFromScore = animatedScoreDouble
            rollToScore = targetDisplayScore
            if (reduceMotion) {
                scoreRollProgress.snapTo(1f)
            } else {
                val dur = if (fastMode) 240 else 420
                if (targetDisplayScore > rollFromScore) {
                    launch {
                        scorePulseScale.snapTo(1.24f)
                        scorePulseScale.animateTo(1f, spring(dampingRatio = 0.54f, stiffness = 340f))
                    }
                }
                scoreRollProgress.snapTo(0f)
                scoreRollProgress.animateTo(1f, tween(durationMillis = dur))
            }
        }
    }
    val perkPulseScale = remember { Animatable(1f) }
    LaunchedEffect(perkPulseTick) {
        if (perkPulseTick > 0) {
            perkPulseScale.snapTo(1.22f)
            perkPulseScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 340f))
        }
    }

    // --- Track card locations & face-down cards so moves fly in, deals cascade, and reveals 3D-flip ---
    val prevCardColMap = remember(run.stage) { mutableMapOf<Int, Int>() }
    val prevWasteIds = remember(run.stage) { mutableSetOf<Int>() }
    val prevHoldIds = remember(run.stage) { mutableSetOf<Int>() }
    val prevFaceDownIds = remember(run.stage) { mutableSetOf<Int>() }
    val prevHandsLeftRef = remember(run.stage) { intArrayOf(run.handsLeft) }
    val flyingCountByCol = remember(run.stage) { mutableStateMapOf<Int, Int>() }
    // moveStartOffsetByCard: cardId -> (deltaColHintOrStaggerIdx, sourceKind: 0=col, 1=waste, 2=hold, 3=dealIn)
    val moveStartOffsetByCard = remember(run.tableau) {
        val isFreshBoard = prevCardColMap.isEmpty() || prevHandsLeftRef[0] != run.handsLeft
        prevHandsLeftRef[0] = run.handsLeft
        val offsets = mutableMapOf<Int, Pair<Int, Int>>()
        if (!reduceMotion) {
            if (isFreshBoard) {
                var dealSeq = 0
                run.tableau.forEachIndexed { _, col ->
                    col.forEach { card ->
                        offsets[card.id] = dealSeq to 3
                        dealSeq += 1
                    }
                }
            } else {
                run.tableau.forEachIndexed { colIdx, col ->
                    col.forEach { card ->
                        val oldCol = prevCardColMap[card.id]
                        when {
                            oldCol != null && oldCol != colIdx -> offsets[card.id] = (oldCol - colIdx) to 0
                            oldCol == null && card.id in prevWasteIds -> offsets[card.id] = 0 to 1
                            oldCol == null && card.id in prevHoldIds -> offsets[card.id] = 0 to 2
                        }
                    }
                }
            }
        }
        prevCardColMap.clear()
        run.tableau.forEachIndexed { colIdx, col ->
            col.forEach { card -> prevCardColMap[card.id] = colIdx }
        }
        prevWasteIds.clear()
        run.waste.forEach { prevWasteIds.add(it.id) }
        prevHoldIds.clear()
        run.holdCards.forEach { prevHoldIds.add(it.id) }
        offsets
    }
    LaunchedEffect(run.handsLeft, run.stage) {
        activeDragCol = null
        activeDragStartRow = null
        hoverDropCol = null
        draggingCard = null
        sharedStackDragX.snapTo(0f)
        sharedStackDragY.snapTo(0f)
        sharedStackDragScale.snapTo(1f)
        flyingCountByCol.clear()
    }
    val newlyFlippedIds = remember(run.tableau) {
        val flipped = mutableSetOf<Int>()
        val currentFaceDown = mutableSetOf<Int>()
        run.tableau.forEach { col ->
            col.forEach { card ->
                if (!card.faceUp) {
                    currentFaceDown.add(card.id)
                } else if (card.id in prevFaceDownIds) {
                    flipped.add(card.id)
                }
            }
        }
        prevFaceDownIds.clear()
        prevFaceDownIds.addAll(currentFaceDown)
        flipped
    }

    // --- Balatro-style Drag-to-Sell Perk State ---
    var tableOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var globalDragPosInRoot by remember { mutableStateOf<Offset?>(null) }
    var quickTooltipPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var lastQuickTooltipPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var quickTooltipAnchor by remember { mutableStateOf(Offset.Zero) }
    var quickTooltipAnchorSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    val quickTipAnim = remember { Animatable(0f) }
    LaunchedEffect(quickTooltipPerk) {
        if (quickTooltipPerk != null) {
            lastQuickTooltipPerk = quickTooltipPerk
            quickTipAnim.snapTo(0f)
            quickTipAnim.animateTo(1f, solitaireTooltipEnterSpec())
        } else if (lastQuickTooltipPerk != null) {
            quickTipAnim.animateTo(0f, solitaireTooltipExitSpec())
            lastQuickTooltipPerk = null
        }
    }
    var draggedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var draggedPerkIndex by remember { mutableStateOf<Int?>(null) }
    var dragCardStartInTable by remember { mutableStateOf(Offset.Zero) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }
    var rawDragTilt by remember { mutableStateOf(0f) }
    var wasOverSellZone by remember { mutableStateOf(false) }
    val sellThresholdPx = with(density) { 46.dp.toPx() }
    val isOverSellZone = draggedPerk != null && dragDelta.y < -sellThresholdPx

    LaunchedEffect(isOverSellZone) {
        if (isOverSellZone && !wasOverSellZone) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        wasOverSellZone = isOverSellZone
    }

    val smoothDragTilt by animateFloatAsState(
        targetValue = if (draggedPerk != null && !reduceMotion) rawDragTilt else 0f,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.55f, stiffness = 360f),
        label = "perk_drag_tilt"
    )
    val smoothDragScale by animateFloatAsState(
        targetValue = when {
            draggedPerk == null || reduceMotion -> 1f
            isOverSellZone -> 1.08f
            else -> 1.18f
        },
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "perk_drag_scale"
    )

    // Sell disappear burst state (shrink + spin + gold sparks + rising +refund pill)
    var sellBurst by remember { mutableStateOf<SolitaireSellBurstData?>(null) }
    var sellBurstTick by remember { mutableStateOf(0) }

    // Cancelled perk drag return flight state
    var dragCardSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var returningPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var returningPerkIndex by remember { mutableStateOf<Int?>(null) }
    var returnStart by remember { mutableStateOf(Offset.Zero) }
    var returnEnd by remember { mutableStateOf(Offset.Zero) }
    var returnStartScale by remember { mutableStateOf(1f) }
    var returnStartRot by remember { mutableStateOf(0f) }
    var returnEndRot by remember { mutableStateOf(0f) }
    var returnCardSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var returnTick by remember { mutableStateOf(0) }

    // Floating score popup progress when submitting a hand
    val scorePopupProgress = remember { Animatable(1f) }
    var activeScorePopupText by remember { mutableStateOf<String?>(null) }
    var activeEvalPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var activeEvalPerkLabel by remember { mutableStateOf<String?>(null) }
    var activeEvalPerkMetric by remember { mutableStateOf(EvalMetricColor.CHIPS) }
    var activeEvalCardId by remember { mutableStateOf<Int?>(null) }
    var activeEvalCardLabel by remember { mutableStateOf<String?>(null) }
    var activeEvalCardMetric by remember { mutableStateOf(EvalMetricColor.CHIPS) }
    var isEvalRunning by remember { mutableStateOf(false) }
    var isEvalFastHeld by remember { mutableStateOf(false) }
    val isPlaybackActive = isEvalRunning || activeEvalPerk != null || activeEvalCardId != null || activeScorePopupText != null

    // Live rolling HUD values & per-metric punch/flash animatables (solitaire(ish) 2-part Base x Bonus)
    var hudChipsValue by remember { mutableStateOf(0.0) }
    var hudBonusValue by remember { mutableStateOf(1.0) }
    var evalStackTag by remember { mutableStateOf<String?>(null) }
    var evalIsSummary by remember { mutableStateOf(false) }
    val chipsPunch = remember { Animatable(1f) }
    val multPunch = remember { Animatable(1f) }
    val chipsFlash = remember { Animatable(0f) }
    val multFlash = remember { Animatable(0f) }
    val superFlash = remember { Animatable(0f) }
    val mergeScoreFlash = remember { Animatable(0f) }
    val screenShakeX = remember { Animatable(0f) }
    val screenShakeY = remember { Animatable(0f) }
    val perkCentersInTable = remember { mutableMapOf<SolitaireRoguelikeEngine.PerkId, Offset>() }
    var formulaTargetInTable by remember { mutableStateOf(Offset.Zero) }
    val flyingOrbs = remember { mutableStateListOf<SolitaireFlyingOrb>() }
    var flyingOrbSeq by remember { mutableStateOf(0) }
    var clearSparkTick by remember { mutableStateOf(0) }
    var totemRipple by remember { mutableStateOf<SolitaireTotemRipple?>(null) }
    var prevRankBonusChips by remember { mutableStateOf(run.rankBonusChips) }
    var forgedResonanceRank by remember { mutableStateOf<Int?>(null) }
    val forgeSheenProgress = remember { Animatable(1f) }
    LaunchedEffect(run.rankBonusChips, vfxEnabled, reduceMotion) {
        val increasedRank = run.rankBonusChips.entries.firstOrNull { (rk, bonus) ->
            bonus > (prevRankBonusChips[rk] ?: 0)
        }?.key
        prevRankBonusChips = run.rankBonusChips
        if (increasedRank != null && vfxEnabled && !reduceMotion) {
            forgedResonanceRank = increasedRank
            forgeSheenProgress.snapTo(0f)
            forgeSheenProgress.animateTo(1f, tween(if (fastMode) 320 else 560, easing = FastOutSlowInEasing))
            forgedResonanceRank = null
        }
    }
    var prevReshuffleCount by remember(run.stage) { mutableIntStateOf(run.reshufflesUsedThisStage) }
    var prevReshuffleCastTick by remember { mutableIntStateOf(lastItemCast?.third ?: -1) }
    var reshuffleArcTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(run.reshufflesUsedThisStage, lastItemCast?.third) {
        val castTick = lastItemCast?.third ?: -1
        if (run.reshufflesUsedThisStage > prevReshuffleCount) {
            reshuffleArcTick++
        } else if (castTick != prevReshuffleCastTick && lastItemCast?.first == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
            reshuffleArcTick++
        }
        prevReshuffleCount = run.reshufflesUsedThisStage
        prevReshuffleCastTick = castTick
    }
    val stageDealProgress = remember(run.runSeedCode, run.stage) { Animatable(if (reduceMotion || !shouldPlayDealIntro) 1f else 0f) }
    LaunchedEffect(run.runSeedCode, run.stage, reduceMotion) {
        if (reduceMotion || !shouldPlayDealIntro) {
            stageDealProgress.snapTo(1f)
        } else {
            stageDealProgress.snapTo(0f)
            onDealIntroPlayed()
            stageDealProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(if (fastMode) 220 else 420, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(run.stage) {
        itemCardBoundsInRoot.clear()
        itemCardSelectionById.clear()
    }
    LaunchedEffect(run.handsLeft, run.tableau, run.waste, run.holdCards) {
        val liveIds = HashSet<Int>(64).apply {
            run.tableau.forEach { col -> col.forEach { add(it.id) } }
            run.waste.forEach { add(it.id) }
            run.holdCards.forEach { add(it.id) }
        }
        itemCardBoundsInRoot.keys.retainAll(liveIds)
        itemCardSelectionById.keys.retainAll(liveIds)
    }
    var skippedEvalTick by remember { mutableStateOf(-1) }
    SolitaireTotemRippleWatcher(
        lastItemCast = lastItemCast,
        itemCardBoundsInRoot = itemCardBoundsInRoot,
        tableOriginInRoot = tableOriginInRoot,
        reduceMotion = reduceMotion,
        vfxEnabled = vfxEnabled,
        onRipple = { totemRipple = it }
    )

    var playbackWasActive by remember { mutableStateOf(false) }
    LaunchedEffect(isPlaybackActive) {
        if (isPlaybackActive) {
            playbackWasActive = true
        } else if (playbackWasActive) {
            playbackWasActive = false
            onPlaybackFinished()
        }
    }
    val evalPerkBounce = remember { Animatable(1f) }
    SolitaireTableEvalController(
        evalPlayback = evalPlayback,
        run = run,
        fastMode = fastMode,
        reduceMotion = reduceMotion,
        vfxEnabled = vfxEnabled,
        isEvalFastHeld = isEvalFastHeld,
        skippedEvalTick = skippedEvalTick,
        perkCentersInTable = perkCentersInTable,
        formulaTargetInTable = formulaTargetInTable,
        onPlaySfx = onPlaySfx,
        onSetHudChips = { hudChipsValue = it },
        onSetHudBonus = { hudBonusValue = it },
        onSetEvalStackTag = { evalStackTag = it },
        onSetEvalIsSummary = { evalIsSummary = it },
        onSetHudDisplayedScore = { evalHudDisplayedScore = it },
        chipsPunch = chipsPunch,
        multPunch = multPunch,
        chipsFlash = chipsFlash,
        multFlash = multFlash,
        superFlash = superFlash,
        mergeScoreFlash = mergeScoreFlash,
        evalPerkBounce = evalPerkBounce,
        scorePopupProgress = scorePopupProgress,
        screenShakeX = screenShakeX,
        screenShakeY = screenShakeY,
        onSetEvalRunning = { isEvalRunning = it },
        onSetActiveCard = { cid, lbl, m ->
            activeEvalCardId = cid
            activeEvalCardLabel = lbl
            activeEvalCardMetric = m
        },
        onSetActivePerk = { p, lbl, m ->
            activeEvalPerk = p
            activeEvalPerkLabel = lbl
            activeEvalPerkMetric = m
        },
        onSetScorePopup = { activeScorePopupText = it },
        onClearFastHeld = { isEvalFastHeld = false },
        onLaunchOrb = { start, metric, color ->
            flyingOrbSeq += 1
            val dxDp = when (metric) {
                EvalMetricColor.CHIPS -> (-36).dp
                EvalMetricColor.MULT, EvalMetricColor.GROWTH -> 0.dp
                EvalMetricColor.XMULT -> 38.dp
                EvalMetricColor.GOLD -> 48.dp
            }
            val endOff = formulaTargetInTable + Offset(with(density) { dxDp.toPx() }, 0f)
            flyingOrbs.add(SolitaireFlyingOrb(flyingOrbSeq, start, endOff, color))
            if (flyingOrbs.size > 10) flyingOrbs.removeAt(0)
        },
        onTriggerClearSparks = { clearSparkTick += 1 }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = screenShakeX.value
                translationY = screenShakeY.value
            }
            .onGloballyPositioned { tableOriginInRoot = it.positionInRoot() }
            .pointerInput(isPlaybackActive) {
                if (!isPlaybackActive) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        isEvalFastHeld = event.changes.any { it.pressed }
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
        // --- Layer 1: Top Score Bar (Formula + Huge Score | Target + Stage) + Compact Progress Strip ---
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SolitaireTableTopScoreBar(
                run = run,
                preview = preview,
                hasValidMove = hasValidMove,
                isEvalRunning = isEvalRunning,
                hudChipsValue = hudChipsValue,
                hudBonusValue = hudBonusValue,
                evalStackTag = evalStackTag,
                evalIsSummary = evalIsSummary,
                animatedScore = animatedScoreDouble,
                scorePulseScale = scorePulseScale.value,
                mergeScoreFlash = mergeScoreFlash.value,
                chipsScale = chipsPunch.value,
                bonusScale = multPunch.value,
                chipsFlash = chipsFlash.value,
                bonusFlash = multFlash.value,
                superFlash = superFlash.value,
                tableOriginInRoot = tableOriginInRoot,
                onFormulaTargetPositioned = { formulaTargetInTable = it },
                onOpenScoreDetail = onOpenScoreDetail,
                onOpenStageInfo = onOpenStageInfo
            )

            SolitaireTargetProgressStrip(
                currentScore = animatedScoreDouble,
                previewScore = if (isEvalRunning) 0.0 else preview.totalScore,
                targetScore = run.targetScore,
                reduceMotion = reduceMotion,
                vfxEnabled = vfxEnabled
            )
        }

        // --- Layer 2: Draw Pile (ref 5) + Waste + Overlapping Perk Fan (ref 4) + Compact Toggle ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .zIndex(if (isAnyWasteDragging) 25f else 6f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SolitaireTableDrawPileSlot(
                run = run,
                cardBackColor = cardBackColor,
                fastMode = fastMode,
                reduceMotion = reduceMotion,
                onDrawCard = onDrawCard
            )

            SolitaireTableWasteSlot(
                run = run,
                selection = selection,
                isPlaybackActive = isPlaybackActive,
                fastMode = fastMode,
                reduceMotion = reduceMotion,
                lastItemCast = lastItemCast,
                hoverItemTargetCardId = hoverItemTargetCardId,
                hoverReshuffleTable = hoverReshuffleTable,
                globalDragPosInRoot = globalDragPosInRoot,
                draggingItem = draggingItem,
                draggingItemPosInRoot = draggingItemPosInRoot,
                tableauLeftPx = tableauLeftPx,
                tableauWidthPx = tableauWidthPx,
                tableOriginInRoot = tableOriginInRoot,
                forgedResonanceRank = forgedResonanceRank,
                forgeSheenProgress = forgeSheenProgress.value,
                itemCardBoundsInRoot = itemCardBoundsInRoot,
                itemCardSelectionById = itemCardSelectionById,
                onWasteAnchor = { lx, wx ->
                    wasteLeftPx = lx
                    wasteWidthPx = wx
                },
                onDraggingState = { isDrag, card ->
                    isAnyWasteDragging = isDrag
                    draggingCard = card
                },
                onGlobalDragPos = { globalDragPosInRoot = it },
                onHoverDropCol = { hoverDropCol = it },
                onDirectMove = onDirectMove,
                onSelectWasteIndex = onSelectWasteIndex
            )

            SolitaireTablePerkFan(
                run = run,
                preview = preview,
                tableOriginInRoot = tableOriginInRoot,
                sellThresholdPx = sellThresholdPx,
                draggedPerk = draggedPerk,
                draggedPerkIndex = draggedPerkIndex,
                dragDelta = dragDelta,
                dragCardStartInTable = dragCardStartInTable,
                dragCardSize = dragCardSize,
                smoothDragScale = smoothDragScale,
                smoothDragTilt = smoothDragTilt,
                returningPerk = returningPerk,
                returningPerkIndex = returningPerkIndex,
                activeEvalPerk = activeEvalPerk,
                activeEvalPerkLabel = activeEvalPerkLabel,
                activeEvalPerkMetric = activeEvalPerkMetric,
                evalPerkBounce = evalPerkBounce.value,
                perkPulseScale = perkPulseScale.value,
                isPlaybackActive = isPlaybackActive,
                reduceMotion = reduceMotion,
                perkCentersInTable = perkCentersInTable,
                onStartDrag = { perk, idx, origin, size ->
                    dragCardStartInTable = origin
                    dragCardSize = size
                    dragDelta = Offset.Zero
                    rawDragTilt = 0f
                    draggedPerk = perk
                    draggedPerkIndex = idx
                },
                onDragMove = { delta, rootPos, tilt ->
                    dragDelta = delta
                    globalDragPosInRoot = rootPos
                    rawDragTilt = tilt
                },
                onDragClear = {
                    globalDragPosInRoot = null
                    draggedPerk = null
                    draggedPerkIndex = null
                    rawDragTilt = 0f
                    dragDelta = Offset.Zero
                },
                onSellBurst = { perk, releasePos, refund ->
                    sellBurst = SolitaireSellBurstData(perk, releasePos, refund)
                    sellBurstTick++
                    onSellPerk(perk)
                },
                onReorderPerk = onReorderPerk,
                onReturnFlight = { perk, fromIdx, startPos, endPos, startScale, startRot, endRot, size ->
                    returnStart = startPos
                    returnEnd = endPos
                    returnStartScale = startScale
                    returnStartRot = startRot
                    returnEndRot = endRot
                    returnCardSize = size
                    returningPerk = perk
                    returningPerkIndex = fromIdx
                    returnTick++
                },
                onInspectPerk = { perk ->
                    quickTooltipPerk = null
                    onInspectPerk(perk)
                },
                onQuickTooltip = { perk, origin, size ->
                    quickTooltipAnchor = origin
                    quickTooltipAnchorSize = size
                    quickTooltipPerk = perk
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .zIndex(8f)
            )

            SolitaireTopHoldCells(
                run = run,
                selection = selection,
                selectedHoldIndex = selectedHoldIndex,
                cardBackColor = cardBackColor,
                fastMode = fastMode,
                isPlaybackActive = isPlaybackActive,
                globalDragPosInRoot = globalDragPosInRoot,
                draggingItem = draggingItem,
                draggingItemPosInRoot = draggingItemPosInRoot,
                tableauLeftPx = tableauLeftPx,
                tableauWidthPx = tableauWidthPx,
                tableOriginInRoot = tableOriginInRoot,
                onHoldSlotTap = onHoldSlotTap,
                onDraggingCard = { draggingCard = it },
                onGlobalDragPos = { globalDragPosInRoot = it },
                onHoverDropCol = { hoverDropCol = it },
                onHoldDragToCol = onHoldDragToCol
            )
        }

        SolitaireTableTableauArea(
            run = run,
            preview = preview,
            selection = selection,
            selectedCard = selectedCard,
            scoringCardIds = scoringCardIds,
            moveStartOffsetByCard = moveStartOffsetByCard,
            newlyFlippedIds = newlyFlippedIds,
            flyingCountByCol = flyingCountByCol,
            compactStacks = compactStacks,
            fastMode = fastMode,
            reduceMotion = reduceMotion,
            vfxEnabled = vfxEnabled,
            isPlaybackActive = isPlaybackActive,
            stageDealProgress = stageDealProgress.value,
            rejectedColIndex = rejectedColIndex,
            rejectedShakeX = rejectedShakeX.value,
            lastItemCast = lastItemCast,
            forgedResonanceRank = forgedResonanceRank,
            forgeSheenProgress = forgeSheenProgress.value,
            activeDragCol = activeDragCol,
            activeDragStartRow = activeDragStartRow,
            draggingCard = draggingCard,
            hoverDropCol = hoverDropCol,
            sharedStackDragX = sharedStackDragX,
            sharedStackDragY = sharedStackDragY,
            sharedStackDragScale = sharedStackDragScale,
            cardBackColor = cardBackColor,
            eyeTargetInRoot = globalDragPosInRoot ?: draggingItemPosInRoot.takeIf { draggingItem != null },
            hoverItemTargetCardId = hoverItemTargetCardId,
            tableOriginInRoot = tableOriginInRoot,
            cardPositions = cardPositions,
            itemCardBoundsInRoot = itemCardBoundsInRoot,
            itemCardSelectionById = itemCardSelectionById,
            onTableauBounds = { leftPx, widthPx ->
                tableauLeftPx = leftPx
                tableauWidthPx = widthPx
            },
            onStartStackDrag = { colIdx, rowIdx, dragged ->
                activeDragCol = colIdx
                activeDragStartRow = rowIdx
                draggingCard = dragged
            },
            onGlobalDragPos = { globalDragPosInRoot = it },
            onHoverDropCol = { hoverDropCol = it },
            onClearDrag = {
                globalDragPosInRoot = null
                hoverDropCol = null
                draggingCard = null
            },
            onClearActiveStack = { colIdx, rowIdx ->
                if (activeDragCol == colIdx && activeDragStartRow == rowIdx) {
                    activeDragCol = null
                    activeDragStartRow = null
                }
            },
            onClearActiveStackImmediate = {
                activeDragCol = null
                activeDragStartRow = null
            },
            onDirectMove = onDirectMove,
            onColumnTap = onColumnTap,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        SolitaireTableBottomDock(
            run = run,
            isPlaybackActive = isPlaybackActive,
            fastMode = fastMode,
            reduceMotion = reduceMotion,
            dockTopInRootY = dockTopInRootY,
            draggingItem = draggingItem,
            returningItem = returningItem,
            hoverItemTargetCardId = hoverItemTargetCardId,
            hoverReshuffleTable = hoverReshuffleTable,
            itemCardBoundsInRoot = itemCardBoundsInRoot,
            itemCardSelectionById = itemCardSelectionById,
            onDockTopMeasured = { dockTopInRootY = it },
            onDrawMysteryCard = onDrawMysteryCard,
            onUseItem = onUseItem,
            onUseItemAtSelection = onUseItemAtSelection,
            onDragStart = { item, startCenter ->
                draggingItem = item
                draggingItemStartInRoot = startCenter
                draggingItemPosInRoot = startCenter
                hoverItemTargetCardId = null
                hoverReshuffleTable = false
            },
            onDragMove = { curCenter, hitId, reshuffleHover ->
                draggingItemPosInRoot = curCenter
                hoverItemTargetCardId = hitId
                hoverReshuffleTable = reshuffleHover
            },
            onDragReset = {
                draggingItem = null
                hoverItemTargetCardId = null
                hoverReshuffleTable = false
            },
            onReturnItem = { item, startCenter, endCenter ->
                returningItem = item
                returningItemStart = endCenter
                returningItemEnd = startCenter
                returningItemStartRot = ((endCenter.x - startCenter.x) * 0.04f).coerceIn(-12f, 12f)
                returningItemTick++
            }
        )

        SolitaireTableBottomBar(
            coins = run.coins,
            handsLeft = run.handsLeft,
            canSubmit = canSubmit,
            previewTotalScore = preview.totalScore,
            willClearStage = canSubmit && !isEvalRunning && (run.currentScore + preview.totalScore >= run.targetScore),
            hasActiveChallenges = run.activeChallenges.isNotEmpty(),
            onOpenMenu = onOpenMenu,
            onOpenRules = onOpenRules,
            onSubmit = onSubmit
        )
    }

        SolitaireTableDeadlockToast(
            hasValidMove = hasValidMove,
            canSubmit = canSubmit,
            reduceMotion = reduceMotion,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 142.dp, start = 20.dp, end = 20.dp)
                .zIndex(38f)
        )

        // Boss entrance is rendered exclusively by KingBossEntranceBanner below.

        lastQuickTooltipPerk?.let { tipPerk ->
            SolitaireTableQuickPerkTooltipOverlay(
                tipPerk = tipPerk,
                visible = quickTooltipPerk != null,
                tipProgress = quickTipAnim.value,
                anchor = quickTooltipAnchor,
                anchorSize = quickTooltipAnchorSize,
                onDismiss = { quickTooltipPerk = null }
            )
        }

        SolitairePerkDragOverlays(
            draggedPerk = draggedPerk,
            isOverSellZone = isOverSellZone,
            dragCardStartInTable = dragCardStartInTable,
            dragDelta = dragDelta,
            dragCardSize = dragCardSize,
            smoothDragScale = smoothDragScale,
            smoothDragTilt = smoothDragTilt
        )

        // --- Overlay 3: Slow Balatro Card-Shatter Sell Animation ---
        sellBurst?.let { burst ->
            SolitaireSellBurstOverlay(
                burst = burst,
                tick = sellBurstTick,
                fastMode = fastMode,
                reduceMotion = reduceMotion,
                onFinished = { sellBurst = null },
                modifier = Modifier.zIndex(35f)
            )
        }

        SolitaireReturningPerkOverlay(
            returningPerk = returningPerk,
            returnTick = returnTick,
            returnStart = returnStart,
            returnEnd = returnEnd,
            returnStartScale = returnStartScale,
            returnStartRot = returnStartRot,
            returnEndRot = returnEndRot,
            returnCardSize = returnCardSize,
            fastMode = fastMode,
            onFinished = { returningPerk = null; returningPerkIndex = null }
        )

        SolitaireTableFeedbackOverlays(
            activeScorePopupText = activeScorePopupText,
            scorePopupProgress = scorePopupProgress.value,
            activeEvalCardId = activeEvalCardId,
            activeEvalCardLabel = activeEvalCardLabel,
            activeEvalCardMetric = activeEvalCardMetric,
            evalPlayback = evalPlayback,
            isPlaybackActive = isPlaybackActive,
            isEvalFastHeld = isEvalFastHeld,
            reduceMotion = reduceMotion,
            onSkipPlayback = {
                evalHudDisplayedScore = null
                evalPlayback?.tick?.let { skippedEvalTick = it }
                isEvalRunning = false
                activeEvalCardId = null
                activeEvalCardLabel = null
                activeEvalPerk = null
                activeEvalPerkLabel = null
                activeScorePopupText = null
                isEvalFastHeld = false
                playbackWasActive = false
                onPlaybackFinished()
            }
        )

        val stageBoss = run.kingChallenge
        val needBossIntro = remember(run.runSeedCode, run.stage) { shouldPlayBossIntro }
        var bossBannerFinished by remember(run.runSeedCode, run.stage) { mutableStateOf(!needBossIntro || stageBoss == null) }

        SolitaireBossRuleIntroOverlay(
            stage = run.stage,
            runSeedCode = run.runSeedCode,
            kingChallenge = run.kingChallenge ?: run.extraKingChallenges.firstOrNull(),
            lockedColumnIndex = run.lockedColumnIndex,
            fastMode = fastMode,
            reduceMotion = reduceMotion,
            vfxEnabled = vfxEnabled,
            shouldPlayIntro = needBossIntro && bossBannerFinished,
            onIntroPlayed = onBossIntroPlayed,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(44f)
        )

        SolitaireReshuffleArcOverlay(
            reshuffleTick = reshuffleArcTick,
            cardBackColor = cardBackColor,
            fastMode = fastMode,
            reduceMotion = reduceMotion,
            vfxEnabled = vfxEnabled,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(43f)
        )
        SolitaireTableVfxOverlays(
            flyingOrbs = flyingOrbs,
            totemRipple = totemRipple,
            clearSparkTick = clearSparkTick,
            fastMode = fastMode,
            reduceMotion = reduceMotion,
            vfxEnabled = vfxEnabled,
            isEvalFastHeld = isEvalFastHeld,
            onOrbFinished = { id -> flyingOrbs.removeAll { it.id == id } },
            onRippleFinished = { tick -> if (totemRipple?.tick == tick) totemRipple = null }
        )

        // --- Overlay 8: King Boss Entrance Banner (plays once per boss stage, before board shockwave) ---
        if (stageBoss != null && needBossIntro) {
            KingBossEntranceBanner(
                stage = run.stage,
                stageBoss = stageBoss,
                targetScore = run.targetScore,
                extraChallenges = run.extraKingChallenges,
                fastMode = fastMode,
                reduceMotion = reduceMotion,
                shouldPlayIntro = true,
                onFinished = {
                    bossBannerFinished = true
                    if (!vfxEnabled || reduceMotion) {
                        onBossIntroPlayed()
                    }
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(48f)
            )
        }

        // --- Overlay 9: Dragged Consumable Item & Return Flight ---
        ConsumableItemDragOverlay(
            draggingItem = draggingItem,
            draggingStartInRoot = draggingItemStartInRoot,
            draggingPosInRoot = draggingItemPosInRoot,
            tableOriginInRoot = tableOriginInRoot,
            hasTargetHit = hoverItemTargetCardId != null || hoverReshuffleTable,
            returningItem = returningItem,
            returningStart = returningItemStart,
            returningEnd = returningItemEnd,
            returningStartRot = returningItemStartRot,
            returningTick = returningItemTick,
            fastMode = fastMode,
            reduceMotion = reduceMotion,
            onReturnFinished = { returningItem = null }
        )
    }
}


private fun bossChallengesGlyph(challenges: List<SolitaireRoguelikeEngine.KingChallenge>): String? =
    challenges.takeIf { it.isNotEmpty() }?.joinToString("·") { ch ->
        when (ch) {
            SolitaireRoguelikeEngine.KingChallenge.ASCENDING_ORDER -> "▲升序"
            SolitaireRoguelikeEngine.KingChallenge.SAME_COLOR_OATH -> "●同色"
            SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT -> "红减半"
            SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT -> "黑减半"
            SolitaireRoguelikeEngine.KingChallenge.SHORT_CHAIN_TAX -> "4连起"
            SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN -> "锁1列"
            SolitaireRoguelikeEngine.KingChallenge.SHADOW_TABLE -> "暗影"
            SolitaireRoguelikeEngine.KingChallenge.HIGH_ULTIMATUM -> "高标"
            SolitaireRoguelikeEngine.KingChallenge.NO_TENS -> "禁10"
            SolitaireRoguelikeEngine.KingChallenge.MISER_TAX -> "吝啬"
            SolitaireRoguelikeEngine.KingChallenge.BAN_ACES -> "禁A"
            SolitaireRoguelikeEngine.KingChallenge.SEALED_PERK -> "封印"
        }
    }

@Composable
private fun SolitaireTableTopScoreBar(
    run: SolitaireRoguelikeEngine.RunState,
    preview: SolitaireRoguelikeEngine.ScoreBreakdown,
    hasValidMove: Boolean,
    isEvalRunning: Boolean,
    hudChipsValue: Double,
    hudBonusValue: Double,
    evalStackTag: String?,
    evalIsSummary: Boolean,
    animatedScore: Double,
    scorePulseScale: Float,
    mergeScoreFlash: Float,
    chipsScale: Float,
    bonusScale: Float,
    chipsFlash: Float,
    bonusFlash: Float,
    superFlash: Float,
    tableOriginInRoot: Offset,
    onFormulaTargetPositioned: (Offset) -> Unit,
    onOpenScoreDetail: () -> Unit,
    onOpenStageInfo: () -> Unit
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot() - tableOriginInRoot
                    onFormulaTargetPositioned(
                        Offset(
                            pos.x + coords.size.width * 0.5f,
                            pos.y + with(density) { 10.dp.toPx() }
                        )
                    )
                }
                .solitairePressable(scaleDown = 0.96f, onClick = onOpenScoreDetail)
                .padding(vertical = 1.dp, horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            val tierBaseColor = scoreTierColor(animatedScore)
            val bigScoreColor = androidx.compose.ui.graphics.lerp(tierBaseColor, SolitaireGlowYellow, mergeScoreFlash)
            SolitaireLiveScoreFormulaRow(
                baseChips = if (isEvalRunning) hudChipsValue else preview.baseChips,
                bonusMult = if (isEvalRunning) hudBonusValue else preview.bonusMult,
                chipsScale = chipsScale,
                bonusScale = bonusScale,
                chipsFlash = chipsFlash,
                bonusFlash = bonusFlash,
                superFlash = superFlash,
                stackTag = if (isEvalRunning) evalStackTag else if (preview.chainCount > 1) "${preview.chainCount}叠" else null,
                bonusLabel = if (isEvalRunning) {
                    if (evalIsSummary) "均倍" else "倍率"
                } else {
                    if (preview.chainCount > 1) "均倍" else "倍率"
                }
            )
            Text(
                text = SolitaireRoguelikeEngine.formatScore(animatedScore),
                fontSize = 34.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Black,
                color = bigScoreColor,
                letterSpacing = (-0.5).sp,
                fontFamily = FontFamily.SansSerif,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                modifier = Modifier.graphicsLayer {
                    scaleX = scorePulseScale
                    scaleY = scorePulseScale
                }
            )
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SolitaireStageOrBossBadge(
                run = run,
                hasValidMove = hasValidMove,
                previewTotalScore = preview.totalScore,
                maxChainLength = preview.maxChainLength,
                onOpenStageInfo = onOpenStageInfo
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_solitaire_target),
                    contentDescription = "目标分",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = SolitaireRoguelikeEngine.formatScore(run.targetScore),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}


@Composable
private fun SolitaireTopDeckDropCells(
    run: SolitaireRoguelikeEngine.RunState,
    selection: SolitaireRoguelikeEngine.Selection?,
    isPlaybackActive: Boolean,
    fastMode: Boolean,
    reduceMotion: Boolean,
    hoverItemTargetCardId: Int?,
    hoverReshuffleTable: Boolean,
    globalDragPosInRoot: Offset?,
    draggingItem: SolitaireRoguelikeEngine.PowerItemType?,
    draggingItemPosInRoot: Offset,
    tableauLeftPx: Float,
    tableauWidthPx: Float,
    tableOriginInRoot: Offset,
    wasteSlideX: Animatable<Float, *>,
    wasteCastY: Animatable<Float, *>,
    wasteFlipY: Animatable<Float, *>,
    wastePopAnim: Animatable<Float, *>,
    forgedResonanceRank: Int?,
    forgeSheenProgress: Float,
    itemCardBoundsInRoot: MutableMap<Int, androidx.compose.ui.geometry.Rect>,
    itemCardSelectionById: MutableMap<Int, SolitaireRoguelikeEngine.Selection>,
    onWasteAnchor: (Float, Float) -> Unit,
    onDraggingState: (Boolean, SolitaireRoguelikeEngine.Card?) -> Unit,
    onGlobalDragPos: (Offset?) -> Unit,
    onHoverDropCol: (Int?) -> Unit,
    onDirectMove: (SolitaireRoguelikeEngine.Selection, Int) -> Unit,
    onSelectWasteIndex: (Int) -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val dropSlotCount = run.maxDropCells.coerceIn(1, 3)
    val dropSlotWidth = when (dropSlotCount) {
        1 -> 48.dp
        2 -> 42.dp
        else -> 37.dp
    }
    val visibleDropIndices = SolitaireRoguelikeEngine.visibleDeckDropIndices(run)
    for (slotIdx in 0 until dropSlotCount) {
        val wIdx = visibleDropIndices.getOrNull(slotIdx)
        val dropCard = wIdx?.let { run.waste.getOrNull(it) }
        val isNewestDrop = wIdx != null && wIdx == visibleDropIndices.lastOrNull()
        val isSlotSelected = selection?.fromWaste == true && (
            (selection.wasteIndex >= 0 && selection.wasteIndex == wIdx) ||
            (selection.wasteIndex < 0 && isNewestDrop)
        )
        var slotLeftPx by remember(slotIdx) { mutableStateOf(0f) }
        var slotWidthPx by remember(slotIdx) { mutableStateOf(0f) }
        Box(
            modifier = Modifier
                .width(dropSlotWidth)
                .fillMaxHeight()
                .padding(top = 8.dp)
                .zIndex(if (isSlotSelected) 22f else 18f)
                .onGloballyPositioned { coords ->
                    slotLeftPx = coords.positionInRoot().x
                    slotWidthPx = coords.size.width.toFloat()
                    if (isNewestDrop || slotIdx == 0) {
                        onWasteAnchor(slotLeftPx, slotWidthPx)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (wIdx != null && dropCard != null) {
                val wasteDragAnimX = remember(dropCard.id) { Animatable(0f) }
                val wasteDragAnimY = remember(dropCard.id) { Animatable(0f) }
                val wasteHaptic = LocalHapticFeedback.current
                val wasteDragScale = remember(dropCard.id) { Animatable(1f) }
                var isDraggingWaste by remember(dropCard.id) { mutableStateOf(false) }
                val isWasteItemTarget = hoverItemTargetCardId == dropCard.id
                SolitairePlayingCardFace(
                    card = dropCard,
                    isSelected = isSlotSelected || isWasteItemTarget,
                    isChainHighlight = isWasteItemTarget || hoverReshuffleTable,
                    eyeTargetInRoot = globalDragPosInRoot ?: draggingItemPosInRoot.takeIf { draggingItem != null },
                    forgedBonus = run.rankBonusChips[dropCard.rank] ?: 0,
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { coords ->
                            itemCardBoundsInRoot[dropCard.id] = coords.boundsInRoot()
                            itemCardSelectionById[dropCard.id] = SolitaireRoguelikeEngine.Selection(
                                fromWaste = true,
                                colIndex = -1,
                                startRow = 0,
                                wasteIndex = wIdx
                            )
                        }
                        .zIndex(if (isDraggingWaste) 30f else 1f)
                        .graphicsLayer {
                            translationX = (if (isNewestDrop) wasteSlideX.value else 0f) + wasteDragAnimX.value
                            translationY = (if (isNewestDrop) wasteCastY.value else 0f) + wasteDragAnimY.value
                            rotationY = if (isNewestDrop) wasteFlipY.value else 0f
                            rotationZ = if (isDraggingWaste && !reduceMotion) (wasteDragAnimX.value * 0.04f).coerceIn(-12f, 12f) else 0f
                            val s = if (isDraggingWaste) wasteDragScale.value else if (isNewestDrop) wastePopAnim.value else 1f
                            scaleX = s
                            scaleY = s
                            cameraDistance = 12f * density.density
                        }
                        .pointerInput(dropCard.id, wIdx, isPlaybackActive, tableauLeftPx, tableauWidthPx, slotLeftPx, slotWidthPx, run.tableau, run.allPerks, run.lockedColumnIndex, run.activeChallenges) {
                            if (isPlaybackActive) return@pointerInput
                            detectDragGestures(
                                onDragStart = {
                                    wasteHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isDraggingWaste = true
                                    onDraggingState(true, dropCard)
                                    scope.launch {
                                        if (reduceMotion) {
                                            wasteDragScale.snapTo(1f)
                                        } else {
                                            wasteDragScale.animateTo(1.06f, spring(dampingRatio = 0.65f, stiffness = 700f))
                                        }
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val nextX = wasteDragAnimX.value + dragAmount.x
                                    val nextY = wasteDragAnimY.value + dragAmount.y
                                    onGlobalDragPos(Offset(slotLeftPx + slotWidthPx * 0.5f + nextX, tableOriginInRoot.y + 180f + nextY))
                                    scope.launch {
                                        wasteDragAnimX.snapTo(nextX)
                                        wasteDragAnimY.snapTo(nextY)
                                    }
                                    onHoverDropCol(
                                        if (nextY > 24f && tableauWidthPx > 0f) {
                                            val cx = slotLeftPx + slotWidthPx / 2f + nextX
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else null
                                    )
                                },
                                onDragEnd = {
                                    onGlobalDragPos(null)
                                    val dx = wasteDragAnimX.value
                                    val dy = wasteDragAnimY.value
                                    val targetCol = if (dy > 28f && tableauWidthPx > 0f) {
                                        val cx = slotLeftPx + slotWidthPx / 2f + dx
                                        (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                    } else null
                                    val canMove = targetCol != null &&
                                        targetCol != run.lockedColumnIndex &&
                                        SolitaireRoguelikeEngine.canStackOn(dropCard, run.tableau[targetCol].lastOrNull(), run.allPerks, run.activeChallenges)
                                    onHoverDropCol(null)
                                    onDraggingState(false, null)
                                    if (canMove) {
                                        isDraggingWaste = false
                                        scope.launch {
                                            wasteDragAnimX.snapTo(0f)
                                            wasteDragAnimY.snapTo(0f)
                                            wasteDragScale.snapTo(1f)
                                        }
                                        onDirectMove(SolitaireRoguelikeEngine.Selection(fromWaste = true, wasteIndex = wIdx), targetCol)
                                    } else {
                                        if (targetCol != null) {
                                            onDirectMove(SolitaireRoguelikeEngine.Selection(fromWaste = true, wasteIndex = wIdx), targetCol)
                                        }
                                        scope.launch {
                                            if (reduceMotion) {
                                                wasteDragAnimX.snapTo(0f)
                                                wasteDragAnimY.snapTo(0f)
                                                wasteDragScale.snapTo(1f)
                                            } else {
                                                val stiff = if (fastMode) 900f else 520f
                                                val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                                val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                                launch { wasteDragAnimX.animateTo(0f, posSpec) }
                                                launch { wasteDragScale.animateTo(1f, scaleSpec) }
                                                wasteDragAnimY.animateTo(0f, posSpec)
                                            }
                                            isDraggingWaste = false
                                        }
                                    }
                                },
                                onDragCancel = {
                                    onGlobalDragPos(null)
                                    onHoverDropCol(null)
                                    onDraggingState(false, null)
                                    scope.launch {
                                        if (reduceMotion) {
                                            wasteDragAnimX.snapTo(0f)
                                            wasteDragAnimY.snapTo(0f)
                                            wasteDragScale.snapTo(1f)
                                        } else {
                                            val stiff = if (fastMode) 900f else 520f
                                            val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                            val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                            launch { wasteDragAnimX.animateTo(0f, posSpec) }
                                            launch { wasteDragScale.animateTo(1f, scaleSpec) }
                                            wasteDragAnimY.animateTo(0f, posSpec)
                                        }
                                        isDraggingWaste = false
                                    }
                                }
                            )
                        }
                        .clickable(
                            enabled = !isPlaybackActive,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectWasteIndex(wIdx) }
                )
                if (forgedResonanceRank == dropCard.rank && forgeSheenProgress in 0.01f..0.99f) {
                    SolitaireCardFoilSheenOverlay(
                        progress = forgeSheenProgress,
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(32f)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.18f))
                )
            }
        }
    }
}

@Composable
private fun SolitaireTopHoldCells(
    run: SolitaireRoguelikeEngine.RunState,
    selection: SolitaireRoguelikeEngine.Selection?,
    selectedHoldIndex: Int?,
    cardBackColor: Color,
    fastMode: Boolean = false,
    isPlaybackActive: Boolean,
    globalDragPosInRoot: Offset?,
    draggingItem: SolitaireRoguelikeEngine.PowerItemType?,
    draggingItemPosInRoot: Offset,
    tableauLeftPx: Float,
    tableauWidthPx: Float,
    tableOriginInRoot: Offset,
    onHoldSlotTap: () -> Unit,
    onDraggingCard: (SolitaireRoguelikeEngine.Card?) -> Unit,
    onGlobalDragPos: (Offset?) -> Unit,
    onHoverDropCol: (Int?) -> Unit,
    onHoldDragToCol: (Int, Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    val holdHaptic = LocalHapticFeedback.current
    val reduceMotion = LocalSolitaireReduceMotion.current
    val holdSlotCount = run.maxHoldSlots.coerceIn(0, 3)
    if (holdSlotCount <= 0) return
    val holdSlotShape = RoundedCornerShape(8.dp)
    val holdSlotWidth = when (holdSlotCount) {
        1 -> 48.dp
        2 -> 42.dp
        else -> 37.dp
    }
    val canStashSelected = selection != null && SolitaireRoguelikeEngine.canMoveToHold(run, selection)
    for (hIdx in 0 until holdSlotCount) {
        val holdCard = run.holdCards.getOrNull(hIdx)
        val isHoldSelected = selectedHoldIndex == hIdx && holdCard != null
        var holdLeftPx by remember(hIdx) { mutableStateOf(0f) }
        var holdWidthPx by remember(hIdx) { mutableStateOf(0f) }
        val holdDragX = remember(holdCard?.id) { Animatable(0f) }
        val holdDragY = remember(holdCard?.id) { Animatable(0f) }
        val holdDragScale = remember(holdCard?.id) { Animatable(1f) }
        var isDraggingHold by remember(holdCard?.id) { mutableStateOf(false) }
        val showStashHighlight = canStashSelected && holdCard == null
        Box(
            modifier = Modifier
                .width(holdSlotWidth)
                .fillMaxHeight()
                .padding(top = 8.dp)
                .zIndex(if (isDraggingHold) 35f else if (isHoldSelected) 18f else 9f)
                .onGloballyPositioned { coords ->
                    holdLeftPx = coords.positionInRoot().x
                    holdWidthPx = coords.size.width.toFloat()
                }
                .clickable(
                    enabled = !isPlaybackActive,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onHoldSlotTap
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(holdSlotShape)
                    .background(
                        when {
                            showStashHighlight -> SolitaireGlowYellow.copy(alpha = 0.22f)
                            isHoldSelected -> SolitaireGlowYellow.copy(alpha = 0.28f)
                            else -> Color.Black.copy(alpha = 0.18f)
                        }
                    )
                    .then(
                        if (showStashHighlight || isHoldSelected) {
                            Modifier.border(1.5.dp, SolitaireGlowYellow, holdSlotShape)
                        } else {
                            Modifier
                        }
                    )
            )
            if (holdCard != null) {
                SolitairePlayingCardFace(
                    card = holdCard,
                    isSelected = isHoldSelected,
                    backColor = cardBackColor,
                    eyeTargetInRoot = globalDragPosInRoot ?: draggingItemPosInRoot.takeIf { draggingItem != null },
                    forgedBonus = run.rankBonusChips[holdCard.rank] ?: 0,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = holdDragX.value
                            translationY = holdDragY.value
                            rotationZ = if (isDraggingHold && !reduceMotion) (holdDragX.value * 0.04f).coerceIn(-12f, 12f) else 0f
                            scaleX = holdDragScale.value
                            scaleY = holdDragScale.value
                        }
                        .pointerInput(holdCard.id, hIdx, isPlaybackActive, tableauLeftPx, tableauWidthPx, holdLeftPx, holdWidthPx, run.tableau, run.allPerks, run.lockedColumnIndex, run.activeChallenges) {
                            if (isPlaybackActive) return@pointerInput
                            detectDragGestures(
                                onDragStart = {
                                    holdHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isDraggingHold = true
                                    onDraggingCard(holdCard)
                                    scope.launch {
                                        if (reduceMotion) {
                                            holdDragScale.snapTo(1f)
                                        } else {
                                            holdDragScale.animateTo(1.06f, spring(dampingRatio = 0.65f, stiffness = 700f))
                                        }
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val nx = holdDragX.value + dragAmount.x
                                    val ny = holdDragY.value + dragAmount.y
                                    onGlobalDragPos(Offset(holdLeftPx + holdWidthPx * 0.5f + nx, tableOriginInRoot.y + 180f + ny))
                                    scope.launch {
                                        holdDragX.snapTo(nx)
                                        holdDragY.snapTo(ny)
                                    }
                                    onHoverDropCol(
                                        if (ny > 24f && tableauWidthPx > 0f) {
                                            val cx = holdLeftPx + holdWidthPx / 2f + nx
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else null
                                    )
                                },
                                onDragEnd = {
                                    onGlobalDragPos(null)
                                    val dx = holdDragX.value
                                    val dy = holdDragY.value
                                    val targetCol = if (dy > 28f && tableauWidthPx > 0f) {
                                        val cx = holdLeftPx + holdWidthPx / 2f + dx
                                        (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                    } else null
                                    val canMove = targetCol != null &&
                                        targetCol != run.lockedColumnIndex &&
                                        SolitaireRoguelikeEngine.canStackOn(holdCard, run.tableau[targetCol].lastOrNull(), run.allPerks, run.activeChallenges)
                                    onHoverDropCol(null)
                                    onDraggingCard(null)
                                    if (canMove) {
                                        isDraggingHold = false
                                        scope.launch {
                                            holdDragX.snapTo(0f)
                                            holdDragY.snapTo(0f)
                                            holdDragScale.snapTo(1f)
                                        }
                                        onHoldDragToCol(hIdx, targetCol)
                                    } else {
                                        if (targetCol != null) {
                                            onHoldDragToCol(hIdx, targetCol)
                                        }
                                        scope.launch {
                                            if (reduceMotion) {
                                                holdDragX.snapTo(0f)
                                                holdDragY.snapTo(0f)
                                                holdDragScale.snapTo(1f)
                                            } else {
                                                val stiff = if (fastMode) 900f else 520f
                                                val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                                val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                                launch { holdDragX.animateTo(0f, posSpec) }
                                                launch { holdDragScale.animateTo(1f, scaleSpec) }
                                                holdDragY.animateTo(0f, posSpec)
                                            }
                                            isDraggingHold = false
                                        }
                                    }
                                },
                                onDragCancel = {
                                    onGlobalDragPos(null)
                                    onHoverDropCol(null)
                                    onDraggingCard(null)
                                    scope.launch {
                                        if (reduceMotion) {
                                            holdDragX.snapTo(0f)
                                            holdDragY.snapTo(0f)
                                            holdDragScale.snapTo(1f)
                                        } else {
                                            val stiff = if (fastMode) 900f else 520f
                                            val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                            val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                            launch { holdDragX.animateTo(0f, posSpec) }
                                            launch { holdDragScale.animateTo(1f, scaleSpec) }
                                            holdDragY.animateTo(0f, posSpec)
                                        }
                                        isDraggingHold = false
                                    }
                                }
                            )
                        }
                )
            } else {
                val (holdIconW, holdIconH) = when (holdSlotCount) {
                    1 -> 24.dp to 32.dp
                    2 -> 21.dp to 28.dp
                    else -> 18.dp to 24.dp
                }
                SolitaireHoldSlotIcon(
                    tint = if (showStashHighlight) SolitaireGlowYellow else Color.White.copy(alpha = 0.28f),
                    modifier = Modifier.size(holdIconW, holdIconH)
                )
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SolitaireTablePerkFan(
    run: SolitaireRoguelikeEngine.RunState,
    preview: SolitaireRoguelikeEngine.ScoreBreakdown,
    tableOriginInRoot: Offset,
    sellThresholdPx: Float,
    draggedPerk: SolitaireRoguelikeEngine.PerkId?,
    draggedPerkIndex: Int?,
    dragDelta: Offset,
    dragCardStartInTable: Offset,
    dragCardSize: androidx.compose.ui.unit.IntSize,
    smoothDragScale: Float,
    smoothDragTilt: Float,
    returningPerk: SolitaireRoguelikeEngine.PerkId?,
    returningPerkIndex: Int?,
    activeEvalPerk: SolitaireRoguelikeEngine.PerkId?,
    activeEvalPerkLabel: String?,
    activeEvalPerkMetric: EvalMetricColor,
    evalPerkBounce: Float,
    perkPulseScale: Float,
    isPlaybackActive: Boolean,
    reduceMotion: Boolean,
    perkCentersInTable: MutableMap<SolitaireRoguelikeEngine.PerkId, Offset>,
    onStartDrag: (SolitaireRoguelikeEngine.PerkId, Int, Offset, androidx.compose.ui.unit.IntSize) -> Unit,
    onDragMove: (Offset, Offset, Float) -> Unit,
    onDragClear: () -> Unit,
    onSellBurst: (SolitaireRoguelikeEngine.PerkId, Offset, Int) -> Unit,
    onReorderPerk: (Int, Int) -> Unit,
    onReturnFlight: (SolitaireRoguelikeEngine.PerkId, Int, Offset, Offset, Float, Float, Float, androidx.compose.ui.unit.IntSize) -> Unit,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onQuickTooltip: (SolitaireRoguelikeEngine.PerkId, Offset, androidx.compose.ui.unit.IntSize) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomStart
    ) {
        if (run.perks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "技能卡槽 (0/${run.maxPerkSlots})",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.55f)
                )
            }
        } else {
            val totalPerks = run.perks.size
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 4.dp, end = 4.dp, bottom = 3.dp, top = 0.dp)
            ) {
                val cardWidth = 44.dp
                val stepDp = if (totalPerks <= 1) 0.dp else {
                    ((maxWidth - cardWidth) / (totalPerks - 1)).coerceIn(16.dp, cardWidth + 4.dp)
                }
                val stepPx = with(density) { stepDp.toPx() }.coerceAtLeast(1f)
                val draggedPerkIdx = draggedPerkIndex?.takeIf { it in run.perks.indices }
                val isHorizontalReorder = draggedPerkIdx != null && totalPerks > 1 && dragDelta.y >= -sellThresholdPx
                val reorderTargetIdx = if (isHorizontalReorder) {
                    (draggedPerkIdx + (dragDelta.x / stepPx).roundToInt()).coerceIn(0, totalPerks - 1)
                } else null
                if (reorderTargetIdx != null && draggedPerkIdx != null && reorderTargetIdx != draggedPerkIdx) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = stepDp * reorderTargetIdx)
                            .width(cardWidth)
                            .fillMaxHeight()
                            .padding(top = 13.dp, bottom = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SolitaireGlowYellow.copy(alpha = 0.16f))
                            .border(1.5.dp, SolitaireGlowYellow.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                    )
                }
                val latestDraggedPerk by rememberUpdatedState(draggedPerk)
                val latestDraggedPerkIndex by rememberUpdatedState(draggedPerkIndex)
                val latestDragStart by rememberUpdatedState(dragCardStartInTable)
                val latestDragDelta by rememberUpdatedState(dragDelta)
                val latestDragCardSize by rememberUpdatedState(dragCardSize)
                val latestSmoothDragScale by rememberUpdatedState(smoothDragScale)
                val latestSmoothDragTilt by rememberUpdatedState(smoothDragTilt)
                run.perks.forEachIndexed { idx, perk ->
                    val isTriggered = perk in preview.triggeredPerks
                    val isEvalActive = activeEvalPerk == perk
                    val isBeingDragged = draggedPerkIndex == idx && draggedPerk == perk
                    val isSlotHidden = isBeingDragged || (returningPerkIndex == idx && returningPerk == perk)
                    var cardOriginInTable by remember(idx, perk) { mutableStateOf(Offset.Zero) }
                    var cardSizeInTable by remember(idx, perk) { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
                    val refund = (perk.cost / 2).coerceAtLeast(2)
                    val visualIdx = when {
                        isBeingDragged || draggedPerkIdx == null || reorderTargetIdx == null || reorderTargetIdx == draggedPerkIdx -> idx
                        draggedPerkIdx < reorderTargetIdx && idx in (draggedPerkIdx + 1)..reorderTargetIdx -> idx - 1
                        draggedPerkIdx > reorderTargetIdx && idx in reorderTargetIdx until draggedPerkIdx -> idx + 1
                        else -> idx
                    }
                    val slotOffsetX by androidx.compose.animation.core.animateDpAsState(
                        targetValue = stepDp * visualIdx,
                        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.72f, stiffness = 480f),
                        label = "perk_slot_reorder_x"
                    )
                    val fanCenter = (totalPerks - 1) / 2f
                    val fanTilt = ((visualIdx - fanCenter) * 1.4f).coerceIn(-4.5f, 4.5f)
                    val perkInteraction = remember(idx, perk) { MutableInteractionSource() }
                    val isPerkPressed by perkInteraction.collectIsPressedAsState()
                    val perkPressScale by animateFloatAsState(
                        targetValue = if (isPerkPressed) 0.94f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
                        label = "perk_press_scale"
                    )
                    val liftDp by androidx.compose.animation.core.animateDpAsState(
                        targetValue = if (isTriggered || isEvalActive) (-10).dp else 0.dp,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                        label = "perk_slot_lift"
                    )
                    val liftPx = with(density) { liftDp.toPx() }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = slotOffsetX)
                            .width(cardWidth)
                            .fillMaxHeight()
                            .padding(top = 11.dp)
                            .zIndex(if (isEvalActive) 12f else if (isTriggered) 6f else visualIdx.toFloat() * 0.1f)
                            .onGloballyPositioned { coords ->
                                val p = coords.positionInRoot() - tableOriginInRoot
                                cardOriginInTable = Offset(p.x, p.y + liftPx)
                                cardSizeInTable = coords.size
                                perkCentersInTable[perk] = Offset(
                                    p.x + coords.size.width * 0.5f,
                                    p.y + liftPx + coords.size.height * 0.5f
                                )
                            }
                            .pointerInput(idx, perk, run.perks, stepPx, isPlaybackActive) {
                                if (isPlaybackActive) return@pointerInput
                                detectDragGestures(
                                    onDragStart = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onStartDrag(perk, idx, cardOriginInTable, cardSizeInTable)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val nextDelta = latestDragDelta + dragAmount
                                        val rootPos = tableOriginInRoot + latestDragStart + nextDelta
                                        val tilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                        onDragMove(nextDelta, rootPos, tilt)
                                    },
                                    onDragEnd = {
                                        val p = latestDraggedPerk
                                        val originPos = latestDragStart
                                        val finalDelta = latestDragDelta
                                        val releaseTopLeft = originPos + finalDelta
                                        val shouldSell = p != null && finalDelta.y < -sellThresholdPx
                                        val fromIdx = latestDraggedPerkIndex?.takeIf { it in run.perks.indices } ?: -1
                                        val toIdx = if (fromIdx >= 0 && totalPerks > 1 && !shouldSell) {
                                            (fromIdx + (finalDelta.x / stepPx).roundToInt()).coerceIn(0, totalPerks - 1)
                                        } else fromIdx
                                        val savedScale = latestSmoothDragScale
                                        val savedTilt = latestSmoothDragTilt
                                        val savedSize = latestDragCardSize
                                        onDragClear()
                                        if (p != null) {
                                            if (shouldSell) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onSellBurst(p, releaseTopLeft, refund)
                                            } else if (fromIdx >= 0 && toIdx != fromIdx) {
                                                onReorderPerk(fromIdx, toIdx)
                                            } else if ((releaseTopLeft - originPos).getDistance() > 6f) {
                                                onReturnFlight(
                                                    p,
                                                    fromIdx,
                                                    releaseTopLeft,
                                                    originPos,
                                                    savedScale,
                                                    savedTilt,
                                                    if (isTriggered) 0f else fanTilt,
                                                    savedSize
                                                )
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        onDragClear()
                                    }
                                )
                            }
                            .combinedClickable(
                                enabled = !isSlotHidden,
                                interactionSource = perkInteraction,
                                indication = null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onInspectPerk(perk)
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onQuickTooltip(perk, cardOriginInTable, cardSizeInTable)
                                }
                            )
                    ) {
                        if (!isSlotHidden) {
                            val perkBadgeLabel = when {
                                perk.category == "倍乘" -> Regex("\\d+(?:\\.\\d+)?x|×\\s*\\d+(?:\\.\\d+)?").find(perk.desc)?.value ?: "1.2x"
                                perk.category == "倍率" -> Regex("\\+\\d+(?:\\.\\d+)?").find(perk.desc)?.value ?: "+倍"
                                perk.category == "经济" -> "+$"
                                perk.category == "成长" -> "${SolitaireRoguelikeEngine.formatMult(SolitaireRoguelikeEngine.currentGrowthMult(run, perk))}x"
                                else -> Regex("\\+\\d+").find(perk.desc)?.value ?: "+分"
                            }
                            val isSealedSlot = run.hasChallenge(SolitaireRoguelikeEngine.KingChallenge.SEALED_PERK) && idx == 0
                            Box(modifier = Modifier.fillMaxSize()) {
                                SolitairePerkArtCard(
                                    perk = perk,
                                    unlocked = true,
                                    isTriggered = !isSealedSlot && (isTriggered || isEvalActive),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .offset(y = if (isEvalActive) liftDp - 6.dp else liftDp)
                                        .graphicsLayer {
                                            val s = perkPressScale * when {
                                                isEvalActive -> evalPerkBounce * 1.12f
                                                isTriggered && !isSealedSlot -> perkPulseScale
                                                else -> 1f
                                            }
                                            scaleX = s
                                            scaleY = s
                                            alpha = if (isSealedSlot) 0.45f else 1f
                                            rotationZ = when {
                                                isEvalActive -> -7f
                                                isTriggered -> 0f
                                                else -> fanTilt
                                            }
                                        }
                                )
                                if (isSealedSlot) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .offset(y = liftDp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF450A0A).copy(alpha = 0.48f))
                                            .border(1.2.dp, Color(0xFFFCA5A5).copy(alpha = 0.78f), RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(Color(0xFF7F1D1D).copy(alpha = 0.92f))
                                                .border(0.8.dp, Color(0xFFFCA5A5).copy(alpha = 0.85f), RoundedCornerShape(5.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "封印",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFFFEE2E2),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                if (SolitaireRoguelikeEngine.growthPerkSpec(perk) != null) {
                                    val curG = SolitaireRoguelikeEngine.currentGrowthMult(run, perk)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .offset(y = 3.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF064E3B).copy(alpha = 0.92f))
                                            .border(0.8.dp, Color(0xFF34D399), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                            .zIndex(22f)
                                    ) {
                                        Text(
                                            text = "${SolitaireRoguelikeEngine.formatMult(curG)}x",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFA7F3D0)
                                        )
                                    }
                                }
                                if (isEvalActive) {
                                    SolitaireEvalFloatingText(
                                        text = activeEvalPerkLabel ?: perkBadgeLabel,
                                        metric = activeEvalPerkMetric,
                                        compact = true,
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .offset(y = (-28).dp)
                                            .zIndex(30f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (run.perks.size >= run.maxPerkSlots) {
                SolitairePerkCapacityPill(
                    current = run.perks.size,
                    max = run.maxPerkSlots,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 2.dp, top = 0.dp)
                        .zIndex(20f)
                )
            }
        }
    }
}

@Composable
internal fun SolitaireTableTableauCard(
    run: SolitaireRoguelikeEngine.RunState,
    col: List<SolitaireRoguelikeEngine.Card>,
    c: Int,
    r: Int,
    card: SolitaireRoguelikeEngine.Card,
    cardH: androidx.compose.ui.unit.Dp,
    stepDp: androidx.compose.ui.unit.Dp,
    colPitchPx: Float,
    isLockedCol: Boolean,
    selection: SolitaireRoguelikeEngine.Selection?,
    scoringCardIds: Set<Int>,
    moveHint: Pair<Int, Int>?,
    justFlipped: Boolean,
    flyingCountByCol: MutableMap<Int, Int>,
    fastMode: Boolean,
    reduceMotion: Boolean,
    lastItemCast: Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>?,
    forgedResonanceRank: Int?,
    forgeSheenProgress: Float,
    activeDragCol: Int?,
    activeDragStartRow: Int?,
    sharedStackDragX: Animatable<Float, *>,
    sharedStackDragY: Animatable<Float, *>,
    sharedStackDragScale: Animatable<Float, *>,
    cardBackColor: Color,
    eyeTargetInRoot: Offset?,
    hoverItemTargetCardId: Int?,
    tableOriginInRoot: Offset,
    cardPositions: MutableMap<Int, Offset>,
    itemCardBoundsInRoot: MutableMap<Int, androidx.compose.ui.geometry.Rect>,
    itemCardSelectionById: MutableMap<Int, SolitaireRoguelikeEngine.Selection>,
    isPlaybackActive: Boolean,
    onStartStackDrag: (Int, Int, SolitaireRoguelikeEngine.Card) -> Unit,
    onGlobalDragPos: (Offset?) -> Unit,
    onHoverDropCol: (Int?) -> Unit,
    onClearDrag: () -> Unit,
    onClearActiveStack: (Int, Int) -> Unit,
    onClearActiveStackImmediate: () -> Unit,
    onDirectMove: (SolitaireRoguelikeEngine.Selection, Int) -> Unit,
    onColumnTap: (Int, Int) -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val isSelected = selection?.fromWaste == false &&
        selection.colIndex == c &&
        selection.startRow >= 0 &&
        r >= selection.startRow
    val isScoring = card.id in scoringCardIds
    val flyX = remember(card.id, c) { Animatable(0f) }
    val flyY = remember(card.id, c) { Animatable(0f) }
    val flyRot = remember(card.id, c) { Animatable(0f) }
    val flyScale = remember(card.id, c) { Animatable(if (justFlipped) 0.92f else 1f) }
    val landScaleX = remember(card.id, c) { Animatable(1f) }
    val landScaleY = remember(card.id, c) { Animatable(1f) }
    val flipY = remember(card.id, c) { Animatable(if (justFlipped) 90f else 0f) }
    val isFlying = remember(card.id, c) { mutableStateOf(false) }

    LaunchedEffect(card.id, c, run.handsLeft, reduceMotion) {
        if (moveHint != null && !reduceMotion) {
            val (deltaOrSeq, sourceKind) = moveHint
            val isDealIn = sourceKind == 3
            val startXPx = when (sourceKind) {
                1 -> (1 - c) * colPitchPx
                2 -> (4 - c) * colPitchPx
                3 -> (-c) * colPitchPx
                else -> deltaOrSeq * colPitchPx
            }
            val startYPx = with(density) {
                when (sourceKind) {
                    1, 2, 3 -> (-(82 + 8 + r * stepDp.value)).dp.toPx()
                    else -> (-22).dp.toPx()
                }
            }
            val startRot = when {
                sourceKind == 1 -> -8f
                sourceKind == 2 -> 8f
                sourceKind == 3 -> -10f
                deltaOrSeq > 0 -> 6f
                else -> -6f
            }
            val stiff = if (isDealIn) (if (fastMode) 1050f else 560f) else (if (fastMode) 950f else 420f)
            isFlying.value = true
            flyingCountByCol[c] = (flyingCountByCol[c] ?: 0) + 1
            try {
                flyX.snapTo(startXPx)
                flyY.snapTo(startYPx)
                flyRot.snapTo(startRot)
                flyScale.snapTo(if (sourceKind != 0) 0.86f else 1.07f)
                if (isDealIn) {
                    val stepMs = if (fastMode) 11L else 22L
                    delay((deltaOrSeq.coerceAtMost(24)) * stepMs)
                }
                kotlinx.coroutines.coroutineScope {
                    launch { flyX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = stiff * 0.90f)) }
                    launch { flyY.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = stiff * 1.05f)) }
                    launch { flyRot.animateTo(0f, spring(dampingRatio = 0.66f, stiffness = stiff)) }
                    flyScale.animateTo(1f, spring(dampingRatio = 0.64f, stiffness = stiff))
                }
                if (!isDealIn) {
                    landScaleX.snapTo(1.09f)
                    landScaleY.snapTo(0.90f)
                    val landStiff = if (fastMode) 960f else 620f
                    kotlinx.coroutines.coroutineScope {
                        launch { landScaleX.animateTo(1f, spring(dampingRatio = 0.44f, stiffness = landStiff)) }
                        landScaleY.animateTo(1f, spring(dampingRatio = 0.44f, stiffness = landStiff))
                    }
                }
            } finally {
                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                    flyX.snapTo(0f)
                    flyY.snapTo(0f)
                    flyRot.snapTo(0f)
                    flyScale.snapTo(1f)
                    landScaleX.snapTo(1f)
                    landScaleY.snapTo(1f)
                    isFlying.value = false
                    val left = (flyingCountByCol[c] ?: 1) - 1
                    if (left <= 0) flyingCountByCol.remove(c) else flyingCountByCol[c] = left
                }
            }
        } else {
            flyX.snapTo(0f)
            flyY.snapTo(0f)
            flyRot.snapTo(0f)
            flyScale.snapTo(1f)
            isFlying.value = false
        }
    }

    SolitaireCardMicroPhysicsEffect(
        cardId = card.id,
        faceUp = card.faceUp,
        justFlipped = justFlipped,
        isFlying = isFlying.value,
        fastMode = fastMode,
        reduceMotion = reduceMotion,
        flyY = flyY,
        flyRot = flyRot,
        flyScale = flyScale,
        flipY = flipY
    )

    val itemSheen = remember(card.id) { Animatable(1f) }
    LaunchedEffect(lastItemCast?.third, reduceMotion) {
        val cast = lastItemCast ?: return@LaunchedEffect
        if (cast.second == card.id) {
            val stiff = if (fastMode) 820f else 420f
            if (!reduceMotion) {
                launch {
                    flyScale.snapTo(1.24f)
                    delay(40L)
                    flyScale.animateTo(1f, spring(dampingRatio = 0.46f, stiffness = stiff))
                }
                launch {
                    itemSheen.snapTo(0f)
                    itemSheen.animateTo(1f, tween(if (fastMode) 210 else 340))
                }
                when (cast.first) {
                    SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> {
                        flipY.snapTo(180f)
                        flipY.animateTo(0f, tween(if (fastMode) 180 else 320))
                    }
                    SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> {
                        flyY.snapTo(with(density) { (-14).dp.toPx() })
                        flyY.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = stiff))
                    }
                    SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> {
                        flyY.snapTo(with(density) { 14.dp.toPx() })
                        flyY.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = stiff))
                    }
                    else -> Unit
                }
            }
        }
    }

    val canDragCard = !isLockedCol &&
        SolitaireRoguelikeEngine.isMovableStack(col, r, run.allPerks, run.activeChallenges)
    val isInDraggedStack = activeDragCol == c && activeDragStartRow != null && r >= activeDragStartRow
    val isFreshlyTransformed = lastItemCast?.second == card.id && flyScale.value > 1.015f

    if (forgedResonanceRank == card.rank && card.faceUp && forgeSheenProgress in 0.01f..0.99f) {
        SolitaireCardFoilSheenOverlay(
            progress = forgeSheenProgress,
            modifier = Modifier
                .fillMaxWidth()
                .height(cardH)
                .offset(y = stepDp * r)
                .zIndex(r.toFloat() + 0.6f)
        )
    }
    if (itemSheen.value in 0.01f..0.99f) {
        SolitaireCardFoilSheenOverlay(
            progress = itemSheen.value,
            modifier = Modifier
                .fillMaxWidth()
                .height(cardH)
                .offset(y = stepDp * r)
                .zIndex(95f)
                .graphicsLayer {
                    val dx = if (isInDraggedStack) sharedStackDragX.value else 0f
                    val dy = if (isInDraggedStack) sharedStackDragY.value else 0f
                    translationX = flyX.value + dx
                    translationY = flyY.value + dy
                    rotationZ = flyRot.value + if (isInDraggedStack && !reduceMotion) (dx * 0.035f).coerceIn(-10f, 10f) else 0f
                    rotationY = flipY.value
                    val s = if (isInDraggedStack) sharedStackDragScale.value else flyScale.value
                    scaleX = s
                    scaleY = s
                    cameraDistance = 12f * density.density
                }
        )
    }
    SolitairePlayingCardFace(
        card = card,
        isSelected = isSelected || isFreshlyTransformed || hoverItemTargetCardId == card.id,
        isChainHighlight = isScoring || isFreshlyTransformed || hoverItemTargetCardId == card.id,
        backColor = cardBackColor,
        eyeTargetInRoot = eyeTargetInRoot,
        forgedBonus = run.rankBonusChips[card.rank] ?: 0,
        modifier = Modifier
            .fillMaxWidth()
            .height(cardH)
            .offset(y = stepDp * r)
            .onGloballyPositioned { coords ->
                val p = coords.positionInRoot() - tableOriginInRoot
                cardPositions[card.id] = Offset(
                    p.x + coords.size.width / 2f,
                    p.y + coords.size.height / 2f
                )
                if (card.faceUp) {
                    itemCardBoundsInRoot[card.id] = coords.boundsInRoot()
                    itemCardSelectionById[card.id] = SolitaireRoguelikeEngine.Selection(
                        fromWaste = false,
                        colIndex = c,
                        startRow = r
                    )
                } else {
                    itemCardBoundsInRoot.remove(card.id)
                    itemCardSelectionById.remove(card.id)
                }
            }
            .zIndex(if (isInDraggedStack) 30f + r else if (isFlying.value) 14f else r.toFloat())
            .graphicsLayer {
                val dx = if (isInDraggedStack) sharedStackDragX.value else 0f
                val dy = if (isInDraggedStack) sharedStackDragY.value else 0f
                translationX = flyX.value + dx
                translationY = flyY.value + dy
                rotationZ = flyRot.value + if (isInDraggedStack && !reduceMotion) (dx * 0.035f).coerceIn(-10f, 10f) else 0f
                rotationY = flipY.value
                val s = if (isInDraggedStack) sharedStackDragScale.value else flyScale.value
                scaleX = s * landScaleX.value
                scaleY = s * landScaleY.value
                cameraDistance = 12f * density.density
            }
            .then(
                if (canDragCard && !isPlaybackActive) {
                    val stackHaptic = LocalHapticFeedback.current
                    Modifier.pointerInput(card.id, c, r, isPlaybackActive, colPitchPx, run.tableau, run.allPerks, run.lockedColumnIndex, run.activeChallenges) {
                        if (isPlaybackActive) return@pointerInput
                        detectDragGestures(
                            onDragStart = {
                                stackHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStartStackDrag(c, r, card)
                                scope.launch {
                                    sharedStackDragX.snapTo(0f)
                                    sharedStackDragY.snapTo(0f)
                                    if (reduceMotion) {
                                        sharedStackDragScale.snapTo(1f)
                                    } else {
                                        sharedStackDragScale.animateTo(1.06f, spring(dampingRatio = 0.65f, stiffness = 700f))
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val nextX = sharedStackDragX.value + dragAmount.x
                                val nextY = sharedStackDragY.value + dragAmount.y
                                cardPositions[card.id]?.let { cp ->
                                    onGlobalDragPos(tableOriginInRoot + cp + Offset(nextX, nextY))
                                }
                                scope.launch {
                                    sharedStackDragX.snapTo(nextX)
                                    sharedStackDragY.snapTo(nextY)
                                }
                                if (colPitchPx > 0f) {
                                    val target = (c + (nextX / colPitchPx).roundToInt()).coerceIn(0, 5)
                                    onHoverDropCol(if (target != c) target else null)
                                }
                            },
                            onDragEnd = {
                                val dx = sharedStackDragX.value
                                val targetCol = if (colPitchPx > 0f) {
                                    (c + (dx / colPitchPx).roundToInt()).coerceIn(0, 5)
                                } else c
                                val canMove = targetCol != c &&
                                    targetCol != run.lockedColumnIndex &&
                                    SolitaireRoguelikeEngine.canStackOn(card, run.tableau[targetCol].lastOrNull(), run.allPerks, run.activeChallenges)
                                onClearDrag()
                                if (canMove) {
                                    onClearActiveStackImmediate()
                                    scope.launch {
                                        sharedStackDragX.snapTo(0f)
                                        sharedStackDragY.snapTo(0f)
                                        sharedStackDragScale.snapTo(1f)
                                    }
                                    onDirectMove(
                                        SolitaireRoguelikeEngine.Selection(
                                            fromWaste = false,
                                            colIndex = c,
                                            startRow = r
                                        ),
                                        targetCol
                                    )
                                } else {
                                    if (targetCol != c) {
                                        onDirectMove(
                                            SolitaireRoguelikeEngine.Selection(
                                                fromWaste = false,
                                                colIndex = c,
                                                startRow = r
                                            ),
                                            targetCol
                                        )
                                    }
                                    scope.launch {
                                        if (reduceMotion) {
                                            sharedStackDragX.snapTo(0f)
                                            sharedStackDragY.snapTo(0f)
                                            sharedStackDragScale.snapTo(1f)
                                        } else {
                                            val stiff = if (fastMode) 900f else 520f
                                            val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                            val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                            launch { sharedStackDragX.animateTo(0f, posSpec) }
                                            launch { sharedStackDragScale.animateTo(1f, scaleSpec) }
                                            sharedStackDragY.animateTo(0f, posSpec)
                                        }
                                        onClearActiveStack(c, r)
                                    }
                                }
                            },
                            onDragCancel = {
                                onClearDrag()
                                scope.launch {
                                    if (reduceMotion) {
                                        sharedStackDragX.snapTo(0f)
                                        sharedStackDragY.snapTo(0f)
                                        sharedStackDragScale.snapTo(1f)
                                    } else {
                                        val stiff = if (fastMode) 900f else 520f
                                        val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                        val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                        launch { sharedStackDragX.animateTo(0f, posSpec) }
                                        launch { sharedStackDragScale.animateTo(1f, scaleSpec) }
                                        sharedStackDragY.animateTo(0f, posSpec)
                                    }
                                    onClearActiveStack(c, r)
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
            .clickable(
                enabled = !isPlaybackActive,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onColumnTap(c, r) }
    )
}

@Composable
internal fun SolitaireTableBottomDock(
    run: SolitaireRoguelikeEngine.RunState,
    isPlaybackActive: Boolean,
    fastMode: Boolean,
    reduceMotion: Boolean,
    dockTopInRootY: Float,
    draggingItem: SolitaireRoguelikeEngine.PowerItemType?,
    returningItem: SolitaireRoguelikeEngine.PowerItemType?,
    hoverItemTargetCardId: Int?,
    hoverReshuffleTable: Boolean,
    itemCardBoundsInRoot: Map<Int, androidx.compose.ui.geometry.Rect>,
    itemCardSelectionById: Map<Int, SolitaireRoguelikeEngine.Selection>,
    onDockTopMeasured: (Float) -> Unit,
    onDrawMysteryCard: () -> Unit,
    onUseItem: (SolitaireRoguelikeEngine.PowerItemType) -> Unit,
    onUseItemAtSelection: (SolitaireRoguelikeEngine.PowerItemType, SolitaireRoguelikeEngine.Selection?) -> Unit,
    onDragStart: (SolitaireRoguelikeEngine.PowerItemType, Offset) -> Unit,
    onDragMove: (Offset, Int?, Boolean) -> Unit,
    onDragReset: () -> Unit,
    onReturnItem: (SolitaireRoguelikeEngine.PowerItemType, Offset, Offset) -> Unit
) {
    val density = LocalDensity.current
    val switcherSet = setOf(
        SolitaireRoguelikeEngine.PowerItemType.RANK_UP,
        SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP,
        SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN
    )
    val activeItems = run.items.filter { it.value > 0 && it.key !in switcherSet }
    var previewTooltip by remember { mutableStateOf<Triple<String, String, Boolean>?>(null) }
    var lastPreviewTooltip by remember { mutableStateOf<Triple<String, String, Boolean>?>(null) }
    val previewTipAnim = remember { Animatable(0f) }
    LaunchedEffect(previewTooltip) {
        if (previewTooltip != null) {
            lastPreviewTooltip = previewTooltip
            previewTipAnim.snapTo(0f)
            launch { previewTipAnim.animateTo(1f, solitaireTooltipEnterSpec()) }
            delay(2400L)
            previewTooltip = null
        } else if (lastPreviewTooltip != null) {
            previewTipAnim.animateTo(0f, solitaireTooltipExitSpec())
            lastPreviewTooltip = null
        }
    }
    val latestHoverTargetId by rememberUpdatedState(hoverItemTargetCardId)
    val latestHoverReshuffle by rememberUpdatedState(hoverReshuffleTable)
    val latestDockTopY by rememberUpdatedState(dockTopInRootY)

    fun hitTestCard(curCenter: Offset): Int? =
        itemCardSelectionById.entries
            .filter { (cid, sel) ->
                val bounds = itemCardBoundsInRoot[cid] ?: return@filter false
                val isLiveCard = if (sel.fromWaste) {
                    SolitaireRoguelikeEngine.visibleDeckDropIndices(run).any { run.waste[it].id == cid }
                } else {
                    sel.colIndex in run.tableau.indices &&
                        sel.colIndex != run.lockedColumnIndex &&
                        sel.startRow in run.tableau[sel.colIndex].indices &&
                        run.tableau[sel.colIndex][sel.startRow].let { it.id == cid && it.faceUp }
                }
                bounds.contains(curCenter) && isLiveCard
            }
            .maxByOrNull { (_, sel) -> if (sel.fromWaste) 100 else sel.startRow }
            ?.key

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .onGloballyPositioned { coords ->
                onDockTopMeasured(coords.positionInRoot().y)
            }
    ) {
        lastPreviewTooltip?.let { (tipTitle, tipDesc, alignEnd) ->
            SolitaireDockPreviewTooltipPopup(
                visible = previewTooltip != null,
                progress = previewTipAnim.value,
                tipTitle = tipTitle,
                tipDesc = tipDesc,
                alignEnd = alignEnd,
                offsetYPx = with(density) { (-78).dp.roundToPx() },
                onDismiss = { previewTooltip = null }
            )
        }
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            val handCards = remember(activeItems) {
                activeItems.entries.flatMap { (item, count) -> List(count) { copyIdx -> item to copyIdx } }
            }
            var draggingHandIndex by remember { mutableStateOf<Int?>(null) }
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.BottomStart
            ) {
                val mysteryCost = SolitaireRoguelikeEngine.mysteryCardDrawCost(run)
                val canDrawMystery = !isPlaybackActive && SolitaireRoguelikeEngine.canDrawMysteryCard(run)
                SolitaireMysteryDrawCardSlot(
                    cost = mysteryCost,
                    canDraw = canDrawMystery,
                    isOccupied = handCards.isNotEmpty(),
                    onDraw = {
                        previewTooltip = null
                        onDrawMysteryCard()
                    },
                    onLongPress = {
                        previewTooltip = Triple(
                            "神秘主动卡",
                            "清空手牌后花费 $mysteryCost 金币可随机抽取 1 张图腾或主动功能卡",
                            false
                        )
                    },
                    modifier = Modifier.align(Alignment.BottomStart)
                )
                if (handCards.isNotEmpty()) {
                    val cardWidth = 38.dp
                    val n = handCards.size
                    val maxSpan = (maxWidth - cardWidth).coerceAtLeast(0.dp)
                    val step = if (n <= 1) {
                        0.dp
                    } else {
                        val idealStep = when {
                            n == 2 -> 32.dp
                            n == 3 -> 28.dp
                            else -> 24.dp
                        }
                        minOf(idealStep, maxSpan / (n - 1)).coerceAtLeast(8.dp)
                    }
                    handCards.forEachIndexed { idx, (item, copyOrdinal) ->
                        key(item, copyOrdinal) {
                            val isThisCardDragged = when {
                                draggingHandIndex != null -> draggingHandIndex == idx
                                draggingItem == item || returningItem == item -> idx == handCards.indexOfLast { it.first == item }
                                else -> false
                            }
                            ConsumableItemMiniCard(
                                item = item,
                                count = 1,
                                isBeingDragged = isThisCardDragged,
                                enabled = !isPlaybackActive,
                                onTap = {
                                    previewTooltip = null
                                    onUseItem(item)
                                },
                                onLongPress = {
                                    previewTooltip = Triple(item.title, item.desc, false)
                                },
                                onDragStart = { startCenter ->
                                    previewTooltip = null
                                    draggingHandIndex = idx
                                    onDragStart(item, startCenter)
                                },
                                onDragMove = { curCenter ->
                                    if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                        onDragMove(curCenter, null, curCenter.y < latestDockTopY - 12f)
                                    } else {
                                        onDragMove(curCenter, hitTestCard(curCenter), false)
                                    }
                                },
                                onDragFinish = { startCenter, endCenter ->
                                    val isGlobal = item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE
                                    val targetId = latestHoverTargetId
                                    val shouldReshuffle = isGlobal && latestHoverReshuffle
                                    val targetSel = targetId?.let { itemCardSelectionById[it] }
                                    draggingHandIndex = null
                                    onDragReset()
                                    if (shouldReshuffle) {
                                        onUseItemAtSelection(item, null)
                                    } else if (!isGlobal && targetSel != null) {
                                        onUseItemAtSelection(item, targetSel)
                                    } else {
                                        onReturnItem(item, startCenter, endCenter)
                                    }
                                },
                                onDragCancel = { startCenter, endCenter ->
                                    draggingHandIndex = null
                                    onDragReset()
                                    onReturnItem(item, startCenter, endCenter)
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = step * idx)
                                    .zIndex(idx.toFloat())
                            )
                        }
                    }
                }
            }

            SolitaireSwitcherDecksRow(
                run = run,
                isPlaybackActive = isPlaybackActive,
                draggingItem = draggingItem,
                returningItem = returningItem,
                fastMode = fastMode,
                reduceMotion = reduceMotion,
                onUseSwitcher = { item ->
                    previewTooltip = null
                    onUseItem(item)
                },
                onShowTooltip = { title, desc ->
                    previewTooltip = Triple(title, desc, true)
                },
                onDragStart = { item, startCenter ->
                    previewTooltip = null
                    onDragStart(item, startCenter)
                },
                onDragMove = { _, curCenter ->
                    onDragMove(curCenter, hitTestCard(curCenter), false)
                },
                onDragEnd = { item, startCenter, endCenter ->
                    val targetId = latestHoverTargetId
                    val targetSel = targetId?.let { itemCardSelectionById[it] }
                    onDragReset()
                    if (targetSel != null) {
                        onUseItemAtSelection(item, targetSel)
                    } else {
                        onReturnItem(item, startCenter, endCenter)
                    }
                },
                onDragCancel = { item, startCenter, endCenter ->
                    onDragReset()
                    onReturnItem(item, startCenter, endCenter)
                }
            )
        }
    }
}

@Composable
internal fun SolitaireTableBottomBar(
    coins: Int,
    handsLeft: Int,
    canSubmit: Boolean,
    previewTotalScore: Double,
    willClearStage: Boolean = false,
    hasActiveChallenges: Boolean = false,
    onOpenMenu: () -> Unit,
    onOpenRules: () -> Unit,
    onSubmit: () -> Unit
) {
    val reduceMotionBar = LocalSolitaireReduceMotion.current
    var prevBarCoins by remember { mutableIntStateOf(coins) }
    val barCoinPulse = remember { Animatable(1f) }
    LaunchedEffect(coins) {
        if (coins != prevBarCoins && !reduceMotionBar) {
            barCoinPulse.snapTo(1.20f)
            barCoinPulse.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
        }
        prevBarCoins = coins
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .padding(start = 2.dp)
                .graphicsLayer {
                    scaleX = barCoinPulse.value
                    scaleY = barCoinPulse.value
                }
        ) {
            SolitaireCoinIcon(size = 24.dp)
            Text(
                text = "$coins",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFDE047),
                fontFamily = FontFamily.Monospace
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val barHaptic = LocalHapticFeedback.current
    val menuInteraction = remember { MutableInteractionSource() }
            val menuPressed by menuInteraction.collectIsPressedAsState()
            val menuScale by animateFloatAsState(
                targetValue = if (menuPressed) 0.92f else 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
                label = "table_menu_press"
            )
            val rulesInteraction = remember { MutableInteractionSource() }
            val rulesPressed by rulesInteraction.collectIsPressedAsState()
            val rulesScale by animateFloatAsState(
                targetValue = if (rulesPressed) 0.92f else 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
                label = "table_rules_press"
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        scaleX = menuScale
                        scaleY = menuScale
                    }
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                    .clickable(
                        interactionSource = menuInteraction,
                        indication = null
                    ) {
                        barHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenMenu()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Menu, contentDescription = "菜单", tint = Color.White, modifier = Modifier.size(19.dp))
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        scaleX = rulesScale
                        scaleY = rulesScale
                    }
                    .clickable(
                        interactionSource = rulesInteraction,
                        indication = null
                    ) {
                        barHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenRules()
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(
                            width = 1.1.dp,
                            color = if (hasActiveChallenges) Color(0xFFFCA5A5).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.30f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = "本关规则与术语", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                if (hasActiveChallenges) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 1.dp, y = (-1).dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .border(1.dp, Color(0xFF1F2937), CircleShape)
                    )
                }
            }

            val isLastHand = handsLeft <= 1
            val submitInteraction = remember { MutableInteractionSource() }
            val submitPressed by submitInteraction.collectIsPressedAsState()
            val submitScale by animateFloatAsState(
                targetValue = if (submitPressed) 0.94f else 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
                label = "table_submit_press"
            )
            val isZeroEndHand = !canSubmit && isLastHand
            val submitBorder = when {
                willClearStage -> Color(0xFFFDE047)
                isZeroEndHand -> Color(0xFFFCA5A5)
                isLastHand -> Color(0xFFF87171)
                canSubmit -> SolitaireGlowYellow
                else -> Color.White.copy(alpha = 0.34f)
            }
            val submitBg = when {
                willClearStage -> Color(0xFF059669).copy(alpha = 0.98f)
                isZeroEndHand -> Color(0xFF991B1B).copy(alpha = 0.92f)
                canSubmit -> Color(0xFF10B981).copy(alpha = 0.90f)
                else -> Color.White.copy(alpha = 0.14f)
            }
            Row(
                modifier = Modifier
                    .height(42.dp)
                    .graphicsLayer {
                        scaleX = submitScale
                        scaleY = submitScale
                    }
                    .shadow(if (willClearStage) 9.dp else if (canSubmit) 5.dp else 0.dp, CircleShape)
                    .clip(CircleShape)
                    .background(submitBg)
                    .border(if (willClearStage) 1.8.dp else 1.3.dp, submitBorder, CircleShape)
                    .clickable(
                        interactionSource = submitInteraction,
                        indication = null
                    ) {
                        barHaptic.performHapticFeedback(
                            if (willClearStage) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                        )
                        onSubmit()
                    }
                    .padding(horizontal = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = when {
                        canSubmit -> "+${SolitaireRoguelikeEngine.formatScore(previewTotalScore)}"
                        isZeroEndHand -> "结束"
                        else -> "重发"
                    },
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    color = if (willClearStage) Color(0xFFFEF9C3) else Color.White,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "·$handsLeft",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isLastHand && !willClearStage) Color(0xFFFECACA) else Color.White.copy(alpha = 0.85f),
                    maxLines = 1
                )
                Icon(
                    imageVector = when {
                        canSubmit -> Icons.Filled.PlayArrow
                        isZeroEndHand -> Icons.Filled.Close
                        else -> Icons.Filled.Refresh
                    },
                    contentDescription = when {
                        canSubmit -> "结算本轮"
                        isZeroEndHand -> "结束本局"
                        else -> "重发牌面"
                    },
                    tint = when {
                        willClearStage -> Color(0xFFFDE047)
                        isZeroEndHand -> Color(0xFFFECACA)
                        else -> Color.White
                    },
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
internal fun SolitaireTableQuickPerkTooltipOverlay(
    tipPerk: SolitaireRoguelikeEngine.PerkId,
    visible: Boolean,
    tipProgress: Float,
    anchor: Offset,
    anchorSize: androidx.compose.ui.unit.IntSize,
    onDismiss: () -> Unit
) {
    val density = LocalDensity.current
    val catColor = perkCategoryColor(tipPerk.category)
    val tipAlpha = tipProgress.coerceIn(0f, 1f)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(90f)
            .background(Color.Black.copy(alpha = 0.22f * tipAlpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        val screenWPx = constraints.maxWidth.toFloat()
        val sideMarginPx = with(density) { 12.dp.toPx() }
        val tipWidthDp = (maxWidth - 24.dp).coerceAtMost(260.dp)
        val tipWidthPx = with(density) { tipWidthDp.toPx() }
        val gapPx = with(density) { 6.dp.toPx() }
        val arrowWPx = with(density) { 14.dp.toPx() }
        val arrowHPx = with(density) { 7.dp.toPx() }

        val anchorCenterX = anchor.x + (anchorSize.width.coerceAtLeast(1) / 2f)
        val anchorBottomY = anchor.y + anchorSize.height.coerceAtLeast(1)
        val tipLeftPx = (anchorCenterX - tipWidthPx / 2f)
            .coerceIn(sideMarginPx, (screenWPx - tipWidthPx - sideMarginPx).coerceAtLeast(sideMarginPx))
        val tipTopPx = anchorBottomY + gapPx
        val arrowCenterInTipPx = (anchorCenterX - tipLeftPx)
            .coerceIn(
                with(density) { 20.dp.toPx() },
                (tipWidthPx - with(density) { 20.dp.toPx() }).coerceAtLeast(with(density) { 20.dp.toPx() })
            )
        val arrowFractionX = (arrowCenterInTipPx / tipWidthPx.coerceAtLeast(1f)).coerceIn(0.08f, 0.92f)

        SolitaireAnchoredTooltipMotion(
            visible = visible,
            progress = tipProgress,
            pivotFractionX = arrowFractionX,
            belowAnchor = true,
            modifier = Modifier
                .offset { IntOffset(tipLeftPx.roundToInt(), tipTopPx.roundToInt()) }
                .width(tipWidthDp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                ) {
                    val tri = androidx.compose.ui.graphics.Path().apply {
                        moveTo(arrowCenterInTipPx - arrowWPx / 2f, arrowHPx)
                        lineTo(arrowCenterInTipPx, 0f)
                        lineTo(arrowCenterInTipPx + arrowWPx / 2f, arrowHPx)
                        close()
                    }
                    drawPath(tri, color = Color(0xF51A1D24))
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(14.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xF51A1D24))
                        .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = tipPerk.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(catColor)
                                .padding(horizontal = 6.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = tipPerk.category,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = tipPerk.desc,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                    Text(
                        text = "点按空白处关闭 · 单击放大或出售",
                        fontSize = 9.5.sp,
                        color = Color.White.copy(alpha = 0.50f)
                    )
                }
            }
        }
    }
}

@Composable
internal fun SolitaireTableDrawPileSlot(
    run: SolitaireRoguelikeEngine.RunState,
    cardBackColor: Color,
    fastMode: Boolean,
    reduceMotion: Boolean,
    onDrawCard: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val recycleSpin = remember { Animatable(0f) }
    val shuffleWobbleX = remember { Animatable(0f) }
    val shuffleWobbleRot = remember { Animatable(0f) }
            // Draw Pile (blue geometric back with stacked thickness & count pill, spring press bounce)
            val drawInteraction = remember { MutableInteractionSource() }
            val drawPressed by drawInteraction.collectIsPressedAsState()
            val drawScale by animateFloatAsState(
                targetValue = if (drawPressed && !reduceMotion) 0.91f else 1f,
                animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.62f, stiffness = 480f),
                label = "draw_pile_press_scale"
            )
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = shuffleWobbleX.value
                        rotationZ = shuffleWobbleRot.value
                    }
                    .scale(drawScale)
                    .clickable(
                        enabled = true,
                        interactionSource = drawInteraction,
                        indication = null
                    ) {
                        if (run.stock.isEmpty() && run.waste.size > 1 && SolitaireRoguelikeEngine.drawCard(run) != run) {
                            if (!reduceMotion) {
                                scope.launch {
                                    recycleSpin.snapTo(0f)
                                    recycleSpin.animateTo(
                                        360f,
                                        animationSpec = spring(
                                            dampingRatio = 0.62f,
                                            stiffness = if (fastMode) 520f else 240f
                                        )
                                    )
                                }
                                scope.launch {
                                    val stepMs = if (fastMode) 35 else 55
                                    shuffleWobbleX.animateTo(-7f, tween(stepMs))
                                    shuffleWobbleX.animateTo(7f, tween(stepMs))
                                    shuffleWobbleX.animateTo(-4f, tween(stepMs))
                                    shuffleWobbleX.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = 520f))
                                }
                                scope.launch {
                                    val stepMs = if (fastMode) 35 else 55
                                    shuffleWobbleRot.animateTo(-6f, tween(stepMs))
                                    shuffleWobbleRot.animateTo(6f, tween(stepMs))
                                    shuffleWobbleRot.animateTo(-3f, tween(stepMs))
                                    shuffleWobbleRot.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = 520f))
                                }
                            }
                        }
                        onDrawCard()
                    },
                contentAlignment = Alignment.Center
            ) {
                if (run.stock.isNotEmpty()) {
                    SolitaireBlueCardBack(
                        modifier = Modifier.fillMaxSize(),
                        stackLayers = (run.stock.size).coerceIn(1, 3),
                        badgeCount = run.stock.size,
                        backColor = cardBackColor
                    )
                } else {
                    val canRecycle = run.waste.size > 1 && (!run.limitReshuffles || run.coins >= SolitaireRoguelikeEngine.nextReshuffleCost(run))
                    val recycleShape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp)
                            .clip(recycleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = if (canRecycle) {
                                        listOf(
                                            Color.White.copy(alpha = 0.24f),
                                            Color.White.copy(alpha = 0.11f)
                                        )
                                    } else {
                                        listOf(
                                            Color.Black.copy(alpha = 0.18f),
                                            Color.Black.copy(alpha = 0.12f)
                                        )
                                    }
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    colors = if (canRecycle) {
                                        listOf(
                                            Color.White.copy(alpha = 0.44f),
                                            Color.White.copy(alpha = 0.16f)
                                        )
                                    } else {
                                        listOf(
                                            Color.White.copy(alpha = 0.18f),
                                            Color.White.copy(alpha = 0.08f)
                                        )
                                    }
                                ),
                                shape = recycleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = "重洗",
                                tint = Color.White.copy(alpha = if (canRecycle) 0.96f else 0.45f),
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = recycleSpin.value }
                            )
                            if (canRecycle) {
                                Text(
                                    "重洗",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }
                if (run.limitReshuffles) {
                    val freeLeft = (2 - run.reshufflesUsedThisStage).coerceAtLeast(0)
                    val nextCost = SolitaireRoguelikeEngine.nextReshuffleCost(run)
                    val badgeBg = when {
                        freeLeft > 0 -> Color(0xFF0F172A).copy(alpha = 0.90f)
                        run.coins >= nextCost -> Color(0xFFF59E0B)
                        else -> Color(0xFFDC2626)
                    }
                    val badgeText = if (freeLeft > 0) "免$freeLeft" else "${nextCost}金"
                    val badgeFg = if (freeLeft > 0) SolitaireGlowYellow else Color(0xFF1F2422)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-2).dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeBg)
                            .border(0.9.dp, Color.White.copy(alpha = 0.40f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (freeLeft == 0 && run.coins < nextCost) Color.White else badgeFg
                        )
                    }
                }
            }
}

@Composable
internal fun SolitaireTableTableauArea(
    run: SolitaireRoguelikeEngine.RunState,
    preview: SolitaireRoguelikeEngine.ScoreBreakdown,
    selection: SolitaireRoguelikeEngine.Selection?,
    selectedCard: SolitaireRoguelikeEngine.Card?,
    scoringCardIds: Set<Int>,
    moveStartOffsetByCard: Map<Int, Pair<Int, Int>>,
    newlyFlippedIds: Set<Int>,
    flyingCountByCol: MutableMap<Int, Int>,
    compactStacks: Boolean,
    fastMode: Boolean,
    reduceMotion: Boolean,
    vfxEnabled: Boolean,
    isPlaybackActive: Boolean,
    stageDealProgress: Float,
    rejectedColIndex: Int?,
    rejectedShakeX: Float,
    lastItemCast: Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>?,
    forgedResonanceRank: Int?,
    forgeSheenProgress: Float,
    activeDragCol: Int?,
    activeDragStartRow: Int?,
    draggingCard: SolitaireRoguelikeEngine.Card?,
    hoverDropCol: Int?,
    sharedStackDragX: Animatable<Float, *>,
    sharedStackDragY: Animatable<Float, *>,
    sharedStackDragScale: Animatable<Float, *>,
    cardBackColor: Color,
    eyeTargetInRoot: Offset?,
    hoverItemTargetCardId: Int?,
    tableOriginInRoot: Offset,
    cardPositions: MutableMap<Int, Offset>,
    itemCardBoundsInRoot: MutableMap<Int, androidx.compose.ui.geometry.Rect>,
    itemCardSelectionById: MutableMap<Int, SolitaireRoguelikeEngine.Selection>,
    onTableauBounds: (Float, Float) -> Unit,
    onStartStackDrag: (Int, Int, SolitaireRoguelikeEngine.Card) -> Unit,
    onGlobalDragPos: (Offset?) -> Unit,
    onHoverDropCol: (Int?) -> Unit,
    onClearDrag: () -> Unit,
    onClearActiveStack: (Int, Int) -> Unit,
    onClearActiveStackImmediate: () -> Unit,
    onDirectMove: (SolitaireRoguelikeEngine.Selection, Int) -> Unit,
    onColumnTap: (Int, Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
        // --- Layer 3: Main 6-Column Tableau with Live Height Bonus Dashed Lines ---
        var prevSolitaireCount by remember(run.stage) { mutableStateOf(preview.solitaireCount) }
        var prevPerfectBoard by remember(run.stage) { mutableStateOf(preview.isPerfectBoard) }
        var bonusMilestoneToast by remember(run.stage) { mutableStateOf<Triple<String, Color, Color>?>(null) }
        var bonusToastTick by remember(run.stage) { mutableStateOf(0) }
        val bonusToastProgress = remember(run.stage) { Animatable(1f) }
        LaunchedEffect(preview.solitaireCount, preview.isPerfectBoard, isPlaybackActive) {
            val curSol = preview.solitaireCount
            val curPerf = preview.isPerfectBoard
            val gainedSol = curSol > prevSolitaireCount
            val gainedPerf = curPerf && !prevPerfectBoard
            prevSolitaireCount = curSol
            prevPerfectBoard = curPerf
            if (!isPlaybackActive && (gainedSol || gainedPerf)) {
                bonusMilestoneToast = when {
                    gainedPerf -> Triple(
                        "✦ 全盘完美匹配 总分 1.25x · +3金",
                        Color(0xFF047857),
                        Color(0xFF6EE7B7)
                    )
                    curSol >= 2 -> Triple(
                        "★ ${curSol}条完整接龙 列倍率 1.5x · +${curSol * 2}金",
                        Color(0xFFB45309),
                        Color(0xFFFDE047)
                    )
                    else -> Triple(
                        "★ 完整接龙（13+连）列倍率 1.5x",
                        Color(0xFFB45309),
                        Color(0xFFFDE047)
                    )
                }
                bonusToastTick++
            }
        }
        LaunchedEffect(bonusToastTick, run.stage) {
            if (bonusToastTick == 0) return@LaunchedEffect
            bonusToastProgress.snapTo(0f)
            val dur = when {
                reduceMotion -> 900
                fastMode -> 1050
                else -> 1450
            }
            bonusToastProgress.animateTo(1f, tween(durationMillis = dur))
            bonusMilestoneToast = null
        }
        val tierScale = SolitaireRoguelikeEngine.heightTierScale(run)
        val heightTiers = SolitaireRoguelikeEngine.HEIGHT_BONUS_TIERS.map { tier ->
            Triple(
                tier.yFraction,
                tier.minLength,
                "+${SolitaireRoguelikeEngine.formatMult(tier.baseAddBonus * tierScale)}x"
            )
        }
        var prevMaxChainLen by remember(run.stage) { mutableStateOf(preview.maxChainLength) }
        var burstTierInfo by remember(run.stage) { mutableStateOf<Triple<Int, String, Float>?>(null) }
        var tierBurstTick by remember(run.stage) { mutableStateOf(0) }
        val tierBurstProgress = remember(run.stage) { Animatable(1f) }
        LaunchedEffect(preview.maxChainLength, reduceMotion) {
            val cur = preview.maxChainLength
            val crossed = heightTiers.lastOrNull { (_, minLen, _) ->
                prevMaxChainLen < minLen && cur >= minLen
            }
            prevMaxChainLen = cur
            if (crossed != null && !reduceMotion) {
                val longestCol = run.tableau.indices.maxByOrNull { cIdx ->
                    val col = run.tableau[cIdx]
                    var best = 0
                    var s = 0
                    while (s < col.size) {
                        if (col[s].faceUp && SolitaireRoguelikeEngine.isMovableStack(col, s, run.allPerks, run.activeChallenges)) {
                            best = maxOf(best, col.size - s)
                        }
                        s++
                    }
                    best
                } ?: 2
                val colFrac = ((longestCol + 0.5f) / 6f).coerceIn(0.12f, 0.88f)
                burstTierInfo = Triple(crossed.second, crossed.third, colFrac)
                tierBurstTick++
            }
        }
        LaunchedEffect(tierBurstTick, run.stage) {
            if (tierBurstTick == 0) return@LaunchedEffect
            tierBurstProgress.snapTo(0f)
            tierBurstProgress.animateTo(1f, tween(durationMillis = if (fastMode) 560 else 860))
            burstTierInfo = null
        }
        BoxWithConstraints(
            modifier = modifier
                .zIndex(if (activeDragCol != null || flyingCountByCol.values.any { it > 0 }) 25f else 2f)
                .onGloballyPositioned { coords ->
                    onTableauBounds(coords.positionInRoot().x, coords.size.width.toFloat())
                }
        ) {
            val tierCardH = 74.dp
            val tierColTopPad = 2.dp
            val tierIdealStep = if (compactStacks) 17.dp else 24.dp
            val containerH = maxHeight.coerceAtLeast(1.dp)
            val resolvedHeightTiers = heightTiers.map { (_, minLen, bonus) ->
                val targetYDp = (tierColTopPad + tierIdealStep * minLen + tierCardH)
                    .coerceIn(tierCardH, (containerH - 8.dp).coerceAtLeast(tierCardH))
                val frac = (targetYDp / containerH).coerceIn(0.05f, 0.98f)
                Triple(frac, minLen, bonus)
            }
            // Horizontal dashed stack-height bonus lines behind the tableau (glow yellow when reached!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                resolvedHeightTiers.forEach { (frac, minLen, _) ->
                    val reached = preview.maxChainLength >= minLen
                    val y = size.height * frac
                    drawLine(
                        color = if (reached) SolitaireGlowYellow.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.22f),
                        start = Offset(0f, y),
                        end = Offset(size.width - 42f, y),
                        strokeWidth = if (reached) 2.4f else 1.6f,
                        pathEffect = dash
                    )
                }
            }
            // Crossing particle burst & floating "×2.5 / ×7 / ×16 倍率!" pill when stack clears a height line
            val activeBurst = burstTierInfo
            val bp = tierBurstProgress.value
            if (activeBurst != null && bp < 0.99f) {
                val tierTriple = resolvedHeightTiers.firstOrNull { it.second == activeBurst.first }
                if (tierTriple != null) {
                    HeightTierBurstOverlay(
                        bFrac = tierTriple.first,
                        bonusText = activeBurst.second,
                        bp = bp,
                        triggerColFrac = activeBurst.third
                    )
                }
            }
            // Transient zero-height milestone badge (solitaire(ish)-style pop-up, never squeezes tableau)
            val activeMilestone = bonusMilestoneToast
            val mp = bonusToastProgress.value
            if (activeMilestone != null && mp < 0.99f) {
                val toastAlpha = when {
                    mp < 0.14f -> (mp / 0.14f).coerceIn(0f, 1f)
                    mp > 0.76f -> ((1f - mp) / 0.24f).coerceIn(0f, 1f)
                    else -> 1f
                }
                val toastScale = if (mp < 0.16f) 0.84f + 0.16f * (mp / 0.16f) else 1f
                val toastSlideY = -10f * mp
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                        .zIndex(85f)
                        .graphicsLayer {
                            alpha = toastAlpha
                            scaleX = toastScale
                            scaleY = toastScale
                            translationY = toastSlideY
                            rotationZ = -1.2f
                        }
                        .shadow(6.dp, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .background(activeMilestone.second.copy(alpha = 0.94f))
                        .border(1.2.dp, activeMilestone.third, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = activeMilestone.first,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFFFBEB),
                        maxLines = 1
                    )
                }
            }
            // Right-side bonus tier labels (elastic bounce on milestone reached!)
            resolvedHeightTiers.forEach { (frac, minLen, bonus) ->
                val reached = preview.maxChainLength >= minLen
                val tierPop by animateFloatAsState(
                    targetValue = if (reached) 1.18f else 1f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 360f),
                    label = "tier_pop_$minLen"
                )
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = bonus,
                        fontSize = if (reached) 10.5.sp else 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (reached) SolitaireGlowYellow else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(y = maxHeight * frac - 7.dp)
                            .graphicsLayer {
                                scaleX = tierPop
                                scaleY = tierPop
                            }
                    )
                }
            }

            // 6 Vertical Playing Columns
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (c in 0 until 6) {
                    val col = run.tableau[c]
                    val isLockedCol = run.lockedColumnIndex == c
                    val activeDropSource = draggingCard ?: selectedCard
                    val isSourceCol = if (draggingCard != null) activeDragCol == c else (selection?.fromWaste == false && selection.colIndex == c)
                    val canDropHere = !isLockedCol && activeDropSource != null &&
                        !isSourceCol &&
                        SolitaireRoguelikeEngine.canStackOn(activeDropSource, col.lastOrNull(), run.allPerks, run.activeChallenges)
                    val isHoveredValid = canDropHere && hoverDropCol == c
                    val colChainLenForBorder = col.count { it.id in scoringCardIds }
                    val crossedHeightTier = colChainLenForBorder >= 4
                    val colGlow by animateColorAsState(
                        targetValue = when {
                            isLockedCol -> Color(0xFFF87171)
                            isHoveredValid -> Color(0xFFFFF066)
                            canDropHere -> SolitaireGlowYellow.copy(alpha = 0.82f)
                            crossedHeightTier -> SolitaireGlowYellow.copy(alpha = 0.90f)
                            else -> Color.Transparent
                        },
                        animationSpec = tween(120),
                        label = "col_glow"
                    )

                    val colBorderWidth = when {
                        isHoveredValid -> 2.2.dp
                        canDropHere || isLockedCol || crossedHeightTier -> 1.6.dp
                        else -> 0.dp
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                if (rejectedColIndex == c) {
                                    translationX = rejectedShakeX * density.density
                                }
                            }
                            .zIndex(
                                when {
                                    activeDragCol == c -> 40f
                                    (flyingCountByCol[c] ?: 0) > 0 -> 30f
                                    selection?.fromWaste == false && selection.colIndex == c -> 20f
                                    else -> 0f
                                }
                            )
                            .background(
                                color = when {
                                    isLockedCol -> Color(0xFFEF4444).copy(alpha = 0.16f)
                                    isHoveredValid -> SolitaireGlowYellow.copy(alpha = 0.28f)
                                    canDropHere -> SolitaireGlowYellow.copy(alpha = 0.14f)
                                    else -> Color.Black.copy(alpha = 0.10f)
                                },
                                shape = RoundedCornerShape(9.dp)
                            )
                            .drawBehind {
                                if (colBorderWidth > 0.dp && colGlow.alpha > 0f) {
                                    val strokePx = colBorderWidth.toPx()
                                    val half = strokePx / 2f
                                    val radius = (9.dp.toPx() - half).coerceAtLeast(0f)
                                    drawRoundRect(
                                        color = colGlow,
                                        topLeft = Offset(half, half),
                                        size = Size(
                                            (size.width - strokePx).coerceAtLeast(0f),
                                            (size.height - strokePx).coerceAtLeast(0f)
                                        ),
                                        cornerRadius = CornerRadius(radius, radius),
                                        style = Stroke(width = strokePx)
                                    )
                                }
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onColumnTap(c, null) }
                            .graphicsLayer {
                                if (stageDealProgress < 0.99f) {
                                    val colT = ((stageDealProgress - c * 0.065f) / 0.60f).coerceIn(0f, 1f)
                                    val inv = 1f - colT
                                    val easeInv = inv * inv * inv
                                    translationX = -easeInv * (c * 24f + 16f)
                                    translationY = -easeInv * 76f
                                    alpha = (0.25f + 0.75f * colT).coerceIn(0f, 1f)
                                }
                            }
                            .padding(2.dp)
                    ) {
                        if (canDropHere) {
                            val movingLen = when {
                                draggingCard != null && activeDragCol != null && activeDragStartRow != null -> {
                                    val dCol = activeDragCol
                                    val dRow = activeDragStartRow
                                    if (dCol in run.tableau.indices) {
                                        (run.tableau[dCol].size - dRow).coerceAtLeast(1)
                                    } else 1
                                }
                                draggingCard != null -> 1
                                selection != null && !selection.fromWaste && selection.colIndex in run.tableau.indices ->
                                    (run.tableau[selection.colIndex].size - selection.startRow).coerceAtLeast(1)
                                else -> 1
                            }
                            var existingTailLen = 0
                            if (col.isNotEmpty() && col.last().faceUp) {
                                existingTailLen = 1
                                var k = col.lastIndex - 1
                                while (k >= 0 && col[k].faceUp &&
                                    SolitaireRoguelikeEngine.canStackOn(col[k + 1], col[k], run.allPerks, run.activeChallenges)
                                ) {
                                    existingTailLen++
                                    k--
                                }
                            }
                            val projectedLen = existingTailLen + movingLen
                            val tierBadge = if (projectedLen >= 4) {
                                val projectedBonus = SolitaireRoguelikeEngine.stackBonusForLength(projectedLen, tierScale) *
                                    if (projectedLen >= 13) 1.5 else 1.0
                                "${SolitaireRoguelikeEngine.formatMult(projectedBonus)}x"
                            } else null
                            val crossesTier = SolitaireRoguelikeEngine.HEIGHT_BONUS_TIERS.any { tier ->
                                projectedLen >= tier.minLength && existingTailLen < tier.minLength
                            }
                            SolitaireColumnDropRibbon(
                                projectedChainLen = projectedLen,
                                crossesTier = crossesTier,
                                tierBadge = tierBadge,
                                isHovered = isHoveredValid,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .zIndex(60f)
                                    .offset(y = (-6).dp)
                            )
                        }
                        if (isLockedCol) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "锁定",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp).size(18.dp)
                            )
                        } else if (col.isEmpty()) {
                            Column(
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                val emptyLabel = when {
                                    SolitaireRoguelikeEngine.PerkId.ANY_ON_EMPTY in run.allPerks -> "任意"
                                    SolitaireRoguelikeEngine.KingChallenge.ASCENDING_ORDER in run.activeChallenges -> "A"
                                    else -> "K"
                                }
                                Text(
                                    text = emptyLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.45f)
                                )
                                val bossGlyph = bossChallengesGlyph(run.activeChallenges)
                                if (bossGlyph != null) {
                                    Text(
                                        text = bossGlyph,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFFCA5A5).copy(alpha = 0.72f),
                                        maxLines = 1,
                                        softWrap = false,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val cardH = 74.dp
                                val colPitchPx = with(density) { (maxWidth + 4.dp).toPx() }
                                val maxOffset = (maxHeight - cardH).coerceAtLeast(0.dp)
                                // 74.dp card has ~26.dp colored rank/suit header; 24.dp lands flush on the divider line
                                // and adaptively shrinks down to 6.dp as a column's chain grows longer.
                                val idealStep = if (compactStacks) 17.dp else 24.dp
                                val stepDp = if (col.size <= 1) 0.dp else {
                                    val fitStep = maxOffset / (col.size - 1)
                                    fitStep.coerceIn(6.dp, idealStep)
                                }
                                col.forEachIndexed { r, card ->
                                    key(card.id) {
                                        SolitaireTableTableauCard(
                                            run = run,
                                            col = col,
                                            c = c,
                                            r = r,
                                            card = card,
                                            cardH = cardH,
                                            stepDp = stepDp,
                                            colPitchPx = colPitchPx,
                                            isLockedCol = isLockedCol,
                                            selection = selection,
                                            scoringCardIds = scoringCardIds,
                                            moveHint = moveStartOffsetByCard[card.id],
                                            justFlipped = card.id in newlyFlippedIds,
                                            flyingCountByCol = flyingCountByCol,
                                            fastMode = fastMode,
                                            reduceMotion = reduceMotion,
                                            lastItemCast = lastItemCast,
                                            forgedResonanceRank = forgedResonanceRank,
                                            forgeSheenProgress = forgeSheenProgress,
                                            activeDragCol = activeDragCol,
                                            activeDragStartRow = activeDragStartRow,
                                            sharedStackDragX = sharedStackDragX,
                                            sharedStackDragY = sharedStackDragY,
                                            sharedStackDragScale = sharedStackDragScale,
                                            cardBackColor = cardBackColor,
                                            eyeTargetInRoot = eyeTargetInRoot,
                                            hoverItemTargetCardId = hoverItemTargetCardId,
                                            tableOriginInRoot = tableOriginInRoot,
                                            cardPositions = cardPositions,
                                            itemCardBoundsInRoot = itemCardBoundsInRoot,
                                            itemCardSelectionById = itemCardSelectionById,
                                            isPlaybackActive = isPlaybackActive,
                                            onStartStackDrag = onStartStackDrag,
                                            onGlobalDragPos = onGlobalDragPos,
                                            onHoverDropCol = onHoverDropCol,
                                            onClearDrag = onClearDrag,
                                            onClearActiveStack = onClearActiveStack,
                                            onClearActiveStackImmediate = onClearActiveStackImmediate,
                                            onDirectMove = onDirectMove,
                                            onColumnTap = onColumnTap
                                        )
                                    }
                                }
                                val colChainLen = col.count { it.id in scoringCardIds }
                                var prevColChainLen by remember(c, run.stage) { mutableIntStateOf(colChainLen) }
                                val chainRippleProgress = remember(c, run.stage) { Animatable(1f) }
                                LaunchedEffect(colChainLen, vfxEnabled, reduceMotion) {
                                    if (colChainLen > prevColChainLen && colChainLen >= 2 && vfxEnabled && !reduceMotion) {
                                        chainRippleProgress.snapTo(0f)
                                        chainRippleProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(if (fastMode) 260 else 440, easing = FastOutSlowInEasing)
                                        )
                                    }
                                    prevColChainLen = colChainLen
                                }
                                if (chainRippleProgress.value < 0.99f && colChainLen >= 2) {
                                    val firstScoringIdx = col.indexOfFirst { it.id in scoringCardIds }.coerceAtLeast(0)
                                    val lastScoringIdx = col.indexOfLast { it.id in scoringCardIds }.coerceAtLeast(firstScoringIdx)
                                    val sweepTopPx = with(density) { (stepDp * firstScoringIdx).toPx() }
                                    val sweepBottomPx = with(density) { (stepDp * lastScoringIdx + cardH).toPx() }
                                    val isTierChain = colChainLen >= 4
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .zIndex(18f)
                                    ) {
                                        val p = chainRippleProgress.value
                                        val spanH = (sweepBottomPx - sweepTopPx).coerceAtLeast(1f)
                                        val bandH = (spanH * 0.34f).coerceIn(24.dp.toPx(), 72.dp.toPx())
                                        val centerY = sweepTopPx + spanH * p
                                        val envAlpha = sin(p * PI.toFloat()).coerceIn(0f, 1f)
                                        val coreColor = if (isTierChain) Color(0xFFFFFBEB) else SolitaireGlowYellow
                                        val glowColor = if (isTierChain) SolitaireGlowYellow else Color(0xFFFDE047)
                                        drawRoundRect(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    glowColor.copy(alpha = 0.55f * envAlpha),
                                                    coreColor.copy(alpha = 0.82f * envAlpha),
                                                    glowColor.copy(alpha = 0.45f * envAlpha),
                                                    Color.Transparent
                                                ),
                                                startY = centerY - bandH * 0.5f,
                                                endY = centerY + bandH * 0.5f
                                            ),
                                            topLeft = Offset(1.dp.toPx(), (centerY - bandH * 0.5f).coerceAtLeast(sweepTopPx)),
                                            size = Size(
                                                width = (size.width - 2.dp.toPx()).coerceAtLeast(1f),
                                                height = bandH.coerceAtMost(sweepBottomPx - sweepTopPx)
                                            ),
                                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                        )
                                        drawRoundRect(
                                            color = coreColor.copy(alpha = 0.65f * envAlpha),
                                            topLeft = Offset(0.5.dp.toPx(), sweepTopPx),
                                            size = Size((size.width - 1.dp.toPx()).coerceAtLeast(1f), spanH),
                                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                            style = Stroke(width = if (isTierChain) 2.5.dp.toPx() else 2.0.dp.toPx())
                                        )
                                    }
                                }
                                if (col.size >= 8 && stepDp < 18.dp) {
                                    Text(
                                        text = "+${col.size}",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = SolitaireGlowYellow,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 2.dp, bottom = 15.dp)
                                            .zIndex(25f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Chain multiplier labels rendered in an overlay Row above column borders/cards so text is never occluded
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 2.dp)
                    .zIndex(50f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (c in 0 until 6) {
                    val col = run.tableau[c]
                    val colChainLen = col.count { it.id in scoringCardIds }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        if (colChainLen >= 2 && stageDealProgress >= 0.99f) {
                            val liveStackBonus = preview.stacks.firstOrNull { it.colIndex == c }?.stackBonus
                                ?: SolitaireRoguelikeEngine.stackBonusForLength(colChainLen, tierScale)
                            val bonusLabel = if (colChainLen >= 4 || liveStackBonus > 1.001) {
                                "${SolitaireRoguelikeEngine.formatMult(liveStackBonus)}x"
                            } else null
                            val chainLabelText = if (bonusLabel != null) "${colChainLen}连 $bonusLabel" else "${colChainLen}连"
                            val labelFontSize = when {
                                chainLabelText.length >= 10 -> 8.5.sp
                                chainLabelText.length >= 8 -> 9.2.sp
                                chainLabelText.length >= 7 -> 10.2.sp
                                else -> 11.5.sp
                            }
                            val labelLetterSpacing = if (chainLabelText.length >= 9) (-0.3).sp else 0.sp
                            Box(
                                modifier = Modifier
                                    .wrapContentWidth(unbounded = true)
                                    .padding(bottom = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chainLabelText,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = TextStyle(
                                        fontSize = labelFontSize,
                                        letterSpacing = labelLetterSpacing,
                                        fontWeight = FontWeight.Black,
                                        color = SolitaireGlowYellow,
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = 0.35f),
                                            offset = Offset(0f, 1f),
                                            blurRadius = 2.5f
                                        ),
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
}

@Composable
internal fun SolitaireTableWasteSlot(
    run: SolitaireRoguelikeEngine.RunState,
    selection: SolitaireRoguelikeEngine.Selection?,
    isPlaybackActive: Boolean,
    fastMode: Boolean,
    reduceMotion: Boolean,
    lastItemCast: Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>?,
    hoverItemTargetCardId: Int?,
    hoverReshuffleTable: Boolean,
    globalDragPosInRoot: Offset?,
    draggingItem: SolitaireRoguelikeEngine.PowerItemType?,
    draggingItemPosInRoot: Offset,
    tableauLeftPx: Float,
    tableauWidthPx: Float,
    tableOriginInRoot: Offset,
    forgedResonanceRank: Int?,
    forgeSheenProgress: Float,
    itemCardBoundsInRoot: MutableMap<Int, androidx.compose.ui.geometry.Rect>,
    itemCardSelectionById: MutableMap<Int, SolitaireRoguelikeEngine.Selection>,
    onWasteAnchor: (Float, Float) -> Unit,
    onDraggingState: (Boolean, SolitaireRoguelikeEngine.Card?) -> Unit,
    onGlobalDragPos: (Offset?) -> Unit,
    onHoverDropCol: (Int?) -> Unit,
    onDirectMove: (SolitaireRoguelikeEngine.Selection, Int) -> Unit,
    onSelectWasteIndex: (Int) -> Unit
) {
    val density = LocalDensity.current
            // Waste Card Slot (3D slide-flip deal-in + item cast reaction)
            val wasteTop = run.waste.lastOrNull()
            val wasteSelected = selection?.fromWaste == true
            val wastePopAnim = remember { Animatable(1f) }
            val wasteSlideX = remember { Animatable(0f) }
            val wasteFlipY = remember { Animatable(0f) }
            val wasteCastY = remember { Animatable(0f) }
            LaunchedEffect(wasteTop?.id, reduceMotion) {
                if (wasteTop != null) {
                    if (reduceMotion) {
                        wastePopAnim.snapTo(1f)
                        wasteSlideX.snapTo(0f)
                        wasteFlipY.snapTo(0f)
                        return@LaunchedEffect
                    }
                    val stiff = if (fastMode) 900f else 420f
                    wastePopAnim.snapTo(0.86f)
                    wasteSlideX.snapTo(with(density) { (-34).dp.toPx() })
                    wasteFlipY.snapTo(-58f)
                    launch { wasteSlideX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = stiff)) }
                    launch { wasteFlipY.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = stiff)) }
                    wastePopAnim.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = stiff))
                }
            }
            LaunchedEffect(lastItemCast?.third, reduceMotion) {
                if (reduceMotion) return@LaunchedEffect
                val cast = lastItemCast ?: return@LaunchedEffect
                if (wasteTop != null && cast.second == wasteTop.id) {
                    val stiff = if (fastMode) 820f else 380f
                    when (cast.first) {
                        SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> {
                            wasteFlipY.snapTo(180f)
                            wasteFlipY.animateTo(0f, tween(if (fastMode) 180 else 320))
                        }
                        SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> {
                            wasteCastY.snapTo(with(density) { (-14).dp.toPx() })
                            wasteCastY.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = stiff))
                        }
                        SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> {
                            wasteCastY.snapTo(with(density) { 14.dp.toPx() })
                            wasteCastY.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = stiff))
                        }
                        else -> {
                            wastePopAnim.snapTo(1.30f)
                            wastePopAnim.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = stiff))
                        }
                    }
                }
            }
            SolitaireTopDeckDropCells(
                run = run,
                selection = selection,
                isPlaybackActive = isPlaybackActive,
                fastMode = fastMode,
                reduceMotion = reduceMotion,
                hoverItemTargetCardId = hoverItemTargetCardId,
                hoverReshuffleTable = hoverReshuffleTable,
                globalDragPosInRoot = globalDragPosInRoot,
                draggingItem = draggingItem,
                draggingItemPosInRoot = draggingItemPosInRoot,
                tableauLeftPx = tableauLeftPx,
                tableauWidthPx = tableauWidthPx,
                tableOriginInRoot = tableOriginInRoot,
                wasteSlideX = wasteSlideX,
                wasteCastY = wasteCastY,
                wasteFlipY = wasteFlipY,
                wastePopAnim = wastePopAnim,
                forgedResonanceRank = forgedResonanceRank,
                forgeSheenProgress = forgeSheenProgress,
                itemCardBoundsInRoot = itemCardBoundsInRoot,
                itemCardSelectionById = itemCardSelectionById,
                onWasteAnchor = onWasteAnchor,
                onDraggingState = onDraggingState,
                onGlobalDragPos = onGlobalDragPos,
                onHoverDropCol = onHoverDropCol,
                onDirectMove = onDirectMove,
                onSelectWasteIndex = onSelectWasteIndex
            )
}

@Composable
internal fun SolitaireTableDeadlockToast(
    hasValidMove: Boolean,
    canSubmit: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
        // --- Floating Deadlock Toast Overlay (zero layout shift on tableau) ---
        val statusPillText = if (!hasValidMove && !canSubmit) "无合法移动，可使用道具或点击「重发」" else null
        var lastStatusPillText by remember { mutableStateOf("") }
        if (statusPillText != null) {
            lastStatusPillText = statusPillText
        }
        AnimatedVisibility(
            visible = statusPillText != null,
            enter = if (reduceMotion) fadeIn(tween(1)) else fadeIn(tween(150)) + slideInVertically(tween(180)) { it / 2 },
            exit = if (reduceMotion) fadeOut(tween(1)) else fadeOut(tween(140)),
            modifier = modifier
        ) {
            Box(
                modifier = Modifier
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xDC14171F))
                    .border(
                        width = 0.8.dp,
                        color = SolitaireGlowYellow.copy(alpha = 0.42f),
                        shape = CircleShape
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lastStatusPillText,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireGlowYellow,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                )
            }
        }
}
