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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.data.SolitaireSfx
import com.koining.cardpocket.data.SolitaireSfxPlayer
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.components.stableStatusBarsPadding
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal const val KEY_SOLITAIRE_RUN = "solitaire_roguelike_run"
internal const val KEY_SOLITAIRE_META = "solitaire_roguelike_meta"
internal const val KEY_SOLITAIRE_FAST_MODE = "solitaire_roguelike_fast_mode"
internal const val KEY_SOLITAIRE_TABLE_THEME = "solitaire_roguelike_table_theme"
internal const val KEY_SOLITAIRE_CARD_BACK = "solitaire_roguelike_card_back"
internal const val KEY_SOLITAIRE_GUIDE_DONE = "solitaire_roguelike_guide_done"
internal const val KEY_SOLITAIRE_BGM_TRACK = "solitaire_roguelike_bgm_track"
internal const val KEY_SOLITAIRE_BGM_VOLUME = "solitaire_roguelike_bgm_volume"
internal const val KEY_SOLITAIRE_CUSTOM_BGM_URI = "solitaire_roguelike_custom_bgm_uri"
internal const val KEY_SOLITAIRE_CUSTOM_BGM_NAME = "solitaire_roguelike_custom_bgm_name"
internal const val KEY_SOLITAIRE_SFX_ENABLED = "solitaire_roguelike_sfx_enabled"
internal const val KEY_SOLITAIRE_LIMIT_RESHUFFLE = "solitaire_roguelike_limit_reshuffle"

private val SolitairePaperSurface = Color(0xFFF5F2EB)
private val SolitaireInkDark = Color(0xFF1F2422)
private val SolitaireMutedInk = Color(0xFF57534E)
private val SolitaireChipSoft = Color(0xFFE7E0D3)

private enum class SolitaireRoute {
    LOBBY, SETUP, TABLE, SHOP, GAME_OVER, SOLIDEX, UPGRADES
}

private enum class SolitaireGuideStep(val message: String, val badge: String) {
    DRAW("点击左上蓝色牌库发牌，或点牌桌上任意牌开始接龙", "1/3"),
    STACK("点击亮黄高亮的目标列堆叠，或再点一次选中牌自动落位", "2/3"),
    SUBMIT("已凑出可计分长链！点右下 ▶ 结算得分（越过虚线额外加底分）", "3/3"),
    SHOP("过关商店：用金币购买「技能卡」或「道具」，点上方已装备卡可半价出售", "商店"),
    PERKS("特权卡槽：会联动触发的卡牌会自动抬升亮黄发光，点击可查看详情", "技巧")
}

