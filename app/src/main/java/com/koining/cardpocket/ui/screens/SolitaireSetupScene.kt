package com.koining.cardpocket.ui.screens
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.koining.cardpocket.R
import com.koining.cardpocket.data.SolitaireBgmPlayer
import com.koining.cardpocket.data.SolitaireBgmTrack
import com.koining.cardpocket.data.ClassicSolitaireEngine
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.data.SolitaireSfx
import com.koining.cardpocket.data.SolitaireSfxPlayer
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// =========================================================================
// 2. RUN SETUP SCENE (Choose Starter Deck & Extensible Challenge Rules)
// =========================================================================
private data class SetupChallengeRule(
    val id: String,
    val title: String,
    val shortTag: String,
    val desc: String,
    val enabled: Boolean,
    val onToggle: () -> Unit
)

@Composable
internal fun SolitaireSetupScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    cardBackColor: Color,
    feltTopColor: Color,
    selectedDeck: SolitaireRoguelikeEngine.StarterDeck,
    limitReshuffles: Boolean,
    onToggleLimitReshuffles: () -> Unit,
    onSelectDeck: (SolitaireRoguelikeEngine.StarterDeck) -> Unit,
    customSeed: String = "",
    onCustomSeedChange: (String) -> Unit = {},
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    val listScroll = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (listScroll.value / 72f).coerceIn(0f, 1f) }
    }
    val haptic = LocalHapticFeedback.current
    var showRulesSheet by remember { mutableStateOf(false) }

    val challengeRules = listOf(
        SetupChallengeRule(
            id = "limit_reshuffles",
            title = "限制重洗",
            shortTag = "限制重洗",
            desc = "每关前 2 次重洗免费，之后每次递增 1 金币（1、2、3…）",
            enabled = limitReshuffles,
            onToggle = onToggleLimitReshuffles
        )
    )
    val activeRules = challengeRules.filter { it.enabled }

    BackHandler(enabled = showRulesSheet) {
        showRulesSheet = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { listScroll.value },
            tintColor = feltTopColor,
            modifier = Modifier.fillMaxSize(),
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .stableStatusBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onBack)
                        Text("选择起始牌组", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                    // Top-bar right entry for extensible Challenge Rules
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (activeRules.isNotEmpty()) Color.Black.copy(alpha = 0.34f)
                                else Color.Black.copy(alpha = 0.20f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (activeRules.isNotEmpty()) SolitaireGlowYellow.copy(alpha = 0.65f)
                                else Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showRulesSheet = true
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = if (activeRules.isNotEmpty()) "◆" else "◇",
                            fontSize = 10.sp,
                            color = if (activeRules.isNotEmpty()) SolitaireGlowYellow else Color.White.copy(alpha = 0.55f)
                        )
                        Text(
                            text = "挑战",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeRules.isNotEmpty()) Color.White else Color.White.copy(alpha = 0.72f),
                            softWrap = false
                        )
                        if (activeRules.isNotEmpty()) {
                            Text(
                                text = "${activeRules.size}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = SolitaireGlowYellow,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        ) {
            // Scrollable full-bleed deck list
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(listScroll)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .stableStatusBarsPadding()
                        .height(66.dp)
                )

                // Slim above-the-fold active Challenge Rules summary strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.20f))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showRulesSheet = true
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (activeRules.isNotEmpty()) SolitaireGlowYellow
                                else Color.White.copy(alpha = 0.30f)
                            )
                    )
                    Text(
                        text = if (activeRules.isNotEmpty()) {
                            "已启挑战：${activeRules.joinToString(" · ") { it.shortTag }}"
                        } else {
                            "挑战规则：未开启（标准模式）"
                        },
                        modifier = Modifier.weight(1f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (activeRules.isNotEmpty()) Color.White.copy(alpha = 0.92f)
                        else Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "配置 ›",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activeRules.isNotEmpty()) SolitaireGlowYellow else Color.White.copy(alpha = 0.72f),
                        softWrap = false
                    )
                }

                LaunchedEffect(selectedDeck, meta.metaCoins, meta.discoveredPerks.size) {
                    if (!SolitaireRoguelikeEngine.isDeckUnlocked(selectedDeck, meta)) {
                        onSelectDeck(SolitaireRoguelikeEngine.StarterDeck.CLASSIC)
                    }
                }

                SolitaireRoguelikeEngine.StarterDeck.entries.forEach { deck ->
                    val unlocked = SolitaireRoguelikeEngine.isDeckUnlocked(deck, meta)
                    val reqRank = SolitaireRoguelikeEngine.requiredRankForDeck(deck)
                    val active = unlocked && selectedDeck == deck
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(if (active) 8.dp else 2.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                when {
                                    active -> Color(0xFF1F2422)
                                    unlocked -> Color.White.copy(alpha = 0.90f)
                                    else -> Color.White.copy(alpha = 0.56f)
                                }
                            )
                            .border(if (active) 2.dp else 0.dp, SolitaireGlowYellow, RoundedCornerShape(18.dp))
                            .clickable(enabled = unlocked) { onSelectDeck(deck) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SolitaireBlueCardBack(
                            modifier = Modifier.width(46.dp).height(64.dp),
                            stackLayers = 1,
                            backColor = if (unlocked) cardBackColor else Color(0xFF6B7280)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = deck.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        active -> Color.White
                                        unlocked -> Color(0xFF1F2422)
                                        else -> Color(0xFF57534E)
                                    }
                                )
                                if (!unlocked) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF1F2422).copy(alpha = 0.80f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Lv.$reqRank 解锁",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SolitaireGlowYellow
                                        )
                                    }
                                }
                            }
                            Text(
                                text = deck.desc,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = when {
                                    active -> Color.White.copy(alpha = 0.78f)
                                    unlocked -> Color(0xFF57534E)
                                    else -> Color(0xFF78716C)
                                }
                            )
                        }
                    }
                }

                // Royal XP Rank & fair-start baseline summary
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.22f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Lv.${meta.xpRank} ${meta.xpRankTitle}", fontSize = 11.sp, color = SolitaireGlowYellow, fontWeight = FontWeight.Bold)
                    Text("公平开局 5槽·3牌·6金", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("${meta.metaCoins} XP", fontSize = 11.sp, color = SolitaireGlowYellow, fontWeight = FontWeight.SemiBold)
                }

                // Optional Seed code input for reproducible runs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.24f))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "种子码",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireGlowYellow
                    )
                    androidx.compose.foundation.text.BasicTextField(
                        value = customSeed,
                        onValueChange = { raw ->
                            onCustomSeedChange(SolitaireRoguelikeEngine.normalizeSeedCode(raw))
                        },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(SolitaireGlowYellow),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            if (customSeed.isEmpty()) {
                                Text(
                                    text = "留空随机 · 输入种子码复现同局",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.45f)
                                )
                            }
                            innerTextField()
                        }
                    )
                    if (customSeed.isNotEmpty()) {
                        Text(
                            text = "清空",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .clickable { onCustomSeedChange("") }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(104.dp)
                )
            }

            // Floating bottom Start button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                LobbyPrimaryButton(
                    title = "发牌开局",
                    subtitle = if (activeRules.isNotEmpty()) {
                        "使用「${selectedDeck.title}」· 已启 ${activeRules.size} 项挑战"
                    } else {
                        "使用「${selectedDeck.title}」挑战第 1 关"
                    },
                    bg = Color(0xFF1F2422),
                    accent = SolitaireGlowYellow,
                    onClick = onStart
                )
            }
        }

        // Extensible Challenge Rules Bottom Sheet Overlay
        AnimatedVisibility(
            visible = showRulesSheet,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(50f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showRulesSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF28121B), Color(0xFF180B11))
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Handle bar
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.24f))
                    )

                    // Sheet header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "挑战规则",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${activeRules.size}/${challengeRules.size}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (activeRules.isNotEmpty()) SolitaireGlowYellow
                                    else Color.White.copy(alpha = 0.50f)
                                )
                            }
                            Text(
                                text = "自由勾选本局生效的挑战词条，随时可调",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.62f)
                            )
                        }
                    }

                    // Scrollable rules list (scales smoothly from 1 to 10+ rules)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        challengeRules.forEach { rule ->
                            val thumbOffset by animateFloatAsState(
                                targetValue = if (rule.enabled) 1f else 0f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
                                label = "rule_toggle_${rule.id}"
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (rule.enabled) Color.White.copy(alpha = 0.09f)
                                        else Color.White.copy(alpha = 0.04f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (rule.enabled) SolitaireGlowYellow.copy(alpha = 0.70f)
                                        else Color.White.copy(alpha = 0.10f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        rule.onToggle()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = rule.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (rule.enabled) SolitaireGlowYellow else Color.White
                                    )
                                    Text(
                                        text = rule.desc,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                }
                                // Sleek horizontal switch
                                Box(
                                    modifier = Modifier
                                        .width(44.dp)
                                        .height(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (rule.enabled) SolitaireGlowYellow
                                            else Color.White.copy(alpha = 0.20f)
                                        )
                                        .padding(3.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = (20f * thumbOffset).dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (rule.enabled) SolitaireInkDark else Color.White
                                            )
                                    )
                                }
                            }
                        }
                    }

                    // Footer action
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SolitaireGlowYellow)
                            .clickable { showRulesSheet = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "完成",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireInkDark
                        )
                    }
                }
            }
        }
    }
}
