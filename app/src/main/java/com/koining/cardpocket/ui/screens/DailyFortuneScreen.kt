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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.R
import com.koining.cardpocket.data.AiChatClient
import com.koining.cardpocket.data.AiConfig
import com.koining.cardpocket.data.GeneratedFortune
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassPrimaryButton
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousDivider
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.LuminousTextField
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.launch
import java.time.DayOfWeek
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
    ICE_COMPASS,      // 晴空冰蓝 · 星芒罗盘
    SUNSET_PETAL,     // 晨光绯霞 · 曙光花瓣
    JADE_BLOOM,       // 薄荷青瓷 · 菱影玉兰
    IRIS_MOON,        // 丁香暮紫 · 弯月星辉
    CHAMPAGNE_WEAVE   // 暖金香槟 · 丝带光环
}

private data class FortuneCardBackStyle(
    val name: String,
    val gradientColors: List<Color>,
    val altGradientColors: List<Color>,
    val glowColor: Color,
    val ornamentColor: Color,
    val motif: FortuneMotif
)

private val FORTUNE_DECK_STYLES = listOf(
    FortuneCardBackStyle(
        name = "晴空冰蓝",
        gradientColors = listOf(Color(0xFF60A5FA), Color(0xFF3B82F6), Color(0xFF6366F1)),
        altGradientColors = listOf(Color(0xFF38BDF8), Color(0xFF2563EB), Color(0xFF4F46E5)),
        glowColor = Color(0xFFE0F2FE),
        ornamentColor = Color.White,
        motif = FortuneMotif.ICE_COMPASS
    ),
    FortuneCardBackStyle(
        name = "晨光绯霞",
        gradientColors = listOf(Color(0xFFFDA4AF), Color(0xFFF472B6), Color(0xFFFB7185)),
        altGradientColors = listOf(Color(0xFFFBBF24), Color(0xFFF472B6), Color(0xFFE11D48)),
        glowColor = Color(0xFFFFF1F2),
        ornamentColor = Color.White,
        motif = FortuneMotif.SUNSET_PETAL
    ),
    FortuneCardBackStyle(
        name = "薄荷青瓷",
        gradientColors = listOf(Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF0D9488)),
        altGradientColors = listOf(Color(0xFF5EEAD4), Color(0xFF14B8A6), Color(0xFF059669)),
        glowColor = Color(0xFFECFDF5),
        ornamentColor = Color.White,
        motif = FortuneMotif.JADE_BLOOM
    ),
    FortuneCardBackStyle(
        name = "丁香暮紫",
        gradientColors = listOf(Color(0xFFC4B5FD), Color(0xFF8B5CF6), Color(0xFF6366F1)),
        altGradientColors = listOf(Color(0xFFE879F9), Color(0xFFA855F7), Color(0xFF6366F1)),
        glowColor = Color(0xFFF5F3FF),
        ornamentColor = Color.White,
        motif = FortuneMotif.IRIS_MOON
    ),
    FortuneCardBackStyle(
        name = "暖金香槟",
        gradientColors = listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFD97706)),
        altGradientColors = listOf(Color(0xFFFED7AA), Color(0xFFFB923C), Color(0xFFD97706)),
        glowColor = Color(0xFFFFFBEB),
        ornamentColor = Color.White,
        motif = FortuneMotif.CHAMPAGNE_WEAVE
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

private fun dayOfWeekZh(dow: DayOfWeek): String = when (dow) {
    DayOfWeek.MONDAY -> "周一"
    DayOfWeek.TUESDAY -> "周二"
    DayOfWeek.WEDNESDAY -> "周三"
    DayOfWeek.THURSDAY -> "周四"
    DayOfWeek.FRIDAY -> "周五"
    DayOfWeek.SATURDAY -> "周六"
    DayOfWeek.SUNDAY -> "周日"
}

