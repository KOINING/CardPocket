package com.koining.cardpocket.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal const val KEY_SOLITAIRE_SAVED_RUN = "saved_solitaire_run"
internal const val KEY_SOLITAIRE_META = "solitaire_meta_progress"
internal const val KEY_SOLITAIRE_FAST_MODE = "solitaire_fast_mode"

private fun Context.findSolitaireActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
internal fun SolitaireRoguelikeScreen(
    prefs: SharedPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findSolitaireActivity() }
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()

    // Lock to landscape while inside this game, restore cleanly on exit
    DisposableEffect(activity, view) {
        val originalOrientation = activity?.requestedOrientation
            ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            val isConfigChange = activity?.isChangingConfigurations == true
            if (!isConfigChange) {
                controller?.show(WindowInsetsCompat.Type.systemBars())
                activity?.requestedOrientation = originalOrientation
            }
        }
    }

    BackHandler { onBack() }

    var meta by remember {
        mutableStateOf(SolitaireRoguelikeEngine.decodeMeta(prefs.getString(KEY_SOLITAIRE_META, null)))
    }
    var run by remember {
        mutableStateOf(
            SolitaireRoguelikeEngine.decodeRun(prefs.getString(KEY_SOLITAIRE_SAVED_RUN, null))
                ?: SolitaireRoguelikeEngine.newRun(meta)
        )
    }
    var undoStack by remember { mutableStateOf<List<SolitaireRoguelikeEngine.RunState>>(emptyList()) }
    var selection by remember { mutableStateOf<SolitaireRoguelikeEngine.Selection?>(null) }
    var fastMode by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_FAST_MODE, false)) }
    var scoringBanner by remember { mutableStateOf<String?>(null) }
    var inspectedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var showRules by remember { mutableStateOf(false) }
    var showSolidex by remember { mutableStateOf(false) }
    var showMenuOverlay by remember { mutableStateOf(false) }
    var selectedDeck by remember { mutableStateOf(run.starterDeck) }

    fun persistRun(next: SolitaireRoguelikeEngine.RunState) {
        prefs.edit().putString(KEY_SOLITAIRE_SAVED_RUN, SolitaireRoguelikeEngine.encodeRun(next)).apply()
    }

    fun persistMeta(next: SolitaireRoguelikeEngine.MetaProgress) {
        prefs.edit().putString(KEY_SOLITAIRE_META, SolitaireRoguelikeEngine.encodeMeta(next)).apply()
    }

    LaunchedEffect(scoringBanner) {
        if (scoringBanner != null) {
            delay(if (fastMode) 750L else 1400L)
            scoringBanner = null
        }
    }

    fun pushUndoAndApply(next: SolitaireRoguelikeEngine.RunState) {
        undoStack = (undoStack + run).takeLast(10)
        run = next
        selection = null
        persistRun(next)
    }

    val preview = remember(run.tableau, run.perks, run.sevenGrowthBonus, run.kingChallenge) {
        SolitaireRoguelikeEngine.calculateScorePreview(run)
    }

    val selectedCard = remember(selection, run.waste, run.tableau) {
        val sel = selection ?: return@remember null
        if (sel.fromWaste) run.waste.lastOrNull()
        else run.tableau.getOrNull(sel.colIndex)?.getOrNull(sel.startRow)
    }

    fun handleColumnTap(colIdx: Int, rowIdx: Int?) {
        val sel = selection
        if (sel != null) {
            // Deselect if tapping the same card
            if (!sel.fromWaste && sel.colIndex == colIdx && (rowIdx == null || sel.startRow == rowIdx)) {
                selection = null
                return
            }
            val moved = SolitaireRoguelikeEngine.moveSelection(run, sel, colIdx)
            if (moved != null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                pushUndoAndApply(moved)
                return
            }
        }
        // Otherwise try to select tapped face-up movable stack
        if (rowIdx != null && SolitaireRoguelikeEngine.isMovableStack(run.tableau[colIdx], rowIdx, run.perks)) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            selection = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = colIdx, startRow = rowIdx)
        } else {
            selection = null
        }
    }

    LuminousAmbientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // ===== Top HUD Bar =====
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .luminousSurface(
                            shape = RoundedCornerShape(14.dp),
                            isDark = isDark,
                            backgroundColor = if (isDark) Color(0xFF1A1B22).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.9f),
                            intensity = 0.75f
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Stage & target score progress
                    Column(modifier = Modifier.width(155.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "第${run.stage}关",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            run.kingChallenge?.let { boss ->
                                Text(
                                    text = boss.title,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFEF4444),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFEF4444).copy(alpha = 0.14f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { (run.currentScore / run.targetScore.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(CircleShape),
                                color = if (run.currentScore + preview.totalScore >= run.targetScore) Color(0xFF10B981) else Color(0xFF0066FF),
                                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                            )
                            Text(
                                text = "${SolitaireRoguelikeEngine.formatScore(run.currentScore)}/${SolitaireRoguelikeEngine.formatScore(run.targetScore)}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Coins
                    Text(
                        text = "金币 ${run.coins}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B).copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                    Text(
                        text = "徽记 ${meta.metaCoins}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF8B5CF6),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF8B5CF6).copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Perk slots strip
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until run.maxPerkSlots) {
                            val perk = run.perks.getOrNull(i)
                            val isTriggered = perk != null && perk in preview.triggeredPerks
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            perk == null -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                            isTriggered -> Color(0xFF10B981).copy(alpha = 0.22f)
                                            else -> Color(0xFF6366F1).copy(alpha = 0.16f)
                                        }
                                    )
                                    .then(
                                        if (isTriggered) {
                                            Modifier.border(1.dp, Color(0xFF10B981), RoundedCornerShape(8.dp))
                                        } else Modifier
                                    )
                                    .clickable(enabled = perk != null) { inspectedPerk = perk }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = perk?.title?.take(2) ?: "空",
                                    fontSize = 10.sp,
                                    fontWeight = if (perk != null) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (perk != null) {
                                        if (isTriggered) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // ===== Main 3-Zone Playfield =====
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // --- Left Rail: Stock / Waste / Active Power Items (2-col grid) ---
                    Column(
                        modifier = Modifier
                            .width(108.dp)
                            .fillMaxHeight()
                            .luminousSurface(
                                shape = RoundedCornerShape(16.dp),
                                isDark = isDark,
                                backgroundColor = if (isDark) Color(0xFF181920).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.82f),
                                intensity = 0.65f
                            )
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            // Stock pile
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (run.stock.isNotEmpty() || run.waste.isNotEmpty()) {
                                            Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF6366F1)))
                                        } else {
                                            Brush.linearGradient(listOf(Color.Gray.copy(alpha = 0.25f), Color.Gray.copy(alpha = 0.2f)))
                                        }
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        pushUndoAndApply(SolitaireRoguelikeEngine.drawCard(run))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (run.stock.isNotEmpty()) "牌库 ${run.stock.size}" else if (run.waste.isNotEmpty()) "循环牌库" else "已空",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            // Waste top card with count badge
                            val wasteTop = run.waste.lastOrNull()
                            val wasteSelected = selection?.fromWaste == true
                            if (wasteTop != null) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    SolitaireCardChip(
                                        card = wasteTop,
                                        isSelected = wasteSelected,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(60.dp)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selection = if (wasteSelected) null else SolitaireRoguelikeEngine.Selection(fromWaste = true)
                                            }
                                    )
                                    if (run.waste.size > 1) {
                                        Text(
                                            text = "+${run.waste.size - 1}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(start = 5.dp, bottom = 2.dp)
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "手牌区",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }

                        // Active items in compact 2-column scrollable grid
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(top = 6.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SolitaireRoguelikeEngine.PowerItemType.entries.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    pair.forEach { item ->
                                        val count = run.items[item] ?: 0
                                        val needsSelection = item != SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE
                                        val enabled = count > 0 && (!needsSelection || selectedCard != null)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    when {
                                                        enabled -> Color(0xFFF59E0B).copy(alpha = 0.22f)
                                                        count > 0 -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .border(
                                                    width = 0.8.dp,
                                                    color = if (enabled) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clickable(enabled = enabled) {
                                                    val used = SolitaireRoguelikeEngine.useItemOnCard(run, item, selection)
                                                    if (used != null) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        pushUndoAndApply(used)
                                                    }
                                                }
                                                .padding(vertical = 5.dp, horizontal = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${item.shortTitle}$count",
                                                fontSize = 9.sp,
                                                fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (enabled) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (count > 0) 0.85f else 0.35f),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // --- Center Tableau: 6 Spacious Columns ---
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .luminousSurface(
                                shape = RoundedCornerShape(16.dp),
                                isDark = isDark,
                                backgroundColor = if (isDark) Color(0xFF141720).copy(alpha = 0.78f) else Color(0xFFEEF2F9).copy(alpha = 0.82f),
                                intensity = 0.6f
                            )
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until 6) {
                            val col = run.tableau[c]
                            val isLockedCol = run.lockedColumnIndex == c
                            val canDropHere = !isLockedCol && selectedCard != null &&
                                !(selection?.fromWaste == false && selection?.colIndex == c) &&
                                SolitaireRoguelikeEngine.canStackOn(selectedCard, col.lastOrNull(), run.perks)
                            val colBorderColor by animateColorAsState(
                                targetValue = when {
                                    isLockedCol -> Color(0xFFEF4444).copy(alpha = 0.65f)
                                    canDropHere -> Color(0xFF10B981)
                                    else -> Color.Transparent
                                },
                                animationSpec = tween(140),
                                label = "col_drop_glow"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isLockedCol -> Color(0xFFEF4444).copy(alpha = 0.08f)
                                            canDropHere -> Color(0xFF10B981).copy(alpha = 0.10f)
                                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.04f else 0.03f)
                                        }
                                    )
                                    .border(1.5.dp, colBorderColor, RoundedCornerShape(12.dp))
                                    .clickable(
                                        enabled = !isLockedCol,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        handleColumnTap(c, null)
                                    }
                                    .padding(3.dp)
                            ) {
                                if (col.isEmpty()) {
                                    Text(
                                        text = if (SolitaireRoguelikeEngine.PerkId.ANY_ON_EMPTY in run.perks) "任意" else "K",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp)
                                    )
                                } else {
                                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                        val cardH = 62.dp
                                        val maxOffset = (maxHeight - cardH).coerceAtLeast(0.dp)
                                        val stepDp = if (col.size <= 1) 0.dp
                                        else (maxOffset / (col.size - 1)).coerceIn(8.dp, 26.dp)
                                        col.forEachIndexed { r, card ->
                                            val isSelected = selection?.fromWaste == false &&
                                                selection?.colIndex == c &&
                                                selection?.startRow != null &&
                                                r >= selection!!.startRow
                                            SolitaireCardChip(
                                                card = card,
                                                isSelected = isSelected,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(cardH)
                                                    .offset(y = stepDp * r)
                                                    .clickable(
                                                        enabled = !isLockedCol,
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null
                                                    ) {
                                                        handleColumnTap(c, r)
                                                    }
                                            )
                                        }
                                    }
                                }
                                if (isLockedCol) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.Black.copy(alpha = 0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "已锁定",
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // --- Right Rail: Score Preview & Isolated Submit Button ---
                    Column(
                        modifier = Modifier
                            .width(126.dp)
                            .fillMaxHeight()
                            .luminousSurface(
                                shape = RoundedCornerShape(16.dp),
                                isDark = isDark,
                                backgroundColor = if (isDark) Color(0xFF1A1B22).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.9f),
                                intensity = 0.72f
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "预估得分",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val totalMult = preview.flatMult * preview.xMult
                            val scoreAccent = when {
                                totalMult >= 5.0 -> Color(0xFFF59E0B)
                                totalMult >= 2.2 -> Color(0xFF8B5CF6)
                                preview.totalScore > 0.0 -> Color(0xFF0066FF)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Text(
                                text = SolitaireRoguelikeEngine.formatScore(preview.totalScore),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = scoreAccent
                            )
                            // Color-coded 3-segment formula breakdown
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${preview.baseChips.toInt()}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF3B82F6),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF3B82F6).copy(alpha = 0.14f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                                Text("×", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = String.format(java.util.Locale.US, "%.1f", preview.flatMult),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF8B5CF6),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF8B5CF6).copy(alpha = 0.14f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                                if (preview.xMult > 1.01) {
                                    Text("×", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.1f", preview.xMult),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFFF59E0B),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFF59E0B).copy(alpha = 0.16f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "链数 ${preview.chainCount} · 最长 ${preview.maxChainLength}",
                                fontSize = 9.sp,
                                color = if (preview.maxChainLength >= 4) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val canSubmit = preview.totalScore > 0.0
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(if (canSubmit) Color(0xFF0066FF) else Color(0xFFF59E0B))
                                    .clickable {
                                        scope.launch {
                                            if (canSubmit) {
                                                val (nextRun, breakdown, nextMeta) = SolitaireRoguelikeEngine.submitScoreHand(run, meta)
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                scoringBanner = buildString {
                                                    append("+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)} 分")
                                                    if (breakdown.triggeredPerks.isNotEmpty()) {
                                                        append(" · 触发 ${breakdown.triggeredPerks.size} 特权")
                                                    }
                                                }
                                                meta = nextMeta
                                                persistMeta(nextMeta)
                                                undoStack = emptyList()
                                                selection = null
                                                run = nextRun
                                                persistRun(nextRun)
                                            } else {
                                                val (nextRun, nextMeta) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(run, meta)
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                scoringBanner = "已弃牌重整牌桌"
                                                meta = nextMeta
                                                persistMeta(nextMeta)
                                                undoStack = emptyList()
                                                selection = null
                                                run = nextRun
                                                persistRun(nextRun)
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (canSubmit) "结算本轮" else "弃牌重整",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "剩余结算 ${run.handsLeft}/${run.maxHands}",
                                fontSize = 10.sp,
                                color = if (run.handsLeft <= 1) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                MiniRailIconBtn(
                                    icon = Icons.AutoMirrored.Filled.Undo,
                                    desc = "撤销",
                                    enabled = undoStack.isNotEmpty()
                                ) {
                                    undoStack.lastOrNull()?.let { prev ->
                                        run = prev
                                        undoStack = undoStack.dropLast(1)
                                        selection = null
                                        persistRun(prev)
                                    }
                                }
                                MiniRailIconBtn(
                                    icon = Icons.Filled.Bolt,
                                    desc = if (fastMode) "极速开" else "常规",
                                    tint = if (fastMode) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                                ) {
                                    fastMode = !fastMode
                                    prefs.edit().putBoolean(KEY_SOLITAIRE_FAST_MODE, fastMode).apply()
                                }
                                MiniRailIconBtn(
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    desc = "图鉴",
                                    tint = Color(0xFF6366F1)
                                ) { showSolidex = true }
                                MiniRailIconBtn(
                                    icon = Icons.Filled.Tune,
                                    desc = "牌局菜单"
                                ) { showMenuOverlay = true }
                                MiniRailIconBtn(
                                    icon = Icons.AutoMirrored.Outlined.HelpOutline,
                                    desc = "规则"
                                ) { showRules = true }
                            }
                        }
                    }
                }
            }

            // Floating score toast
            scoringBanner?.let { banner ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = banner,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Shop Overlay
            if (run.phase == SolitaireRoguelikeEngine.Phase.SHOP) {
                SolitaireShopOverlay(
                    run = run,
                    onBuy = { offerId ->
                        SolitaireRoguelikeEngine.buyOffer(run, offerId)?.let { bought ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            run = bought
                            persistRun(bought)
                        }
                    },
                    onReroll = {
                        SolitaireRoguelikeEngine.rerollShop(run)?.let { rerolled ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            run = rerolled
                            persistRun(rerolled)
                        }
                    },
                    onNextStage = {
                        val next = SolitaireRoguelikeEngine.advanceToNextStage(run)
                        undoStack = emptyList()
                        selection = null
                        run = next
                        persistRun(next)
                    }
                )
            }

            // Game Over OR In-game Menu & Meta Upgrades Overlay
            if (run.phase == SolitaireRoguelikeEngine.Phase.GAME_OVER || showMenuOverlay) {
                SolitaireGameOverOverlay(
                    run = run,
                    meta = meta,
                    isMenuMode = run.phase != SolitaireRoguelikeEngine.Phase.GAME_OVER,
                    selectedDeck = selectedDeck,
                    onSelectDeck = { selectedDeck = it },
                    onUpgrade = { kind ->
                        SolitaireRoguelikeEngine.upgradeMeta(meta, kind)?.let { upgraded ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            meta = upgraded
                            persistMeta(upgraded)
                        }
                    },
                    onRestart = {
                        showMenuOverlay = false
                        val fresh = SolitaireRoguelikeEngine.newRun(meta = meta, deck = selectedDeck, isDaily = false)
                        undoStack = emptyList()
                        selection = null
                        run = fresh
                        persistRun(fresh)
                    },
                    onStartDaily = {
                        showMenuOverlay = false
                        val daily = SolitaireRoguelikeEngine.newRun(meta = meta, deck = selectedDeck, isDaily = true)
                        undoStack = emptyList()
                        selection = null
                        run = daily
                        persistRun(daily)
                    },
                    onDismissMenu = { showMenuOverlay = false }
                )
            }
        }
    }

    // Solidex (Perk Codex) Dialog
    if (showSolidex) {
        SolitaireSolidexDialog(
            discovered = meta.discoveredPerks + run.perks,
            onDismiss = { showSolidex = false }
        )
    }

    // Perk detail dialog with Sell button
    inspectedPerk?.let { perk ->
        val refund = (perk.cost / 2).coerceAtLeast(2)
        Dialog(onDismissRequest = { inspectedPerk = null }) {
            LiquidGlassCard(shape = RoundedCornerShape(20.dp)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${perk.title} · ${perk.category}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = perk.desc, style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "出售 (+$refund 金币)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFEF4444),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                                .clickable {
                                    SolitaireRoguelikeEngine.sellPerk(run, perk)?.let { sold ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        run = sold
                                        persistRun(sold)
                                        scoringBanner = "已出售「${perk.title}」+$refund 金币"
                                    }
                                    inspectedPerk = null
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                        LuminousPillButton(text = "知道了", height = 36.dp, onClick = { inspectedPerk = null })
                    }
                }
            }
        }
    }

    // Rules dialog
    if (showRules) {
        Dialog(onDismissRequest = { showRules = false }) {
            LiquidGlassCard(shape = RoundedCornerShape(20.dp)) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("接龙奇旅 · 规则速览", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("1. 点击选牌、再点目标列即可堆叠（红黑交替、点数降序，空列放 K）。", style = MaterialTheme.typography.bodySmall)
                    Text("2. 左侧道具栏可「变色 / 升点 / 降点 / 重洗」，选牌后点击即可生效。", style = MaterialTheme.typography.bodySmall)
                    Text("3. 点击右侧「结算本轮」计分并清空计分链；每 3 关迎来国王挑战。", style = MaterialTheme.typography.bodySmall)
                    Text("4. 过关进入商店购买特权卡与道具；失败后保留「皇家徽记」永久强化。", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        LuminousPillButton(text = "开始冲分", height = 36.dp, onClick = { showRules = false })
                    }
                }
            }
        }
    }
}

