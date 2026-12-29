package com.koining.cardpocket.ui.screens

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassPrimaryButton
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousConfirmBottomSheet
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

private enum class ToyMode(val label: String) {
    WOODEN_FISH("电子木鱼"),
    DICE("掷骰子"),
    COIN("抛硬币")
}

internal data class FloatingPop(
    val id: Long,
    val text: String,
    val xOffset: Float
)

internal const val TOY_PREFS = "cardpocket_toy_prefs"
internal const val KEY_FISH_COUNT = "wooden_fish_count"

@Composable
fun StressToyScreen(
    onBack: () -> Unit,
    aiConfig: com.koining.cardpocket.data.AiConfig = com.koining.cardpocket.data.AiConfig()
) {
    val isDark = LocalIsDarkTheme.current
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }
    var mode by remember { mutableStateOf(ToyMode.WOODEN_FISH) }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = "解压玩具",
                    scrollFraction = scrollFraction,
                    onBack = onBack
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .statusBarsPadding()
                        .height(62.dp)
                )

                // Instant segmented mode switcher (no gray ripple)
                val trackBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE6E6EC)
                val activeBg = if (isDark) Color(0xFF48484A) else Color.White
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(trackBg)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    ToyMode.entries.forEach { option ->
                        val selected = mode == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) activeBg else Color.Transparent)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { mode = option }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                when (mode) {
                    ToyMode.WOODEN_FISH -> WoodenFishSection(isDark = isDark, aiConfig = aiConfig)
                    ToyMode.DICE -> DiceRollerSection(isDark = isDark)
                    ToyMode.COIN -> CoinFlipSection(isDark = isDark)
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}


private data class Vec3(val x: Float, val y: Float, val z: Float)

private fun Vec3.rotateX(a: Float): Vec3 {
    val c = kotlin.math.cos(a)
    val s = kotlin.math.sin(a)
    return Vec3(x, y * c - z * s, y * s + z * c)
}

private fun Vec3.rotateY(a: Float): Vec3 {
    val c = kotlin.math.cos(a)
    val s = kotlin.math.sin(a)
    return Vec3(x * c + z * s, y, -x * s + z * c)
}

private fun Vec3.rotateZ(a: Float): Vec3 {
    val c = kotlin.math.cos(a)
    val s = kotlin.math.sin(a)
    return Vec3(x * c - y * s, x * s + y * c, z)
}

private fun Vec3.rotateXYZ(rx: Float, ry: Float, rz: Float): Vec3 =
    this.rotateX(rx).rotateY(ry).rotateZ(rz)

private fun targetAnglesForFace(value: Int): Pair<Float, Float> {
    val hp = (kotlin.math.PI / 2.0).toFloat()
    val pi = kotlin.math.PI.toFloat()
    return when (value) {
        1 -> 0f to 0f
        2 -> hp to 0f
        3 -> 0f to -hp
        4 -> 0f to hp
        5 -> -hp to 0f
        else -> pi to 0f
    }
}

private fun nearestFullTurnTarget(current: Float, desired: Float, minTurns: Int): Float {
    val twoPi = (kotlin.math.PI * 2.0).toFloat()
    val base = kotlin.math.floor((current - desired) / twoPi).toFloat()
    val extra = minTurns.toFloat()
    return desired + (base + extra) * twoPi
}

private class DiceBody(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var rx: Float,
    var ry: Float,
    var rz: Float,
    var wx: Float,
    var wy: Float,
    var wz: Float,
    var value: Int,
    var targetRx: Float,
    var targetRy: Float,
    var targetRz: Float
)

private data class CubeFaceDef(
    val value: Int,
    val normal: Vec3,
    val corners: List<Vec3>,
    val uAxis: Vec3,
    val vAxis: Vec3
)

