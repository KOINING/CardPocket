package com.koining.cardpocket.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp

/**
 * Shared corner radius tokens keeping cards, inner controls, and small chips consistent.
 */
object LuminousRadius {
    val Card: Dp = 22.dp
    val Inner: Dp = 14.dp
    val Chip: Dp = 10.dp
}

/**
 * ColorOS 17 Clean Neutral Canvas:
 * Crisp porcelain off-white (#F5F5F7) in light mode and pure OLED black (#000000) in dark mode,
 * keeping content cards razor-sharp and readable without colored background wash.
 */
@Composable
fun LuminousAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            content = content
        )
    }
}

/**
 * Controls whether Living Flow Design Contour Glow / Luminous Effect is rendered globally.
 * Toggleable independently in Settings -> 外观与质感 -> 凝光视效（轮廓流光）.
 */
val LocalLuminousEffectEnabled = androidx.compose.runtime.compositionLocalOf { true }

/**
 * ColorOS 17 Contour Glow (流光轮廓):
 * Dual-peak directional pure-white diagonal specular edge glow + soft inner bloom
 * drawn strictly inside the clipped rounded/pill shape (no dark or gray outlines).
 */
fun Modifier.luminousContourGlow(
    shape: Shape,
    isDark: Boolean,
    intensity: Float = 1f,
    strokeWidth: Dp = 1.25.dp
): Modifier = composed {
    if (!LocalLuminousEffectEnabled.current) return@composed this
    this.drawWithContent {
        drawContent()
        val outline = shape.createOutline(size, layoutDirection, this)
        val topPeak = ((if (isDark) 0.40f else 0.96f) * intensity).coerceIn(0f, 1f)
        val bottomPeak = ((if (isDark) 0.20f else 0.62f) * intensity).coerceIn(0f, 1f)
        val midLow = ((if (isDark) 0.03f else 0.06f) * intensity).coerceIn(0f, 1f)
        val bloomScale = if (isDark) 0.42f else 0.46f

        val rimBrush = Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = topPeak),
                0.24f to Color.White.copy(alpha = topPeak * 0.48f),
                0.48f to Color.White.copy(alpha = midLow),
                0.74f to Color.White.copy(alpha = bottomPeak * 0.45f),
                1.00f to Color.White.copy(alpha = bottomPeak)
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
        val bloomBrush = Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = topPeak * bloomScale),
                0.28f to Color.White.copy(alpha = topPeak * bloomScale * 0.35f),
                0.50f to Color.White.copy(alpha = 0f),
                0.76f to Color.White.copy(alpha = bottomPeak * bloomScale * 0.35f),
                1.00f to Color.White.copy(alpha = bottomPeak * bloomScale)
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )

        drawOutline(
            outline = outline,
            brush = bloomBrush,
            style = Stroke(width = strokeWidth.toPx() * 2.4f)
        )
        drawOutline(
            outline = outline,
            brush = rimBrush,
            style = Stroke(width = strokeWidth.toPx())
        )
    }
}

/**
 * Optical Contour Glow specifically tuned for light porcelain floating island buttons:
 * - Soft inner white bloom
 * - Full-perimeter pure-white specular bevel (brightest at top & bottom)
 * - Ultra-subtle outer refraction edge so the white rim pops cleanly against #F5F5F7
 */
fun Modifier.islandContourGlow(
    shape: Shape,
    isDark: Boolean,
    intensity: Float = 1f
): Modifier = composed {
    if (!LocalLuminousEffectEnabled.current) return@composed this
    this.drawWithContent {
        drawContent()
        val outline = shape.createOutline(size, layoutDirection, this)
        if (isDark) {
            val rimBrush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = (0.50f * intensity).coerceIn(0f, 1f)),
                    0.50f to Color.White.copy(alpha = (0.14f * intensity).coerceIn(0f, 1f)),
                    1.00f to Color.White.copy(alpha = (0.28f * intensity).coerceIn(0f, 1f))
                )
            )
            drawOutline(outline = outline, brush = rimBrush, style = Stroke(width = 1.4.dp.toPx()))
        } else {
            val bloomBrush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = (0.72f * intensity).coerceIn(0f, 1f)),
                    0.50f to Color.White.copy(alpha = (0.18f * intensity).coerceIn(0f, 1f)),
                    1.00f to Color.White.copy(alpha = (0.60f * intensity).coerceIn(0f, 1f))
                )
            )
            val rimBrush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = (1.00f * intensity).coerceIn(0f, 1f)),
                    0.35f to Color.White.copy(alpha = (0.86f * intensity).coerceIn(0f, 1f)),
                    0.55f to Color.White.copy(alpha = (0.76f * intensity).coerceIn(0f, 1f)),
                    1.00f to Color.White.copy(alpha = (0.98f * intensity).coerceIn(0f, 1f))
                )
            )
            // Subtle directional optical edge so the luminous white rim remains crisp on #FFFFFF buttons
            val edgeBrush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color.Black.copy(alpha = (0.045f * intensity).coerceIn(0f, 1f)),
                    0.45f to Color.Black.copy(alpha = (0.085f * intensity).coerceIn(0f, 1f)),
                    1.00f to Color.Black.copy(alpha = (0.11f * intensity).coerceIn(0f, 1f))
                )
            )
            drawOutline(
                outline = outline,
                brush = bloomBrush,
                style = Stroke(width = 3.6.dp.toPx())
            )
            drawOutline(
                outline = outline,
                brush = rimBrush,
                style = Stroke(width = 1.8.dp.toPx())
            )
            drawOutline(
                outline = outline,
                brush = edgeBrush,
                style = Stroke(width = 0.75.dp.toPx())
            )
        }
    }
}

