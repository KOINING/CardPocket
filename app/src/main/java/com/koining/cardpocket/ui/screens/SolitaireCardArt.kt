package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val SolitaireCardRed = Color(0xFFEF3455)
internal val SolitaireCardBlack = Color(0xFF1C1F21)
internal val SolitaireCardCream = Color(0xFFF5F2EB)
internal val SolitaireCardEdge = Color(0xFFD6CEC0)
internal val SolitaireCardBackBlue = Color(0xFF168AD4)
internal val SolitaireGlowYellow = Color(0xFFFDE047)
internal val SolitaireTableWarmTop = Color(0xFFD19668)
internal val SolitaireTableWarmBottom = Color(0xFF9F6742)
internal val SolitaireTableDarkTop = Color(0xFF5A3B28)
internal val SolitaireTableDarkBottom = Color(0xFF332116)

/**
 * Unified solitaire(ish)-style flat-geometric gold coin icon:
 * warm golden-orange rim, bright sunny yellow face, subtle top highlight, and centered vertical bar.
 */
@Composable
internal fun SolitaireCoinIcon(
    size: Dp = 20.dp,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (alpha < 0.999f) {
                    m.graphicsLayer(
                        alpha = alpha,
                        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                    )
                } else m
            }
    ) {
        val d = this.size.minDimension
        val r = d * 0.5f
        val center = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
        // Outer golden-orange rim
        drawCircle(
            color = Color(0xFFEA8C1E),
            radius = r,
            center = center
        )
        // Inner bright yellow coin body
        drawCircle(
            color = Color(0xFFFACC15),
            radius = r * 0.80f,
            center = center
        )
        // Subtle inner rim highlight
        drawCircle(
            color = Color(0xFFFEF08A).copy(alpha = 0.55f),
            radius = r * 0.72f,
            center = center,
            style = Stroke(width = (d * 0.055f).coerceAtLeast(0.8f))
        )
        // Centered vertical embossed bar (solitaire(ish) coin signature)
        val barW = (d * 0.145f).coerceAtLeast(1.4f)
        val barH = (d * 0.44f).coerceAtLeast(4f)
        drawRoundRect(
            color = Color(0xFFD97706),
            topLeft = Offset(center.x - barW * 0.5f, center.y - barH * 0.5f),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(barW * 0.5f, barW * 0.5f)
        )
    }
}


internal enum class SolitaireTableTheme(
    val title: String,
    val top: Color,
    val mid: Color,
    val bottom: Color,
    val swatch: Color,
    val cardBackColor: Color
) {
    AUTO("随关轮换", Color(0xFF289C7B), Color(0xFF1B775E), Color(0xFF125442), Color(0xFF10B981), SolitaireCardBackBlue),
    EMERALD("翡翠绿", Color(0xFF2AA583), Color(0xFF1C7E64), Color(0xFF125846), Color(0xFF1F8F71), SolitaireCardRed),
    ROYAL_BLUE("皇家蓝", Color(0xFF2457BC), Color(0xFF1A4296), Color(0xFF112C68), Color(0xFF1E4EAE), SolitaireCardRed),
    CRIMSON("绯红绒", Color(0xFFA01E38), Color(0xFF7B142A), Color(0xFF560D1D), Color(0xFF8C1830), SolitaireCardBackBlue),
    CARAMEL("暖焦糖", Color(0xFFD19668), Color(0xFFBE8155), Color(0xFF9F6742), Color(0xFFC28457), SolitaireCardBackBlue),
    DUSK_PEAKS("暮色山峦", Color(0xFF5B3B6B), Color(0xFFA95B6E), Color(0xFF42274A), Color(0xFFC06C72), SolitaireCardBackBlue),
    STARRY_FELT("星空长桌", Color(0xFF141E3B), Color(0xFF1F305C), Color(0xFF0E162B), Color(0xFF283E74), SolitaireCardRed);

    fun resolveForStage(stage: Int): SolitaireTableTheme {
        if (this != AUTO) return this
        val cycle = listOf(EMERALD, ROYAL_BLUE, CRIMSON, CARAMEL, DUSK_PEAKS, STARRY_FELT)
        return cycle[(stage - 1).coerceAtLeast(0) % cycle.size]
    }
}

internal enum class SolitaireCardBackTheme(
    val title: String,
    val color: Color
) {
    FOLLOW_TABLE("跟随牌桌", SolitaireCardBackBlue),
    BLUE("经典蓝", SolitaireCardBackBlue),
    RED("绯红", SolitaireCardRed),
    EMERALD("翡翠绿", Color(0xFF15803D)),
    PURPLE("皇家紫", Color(0xFF6D28D9)),
    OBSIDIAN("曜石黑", Color(0xFF1F2422));

    fun resolve(activeTableTheme: SolitaireTableTheme): Color =
        if (this == FOLLOW_TABLE) activeTableTheme.cardBackColor else color
}

/**
 * Realistic tactile felt card tabletop background inspired by solitaire(ish),
 * supporting multiple felt colors, soft overhead table light, subtle weave grain, and center watermark.
 */
@Composable
internal fun SolitaireTabletopBackground(
    theme: SolitaireTableTheme = SolitaireTableTheme.EMERALD,
    stage: Int = 1,
    isDark: Boolean = false,
    showWatermark: Boolean = true,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val active = theme.resolveForStage(stage)
    val dim = if (isDark) 0.78f else 1f
    val topCol = Color(active.top.red * dim, active.top.green * dim, active.top.blue * dim, 1f)
    val midCol = Color(active.mid.red * dim, active.mid.green * dim, active.mid.blue * dim, 1f)
    val botCol = Color(active.bottom.red * dim, active.bottom.green * dim, active.bottom.blue * dim, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(topCol, midCol, botCol)))
    ) {
        // Tactile felt lighting pool + soft edge vignette + ultra-subtle woven cross-grain
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Overhead soft warm pool light
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.11f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.34f),
                    radius = w * 0.95f
                ),
                radius = w * 0.95f,
                center = Offset(w * 0.5f, h * 0.34f)
            )
            // Subtle woven diagonal felt lines (very faint for authentic cloth texture)
            val step = 18f
            val grainColor = Color.White.copy(alpha = 0.022f)
            var x = -h
            while (x < w + h) {
                drawLine(
                    color = grainColor,
                    start = Offset(x, 0f),
                    end = Offset(x + h, h),
                    strokeWidth = 1f
                )
                x += step
            }
            // Scenic low-contrast vector silhouettes for unlockable landscape tabletop themes
            when (active) {
                SolitaireTableTheme.DUSK_PEAKS -> {
                    // Soft low sunset sun glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFDE68A).copy(alpha = 0.26f),
                                Color(0xFFFDA4AF).copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.50f, h * 0.62f),
                            radius = w * 0.56f
                        ),
                        radius = w * 0.56f,
                        center = Offset(w * 0.50f, h * 0.62f)
                    )
                    drawCircle(
                        color = Color(0xFFFEF3C7).copy(alpha = 0.20f),
                        radius = w * 0.16f,
                        center = Offset(w * 0.50f, h * 0.62f)
                    )
                    // Distant ridge
                    val farRidge = Path().apply {
                        moveTo(0f, h * 0.78f)
                        lineTo(w * 0.18f, h * 0.68f)
                        lineTo(w * 0.36f, h * 0.74f)
                        lineTo(w * 0.58f, h * 0.65f)
                        lineTo(w * 0.79f, h * 0.72f)
                        lineTo(w, h * 0.66f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(farRidge, color = Color(0xFF3E2247).copy(alpha = 0.42f))
                    // Mid mountain ridge
                    val midRidge = Path().apply {
                        moveTo(0f, h * 0.84f)
                        lineTo(w * 0.22f, h * 0.75f)
                        lineTo(w * 0.46f, h * 0.82f)
                        lineTo(w * 0.68f, h * 0.73f)
                        lineTo(w * 0.89f, h * 0.80f)
                        lineTo(w, h * 0.76f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(midRidge, color = Color(0xFF281533).copy(alpha = 0.52f))
                    // Foreground subtle hills
                    val nearRidge = Path().apply {
                        moveTo(0f, h * 0.90f)
                        quadraticTo(w * 0.28f, h * 0.84f, w * 0.55f, h * 0.91f)
                        quadraticTo(w * 0.82f, h * 0.96f, w, h * 0.88f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(nearRidge, color = Color(0xFF1A0D24).copy(alpha = 0.55f))
                }
                SolitaireTableTheme.STARRY_FELT -> {
                    // Subtle aurora wash across upper sky
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(w * 0.26f, h * 0.24f),
                            radius = w * 0.62f
                        ),
                        radius = w * 0.62f,
                        center = Offset(w * 0.26f, h * 0.24f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFA78BFA).copy(alpha = 0.11f), Color.Transparent),
                            center = Offset(w * 0.76f, h * 0.36f),
                            radius = w * 0.54f
                        ),
                        radius = w * 0.54f,
                        center = Offset(w * 0.76f, h * 0.36f)
                    )
                    // Crisp deterministic starfield
                    val stars = listOf(
                        Triple(0.08f, 0.11f, 1.8f), Triple(0.19f, 0.06f, 1.2f), Triple(0.28f, 0.17f, 2.2f),
                        Triple(0.41f, 0.09f, 1.4f), Triple(0.55f, 0.14f, 1.6f), Triple(0.67f, 0.07f, 2.0f),
                        Triple(0.79f, 0.16f, 1.3f), Triple(0.91f, 0.10f, 1.9f), Triple(0.13f, 0.28f, 1.5f),
                        Triple(0.34f, 0.32f, 1.2f), Triple(0.62f, 0.27f, 1.8f), Triple(0.84f, 0.29f, 1.4f),
                        Triple(0.06f, 0.45f, 1.3f), Triple(0.22f, 0.49f, 1.6f), Triple(0.48f, 0.43f, 1.1f),
                        Triple(0.73f, 0.47f, 1.5f), Triple(0.94f, 0.44f, 1.7f), Triple(0.17f, 0.64f, 1.3f),
                        Triple(0.52f, 0.61f, 1.2f), Triple(0.86f, 0.62f, 1.5f)
                    )
                    stars.forEachIndexed { idx, (sx, sy, sr) ->
                        val alpha = if (idx % 3 == 0) 0.46f else if (idx % 2 == 0) 0.30f else 0.20f
                        drawCircle(
                            color = Color(0xFFE0F2FE).copy(alpha = alpha),
                            radius = sr * density,
                            center = Offset(w * sx, h * sy)
                        )
                    }
                    // Faint crescent moon in top right
                    val moonCenter = Offset(w * 0.80f, h * 0.13f)
                    val moonR = w * 0.055f
                    drawCircle(color = Color(0xFFFEF9C3).copy(alpha = 0.22f), radius = moonR, center = moonCenter)
                    drawCircle(color = topCol.copy(alpha = 0.92f), radius = moonR * 0.86f, center = Offset(moonCenter.x - moonR * 0.28f, moonCenter.y - moonR * 0.14f))
                    // Soft night hills along the bottom edge
                    val nightHill = Path().apply {
                        moveTo(0f, h * 0.86f)
                        quadraticTo(w * 0.32f, h * 0.78f, w * 0.64f, h * 0.87f)
                        quadraticTo(w * 0.85f, h * 0.92f, w, h * 0.83f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(nightHill, color = Color(0xFF0A1124).copy(alpha = 0.56f))
                }
                else -> Unit
            }

            // Outer vignette darkening around table edges
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.24f)),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = maxOf(w, h) * 0.72f
                )
            )
        }

        if (!reduceMotion) {
            SolitaireAmbientTableMotes(active = active)
        }
        if (showWatermark) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "solitaire(ish)",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    color = Color.Black.copy(alpha = 0.12f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("♠", "♥", "♣", "♦").forEach { s ->
                        Text(
                            text = s,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black.copy(alpha = 0.13f)
                        )
                    }
                }
            }
        }
        content()
    }
}

/**
 * Crisp geometric playing card face matching reference images 2 & 3:
 * - Solid colored top header bar (red/black) with bold white rank & suit
 * - Cream body with giant suit icon (2..10), giant "A" (Ace), or flat-geometric royal portrait (J/Q/K)
 * - Soft cream paper edge along the bottom
 */