@Composable
private fun SolitaireCardChip(
    card: SolitaireRoguelikeEngine.Card,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(10.dp)
    val liftScale by animateFloatAsState(
        targetValue = if (isSelected) 1.045f else 1f,
        animationSpec = tween(120),
        label = "card_lift_scale"
    )
    val liftOffsetY = if (isSelected) (-2).dp else 0.dp
    val elevation = if (isSelected) 10.dp else 4.dp

    if (!card.faceUp) {
        Box(
            modifier = modifier
                .shadow(elevation = 3.dp, shape = shape, ambientColor = Color.Black.copy(alpha = 0.28f), spotColor = Color.Black.copy(alpha = 0.34f))
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF334155), Color(0xFF1E293B))
                    )
                )
                .border(0.9.dp, Color.White.copy(alpha = 0.22f), shape)
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(7.dp))
                    .border(0.7.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(7.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 10.dp.toPx()
                    val lineColor = Color.White.copy(alpha = 0.09f)
                    var x = -size.height
                    while (x < size.width + size.height) {
                        drawLine(lineColor, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 1f)
                        drawLine(lineColor, Offset(x + size.height, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                }
            }
        }
        return
    }

    val suitColor = if (card.isRed) Color(0xFFDC2626) else if (isDark) Color(0xFFF4F4F5) else Color(0xFF18181B)
    val baseBg = when (card.totem) {
        SolitaireRoguelikeEngine.Totem.GOLD -> if (isDark) Color(0xFF2E2718) else Color(0xFFFFFBEB)
        SolitaireRoguelikeEngine.Totem.GLASS -> if (isDark) Color(0xFF1B2B38) else Color(0xFFF0F9FF)
        SolitaireRoguelikeEngine.Totem.ECHO -> if (isDark) Color(0xFF271F36) else Color(0xFFF5F3FF)
        SolitaireRoguelikeEngine.Totem.IRON -> if (isDark) Color(0xFF252A33) else Color(0xFFF1F5F9)
        null -> when {
            card.colorFlipped -> if (isDark) Color(0xFF2B241D) else Color(0xFFFFFBF2)
            isDark -> Color(0xFF232630)
            else -> Color.White
        }
    }
    val borderBrush = when {
        isSelected -> Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF0066FF)))
        card.totem == SolitaireRoguelikeEngine.Totem.GOLD -> Brush.linearGradient(listOf(Color(0xFFFCD34D), Color(0xFFD97706)))
        card.totem == SolitaireRoguelikeEngine.Totem.GLASS -> Brush.linearGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0284C7)))
        card.totem == SolitaireRoguelikeEngine.Totem.ECHO -> Brush.linearGradient(listOf(Color(0xFFC4B5FD), Color(0xFF7C3AED)))
        card.totem == SolitaireRoguelikeEngine.Totem.IRON -> Brush.linearGradient(listOf(Color(0xFFCBD5E1), Color(0xFF64748B)))
        card.colorFlipped -> Brush.linearGradient(listOf(Color(0xFFFBBF24), Color(0xFFEA580C)))
        else -> Brush.linearGradient(
            if (isDark) listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f))
            else listOf(Color.Black.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.06f))
        )
    }
    val borderWidth = if (isSelected) 2.2.dp else if (card.totem != null || card.colorFlipped) 1.5.dp else 0.9.dp
    val isCourt = card.rank == 1 || card.rank >= 11

    Box(
        modifier = modifier
            .offset(y = liftOffsetY)
            .scale(liftScale)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = if (isSelected) Color(0xFF0066FF).copy(alpha = 0.35f) else Color.Black.copy(alpha = if (isDark) 0.42f else 0.12f),
                spotColor = if (isSelected) Color(0xFF0066FF).copy(alpha = 0.42f) else Color.Black.copy(alpha = if (isDark) 0.46f else 0.14f)
            )
            .clip(shape)
            .background(baseBg)
            .border(width = borderWidth, brush = borderBrush, shape = shape)
    ) {
        // Subtle glossy diagonal reflection band for GLASS totem
        if (card.totem == SolitaireRoguelikeEngine.Totem.GLASS) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.36f),
                    start = Offset(size.width * 0.15f, size.height),
                    end = Offset(size.width * 0.65f, 0f),
                    strokeWidth = size.width * 0.22f
                )
            }
        }

        // Center large suit watermark (or subtle court ring for A/J/Q/K)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isCourt) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .border(0.8.dp, suitColor.copy(alpha = 0.18f), CircleShape)
                        .background(suitColor.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = card.suit.symbol,
                        fontSize = 18.sp,
                        color = suitColor.copy(alpha = 0.28f)
                    )
                }
            } else {
                Text(
                    text = card.suit.symbol,
                    fontSize = 24.sp,
                    color = suitColor.copy(alpha = 0.18f)
                )
            }
        }

        // Crisp top-edge readout (always readable even when tightly stacked)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 5.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = card.rankLabel,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = suitColor
            )
            Text(
                text = card.suit.symbol,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = suitColor
            )
        }

        // Bottom-right compact totem / color-flip micro badges
        if (card.colorFlipped || card.totem != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (card.totem != null) {
                    Text(
                        text = card.totem.badge,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when (card.totem) {
                            SolitaireRoguelikeEngine.Totem.GOLD -> Color(0xFFD97706)
                            SolitaireRoguelikeEngine.Totem.GLASS -> Color(0xFF0284C7)
                            SolitaireRoguelikeEngine.Totem.ECHO -> Color(0xFF7C3AED)
                            SolitaireRoguelikeEngine.Totem.IRON -> Color(0xFF64748B)
                        }
                    )
                }
                if (card.colorFlipped) {
                    Text(
                        text = "变",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFEA580C)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniRailIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (enabled) tint else tint.copy(alpha = 0.3f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun SolitaireShopOverlay(
    run: SolitaireRoguelikeEngine.RunState,
    onBuy: (String) -> Unit,
    onReroll: () -> Unit,
    onNextStage: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "过关商店 · 第${run.stage}关已通关（+${run.lastEarnedMeta} 徽记）",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "金币 ${run.coins}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF59E0B)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    run.shopOffers.forEach { offer ->
                        val title = offer.perk?.title ?: offer.item?.title ?: ""
                        val desc = offer.perk?.desc ?: offer.item?.desc ?: ""
                        val tag = offer.perk?.category ?: "道具"
                        val slotFull = offer.perk != null && run.perks.size >= run.maxPerkSlots
                        val canBuy = !offer.purchased && !slotFull && run.coins >= offer.cost
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = if (offer.purchased) 0.04f else 0.07f))
                                .border(
                                    1.dp,
                                    if (canBuy) Color(0xFF0066FF).copy(alpha = 0.55f) else Color.Transparent,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = canBuy) { onBuy(offer.id) }
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(tag, fontSize = 10.sp, color = Color(0xFF6366F1), fontWeight = FontWeight.SemiBold)
                            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(desc, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, lineHeight = 13.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    offer.purchased -> "已购"
                                    slotFull -> "槽位已满"
                                    else -> "${offer.cost} 金币"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (canBuy) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val canReroll = run.coins >= run.rerollCost
                    Row(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (canReroll) Color(0xFFF59E0B).copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            )
                            .clickable(enabled = canReroll) { onReroll() }
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "刷新",
                            tint = if (canReroll) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "刷新 (${run.rerollCost})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (canReroll) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                    }
                    LuminousPillButton(
                        text = "前往第 ${run.stage + 1} 关",
                        height = 38.dp,
                        onClick = onNextStage
                    )
                }
            }
        }
    }
}

