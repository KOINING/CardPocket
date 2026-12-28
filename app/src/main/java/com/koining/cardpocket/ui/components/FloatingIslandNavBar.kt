package com.koining.cardpocket.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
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
 * ColorOS 17 Floating Island Navigation Bar (纯居中 4 标签浮岛胶囊 + 凝光液态玻璃):
 * - Centered frosted liquid-glass capsule without competing side buttons.
 * - Fluid sliding liquid pill indicator supporting both tap and horizontal finger drag.
 */
@Composable
fun FloatingIslandNavBar(
    selectedTab: MainTab,
    hasAuditWarning: Boolean,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val tabs = MainTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val density = LocalDensity.current

    val scrimColors = listOf(
        Color.Transparent,
        MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
        MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
    )

    val glassSurfaceBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF28282B).copy(alpha = 0.92f),
                Color(0xFF1C1C1E).copy(alpha = 0.94f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF).copy(alpha = 0.94f),
                Color(0xFFF8F8FA).copy(alpha = 0.90f)
            )
        )
    }

    val activePillBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.11f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF111111).copy(alpha = 0.08f),
                Color(0xFF111111).copy(alpha = 0.05f)
            )
        )
    }

    val ambientShadow = if (isDark) {
        Color.Black.copy(alpha = 0.65f)
    } else {
        Color.Black.copy(alpha = 0.11f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(scrimColors))
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.58f else 0.18f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.24f)
                )
                .shadow(
                    elevation = 5.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.10f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.14f)
                )
                .clip(CircleShape)
                .background(
                    if (isDark) {
                        Brush.verticalGradient(listOf(Color(0xFF323236), Color(0xFF242428)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFFFAFAFC), Color(0xFFF3F3F6)))
                    }
                )
                .islandContourGlow(
                    shape = CircleShape,
                    isDark = isDark,
                    intensity = 1f
                )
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
                    label = "liquid_pill_offset"
                )

                val pillScaleX by animateFloatAsState(
                    targetValue = if (isDragging) 1.13f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "pill_stretch_x"
                )
                val pillScaleY by animateFloatAsState(
                    targetValue = if (isDragging) 0.91f else 1f,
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

                Box(
                    modifier = Modifier
                        .offset(x = animatedOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = pillScaleX
                            scaleY = pillScaleY
                        }
                        .clip(CircleShape)
                        .background(activePillBrush)
                )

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
                            targetValue = if (isDark) {
                                Color(0xFFF5F5F7)
                            } else {
                                Color(0xFF111111)
                            },
                            label = "tab_content_color"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.08f else 0.96f,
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
                                                .background(Color(0xFFE53935))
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
    }
}

/**
 * ColorOS 17 Standalone Floating Luminous Glass '+' Island Button (白底黑字高光玻璃圆岛).
 */
@Composable
fun FloatingAddIslandButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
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
    val floatElevation by animateDpAsState(
        targetValue = if (addPressed) 6.dp else 20.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "add_island_elevation"
    )
    val contactElevation by animateDpAsState(
        targetValue = if (addPressed) 1.dp else 5.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "add_island_contact_elevation"
    )

    val bgBrush = when {
        isDark && addPressed -> Brush.verticalGradient(
            colors = listOf(Color(0xFF28282E), Color(0xFF1A1A1E))
        )
        isDark -> Brush.verticalGradient(
            colors = listOf(Color(0xFF35353B), Color(0xFF1E1E22))
        )
        addPressed -> Brush.verticalGradient(
            colors = listOf(Color(0xFFEBEBF0), Color(0xFFE1E1E8))
        )
        else -> Brush.verticalGradient(
            colors = listOf(Color(0xFFFAFAFC), Color(0xFFF3F3F6))
        )
    }
    val topSheenBrush = Brush.radialGradient(
        colorStops = arrayOf(
            0.0f to Color.White.copy(alpha = if (isDark) 0.16f else 0.72f),
            0.65f to Color.White.copy(alpha = if (isDark) 0.04f else 0.22f),
            1.0f to Color.Transparent
        ),
        center = Offset(28f, 22f),
        radius = 120f
    )
    val iconTint = if (isDark) Color(0xFFF5F5F7) else Color(0xFF111111)
    val floatAmbient = Color.Black.copy(alpha = if (isDark) 0.70f else 0.18f)
    val floatSpot = Color.Black.copy(alpha = if (isDark) 0.78f else 0.26f)
    val contactShadow = Color.Black.copy(alpha = if (isDark) 0.65f else 0.12f)

    Box(
        modifier = modifier
            .size(56.dp)
            .elasticDragStretch(maxOffsetDp = 7.dp, maxStretch = 0.09f)
            .scale(addScale)
            .shadow(
                elevation = floatElevation,
                shape = CircleShape,
                ambientColor = floatAmbient,
                spotColor = floatSpot
            )
            .shadow(
                elevation = contactElevation,
                shape = CircleShape,
                ambientColor = contactShadow,
                spotColor = contactShadow
            )
            .clip(CircleShape)
            .background(bgBrush)
            .background(topSheenBrush)
            .islandContourGlow(
                shape = CircleShape,
                isDark = isDark,
                intensity = if (addPressed) 0.65f else 1f
            )
            .clickable(
                interactionSource = addInteraction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "新增卡片",
            tint = iconTint,
            modifier = Modifier.size(26.dp)
        )
    }
}
