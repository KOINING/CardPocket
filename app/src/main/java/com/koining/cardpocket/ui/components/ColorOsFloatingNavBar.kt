package com.koining.cardpocket.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    VAULT(
        label = "卡包",
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    ),
    TOTP(
        label = "动态码",
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer
    ),
    AUDIT(
        label = "体检",
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield
    ),
    SETTINGS(
        label = "设置",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}

/**
 * ColorOS 17 inspired Floating Island Navigation Bar (浮岛式导航 + 凝光液态玻璃):
 * - Frosted acrylic/liquid-glass translucent capsule with top-edge specular rim light.
 * - Fluid liquid pill indicator supporting both tap and horizontal finger drag with elastic stretch.
 * - Detached circular floating '+' action island with matching specular highlight & spring press feedback.
 */
@Composable
fun ColorOsFloatingNavBar(
    selectedTab: MainTab,
    hasAuditWarning: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val tabs = MainTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val density = LocalDensity.current

    // Soft bottom gradient scrim to make the floating glass island pop over scrolled cards
    val scrimColors = listOf(
        Color.Transparent,
        MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
        MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
    )

    // ColorOS 17 acrylic / liquid-glass surface gradient
    val glassSurfaceBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF28344B).copy(alpha = 0.86f),
                Color(0xFF151C2B).copy(alpha = 0.90f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF).copy(alpha = 0.88f),
                Color(0xFFF1F5FB).copy(alpha = 0.82f)
            )
        )
    }

    // Specular luminous border (stronger top-left highlight, softer bottom-right)
    val glassRimBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.16f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.98f),
                Color(0xFFCBD5E1).copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.75f)
            )
        )
    }

    // Inner liquid pill indicator gradient + highlight rim
    val activePillBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.34f),
                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.96f),
                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            )
        )
    }

    val activePillRim = if (isDark) {
        Color.White.copy(alpha = 0.22f)
    } else {
        Color.White.copy(alpha = 0.95f)
    }

    val ambientShadow = if (isDark) {
        Color.Black.copy(alpha = 0.65f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.18f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(scrimColors))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left/Main Floating Liquid Glass Island
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        ambientColor = ambientShadow,
                        spotColor = ambientShadow
                    )
                    .clip(CircleShape)
                    .background(glassSurfaceBrush)
                    .border(width = 1.1.dp, brush = glassRimBrush, shape = CircleShape)
                    .padding(5.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val tabWidth = maxWidth / tabs.size
                    val tabWidthPx = with(density) { tabWidth.toPx() }.coerceAtLeast(1f)
                    val maxOffsetPx = tabWidthPx * (tabs.size - 1)

                    var isDragging by remember { mutableStateOf(false) }
                    var dragOffsetPx by remember { mutableFloatStateOf(selectedIndex * tabWidthPx) }

                    val targetOffsetDp = if (isDragging) {
                        with(density) { dragOffsetPx.toDp() }
                    } else {
                        tabWidth * selectedIndex
                    }

                    val animatedOffset by animateDpAsState(
                        targetValue = targetOffsetDp,
                        animationSpec = if (isDragging) {
                            spring(stiffness = Spring.StiffnessHigh)
                        } else {
                            spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        },
                        label = "coloros17_liquid_pill_offset"
                    )

                    // Subtle liquid-glass stretch while finger is dragging across tabs
                    val pillScaleX by animateFloatAsState(
                        targetValue = if (isDragging) 1.09f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "pill_stretch_x"
                    )
                    val pillScaleY by animateFloatAsState(
                        targetValue = if (isDragging) 0.94f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "pill_stretch_y"
                    )

                    val hoveredIndex = if (isDragging) {
                        (dragOffsetPx / tabWidthPx).roundToInt().coerceIn(0, tabs.lastIndex)
                    } else {
                        selectedIndex
                    }

                    // Liquid Glass Sliding Pill Indicator
                    Box(
                        modifier = Modifier
                            .offset(x = animatedOffset)
                            .width(tabWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = pillScaleX
                                scaleY = pillScaleY
                            }
                            .shadow(
                                elevation = if (isDark) 4.dp else 6.dp,
                                shape = CircleShape,
                                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            )
                            .clip(CircleShape)
                            .background(activePillBrush)
                            .border(width = 0.9.dp, color = activePillRim, shape = CircleShape)
                    )

                    // Interactive Tab Row with fluid horizontal drag support
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(tabs.size, tabWidthPx, selectedIndex) {
                                detectHorizontalDragGestures(
                                    onDragStart = { startOffset ->
                                        isDragging = true
                                        dragOffsetPx = (startOffset.x - tabWidthPx / 2f)
                                            .coerceIn(0f, maxOffsetPx)
                                    },
                                    onDragEnd = {
                                        val finalIndex = (dragOffsetPx / tabWidthPx)
                                            .roundToInt()
                                            .coerceIn(0, tabs.lastIndex)
                                        isDragging = false
                                        onSelectTab(tabs[finalIndex])
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                    },
                                    onHorizontalDrag = { _, dragAmount ->
                                        dragOffsetPx = (dragOffsetPx + dragAmount)
                                            .coerceIn(0f, maxOffsetPx)
                                    }
                                )
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            val isSelected = index == hoveredIndex
                            val contentColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                                },
                                label = "tab_content_color"
                            )
                            val iconScale by animateFloatAsState(
                                targetValue = if (isSelected) 1.1f else 0.95f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "tab_icon_scale"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(28.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { onSelectTab(tab) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            tint = contentColor,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .scale(iconScale)
                                        )
                                        if (tab == MainTab.AUDIT && hasAuditWarning) {
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = 3.dp, y = (-2).dp)
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFEF4444))
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = tab.label,
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = contentColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Detached Circular Floating Action Island (ColorOS 17 Luminous Glass Style)
            val addInteraction = remember { MutableInteractionSource() }
            val addPressed by addInteraction.collectIsPressedAsState()
            val addScale by animateFloatAsState(
                targetValue = if (addPressed) 0.90f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "add_island_scale"
            )

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .scale(addScale)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.82f)
                            )
                        )
                    )
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.65f),
                                Color.White.copy(alpha = 0.14f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = addInteraction,
                        indication = null,
                        onClick = onAddClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "新增卡片",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