@Composable
fun DailyFortuneScreen(
    onBack: () -> Unit,
    aiConfig: AiConfig = AiConfig(),
    onOpenAiSettings: () -> Unit = {}
) {
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    val today = remember { LocalDate.now() }
    val todayStr = remember { today.toString() }
    val dayOfWeekLabel = remember { dayOfWeekZh(today.dayOfWeek) }
    val aiReady = aiConfig.enabled &&
        aiConfig.baseUrl.isNotBlank() &&
        aiConfig.apiKey.isNotBlank() &&
        aiConfig.modelName.isNotBlank()

    var drawSeed by remember { mutableIntStateOf(todayStr.hashCode()) }
    var deckThemeIndex by remember {
        mutableIntStateOf(abs(todayStr.hashCode()) % FORTUNE_DECK_STYLES.size)
    }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    // Cache AI-generated fortunes per (drawSeed, idx) to avoid redundant API calls
    val aiFortunes = remember { mutableStateMapOf<String, FortuneItem>() }
    var isGeneratingFortune by remember { mutableStateOf(false) }
    var fallbackNote by remember { mutableStateOf<String?>(null) }

    // AI interpretation & follow-up Q&A state
    var showInterpretPanel by remember { mutableStateOf(false) }
    var isInterpreting by remember { mutableStateOf(false) }
    var interpretText by remember { mutableStateOf<String?>(null) }
    var interpretError by remember { mutableStateOf<String?>(null) }
    var userQuestion by remember { mutableStateOf("") }

    val baseLocalFortunes = remember(drawSeed) {
        val rng = Random(drawSeed)
        FORTUNE_LIST.shuffled(rng).take(3)
    }
    val cardFortunes = baseLocalFortunes.mapIndexed { idx, local ->
        aiFortunes["$drawSeed-$idx"] ?: local
    }
    val deckStyle = FORTUNE_DECK_STYLES[deckThemeIndex % FORTUNE_DECK_STYLES.size]

    fun triggerAiInterpret(fortune: FortuneItem, question: String) {
        if (!aiReady || isInterpreting) return
        showInterpretPanel = true
        isInterpreting = true
        interpretError = null
        scope.launch {
            val res = AiChatClient.interpretFortune(
                config = aiConfig,
                fortune = GeneratedFortune(
                    level = fortune.level,
                    title = fortune.title,
                    quote = fortune.quote,
                    goodFor = fortune.goodFor,
                    avoid = fortune.avoid
                ),
                dateLabel = "$todayStr $dayOfWeekLabel",
                userQuestion = question
            )
            res.onSuccess { reply ->
                interpretText = reply
                interpretError = null
            }.onFailure { err ->
                interpretError = err.message ?: "解签失败，请稍后重试"
            }
            isInterpreting = false
        }
    }

    fun selectCard(idx: Int) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        selectedIndex = idx
        showInterpretPanel = false
        interpretText = null
        interpretError = null
        userQuestion = ""
        fallbackNote = null

        val cacheKey = "$drawSeed-$idx"
        if (aiReady && !aiFortunes.containsKey(cacheKey) && !isGeneratingFortune) {
            isGeneratingFortune = true
            val accentColor = baseLocalFortunes.getOrNull(idx)?.accent ?: Color(0xFF0066FF)
            scope.launch {
                val res = AiChatClient.generateDailyFortune(
                    config = aiConfig,
                    dateLabel = todayStr,
                    dayOfWeekLabel = dayOfWeekLabel
                )
                res.onSuccess { gen ->
                    aiFortunes[cacheKey] = FortuneItem(
                        level = gen.level,
                        title = gen.title,
                        quote = gen.quote,
                        goodFor = gen.goodFor,
                        avoid = gen.avoid,
                        accent = accentColor
                    )
                    fallbackNote = null
                }.onFailure { err ->
                    val reason = err.message?.trim()?.take(20)?.takeIf { it.isNotEmpty() }
                    fallbackNote = if (reason != null) {
                        "AI 暂不可用（$reason），已切换本地签文"
                    } else {
                        "AI 暂不可用，已切换本地签文"
                    }
                }
                isGeneratingFortune = false
            }
        }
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
                    .imePadding()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .statusBarsPadding()
                        .height(62.dp)
                )

                // Date + deck style + compact AI/Local source badge (tappable to AI settings)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$todayStr · ${deckStyle.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(
                                if (aiReady) Color(0xFF8B5CF6).copy(alpha = if (isDark) 0.22f else 0.12f)
                                else if (isDark) Color(0xFF2C2C2E) else Color(0xFFE6E6EC)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onOpenAiSettings() }
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (aiReady) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_daily_fortune),
                                contentDescription = null,
                                tint = Color(0xFF8B5CF6),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = if (aiReady) "AI 签文" else "本地签文",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = if (aiReady) Color(0xFF8B5CF6) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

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
                                        val colors = when (idx % 3) {
                                            0 -> deckStyle.gradientColors
                                            1 -> deckStyle.altGradientColors
                                            else -> deckStyle.gradientColors.reversed()
                                        }
                                        Brush.linearGradient(colors)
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
                                ) { selectCard(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (showFront) {
                                if (isPicked && isGeneratingFortune) {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .graphicsLayer { rotationY = 180f },
                                        strokeWidth = 2.dp,
                                        color = fortune.accent
                                    )
                                } else {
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
                            if (isGeneratingFortune) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 24.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "AI 正在为你生成今日签文...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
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
                                if (fallbackNote != null) {
                                    Text(
                                        text = fallbackNote.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Action pills row: AI 解签 + 换一组再抽
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (aiReady && !isGeneratingFortune) {
                            Row(
                                modifier = Modifier
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Color(0xFF8B5CF6).copy(alpha = if (isDark) 0.24f else 0.12f))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (!showInterpretPanel) {
                                            triggerAiInterpret(revealed, userQuestion)
                                        } else if (interpretText == null && !isInterpreting) {
                                            triggerAiInterpret(revealed, userQuestion)
                                        } else {
                                            showInterpretPanel = false
                                        }
                                    }
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_daily_fortune),
                                    contentDescription = null,
                                    tint = Color(0xFF8B5CF6),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (showInterpretPanel) "收起解签" else "AI 解签",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF8B5CF6)
                                )
                            }
                        }
                        LuminousPillButton(
                            text = "换一组再抽",
                            leadingIcon = Icons.Filled.Refresh,
                            height = 42.dp,
                            onClick = {
                                selectedIndex = null
                                showInterpretPanel = false
                                interpretText = null
                                interpretError = null
                                userQuestion = ""
                                fallbackNote = null
                                drawSeed = Random.nextInt()
                                deckThemeIndex = (deckThemeIndex + 1) % FORTUNE_DECK_STYLES.size
                            }
                        )
                    }

                    // Expandable AI interpretation + lightweight follow-up question card
                    if (showInterpretPanel && aiReady && !isGeneratingFortune) {
                        LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_daily_fortune),
                                        contentDescription = null,
                                        tint = Color(0xFF8B5CF6),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "AI 解签",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                when {
                                    isInterpreting -> {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = Color(0xFF8B5CF6)
                                            )
                                            Text(
                                                text = "正在结合今日签文解读...",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    interpretError != null -> {
                                        Text(
                                            text = interpretError.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFEF4444)
                                        )
                                    }

                                    interpretText != null -> {
                                        Text(
                                            text = interpretText.orEmpty(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 22.sp
                                        )
                                    }
                                }

                                LuminousDivider()

                                LuminousTextField(
                                    value = userQuestion,
                                    onValueChange = { userQuestion = it },
                                    label = "输入当下小困惑（可选）",
                                    onCard = true
                                )

                                LiquidGlassPrimaryButton(
                                    text = if (isInterpreting) "解读中..." else if (userQuestion.isBlank()) "重新解签" else "发送追问",
                                    height = 42.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { triggerAiInterpret(revealed, userQuestion) }
                                )
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(32.dp)
                )
            }
        }
    }
}