@Composable
private fun SolitaireGameOverOverlay(
    run: SolitaireRoguelikeEngine.RunState,
    meta: SolitaireRoguelikeEngine.MetaProgress,
    isMenuMode: Boolean,
    selectedDeck: SolitaireRoguelikeEngine.StarterDeck,
    onSelectDeck: (SolitaireRoguelikeEngine.StarterDeck) -> Unit,
    onUpgrade: (String) -> Unit,
    onRestart: () -> Unit,
    onStartDaily: () -> Unit,
    onDismissMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isMenuMode) "牌局菜单 · 牌组与永久强化" else "本轮止步第 ${run.stage} 关（+${run.lastEarnedMeta} 徽记）",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "可用徽记 ${meta.metaCoins}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8B5CF6)
                    )
                }
                Text(
                    text = "最佳第${meta.bestStage}关 · 单轮最高 ${SolitaireRoguelikeEngine.formatScore(meta.bestSingleScore)} · 最长链 ${meta.bestChainLength} · 图鉴 ${meta.discoveredPerks.size}/${SolitaireRoguelikeEngine.PerkId.entries.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Starter Deck Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SolitaireRoguelikeEngine.StarterDeck.entries.forEach { deck ->
                        val active = deck == selectedDeck
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) Color(0xFF0066FF).copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                )
                                .border(
                                    1.2.dp,
                                    if (active) Color(0xFF0066FF) else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectDeck(deck) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(deck.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) Color(0xFF0066FF) else MaterialTheme.colorScheme.onSurface)
                            Text(deck.desc, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                // Meta upgrades
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val slotCost = 20 + meta.extraPerkSlotLevel * 20
                    val flipCost = 15 + meta.starterFlipLevel * 15
                    val coinCost = 12 + meta.starterCoinLevel * 12
                    MetaUpgradeChip(
                        title = "特权槽 +1",
                        level = "${meta.extraPerkSlotLevel}/2",
                        costText = if (meta.extraPerkSlotLevel >= 2) "已满" else "$slotCost 徽记",
                        enabled = meta.extraPerkSlotLevel < 2 && meta.metaCoins >= slotCost,
                        modifier = Modifier.weight(1f)
                    ) { onUpgrade("slot") }

                    MetaUpgradeChip(
                        title = "初始变色刷 +1",
                        level = "${meta.starterFlipLevel}/2",
                        costText = if (meta.starterFlipLevel >= 2) "已满" else "$flipCost 徽记",
                        enabled = meta.starterFlipLevel < 2 && meta.metaCoins >= flipCost,
                        modifier = Modifier.weight(1f)
                    ) { onUpgrade("flip") }

                    MetaUpgradeChip(
                        title = "初始金币 +3",
                        level = "${meta.starterCoinLevel}/3",
                        costText = if (meta.starterCoinLevel >= 3) "已满" else "$coinCost 徽记",
                        enabled = meta.starterCoinLevel < 3 && meta.metaCoins >= coinCost,
                        modifier = Modifier.weight(1f)
                    ) { onUpgrade("coin") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isMenuMode) {
                        Text(
                            text = "继续当前局",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onDismissMenu() }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    LuminousPillButton(
                        text = "每日挑战",
                        height = 38.dp,
                        onClick = onStartDaily
                    )
                    LuminousPillButton(
                        text = if (isMenuMode) "重开新局" else "重新闯关",
                        leadingIcon = Icons.Filled.Refresh,
                        height = 38.dp,
                        onClick = onRestart
                    )
                }
            }
        }
    }
}