private val CUBE_FACES: List<CubeFaceDef> = listOf(
    CubeFaceDef(
        value = 1,
        normal = Vec3(0f, 0f, 1f),
        corners = listOf(Vec3(-1f, -1f, 1f), Vec3(1f, -1f, 1f), Vec3(1f, 1f, 1f), Vec3(-1f, 1f, 1f)),
        uAxis = Vec3(1f, 0f, 0f),
        vAxis = Vec3(0f, 1f, 0f)
    ),
    CubeFaceDef(
        value = 6,
        normal = Vec3(0f, 0f, -1f),
        corners = listOf(Vec3(1f, -1f, -1f), Vec3(-1f, -1f, -1f), Vec3(-1f, 1f, -1f), Vec3(1f, 1f, -1f)),
        uAxis = Vec3(-1f, 0f, 0f),
        vAxis = Vec3(0f, 1f, 0f)
    ),
    CubeFaceDef(
        value = 2,
        normal = Vec3(0f, 1f, 0f),
        corners = listOf(Vec3(-1f, 1f, 1f), Vec3(1f, 1f, 1f), Vec3(1f, 1f, -1f), Vec3(-1f, 1f, -1f)),
        uAxis = Vec3(1f, 0f, 0f),
        vAxis = Vec3(0f, 0f, -1f)
    ),
    CubeFaceDef(
        value = 5,
        normal = Vec3(0f, -1f, 0f),
        corners = listOf(Vec3(-1f, -1f, -1f), Vec3(1f, -1f, -1f), Vec3(1f, -1f, 1f), Vec3(-1f, -1f, 1f)),
        uAxis = Vec3(1f, 0f, 0f),
        vAxis = Vec3(0f, 0f, 1f)
    ),
    CubeFaceDef(
        value = 3,
        normal = Vec3(1f, 0f, 0f),
        corners = listOf(Vec3(1f, -1f, 1f), Vec3(1f, -1f, -1f), Vec3(1f, 1f, -1f), Vec3(1f, 1f, 1f)),
        uAxis = Vec3(0f, 0f, -1f),
        vAxis = Vec3(0f, 1f, 0f)
    ),
    CubeFaceDef(
        value = 4,
        normal = Vec3(-1f, 0f, 0f),
        corners = listOf(Vec3(-1f, -1f, -1f), Vec3(-1f, -1f, 1f), Vec3(-1f, 1f, 1f), Vec3(-1f, 1f, -1f)),
        uAxis = Vec3(0f, 0f, 1f),
        vAxis = Vec3(0f, 1f, 0f)
    )
)

private fun pipsForFace(value: Int): List<Pair<Float, Float>> {
    val d = 0.50f
    return when (value) {
        1 -> listOf(0f to 0f)
        2 -> listOf(-d to -d, d to d)
        3 -> listOf(-d to -d, 0f to 0f, d to d)
        4 -> listOf(-d to -d, d to -d, -d to d, d to d)
        5 -> listOf(-d to -d, d to -d, 0f to 0f, -d to d, d to d)
        else -> listOf(-d to -d, d to -d, -d to 0f, d to 0f, -d to d, d to d)
    }
}

private fun initialRestingPositions(count: Int): List<Pair<Float, Float>> {
    return when (count) {
        1 -> listOf(0f to 0f)
        2 -> listOf(-0.34f to -0.04f, 0.34f to 0.05f)
        3 -> listOf(-0.46f to 0.14f, 0.02f to -0.22f, 0.46f to 0.16f)
        4 -> listOf(-0.38f to -0.24f, 0.36f to -0.22f, -0.34f to 0.25f, 0.38f to 0.24f)
        5 -> listOf(-0.50f to -0.26f, 0.0f to -0.26f, 0.50f to -0.24f, -0.28f to 0.26f, 0.28f to 0.26f)
        else -> listOf(-0.52f to -0.27f, 0f to -0.28f, 0.52f to -0.26f, -0.50f to 0.27f, 0f to 0.28f, 0.52f to 0.26f)
    }
}

private fun createInitialBodies(count: Int, values: List<Int>): MutableList<DiceBody> {
    val positions = initialRestingPositions(count)
    return MutableList(count) { i ->
        val (px, py) = positions[i]
        val v = values.getOrElse(i) { 6 }
        val (tx, ty) = targetAnglesForFace(v)
        val yaw = (Random.nextFloat() - 0.5f) * 0.40f
        DiceBody(
            x = px, y = py, z = 0f,
            vx = 0f, vy = 0f, vz = 0f,
            rx = tx, ry = ty, rz = yaw,
            wx = 0f, wy = 0f, wz = 0f,
            value = v,
            targetRx = tx, targetRy = ty, targetRz = yaw
        )
    }
}

