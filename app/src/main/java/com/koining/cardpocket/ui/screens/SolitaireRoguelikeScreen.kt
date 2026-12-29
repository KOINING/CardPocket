package com.koining.cardpocket.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.koining.cardpocket.R
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay

internal const val KEY_SOLITAIRE_RUN = "solitaire_roguelike_run"
internal const val KEY_SOLITAIRE_META = "solitaire_roguelike_meta"
internal const val KEY_SOLITAIRE_FAST_MODE = "solitaire_roguelike_fast_mode"
internal const val KEY_SOLITAIRE_TABLE_THEME = "solitaire_roguelike_table_theme"
internal const val KEY_SOLITAIRE_CARD_BACK = "solitaire_roguelike_card_back"

private enum class SolitaireRoute {
    LOBBY, SETUP, TABLE, SHOP, GAME_OVER, SOLIDEX, UPGRADES
}

@Composable
internal fun SolitaireRoguelikeScreen(
    prefs: SharedPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current

    // Keep portrait orientation for natural single-handed solitaire(ish) play & immersive bars
    DisposableEffect(activity) {
        val originalOrientation = activity?.requestedOrientation
        val window = activity?.window
        val insetsController = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        insetsController?.let {
            it.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            it.hide(WindowInsetsCompat.Type.statusBars())
        }
        onDispose {
            insetsController?.show(WindowInsetsCompat.Type.statusBars())
            if (originalOrientation != null) {
                activity?.requestedOrientation = originalOrientation
            }
        }
    }

    var meta by remember {
        mutableStateOf(SolitaireRoguelikeEngine.decodeMeta(prefs.getString(KEY_SOLITAIRE_META, null)))
    }
    var run by remember {
        val saved = SolitaireRoguelikeEngine.decodeRun(prefs.getString(KEY_SOLITAIRE_RUN, null))
        mutableStateOf(saved ?: SolitaireRoguelikeEngine.newRun(meta = meta))
    }
    var hasActiveSavedRun by remember {
        val saved = SolitaireRoguelikeEngine.decodeRun(prefs.getString(KEY_SOLITAIRE_RUN, null))
        mutableStateOf(saved != null && saved.phase != SolitaireRoguelikeEngine.Phase.GAME_OVER)
    }

    var route by remember { mutableStateOf(SolitaireRoute.LOBBY) }
    var previousRoute by remember { mutableStateOf(SolitaireRoute.LOBBY) }
    var undoStack by remember { mutableStateOf<List<SolitaireRoguelikeEngine.RunState>>(emptyList()) }
    var selection by remember { mutableStateOf<SolitaireRoguelikeEngine.Selection?>(null) }
    var selectedDeck by remember { mutableStateOf(run.starterDeck) }
    var compactStacks by remember { mutableStateOf(false) }
    var fastMode by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_FAST_MODE, false)) }
    var tableTheme by remember {
        val savedName = prefs.getString(KEY_SOLITAIRE_TABLE_THEME, SolitaireTableTheme.AUTO.name)
        val parsed = SolitaireTableTheme.entries.firstOrNull { it.name == savedName } ?: SolitaireTableTheme.AUTO
        mutableStateOf(parsed)
    }
    var cardBackTheme by remember {
        val savedName = prefs.getString(KEY_SOLITAIRE_CARD_BACK, SolitaireCardBackTheme.FOLLOW_TABLE.name)
        val parsed = SolitaireCardBackTheme.entries.firstOrNull { it.name == savedName } ?: SolitaireCardBackTheme.FOLLOW_TABLE
        mutableStateOf(parsed)
    }
    val resolvedBackColor = cardBackTheme.resolve(tableTheme.resolveForStage(run.stage))

    var showPauseMenu by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var showScoreDetail by remember { mutableStateOf(false) }
    var showStageInfo by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var inspectedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var inspectedPerkCanSell by remember { mutableStateOf(false) }
    var inspectedPerkUnlocked by remember { mutableStateOf(true) }
    var scoringBanner by remember { mutableStateOf<String?>(null) }

    fun persistRun(next: SolitaireRoguelikeEngine.RunState) {
        prefs.edit().putString(KEY_SOLITAIRE_RUN, SolitaireRoguelikeEngine.encodeRun(next)).apply()
        hasActiveSavedRun = next.phase != SolitaireRoguelikeEngine.Phase.GAME_OVER
    }

    fun persistMeta(next: SolitaireRoguelikeEngine.MetaProgress) {
        prefs.edit().putString(KEY_SOLITAIRE_META, SolitaireRoguelikeEngine.encodeMeta(next)).apply()
    }

    fun navigate(target: SolitaireRoute) {
        previousRoute = route
        route = target
    }

    fun pushUndo(snapshot: SolitaireRoguelikeEngine.RunState) {
        undoStack = (undoStack + snapshot).takeLast(10)
    }

    fun startFreshRun(deck: SolitaireRoguelikeEngine.StarterDeck, isDaily: Boolean) {
        val fresh = SolitaireRoguelikeEngine.newRun(meta = meta, deck = deck, isDaily = isDaily)
        undoStack = emptyList()
        selection = null
        showPauseMenu = false
        run = fresh
        persistRun(fresh)
        route = SolitaireRoute.TABLE
    }

    LaunchedEffect(scoringBanner) {
        if (scoringBanner != null) {
            delay(if (fastMode) 900L else 1700L)
            scoringBanner = null
        }
    }

    BackHandler {
        when {
            inspectedPerk != null -> inspectedPerk = null
            showScoreDetail -> showScoreDetail = false
            showStageInfo -> showStageInfo = false
            showThemeDialog -> showThemeDialog = false
            showRules -> showRules = false
            showPauseMenu -> showPauseMenu = false
            route == SolitaireRoute.SOLIDEX || route == SolitaireRoute.UPGRADES -> route = previousRoute
            route == SolitaireRoute.SETUP -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.TABLE -> showPauseMenu = true
            route == SolitaireRoute.SHOP -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.GAME_OVER -> route = SolitaireRoute.LOBBY
            else -> onBack()
        }
    }

    SolitaireTabletopBackground(
        theme = tableTheme,
        stage = run.stage,
        isDark = isDark,
        showWatermark = route == SolitaireRoute.TABLE || route == SolitaireRoute.LOBBY
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = route,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "solitaire_route"
            ) { current ->
                when (current) {
                    SolitaireRoute.LOBBY -> SolitaireLobbyScene(
                        meta = meta,
                        cardBackColor = resolvedBackColor,
                        hasSavedRun = hasActiveSavedRun,
                        savedStage = run.stage,
                        savedCoins = run.coins,
                        onContinue = {
                            route = when (run.phase) {
                                SolitaireRoguelikeEngine.Phase.SHOP -> SolitaireRoute.SHOP
                                SolitaireRoguelikeEngine.Phase.GAME_OVER -> SolitaireRoute.GAME_OVER
                                else -> SolitaireRoute.TABLE
                            }
                        },
                        onNewRun = { navigate(SolitaireRoute.SETUP) },
                        onDaily = { startFreshRun(selectedDeck, isDaily = true) },
                        onOpenSolidex = { navigate(SolitaireRoute.SOLIDEX) },
                        onOpenUpgrades = { navigate(SolitaireRoute.UPGRADES) },
                        onOpenTheme = { showThemeDialog = true },
                        onOpenRules = { showRules = true },
                        onExit = onBack
                    )

                    SolitaireRoute.SETUP -> SolitaireSetupScene(
                        meta = meta,
                        cardBackColor = resolvedBackColor,
                        selectedDeck = selectedDeck,
                        onSelectDeck = { selectedDeck = it },
                        onStart = { startFreshRun(selectedDeck, isDaily = false) },
                        onBack = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.TABLE -> SolitaireTableScene(
                        run = run,
                        cardBackColor = resolvedBackColor,
                        selection = selection,
                        compactStacks = compactStacks,
                        fastMode = fastMode,
                        canUndo = undoStack.isNotEmpty(),
                        onToggleCompact = { compactStacks = !compactStacks },
                        onDrawCard = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pushUndo(run)
                            selection = null
                            val next = SolitaireRoguelikeEngine.drawCard(run)
                            run = next
                            persistRun(next)
                        },
                        onSelectWaste = {
                            val wasWaste = selection?.fromWaste == true
                            if (wasWaste) {
                                val wasteCard = run.waste.lastOrNull()
                                val bestCol = if (wasteCard != null) {
                                    (0 until 6)
                                        .filter { it != run.lockedColumnIndex && SolitaireRoguelikeEngine.canStackOn(wasteCard, run.tableau[it].lastOrNull(), run.perks) }
                                        .sortedByDescending { run.tableau[it].size }
                                        .firstOrNull()
                                } else null
                                val moved = if (bestCol != null) {
                                    SolitaireRoguelikeEngine.moveSelection(run, SolitaireRoguelikeEngine.Selection(fromWaste = true), bestCol)
                                } else null
                                if (moved != null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    pushUndo(run)
                                    selection = null
                                    run = moved
                                    persistRun(moved)
                                } else {
                                    selection = null
                                }
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selection = SolitaireRoguelikeEngine.Selection(fromWaste = true)
                            }
                        },
                        onColumnTap = { colIdx, rowIdx ->
                            val curSel = selection
                            val isLockedCol = run.lockedColumnIndex == colIdx
                            if (isLockedCol) return@SolitaireTableScene
                            if (curSel == null) {
                                if (rowIdx != null && SolitaireRoguelikeEngine.isMovableStack(run.tableau[colIdx], rowIdx, run.perks)) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selection = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = colIdx, startRow = rowIdx)
                                }
                            } else if (!curSel.fromWaste && curSel.colIndex == colIdx && (rowIdx == null || curSel.startRow == rowIdx)) {
                                // Smart one-handed auto-move on re-tap!
                                val srcCard = run.tableau[colIdx].getOrNull(curSel.startRow)
                                val bestCol = if (srcCard != null) {
                                    (0 until 6)
                                        .filter { it != colIdx && it != run.lockedColumnIndex && SolitaireRoguelikeEngine.canStackOn(srcCard, run.tableau[it].lastOrNull(), run.perks) }
                                        .sortedByDescending { run.tableau[it].size }
                                        .firstOrNull()
                                } else null
                                val moved = if (bestCol != null) {
                                    SolitaireRoguelikeEngine.moveSelection(run, curSel, bestCol)
                                } else null
                                if (moved != null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    pushUndo(run)
                                    selection = null
                                    run = moved
                                    persistRun(moved)
                                } else {
                                    selection = null
                                }
                            } else {
                                val moved = SolitaireRoguelikeEngine.moveSelection(run, curSel, colIdx)
                                if (moved != null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    pushUndo(run)
                                    selection = null
                                    run = moved
                                    persistRun(moved)
                                } else if (rowIdx != null && SolitaireRoguelikeEngine.isMovableStack(run.tableau[colIdx], rowIdx, run.perks)) {
                                    selection = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = colIdx, startRow = rowIdx)
                                } else {
                                    selection = null
                                }
                            }
                        },
                        onOpenScoreDetail = { showScoreDetail = true },
                        onOpenStageInfo = { showStageInfo = true },
                        onUseItem = { item ->
                            val res = SolitaireRoguelikeEngine.useItemOnCard(run, item, selection)
                            if (res != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                pushUndo(run)
                                if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                    selection = null
                                }
                                run = res
                                persistRun(res)
                                scoringBanner = "已使用「${item.shortTitle}」"
                            } else {
                                scoringBanner = if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                    "当前没有可重洗的废牌"
                                } else {
                                    "请先点击选中一张牌再使用「${item.shortTitle}」"
                                }
                            }
                        },
                        onInspectPerk = { perk ->
                            inspectedPerk = perk
                            inspectedPerkCanSell = true
                            inspectedPerkUnlocked = true
                        },
                        onUndo = {
                            undoStack.lastOrNull()?.let { prev ->
                                run = prev
                                undoStack = undoStack.dropLast(1)
                                selection = null
                                persistRun(prev)
                            }
                        },
                        onToggleFast = {
                            fastMode = !fastMode
                            prefs.edit().putBoolean(KEY_SOLITAIRE_FAST_MODE, fastMode).apply()
                        },
                        onSubmit = {
                            val preview = SolitaireRoguelikeEngine.calculateScorePreview(run)
                            val canSubmit = preview.totalScore > 0.0
                            if (canSubmit) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val (nextRun, breakdown, nextMeta) = SolitaireRoguelikeEngine.submitScoreHand(run, meta)
                                run = nextRun
                                meta = nextMeta
                                undoStack = emptyList()
                                selection = null
                                persistRun(nextRun)
                                persistMeta(nextMeta)
                                scoringBanner = "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)} 分！"
                                if (nextRun.phase == SolitaireRoguelikeEngine.Phase.SHOP) {
                                    route = SolitaireRoute.SHOP
                                } else if (nextRun.phase == SolitaireRoguelikeEngine.Phase.GAME_OVER) {
                                    route = SolitaireRoute.GAME_OVER
                                }
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val (redrawn, nextMeta) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(run, meta)
                                run = redrawn
                                meta = nextMeta
                                undoStack = emptyList()
                                selection = null
                                persistRun(redrawn)
                                persistMeta(nextMeta)
                                if (redrawn.phase == SolitaireRoguelikeEngine.Phase.GAME_OVER) {
                                    route = SolitaireRoute.GAME_OVER
                                } else {
                                    scoringBanner = "已弃牌重整牌桌"
                                }
                            }
                        },
                        onOpenMenu = { showPauseMenu = true },
                        onOpenRules = { showRules = true }
                    )

                    SolitaireRoute.SHOP -> SolitaireShopScene(
                        run = run,
                        onBuy = { offerId ->
                            SolitaireRoguelikeEngine.buyOffer(run, offerId)?.let { bought ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                run = bought
                                persistRun(bought)
                                // Also record newly discovered perk immediately
                                val discovered = meta.discoveredPerks + bought.perks
                                if (discovered.size != meta.discoveredPerks.size) {
                                    val updatedMeta = meta.copy(discoveredPerks = discovered)
                                    meta = updatedMeta
                                    persistMeta(updatedMeta)
                                }
                            }
                        },
                        onReroll = {
                            SolitaireRoguelikeEngine.rerollShop(run)?.let { rerolled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                run = rerolled
                                persistRun(rerolled)
                            }
                        },
                        onInspectPerk = { perk ->
                            inspectedPerk = perk
                            inspectedPerkCanSell = true
                            inspectedPerkUnlocked = true
                        },
                        onNextStage = {
                            val next = SolitaireRoguelikeEngine.advanceToNextStage(run)
                            undoStack = emptyList()
                            selection = null
                            run = next
                            persistRun(next)
                            route = SolitaireRoute.TABLE
                        },
                        onBackToLobby = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.GAME_OVER -> SolitaireGameOverScene(
                        run = run,
                        meta = meta,
                        onRestart = { navigate(SolitaireRoute.SETUP) },
                        onOpenUpgrades = { navigate(SolitaireRoute.UPGRADES) },
                        onBackToLobby = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.SOLIDEX -> SolitaireSolidexScene(
                        discovered = meta.discoveredPerks + run.perks,
                        onInspectPerk = { perk ->
                            inspectedPerk = perk
                            inspectedPerkCanSell = false
                            inspectedPerkUnlocked = perk in (meta.discoveredPerks + run.perks)
                        },
                        onBack = { route = previousRoute }
                    )

                    SolitaireRoute.UPGRADES -> SolitaireUpgradesScene(
                        meta = meta,
                        onUpgrade = { kind ->
                            SolitaireRoguelikeEngine.upgradeMeta(meta, kind)?.let { upgraded ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                meta = upgraded
                                persistMeta(upgraded)
                            }
                        },
                        onBack = { route = previousRoute }
                    )
                }
            }

            // Floating score toast (full-bleed safe overlay)
            scoringBanner?.let { banner ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .safeDrawingPadding()
                        .padding(top = 64.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xFF1F2422))
                        .border(1.5.dp, SolitaireGlowYellow, CircleShape)
                        .padding(horizontal = 18.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = banner,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = SolitaireGlowYellow
                    )
                }
            }

            // Pause menu overlay (true full-screen edge-to-edge scrim)
            if (showPauseMenu) {
                SolitairePauseMenuOverlay(
                    fastMode = fastMode,
                    tableTheme = tableTheme,
                    onSelectTableTheme = { nextTheme ->
                        tableTheme = nextTheme
                        prefs.edit().putString(KEY_SOLITAIRE_TABLE_THEME, nextTheme.name).apply()
                    },
                    cardBackTheme = cardBackTheme,
                    onSelectCardBackTheme = { nextBack ->
                        cardBackTheme = nextBack
                        prefs.edit().putString(KEY_SOLITAIRE_CARD_BACK, nextBack.name).apply()
                    },
                    onResume = { showPauseMenu = false },
                    onToggleFast = {
                        fastMode = !fastMode
                        prefs.edit().putBoolean(KEY_SOLITAIRE_FAST_MODE, fastMode).apply()
                    },
                    onOpenSolidex = {
                        showPauseMenu = false
                        navigate(SolitaireRoute.SOLIDEX)
                    },
                    onOpenUpgrades = {
                        showPauseMenu = false
                        navigate(SolitaireRoute.UPGRADES)
                    },
                    onOpenRules = {
                        showPauseMenu = false
                        showRules = true
                    },
                    onRestart = {
                        showPauseMenu = false
                        navigate(SolitaireRoute.SETUP)
                    },
                    onBackToLobby = {
                        showPauseMenu = false
                        route = SolitaireRoute.LOBBY
                    },
                    onExitAppGame = {
                        showPauseMenu = false
                        onBack()
                    }
                )
            }
        }
    }

    // Perk detail dialog (used in Table, Shop, Solidex)
    inspectedPerk?.let { perk ->
        val refund = (perk.cost / 2).coerceAtLeast(2)
        Dialog(
            onDismissRequest = { inspectedPerk = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(0.86f),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SolitairePerkArtCard(
                            perk = perk,
                            unlocked = inspectedPerkUnlocked,
                            modifier = Modifier.width(62.dp).height(86.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (inspectedPerkUnlocked) perk.title else "未解锁卡牌",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (inspectedPerkUnlocked) "${perk.category} · 价值 ${perk.cost} 金币" else "${perk.category} · 尚未发现",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (inspectedPerkUnlocked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (inspectedPerkUnlocked) perk.desc else "在过关商店中购入此特权卡即可解锁完整图鉴与插画。",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (inspectedPerkCanSell) {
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
                        }
                        LuminousPillButton(text = "知道了", height = 36.dp, onClick = { inspectedPerk = null })
                    }
                }
            }
        }
    }

    // Appearance picker dialog (accessible directly from Lobby)
    if (showThemeDialog) {
        Dialog(
            onDismissRequest = { showThemeDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(0.86f),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("外观主题", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("牌桌绒布：${tableTheme.title}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SolitaireTableTheme.entries.forEach { t ->
                                val active = tableTheme == t
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (t == SolitaireTableTheme.AUTO) {
                                                Brush.sweepGradient(
                                                    listOf(
                                                        SolitaireTableTheme.EMERALD.swatch,
                                                        SolitaireTableTheme.ROYAL_BLUE.swatch,
                                                        SolitaireTableTheme.CRIMSON.swatch,
                                                        SolitaireTableTheme.CARAMEL.swatch,
                                                        SolitaireTableTheme.EMERALD.swatch
                                                    )
                                                )
                                            } else {
                                                Brush.linearGradient(listOf(t.top, t.bottom))
                                            }
                                        )
                                        .border(if (active) 2.5.dp else 1.dp, if (active) Color(0xFF1F2422) else Color.Black.copy(alpha = 0.14f), CircleShape)
                                        .clickable {
                                            tableTheme = t
                                            prefs.edit().putString(KEY_SOLITAIRE_TABLE_THEME, t.name).apply()
                                        }
                                )
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("卡背配色：${cardBackTheme.title}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SolitaireCardBackTheme.entries.forEach { b ->
                                val active = cardBackTheme == b
                                Box(
                                    modifier = Modifier
                                        .size(32.dp, 40.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .border(if (active) 2.dp else 0.8.dp, if (active) Color(0xFF1F2422) else Color.Black.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                                        .clickable {
                                            cardBackTheme = b
                                            prefs.edit().putString(KEY_SOLITAIRE_CARD_BACK, b.name).apply()
                                        }
                                ) {
                                    if (b == SolitaireCardBackTheme.FOLLOW_TABLE) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Brush.linearGradient(listOf(SolitaireCardBackBlue, SolitaireCardRed))),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("自动", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    } else {
                                        SolitaireBlueCardBack(
                                            modifier = Modifier.fillMaxSize(),
                                            cornerRadius = 5.dp,
                                            stackLayers = 0,
                                            backColor = b.color
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        LuminousPillButton(text = "完成", height = 36.dp, onClick = { showThemeDialog = false })
                    }
                }
            }
        }
    }

    // Score breakdown detail dialog (tap formula line in TableScene)
    if (showScoreDetail) {
        val breakdown = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
        Dialog(
            onDismissRequest = { showScoreDetail = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(0.86f),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("本轮算分明细", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    ScoreDetailLine("计分牌链", "${breakdown.chainCount} 条（最长 ${breakdown.maxChainLength} 张）")
                    ScoreDetailLine("高度档位奖励", "+${SolitaireRoguelikeEngine.formatScore(breakdown.heightBonusChips)} 底分", accent = Color(0xFFD97706))
                    ScoreDetailLine("合计基础底分", SolitaireRoguelikeEngine.formatScore(breakdown.baseChips))
                    ScoreDetailLine("基础倍率", "× ${SolitaireRoguelikeEngine.formatScore(breakdown.flatMult)}")
                    ScoreDetailLine("特权乘区", "× ${"%.2f".format(breakdown.xMult)}", accent = Color(0xFF7C3AED))
                    ScoreDetailLine("预计本轮得分", "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)}", accent = Color(0xFF10B981))
                    if (breakdown.bonusCoins > 0) {
                        ScoreDetailLine("额外金币", "+${breakdown.bonusCoins} 金币", accent = Color(0xFFD97706))
                    }
                    if (breakdown.triggeredPerks.isNotEmpty()) {
                        Text(
                            text = "即将触发：${breakdown.triggeredPerks.joinToString("、") { it.title }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 17.sp
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        LuminousPillButton(text = "知道了", height = 36.dp, onClick = { showScoreDetail = false })
                    }
                }
            }
        }
    }

    // Stage / King Challenge info dialog (tap stage pill in TableScene)
    if (showStageInfo) {
        val boss = run.kingChallenge
        Dialog(
            onDismissRequest = { showStageInfo = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(0.84f),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = boss?.let { "国王挑战 · ${it.title}" } ?: "第 ${run.stage} 关",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (boss != null) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = boss?.desc ?: "常规关卡：无额外负面限制。叠出 4/6/8 张长链可触发右侧虚线高度奖励（+20/+50/+100 底分）！",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 18.sp
                    )
                    ScoreDetailLine("本关目标分", SolitaireRoguelikeEngine.formatScore(run.targetScore))
                    ScoreDetailLine("剩余结算次数", "${run.handsLeft} / ${run.maxHands}")
                    ScoreDetailLine("牌库剩余张数", "${run.stock.size} 张")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        LuminousPillButton(text = "知道了", height = 36.dp, onClick = { showStageInfo = false })
                    }
                }
            }
        }
    }

    // Rules dialog
    if (showRules) {
        Dialog(
            onDismissRequest = { showRules = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .heightIn(max = 460.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("接龙奇旅 · 游戏规则与区域说明", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("【顶部计分区】左侧显示本轮实时公式（卡牌底分 × 倍率）与当前总得分；右侧显示本关目标分与当前关卡（每 3 关为国王挑战）。", style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                        Text("【第二行：牌库与特权卡】左侧蓝色卡背为牌库（顶部数字为剩余可发张数），点击发牌至手牌位；中间为已拥有的技能/特权卡叠扇，点击可查看或半价出售；右侧按钮可切换长链紧凑/展开显示。", style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                        Text("【中央 6 列竖屏牌桌】点击选牌（连同下方合法顺子链），再点击高亮列完成堆叠（默认红黑交替、点数降序，空列放 K）。叠得越长，越过右侧虚线奖励线越多，结算分越高！", style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                        Text("【下方道具与快捷栏】选中一张牌后点击左下道具卡即可直接变色、升降点、贴图腾或重洗废牌；右侧可撤销或切换极速结算。", style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                        Text("【底部操作栏】左为金币数量，中为暂停菜单（可去图鉴/强化/大厅）与规则按钮，右为 ▶「结算本轮」按钮（无分时变为「弃牌重整」）。过关进入独立商店购卡，失败保留「皇家徽记」永久强化。", style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        LuminousPillButton(text = "知道了", height = 36.dp, onClick = { showRules = false })
                    }
                }
            }
        }
    }
}

// =========================================================================
// 1. LOBBY / TITLE SCENE
// =========================================================================
@Composable
private fun SolitaireLobbyScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    cardBackColor: Color,
    hasSavedRun: Boolean,
    savedStage: Int,
    savedCoins: Int,
    onContinue: () -> Unit,
    onNewRun: () -> Unit,
    onDaily: () -> Unit,
    onOpenSolidex: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenRules: () -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top minimal bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onExit)
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.24f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("👑 最高第${meta.bestStage}关", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("·", color = Color.White.copy(alpha = 0.5f))
                Text("徽记 ${meta.metaCoins}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SolitaireGlowYellow)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LobbyIconPill(icon = Icons.Filled.Palette, desc = "外观主题", onClick = onOpenTheme)
                LobbyIconPill(icon = Icons.AutoMirrored.Outlined.HelpOutline, desc = "规则", onClick = onOpenRules)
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

        // Action Menu Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (hasSavedRun) {
                LobbyPrimaryButton(
                    title = "继续闯关",
                    subtitle = "第 $savedStage 关 · 金币 $savedCoins",
                    bg = Color(0xFF1F2422),
                    accent = SolitaireGlowYellow,
                    onClick = onContinue
                )
            }
            LobbyPrimaryButton(
                title = "新开一局",
                subtitle = "选择起始牌组，挑战国王",
                bg = if (hasSavedRun) Color.White.copy(alpha = 0.92f) else Color(0xFF1F2422),
                contentColor = if (hasSavedRun) Color(0xFF1F2422) else Color.White,
                accent = if (hasSavedRun) Color(0xFFEF3455) else SolitaireGlowYellow,
                onClick = onNewRun
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val dailyDone = remember(meta.dailyCompletedDate) {
                    meta.dailyCompletedDate == SolitaireRoguelikeEngine.todaySeedKey()
                }
                LobbySecondaryTile(
                    icon = Icons.Filled.Star,
                    label = if (dailyDone) "今日挑战 ✓" else "每日挑战",
                    modifier = Modifier.weight(1f),
                    onClick = onDaily
                )
                LobbySecondaryTile(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    label = "图鉴 ${meta.discoveredPerks.size}/${SolitaireRoguelikeEngine.PerkId.entries.size}",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSolidex
                )
                LobbySecondaryTile(
                    icon = Icons.Filled.Bolt,
                    label = "皇家强化",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenUpgrades
                )
            }
        }
    }
}

@Composable
private fun LobbyIconPill(icon: ImageVector, desc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.24f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun LobbyPrimaryButton(
    title: String,
    subtitle: String,
    bg: Color,
    contentColor: Color = Color.White,
    accent: Color = SolitaireGlowYellow,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable(onClick = onClick)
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
private fun LobbySecondaryTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.22f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// =========================================================================
// 2. RUN SETUP SCENE (Choose Starter Deck)
// =========================================================================
@Composable
private fun SolitaireSetupScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    cardBackColor: Color,
    selectedDeck: SolitaireRoguelikeEngine.StarterDeck,
    onSelectDeck: (SolitaireRoguelikeEngine.StarterDeck) -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onBack)
            Text("选择起始牌组", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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

            // Active meta bonuses summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.22f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("初始特权槽 ${meta.maxPerkSlots}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("初始变色 ${meta.starterFlips}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("初始金币 ${meta.starterCoins}", fontSize = 11.sp, color = SolitaireGlowYellow, fontWeight = FontWeight.SemiBold)
            }
        }

        LobbyPrimaryButton(
            title = "发牌开局",
            subtitle = "使用「${selectedDeck.title}」挑战第 1 关",
            bg = Color(0xFF1F2422),
            accent = SolitaireGlowYellow,
            onClick = onStart
        )
    }
}

// =========================================================================
// 3. PURE PORTRAIT GAME TABLE SCENE (5-layer solitaire(ish) layout)
// =========================================================================
@Composable
private fun SolitaireTableScene(
    run: SolitaireRoguelikeEngine.RunState,
    cardBackColor: Color,
    selection: SolitaireRoguelikeEngine.Selection?,
    compactStacks: Boolean,
    fastMode: Boolean,
    canUndo: Boolean,
    onToggleCompact: () -> Unit,
    onDrawCard: () -> Unit,
    onSelectWaste: () -> Unit,
    onColumnTap: (Int, Int?) -> Unit,
    onOpenScoreDetail: () -> Unit,
    onOpenStageInfo: () -> Unit,
    onUseItem: (SolitaireRoguelikeEngine.PowerItemType) -> Unit,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onUndo: () -> Unit,
    onToggleFast: () -> Unit,
    onSubmit: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenRules: () -> Unit
) {
    val preview = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
    val scoringCardIds = remember(run) {
        SolitaireRoguelikeEngine.extractScoringChains(run).flatten().map { it.id }.toSet()
    }
    val selectedCard = remember(run, selection) {
        when {
            selection == null -> null
            selection.fromWaste -> run.waste.lastOrNull()
            selection.colIndex in run.tableau.indices -> run.tableau[selection.colIndex].getOrNull(selection.startRow)
            else -> null
        }
    }
    val canSubmit = preview.totalScore > 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // --- Layer 1: Top Score Bar (Formula + Huge Score | Target + Stage) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenScoreDetail)
                    .padding(vertical = 1.dp, horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(
                    text = "(底分 ${SolitaireRoguelikeEngine.formatScore(preview.baseChips)} × 倍率 ${SolitaireRoguelikeEngine.formatScore(preview.flatMult)} ×${"%.2f".format(preview.xMult)})",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = SolitaireRoguelikeEngine.formatScore(run.currentScore),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-0.5).sp,
                    fontFamily = FontFamily.SansSerif
                )
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (run.kingChallenge != null) Color(0xFFDC2626) else Color.Black.copy(alpha = 0.25f))
                        .clickable(onClick = onOpenStageInfo)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = run.kingChallenge?.let { "国王 · ${it.title}" } ?: "第 ${run.stage} 关",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = "🎯 ${SolitaireRoguelikeEngine.formatScore(run.targetScore)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // --- Layer 2: Draw Pile (ref 5) + Waste + Overlapping Perk Fan (ref 4) + Compact Toggle ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Draw Pile (blue geometric back with stacked thickness & count pill)
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .clickable(enabled = run.stock.isNotEmpty() || run.waste.isNotEmpty()) { onDrawCard() },
                contentAlignment = Alignment.Center
            ) {
                if (run.stock.isNotEmpty()) {
                    SolitaireBlueCardBack(
                        modifier = Modifier.fillMaxSize(),
                        stackLayers = (run.stock.size).coerceIn(1, 3),
                        badgeCount = run.stock.size,
                        backColor = cardBackColor
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.18f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "重洗", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                            if (run.waste.isNotEmpty()) {
                                Text("重洗", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.82f))
                            }
                        }
                    }
                }
            }

            // Waste Card Slot
            val wasteTop = run.waste.lastOrNull()
            val wasteSelected = selection?.fromWaste == true
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .padding(top = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                if (wasteTop != null) {
                    SolitairePlayingCardFace(
                        card = wasteTop,
                        isSelected = wasteSelected,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onSelectWaste() }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.18f))
                    )
                }
            }

            // Active Perks Fan (collectible illustrated cards matching ref 4)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.16f))
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (run.perks.isEmpty()) {
                    Text(
                        text = "特权槽 (0/${run.maxPerkSlots})",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy((-10).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        run.perks.forEach { perk ->
                            val isTriggered = perk in preview.triggeredPerks
                            SolitairePerkArtCard(
                                perk = perk,
                                unlocked = true,
                                isTriggered = isTriggered,
                                modifier = Modifier
                                    .width(44.dp)
                                    .fillMaxHeight()
                                    .offset(y = if (isTriggered) (-3).dp else 0.dp)
                                    .clickable { onInspectPerk(perk) }
                            )
                        }
                    }
                }
            }

            // Stack Collapse / Expand button
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(66.dp)
                    .offset(y = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.22f))
                    .clickable { onToggleCompact() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (compactStacks) Icons.Filled.UnfoldMore else Icons.Filled.UnfoldLess,
                    contentDescription = if (compactStacks) "展开牌链" else "收紧牌链",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // --- Layer 3: Main 6-Column Tableau with Live Height Bonus Dashed Lines ---
        val heightTiers = listOf(
            Triple(0.42f, 4, "+20"),
            Triple(0.62f, 6, "+50"),
            Triple(0.80f, 8, "+100")
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Horizontal dashed stack-height bonus lines behind the tableau (glow yellow when reached!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                heightTiers.forEach { (frac, minLen, _) ->
                    val reached = preview.maxChainLength >= minLen
                    val y = size.height * frac
                    drawLine(
                        color = if (reached) SolitaireGlowYellow.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.22f),
                        start = Offset(0f, y),
                        end = Offset(size.width - 42f, y),
                        strokeWidth = if (reached) 2.4f else 1.6f,
                        pathEffect = dash
                    )
                }
            }
            // Right-side bonus tier labels
            heightTiers.forEach { (frac, minLen, bonus) ->
                val reached = preview.maxChainLength >= minLen
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = bonus,
                        fontSize = if (reached) 10.5.sp else 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (reached) SolitaireGlowYellow else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(y = maxHeight * frac - 7.dp)
                    )
                }
            }

            // 6 Vertical Playing Columns
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (c in 0 until 6) {
                    val col = run.tableau[c]
                    val isLockedCol = run.lockedColumnIndex == c
                    val canDropHere = !isLockedCol && selectedCard != null &&
                        !(selection?.fromWaste == false && selection.colIndex == c) &&
                        SolitaireRoguelikeEngine.canStackOn(selectedCard, col.lastOrNull(), run.perks)
                    val colGlow by animateColorAsState(
                        targetValue = when {
                            isLockedCol -> Color(0xFFF87171)
                            canDropHere -> SolitaireGlowYellow
                            else -> Color.Transparent
                        },
                        animationSpec = tween(140),
                        label = "col_glow"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                when {
                                    isLockedCol -> Color(0xFFEF4444).copy(alpha = 0.16f)
                                    canDropHere -> SolitaireGlowYellow.copy(alpha = 0.16f)
                                    else -> Color.Black.copy(alpha = 0.10f)
                                }
                            )
                            .border(if (canDropHere || isLockedCol) 1.5.dp else 0.dp, colGlow, RoundedCornerShape(9.dp))
                            .clickable(
                                enabled = !isLockedCol,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onColumnTap(c, null) }
                            .padding(2.dp)
                    ) {
                        if (isLockedCol) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "锁定",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp).size(18.dp)
                            )
                        } else if (col.isEmpty()) {
                            Text(
                                text = if (SolitaireRoguelikeEngine.PerkId.ANY_ON_EMPTY in run.perks) "任意" else "K",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp)
                            )
                        } else {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val cardH = 74.dp
                                val maxOffset = (maxHeight - cardH).coerceAtLeast(0.dp)
                                val idealStep = if (compactStacks) 18.dp else 28.dp
                                val stepDp = if (col.size <= 1) 0.dp
                                else (maxOffset / (col.size - 1)).coerceIn(10.dp, idealStep)
                                col.forEachIndexed { r, card ->
                                    val isSelected = selection?.fromWaste == false &&
                                        selection.colIndex == c &&
                                        selection.startRow >= 0 &&
                                        r >= selection.startRow
                                    val isScoring = card.id in scoringCardIds
                                    SolitairePlayingCardFace(
                                        card = card,
                                        isSelected = isSelected,
                                        isChainHighlight = isScoring,
                                        backColor = cardBackColor,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(cardH)
                                            .offset(y = stepDp * r)
                                            .clickable(
                                                enabled = !isLockedCol,
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { onColumnTap(c, r) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Layer 4: Consumable Modifier Strip + Quick Undo / Fast ---
        val activeItems = run.items.filter { it.value > 0 }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activeItems.isEmpty()) {
                    Text(
                        text = "道具槽（商店购买）",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.45f)
                    )
                } else {
                    activeItems.forEach { (item, count) ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.92f))
                                .clickable { onUseItem(item) }
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(item.shortTitle, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2422))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF3455))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text("×$count", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = if (canUndo) 0.28f else 0.12f))
                        .clickable(enabled = canUndo, onClick = onUndo),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "撤销",
                        tint = Color.White.copy(alpha = if (canUndo) 1f else 0.35f),
                        modifier = Modifier.size(17.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (fastMode) Color(0xFFF59E0B) else Color.Black.copy(alpha = 0.24f))
                        .clickable(onClick = onToggleFast),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Bolt,
                        contentDescription = "极速",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        // --- Layer 5: Bottom Action Bar (Coins | Menu + Info | ▶ Play/Submit) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coin pill
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFFACC15)))
                Text(
                    text = "${run.coins}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Center utility icons (Pause/Menu & Rules)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.26f))
                        .clickable(onClick = onOpenMenu),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "菜单", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.26f))
                        .clickable(onClick = onOpenRules),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = "规则", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            // Right primary Play / Submit button (ref screenshot ▶ pill!)
            val isLastHand = run.handsLeft <= 1
            val submitBorder = when {
                isLastHand -> Color(0xFFF87171)
                canSubmit -> SolitaireGlowYellow
                else -> Color.White.copy(alpha = 0.2f)
            }
            Row(
                modifier = Modifier
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(if (canSubmit) Color(0xFF1F2422) else Color(0xFF57534E))
                    .border(1.5.dp, submitBorder, CircleShape)
                    .clickable(onClick = onSubmit)
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (canSubmit) "结算本轮" else "弃牌重整",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "余 ${run.handsLeft}/${run.maxHands} · +${SolitaireRoguelikeEngine.formatScore(preview.totalScore)}",
                        fontSize = 9.sp,
                        color = when {
                            isLastHand -> Color(0xFFFCA5A5)
                            canSubmit -> SolitaireGlowYellow
                            else -> Color.White.copy(alpha = 0.7f)
                        }
                    )
                }
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = if (isLastHand) Color(0xFFF87171) else if (canSubmit) SolitaireGlowYellow else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// =========================================================================
// 4. DEDICATED SHOP SCENE
// =========================================================================
@Composable
private fun SolitaireShopScene(
    run: SolitaireRoguelikeEngine.RunState,
    onBuy: (String) -> Unit,
    onReroll: () -> Unit,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onNextStage: () -> Unit,
    onBackToLobby: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "回大厅", onClick = onBackToLobby)
                Column {
                    Text("过关商店", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("已通过第 ${run.stage} 关", fontSize = 11.sp, color = Color.White.copy(alpha = 0.78f))
                }
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFACC15)))
                Text("${run.coins} 金币", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
        }

        // Owned perks row (tap to sell!)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "已装备特权卡（${run.perks.size}/${run.maxPerkSlots}，点击可半价出售）",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.85f)
            )
            if (run.perks.isEmpty()) {
                Text("暂无特权卡，快从下方货架选购吧", fontSize = 11.sp, color = Color.White.copy(alpha = 0.55f))
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    run.perks.forEach { perk ->
                        SolitairePerkArtCard(
                            perk = perk,
                            unlocked = true,
                            showLabel = true,
                            modifier = Modifier
                                .width(62.dp)
                                .height(86.dp)
                                .clickable { onInspectPerk(perk) }
                        )
                    }
                }
            }
        }

        // Owned items row (so players can see what consumables they already hold)
        val ownedItems = run.items.filter { it.value > 0 }
        if (ownedItems.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("已有道具：", fontSize = 10.sp, color = Color.White.copy(alpha = 0.72f))
                ownedItems.forEach { (item, count) ->
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.24f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.shortTitle, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        Text("×$count", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SolitaireGlowYellow)
                    }
                }
            }
        }

        // Shelf Offers
        val slotsFull = run.perks.size >= run.maxPerkSlots
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            run.shopOffers.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { offer ->
                        val blockedBySlotFull = offer.perk != null && slotsFull && offer.perk != SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT
                        val affordable = !offer.purchased && !blockedBySlotFull && run.coins >= offer.cost
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(3.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (offer.purchased) Color.Black.copy(alpha = 0.18f) else Color(0xFFF5F2EB))
                                .clickable(enabled = affordable) { onBuy(offer.id) }
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (offer.perk != null) {
                                SolitairePerkArtCard(
                                    perk = offer.perk,
                                    unlocked = !offer.purchased,
                                    modifier = Modifier.width(64.dp).height(88.dp)
                                )
                                Text(
                                    text = offer.perk.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (offer.purchased) Color.White.copy(alpha = 0.5f) else Color(0xFF1F2422),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = offer.perk.desc,
                                    fontSize = 10.sp,
                                    color = if (offer.purchased) Color.White.copy(alpha = 0.4f) else Color(0xFF57534E),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 13.sp
                                )
                            } else if (offer.item != null) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFEF3455).copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = Color(0xFFEF3455), modifier = Modifier.size(30.dp))
                                }
                                Text(
                                    text = offer.item.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (offer.purchased) Color.White.copy(alpha = 0.5f) else Color(0xFF1F2422)
                                )
                                Text(
                                    text = offer.item.desc,
                                    fontSize = 10.sp,
                                    color = if (offer.purchased) Color.White.copy(alpha = 0.4f) else Color(0xFF57534E),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    lineHeight = 13.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            offer.purchased -> Color.Black.copy(alpha = 0.25f)
                                            blockedBySlotFull -> Color(0xFF991B1B).copy(alpha = 0.16f)
                                            affordable -> Color(0xFF1F2422)
                                            else -> Color(0xFFD6CEC0)
                                        }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = when {
                                        offer.purchased -> "已购入"
                                        blockedBySlotFull -> "槽位已满"
                                        else -> "${offer.cost} 金币"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        offer.purchased -> Color.White.copy(alpha = 0.85f)
                                        blockedBySlotFull -> Color(0xFFB91C1C)
                                        affordable -> SolitaireGlowYellow
                                        else -> Color(0xFF57534E)
                                    }
                                )
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Bottom actions
        val nextStage = run.stage + 1
        val nextIsBoss = nextStage % 3 == 0
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.26f))
                    .clickable(enabled = run.coins >= run.rerollCost, onClick = onReroll)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "刷新 (${run.rerollCost}币)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (run.coins >= run.rerollCost) Color.White else Color.White.copy(alpha = 0.4f)
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .shadow(6.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (nextIsBoss) Color(0xFF991B1B) else Color(0xFF1F2422))
                    .border(1.5.dp, if (nextIsBoss) Color(0xFFFCA5A5) else SolitaireGlowYellow, RoundedCornerShape(16.dp))
                    .clickable(onClick = onNextStage)
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (nextIsBoss) "迎战国王 · 第 $nextStage 关" else "出发第 $nextStage 关",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = if (nextIsBoss) Color(0xFFFDE047) else SolitaireGlowYellow, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// =========================================================================
// 5. DEDICATED GAME OVER / RUN SUMMARY SCENE
// =========================================================================
@Composable
private fun SolitaireGameOverScene(
    run: SolitaireRoguelikeEngine.RunState,
    meta: SolitaireRoguelikeEngine.MetaProgress,
    onRestart: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onBackToLobby: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("本局结算", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.78f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_game_solitaire),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(72.dp)
            )
            Text("闯关结束", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color.White)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryRow("抵达关卡", "第 ${run.stage} 关（最高 ${meta.bestStage}）")
                SummaryRow("本关得分", "${SolitaireRoguelikeEngine.formatScore(run.currentScore)} / ${SolitaireRoguelikeEngine.formatScore(run.targetScore)}")
                SummaryRow("历史最高单轮", SolitaireRoguelikeEngine.formatScore(meta.bestSingleScore))
                SummaryRow("本局获得徽记", "+${run.lastEarnedMeta}（总计 ${meta.metaCoins}）", highlight = true)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LobbyPrimaryButton(
                title = "再战一局",
                subtitle = "重新挑选牌组出发",
                bg = Color(0xFF1F2422),
                accent = SolitaireGlowYellow,
                onClick = onRestart
            )
            val canUpgrade =
                (meta.extraPerkSlotLevel < 2 && meta.metaCoins >= 10 + meta.extraPerkSlotLevel * 12) ||
                (meta.starterFlipLevel < 2 && meta.metaCoins >= 8 + meta.starterFlipLevel * 10) ||
                (meta.starterCoinLevel < 3 && meta.metaCoins >= 6 + meta.starterCoinLevel * 8)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LobbySecondaryTile(
                    icon = Icons.Filled.Bolt,
                    label = if (canUpgrade) "皇家强化 · 可升" else "皇家强化",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenUpgrades
                )
                LobbySecondaryTile(Icons.AutoMirrored.Filled.ArrowBack, "返回大厅", Modifier.weight(1f), onBackToLobby)
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, highlight: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.78f))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (highlight) SolitaireGlowYellow else Color.White)
    }
}