@Composable
internal fun SolitairePlayingCardFace(
    card: SolitaireRoguelikeEngine.Card,
    isSelected: Boolean = false,
    isChainHighlight: Boolean = false,
    modifier: Modifier = Modifier,
    headerFraction: Float = 0.36f,
    cornerRadius: Dp = 8.dp,
    backColor: Color = SolitaireCardBackBlue,
    eyeTargetInRoot: Offset? = null,
    reduceMotion: Boolean = false,
    forgedBonus: Int = 0
) {
    val shape = RoundedCornerShape(cornerRadius)
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = if (reduceMotion) {
            androidx.compose.animation.core.snap()
        } else {
            androidx.compose.animation.core.spring(
                dampingRatio = 0.62f,
                stiffness = 460f
            )
        },
        label = "solitaire_card_scale"
    )
    val liftDp by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (isSelected) (-4).dp else 0.dp,
        animationSpec = if (reduceMotion) {
            androidx.compose.animation.core.snap()
        } else {
            androidx.compose.animation.core.spring(
                dampingRatio = 0.66f,
                stiffness = 440f
            )
        },
        label = "solitaire_card_lift"
    )

    if (!card.faceUp) {
        SolitaireBlueCardBack(
            modifier = modifier.offset(y = liftDp).scale(scale),
            cornerRadius = cornerRadius,
            stackLayers = 0,
            backColor = backColor
        )
        return
    }

    val baseHeaderColor = if (card.isRed) SolitaireCardRed else SolitaireCardBlack
    val headerColor = if (card.isVirtual) {
        if (card.isRed) Color(0xFFF43F5E).copy(alpha = 0.76f) else Color(0xFF0E7490).copy(alpha = 0.80f)
    } else {
        baseHeaderColor
    }
    val totemBorder = when (card.totem) {
        SolitaireRoguelikeEngine.Totem.GOLD -> Color(0xFFF59E0B)
        SolitaireRoguelikeEngine.Totem.GLASS -> Color(0xFF38BDF8)
        SolitaireRoguelikeEngine.Totem.ECHO -> Color(0xFF10B981)
        SolitaireRoguelikeEngine.Totem.IRON -> Color(0xFF94A3B8)
        SolitaireRoguelikeEngine.Totem.MAGIC -> Color(0xFFA855F7)
        SolitaireRoguelikeEngine.Totem.CLONE -> Color(0xFF14B8A6)
        SolitaireRoguelikeEngine.Totem.LUCKY -> Color(0xFF22C55E)
        SolitaireRoguelikeEngine.Totem.REFRESHER -> Color(0xFF06B6D4)
        SolitaireRoguelikeEngine.Totem.MYSTERY -> Color(0xFFE2E8F0)
        null -> null
    }
    val coatingBorder = when (card.coating) {
        SolitaireRoguelikeEngine.CardCoating.FOIL -> Color(0xFFF59E0B)
        SolitaireRoguelikeEngine.CardCoating.HOLO -> Color(0xFF8B5CF6)
        SolitaireRoguelikeEngine.CardCoating.ELECTRIC -> Color(0xFF0EA5E9)
        SolitaireRoguelikeEngine.CardCoating.SHIFTER -> Color(0xFF10B981)
        null -> null
    }
    val outerBorderColor = when {
        isSelected -> SolitaireGlowYellow
        isChainHighlight -> SolitaireGlowYellow.copy(alpha = 0.92f)
        card.isVirtual -> if (card.isRed) Color(0xFFFECDD3).copy(alpha = 0.88f) else Color(0xFFA5F3FC).copy(alpha = 0.88f)
        totemBorder != null -> totemBorder.copy(alpha = 0.92f)
        coatingBorder != null -> coatingBorder.copy(alpha = 0.88f)
        else -> SolitaireCardEdge.copy(alpha = 0.85f)
    }
    val outerBorderWidth = when {
        isSelected || isChainHighlight -> 2.dp
        card.isVirtual || totemBorder != null || coatingBorder != null -> 1.4.dp
        else -> 0.8.dp
    }
    val edgeBgColor = if (card.isVirtual) {
        if (card.isRed) Color(0xFFFDA4AF).copy(alpha = 0.36f) else Color(0xFF38BDF8).copy(alpha = 0.36f)
    } else {
        SolitaireCardEdge
    }
    val cardBaseBgColor = if (card.isVirtual) {
        if (card.isRed) Color(0xFFFFE4E6).copy(alpha = 0.56f) else Color(0xFFCFFAFE).copy(alpha = 0.56f)
    } else {
        SolitaireCardCream
    }

    Box(
        modifier = modifier
            .offset(y = liftDp)
            .scale(scale)
            .shadow(
                elevation = if (isSelected) 8.dp else if (card.isVirtual) 1.5.dp else 3.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (card.isVirtual) 0.14f else 0.25f),
                spotColor = Color.Black.copy(alpha = if (card.isVirtual) 0.16f else 0.28f)
            )
            .clip(shape)
            .background(edgeBgColor)
            .padding(bottom = if (card.isVirtual) 1.dp else 2.dp)
            .clip(shape)
            .background(cardBaseBgColor)
            .border(outerBorderWidth, outerBorderColor, shape)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Strict solitaire(ish) top header bar:
            // - Left: rank label (blank on pure Wild card)
            // - Right: circular vector Totem badge (replaces suit when attached), else Wild '*' or suit glyph
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(headerFraction)
                    .background(headerColor)
                    .padding(horizontal = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (card.wild) {
                    Spacer(modifier = Modifier.size(1.dp))
                } else {
                    Text(
                        text = card.rankLabel,
                        color = Color.White.copy(alpha = if (card.isVirtual) 0.96f else 1f),
                        fontSize = if (card.rankLabel.length >= 2) 10.sp else 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                card.coating?.let { coating ->
                    Canvas(modifier = Modifier.size(8.5.dp)) {
                        drawCoatingHeaderGlyph(coating)
                    }
                }
                when {
                    card.totem != null -> {
                        Canvas(modifier = Modifier.size(13.dp)) {
                            drawTotemBadgeGlyph(
                                totem = card.totem,
                                cx = size.width * 0.5f,
                                cy = size.height * 0.5f,
                                radius = size.minDimension * 0.48f
                            )
                        }
                    }
                    card.wild -> {
                        Canvas(modifier = Modifier.size(11.dp)) {
                            drawWildAsteriskGlyph(
                                color = Color.White,
                                cx = size.width * 0.5f,
                                cy = size.height * 0.5f,
                                r = size.minDimension * 0.46f
                            )
                        }
                    }
                    else -> {
                        Canvas(modifier = Modifier.size(if (card.rankLabel.length >= 2) 9.5.dp else 11.dp)) {
                            drawSuitGlyph(
                                card.suit,
                                Color.White.copy(alpha = if (card.isVirtual) 0.94f else 1f),
                                size.width * 0.5f,
                                size.height * 0.5f,
                                size.minDimension * 0.48f
                            )
                        }
                    }
                }
            }

            // Lower body: Wild '*', Ace 'A', Court Portrait, or Giant Suit + optional Virtual/Coating material layer
            val bodyBrush = when {
                card.isVirtual -> if (card.isRed) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFFDA4AF).copy(alpha = 0.56f),
                            Color(0xFFF472B6).copy(alpha = 0.40f)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF67E8F9).copy(alpha = 0.56f),
                            Color(0xFF22D3EE).copy(alpha = 0.40f)
                        )
                    )
                }
                card.totem != null -> when (card.totem) {
                    SolitaireRoguelikeEngine.Totem.GOLD -> Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
                    SolitaireRoguelikeEngine.Totem.GLASS -> Brush.verticalGradient(listOf(Color(0xFFF0F9FF), Color(0xFFE0F2FE)))
                    SolitaireRoguelikeEngine.Totem.ECHO -> Brush.verticalGradient(listOf(Color(0xFFECFDF5), Color(0xFFD1FAE5)))
                    SolitaireRoguelikeEngine.Totem.IRON -> Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0)))
                    SolitaireRoguelikeEngine.Totem.MAGIC -> Brush.verticalGradient(listOf(Color(0xFFFAF5FF), Color(0xFFEDE9FE)))
                    SolitaireRoguelikeEngine.Totem.CLONE -> Brush.verticalGradient(listOf(Color(0xFFF0FDFA), Color(0xFFCCFBF1)))
                    SolitaireRoguelikeEngine.Totem.LUCKY -> Brush.verticalGradient(listOf(Color(0xFFF0FDF4), Color(0xFFDCFCE7)))
                    SolitaireRoguelikeEngine.Totem.REFRESHER -> Brush.verticalGradient(listOf(Color(0xFFECFEFF), Color(0xFFCFFAFE)))
                    SolitaireRoguelikeEngine.Totem.MYSTERY -> Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0)))
                }
                else -> Brush.verticalGradient(listOf(SolitaireCardCream, Color(0xFFECE6DA)))
            }
            val bodyInkColor = if (card.isVirtual) {
                if (card.isRed) Color(0xFFBE123C).copy(alpha = 0.85f) else Color(0xFF0E7490).copy(alpha = 0.90f)
            } else {
                baseHeaderColor
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - headerFraction)
                    .background(bodyBrush)
                    .border(
                        width = 0.8.dp,
                        color = if (card.isVirtual) Color.White.copy(alpha = 0.32f) else Color.Black.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Virtual card holographic scanline & translucent sheen layer (no text badge)
                if (card.isVirtual) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stripeColor = Color.White.copy(alpha = 0.16f)
                        val step = 5.dp.toPx()
                        var y = step * 0.5f
                        while (y < size.height) {
                            drawLine(
                                color = stripeColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 0.8.dp.toPx()
                            )
                            y += step
                        }
                        drawLine(
                            color = Color.White.copy(alpha = 0.28f),
                            start = Offset(0f, size.height * 0.25f),
                            end = Offset(size.width * 0.65f, 0f),
                            strokeWidth = 2.5.dp.toPx()
                        )
                    }
                }

                // Main center face graphic
                when {
                    card.wild -> Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                        drawWildAsteriskGlyph(
                            color = bodyInkColor,
                            cx = size.width * 0.5f,
                            cy = size.height * 0.5f,
                            r = size.minDimension * 0.44f
                        )
                    }
                    card.rank == 1 -> Text(
                        text = "A",
                        color = bodyInkColor,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                    card.rank in 11..13 -> {
                        var faceCenterInRoot by remember(card.id) { mutableStateOf(Offset.Zero) }
                        val eyeShiftX: Float
                        val eyeShiftY: Float
                        if (eyeTargetInRoot != null && faceCenterInRoot != Offset.Zero) {
                            val dx = eyeTargetInRoot.x - faceCenterInRoot.x
                            val dy = eyeTargetInRoot.y - faceCenterInRoot.y
                            val dist = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
                            val strength = (dist / 220f).coerceIn(0f, 1f)
                            eyeShiftX = (dx / dist) * strength
                            eyeShiftY = (dy / dist) * strength
                        } else {
                            eyeShiftX = 0f
                            eyeShiftY = 0f
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 3.dp, vertical = 2.dp)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    faceCenterInRoot = Offset(
                                        pos.x + coords.size.width * 0.5f,
                                        pos.y + coords.size.height * 0.45f
                                    )
                                }
                        ) {
                            drawGeometricCourtPortrait(
                                rank = card.rank,
                                accent = bodyInkColor,
                                eyeShiftX = eyeShiftX,
                                eyeShiftY = eyeShiftY
                            )
                        }
                    }
                    else -> Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                        drawSuitGlyph(
                            suit = card.suit,
                            color = bodyInkColor,
                            cx = size.width * 0.5f,
                            cy = size.height * 0.5f,
                            r = size.minDimension * 0.46f
                        )
                    }
                }

                // Permanent Rank Forge golden corner stamp at bottom-start
                if (forgedBonus > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 2.dp, start = 2.dp)
                            .clip(RoundedCornerShape(3.5.dp))
                            .background(Color(0xFFB45309).copy(alpha = 0.90f))
                            .border(0.6.dp, Color(0xFFFEF08A).copy(alpha = 0.85f), RoundedCornerShape(3.5.dp))
                            .padding(horizontal = 2.5.dp, vertical = 0.5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+$forgedBonus",
                            fontSize = 6.5.sp,
                            lineHeight = 7.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFFFBEB),
                            maxLines = 1,
                            style = androidx.compose.ui.text.TextStyle(
                                platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    }
                }
            }
        }

        // Full-card material coating finish spanning both exposed header strip and lower card body
        card.coating?.let { coating ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCardCoatingOverlay(coating)
            }
        }
    }
}

/**
 * Crisp 6-spoke geometric Wild '*' asterisk matching solitaire(ish) Wild cards.
 */
internal fun DrawScope.drawWildAsteriskGlyph(
    color: Color,
    cx: Float,
    cy: Float,
    r: Float
) {
    val strokeW = (r * 0.44f).coerceAtLeast(1.8f)
    for (deg in listOf(90.0, 30.0, 150.0)) {
        val rad = deg * PI / 180.0
        val dx = (cos(rad) * r).toFloat()
        val dy = (sin(rad) * r).toFloat()
        drawLine(
            color = color,
            start = Offset(cx - dx, cy - dy),
            end = Offset(cx + dx, cy + dy),
            strokeWidth = strokeW,
            cap = StrokeCap.Butt
        )
    }
}

/**
 * High-contrast circular vector Totem badge rendered directly in the card header (replacing suit)
 * and in shop/deck attachment overlays, matching solitaire(ish) visual language.
 */
internal fun DrawScope.drawTotemBadgeGlyph(
    totem: SolitaireRoguelikeEngine.Totem,
    cx: Float,
    cy: Float,
    radius: Float
) {
    val (fillColor, ringColor, glyphColor) = when (totem) {
        SolitaireRoguelikeEngine.Totem.GOLD -> Triple(Color(0xFFF59E0B), Color(0xFFFEF08A), Color(0xFFFFFBEB))
        SolitaireRoguelikeEngine.Totem.ECHO -> Triple(Color(0xFF10B981), Color(0xFFA7F3D0), Color.White)
        SolitaireRoguelikeEngine.Totem.LUCKY -> Triple(Color(0xFF22C55E), Color(0xFFDCFCE7), Color(0xFF14532D))
        SolitaireRoguelikeEngine.Totem.GLASS -> Triple(Color(0xFF0284C7), Color(0xFFBAE6FD), Color.White)
        SolitaireRoguelikeEngine.Totem.IRON -> Triple(Color(0xFF475569), Color(0xFFE2E8F0), Color.White)
        SolitaireRoguelikeEngine.Totem.MAGIC -> Triple(Color(0xFF9333EA), Color(0xFFE9D5FF), Color.White)
        SolitaireRoguelikeEngine.Totem.CLONE -> Triple(Color(0xFF0D9488), Color(0xFF99F6E4), Color.White)
        SolitaireRoguelikeEngine.Totem.REFRESHER -> Triple(Color(0xFF06B6D4), Color(0xFFCFFAFE), Color.White)
        SolitaireRoguelikeEngine.Totem.MYSTERY -> Triple(Color.White, Color(0xFF1E293B), Color(0xFF0F172A))
    }

    drawCircle(color = fillColor, radius = radius, center = Offset(cx, cy))
    drawCircle(
        color = ringColor,
        radius = radius - (radius * 0.08f),
        center = Offset(cx, cy),
        style = Stroke(width = (radius * 0.18f).coerceAtLeast(1f))
    )

    val g = radius * 0.52f
    val sw = (radius * 0.22f).coerceAtLeast(1.1f)
    when (totem) {
        SolitaireRoguelikeEngine.Totem.GOLD -> {
            // Bold '$' emblem
            drawLine(glyphColor, Offset(cx, cy - g * 1.1f), Offset(cx, cy + g * 1.1f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
            val sPath = Path().apply {
                moveTo(cx + g * 0.55f, cy - g * 0.55f)
                cubicTo(cx - g * 0.75f, cy - g * 0.75f, cx - g * 0.65f, cy - g * 0.05f, cx, cy)
                cubicTo(cx + g * 0.65f, cy + g * 0.05f, cx + g * 0.75f, cy + g * 0.75f, cx - g * 0.55f, cy + g * 0.55f)
            }
            drawPath(sPath, glyphColor, style = Stroke(width = sw, cap = StrokeCap.Round))
        }
        SolitaireRoguelikeEngine.Totem.ECHO -> {
            // Circular retrigger arrow (iconic solitaire(ish) green C-arrow)
            drawArc(
                color = glyphColor,
                startAngle = 35f,
                sweepAngle = 275f,
                useCenter = false,
                topLeft = Offset(cx - g * 0.92f, cy - g * 0.92f),
                size = Size(g * 1.84f, g * 1.84f),
                style = Stroke(width = sw, cap = StrokeCap.Round)
            )
            val tipX = cx + g * 0.72f
            val tipY = cy - g * 0.55f
            val arrow = Path().apply {
                moveTo(tipX, tipY - g * 0.35f)
                lineTo(tipX + g * 0.25f, tipY + g * 0.28f)
                lineTo(tipX - g * 0.38f, tipY + g * 0.12f)
                close()
            }
            drawPath(arrow, glyphColor)
        }
        SolitaireRoguelikeEngine.Totem.LUCKY -> {
            // 4-leaf clover (iconic solitaire(ish) lime clover)
            val lr = g * 0.44f
            val d = g * 0.38f
            drawCircle(glyphColor, radius = lr, center = Offset(cx - d, cy - d))
            drawCircle(glyphColor, radius = lr, center = Offset(cx + d, cy - d))
            drawCircle(glyphColor, radius = lr, center = Offset(cx - d, cy + d))
            drawCircle(glyphColor, radius = lr, center = Offset(cx + d, cy + d))
        }
        SolitaireRoguelikeEngine.Totem.GLASS -> {
            // Crisp diamond refraction prism
            val prism = Path().apply {
                moveTo(cx, cy - g)
                lineTo(cx + g * 0.82f, cy)
                lineTo(cx, cy + g)
                lineTo(cx - g * 0.82f, cy)
                close()
            }
            drawPath(prism, glyphColor)
        }
        SolitaireRoguelikeEngine.Totem.IRON -> {
            // Shield silhouette
            val shield = Path().apply {
                moveTo(cx, cy - g * 0.95f)
                lineTo(cx + g * 0.82f, cy - g * 0.55f)
                lineTo(cx + g * 0.68f, cy + g * 0.30f)
                lineTo(cx, cy + g * 0.98f)
                lineTo(cx - g * 0.68f, cy + g * 0.30f)
                lineTo(cx - g * 0.82f, cy - g * 0.55f)
                close()
            }
            drawPath(shield, glyphColor)
        }
        SolitaireRoguelikeEngine.Totem.MAGIC -> {
            // 4-point sparkle star
            val star = Path().apply {
                moveTo(cx, cy - g * 1.05f)
                lineTo(cx + g * 0.30f, cy - g * 0.30f)
                lineTo(cx + g * 1.05f, cy)
                lineTo(cx + g * 0.30f, cy + g * 0.30f)
                lineTo(cx, cy + g * 1.05f)
                lineTo(cx - g * 0.30f, cy + g * 0.30f)
                lineTo(cx - g * 1.05f, cy)
                lineTo(cx - g * 0.30f, cy - g * 0.30f)
                close()
            }
            drawPath(star, glyphColor)
        }
        SolitaireRoguelikeEngine.Totem.CLONE -> {
            // Two overlapping cards/squares
            val s = g * 0.95f
            drawRoundRect(
                color = glyphColor.copy(alpha = 0.65f),
                topLeft = Offset(cx - g * 0.85f, cy - g * 0.85f),
                size = Size(s, s * 1.1f),
                cornerRadius = CornerRadius(g * 0.2f, g * 0.2f)
            )
            drawRoundRect(
                color = glyphColor,
                topLeft = Offset(cx - g * 0.15f, cy - g * 0.20f),
                size = Size(s, s * 1.1f),
                cornerRadius = CornerRadius(g * 0.2f, g * 0.2f)
            )
        }
        SolitaireRoguelikeEngine.Totem.REFRESHER -> {
            // Dual opposing refresh arcs
            drawArc(
                color = glyphColor,
                startAngle = -140f,
                sweepAngle = 125f,
                useCenter = false,
                topLeft = Offset(cx - g * 0.9f, cy - g * 0.9f),
                size = Size(g * 1.8f, g * 1.8f),
                style = Stroke(width = sw, cap = StrokeCap.Round)
            )
            drawArc(
                color = glyphColor,
                startAngle = 40f,
                sweepAngle = 125f,
                useCenter = false,
                topLeft = Offset(cx - g * 0.9f, cy - g * 0.9f),
                size = Size(g * 1.8f, g * 1.8f),
                style = Stroke(width = sw, cap = StrokeCap.Round)
            )
        }
        SolitaireRoguelikeEngine.Totem.MYSTERY -> {
            // Iconic bold '?' glyph
            val qArc = Path().apply {
                moveTo(cx - g * 0.48f, cy - g * 0.42f)
                cubicTo(cx - g * 0.48f, cy - g * 1.05f, cx + g * 0.56f, cy - g * 1.05f, cx + g * 0.52f, cy - g * 0.36f)
                cubicTo(cx + g * 0.48f, cy + g * 0.04f, cx, cy + g * 0.06f, cx, cy + g * 0.36f)
            }
            drawPath(qArc, glyphColor, style = Stroke(width = sw * 1.05f, cap = StrokeCap.Round))
            drawCircle(glyphColor, radius = sw * 0.58f, center = Offset(cx, cy + g * 0.86f))
        }
    }
}

/**
 * Full-card surface material coating finish spanning both the exposed top header strip and
 * the lower card body so coated cards feel like cohesive foil/holo/plasma materials and stay
 * visually distinct even when stacked in a chain.
 */
internal fun DrawScope.drawCardCoatingOverlay(coating: SolitaireRoguelikeEngine.CardCoating) {
    val w = size.width
    val h = size.height
    when (coating) {
        SolitaireRoguelikeEngine.CardCoating.FOIL -> {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFDE047).copy(alpha = 0.24f),
                        Color(0xFFF59E0B).copy(alpha = 0.06f),
                        Color(0xFFFEF08A).copy(alpha = 0.26f),
                        Color(0xFFD97706).copy(alpha = 0.10f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            // Crisp diagonal metallic specular ribbon crossing both header and body
            val sheen = Path().apply {
                moveTo(w * 0.22f, 0f)
                lineTo(w * 0.50f, 0f)
                lineTo(0f, h * 0.44f)
                lineTo(0f, h * 0.20f)
                close()
            }
            drawPath(sheen, Color(0xFFFEF9C3).copy(alpha = 0.28f))
        }
        SolitaireRoguelikeEngine.CardCoating.HOLO -> {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.26f),
                        Color(0xFFA855F7).copy(alpha = 0.24f),
                        Color(0xFFF472B6).copy(alpha = 0.24f),
                        Color(0xFF22D3EE).copy(alpha = 0.20f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            val prismBand = Path().apply {
                moveTo(w * 0.34f, 0f)
                lineTo(w * 0.62f, 0f)
                lineTo(w * 0.10f, h)
                lineTo(0f, h * 0.78f)
                close()
            }
            drawPath(prismBand, Color.White.copy(alpha = 0.18f))
        }
        SolitaireRoguelikeEngine.CardCoating.ELECTRIC -> {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.28f),
                        Color(0xFF0EA5E9).copy(alpha = 0.08f),
                        Color(0xFF7DD3FC).copy(alpha = 0.24f),
                        Color(0xFF0284C7).copy(alpha = 0.12f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            // Subtle top-edge plasma highlight visible in stacked chains
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFBAE6FD).copy(alpha = 0.30f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.22f
                )
            )
        }
        SolitaireRoguelikeEngine.CardCoating.SHIFTER -> {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF34D399).copy(alpha = 0.26f),
                        Color(0xFF10B981).copy(alpha = 0.07f),
                        Color(0xFF6EE7B7).copy(alpha = 0.24f),
                        Color(0xFF059669).copy(alpha = 0.12f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            val sheen = Path().apply {
                moveTo(w * 0.45f, 0f)
                lineTo(w * 0.74f, 0f)
                lineTo(w * 0.18f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(sheen, Color(0xFFD1FAE5).copy(alpha = 0.20f))
        }
    }
}

/**
 * Minimalist high-contrast micro-glyph rendered in the center of the top exposed header strip
 * so coated cards remain immediately identifiable even when stacked deep in a chain or paired
 * with a Totem.
 */
internal fun DrawScope.drawCoatingHeaderGlyph(coating: SolitaireRoguelikeEngine.CardCoating) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    when (coating) {
        SolitaireRoguelikeEngine.CardCoating.FOIL -> {
            // Crisp 4-point metallic star
            val star = Path().apply {
                moveTo(cx, h * 0.04f)
                lineTo(cx + w * 0.16f, cy - h * 0.16f)
                lineTo(w * 0.96f, cy)
                lineTo(cx + w * 0.16f, cy + h * 0.16f)
                lineTo(cx, h * 0.96f)
                lineTo(cx - w * 0.16f, cy + h * 0.16f)
                lineTo(w * 0.04f, cy)
                lineTo(cx - w * 0.16f, cy - h * 0.16f)
                close()
            }
            drawPath(star, Color(0xFFFEF08A))
        }
        SolitaireRoguelikeEngine.CardCoating.HOLO -> {
            // Crisp hollow prism diamond with bright core
            val outer = Path().apply {
                moveTo(cx, h * 0.06f)
                lineTo(w * 0.94f, cy)
                lineTo(cx, h * 0.94f)
                lineTo(w * 0.06f, cy)
                close()
            }
            drawPath(outer, Color(0xFFF5D0FE), style = Stroke(width = 1.15.dp.toPx(), join = StrokeJoin.Round))
            drawCircle(Color(0xFFE0F2FE), radius = size.minDimension * 0.17f, center = Offset(cx, cy))
        }
        SolitaireRoguelikeEngine.CardCoating.ELECTRIC -> {
            // Compact filled lightning bolt
            val bolt = Path().apply {
                moveTo(w * 0.62f, h * 0.04f)
                lineTo(w * 0.18f, h * 0.54f)
                lineTo(w * 0.50f, h * 0.54f)
                lineTo(w * 0.36f, h * 0.96f)
                lineTo(w * 0.84f, h * 0.42f)
                lineTo(w * 0.52f, h * 0.42f)
                close()
            }
            drawPath(bolt, Color(0xFFBAE6FD))
        }
        SolitaireRoguelikeEngine.CardCoating.SHIFTER -> {
            // Compact upward shift chevron
            val chev = Path().apply {
                moveTo(w * 0.14f, h * 0.72f)
                lineTo(cx, h * 0.22f)
                lineTo(w * 0.86f, h * 0.72f)
            }
            drawPath(
                chev,
                color = Color(0xFFA7F3D0),
                style = Stroke(width = 1.45.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Geometric playing card back matching reference image 5 (supports multiple colors):
 * - White outer border, vivid geometric field color (blue / crimson / emerald / purple / obsidian)
 * - Stacked white hollow diamonds top & bottom, left/right chevrons, 4 corner mini diamonds
 * - Stacked cream deck thickness layers underneath + optional floating count pill (e.g. "3 ▶")
 */
@Composable
internal fun SolitaireBlueCardBack(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
    stackLayers: Int = 3,
    badgeCount: Int? = null,
    backColor: Color = SolitaireCardBackBlue
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (badgeCount != null) {
            // Leave slight top space for the floating count badge
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp)
            ) {
                BlueCardBackStack(shape = shape, cornerRadius = cornerRadius, stackLayers = stackLayers, backColor = backColor)
            }
            // Floating dark pill badge with count + golden play triangle
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFF1F2422))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = badgeCount.toString(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1
                )
                Canvas(modifier = Modifier.size(6.dp)) {
                    val p = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, size.height * 0.5f)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(p, color = Color(0xFFFBBF24))
                }
            }
        } else {
            BlueCardBackStack(shape = shape, cornerRadius = cornerRadius, stackLayers = stackLayers, backColor = backColor)
        }
    }
}

