package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class FortuneItem(
    val level: String,
    val title: String,
    val quote: String,
    val goodFor: String,
    val avoid: String,
    val accent: Color
)

private enum class FortuneMotif {
    SUN_RAYS,     // 鎏金朱砂 · 旭日签
    MOON_CLOUD,   // 青黛靛蓝 · 星月签
    BAMBOO_DIAMOND, // 翠竹苍青 · 玲珑签
    LOTUS_PETAL,  // 黛紫霞烟 · 莲华签
    INK_SEAL      // 玄墨暖金 · 雅印签
}

private data class FortuneCardBackStyle(
    val name: String,
    val gradientColors: List<Color>,
    val ornamentColor: Color,
    val motif: FortuneMotif,
    val sealChar: String
)

private val FORTUNE_DECK_STYLES = listOf(
    FortuneCardBackStyle(
        name = "朱砂鎏金",
        gradientColors = listOf(Color(0xFF991B1B), Color(0xFFB91C1C), Color(0xFF7F1D1D)),
        ornamentColor = Color(0xFFFDE68A),
        motif = FortuneMotif.SUN_RAYS,
        sealChar = "吉"
    ),
    FortuneCardBackStyle(
        name = "青黛星月",
        gradientColors = listOf(Color(0xFF0F172A), Color(0xFF1E3A5F), Color(0xFF334155)),
        ornamentColor = Color(0xFFE0E7FF),
        motif = FortuneMotif.MOON_CLOUD,
        sealChar = "福"
    ),
    FortuneCardBackStyle(
        name = "翠竹苍青",
        gradientColors = listOf(Color(0xFF064E3B), Color(0xFF047857), Color(0xFF115E59)),
        ornamentColor = Color(0xFFD1FAE5),
        motif = FortuneMotif.BAMBOO_DIAMOND,
        sealChar = "安"
    ),
    FortuneCardBackStyle(
        name = "黛紫霞烟",
        gradientColors = listOf(Color(0xFF3B0764), Color(0xFF5B21B6), Color(0xFF6D28D9)),
        ornamentColor = Color(0xFFF3E8FF),
        motif = FortuneMotif.LOTUS_PETAL,
        sealChar = "顺"
    ),
    FortuneCardBackStyle(
        name = "玄墨暖金",
        gradientColors = listOf(Color(0xFF18181B), Color(0xFF27272A), Color(0xFF451A03)),
        ornamentColor = Color(0xFFFCD34D),
        motif = FortuneMotif.INK_SEAL,
        sealChar = "喜"
    )
)

private val FORTUNE_LIST = listOf(
    FortuneItem("上上签", "万事顺遂", "心有清风，所行皆坦途。", "推进搁置计划、主动联络老友", "过度纠结小事", Color(0xFFEC4899)),
    FortuneItem("上签", "恰逢其时", "慢一步也是节奏，稳一步自有回响。", "整理财务与账单、早睡一小时", "仓促做决定", Color(0xFF0066FF)),
    FortuneItem("顺心签", "轻装上阵", "把繁琐归档，把专注留给当下。", "断舍离旧物、清空待办", "熬夜刷手机", Color(0xFF10B981)),
    FortuneItem("上签", "小有所得", "认真对待每一件小事，惊喜会在拐角。", "记录灵感、奖励自己一杯热饮", "忽略身体信号", Color(0xFFF59E0B)),
    FortuneItem("中上签", "静待花开", "不必急于要答案，时间正在替你铺路。", "散步吹风、读几页书", "与他人盲目比较", Color(0xFF8B5CF6)),
    FortuneItem("上上签", "喜气盈门", "今天适合说出期待，好事正在靠近。", "表达感谢、尝试新路线", "把情绪闷在心里", Color(0xFFE11D48)),
    FortuneItem("顺心签", "张弛有度", "全力以赴也别忘了给身心留出余量。", "短暂放空、舒展肩颈", "连轴转不休息", Color(0xFF0EA5E9)),
    FortuneItem("上签", "峰回路转", "换个角度看难题，答案其实很近。", "请教他人思路、重写提纲", "钻牛角尖", Color(0xFF6366F1)),
    FortuneItem("中上签", "蓄势待发", "今天的每一点积累，都在为明天加分。", "复习笔记、做好预算", "临时抱佛脚", Color(0xFF059669)),
    FortuneItem("上签", "得偿所愿", "保持真诚与耐心，想要的会如期而至。", "沟通重要事项、提前出门", "拖延回复消息", Color(0xFF2563EB)),
    FortuneItem("顺心签", "知足常乐", "微小的确定感，最能治愈忙碌的一天。", "好好吃一顿饭、晒太阳", "冲动消费", Color(0xFFD97706)),
    FortuneItem("上上签", "吉星高照", "直觉很准的一天，放心跟着心意走。", "开启新习惯、拍一张生活照", "反复自我怀疑", Color(0xFFDB2777))
)

