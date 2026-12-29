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

private data class FloatingPop(
    val id: Long,
    val text: String,
    val xOffset: Float
)

private const val TOY_PREFS = "cardpocket_toy_prefs"
private const val KEY_FISH_COUNT = "wooden_fish_count"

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

private const val KEY_FISH_DAILY_PREFIX = "wooden_fish_daily_"
private const val KEY_FISH_ZEN_QUOTE = "wooden_fish_zen_quote"
private const val KEY_FISH_ZEN_DATE = "wooden_fish_zen_date"

private fun loadMonthMeritCounts(
    prefs: android.content.SharedPreferences,
    yearMonth: java.time.YearMonth
): Map<java.time.LocalDate, Int> {
    val map = mutableMapOf<java.time.LocalDate, Int>()
    for (day in 1..yearMonth.lengthOfMonth()) {
        val date = yearMonth.atDay(day)
        val c = prefs.getInt(KEY_FISH_DAILY_PREFIX + date.toString(), 0)
        if (c > 0) map[date] = c
    }
    return map
}

@Composable
private fun WoodenFishSection(
    isDark: Boolean,
    aiConfig: com.koining.cardpocket.data.AiConfig = com.koining.cardpocket.data.AiConfig()
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences(TOY_PREFS, Context.MODE_PRIVATE) }

    val today = remember { java.time.LocalDate.now() }
    val todayStr = remember(today) { today.toString() }
    val todayKey = remember(today) { KEY_FISH_DAILY_PREFIX + todayStr }
    val aiReady = remember(aiConfig) { com.koining.cardpocket.data.ToolsAiHelper.isAiReady(aiConfig) }

    var count by remember { mutableIntStateOf(prefs.getInt(KEY_FISH_COUNT, 0)) }
    var todayCount by remember { mutableIntStateOf(prefs.getInt(todayKey, 0)) }
    var displayedMonth by remember { mutableStateOf(java.time.YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }
    var monthCounts by remember(displayedMonth, todayCount) {
        mutableStateOf(loadMonthMeritCounts(prefs, displayedMonth))
    }

    var zenQuote by remember {
        val savedDate = prefs.getString(KEY_FISH_ZEN_DATE, null)
        val savedQuote = if (savedDate == todayStr) prefs.getString(KEY_FISH_ZEN_QUOTE, null) else null
        mutableStateOf(savedQuote.orEmpty())
    }
    var zenLoading by remember { mutableStateOf(false) }

    val fetchZenQuote: (Int, Int) -> Unit = { tCount, total ->
        if (!zenLoading) {
            if (aiReady) {
                zenLoading = true
                scope.launch {
                    val res = com.koining.cardpocket.data.ToolsAiHelper.generateWoodenFishZenQuote(
                        config = aiConfig,
                        todayCount = tCount,
                        totalCount = total
                    )
                    zenLoading = false
                    val next = res.getOrElse {
                        com.koining.cardpocket.data.ToolsAiHelper.pickLocalZenQuote(tCount + total)
                    }
                    zenQuote = next
                    prefs.edit()
                        .putString(KEY_FISH_ZEN_QUOTE, next)
                        .putString(KEY_FISH_ZEN_DATE, todayStr)
                        .apply()
                }
            } else {
                val next = com.koining.cardpocket.data.ToolsAiHelper.pickLocalZenQuote(tCount + total)
                zenQuote = next
                prefs.edit()
                    .putString(KEY_FISH_ZEN_QUOTE, next)
                    .putString(KEY_FISH_ZEN_DATE, todayStr)
                    .apply()
            }
        }
    }

    var showResetConfirm by remember { mutableStateOf(false) }
    val bodySquash = remember { Animatable(0f) }       // 0 = rest, 1 = struck compression
    val malletSwing = remember { Animatable(0f) }      // 0 = raised, 1 = touching crown
    val rippleAnim = remember { Animatable(0f) }       // 0..1 expanding sound ring
    val pops = remember { mutableStateListOf<FloatingPop>() }
    var popSeq by remember { mutableIntStateOf(0) }

    val meritPhrases = remember {
        listOf("功德 +1", "烦恼 -1", "平静 +1", "好运 +1", "松弛 +1")
    }
    val soundPlayer = remember { WoodenFishSoundPlayer() }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { soundPlayer.release() }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "累计功德",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$count",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "今日敲击",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$todayCount",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFB48148)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            soundPlayer.play()
                            count += 1
                            todayCount += 1
                            prefs.edit()
                                .putInt(KEY_FISH_COUNT, count)
                                .putInt(todayKey, todayCount)
                                .apply()
                            if (displayedMonth == java.time.YearMonth.from(today)) {
                                monthCounts = loadMonthMeritCounts(prefs, displayedMonth)
                            }
                            if (todayCount == 36 || todayCount % 108 == 0) {
                                fetchZenQuote(todayCount, count)
                            }

                            val phrase = meritPhrases[Random.nextInt(meritPhrases.size)]
                            val popId = System.nanoTime() + (popSeq++)
                            val xOff = (Random.nextFloat() - 0.5f) * 64f
                            pops.add(FloatingPop(popId, phrase, xOff))

                            // Realistic mallet strike down -> body compression -> rebound
                            scope.launch {
                                malletSwing.animateTo(
                                    1f,
                                    animationSpec = tween(durationMillis = 68, easing = FastOutSlowInEasing)
                                )
                                launch {
                                    bodySquash.snapTo(1f)
                                    bodySquash.animateTo(
                                        0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                                launch {
                                    rippleAnim.snapTo(0f)
                                    rippleAnim.animateTo(
                                        1f,
                                        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                                    )
                                }
                                malletSwing.animateTo(
                                    0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                            scope.launch {
                                delay(760L)
                                pops.removeAll { it.id == popId }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Expanding sound ripple ring emitted from strike crown
                    val rProgress = rippleAnim.value
                    if (rProgress > 0.01f && rProgress < 0.99f) {
                        Canvas(
                            modifier = Modifier
                                .size(220.dp)
                                .offset(x = (-10).dp, y = (-26).dp)
                        ) {
                            drawCircle(
                                color = Color(0xFFD6AD72).copy(alpha = (1f - rProgress) * 0.42f),
                                radius = (26.dp.toPx() + rProgress * 66.dp.toPx()),
                                center = Offset(size.width * 0.5f, size.height * 0.5f),
                                style = Stroke(width = (2.5f * (1f - rProgress)).dp.toPx().coerceAtLeast(0.5f))
                            )
                        }
                    }

                    // Non-flat 3D wood-grain wooden fish body
                    val squash = bodySquash.value
                    RealisticWoodenFishCanvas(
                        isDark = isDark,
                        modifier = Modifier
                            .size(width = 228.dp, height = 166.dp)
                            .offset(y = (22 + squash * 4.5f).dp)
                            .graphicsLayer {
                                scaleX = 1f + squash * 0.032f
                                scaleY = 1f - squash * 0.055f
                            }
                    )

                    // 3D wooden mallet ("棒棒糖槌") swinging from upper-right pivot to strike crown
                    val swingAngle = -24f + malletSwing.value * 31f // raised (-24°) -> impact (+7°)
                    WoodenMalletCanvas(
                        isDark = isDark,
                        modifier = Modifier
                            .size(width = 162.dp, height = 66.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = (-2).dp, y = 26.dp)
                            .graphicsLayer {
                                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.92f, 0.58f)
                                rotationZ = swingAngle
                            }
                    )

                    // Floating merit text rising from the crown strike point
                    pops.forEach { pop ->
                        val rise = remember(pop.id) { Animatable(0f) }
                        androidx.compose.runtime.LaunchedEffect(pop.id) {
                            rise.animateTo(1f, animationSpec = tween(720, easing = FastOutSlowInEasing))
                        }
                        Text(
                            text = pop.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFFE7C896) else Color(0xFF8C5F2C),
                            modifier = Modifier
                                .offset(x = pop.xOffset.dp, y = (-52 - rise.value * 58).dp)
                                .alpha(1f - rise.value)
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

        // Daily Zen Quote / De-stress whisper card (AI when enabled, silent local fallback)
        LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFE7C896) else Color(0xFF9C6B32),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (aiReady) "今日禅语 · AI" else "今日禅语",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (zenLoading) "生成中..." else if (zenQuote.isBlank()) "求一句" else "换一句",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (isDark) Color(0xFFE7C896) else Color(0xFF8C5F2C),
                        modifier = Modifier.clickable(enabled = !zenLoading) {
                            fetchZenQuote(todayCount.coerceAtLeast(1), count.coerceAtLeast(1))
                        }
                    )
                }
                Text(
                    text = zenQuote.ifBlank { "今日每满 36 / 108 次敲击自动生成一句寄语，也可轻点右上角「求一句」。" },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (zenQuote.isBlank()) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }

        // Daily merit calendar card
        MeritCalendarCard(
            yearMonth = displayedMonth,
            today = today,
            selectedDate = selectedDate,
            counts = monthCounts,
            isDark = isDark,
            onPrevMonth = {
                val prev = displayedMonth.minusMonths(1)
                displayedMonth = prev
                monthCounts = loadMonthMeritCounts(prefs, prev)
            },
            onNextMonth = {
                val next = displayedMonth.plusMonths(1)
                displayedMonth = next
                monthCounts = loadMonthMeritCounts(prefs, next)
            },
            onSelectDate = { d -> selectedDate = d }
        )
    }

    if (showResetConfirm) {
        LuminousConfirmBottomSheet(
            title = "重置木鱼计数？",
            message = "当前累计 $count 次，今日 $todayCount 次。重置后累计与今日计数将归零。",
            confirmText = "重置",
            isDestructive = true,
            onConfirm = {
                count = 0
                todayCount = 0
                prefs.edit()
                    .putInt(KEY_FISH_COUNT, 0)
                    .putInt(todayKey, 0)
                    .apply()
                monthCounts = loadMonthMeritCounts(prefs, displayedMonth)
                showResetConfirm = false
            },
            onDismissRequest = { showResetConfirm = false }
        )
    }
}

