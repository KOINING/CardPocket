package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import kotlin.random.Random

private data class FortuneItem(
    val level: String,
    val title: String,
    val quote: String,
    val goodFor: String,
    val avoid: String,
    val accent: Color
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
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    val cardFortunes = remember(drawSeed) {
        val rng = Random(drawSeed)
        FORTUNE_LIST.shuffled(rng).take(3)
    }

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
                    text = "$todayStr · 点选一张卡片翻转抽签",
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
                                .height(132.dp)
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
                                        Brush.linearGradient(
                                            listOf(Color(0xFF1E3A8A), Color(0xFF4F46E5), Color(0xFFEC4899))
                                        )
                                    }
                                )
                                .luminousContourGlow(
                                    shape = RoundedCornerShape(20.dp),
                                    isDark = isDark || !showFront,
                                    intensity = 0.9f,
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
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "抽签",
                                    tint = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier.size(28.dp)
                                )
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
                                text = "「${revealed.quote}」",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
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
                        }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