/**
 * Allows a horizontally scrollable child row to bleed past its parent's horizontal padding
 * so chips scroll smoothly off the screen or card edges without an invisible inner wall.
 */
fun Modifier.bleedHorizontal(horizontal: Dp): Modifier = this.layout { measurable, constraints ->
    val extraPx = (horizontal * 2).roundToPx()
    val looseConstraints = constraints.copy(
        minWidth = (constraints.minWidth + extraPx).coerceAtLeast(0),
        maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + extraPx else constraints.maxWidth
    )
    val placeable = measurable.measure(looseConstraints)
    layout((placeable.width - extraPx).coerceAtLeast(0), placeable.height) {
        placeable.place(-horizontal.roundToPx(), 0)
    }
}

/**
 * Reserves the physical status bar height even while the status bar is temporarily hidden
 * in immersive fullscreen screens, preventing top-bar and content jump on exit.
 */
@OptIn(ExperimentalLayoutApi::class)
fun Modifier.stableStatusBarsPadding(): Modifier = composed {
    this.windowInsetsPadding(
        WindowInsets.statusBarsIgnoringVisibility
            .union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Top)
    )
}

/**
 * Living Flow Design elastic drag-stretch feedback for interactive button controls:
 * Observes pointer movement non-destructively (never blocks onClick taps or parent scroll)
 * and applies damped rubber-band translation + directional stretch with bouncy spring rebound.
 */
fun Modifier.elasticDragStretch(
    enabled: Boolean = true,
    maxOffsetDp: Dp = 6.dp,
    maxStretch: Float = 0.08f
): Modifier = composed {
    if (!enabled) return@composed this
    val density = LocalDensity.current
    val maxOffsetPx = with(density) { maxOffsetDp.toPx() }.coerceAtLeast(1f)
    var rawDx by remember { mutableFloatStateOf(0f) }
    var rawDy by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableIntStateOf(0) }
    val dragging = isDragging > 0

    val dragSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 750f
    )
    val releaseSpec = spring<Float>(
        dampingRatio = 0.68f,
        stiffness = 320f
    )

    val animDx by animateFloatAsState(
        targetValue = rawDx,
        animationSpec = if (dragging) dragSpec else releaseSpec,
        label = "elastic_drag_dx"
    )
    val animDy by animateFloatAsState(
        targetValue = rawDy,
        animationSpec = if (dragging) dragSpec else releaseSpec,
        label = "elastic_drag_dy"
    )

    val normX = (kotlin.math.abs(animDx) / maxOffsetPx).coerceIn(0f, 1f)
    val normY = (kotlin.math.abs(animDy) / maxOffsetPx).coerceIn(0f, 1f)
    val smoothStretch = maxStretch * 0.72f

    this
        .pointerInput(maxOffsetPx) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val startPos = down.position
                isDragging = 1
                while (true) {
                    val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id }
                    if (change == null || !change.pressed) {
                        isDragging = 0
                        rawDx = 0f
                        rawDy = 0f
                        break
                    }
                    val deltaX = change.position.x - startPos.x
                    val deltaY = change.position.y - startPos.y
                    rawDx = maxOffsetPx * (deltaX / (kotlin.math.abs(deltaX) + maxOffsetPx * 6f))
                    rawDy = maxOffsetPx * (deltaY / (kotlin.math.abs(deltaY) + maxOffsetPx * 6f))
                }
            }
        }
        .graphicsLayer {
            translationX = animDx
            translationY = animDy
            scaleX = 1f + normX * smoothStretch - normY * (smoothStretch * 0.35f)
            scaleY = 1f + normY * smoothStretch - normX * (smoothStretch * 0.35f)
        }
}

/**
 * ColorOS 17 Solid High-Legibility Content Card:
 * Pure #FFFFFF surface (#1C1C1E dark) with directional Contour Glow & soft elevation,
 * plus fluid spring press-scale feedback.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tintColor: Color? = null,
    elevation: Dp = 2.dp,
    enableContourGlow: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.978f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_press_scale"
    )

    val bgColor = when {
        tintColor != null -> tintColor.copy(alpha = if (isDark) 0.16f else 0.08f)
        isDark -> Color(0xFF1C1C1E)
        else -> Color(0xFFFFFFFF)
    }

    val outerElevation = if (elevation > 8.dp) elevation else 10.dp
    val contactElevation = 3.dp
    val outerShadowColor = if (isDark) {
        Color.Black.copy(alpha = 0.50f)
    } else {
        Color.Black.copy(alpha = 0.11f)
    }
    val contactShadowColor = if (isDark) {
        Color.Black.copy(alpha = 0.35f)
    } else {
        Color.Black.copy(alpha = 0.06f)
    }

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = outerElevation,
                shape = shape,
                ambientColor = outerShadowColor,
                spotColor = outerShadowColor
            )
            .shadow(
                elevation = contactElevation,
                shape = shape,
                ambientColor = contactShadowColor,
                spotColor = contactShadowColor
            )
            .clip(shape)
            .background(bgColor)
            .then(
                if (enableContourGlow) {
                    Modifier.luminousContourGlow(
                        shape = shape,
                        isDark = isDark,
                        intensity = if (isDark) 0.75f else 0.85f,
                        strokeWidth = 1.dp
                    )
                } else {
                    Modifier
                }
            )
            .let {
                if (onClick != null) {
                    it.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    it
                }
            },
        content = {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface
            ) {
                content()
            }
        }
    )
}

/**
 * ColorOS 17 Floating Luminous Glass Circular Icon Button (e.g. Back, Lock).
 * Uses translucent frosted white + directional Contour Glow + crisp #111111 icon.
 */
