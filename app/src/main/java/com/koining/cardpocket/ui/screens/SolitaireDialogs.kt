package com.koining.cardpocket.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.koining.cardpocket.ui.components.stableStatusBarsPadding

internal val SolitaireDialogPaperSurface = Color(0xFFF5F2EB)
internal val SolitaireDialogInkDark = Color(0xFF1F2422)
internal val SolitaireDialogMutedInk = Color(0xFF57534E)
internal val SolitaireDialogChipSoft = Color(0xFFE7E0D3)

internal val LocalSolitaireReduceMotion = staticCompositionLocalOf { false }

/**
 * Unified pressable modifier for all Solitaire UI controls:
 * spring press-down scale (respecting [LocalSolitaireReduceMotion]), no default ripple clutter,
 * and tiered haptic feedback ([HapticFeedbackType.TextHandleMove] for regular taps,
 * [HapticFeedbackType.LongPress] for major/destructive confirmations).
 *
 * Place BEFORE visual styling modifiers (.shadow / .clip / .background / .border) so the entire
 * button surface scales uniformly.
 */
@Composable
internal fun Modifier.solitairePressable(
    enabled: Boolean = true,
    scaleDown: Float = 0.95f,
    hapticType: HapticFeedbackType? = HapticFeedbackType.TextHandleMove,
    onClick: () -> Unit
): Modifier {
    val haptic = LocalHapticFeedback.current
    val reduceMotion = LocalSolitaireReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduceMotion) scaleDown else 1f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.62f, stiffness = 500f),
        label = "solitaire_press_scale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null
        ) {
            if (hapticType != null) {
                haptic.performHapticFeedback(hapticType)
            }
            onClick()
        }
}

/**
 * Reusable dark confirmation dialog for destructive or risky Solitaire actions
 * (e.g. restarting a run or submitting on the final hand).
 */
@Composable
internal fun SolitaireAnimatedOverlay(
    visible: Boolean,
    zIndex: Float = 115f,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalSolitaireReduceMotion.current
    AnimatedVisibility(
        visible = visible,
        enter = if (reduceMotion) fadeIn(tween(80)) else fadeIn(tween(170)),
        exit = if (reduceMotion) fadeOut(tween(80)) else fadeOut(tween(140)),
        modifier = Modifier
            .fillMaxSize()
            .zIndex(zIndex)
    ) {
        content()
    }
}

@Composable
internal fun SolitaireConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val reduceMotion = LocalSolitaireReduceMotion.current
    val cardScale = remember { Animatable(if (reduceMotion) 1f else 0.94f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            cardScale.snapTo(1f)
        } else {
            cardScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 540f))
        }
    }
    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(135f)
            .background(Color.Black.copy(alpha = 0.66f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .stableStatusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .heightIn(max = 520.dp)
                .graphicsLayer {
                    scaleX = cardScale.value
                    scaleY = cardScale.value
                }
                .shadow(
                    elevation = 14.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.28f),
                    spotColor = Color.Black.copy(alpha = 0.34f)
                )
                .clip(shape)
                .background(Color(0xFF171A21))
                .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f),
                    lineHeight = 19.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .solitairePressable(
                                scaleDown = 0.95f,
                                hapticType = HapticFeedbackType.TextHandleMove,
                                onClick = onDismiss
                            )
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "取消",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .solitairePressable(
                                scaleDown = 0.95f,
                                hapticType = if (destructive) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
                                onClick = onConfirm
                            )
                            .clip(CircleShape)
                            .background(if (destructive) Color(0xFFDC2626) else SolitaireGlowYellow)
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = confirmText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = if (destructive) Color.White else SolitaireDialogInkDark
                        )
                    }
                }
            }
        }
    }
}
