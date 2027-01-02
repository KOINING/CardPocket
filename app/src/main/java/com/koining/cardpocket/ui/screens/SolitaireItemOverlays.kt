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
    targetScore: Double = 0.0,
    extraChallenges: List<SolitaireRoguelikeEngine.KingChallenge> = emptyList(),
    fastMode: Boolean,
    reduceMotion: Boolean = false,
    shouldPlayIntro: Boolean = true,
    onFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showBossBanner by remember(stage) { mutableStateOf(shouldPlayIntro) }
    var isDismissing by remember(stage) { mutableStateOf(false) }
    val scrimAnim = remember(stage) { Animatable(0f) }
    val portraitAnim = remember(stage) { Animatable(0f) }
    val bubbleAnim = remember(stage) { Animatable(0f) }

    LaunchedEffect(stage, isDismissing, shouldPlayIntro) {
        if (!showBossBanner) return@LaunchedEffect
        if (!isDismissing) {
            launch {
                scrimAnim.animateTo(1f, tween(durationMillis = if (reduceMotion) 120 else 260, easing = FastOutSlowInEasing))
            }
            launch {
                if (reduceMotion) portraitAnim.snapTo(1f)
                else portraitAnim.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 320f))
            }
            delay(if (reduceMotion) 60L else 140L)
            if (reduceMotion) bubbleAnim.snapTo(1f)
            else bubbleAnim.animateTo(1f, spring(dampingRatio = 0.64f, stiffness = 400f))
            delay(if (fastMode) 2200L else 3600L)
            isDismissing = true
        } else {
            launch {
                bubbleAnim.animateTo(0f, tween(durationMillis = if (reduceMotion) 100 else 150, easing = androidx.compose.animation.core.FastOutLinearInEasing))
            }
            delay(40L)
            launch {
                portraitAnim.animateTo(0f, tween(durationMillis = if (reduceMotion) 100 else 210, easing = androidx.compose.animation.core.FastOutLinearInEasing))
            }
            scrimAnim.animateTo(0f, tween(durationMillis = if (reduceMotion) 120 else 240, easing = FastOutSlowInEasing))
            delay(40L)
            showBossBanner = false
            onFinished()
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
        SolitaireRoguelikeEngine.KingChallenge.BAN_ACES -> 1 to Color(0xFFB91C1C)
        SolitaireRoguelikeEngine.KingChallenge.SEALED_PERK -> 13 to Color(0xFF6D28D9)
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
    val bossHaptic = LocalHapticFeedback.current
    val portraitDropPx = with(density) { (if (isDismissing) 32.dp else 48.dp).toPx() }
    val bubbleSlidePx = with(density) { 10.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2E026D).copy(alpha = 0.96f * scrimP),
                        Color(0xFF1F034D).copy(alpha = 0.98f * scrimP)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!isDismissing) {
                    bossHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isDismissing = true
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top stage title matching solitaire(ish) Endless Journey / Stage header
            Text(
                text = if (stage > 18) "无尽远征 · 第 $stage 关" else "国王挑战 · 第 $stage 关",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color.White.copy(alpha = scrimP),
                letterSpacing = 0.5.sp
            )

            // Center Target Score + Twin Golden Flags
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.graphicsLayer {
                    val s = 0.84f + 0.16f * bubbleP
                    scaleX = s
                    scaleY = s
                    alpha = bubbleAlpha
                }
            ) {
                Text(
                    text = "目标分数",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF43F5E)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFACC15))
                    )
                    Text(
                        text = if (targetScore > 0.0) SolitaireRoguelikeEngine.formatScore(targetScore) else "BOSS",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFACC15))
                    )
                }
            }

            // Bottom-center: Geometric King portrait + Golden Coin Row + Boss Name & 1-line Rule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val s = (if (isDismissing) 0.84f else 0.72f) + (if (isDismissing) 0.16f else 0.28f) * portraitP
                        scaleX = s
                        scaleY = s
                        alpha = portraitAlpha
                        translationY = nodY + (1f - portraitP) * portraitDropPx
                    }
                    .padding(bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Canvas(modifier = Modifier.size(width = 88.dp, height = 96.dp)) {
                    drawGeometricCourtPortrait(
                        rank = npcRank,
                        accent = npcAccent,
                        eyeShiftX = eyeShift,
                        eyeShiftY = 0.4f
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Golden coin reward icons row
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        val coinDots = when (stageBoss) {
                            SolitaireRoguelikeEngine.KingChallenge.HIGH_ULTIMATUM -> 8
                            SolitaireRoguelikeEngine.KingChallenge.MISER_TAX -> 6
                            else -> 5
                        }
                        repeat(coinDots) {
                            SolitaireCoinIcon(size = 15.dp)
                        }
                    }
                    Text(
                        text = stageBoss.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFF43F5E)
                    )
                    Text(
                        text = stageBoss.desc,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    if (extraChallenges.isNotEmpty()) {
                        Text(
                            text = "叠加：" + extraChallenges.joinToString(" · ") { "${it.title}（${it.desc}）" },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A)
                        )
                    }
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
        SolitaireRoguelikeEngine.PowerItemType.SUIT_STAMP -> Color(0xFF0284C7)
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_REFRESHER -> Color(0xFF0D9488)
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_MYSTERY -> Color(0xFF7C3AED)
        SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL -> Color(0xFFD97706)
        SolitaireRoguelikeEngine.PowerItemType.COATING_HOLO -> Color(0xFF7C3AED)
        SolitaireRoguelikeEngine.PowerItemType.COATING_ELECTRIC -> Color(0xFF0284C7)
        SolitaireRoguelikeEngine.PowerItemType.COATING_SHIFTER -> Color(0xFF059669)
        SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST -> Color(0xFF0891B2)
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
    SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE -> "▲"
    SolitaireRoguelikeEngine.PowerItemType.BURN_CARD -> "✕"
        SolitaireRoguelikeEngine.PowerItemType.SUIT_STAMP -> "♠"
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_REFRESHER -> "↻"
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_MYSTERY -> "?"
        SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL -> "✦"
        SolitaireRoguelikeEngine.PowerItemType.COATING_HOLO -> "◈"
        SolitaireRoguelikeEngine.PowerItemType.COATING_ELECTRIC -> "⚡"
        SolitaireRoguelikeEngine.PowerItemType.COATING_SHIFTER -> "⟳"
        SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST -> "◇"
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
    onDragCancel: (Offset, Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemAccent = powerItemAccent(item)
    val itemGlyph = powerItemGlyph(item)
    var slotCenterInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragAccum by remember { mutableStateOf(Offset.Zero) }
    val itemHaptic = LocalHapticFeedback.current
    val curEnabled by rememberUpdatedState(enabled)
    val curOnDragStart by rememberUpdatedState(onDragStart)
    val curOnDragMove by rememberUpdatedState(onDragMove)
    val curOnDragFinish by rememberUpdatedState(onDragFinish)
    val curOnDragCancel by rememberUpdatedState(onDragCancel)
    val cardShape = RoundedCornerShape(6.dp)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 38.dp, height = 50.dp)
                .onGloballyPositioned { coords ->
                    val p = coords.positionInRoot()
                    slotCenterInRoot = Offset(p.x + coords.size.width / 2f, p.y + coords.size.height / 2f)
                }
                .graphicsLayer {
                    alpha = if (isBeingDragged) 0.25f else 1f
                }
                .then(
                    if (enabled) {
                        Modifier
                            .shadow(if (isBeingDragged) 0.dp else 2.5.dp, cardShape)
                            .clip(cardShape)
                            .background(Color.White)
                            .border(0.7.dp, Color.Black.copy(alpha = 0.08f), cardShape)
                    } else {
                        Modifier
                            .clip(cardShape)
                            .background(Color.Black.copy(alpha = 0.26f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.10f), cardShape)
                    }
                )
                .combinedClickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTap,
                    onLongClick = {
                        itemHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress()
                    }
                )
                .pointerInput(item) {
                    var dragActive = false
                    detectDragGestures(
                        onDragStart = {
                            if (!curEnabled) {
                                dragActive = false
                                return@detectDragGestures
                            }
                            itemHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            dragActive = true
                            dragAccum = Offset.Zero
                            curOnDragStart(slotCenterInRoot)
                        },
                        onDrag = { change, dragAmount ->
                            if (!dragActive) return@detectDragGestures
                            change.consume()
                            dragAccum += dragAmount
                            curOnDragMove(slotCenterInRoot + dragAccum)
                        },
                        onDragEnd = {
                            if (!dragActive) return@detectDragGestures
                            dragActive = false
                            val start = slotCenterInRoot
                            val end = slotCenterInRoot + dragAccum
                            dragAccum = Offset.Zero
                            curOnDragFinish(start, end)
                        },
                        onDragCancel = {
                            if (!dragActive) return@detectDragGestures
                            dragActive = false
                            val start = slotCenterInRoot
                            val end = slotCenterInRoot + dragAccum
                            dragAccum = Offset.Zero
                            curOnDragCancel(start, end)
                        }
                    )
                }
        ) {
            SolitaireActiveCardFaceCanvas(
                item = item,
                enabled = enabled,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 17.dp flush bottom alignment slot (matches ? slot & Switcher attached price tab height)
        if (count > 1) {
            Box(
                modifier = Modifier
                    .widthIn(min = 30.dp)
                    .height(17.dp)
                    .clip(RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 5.dp, bottomEnd = 5.dp))
                    .background(Color.Black.copy(alpha = if (enabled) 0.36f else 0.20f))
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "×$count",
                    fontSize = 9.5.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = if (enabled) Color.White else Color.White.copy(alpha = 0.38f)
                )
            }
        } else {
            Spacer(modifier = Modifier.height(17.dp))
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
    val isSwitcher = item in SolitaireRoguelikeEngine.SWITCHER_TYPES
    val cardShape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .shadow(elevationDp, cardShape)
            .clip(cardShape)
            .background(Color.White)
            .border(
                width = if (hasTargetHit) 2.2.dp else 0.7.dp,
                color = if (hasTargetHit) SolitaireGlowYellow else Color.Black.copy(alpha = 0.08f),
                shape = cardShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSwitcher) {
            Canvas(modifier = Modifier.size(24.dp, 32.dp)) {
                val w = size.width
                val h = size.height
                val red = Color(0xFFEF3455)
                val ink = Color(0xFF1F2422)
                when (item) {
                    SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> {
                        val top = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.10f, h * 0.44f); lineTo(w * 0.50f, h * 0.08f); lineTo(w * 0.90f, h * 0.44f)
                            lineTo(w * 0.90f, h * 0.60f); lineTo(w * 0.50f, h * 0.25f); lineTo(w * 0.10f, h * 0.60f); close()
                        }
                        val bot = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.10f, h * 0.76f); lineTo(w * 0.50f, h * 0.40f); lineTo(w * 0.90f, h * 0.76f)
                            lineTo(w * 0.90f, h * 0.92f); lineTo(w * 0.50f, h * 0.57f); lineTo(w * 0.10f, h * 0.92f); close()
                        }
                        drawPath(top, red); drawPath(bot, ink)
                    }
                    SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> {
                        val redHalf = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.14f, h * 0.10f); lineTo(w * 0.86f, h * 0.10f); lineTo(w * 0.14f, h * 0.64f); close()
                        }
                        val blackHalf = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.86f, h * 0.36f); lineTo(w * 0.86f, h * 0.90f); lineTo(w * 0.14f, h * 0.90f); close()
                        }
                        drawPath(redHalf, red); drawPath(blackHalf, ink)
                    }
                    SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> {
                        val top = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.10f, h * 0.24f); lineTo(w * 0.50f, h * 0.60f); lineTo(w * 0.90f, h * 0.24f)
                            lineTo(w * 0.90f, h * 0.08f); lineTo(w * 0.50f, h * 0.43f); lineTo(w * 0.10f, h * 0.08f); close()
                        }
                        val bot = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.10f, h * 0.56f); lineTo(w * 0.50f, h * 0.92f); lineTo(w * 0.90f, h * 0.56f)
                            lineTo(w * 0.90f, h * 0.40f); lineTo(w * 0.50f, h * 0.75f); lineTo(w * 0.10f, h * 0.40f); close()
                        }
                        drawPath(top, ink); drawPath(bot, red)
                    }
                    else -> Unit
                }
            }
        } else {
            SolitaireActiveCardFaceCanvas(
                item = item,
                enabled = true,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
internal fun ConsumableItemDragOverlay(
    draggingItem: SolitaireRoguelikeEngine.PowerItemType?,
    draggingStartInRoot: Offset,
    draggingPosInRoot: Offset,
    tableOriginInRoot: Offset,
    hasTargetHit: Boolean,
    returningItem: SolitaireRoguelikeEngine.PowerItemType?,
    returningStart: Offset,
    returningEnd: Offset,
    returningStartRot: Float,
    returningTick: Int,
    fastMode: Boolean,
    reduceMotion: Boolean,
    onReturnFinished: () -> Unit
) {
    val density = LocalDensity.current
    val halfW = with(density) { 19.dp.toPx() }
    val halfH = with(density) { 25.dp.toPx() }

    // Match perk & tableau card drag scale/tilt feel and exact 38×50.dp docked geometry
    val dragScale = remember { Animatable(1f) }
    LaunchedEffect(draggingItem, hasTargetHit, reduceMotion) {
        if (draggingItem == null) {
            dragScale.snapTo(1f)
        } else {
            val targetScale = if (hasTargetHit) 1.12f else 1.18f
            if (reduceMotion) {
                dragScale.snapTo(targetScale)
            } else {
                dragScale.animateTo(targetScale, spring(dampingRatio = 0.62f, stiffness = 420f))
            }
        }
    }

    if (draggingItem != null) {
        val localPos = draggingPosInRoot - tableOriginInRoot
        val dx = draggingPosInRoot.x - draggingStartInRoot.x
        val dragRot = if (reduceMotion) 0f else (dx * 0.04f).coerceIn(-12f, 12f)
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
                    rotationZ = dragRot
                    val s = dragScale.value
                    scaleX = s
                    scaleY = s
                    cameraDistance = 12f * density.density
                }
        )
    }

    if (returningItem != null) {
        val retX = remember(returningTick) { Animatable(returningStart.x) }
        val retY = remember(returningTick) { Animatable(returningStart.y) }
        val retScale = remember(returningTick) { Animatable(if (reduceMotion) 1f else 1.18f) }
        val retRot = remember(returningTick) { Animatable(if (reduceMotion) 0f else returningStartRot) }
        LaunchedEffect(returningTick) {
            if (reduceMotion) {
                onReturnFinished()
                return@LaunchedEffect
            }
            val stiff = if (fastMode) 900f else 520f
            val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
            val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
            val rotSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.15f)
            val jx = launch { retX.animateTo(returningEnd.x, posSpec) }
            val jy = launch { retY.animateTo(returningEnd.y, posSpec) }
            val js = launch { retScale.animateTo(1f, scaleSpec) }
            val jr = launch { retRot.animateTo(0f, rotSpec) }
            jx.join()
            jy.join()
            js.join()
            jr.join()
            onReturnFinished()
        }
        val localPos = Offset(retX.value, retY.value) - tableOriginInRoot
        val elevFrac = ((retScale.value - 1f) / 0.18f).coerceIn(0f, 1f)
        ConsumableItemOverlayFace(
            item = returningItem,
            hasTargetHit = false,
            elevationDp = (2f + 8f * elevFrac).dp,
            modifier = Modifier
                .zIndex(51f)
                .size(width = 38.dp, height = 50.dp)
                .graphicsLayer {
                    translationX = localPos.x - halfW
                    translationY = localPos.y - halfH
                    rotationZ = retRot.value
                    scaleX = retScale.value
                    scaleY = retScale.value
                    cameraDistance = 12f * density.density
                }
        )
    }
}