@Composable
private fun BlueCardBackStack(
    shape: RoundedCornerShape,
    cornerRadius: Dp,
    stackLayers: Int,
    backColor: Color = SolitaireCardBackBlue
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (stackLayers > 0) {
            // Bottom cream card layers showing deck thickness
            val layerOffset = (stackLayers * 2.5f).dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = layerOffset)
                    .clip(shape)
                    .background(Color(0xFFC4B9A6))
            )
            if (stackLayers >= 2) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = (layerOffset - 2.dp).coerceAtLeast(1.dp), bottom = 2.dp)
                        .clip(shape)
                        .background(Color(0xFFDCD3C2))
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = (layerOffset - 4.dp).coerceAtLeast(0.dp), bottom = 4.dp)
                    .clip(shape)
                    .background(Color(0xFFEEE8DC))
            )
        }

        // Top colored card back with white geometric diamond/chevron lattice
        val topPadding = if (stackLayers > 0) 6.dp else 0.dp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = topPadding)
                .shadow(3.dp, shape)
                .clip(shape)
                .background(Color.White)
                .padding(2.5.dp)
                .clip(RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(3.dp)))
                .background(backColor)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val stroke = w * 0.085f

                when (backColor) {
                    // Crimson: solitaire(ish)-inspired double diamond lattice
                    SolitaireCardRed -> {
                        val thin = w * 0.055f
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.88f),
                            topLeft = Offset(w * 0.10f, h * 0.08f),
                            size = Size(w * 0.80f, h * 0.84f),
                            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                            style = Stroke(width = thin)
                        )
                        // Large nested diamond frame
                        val outer = Path().apply {
                            moveTo(w * 0.5f, h * 0.14f)
                            lineTo(w * 0.84f, h * 0.5f)
                            lineTo(w * 0.5f, h * 0.86f)
                            lineTo(w * 0.16f, h * 0.5f)
                            close()
                        }
                        drawPath(outer, color = Color.White, style = Stroke(width = stroke * 0.8f, join = StrokeJoin.Miter))
                        val inner = Path().apply {
                            moveTo(w * 0.5f, h * 0.30f)
                            lineTo(w * 0.68f, h * 0.5f)
                            lineTo(w * 0.5f, h * 0.70f)
                            lineTo(w * 0.32f, h * 0.5f)
                            close()
                        }
                        drawPath(inner, color = Color.White.copy(alpha = 0.92f))
                        drawCircle(color = backColor, radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.5f))
                    }
                    // Emerald: diagonal ribbon stripes + center crest
                    Color(0xFF15803D) -> {
                        val stripeColor = Color.White.copy(alpha = 0.24f)
                        val step = w * 0.26f
                        var x = -h
                        while (x < w + h) {
                            drawLine(
                                color = stripeColor,
                                start = Offset(x, 0f),
                                end = Offset(x + h, h),
                                strokeWidth = w * 0.10f
                            )
                            x += step
                        }
                        val crest = Path().apply {
                            moveTo(w * 0.5f, h * 0.31f)
                            lineTo(w * 0.74f, h * 0.5f)
                            lineTo(w * 0.5f, h * 0.69f)
                            lineTo(w * 0.26f, h * 0.5f)
                            close()
                        }
                        drawPath(crest, color = backColor)
                        drawPath(crest, color = Color.White, style = Stroke(width = w * 0.065f))
                        drawCircle(color = Color.White, radius = w * 0.085f, center = Offset(w * 0.5f, h * 0.5f))
                    }
                    // Royal Purple: 8-point starburst medallion + corner dots
                    Color(0xFF6D28D9) -> {
                        val cx = w * 0.5f
                        val cy = h * 0.5f
                        val rOuter = w * 0.34f
                        val rInner = w * 0.14f
                        val star = Path().apply {
                            for (i in 0 until 16) {
                                val r = if (i % 2 == 0) rOuter else rInner
                                val a = i * (PI / 8.0) - PI / 2.0
                                val px = cx + (cos(a) * r).toFloat()
                                val py = cy + (sin(a) * r * 1.15f).toFloat()
                                if (i == 0) moveTo(px, py) else lineTo(px, py)
                            }
                            close()
                        }
                        drawPath(star, color = Color.White.copy(alpha = 0.92f))
                        drawCircle(color = backColor, radius = w * 0.09f, center = Offset(cx, cy))
                        drawCircle(color = Color(0xFFFDE047), radius = w * 0.045f, center = Offset(cx, cy))
                        listOf(
                            Offset(w * 0.18f, h * 0.12f),
                            Offset(w * 0.82f, h * 0.12f),
                            Offset(w * 0.18f, h * 0.88f),
                            Offset(w * 0.82f, h * 0.88f)
                        ).forEach { pt ->
                            drawCircle(color = Color.White.copy(alpha = 0.82f), radius = w * 0.048f, center = pt)
                        }
                    }
                    // Obsidian: subtle charcoal/gold checkerboard + crisp inner frame
                    Color(0xFF1F2422) -> {
                        val cols = 4
                        val rows = 6
                        val cw = w / cols
                        val ch = h / rows
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                if ((r + c) % 2 == 0) {
                                    drawRect(
                                        color = Color.White.copy(alpha = 0.12f),
                                        topLeft = Offset(c * cw, r * ch),
                                        size = Size(cw, ch)
                                    )
                                }
                            }
                        }
                        drawRoundRect(
                            color = Color(0xFFFDE047).copy(alpha = 0.72f),
                            topLeft = Offset(w * 0.12f, h * 0.10f),
                            size = Size(w * 0.76f, h * 0.80f),
                            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                            style = Stroke(width = w * 0.055f)
                        )
                        val mid = Path().apply {
                            moveTo(w * 0.5f, h * 0.36f)
                            lineTo(w * 0.68f, h * 0.5f)
                            lineTo(w * 0.5f, h * 0.64f)
                            lineTo(w * 0.32f, h * 0.5f)
                            close()
                        }
                        drawPath(mid, color = Color(0xFFFDE047).copy(alpha = 0.90f))
                    }
                    // Default / Classic Blue: hollow diamonds + chevrons lattice
                    else -> {
                        fun drawHollowDiamond(cx: Float, cy: Float, rx: Float, ry: Float) {
                            val path = Path().apply {
                                moveTo(cx, cy - ry)
                                lineTo(cx + rx, cy)
                                lineTo(cx, cy + ry)
                                lineTo(cx - rx, cy)
                                close()
                            }
                            drawPath(path, color = Color.White, style = Stroke(width = stroke, join = StrokeJoin.Miter))
                            val dot = Path().apply {
                                moveTo(cx, cy - ry * 0.24f)
                                lineTo(cx + rx * 0.24f, cy)
                                lineTo(cx, cy + ry * 0.24f)
                                lineTo(cx - rx * 0.24f, cy)
                                close()
                            }
                            drawPath(dot, color = Color.White)
                        }

                        drawHollowDiamond(w * 0.5f, h * 0.28f, w * 0.22f, h * 0.145f)
                        drawHollowDiamond(w * 0.5f, h * 0.72f, w * 0.22f, h * 0.145f)

                        val leftChevron = Path().apply {
                            moveTo(0f, h * 0.37f)
                            lineTo(w * 0.22f, h * 0.5f)
                            lineTo(0f, h * 0.63f)
                        }
                        drawPath(leftChevron, color = Color.White, style = Stroke(width = stroke, cap = StrokeCap.Butt, join = StrokeJoin.Miter))

                        val rightChevron = Path().apply {
                            moveTo(w, h * 0.37f)
                            lineTo(w * 0.78f, h * 0.5f)
                            lineTo(w, h * 0.63f)
                        }
                        drawPath(rightChevron, color = Color.White, style = Stroke(width = stroke, cap = StrokeCap.Butt, join = StrokeJoin.Miter))

                        val cr = w * 0.08f
                        listOf(
                            Offset(w * 0.16f, h * 0.10f),
                            Offset(w * 0.84f, h * 0.10f),
                            Offset(w * 0.16f, h * 0.90f),
                            Offset(w * 0.84f, h * 0.90f)
                        ).forEach { pt ->
                            val p = Path().apply {
                                moveTo(pt.x, pt.y - cr)
                                lineTo(pt.x + cr, pt.y)
                                lineTo(pt.x, pt.y + cr)
                                lineTo(pt.x - cr, pt.y)
                                close()
                            }
                            drawPath(p, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Collectible illustrated Skill / Perk card matching reference image 4:
 * vibrant unique color palette + flat-geometric miniature poster artwork per perk.
 */
private val perkDrawableResCache = java.util.concurrent.ConcurrentHashMap<String, Int>()

/**
 * Resolves an optional illustrated card asset in `res/drawable-nodpi/perk_<lowercase_enum>.webp`
 * (or `.png` / vector XML). Returns 0 when absent so cards fall back cleanly to procedural Canvas art.
 */
private fun resolvePerkDrawableResId(
    context: android.content.Context,
    perk: SolitaireRoguelikeEngine.PerkId
): Int {
    val resName = "perk_${perk.name.lowercase(java.util.Locale.ROOT)}"
    return perkDrawableResCache.getOrPut(resName) {
        runCatching {
            context.resources.getIdentifier(resName, "drawable", context.packageName)
        }.getOrDefault(0)
    }
}

@Composable
internal fun SolitairePerkArtCard(
    perk: SolitaireRoguelikeEngine.PerkId,
    unlocked: Boolean = true,
    showLabel: Boolean = false,
    isTriggered: Boolean = false,
    cornerRadius: Dp = 8.dp,
    useFitImage: Boolean = false,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false
) {
    val shape = RoundedCornerShape(cornerRadius)
    val (bgTop, bgBottom, accent) = perkPalette(perk)
    val triggerScale by animateFloatAsState(
        targetValue = if (isTriggered) 1.06f else 1f,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else tween(160),
        label = "perk_trigger_scale"
    )

    val rarity = SolitaireRoguelikeEngine.perkRarity(perk)
    val outerPaper = Color(0xFFFAF7F0)
    val lockedTint = when (perk.category) {
        "筹码" -> Color(0xFF334E5E) to Color(0xFF233642)
        "倍率" -> Color(0xFF5A3742) to Color(0xFF40252E)
        "倍乘" -> Color(0xFF4A3D5C) to Color(0xFF342A42)
        "成长" -> Color(0xFF2F4E45) to Color(0xFF203730)
        "复触" -> Color(0xFF3B435E) to Color(0xFF272D42)
        "规则" -> Color(0xFF2F4D54) to Color(0xFF1F353A)
        "经济" -> Color(0xFF594932) to Color(0xFF3F3322)
        else -> Color(0xFF3A413E) to Color(0xFF262C29)
    }

    Box(
        modifier = modifier
            .scale(triggerScale)
            .shadow(
                elevation = if (isTriggered) 7.dp else if (unlocked) 3.dp else 2.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.16f),
                spotColor = Color.Black.copy(alpha = 0.20f)
            )
            .clip(shape)
            .background(
                if (unlocked) Brush.verticalGradient(listOf(bgTop, bgBottom))
                else Brush.verticalGradient(listOf(lockedTint.first, lockedTint.second))
            )
            .border(
                width = if (isTriggered) 2.dp else 1.dp,
                color = when {
                    isTriggered -> SolitaireGlowYellow
                    unlocked && rarity == SolitaireRoguelikeEngine.PerkRarity.LEGENDARY -> Color(0xFFFDE047).copy(alpha = 0.62f)
                    unlocked && rarity == SolitaireRoguelikeEngine.PerkRarity.RARE -> Color(0xFF93C5FD).copy(alpha = 0.56f)
                    unlocked -> Color.White.copy(alpha = 0.28f)
                    else -> Color.White.copy(alpha = 0.22f)
                },
                shape = shape
            )
    ) {
        if (unlocked) {
            val context = LocalContext.current
            val customArtRes = remember(perk) { resolvePerkDrawableResId(context, perk) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (showLabel) 14.dp else 0.dp),
                contentAlignment = Alignment.Center
            ) {
                if (customArtRes != 0) {
                    Image(
                        painter = painterResource(id = customArtRes),
                        contentDescription = perk.title,
                        contentScale = if (useFitImage) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle static diagonal sheen overlay for Rare / Legendary art cards
                    if (rarity == SolitaireRoguelikeEngine.PerkRarity.LEGENDARY ||
                        rarity == SolitaireRoguelikeEngine.PerkRarity.RARE
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val bandColor = if (rarity == SolitaireRoguelikeEngine.PerkRarity.LEGENDARY) {
                                Color(0xFFFDE047).copy(alpha = 0.14f)
                            } else {
                                Color.White.copy(alpha = 0.12f)
                            }
                            val band = Path().apply {
                                moveTo(size.width * 0.12f, 0f)
                                lineTo(size.width * 0.48f, 0f)
                                lineTo(0f, size.height * 0.54f)
                                lineTo(0f, size.height * 0.18f)
                                close()
                            }
                            drawPath(band, color = bandColor)
                        }
                    }
                } else {
                    // Fallback: procedural flat-geometric poster art tied to perk family & role
                    val centerGlyph = perkCenterGlyph(perk)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (rarity == SolitaireRoguelikeEngine.PerkRarity.LEGENDARY ||
                            rarity == SolitaireRoguelikeEngine.PerkRarity.RARE
                        ) {
                            val bandColor = if (rarity == SolitaireRoguelikeEngine.PerkRarity.LEGENDARY) {
                                Color(0xFFFDE047).copy(alpha = 0.16f)
                            } else {
                                Color.White.copy(alpha = 0.14f)
                            }
                            val band = Path().apply {
                                moveTo(size.width * 0.12f, 0f)
                                lineTo(size.width * 0.52f, 0f)
                                lineTo(0f, size.height * 0.58f)
                                lineTo(0f, size.height * 0.20f)
                                close()
                            }
                            drawPath(band, color = bandColor)
                            val band2 = Path().apply {
                                moveTo(size.width * 0.80f, size.height)
                                lineTo(size.width, size.height * 0.72f)
                                lineTo(size.width, size.height)
                                close()
                            }
                            drawPath(band2, color = bandColor)
                        }
                        drawPerkArtwork(perk, accent)
                    }
                    if (centerGlyph != null) {
                        Text(
                            text = centerGlyph,
                            fontSize = if (centerGlyph.length >= 2) 13.sp else 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1F2422),
                            maxLines = 1
                        )
                    }
                }
            }

            // Tiny top-left dot marker like collectible cards in ref 4
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.72f))
            )

            if (showLabel) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.34f))
                        .padding(horizontal = 3.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = perk.title,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            // Full-bleed mystery card back matching unlocked cards (no outer cream gap)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(Brush.verticalGradient(listOf(lockedTint.first, lockedTint.second)))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val lineColor = Color(0xFFF5F2EB).copy(alpha = 0.085f)
                    val accentFaint = Color(0xFFF5F2EB).copy(alpha = 0.24f)

                    // Subtle diagonal diamond lattice (printed card-back texture)
                    val step = (w * 0.24f).coerceAtLeast(10f)
                    var d = -h
                    while (d < w + h) {
                        drawLine(lineColor, Offset(d, 0f), Offset(d + h, h), strokeWidth = 1f)
                        drawLine(lineColor, Offset(d, h), Offset(d + h, 0f), strokeWidth = 1f)
                        d += step
                    }

                    // Delicate inner hairline frame
                    val inset = w * 0.10f
                    drawRoundRect(
                        color = Color(0xFFF5F2EB).copy(alpha = 0.22f),
                        topLeft = Offset(inset, inset),
                        size = Size(w - inset * 2f, h - inset * 2f),
                        cornerRadius = CornerRadius(inset * 0.7f, inset * 0.7f),
                        style = Stroke(width = 1f)
                    )

                    // 4 miniature corner diamond pips (signature solitaire(ish) geometric charm)
                    val pipOffset = inset + w * 0.08f
                    val pipR = (w * 0.045f).coerceAtLeast(2f)
                    val corners = listOf(
                        Offset(pipOffset, pipOffset),
                        Offset(w - pipOffset, pipOffset),
                        Offset(pipOffset, h - pipOffset),
                        Offset(w - pipOffset, h - pipOffset)
                    )
                    corners.forEach { c ->
                        val dp = Path().apply {
                            moveTo(c.x, c.y - pipR)
                            lineTo(c.x + pipR, c.y)
                            lineTo(c.x, c.y + pipR)
                            lineTo(c.x - pipR, c.y)
                            close()
                        }
                        drawPath(dp, color = Color(0xFFF5F2EB).copy(alpha = 0.42f))
                    }

                    // Central diamond-framed medallion seal
                    val cx = w * 0.5f
                    val cy = if (showLabel) h * 0.44f else h * 0.5f
                    val mr = minOf(w, h) * 0.26f
                    val outerDiamond = Path().apply {
                        moveTo(cx, cy - mr * 1.18f)
                        lineTo(cx + mr * 1.18f, cy)
                        lineTo(cx, cy + mr * 1.18f)
                        lineTo(cx - mr * 1.18f, cy)
                        close()
                    }
                    drawPath(outerDiamond, color = lockedTint.second.copy(alpha = 0.72f))
                    drawPath(outerDiamond, color = accentFaint, style = Stroke(width = 1.2f))
                }

                // Crisp geometric question mark centered in medallion
                Text(
                    text = "?",
                    fontSize = if (showLabel) 15.sp else 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFF5F2EB).copy(alpha = 0.82f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = if (showLabel) (-6).dp else 0.dp)
                )

                // Soft understated bottom label for Solidex grid
                if (showLabel) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 5.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.24f))
                            .padding(horizontal = 7.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "未发现",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            color = Color(0xFFF5F2EB).copy(alpha = 0.76f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

internal fun perkCategoryColor(category: String): Color = when (category) {
    "筹码" -> Color(0xFF0EA5E9)
    "倍率" -> Color(0xFFEF4444)
    "倍乘" -> Color(0xFF7C3AED)
    "成长" -> Color(0xFF10B981)
    "复触" -> Color(0xFFF59E0B)
    "规则" -> Color(0xFF14B8A6)
    "经济" -> Color(0xFFEAB308)
    else -> Color(0xFF64748B)
}

internal fun perkRarityColor(rarity: SolitaireRoguelikeEngine.PerkRarity): Color = when (rarity) {
    SolitaireRoguelikeEngine.PerkRarity.LEGENDARY -> Color(0xFFD97706)
    SolitaireRoguelikeEngine.PerkRarity.RARE -> Color(0xFF2563EB)
    SolitaireRoguelikeEngine.PerkRarity.COMMON -> Color(0xFF64748B)
}

internal fun perkRarityStars(rarity: SolitaireRoguelikeEngine.PerkRarity): String = when (rarity) {
    SolitaireRoguelikeEngine.PerkRarity.LEGENDARY -> "★★★"
    SolitaireRoguelikeEngine.PerkRarity.RARE -> "★★"
    SolitaireRoguelikeEngine.PerkRarity.COMMON -> "★"
}

private data class PerkPalette(val top: Color, val bottom: Color, val accent: Color)

private fun perkPalette(perk: SolitaireRoguelikeEngine.PerkId): PerkPalette {
    val palettes = when (perk.category) {
        "筹码" -> listOf(
            PerkPalette(Color(0xFF0EA5E9), Color(0xFF0369A1), Color(0xFFFDE047)),
            PerkPalette(Color(0xFF14B8A6), Color(0xFF0F766E), Color(0xFFFFFBEB)),
            PerkPalette(Color(0xFFF6EFE2), Color(0xFFE7D8BC), Color(0xFFDC2626))
        )
        "倍率" -> listOf(
            PerkPalette(Color(0xFFEF4444), Color(0xFF991B1B), Color(0xFFFDE047)),
            PerkPalette(Color(0xFFEC4899), Color(0xFFBE185D), Color(0xFFFFFBEB)),
            PerkPalette(Color(0xFFF97316), Color(0xFFC2410C), Color(0xFFFFFBEB))
        )
        "倍乘" -> listOf(
            PerkPalette(Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFFE879F9)),
            PerkPalette(Color(0xFF18181B), Color(0xFF09090B), Color(0xFFFBBF24)),
            PerkPalette(Color(0xFF7C3AED), Color(0xFF4C1D95), Color(0xFF38BDF8))
        )
        "成长" -> listOf(
            PerkPalette(Color(0xFF10B981), Color(0xFF047857), Color(0xFFFDE047)),
            PerkPalette(Color(0xFF22C55E), Color(0xFF15803D), Color(0xFFFFFBEB)),
            PerkPalette(Color(0xFF06B6D4), Color(0xFF0E7490), Color(0xFFFFFBEB))
        )
        "复触" -> listOf(
            PerkPalette(Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFFFFFBEB)),
            PerkPalette(Color(0xFF6366F1), Color(0xFF3730A3), Color(0xFFFDE047)),
            PerkPalette(Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFFFFFBEB))
        )
        "规则" -> listOf(
            PerkPalette(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFF92400E)),
            PerkPalette(Color(0xFFE0E7FF), Color(0xFFC7D2FE), Color(0xFF3730A3)),
            PerkPalette(Color(0xFF1F2937), Color(0xFF111827), Color(0xFF34D399))
        )
        else -> listOf( // 经济
            PerkPalette(Color(0xFFFACC15), Color(0xFFCA8A04), Color(0xFF713F12)),
            PerkPalette(Color(0xFF059669), Color(0xFF064E3B), Color(0xFFFDE047)),
            PerkPalette(Color(0xFFD97706), Color(0xFF92400E), Color(0xFFFFFBEB))
        )
    }
    return palettes[perk.ordinal % palettes.size]
}