@Composable
private fun FortuneCardBackArtwork(style: FortuneCardBackStyle) {
    val line = style.ornamentColor
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Soft glossy glass highlight from upper-left
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(style.glowColor.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(w * 0.22f, h * 0.16f),
                radius = w * 0.95f
            ),
            radius = w * 0.95f,
            center = Offset(w * 0.22f, h * 0.16f)
        )

        // Subtle secondary glow behind center emblem
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.56f
            ),
            radius = w * 0.56f,
            center = Offset(cx, cy)
        )

        // Delicate hairline inner border
        val inset = 7.dp.toPx()
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    line.copy(alpha = 0.58f),
                    line.copy(alpha = 0.18f),
                    line.copy(alpha = 0.42f)
                )
            ),
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2, h - inset * 2),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )

        when (style.motif) {
            FortuneMotif.ICE_COMPASS -> {
                // Crisp 4-point star compass + delicate orbit ring
                val r = 22.dp.toPx()
                drawCircle(
                    color = line.copy(alpha = 0.30f),
                    radius = r * 1.15f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
                val star = Path().apply {
                    moveTo(cx, cy - r)
                    quadraticTo(cx + r * 0.16f, cy - r * 0.16f, cx + r, cy)
                    quadraticTo(cx + r * 0.16f, cy + r * 0.16f, cx, cy + r)
                    quadraticTo(cx - r * 0.16f, cy + r * 0.16f, cx - r, cy)
                    quadraticTo(cx - r * 0.16f, cy - r * 0.16f, cx, cy - r)
                    close()
                }
                drawPath(path = star, color = line.copy(alpha = 0.90f))
                drawCircle(
                    color = style.glowColor,
                    radius = 3.5.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }

            FortuneMotif.SUNSET_PETAL -> {
                // Layered soft translucent petals + pearl core
                val dist = 11.dp.toPx()
                val petalR = 12.dp.toPx()
                for (k in 0 until 6) {
                    val a = Math.toRadians((k * 60).toDouble())
                    drawCircle(
                        color = line.copy(alpha = 0.32f),
                        radius = petalR,
                        center = Offset(
                            cx + dist * cos(a).toFloat(),
                            cy + dist * sin(a).toFloat()
                        )
                    )
                }
                drawCircle(
                    color = line.copy(alpha = 0.92f),
                    radius = 6.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }

            FortuneMotif.JADE_BLOOM -> {
                // Modern layered nested diamond emblem
                listOf(28.dp.toPx() to 0.32f, 20.dp.toPx() to 0.56f, 11.dp.toPx() to 0.90f).forEach { (d, alpha) ->
                    val diamond = Path().apply {
                        moveTo(cx, cy - d)
                        lineTo(cx + d * 0.78f, cy)
                        lineTo(cx, cy + d)
                        lineTo(cx - d * 0.78f, cy)
                        close()
                    }
                    if (alpha > 0.8f) {
                        drawPath(path = diamond, color = line.copy(alpha = alpha))
                    } else {
                        drawPath(
                            path = diamond,
                            color = line.copy(alpha = alpha),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }
            }

            FortuneMotif.IRIS_MOON -> {
                // Minimalist glowing crescent moon + 3 twinkling dots
                val r = 18.dp.toPx()
                val moon = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            left = cx - r, top = cy - r, right = cx + r, bottom = cy + r
                        )
                    )
                }
                val cutout = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            left = cx - r * 0.42f, top = cy - r * 1.15f,
                            right = cx + r * 1.48f, bottom = cy + r * 0.78f
                        )
                    )
                }
                val crescent = Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, moon, cutout)
                drawPath(path = crescent, color = line.copy(alpha = 0.92f))
                drawCircle(color = line.copy(alpha = 0.85f), radius = 2.6.dp.toPx(), center = Offset(cx + 12.dp.toPx(), cy - 11.dp.toPx()))
                drawCircle(color = line.copy(alpha = 0.60f), radius = 1.8.dp.toPx(), center = Offset(cx + 19.dp.toPx(), cy - 2.dp.toPx()))
                drawCircle(color = line.copy(alpha = 0.72f), radius = 1.5.dp.toPx(), center = Offset(cx + 6.dp.toPx(), cy - 20.dp.toPx()))
            }

            FortuneMotif.CHAMPAGNE_WEAVE -> {
                // Clean interlocking double halo rings + center diamond glint
                val r = 15.dp.toPx()
                drawCircle(
                    color = line.copy(alpha = 0.46f),
                    radius = r,
                    center = Offset(cx, cy - 6.dp.toPx()),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawCircle(
                    color = line.copy(alpha = 0.46f),
                    radius = r,
                    center = Offset(cx, cy + 6.dp.toPx()),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawCircle(
                    color = line.copy(alpha = 0.92f),
                    radius = 4.2.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

