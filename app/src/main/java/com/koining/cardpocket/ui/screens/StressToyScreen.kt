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
import androidx.compose.material.icons.filled.Casino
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

private data class FloatingPop(
    val id: Long,
    val text: String,
    val xOffset: Float
)

private const val TOY_PREFS = "cardpocket_toy_prefs"
private const val KEY_FISH_COUNT = "wooden_fish_count"

@Composable
fun StressToyScreen(
    onBack: () -> Unit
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
                    ToyMode.WOODEN_FISH -> WoodenFishSection(isDark = isDark)
                    ToyMode.DICE -> DiceRollerSection(isDark = isDark)
                    ToyMode.COIN -> CoinFlipSection(isDark = isDark)
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun WoodenFishSection(isDark: Boolean) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences(TOY_PREFS, Context.MODE_PRIVATE) }

    var count by remember { mutableIntStateOf(prefs.getInt(KEY_FISH_COUNT, 0)) }
    var showResetConfirm by remember { mutableStateOf(false) }
    val scaleAnim = remember { Animatable(1f) }
    val pops = remember { mutableStateListOf<FloatingPop>() }
    var popSeq by remember { mutableIntStateOf(0) }

    val meritPhrases = remember {
        listOf("功德 +1", "烦恼 -1", "平静 +1", "好运 +1", "松弛 +1")
    }
    val soundPlayer = remember { WoodenFishSoundPlayer() }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { soundPlayer.release() }
    }

    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "累计功德",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$count",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        soundPlayer.play()
                        count += 1
                        prefs.edit().putInt(KEY_FISH_COUNT, count).apply()
                        val phrase = meritPhrases[Random.nextInt(meritPhrases.size)]
                        val popId = System.nanoTime() + (popSeq++)
                        val xOff = (Random.nextFloat() - 0.5f) * 90f
                        pops.add(FloatingPop(popId, phrase, xOff))
                        scope.launch {
                            scaleAnim.snapTo(0.88f)
                            scaleAnim.animateTo(
                                1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        scope.launch {
                            delay(720L)
                            pops.removeAll { it.id == popId }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                pops.forEach { pop ->
                    val rise = remember(pop.id) { Animatable(0f) }
                    androidx.compose.runtime.LaunchedEffect(pop.id) {
                        rise.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
                    }
                    Text(
                        text = pop.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF8B5CF6),
                        modifier = Modifier
                            .offset(x = pop.xOffset.dp, y = (-58 - rise.value * 56).dp)
                            .alpha(1f - rise.value)
                    )
                }

                Canvas(
                    modifier = Modifier
                        .size(168.dp)
                        .scale(scaleAnim.value)
                ) {
                    val w = size.width
                    val h = size.height
                    val bodyBrush = if (isDark) {
                        Brush.verticalGradient(listOf(Color(0xFF474257), Color(0xFF2B2738)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFFDCC7A7), Color(0xFFB39169)))
                    }
                    val rimColor = if (isDark) Color(0xFF6B6285) else Color(0xFF8D6B44)

                    // Outer rounded wooden fish silhouette
                    drawRoundRect(
                        brush = bodyBrush,
                        topLeft = Offset(w * 0.08f, h * 0.24f),
                        size = Size(w * 0.84f, h * 0.56f),
                        cornerRadius = CornerRadius(w * 0.34f, w * 0.34f)
                    )
                    // Sound slit groove
                    drawLine(
                        color = rimColor,
                        start = Offset(w * 0.22f, h * 0.55f),
                        end = Offset(w * 0.68f, h * 0.55f),
                        strokeWidth = 7.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Acoustic hole
                    drawCircle(
                        color = rimColor,
                        radius = w * 0.065f,
                        center = Offset(w * 0.72f, h * 0.55f)
                    )
                    // Top subtle highlight arc
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (isDark) 0.14f else 0.32f),
                        topLeft = Offset(w * 0.26f, h * 0.31f),
                        size = Size(w * 0.36f, h * 0.06f),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                }
            }

            Text(
                text = "轻点木鱼敲击 · 数据仅保存在本机",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LuminousPillButton(
                text = "重置计数",
                leadingIcon = Icons.Filled.Refresh,
                height = 40.dp,
                onClick = { showResetConfirm = true }
            )
        }
    }

    if (showResetConfirm) {
        LuminousConfirmBottomSheet(
            title = "重置木鱼计数？",
            message = "当前累计 $count 次，重置后将归零。",
            confirmText = "重置",
            isDestructive = true,
            onConfirm = {
                count = 0
                prefs.edit().putInt(KEY_FISH_COUNT, 0).apply()
                showResetConfirm = false
            },
            onDismissRequest = { showResetConfirm = false }
        )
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
    val scope = rememberCoroutineScope()

    var diceCount by remember { mutableIntStateOf(2) }
    var values by remember { mutableStateOf(listOf(6, 6)) }
    var isRolling by remember { mutableStateOf(false) }
    var frameTick by remember { mutableIntStateOf(0) }
    val bodies = remember { createInitialBodies(2, listOf(6, 6)) }

    fun resetBodies(count: Int) {
        val nextVals = List(count) { Random.nextInt(1, 7) }
        values = nextVals
        bodies.clear()
        bodies.addAll(createInitialBodies(count, nextVals))
        frameTick++
    }

    fun rollDice() {
        if (isRolling) return
        isRolling = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        val finalVals = List(diceCount) { Random.nextInt(1, 7) }
        val targetSpots = initialRestingPositions(diceCount).shuffled()

        // Launch all dice simultaneously into the center arena with swirling 3D momentum
        val boundX = 0.72f
        val boundY = 0.44f
        val dieRadius = 0.165f

        for (i in 0 until diceCount) {
            val b = bodies[i]
            val (tx, ty) = targetAnglesForFace(finalVals[i])
            val dest = targetSpots[i]
            b.value = finalVals[i]
            // Start slightly tossed from edges/spread so they collide & mix in the middle
            b.vx = (dest.first - b.x) * 2.2f + (Random.nextFloat() - 0.5f) * 3.8f
            b.vy = (dest.second - b.y) * 2.2f + (Random.nextFloat() - 0.5f) * 2.9f
            b.vz = 3.2f + Random.nextFloat() * 1.9f
            b.wx = (Random.nextFloat() * 8f + 6f) * (if (Random.nextBoolean()) 1f else -1f)
            b.wy = (Random.nextFloat() * 8f + 6f) * (if (Random.nextBoolean()) 1f else -1f)
            b.wz = (Random.nextFloat() * 6f + 3f) * (if (Random.nextBoolean()) 1f else -1f)
            b.targetRx = nearestFullTurnTarget(b.rx, tx, if (b.wx >= 0) 2 else -2)
            b.targetRy = nearestFullTurnTarget(b.ry, ty, if (b.wy >= 0) 2 else -2)
            b.targetRz = (Random.nextFloat() - 0.5f) * 0.55f
        }

        scope.launch {
            val totalDuration = 1.28f
            var elapsed = 0f
            var lastNanos = 0L
            var bouncedOnce = false

            while (elapsed < totalDuration) {
                androidx.compose.runtime.withFrameNanos { nanos ->
                    if (lastNanos == 0L) {
                        lastNanos = nanos
                        return@withFrameNanos
                    }
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.032f)
                    lastNanos = nanos
                    elapsed += dt

                    val gravity = 15.5f
                    val settleStart = 0.72f

                    // Step physics for each die
                    for (i in bodies.indices) {
                        val b = bodies[i]
                        b.vz -= gravity * dt
                        b.x += b.vx * dt
                        b.y += b.vy * dt
                        b.z += b.vz * dt

                        // Floor bounce
                        if (b.z < 0f) {
                            b.z = 0f
                            if (abs(b.vz) > 0.65f) {
                                b.vz = -b.vz * 0.46f
                                b.vx *= 0.80f
                                b.vy *= 0.80f
                                b.wx *= 0.76f
                                b.wy *= 0.76f
                                b.wz *= 0.76f
                                if (!bouncedOnce) {
                                    bouncedOnce = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            } else {
                                b.vz = 0f
                                b.vx *= 0.86f
                                b.vy *= 0.86f
                            }
                        }

                        // Tray wall collisions
                        if (b.x < -boundX) {
                            b.x = -boundX
                            b.vx = abs(b.vx) * 0.72f
                        } else if (b.x > boundX) {
                            b.x = boundX
                            b.vx = -abs(b.vx) * 0.72f
                        }
                        if (b.y < -boundY) {
                            b.y = -boundY
                            b.vy = abs(b.vy) * 0.72f
                        } else if (b.y > boundY) {
                            b.y = boundY
                            b.vy = -abs(b.vy) * 0.72f
                        }

                        // Rotation: free physics tumble, then smooth orientation settle onto target face
                        if (elapsed < settleStart) {
                            b.rx += b.wx * dt
                            b.ry += b.wy * dt
                            b.rz += b.wz * dt
                        } else {
                            val blend = ((elapsed - settleStart) / (totalDuration - settleStart)).coerceIn(0f, 1f)
                            val k = 1f - kotlin.math.exp(-dt * (6f + blend * 10f))
                            b.rx += (b.targetRx - b.rx) * k
                            b.ry += (b.targetRy - b.ry) * k
                            b.rz += (b.targetRz - b.rz) * k
                            b.z *= (1f - k * 0.65f)
                        }
                    }

                    // Die-to-die elastic collisions so they physically mix & separate
                    val minDist = dieRadius * 2.02f
                    for (i in 0 until bodies.size) {
                        for (j in i + 1 until bodies.size) {
                            val a = bodies[i]
                            val c = bodies[j]
                            val dx = c.x - a.x
                            val dy = c.y - a.y
                            val dz = c.z - a.z
                            val distSq = dx * dx + dy * dy + dz * dz * 0.5f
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
                                    val impulse = -1.45f * relNormal * 0.5f
                                    a.vx -= impulse * nx
                                    a.vy -= impulse * ny
                                    c.vx += impulse * nx
                                    c.vy += impulse * ny
                                }
                            }
                        }
                    }

                    frameTick++
                }
            }

            // Final crisp snap onto exact winning faces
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
            frameTick++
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
                frameTick = frameTick,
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
    val fillColor: Color,
    val borderColor: Color,
    val pipColor: Color,
    val isOne: Boolean,
    val pipCenters: List<Offset>,
    val pipRadius: Float
)

