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
    canUndo: Boolean,
    lastItemCast: Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>? = null,
    perkPulseTick: Int = 0,
    lastScorePopup: Pair<String, Int>? = null,
    onToggleCompact: () -> Unit,
    onDrawCard: () -> Unit,
    onSelectWaste: () -> Unit,
    onColumnTap: (Int, Int?) -> Unit,
    onOpenScoreDetail: () -> Unit,
    onOpenStageInfo: () -> Unit,
    onUseItem: (SolitaireRoguelikeEngine.PowerItemType) -> Unit,
    onUseItemAtSelection: (SolitaireRoguelikeEngine.PowerItemType, SolitaireRoguelikeEngine.Selection?) -> Unit = { _, _ -> },
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onSellPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onUndo: () -> Unit,
    onToggleFast: () -> Unit,
    onSubmit: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenRules: () -> Unit,
    bgmMuted: Boolean = false,
    onToggleMute: () -> Unit = {},
    onDirectMove: (SolitaireRoguelikeEngine.Selection, Int) -> Unit = { _, _ -> },
    scoreStepSequence: Pair<List<String>, Int>? = null,
    evalPlayback: EvalPlaybackSnapshot? = null,
    onUsePaidAction: (SolitaireRoguelikeEngine.PaidTableAction) -> Unit = {},
    cardPositions: MutableMap<Int, Offset> = mutableMapOf(),
    reduceMotion: Boolean = false,
    selectedHoldIndex: Int? = null,
    onHoldSlotTap: () -> Unit = {},
    onHoldDragToCol: (Int, Int) -> Unit = { _, _ -> },
    onPlaySfx: (SolitaireSfx, Float) -> Unit = { _, _ -> },
    onPlaybackFinished: () -> Unit = {}
) {
    val preview = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
    val hasValidMove = remember(run) { SolitaireRoguelikeEngine.hasAnyValidMove(run) }
    var activeHint by remember(run.tableau, run.waste) { mutableStateOf<SolitaireRoguelikeEngine.HintMove?>(null) }
    var hintMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(activeHint) {
        if (activeHint != null) {
            delay(2800L)
            activeHint = null
        }
    }
    LaunchedEffect(hintMessage) {
        if (hintMessage != null) {
            delay(1800L)
            hintMessage = null
        }
    }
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
    var draggingItemPosInRoot by remember { mutableStateOf(Offset.Zero) }
    var hoverItemTargetCardId by remember { mutableStateOf<Int?>(null) }
    var hoverReshuffleTable by remember { mutableStateOf(false) }
    var returningItem by remember { mutableStateOf<SolitaireRoguelikeEngine.PowerItemType?>(null) }
    var returningItemStart by remember { mutableStateOf(Offset.Zero) }
    var returningItemEnd by remember { mutableStateOf(Offset.Zero) }
    var returningItemTick by remember { mutableStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    // --- P0: Rolling Score Counter + Pulse Scale + Perk Trigger Bounce ---
    val animatedScore = remember(run.stage) { Animatable(run.currentScore.toFloat()) }
    val scorePulseScale = remember { Animatable(1f) }
    LaunchedEffect(run.currentScore) {
        if (run.currentScore.toFloat() != animatedScore.value) {
            val dur = if (fastMode) 180 else 420
            launch {
                scorePulseScale.snapTo(1.16f)
                scorePulseScale.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 360f))
            }
            animatedScore.animateTo(
                targetValue = run.currentScore.toFloat(),
                animationSpec = tween(durationMillis = dur)
            )
        }
    }
    val perkPulseScale = remember { Animatable(1f) }
    LaunchedEffect(perkPulseTick) {
        if (perkPulseTick > 0) {
            perkPulseScale.snapTo(1.22f)
            perkPulseScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 340f))
        }
    }
    val recycleSpin = remember { Animatable(0f) }
    val shuffleWobbleX = remember { Animatable(0f) }
    val shuffleWobbleRot = remember { Animatable(0f) }

    // --- Track card locations & face-down cards so moves fly in and reveals 3D-flip ---
    val prevCardColMap = remember(run.stage) { mutableMapOf<Int, Int>() }
    val prevWasteIds = remember(run.stage) { mutableSetOf<Int>() }
    val prevFaceDownIds = remember(run.stage) { mutableSetOf<Int>() }
    val prevHandsLeftRef = remember(run.stage) { intArrayOf(run.handsLeft) }
    val flyingCountByCol = remember(run.stage) { mutableStateMapOf<Int, Int>() }
    val moveStartOffsetByCard = remember(run.tableau) {
        val isFullRedraw = prevHandsLeftRef[0] != run.handsLeft
        prevHandsLeftRef[0] = run.handsLeft
        val offsets = mutableMapOf<Int, Pair<Int, Int>>() // cardId -> (deltaColHint, fromWasteFlag 1/0)
        if (!isFullRedraw && !reduceMotion) {
            run.tableau.forEachIndexed { colIdx, col ->
                col.forEach { card ->
                    val oldCol = prevCardColMap[card.id]
                    when {
                        oldCol != null && oldCol != colIdx -> offsets[card.id] = (oldCol - colIdx) to 0
                        oldCol == null && card.id in prevWasteIds -> offsets[card.id] = 0 to 1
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
        targetValue = if (draggedPerk != null) rawDragTilt else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
        label = "perk_drag_tilt"
    )
    val smoothDragScale by animateFloatAsState(
        targetValue = when {
            draggedPerk == null -> 1f
            isOverSellZone -> 1.08f
            else -> 1.18f
        },
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "perk_drag_scale"
    )

    // Sell disappear burst state (shrink + spin + gold sparks + rising +refund pill)
    var sellBurst by remember { mutableStateOf<SolitaireSellBurstData?>(null) }
    var sellBurstTick by remember { mutableStateOf(0) }

    // Cancelled perk drag return flight state
    var dragCardSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var returningPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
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
    var idleNudgeCardId by remember { mutableStateOf<Int?>(null) }
    SolitaireIdleNudgeWatcher(
        run = run,
        hasValidMove = hasValidMove,
        isPlaybackActive = isPlaybackActive,
        hasActiveHint = activeHint != null,
        reduceMotion = reduceMotion,
        onNudgeCard = { idleNudgeCardId = it }
    )

    // Live rolling HUD values & per-metric punch/flash animatables (Balatro-style feedback)
    val hudChipsAnim = remember { Animatable(0f) }
    val hudMultAnim = remember { Animatable(1f) }
    val hudXMultAnim = remember { Animatable(1f) }
    val chipsPunch = remember { Animatable(1f) }
    val multPunch = remember { Animatable(1f) }
    val xMultPunch = remember { Animatable(1f) }
    val chipsFlash = remember { Animatable(0f) }
    val multFlash = remember { Animatable(0f) }
    val xMultFlash = remember { Animatable(0f) }
    val mergeScoreFlash = remember { Animatable(0f) }
    val screenShakeX = remember { Animatable(0f) }
    val screenShakeY = remember { Animatable(0f) }
    val perkCentersInTable = remember { mutableMapOf<SolitaireRoguelikeEngine.PerkId, Offset>() }
    var formulaTargetInTable by remember { mutableStateOf(Offset.Zero) }
    val flyingOrbs = remember { mutableStateListOf<SolitaireFlyingOrb>() }
    var flyingOrbSeq by remember { mutableStateOf(0) }
    var clearSparkTick by remember { mutableStateOf(0) }
    var totemRipple by remember { mutableStateOf<SolitaireTotemRipple?>(null) }

    SolitaireTotemRippleWatcher(
        lastItemCast = lastItemCast,
        itemCardBoundsInRoot = itemCardBoundsInRoot,
        tableOriginInRoot = tableOriginInRoot,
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
        isEvalFastHeld = isEvalFastHeld,
        perkCentersInTable = perkCentersInTable,
        formulaTargetInTable = formulaTargetInTable,
        onPlaySfx = onPlaySfx,
        hudChipsAnim = hudChipsAnim,
        hudMultAnim = hudMultAnim,
        hudXMultAnim = hudXMultAnim,
        chipsPunch = chipsPunch,
        multPunch = multPunch,
        xMultPunch = xMultPunch,
        chipsFlash = chipsFlash,
        multFlash = multFlash,
        xMultFlash = xMultFlash,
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
        // --- Layer 1: Top Score Bar (Formula + Huge Score | Target + Stage) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot() - tableOriginInRoot
                        formulaTargetInTable = Offset(
                            pos.x + coords.size.width * 0.5f,
                            pos.y + with(density) { 10.dp.toPx() }
                        )
                    }
                    .clickable(onClick = onOpenScoreDetail)
                    .padding(vertical = 1.dp, horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                val bigScoreColor = androidx.compose.ui.graphics.lerp(Color.White, SolitaireGlowYellow, mergeScoreFlash.value)
                SolitaireLiveScoreFormulaRow(
                    baseChips = if (isEvalRunning) hudChipsAnim.value.toDouble() else preview.baseChips,
                    flatMult = if (isEvalRunning) hudMultAnim.value.toDouble() else preview.flatMult,
                    xMult = if (isEvalRunning) hudXMultAnim.value.toDouble() else preview.xMult,
                    chipsScale = chipsPunch.value,
                    multScale = multPunch.value,
                    xMultScale = xMultPunch.value,
                    chipsFlash = chipsFlash.value,
                    multFlash = multFlash.value,
                    xMultFlash = xMultFlash.value
                )
                Text(
                    text = SolitaireRoguelikeEngine.formatScore(animatedScore.value.toDouble()),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = bigScoreColor,
                    letterSpacing = (-0.5).sp,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scorePulseScale.value
                        scaleY = scorePulseScale.value
                    }
                )
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SolitaireStageOrBossBadge(
                    run = run,
                    hasValidMove = hasValidMove,
                    previewTotalScore = preview.totalScore,
                    maxChainLength = preview.maxChainLength,
                    hintMessage = hintMessage,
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

        // --- Layer 2: Draw Pile (ref 5) + Waste + Overlapping Perk Fan (ref 4) + Compact Toggle ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .zIndex(if (isAnyWasteDragging) 25f else 6f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Draw Pile (blue geometric back with stacked thickness & count pill, spring press bounce)
            val drawInteraction = remember { MutableInteractionSource() }
            val drawPressed by drawInteraction.collectIsPressedAsState()
            val drawScale by animateFloatAsState(
                targetValue = if (drawPressed) 0.91f else 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 480f),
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
                        if (run.stock.isEmpty() && run.waste.isNotEmpty()) {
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
                    val canRecycle = run.waste.isNotEmpty()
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

            // Waste Card Slot (3D slide-flip deal-in + item cast reaction)
            val wasteTop = run.waste.lastOrNull()
            val wasteSelected = selection?.fromWaste == true
            val wastePopAnim = remember { Animatable(1f) }
            val wasteSlideX = remember { Animatable(0f) }
            val wasteFlipY = remember { Animatable(0f) }
            val wasteCastY = remember { Animatable(0f) }
            LaunchedEffect(wasteTop?.id) {
                if (wasteTop != null) {
                    val stiff = if (fastMode) 900f else 420f
                    wastePopAnim.snapTo(0.86f)
                    wasteSlideX.snapTo(with(density) { (-34).dp.toPx() })
                    wasteFlipY.snapTo(-58f)
                    launch { wasteSlideX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = stiff)) }
                    launch { wasteFlipY.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = stiff)) }
                    wastePopAnim.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = stiff))
                }
            }
            LaunchedEffect(lastItemCast?.third) {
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
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .padding(top = 8.dp)
                    .zIndex(18f)
                    .onGloballyPositioned { coords ->
                        wasteLeftPx = coords.positionInRoot().x
                        wasteWidthPx = coords.size.width.toFloat()
                    },
                contentAlignment = Alignment.Center
            ) {
                if (wasteTop != null) {
                    val wasteDragAnimX = remember(wasteTop.id) { Animatable(0f) }
                    val wasteDragAnimY = remember(wasteTop.id) { Animatable(0f) }
                    val wasteDragScale = remember(wasteTop.id) { Animatable(1f) }
                    val wasteIdleRot = remember(wasteTop.id) { Animatable(0f) }
                    var isDraggingWaste by remember(wasteTop.id) { mutableStateOf(false) }
                    LaunchedEffect(idleNudgeCardId, wasteTop.id) {
                        if (idleNudgeCardId == wasteTop.id && !reduceMotion && !isDraggingWaste) {
                            val liftPx = with(density) { (-7).dp.toPx() }
                            launch {
                                wasteCastY.animateTo(liftPx, tween(160))
                                wasteCastY.animateTo(0f, spring(dampingRatio = 0.52f, stiffness = 360f))
                            }
                            wasteIdleRot.animateTo(-4f, tween(110))
                            wasteIdleRot.animateTo(4f, tween(140))
                            wasteIdleRot.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 420f))
                        }
                    }
                    val isWasteItemTarget = hoverItemTargetCardId == wasteTop.id
                    SolitairePlayingCardFace(
                        card = wasteTop,
                        isSelected = wasteSelected || isWasteItemTarget,
                        isChainHighlight = isWasteItemTarget || hoverReshuffleTable,
                        eyeTargetInRoot = globalDragPosInRoot,
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { coords ->
                                itemCardBoundsInRoot[wasteTop.id] = coords.boundsInRoot()
                                itemCardSelectionById[wasteTop.id] = SolitaireRoguelikeEngine.Selection(
                                    fromWaste = true,
                                    colIndex = -1,
                                    startRow = 0
                                )
                            }
                            .zIndex(if (isDraggingWaste) 30f else 1f)
                            .graphicsLayer {
                                translationX = wasteSlideX.value + wasteDragAnimX.value
                                translationY = wasteCastY.value + wasteDragAnimY.value
                                rotationY = wasteFlipY.value
                                rotationZ = if (isDraggingWaste) (wasteDragAnimX.value * 0.04f).coerceIn(-12f, 12f) else wasteIdleRot.value
                                val s = if (isDraggingWaste) wasteDragScale.value else wastePopAnim.value
                                scaleX = s
                                scaleY = s
                                cameraDistance = 12f * density.density
                            }
                            .pointerInput(wasteTop.id, tableauLeftPx, tableauWidthPx, wasteLeftPx, wasteWidthPx, run.tableau, run.perks, run.lockedColumnIndex, run.kingChallenge) {
                                detectDragGestures(
                                    onDragStart = {
                                        isDraggingWaste = true
                                        isAnyWasteDragging = true
                                        draggingCard = wasteTop
                                        scope.launch {
                                            wasteDragScale.animateTo(1.08f, spring(dampingRatio = 0.65f, stiffness = 700f))
                                        }
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val nextX = wasteDragAnimX.value + dragAmount.x
                                        val nextY = wasteDragAnimY.value + dragAmount.y
                                        globalDragPosInRoot = Offset(wasteLeftPx + wasteWidthPx * 0.5f + nextX, tableOriginInRoot.y + 180f + nextY)
                                        scope.launch {
                                            wasteDragAnimX.snapTo(nextX)
                                            wasteDragAnimY.snapTo(nextY)
                                        }
                                        hoverDropCol = if (nextY > 24f && tableauWidthPx > 0f) {
                                            val cx = wasteLeftPx + wasteWidthPx / 2f + nextX
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else {
                                            null
                                        }
                                    },
                                    onDragEnd = {
                                        globalDragPosInRoot = null
                                        val dx = wasteDragAnimX.value
                                        val dy = wasteDragAnimY.value
                                        val targetCol = if (dy > 28f && tableauWidthPx > 0f) {
                                            val cx = wasteLeftPx + wasteWidthPx / 2f + dx
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else {
                                            null
                                        }
                                        val canMove = targetCol != null &&
                                            targetCol != run.lockedColumnIndex &&
                                            SolitaireRoguelikeEngine.canStackOn(wasteTop, run.tableau[targetCol].lastOrNull(), run.perks, run.kingChallenge)
                                        hoverDropCol = null
                                        draggingCard = null
                                        if (canMove) {
                                            isDraggingWaste = false
                                            isAnyWasteDragging = false
                                            scope.launch {
                                                wasteDragAnimX.snapTo(0f)
                                                wasteDragAnimY.snapTo(0f)
                                                wasteDragScale.snapTo(1f)
                                            }
                                            onDirectMove(SolitaireRoguelikeEngine.Selection(fromWaste = true), targetCol)
                                        } else {
                                            scope.launch {
                                                val stiff = if (fastMode) 900f else 520f
                                                val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                                val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                                launch { wasteDragAnimX.animateTo(0f, posSpec) }
                                                launch { wasteDragScale.animateTo(1f, scaleSpec) }
                                                wasteDragAnimY.animateTo(0f, posSpec)
                                                isDraggingWaste = false
                                                isAnyWasteDragging = false
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        hoverDropCol = null
                                        draggingCard = null
                                        scope.launch {
                                            val stiff = if (fastMode) 900f else 520f
                                            val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                            val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                            launch { wasteDragAnimX.animateTo(0f, posSpec) }
                                            launch { wasteDragScale.animateTo(1f, scaleSpec) }
                                            wasteDragAnimY.animateTo(0f, posSpec)
                                            isDraggingWaste = false
                                            isAnyWasteDragging = false
                                        }
                                    }
                                )
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectWaste() }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.18f))
                    )
                }
            }

            // Active Perks Fan (Balatro-style open cards resting directly on felt — no inner slot boxes!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .zIndex(8f),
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
                        run.perks.forEachIndexed { idx, perk ->
                            val isTriggered = perk in preview.triggeredPerks
                            val isEvalActive = activeEvalPerk == perk
                            val isBeingDragged = draggedPerk == perk
                            val isSlotHidden = isBeingDragged || returningPerk == perk
                            var cardOriginInTable by remember(perk) { mutableStateOf(Offset.Zero) }
                            var cardSizeInTable by remember(perk) { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
                            val refund = (perk.cost / 2).coerceAtLeast(2)
                            val fanCenter = (totalPerks - 1) / 2f
                            val fanTilt = ((idx - fanCenter) * 1.4f).coerceIn(-4.5f, 4.5f)
                            val perkInteraction = remember(perk) { MutableInteractionSource() }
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
                            val topPadPx = with(density) { 11.dp.toPx() }
                            val liftPx = with(density) { liftDp.toPx() }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = stepDp * idx)
                                    .width(cardWidth)
                                    .fillMaxHeight()
                                    .padding(top = 11.dp)
                                    .zIndex(if (isEvalActive) 12f else if (isTriggered) 6f else idx.toFloat() * 0.1f)
                                    .onGloballyPositioned { coords ->
                                        val p = coords.positionInRoot() - tableOriginInRoot
                                        cardOriginInTable = Offset(p.x, p.y + liftPx)
                                        cardSizeInTable = coords.size
                                        perkCentersInTable[perk] = Offset(
                                            p.x + coords.size.width * 0.5f,
                                            p.y + liftPx + coords.size.height * 0.5f
                                        )
                                    }
                                    .pointerInput(perk, run.perks.size) {
                                        detectDragGestures(
                                            onDragStart = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                dragCardStartInTable = cardOriginInTable
                                                dragCardSize = cardSizeInTable
                                                dragDelta = Offset.Zero
                                                rawDragTilt = 0f
                                                draggedPerk = perk
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragDelta += dragAmount
                                                globalDragPosInRoot = tableOriginInRoot + dragCardStartInTable + dragDelta
                                                rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                            },
                                            onDragEnd = {
                                                val p = draggedPerk
                                                val originPos = dragCardStartInTable
                                                val releaseTopLeft = originPos + dragDelta
                                                val shouldSell = p != null && dragDelta.y < -sellThresholdPx
                                                globalDragPosInRoot = null
                                                draggedPerk = null
                                                rawDragTilt = 0f
                                                dragDelta = Offset.Zero
                                                if (p != null) {
                                                    if (shouldSell) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        sellBurst = SolitaireSellBurstData(p, releaseTopLeft, refund)
                                                        sellBurstTick++
                                                        onSellPerk(p)
                                                    } else if ((releaseTopLeft - originPos).getDistance() > 6f) {
                                                        returnStart = releaseTopLeft
                                                        returnEnd = originPos
                                                        returnStartScale = smoothDragScale
                                                        returnStartRot = smoothDragTilt
                                                        returnEndRot = if (isTriggered) 0f else fanTilt
                                                        returnCardSize = dragCardSize
                                                        returningPerk = p
                                                        returnTick++
                                                    }
                                                }
                                            },
                                            onDragCancel = {
                                                globalDragPosInRoot = null
                                                draggedPerk = null
                                                rawDragTilt = 0f
                                                dragDelta = Offset.Zero
                                            }
                                        )
                                    }
                                    .combinedClickable(
                                        enabled = !isSlotHidden,
                                        interactionSource = perkInteraction,
                                        indication = null,
                                        onClick = {
                                            quickTooltipPerk = null
                                            onInspectPerk(perk)
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            quickTooltipAnchor = cardOriginInTable
                                            quickTooltipAnchorSize = cardSizeInTable
                                            quickTooltipPerk = perk
                                        }
                                    )
                            ) {
                                if (!isSlotHidden) {
                                    val perkBadgeLabel = when {
                                        perk.category == "乘区" -> Regex("×\\s*\\d+(?:\\.\\d+)?").find(perk.desc)?.value ?: "×1.2"
                                        perk.category == "倍率" -> Regex("\\+\\d+(?:\\.\\d+)?").find(perk.desc)?.value?.let { "$it 倍" } ?: "+倍"
                                        perk.category == "经济" -> "+$"
                                        perk.category == "成长" -> "+0.1x"
                                        else -> Regex("\\+\\d+").find(perk.desc)?.value ?: "+分"
                                    }
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        SolitairePerkArtCard(
                                            perk = perk,
                                            unlocked = true,
                                            isTriggered = isTriggered || isEvalActive,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .offset(y = if (isEvalActive) liftDp - 6.dp else liftDp)
                                                .graphicsLayer {
                                                    val s = perkPressScale * when {
                                                        isEvalActive -> evalPerkBounce.value * 1.12f
                                                        isTriggered -> perkPulseScale.value
                                                        else -> 1f
                                                    }
                                                    scaleX = s
                                                    scaleY = s
                                                    rotationZ = when {
                                                        isEvalActive -> -7f
                                                        isTriggered -> 0f
                                                        else -> fanTilt
                                                    }
                                                }
                                        )
                                        if (isEvalActive) {
                                            val badgeBg = evalMetricColor(activeEvalPerkMetric)
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .offset(y = (-24).dp)
                                                    .graphicsLayer { rotationZ = 5f }
                                                    .shadow(8.dp, RoundedCornerShape(7.dp))
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .background(badgeBg)
                                                    .border(1.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(7.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = activeEvalPerkLabel ?: perkBadgeLabel,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Interactive 48.dp HOLD slot (1 slot base, expandable via maxHoldSlots)
            val holdSlotShape = RoundedCornerShape(10.dp)
            val holdTop = run.holdCards.firstOrNull()
            val canStashSelected = selection != null && SolitaireRoguelikeEngine.canMoveToHold(run, selection)
            val isHoldSelected = selectedHoldIndex == 0 && holdTop != null
            var holdLeftPx by remember { mutableStateOf(0f) }
            var holdWidthPx by remember { mutableStateOf(0f) }
            val holdDragX = remember(holdTop?.id) { Animatable(0f) }
            val holdDragY = remember(holdTop?.id) { Animatable(0f) }
            var isDraggingHold by remember(holdTop?.id) { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .padding(top = 8.dp)
                    .zIndex(if (isDraggingHold) 35f else if (isHoldSelected) 18f else 9f)
                    .onGloballyPositioned { coords ->
                        holdLeftPx = coords.positionInRoot().x
                        holdWidthPx = coords.size.width.toFloat()
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onHoldSlotTap
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Keep slot clipping/border on a background layer so lifted/selected cards are never clipped
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(holdSlotShape)
                        .background(
                            when {
                                canStashSelected -> SolitaireGlowYellow.copy(alpha = 0.22f)
                                isHoldSelected -> SolitaireGlowYellow.copy(alpha = 0.28f)
                                else -> Color.Black.copy(alpha = 0.16f)
                            }
                        )
                        .border(
                            width = if (canStashSelected || isHoldSelected) 1.6.dp else 1.dp,
                            color = when {
                                canStashSelected || isHoldSelected -> SolitaireGlowYellow
                                else -> Color.White.copy(alpha = 0.28f)
                            },
                            shape = holdSlotShape
                        )
                )
                if (holdTop != null) {
                    SolitairePlayingCardFace(
                        card = holdTop,
                        isSelected = isHoldSelected,
                        backColor = cardBackColor,
                        eyeTargetInRoot = globalDragPosInRoot,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationX = holdDragX.value
                                translationY = holdDragY.value
                                rotationZ = if (isDraggingHold) (holdDragX.value * 0.04f).coerceIn(-12f, 12f) else 0f
                                val s = if (isDraggingHold) 1.08f else 1f
                                scaleX = s
                                scaleY = s
                            }
                            .pointerInput(holdTop.id, tableauLeftPx, tableauWidthPx, holdLeftPx, holdWidthPx, run.tableau, run.perks, run.lockedColumnIndex, run.kingChallenge) {
                                detectDragGestures(
                                    onDragStart = {
                                        isDraggingHold = true
                                        draggingCard = holdTop
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val nx = holdDragX.value + dragAmount.x
                                        val ny = holdDragY.value + dragAmount.y
                                        globalDragPosInRoot = Offset(holdLeftPx + holdWidthPx * 0.5f + nx, tableOriginInRoot.y + 180f + ny)
                                        scope.launch {
                                            holdDragX.snapTo(nx)
                                            holdDragY.snapTo(ny)
                                        }
                                        hoverDropCol = if (ny > 24f && tableauWidthPx > 0f) {
                                            val cx = holdLeftPx + holdWidthPx / 2f + nx
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else null
                                    },
                                    onDragEnd = {
                                        globalDragPosInRoot = null
                                        val dx = holdDragX.value
                                        val dy = holdDragY.value
                                        val targetCol = if (dy > 28f && tableauWidthPx > 0f) {
                                            val cx = holdLeftPx + holdWidthPx / 2f + dx
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else null
                                        isDraggingHold = false
                                        hoverDropCol = null
                                        draggingCard = null
                                        scope.launch {
                                            holdDragX.snapTo(0f)
                                            holdDragY.snapTo(0f)
                                        }
                                        if (targetCol != null) {
                                            onHoldDragToCol(0, targetCol)
                                        }
                                    },
                                    onDragCancel = {
                                        globalDragPosInRoot = null
                                        isDraggingHold = false
                                        hoverDropCol = null
                                        draggingCard = null
                                        scope.launch {
                                            holdDragX.snapTo(0f)
                                            holdDragY.snapTo(0f)
                                        }
                                    }
                                )
                            }
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "HOLD",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (canStashSelected) SolitaireGlowYellow else Color.White.copy(alpha = 0.54f),
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = if (canStashSelected) "点按放入" else "${run.holdCards.size}/${run.maxHoldSlots}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canStashSelected) SolitaireGlowYellow else Color.White.copy(alpha = 0.36f)
                        )
                    }
                }
            }
        }

        // --- Layer 3: Main 6-Column Tableau with Live Height Bonus Dashed Lines ---
        val heightTiers = listOf(
            Triple(0.42f, 4, "+20"),
            Triple(0.62f, 6, "+50"),
            Triple(0.80f, 8, "+100")
        )
        var prevMaxChainLen by remember(run.stage) { mutableStateOf(preview.maxChainLength) }
        var burstTierInfo by remember { mutableStateOf<Pair<Int, String>?>(null) }
        val tierBurstProgress = remember { Animatable(1f) }
        LaunchedEffect(preview.maxChainLength, reduceMotion) {
            val cur = preview.maxChainLength
            val crossed = heightTiers.lastOrNull { (_, minLen, _) ->
                prevMaxChainLen < minLen && cur >= minLen
            }
            prevMaxChainLen = cur
            if (crossed != null && !reduceMotion) {
                burstTierInfo = crossed.second to crossed.third
                tierBurstProgress.snapTo(0f)
                tierBurstProgress.animateTo(1f, tween(durationMillis = if (fastMode) 560 else 860))
                burstTierInfo = null
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .zIndex(if (activeDragCol != null || flyingCountByCol.values.any { it > 0 }) 25f else 2f)
                .onGloballyPositioned { coords ->
                    tableauLeftPx = coords.positionInRoot().x
                    tableauWidthPx = coords.size.width.toFloat()
                }
        ) {
            // Horizontal dashed stack-height bonus lines behind the tableau (glow yellow when reached!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                heightTiers.forEach { (frac, minLen, _) ->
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
            // Crossing particle burst & floating "+20 / +50 / +100 底分!" pill when stack clears a height line
            val activeBurst = burstTierInfo
            val bp = tierBurstProgress.value
            if (activeBurst != null && bp < 0.99f) {
                val tierTriple = heightTiers.firstOrNull { it.second == activeBurst.first }
                if (tierTriple != null) {
                    HeightTierBurstOverlay(
                        bFrac = tierTriple.first,
                        bonusText = activeBurst.second,
                        bp = bp
                    )
                }
            }
            // Right-side bonus tier labels (elastic bounce on milestone reached!)
            heightTiers.forEach { (frac, minLen, bonus) ->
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
                        SolitaireRoguelikeEngine.canStackOn(activeDropSource, col.lastOrNull(), run.perks, run.kingChallenge)
                    val isHoveredValid = canDropHere && hoverDropCol == c
                    val isHintTarget = activeHint?.targetCol == c
                    val isHintSourceCol = activeHint?.selection?.fromWaste == false && activeHint?.selection?.colIndex == c
                    val colChainLenForBorder = col.count { it.id in scoringCardIds }
                    val crossedHeightTier = colChainLenForBorder >= 4
                    val colGlow by animateColorAsState(
                        targetValue = when {
                            isLockedCol -> Color(0xFFF87171)
                            isHintTarget -> Color(0xFF34D399)
                            isHintSourceCol -> Color(0xFF60A5FA)
                            isHoveredValid -> Color(0xFFFFF066)
                            canDropHere -> SolitaireGlowYellow.copy(alpha = 0.82f)
                            crossedHeightTier -> SolitaireGlowYellow.copy(alpha = 0.90f)
                            else -> Color.Transparent
                        },
                        animationSpec = tween(120),
                        label = "col_glow"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .zIndex(
                                when {
                                    activeDragCol == c -> 40f
                                    (flyingCountByCol[c] ?: 0) > 0 -> 30f
                                    else -> 0f
                                }
                            )
                            .background(
                                color = when {
                                    isLockedCol -> Color(0xFFEF4444).copy(alpha = 0.16f)
                                    isHintTarget -> Color(0xFF34D399).copy(alpha = 0.24f)
                                    isHintSourceCol -> Color(0xFF60A5FA).copy(alpha = 0.18f)
                                    isHoveredValid -> SolitaireGlowYellow.copy(alpha = 0.28f)
                                    canDropHere -> SolitaireGlowYellow.copy(alpha = 0.14f)
                                    else -> Color.Black.copy(alpha = 0.10f)
                                },
                                shape = RoundedCornerShape(9.dp)
                            )
                            .border(
                                width = when {
                                    isHintTarget || isHintSourceCol || isHoveredValid -> 2.2.dp
                                    canDropHere || isLockedCol || crossedHeightTier -> 1.6.dp
                                    else -> 0.dp
                                },
                                color = colGlow,
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable(
                                enabled = !isLockedCol,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onColumnTap(c, null) }
                            .padding(2.dp)
                    ) {
                        if (isLockedCol) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "锁定",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp).size(18.dp)
                            )
                        } else if (col.isEmpty()) {
                            Text(
                                text = if (SolitaireRoguelikeEngine.PerkId.ANY_ON_EMPTY in run.perks) "任意" else "K",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp)
                            )
                        } else {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val cardH = 74.dp
                                val colPitchPx = with(density) { (maxWidth + 4.dp).toPx() }
                                val maxOffset = (maxHeight - cardH).coerceAtLeast(0.dp)
                                val idealStep = if (compactStacks) 18.dp else 28.dp
                                val stepDp = if (col.size <= 1) 0.dp else {
                                    val fitStep = maxOffset / (col.size - 1)
                                    when {
                                        fitStep >= idealStep -> idealStep
                                        fitStep >= 22.dp -> fitStep
                                        else -> fitStep.coerceAtLeast(12.dp)
                                    }
                                }
                                col.forEachIndexed { r, card ->
                                    key(card.id) {
                                    val isSelected = selection?.fromWaste == false &&
                                        selection.colIndex == c &&
                                        selection.startRow >= 0 &&
                                        r >= selection.startRow
                                    val isScoring = card.id in scoringCardIds
                                    val moveHint = moveStartOffsetByCard[card.id]
                                    val justFlipped = card.id in newlyFlippedIds
                                    val flyX = remember(card.id, c) { Animatable(0f) }
                                    val flyY = remember(card.id, c) { Animatable(0f) }
                                    val flyRot = remember(card.id, c) { Animatable(0f) }
                                    val flyScale = remember(card.id, c) { Animatable(if (justFlipped) 0.92f else 1f) }
                                    val flipY = remember(card.id, c) { Animatable(if (justFlipped) 90f else 0f) }
                                    val isFlying = remember(card.id, c) { mutableStateOf(false) }

                                    LaunchedEffect(card.id, c, reduceMotion) {
                                        if (moveHint != null && !reduceMotion) {
                                            val (deltaCol, fromWaste) = moveHint
                                            val startXPx = if (fromWaste == 1) {
                                                (1 - c) * colPitchPx
                                            } else {
                                                deltaCol * colPitchPx
                                            }
                                            val startYPx = with(density) {
                                                if (fromWaste == 1) {
                                                    (-(82 + 8 + r * stepDp.value)).dp.toPx()
                                                } else {
                                                    (-22).dp.toPx()
                                                }
                                            }
                                            val startRot = when {
                                                fromWaste == 1 -> -8f
                                                deltaCol > 0 -> 6f
                                                else -> -6f
                                            }
                                            val stiff = if (fastMode) 950f else 420f
                                            isFlying.value = true
                                            flyingCountByCol[c] = (flyingCountByCol[c] ?: 0) + 1
                                            try {
                                                flyX.snapTo(startXPx)
                                                flyY.snapTo(startYPx)
                                                flyRot.snapTo(startRot)
                                                flyScale.snapTo(if (fromWaste == 1) 0.88f else 1.07f)
                                                kotlinx.coroutines.coroutineScope {
                                                    launch { flyX.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = stiff * 0.88f)) }
                                                    launch { flyY.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = stiff * 1.06f)) }
                                                    launch { flyRot.animateTo(0f, spring(dampingRatio = 0.64f, stiffness = stiff)) }
                                                    flyScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = stiff))
                                                }
                                            } finally {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                                                    flyX.snapTo(0f)
                                                    flyY.snapTo(0f)
                                                    flyRot.snapTo(0f)
                                                    flyScale.snapTo(1f)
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
                                        idleNudgeCardId = idleNudgeCardId,
                                        isFlying = isFlying.value,
                                        fastMode = fastMode,
                                        reduceMotion = reduceMotion,
                                        flyY = flyY,
                                        flyRot = flyRot,
                                        flyScale = flyScale,
                                        flipY = flipY
                                    )

                                    // P1: Item cast / totem morph feedback (in-place elastic bounce + brief flash)
                                    LaunchedEffect(lastItemCast?.third) {
                                        val cast = lastItemCast ?: return@LaunchedEffect
                                        if (cast.second == card.id) {
                                            val stiff = if (fastMode) 820f else 420f
                                            launch {
                                                flyScale.snapTo(1.26f)
                                                flyScale.animateTo(1f, spring(dampingRatio = 0.46f, stiffness = stiff))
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

                                    val canDragCard = !isLockedCol &&
                                        SolitaireRoguelikeEngine.isMovableStack(col, r, run.perks, run.kingChallenge)
                                    val dragStartRow = activeDragStartRow
                                    val isInDraggedStack = activeDragCol == c && dragStartRow != null && r >= dragStartRow
                                    val isFreshlyTransformed = lastItemCast?.second == card.id && flyScale.value > 1.015f

                                    SolitairePlayingCardFace(
                                        card = card,
                                        isSelected = isSelected || isFreshlyTransformed || hoverItemTargetCardId == card.id,
                                        isChainHighlight = isScoring || isFreshlyTransformed || hoverItemTargetCardId == card.id,
                                        backColor = cardBackColor,
                                        eyeTargetInRoot = globalDragPosInRoot,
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
                                                rotationZ = flyRot.value + if (isInDraggedStack) (dx * 0.035f).coerceIn(-10f, 10f) else 0f
                                                rotationY = flipY.value
                                                val s = if (isInDraggedStack) sharedStackDragScale.value else flyScale.value
                                                scaleX = s
                                                scaleY = s
                                                cameraDistance = 12f * density.density
                                            }
                                            .then(
                                                if (canDragCard) {
                                                    Modifier.pointerInput(card.id, c, r, colPitchPx, run.tableau, run.perks, run.lockedColumnIndex, run.kingChallenge) {
                                                        detectDragGestures(
                                                            onDragStart = {
                                                                activeDragCol = c
                                                                activeDragStartRow = r
                                                                draggingCard = card
                                                                scope.launch {
                                                                    sharedStackDragX.snapTo(0f)
                                                                    sharedStackDragY.snapTo(0f)
                                                                    sharedStackDragScale.animateTo(1.05f, spring(dampingRatio = 0.65f, stiffness = 700f))
                                                                }
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                val nextX = sharedStackDragX.value + dragAmount.x
                                                                val nextY = sharedStackDragY.value + dragAmount.y
                                                                cardPositions[card.id]?.let { cp ->
                                                                    globalDragPosInRoot = tableOriginInRoot + cp + Offset(nextX, nextY)
                                                                }
                                                                scope.launch {
                                                                    sharedStackDragX.snapTo(nextX)
                                                                    sharedStackDragY.snapTo(nextY)
                                                                }
                                                                if (colPitchPx > 0f) {
                                                                    val target = (c + (nextX / colPitchPx).roundToInt()).coerceIn(0, 5)
                                                                    hoverDropCol = if (target != c) target else null
                                                                }
                                                            },
                                                            onDragEnd = {
                                                                globalDragPosInRoot = null
                                                                val dx = sharedStackDragX.value
                                                                val targetCol = if (colPitchPx > 0f) {
                                                                    (c + (dx / colPitchPx).roundToInt()).coerceIn(0, 5)
                                                                } else c
                                                                val canMove = targetCol != c &&
                                                                    targetCol != run.lockedColumnIndex &&
                                                                    SolitaireRoguelikeEngine.canStackOn(card, run.tableau[targetCol].lastOrNull(), run.perks, run.kingChallenge)
                                                                hoverDropCol = null
                                                                draggingCard = null
                                                                if (canMove) {
                                                                    activeDragCol = null
                                                                    activeDragStartRow = null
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
                                                                    scope.launch {
                                                                        val stiff = if (fastMode) 900f else 520f
                                                                        val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                                                        val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                                                        launch { sharedStackDragX.animateTo(0f, posSpec) }
                                                                        launch { sharedStackDragScale.animateTo(1f, scaleSpec) }
                                                                        sharedStackDragY.animateTo(0f, posSpec)
                                                                        if (activeDragCol == c && activeDragStartRow == r) {
                                                                            activeDragCol = null
                                                                            activeDragStartRow = null
                                                                        }
                                                                    }
                                                                }
                                                            },
                                                            onDragCancel = {
                                                                globalDragPosInRoot = null
                                                                hoverDropCol = null
                                                                draggingCard = null
                                                                scope.launch {
                                                                    val stiff = if (fastMode) 900f else 520f
                                                                    val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                                                    val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                                                    launch { sharedStackDragX.animateTo(0f, posSpec) }
                                                                    launch { sharedStackDragScale.animateTo(1f, scaleSpec) }
                                                                    sharedStackDragY.animateTo(0f, posSpec)
                                                                    if (activeDragCol == c && activeDragStartRow == r) {
                                                                        activeDragCol = null
                                                                        activeDragStartRow = null
                                                                    }
                                                                }
                                                            }
                                                        )
                                                    }
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable(
                                                enabled = !isLockedCol,
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { onColumnTap(c, r) }
                                    )
                                    }
                                }
                                val colChainLen = col.count { it.id in scoringCardIds }
                                if (colChainLen >= 2) {
                                    val bonusLabel = when {
                                        colChainLen >= 8 -> "+100"
                                        colChainLen >= 6 -> "+50"
                                        colChainLen >= 4 -> "+20"
                                        else -> null
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 4.dp)
                                            .zIndex(20f)
                                            .clip(CircleShape)
                                            .background(Color(0xFF1F2422).copy(alpha = 0.88f))
                                            .border(0.8.dp, SolitaireGlowYellow.copy(alpha = 0.72f), CircleShape)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (bonusLabel != null) "${colChainLen}连 $bonusLabel" else "${colChainLen}连",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SolitaireGlowYellow,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Deadlock / Hint Message Pill ---
        val statusPillText = hintMessage ?: if (!hasValidMove && !canSubmit) "当前已无合法移动，可使用道具或弃牌重整" else null
        statusPillText?.let { pill ->
            val isHintPill = hintMessage != null
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pill,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isHintPill) Color(0xFF6EE7B7) else SolitaireGlowYellow,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF1F2422).copy(alpha = 0.88f))
                        .border(
                            0.9.dp,
                            if (isHintPill) Color(0xFF34D399).copy(alpha = 0.72f) else SolitaireGlowYellow.copy(alpha = 0.65f),
                            CircleShape
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // --- Layer 4: solitaire(ish) style white consumable cards (left) + 3 white stacked Switcher decks (right) ---
        val activeItems = run.items.filter { it.value > 0 }
        // (title, desc, alignEnd) — uses shared SolitaireAnchoredTooltipMotion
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .onGloballyPositioned { coords ->
                    dockTopInRootY = coords.positionInRoot().y
                }
        ) {
            lastPreviewTooltip?.let { (tipTitle, tipDesc, alignEnd) ->
                Popup(
                    alignment = if (alignEnd) Alignment.BottomEnd else Alignment.BottomStart,
                    offset = IntOffset(0, with(density) { (-78).dp.roundToPx() }),
                    onDismissRequest = { previewTooltip = null }
                ) {
                    SolitaireAnchoredTooltipMotion(
                        visible = previewTooltip != null,
                        progress = previewTipAnim.value,
                        pivotFractionX = if (alignEnd) 0.85f else 0.15f,
                        belowAnchor = false
                    ) {
                        Column(
                            modifier = Modifier
                                .shadow(6.dp, RoundedCornerShape(10.dp))
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1F2422))
                                .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                .clickable { previewTooltip = null }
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
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Left: Held consumable mini-cards (fanned white cards with bold icon & diagonal accent)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(if (activeItems.size > 4) (-6).dp else 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (activeItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(width = 38.dp, height = 50.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color.Black.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "道具",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.45f)
                        )
                    }
                } else {
                    activeItems.forEach { (item, count) ->
                        ConsumableItemMiniCard(
                            item = item,
                            count = count,
                            isBeingDragged = draggingItem == item || returningItem == item,
                            onTap = {
                                previewTooltip = null
                                onUseItem(item)
                            },
                            onLongPress = {
                                previewTooltip = Triple(item.title, item.desc, false)
                            },
                            onDragStart = { startCenter ->
                                previewTooltip = null
                                draggingItem = item
                                draggingItemPosInRoot = startCenter
                                hoverItemTargetCardId = null
                                hoverReshuffleTable = false
                            },
                            onDragMove = { curCenter ->
                                draggingItemPosInRoot = curCenter
                                if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                    hoverItemTargetCardId = null
                                    hoverReshuffleTable = curCenter.y < dockTopInRootY - 12f
                                } else {
                                    hoverReshuffleTable = false
                                    // Prefer top-most face-up tableau card (highest startRow), then waste top
                                    val hitId = itemCardSelectionById.entries
                                        .filter { (cid, sel) ->
                                            val bounds = itemCardBoundsInRoot[cid] ?: return@filter false
                                            bounds.contains(curCenter) &&
                                                (sel.fromWaste || (sel.colIndex in run.tableau.indices &&
                                                    sel.startRow in run.tableau[sel.colIndex].indices &&
                                                    run.tableau[sel.colIndex][sel.startRow].faceUp))
                                        }
                                        .maxByOrNull { (_, sel) -> if (sel.fromWaste) 100 else sel.startRow }
                                        ?.key
                                    hoverItemTargetCardId = hitId
                                }
                            },
                            onDragFinish = { startCenter, endCenter ->
                                val isGlobal = item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE
                                val targetId = hoverItemTargetCardId
                                val shouldReshuffle = isGlobal && hoverReshuffleTable
                                val targetSel = targetId?.let { itemCardSelectionById[it] }
                                draggingItem = null
                                hoverItemTargetCardId = null
                                hoverReshuffleTable = false
                                if (shouldReshuffle) {
                                    onUseItemAtSelection(item, null)
                                } else if (!isGlobal && targetSel != null) {
                                    onUseItemAtSelection(item, targetSel)
                                } else {
                                    returningItem = item
                                    returningItemStart = endCenter
                                    returningItemEnd = startCenter
                                    returningItemTick++
                                }
                            },
                            onDragCancel = { startCenter, endCenter ->
                                draggingItem = null
                                hoverItemTargetCardId = null
                                hoverReshuffleTable = false
                                returningItem = item
                                returningItemStart = endCenter
                                returningItemEnd = startCenter
                                returningItemTick++
                            }
                        )
                    }
                }
            }

            // Right: 3 exact solitaire(ish) white stacked Switcher decks (▲▲, /, ▼▼) with price pill below
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                SolitaireRoguelikeEngine.PaidTableAction.entries.forEach { action ->
                    val canAfford = run.coins >= action.cost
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
                                    previewTooltip = null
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
                                    previewTooltip = Triple(action.title, switchDesc, true)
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
        }

        // --- Layer 5: Bottom Action Bar (Coins | Undo + Hint + Menu + Info | ▶ Play/Submit) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coin pill
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
                    .padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFFACC15)))
                Text(
                    text = "${run.coins}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Center utility icons (Undo, Hint, Menu, Stage Info)
            Row(
                modifier = Modifier.weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = if (canUndo) 0.28f else 0.14f))
                        .clickable(enabled = canUndo, onClick = onUndo),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "撤销",
                        tint = Color.White.copy(alpha = if (canUndo) 1f else 0.36f),
                        modifier = Modifier.size(17.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (activeHint != null) Color(0xFF10B981) else Color.Black.copy(alpha = 0.26f))
                        .clickable {
                            val hint = SolitaireRoguelikeEngine.findHintMove(run)
                            if (hint != null) {
                                activeHint = hint
                                if (hint.selection.fromWaste) {
                                    hintMessage = "提示：可将翻牌区顶牌移至第 ${hint.targetCol + 1} 列"
                                }
                            } else {
                                hintMessage = "暂无可提示移动，可发牌或重洗"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = "提示",
                        tint = if (activeHint != null) Color.White else SolitaireGlowYellow,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.26f))
                        .clickable(onClick = onOpenMenu),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "菜单", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.26f))
                        .clickable(onClick = onOpenStageInfo),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = "信息", tint = Color.White, modifier = Modifier.size(17.dp))
                }
            }

            // Right primary Play / Submit button (ref screenshot ▶ pill!)
            val isLastHand = run.handsLeft <= 1
            val submitBorder = when {
                isLastHand -> Color(0xFFF87171)
                canSubmit -> SolitaireGlowYellow
                else -> Color.White.copy(alpha = 0.28f)
            }
            val submitBg = if (canSubmit) {
                Brush.horizontalGradient(listOf(Color(0xFF1F2422), Color(0xFF2B312E)))
            } else {
                Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.12f)))
            }
            Row(
                modifier = Modifier
                    .shadow(if (canSubmit) 6.dp else 3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(submitBg)
                    .border(1.4.dp, submitBorder, CircleShape)
                    .clickable(onClick = onSubmit)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = if (canSubmit) "结算本轮" else "弃牌重整",
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (canSubmit) {
                            "余 ${run.handsLeft}/${run.maxHands} · +${SolitaireRoguelikeEngine.formatScore(preview.totalScore)}"
                        } else {
                            "余 ${run.handsLeft}/${run.maxHands} · 重发"
                        },
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        color = when {
                            isLastHand -> Color(0xFFFCA5A5)
                            canSubmit -> SolitaireGlowYellow
                            else -> Color.White.copy(alpha = 0.80f)
                        }
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isLastHand -> Color(0xFFF87171).copy(alpha = 0.20f)
                                canSubmit -> SolitaireGlowYellow.copy(alpha = 0.18f)
                                else -> Color.White.copy(alpha = 0.16f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (canSubmit) Icons.Filled.PlayArrow else Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = when {
                            isLastHand -> Color(0xFFF87171)
                            canSubmit -> SolitaireGlowYellow
                            else -> Color.White
                        },
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }

        // --- Boss NPC Dialog Intro Banner ---
        val activeBoss = run.kingChallenge
        var dismissedBossStage by remember { mutableStateOf(-1) }
        LaunchedEffect(run.stage, activeBoss) {
            if (activeBoss != null && dismissedBossStage != run.stage) {
                kotlinx.coroutines.delay(if (fastMode) 1400L else 2800L)
                dismissedBossStage = run.stage
            }
        }
        if (activeBoss != null && dismissedBossStage != run.stage) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 74.dp, start = 18.dp, end = 18.dp)
                    .zIndex(85f)
                    .shadow(14.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xF57F1D1D))
                    .border(1.5.dp, Color(0xFFFDE047), RoundedCornerShape(16.dp))
                    .clickable { dismissedBossStage = run.stage }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F2422))
                            .border(1.dp, Color(0xFFFDE047), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "王",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFDE047)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "国王登场 · ${activeBoss.title}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFDE047)
                        )
                        Text(
                            text = activeBoss.desc,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // --- Quick Long-Press Perk Tooltip Overlay (uses shared SolitaireAnchoredTooltipMotion) ---
        lastQuickTooltipPerk?.let { tipPerk ->
            val catColor = perkCategoryColor(tipPerk.category)
            val tipProgress = quickTipAnim.value
            val tipAlpha = tipProgress.coerceIn(0f, 1f)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(90f)
                    .background(Color.Black.copy(alpha = 0.22f * tipAlpha))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { quickTooltipPerk = null }
            ) {
                val screenWPx = constraints.maxWidth.toFloat()
                val sideMarginPx = with(density) { 12.dp.toPx() }
                val tipWidthDp = (maxWidth - 24.dp).coerceAtMost(260.dp)
                val tipWidthPx = with(density) { tipWidthDp.toPx() }
                val gapPx = with(density) { 6.dp.toPx() }
                val arrowWPx = with(density) { 14.dp.toPx() }
                val arrowHPx = with(density) { 7.dp.toPx() }

                val anchorCenterX = quickTooltipAnchor.x + (quickTooltipAnchorSize.width.coerceAtLeast(1) / 2f)
                val anchorBottomY = quickTooltipAnchor.y + quickTooltipAnchorSize.height.coerceAtLeast(1)
                val tipLeftPx = (anchorCenterX - tipWidthPx / 2f)
                    .coerceIn(sideMarginPx, (screenWPx - tipWidthPx - sideMarginPx).coerceAtLeast(sideMarginPx))
                val tipTopPx = anchorBottomY + gapPx
                val arrowCenterInTipPx = (anchorCenterX - tipLeftPx)
                    .coerceIn(with(density) { 20.dp.toPx() }, (tipWidthPx - with(density) { 20.dp.toPx() }).coerceAtLeast(with(density) { 20.dp.toPx() }))
                val arrowFractionX = (arrowCenterInTipPx / tipWidthPx.coerceAtLeast(1f)).coerceIn(0.08f, 0.92f)

                SolitaireAnchoredTooltipMotion(
                    visible = quickTooltipPerk != null,
                    progress = tipProgress,
                    pivotFractionX = arrowFractionX,
                    belowAnchor = true,
                    modifier = Modifier
                        .offset { IntOffset(tipLeftPx.roundToInt(), tipTopPx.roundToInt()) }
                        .width(tipWidthDp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                    // Upward pointer triangle aimed at the long-pressed perk card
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
            onFinished = { returningPerk = null }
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
            onSkipPlayback = {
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
        SolitaireTableVfxOverlays(
            flyingOrbs = flyingOrbs,
            totemRipple = totemRipple,
            clearSparkTick = clearSparkTick,
            fastMode = fastMode,
            isEvalFastHeld = isEvalFastHeld,
            onOrbFinished = { id -> flyingOrbs.removeAll { it.id == id } },
            onRippleFinished = { tick -> if (totemRipple?.tick == tick) totemRipple = null }
        )

        // --- Overlay 8: King Boss Entrance Banner ---
        val stageBoss = run.kingChallenge
        if (stageBoss != null) {
            KingBossEntranceBanner(
                stage = run.stage,
                stageBoss = stageBoss,
                fastMode = fastMode,
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(48f)
            )
        }

        // --- Overlay 9: Dragged Consumable Item & Return Flight ---
        ConsumableItemDragOverlay(
            draggingItem = draggingItem,
            draggingPosInRoot = draggingItemPosInRoot,
            tableOriginInRoot = tableOriginInRoot,
            hasTargetHit = hoverItemTargetCardId != null || hoverReshuffleTable,
            returningItem = returningItem,
            returningStart = returningItemStart,
            returningEnd = returningItemEnd,
            returningTick = returningItemTick,
            fastMode = fastMode,
            onReturnFinished = { returningItem = null }
        )
    }
}