// =========================================================================
// 6. DEDICATED FULL-SCREEN SOLIDEX (PERK CODEX) SCENE (ref 4!)
// =========================================================================
@Composable
private fun SolitaireSolidexScene(
    discovered: Set<SolitaireRoguelikeEngine.PerkId>,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onBack: () -> Unit
) {
    val categories = listOf("全部", "筹码", "倍率", "乘区", "成长", "复触", "规则", "经济")
    var selectedCat by remember { mutableStateOf("全部") }
    val filtered = remember(selectedCat) {
        if (selectedCat == "全部") SolitaireRoguelikeEngine.PerkId.entries
        else SolitaireRoguelikeEngine.PerkId.entries.filter { it.category == selectedCat }
    }
    val pct = (discovered.size * 100 / SolitaireRoguelikeEngine.PerkId.entries.size.coerceAtLeast(1))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3EFE2))
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header matching ref 4 ("技能卡牌 (XX% 已发现)")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.08f))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color(0xFF1F2422), modifier = Modifier.size(18.dp))
                }
                Text("技能卡牌", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF1F2422))
            }
            Text(
                text = "($pct% 已发现 · ${discovered.size}/${SolitaireRoguelikeEngine.PerkId.entries.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF57534E)
            )
        }

        // Horizontally scrollable category pills
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            categories.forEach { cat ->
                val active = selectedCat == cat
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) Color(0xFF1F2422) else Color.Black.copy(alpha = 0.08f))
                        .clickable { selectedCat = cat }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        color = if (active) SolitaireGlowYellow else Color(0xFF1F2422)
                    )
                }
            }
        }

        // 4-column collectible poster grid matching ref 4
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            filtered.chunked(4).forEach { rowPerks ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPerks.forEach { perk ->
                        val unlocked = perk in discovered
                        SolitairePerkArtCard(
                            perk = perk,
                            unlocked = unlocked,
                            showLabel = true,
                            cornerRadius = 10.dp,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.72f)
                                .clickable { onInspectPerk(perk) }
                        )
                    }
                    repeat(4 - rowPerks.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// =========================================================================
// 7. DEDICATED FULL-SCREEN ROYAL UPGRADES SCENE
// =========================================================================
@Composable
private fun SolitaireUpgradesScene(
    meta: SolitaireRoguelikeEngine.MetaProgress,
    onUpgrade: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onBack)
                Text("皇家强化", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("徽记 ${meta.metaCoins}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = SolitaireGlowYellow)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            UpgradeCardRow(
                title = "特权卡槽扩容",
                desc = "开局可同时装备更多特权卡（当前上限 ${meta.maxPerkSlots} 张）",
                level = "${meta.extraPerkSlotLevel}/2",
                cost = if (meta.extraPerkSlotLevel >= 2) null else 10 + meta.extraPerkSlotLevel * 12,
                metaCoins = meta.metaCoins,
                onClick = { onUpgrade("slot") }
            )
            UpgradeCardRow(
                title = "初始变色刷",
                desc = "每局开局自带的变色刷道具数量（当前 ${meta.starterFlips} 个）",
                level = "${meta.starterFlipLevel}/2",
                cost = if (meta.starterFlipLevel >= 2) null else 8 + meta.starterFlipLevel * 10,
                metaCoins = meta.metaCoins,
                onClick = { onUpgrade("flip") }
            )
            UpgradeCardRow(
                title = "初始启动金币",
                desc = "每局开局自带的金币数量（当前 ${meta.starterCoins} 金币）",
                level = "${meta.starterCoinLevel}/3",
                cost = if (meta.starterCoinLevel >= 3) null else 6 + meta.starterCoinLevel * 8,
                metaCoins = meta.metaCoins,
                onClick = { onUpgrade("coin") }
            )
        }
    }
}

