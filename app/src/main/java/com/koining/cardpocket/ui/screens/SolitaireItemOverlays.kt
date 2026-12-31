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

@Composable
internal fun HeightTierBurstOverlay(
    bFrac: Float,
    bonusText: String,
    bp: Float,
    triggerColFrac: Float = 0.5f
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(18f)
    ) {
        val y = size.height * bFrac
        val fade = (1f - bp).coerceIn(0f, 1f)
        val cx = (size.width * triggerColFrac).coerceIn(size.width * 0.12f, size.width * 0.88f)
        // Full crossed dashed line gold flash
        drawLine(
            color = SolitaireGlowYellow.copy(alpha = fade * 0.42f),
            start = Offset(0f, y),
            end = Offset(size.width - 42f, y),
            strokeWidth = 3.2f * fade + 1f
        )
        // Local column burst shockwave line
        drawLine(
            color = SolitaireGlowYellow.copy(alpha = fade * 0.95f),
            start = Offset((cx - size.width * 0.24f * bp).coerceAtLeast(0f), y),
            end = Offset((cx + size.width * 0.24f * bp).coerceAtMost(size.width), y),
            strokeWidth = 5f * fade + 1.6f
        )
        // Expanding local ring right at the column crossing point
        drawCircle(
            color = Color(0xFFFEF08A).copy(alpha = fade * 0.72f),
            radius = 12f + bp * 54f,
            center = Offset(cx, y),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.6f * fade + 0.8f)
        )
        val count = 14
        for (i in 0 until count) {
            val dir = if (i % 2 == 0) 1f else -1f
            val rank = (i / 2 + 1).toFloat()
            val px = cx + dir * (size.width * 0.08f * rank * bp + 18f * bp)
            val arcY = y - (24f + (i % 3) * 18f) * kotlin.math.sin(bp * kotlin.math.PI).toFloat() + (i % 2) * 10f * bp
            val r = (7f - (i % 3) * 1.4f) * (1f - bp * 0.55f)
            val col = when (i % 3) {
                0 -> SolitaireGlowYellow
                1 -> Color(0xFFFEF08A)
                else -> Color(0xFFFFFFFF)
            }
            val pDiamond = androidx.compose.ui.graphics.Path().apply {
                moveTo(px, arcY - r)
                lineTo(px + r * 0.85f, arcY)
                lineTo(px, arcY + r)
                lineTo(px - r * 0.85f, arcY)
                close()
            }
            drawPath(pDiamond, color = col.copy(alpha = fade))
        }
    }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(19f)
    ) {
        val pillX = (maxWidth * triggerColFrac - 44.dp).coerceIn(8.dp, (maxWidth - 96.dp).coerceAtLeast(8.dp))
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = pillX, y = maxHeight * bFrac + 10.dp - (bp * 20f).dp)
                .graphicsLayer {
                    val pop = if (bp < 0.2f) 0.72f + (bp / 0.2f) * 0.40f else 1.12f - (bp - 0.2f) * 0.14f
                    scaleX = pop
                    scaleY = pop
                    alpha = if (bp < 0.65f) 1f else (1f - (bp - 0.65f) / 0.35f).coerceIn(0f, 1f)
                }
                .clip(CircleShape)
                .background(Color(0xFF1F2422).copy(alpha = 0.92f))
                .border(1.2.dp, SolitaireGlowYellow, CircleShape)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = "$bonusText 倍率!",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = SolitaireGlowYellow
            )
        }
    }
}

