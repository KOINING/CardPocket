package com.koining.cardpocket.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp

/**
 * ColorOS 17 Clean Neutral Canvas:
 * Crisp porcelain off-white (#F5F5F7) in light mode and pure OLED black (#000000) in dark mode,
 * keeping content cards razor-sharp and readable without colored background wash.
 */
@Composable
fun ColorOs17AmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        content = content
    )
}

/**
 * ColorOS 17 Solid High-Legibility Content Card:
 * Pure #FFFFFF surface (#1C1C1E dark) with ultra-subtle neutral hairline & soft elevation,
 * plus fluid spring press-scale feedback.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tintColor: Color? = null,
    elevation: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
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

    val borderColor = when {
        tintColor != null -> tintColor.copy(alpha = if (isDark) 0.28f else 0.16f)
        isDark -> Color.White.copy(alpha = 0.07f)
        else -> Color(0xFF000000).copy(alpha = 0.04f)
    }

    val shadowColor = if (isDark) {
        Color.Black.copy(alpha = 0.45f)
    } else {
        Color.Black.copy(alpha = 0.06f)
    }

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(bgColor)
            .border(width = 0.8.dp, color = borderColor, shape = shape)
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
        content = content
    )
}

/**
 * ColorOS 17 Floating Luminous Glass Circular Icon Button (e.g. Back, Lock).
 * Uses translucent frosted white + specular rim highlight + crisp #111111 icon.
 */
@Composable
fun FloatingGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 42.dp
) {
    val isDark = isSystemInDarkTheme()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "floating_icon_scale"
    )

    val fillBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF2C2C2E).copy(alpha = 0.92f), Color(0xFF1C1C1E).copy(alpha = 0.92f)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.96f), Color(0xFFF7F7F9).copy(alpha = 0.92f)))
    }
    val rimBrush = if (isDark) {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.05f)))
    } else {
        Brush.linearGradient(listOf(Color.White, Color(0xFFDCDCE0).copy(alpha = 0.65f)))
    }

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.5f else 0.09f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.5f else 0.09f)
            )
            .clip(CircleShape)
            .background(fillBrush)
            .border(width = 1.dp, brush = rimBrush, shape = CircleShape)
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
            .statusBarsPadding()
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
    val isDark = isSystemInDarkTheme()
    val fillBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF2C2C2E).copy(alpha = 0.92f), Color(0xFF1C1C1E).copy(alpha = 0.92f)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.96f), Color(0xFFF7F7F9).copy(alpha = 0.92f)))
    }
    val rimBrush = if (isDark) {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.05f)))
    } else {
        Brush.linearGradient(listOf(Color.White, Color(0xFFDCDCE0).copy(alpha = 0.65f)))
    }

    Box(
        modifier = modifier
            .height(42.dp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.5f else 0.09f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.5f else 0.09f)
            )
            .clip(CircleShape)
            .background(fillBrush)
            .border(width = 1.dp, brush = rimBrush, shape = CircleShape)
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
 * ColorOS 17 Crisp White-Surface / Black-Text Floating Pill Action Button (e.g. 保存, 清空).
 */
@Composable
fun FloatingGlassTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color? = null,
    leadingIcon: ImageVector? = null
) {
    val isDark = isSystemInDarkTheme()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "white_pill_scale"
    )
    val bgColor = if (isDark) Color(0xFF2C2C2E) else Color.White
    val resolvedTextColor = textColor ?: if (isDark) Color(0xFFF5F5F7) else Color(0xFF111111)
    val borderColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFE5E5EA)

    Box(
        modifier = modifier
            .scale(scale)
            .height(40.dp)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.08f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.08f)
            )
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 0.9.dp, color = borderColor, shape = CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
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
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF)
    val borderColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 0.8.dp, color = borderColor, shape = CircleShape)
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
 */
