package com.koining.cardpocket.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.koining.cardpocket.data.ClassicSolitaireEngine
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.data.SolitaireSfx
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun SolitaireClassicScene(
    state: ClassicSolitaireEngine.State,
    stats: ClassicSolitaireEngine.Stats,
    cardBackColor: Color,
    canUndo: Boolean,
    fastMode: Boolean,
    reduceMotion: Boolean = false,
    onDraw: () -> Unit,
    onStateChange: (ClassicSolitaireEngine.State, Boolean) -> Unit, // nextState, pushUndo
    onUndo: () -> Unit,
    onNewGame: (Int) -> Unit,
    onWinRecorded: (ClassicSolitaireEngine.State) -> Unit,
    onBack: () -> Unit,
    onPlaySfx: (SolitaireSfx) -> Unit,
    onTickSecond: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    var selection by remember { mutableStateOf<ClassicSolitaireEngine.Selection?>(null) }
    var hintMessage by remember { mutableStateOf<String?>(null) }
    var activeHint by remember { mutableStateOf<ClassicSolitaireEngine.Hint?>(null) }
    var isAutoCompleting by remember { mutableStateOf(false) }
    val latestState by rememberUpdatedState(state)
    var pendingDrawSwitch by remember { mutableStateOf<Int?>(null) }
    val density = LocalDensity.current
    var globalDragPosInRoot by remember { mutableStateOf<Offset?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Timer ticks only after first move, while foregrounded, and not paused by modal confirmation
    LaunchedEffect(state.won, isAutoCompleting, state.moves > 0, pendingDrawSwitch != null, isResumed) {
        while (!state.won && !isAutoCompleting && state.moves > 0 && pendingDrawSwitch == null && isResumed) {
            delay(1000L)
            onTickSecond()
        }
    }

    // Clear hint message automatically
    LaunchedEffect(hintMessage) {
        if (hintMessage != null) {
            delay(2600L)
            hintMessage = null
            activeHint = null
        }
    }

    // Step-by-step auto-complete playback
    LaunchedEffect(isAutoCompleting, state.foundationCount) {
        if (!isAutoCompleting) return@LaunchedEffect
        val next = ClassicSolitaireEngine.autoCompleteStep(state)
        if (next != null) {
            delay(if (fastMode) 70L else 120L)
            onPlaySfx(SolitaireSfx.STACK)
            onStateChange(next, false)
            if (next.won) {
                isAutoCompleting = false
                onPlaySfx(SolitaireSfx.CLEAR)
                onWinRecorded(next)
            }
        } else {
            isAutoCompleting = false
        }
    }

    fun applyMove(next: ClassicSolitaireEngine.State?, sfx: SolitaireSfx = SolitaireSfx.STACK) {
        if (next == null) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onPlaySfx(if (next.won) SolitaireSfx.CLEAR else sfx)
        selection = null
        activeHint = null
        onStateChange(next, true)
        if (next.won) {
            onWinRecorded(next)
        }
    }

    val selectedCard: SolitaireRoguelikeEngine.Card? = remember(selection, state) {
        val sel = selection ?: return@remember null
        when {
            sel.fromWaste -> state.waste.lastOrNull()
            sel.fromFoundation in 0..3 -> state.foundations[sel.fromFoundation].lastOrNull()
            sel.colIndex in state.tableau.indices -> {
                val col = state.tableau[sel.colIndex]
                if (sel.startRow == col.lastIndex) col.lastOrNull() else null
            }
            else -> null
        }
    }

    val canAutoComplete = ClassicSolitaireEngine.isAutoCompletable(state)
    val isDeadEnd = remember(state) { !state.won && !ClassicSolitaireEngine.hasAnyValidMove(state) }
    val mins = state.elapsedSec / 60
    val secs = state.elapsedSec % 60

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // --- Top Bar: Back (LobbyIconPill) | Stats | Draw Mode Toggle ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LobbyIconPill(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    desc = "返回",
                    onClick = onBack
                )

                Row(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.24f))
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "分 ${state.score}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireGlowYellow,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "步 ${state.moves}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = String.format(java.util.Locale.US, "%02d:%02d", mins, secs),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.90f),
                        fontFamily = FontFamily.Monospace
                    )
                }

                val nextDraw = if (state.drawCount == 1) 3 else 1
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .solitairePressable(scaleDown = 0.94f) {
                            if (state.moves > 0 && !state.won) {
                                pendingDrawSwitch = nextDraw
                            } else {
                                onNewGame(nextDraw)
                            }
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.11f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.44f),
                                    Color.White.copy(alpha = 0.16f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "抽${state.drawCount}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireGlowYellow
                    )
                }
            }

            // --- Upper Row: Stock + Waste | 4 Suit Foundations ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Stock pile
                    Box(
                        modifier = Modifier
                            .size(width = 46.dp, height = 64.dp)
                            .solitairePressable(
                                enabled = !isAutoCompleting && !state.won,
                                scaleDown = 0.93f
                            ) {
                                selection = null
                                onPlaySfx(if (state.stock.isEmpty()) SolitaireSfx.SHUFFLE else SolitaireSfx.DEAL)
                                onDraw()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.stock.isNotEmpty()) {
                            SolitaireBlueCardBack(
                                modifier = Modifier.fillMaxSize(),
                                stackLayers = state.stock.size.coerceIn(1, 3),
                                badgeCount = state.stock.size,
                                backColor = cardBackColor
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.22f))
                                    .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "回收",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Waste pile (slide-in + 3D flip on deal)
                    val wasteTop = state.waste.lastOrNull()
                    val isWasteSel = selection?.fromWaste == true
                    val wasteSlideX = remember { Animatable(0f) }
                    val wasteFlipY = remember { Animatable(0f) }
                    LaunchedEffect(wasteTop?.id, reduceMotion) {
                        if (wasteTop != null && !reduceMotion) {
                            val stiff = if (fastMode) 900f else 420f
                            wasteSlideX.snapTo(with(density) { (-30).dp.toPx() })
                            wasteFlipY.snapTo(-52f)
                            launch { wasteSlideX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = stiff)) }
                            wasteFlipY.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = stiff))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 46.dp, height = 64.dp)
                            .zIndex(if (isWasteSel) 10f else 0f)
                            .clickable(
                                enabled = wasteTop != null && !isAutoCompleting && !state.won,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                val sel = ClassicSolitaireEngine.Selection(fromWaste = true)
                                if (isWasteSel) {
                                    val moved = ClassicSolitaireEngine.autoMoveSelection(state, sel)
                                    if (moved != null) applyMove(moved) else selection = null
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selection = sel
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (wasteTop != null) {
                            SolitairePlayingCardFace(
                                card = wasteTop,
                                isSelected = isWasteSel,
                                backColor = cardBackColor,
                                eyeTargetInRoot = globalDragPosInRoot,
                                reduceMotion = reduceMotion,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationX = wasteSlideX.value
                                        rotationY = wasteFlipY.value
                                        cameraDistance = 12f * density.density
                                    }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.14f))
                            )
                        }
                    }
                }

                // 4 Foundation Slots (♠ ♥ ♦ ♣) with arrival pulse
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    ClassicSolitaireEngine.foundationSuits.forEachIndexed { fIdx, suit ->
                        val pile = state.foundations[fIdx]
                        val top = pile.lastOrNull()
                        val isSel = selection?.fromFoundation == fIdx
                        val canReceive = selectedCard != null &&
                            ClassicSolitaireEngine.canMoveToFoundation(selectedCard, fIdx, state.foundations)
                        val isHintTarget = activeHint?.toFoundation == fIdx
                        val foundationPulse = remember(fIdx) { Animatable(1f) }
                        LaunchedEffect(pile.size, reduceMotion) {
                            if (pile.isNotEmpty() && !reduceMotion) {
                                foundationPulse.snapTo(1.22f)
                                foundationPulse.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = if (fastMode) 820f else 420f))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(width = 46.dp, height = 64.dp)
                                .zIndex(if (isSel) 10f else 0f)
                                .graphicsLayer {
                                    scaleX = foundationPulse.value
                                    scaleY = foundationPulse.value
                                }
                                .clickable(
                                    enabled = !isAutoCompleting && !state.won,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    val curSel = selection
                                    if (curSel != null && curSel.fromFoundation != fIdx) {
                                        val moved = ClassicSolitaireEngine.moveToFoundation(state, curSel, fIdx)
                                        if (moved != null) {
                                            applyMove(moved)
                                            return@clickable
                                        } else {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onPlaySfx(SolitaireSfx.ERROR)
                                            selection = null
                                            return@clickable
                                        }
                                    }
                                    if (top != null) {
                                        val fSel = ClassicSolitaireEngine.Selection(fromFoundation = fIdx)
                                        if (isSel) {
                                            val back = ClassicSolitaireEngine.autoMoveSelection(state, fSel)
                                            if (back != null) applyMove(back) else selection = null
                                        } else {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selection = fSel
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // Unclipped slot background & border underneath so lifted/selected cards never clip!
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (top == null) Color.Black.copy(alpha = 0.18f) else Color.Transparent
                                    )
                                    .border(
                                        width = if (canReceive || isHintTarget) 2.dp else 1.dp,
                                        color = when {
                                            canReceive || isHintTarget -> SolitaireGlowYellow
                                            top == null -> Color.White.copy(alpha = 0.25f)
                                            else -> Color.Transparent
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (top == null) {
                                    Canvas(modifier = Modifier.size(22.dp)) {
                                        drawSuitGlyph(
                                            suit = suit,
                                            color = if (suit.isRedDefault) {
                                                Color(0xFFFCA5A5).copy(alpha = 0.68f)
                                            } else {
                                                Color.White.copy(alpha = 0.55f)
                                            },
                                            cx = size.width * 0.5f,
                                            cy = size.height * 0.5f,
                                            r = size.minDimension * 0.44f
                                        )
                                    }
                                }
                            }
                            if (top != null) {
                                SolitairePlayingCardFace(
                                    card = top,
                                    isSelected = isSel,
                                    backColor = cardBackColor,
                                    eyeTargetInRoot = globalDragPosInRoot,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            // --- Main Area: 7-Column Tableau ---
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val gap = 4.dp
                val colW = (maxWidth - gap * 6) / 7f
                val colStridePx = with(density) { (colW + gap).toPx() }.coerceAtLeast(1f)
                val cardH = (colW * 1.42f).coerceIn(58.dp, 86.dp)
                val baseStep = 21.dp
                val maxColSize = (state.tableau.maxOfOrNull { it.size } ?: 1).coerceAtLeast(1)
                val availH = maxHeight - cardH
                val stepDp = if (maxColSize > 1 && baseStep * (maxColSize - 1) > availH) {
                    (availH / (maxColSize - 1)).coerceAtLeast(12.dp)
                } else {
                    baseStep
                }

                val dragScope = rememberCoroutineScope()
                var dragSelection by remember { mutableStateOf<ClassicSolitaireEngine.Selection?>(null) }
                var dragOffset by remember { mutableStateOf(Offset.Zero) }
                val dragAnimX = remember { Animatable(0f) }
                val dragAnimY = remember { Animatable(0f) }
                val dragScale = remember { Animatable(1f) }
                var hoverCol by remember { mutableStateOf<Int?>(null) }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    state.tableau.forEachIndexed { colIdx, col ->
                        val isHintDst = activeHint?.toTableau == colIdx
                        val curDrag = dragSelection
                        val isLegalHoverDst = hoverCol == colIdx && curDrag != null &&
                            curDrag.colIndex != colIdx &&
                            ClassicSolitaireEngine.moveToTableau(state, curDrag, colIdx) != null
                        Box(
                            modifier = Modifier
                                .width(colW)
                                .fillMaxHeight()
                                .zIndex(if (dragSelection?.colIndex == colIdx) 50f else 0f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    val curSel = selection ?: return@clickable
                                    val moved = ClassicSolitaireEngine.moveToTableau(state, curSel, colIdx)
                                    if (moved != null) {
                                        applyMove(moved)
                                    } else {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onPlaySfx(SolitaireSfx.ERROR)
                                        selection = null
                                    }
                                }
                        ) {
                            // Empty column slot
                            if (col.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(cardH)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black.copy(alpha = 0.16f))
                                        .border(
                                            width = if (isHintDst || isLegalHoverDst) 2.2.dp else 1.dp,
                                            color = if (isHintDst || isLegalHoverDst) SolitaireGlowYellow else Color.White.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("K", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.35f))
                                }
                            } else {
                                col.forEachIndexed { rowIdx, card ->
                                    val curDragSel = dragSelection
                                    val curTapSel = selection
                                    val isDraggingThisCard = curDragSel?.colIndex == colIdx &&
                                        rowIdx >= curDragSel.startRow
                                    val isSel = curTapSel?.colIndex == colIdx &&
                                        rowIdx >= curTapSel.startRow
                                    val isHintSrc = activeHint?.selection?.colIndex == colIdx &&
                                        activeHint?.selection?.startRow == rowIdx
                                    var prevFaceUp by remember(card.id) { mutableStateOf(card.faceUp) }
                                    val flipY = remember(card.id) { Animatable(0f) }
                                    LaunchedEffect(card.faceUp, reduceMotion) {
                                        if (card.faceUp && !prevFaceUp && !reduceMotion) {
                                            flipY.snapTo(-90f)
                                            flipY.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = if (fastMode) 900f else 440f))
                                        }
                                        prevFaceUp = card.faceUp
                                    }
                                    var cardPosInRoot by remember(card.id) { mutableStateOf(Offset.Zero) }
                                    SolitairePlayingCardFace(
                                        card = card,
                                        isSelected = isSel || isHintSrc || isDraggingThisCard,
                                        isChainHighlight = (isHintDst || isLegalHoverDst) && rowIdx == col.lastIndex,
                                        backColor = cardBackColor,
                                        eyeTargetInRoot = globalDragPosInRoot,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(cardH)
                                            .offset(y = stepDp * rowIdx)
                                            .onGloballyPositioned { coords ->
                                                cardPosInRoot = coords.positionInRoot()
                                            }
                                            .zIndex(if (isDraggingThisCard) 100f + rowIdx else rowIdx.toFloat())
                                            .graphicsLayer {
                                                if (isDraggingThisCard) {
                                                    translationX = dragAnimX.value
                                                    translationY = dragAnimY.value
                                                    rotationZ = (dragAnimX.value * 0.035f).coerceIn(-10f, 10f)
                                                    scaleX = dragScale.value
                                                    scaleY = dragScale.value
                                                }
                                                rotationY = flipY.value
                                                cameraDistance = 12f * density.density
                                            }
                                            .pointerInput(card.id, card.faceUp, colIdx, rowIdx, state.tableau, colStridePx, isAutoCompleting) {
                                                if (isAutoCompleting || !card.faceUp || !ClassicSolitaireEngine.isMovableStack(latestState.tableau.getOrNull(colIdx).orEmpty(), rowIdx)) return@pointerInput
                                                detectDragGestures(
                                                    onDragStart = { start ->
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        val sel = ClassicSolitaireEngine.Selection(colIndex = colIdx, startRow = rowIdx)
                                                        dragSelection = sel
                                                        selection = sel
                                                        dragOffset = Offset.Zero
                                                        hoverCol = colIdx
                                                        globalDragPosInRoot = cardPosInRoot + start
                                                        dragScope.launch {
                                                            dragAnimX.snapTo(0f)
                                                            dragAnimY.snapTo(0f)
                                                            if (reduceMotion) {
                                                                dragScale.snapTo(1f)
                                                            } else {
                                                                dragScale.animateTo(1.06f, androidx.compose.animation.core.spring(dampingRatio = 0.65f, stiffness = 700f))
                                                            }
                                                        }
                                                    },
                                                    onDrag = { change, amount ->
                                                        change.consume()
                                                        dragOffset += amount
                                                        dragScope.launch {
                                                            dragAnimX.snapTo(dragOffset.x)
                                                            dragAnimY.snapTo(dragOffset.y)
                                                        }
                                                        globalDragPosInRoot = cardPosInRoot + change.position
                                                        val dst = (colIdx + (dragOffset.x / colStridePx).roundToInt()).coerceIn(0, 6)
                                                        hoverCol = dst
                                                    },
                                                    onDragEnd = {
                                                        val curDrag = dragSelection
                                                        val dst = hoverCol
                                                        val endDragY = dragOffset.y
                                                        val curState = latestState
                                                        hoverCol = null
                                                        globalDragPosInRoot = null
                                                        var moved: ClassicSolitaireEngine.State? = null
                                                        var attemptedDrop = false
                                                        if (curDrag != null) {
                                                            val srcColNow = curState.tableau.getOrNull(colIdx).orEmpty()
                                                            val isTopCard = curDrag.startRow == srcColNow.lastIndex && srcColNow.isNotEmpty()
                                                            val draggedUpThresholdPx = with(density) { (-64).dp.toPx() }
                                                            if (isTopCard && endDragY < draggedUpThresholdPx) {
                                                                attemptedDrop = true
                                                                for (fIdx in 0..3) {
                                                                    moved = ClassicSolitaireEngine.moveToFoundation(curState, curDrag, fIdx)
                                                                    if (moved != null) break
                                                                }
                                                            }
                                                            if (moved == null && dst != null && dst != colIdx) {
                                                                attemptedDrop = true
                                                                moved = ClassicSolitaireEngine.moveToTableau(curState, curDrag, dst)
                                                            }
                                                        }
                                                        if (moved != null) {
                                                            dragSelection = null
                                                            dragOffset = Offset.Zero
                                                            dragScope.launch {
                                                                dragAnimX.snapTo(0f)
                                                                dragAnimY.snapTo(0f)
                                                                dragScale.snapTo(1f)
                                                            }
                                                            applyMove(moved)
                                                        } else {
                                                            if (attemptedDrop) {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                onPlaySfx(SolitaireSfx.ERROR)
                                                            }
                                                            dragOffset = Offset.Zero
                                                            dragScope.launch {
                                                                if (reduceMotion) {
                                                                    dragAnimX.snapTo(0f)
                                                                    dragAnimY.snapTo(0f)
                                                                    dragScale.snapTo(1f)
                                                                } else {
                                                                    val posSpec = androidx.compose.animation.core.spring<Float>(dampingRatio = 0.76f, stiffness = 520f, visibilityThreshold = 0.5f)
                                                                    val scaleSpec = androidx.compose.animation.core.spring<Float>(dampingRatio = 0.76f, stiffness = 520f, visibilityThreshold = 0.004f)
                                                                    launch { dragAnimX.animateTo(0f, posSpec) }
                                                                    launch { dragScale.animateTo(1f, scaleSpec) }
                                                                    dragAnimY.animateTo(0f, posSpec)
                                                                }
                                                                dragSelection = null
                                                            }
                                                        }
                                                    },
                                                    onDragCancel = {
                                                        hoverCol = null
                                                        globalDragPosInRoot = null
                                                        dragOffset = Offset.Zero
                                                        dragScope.launch {
                                                            if (reduceMotion) {
                                                                dragAnimX.snapTo(0f)
                                                                dragAnimY.snapTo(0f)
                                                                dragScale.snapTo(1f)
                                                            } else {
                                                                val posSpec = androidx.compose.animation.core.spring<Float>(dampingRatio = 0.76f, stiffness = 520f, visibilityThreshold = 0.5f)
                                                                val scaleSpec = androidx.compose.animation.core.spring<Float>(dampingRatio = 0.76f, stiffness = 520f, visibilityThreshold = 0.004f)
                                                                launch { dragAnimX.animateTo(0f, posSpec) }
                                                                launch { dragScale.animateTo(1f, scaleSpec) }
                                                                dragAnimY.animateTo(0f, posSpec)
                                                            }
                                                            dragSelection = null
                                                        }
                                                    }
                                                )
                                            }
                                            .clickable(
                                                enabled = card.faceUp && !isAutoCompleting,
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                val curSel = selection
                                                val tapSel = ClassicSolitaireEngine.Selection(colIndex = colIdx, startRow = rowIdx)
                                                if (curSel == null) {
                                                    if (ClassicSolitaireEngine.isMovableStack(col, rowIdx)) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        selection = tapSel
                                                    }
                                                } else if (curSel.colIndex == colIdx && curSel.startRow == rowIdx) {
                                                    val auto = ClassicSolitaireEngine.autoMoveSelection(state, curSel)
                                                    if (auto != null) applyMove(auto) else selection = null
                                                } else {
                                                    val moved = ClassicSolitaireEngine.moveToTableau(state, curSel, colIdx)
                                                    if (moved != null) {
                                                        applyMove(moved)
                                                    } else if (ClassicSolitaireEngine.isMovableStack(col, rowIdx)) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        selection = tapSel
                                                    } else {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onPlaySfx(SolitaireSfx.ERROR)
                                                        selection = null
                                                    }
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- Bottom Toolbar (v1.1.3 parity: New Deal / Hint / Undo / Auto-Complete) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClassicBottomPill(
                    label = "新局",
                    icon = Icons.Filled.Refresh,
                    highlighted = isDeadEnd,
                    enabled = true,
                    onClick = {
                        selection = null
                        activeHint = null
                        isAutoCompleting = false
                        onNewGame(state.drawCount)
                    }
                )
                ClassicBottomPill(
                    label = "提示",
                    icon = Icons.Outlined.Lightbulb,
                    highlighted = false,
                    enabled = !state.won,
                    onClick = {
                        val h = ClassicSolitaireEngine.findHint(state)
                        if (h != null) {
                            activeHint = h
                            hintMessage = h.message
                        } else {
                            hintMessage = "暂无可行移动，可尝试新开一局"
                        }
                    }
                )
                ClassicBottomPill(
                    label = "撤销",
                    icon = Icons.AutoMirrored.Filled.Undo,
                    highlighted = false,
                    enabled = canUndo && !isAutoCompleting,
                    onClick = {
                        selection = null
                        onPlaySfx(SolitaireSfx.DEAL)
                        onUndo()
                    }
                )
                ClassicBottomPill(
                    label = "自动收牌",
                    icon = Icons.Filled.AutoAwesome,
                    highlighted = canAutoComplete,
                    enabled = canAutoComplete && !isAutoCompleting,
                    onClick = { isAutoCompleting = true }
                )
            }
        }

        // Floating Hint / Dead-end toast overlay (zero layout shift on 7-column tableau)
        val showDeadEndBanner = isDeadEnd && !isAutoCompleting && hintMessage == null
        val showHintBanner = hintMessage != null
        val showClassicBanner = showDeadEndBanner || showHintBanner
        var lastClassicMsg by remember { mutableStateOf("") }
        var lastClassicDeadEnd by remember { mutableStateOf(false) }
        if (showDeadEndBanner) {
            lastClassicMsg = "当前已无可用步法 · 点击重开新局"
            lastClassicDeadEnd = true
        } else {
            val curHint = hintMessage
            if (curHint != null) {
                lastClassicMsg = curHint
                lastClassicDeadEnd = false
            }
        }
        AnimatedVisibility(
            visible = showClassicBanner,
            enter = fadeIn(tween(150)) + slideInVertically(tween(180)) { it / 2 },
            exit = fadeOut(tween(140)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 74.dp, start = 20.dp, end = 20.dp)
                .zIndex(38f)
        ) {
            Box(
                modifier = Modifier
                    .then(
                        if (lastClassicDeadEnd) {
                            Modifier.solitairePressable(
                                scaleDown = 0.95f,
                                hapticType = HapticFeedbackType.LongPress
                            ) {
                                selection = null
                                activeHint = null
                                isAutoCompleting = false
                                onNewGame(state.drawCount)
                            }
                        } else {
                            Modifier
                        }
                    )
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(if (lastClassicDeadEnd) Color(0xEC991B1B) else Color(0xDC14171F))
                    .border(
                        width = 0.9.dp,
                        color = if (lastClassicDeadEnd) SolitaireGlowYellow.copy(alpha = 0.72f) else Color(0xFF6EE7B7).copy(alpha = 0.45f),
                        shape = CircleShape
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = lastClassicMsg,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (lastClassicDeadEnd) Color.White else Color(0xFF6EE7B7)
                )
            }
        }

        // Victory overlay
        SolitaireAnimatedOverlay(visible = state.won, zIndex = 50f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .zIndex(50f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 32.dp)
                        .shadow(16.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF171A21))
                        .border(1.6.dp, SolitaireGlowYellow.copy(alpha = 0.72f), RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "经典接龙胜利！",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireGlowYellow
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("得分", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            Text("${state.score}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("步数", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            Text("${state.moves}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("用时", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            Text(
                                String.format(java.util.Locale.US, "%02d:%02d", mins, secs),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                    val bestTimeStr = if (stats.bestTimeSec > 0) {
                        String.format(java.util.Locale.US, "%02d:%02d", stats.bestTimeSec / 60, stats.bestTimeSec % 60)
                    } else "--:--"
                    val fewestMovesStr = if (stats.fewestMoves > 0) "${stats.fewestMoves}" else "--"
                    Text(
                        text = "累计胜场 ${stats.wins} · 连胜 ${stats.currentStreak} · 抽3胜 ${stats.draw3Wins}",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                    Text(
                        text = "最佳用时 $bestTimeStr · 最少步数 $fewestMovesStr",
                        fontSize = 11.sp,
                        color = SolitaireGlowYellow.copy(alpha = 0.86f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .solitairePressable(scaleDown = 0.95f, onClick = onBack)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text("返回大厅", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Box(
                            modifier = Modifier
                                .solitairePressable(
                                    scaleDown = 0.95f,
                                    hapticType = HapticFeedbackType.LongPress
                                ) { onNewGame(state.drawCount) }
                                .clip(CircleShape)
                                .background(SolitaireGlowYellow)
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text("再来一局", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1F2422))
                        }
                    }
                }
            }
        }

        // Confirmation overlay when switching draw-1 / draw-3 mid-game (unified dark SolitaireConfirmDialog)
        var lastPendingDrawSwitch by remember { mutableStateOf<Int?>(null) }
        if (pendingDrawSwitch != null) lastPendingDrawSwitch = pendingDrawSwitch
        SolitaireAnimatedOverlay(visible = pendingDrawSwitch != null, zIndex = 135f) {
            val targetDraw = lastPendingDrawSwitch ?: return@SolitaireAnimatedOverlay
            SolitaireConfirmDialog(
                title = "切换为「抽 $targetDraw」？",
                message = "切换抽牌规则将会重新开始当前牌局。",
                confirmText = "重开并切换",
                destructive = false,
                onConfirm = {
                    pendingDrawSwitch = null
                    selection = null
                    activeHint = null
                    isAutoCompleting = false
                    onNewGame(targetDraw)
                },
                onDismiss = { pendingDrawSwitch = null }
            )
        }
    }
}

@Composable
private fun ClassicBottomPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    highlighted: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .solitairePressable(enabled = enabled, scaleDown = 0.94f, onClick = onClick)
            .clip(CircleShape)
            .background(
                when {
                    highlighted -> SolitaireGlowYellow
                    enabled -> Color.Black.copy(alpha = 0.28f)
                    else -> Color.Black.copy(alpha = 0.12f)
                }
            )
            .border(
                width = 1.dp,
                color = if (highlighted) Color(0xFF1F2422).copy(alpha = 0.4f) else Color.White.copy(alpha = if (enabled) 0.20f else 0.08f),
                shape = CircleShape
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = when {
                highlighted -> Color(0xFF1F2422)
                enabled -> Color.White
                else -> Color.White.copy(alpha = 0.35f)
            },
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                highlighted -> Color(0xFF1F2422)
                enabled -> Color.White
                else -> Color.White.copy(alpha = 0.35f)
            }
        )
    }
}