@Composable
fun FloatingGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color? = null,
    size: Dp = 44.dp,
    alpha: Float = 1f
) {
    val isDark = LocalIsDarkTheme.current
    val a = alpha.coerceIn(0f, 1f)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = 380f
        ),
        label = "floating_icon_scale"
    )
    val isFloating = containerColor == null
    val floatElevation by androidx.compose.animation.core.animateDpAsState(
        targetValue = when {
            !isFloating -> if (pressed) 1.dp else 2.dp
            pressed -> 4.dp
            else -> 16.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "floating_icon_elevation"
    )
    val contactElevation by androidx.compose.animation.core.animateDpAsState(
        targetValue = when {
            !isFloating -> 0.dp
            pressed -> 1.dp
            else -> 5.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "floating_icon_contact"
    )
    val baseBg = containerColor ?: if (isDark) Color(0xFF2E2E32) else Color(0xFFFFFFFF)
    val pressedBg = if (containerColor != null) {
        if (isDark) Color(0xFF3E3E42) else Color(0xFFE3E4EA)
    } else {
        baseBg
    }
    val bgColor by animateColorAsState(
        targetValue = if (pressed) pressedBg else baseBg,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "floating_icon_bg"
    )
    val topSheenBrush = if (isFloating) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (if (isDark) 0.10f else 0.55f) * a),
                Color.Transparent
            )
        )
    } else {
        SolidColor(Color.Transparent)
    }

    Box(
        modifier = modifier
            .size(size)
            .elasticDragStretch(maxOffsetDp = 5.dp, maxStretch = 0.06f)
            .scale(scale)
            .shadow(
                elevation = floatElevation * a,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = (if (isDark) 0.55f else 0.18f) * a),
                spotColor = Color.Black.copy(alpha = (if (isDark) 0.60f else 0.24f) * a)
            )
            .then(
                if (isFloating) {
                    Modifier.shadow(
                        elevation = contactElevation * a,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = (if (isDark) 0.35f else 0.10f) * a),
                        spotColor = Color.Black.copy(alpha = (if (isDark) 0.35f else 0.14f) * a)
                    )
                } else {
                    Modifier
                }
            )
            .clip(CircleShape)
            .background(bgColor.copy(alpha = bgColor.alpha * a))
            .background(topSheenBrush)
            .then(
                if (isFloating) {
                    Modifier.islandContourGlow(
                        shape = CircleShape,
                        isDark = isDark,
                        intensity = (if (pressed) 0.65f else 1f) * a
                    )
                } else {
                    Modifier.luminousContourGlow(
                        shape = CircleShape,
                        isDark = isDark,
                        intensity = (if (pressed) 0.55f else 0.9f) * a,
                        strokeWidth = 1.1.dp
                    )
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint.copy(alpha = tint.alpha * a),
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Circular luminous checkbox matching the rounded borderless design language
 * (replaces square Material 3 Checkbox).
 */
@Composable
fun LuminousCheckCircle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource? = null
) {
    val isDark = LocalIsDarkTheme.current
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by resolvedInteraction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else if (checked) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = 380f
        ),
        label = "check_circle_scale"
    )
    val haloAlpha by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "check_circle_halo_alpha"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            checked -> Color(0xFF0066FF)
            isDark -> Color(0xFF3A3A3C)
            else -> Color(0xFFE5E5EA)
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "check_circle_bg"
    )
    val haloColor = if (isDark) {
        Color.White.copy(alpha = 0.16f * haloAlpha)
    } else {
        Color.Black.copy(alpha = 0.11f * haloAlpha)
    }

    Box(
        modifier = modifier
            .size(22.dp)
            .drawWithContent {
                if (haloAlpha > 0.01f) {
                    drawCircle(
                        color = haloColor,
                        radius = 19.dp.toPx(),
                        center = center
                    )
                }
                drawContent()
            }
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = resolvedInteraction,
                indication = null,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/**
 * Circular luminous radio indicator matching [LuminousCheckCircle]
 * (replaces native Material 3 RadioButton).
 */
@Composable
fun LuminousRadioCircle(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "radio_circle_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            selected -> Color(0xFF0066FF)
            isDark -> Color(0xFF3A3A3C)
            else -> Color(0xFFE5E5EA)
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "radio_circle_bg"
    )

    Box(
        modifier = modifier
            .size(22.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

/**
 * Smooth capsule progress bar without native Material 3 stop indicator dot or track gap.
 */
@Composable
fun LuminousLinearProgress(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 5.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(height)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

/**
 * ColorOS 17 Floating Island Top Bar:
 * Clean monochrome typography + circular glass Back button + floating glass action controls.
 */
@Composable
fun FloatingIslandTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .stableStatusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            FloatingGlassIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (actions != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = actions
            )
        }
    }
}

/**
 * ColorOS 17 Floating Luminous Glass Action Pill (groups multiple icon actions inside one capsule).
 */
@Composable
fun FloatingGlassActionPill(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val baseBg = if (isDark) Color(0xFF2E2E32) else Color(0xFFFFFFFF)
    val topSheenBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.10f else 0.55f),
            Color.Transparent
        )
    )

    Box(
        modifier = modifier
            .height(44.dp)
            .shadow(
                elevation = 16.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.18f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.60f else 0.24f)
            )
            .shadow(
                elevation = 5.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.10f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.14f)
            )
            .clip(CircleShape)
            .background(baseBg)
            .background(topSheenBrush)
            .islandContourGlow(
                shape = CircleShape,
                isDark = isDark,
                intensity = 1f
            )
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * Tactile icon button inside [FloatingGlassActionPill] with bouncy press scale & soft highlight.
 */