private data class SolitaireSellBurstData(
    val perk: SolitaireRoguelikeEngine.PerkId,
    val topLeft: Offset,
    val refund: Int
)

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

    var route by rememberSaveable { mutableStateOf(SolitaireRoute.LOBBY) }
    var previousRoute by rememberSaveable { mutableStateOf(SolitaireRoute.LOBBY) }
    var undoStack by remember { mutableStateOf<List<SolitaireRoguelikeEngine.RunState>>(emptyList()) }
    var selection by remember { mutableStateOf<SolitaireRoguelikeEngine.Selection?>(null) }
    var selectedDeck by rememberSaveable { mutableStateOf(run.starterDeck) }
    var compactStacks by rememberSaveable { mutableStateOf(false) }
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

    var showPauseMenu by rememberSaveable { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var showScoreDetail by remember { mutableStateOf(false) }
    var showStageInfo by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showMusicDialog by remember { mutableStateOf(false) }
    var bgmTrack by remember {
        val savedName = prefs.getString(KEY_SOLITAIRE_BGM_TRACK, SolitaireBgmTrack.JAZZ_LOUNGE.name)
        val parsed = SolitaireBgmTrack.entries.firstOrNull { it.name == savedName } ?: SolitaireBgmTrack.JAZZ_LOUNGE
        mutableStateOf(parsed)
    }
    var lastActiveBgmTrack by remember {
        mutableStateOf(if (bgmTrack != SolitaireBgmTrack.OFF) bgmTrack else SolitaireBgmTrack.JAZZ_LOUNGE)
    }
    var bgmVolume by remember {
        mutableStateOf(prefs.getFloat(KEY_SOLITAIRE_BGM_VOLUME, 0.50f).coerceIn(0f, 1f))
    }
    var customBgmUri by remember {
        mutableStateOf(prefs.getString(KEY_SOLITAIRE_CUSTOM_BGM_URI, null)?.let { runCatching { Uri.parse(it) }.getOrNull() })
    }
    var customBgmName by remember {
        mutableStateOf(prefs.getString(KEY_SOLITAIRE_CUSTOM_BGM_NAME, null))
    }
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "已导入音频"
            customBgmUri = uri
            customBgmName = displayName
            bgmTrack = SolitaireBgmTrack.CUSTOM
            lastActiveBgmTrack = SolitaireBgmTrack.CUSTOM
            prefs.edit()
                .putString(KEY_SOLITAIRE_CUSTOM_BGM_URI, uri.toString())
                .putString(KEY_SOLITAIRE_CUSTOM_BGM_NAME, displayName)
                .putString(KEY_SOLITAIRE_BGM_TRACK, SolitaireBgmTrack.CUSTOM.name)
                .apply()
        }
    }
    val bgmPlayer = remember { SolitaireBgmPlayer() }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(bgmTrack, bgmVolume, customBgmUri) {
        if (bgmTrack != SolitaireBgmTrack.OFF) {
            lastActiveBgmTrack = bgmTrack
        }
        bgmPlayer.setVolume(bgmVolume)
        bgmPlayer.play(bgmTrack, context = context, customUri = customBgmUri)
    }
    val toggleQuickMute: () -> Unit = {
        val next = if (bgmTrack == SolitaireBgmTrack.OFF) lastActiveBgmTrack else SolitaireBgmTrack.OFF
        bgmTrack = next
        prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, next.name).apply()
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> bgmPlayer.setPaused(true)
                Lifecycle.Event.ON_RESUME -> bgmPlayer.setPaused(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            bgmPlayer.stop()
        }
    }
    var sfxEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_SFX_ENABLED, true)) }
    val sfxPlayer = remember { SolitaireSfxPlayer() }
    LaunchedEffect(sfxEnabled) {
        sfxPlayer.enabled = sfxEnabled
    }
    var limitReshuffles by rememberSaveable { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_LIMIT_RESHUFFLE, false)) }
    var showRestartConfirm by remember { mutableStateOf(false) }
    var showRedrawConfirm by remember { mutableStateOf(false) }
    var inspectedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var inspectedPerkCanSell by remember { mutableStateOf(false) }
    var inspectedPerkUnlocked by remember { mutableStateOf(true) }
    var scoringBanner by remember { mutableStateOf<String?>(null) }
    var lastScorePopup by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var lastItemCast by remember { mutableStateOf<Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>?>(null) } // item, cardId, tick
    var itemCastTick by remember { mutableStateOf(0) }
    var perkPulseTick by remember { mutableStateOf(0) }
    var celebrationTick by remember { mutableStateOf(0) }
    var completedGuides by remember {
        val raw = prefs.getString(KEY_SOLITAIRE_GUIDE_DONE, "") ?: ""
        val parsed = raw.split(",").mapNotNull { name ->
            SolitaireGuideStep.entries.firstOrNull { it.name == name }
        }.toSet()
        mutableStateOf(parsed)
    }

    fun persistGuides(next: Set<SolitaireGuideStep>) {
        completedGuides = next
        prefs.edit().putString(KEY_SOLITAIRE_GUIDE_DONE, next.joinToString(",") { it.name }).apply()
    }

    fun markGuideDone(step: SolitaireGuideStep) {
        if (step !in completedGuides) {
            persistGuides(completedGuides + step)
        }
    }

    fun skipAllGuides() {
        persistGuides(SolitaireGuideStep.entries.toSet())
    }

    fun resetGuides() {
        persistGuides(emptySet())
    }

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
        val fresh = SolitaireRoguelikeEngine.newRun(
            meta = meta,
            deck = deck,
            isDaily = isDaily,
            limitReshuffles = if (isDaily) false else limitReshuffles
        )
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
                transitionSpec = {
                    val dur = if (fastMode) 120 else 230
                    (fadeIn(tween(dur)) + slideInVertically(tween(dur)) { it / 28 }) togetherWith
                        (fadeOut(tween((dur * 0.72f).toInt())) + slideOutVertically(tween((dur * 0.72f).toInt())) { -it / 42 })
                },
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
                        bgmMuted = bgmTrack == SolitaireBgmTrack.OFF,
                        onOpenMusic = { showMusicDialog = true },
                        onOpenRules = { showRules = true },
                        onExit = onBack
                    )

                    SolitaireRoute.SETUP -> SolitaireSetupScene(
                        meta = meta,
                        cardBackColor = resolvedBackColor,
                        feltTopColor = tableTheme.resolveForStage(run.stage).top.let { c ->
                            val dim = if (isDark) 0.78f else 1f
                            Color(c.red * dim, c.green * dim, c.blue * dim, 1f)
                        },
                        selectedDeck = selectedDeck,
                        limitReshuffles = limitReshuffles,
                        onToggleLimitReshuffles = {
                            limitReshuffles = !limitReshuffles
                            prefs.edit().putBoolean(KEY_SOLITAIRE_LIMIT_RESHUFFLE, limitReshuffles).apply()
                        },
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
                        lastItemCast = lastItemCast,
                        perkPulseTick = perkPulseTick,
                        lastScorePopup = lastScorePopup,
                        onToggleCompact = { compactStacks = !compactStacks },
                        onDrawCard = {
                            val wasEmpty = run.stock.isEmpty() && run.waste.isNotEmpty()
                            val next = SolitaireRoguelikeEngine.drawCard(run)
                            if (wasEmpty && next == run) {
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "金币不足，无法继续重洗"
                            } else {
                                markGuideDone(SolitaireGuideStep.DRAW)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(if (wasEmpty) SolitaireSfx.SHUFFLE else SolitaireSfx.DEAL)
                                pushUndo(run)
                                selection = null
                                run = next
                                persistRun(next)
                            }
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
                                    markGuideDone(SolitaireGuideStep.STACK)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.STACK)
                                    pushUndo(run)
                                    selection = null
                                    run = moved
                                    persistRun(moved)
                                } else {
                                    selection = null
                                }
                            } else {
                                markGuideDone(SolitaireGuideStep.DRAW)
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
                                    markGuideDone(SolitaireGuideStep.DRAW)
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
                                    markGuideDone(SolitaireGuideStep.STACK)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.STACK)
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
                                    markGuideDone(SolitaireGuideStep.STACK)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.STACK)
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
                            val curSel = selection
                            val targetCardId = when {
                                curSel?.fromWaste == true -> run.waste.lastOrNull()?.id
                                curSel != null && curSel.colIndex in run.tableau.indices ->
                                    run.tableau[curSel.colIndex].getOrNull(curSel.startRow)?.id
                                else -> null
                            }
                            val res = SolitaireRoguelikeEngine.useItemOnCard(run, item, selection)
                            if (res != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) SolitaireSfx.SHUFFLE else SolitaireSfx.ITEM)
                                pushUndo(run)
                                if (targetCardId != null) {
                                    itemCastTick++
                                    lastItemCast = Triple(item, targetCardId, itemCastTick)
                                }
                                if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                    selection = null
                                }
                                run = res
                                persistRun(res)
                                scoringBanner = "已使用「${item.shortTitle}」"
                            } else {
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                    "当前没有可重洗的废牌"
                                } else {
                                    "请先点击选中一张牌再使用「${item.shortTitle}」"
                                }
                            }
                        },
                        onInspectPerk = { perk ->
                            markGuideDone(SolitaireGuideStep.PERKS)
                            inspectedPerk = perk
                            inspectedPerkCanSell = true
                            inspectedPerkUnlocked = true
                        },
                        onSellPerk = { perk ->
                            val refund = (perk.cost / 2).coerceAtLeast(2)
                            SolitaireRoguelikeEngine.sellPerk(run, perk)?.let { sold ->
                                sfxPlayer.play(SolitaireSfx.SELL)
                                run = sold
                                persistRun(sold)
                                scoringBanner = "已出售「${perk.title}」+$refund 金币"
                            }
                        },
                        onUndo = {
                            undoStack.lastOrNull()?.let { prev ->
                                sfxPlayer.play(SolitaireSfx.DEAL)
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
                                markGuideDone(SolitaireGuideStep.SUBMIT)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val (nextRun, breakdown, nextMeta) = SolitaireRoguelikeEngine.submitScoreHand(run, meta)
                                perkPulseTick++
                                lastScorePopup = "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)}" to perkPulseTick
                                run = nextRun
                                meta = nextMeta
                                undoStack = emptyList()
                                selection = null
                                persistRun(nextRun)
                                persistMeta(nextMeta)
                                scoringBanner = "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)} 分！"
                                if (nextRun.phase == SolitaireRoguelikeEngine.Phase.SHOP) {
                                    sfxPlayer.play(SolitaireSfx.CLEAR)
                                    celebrationTick++
                                    route = SolitaireRoute.SHOP
                                } else if (nextRun.phase == SolitaireRoguelikeEngine.Phase.GAME_OVER) {
                                    sfxPlayer.play(SolitaireSfx.ERROR)
                                    route = SolitaireRoute.GAME_OVER
                                } else {
                                    sfxPlayer.play(SolitaireSfx.SCORE)
                                }
                            } else if (run.handsLeft <= 1) {
                                showRedrawConfirm = true
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.SHUFFLE)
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
                        onOpenRules = { showRules = true },
                        bgmMuted = bgmTrack == SolitaireBgmTrack.OFF,
                        onToggleMute = toggleQuickMute,
                        onDirectMove = { sel, dstCol ->
                            val moved = SolitaireRoguelikeEngine.moveSelection(run, sel, dstCol)
                            if (moved != null) {
                                markGuideDone(SolitaireGuideStep.STACK)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.STACK)
                                pushUndo(run)
                                selection = null
                                run = moved
                                persistRun(moved)
                            }
                        }
                    )

                    SolitaireRoute.SHOP -> SolitaireShopScene(
                        run = run,
                        fastMode = fastMode,
                        onBuy = { offerId ->
                            SolitaireRoguelikeEngine.buyOffer(run, offerId)?.let { bought ->
                                markGuideDone(SolitaireGuideStep.SHOP)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.BUY)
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
                        onToggleLock = { offerId ->
                            val target = run.shopOffers.firstOrNull { it.id == offerId }
                            val lockCost = SolitaireRoguelikeEngine.lockCostFor(run)
                            val updated = SolitaireRoguelikeEngine.toggleLockOffer(run, offerId)
                            if (updated != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(if (target?.locked == true) SolitaireSfx.DEAL else SolitaireSfx.ITEM)
                                run = updated
                                persistRun(updated)
                                scoringBanner = if (target?.locked == true) {
                                    "已解锁商品（不退还金币）"
                                } else {
                                    "已锁定商品（-${lockCost} 金币）"
                                }
                            } else {
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "金币不足，锁定需 $lockCost 金币"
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

            // Stage-clear golden confetti particle burst
            SolitaireConfettiOverlay(triggerTick = celebrationTick, fastMode = fastMode)

            // Contextual interactive first-time coach-mark banner
            val activeGuideStep: SolitaireGuideStep? = remember(route, completedGuides, selection, run.perks.size, run.tableau, run.waste) {
                if (showPauseMenu || showRules || showScoreDetail || showStageInfo || inspectedPerk != null) {
                    null
                } else when (route) {
                    SolitaireRoute.SHOP -> if (SolitaireGuideStep.SHOP !in completedGuides) SolitaireGuideStep.SHOP else null
                    SolitaireRoute.TABLE -> {
                        val canSubmitNow = SolitaireRoguelikeEngine.calculateScorePreview(run).totalScore > 0.0
                        when {
                            SolitaireGuideStep.DRAW !in completedGuides -> SolitaireGuideStep.DRAW
                            selection != null && SolitaireGuideStep.STACK !in completedGuides -> SolitaireGuideStep.STACK
                            canSubmitNow && SolitaireGuideStep.SUBMIT !in completedGuides -> SolitaireGuideStep.SUBMIT
                            run.perks.isNotEmpty() && SolitaireGuideStep.PERKS !in completedGuides -> SolitaireGuideStep.PERKS
                            else -> null
                        }
                    }
                    else -> null
                }
            }
            activeGuideStep?.let { step ->
                SolitaireCoachMarkBanner(
                    step = step,
                    onGotIt = { markGuideDone(step) },
                    onSkipAll = { skipAllGuides() },
                    modifier = Modifier
                        .align(
                            when (step) {
                                SolitaireGuideStep.SUBMIT -> Alignment.BottomCenter
                                SolitaireGuideStep.SHOP -> Alignment.TopCenter
                                else -> Alignment.TopCenter
                            }
                        )
                        .safeDrawingPadding()
                        .padding(
                            top = if (step == SolitaireGuideStep.SUBMIT) 0.dp else 148.dp,
                            bottom = if (step == SolitaireGuideStep.SUBMIT) 84.dp else 0.dp,
                            start = 16.dp,
                            end = 16.dp
                        )
                )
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
                    bgmTrackTitle = bgmTrack.title,
                    onOpenMusic = {
                        showPauseMenu = false
                        showMusicDialog = true
                    },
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
                    onResetGuides = {
                        resetGuides()
                        showPauseMenu = false
                        scoringBanner = "已重置新手引导"
                    },
                    onRestart = {
                        showPauseMenu = false
                        showRestartConfirm = true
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
            SolitaireDialogCard(modifier = Modifier.fillMaxWidth(0.86f)) {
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
                                fontWeight = FontWeight.Bold,
                                color = SolitaireInkDark
                            )
                            Text(
                                text = if (inspectedPerkUnlocked) "${perk.category} · 价值 ${perk.cost} 金币" else "${perk.category} · 尚未发现",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (inspectedPerkUnlocked) Color(0xFFD97706) else SolitaireMutedInk
                            )
                            Text(
                                text = if (inspectedPerkUnlocked) perk.desc else "在过关商店中购入此特权卡即可解锁完整图鉴与插画。",
                                style = MaterialTheme.typography.bodySmall,
                                color = SolitaireInkDark.copy(alpha = 0.88f),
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
                                color = Color(0xFFDC2626),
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
                        SolitaireDialogButton(text = "知道了", onClick = { inspectedPerk = null })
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
            SolitaireDialogCard(modifier = Modifier.fillMaxWidth(0.86f)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("外观主题", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SolitaireInkDark)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("牌桌绒布：${tableTheme.title}", style = MaterialTheme.typography.labelLarge, color = SolitaireMutedInk)
                        SolitaireTableThemeSwatches(
                            tableTheme = tableTheme,
                            onSelectTableTheme = { t ->
                                tableTheme = t
                                prefs.edit().putString(KEY_SOLITAIRE_TABLE_THEME, t.name).apply()
                            }
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("卡背配色：${cardBackTheme.title}", style = MaterialTheme.typography.labelLarge, color = SolitaireMutedInk)
                        SolitaireCardBackSwatches(
                            cardBackTheme = cardBackTheme,
                            onSelectCardBackTheme = { b ->
                                cardBackTheme = b
                                prefs.edit().putString(KEY_SOLITAIRE_CARD_BACK, b.name).apply()
                            }
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        SolitaireDialogButton(text = "完成", onClick = { showThemeDialog = false })
                    }
                }
            }
        }
    }

    // Music picker dialog (accessible from Lobby top bar & Pause Menu)
    if (showMusicDialog) {
        Dialog(
            onDismissRequest = { showMusicDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            SolitaireDialogCard(modifier = Modifier.fillMaxWidth(0.88f)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "音频设置",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SolitaireInkDark
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SolitaireBgmTrack.entries.forEach { t ->
                            val selected = bgmTrack == t
                            val isCustom = t == SolitaireBgmTrack.CUSTOM
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) SolitaireInkDark else SolitaireChipSoft.copy(alpha = 0.72f))
                                    .clickable {
                                        if (isCustom && customBgmUri == null) {
                                            audioPickerLauncher.launch(arrayOf("audio/*"))
                                        } else {
                                            bgmTrack = t
                                            prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, t.name).apply()
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Text(
                                        text = t.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) SolitaireGlowYellow else SolitaireInkDark
                                    )
                                    Text(
                                        text = if (isCustom) (customBgmName ?: "点击导入本地音频") else t.subtitle,
                                        fontSize = 10.sp,
                                        color = if (selected) Color.White.copy(alpha = 0.76f) else SolitaireMutedInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isCustom) {
                                    Box(
                                        modifier = Modifier
                                            .padding(start = 8.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) SolitaireGlowYellow else SolitaireInkDark)
                                            .clickable { audioPickerLauncher.launch(arrayOf("audio/*")) }
                                            .padding(horizontal = 9.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (customBgmUri == null) "导入" else "更换",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) SolitaireInkDark else SolitaireGlowYellow
                                        )
                                    }
                                } else if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = SolitaireGlowYellow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Audio Controls Section: Custom Tactile Volume Slider + SFX Toggle grouped together
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SolitaireChipSoft.copy(alpha = 0.56f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val sliderEnabled = bgmTrack != SolitaireBgmTrack.OFF
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "音乐音量",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sliderEnabled) SolitaireInkDark else SolitaireMutedInk
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (sliderEnabled) SolitaireInkDark else Color(0xFFD6CEC0))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${(bgmVolume * 100).roundToInt()}%",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (sliderEnabled) SolitaireGlowYellow else SolitaireMutedInk
                                    )
                                }
                            }
                            SolitaireVolumeSlider(
                                value = bgmVolume,
                                enabled = sliderEnabled,
                                onValueChange = { v ->
                                    val clamped = v.coerceIn(0f, 1f)
                                    bgmVolume = clamped
                                    prefs.edit().putFloat(KEY_SOLITAIRE_BGM_VOLUME, clamped).apply()
                                }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.8.dp)
                                .background(Color.Black.copy(alpha = 0.08f))
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    sfxEnabled = !sfxEnabled
                                    prefs.edit().putBoolean(KEY_SOLITAIRE_SFX_ENABLED, sfxEnabled).apply()
                                    if (sfxEnabled) sfxPlayer.play(SolitaireSfx.STACK)
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text("操作音效", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = SolitaireInkDark)
                                Text("发牌、叠牌、重洗、出售与计分音效", fontSize = 10.sp, color = SolitaireMutedInk)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (sfxEnabled) SolitaireInkDark else Color(0xFFD6CEC0))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (sfxEnabled) "已开启" else "已关闭",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sfxEnabled) SolitaireGlowYellow else SolitaireMutedInk
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        SolitaireDialogButton(text = "完成", onClick = { showMusicDialog = false })
                    }
                }
            }
        }
    }

    if (showRestartConfirm) {
        SolitaireConfirmDialog(
            title = "重开新局？",
            message = "当前牌局进度（第 ${run.stage} 关）将会结束，已获得的皇家徽记与图鉴会永久保留。",
            confirmText = "重开新局",
            destructive = true,
            onConfirm = {
                showRestartConfirm = false
                navigate(SolitaireRoute.SETUP)
            },
            onDismiss = { showRestartConfirm = false }
        )
    }

    if (showRedrawConfirm) {
        SolitaireConfirmDialog(
            title = "确认弃牌重整？",
            message = "当前只剩最后 1 次结算机会且场上无计分链。弃牌重整后本局将直接结束结算！",
            confirmText = "确认弃牌",
            destructive = true,
            onConfirm = {
                showRedrawConfirm = false
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                sfxPlayer.play(SolitaireSfx.SHUFFLE)
                val (redrawn, nextMeta) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(run, meta)
                run = redrawn
                meta = nextMeta
                undoStack = emptyList()
                selection = null
                persistRun(redrawn)
                persistMeta(nextMeta)
                if (redrawn.phase == SolitaireRoguelikeEngine.Phase.GAME_OVER) {
                    sfxPlayer.play(SolitaireSfx.ERROR)
                    route = SolitaireRoute.GAME_OVER
                } else {
                    scoringBanner = "已弃牌重整牌桌"
                }
            },
            onDismiss = { showRedrawConfirm = false }
        )
    }

    // Score breakdown detail dialog (tap formula line in TableScene)
    if (showScoreDetail) {
        val breakdown = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
        Dialog(
            onDismissRequest = { showScoreDetail = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            SolitaireDialogCard(modifier = Modifier.fillMaxWidth(0.86f)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("本轮算分明细", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SolitaireInkDark)
                    ScoreDetailLine("计分牌链", "${breakdown.chainCount} 条（最长 ${breakdown.maxChainLength} 张）")
                    ScoreDetailLine("高度档位奖励", "+${SolitaireRoguelikeEngine.formatScore(breakdown.heightBonusChips)} 底分", accent = Color(0xFFD97706))
                    ScoreDetailLine("合计基础底分", SolitaireRoguelikeEngine.formatScore(breakdown.baseChips))
                    ScoreDetailLine("基础倍率", "× ${SolitaireRoguelikeEngine.formatScore(breakdown.flatMult)}")
                    ScoreDetailLine("特权乘区", "× ${"%.2f".format(breakdown.xMult)}", accent = Color(0xFF7C3AED))
                    ScoreDetailLine("预计本轮得分", "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)}", accent = Color(0xFF059669))
                    if (breakdown.bonusCoins > 0) {
                        ScoreDetailLine("额外金币", "+${breakdown.bonusCoins} 金币", accent = Color(0xFFD97706))
                    }
                    if (breakdown.triggeredPerks.isNotEmpty()) {
                        Text(
                            text = "即将触发：${breakdown.triggeredPerks.joinToString("、") { it.title }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SolitaireMutedInk,
                            lineHeight = 17.sp
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        SolitaireDialogButton(text = "知道了", onClick = { showScoreDetail = false })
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
            SolitaireDialogCard(modifier = Modifier.fillMaxWidth(0.84f)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = boss?.let { "国王挑战 · ${it.title}" } ?: "第 ${run.stage} 关",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (boss != null) Color(0xFFDC2626) else SolitaireInkDark
                    )
                    Text(
                        text = boss?.desc ?: "常规关卡：无额外负面限制。叠出 4/6/8 张长链可触发右侧虚线高度奖励（+20/+50/+100 底分）！",
                        style = MaterialTheme.typography.bodySmall,
                        color = SolitaireInkDark.copy(alpha = 0.88f),
                        lineHeight = 18.sp
                    )
                    ScoreDetailLine("本关目标分", SolitaireRoguelikeEngine.formatScore(run.targetScore))
                    ScoreDetailLine("剩余结算次数", "${run.handsLeft} / ${run.maxHands}")
                    ScoreDetailLine("牌库剩余张数", "${run.stock.size} 张")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        SolitaireDialogButton(text = "知道了", onClick = { showStageInfo = false })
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
            SolitaireDialogCard(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .heightIn(max = 580.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("接龙奇旅 · 游戏规则与区域说明", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SolitaireInkDark)
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text("【核心玩法与胜负】用有限的结算次数把牌叠成「红黑交替、点数降序」的长链冲破目标分！牌链达到 4 / 6 / 8 张越过右侧虚线时，额外加 +20 / +50 / +100 底分。过关进商店买技能卡与道具，每 3 关迎战国王；次数耗尽仍未达标则本局结束并保留「皇家徽记」。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【顶部计分区】左显示公式与总分（点击看算分明细）；右显示关卡 / 国王挑战（点击看规则）与靶心目标分。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【第二行：牌库与特权卡】点蓝色卡背发牌至手牌位；中间叠扇显示已购特权卡（会触发的自动抬升发光，点击可查看或半价出售）；右侧切换牌链紧凑/展开。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【中央 6 列牌桌】点击选牌（含下方合法顺子链），再点亮黄高亮列堆叠；再点一次选中牌可自动智能落位，空列放 K。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【下方道具与底栏】选中牌后点道具卡可改造卡牌；右下 ▶「结算本轮」计分（无分时为「弃牌重整」）；中间打开暂停菜单（换绒布/卡背、图鉴/强化/重看引导）。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        SolitaireDialogButton(text = "知道了", onClick = { showRules = false })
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
    bgmMuted: Boolean,
    onOpenMusic: () -> Unit,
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
        // Top bar: Back (left), Stats pill (center), vertical action buttons (right)
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.align(Alignment.TopStart)) {
                LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onExit)
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .height(40.dp)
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
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LobbyIconPill(
                    icon = if (bgmMuted) Icons.Filled.MusicOff else Icons.Filled.MusicNote,
                    desc = "音频设置",
                    onClick = onOpenMusic
                )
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
private fun SolitaireVolumeSlider(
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
private fun LobbyPrimaryButton(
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
            .shadow(6.dp, RoundedCornerShape(18.dp))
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
private fun LobbySecondaryTile(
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

// =========================================================================
// 2. RUN SETUP SCENE (Choose Starter Deck)
// =========================================================================
@Composable
private fun SolitaireSetupScene(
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

    Box(modifier = Modifier.fillMaxSize()) {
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
                    Text("每关前 2 次重洗免费，之后每次扣 1 金币", fontSize = 10.sp, color = Color.White.copy(alpha = 0.72f))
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
                Text("初始特权槽 ${meta.maxPerkSlots}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("初始变色 ${meta.starterFlips}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("初始金币 ${meta.starterCoins}", fontSize = 11.sp, color = SolitaireGlowYellow, fontWeight = FontWeight.SemiBold)
            }

            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(104.dp)
            )
        }

        // Smooth 6-stop eased frosted header overlay on scroll (no hard cut line)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        0.0f to feltTopColor.copy(alpha = 0.96f * scrollFraction + 0.10f * (1f - scrollFraction)),
                        0.48f to feltTopColor.copy(alpha = 0.92f * scrollFraction),
                        0.68f to feltTopColor.copy(alpha = 0.68f * scrollFraction),
                        0.82f to feltTopColor.copy(alpha = 0.36f * scrollFraction),
                        0.93f to feltTopColor.copy(alpha = 0.12f * scrollFraction),
                        1.0f to Color.Transparent
                    )
                )
                .stableStatusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LobbyIconPill(icon = Icons.AutoMirrored.Filled.ArrowBack, desc = "返回", onClick = onBack)
                Text("选择起始牌组", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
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
    lastItemCast: Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>? = null,
    perkPulseTick: Int = 0,
    lastScorePopup: Pair<String, Int>? = null,
    onToggleCompact: () -> Unit,
    onDrawCard: () -> Unit,
    onSelectWaste: () -> Unit,
    onColumnTap: (Int, Int?) -> Unit,
    onOpenScoreDetail: () -> Unit,
    onOpenStageInfo: () -> Unit,
    onUseItem: (SolitaireRoguelikeEngine.PowerItemType) -> Unit,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onSellPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onUndo: () -> Unit,
    onToggleFast: () -> Unit,
    onSubmit: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenRules: () -> Unit,
    bgmMuted: Boolean = false,
    onToggleMute: () -> Unit = {},
    onDirectMove: (SolitaireRoguelikeEngine.Selection, Int) -> Unit = { _, _ -> }
) {
    val preview = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
    val hasValidMove = remember(run) { SolitaireRoguelikeEngine.hasAnyValidMove(run) }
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
    var tableauLeftPx by remember { mutableStateOf(0f) }
    var tableauWidthPx by remember { mutableStateOf(0f) }
    var wasteLeftPx by remember { mutableStateOf(0f) }
    var wasteWidthPx by remember { mutableStateOf(0f) }
    var isAnyWasteDragging by remember { mutableStateOf(false) }
    var activeDragCol by remember { mutableStateOf<Int?>(null) }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    // --- P0: Rolling Score Counter + Pulse Scale + Perk Trigger Bounce ---
    val animatedScore = remember(run.stage) { Animatable(run.currentScore.toFloat()) }
    val scorePulseScale = remember { Animatable(1f) }
    LaunchedEffect(run.currentScore) {
        if (run.currentScore.toFloat() != animatedScore.value) {
            val dur = if (fastMode) 180 else 420
            launch {
                scorePulseScale.snapTo(1.16f)
                scorePulseScale.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 360f))
            }
            animatedScore.animateTo(
                targetValue = run.currentScore.toFloat(),
                animationSpec = tween(durationMillis = dur)
            )
        }
    }
    val perkPulseScale = remember { Animatable(1f) }
    LaunchedEffect(perkPulseTick) {
        if (perkPulseTick > 0) {
            perkPulseScale.snapTo(1.22f)
            perkPulseScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 340f))
        }
    }
    val recycleSpin = remember { Animatable(0f) }

    // --- Track card locations & face-down cards so moves fly in and reveals 3D-flip ---
    val prevCardColMap = remember(run.stage) { mutableMapOf<Int, Int>() }
    val prevWasteIds = remember(run.stage) { mutableSetOf<Int>() }
    val prevFaceDownIds = remember(run.stage) { mutableSetOf<Int>() }
    val moveStartOffsetByCard = remember(run.tableau) {
        val offsets = mutableMapOf<Int, Pair<Int, Int>>() // cardId -> (deltaColHint, fromWasteFlag 1/0)
        run.tableau.forEachIndexed { colIdx, col ->
            col.forEach { card ->
                val oldCol = prevCardColMap[card.id]
                when {
                    oldCol != null && oldCol != colIdx -> offsets[card.id] = (oldCol - colIdx) to 0
                    oldCol == null && card.id in prevWasteIds -> offsets[card.id] = 0 to 1
                }
            }
        }
        prevCardColMap.clear()
        run.tableau.forEachIndexed { colIdx, col ->
            col.forEach { card -> prevCardColMap[card.id] = colIdx }
        }
        prevWasteIds.clear()
        run.waste.forEach { prevWasteIds.add(it.id) }
        offsets
    }
    val newlyFlippedIds = remember(run.tableau) {
        val flipped = mutableSetOf<Int>()
        val currentFaceDown = mutableSetOf<Int>()
        run.tableau.forEach { col ->
            col.forEach { card ->
                if (!card.faceUp) {
                    currentFaceDown.add(card.id)
                } else if (card.id in prevFaceDownIds) {
                    flipped.add(card.id)
                }
            }
        }
        prevFaceDownIds.clear()
        prevFaceDownIds.addAll(currentFaceDown)
        flipped
    }

    // --- Balatro-style Drag-to-Sell Perk State ---
    var tableOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var draggedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var dragCardStartInTable by remember { mutableStateOf(Offset.Zero) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }
    var rawDragTilt by remember { mutableStateOf(0f) }
    var wasOverSellZone by remember { mutableStateOf(false) }
    val sellThresholdPx = with(density) { 46.dp.toPx() }
    val isOverSellZone = draggedPerk != null && dragDelta.y < -sellThresholdPx

    LaunchedEffect(isOverSellZone) {
        if (isOverSellZone && !wasOverSellZone) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        wasOverSellZone = isOverSellZone
    }

    val smoothDragTilt by animateFloatAsState(
        targetValue = if (draggedPerk != null) rawDragTilt else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
        label = "perk_drag_tilt"
    )
    val smoothDragScale by animateFloatAsState(
        targetValue = when {
            draggedPerk == null -> 1f
            isOverSellZone -> 1.08f
            else -> 1.18f
        },
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "perk_drag_scale"
    )

    // Sell disappear burst state (shrink + spin + gold sparks + rising +refund pill)
    var sellBurst by remember { mutableStateOf<SolitaireSellBurstData?>(null) }
    val burstProgress = remember { Animatable(0f) }

    // Cancelled perk drag spring return state
    var returningPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var returnStart by remember { mutableStateOf(Offset.Zero) }
    var returnEnd by remember { mutableStateOf(Offset.Zero) }
    val returnProgress = remember { Animatable(0f) }

    // Floating score popup progress when submitting a hand
    val scorePopupProgress = remember { Animatable(1f) }
    var activeScorePopupText by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(lastScorePopup?.second) {
        val pop = lastScorePopup ?: return@LaunchedEffect
        activeScorePopupText = pop.first
        scorePopupProgress.snapTo(0f)
        scorePopupProgress.animateTo(1f, tween(if (fastMode) 480 else 860))
        activeScorePopupText = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { tableOriginInRoot = it.positionInRoot() }
    ) {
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
                    text = SolitaireRoguelikeEngine.formatScore(animatedScore.value.toDouble()),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-0.5).sp,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scorePulseScale.value
                        scaleY = scorePulseScale.value
                    }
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_solitaire_target),
                        contentDescription = "目标分",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = SolitaireRoguelikeEngine.formatScore(run.targetScore),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // --- Layer 2: Draw Pile (ref 5) + Waste + Overlapping Perk Fan (ref 4) + Compact Toggle ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .zIndex(if (isAnyWasteDragging) 25f else 6f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Draw Pile (blue geometric back with stacked thickness & count pill, spring press bounce)
            val drawInteraction = remember { MutableInteractionSource() }
            val drawPressed by drawInteraction.collectIsPressedAsState()
            val drawScale by animateFloatAsState(
                targetValue = if (drawPressed) 0.91f else 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 480f),
                label = "draw_pile_press_scale"
            )
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .scale(drawScale)
                    .clickable(
                        enabled = run.stock.isNotEmpty() || run.waste.isNotEmpty(),
                        interactionSource = drawInteraction,
                        indication = null
                    ) {
                        if (run.stock.isEmpty() && run.waste.isNotEmpty()) {
                            scope.launch {
                                recycleSpin.snapTo(0f)
                                recycleSpin.animateTo(
                                    360f,
                                    animationSpec = spring(
                                        dampingRatio = 0.62f,
                                        stiffness = if (fastMode) 520f else 240f
                                    )
                                )
                            }
                        }
                        onDrawCard()
                    },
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
                    val canRecycle = run.waste.isNotEmpty()
                    val recycleShape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp)
                            .clip(recycleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = if (canRecycle) {
                                        listOf(
                                            Color.White.copy(alpha = 0.24f),
                                            Color.White.copy(alpha = 0.11f)
                                        )
                                    } else {
                                        listOf(
                                            Color.Black.copy(alpha = 0.18f),
                                            Color.Black.copy(alpha = 0.12f)
                                        )
                                    }
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    colors = if (canRecycle) {
                                        listOf(
                                            Color.White.copy(alpha = 0.44f),
                                            Color.White.copy(alpha = 0.16f)
                                        )
                                    } else {
                                        listOf(
                                            Color.White.copy(alpha = 0.18f),
                                            Color.White.copy(alpha = 0.08f)
                                        )
                                    }
                                ),
                                shape = recycleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = "重洗",
                                tint = Color.White.copy(alpha = if (canRecycle) 0.96f else 0.45f),
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = recycleSpin.value }
                            )
                            if (canRecycle) {
                                Text(
                                    "重洗",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }
            }

            // Waste Card Slot (3D slide-flip deal-in + item cast reaction)
            val wasteTop = run.waste.lastOrNull()
            val wasteSelected = selection?.fromWaste == true
            val wastePopAnim = remember { Animatable(1f) }
            val wasteSlideX = remember { Animatable(0f) }
            val wasteFlipY = remember { Animatable(0f) }
            val wasteCastY = remember { Animatable(0f) }
            LaunchedEffect(wasteTop?.id) {
                if (wasteTop != null) {
                    val stiff = if (fastMode) 900f else 420f
                    wastePopAnim.snapTo(0.86f)
                    wasteSlideX.snapTo(with(density) { (-34).dp.toPx() })
                    wasteFlipY.snapTo(-58f)
                    launch { wasteSlideX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = stiff)) }
                    launch { wasteFlipY.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = stiff)) }
                    wastePopAnim.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = stiff))
                }
            }
            LaunchedEffect(lastItemCast?.third) {
                val cast = lastItemCast ?: return@LaunchedEffect
                if (wasteTop != null && cast.second == wasteTop.id) {
                    val stiff = if (fastMode) 820f else 380f
                    when (cast.first) {
                        SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> {
                            wasteFlipY.snapTo(180f)
                            wasteFlipY.animateTo(0f, tween(if (fastMode) 180 else 320))
                        }
                        SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> {
                            wasteCastY.snapTo(with(density) { (-14).dp.toPx() })
                            wasteCastY.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = stiff))
                        }
                        SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> {
                            wasteCastY.snapTo(with(density) { 14.dp.toPx() })
                            wasteCastY.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = stiff))
                        }
                        else -> {
                            wastePopAnim.snapTo(1.30f)
                            wastePopAnim.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = stiff))
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .padding(top = 8.dp)
                    .zIndex(18f)
                    .onGloballyPositioned { coords ->
                        wasteLeftPx = coords.positionInRoot().x
                        wasteWidthPx = coords.size.width.toFloat()
                    },
                contentAlignment = Alignment.Center
            ) {
                if (wasteTop != null) {
                    var wasteDragX by remember(wasteTop.id) { mutableStateOf(0f) }
                    var wasteDragY by remember(wasteTop.id) { mutableStateOf(0f) }
                    var isDraggingWaste by remember(wasteTop.id) { mutableStateOf(false) }
                    SolitairePlayingCardFace(
                        card = wasteTop,
                        isSelected = wasteSelected,
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(if (isDraggingWaste) 30f else 1f)
                            .graphicsLayer {
                                translationX = wasteSlideX.value + wasteDragX
                                translationY = wasteCastY.value + wasteDragY
                                rotationY = wasteFlipY.value
                                rotationZ = if (isDraggingWaste) (wasteDragX * 0.04f).coerceIn(-12f, 12f) else 0f
                                val s = if (isDraggingWaste) 1.08f else wastePopAnim.value
                                scaleX = s
                                scaleY = s
                                cameraDistance = 12f * density.density
                            }
                            .pointerInput(wasteTop.id, tableauLeftPx, tableauWidthPx, wasteLeftPx, wasteWidthPx) {
                                detectDragGestures(
                                    onDragStart = {
                                        isDraggingWaste = true
                                        isAnyWasteDragging = true
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        wasteDragX += dragAmount.x
                                        wasteDragY += dragAmount.y
                                    },
                                    onDragEnd = {
                                        val dx = wasteDragX
                                        val dy = wasteDragY
                                        isDraggingWaste = false
                                        isAnyWasteDragging = false
                                        wasteDragX = 0f
                                        wasteDragY = 0f
                                        if (dy > 28f && tableauWidthPx > 0f) {
                                            val dropCenterX = wasteLeftPx + wasteWidthPx / 2f + dx
                                            val targetCol = (((dropCenterX - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                            onDirectMove(SolitaireRoguelikeEngine.Selection(fromWaste = true), targetCol)
                                        }
                                    },
                                    onDragCancel = {
                                        isDraggingWaste = false
                                        isAnyWasteDragging = false
                                        wasteDragX = 0f
                                        wasteDragY = 0f
                                    }
                                )
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectWaste() }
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

            // Active Perks Fan (separate tray background so lifted triggered cards protrude cleanly above border!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .zIndex(8f),
                contentAlignment = Alignment.BottomStart
            ) {
                // Recessed tray background positioned behind cards
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.16f))
                )
                if (run.perks.isEmpty()) {
                    Text(
                        text = "特权槽 (0/${run.maxPerkSlots})",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 8.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(rememberScrollState())
                            .padding(start = 4.dp, end = 4.dp, bottom = 3.dp, top = 0.dp),
                        horizontalArrangement = Arrangement.spacedBy((-10).dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        run.perks.forEach { perk ->
                            val isTriggered = perk in preview.triggeredPerks
                            val isBeingDragged = draggedPerk == perk
                            val isSlotHidden = isBeingDragged || returningPerk == perk
                            var cardOriginInTable by remember(perk) { mutableStateOf(Offset.Zero) }
                            val refund = (perk.cost / 2).coerceAtLeast(2)
                            val liftDp by androidx.compose.animation.core.animateDpAsState(
                                targetValue = if (isTriggered) (-10).dp else 0.dp,
                                animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                                label = "perk_slot_lift"
                            )
                            val topPadPx = with(density) { 11.dp.toPx() }
                            val liftPx = with(density) { liftDp.toPx() }
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .fillMaxHeight()
                                    .padding(top = 11.dp)
                                    .zIndex(if (isTriggered) 3f else 0f)
                                    .onGloballyPositioned { coords ->
                                        val p = coords.positionInRoot() - tableOriginInRoot
                                        cardOriginInTable = Offset(p.x, p.y + topPadPx + liftPx)
                                    }
                                    .pointerInput(perk, run.perks.size) {
                                        detectDragGestures(
                                            onDragStart = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                dragCardStartInTable = cardOriginInTable
                                                dragDelta = Offset.Zero
                                                rawDragTilt = 0f
                                                draggedPerk = perk
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragDelta += dragAmount
                                                rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                            },
                                            onDragEnd = {
                                                val p = draggedPerk
                                                val originPos = dragCardStartInTable
                                                val releaseTopLeft = originPos + dragDelta
                                                val shouldSell = p != null && dragDelta.y < -sellThresholdPx
                                                draggedPerk = null
                                                rawDragTilt = 0f
                                                dragDelta = Offset.Zero
                                                if (p != null) {
                                                    if (shouldSell) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        sellBurst = SolitaireSellBurstData(p, releaseTopLeft, refund)
                                                        onSellPerk(p)
                                                        scope.launch {
                                                            burstProgress.snapTo(0f)
                                                            burstProgress.animateTo(
                                                                targetValue = 1f,
                                                                animationSpec = tween(durationMillis = if (fastMode) 220 else 380)
                                                            )
                                                            sellBurst = null
                                                        }
                                                    } else if ((releaseTopLeft - originPos).getDistance() > 8f) {
                                                        returningPerk = p
                                                        returnStart = releaseTopLeft
                                                        returnEnd = originPos
                                                        scope.launch {
                                                            returnProgress.snapTo(0f)
                                                            returnProgress.animateTo(
                                                                targetValue = 1f,
                                                                animationSpec = tween(
                                                                    durationMillis = if (fastMode) 140 else 220,
                                                                    easing = FastOutSlowInEasing
                                                                )
                                                            )
                                                            returningPerk = null
                                                        }
                                                    }
                                                }
                                            },
                                            onDragCancel = {
                                                draggedPerk = null
                                                rawDragTilt = 0f
                                                dragDelta = Offset.Zero
                                            }
                                        )
                                    }
                                    .clickable(enabled = !isSlotHidden) { onInspectPerk(perk) }
                            ) {
                                if (isSlotHidden) {
                                    // Subtle ghost outline left behind while dragging / returning
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .offset(y = liftDp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Black.copy(alpha = 0.22f))
                                            .border(
                                                width = 1.dp,
                                                color = Color.White.copy(alpha = 0.28f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                    )
                                } else {
                                    SolitairePerkArtCard(
                                        perk = perk,
                                        unlocked = true,
                                        isTriggered = isTriggered,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .offset(y = liftDp)
                                            .graphicsLayer {
                                                val s = if (isTriggered) perkPulseScale.value else 1f
                                                scaleX = s
                                                scaleY = s
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Stack Collapse / Expand button
            val compactBtnShape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(66.dp)
                    .offset(y = 4.dp)
                    .clip(compactBtnShape)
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
                        shape = compactBtnShape
                    )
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
                .zIndex(if (activeDragCol != null) 25f else 2f)
                .onGloballyPositioned { coords ->
                    tableauLeftPx = coords.positionInRoot().x
                    tableauWidthPx = coords.size.width.toFloat()
                }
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
            // Right-side bonus tier labels (elastic bounce on milestone reached!)
            heightTiers.forEach { (frac, minLen, bonus) ->
                val reached = preview.maxChainLength >= minLen
                val tierPop by animateFloatAsState(
                    targetValue = if (reached) 1.18f else 1f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 360f),
                    label = "tier_pop_$minLen"
                )
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = bonus,
                        fontSize = if (reached) 10.5.sp else 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (reached) SolitaireGlowYellow else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(y = maxHeight * frac - 7.dp)
                            .graphicsLayer {
                                scaleX = tierPop
                                scaleY = tierPop
                            }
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
                            .zIndex(if (activeDragCol == c) 20f else 0f)
                            .background(
                                color = when {
                                    isLockedCol -> Color(0xFFEF4444).copy(alpha = 0.16f)
                                    canDropHere -> SolitaireGlowYellow.copy(alpha = 0.16f)
                                    else -> Color.Black.copy(alpha = 0.10f)
                                },
                                shape = RoundedCornerShape(9.dp)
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
                                val colPitchPx = with(density) { (maxWidth + 4.dp).toPx() }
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
                                    val moveHint = moveStartOffsetByCard[card.id]
                                    val justFlipped = card.id in newlyFlippedIds
                                    val flyX = remember(card.id, c) { Animatable(0f) }
                                    val flyY = remember(card.id, c) { Animatable(0f) }
                                    val flyRot = remember(card.id, c) { Animatable(0f) }
                                    val flyScale = remember(card.id, c) { Animatable(if (justFlipped) 0.92f else 1f) }
                                    val flipY = remember(card.id, c) { Animatable(if (justFlipped) 90f else 0f) }
                                    val isFlying = remember { mutableStateOf(false) }

                                    LaunchedEffect(card.id, c) {
                                        if (moveHint != null) {
                                            val (deltaCol, fromWaste) = moveHint
                                            val startXPx = if (fromWaste == 1) {
                                                (1 - c) * colPitchPx
                                            } else {
                                                deltaCol * colPitchPx
                                            }
                                            val startYPx = with(density) {
                                                if (fromWaste == 1) {
                                                    (-(82 + 8 + r * stepDp.value)).dp.toPx()
                                                } else {
                                                    (-22).dp.toPx()
                                                }
                                            }
                                            val startRot = when {
                                                fromWaste == 1 -> -8f
                                                deltaCol > 0 -> 6f
                                                else -> -6f
                                            }
                                            val stiff = if (fastMode) 950f else 420f
                                            isFlying.value = true
                                            flyX.snapTo(startXPx)
                                            flyY.snapTo(startYPx)
                                            flyRot.snapTo(startRot)
                                            flyScale.snapTo(if (fromWaste == 1) 0.88f else 1.07f)
                                            launch { flyX.animateTo(0f, spring(dampingRatio = 0.74f, stiffness = stiff)) }
                                            launch { flyY.animateTo(0f, spring(dampingRatio = 0.74f, stiffness = stiff)) }
                                            launch { flyRot.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = stiff)) }
                                            flyScale.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = stiff))
                                            isFlying.value = false
                                        }
                                    }

                                    // P0: Crisp zero-flash 3D Y-axis reveal flip when a face-down card is uncovered
                                    LaunchedEffect(card.id, card.faceUp) {
                                        if (justFlipped) {
                                            launch {
                                                flyScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 420f))
                                            }
                                            flipY.animateTo(0f, tween(durationMillis = if (fastMode) 120 else 220))
                                        }
                                    }

                                    // P1: Item cast magic feedback (flip / bounce / stamp drop)
                                    LaunchedEffect(lastItemCast?.third) {
                                        val cast = lastItemCast ?: return@LaunchedEffect
                                        if (cast.second == card.id) {
                                            val stiff = if (fastMode) 820f else 380f
                                            when (cast.first) {
                                                SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> {
                                                    flipY.snapTo(180f)
                                                    flipY.animateTo(0f, tween(if (fastMode) 180 else 320))
                                                }
                                                SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> {
                                                    flyY.snapTo(with(density) { (-14).dp.toPx() })
                                                    flyY.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = stiff))
                                                }
                                                SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> {
                                                    flyY.snapTo(with(density) { 14.dp.toPx() })
                                                    flyY.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = stiff))
                                                }
                                                else -> {
                                                    flyScale.snapTo(1.30f)
                                                    flyScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = stiff))
                                                }
                                            }
                                        }
                                    }

                                    val canDragCard = !isLockedCol &&
                                        SolitaireRoguelikeEngine.isMovableStack(col, r, run.perks)
                                    var cardDragX by remember(card.id, c, r) { mutableStateOf(0f) }
                                    var cardDragY by remember(card.id, c, r) { mutableStateOf(0f) }
                                    var isDraggingCard by remember(card.id, c, r) { mutableStateOf(false) }

                                    SolitairePlayingCardFace(
                                        card = card,
                                        isSelected = isSelected,
                                        isChainHighlight = isScoring,
                                        backColor = cardBackColor,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(cardH)
                                            .offset(y = stepDp * r)
                                            .zIndex(if (isDraggingCard) 30f else if (isFlying.value) 14f else r.toFloat())
                                            .graphicsLayer {
                                                translationX = flyX.value + cardDragX
                                                translationY = flyY.value + cardDragY
                                                rotationZ = flyRot.value + if (isDraggingCard) (cardDragX * 0.04f).coerceIn(-12f, 12f) else 0f
                                                rotationY = flipY.value
                                                val s = if (isDraggingCard) 1.06f else flyScale.value
                                                scaleX = s
                                                scaleY = s
                                                cameraDistance = 12f * density.density
                                            }
                                            .then(
                                                if (canDragCard) {
                                                    Modifier.pointerInput(card.id, c, r, colPitchPx, run.perks) {
                                                        detectDragGestures(
                                                            onDragStart = {
                                                                isDraggingCard = true
                                                                activeDragCol = c
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                cardDragX += dragAmount.x
                                                                cardDragY += dragAmount.y
                                                            },
                                                            onDragEnd = {
                                                                val dx = cardDragX
                                                                isDraggingCard = false
                                                                if (activeDragCol == c) activeDragCol = null
                                                                cardDragX = 0f
                                                                cardDragY = 0f
                                                                if (colPitchPx > 0f) {
                                                                    val targetCol = (c + (dx / colPitchPx).roundToInt()).coerceIn(0, 5)
                                                                    if (targetCol != c) {
                                                                        onDirectMove(
                                                                            SolitaireRoguelikeEngine.Selection(
                                                                                fromWaste = false,
                                                                                colIndex = c,
                                                                                startRow = r
                                                                            ),
                                                                            targetCol
                                                                        )
                                                                    }
                                                                }
                                                            },
                                                            onDragCancel = {
                                                                isDraggingCard = false
                                                                if (activeDragCol == c) activeDragCol = null
                                                                cardDragX = 0f
                                                                cardDragY = 0f
                                                            }
                                                        )
                                                    }
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable(
                                                enabled = !isLockedCol,
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { onColumnTap(c, r) }
                                    )
                                }
                                val colChainLen = col.count { it.id in scoringCardIds }
                                if (colChainLen >= 2) {
                                    val bonusLabel = when {
                                        colChainLen >= 8 -> "+100"
                                        colChainLen >= 6 -> "+50"
                                        colChainLen >= 4 -> "+20"
                                        else -> null
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 4.dp)
                                            .zIndex(20f)
                                            .clip(CircleShape)
                                            .background(Color(0xFF1F2422).copy(alpha = 0.88f))
                                            .border(0.8.dp, SolitaireGlowYellow.copy(alpha = 0.72f), CircleShape)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (bonusLabel != null) "${colChainLen}连 $bonusLabel" else "${colChainLen}连",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SolitaireGlowYellow,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Deadlock Hint Pill (only when stuck with no legal moves & 0 score) ---
        if (!hasValidMove && !canSubmit) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "当前已无合法移动，可使用道具或弃牌重整",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SolitaireGlowYellow,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF1F2422).copy(alpha = 0.86f))
                        .border(0.9.dp, SolitaireGlowYellow.copy(alpha = 0.65f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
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

            // Center utility icons (Pause/Menu, Quick Mute & Rules)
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
                        .background(if (bgmMuted) Color.Black.copy(alpha = 0.36f) else Color.Black.copy(alpha = 0.26f))
                        .clickable(onClick = onToggleMute),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (bgmMuted) Icons.Filled.MusicOff else Icons.Filled.MusicNote,
                        contentDescription = if (bgmMuted) "取消静音" else "静音",
                        tint = if (bgmMuted) Color.White.copy(alpha = 0.56f) else Color.White,
                        modifier = Modifier.size(19.dp)
                    )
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
                else -> Color.White.copy(alpha = 0.28f)
            }
            val submitBg = if (canSubmit) {
                Brush.horizontalGradient(listOf(Color(0xFF1F2422), Color(0xFF2B312E)))
            } else {
                Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.12f)))
            }
            Row(
                modifier = Modifier
                    .shadow(if (canSubmit) 6.dp else 3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(submitBg)
                    .border(1.4.dp, submitBorder, CircleShape)
                    .clickable(onClick = onSubmit)
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = if (canSubmit) "结算本轮" else "弃牌重整",
                        fontSize = 12.5.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = if (canSubmit) {
                            "余 ${run.handsLeft}/${run.maxHands} · +${SolitaireRoguelikeEngine.formatScore(preview.totalScore)}"
                        } else {
                            "余 ${run.handsLeft}/${run.maxHands} · 重发"
                        },
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp,
                        color = when {
                            isLastHand -> Color(0xFFFCA5A5)
                            canSubmit -> SolitaireGlowYellow
                            else -> Color.White.copy(alpha = 0.80f)
                        }
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isLastHand -> Color(0xFFF87171).copy(alpha = 0.20f)
                                canSubmit -> SolitaireGlowYellow.copy(alpha = 0.18f)
                                else -> Color.White.copy(alpha = 0.16f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (canSubmit) Icons.Filled.PlayArrow else Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = when {
                            isLastHand -> Color(0xFFF87171)
                            canSubmit -> SolitaireGlowYellow
                            else -> Color.White
                        },
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }

        // --- Overlay 1: Balatro-style Top Sell Drop Zone (visible while dragging a perk card) ---
        draggedPerk?.let { perk ->
            val refund = (perk.cost / 2).coerceAtLeast(2)
            val zoneScale by animateFloatAsState(
                targetValue = if (isOverSellZone) 1.04f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                label = "sell_zone_scale"
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(25f)
                    .safeDrawingPadding()
                    .padding(top = 6.dp, start = 14.dp, end = 14.dp)
                    .fillMaxWidth()
                    .height(54.dp)
                    .scale(zoneScale)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isOverSellZone) {
                                listOf(Color(0xFFA44A4D), Color(0xFF84373B))
                            } else {
                                listOf(Color(0xFF1F2422).copy(alpha = 0.88f), Color(0xFF2B2523).copy(alpha = 0.88f))
                            }
                        )
                    )
                    .border(
                        width = if (isOverSellZone) 1.6.dp else 1.2.dp,
                        color = if (isOverSellZone) SolitaireGlowYellow.copy(alpha = 0.86f) else Color.White.copy(alpha = 0.34f),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SolitaireGlowYellow)
                    )
                    Text(
                        text = if (isOverSellZone) "松手出售 +$refund 金币" else "拖至此处出售 +$refund 金币",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isOverSellZone) SolitaireGlowYellow else Color.White
                    )
                }
            }
        }

        // --- Overlay 2: Floating Dragged Perk Card (Balatro swing tilt + pickup scale) ---
        draggedPerk?.let { perk ->
            val pos = dragCardStartInTable + dragDelta
            SolitairePerkArtCard(
                perk = perk,
                unlocked = true,
                isTriggered = isOverSellZone,
                modifier = Modifier
                    .zIndex(30f)
                    .offset { IntOffset(pos.x.roundToInt(), pos.y.roundToInt()) }
                    .width(44.dp)
                    .height(64.dp)
                    .graphicsLayer {
                        scaleX = smoothDragScale
                        scaleY = smoothDragScale
                        rotationZ = smoothDragTilt
                    }
            )
        }

        // --- Overlay 3: Balatro Sell Disappear Burst (spin + shrink + golden sparks + rising +refund) ---
        sellBurst?.let { burst ->
            val p = burstProgress.value
            val cardAlpha = (1f - p * 1.15f).coerceIn(0f, 1f)
            val cardScale = (1.14f * (1f - p * p)).coerceAtLeast(0f)
            val cardRot = p * 28f

            Box(
                modifier = Modifier
                    .zIndex(35f)
                    .offset { IntOffset(burst.topLeft.x.roundToInt(), burst.topLeft.y.roundToInt()) }
                    .width(44.dp)
                    .height(64.dp)
            ) {
                // Dissolving perk card
                if (cardAlpha > 0.01f) {
                    SolitairePerkArtCard(
                        perk = burst.perk,
                        unlocked = true,
                        isTriggered = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = cardAlpha
                                scaleX = cardScale
                                scaleY = cardScale
                                rotationZ = cardRot
                            }
                    )
                }

                // 8 golden radial coin sparks bursting out
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val maxDist = 52.dp.toPx()
                    val dist = maxDist * (1f - (1f - p) * (1f - p))
                    val sparkAlpha = (1f - p).coerceIn(0f, 1f)
                    val sparkR = (4.8.dp.toPx() * (1f - p * 0.55f)).coerceAtLeast(1.5f)
                    for (i in 0 until 8) {
                        val angle = (i * 45.0) * PI / 180.0
                        val sx = cx + (cos(angle) * dist).toFloat()
                        val sy = cy + (sin(angle) * dist).toFloat()
                        drawCircle(
                            color = if (i % 2 == 0) SolitaireGlowYellow.copy(alpha = sparkAlpha)
                            else Color(0xFFF59E0B).copy(alpha = sparkAlpha),
                            radius = sparkR,
                            center = Offset(sx, sy)
                        )
                    }
                }

                // Rising "+refund 金币" pop badge
                Text(
                    text = "+${burst.refund} 金币",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = SolitaireGlowYellow,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .graphicsLayer {
                            translationY = (-30f * p * density.density)
                            alpha = (1f - (p - 0.35f).coerceAtLeast(0f) / 0.65f).coerceIn(0f, 1f)
                            val pop = 0.85f + 0.35f * (1f - (p - 0.15f).coerceAtLeast(0f)).coerceIn(0f, 1f)
                            scaleX = pop
                            scaleY = pop
                        }
                        .clip(CircleShape)
                        .background(Color(0xFF1F2422).copy(alpha = 0.90f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // --- Overlay 4: Spring Return Flight for Cancelled Perk Drag ---
        returningPerk?.let { perk ->
            val p = returnProgress.value
            val curX = returnStart.x + (returnEnd.x - returnStart.x) * p
            val curY = returnStart.y + (returnEnd.y - returnStart.y) * p
            val s = 1.12f - 0.12f * p
            SolitairePerkArtCard(
                perk = perk,
                unlocked = true,
                modifier = Modifier
                    .zIndex(28f)
                    .offset { IntOffset(curX.roundToInt(), curY.roundToInt()) }
                    .width(44.dp)
                    .height(64.dp)
                    .graphicsLayer {
                        scaleX = s
                        scaleY = s
                    }
            )
        }

        // --- Overlay 5: Floating Golden Score Popup on Hand Submit ---
        activeScorePopupText?.let { text ->
            val p = scorePopupProgress.value
            val popAlpha = (1f - (p - 0.45f).coerceAtLeast(0f) / 0.55f).coerceIn(0f, 1f)
            val popScale = 0.85f + 0.35f * (1f - (p * 1.4f).coerceIn(0f, 1f))
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(40f)
                    .safeDrawingPadding()
                    .padding(top = 18.dp)
                    .graphicsLayer {
                        translationY = -44f * p * density.density
                        alpha = popAlpha
                        scaleX = popScale
                        scaleY = popScale
                    }
                    .clip(CircleShape)
                    .background(Color(0xFF1F2422).copy(alpha = 0.92f))
                    .border(1.4.dp, SolitaireGlowYellow, CircleShape)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = SolitaireGlowYellow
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
    fastMode: Boolean = false,
    onBuy: (String) -> Unit,
    onToggleLock: (String) -> Unit = {},
    onReroll: () -> Unit,
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onNextStage: () -> Unit,
    onBackToLobby: () -> Unit
) {
    val coinPulse = remember { Animatable(1f) }
    LaunchedEffect(run.coins) {
        coinPulse.snapTo(1.16f)
        coinPulse.animateTo(1f, spring(dampingRatio = 0.54f, stiffness = 380f))
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .stableStatusBarsPadding()
            .navigationBarsPadding()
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
                    .graphicsLayer {
                        scaleX = coinPulse.value
                        scaleY = coinPulse.value
                    }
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
        val nextLockCost = SolitaireRoguelikeEngine.lockCostFor(run)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            run.shopOffers.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEachIndexed { colIdx, offer ->
                        val cardOrder = rowIdx * 2 + colIdx
                        val offerAlpha = remember(offer.id) { Animatable(0f) }
                        val offerScale = remember(offer.id) { Animatable(0.88f) }
                        val offerSlide = remember(offer.id) { Animatable(24f) }
                        LaunchedEffect(offer.id) {
                            delay(cardOrder * if (fastMode) 15L else 38L)
                            launch { offerAlpha.animateTo(1f, tween(if (fastMode) 110 else 180)) }
                            launch { offerSlide.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 420f)) }
                            offerScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 420f))
                        }
                        val blockedBySlotFull = offer.perk != null && slotsFull && offer.perk != SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT
                        val affordable = !offer.purchased && !blockedBySlotFull && run.coins >= offer.cost
                        val canAffordLock = offer.locked || run.coins >= nextLockCost
                        val cardShape = RoundedCornerShape(16.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(236.dp)
                                .graphicsLayer {
                                    alpha = offerAlpha.value
                                    scaleX = offerScale.value
                                    scaleY = offerScale.value
                                    translationY = offerSlide.value
                                }
                                .then(
                                    if (!offer.purchased) {
                                        Modifier.shadow(
                                            elevation = 3.dp,
                                            shape = cardShape,
                                            ambientColor = Color.Black.copy(alpha = 0.14f),
                                            spotColor = Color.Black.copy(alpha = 0.18f)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(cardShape)
                                .background(
                                    if (offer.purchased) Color(0xFFECE6D9)
                                    else SolitairePaperSurface
                                )
                                .border(
                                    width = when {
                                        offer.locked && !offer.purchased -> 1.8.dp
                                        offer.purchased -> 1.2.dp
                                        else -> 0.8.dp
                                    },
                                    color = when {
                                        offer.locked && !offer.purchased -> SolitaireGlowYellow
                                        offer.purchased -> Color(0xFF10B981).copy(alpha = 0.42f)
                                        else -> Color.Black.copy(alpha = 0.05f)
                                    },
                                    shape = cardShape
                                )
                                .clickable(enabled = affordable) { onBuy(offer.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Top-right escalating-cost Lock toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(22.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!offer.purchased) {
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    offer.locked -> SolitaireInkDark
                                                    canAffordLock -> Color(0xFFE7DFCF)
                                                    else -> Color(0xFFEDE7DC).copy(alpha = 0.72f)
                                                }
                                            )
                                            .border(
                                                width = if (offer.locked) 1.dp else 0.dp,
                                                color = if (offer.locked) SolitaireGlowYellow else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { onToggleLock(offer.id) }
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = if (offer.locked) "解除锁定" else "锁定商品",
                                            tint = when {
                                                offer.locked -> SolitaireGlowYellow
                                                canAffordLock -> SolitaireInkDark
                                                else -> SolitaireMutedInk.copy(alpha = 0.55f)
                                            },
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = if (offer.locked) "已锁定" else "锁定 ${nextLockCost}币",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                offer.locked -> SolitaireGlowYellow
                                                canAffordLock -> SolitaireInkDark
                                                else -> SolitaireMutedInk.copy(alpha = 0.55f)
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            if (offer.perk != null) {
                                Box(
                                    modifier = if (offer.purchased) Modifier.graphicsLayer { alpha = 0.62f } else Modifier
                                ) {
                                    SolitairePerkArtCard(
                                        perk = offer.perk,
                                        unlocked = true,
                                        modifier = Modifier.width(64.dp).height(88.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = offer.perk.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (offer.purchased) SolitaireInkDark.copy(alpha = 0.56f) else SolitaireInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = offer.perk.desc,
                                    fontSize = 10.sp,
                                    color = if (offer.purchased) SolitaireMutedInk.copy(alpha = 0.58f) else SolitaireMutedInk,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 13.sp
                                )
                            } else if (offer.item != null) {
                                SolitairePowerItemArtCard(
                                    item = offer.item,
                                    dimmed = offer.purchased,
                                    modifier = Modifier.width(64.dp).height(88.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = offer.item.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (offer.purchased) SolitaireInkDark.copy(alpha = 0.56f) else SolitaireInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = offer.item.desc,
                                    fontSize = 10.sp,
                                    color = if (offer.purchased) SolitaireMutedInk.copy(alpha = 0.58f) else SolitaireMutedInk,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            offer.purchased -> Color(0xFF10B981).copy(alpha = 0.14f)
                                            blockedBySlotFull -> Color(0xFF991B1B).copy(alpha = 0.16f)
                                            affordable -> SolitaireInkDark
                                            else -> Color(0xFFD6CEC0)
                                        }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (offer.purchased) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = when {
                                        offer.purchased -> "已购入"
                                        blockedBySlotFull -> "槽位已满"
                                        else -> "${offer.cost} 金币"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        offer.purchased -> Color(0xFF059669)
                                        blockedBySlotFull -> Color(0xFFB91C1C)
                                        affordable -> SolitaireGlowYellow
                                        else -> SolitaireMutedInk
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
            val rerollShape = RoundedCornerShape(16.dp)
            val canReroll = run.coins >= run.rerollCost
            Box(
                modifier = Modifier
                    .clip(rerollShape)
                    .background(
                        Brush.verticalGradient(
                            colors = if (canReroll) {
                                listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.11f))
                            } else {
                                listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f))
                            }
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = if (canReroll) {
                                listOf(Color.White.copy(alpha = 0.44f), Color.White.copy(alpha = 0.16f))
                            } else {
                                listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.06f))
                            }
                        ),
                        shape = rerollShape
                    )
                    .clickable(enabled = canReroll, onClick = onReroll)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "刷新 (${run.rerollCost}币)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canReroll) Color.White else Color.White.copy(alpha = 0.42f)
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
                SummaryRow("本局最高单轮", SolitaireRoguelikeEngine.formatScore(run.bestSingleHandScore))
                SummaryRow("最长牌链 / 击败国王", "${run.bestChainLength} 连 · ${run.bossesDefeated} 位")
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

// SolitaireSolidexScene and SolitaireUpgradesScene extracted to SolitaireMetaScenes.kt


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
    bgmTrackTitle: String,
    onOpenMusic: () -> Unit,
    onToggleFast: () -> Unit,
    onOpenSolidex: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onOpenRules: () -> Unit,
    onResetGuides: () -> Unit,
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
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    Color(0xFFE7E0D3).copy(alpha = 0.48f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.96f),
                                    Color.Black.copy(alpha = 0.14f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .clickable(onClick = onResume),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "关闭",
                        tint = SolitaireInkDark.copy(alpha = 0.82f),
                        modifier = Modifier.size(18.dp)
                    )
                }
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
                SolitaireTableThemeSwatches(
                    tableTheme = tableTheme,
                    onSelectTableTheme = onSelectTableTheme
                )
            }

            // Card back color swatches
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "卡背配色：${cardBackTheme.title}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF57534E)
                )
                SolitaireCardBackSwatches(
                    cardBackTheme = cardBackTheme,
                    onSelectCardBackTheme = onSelectCardBackTheme
                )
            }

            PauseMenuButton("背景音乐：$bgmTrackTitle", SolitaireChipSoft, SolitaireInkDark, onOpenMusic)
            PauseMenuButton(if (fastMode) "极速动画：已开启" else "极速动画：已关闭", SolitaireChipSoft, SolitaireInkDark, onToggleFast)
            PauseMenuButton("技能图鉴", SolitaireChipSoft, SolitaireInkDark, onOpenSolidex)
            PauseMenuButton("皇家强化", SolitaireChipSoft, SolitaireInkDark, onOpenUpgrades)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("游戏规则说明", SolitaireChipSoft, SolitaireInkDark, onOpenRules)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("重看新手引导", SolitaireChipSoft, SolitaireInkDark, onResetGuides)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("重开新局", Color(0xFFFEE2E2), Color(0xFFDC2626), onRestart)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("返回大厅", SolitaireChipSoft, SolitaireInkDark, onBackToLobby)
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
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onExitAppGame)
                    .padding(vertical = 10.dp)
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
private fun SolitaireDialogCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.28f),
                spotColor = Color.Black.copy(alpha = 0.34f)
            )
            .clip(shape)
            .background(SolitairePaperSurface)
            .border(
                width = 1.dp,
                color = Color.Black.copy(alpha = 0.06f),
                shape = shape
            )
    ) {
        content()
    }
}