@Composable
fun DailyFortuneScreen(
    onBack: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    val todayStr = remember { LocalDate.now().toString() }
    var drawSeed by remember { mutableIntStateOf(todayStr.hashCode()) }
    var deckThemeIndex by remember {
        mutableIntStateOf(abs(todayStr.hashCode()) % FORTUNE_DECK_STYLES.size)
    }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    val cardFortunes = remember(drawSeed) {
        val rng = Random(drawSeed)
        FORTUNE_LIST.shuffled(rng).take(3)
    }
    val deckStyle = FORTUNE_DECK_STYLES[deckThemeIndex % FORTUNE_DECK_STYLES.size]

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = "每日一签",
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .statusBarsPadding()
                        .height(62.dp)
                )

                Text(
                    text = "$todayStr · ${deckStyle.name} · 点选一张卡片翻转抽签",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // 3-card selection row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    cardFortunes.forEachIndexed { idx, fortune ->
                        val isPicked = selectedIndex == idx
                        val flipRotation by animateFloatAsState(
                            targetValue = if (isPicked) 180f else 0f,
                            animationSpec = tween(520, easing = FastOutSlowInEasing),
                            label = "fortune_flip_$idx"
                        )
                        val showFront = flipRotation > 90f

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(140.dp)
                                .graphicsLayer {
                                    rotationY = flipRotation
                                    cameraDistance = 12f * density
                                }
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (showFront) {
                                        Brush.verticalGradient(
                                            listOf(
                                                fortune.accent.copy(alpha = if (isDark) 0.34f else 0.14f),
                                                if (isDark) Color(0xFF1C1C1E) else Color.White
                                            )
                                        )
                                    } else {
                                        Brush.linearGradient(deckStyle.gradientColors)
                                    }
                                )
                                .luminousContourGlow(
                                    shape = RoundedCornerShape(20.dp),
                                    isDark = isDark || !showFront,
                                    intensity = 0.85f,
                                    strokeWidth = 1.dp
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedIndex = idx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (showFront) {
                                Column(
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .graphicsLayer { rotationY = 180f },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = fortune.level,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = fortune.accent
                                    )
                                    Text(
                                        text = fortune.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                FortuneCardBackArtwork(style = deckStyle)
                            }
                        }
                    }
                }

                // Detailed revealed fortune card
                val revealed = selectedIndex?.let { cardFortunes.getOrNull(it) }
                if (revealed != null) {
                    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = revealed.level,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = revealed.accent
                            )
                            Text(
                                text = revealed.title,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = revealed.quote,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF10B981).copy(alpha = 0.10f))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "宜",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF10B981)
                                    )
                                    Text(
                                        text = revealed.goodFor,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFEF4444).copy(alpha = 0.10f))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "忌",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFEF4444)
                                    )
                                    Text(
                                        text = revealed.avoid,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    LuminousPillButton(
                        text = "换一组再抽",
                        leadingIcon = Icons.Filled.Refresh,
                        height = 42.dp,
                        onClick = {
                            selectedIndex = null
                            drawSeed = Random.nextInt()
                            deckThemeIndex = (deckThemeIndex + 1) % FORTUNE_DECK_STYLES.size
                        }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun FortuneCardBackArtwork(style: FortuneCardBackStyle) {
    val line = style.ornamentColor
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val inset = 8.dp.toPx()

            // Fine ornamental inner frame
            drawRoundRect(
                color = line.copy(alpha = 0.34f),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2, h - inset * 2),
                cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )

            // Corner ticks for tactile card-stock look
            val cornerInset = 13.dp.toPx()
            val dotR = 1.8.dp.toPx()
            listOf(
                Offset(cornerInset, cornerInset),
                Offset(w - cornerInset, cornerInset),
                Offset(cornerInset, h - cornerInset),
                Offset(w - cornerInset, h - cornerInset)
            ).forEach { pt ->
                drawCircle(color = line.copy(alpha = 0.55f), radius = dotR, center = pt)
            }

            when (style.motif) {
                FortuneMotif.SUN_RAYS -> {
                    val rInner = 20.dp.toPx()
                    val rOuter = 30.dp.toPx()
                    drawCircle(
                        color = line.copy(alpha = 0.38f),
                        radius = rInner,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    for (k in 0 until 8) {
                        val angle = Math.toRadians((k * 45).toDouble())
                        drawLine(
                            color = line.copy(alpha = 0.45f),
                            start = Offset(
                                cx + (rInner + 3.dp.toPx()) * cos(angle).toFloat(),
                                cy + (rInner + 3.dp.toPx()) * sin(angle).toFloat()
                            ),
                            end = Offset(
                                cx + rOuter * cos(angle).toFloat(),
                                cy + rOuter * sin(angle).toFloat()
                            ),
                            strokeWidth = 1.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                FortuneMotif.MOON_CLOUD -> {
                    val r = 22.dp.toPx()
                    drawCircle(
                        color = line.copy(alpha = 0.32f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    drawCircle(
                        color = line.copy(alpha = 0.22f),
                        radius = r + 7.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }

                FortuneMotif.BAMBOO_DIAMOND -> {
                    val d = 28.dp.toPx()
                    val diamond = Path().apply {
                        moveTo(cx, cy - d)
                        lineTo(cx + d * 0.82f, cy)
                        lineTo(cx, cy + d)
                        lineTo(cx - d * 0.82f, cy)
                        close()
                    }
                    drawPath(
                        path = diamond,
                        color = line.copy(alpha = 0.42f),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                FortuneMotif.LOTUS_PETAL -> {
                    val r = 19.dp.toPx()
                    for (k in 0 until 4) {
                        val a = Math.toRadians((k * 90 + 45).toDouble())
                        drawCircle(
                            color = line.copy(alpha = 0.24f),
                            radius = r * 0.72f,
                            center = Offset(
                                cx + r * 0.55f * cos(a).toFloat(),
                                cy + r * 0.55f * sin(a).toFloat()
                            ),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                    drawCircle(
                        color = line.copy(alpha = 0.42f),
                        radius = r * 0.92f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                FortuneMotif.INK_SEAL -> {
                    val boxS = 38.dp.toPx()
                    drawRoundRect(
                        color = line.copy(alpha = 0.52f),
                        topLeft = Offset(cx - boxS / 2f, cy - boxS / 2f),
                        size = Size(boxS, boxS),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }

        Text(
            text = style.sealChar,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = line.copy(alpha = 0.94f)
        )
    }
}