@Composable
fun FloatingPillActionIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 38.dp
) {
    val isDark = LocalIsDarkTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.84f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pill_action_icon_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            !pressed -> Color.Transparent
            isDark -> Color.White.copy(alpha = 0.14f)
            else -> Color.Black.copy(alpha = 0.08f)
        },
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "pill_action_icon_bg"
    )

    Box(
        modifier = Modifier
            .size(size)
            .elasticDragStretch(maxOffsetDp = 4.dp, maxStretch = 0.08f)
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * ColorOS 17 Crisp White-Surface / Black-Text Floating Pill Action Button (e.g. 保存, 清空).
 */
@Composable
fun FloatingGlassTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color? = null,
    containerColor: Color? = null,
    height: Dp = 40.dp,
    leadingIcon: ImageVector? = null,
    useGrayRipple: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = 380f
        ),
        label = "white_pill_scale"
    )
    val isFloating = containerColor == null
    val floatElevation by androidx.compose.animation.core.animateDpAsState(
        targetValue = when {
            !isFloating -> if (pressed) 1.dp else 2.dp
            pressed -> 4.dp
            else -> 16.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "white_pill_elevation"
    )
    val contactElevation by androidx.compose.animation.core.animateDpAsState(
        targetValue = when {
            !isFloating -> 0.dp
            pressed -> 1.dp
            else -> 5.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "white_pill_contact"
    )
    val baseBg = containerColor ?: if (isDark) Color(0xFF2E2E32) else Color(0xFFFFFFFF)
    val pressedBg = when {
        isDark && useGrayRipple -> Color(0xFF48484D)
        useGrayRipple -> Color(0xFFD9D9DF)
        else -> baseBg
    }
    val bgColor by animateColorAsState(
        targetValue = if (pressed) pressedBg else baseBg,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "white_pill_bg"
    )
    val topSheenBrush = if (isFloating) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (isDark) 0.10f else 0.55f),
                Color.Transparent
            )
        )
    } else {
        SolidColor(Color.Transparent)
    }
    val resolvedTextColor = textColor ?: if (isDark) Color(0xFFF5F5F7) else Color(0xFF111111)

    Box(
        modifier = modifier
            .elasticDragStretch(maxOffsetDp = 5.dp, maxStretch = 0.06f)
            .scale(scale)
            .height(height)
            .shadow(
                elevation = floatElevation,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.16f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.22f)
            )
            .then(
                if (isFloating) {
                    Modifier.shadow(
                        elevation = contactElevation,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.30f else 0.09f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.30f else 0.12f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(CircleShape)
            .background(bgColor)
            .background(topSheenBrush)
            .then(
                if (isFloating) {
                    Modifier.islandContourGlow(
                        shape = CircleShape,
                        isDark = isDark,
                        intensity = if (pressed) 0.65f else 1f
                    )
                } else {
                    Modifier.luminousContourGlow(
                        shape = CircleShape,
                        isDark = isDark,
                        intensity = if (pressed) 0.55f else 0.9f,
                        strokeWidth = 1.1.dp
                    )
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = if (useGrayRipple) {
                    ripple(
                        bounded = true,
                        color = if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFF6E6E73).copy(alpha = 0.30f)
                    )
                } else {
                    null
                },
                onClick = onClick
            )
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = resolvedTextColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                color = resolvedTextColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * ColorOS 17 Soft Neutral Search Capsule.
 */
@Composable
fun LiquidGlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val bgColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF)

    val searchInteraction = remember { MutableInteractionSource() }
    val searchFocused by searchInteraction.collectIsFocusedAsState()
    val searchScale by animateFloatAsState(
        targetValue = if (searchFocused) 1.018f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "search_focus_scale"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .elasticDragStretch(maxOffsetDp = 4.dp, maxStretch = 0.03f)
            .scale(searchScale)
            .shadow(
                elevation = if (searchFocused) 10.dp else 4.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.08f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.11f)
            )
            .clip(CircleShape)
            .background(bgColor)
            .islandContourGlow(
                shape = CircleShape,
                isDark = isDark,
                intensity = if (searchFocused) 1.0f else 0.85f
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    interactionSource = searchInteraction,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "清除",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * ColorOS 17 Minimalist Monochrome Filter Chip:
 * Selected: Solid Charcoal Black (#111111) with pure white text (inverted in dark mode).
 * Unselected: Pure White (#FFFFFF) with neutral dark gray text.
 * Elastic feedback: subtle shrink (0.91f) on press, bouncy rebound on release.
 */
@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.955f
            selected -> 1.02f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = 380f
        ),
        label = "chip_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            selected && isDark -> Color(0xFFF5F5F7)
            selected -> Color(0xFF111111)
            pressed && isDark -> Color(0xFF2E2E32)
            pressed -> Color(0xFFEBEBF0)
            isDark -> Color(0xFF1C1C1E)
            else -> Color.White
        },
        label = "chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = when {
            selected && isDark -> Color(0xFF111111)
            selected -> Color.White
            isDark -> Color(0xFFD1D1D6)
            else -> Color(0xFF3A3A3C)
        },
        label = "chip_text"
    )

    Box(
        modifier = modifier
            .elasticDragStretch(maxOffsetDp = 4.dp, maxStretch = 0.06f)
            .scale(scale)
            .shadow(
                elevation = if (pressed) 1.dp else if (selected) 4.dp else 2.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.06f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.08f)
            )
            .clip(CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 15.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * ColorOS 17 Signature Obsidian-Black Pill Primary Button (#111111 light / #FFFFFF dark)
 * with subtle top specular rim & fluid spring press feedback.
 */
@Composable
fun LiquidGlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    leadingIcon: ImageVector? = null
) {
    val isDark = LocalIsDarkTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = 380f
        ),
        label = "primary_btn_scale"
    )

    val targetBgColor = when {
        !enabled -> MaterialTheme.colorScheme.outline
        isDark -> Color(0xFFF5F5F7)
        else -> Color(0xFF111111)
    }
    val bgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "primary_btn_bg"
    )
    val fgColor = if (isDark && enabled) Color(0xFF111111) else Color.White

    Box(
        modifier = modifier
            .elasticDragStretch(enabled = enabled, maxOffsetDp = 5.dp, maxStretch = 0.05f)
            .scale(scale)
            .height(height)
            .shadow(
                elevation = when {
                    !enabled -> 0.dp
                    pressed -> 2.dp
                    else -> 8.dp
                },
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.18f),
                spotColor = Color.Black.copy(alpha = 0.20f)
            )
            .clip(CircleShape)
            .background(bgColor)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = fgColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }
    }
}