@Composable
internal fun KingBossEntranceBanner(
    stage: Int,
    stageBoss: SolitaireRoguelikeEngine.KingChallenge,
    extraChallenges: List<SolitaireRoguelikeEngine.KingChallenge> = emptyList(),
    fastMode: Boolean,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    var showBossBanner by remember(stage) { mutableStateOf(true) }
    var isDismissing by remember(stage) { mutableStateOf(false) }
    val scrimAnim = remember(stage) { Animatable(0f) }
    val portraitAnim = remember(stage) { Animatable(0f) }
    val bubbleAnim = remember(stage) { Animatable(0f) }

    LaunchedEffect(stage, isDismissing) {
        if (!isDismissing) {
            launch {
                scrimAnim.animateTo(1f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            }
            launch {
                portraitAnim.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 320f))
            }
            delay(140L)
            bubbleAnim.animateTo(1f, spring(dampingRatio = 0.64f, stiffness = 400f))
            delay(if (fastMode) 2200L else 3600L)
            isDismissing = true
        } else {
            launch {
                bubbleAnim.animateTo(0f, tween(durationMillis = 150, easing = androidx.compose.animation.core.FastOutLinearInEasing))
            }
            delay(40L)
            launch {
                portraitAnim.animateTo(0f, tween(durationMillis = 210, easing = androidx.compose.animation.core.FastOutLinearInEasing))
            }
            scrimAnim.animateTo(0f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
            delay(40L)
            showBossBanner = false
        }
    }
    if (!showBossBanner) return

    val (npcRank, npcAccent) = when (stageBoss) {
        SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT -> 13 to SolitaireCardRed
        SolitaireRoguelikeEngine.KingChallenge.SHADOW_TABLE -> 12 to SolitaireCardBlack
        SolitaireRoguelikeEngine.KingChallenge.SHORT_CHAIN_TAX -> 13 to SolitaireCardBlack
        SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN -> 12 to SolitaireCardRed
        SolitaireRoguelikeEngine.KingChallenge.HIGH_ULTIMATUM -> 13 to Color(0xFFB45309)
        SolitaireRoguelikeEngine.KingChallenge.NO_TENS -> 13 to Color(0xFF475569)
        SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT -> 13 to SolitaireCardBlack
        SolitaireRoguelikeEngine.KingChallenge.ASCENDING_ORDER -> 12 to Color(0xFF0F766E)
        SolitaireRoguelikeEngine.KingChallenge.SAME_COLOR_OATH -> 12 to Color(0xFF7E22CE)
        SolitaireRoguelikeEngine.KingChallenge.MISER_TAX -> 13 to Color(0xFF9A3412)
    }
    val npcLine = stageBoss.introLine

    val nodY: Float
    val eyeShift: Float
    if (reduceMotion) {
        nodY = 0f
        eyeShift = 0f
    } else {
        val infinite = rememberInfiniteTransition(label = "royal_npc_bob")
        nodY = infinite.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 780, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "royal_npc_nod"
        ).value
        eyeShift = infinite.animateFloat(
            initialValue = -1.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "royal_npc_eyes"
        ).value
    }
    val scrimP = scrimAnim.value.coerceIn(0f, 1f)
    val portraitP = portraitAnim.value
    val portraitAlpha = portraitP.coerceIn(0f, 1f)
    val bubbleP = bubbleAnim.value
    val bubbleAlpha = bubbleP.coerceIn(0f, 1f)
    val density = LocalDensity.current
    val portraitDropPx = with(density) { (if (isDismissing) 32.dp else 48.dp).toPx() }
    val bubbleSlidePx = with(density) { 10.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.36f * scrimP))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { if (!isDismissing) isDismissing = true },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(0.86f)
        ) {
            // Beat 1: Frameless royal character rising onto the felt with gentle tilt + nod & eye glance
            Canvas(
                modifier = Modifier
                    .graphicsLayer {
                        val s = (if (isDismissing) 0.80f else 0.65f) + (if (isDismissing) 0.20f else 0.35f) * portraitP
                        scaleX = s
                        scaleY = s
                        alpha = portraitAlpha
                        translationY = nodY + (1f - portraitP) * portraitDropPx
                        rotationZ = if (isDismissing) (1f - portraitP) * 4f else (1f - portraitP) * -6f
                    }
                    .size(width = 124.dp, height = 132.dp)
            ) {
                drawGeometricCourtPortrait(
                    rank = npcRank,
                    accent = npcAccent,
                    eyeShiftX = eyeShift,
                    eyeShiftY = 0.4f
                )
            }

            // Beat 2: Playful borderless comic speech bubble blooming from pointer tip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val s = (if (isDismissing) 0.82f else 0.72f) + (if (isDismissing) 0.18f else 0.28f) * bubbleP
                        scaleX = s
                        scaleY = s
                        alpha = bubbleAlpha
                        translationY = -(1f - bubbleP) * bubbleSlidePx
                        rotationZ = -1.4f * bubbleAlpha
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                    }
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Canvas(modifier = Modifier.size(width = 20.dp, height = 10.dp)) {
                    val tri = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, size.height)
                        lineTo(size.width * 0.44f, 0f)
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(tri, color = Color.White)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = npcAccent.copy(alpha = 0.22f),
                            spotColor = Color.Black.copy(alpha = 0.28f)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "“",
                        fontSize = 38.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Black,
                        color = npcAccent.copy(alpha = 0.22f),
                        style = androidx.compose.ui.text.TextStyle(
                            platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                        ),
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = npcLine.trim().removePrefix("「").removeSuffix("」"),
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SolitaireInkDark,
                            textAlign = TextAlign.Center,
                            lineHeight = 21.sp
                        )
                        if (extraChallenges.isNotEmpty()) {
                            Text(
                                text = "叠加规则：" + extraChallenges.joinToString(" · ") { "${it.title}（${it.desc}）" },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = npcAccent,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }
                    Text(
                        text = "”",
                        fontSize = 30.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = npcAccent.copy(alpha = 0.18f),
                        style = androidx.compose.ui.text.TextStyle(
                            platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                        ),
                        modifier = Modifier.align(Alignment.BottomEnd)
                    )
                }
            }
        }
    }
}

