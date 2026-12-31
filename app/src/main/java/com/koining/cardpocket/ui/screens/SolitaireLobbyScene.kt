package com.koining.cardpocket.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.koining.cardpocket.R
import com.koining.cardpocket.data.SolitaireRoguelikeEngine

/**
 * Full-screen Lobby scene. Uses a Box so the top-right vertical action stack
 * (Audio, Theme, Achievements, Rules) floats cleanly on zIndex(10f) without
 * pushing down or affecting the layout of the Hero emblem/title/cards.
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
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        // Base content layer — top bar is strictly a single 40.dp row so Hero stays centered
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Box(modifier = Modifier.align(Alignment.CenterStart)) {
                    LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onExit)
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.24f))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_solitaire_crown),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(14.dp)
                        )
                        Text("最高第${meta.bestStage}关", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text("·", color = Color.White.copy(alpha = 0.5f))
                    Text("徽记 ${meta.metaCoins}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SolitaireGlowYellow)
                }
            }

            // Hero Emblem (frameless King icon!) + Title + Card Fan Preview
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_game_solitaire),
                    contentDescription = "接龙奇旅",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(88.dp)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "接龙奇旅",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "solitaire(ish) · 肉鸽纸牌闯关",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                }

                // Decorative fanned miniature deck
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy((-14).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SolitaireBlueCardBack(
                        modifier = Modifier.width(50.dp).height(70.dp),
                        stackLayers = 1,
                        backColor = cardBackColor
                    )
                    SolitairePlayingCardFace(
                        card = SolitaireRoguelikeEngine.Card(id = -1, suit = SolitaireRoguelikeEngine.Suit.HEARTS, rank = 1),
                        modifier = Modifier.width(52.dp).height(74.dp)
                    )
                    SolitairePlayingCardFace(
                        card = SolitaireRoguelikeEngine.Card(id = -2, suit = SolitaireRoguelikeEngine.Suit.SPADES, rank = 13),
                        modifier = Modifier.width(52.dp).height(74.dp)
                    )
                    SolitairePerkArtCard(
                        perk = SolitaireRoguelikeEngine.PerkId.entries.first(),
                        modifier = Modifier.width(50.dp).height(70.dp)
                    )
                }
            }

            // Primary Actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Profile Slot Button (Balatro-inspired bottom-left P1/P2/P3 entry in Solitaire pill style)
                val profilePct = remember(meta) { computeOverallProfileProgressPct(meta) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .border(1.dp, Color.White.copy(alpha = 0.26f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenProfile)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = "配置",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SolitaireInkDark)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "P$activeProfileSlot",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                color = SolitaireGlowYellow
                            )
                        }
                        Text(
                            text = "$profilePct%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
                // Compact Daily Goals Strip (mirrors solitaire(ish) daily goals motivation)
                val g1 = meta.bestChainLength >= 6
                val g2 = meta.bestStage >= 3
                val g3 = classicWins >= 1
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "目标",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireGlowYellow
                    )
                    Text(
                        text = "${if (g1) "✓" else "○"} 6连链",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (g1) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.78f)
                    )
                    Text(
                        text = "${if (g2) "✓" else "○"} 破第3关",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (g2) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.78f)
                    )
                    Text(
                        text = "${if (g3) "✓" else "○"} 经典首胜",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (g3) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.78f)
                    )
                }
                if (hasSavedRun) {
                    LobbyPrimaryButton(
                        title = "继续闯关",
                        subtitle = "第 $savedStage 关 · 金币 $savedCoins",
                        bg = Color(0xFF1F2422),
                        accent = SolitaireGlowYellow,
                        onClick = onContinue
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LobbyHalfModeCard(
                            title = "新开一局",
                            subtitle = "选牌组 · 战国王",
                            bg = Color(0xFFF5F2EB),
                            contentColor = Color(0xFF1F2422),
                            accent = Color(0xFFEF3455),
                            modifier = Modifier.weight(1f),
                            onClick = onNewRun
                        )
                        LobbyHalfModeCard(
                            title = "经典接龙",
                            subtitle = if (classicWins > 0) "已胜 $classicWins 局 · 4槽" else "4槽收牌 · 抽1/3",
                            bg = Color(0xFF153B30),
                            contentColor = Color.White,
                            accent = Color(0xFF34D399),
                            modifier = Modifier.weight(1f),
                            onClick = onOpenClassic
                        )
                    }
                } else {
                    LobbyPrimaryButton(
                        title = "开始游戏",
                        subtitle = "选择起始牌组，闯关冲分",
                        bg = Color(0xFF1F2422),
                        accent = SolitaireGlowYellow,
                        onClick = onNewRun
                    )
                    LobbyPrimaryButton(
                        title = "经典接龙",
                        subtitle = if (classicWins > 0) "4 槽收牌 · 抽1/抽3 · 已胜 $classicWins 局" else "传统克朗代克 · 4 槽收牌 · 自动完成",
                        bg = Color(0xFF153B30),
                        contentColor = Color.White,
                        accent = Color(0xFF34D399),
                        onClick = onOpenClassic
                    )
                }

                // Secondary horizontal tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val dailyDone = remember(meta.dailyCompletedDate) {
                        meta.dailyCompletedDate == SolitaireRoguelikeEngine.todaySeedKey()
                    }
                    val dailyLabel = when {
                        meta.dailyStreak >= 2 -> "每日 · 连${meta.dailyStreak}天"
                        dailyDone -> "今日挑战 ✓"
                        else -> "每日挑战"
                    }
                    LobbySecondaryTile(
                        icon = Icons.Filled.Star,
                        label = dailyLabel,
                        modifier = Modifier.weight(1f),
                        onClick = onDaily
                    )
                    LobbySecondaryTile(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        label = "收藏 ${meta.discoveredPerks.size}/${SolitaireRoguelikeEngine.PerkId.entries.size}",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenCollection
                    )
                    LobbySecondaryTile(
                        icon = Icons.Filled.Bolt,
                        label = "皇家强化",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenUpgrades
                    )
                }

                // Compact daily micro-goals strip
                val dailyGoals = remember(meta.dailyCompletedDate, meta.bestChainLength, meta.bestSingleScore) {
                    SolitaireRoguelikeEngine.dailyGoalsForDate(
                        dateKey = SolitaireRoguelikeEngine.todaySeedKey(),
                        run = null,
                        meta = meta
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.22f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onDaily)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "今日目标",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireGlowYellow
                    )
                    dailyGoals.forEach { goal ->
                        Text(
                            text = "${if (goal.isCompleted) "✓" else "·"}${goal.title.replace("当日推进到", "到").replace("单局凑出 ", "").replace("单次结算 ", "").replace("同时装备 ", "")}",
                            fontSize = 9.5.sp,
                            color = if (goal.isCompleted) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.80f),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Independent floating top-right vertical action stack (never affects Hero/content layout)
        // Order: 1. Audio, 2. Theme, 3. Achievements (3rd as requested), 4. Rules
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .zIndex(10f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LobbyIconPill(
                icon = if (bgmMuted) Icons.Filled.MusicOff else Icons.Filled.MusicNote,
                desc = "音频设置",
                onClick = onOpenMusic
            )
            LobbyIconPill(icon = Icons.Filled.Palette, desc = "外观主题", onClick = onOpenTheme)
            LobbyIconPill(icon = Icons.Filled.Star, desc = "成就徽章", onClick = onOpenAchievements)
            LobbyIconPill(icon = Icons.AutoMirrored.Outlined.HelpOutline, desc = "规则", onClick = onOpenRules)
        }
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
        // Recessed pill track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(if (enabled) Color(0xFFD6CEC0) else Color(0xFFDFD9CD).copy(alpha = 0.65f))
                .border(0.6.dp, Color.Black.copy(alpha = 0.08f), CircleShape)
        )
        // Active fill track
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(trackHeight)
                .clip(CircleShape)
                .background(
                    if (enabled) {
                        Brush.horizontalGradient(listOf(SolitaireInkDark, Color(0xFF343D39)))
                    } else {
                        Brush.horizontalGradient(listOf(Color(0xFFA8A29E), Color(0xFFA8A29E)))
                    }
                )
        )
        // Tactile circular thumb with golden accent center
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
private fun LobbyHalfModeCard(
    title: String,
    subtitle: String,
    bg: Color,
    contentColor: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 500f),
        label = "lobby_half_press"
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = contentColor.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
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