@Composable
private fun DiceRollerSection(isDark: Boolean) {
    val haptic = LocalHapticFeedback.current

    var diceCount by remember { mutableIntStateOf(2) }
    var values by remember { mutableStateOf(listOf(6, 6)) }
    var isRolling by remember { mutableStateOf(false) }
    var rollTrigger by remember { mutableIntStateOf(0) }
    val frameTickState = remember { mutableIntStateOf(0) }
    val bodies = remember { createInitialBodies(2, listOf(6, 6)) }

    fun resetBodies(count: Int) {
        val nextVals = List(count) { Random.nextInt(1, 7) }
        values = nextVals
        bodies.clear()
        bodies.addAll(createInitialBodies(count, nextVals))
        frameTickState.intValue++
    }

    fun rollDice() {
        if (isRolling) return
        isRolling = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        rollTrigger++
    }

    androidx.compose.runtime.LaunchedEffect(rollTrigger) {
        if (rollTrigger == 0) return@LaunchedEffect
        try {
            val finalVals = List(diceCount) { Random.nextInt(1, 7) }
            val targetSpots = initialRestingPositions(diceCount).shuffled()
            val boundX = 0.72f
            val boundY = 0.44f
            val dieRadius = 0.175f

            for (i in 0 until diceCount) {
                val b = bodies[i]
                val (tx, ty) = targetAnglesForFace(finalVals[i])
                val dest = targetSpots[i]
                b.value = finalVals[i]
                b.vx = (dest.first - b.x) * 2.6f + (Random.nextFloat() - 0.5f) * 4.8f
                b.vy = (dest.second - b.y) * 2.6f + (Random.nextFloat() - 0.5f) * 3.6f
                b.vz = 4.2f + Random.nextFloat() * 1.8f
                b.wx = (Random.nextFloat() * 8f + 9f) * (if (Random.nextBoolean()) 1f else -1f)
                b.wy = (Random.nextFloat() * 8f + 9f) * (if (Random.nextBoolean()) 1f else -1f)
                b.wz = (Random.nextFloat() * 6f + 4f) * (if (Random.nextBoolean()) 1f else -1f)
                b.targetRx = nearestFullTurnTarget(b.rx, tx, if (b.wx >= 0) 2 else -2)
                b.targetRy = nearestFullTurnTarget(b.ry, ty, if (b.wy >= 0) 2 else -2)
                b.targetRz = (Random.nextFloat() - 0.5f) * 0.55f
            }

            val totalDuration = 1.32f
            var elapsed = 0f
            var lastNanos = 0L
            var bouncedOnce = false

            while (elapsed < totalDuration) {
                androidx.compose.runtime.withFrameNanos { nanos ->
                    if (lastNanos == 0L) {
                        lastNanos = nanos
                        frameTickState.intValue++
                        return@withFrameNanos
                    }
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.032f)
                    lastNanos = nanos
                    elapsed += dt

                    val gravity = 16.5f
                    val settleStart = 0.78f

                    for (i in bodies.indices) {
                        val b = bodies[i]
                        b.vz -= gravity * dt
                        b.x += b.vx * dt
                        b.y += b.vy * dt
                        b.z += b.vz * dt

                        if (b.z < 0f) {
                            b.z = 0f
                            if (abs(b.vz) > 0.6f) {
                                b.vz = -b.vz * 0.48f
                                b.vx *= 0.80f
                                b.vy *= 0.80f
                                b.wx *= 0.78f
                                b.wy *= 0.78f
                                b.wz *= 0.78f
                                if (!bouncedOnce) {
                                    bouncedOnce = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            } else {
                                b.vz = 0f
                                b.vx *= 0.85f
                                b.vy *= 0.85f
                            }
                        }

                        if (b.x < -boundX) {
                            b.x = -boundX
                            b.vx = abs(b.vx) * 0.74f
                        } else if (b.x > boundX) {
                            b.x = boundX
                            b.vx = -abs(b.vx) * 0.74f
                        }
                        if (b.y < -boundY) {
                            b.y = -boundY
                            b.vy = abs(b.vy) * 0.74f
                        } else if (b.y > boundY) {
                            b.y = boundY
                            b.vy = -abs(b.vy) * 0.74f
                        }

                        if (elapsed < settleStart) {
                            b.rx += b.wx * dt
                            b.ry += b.wy * dt
                            b.rz += b.wz * dt
                        } else {
                            val blend = ((elapsed - settleStart) / (totalDuration - settleStart)).coerceIn(0f, 1f)
                            val k = 1f - kotlin.math.exp(-dt * (6f + blend * 11f))
                            b.rx += (b.targetRx - b.rx) * k
                            b.ry += (b.targetRy - b.ry) * k
                            b.rz += (b.targetRz - b.rz) * k
                            b.z *= (1f - k * 0.65f)
                        }
                    }

                    val minDist = dieRadius * 2.02f
                    for (i in 0 until bodies.size) {
                        for (j in i + 1 until bodies.size) {
                            val a = bodies[i]
                            val c = bodies[j]
                            val dx = c.x - a.x
                            val dy = c.y - a.y
                            val dz = c.z - a.z
                            val distSq = dx * dx + dy * dy + dz * dz * 0.4f
                            if (distSq in 0.00001f..(minDist * minDist)) {
                                val dist = kotlin.math.sqrt(distSq)
                                val nx = dx / dist
                                val ny = dy / dist
                                val overlap = (minDist - dist) * 0.52f
                                a.x -= nx * overlap
                                a.y -= ny * overlap
                                c.x += nx * overlap
                                c.y += ny * overlap
                                val rvx = c.vx - a.vx
                                val rvy = c.vy - a.vy
                                val relNormal = rvx * nx + rvy * ny
                                if (relNormal < 0f) {
                                    val impulse = -1.5f * relNormal * 0.5f
                                    a.vx -= impulse * nx
                                    a.vy -= impulse * ny
                                    c.vx += impulse * nx
                                    c.vy += impulse * ny
                                }
                            }
                        }
                    }

                    frameTickState.intValue++
                }
            }

            for (b in bodies) {
                val (tx, ty) = targetAnglesForFace(b.value)
                b.z = 0f
                b.vx = 0f
                b.vy = 0f
                b.vz = 0f
                b.rx = tx
                b.ry = ty
                b.rz = b.targetRz
            }
            values = finalVals
            frameTickState.intValue++
        } finally {
            isRolling = false
        }
    }

    val trackBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE6E6EC)
    val activeBg = if (isDark) Color(0xFF48484A) else Color.White

    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(trackBg)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                (1..6).forEach { n ->
                    val selected = diceCount == n
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) activeBg else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!isRolling) {
                                    diceCount = n
                                    resetBodies(n)
                                }
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${n}颗",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            // Recessed 3D Dice Tray Arena
            DiceArena3D(
                bodies = bodies,
                frameTick = { frameTickState.intValue },
                isDark = isDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { rollDice() }
            )

            Text(
                text = if (isRolling) "翻滚碰撞中..." else "总点数：${values.sum()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            LiquidGlassPrimaryButton(
                text = if (isRolling) "掷骰中..." else "掷一次",
                leadingIcon = Icons.Filled.Casino,
                height = 46.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = { rollDice() }
            )
        }
    }
}