internal fun powerItemAccent(item: SolitaireRoguelikeEngine.PowerItemType): Color = when (item) {
    SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE -> Color(0xFF10B981)
    SolitaireRoguelikeEngine.PowerItemType.WILD_CARD -> Color(0xFF3B82F6)
    SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> Color(0xFFEC4899)
    SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> Color(0xFF0EA5E9)
    SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> Color(0xFF6366F1)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD -> Color(0xFFF59E0B)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GLASS -> Color(0xFF06B6D4)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO -> Color(0xFFA855F7)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_IRON -> Color(0xFF475569)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_MAGIC -> Color(0xFF9333EA)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_CLONE -> Color(0xFF0D9488)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_LUCKY -> Color(0xFFE11D48)
    SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK -> Color(0xFF14B8A6)
    SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE -> Color(0xFFEA580C)
    SolitaireRoguelikeEngine.PowerItemType.BURN_CARD -> Color(0xFFDC2626)
}

internal fun powerItemGlyph(item: SolitaireRoguelikeEngine.PowerItemType): String = when (item) {
    SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE -> "↻"
    SolitaireRoguelikeEngine.PowerItemType.WILD_CARD -> "+"
    SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> "◐"
    SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> "▲"
    SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> "▼"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD -> "★"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GLASS -> "◆"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO -> "◎"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_IRON -> "■"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_MAGIC -> "✦"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_CLONE -> "⧉"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_LUCKY -> "♣"
    SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK -> "⧉"
    SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE -> "⚒"
    SolitaireRoguelikeEngine.PowerItemType.BURN_CARD -> "🔥"
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ConsumableItemMiniCard(
    item: SolitaireRoguelikeEngine.PowerItemType,
    count: Int,
    isBeingDragged: Boolean,
    enabled: Boolean = true,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragFinish: (Offset, Offset) -> Unit,
    onDragCancel: (Offset, Offset) -> Unit
) {
    val itemAccent = powerItemAccent(item)
    val itemGlyph = powerItemGlyph(item)
    var slotCenterInRoot by remember(item) { mutableStateOf(Offset.Zero) }
    var dragAccum by remember(item) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .padding(top = 4.dp)
            .size(width = 38.dp, height = 50.dp)
            .onGloballyPositioned { coords ->
                val p = coords.positionInRoot()
                slotCenterInRoot = Offset(p.x + coords.size.width / 2f, p.y + coords.size.height / 2f)
            }
            .graphicsLayer {
                alpha = if (isBeingDragged) 0.28f else 1f
            }
            .shadow(3.dp, RoundedCornerShape(7.dp))
            .clip(RoundedCornerShape(7.dp))
            .background(Color.White)
            .border(0.8.dp, Color.Black.copy(alpha = 0.08f), RoundedCornerShape(7.dp))
            .combinedClickable(
                enabled = enabled,
                onClick = onTap,
                onLongClick = onLongPress
            )
            .pointerInput(item, enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        dragAccum = Offset.Zero
                        onDragStart(slotCenterInRoot)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragAccum += dragAmount
                        onDragMove(slotCenterInRoot + dragAccum)
                    },
                    onDragEnd = {
                        val start = slotCenterInRoot
                        val end = slotCenterInRoot + dragAccum
                        dragAccum = Offset.Zero
                        onDragFinish(start, end)
                    },
                    onDragCancel = {
                        val start = slotCenterInRoot
                        val end = slotCenterInRoot + dragAccum
                        dragAccum = Offset.Zero
                        onDragCancel(start, end)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width, size.height * 0.42f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path, color = itemAccent.copy(alpha = 0.88f))
        }
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.2.dp, itemAccent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = itemGlyph,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = itemAccent
            )
        }
        if (count > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1F2422))
                    .padding(horizontal = 4.dp, vertical = 0.5.dp)
            ) {
                Text(
                    text = "$count",
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SolitaireGlowYellow
                )
            }
        }
    }
}