/**
 * solitaire(ish)-style bottom-left active card face:
 * - Totem cards: crisp diagonal white (top-left) + emerald green (bottom-right) split with centered circular vector Totem badge.
 * - Power / Consumable / Coating cards: pure crisp white card face with bold cyan-blue or red/black vector emblem (zero Chinese text or clutter).
 */
@Composable
internal fun SolitaireActiveCardFaceCanvas(
    item: SolitaireRoguelikeEngine.PowerItemType,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val totem = SolitaireRoguelikeEngine.totemForItem(item)
    val coating = SolitaireRoguelikeEngine.coatingForItem(item)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val alphaScale = if (enabled) 1f else 0.36f

        if (totem != null) {
            // Iconic solitaire(ish) diagonal emerald-green lower-right split
            val greenSplit = androidx.compose.ui.graphics.Path().apply {
                moveTo(w, h * 0.24f)
                lineTo(w, h)
                lineTo(0f, h)
                lineTo(0f, h * 0.84f)
                close()
            }
            drawPath(
                path = greenSplit,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF10B981).copy(alpha = alphaScale),
                        Color(0xFF059669).copy(alpha = alphaScale)
                    ),
                    start = Offset(0f, h),
                    end = Offset(w, h * 0.2f)
                )
            )
            // Centered circular vector Totem badge
            val badgeR = (minOf(w, h) * 0.34f)
            drawCircle(
                color = Color.Black.copy(alpha = 0.14f * alphaScale),
                radius = badgeR + 1.dp.toPx(),
                center = Offset(cx, cy + 1.dp.toPx())
            )
            drawTotemBadgeGlyph(totem = totem, cx = cx, cy = cy, radius = badgeR)
        } else if (coating != null) {
            drawCardCoatingOverlay(coating)
            val ink = when (coating) {
                SolitaireRoguelikeEngine.CardCoating.FOIL -> Color(0xFFD97706)
                SolitaireRoguelikeEngine.CardCoating.HOLO -> Color(0xFF7C3AED)
                SolitaireRoguelikeEngine.CardCoating.ELECTRIC -> Color(0xFF0284C7)
                SolitaireRoguelikeEngine.CardCoating.SHIFTER -> Color(0xFF059669)
            }.copy(alpha = alphaScale)
            val r = minOf(w, h) * 0.28f
            val sw = 2.dp.toPx()
            when (coating) {
                SolitaireRoguelikeEngine.CardCoating.FOIL -> {
                    val star = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx, cy - r); lineTo(cx + r * 0.32f, cy - r * 0.32f)
                        lineTo(cx + r, cy); lineTo(cx + r * 0.32f, cy + r * 0.32f)
                        lineTo(cx, cy + r); lineTo(cx - r * 0.32f, cy + r * 0.32f)
                        lineTo(cx - r, cy); lineTo(cx - r * 0.32f, cy - r * 0.32f)
                        close()
                    }
                    drawPath(star, ink)
                }
                SolitaireRoguelikeEngine.CardCoating.HOLO -> {
                    val diamond = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx, cy - r); lineTo(cx + r * 0.85f, cy)
                        lineTo(cx, cy + r); lineTo(cx - r * 0.85f, cy); close()
                    }
                    drawPath(diamond, ink, style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw))
                    drawCircle(ink, radius = r * 0.26f, center = Offset(cx, cy))
                }
                SolitaireRoguelikeEngine.CardCoating.ELECTRIC -> {
                    val bolt = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx + r * 0.25f, cy - r)
                        lineTo(cx - r * 0.45f, cy + r * 0.08f)
                        lineTo(cx + r * 0.05f, cy + r * 0.08f)
                        lineTo(cx - r * 0.25f, cy + r)
                        lineTo(cx + r * 0.50f, cy - r * 0.12f)
                        lineTo(cx, cy - r * 0.12f)
                        close()
                    }
                    drawPath(bolt, ink)
                }
                SolitaireRoguelikeEngine.CardCoating.SHIFTER -> {
                    val up1 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx - r * 0.7f, cy + r * 0.1f); lineTo(cx, cy - r * 0.65f); lineTo(cx + r * 0.7f, cy + r * 0.1f)
                    }
                    val up2 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx - r * 0.7f, cy + r * 0.7f); lineTo(cx, cy - r * 0.05f); lineTo(cx + r * 0.7f, cy + r * 0.7f)
                    }
                    drawPath(up1, ink, style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                    drawPath(up2, ink, style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                }
            }
        } else {
            val cyan = Color(0xFF0EA5E9).copy(alpha = alphaScale)
            val red = Color(0xFFEF3455).copy(alpha = alphaScale)
            val ink = Color(0xFF1F2422).copy(alpha = alphaScale)
            val r = minOf(w, h) * 0.30f
            val sw = 2.dp.toPx()
            when (item) {
                SolitaireRoguelikeEngine.PowerItemType.WILD_CARD -> {
                    drawWildAsteriskGlyph(color = red, cx = cx, cy = cy, r = r * 1.05f)
                }
                SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK -> {
                    // Iconic solitaire(ish) red/black horizontal stack bars
                    val barW = w * 0.56f
                    val barH = h * 0.11f
                    val left = cx - barW * 0.5f
                    val colors = listOf(ink, red, ink, red)
                    colors.forEachIndexed { idx, col ->
                        val top = h * 0.20f + idx * (barH + h * 0.05f)
                        drawRoundRect(
                            color = col,
                            topLeft = Offset(left, top),
                            size = androidx.compose.ui.geometry.Size(barW, barH),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }
                }
                SolitaireRoguelikeEngine.PowerItemType.SUIT_STAMP -> {
                    // Iconic red/black split circle stamp
                    drawArc(
                        color = red,
                        startAngle = -90f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - r, cy - r),
                        size = androidx.compose.ui.geometry.Size(r * 2f, r * 2f)
                    )
                    drawArc(
                        color = ink,
                        startAngle = 90f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - r, cy - r),
                        size = androidx.compose.ui.geometry.Size(r * 2f, r * 2f)
                    )
                }
                SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST -> {
                    // Cyan mini-card outline + downward spawn arrow (matches solitaire(ish) '[4] ↓' style)
                    drawRoundRect(
                        color = cyan,
                        topLeft = Offset(cx - r * 0.72f, cy - r * 1.05f),
                        size = androidx.compose.ui.geometry.Size(r * 1.44f, r * 1.25f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw * 0.9f)
                    )
                    drawLine(cyan, Offset(cx - r * 0.35f, cy - r * 0.45f), Offset(cx + r * 0.35f, cy - r * 0.45f), strokeWidth = sw)
                    val down = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx - r * 0.50f, cy + r * 0.52f)
                        lineTo(cx, cy + r * 1.05f)
                        lineTo(cx + r * 0.50f, cy + r * 0.52f)
                    }
                    drawPath(down, cyan, style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                }
                SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE -> {
                    // Cyan mini-card outline + upward boost arrow
                    drawRoundRect(
                        color = cyan,
                        topLeft = Offset(cx - r * 0.72f, cy - r * 0.25f),
                        size = androidx.compose.ui.geometry.Size(r * 1.44f, r * 1.25f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw * 0.9f)
                    )
                    drawLine(cyan, Offset(cx, cy + r * 0.12f), Offset(cx, cy + r * 0.62f), strokeWidth = sw * 0.9f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    drawLine(cyan, Offset(cx - r * 0.26f, cy + r * 0.37f), Offset(cx + r * 0.26f, cy + r * 0.37f), strokeWidth = sw * 0.9f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    val up = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx - r * 0.50f, cy - r * 0.55f)
                        lineTo(cx, cy - r * 1.05f)
                        lineTo(cx + r * 0.50f, cy - r * 0.55f)
                    }
                    drawPath(up, cyan, style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                }
                SolitaireRoguelikeEngine.PowerItemType.BURN_CARD -> {
                    // Bold red X / burn slash
                    drawLine(red, Offset(cx - r * 0.75f, cy - r * 0.75f), Offset(cx + r * 0.75f, cy + r * 0.75f), strokeWidth = sw * 1.2f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    drawLine(red, Offset(cx + r * 0.75f, cy - r * 0.75f), Offset(cx - r * 0.75f, cy + r * 0.75f), strokeWidth = sw * 1.2f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
                SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE -> {
                    // Cyan dual circular refresh arcs
                    drawArc(
                        color = cyan,
                        startAngle = -140f,
                        sweepAngle = 125f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.85f, cy - r * 0.85f),
                        size = androidx.compose.ui.geometry.Size(r * 1.7f, r * 1.7f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )
                    drawArc(
                        color = cyan,
                        startAngle = 40f,
                        sweepAngle = 125f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.85f, cy - r * 0.85f),
                        size = androidx.compose.ui.geometry.Size(r * 1.7f, r * 1.7f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )
                }
                SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> {
                    val padX = w * 0.16f
                    val gw = w - padX * 2f
                    val padY = h * 0.16f
                    val gh = h - padY * 2f
                    val top = androidx.compose.ui.graphics.Path().apply {
                        moveTo(padX + gw * 0.10f, padY + gh * 0.44f)
                        lineTo(padX + gw * 0.50f, padY + gh * 0.08f)
                        lineTo(padX + gw * 0.90f, padY + gh * 0.44f)
                        lineTo(padX + gw * 0.90f, padY + gh * 0.60f)
                        lineTo(padX + gw * 0.50f, padY + gh * 0.25f)
                        lineTo(padX + gw * 0.10f, padY + gh * 0.60f)
                        close()
                    }
                    val bot = androidx.compose.ui.graphics.Path().apply {
                        moveTo(padX + gw * 0.10f, padY + gh * 0.76f)
                        lineTo(padX + gw * 0.50f, padY + gh * 0.40f)
                        lineTo(padX + gw * 0.90f, padY + gh * 0.76f)
                        lineTo(padX + gw * 0.90f, padY + gh * 0.92f)
                        lineTo(padX + gw * 0.50f, padY + gh * 0.57f)
                        lineTo(padX + gw * 0.10f, padY + gh * 0.92f)
                        close()
                    }
                    drawPath(top, red)
                    drawPath(bot, ink)
                }
                SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> {
                    val padX = w * 0.16f
                    val gw = w - padX * 2f
                    val padY = h * 0.16f
                    val gh = h - padY * 2f
                    val redHalf = androidx.compose.ui.graphics.Path().apply {
                        moveTo(padX + gw * 0.14f, padY + gh * 0.10f)
                        lineTo(padX + gw * 0.86f, padY + gh * 0.10f)
                        lineTo(padX + gw * 0.14f, padY + gh * 0.64f)
                        close()
                    }
                    val blackHalf = androidx.compose.ui.graphics.Path().apply {
                        moveTo(padX + gw * 0.86f, padY + gh * 0.36f)
                        lineTo(padX + gw * 0.86f, padY + gh * 0.90f)
                        lineTo(padX + gw * 0.14f, padY + gh * 0.90f)
                        close()
                    }
                    drawPath(redHalf, red)
                    drawPath(blackHalf, ink)
                }
                SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> {
                    val padX = w * 0.16f
                    val gw = w - padX * 2f
                    val padY = h * 0.16f
                    val gh = h - padY * 2f
                    val top = androidx.compose.ui.graphics.Path().apply {
                        moveTo(padX + gw * 0.10f, padY + gh * 0.24f)
                        lineTo(padX + gw * 0.50f, padY + gh * 0.60f)
                        lineTo(padX + gw * 0.90f, padY + gh * 0.24f)
                        lineTo(padX + gw * 0.90f, padY + gh * 0.08f)
                        lineTo(padX + gw * 0.50f, padY + gh * 0.43f)
                        lineTo(padX + gw * 0.10f, padY + gh * 0.08f)
                        close()
                    }
                    val bot = androidx.compose.ui.graphics.Path().apply {
                        moveTo(padX + gw * 0.10f, padY + gh * 0.56f)
                        lineTo(padX + gw * 0.50f, padY + gh * 0.92f)
                        lineTo(padX + gw * 0.90f, padY + gh * 0.56f)
                        lineTo(padX + gw * 0.90f, padY + gh * 0.40f)
                        lineTo(padX + gw * 0.50f, padY + gh * 0.75f)
                        lineTo(padX + gw * 0.10f, padY + gh * 0.40f)
                        close()
                    }
                    drawPath(top, ink)
                    drawPath(bot, red)
                }
                else -> {
                    drawCircle(cyan, radius = r * 0.55f, center = Offset(cx, cy))
                }
            }
        }
    }
}