private fun perkCenterGlyph(perk: SolitaireRoguelikeEngine.PerkId): String? = when {
    perk.name.startsWith("RANK_A") || perk.name.startsWith("ACE_") && perk != SolitaireRoguelikeEngine.PerkId.ACE_WRAP -> "A"
    perk.name.startsWith("RANK_2") || perk.name.startsWith("TWO_") -> "2"
    perk.name.startsWith("RANK_3") || perk.name.startsWith("THREE_GROWER") || perk.name.startsWith("THREE_RETRIGGER") -> "3"
    perk.name.startsWith("RANK_4") || perk.name.startsWith("FOUR_GROWER") || perk.name.startsWith("FOUR_RETRIGGER") -> "4"
    perk.name.startsWith("RANK_5") || perk.name.startsWith("FIVE_GROWER") || perk.name.startsWith("FIVE_RETRIGGER") -> "5"
    perk.name.startsWith("RANK_6") || perk.name.startsWith("SIX_") -> "6"
    perk.name.startsWith("RANK_7") || perk.name.startsWith("SEVEN_") -> "7"
    perk.name.startsWith("RANK_8") || perk.name.startsWith("EIGHT_GROWER") -> "8"
    perk.name.startsWith("RANK_9") || perk.name.startsWith("NINE_GROWER") -> "9"
    perk.name.startsWith("RANK_10") || perk.name.startsWith("TEN_") && perk != SolitaireRoguelikeEngine.PerkId.TEN_PLUS -> "10"
    perk.name.startsWith("JACK_") -> "J"
    perk.name.startsWith("QUEEN_") -> "Q"
    perk.name.startsWith("RANK_K") || perk.name.startsWith("KING_") -> "K"
    perk == SolitaireRoguelikeEngine.PerkId.PAIR_MULTI || perk == SolitaireRoguelikeEngine.PerkId.SHORT_BURST_MULT -> "2"
    perk == SolitaireRoguelikeEngine.PerkId.THREE_CHAIN_MULT -> "3"
    perk == SolitaireRoguelikeEngine.PerkId.LONG_CHAIN_PRO || perk == SolitaireRoguelikeEngine.PerkId.CHAIN4_GOLD -> "4"
    perk == SolitaireRoguelikeEngine.PerkId.HIGH_STACK_CHIPS || perk == SolitaireRoguelikeEngine.PerkId.FIVE_CHAIN_X -> "5"
    perk == SolitaireRoguelikeEngine.PerkId.ULTRA_CHAIN || perk == SolitaireRoguelikeEngine.PerkId.CHAIN6_GOLD -> "6"
    perk == SolitaireRoguelikeEngine.PerkId.SEVEN_CHAIN_X -> "7"
    perk == SolitaireRoguelikeEngine.PerkId.EIGHT_CHAIN -> "8"
    perk == SolitaireRoguelikeEngine.PerkId.NINE_CHAIN_X -> "9"
    perk == SolitaireRoguelikeEngine.PerkId.VIRTUAL_SEVEN -> "7"
    perk == SolitaireRoguelikeEngine.PerkId.VIRTUAL_ACE -> "A"
    perk == SolitaireRoguelikeEngine.PerkId.TWO_STEP_BRIDGE -> "+2"
    perk == SolitaireRoguelikeEngine.PerkId.SAME_RANK_STACK -> "="
    perk == SolitaireRoguelikeEngine.PerkId.VIRTUAL_AMPLIFIER -> "×"
    else -> null
}