private data class ProjectedFace(
    val depth: Float,
    val path: androidx.compose.ui.graphics.Path,
    val fillBrush: Brush,
    val bevelColor: Color,
    val rimColor: Color,
    val pipColor: Color,
    val pipHighlightColor: Color,
    val pipPaths: List<androidx.compose.ui.graphics.Path>,
    val isTopFacing: Boolean
)

@Composable
private fun DiceArena3D(
    bodies: List<DiceBody>,
    frameTick: () -> Int,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val trayOuter = if (isDark) Color(0xFF1A1A1E) else Color(0xFFECEEF3)
    val trayCenter = if (isDark) Color(0xFF26262C) else Color(0xFFF6F7FA)
    val trayBorder = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

    Canvas(modifier = modifier) {
        // Read tick strictly inside Canvas draw lambda so Compose invalidates the draw phase every frame
        if (frameTick() < 0) return@Canvas

        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val arenaHalfW = w * 0.44f
        val arenaHalfH = h * 0.44f
        val cubeHalfWorld = 0.145f
        val camDist = 2.65f
        val fovScale = minOf(w, h) * 1.15f

        // Tray background with soft overhead vignette
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(trayCenter, trayOuter),
                center = Offset(cx, cy),
                radius = maxOf(w, h) * 0.72f
            ),
            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
        )
        drawRoundRect(
            color = trayBorder,
            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )

        // Subtle inner ring guide
        drawRoundRect(
            color = if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.035f),
            topLeft = Offset(12.dp.toPx(), 12.dp.toPx()),
            size = Size(w - 24.dp.toPx(), h - 24.dp.toPx()),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )

        fun project(wx: Float, wy: Float, wz: Float): Pair<Offset, Float> {
            val dz = (camDist - wz).coerceAtLeast(0.6f)
            val s = fovScale / dz
            return Offset(cx + wx * s, cy + wy * s) to dz
        }

        // Gentle camera-space 3D tilt so every die shows 3 plump shaded faces like a real 3D model
        val camTiltX = 0.40f
        val camTiltY = -0.32f
        val lightDir = Vec3(-0.36f, -0.56f, 0.74f)
        val pipSegments = 14
        val twoPi = (kotlin.math.PI * 2.0).toFloat()

        val faces = ArrayList<ProjectedFace>(bodies.size * 3)

        for (b in bodies) {
            val wx = b.x * (arenaHalfW / (fovScale / camDist))
            val wy = b.y * (arenaHalfH / (fovScale / camDist)) * 1.45f
            val wz = b.z * 0.22f

            for (def in CUBE_FACES) {
                val nRot = def.normal.rotateXYZ(b.rx, b.ry, b.rz).rotateX(camTiltX).rotateY(camTiltY)
                if (nRot.z <= 0.02f) continue

                val shade = (nRot.x * lightDir.x + nRot.y * lightDir.y + nRot.z * lightDir.z).coerceIn(0f, 1f)
                val isTop = nRot.z > 0.68f

                // Project slightly inset corners and build a true rounded Bezier quad so both fill and bevel are plump
                val cornerInset = 0.84f
                val cornerPoints = ArrayList<Offset>(4)
                var avgDepth = 0f
                var minX = Float.MAX_VALUE
                var maxX = -Float.MAX_VALUE
                var minY = Float.MAX_VALUE
                var maxY = -Float.MAX_VALUE

                for (c in def.corners) {
                    val cr = Vec3(
                        def.normal.x + (c.x - def.normal.x) * cornerInset,
                        def.normal.y + (c.y - def.normal.y) * cornerInset,
                        def.normal.z + (c.z - def.normal.z) * cornerInset
                    ).rotateXYZ(b.rx, b.ry, b.rz).rotateX(camTiltX).rotateY(camTiltY)
                    val (pt, d) = project(
                        wx + cr.x * cubeHalfWorld,
                        wy + cr.y * cubeHalfWorld,
                        wz + cr.z * cubeHalfWorld
                    )
                    avgDepth += d
                    if (pt.x < minX) minX = pt.x
                    if (pt.x > maxX) maxX = pt.x
                    if (pt.y < minY) minY = pt.y
                    if (pt.y > maxY) maxY = pt.y
                    cornerPoints.add(pt)
                }
                avgDepth /= 4f

                val cornerRoundFactor = 0.24f
                val path = androidx.compose.ui.graphics.Path()
                for (k in 0 until 4) {
                    val prev = cornerPoints[(k + 3) % 4]
                    val curr = cornerPoints[k]
                    val next = cornerPoints[(k + 1) % 4]
                    val startPt = Offset(
                        curr.x + (prev.x - curr.x) * cornerRoundFactor,
                        curr.y + (prev.y - curr.y) * cornerRoundFactor
                    )
                    val endPt = Offset(
                        curr.x + (next.x - curr.x) * cornerRoundFactor,
                        curr.y + (next.y - curr.y) * cornerRoundFactor
                    )
                    if (k == 0) path.moveTo(startPt.x, startPt.y) else path.lineTo(startPt.x, startPt.y)
                    path.quadraticTo(curr.x, curr.y, endPt.x, endPt.y)
                }
                path.close()

                // Original monochrome ivory-porcelain / graphite palette with smooth 3D gradient lighting
                val hiColor: Color
                val loColor: Color
                val bevelColor: Color
                val rimColor: Color
                if (isDark) {
                    val hiLum = (0.20f + 0.24f * shade + if (isTop) 0.08f else 0f).coerceIn(0.14f, 0.52f)
                    val loLum = (hiLum - 0.10f).coerceIn(0.08f, 0.40f)
                    hiColor = Color(hiLum, hiLum, (hiLum + 0.025f).coerceIn(0f, 1f))
                    loColor = Color(loLum, loLum, (loLum + 0.020f).coerceIn(0f, 1f))
                    bevelColor = Color(
                        red = (hiLum * 0.90f).coerceIn(0f, 1f),
                        green = (hiLum * 0.90f).coerceIn(0f, 1f),
                        blue = ((hiLum + 0.025f) * 0.92f).coerceIn(0f, 1f)
                    )
                    rimColor = Color.White.copy(alpha = if (isTop) 0.24f else 0.10f)
                } else {
                    val hiLum = (0.86f + 0.14f * shade + if (isTop) 0.04f else -0.04f).coerceIn(0.76f, 1.0f)
                    val loLum = (hiLum - 0.11f).coerceIn(0.68f, 0.92f)
                    hiColor = Color(hiLum, hiLum, (hiLum * 1.005f).coerceIn(0f, 1f))
                    loColor = Color(loLum * 0.96f, loLum * 0.97f, (loLum * 1.02f).coerceIn(0f, 1f))
                    bevelColor = Color(
                        red = (hiLum * 0.94f).coerceIn(0f, 1f),
                        green = (hiLum * 0.95f).coerceIn(0f, 1f),
                        blue = (hiLum * 0.99f).coerceIn(0f, 1f)
                    )
                    rimColor = Color.White.copy(alpha = if (isTop) 0.85f else 0.35f)
                }

                val fillBrush = Brush.linearGradient(
                    colors = listOf(hiColor, loColor),
                    start = Offset(minX, minY),
                    end = Offset(maxX, maxY)
                )

                val pipColor = if (def.value == 1 || def.value == 4) {
                    if (isDark) Color(0xFFF87171) else Color(0xFFE53935)
                } else if (isDark) {
                    Color(0xFFF4F4F5)
                } else {
                    Color(0xFF1F2937)
                }
                val pipHighlightColor = if (isDark) {
                    Color.Black.copy(alpha = 0.25f)
                } else {
                    Color.White.copy(alpha = 0.45f)
                }

                // True 3D perspective-projected elliptical pips lying strictly on the face plane (never overflow)
                val pipWorldR = if (def.value == 1) 0.26f else 0.19f
                val pipPaths = pipsForFace(def.value).map { (pu, pv) ->
                    val scaledU = pu * 0.88f
                    val scaledV = pv * 0.88f
                    val pPath = androidx.compose.ui.graphics.Path()
                    for (s in 0 until pipSegments) {
                        val theta = (s.toFloat() / pipSegments) * twoPi
                        val cu = kotlin.math.cos(theta) * pipWorldR
                        val cv = kotlin.math.sin(theta) * pipWorldR
                        val localPt = Vec3(
                            def.normal.x * 1.005f + def.uAxis.x * (scaledU + cu) + def.vAxis.x * (scaledV + cv),
                            def.normal.y * 1.005f + def.uAxis.y * (scaledU + cu) + def.vAxis.y * (scaledV + cv),
                            def.normal.z * 1.005f + def.uAxis.z * (scaledU + cu) + def.vAxis.z * (scaledV + cv)
                        )
                        val pr = localPt.rotateXYZ(b.rx, b.ry, b.rz).rotateX(camTiltX).rotateY(camTiltY)
                        val pt = project(
                            wx + pr.x * cubeHalfWorld,
                            wy + pr.y * cubeHalfWorld,
                            wz + pr.z * cubeHalfWorld
                        ).first
                        if (s == 0) pPath.moveTo(pt.x, pt.y) else pPath.lineTo(pt.x, pt.y)
                    }
                    pPath.close()
                    pPath
                }

                faces.add(
                    ProjectedFace(
                        depth = avgDepth,
                        path = path,
                        fillBrush = fillBrush,
                        bevelColor = bevelColor,
                        rimColor = rimColor,
                        pipColor = pipColor,
                        pipHighlightColor = pipHighlightColor,
                        pipPaths = pipPaths,
                        isTopFacing = isTop
                    )
                )
            }
        }

        val bevelStrokeWidth = 9.dp.toPx()
        val rimStrokeWidth = 1.dp.toPx()

        // Farther faces drawn first
        faces.sortByDescending { it.depth }
        for (f in faces) {
            // Soft rounded-bevel body stroke (creates plump curved 3D corners & edges)
            drawPath(
                path = f.path,
                color = f.bevelColor,
                style = Stroke(
                    width = bevelStrokeWidth,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
            // Glossy shaded face fill
            drawPath(path = f.path, brush = f.fillBrush)
            // Subtle specular rim highlight
            drawPath(
                path = f.path,
                color = f.rimColor,
                style = Stroke(
                    width = rimStrokeWidth,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
            // Carved perspective-projected elliptical pips (double-guarded with zero-overflow clipping)
            for (pp in f.pipPaths) {
                drawPath(path = pp, color = f.pipColor)
            }
        }
    }
}

@Composable
private fun CoinFlipSection(isDark: Boolean) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density

    var isHeads by remember { mutableStateOf(true) }
    var headsCount by remember { mutableIntStateOf(0) }
    var tailsCount by remember { mutableIntStateOf(0) }
    var targetRotation by remember { mutableStateOf(0f) }
    var isFlipping by remember { mutableStateOf(false) }

    val rotationY by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
        label = "coin_flip_rotation"
    )

    val showingHeads = abs((rotationY % 360f) - 180f) > 90f

    fun flipCoin() {
        if (isFlipping) return
        isFlipping = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val nextIsHeads = Random.nextBoolean()
        val extraTurns = 360f * Random.nextInt(4, 6)
        val desiredMod = if (nextIsHeads) 0f else 180f
        val currentBase = (targetRotation / 360f).toInt() * 360f
        targetRotation = currentBase + extraTurns + desiredMod
        scope.launch {
            delay(840L)
            isHeads = nextIsHeads
            if (nextIsHeads) headsCount++ else tailsCount++
            isFlipping = false
        }
    }

    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(152.dp)
                    .graphicsLayer {
                        this.rotationY = rotationY
                        cameraDistance = 12f * density
                    }
                    .clip(CircleShape)
                    .background(
                        if (showingHeads) {
                            Brush.linearGradient(listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFD97706)))
                        } else {
                            Brush.linearGradient(listOf(Color(0xFFE5E7EB), Color(0xFF9CA3AF), Color(0xFF6B7280)))
                        }
                    )
                    .luminousContourGlow(CircleShape, isDark = true, intensity = 1f, strokeWidth = 1.5.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { flipCoin() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (showingHeads) "正" else "反",
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.graphicsLayer {
                        if (!showingHeads) this.rotationY = 180f
                    }
                )
            }

            Text(
                text = if (isFlipping) "硬币旋转中..." else "当前结果：${if (isHeads) "正面" else "反面"}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$headsCount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF59E0B)
                    )
                    Text(
                        text = "正面",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$tailsCount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
                    )
                    Text(
                        text = "反面",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LiquidGlassPrimaryButton(
                text = if (isFlipping) "抛掷中..." else "抛硬币",
                height = 46.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = { flipCoin() }
            )
        }
    }
}

/**
 * Synthesizes a crisp, warm wooden fish ("咚 / tok") knock sound using AudioTrack MODE_STATIC.
 * Zero bundled audio files, zero APK bloat, instant replay on rapid taps.
 */