@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "chip_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            selected && isDark -> Color(0xFFF5F5F7)
            selected -> Color(0xFF111111)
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

    val borderColor = if (selected) {
        Color.Transparent
    } else if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.Black.copy(alpha = 0.05f)
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 0.8.dp, color = borderColor, shape = CircleShape)
            .clickable(onClick = onClick)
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
    leadingIcon: ImageVector? = null
) {
    val isDark = isSystemInDarkTheme()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "primary_btn_scale"
    )

    val bgColor = when {
        !enabled -> MaterialTheme.colorScheme.outline
        isDark -> Color(0xFFF5F5F7)
        else -> Color(0xFF111111)
    }
    val fgColor = if (isDark && enabled) Color(0xFF111111) else Color.White

    Box(
        modifier = modifier
            .scale(scale)
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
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
 * ColorOS 17 Textured Visual Effects (质感视效 · 视觉模糊 + 折叠大标题 + 流光轮廓 Contour Glow):
 * - At rest (scrollFraction = 0f): clean Large Title (26.sp) blending seamlessly into the canvas.
 * - While scrolling (scrollFraction -> 1f): smoothly collapses to 20.sp, fades in a vertical
 *   progressive blur / frosted luminous veil (with real RenderEffect blur on Android 12+),
 *   and reveals a subtle Contour Glow specular bottom edge.
 */
@Composable
fun CollapsingBlurTopBar(
    title: String,
    scrollFraction: Float,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    val isDark = isSystemInDarkTheme()
    val clamped = scrollFraction.coerceIn(0f, 1f)
    val smoothProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "collapsing_blur_progress"
    )

    val titleSizeSp = (26f - 6f * smoothProgress).sp
    val verticalPad = lerp(14.dp, 8.dp, smoothProgress)
    val baseBg = if (isDark) Color(0xFF0A0A0C) else Color(0xFFF5F5F7)
    val glowColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.92f)
    val dividerTint = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

    Box(modifier = modifier.fillMaxWidth()) {
        // Progressive Blur & Luminous Frosted Veil Layer
        if (smoothProgress > 0.01f) {
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(
                    radius = (16f * smoothProgress).dp,
                    edgeTreatment = BlurredEdgeTreatment.Unbounded
                )
            } else {
                Modifier
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .alpha(smoothProgress)
                    .then(blurModifier)
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to baseBg.copy(alpha = 0.96f),
                                0.72f to baseBg.copy(alpha = 0.86f),
                                0.92f to baseBg.copy(alpha = 0.56f),
                                1.0f to Color.Transparent
                            )
                        )
                    )
            )
            // Subtle Contour Glow (流光轮廓) hairline along bottom edge of scrolled header
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .alpha(smoothProgress * 0.85f)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                dividerTint,
                                glowColor,
                                dividerTint,
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = verticalPad),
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
                    fontSize = titleSizeSp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank() && smoothProgress < 0.85f) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.alpha((1f - smoothProgress * 1.4f).coerceIn(0f, 1f))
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
}

/**
 * ColorOS 17 Luminous Floating Capsule Toast (凝光浮岛胶囊提示):
 * Replaces the default rectangular Material 3 Snackbar with a centered frosted luminous pill
 * featuring a subtle Contour Glow specular border and accent indicator icon.
 */
@Composable
fun ColorOs17LuminousToastHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val fillBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(Color(0xFF2C2C30).copy(alpha = 0.94f), Color(0xFF1E1E22).copy(alpha = 0.94f))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.97f), Color(0xFFF6F6F9).copy(alpha = 0.94f))
        )
    }
    val contourBrush = if (isDark) {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.06f))
        )
    } else {
        Brush.linearGradient(
            listOf(Color.White, Color(0xFFD5D5DC).copy(alpha = 0.72f))
        )
    }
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
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.14f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.14f)
                    )
                    .clip(CircleShape)
                    .background(fillBrush)
                    .border(width = 1.dp, brush = contourBrush, shape = CircleShape)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF0066FF),
                    modifier = Modifier.size(18.dp)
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
 * Detaches slightly from the screen edges with generous 30.dp corners, Contour Glow rim,
 * and a centered minimalist drag pill.
 */
@Composable
fun ColorOs17FloatingSheetContainer(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val sheetShape = RoundedCornerShape(30.dp)
    val fillBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(Color(0xFF222226).copy(alpha = 0.96f), Color(0xFF161619).copy(alpha = 0.98f))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.98f), Color(0xFFF8F8FA).copy(alpha = 0.96f))
        )
    }
    val contourBrush = if (isDark) {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.04f))
        )
    } else {
        Brush.linearGradient(
            listOf(Color.White, Color(0xFFDCDCE2).copy(alpha = 0.65f))
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .shadow(
                elevation = 22.dp,
                shape = sheetShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.14f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.14f)
            )
            .clip(sheetShape)
            .background(fillBrush)
            .border(width = 1.dp, brush = contourBrush, shape = sheetShape)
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