@Composable
private fun RealisticWoodenFishCanvas(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Soft ground ambient occlusion shadow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Black.copy(alpha = if (isDark) 0.52f else 0.18f),
                    Color.Transparent
                ),
                center = Offset(w * 0.44f, h * 0.90f),
                radius = w * 0.46f
            ),
            topLeft = Offset(w * 0.04f, h * 0.78f),
            size = Size(w * 0.80f, h * 0.22f)
        )

        // 2. Sculpted wooden fish teardrop silhouette with 3-lobed tail fin
        val bodyPath = androidx.compose.ui.graphics.Path().apply {
            // Start at front-left dome
            moveTo(w * 0.07f, h * 0.50f)
            // Upper sweeping crown curving to tail neck
            cubicTo(w * 0.07f, h * 0.10f, w * 0.42f, h * 0.04f, w * 0.64f, h * 0.22f)
            cubicTo(w * 0.75f, h * 0.31f, w * 0.82f, h * 0.40f, w * 0.87f, h * 0.42f)
            // Carved tail fin (top lobe, notch, mid lobe, notch, lower lobe)
            lineTo(w * 0.94f, h * 0.36f)
            quadraticTo(w * 0.96f, h * 0.43f, w * 0.91f, h * 0.47f)
            lineTo(w * 0.97f, h * 0.51f)
            quadraticTo(w * 0.96f, h * 0.57f, w * 0.90f, h * 0.59f)
            lineTo(w * 0.93f, h * 0.66f)
            quadraticTo(w * 0.88f, h * 0.65f, w * 0.84f, h * 0.61f)
            // Underside sweeping back to front-left dome
            cubicTo(w * 0.76f, h * 0.74f, w * 0.58f, h * 0.90f, w * 0.36f, h * 0.90f)
            cubicTo(w * 0.16f, h * 0.90f, w * 0.07f, h * 0.72f, w * 0.07f, h * 0.50f)
            close()
        }

        val highlightColor = if (isDark) Color(0xFFDFC092) else Color(0xFFF3E2C5)
        val midColor = if (isDark) Color(0xFFA97B48) else Color(0xFFD9BA8C)
        val deepColor = if (isDark) Color(0xFF6B4724) else Color(0xFFA47949)
        val grainColor = if (isDark) Color(0xFF5A391B).copy(alpha = 0.28f) else Color(0xFF9C7242).copy(alpha = 0.22f)

        // Base 3D radial wood body fill
        drawPath(
            path = bodyPath,
            brush = Brush.radialGradient(
                colors = listOf(highlightColor, midColor, deepColor),
                center = Offset(w * 0.36f, h * 0.26f),
                radius = w * 0.72f
            )
        )

        // Subtle curved wood-grain rings clipped to body silhouette
        val grainPaths = listOf(
            listOf(0.10f to 0.32f, 0.38f to 0.16f, 0.72f to 0.34f),
            listOf(0.08f to 0.42f, 0.40f to 0.26f, 0.79f to 0.44f),
            listOf(0.09f to 0.54f, 0.42f to 0.40f, 0.84f to 0.52f),
            listOf(0.12f to 0.68f, 0.42f to 0.62f, 0.78f to 0.62f),
            listOf(0.18f to 0.79f, 0.44f to 0.76f, 0.70f to 0.72f),
            listOf(0.24f to 0.20f, 0.46f to 0.14f, 0.68f to 0.28f)
        )
        clipPath(bodyPath) {
            grainPaths.forEachIndexed { idx, pts ->
                val gp = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * pts[0].first, h * pts[0].second)
                    quadraticTo(
                        w * pts[1].first, h * pts[1].second,
                        w * pts[2].first, h * pts[2].second
                    )
                }
                drawPath(
                    path = gp,
                    color = grainColor,
                    style = Stroke(width = (1.1f + (idx % 2) * 0.6f).dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Soft lower underside rim bounce light / shadow
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = if (isDark) 0.32f else 0.18f))
                ),
                topLeft = Offset(w * 0.04f, h * 0.62f),
                size = Size(w * 0.82f, h * 0.34f)
            )

            // Warm top crown specular sheen where mallet strikes
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = if (isDark) 0.26f else 0.46f), Color.Transparent),
                    center = Offset(w * 0.34f, h * 0.24f),
                    radius = w * 0.24f
                ),
                topLeft = Offset(w * 0.14f, h * 0.10f),
                size = Size(w * 0.44f, h * 0.24f)
            )
        }

        // Tail collar crease for sculpted depth
        drawPath(
            path = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.83f, h * 0.41f)
                quadraticTo(w * 0.80f, h * 0.51f, w * 0.83f, h * 0.61f)
            },
            color = deepColor.copy(alpha = 0.55f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // 3. Carved dark inner acoustic slit & rounded teardrop resonance cavity
        val slitPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.09f, h * 0.48f)
            cubicTo(w * 0.26f, h * 0.58f, w * 0.48f, h * 0.60f, w * 0.62f, h * 0.53f)
            // Rounded sound hole pocket on the right
            cubicTo(w * 0.69f, h * 0.49f, w * 0.72f, h * 0.57f, w * 0.68f, h * 0.63f)
            cubicTo(w * 0.64f, h * 0.69f, w * 0.52f, h * 0.66f, w * 0.34f, h * 0.62f)
            cubicTo(w * 0.20f, h * 0.58f, w * 0.11f, h * 0.53f, w * 0.09f, h * 0.48f)
            close()
        }
        // Subtle light lower lip bevel (carved thickness)
        drawPath(
            path = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.10f, h * 0.51f)
                cubicTo(w * 0.27f, h * 0.61f, w * 0.50f, h * 0.66f, w * 0.67f, h * 0.67f)
            },
            color = highlightColor.copy(alpha = 0.45f),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
        // Deep dark hollow inside
        drawPath(
            path = slitPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0A0604), Color(0xFF23150C))
            )
        )
        // Soft body contour outline
        drawPath(
            path = bodyPath,
            color = deepColor.copy(alpha = 0.42f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
private fun WoodenMalletCanvas(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val headCenter = Offset(w * 0.20f, h * 0.48f)
        val headRadius = h * 0.38f

        val handleLight = if (isDark) Color(0xFFE7CA9B) else Color(0xFFF3E1C1)
        val handleMid = if (isDark) Color(0xFFB58650) else Color(0xFFD5B380)
        val handleDark = if (isDark) Color(0xFF704B27) else Color(0xFFA07544)

        // Tapered wooden handle (3D cylindrical vertical shading)
        val handlePath = androidx.compose.ui.graphics.Path().apply {
            moveTo(headCenter.x + headRadius * 0.72f, headCenter.y - 4.5.dp.toPx())
            lineTo(w * 0.94f, headCenter.y - 3.dp.toPx())
            quadraticTo(w * 0.98f, headCenter.y, w * 0.94f, headCenter.y + 3.dp.toPx())
            lineTo(headCenter.x + headRadius * 0.72f, headCenter.y + 4.5.dp.toPx())
            close()
        }
        drawPath(
            path = handlePath,
            brush = Brush.verticalGradient(
                colors = listOf(handleLight, handleMid, handleDark),
                startY = headCenter.y - 5.dp.toPx(),
                endY = headCenter.y + 5.dp.toPx()
            )
        )

        // Subtle shadow beneath mallet head
        drawCircle(
            color = Color.Black.copy(alpha = if (isDark) 0.32f else 0.14f),
            radius = headRadius * 0.94f,
            center = Offset(headCenter.x + 2.dp.toPx(), headCenter.y + 3.dp.toPx())
        )
        // 3D sphere-shaded round wooden mallet head
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (isDark) Color(0xFFF0D7AC) else Color(0xFFFAF0DB),
                    handleMid,
                    handleDark
                ),
                center = Offset(headCenter.x - headRadius * 0.32f, headCenter.y - headRadius * 0.34f),
                radius = headRadius * 1.45f
            ),
            radius = headRadius,
            center = headCenter
        )
    }
}

