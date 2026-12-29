package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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
    CARAMEL("暖焦糖", Color(0xFFD19668), Color(0xFFBE8155), Color(0xFF9F6742), Color(0xFFC28457), SolitaireCardBackBlue);

    fun resolveForStage(stage: Int): SolitaireTableTheme {
        if (this != AUTO) return this
        val cycle = listOf(EMERALD, ROYAL_BLUE, CRIMSON, CARAMEL)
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
            // Outer vignette darkening around table edges
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.24f)),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = maxOf(w, h) * 0.72f
                )
            )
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
    backColor: Color = SolitaireCardBackBlue
) {
    val shape = RoundedCornerShape(cornerRadius)
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.62f,
            stiffness = 460f
        ),
        label = "solitaire_card_scale"
    )
    val liftDp by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (isSelected) (-4).dp else 0.dp,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.66f,
            stiffness = 440f
        ),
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

    val headerColor = if (card.isRed) SolitaireCardRed else SolitaireCardBlack
    val totemBorder = when (card.totem) {
        SolitaireRoguelikeEngine.Totem.GOLD -> Color(0xFFF59E0B)
        SolitaireRoguelikeEngine.Totem.GLASS -> Color(0xFF38BDF8)
        SolitaireRoguelikeEngine.Totem.ECHO -> Color(0xFFA855F7)
        SolitaireRoguelikeEngine.Totem.IRON -> Color(0xFF94A3B8)
        null -> null
    }
    val outerBorderColor = when {
        isSelected -> SolitaireGlowYellow
        isChainHighlight -> SolitaireGlowYellow.copy(alpha = 0.9f)
        totemBorder != null -> totemBorder
        else -> SolitaireCardEdge.copy(alpha = 0.85f)
    }
    val outerBorderWidth = when {
        isSelected || isChainHighlight -> 2.dp
        totemBorder != null -> 1.8.dp
        else -> 0.8.dp
    }

    Box(
        modifier = modifier
            .offset(y = liftDp)
            .scale(scale)
            .shadow(
                elevation = if (isSelected) 8.dp else 3.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(SolitaireCardEdge)
            .padding(bottom = 2.dp)
            .clip(shape)
            .background(SolitaireCardCream)
            .border(outerBorderWidth, outerBorderColor, shape)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Solid bold top header bar with white rank + suit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(headerFraction)
                    .background(headerColor)
                    .padding(horizontal = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = card.rankLabel,
                    color = Color.White,
                    fontSize = if (card.rankLabel.length >= 2) 10.sp else 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
                Canvas(modifier = Modifier.size(if (card.rankLabel.length >= 2) 9.5.dp else 11.dp)) {
                    drawSuitGlyph(card.suit, Color.White, size.width * 0.5f, size.height * 0.5f, size.minDimension * 0.48f)
                }
            }

            // Cream lower body: Ace / Court Portrait / Giant Suit
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - headerFraction)
                    .background(
                        when (card.totem) {
                            SolitaireRoguelikeEngine.Totem.GOLD -> Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
                            SolitaireRoguelikeEngine.Totem.GLASS -> Brush.verticalGradient(listOf(Color(0xFFF0F9FF), Color(0xFFE0F2FE)))
                            SolitaireRoguelikeEngine.Totem.ECHO -> Brush.verticalGradient(listOf(Color(0xFFFAF5FF), Color(0xFFF3E8FF)))
                            SolitaireRoguelikeEngine.Totem.IRON -> Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0)))
                            null -> Brush.verticalGradient(listOf(SolitaireCardCream, Color(0xFFECE6DA)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (card.rank) {
                    1 -> Text(
                        text = "A",
                        color = headerColor,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                    11, 12, 13 -> Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 2.dp)) {
                        drawGeometricCourtPortrait(rank = card.rank, accent = headerColor)
                    }
                    else -> Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                        drawSuitGlyph(
                            suit = card.suit,
                            color = headerColor,
                            cx = size.width * 0.5f,
                            cy = size.height * 0.5f,
                            r = size.minDimension * 0.46f
                        )
                    }
                }

                // Subtle totem badge dot at top-right of cream body if enhanced
                card.totem?.let { totem ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                when (totem) {
                                    SolitaireRoguelikeEngine.Totem.GOLD -> Color(0xFFF59E0B)
                                    SolitaireRoguelikeEngine.Totem.GLASS -> Color(0xFF0EA5E9)
                                    SolitaireRoguelikeEngine.Totem.ECHO -> Color(0xFF9333EA)
                                    SolitaireRoguelikeEngine.Totem.IRON -> Color(0xFF64748B)
                                }
                            )
                    )
                }
            }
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

                // Top & bottom hollow diamonds
                fun drawHollowDiamond(cx: Float, cy: Float, rx: Float, ry: Float) {
                    val path = Path().apply {
                        moveTo(cx, cy - ry)
                        lineTo(cx + rx, cy)
                        lineTo(cx, cy + ry)
                        lineTo(cx - rx, cy)
                        close()
                    }
                    drawPath(path, color = Color.White, style = Stroke(width = stroke, join = StrokeJoin.Miter))
                    // tiny inner dot diamond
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

                // Left & right inward-pointing chevrons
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

                // 4 small corner diamonds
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

/**
 * Collectible illustrated Skill / Perk card matching reference image 4:
 * vibrant unique color palette + flat-geometric miniature poster artwork per perk.
 */
@Composable
internal fun SolitairePerkArtCard(
    perk: SolitaireRoguelikeEngine.PerkId,
    unlocked: Boolean = true,
    showLabel: Boolean = false,
    isTriggered: Boolean = false,
    cornerRadius: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    val (bgTop, bgBottom, accent) = perkPalette(perk)
    val triggerScale by animateFloatAsState(
        targetValue = if (isTriggered) 1.06f else 1f,
        animationSpec = tween(160),
        label = "perk_trigger_scale"
    )

    Box(
        modifier = modifier
            .scale(triggerScale)
            .shadow(if (isTriggered) 7.dp else if (unlocked) 3.dp else 1.dp, shape)
            .clip(shape)
            .background(
                if (unlocked) Brush.verticalGradient(listOf(bgTop, bgBottom))
                else Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF334155)))
            )
            .border(
                width = if (isTriggered) 2.dp else 1.dp,
                color = when {
                    isTriggered -> SolitaireGlowYellow
                    unlocked -> Color.White.copy(alpha = 0.28f)
                    else -> Color.White.copy(alpha = 0.12f)
                },
                shape = shape
            )
    ) {
        // Illustrated flat geometric poster art
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showLabel) 14.dp else 0.dp)
        ) {
            if (unlocked) {
                drawPerkArtwork(perk.ordinal, accent)
            } else {
                // Mystery locked silhouette
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = size.minDimension * 0.24f,
                    center = Offset(size.width * 0.5f, size.height * 0.45f)
                )
            }
        }

        // Tiny top corner dot markers like collectible cards in ref 4
        if (unlocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.72f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.72f))
            )
        }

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
                    text = if (unlocked) perk.title else "???",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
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
        "乘区" -> listOf(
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

private fun DrawScope.drawPerkArtwork(seed: Int, accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = size.minDimension * 0.28f

    when (seed % 10) {
        0 -> { // Wax seal circle with crown notch
            drawCircle(accent, radius = r * 1.15f, center = Offset(cx, cy))
            drawCircle(Color.Black.copy(alpha = 0.16f), radius = r * 0.85f, center = Offset(cx, cy), style = Stroke(w * 0.04f))
            val crown = Path().apply {
                moveTo(cx - r * 0.45f, cy + r * 0.28f)
                lineTo(cx - r * 0.5f, cy - r * 0.2f)
                lineTo(cx - r * 0.15f, cy + r * 0.02f)
                lineTo(cx, cy - r * 0.34f)
                lineTo(cx + r * 0.15f, cy + r * 0.02f)
                lineTo(cx + r * 0.5f, cy - r * 0.2f)
                lineTo(cx + r * 0.45f, cy + r * 0.28f)
                close()
            }
            drawPath(crown, Color.White.copy(alpha = 0.92f))
        }
        1 -> { // Rising chart & coins
            drawRoundRect(
                Color.White.copy(alpha = 0.92f),
                topLeft = Offset(cx - r * 1.0f, cy - r * 0.72f),
                size = Size(r * 2.0f, r * 1.35f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            val line = Path().apply {
                moveTo(cx - r * 0.75f, cy + r * 0.35f)
                lineTo(cx - r * 0.2f, cy + r * 0.0f)
                lineTo(cx + r * 0.25f, cy + r * 0.18f)
                lineTo(cx + r * 0.75f, cy - r * 0.45f)
            }
            drawPath(line, Color(0xFFEF4444), style = Stroke(w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(Color(0xFFFACC15), radius = r * 0.32f, center = Offset(cx + r * 0.55f, cy + r * 0.55f))
        }
        2 -> { // Firework starburst
            for (i in 0 until 8) {
                val a = (i * 45.0) * PI / 180.0
                drawLine(
                    color = accent,
                    start = Offset(cx, cy),
                    end = Offset(cx + (cos(a) * r * 1.25f).toFloat(), cy + (sin(a) * r * 1.25f).toFloat()),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(Color.White, radius = r * 0.32f, center = Offset(cx, cy))
        }
        3 -> { // Diamond ring
            drawCircle(accent, radius = r * 0.85f, center = Offset(cx, cy + r * 0.18f), style = Stroke(w * 0.1f))
            val gem = Path().apply {
                moveTo(cx, cy - r * 1.05f)
                lineTo(cx + r * 0.5f, cy - r * 0.55f)
                lineTo(cx, cy - r * 0.2f)
                lineTo(cx - r * 0.5f, cy - r * 0.55f)
                close()
            }
            drawPath(gem, Color.White)
        }
        4 -> { // Four-leaf clover
            val off = r * 0.48f
            drawCircle(accent, radius = r * 0.52f, center = Offset(cx - off, cy - off * 0.8f))
            drawCircle(accent, radius = r * 0.52f, center = Offset(cx + off, cy - off * 0.8f))
            drawCircle(accent, radius = r * 0.52f, center = Offset(cx - off, cy + off * 0.6f))
            drawCircle(accent, radius = r * 0.52f, center = Offset(cx + off, cy + off * 0.6f))
            drawLine(accent, Offset(cx, cy + r * 0.5f), Offset(cx + r * 0.25f, cy + r * 1.35f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        }
        5 -> { // Bold flaming spade / emblem
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.SPADES, accent, cx, cy + r * 0.15f, r * 0.9f)
            drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.22f, center = Offset(cx, cy + r * 0.15f))
        }
        6 -> { // Dice face
            drawRoundRect(
                Color.White,
                topLeft = Offset(cx - r * 0.95f, cy - r * 0.95f),
                size = Size(r * 1.9f, r * 1.9f),
                cornerRadius = CornerRadius(r * 0.35f, r * 0.35f)
            )
            val dotR = r * 0.18f
            listOf(
                Offset(cx - r * 0.45f, cy - r * 0.45f),
                Offset(cx + r * 0.45f, cy + r * 0.45f),
                Offset(cx, cy),
                Offset(cx + r * 0.45f, cy - r * 0.45f),
                Offset(cx - r * 0.45f, cy + r * 0.45f)
            ).forEach { drawCircle(Color(0xFFDC2626), dotR, it) }
        }
        7 -> { // Rainbow target wheel
            val colors = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF3B82F6), Color(0xFFA855F7))
            colors.forEachIndexed { idx, c ->
                drawCircle(
                    color = c,
                    radius = r * (1.25f - idx * 0.22f),
                    center = Offset(cx, cy)
                )
            }
            drawCircle(Color.White, radius = r * 0.22f, center = Offset(cx, cy))
        }
        8 -> { // Twin diagonal cards
            drawRoundRect(
                Color.White.copy(alpha = 0.55f),
                topLeft = Offset(cx - r * 0.95f, cy - r * 0.85f),
                size = Size(r * 1.15f, r * 1.55f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                accent,
                topLeft = Offset(cx - r * 0.2f, cy - r * 0.6f),
                size = Size(r * 1.15f, r * 1.55f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
        else -> { // Royal sunburst crown
            drawCircle(accent.copy(alpha = 0.28f), radius = r * 1.25f, center = Offset(cx, cy))
            drawSuitGlyph(SolitaireRoguelikeEngine.Suit.HEARTS, accent, cx, cy, r * 0.92f)
        }
    }
}

private fun DrawScope.drawGeometricCourtPortrait(rank: Int, accent: Color) {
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
    drawPath(cape, color = if (accent == SolitaireCardRed) SolitaireCardRed else Color(0xFFDC2626))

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