/**
 * ColorOS 17 Collapsing Header Title Bar (折叠大标题顶栏):
 * Pure transparent floating row placed inside [ProgressiveBlurTopContainer].
 * - At rest (scrollFraction = 0f): clean Large Title (26.sp).
 * - While scrolling (scrollFraction -> 1f): smoothly collapses to 20.sp and fades subtitle.
 * Note: The seamless progressive blur behind this bar is rendered by [ProgressiveBlurTopContainer]
 * with zero bottom divider or white hairline.
 */
@Composable
fun CollapsingBlurTopBar(
    title: String,
    scrollFraction: Float,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    collapseOnScroll: Boolean = (onBack == null),
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    val progress = if (collapseOnScroll) scrollFraction.coerceIn(0f, 1f) else 0f
    val hasSubtitle = !subtitle.isNullOrBlank()
    val density = LocalDensity.current
    val titleScale = 1f - (1f - 20f / 26f) * progress
    val titleRestShiftPx = with(density) { (-9).dp.toPx() }
    val subtitleBaseOffsetPx = with(density) { 16.dp.toPx() }
    val subtitleFadeSlidePx = with(density) { 5.dp.toPx() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .stableStatusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            FloatingGlassIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .then(if (hasSubtitle) Modifier.height(48.dp) else Modifier),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = title,
                fontSize = if (collapseOnScroll) 26.sp else 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (collapseOnScroll) {
                    Modifier.graphicsLayer {
                        scaleX = titleScale
                        scaleY = titleScale
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        translationY = if (hasSubtitle) titleRestShiftPx * (1f - progress) else 0f
                    }
                } else {
                    Modifier
                }
            )
            if (hasSubtitle) {
                Text(
                    text = subtitle!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer {
                        alpha = (1f - progress * 1.6f).coerceIn(0f, 1f)
                        translationY = subtitleBaseOffsetPx + subtitleFadeSlidePx * progress
                    }
                )
            }
        }

        if (actions != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = actions
            )
        }
    }
}

/**
 * ColorOS 17 Progressive Top Blur Container (真实内容渐进高斯模糊顶栏容器):
 * - On Android 12+ (API 31+) with hardware acceleration: records scrolling content via
 *   [rememberGraphicsLayer], renders two feathered [BlurEffect] bands (mid 9.dp + strong 22.dp)
 *   masked with vertical DstIn gradients, and tops with a soft atmospheric mist veil.
 * - On API 26–30 or software canvas fallback: renders the seamless atmospheric mist veil only.
 * - Never draws a hard bottom edge or white hairline.
 */