@Composable
private fun SolitaireSolidexDialog(
    discovered: Set<SolitaireRoguelikeEngine.PerkId>,
    onDismiss: () -> Unit
) {
    val categories = listOf("全部", "筹码", "倍率", "乘区", "成长", "复触", "规则", "经济")
    var selectedCat by remember { mutableStateOf("全部") }
    val filtered = remember(selectedCat) {
        if (selectedCat == "全部") SolitaireRoguelikeEngine.PerkId.entries
        else SolitaireRoguelikeEngine.PerkId.entries.filter { it.category == selectedCat }
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "牌卡图鉴（Solidex）",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "已收集 ${discovered.size}/${SolitaireRoguelikeEngine.PerkId.entries.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF6366F1)
                    )
                }

                // Category chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        val active = selectedCat == cat
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (active) Color(0xFF6366F1)
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                )
                                .clickable { selectedCat = cat }
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 10.sp,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filtered.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { perk ->
                                val unlocked = perk in discovered
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (unlocked) Color(0xFF6366F1).copy(alpha = 0.10f)
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)
                                        )
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${perk.title} · ${perk.category}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = perk.desc,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        lineHeight = 12.sp
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    LuminousPillButton(text = "关闭", height = 34.dp, onClick = onDismiss)
                }
            }
        }
    }
}

@Composable
private fun MetaUpgradeChip(
    title: String,
    level: String,
    costText: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            .border(
                1.dp,
                if (enabled) Color(0xFF8B5CF6).copy(alpha = 0.6f) else Color.Transparent,
                RoundedCornerShape(14.dp)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text("等级 $level", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            costText,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) Color(0xFF8B5CF6) else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
