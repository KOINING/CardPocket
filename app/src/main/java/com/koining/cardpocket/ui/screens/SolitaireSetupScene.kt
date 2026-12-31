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
// 2. RUN SETUP SCENE (Choose Starter Deck)
// =========================================================================
@Composable
internal fun SolitaireSetupScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    cardBackColor: Color,
    feltTopColor: Color,
    selectedDeck: SolitaireRoguelikeEngine.StarterDeck,
    limitReshuffles: Boolean,
    onToggleLimitReshuffles: () -> Unit,
    onSelectDeck: (SolitaireRoguelikeEngine.StarterDeck) -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    val listScroll = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (listScroll.value / 72f).coerceIn(0f, 1f) }
    }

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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onBack)
                Text("选择起始牌组", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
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
            SolitaireRoguelikeEngine.StarterDeck.entries.forEach { deck ->
                val active = selectedDeck == deck
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(if (active) 8.dp else 2.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (active) Color(0xFF1F2422) else Color.White.copy(alpha = 0.90f))
                        .border(if (active) 2.dp else 0.dp, SolitaireGlowYellow, RoundedCornerShape(18.dp))
                        .clickable { onSelectDeck(deck) }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SolitaireBlueCardBack(
                        modifier = Modifier.width(46.dp).height(64.dp),
                        stackLayers = 1,
                        backColor = cardBackColor
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = deck.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (active) Color.White else Color(0xFF1F2422)
                        )
                        Text(
                            text = deck.desc,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = if (active) Color.White.copy(alpha = 0.78f) else Color(0xFF57534E)
                        )
                    }
                }
            }

            // Optional challenge rule toggle: limit free reshuffles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .border(
                        width = if (limitReshuffles) 1.2.dp else 0.dp,
                        color = if (limitReshuffles) SolitaireGlowYellow else Color.Transparent,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable(onClick = onToggleLimitReshuffles)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("挑战规则：限制重洗", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("每关前 2 次重洗免费，之后每次递增 1 金币（1、2、3…）", fontSize = 10.sp, color = Color.White.copy(alpha = 0.72f))
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (limitReshuffles) SolitaireGlowYellow else Color.White.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (limitReshuffles) "已开启" else "未开启",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (limitReshuffles) SolitaireInkDark else Color.White
                    )
                }
            }

            // Active meta bonuses summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.22f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("初始技能槽 ${meta.maxPerkSlots}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("初始变色 ${meta.starterFlips}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("初始金币 ${meta.starterCoins}", fontSize = 11.sp, color = SolitaireGlowYellow, fontWeight = FontWeight.SemiBold)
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
                subtitle = "使用「${selectedDeck.title}」挑战第 1 关",
                bg = Color(0xFF1F2422),
                accent = SolitaireGlowYellow,
                onClick = onStart
            )
        }
    }
}