@Composable
fun ProgressiveBlurTopContainer(
    blurStrength: Float,
    modifier: Modifier = Modifier,
    scrollSignal: () -> Any = { Unit },
    tintColor: Color? = null,
    topBar: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val canvasColor = tintColor ?: if (isDark) Color(0xFF000000) else Color(0xFFF0F0F3)
    val view = LocalView.current
    val density = LocalDensity.current
    val canUseRealBlurApi = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && view.isHardwareAccelerated

    val smoothStrength by animateFloatAsState(
        targetValue = blurStrength.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "progressive_blur_strength"
    )

    var topBarHeightPx by remember { mutableIntStateOf(0) }
    val contentLayer = rememberGraphicsLayer()
    val midBlurLayer = rememberGraphicsLayer()
    val strongBlurLayer = rememberGraphicsLayer()

    val headerDp = with(density) { topBarHeightPx.toDp() }
    val midZoneHeightDp = headerDp + 64.dp
    val strongZoneHeightDp = headerDp + 44.dp

    Box(modifier = modifier.fillMaxSize()) {
        // Scrollable content layer (recorded only on API 31+ hardware-accelerated canvas)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (canUseRealBlurApi) {
                        Modifier.drawWithContent {
                            if (drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                                scrollSignal()
                                contentLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(contentLayer)
                            } else {
                                drawContent()
                            }
                        }
                    } else {
                        Modifier
                    }
                ),
            content = content
        )

        // Real progressive blur overlays using CompositingStrategy.Offscreen + DstIn fade.
        // Recording full contentLayer height (+ bleed) guarantees BlurEffect never hits a clip edge inside the visible mask,
        // and fading strictly to Color.Transparent at 0.86f / 0.80f mathematically eliminates any bottom horizontal seam.
        if (canUseRealBlurApi && smoothStrength > 0.005f && topBarHeightPx > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(midZoneHeightDp)
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        scrollSignal()
                        val s = smoothStrength
                        if (!drawContext.canvas.nativeCanvas.isHardwareAccelerated ||
                            contentLayer.size.width <= 0 || contentLayer.size.height <= 0
                        ) {
                            return@drawWithContent
                        }
                        val midRadius = (10f * s).dp.toPx()
                        if (midRadius > 0.5f) {
                            midBlurLayer.renderEffect = BlurEffect(
                                renderEffect = null,
                                radiusX = midRadius,
                                radiusY = midRadius,
                                edgeTreatment = TileMode.Clamp
                            )
                            midBlurLayer.record(
                                size = IntSize(
                                    size.width.toInt().coerceAtLeast(1),
                                    contentLayer.size.height.coerceAtLeast(1)
                                )
                            ) {
                                drawRect(color = canvasColor, size = Size(size.width, contentLayer.size.height.toFloat()))
                                drawLayer(contentLayer)
                            }
                            drawLayer(midBlurLayer)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.00f to Color.White.copy(alpha = s),
                                        0.40f to Color.White.copy(alpha = 0.90f * s),
                                        0.58f to Color.White.copy(alpha = 0.56f * s),
                                        0.72f to Color.White.copy(alpha = 0.24f * s),
                                        0.82f to Color.White.copy(alpha = 0.06f * s),
                                        0.88f to Color.Transparent,
                                        1.00f to Color.Transparent
                                    ),
                                    startY = 0f,
                                    endY = size.height
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(strongZoneHeightDp)
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        scrollSignal()
                        val s = smoothStrength
                        if (!drawContext.canvas.nativeCanvas.isHardwareAccelerated ||
                            contentLayer.size.width <= 0 || contentLayer.size.height <= 0
                        ) {
                            return@drawWithContent
                        }
                        val strongRadius = (22f * s).dp.toPx()
                        if (strongRadius > 0.5f) {
                            strongBlurLayer.renderEffect = BlurEffect(
                                renderEffect = null,
                                radiusX = strongRadius,
                                radiusY = strongRadius,
                                edgeTreatment = TileMode.Clamp
                            )
                            strongBlurLayer.record(
                                size = IntSize(
                                    size.width.toInt().coerceAtLeast(1),
                                    contentLayer.size.height.coerceAtLeast(1)
                                )
                            ) {
                                drawRect(color = canvasColor, size = Size(size.width, contentLayer.size.height.toFloat()))
                                drawLayer(contentLayer)
                            }
                            drawLayer(strongBlurLayer)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.00f to Color.White.copy(alpha = s),
                                        0.34f to Color.White.copy(alpha = 0.92f * s),
                                        0.52f to Color.White.copy(alpha = 0.52f * s),
                                        0.68f to Color.White.copy(alpha = 0.18f * s),
                                        0.78f to Color.White.copy(alpha = 0.04f * s),
                                        0.84f to Color.Transparent,
                                        1.00f to Color.Transparent
                                    ),
                                    startY = 0f,
                                    endY = size.height
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    }
            )
        }

        // Seamless atmospheric mist veil sitting under topBar controls (also works as API 26–30 / software fallback)
        Canvas(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(midZoneHeightDp)
        ) {
            scrollSignal()
            val s = smoothStrength
            if (s <= 0.005f || topBarHeightPx <= 0 || size.width < 1f || size.height < 1f) {
                return@Canvas
            }
            val canRealBlur = canUseRealBlurApi && drawContext.canvas.nativeCanvas.isHardwareAccelerated
            drawTopMistVeil(
                canvasColor = canvasColor,
                zoneHeightPx = size.height,
                strength = s,
                alphaBoost = if (canRealBlur) 1f else 1.18f
            )
        }

        // Floating top bar controls isolated on their own compositing layer so blur buffers
        // underneath never bleed or flash tinted colors through opaque buttons during scroll.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .onSizeChanged { topBarHeightPx = it.height },
            content = topBar
        )
    }
}

private fun DrawScope.drawTopMistVeil(
    canvasColor: Color,
    zoneHeightPx: Float,
    strength: Float,
    alphaBoost: Float = 1f
) {
    if (zoneHeightPx <= 1f || strength <= 0.005f) return
    val s = strength.coerceIn(0f, 1f)
    fun stopAlpha(base: Float): Float = (base * s * alphaBoost).coerceIn(0f, 0.96f)
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to canvasColor.copy(alpha = stopAlpha(0.74f)),
                0.28f to canvasColor.copy(alpha = stopAlpha(0.58f)),
                0.50f to canvasColor.copy(alpha = stopAlpha(0.32f)),
                0.68f to canvasColor.copy(alpha = stopAlpha(0.12f)),
                0.80f to canvasColor.copy(alpha = stopAlpha(0.03f)),
                0.88f to Color.Transparent,
                1.00f to Color.Transparent
            ),
            startY = 0f,
            endY = zoneHeightPx
        ),
        topLeft = Offset.Zero,
        size = Size(size.width, zoneHeightPx)
    )
}

/**
 * ColorOS 17 Luminous Floating Capsule Toast (凝光浮岛胶囊提示):
 * Replaces the default rectangular Material 3 Snackbar with a centered frosted luminous pill
 * featuring a directional Contour Glow rim and accent indicator icon.
 */