@Composable
internal fun ConsumableItemOverlayFace(
    item: SolitaireRoguelikeEngine.PowerItemType,
    hasTargetHit: Boolean,
    elevationDp: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val accent = powerItemAccent(item)
    val glyph = powerItemGlyph(item)
    Box(
        modifier = modifier
            .shadow(elevationDp, RoundedCornerShape(7.dp))
            .clip(RoundedCornerShape(7.dp))
            .background(Color.White)
            .border(
                width = if (hasTargetHit) 2.2.dp else 1.2.dp,
                color = if (hasTargetHit) SolitaireGlowYellow else accent,
                shape = RoundedCornerShape(7.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width, size.height * 0.42f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path, color = accent.copy(alpha = 0.88f))
        }
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.2.dp, accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(glyph, fontSize = 12.sp, fontWeight = FontWeight.Black, color = accent)
        }
    }
}

@Composable
internal fun ConsumableItemDragOverlay(
    draggingItem: SolitaireRoguelikeEngine.PowerItemType?,
    draggingPosInRoot: Offset,
    tableOriginInRoot: Offset,
    hasTargetHit: Boolean,
    returningItem: SolitaireRoguelikeEngine.PowerItemType?,
    returningStart: Offset,
    returningEnd: Offset,
    returningTick: Int,
    fastMode: Boolean,
    onReturnFinished: () -> Unit
) {
    val density = LocalDensity.current
    val halfW = with(density) { 19.dp.toPx() }
    val halfH = with(density) { 25.dp.toPx() }

    if (draggingItem != null) {
        val localPos = draggingPosInRoot - tableOriginInRoot
        ConsumableItemOverlayFace(
            item = draggingItem,
            hasTargetHit = hasTargetHit,
            elevationDp = 10.dp,
            modifier = Modifier
                .zIndex(52f)
                .size(width = 38.dp, height = 50.dp)
                .graphicsLayer {
                    translationX = localPos.x - halfW
                    translationY = localPos.y - halfH
                    val s = if (hasTargetHit) 1.30f else 1.20f
                    scaleX = s
                    scaleY = s
                }
        )
    }

    if (returningItem != null) {
        val pAnim = remember(returningTick) { Animatable(0f) }
        LaunchedEffect(returningTick) {
            pAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (fastMode) 130 else 200,
                    easing = androidx.compose.animation.core.CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                )
            )
            onReturnFinished()
        }
        val p = pAnim.value
        val curRoot = Offset(
            returningStart.x + (returningEnd.x - returningStart.x) * p,
            returningStart.y + (returningEnd.y - returningStart.y) * p
        )
        val localPos = curRoot - tableOriginInRoot
        ConsumableItemOverlayFace(
            item = returningItem,
            hasTargetHit = false,
            elevationDp = (10f * (1f - p)).dp,
            modifier = Modifier
                .zIndex(51f)
                .size(width = 38.dp, height = 50.dp)
                .graphicsLayer {
                    translationX = localPos.x - halfW
                    translationY = localPos.y - halfH
                    val s = 1.20f - 0.20f * p
                    scaleX = s
                    scaleY = s
                }
        )
    }
}
