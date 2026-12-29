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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.res.vectorResource
import com.koining.cardpocket.R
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
import kotlin.random.Random
import kotlinx.coroutines.delay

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
internal fun WoodenFishSection(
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
    var zenRefreshSeq by remember { mutableIntStateOf(0) }

    val nextDistinctLocalQuote: (Int) -> String = { seedBase ->
        val candidate = com.koining.cardpocket.data.ToolsAiHelper.pickLocalZenQuote(seedBase)
        if (candidate == zenQuote) {
            com.koining.cardpocket.data.ToolsAiHelper.pickLocalZenQuote(seedBase + 1)
        } else {
            candidate
        }
    }

    val fetchZenQuote: (Int, Int) -> Unit = { tCount, total ->
        if (!zenLoading) {
            val seq = ++zenRefreshSeq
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
                        nextDistinctLocalQuote(tCount + total + seq)
                    }
                    zenQuote = next
                    prefs.edit()
                        .putString(KEY_FISH_ZEN_QUOTE, next)
                        .putString(KEY_FISH_ZEN_DATE, todayStr)
                        .apply()
                }
            } else {
                val next = nextDistinctLocalQuote(tCount + total + seq)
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
                            imageVector = androidx.compose.ui.graphics.vector.ImageVector.vectorResource(id = R.drawable.ic_zen_lotus),
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFE7C896) else Color(0xFF9C6B32),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "今日禅语",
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
                        modifier = Modifier
                            .clip(RoundedCornerShape(com.koining.cardpocket.ui.components.LuminousRadius.Chip))
                            .clickable(enabled = !zenLoading) {
                                fetchZenQuote(todayCount.coerceAtLeast(1), count.coerceAtLeast(1))
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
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