@Composable
fun LuminousToastHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val bgColor = if (isDark) Color(0xFF28282C).copy(alpha = 0.96f) else Color.White.copy(alpha = 0.97f)
    val textColor = if (isDark) Color(0xFFF5F5F7) else Color(0xFF111111)

    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .shadow(
                        elevation = 14.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.12f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.12f)
                    )
                    .clip(CircleShape)
                    .background(bgColor)
                    .luminousContourGlow(
                        shape = CircleShape,
                        isDark = isDark,
                        intensity = 0.95f,
                        strokeWidth = 1.15.dp
                    )
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.koining.cardpocket.R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer {
                            scaleX = 1.45f
                            scaleY = 1.45f
                        }
                )
                Text(
                    text = data.visuals.message,
                    color = textColor,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * ColorOS 17 Floating Luminous Bottom Sheet Card (悬浮圆角凝光弹窗容器):
 * Unified with CardPocket's #F5F5F7 / #1C1C1E canvas so pure white option cards inside pop cleanly.
 */
@Composable
fun FloatingSheetContainer(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val sheetShape = RoundedCornerShape(30.dp)
    val sheetBg = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF0F0F3)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .shadow(
                elevation = 20.dp,
                shape = sheetShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.60f else 0.14f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.60f else 0.14f)
            )
            .clip(sheetShape)
            .background(sheetBg)
            .luminousContourGlow(
                shape = sheetShape,
                isDark = isDark,
                intensity = 0.85f,
                strokeWidth = 1.2.dp
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

/**
 * Unified borderless rounded dialog matching the neutral #F5F5F7 / #1C1C1E palette.
 */
@Composable
fun LuminousDialog(
    title: String,
    onDismissRequest: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean = true,
    isDestructiveConfirm: Boolean = false,
    dismissText: String = "取消",
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val dialogShape = RoundedCornerShape(28.dp)
    val bgColor = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF4F4F4)

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismissRequest) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 24.dp,
                    shape = dialogShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.14f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.14f)
                )
                .clip(dialogShape)
                .background(bgColor)
                .luminousContourGlow(
                    shape = dialogShape,
                    isDark = isDark,
                    intensity = 0.80f,
                    strokeWidth = 1.2.dp
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                content()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissText.isNotBlank()) {
                        LuminousPillButton(
                            text = dismissText,
                            textColor = MaterialTheme.colorScheme.onSurface,
                            onClick = onDismissRequest,
                            height = 46.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (isDestructiveConfirm) {
                        LuminousPillButton(
                            text = confirmText,
                            textColor = MaterialTheme.colorScheme.error,
                            isPrimaryBold = true,
                            onClick = onConfirm,
                            height = 46.dp,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        LiquidGlassPrimaryButton(
                            text = confirmText,
                            height = 46.dp,
                            onClick = onConfirm,
                            enabled = confirmEnabled,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pure neutral bottom-sheet confirmation card (no blue/color cast):
 * Centered bold title + concise description + two equal-width pure white pill buttons
 * with elastic shrink, drag stretch, and zero gray press tint.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LuminousConfirmBottomSheet(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    dismissText: String = "取消",
    isDestructive: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetShape = RoundedCornerShape(30.dp)
    val sheetBg = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF3F3F3)
    val titleColor = if (isDark) Color(0xFFF5F5F5) else Color(0xFF111111)
    val messageColor = if (isDark) Color(0xFFAEAEB2) else Color(0xFF666666)
    val confirmColor = if (isDestructive) Color(0xFFE53935) else titleColor

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = if (isDark) 0.56f else 0.34f),
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = sheetShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.12f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.14f)
                )
                .clip(sheetShape)
                .background(sheetBg)
                .luminousContourGlow(
                    shape = sheetShape,
                    isDark = isDark,
                    intensity = 0.72f,
                    strokeWidth = 1.1.dp
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    textAlign = TextAlign.Center
                )
                if (message.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = message,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = messageColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LuminousPillButton(
                        text = dismissText,
                        textColor = titleColor,
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f)
                    )
                    LuminousPillButton(
                        text = confirmText,
                        textColor = confirmColor,
                        isPrimaryBold = true,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Pure white pill button for dialogs, bottom sheets, and in-card actions:
 * Soft elevation, gentle 0.96f elastic shrink, smooth drag-stretch, and zero gray press tint.
 */
@Composable
fun LuminousPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color? = null,
    leadingIcon: ImageVector? = null,
    height: Dp = 48.dp,
    isPrimaryBold: Boolean = false,
    showSubtleBorder: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val resolvedTextColor = textColor ?: if (isDark) Color(0xFFF5F5F5) else Color(0xFF111111)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = 380f
        ),
        label = "luminous_pill_btn_scale"
    )
    val elevation by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (pressed) 1.5.dp else 5.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "luminous_pill_btn_elev"
    )
    val bgColor = if (isDark) Color(0xFF2E2E2E) else Color.White
    val borderColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)

    Box(
        modifier = modifier
            .elasticDragStretch(maxOffsetDp = 5.dp, maxStretch = 0.05f)
            .scale(scale)
            .height(height)
            .shadow(
                elevation = elevation,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.42f else 0.07f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.09f)
            )
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (LocalLuminousEffectEnabled.current) {
                    Modifier.islandContourGlow(
                        shape = CircleShape,
                        isDark = isDark,
                        intensity = if (pressed) 0.65f else if (showSubtleBorder) 1.0f else 0.90f
                    )
                } else if (showSubtleBorder) {
                    Modifier.border(width = 1.dp, color = borderColor, shape = CircleShape)
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = resolvedTextColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                color = resolvedTextColor,
                fontSize = 15.sp,
                fontWeight = if (isPrimaryBold) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

/**
 * Borderless soft-surface text input replacing native OutlinedTextField.
 */
@Composable
fun LuminousTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    onCard: Boolean = false,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null
) {
    LuminousTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = minLines,
        onCard = onCard,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        supportingText = supportingText
    )
}

@Composable
fun LuminousTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    minLines: Int = 1,
    onCard: Boolean = false,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    val fieldShape = RoundedCornerShape(16.dp)
    val fieldBg = when {
        onCard && isDark -> Color(0xFF2C2C2E)
        onCard -> Color(0xFFF5F5F7)
        isDark -> Color(0xFF1C1C1E)
        else -> Color.White
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        androidx.compose.material3.TextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            shape = fieldShape,
            colors = androidx.compose.material3.TextFieldDefaults.colors(
                focusedContainerColor = fieldBg,
                unfocusedContainerColor = fieldBg,
                disabledContainerColor = fieldBg,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                cursorColor = Color(0xFF0066FF),
                focusedLabelColor = Color(0xFF0066FF),
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(fieldShape)
                .let {
                    if (!onCard) {
                        it.luminousContourGlow(
                            shape = fieldShape,
                            isDark = isDark,
                            intensity = if (isDark) 0.65f else 0.8f,
                            strokeWidth = 1.dp
                        )
                    } else {
                        it
                    }
                }
        )
        if (supportingText != null) {
            Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                supportingText()
            }
        }
    }
}