@Composable
private fun SolitaireDialogButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(CircleShape)
            .background(SolitaireInkDark)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = SolitaireGlowYellow
        )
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
            color = SolitaireMutedInk
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = accent ?: SolitaireInkDark
        )
    }
}

@Composable
private fun SolitaireTableThemeSwatches(
    tableTheme: SolitaireTableTheme,
    onSelectTableTheme: (SolitaireTableTheme) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SolitaireTableTheme.entries.forEach { t ->
            val active = tableTheme == t
            val scale by animateFloatAsState(
                targetValue = if (active) 1.08f else 1f,
                animationSpec = tween(140),
                label = "table_swatch_scale"
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .then(
                        if (active) Modifier
                            .border(2.5.dp, Color(0xFF1F2422), CircleShape)
                            .padding(3.dp)
                            .border(1.5.dp, Color.White, CircleShape)
                        else Modifier.padding(2.dp)
                    )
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
                        width = if (active) 0.dp else 1.dp,
                        color = Color.Black.copy(alpha = 0.14f),
                        shape = CircleShape
                    )
                    .clickable { onSelectTableTheme(t) },
                contentAlignment = Alignment.Center
            ) {
                if (active) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.42f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "已选中",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SolitaireCardBackSwatches(
    cardBackTheme: SolitaireCardBackTheme,
    onSelectCardBackTheme: (SolitaireCardBackTheme) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SolitaireCardBackTheme.entries.forEach { b ->
            val active = cardBackTheme == b
            val scale by animateFloatAsState(
                targetValue = if (active) 1.08f else 1f,
                animationSpec = tween(140),
                label = "back_swatch_scale"
            )
            Box(
                modifier = Modifier
                    .size(34.dp, 44.dp)
                    .scale(scale)
                    .then(
                        if (active) Modifier
                            .border(2.5.dp, Color(0xFF1F2422), RoundedCornerShape(8.dp))
                            .padding(2.dp)
                        else Modifier.padding(1.dp)
                    )
                    .clip(RoundedCornerShape(6.dp))
                    .border(
                        width = if (active) 0.dp else 0.8.dp,
                        color = Color.Black.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onSelectCardBackTheme(b) },
                contentAlignment = Alignment.Center
            ) {
                if (b == SolitaireCardBackTheme.FOLLOW_TABLE) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(SolitaireCardBackBlue, SolitaireCardRed))),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!active) {
                            Text("自动", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                } else {
                    SolitaireBlueCardBack(
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 5.dp,
                        stackLayers = 0,
                        backColor = b.color
                    )
                }
                if (active) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFF1F2422))
                            .border(1.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "已选中",
                            tint = SolitaireGlowYellow,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SolitaireCoachMarkBanner(
    step: SolitaireGuideStep,
    onGotIt: () -> Unit,
    onSkipAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse by rememberInfiniteTransition(label = "guide_pulse").animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "guide_pulse_alpha"
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1F2422).copy(alpha = 0.96f))
            .border(1.8.dp, SolitaireGlowYellow.copy(alpha = pulse), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SolitaireGlowYellow)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = step.badge,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1F2422)
                )
            }
            Text(
                text = step.message,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "跳过引导",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.62f),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onSkipAll)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SolitaireGlowYellow)
                    .clickable(onClick = onGotIt)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "知道了",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2422)
                )
            }
        }
    }
}