@Composable
private fun UpgradeCardRow(
    title: String,
    desc: String,
    level: String,
    cost: Int?,
    metaCoins: Int,
    onClick: () -> Unit
) {
    val canBuy = cost != null && metaCoins >= cost
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF5F2EB))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1F2422))
                Text(level, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
            }
            Text(desc, fontSize = 11.sp, color = Color(0xFF57534E), lineHeight = 16.sp)
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (canBuy) Color(0xFF1F2422) else Color(0xFFD6CEC0))
                .clickable(enabled = canBuy, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (cost == null) "已满级" else "$cost 徽记",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (canBuy) SolitaireGlowYellow else Color(0xFF57534E)
            )
        }
    }
}

// =========================================================================
// FULL-SCREEN PAUSE MENU OVERLAY (Edge-to-Edge Scrim)
// =========================================================================
@Composable
private fun SolitairePauseMenuOverlay(
    fastMode: Boolean,
    tableTheme: SolitaireTableTheme,
    onSelectTableTheme: (SolitaireTableTheme) -> Unit,
    cardBackTheme: SolitaireCardBackTheme,
    onSelectCardBackTheme: (SolitaireCardBackTheme) -> Unit,
    onResume: () -> Unit,
    onToggleFast: () -> Unit,
    onOpenSolidex: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onOpenRules: () -> Unit,
    onRestart: () -> Unit,
    onBackToLobby: () -> Unit,
    onExitAppGame: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onResume
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .shadow(12.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFF5F2EB))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("暂停菜单", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF1F2422))
                Icon(Icons.Filled.Close, contentDescription = "关闭", tint = Color(0xFF57534E), modifier = Modifier.size(22.dp).clickable(onClick = onResume))
            }
            PauseMenuButton("继续牌局", Color(0xFF1F2422), SolitaireGlowYellow, onResume)

            // Tabletop felt color swatches
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "牌桌绒布：${tableTheme.title}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF57534E)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SolitaireTableTheme.entries.forEach { t ->
                        val active = tableTheme == t
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (t == SolitaireTableTheme.AUTO) {
                                        Brush.sweepGradient(
                                            listOf(
                                                SolitaireTableTheme.EMERALD.swatch,
                                                SolitaireTableTheme.ROYAL_BLUE.swatch,
                                                SolitaireTableTheme.CRIMSON.swatch,
                                                SolitaireTableTheme.CARAMEL.swatch,
                                                SolitaireTableTheme.EMERALD.swatch
                                            )
                                        )
                                    } else {
                                        Brush.linearGradient(listOf(t.top, t.bottom))
                                    }
                                )
                                .border(
                                    width = if (active) 2.5.dp else 1.dp,
                                    color = if (active) Color(0xFF1F2422) else Color.Black.copy(alpha = 0.14f),
                                    shape = CircleShape
                                )
                                .clickable { onSelectTableTheme(t) }
                        )
                    }
                }
            }

            // Card back color swatches
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "卡背配色：${cardBackTheme.title}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF57534E)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SolitaireCardBackTheme.entries.forEach { b ->
                        val active = cardBackTheme == b
                        Box(
                            modifier = Modifier
                                .size(30.dp, 38.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(
                                    width = if (active) 2.dp else 0.8.dp,
                                    color = if (active) Color(0xFF1F2422) else Color.Black.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { onSelectCardBackTheme(b) }
                        ) {
                            if (b == SolitaireCardBackTheme.FOLLOW_TABLE) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(SolitaireCardBackBlue, SolitaireCardRed)
                                            )
                                        )
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("自动", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            } else {
                                SolitaireBlueCardBack(
                                    modifier = Modifier.fillMaxSize(),
                                    cornerRadius = 5.dp,
                                    stackLayers = 0,
                                    backColor = b.color
                                )
                            }
                        }
                    }
                }
            }

            PauseMenuButton(if (fastMode) "极速动画：已开启" else "极速动画：已关闭", Color(0xFFE7E0D3), Color(0xFF1F2422), onToggleFast)
            PauseMenuButton("技能卡牌图鉴（Solidex）", Color(0xFFE7E0D3), Color(0xFF1F2422), onOpenSolidex)
            PauseMenuButton("皇家永久强化", Color(0xFFE7E0D3), Color(0xFF1F2422), onOpenUpgrades)
            PauseMenuButton("游戏规则说明", Color(0xFFE7E0D3), Color(0xFF1F2422), onOpenRules)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("重开新局", Color(0xFFFEE2E2), Color(0xFFDC2626), onRestart)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("返回大厅", Color(0xFFE7E0D3), Color(0xFF1F2422), onBackToLobby)
                }
            }
            Text(
                text = "退出返回 CardPocket",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF78716C),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onExitAppGame)
                    .padding(vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun PauseMenuButton(text: String, bg: Color, textColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}

@Composable
private fun ScoreDetailLine(label: String, value: String, accent: Color? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = accent ?: MaterialTheme.colorScheme.onSurface
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