/**
 * solitaire(ish)-style leftmost '?' mystery active card draw slot:
 * Always sits at the left anchor of the bottom-left active card hand with an escalating coin tag (🪙 2, 4, 6...).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SolitaireMysteryDrawCardSlot(
    cost: Int,
    canDraw: Boolean,
    isOccupied: Boolean = false,
    onDraw: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(6.dp)
    val tabShape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 5.dp, bottomEnd = 5.dp)
    val mysteryHaptic = LocalHapticFeedback.current
    val coinActive = !isOccupied && canDraw
    val mysteryInteraction = remember { MutableInteractionSource() }
    val isMysteryPressed by mysteryInteraction.collectIsPressedAsState()
    val mysteryPressScale by animateFloatAsState(
        targetValue = if (isMysteryPressed && !isOccupied) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 520f),
        label = "mystery_press_scale"
    )
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = mysteryPressScale
                scaleY = mysteryPressScale
            }
            .then(
                if (!isOccupied) {
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .combinedClickable(
                            interactionSource = mysteryInteraction,
                            indication = null,
                            onClick = { onDraw() },
                            onLongClick = {
                                mysteryHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLongPress()
                            }
                        )
                } else Modifier
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        if (!isOccupied) {
            Box(
                modifier = Modifier
                    .size(width = 38.dp, height = 50.dp)
                    .clip(cardShape)
                    .background(Color.Black.copy(alpha = if (canDraw) 0.28f else 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White.copy(alpha = if (canDraw) 0.16f else 0.09f)
                )
            }
        } else {
            Spacer(modifier = Modifier.size(width = 38.dp, height = 50.dp))
        }
        Row(
            modifier = Modifier
                .widthIn(min = 30.dp)
                .height(17.dp)
                .clip(tabShape)
                .background(Color.Black.copy(alpha = if (coinActive) 0.36f else 0.20f))
                .padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
        ) {
            SolitaireCoinIcon(
                size = 11.dp,
                alpha = if (coinActive) 1f else 0.32f
            )
            Text(
                text = "$cost",
                fontSize = 10.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Black,
                color = if (coinActive) Color.White else Color.White.copy(alpha = 0.34f)
            )
        }
    }
}