@Composable
private fun MeritCalendarCard(
    yearMonth: java.time.YearMonth,
    today: java.time.LocalDate,
    selectedDate: java.time.LocalDate,
    counts: Map<java.time.LocalDate, Int>,
    isDark: Boolean,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (java.time.LocalDate) -> Unit
) {
    val monthTotal = counts.values.sum()
    val firstDay = yearMonth.atDay(1)
    // Sunday = 0 .. Saturday = 6
    val leadingBlanks = firstDay.dayOfWeek.value % 7
    val daysInMonth = yearMonth.lengthOfMonth()
    val selectedCount = counts[selectedDate] ?: 0
    val accent = if (isDark) Color(0xFFE7C896) else Color(0xFFB48148)

    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    androidx.compose.material3.IconButton(
                        onClick = onPrevMonth,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.ChevronLeft,
                            contentDescription = "上个月",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${yearMonth.year}年${yearMonth.monthValue}月",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    androidx.compose.material3.IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight,
                            contentDescription = "下个月",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Text(
                    text = "本月 $monthTotal 次",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = accent
                )
            }

            // Weekday labels
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("日", "一", "二", "三", "四", "五", "六").forEach { label ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Calendar grid
            val cells = List(leadingBlanks) { null } + (1..daysInMonth).map { yearMonth.atDay(it) }
            val paddedCells = if (cells.size % 7 == 0) cells else cells + List(7 - cells.size % 7) { null }
            paddedCells.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    week.forEach { date ->
                        if (date == null) {
                            Spacer(modifier = Modifier.weight(1f).height(44.dp))
                        } else {
                            val dayCount = counts[date] ?: 0
                            val isToday = date == today
                            val isSelected = date == selectedDate
                            val heatAlpha = when {
                                dayCount <= 0 -> 0f
                                dayCount < 10 -> 0.14f
                                dayCount < 30 -> 0.24f
                                dayCount < 100 -> 0.36f
                                else -> 0.50f
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            heatAlpha > 0f -> accent.copy(alpha = heatAlpha)
                                            isSelected -> if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.04f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onSelectDate(date) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${date.dayOfMonth}",
                                        fontSize = 12.sp,
                                        fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isToday) accent else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (dayCount > 0) {
                                        Text(
                                            text = if (dayCount > 999) "999+" else "$dayCount",
                                            fontSize = 9.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isDark) Color(0xFFF3E2C5) else Color(0xFF7B5124)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "${selectedDate.monthValue}月${selectedDate.dayOfMonth}日 · 敲击 $selectedCount 次",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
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
        val cubeHalfWorld = 0.16f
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
