package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.ui.components.luminousContourGlow

@Composable
internal fun ClockColon(
    color: Color,
    size: Dp,
    width: Dp
) {
    Column(
        modifier = Modifier.width(width),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(size * 1.4f)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
internal fun FlipDigitCard(
    value: String,
    width: Dp,
    height: Dp,
    fontSize: TextUnit,
    topColor: Color,
    bottomColor: Color,
    digitColor: Color,
    creaseColor: Color,
    isDark: Boolean = false
) {
    var previousValue by remember { mutableStateOf(value) }
    var activeFlipValue by remember { mutableStateOf(value) }
    val flipProgress = remember { Animatable(1f) } // 0f -> 1f

    LaunchedEffect(value) {
        if (value != activeFlipValue) {
            previousValue = activeFlipValue
            activeFlipValue = value
            flipProgress.snapTo(0f)
            flipProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
            previousValue = value
        }
    }

    val progress = flipProgress.value
    val isFlipping = progress < 0.999f
    val cornerRadius = (height * 0.14f).coerceIn(12.dp, 26.dp)
    val shape = RoundedCornerShape(cornerRadius)
    val density = LocalDensity.current.density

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
        modifier = Modifier
            .size(width = width, height = height)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = outerShadowColor,
                spotColor = outerShadowColor
            )
            .shadow(
                elevation = 3.dp,
                shape = shape,
                ambientColor = contactShadowColor,
                spotColor = contactShadowColor
            )
            .clip(shape)
            .luminousContourGlow(
                shape = shape,
                isDark = isDark,
                intensity = if (isDark) 0.72f else 0.85f,
                strokeWidth = 1.dp
            )
    ) {
        // Static base: top half shows NEW value, bottom half shows OLD value during flip
        HalfDigitPanel(
            text = activeFlipValue,
            fontSize = fontSize,
            isTop = true,
            bgColor = topColor,
            digitColor = digitColor,
            height = height,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        HalfDigitPanel(
            text = if (isFlipping && progress < 0.5f) previousValue else activeFlipValue,
            fontSize = fontSize,
            isTop = false,
            bgColor = bottomColor,
            digitColor = digitColor,
            height = height,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Animated upper flap folding down (0f -> 0.5f) with progressive angle-based shadow
        if (isFlipping && progress < 0.5f) {
            val foldFraction = (progress / 0.5f).coerceIn(0f, 1f)
            val angle = -foldFraction * 90f
            HalfDigitPanel(
                text = previousValue,
                fontSize = fontSize,
                isTop = true,
                bgColor = topColor,
                digitColor = digitColor,
                height = height,
                shadowAlpha = foldFraction * 0.18f,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        rotationX = angle
                        cameraDistance = 16f * density
                    }
            )
        }

        // Animated lower flap unfolding down (0.5f -> 1f) with receding angle-based shadow
        if (isFlipping && progress >= 0.5f) {
            val unfoldFraction = ((progress - 0.5f) / 0.5f).coerceIn(0f, 1f)
            val angle = (1f - unfoldFraction) * 90f
            HalfDigitPanel(
                text = activeFlipValue,
                fontSize = fontSize,
                isTop = false,
                bgColor = bottomColor,
                digitColor = digitColor,
                height = height,
                shadowAlpha = (1f - unfoldFraction) * 0.16f,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        rotationX = angle
                        cameraDistance = 16f * density
                    }
            )
        }

        // Center split-flap hinge crease + subtle side hinge notches
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.4.dp)
                .align(Alignment.Center)
                .background(creaseColor)
        )
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 10.dp)
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(creaseColor)
        )
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 10.dp)
                .align(Alignment.CenterEnd)
                .clip(RoundedCornerShape(topStart = 2.dp, bottomStart = 2.dp))
                .background(creaseColor)
        )
    }
}

@Composable
private fun HalfDigitPanel(
    text: String,
    fontSize: TextUnit,
    isTop: Boolean,
    bgColor: Color,
    digitColor: Color,
    height: Dp,
    shadowAlpha: Float = 0f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height / 2)
            .clipToBounds()
            .background(bgColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(
                    align = if (isTop) Alignment.Top else Alignment.Bottom,
                    unbounded = true
                )
                .height(height),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = fontSize,
                lineHeight = fontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(
                        includeFontPadding = false
                    )
                ),
                color = digitColor,
                maxLines = 1,
                softWrap = false
            )
        }
        if (shadowAlpha > 0.005f) {
            val shadowBrush = if (isTop) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = shadowAlpha * 0.25f),
                        Color.Black.copy(alpha = shadowAlpha)
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = shadowAlpha),
                        Color.Black.copy(alpha = shadowAlpha * 0.20f)
                    )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(shadowBrush)
            )
        }
    }
}
