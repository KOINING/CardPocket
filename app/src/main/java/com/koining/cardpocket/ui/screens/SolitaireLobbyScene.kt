package com.koining.cardpocket.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.koining.cardpocket.R
import com.koining.cardpocket.data.SolitaireRoguelikeEngine

/**
 * Minimalist solitaire(ish)-inspired Lobby scene directly on the global tabletop theme:
 * - Single-row top bar: Back + Theme on left; Best Stage + clickable black Lv.N circle on right.
 * - Breathing center Hero: large frameless King icon + "接龙奇旅" + 4 suit icons.
 * - Clean bottom dock: optional Continue pill above a 4-button row [⚙] [📖] [▶ 开始] [👤].
 */
@Composable
internal fun SolitaireLobbyScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    cardBackColor: Color,
    hasSavedRun: Boolean,
    savedStage: Int,
    savedCoins: Int,
    onContinue: () -> Unit,
    onNewRun: () -> Unit,
    onDaily: () -> Unit,
    onOpenSolidex: () -> Unit,
    onOpenCollection: () -> Unit = onOpenSolidex,
    hasUnseenCollection: Boolean = false,
    onOpenUpgrades: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenTheme: () -> Unit,
    bgmMuted: Boolean,
    onOpenMusic: () -> Unit,
    onOpenRules: () -> Unit,
    onExit: () -> Unit,
    onOpenClassic: () -> Unit = {},
    classicWins: Int = 0,
    activeProfileSlot: Int = 1,
    onOpenProfile: () -> Unit = {}
) {
    var showLobbySettings by remember { mutableStateOf(false) }

    BackHandler(enabled = showLobbySettings) {
        showLobbySettings = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Single-row minimalist top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LobbyIconPill(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        desc = "返回",
                        onClick = onExit
                    )
                    LobbyIconPill(
                        icon = Icons.Filled.Palette,
                        desc = "外观主题",
                        onClick = onOpenTheme
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Best stage pill
                    Row(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.24f))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_solitaire_crown),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "最高第${meta.bestStage}关",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            softWrap = false
                        )
                    }

                    // Black circular Royal Level badge (opens Royal Upgrades / Rank)
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFF14171A))
                            .border(1.5.dp, SolitaireGlowYellow.copy(alpha = 0.85f), CircleShape)
                            .clickable(onClick = onOpenUpgrades),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Lv",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.70f),
                                lineHeight = 8.sp
                            )
                            Text(
                                text = "${meta.xpRank}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = SolitaireGlowYellow,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }
            }

            // 2. Center Hero — frameless King emblem + title + 4 suit icons
            Column(
                modifier = Modifier.padding(bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_game_solitaire),
                    contentDescription = "接龙奇旅",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(108.dp)
                )
                Text(
                    text = "接龙奇旅",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("♠", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.90f))
                    Text("♥", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5C77))
                    Text("♣", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.90f))
                    Text("♦", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5C77))
                }
            }

            // 3. Minimalist Bottom Dock
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Sleek floating Continue pill when an active saved run exists
                if (hasSavedRun) {
                    val continueInteraction = remember { MutableInteractionSource() }
                    val continuePressed by continueInteraction.collectIsPressedAsState()
                    val continueScale by animateFloatAsState(
                        targetValue = if (continuePressed) 0.96f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
                        label = "lobby_continue_press"
                    )
                    Row(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = continueScale
                                scaleY = continueScale
                            }
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFF1A1E24).copy(alpha = 0.92f))
                            .border(1.2.dp, SolitaireGlowYellow.copy(alpha = 0.72f), CircleShape)
                            .clickable(
                                interactionSource = continueInteraction,
                                indication = null,
                                onClick = onContinue
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = SolitaireGlowYellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "继续闯关",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "第 $savedStage 关 · $savedCoins 金",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SolitaireGlowYellow.copy(alpha = 0.90f),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Single 4-button dock: [⚙] [📖] [▶ 开始] [👤 P1]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Settings (Audio + Rules + Achievements)
                    LobbyDockCircleButton(
                        icon = Icons.Filled.Settings,
                        desc = "设置与更多",
                        onClick = { showLobbySettings = true }
                    )

                    // Collection (Solidex + Deck/Item collection)
                    Box {
                        LobbyDockCircleButton(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            desc = "图鉴收藏",
                            onClick = onOpenCollection
                        )
                        if (hasUnseenCollection) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-1).dp, y = 1.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF4D6D))
                                    .border(1.5.dp, Color.White, CircleShape)
                            )
                        }
                    }

                    // Primary Start Pill -> opens Horizontal Deck Carousel (Starter Decks + Daily + Classic)
                    val playInteraction = remember { MutableInteractionSource() }
                    val playPressed by playInteraction.collectIsPressedAsState()
                    val playScale by animateFloatAsState(
                        targetValue = if (playPressed) 0.96f else 1f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
                        label = "lobby_play_press"
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .graphicsLayer {
                                scaleX = playScale
                                scaleY = playScale
                            }
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFF1F2422))
                            .border(1.5.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(
                                interactionSource = playInteraction,
                                indication = null,
                                onClick = onNewRun
                            ),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = SolitaireGlowYellow,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "开始",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }

                    // Profile Slot Button with P1/P2/P3 badge
                    Box {
                        LobbyDockCircleButton(
                            icon = Icons.Filled.Person,
                            desc = "存档配置",
                            onClick = onOpenProfile
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 2.dp, y = 2.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF14171A))
                                .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "P$activeProfileSlot",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                color = SolitaireGlowYellow,
                                lineHeight = 9.sp
                            )
                        }
                    }
                }
            }
        }

        // Lightweight Lobby Settings Sheet (Audio, Rules, Achievements)
        AnimatedVisibility(
            visible = showLobbySettings,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(40f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showLobbySettings = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .background(Color(0xFF171A21))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.24f))
                    )
                    Text(
                        text = "设置与更多",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.055f))
                    ) {
                        LobbySettingsSheetRow(
                            icon = Icons.Filled.Palette,
                            title = "外观主题",
                            subtitle = "切换牌桌绒布风格与卡背配色",
                            onClick = {
                                showLobbySettings = false
                                onOpenTheme()
                            }
                        )
                        LobbySettingsSheetDivider()
                        LobbySettingsSheetRow(
                            icon = if (bgmMuted) Icons.Filled.MusicOff else Icons.Filled.MusicNote,
                            title = "音乐与音效",
                            subtitle = if (bgmMuted) "背景音乐已静音 · 点击调整音量与曲目" else "调整背景音乐、音效与对局节奏",
                            onClick = {
                                showLobbySettings = false
                                onOpenMusic()
                            }
                        )
                        LobbySettingsSheetDivider()
                        LobbySettingsSheetRow(
                            icon = Icons.AutoMirrored.Outlined.HelpOutline,
                            title = "规则说明",
                            subtitle = "牌链计分、图腾、商店与国王关机制速查",
                            onClick = {
                                showLobbySettings = false
                                onOpenRules()
                            }
                        )
                        LobbySettingsSheetDivider()
                        LobbySettingsSheetRow(
                            icon = Icons.Filled.Star,
                            title = "成就与荣誉",
                            subtitle = "已解锁 ${meta.unlockedAchievements.size} 项成就 · 领取皇家经验",
                            onClick = {
                                showLobbySettings = false
                                onOpenAchievements()
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun LobbyDockCircleButton(
    icon: ImageVector,
    desc: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 520f),
        label = "lobby_dock_circle"
    )
    Box(
        modifier = Modifier
            .size(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.11f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.44f),
                        Color.White.copy(alpha = 0.16f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun LobbySettingsSheetDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 54.dp, end = 16.dp)
            .height(0.6.dp)
            .background(Color.White.copy(alpha = 0.08f))
    )
}

@Composable
private fun LobbySettingsSheetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (pressed) Color.White.copy(alpha = 0.07f) else Color.Transparent)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = SolitaireGlowYellow, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subtitle, fontSize = 12.sp, color = Color.White.copy(alpha = 0.56f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.34f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
internal fun LobbyIconPill(icon: ImageVector, desc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.11f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.44f),
                        Color.White.copy(alpha = 0.16f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
internal fun SolitaireVolumeSlider(
    value: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0f, 1f)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    onValueChange((offset.x / w).coerceIn(0f, 1f))
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    onValueChange((change.position.x / w).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val trackHeight = 10.dp
        val thumbSize = 22.dp
        val maxOffset = (maxWidth - thumbSize).coerceAtLeast(0.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(if (enabled) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f))
                .border(0.6.dp, Color.White.copy(alpha = 0.14f), CircleShape)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(trackHeight)
                .clip(CircleShape)
                .background(
                    if (enabled) {
                        Brush.horizontalGradient(listOf(Color(0xFFF59E0B), SolitaireGlowYellow))
                    } else {
                        Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.28f)))
                    }
                )
        )
        Box(
            modifier = Modifier
                .offset(x = maxOffset * clamped)
                .size(thumbSize)
                .shadow(elevation = if (enabled) 2.dp else 0.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(if (enabled) SolitaireInkDark else Color(0xFFA8A29E))
                .border(
                    width = 2.dp,
                    color = if (enabled) SolitaireGlowYellow else SolitairePaperSurface,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (enabled) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(SolitaireGlowYellow)
                )
            }
        }
    }
}

@Composable
internal fun LobbyPrimaryButton(
    title: String,
    subtitle: String,
    bg: Color,
    contentColor: Color = Color.White,
    accent: Color = SolitaireGlowYellow,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
        label = "lobby_primary_press"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (bg.alpha >= 0.99f) Modifier.shadow(6.dp, RoundedCornerShape(18.dp))
                else Modifier
            )
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = contentColor)
            Text(subtitle, fontSize = 11.sp, color = contentColor.copy(alpha = 0.72f))
        }
        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
    }
}

@Composable
internal fun LobbySecondaryTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
        label = "lobby_secondary_press"
    )
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.10f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.16f)
                    )
                ),
                shape = shape
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