private fun DrawScope.drawPerkArtwork(perk: SolitaireRoguelikeEngine.PerkId, accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = size.minDimension * 0.28f
    val name = perk.name
    val cream = Color(0xFFFAF7F0)
    val darkInk = Color(0xFF1F2422)

    // Subtle concentric category backdrop halo for role differentiation
    when (perk.category) {
        "倍乘" -> drawCircle(accent.copy(alpha = 0.20f), radius = r * 1.48f, center = Offset(cx, cy))
        "复触" -> drawCircle(accent.copy(alpha = 0.24f), radius = r * 1.42f, center = Offset(cx, cy), style = Stroke(width = w * 0.045f))
        "成长" -> drawLine(
            color = accent.copy(alpha = 0.26f),
            start = Offset(cx - r * 1.1f, cy + r * 1.1f),
            end = Offset(cx + r * 1.1f, cy - r * 1.1f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        "经济" -> drawCircle(Color(0xFFFDE047).copy(alpha = 0.28f), radius = r * 1.44f, center = Offset(cx, cy))
    }

    when {
        // 0. Bespoke flat-geometric poster art for the 11 modern Solitaire(ish) cards without WebPs
        name == "VIRTUAL_ACE" || name == "VIRTUAL_SEVEN" -> {
            val ghostCyan = Color(0xFF38BDF8)
            val cardW = w * 0.56f
            val cardH = h * 0.60f
            // Back ghost twin card
            drawRoundRect(
                color = ghostCyan.copy(alpha = 0.28f),
                topLeft = Offset(cx - cardW * 0.40f, cy - cardH * 0.56f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            // Front holographic card
            drawRoundRect(
                color = Color(0xFFE0F2FE),
                topLeft = Offset(cx - cardW * 0.54f, cy - cardH * 0.44f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            drawRoundRect(
                color = ghostCyan,
                topLeft = Offset(cx - cardW * 0.54f, cy - cardH * 0.44f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                style = Stroke(width = w * 0.045f)
            )
        }
        name == "VIRTUAL_DEAL" -> {
            val cyan = Color(0xFF22D3EE)
            val cardW = w * 0.40f
            val cardH = h * 0.46f
            // Fanned 3 ghost cards
            listOf(-0.22f to -0.06f, 0f to -0.14f, 0.22f to -0.04f).forEachIndexed { idx, (dx, dy) ->
                val fill = if (idx == 1) Color(0xFFE0F2FE) else cyan.copy(alpha = 0.45f)
                drawRoundRect(
                    color = fill,
                    topLeft = Offset(cx + w * dx - cardW * 0.5f, cy + h * dy - cardH * 0.5f),
                    size = Size(cardW, cardH),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
            }
        }
        name == "VIRTUAL_AMPLIFIER" -> {
            val cyan = Color(0xFF38BDF8)
            drawCircle(cyan.copy(alpha = 0.22f), radius = r * 1.48f, center = Offset(cx, cy))
            drawCircle(Color(0xFFE0F2FE), radius = r * 1.05f, center = Offset(cx, cy))
            drawCircle(cyan, radius = r * 1.05f, center = Offset(cx, cy), style = Stroke(width = w * 0.055f))
        }
        name == "VIRTUAL_MIRROR" -> {
            val violet = Color(0xFFC084FC)
            val cardW = w * 0.36f
            val cardH = h * 0.48f
            drawRoundRect(
                color = cream.copy(alpha = 0.92f),
                topLeft = Offset(cx - cardW - w * 0.05f, cy - cardH * 0.5f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRoundRect(
                color = violet.copy(alpha = 0.72f),
                topLeft = Offset(cx + w * 0.05f, cy - cardH * 0.5f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawLine(
                color = Color.White,
                start = Offset(cx, cy - cardH * 0.62f),
                end = Offset(cx, cy + cardH * 0.62f),
                strokeWidth = w * 0.035f,
                cap = StrokeCap.Round
            )
        }
        name == "GROWTH_SPURT" -> {
            val mint = Color(0xFF34D399)
            val cardW = w * 0.42f
            val cardH = h * 0.48f
            // Original card + sprouting cloned card with golden badge
            drawRoundRect(
                color = cream.copy(alpha = 0.92f),
                topLeft = Offset(cx - cardW * 0.72f, cy - cardH * 0.32f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRoundRect(
                color = mint,
                topLeft = Offset(cx - cardW * 0.28f, cy - cardH * 0.68f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawCircle(
                color = SolitaireGlowYellow,
                radius = w * 0.09f,
                center = Offset(cx + cardW * 0.46f, cy - cardH * 0.48f)
            )
        }
        name == "EXTRA_HOLD_CELL" -> {
            val gold = Color(0xFFFBBF24)
            val slotW = w * 0.54f
            val slotH = h * 0.54f
            drawRoundRect(
                color = gold.copy(alpha = 0.24f),
                topLeft = Offset(cx - slotW * 0.5f, cy - slotH * 0.5f),
                size = Size(slotW, slotH),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
            drawRoundRect(
                color = gold,
                topLeft = Offset(cx - slotW * 0.5f, cy - slotH * 0.5f),
                size = Size(slotW, slotH),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                style = Stroke(width = w * 0.05f)
            )
            // Plus sign
            drawLine(cream, Offset(cx - r * 0.55f, cy), Offset(cx + r * 0.55f, cy), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            drawLine(cream, Offset(cx, cy - r * 0.55f), Offset(cx, cy + r * 0.55f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        }
        name == "EXTRA_DROP_CELL" -> {
            val coral = Color(0xFFFB7185)
            val slotW = w * 0.54f
            val slotH = h * 0.54f
            drawRoundRect(
                color = coral.copy(alpha = 0.24f),
                topLeft = Offset(cx - slotW * 0.5f, cy - slotH * 0.5f),
                size = Size(slotW, slotH),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
            drawRoundRect(
                color = coral,
                topLeft = Offset(cx - slotW * 0.5f, cy - slotH * 0.5f),
                size = Size(slotW, slotH),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                style = Stroke(width = w * 0.05f)
            )
            // Down chevron arrow
            val arrow = Path().apply {
                moveTo(cx - r * 0.55f, cy - r * 0.12f)
                lineTo(cx, cy + r * 0.48f)
                lineTo(cx + r * 0.55f, cy - r * 0.12f)
            }
            drawPath(arrow, color = cream, style = Stroke(width = w * 0.08f, cap = StrokeCap.Round))
        }
        name == "SWITCHER_SUPPLY" -> {
            // 3 signature Solitaire(ish) mini Switcher cards (Up / Color / Down)
            val swW = w * 0.22f
            val swH = h * 0.46f
            val cols = listOf(Color(0xFFEF4444), Color(0xFF1F2422), Color(0xFF38BDF8))
            listOf(-0.27f, 0f, 0.27f).forEachIndexed { i, dx ->
                drawRoundRect(
                    color = cream,
                    topLeft = Offset(cx + w * dx - swW * 0.5f, cy - swH * 0.5f),
                    size = Size(swW, swH),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawCircle(
                    color = cols[i],
                    radius = swW * 0.30f,
                    center = Offset(cx + w * dx, cy)
                )
            }
        }
        name == "SAME_RANK_STACK" -> {
            drawCircle(cream.copy(alpha = 0.94f), radius = r * 1.18f, center = Offset(cx, cy))
            drawCircle(Color(0xFF14B8A6), radius = r * 1.18f, center = Offset(cx, cy), style = Stroke(width = w * 0.055f))
        }
        name == "TWO_STEP_BRIDGE" -> {
            val amber = Color(0xFFF59E0B)
            drawCircle(cream.copy(alpha = 0.94f), radius = r * 1.18f, center = Offset(cx, cy))
            drawCircle(amber, radius = r * 1.18f, center = Offset(cx, cy), style = Stroke(width = w * 0.055f))
        }
        // 1. Suit Family (shared suit glyph + role accent)
        name.startsWith("HEART_") || name == "NO_BLACK_BONUS" -> {
            drawCircle(cream.copy(alpha = 0.90f), radius = r * 1.24f, center = Offset(cx, cy))
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.HEARTS, Color(0xFFEF3455), cx, cy + r * 0.04f, r * 0.84f)
        }
        name.startsWith("SPADE_") || name == "NO_RED_BONUS" -> {
            drawCircle(cream.copy(alpha = 0.90f), radius = r * 1.24f, center = Offset(cx, cy))
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.SPADES, darkInk, cx, cy, r * 0.84f)
        }
        name.startsWith("DIAMOND_") -> {
            drawCircle(cream.copy(alpha = 0.90f), radius = r * 1.24f, center = Offset(cx, cy))
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.DIAMONDS, Color(0xFFEF3455), cx, cy, r * 0.86f)
        }
        name.startsWith("CLUB_") -> {
            drawCircle(cream.copy(alpha = 0.90f), radius = r * 1.24f, center = Offset(cx, cy))
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.CLUBS, darkInk, cx, cy, r * 0.84f)
        }
        name == "FOUR_SUITS_X" || name == "SUIT_MIX_MULT" -> {
            val d = r * 0.54f
            drawCircle(cream.copy(alpha = 0.92f), radius = r * 1.32f, center = Offset(cx, cy))
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.SPADES, darkInk, cx - d, cy - d, r * 0.42f)
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.HEARTS, Color(0xFFEF3455), cx + d, cy - d, r * 0.42f)
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.DIAMONDS, Color(0xFFEF3455), cx - d, cy + d, r * 0.42f)
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.CLUBS, darkInk, cx + d, cy + d, r * 0.42f)
        }
        name == "FLUSH_PAIR_MULT" -> {
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.HEARTS, cream.copy(alpha = 0.72f), cx - r * 0.34f, cy - r * 0.14f, r * 0.68f)
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.HEARTS, accent, cx + r * 0.28f, cy + r * 0.16f, r * 0.68f)
        }

        // 2. Rank Family (crisp shield/medallion behind centered rank text)
        perkCenterGlyph(perk) != null && !name.contains("CHAIN") && !name.startsWith("PAIR_") && !name.startsWith("SHORT_BURST") && name != "HIGH_STACK_CHIPS" && name != "ULTRA_CHAIN" -> {
            if (perk.category == "倍乘") {
                val diamond = Path().apply {
                    moveTo(cx, cy - r * 1.35f)
                    lineTo(cx + r * 1.25f, cy)
                    lineTo(cx, cy + r * 1.35f)
                    lineTo(cx - r * 1.25f, cy)
                    close()
                }
                drawPath(diamond, color = cream.copy(alpha = 0.94f))
                drawPath(diamond, color = accent, style = Stroke(width = w * 0.055f))
            } else {
                drawRoundRect(
                    color = cream.copy(alpha = 0.95f),
                    topLeft = Offset(cx - r * 0.96f, cy - r * 1.06f),
                    size = Size(r * 1.92f, r * 2.12f),
                    cornerRadius = CornerRadius(r * 0.42f, r * 0.42f)
                )
                drawRoundRect(
                    color = accent.copy(alpha = 0.85f),
                    topLeft = Offset(cx - r * 0.96f, cy - r * 1.06f),
                    size = Size(r * 1.92f, r * 2.12f),
                    cornerRadius = CornerRadius(r * 0.42f, r * 0.42f),
                    style = Stroke(width = w * 0.045f)
                )
            }
            if (perk.category == "成长") {
                val up = Path().apply {
                    moveTo(cx - r * 0.36f, cy - r * 1.22f)
                    lineTo(cx, cy - r * 1.56f)
                    lineTo(cx + r * 0.36f, cy - r * 1.22f)
                }
                drawPath(up, Color(0xFFFDE047), style = Stroke(w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        // 3. Chain Length & Multi-Table Family (cascading stacked mini-cards!)
        name.contains("CHAIN") || name.startsWith("PAIR_") || name.startsWith("SHORT_BURST") ||
            name == "HIGH_STACK_CHIPS" || name == "ULTRA_CHAIN" || name == "COMBO_GROWER" ||
            name == "BIG_TABLE" || name == "TRIPLE_TABLE" || name == "FULL_HOUSE_FEEL" -> {
            val layers = when {
                name.contains("NINE") -> 4
                name.contains("EIGHT") || name.contains("SEVEN") -> 4
                name.contains("SIX") || name == "ULTRA_CHAIN" || name.contains("FIVE") || name == "HIGH_STACK_CHIPS" -> 3
                else -> 3
            }
            for (i in 0 until layers) {
                val frac = i - (layers - 1) * 0.5f
                val ox = frac * r * 0.32f
                val oy = frac * r * 0.34f
                val fill = if (i == layers - 1) cream else accent.copy(alpha = 0.55f + 0.16f * i)
                drawRoundRect(
                    color = fill,
                    topLeft = Offset(cx - r * 0.68f + ox, cy - r * 0.88f + oy),
                    size = Size(r * 1.36f, r * 1.76f),
                    cornerRadius = CornerRadius(r * 0.24f, r * 0.24f)
                )
            }
        }

        // 4. Red / Black / Color-Flip Family
        name.startsWith("RED_") -> {
            drawCircle(Color(0xFFEF3455), radius = r * 1.18f, center = Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = 0.82f), radius = r * 0.52f, center = Offset(cx, cy))
        }
        name.startsWith("BLACK_") -> {
            drawCircle(Color(0xFF1C1F21), radius = r * 1.18f, center = Offset(cx, cy))
            drawCircle(accent, radius = r * 0.52f, center = Offset(cx, cy))
        }
        name == "RAINBOW_MULT" || name.startsWith("FLIP_") || name == "COLOR_FLIP_CHIPS" -> {
            drawCircle(Color(0xFFEF3455), radius = r * 1.16f, center = Offset(cx, cy))
            drawArc(
                color = Color(0xFF1C1F21),
                startAngle = 45f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 1.16f, cy - r * 1.16f),
                size = Size(r * 2.32f, r * 2.32f)
            )
            drawCircle(Color(0xFFFDE047), radius = r * 0.56f, center = Offset(cx, cy), style = Stroke(width = w * 0.07f))
        }

        // 5. Parity / Range / Prime Family
        name.startsWith("EVEN_") -> {
            drawRoundRect(cream, Offset(cx - r * 0.92f, cy - r * 0.92f), Size(r * 1.84f, r * 1.84f), CornerRadius(r * 0.34f, r * 0.34f))
            val d = r * 0.42f
            listOf(Offset(cx - d, cy - d), Offset(cx + d, cy - d), Offset(cx - d, cy + d), Offset(cx + d, cy + d))
                .forEach { drawCircle(Color(0xFF0EA5E9), r * 0.2f, it) }
        }
        name.startsWith("ODD_") -> {
            drawRoundRect(cream, Offset(cx - r * 0.92f, cy - r * 0.92f), Size(r * 1.84f, r * 1.84f), CornerRadius(r * 0.34f, r * 0.34f))
            val d = r * 0.44f
            listOf(Offset(cx - d, cy - d), Offset(cx, cy), Offset(cx + d, cy + d))
                .forEach { drawCircle(Color(0xFFDC2626), r * 0.2f, it) }
        }
        name == "PRIME_MULT" -> {
            val star = Path().apply {
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) r * 1.24f else r * 0.52f
                    val a = (-90 + i * 36) * PI / 180.0
                    val sx = cx + (cos(a) * rad).toFloat()
                    val sy = cy + (sin(a) * rad).toFloat()
                    if (i == 0) moveTo(sx, sy) else lineTo(sx, sy)
                }
                close()
            }
            drawPath(star, accent)
            drawCircle(cream, radius = r * 0.28f, center = Offset(cx, cy))
        }
        name.startsWith("LOW_") || name == "MIDDLE_CORE" || name.startsWith("HIGH_RUN") || name == "TEN_PLUS" -> {
            val heights = when {
                name.startsWith("LOW_") -> listOf(1.1f, 0.72f, 0.42f)
                name == "MIDDLE_CORE" -> listOf(0.55f, 1.15f, 0.55f)
                else -> listOf(0.45f, 0.80f, 1.22f)
            }
            val bw = r * 0.48f
            heights.forEachIndexed { idx, hf ->
                val bh = r * 1.25f * hf
                val bx = cx + (idx - 1) * (bw + r * 0.16f) - bw * 0.5f
                drawRoundRect(
                    color = if (hf > 1.0f) accent else cream.copy(alpha = 0.86f),
                    topLeft = Offset(bx, cy + r * 0.68f - bh),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }

        // 6. Royal / Boss Family (geometric crown!)
        name.startsWith("ROYAL_") || name.startsWith("BOSS_") || name.startsWith("FACE_") -> {
            val crown = Path().apply {
                moveTo(cx - r * 1.02f, cy + r * 0.62f)
                lineTo(cx - r * 1.10f, cy - r * 0.46f)
                lineTo(cx - r * 0.36f, cy + r * 0.04f)
                lineTo(cx, cy - r * 0.78f)
                lineTo(cx + r * 0.36f, cy + r * 0.04f)
                lineTo(cx + r * 1.10f, cy - r * 0.46f)
                lineTo(cx + r * 1.02f, cy + r * 0.62f)
                close()
            }
            drawPath(crown, Color(0xFFFDE047))
            drawCircle(Color(0xFFDC2626), radius = r * 0.18f, center = Offset(cx, cy + r * 0.24f))
        }

        // 7. Head / Tail / First / Last Card Family
        name.startsWith("HEAD_") || name.startsWith("FIRST_") || name.startsWith("TAIL_") || name.startsWith("LAST_") -> {
            val isFirst = name.startsWith("HEAD_") || name.startsWith("FIRST_")
            drawRoundRect(
                color = if (isFirst) accent else cream.copy(alpha = 0.48f),
                topLeft = Offset(cx - r * 0.92f, cy - r * 0.82f),
                size = Size(r * 1.05f, r * 1.48f),
                cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
            )
            drawRoundRect(
                color = if (!isFirst) accent else cream.copy(alpha = 0.48f),
                topLeft = Offset(cx - r * 0.12f, cy - r * 0.56f),
                size = Size(r * 1.05f, r * 1.48f),
                cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
            )
        }

        // 8. Empty Slot / Deck / Waste / Rule Family
        name.startsWith("EMPTY_COL") || name == "ANY_ON_EMPTY" || name == "EXTRA_PERK_SLOT" -> {
            drawRoundRect(
                color = cream.copy(alpha = 0.92f),
                topLeft = Offset(cx - r * 0.86f, cy - r * 1.06f),
                size = Size(r * 1.72f, r * 2.12f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
                style = Stroke(width = w * 0.065f)
            )
            drawLine(accent, Offset(cx - r * 0.42f, cy), Offset(cx + r * 0.42f, cy), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            drawLine(accent, Offset(cx, cy - r * 0.42f), Offset(cx, cy + r * 0.42f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        }
        name == "STOCK_CHIPS" || name == "WASTE_CHIPS" || name == "LUCKY_DRAW" || name == "CHEAP_REROLL" -> {
            drawArc(cream, startAngle = -45f, sweepAngle = 250f, useCenter = false, topLeft = Offset(cx - r * 0.95f, cy - r * 0.95f), size = Size(r * 1.9f, r * 1.9f), style = Stroke(w * 0.09f, cap = StrokeCap.Round))
            val tip = Path().apply {
                moveTo(cx + r * 0.55f, cy - r * 1.15f)
                lineTo(cx + r * 0.98f, cy - r * 0.52f)
                lineTo(cx + r * 0.28f, cy - r * 0.50f)
                close()
            }
            drawPath(tip, accent)
        }
        name == "ACE_WRAP" -> {
            drawCircle(accent, radius = r * 0.58f, center = Offset(cx - r * 0.52f, cy), style = Stroke(w * 0.085f))
            drawCircle(cream, radius = r * 0.58f, center = Offset(cx + r * 0.52f, cy), style = Stroke(w * 0.085f))
        }

        // 9. Totem / Shield / Glass / Echo Family
        name == "TOTEM_RETRIGGER" || name == "ECHO_CARD_X" -> {
            drawCircle(accent.copy(alpha = 0.42f), radius = r * 1.25f, center = Offset(cx, cy), style = Stroke(w * 0.06f))
            drawCircle(accent.copy(alpha = 0.78f), radius = r * 0.80f, center = Offset(cx, cy), style = Stroke(w * 0.065f))
            drawCircle(cream, radius = r * 0.34f, center = Offset(cx, cy))
        }
        name == "IRON_CARD_X" -> {
            val shield = Path().apply {
                moveTo(cx, cy - r * 1.12f)
                lineTo(cx + r * 0.92f, cy - r * 0.68f)
                lineTo(cx + r * 0.82f, cy + r * 0.25f)
                lineTo(cx, cy + r * 1.18f)
                lineTo(cx - r * 0.82f, cy + r * 0.25f)
                lineTo(cx - r * 0.92f, cy - r * 0.68f)
                close()
            }
            drawPath(shield, accent)
            drawPath(shield, cream, style = Stroke(w * 0.055f, join = StrokeJoin.Round))
        }
        name == "TOTEM_CHIPS" -> {
            val gem = Path().apply {
                moveTo(cx, cy - r * 1.22f)
                lineTo(cx + r * 0.95f, cy)
                lineTo(cx, cy + r * 1.22f)
                lineTo(cx - r * 0.95f, cy)
                close()
            }
            drawPath(gem, accent)
            drawPath(gem, cream, style = Stroke(w * 0.055f))
        }

        // 10. Economy / Coins / Stage / Clutch Family
        name.contains("GOLD") || name.startsWith("RICH_") || name == "MIDAS_TOUCH" ||
            name == "THRIFT_BONUS" || name == "STAGE_PAYDAY" || name == "SHOP_DISCOUNT" -> {
            drawCircle(Color(0xFFFDE047), radius = r * 1.06f, center = Offset(cx, cy))
            drawCircle(Color(0xFFB45309).copy(alpha = 0.65f), radius = r * 0.78f, center = Offset(cx, cy), style = Stroke(w * 0.055f))
            val d = Path().apply {
                moveTo(cx, cy - r * 0.42f)
                lineTo(cx + r * 0.34f, cy)
                lineTo(cx, cy + r * 0.42f)
                lineTo(cx - r * 0.34f, cy)
                close()
            }
            drawPath(d, Color(0xFFB45309).copy(alpha = 0.82f))
        }
        name == "STAGE_GROWER" || name == "EXTRA_HAND" || name == "START_FULL_HAND" -> {
            val up = Path().apply {
                moveTo(cx - r * 0.86f, cy + r * 0.35f)
                lineTo(cx, cy - r * 0.78f)
                lineTo(cx + r * 0.86f, cy + r * 0.35f)
            }
            drawPath(up, cream, style = Stroke(w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(accent, Offset(cx, cy - r * 0.55f), Offset(cx, cy + r * 0.95f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
        }
        else -> {
            // Clutch / Underdog / Overkill / Perk count sunburst emblem
            for (i in 0 until 8) {
                val a = (i * 45.0) * PI / 180.0
                drawLine(
                    color = accent,
                    start = Offset(cx, cy),
                    end = Offset(cx + (cos(a) * r * 1.22f).toFloat(), cy + (sin(a) * r * 1.22f).toFloat()),
                    strokeWidth = w * 0.06f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(cream, radius = r * 0.36f, center = Offset(cx, cy))
        }
    }

    // Top-right mini role badge so cards inside the same family clearly differ by effect type
    drawPerkRoleBadge(perk.category, w * 0.82f, h * 0.15f, (w * 0.075f).coerceAtLeast(3.2f))
}

private fun DrawScope.drawPerkRoleBadge(category: String, bx: Float, by: Float, br: Float) {
    val badgeCol = Color.White.copy(alpha = 0.88f)
    val sw = (br * 0.42f).coerceAtLeast(1.4f)
    when (category) {
        "倍率" -> {
            drawLine(badgeCol, Offset(bx - br, by), Offset(bx + br, by), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(badgeCol, Offset(bx, by - br), Offset(bx, by + br), strokeWidth = sw, cap = StrokeCap.Round)
        }
        "倍乘" -> {
            val d = br * 0.82f
            drawLine(Color(0xFFFDE047), Offset(bx - d, by - d), Offset(bx + d, by + d), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(Color(0xFFFDE047), Offset(bx + d, by - d), Offset(bx - d, by + d), strokeWidth = sw, cap = StrokeCap.Round)
        }
        "成长" -> {
            val up = Path().apply {
                moveTo(bx - br * 0.85f, by + br * 0.45f)
                lineTo(bx, by - br * 0.65f)
                lineTo(bx + br * 0.85f, by + br * 0.45f)
            }
            drawPath(up, Color(0xFF4ADE80), style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        "复触" -> {
            drawCircle(badgeCol, radius = br * 0.9f, center = Offset(bx, by), style = Stroke(sw * 0.8f))
            drawCircle(badgeCol, radius = br * 0.35f, center = Offset(bx, by))
        }
        "经济" -> {
            drawCircle(Color(0xFFFDE047), radius = br * 0.85f, center = Offset(bx, by))
        }
        "规则" -> {
            val d = Path().apply {
                moveTo(bx, by - br)
                lineTo(bx + br, by)
                lineTo(bx, by + br)
                lineTo(bx - br, by)
                close()
            }
            drawPath(d, badgeCol, style = Stroke(sw * 0.85f))
        }
        else -> {
            drawCircle(badgeCol, radius = br * 0.72f, center = Offset(bx, by))
        }
    }
}

internal fun DrawScope.drawGeometricCourtPortrait(
    rank: Int,
    accent: Color,
    eyeShiftX: Float = 0f,
    eyeShiftY: Float = 0f
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f

    // Cape shoulders
    val cape = Path().apply {
        moveTo(w * 0.14f, h)
        lineTo(w * 0.30f, h * 0.72f)
        lineTo(w * 0.70f, h * 0.72f)
        lineTo(w * 0.86f, h)
        close()
    }
    drawPath(cape, color = if (accent == SolitaireCardRed) SolitaireCardRed else Color(0xFF1E293B))

    // White collar
    val collar = Path().apply {
        moveTo(w * 0.22f, h * 0.78f)
        lineTo(cx, h * 0.92f)
        lineTo(w * 0.78f, h * 0.78f)
        lineTo(w * 0.70f, h * 0.64f)
        lineTo(w * 0.30f, h * 0.64f)
        close()
    }
    drawPath(collar, color = Color.White)

    // Hair / beard
    val hair = Path().apply {
        moveTo(w * 0.27f, h * 0.24f)
        lineTo(w * 0.73f, h * 0.24f)
        lineTo(w * 0.70f, h * 0.70f)
        lineTo(cx, h * 0.80f)
        lineTo(w * 0.30f, h * 0.70f)
        close()
    }
    drawPath(hair, color = Color(0xFF8C7862))

    // Face
    drawRoundRect(
        color = Color(0xFFDFB995),
        topLeft = Offset(w * 0.33f, h * 0.30f),
        size = Size(w * 0.34f, h * 0.34f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Expressive tracking eyes (inspired by solitaire(ish))
    val leftEyeCx = w * 0.43f
    val rightEyeCx = w * 0.57f
    val eyeCy = h * 0.43f
    val scleraR = (w * 0.052f).coerceAtLeast(2f)
    val pupilR = (scleraR * 0.54f).coerceAtLeast(1.1f)
    val maxPupilDx = scleraR * 0.42f
    val maxPupilDy = scleraR * 0.36f
    val px = eyeShiftX * maxPupilDx
    val py = eyeShiftY * maxPupilDy
    drawCircle(color = Color.White, radius = scleraR, center = Offset(leftEyeCx, eyeCy))
    drawCircle(color = Color.White, radius = scleraR, center = Offset(rightEyeCx, eyeCy))
    drawCircle(color = Color(0xFF1F2422), radius = pupilR, center = Offset(leftEyeCx + px, eyeCy + py))
    drawCircle(color = Color(0xFF1F2422), radius = pupilR, center = Offset(rightEyeCx + px, eyeCy + py))

    // Minimalist mustache for K/J
    if (rank != 12) {
        val m = Path().apply {
            moveTo(w * 0.42f, h * 0.56f)
            lineTo(cx, h * 0.51f)
            lineTo(w * 0.58f, h * 0.56f)
        }
        drawPath(m, color = Color(0xFF5A4A3A), style = Stroke(width = w * 0.045f, cap = StrokeCap.Round))
    }

    // Golden crown/band (taller for K)
    val crownTop = if (rank == 13) h * 0.04f else h * 0.14f
    val crown = Path().apply {
        moveTo(w * 0.25f, h * 0.32f)
        lineTo(w * 0.23f, crownTop + h * 0.05f)
        lineTo(w * 0.38f, h * 0.19f)
        lineTo(cx, crownTop)
        lineTo(w * 0.62f, h * 0.19f)
        lineTo(w * 0.77f, crownTop + h * 0.05f)
        lineTo(w * 0.75f, h * 0.32f)
        close()
    }
    drawPath(crown, color = Color(0xFFF59E0B))
    drawCircle(color = Color(0xFFDC2626), radius = w * 0.065f, center = Offset(cx, h * 0.24f))
}

internal fun DrawScope.drawSuitGlyph(
    suit: SolitaireRoguelikeEngine.Suit,
    color: Color,
    cx: Float,
    cy: Float,
    r: Float
) {
    when (suit) {
        SolitaireRoguelikeEngine.Suit.HEARTS -> {
            val p = Path().apply {
                moveTo(cx, cy + r * 0.88f)
                cubicTo(cx - r * 1.15f, cy + r * 0.15f, cx - r * 1.05f, cy - r * 0.92f, cx, cy - r * 0.32f)
                cubicTo(cx + r * 1.05f, cy - r * 0.92f, cx + r * 1.15f, cy + r * 0.15f, cx, cy + r * 0.88f)
                close()
            }
            drawPath(p, color = color)
        }
        SolitaireRoguelikeEngine.Suit.DIAMONDS -> {
            val p = Path().apply {
                moveTo(cx, cy - r * 0.95f)
                lineTo(cx + r * 0.82f, cy)
                lineTo(cx, cy + r * 0.95f)
                lineTo(cx - r * 0.82f, cy)
                close()
            }
            drawPath(p, color = color)
        }
        SolitaireRoguelikeEngine.Suit.SPADES -> {
            val p = Path().apply {
                moveTo(cx, cy - r * 0.95f)
                cubicTo(cx + r * 1.05f, cy - r * 0.1f, cx + r * 1.05f, cy + r * 0.65f, cx + r * 0.18f, cy + r * 0.45f)
                lineTo(cx + r * 0.28f, cy + r * 0.92f)
                lineTo(cx - r * 0.28f, cy + r * 0.92f)
                lineTo(cx - r * 0.18f, cy + r * 0.45f)
                cubicTo(cx - r * 1.05f, cy + r * 0.65f, cx - r * 1.05f, cy - r * 0.1f, cx, cy - r * 0.95f)
                close()
            }
            drawPath(p, color = color)
        }
        SolitaireRoguelikeEngine.Suit.CLUBS -> {
            val lobe = r * 0.44f
            drawCircle(color = color, radius = lobe, center = Offset(cx, cy - r * 0.36f))
            drawCircle(color = color, radius = lobe, center = Offset(cx - r * 0.42f, cy + r * 0.14f))
            drawCircle(color = color, radius = lobe, center = Offset(cx + r * 0.42f, cy + r * 0.14f))
            val stem = Path().apply {
                moveTo(cx, cy + r * 0.08f)
                lineTo(cx + r * 0.28f, cy + r * 0.92f)
                lineTo(cx - r * 0.28f, cy + r * 0.92f)
                close()
            }
            drawPath(stem, color = color)
        }
    }
}

/**
 * Collectible flat-geometric card poster for every PowerItemType so Shop items match
 * the exact vertical card silhouette and craft of SolitairePerkArtCard.
 */
private fun SolitaireRoguelikeEngine.PowerItemType.toMappedTotemOrNull(): SolitaireRoguelikeEngine.Totem? = when (this) {
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD -> SolitaireRoguelikeEngine.Totem.GOLD
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GLASS -> SolitaireRoguelikeEngine.Totem.GLASS
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO -> SolitaireRoguelikeEngine.Totem.ECHO
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_IRON -> SolitaireRoguelikeEngine.Totem.IRON
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_MAGIC -> SolitaireRoguelikeEngine.Totem.MAGIC
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_CLONE -> SolitaireRoguelikeEngine.Totem.CLONE
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_LUCKY -> SolitaireRoguelikeEngine.Totem.LUCKY
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_REFRESHER -> SolitaireRoguelikeEngine.Totem.REFRESHER
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_MYSTERY -> SolitaireRoguelikeEngine.Totem.MYSTERY
    else -> null
}

private fun DrawScope.drawMiniPlayingCard(
    cx: Float,
    cy: Float,
    cardW: Float,
    cardH: Float,
    fill: Color,
    border: Color,
    alphaMul: Float,
    angleDeg: Float = 0f,
    dashed: Boolean = false
) {
    rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
        val left = cx - cardW * 0.5f
        val top = cy - cardH * 0.5f
        val cr = (cardW * 0.16f).coerceAtLeast(3f)
        // Soft shadow under mini card
        if (!dashed) {
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.26f * alphaMul),
                topLeft = Offset(left + cardW * 0.05f, top + cardH * 0.05f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(cr, cr)
            )
        }
        drawRoundRect(
            color = fill.copy(alpha = fill.alpha * alphaMul),
            topLeft = Offset(left, top),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(cr, cr)
        )
        drawRoundRect(
            color = border.copy(alpha = border.alpha * alphaMul),
            topLeft = Offset(left, top),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(cr, cr),
            style = Stroke(
                width = (cardW * 0.065f).coerceAtLeast(1.4f),
                pathEffect = if (dashed) {
                    androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(cardW * 0.16f, cardW * 0.12f), 0f)
                } else null
            )
        )
    }
}

private fun DrawScope.drawSmallDiamond(cx: Float, cy: Float, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r * 0.78f, cy)
        lineTo(cx, cy + r)
        lineTo(cx - r * 0.78f, cy)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawFourPointStar(cx: Float, cy: Float, outerR: Float, innerR: Float, color: Color) {
    val p = Path().apply {
        moveTo(cx, cy - outerR)
        lineTo(cx + innerR, cy - innerR)
        lineTo(cx + outerR, cy)
        lineTo(cx + innerR, cy + innerR)
        lineTo(cx, cy + outerR)
        lineTo(cx - innerR, cy + innerR)
        lineTo(cx - outerR, cy)
        lineTo(cx - innerR, cy - innerR)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawCornerPlus(cx: Float, cy: Float, r: Float, color: Color) {
    val sw = (r * 0.42f).coerceAtLeast(1.3f)
    drawLine(color, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(color, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = sw, cap = StrokeCap.Round)
}

private fun DrawScope.drawCornerMinus(cx: Float, cy: Float, r: Float, color: Color) {
    val sw = (r * 0.42f).coerceAtLeast(1.3f)
    drawLine(color, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = sw, cap = StrokeCap.Round)
}

private fun DrawScope.drawMiniSuitGlyph(suitIdx: Int, cx: Float, cy: Float, r: Float, color: Color) {
    when (suitIdx) {
        0 -> { // Spade
            val p = Path().apply {
                moveTo(cx, cy - r)
                cubicTo(cx + r * 0.95f, cy - r * 0.1f, cx + r * 0.85f, cy + r * 0.55f, cx, cy + r * 0.32f)
                cubicTo(cx - r * 0.85f, cy + r * 0.55f, cx - r * 0.95f, cy - r * 0.1f, cx, cy - r)
                close()
            }
            drawPath(p, color)
            val stem = Path().apply {
                moveTo(cx, cy + r * 0.25f)
                lineTo(cx + r * 0.35f, cy + r * 0.95f)
                lineTo(cx - r * 0.35f, cy + r * 0.95f)
                close()
            }
            drawPath(stem, color)
        }
        1 -> { // Heart
            val p = Path().apply {
                moveTo(cx, cy + r * 0.95f)
                cubicTo(cx - r * 1.1f, cy + r * 0.2f, cx - r * 0.95f, cy - r * 0.85f, cx, cy - r * 0.22f)
                cubicTo(cx + r * 0.95f, cy - r * 0.85f, cx + r * 1.1f, cy + r * 0.2f, cx, cy + r * 0.95f)
                close()
            }
            drawPath(p, color)
        }
        2 -> { // Club
            val cr = r * 0.42f
            drawCircle(color, cr, Offset(cx, cy - r * 0.42f))
            drawCircle(color, cr, Offset(cx - r * 0.45f, cy + r * 0.12f))
            drawCircle(color, cr, Offset(cx + r * 0.45f, cy + r * 0.12f))
            val stem = Path().apply {
                moveTo(cx, cy + r * 0.15f)
                lineTo(cx + r * 0.32f, cy + r * 0.95f)
                lineTo(cx - r * 0.32f, cy + r * 0.95f)
                close()
            }
            drawPath(stem, color)
        }
        else -> { // Diamond
            drawSmallDiamond(cx, cy, r * 0.98f, color)
        }
    }
}

@Composable
internal fun SolitairePowerItemArtCard(
    item: SolitaireRoguelikeEngine.PowerItemType,
    dimmed: Boolean = false,
    cornerRadius: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    val mappedTotem = item.toMappedTotemOrNull()
    val (topCol, botCol, accentCol) = when (item) {
        // Pure table-action items (10)
        SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP ->
            Triple(Color(0xFFDC2626), Color(0xFF18181B), Color(0xFFFDE047))
        SolitaireRoguelikeEngine.PowerItemType.RANK_UP ->
            Triple(Color(0xFF059669), Color(0xFF064E3B), Color(0xFFFEF08A))
        SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN ->
            Triple(Color(0xFFEA580C), Color(0xFF7C2D12), Color(0xFFFEF08A))
        SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE ->
            Triple(Color(0xFF4F46E5), Color(0xFF1E1B4B), Color(0xFFE0E7FF))
        SolitaireRoguelikeEngine.PowerItemType.WILD_CARD ->
            Triple(Color(0xFFDB2777), Color(0xFF581C87), Color(0xFFFDE047))
        SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK ->
            Triple(Color(0xFF0D9488), Color(0xFF134E4A), Color(0xFF99F6E4))
        SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE ->
            Triple(Color(0xFFDC2626), Color(0xFF451A03), Color(0xFFFDE047))
        SolitaireRoguelikeEngine.PowerItemType.BURN_CARD ->
            Triple(Color(0xFFB91C1C), Color(0xFF270E11), Color(0xFFFBBF24))
        SolitaireRoguelikeEngine.PowerItemType.SUIT_STAMP ->
            Triple(Color(0xFF0284C7), Color(0xFF0C4A6E), Color(0xFFE0F2FE))
        SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST ->
            Triple(Color(0xFF0891B2), Color(0xFF0F2942), Color(0xFF67E8F9))
        // Totem items (9) — strictly unified with drawTotemBadgeGlyph palettes
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD ->
            Triple(Color(0xFFD97706), Color(0xFF78350F), Color(0xFFFEF08A))
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO ->
            Triple(Color(0xFF059669), Color(0xFF064E3B), Color(0xFFA7F3D0))
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_LUCKY ->
            Triple(Color(0xFF16A34A), Color(0xFF14532D), Color(0xFFDCFCE7))
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_GLASS ->
            Triple(Color(0xFF0284C7), Color(0xFF0C4A6E), Color(0xFFBAE6FD))
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_IRON ->
            Triple(Color(0xFF475569), Color(0xFF1E293B), Color(0xFFE2E8F0))
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_MAGIC ->
            Triple(Color(0xFF9333EA), Color(0xFF4C1D95), Color(0xFFE9D5FF))
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_CLONE ->
            Triple(Color(0xFF0D9488), Color(0xFF115E59), Color(0xFF99F6E4))
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_REFRESHER ->
            Triple(Color(0xFF0891B2), Color(0xFF164E63), Color(0xFFCFFAFE))
        SolitaireRoguelikeEngine.PowerItemType.TOTEM_MYSTERY ->
            Triple(Color(0xFF334155), Color(0xFF0F172A), Color(0xFFF8FAFC))
        // Coating items (4) — craft material finishes
        SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL ->
            Triple(Color(0xFFD97706), Color(0xFF78350F), Color(0xFFFEF08A))
        SolitaireRoguelikeEngine.PowerItemType.COATING_HOLO ->
            Triple(Color(0xFF7C3AED), Color(0xFF1E1B4B), Color(0xFFF0ABFC))
        SolitaireRoguelikeEngine.PowerItemType.COATING_ELECTRIC ->
            Triple(Color(0xFF0284C7), Color(0xFF0F172A), Color(0xFFFDE047))
        SolitaireRoguelikeEngine.PowerItemType.COATING_SHIFTER ->
            Triple(Color(0xFF059669), Color(0xFF064E3B), Color(0xFF6EE7B7))
    }
    val alphaMul = if (dimmed) 0.56f else 1f

    Box(
        modifier = modifier
            .shadow(if (dimmed) 0.dp else 3.dp, shape)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        topCol.copy(alpha = alphaMul),
                        botCol.copy(alpha = alphaMul)
                    ),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (dimmed) 0.18f else 0.34f),
                shape = shape
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val u = minOf(w, h)
            val r = u * 0.28f
            val strokeW = (u * 0.068f).coerceAtLeast(2f)

            // ── Layer 1: Atmospheric Stage Backdrop ──
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentCol.copy(alpha = 0.22f * alphaMul),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = u * 0.72f
                ),
                radius = u * 0.72f,
                center = Offset(cx, cy)
            )

            // ── Layer 2: Tarot-style Fine Inner Frame ──
            val inset = (u * 0.075f).coerceAtLeast(3f)
            val innerCr = (u * 0.085f).coerceAtLeast(3f)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f * alphaMul),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                cornerRadius = CornerRadius(innerCr, innerCr),
                style = Stroke(width = (u * 0.018f).coerceAtLeast(1f))
            )

            // ── Layer 3: Family-Specific Foreground Art ──
            if (mappedTotem != null) {
                // Totem Relic Card: 8 soft sunbeams + altar rings + exact drawTotemBadgeGlyph
                for (i in 0 until 8) {
                    val rad = (i * 45.0) * PI / 180.0
                    val x1 = cx + cos(rad).toFloat() * (u * 0.20f)
                    val y1 = cy + sin(rad).toFloat() * (u * 0.20f)
                    val x2 = cx + cos(rad).toFloat() * (u * 0.44f)
                    val y2 = cy + sin(rad).toFloat() * (u * 0.44f)
                    drawLine(
                        color = accentCol.copy(alpha = 0.22f * alphaMul),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = (u * 0.025f).coerceAtLeast(1.2f),
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(
                    color = accentCol.copy(alpha = 0.28f * alphaMul),
                    radius = u * 0.37f,
                    center = Offset(cx, cy),
                    style = Stroke(
                        width = (u * 0.018f).coerceAtLeast(1f),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                            floatArrayOf(u * 0.06f, u * 0.05f),
                            0f
                        )
                    )
                )
                // Grounding shadow under badge
                drawCircle(
                    color = Color.Black.copy(alpha = 0.30f * alphaMul),
                    radius = u * 0.31f,
                    center = Offset(cx, cy + u * 0.03f)
                )
                // Exact same vector totem glyph as playing card top-right corner
                drawTotemBadgeGlyph(
                    totem = mappedTotem,
                    cx = cx,
                    cy = cy,
                    radius = u * 0.30f
                )
                // Subtle floating pedestal arc underneath
                drawArc(
                    color = accentCol.copy(alpha = 0.55f * alphaMul),
                    startAngle = 25f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(cx - u * 0.26f, cy + u * 0.14f),
                    size = Size(u * 0.52f, u * 0.28f),
                    style = Stroke(width = (u * 0.022f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
                )
            } else {
                when (item) {
                    // ── Coating Material Cards (4) ──
                    SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL -> {
                        // Diagonal brushed gold sheen bands
                        val band1 = Path().apply {
                            moveTo(w * 0.10f, 0f); lineTo(w * 0.38f, 0f)
                            lineTo(0f, h * 0.42f); lineTo(0f, h * 0.18f); close()
                        }
                        val band2 = Path().apply {
                            moveTo(w * 0.72f, 0f); lineTo(w, 0f)
                            lineTo(w * 0.28f, h); lineTo(0f, h); close()
                        }
                        drawPath(band1, accentCol.copy(alpha = 0.20f * alphaMul))
                        drawPath(band2, accentCol.copy(alpha = 0.18f * alphaMul))
                        val cw = u * 0.48f
                        val ch = cw * 1.38f
                        drawMiniPlayingCard(cx, cy, cw, ch, Color(0xFFFFFBEB), Color(0xFFF59E0B), alphaMul, angleDeg = -6f)
                        // Gold foil diagonal streak across the mini card
                        rotate(-6f, Offset(cx, cy)) {
                            val foilBar = Path().apply {
                                moveTo(cx - cw * 0.45f, cy + ch * 0.05f)
                                lineTo(cx + cw * 0.18f, cy - ch * 0.45f)
                                lineTo(cx + cw * 0.46f, cy - ch * 0.45f)
                                lineTo(cx - cw * 0.45f, cy + ch * 0.32f)
                                close()
                            }
                            drawPath(foilBar, Color(0xFFF59E0B).copy(alpha = 0.42f * alphaMul))
                        }
                        drawFourPointStar(cx + cw * 0.42f, cy - ch * 0.36f, u * 0.10f, u * 0.032f, Color(0xFFFEF08A).copy(alpha = 0.95f * alphaMul))
                        drawFourPointStar(cx - cw * 0.40f, cy + ch * 0.34f, u * 0.07f, u * 0.022f, Color.White.copy(alpha = 0.85f * alphaMul))
                    }

                    SolitaireRoguelikeEngine.PowerItemType.COATING_HOLO -> {
                        // Prismatic rainbow diagonal strips
                        val prismColors = listOf(
                            Color(0xFF38BDF8),
                            Color(0xFFF472B6),
                            Color(0xFFFDE047),
                            Color(0xFF34D399)
                        )
                        prismColors.forEachIndexed { idx, col ->
                            val shift = (idx - 1.5f) * w * 0.22f
                            val strip = Path().apply {
                                moveTo(w * 0.55f + shift, 0f)
                                lineTo(w * 0.72f + shift, 0f)
                                lineTo(w * 0.18f + shift, h)
                                lineTo(w * 0.01f + shift, h)
                                close()
                            }
                            drawPath(strip, col.copy(alpha = 0.20f * alphaMul))
                        }
                        val cw = u * 0.48f
                        val ch = cw * 1.38f
                        drawMiniPlayingCard(cx, cy, cw, ch, Color(0xFFF8FAFC), Color(0xFFE879F9), alphaMul, angleDeg = 6f)
                        // Center holographic prism diamond inside mini card
                        drawSmallDiamond(cx, cy, cw * 0.30f, Color(0xFF38BDF8).copy(alpha = 0.55f * alphaMul))
                        drawSmallDiamond(cx + cw * 0.06f, cy - cw * 0.04f, cw * 0.20f, Color(0xFFF472B6).copy(alpha = 0.75f * alphaMul))
                        drawFourPointStar(cx - cw * 0.38f, cy - ch * 0.32f, u * 0.085f, u * 0.026f, Color(0xFFFEF08A).copy(alpha = 0.92f * alphaMul))
                    }

                    SolitaireRoguelikeEngine.PowerItemType.COATING_ELECTRIC -> {
                        // Tech grid lines in background
                        for (i in 1..3) {
                            val y = h * (i / 4f)
                            drawLine(Color(0xFF38BDF8).copy(alpha = 0.16f * alphaMul), Offset(inset, y), Offset(w - inset, y), strokeWidth = 1f)
                        }
                        val cw = u * 0.46f
                        val ch = cw * 1.38f
                        drawMiniPlayingCard(cx, cy, cw, ch, Color(0xFFE0F2FE), Color(0xFF38BDF8), alphaMul, angleDeg = -4f)
                        // Bold electric lightning bolt striking across the card
                        val bolt = Path().apply {
                            moveTo(cx + u * 0.08f, cy - u * 0.36f)
                            lineTo(cx - u * 0.14f, cy + u * 0.02f)
                            lineTo(cx + u * 0.02f, cy + u * 0.02f)
                            lineTo(cx - u * 0.09f, cy + u * 0.36f)
                            lineTo(cx + u * 0.16f, cy - u * 0.04f)
                            lineTo(cx - u * 0.01f, cy - u * 0.04f)
                            close()
                        }
                        drawPath(bolt, Color(0xFFFDE047).copy(alpha = 0.96f * alphaMul))
                        drawPath(bolt, Color.White.copy(alpha = 0.80f * alphaMul), style = Stroke(width = 1.4f, join = StrokeJoin.Round))
                    }

                    SolitaireRoguelikeEngine.PowerItemType.COATING_SHIFTER -> {
                        // Dual orbital evolution arcs
                        drawArc(
                            color = accentCol.copy(alpha = 0.55f * alphaMul),
                            startAngle = -145f,
                            sweepAngle = 115f,
                            useCenter = false,
                            topLeft = Offset(cx - u * 0.38f, cy - u * 0.38f),
                            size = Size(u * 0.76f, u * 0.76f),
                            style = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accentCol.copy(alpha = 0.55f * alphaMul),
                            startAngle = 35f,
                            sweepAngle = 115f,
                            useCenter = false,
                            topLeft = Offset(cx - u * 0.38f, cy - u * 0.38f),
                            size = Size(u * 0.76f, u * 0.76f),
                            style = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round)
                        )
                        val cw = u * 0.44f
                        val ch = cw * 1.38f
                        drawMiniPlayingCard(cx, cy, cw, ch, Color(0xFFECFDF5), Color(0xFF34D399), alphaMul, angleDeg = 0f)
                        // Upward evolution chevron inside mini card
                        val evo = Path().apply {
                            moveTo(cx - cw * 0.28f, cy + ch * 0.12f)
                            lineTo(cx, cy - ch * 0.18f)
                            lineTo(cx + cw * 0.28f, cy + ch * 0.12f)
                        }
                        drawPath(evo, Color(0xFF059669).copy(alpha = 0.95f * alphaMul), style = Stroke(width = strokeW * 0.78f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        drawCircle(Color(0xFF10B981).copy(alpha = 0.85f * alphaMul), radius = cw * 0.10f, center = Offset(cx, cy + ch * 0.22f))
                    }

                    // ── Pure Table-Action Cards (10) — Mini-Card Action Scenes ──
                    SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> {
                        // Diagonal crimson/obsidian split stage
                        val darkHalf = Path().apply {
                            moveTo(w, 0f); lineTo(w, h); lineTo(0f, h); close()
                        }
                        drawPath(darkHalf, Color(0xFF111315).copy(alpha = 0.82f * alphaMul))
                        // Split red/black mini card in center
                        val cw = u * 0.46f
                        val ch = cw * 1.36f
                        drawMiniPlayingCard(cx, cy, cw, ch, SolitaireCardRed, Color.White, alphaMul, angleDeg = 0f)
                        val cardDarkHalf = Path().apply {
                            moveTo(cx + cw * 0.5f, cy - ch * 0.5f)
                            lineTo(cx + cw * 0.5f, cy + ch * 0.5f)
                            lineTo(cx - cw * 0.5f, cy + ch * 0.5f)
                            close()
                        }
                        drawPath(cardDarkHalf, Color(0xFF1C1F21).copy(alpha = alphaMul))
                        drawMiniSuitGlyph(1, cx - cw * 0.18f, cy - ch * 0.18f, cw * 0.18f, Color.White.copy(alpha = 0.95f * alphaMul))
                        drawMiniSuitGlyph(0, cx + cw * 0.18f, cy + ch * 0.18f, cw * 0.18f, Color.White.copy(alpha = 0.95f * alphaMul))
                        // Golden swap ring arcs
                        drawArc(
                            color = accentCol.copy(alpha = 0.92f * alphaMul),
                            startAngle = -155f,
                            sweepAngle = 95f,
                            useCenter = false,
                            topLeft = Offset(cx - u * 0.38f, cy - u * 0.38f),
                            size = Size(u * 0.76f, u * 0.76f),
                            style = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accentCol.copy(alpha = 0.92f * alphaMul),
                            startAngle = 25f,
                            sweepAngle = 95f,
                            useCenter = false,
                            topLeft = Offset(cx - u * 0.38f, cy - u * 0.38f),
                            size = Size(u * 0.76f, u * 0.76f),
                            style = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round)
                        )
                    }

                    SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> {
                        // Ascending step bands in background
                        val step = Path().apply {
                            moveTo(inset, h * 0.72f); lineTo(w * 0.45f, h * 0.72f)
                            lineTo(w * 0.45f, h * 0.50f); lineTo(w - inset, h * 0.50f)
                            lineTo(w - inset, h - inset); lineTo(inset, h - inset); close()
                        }
                        drawPath(step, Color.White.copy(alpha = 0.10f * alphaMul))
                        val cw = u * 0.44f
                        val ch = cw * 1.36f
                        drawMiniPlayingCard(cx - u * 0.06f, cy + u * 0.05f, cw, ch, Color(0xFFECFDF5), Color.White, alphaMul, angleDeg = -8f)
                        // Bold rising double chevron over card
                        for (i in 0..1) {
                            val yOff = if (i == 0) -u * 0.12f else u * 0.09f
                            val chev = Path().apply {
                                moveTo(cx - u * 0.22f, cy + yOff + u * 0.10f)
                                lineTo(cx + u * 0.04f, cy + yOff - u * 0.14f)
                                lineTo(cx + u * 0.26f, cy + yOff + u * 0.10f)
                            }
                            drawPath(
                                chev,
                                color = (if (i == 0) accentCol else Color(0xFF10B981)).copy(alpha = 0.96f * alphaMul),
                                style = Stroke(width = strokeW * 0.95f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }

                    SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> {
                        // Descending step bands in background
                        val step = Path().apply {
                            moveTo(inset, h * 0.50f); lineTo(w * 0.55f, h * 0.50f)
                            lineTo(w * 0.55f, h * 0.72f); lineTo(w - inset, h * 0.72f)
                            lineTo(w - inset, h - inset); lineTo(inset, h - inset); close()
                        }
                        drawPath(step, Color.White.copy(alpha = 0.10f * alphaMul))
                        val cw = u * 0.44f
                        val ch = cw * 1.36f
                        drawMiniPlayingCard(cx + u * 0.06f, cy - u * 0.05f, cw, ch, Color(0xFFFFF7ED), Color.White, alphaMul, angleDeg = 8f)
                        // Bold descending double chevron
                        for (i in 0..1) {
                            val yOff = if (i == 0) u * 0.12f else -u * 0.09f
                            val chev = Path().apply {
                                moveTo(cx - u * 0.26f, cy + yOff - u * 0.10f)
                                lineTo(cx - u * 0.04f, cy + yOff + u * 0.14f)
                                lineTo(cx + u * 0.22f, cy + yOff - u * 0.10f)
                            }
                            drawPath(
                                chev,
                                color = (if (i == 0) accentCol else Color(0xFFFB923C)).copy(alpha = 0.96f * alphaMul),
                                style = Stroke(width = strokeW * 0.95f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }

                    SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE -> {
                        val cw = u * 0.34f
                        val ch = cw * 1.36f
                        // Two tumbling mini cards inside recycle vortex
                        drawMiniPlayingCard(cx - u * 0.10f, cy - u * 0.05f, cw, ch, Color(0xFFC7D2FE), Color.White, alphaMul, angleDeg = -16f)
                        drawMiniPlayingCard(cx + u * 0.10f, cy + u * 0.05f, cw, ch, Color.White, Color(0xFF818CF8), alphaMul, angleDeg = 14f)
                        // Twin bold recycle arcs + arrowheads
                        drawArc(
                            color = accentCol.copy(alpha = 0.95f * alphaMul),
                            startAngle = -65f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(cx - u * 0.36f, cy - u * 0.36f),
                            size = Size(u * 0.72f, u * 0.72f),
                            style = Stroke(width = strokeW * 0.72f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Color(0xFFA5B4FC).copy(alpha = 0.85f * alphaMul),
                            startAngle = 115f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(cx - u * 0.36f, cy - u * 0.36f),
                            size = Size(u * 0.72f, u * 0.72f),
                            style = Stroke(width = strokeW * 0.72f, cap = StrokeCap.Round)
                        )
                    }

                    SolitaireRoguelikeEngine.PowerItemType.WILD_CARD -> {
                        // Radiant star burst rays
                        for (i in 0 until 8) {
                            val rad = (i * 45.0) * PI / 180.0
                            drawLine(
                                color = accentCol.copy(alpha = 0.24f * alphaMul),
                                start = Offset(cx, cy),
                                end = Offset(cx + cos(rad).toFloat() * u * 0.44f, cy + sin(rad).toFloat() * u * 0.44f),
                                strokeWidth = (u * 0.025f).coerceAtLeast(1.2f)
                            )
                        }
                        val cw = u * 0.48f
                        val ch = cw * 1.38f
                        drawMiniPlayingCard(cx, cy, cw, ch, Color(0xFFFFFBEB), accentCol, alphaMul, angleDeg = 0f)
                        // 8-point wild star inside mini card (4 long gold + 4 diagonal magenta)
                        drawFourPointStar(cx, cy, cw * 0.36f, cw * 0.12f, Color(0xFFF59E0B).copy(alpha = 0.96f * alphaMul))
                        rotate(45f, Offset(cx, cy)) {
                            drawFourPointStar(cx, cy, cw * 0.26f, cw * 0.09f, Color(0xFFEC4899).copy(alpha = 0.90f * alphaMul))
                        }
                        drawCircle(Color.White.copy(alpha = 0.95f * alphaMul), radius = cw * 0.08f, center = Offset(cx, cy))
                    }

                    SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK -> {
                        val cw = u * 0.38f
                        val ch = cw * 1.36f
                        // Fan of 3 stacked cards duplicating outward
                        drawMiniPlayingCard(cx - u * 0.14f, cy - u * 0.08f, cw, ch, Color(0xFF5EEAD4).copy(alpha = 0.50f), Color.White.copy(alpha = 0.65f), alphaMul, angleDeg = -14f)
                        drawMiniPlayingCard(cx, cy, cw, ch, Color(0xFFCCFBF1).copy(alpha = 0.82f), Color.White.copy(alpha = 0.85f), alphaMul, angleDeg = -2f)
                        drawMiniPlayingCard(cx + u * 0.14f, cy + u * 0.08f, cw, ch, Color.White, Color(0xFF14B8A6), alphaMul, angleDeg = 10f)
                        drawCornerPlus(cx + u * 0.14f, cy + u * 0.08f, cw * 0.22f, Color(0xFF0F766E).copy(alpha = 0.95f * alphaMul))
                    }

                    SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE -> {
                        // Molten glow at bottom
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFF97316).copy(alpha = 0.45f * alphaMul), Color.Transparent),
                                center = Offset(cx, cy + u * 0.24f),
                                radius = u * 0.48f
                            ),
                            radius = u * 0.48f,
                            center = Offset(cx, cy + u * 0.24f)
                        )
                        // Mini glowing card resting on dark iron anvil
                        val cw = u * 0.38f
                        val ch = cw * 1.24f
                        drawMiniPlayingCard(cx, cy - u * 0.08f, cw, ch, Color(0xFFFFFBEB), accentCol, alphaMul, angleDeg = 0f)
                        // Anvil silhouette below
                        val anvil = Path().apply {
                            moveTo(cx - u * 0.34f, cy + u * 0.14f)
                            lineTo(cx + u * 0.34f, cy + u * 0.14f)
                            lineTo(cx + u * 0.22f, cy + u * 0.34f)
                            lineTo(cx - u * 0.22f, cy + u * 0.34f)
                            close()
                        }
                        drawPath(anvil, Color(0xFF1E293B).copy(alpha = 0.95f * alphaMul))
                        drawPath(anvil, Color.White.copy(alpha = 0.45f * alphaMul), style = Stroke(width = 1.3f))
                        // Golden hammer sparks flying upward
                        drawFourPointStar(cx, cy - u * 0.12f, u * 0.11f, u * 0.036f, Color(0xFFF59E0B).copy(alpha = 0.98f * alphaMul))
                        drawCircle(accentCol.copy(alpha = 0.90f * alphaMul), u * 0.032f, Offset(cx - u * 0.24f, cy - u * 0.24f))
                        drawCircle(accentCol.copy(alpha = 0.85f * alphaMul), u * 0.026f, Offset(cx + u * 0.25f, cy - u * 0.18f))
                    }

                    SolitaireRoguelikeEngine.PowerItemType.BURN_CARD -> {
                        // Tilted mini card being consumed by layered flames
                        val cw = u * 0.42f
                        val ch = cw * 1.34f
                        drawMiniPlayingCard(cx, cy - u * 0.04f, cw, ch, Color(0xFFFEF2F2), Color(0xFFFCA5A5), alphaMul, angleDeg = -7f)
                        // Outer crimson-orange flame
                        val outerFlame = Path().apply {
                            moveTo(cx, cy - u * 0.22f)
                            quadraticTo(cx + u * 0.34f, cy + u * 0.08f, cx + u * 0.22f, cy + u * 0.32f)
                            quadraticTo(cx, cy + u * 0.42f, cx - u * 0.22f, cy + u * 0.32f)
                            quadraticTo(cx - u * 0.34f, cy + u * 0.08f, cx, cy - u * 0.22f)
                            close()
                        }
                        drawPath(outerFlame, Color(0xFFF97316).copy(alpha = 0.94f * alphaMul))
                        // Inner bright yellow flame core
                        val innerFlame = Path().apply {
                            moveTo(cx, cy - u * 0.02f)
                            quadraticTo(cx + u * 0.17f, cy + u * 0.14f, cx + u * 0.10f, cy + u * 0.28f)
                            quadraticTo(cx, cy + u * 0.34f, cx - u * 0.10f, cy + u * 0.28f)
                            quadraticTo(cx - u * 0.17f, cy + u * 0.14f, cx, cy - u * 0.02f)
                            close()
                        }
                        drawPath(innerFlame, Color(0xFFFEF08A).copy(alpha = 0.96f * alphaMul))
                        // Rising embers
                        drawCircle(Color(0xFFFDE047).copy(alpha = 0.90f * alphaMul), u * 0.028f, Offset(cx + u * 0.22f, cy - u * 0.28f))
                        drawCircle(Color(0xFFFB923C).copy(alpha = 0.85f * alphaMul), u * 0.022f, Offset(cx - u * 0.20f, cy - u * 0.32f))
                    }

                    SolitaireRoguelikeEngine.PowerItemType.SUIT_STAMP -> {
                        // Circular stamp ring connecting all 4 suits
                        drawCircle(
                            color = accentCol.copy(alpha = 0.36f * alphaMul),
                            radius = u * 0.32f,
                            center = Offset(cx, cy),
                            style = Stroke(width = (u * 0.026f).coerceAtLeast(1.3f))
                        )
                        val orbit = u * 0.21f
                        val sr = u * 0.115f
                        drawMiniSuitGlyph(0, cx, cy - orbit, sr, Color(0xFF0F172A).copy(alpha = 0.95f * alphaMul))
                        drawMiniSuitGlyph(1, cx + orbit, cy, sr, Color(0xFFEF4444).copy(alpha = 0.96f * alphaMul))
                        drawMiniSuitGlyph(2, cx, cy + orbit, sr, Color(0xFF0F172A).copy(alpha = 0.95f * alphaMul))
                        drawMiniSuitGlyph(3, cx - orbit, cy, sr, Color(0xFFEF4444).copy(alpha = 0.96f * alphaMul))
                        drawCircle(Color.White.copy(alpha = 0.90f * alphaMul), radius = u * 0.055f, center = Offset(cx, cy))
                    }

                    SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST -> {
                        // Vertical ghostly cascade: 1 solid top card + 2 dashed translucent ghost cards chained below
                        val cw = u * 0.42f
                        val ch = cw * 0.82f
                        drawLine(
                            color = accentCol.copy(alpha = 0.55f * alphaMul),
                            start = Offset(cx, cy - u * 0.24f),
                            end = Offset(cx, cy + u * 0.32f),
                            strokeWidth = (u * 0.03f).coerceAtLeast(1.4f),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(u * 0.06f, u * 0.05f), 0f)
                        )
                        drawMiniPlayingCard(cx, cy + u * 0.22f, cw, ch, Color(0xFF67E8F9).copy(alpha = 0.22f), Color(0xFF67E8F9).copy(alpha = 0.72f), alphaMul, dashed = true)
                        drawMiniPlayingCard(cx, cy + u * 0.04f, cw, ch, Color(0xFFA5F3FC).copy(alpha = 0.42f), Color(0xFFCFFAFE).copy(alpha = 0.86f), alphaMul, dashed = true)
                        drawMiniPlayingCard(cx, cy - u * 0.16f, cw, ch, Color.White, Color(0xFF22D3EE), alphaMul, dashed = false)
                        drawSmallDiamond(cx, cy - u * 0.16f, cw * 0.16f, Color(0xFF0891B2).copy(alpha = 0.92f * alphaMul))
                    }

                    else -> Unit
                }
            }

            // ── Layer 4: Diagonal Semantic Corner Micro-Marks (Top-Start & Bottom-End) ──
            val cPad = inset + u * 0.095f
            val cR = (u * 0.052f).coerceAtLeast(2.2f)
            val markCol = Color.White.copy(alpha = 0.84f * alphaMul)
            when (item) {
                SolitaireRoguelikeEngine.PowerItemType.RANK_UP,
                SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK,
                SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST -> {
                    drawCornerPlus(cPad, cPad, cR, markCol)
                    drawCornerPlus(w - cPad, h - cPad, cR, markCol)
                }
                SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN,
                SolitaireRoguelikeEngine.PowerItemType.BURN_CARD -> {
                    drawCornerMinus(cPad, cPad, cR, markCol)
                    drawCornerMinus(w - cPad, h - cPad, cR, markCol)
                }
                SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL,
                SolitaireRoguelikeEngine.PowerItemType.COATING_HOLO,
                SolitaireRoguelikeEngine.PowerItemType.COATING_ELECTRIC,
                SolitaireRoguelikeEngine.PowerItemType.COATING_SHIFTER,
                SolitaireRoguelikeEngine.PowerItemType.WILD_CARD -> {
                    drawFourPointStar(cPad, cPad, cR * 1.15f, cR * 0.38f, accentCol.copy(alpha = 0.90f * alphaMul))
                    drawFourPointStar(w - cPad, h - cPad, cR * 1.15f, cR * 0.38f, accentCol.copy(alpha = 0.90f * alphaMul))
                }
                else -> {
                    drawSmallDiamond(cPad, cPad, cR, markCol)
                    drawSmallDiamond(w - cPad, h - cPad, cR, markCol)
                }
            }
        }
    }
}


@Composable
private fun SolitaireAmbientTableMotes(active: SolitaireTableTheme) {
    val inf = androidx.compose.animation.core.rememberInfiniteTransition(label = "table_motes")
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(durationMillis = 18000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "table_motes_drift"
    )
    val tint = when (active) {
        SolitaireTableTheme.DUSK_PEAKS -> Color(0xFFFDE68A)
        SolitaireTableTheme.STARRY_FELT -> Color(0xFFBAE6FD)
        else -> Color.White
    }
    val diamondPath = remember { androidx.compose.ui.graphics.Path() }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val count = 12
        for (i in 0 until count) {
            val baseX = ((i * 83 + 17) % 100) / 100f
            val baseY = ((i * 47 + 11) % 100) / 100f
            val yFrac = (baseY - drift * (0.28f + (i % 3) * 0.12f) + 2f) % 1f
            val xFrac = (baseX + kotlin.math.sin((drift * 6.28318f + i * 0.9f)).toFloat() * 0.025f).coerceIn(0.03f, 0.97f)
            val cx = w * xFrac
            val cy = h * yFrac
            val r = (5f + (i % 3) * 2.5f).dp.toPx() * 0.42f
            val alpha = 0.055f + (i % 3) * 0.02f
            if (i % 2 == 0) {
                diamondPath.reset()
                diamondPath.moveTo(cx, cy - r)
                diamondPath.lineTo(cx + r * 0.78f, cy)
                diamondPath.lineTo(cx, cy + r)
                diamondPath.lineTo(cx - r * 0.78f, cy)
                diamondPath.close()
                drawPath(
                    path = diamondPath,
                    color = tint.copy(alpha = alpha),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2f)
                )
            } else {
                drawCircle(
                    color = tint.copy(alpha = alpha * 0.9f),
                    radius = r * 0.48f,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}