@Composable
private fun SolitaireConfettiOverlay(
    triggerTick: Int,
    fastMode: Boolean
) {
    val progress = remember { Animatable(1f) }
    var active by remember { mutableStateOf(false) }
    LaunchedEffect(triggerTick) {
        if (triggerTick > 0) {
            active = true
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = if (fastMode) 420 else 860)
            )
            active = false
        }
    }
    if (!active) return

    val colors = remember {
        listOf(
            Color(0xFFFDE047),
            Color(0xFFF59E0B),
            Color(0xFFEF3455),
            Color(0xFF10B981),
            Color(0xFF38BDF8),
            Color(0xFFF5F2EB)
        )
    }
    Canvas(modifier = Modifier.fillMaxSize().zIndex(45f)) {
        val p = progress.value
        val w = size.width
        val h = size.height
        val count = 26
        val alpha = (1f - (p - 0.55f).coerceAtLeast(0f) / 0.45f).coerceIn(0f, 1f)
        for (i in 0 until count) {
            val seed = (i * 73 + triggerTick * 17) % 100
            val startX = w * (0.12f + 0.76f * (seed / 100f))
            val driftX = ((i % 2 * 2 - 1) * (24f + (i % 5) * 18f)) * p
            val y = (-24f + (h * (0.36f + (i % 4) * 0.14f) * p) + 120f * p * p)
            val r = (4f + (i % 3) * 2.2f).dp.toPx()
            val col = colors[i % colors.size].copy(alpha = alpha)
            if (i % 3 == 0) {
                drawCircle(color = col, radius = r * 0.55f, center = Offset(startX + driftX, y))
            } else {
                drawRect(
                    color = col,
                    topLeft = Offset(startX + driftX - r * 0.5f, y - r * 0.35f),
                    size = androidx.compose.ui.geometry.Size(r * 1.1f, r * 0.55f)
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