/**
 * Unified subtle inset hairline divider across Settings, ItemDetail, and Dialog cards.
 */
@Composable
fun LuminousDivider(
    modifier: Modifier = Modifier,
    horizontalInset: Dp = 14.dp
) {
    androidx.compose.material3.HorizontalDivider(
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.24f),
        thickness = 0.8.dp,
        modifier = modifier.padding(horizontal = horizontalInset)
    )
}

/**
 * Custom sleek pill Switch (48x28dp) with uniform 22dp thumb, soft drop shadow,
 * fluid spring slide, and tactile press-stretch feedback matching CardPocket's
 * monochrome visual language.
 */
@Composable
fun LuminousSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val trackWidth = 48.dp
    val trackHeight = 28.dp
    val thumbSize = 22.dp
    val thumbStretch = if (enabled && pressed) 26.dp else thumbSize
    val thumbPadding = 3.dp

    val animatedThumbWidth by androidx.compose.animation.core.animateDpAsState(
        targetValue = thumbStretch,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "luminous_switch_thumb_w"
    )
    val targetOffset = if (checked) {
        trackWidth - thumbPadding - thumbStretch
    } else {
        thumbPadding
    }
    val animatedOffset by androidx.compose.animation.core.animateDpAsState(
        targetValue = targetOffset,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "luminous_switch_offset"
    )
    val safeThumbWidth = animatedThumbWidth.coerceIn(thumbSize, 26.dp)
    val safeOffset = animatedOffset.coerceIn(thumbPadding, trackWidth - thumbPadding - safeThumbWidth)

    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> Color(0xFF0066FF).copy(alpha = 0.35f)
            !enabled -> if (isDark) Color(0xFF2C2C2E) else Color(0xFFE9E9EE)
            checked -> Color(0xFF0066FF)
            else -> if (isDark) Color(0xFF3A3A3C) else Color(0xFFE2E2E7)
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "luminous_switch_track"
    )
    val thumbColor = when {
        !enabled -> if (isDark) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.85f)
        else -> Color.White
    }

    Box(
        modifier = modifier
            .size(width = trackWidth, height = trackHeight)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = safeOffset)
                .size(width = safeThumbWidth, height = thumbSize)
                .shadow(
                    elevation = if (enabled) 2.5.dp else 0.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.18f),
                    spotColor = Color.Black.copy(alpha = 0.22f)
                )
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

/**
 * Clickable date field styled identically to LuminousTextField with a frameless calendar icon.
 */
@Composable
fun LuminousDateField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "选择日期",
    onCard: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val fieldShape = RoundedCornerShape(16.dp)
    val fieldBg = when {
        onCard && isDark -> Color(0xFF2C2C2E)
        onCard -> Color(0xFFF5F5F7)
        isDark -> Color(0xFF1C1C1E)
        else -> Color.White
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(fieldShape)
            .background(fieldBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value.ifBlank { placeholder },
                style = MaterialTheme.typography.bodyLarge,
                color = if (value.isNotBlank()) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                }
            )
        }
        Icon(
            imageVector = androidx.compose.material.icons.Icons.Filled.CalendarToday,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Custom fluid-design calendar date picker dialog (pure offline, light/dark aware).
 */
@Composable
fun LuminousDatePickerDialog(
    title: String,
    initialDate: String,
    onDismissRequest: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val today = remember { java.time.LocalDate.now() }
    val parsedInitial = remember(initialDate) {
        runCatching {
            java.time.LocalDate.parse(initialDate.trim().replace('/', '-').replace('.', '-'))
        }.getOrNull() ?: today
    }
    var selectedDate by remember(parsedInitial) { mutableStateOf(parsedInitial) }
    var displayMonth by remember(parsedInitial) {
        mutableStateOf(java.time.YearMonth.from(parsedInitial))
    }

    val cardBg = if (isDark) Color(0xFF2C2C2E) else Color.White
    val weekLabels = remember { listOf("一", "二", "三", "四", "五", "六", "日") }
    val firstDayOfMonth = displayMonth.atDay(1)
    val startOffset = firstDayOfMonth.dayOfWeek.value - 1 // Monday = 0
    val daysInMonth = displayMonth.lengthOfMonth()
    val totalCells = startOffset + daysInMonth
    val rowCount = (totalCells + 6) / 7

    LuminousDialog(
        title = title,
        onDismissRequest = onDismissRequest,
        confirmText = "确定",
        dismissText = "取消",
        onConfirm = {
            onDateSelected(selectedDate.toString())
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cardBg)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Month navigation header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { displayMonth = displayMonth.minusMonths(1) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.ChevronLeft,
                        contentDescription = "上个月",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${displayMonth.year}年${displayMonth.monthValue}月",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "今天",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                selectedDate = today
                                displayMonth = java.time.YearMonth.from(today)
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { displayMonth = displayMonth.plusMonths(1) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight,
                        contentDescription = "下个月",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Weekday header
            Row(modifier = Modifier.fillMaxWidth()) {
                weekLabels.forEach { w ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = w,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Calendar day grid
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in 0 until rowCount) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - startOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val cellDate = displayMonth.atDay(dayNum)
                                val isSelected = cellDate == selectedDate
                                val isToday = cellDate == today
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> Color(0xFF0066FF)
                                                    isToday -> Color(0xFF0066FF).copy(alpha = if (isDark) 0.20f else 0.10f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .clickable { selectedDate = cellDate },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$dayNum",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                                            color = when {
                                                isSelected -> Color.White
                                                isToday -> Color(0xFF0066FF)
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(36.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
