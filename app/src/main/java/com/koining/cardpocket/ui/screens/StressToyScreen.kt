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

@Composable
private fun DiceRollerSection(isDark: Boolean) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density

    var diceCount by remember { mutableIntStateOf(2) }
    var values by remember { mutableStateOf(listOf(6, 6)) }
    var isRolling by remember { mutableStateOf(false) }

    // Per-die 3D tumble states (max 6 dice)
    val rotXAnims = remember { List(6) { Animatable(0f) } }
    val rotYAnims = remember { List(6) { Animatable(0f) } }
    val rotZAnims = remember { List(6) { Animatable(0f) } }
    val hopAnims = remember { List(6) { Animatable(0f) } }

    fun rollDice() {
        if (isRolling) return
        isRolling = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        val finalValues = List(diceCount) { Random.nextInt(1, 7) }
        val rollJobs = (0 until diceCount).map { idx ->
            scope.launch {
                // Slight stagger for natural physical feel
                delay(idx * 35L)

                val targetX = rotXAnims[idx].value + 360f * Random.nextInt(2, 4) * (if (Random.nextBoolean()) 1f else -1f)
                val targetY = rotYAnims[idx].value + 360f * Random.nextInt(2, 4) * (if (Random.nextBoolean()) 1f else -1f)
                val targetZ = rotZAnims[idx].value + 360f * (if (Random.nextBoolean()) 1f else -1f)
                val peakHop = -26f - Random.nextFloat() * 14f

                val xJob = launch {
                    rotXAnims[idx].animateTo(
                        targetValue = targetX,
                        animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing)
                    )
                }
                val yJob = launch {
                    rotYAnims[idx].animateTo(
                        targetValue = targetY,
                        animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing)
                    )
                }
                val zJob = launch {
                    rotZAnims[idx].animateTo(
                        targetValue = targetZ,
                        animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing)
                    )
                }
                val hopJob = launch {
                    hopAnims[idx].animateTo(
                        targetValue = peakHop,
                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                    )
                    hopAnims[idx].animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }

                xJob.join()
                yJob.join()
                zJob.join()
                hopJob.join()
            }
        }

        // Swap pip faces mid-tumble so the reveal feels truly 3D
        scope.launch {
            repeat(5) { step ->
                delay(100L)
                values = List(diceCount) { Random.nextInt(1, 7) }
                if (step == 2) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
            delay(180L)
            values = finalValues
            rollJobs.forEach { it.join() }
            isRolling = false
        }
    }

    val trackBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE6E6EC)
    val activeBg = if (isDark) Color(0xFF48484A) else Color.White

    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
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
                                    values = List(n) { Random.nextInt(1, 7) }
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

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                val rows = values.withIndex().toList().chunked(3)
                rows.forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowItems.forEach { indexed ->
                            val i = indexed.index
                            val dieVal = indexed.value
                            val hopY = hopAnims[i].value
                            val liftFraction = (-hopY / 40f).coerceIn(0f, 1f)
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                // Dynamic ground shadow shrinks & softens as die lifts
                                Box(
                                    modifier = Modifier
                                        .offset(y = 32.dp)
                                        .width((56 - liftFraction * 18).dp)
                                        .height(10.dp)
                                        .alpha(if (isDark) 0.42f * (1f - liftFraction * 0.55f) else 0.16f * (1f - liftFraction * 0.55f))
                                        .clip(CircleShape)
                                        .background(Color.Black)
                                )
                                DieFace(
                                    value = dieVal,
                                    isDark = isDark,
                                    modifier = Modifier.graphicsLayer {
                                        translationY = hopY * density
                                        rotationX = rotXAnims[i].value
                                        rotationY = rotYAnims[i].value
                                        rotationZ = rotZAnims[i].value
                                        val s = 1f + liftFraction * 0.14f
                                        scaleX = s
                                        scaleY = s
                                        cameraDistance = 12f * density
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = if (isRolling) "骰子翻滚中..." else "总点数：${values.sum()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            LiquidGlassPrimaryButton(
                text = if (isRolling) "滚动中..." else "掷一次",
                leadingIcon = Icons.Filled.Casino,
                height = 46.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = { rollDice() }
            )
        }
    }
}

@Composable
private fun DieFace(
    value: Int,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val topColor = if (isDark) Color(0xFF3A3A3E) else Color(0xFFFFFFFF)
    val bottomColor = if (isDark) Color(0xFF232326) else Color(0xFFF0F1F5)
    val border = if (isDark) Color(0xFF525258) else Color(0xFFD5D7E0)
    val rimHighlight = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.9f)
    val pipColor = if (value == 1 || value == 4) {
        Color(0xFFEF4444)
    } else if (isDark) {
        Color(0xFFF5F5F7)
    } else {
        Color(0xFF1F2937)
    }

    Canvas(modifier = modifier.size(68.dp)) {
        val w = size.width
        val h = size.height
        val corner = CornerRadius(16.dp.toPx(), 16.dp.toPx())
        // Subtle 3D cube thickness bevel on bottom edge
        drawRoundRect(
            color = if (isDark) Color(0xFF161618) else Color(0xFFD7DAE3),
            topLeft = Offset(0f, 3.dp.toPx()),
            size = Size(w, h - 1.dp.toPx()),
            cornerRadius = corner
        )
        // Main bevelled face gradient
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
            size = Size(w, h - 2.dp.toPx()),
            cornerRadius = corner
        )
        // Inner top specular rim
        drawRoundRect(
            color = rimHighlight,
            topLeft = Offset(1.5.dp.toPx(), 1.5.dp.toPx()),
            size = Size(w - 3.dp.toPx(), h - 5.dp.toPx()),
            cornerRadius = CornerRadius(14.5.dp.toPx(), 14.5.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
        drawRoundRect(
            color = border,
            size = Size(w, h - 2.dp.toPx()),
            cornerRadius = corner,
            style = Stroke(width = 1.dp.toPx())
        )

        val r = 5.5.dp.toPx()
        val l = w * 0.27f
        val c = w * 0.50f
        val rt = w * 0.73f
        val t = (h - 2.dp.toPx()) * 0.27f
        val m = (h - 2.dp.toPx()) * 0.50f
        val b = (h - 2.dp.toPx()) * 0.73f

        val dots = when (value) {
            1 -> listOf(Offset(c, m))
            2 -> listOf(Offset(l, t), Offset(rt, b))
            3 -> listOf(Offset(l, t), Offset(c, m), Offset(rt, b))
            4 -> listOf(Offset(l, t), Offset(rt, t), Offset(l, b), Offset(rt, b))
            5 -> listOf(Offset(l, t), Offset(rt, t), Offset(c, m), Offset(l, b), Offset(rt, b))
            else -> listOf(Offset(l, t), Offset(rt, t), Offset(l, m), Offset(rt, m), Offset(l, b), Offset(rt, b))
        }
        dots.forEach { pos ->
            drawCircle(
                color = pipColor,
                radius = if (value == 1) r * 1.32f else r,
                center = pos
            )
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