@Composable
private fun DiceArena3D(
    bodies: List<DiceBody>,
    frameTick: Int,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    // Reading frameTick triggers smooth per-frame redraws
    @Suppress("UNUSED_EXPRESSION")
    frameTick

    val trayOuter = if (isDark) Color(0xFF1A1A1E) else Color(0xFFECEEF3)
    val trayCenter = if (isDark) Color(0xFF26262C) else Color(0xFFF6F7FA)
    val trayBorder = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

    Canvas(modifier = modifier) {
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

        // Subtle inner dashed-feel ring guide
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

        // 1. Draw soft dynamic ground shadows beneath every die
        for (b in bodies) {
            val worldX = b.x * (arenaHalfW / (fovScale / camDist))
            val worldY = b.y * (arenaHalfH / (fovScale / camDist)) * 1.45f
            val lift = (b.z * 0.35f).coerceIn(0f, 0.9f)
            val (sp, _) = project(worldX + lift * 0.06f, worldY + lift * 0.08f, 0f)
            val shadowSize = (54f - lift * 18f).dp.toPx()
            drawOval(
                color = Color.Black.copy(alpha = (if (isDark) 0.45f else 0.16f) * (1f - lift * 0.55f)),
                topLeft = Offset(sp.x - shadowSize * 0.55f, sp.y - shadowSize * 0.42f),
                size = Size(shadowSize * 1.1f, shadowSize * 0.84f)
            )
        }

        // 2. Collect all visible 3D faces across all dice and sort back-to-front
        val lightDir = Vec3(-0.35f, -0.45f, 0.82f)
        val faces = ArrayList<ProjectedFace>(bodies.size * 3)

        for (b in bodies) {
            val wx = b.x * (arenaHalfW / (fovScale / camDist))
            val wy = b.y * (arenaHalfH / (fovScale / camDist)) * 1.45f
            val wz = b.z * 0.22f

            for (def in CUBE_FACES) {
                val nRot = def.normal.rotateXYZ(b.rx, b.ry, b.rz)
                // Backface culling (camera sits at +Z looking toward origin)
                if (nRot.z <= 0.02f) continue

                val shade = (nRot.x * lightDir.x + nRot.y * lightDir.y + nRot.z * lightDir.z).coerceIn(0f, 1f)
                val baseLum = 0.68f + shade * 0.32f
                val fill = if (isDark) {
                    Color(
                        red = (0.20f + 0.16f * shade).coerceIn(0f, 1f),
                        green = (0.20f + 0.16f * shade).coerceIn(0f, 1f),
                        blue = (0.23f + 0.17f * shade).coerceIn(0f, 1f)
                    )
                } else {
                    Color(
                        red = (baseLum * 0.99f).coerceIn(0f, 1f),
                        green = (baseLum * 0.99f).coerceIn(0f, 1f),
                        blue = (baseLum * 1.00f).coerceIn(0f, 1f)
                    )
                }
                val edgeColor = if (isDark) Color(0xFF52525B) else Color(0xFFCFD4DF)
                val pipColor = if (def.value == 1 || def.value == 4) {
                    Color(0xFFEF4444)
                } else if (isDark) {
                    Color(0xFFF4F4F5)
                } else {
                    Color(0xFF1E293B)
                }

                val path = androidx.compose.ui.graphics.Path()
                var avgDepth = 0f
                for ((k, c) in def.corners.withIndex()) {
                    val cr = c.rotateXYZ(b.rx, b.ry, b.rz)
                    val (pt, d) = project(
                        wx + cr.x * cubeHalfWorld,
                        wy + cr.y * cubeHalfWorld,
                        wz + cr.z * cubeHalfWorld
                    )
                    avgDepth += d
                    if (k == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                }
                path.close()
                avgDepth /= 4f

                val pipOffsets = pipsForFace(def.value).map { (pu, pv) ->
                    val localPip = Vec3(
                        def.normal.x * 1.01f + def.uAxis.x * pu + def.vAxis.x * pv,
                        def.normal.y * 1.01f + def.uAxis.y * pu + def.vAxis.y * pv,
                        def.normal.z * 1.01f + def.uAxis.z * pu + def.vAxis.z * pv
                    )
                    val pr = localPip.rotateXYZ(b.rx, b.ry, b.rz)
                    project(
                        wx + pr.x * cubeHalfWorld,
                        wy + pr.y * cubeHalfWorld,
                        wz + pr.z * cubeHalfWorld
                    ).first
                }

                val pipRad = ((fovScale / avgDepth) * cubeHalfWorld * 0.21f * (0.65f + 0.35f * nRot.z))
                    .coerceAtLeast(1.5f)

                faces.add(
                    ProjectedFace(
                        depth = avgDepth,
                        path = path,
                        fillColor = fill,
                        borderColor = edgeColor,
                        pipColor = pipColor,
                        isOne = def.value == 1,
                        pipCenters = pipOffsets,
                        pipRadius = pipRad
                    )
                )
            }
        }

        // Farther faces (larger depth) drawn first
        faces.sortByDescending { it.depth }
        for (f in faces) {
            drawPath(path = f.path, color = f.fillColor)
            drawPath(
                path = f.path,
                color = f.borderColor,
                style = Stroke(width = 1.dp.toPx())
            )
            for (pc in f.pipCenters) {
                drawCircle(
                    color = f.pipColor,
                    radius = if (f.isOne) f.pipRadius * 1.32f else f.pipRadius,
                    center = pc
                )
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
private class WoodenFishSoundPlayer {
    private val sampleRate = 44100
    private val durationMs = 150
    private val numSamples = sampleRate * durationMs / 1000
    private val track: android.media.AudioTrack? = runCatching {
        val pcm = ShortArray(numSamples)
        var phase1 = 0.0
        var phase2 = 0.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // Cavity resonance pitch drop (520Hz -> 385Hz) + gentle second harmonic
            val freq1 = 385.0 + 135.0 * kotlin.math.exp(-t * 42.0)
            val freq2 = freq1 * 2.02
            phase1 += 2.0 * kotlin.math.PI * freq1 / sampleRate
            phase2 += 2.0 * kotlin.math.PI * freq2 / sampleRate

            val attack = (t / 0.0025).coerceIn(0.0, 1.0)
            val bodyEnv = kotlin.math.exp(-t * 28.0)
            val overtoneEnv = kotlin.math.exp(-t * 68.0)
            val sample = (
                kotlin.math.sin(phase1) * bodyEnv * 0.78 +
                    kotlin.math.sin(phase2) * overtoneEnv * 0.24
                ) * attack

            pcm[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }

        val attrs = android.media.AudioAttributes.Builder()
            .setUsage(android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val format = android.media.AudioFormat.Builder()
            .setSampleRate(sampleRate)
            .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO)
            .build()

        android.media.AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(format)
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(android.media.AudioTrack.MODE_STATIC)
            .build()
            .apply {
                write(pcm, 0, pcm.size)
            }
    }.getOrNull()

    fun play() {
        runCatching {
            val t = track ?: return
            if (t.playState == android.media.AudioTrack.PLAYSTATE_PLAYING) {
                t.stop()
            }
            t.reloadStaticData()
            t.play()
        }
    }

    fun release() {
        runCatching {
            track?.release()
        }
    }
}
