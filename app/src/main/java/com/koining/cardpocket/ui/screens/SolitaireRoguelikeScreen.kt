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

internal const val KEY_SOLITAIRE_RUN = "solitaire_roguelike_run"
internal const val KEY_SOLITAIRE_META = "solitaire_roguelike_meta"
internal const val KEY_SOLITAIRE_ACTIVE_PROFILE = "solitaire_roguelike_active_profile"

private fun profileMetaKey(slot: Int): String =
    if (slot <= 1) KEY_SOLITAIRE_META else "${KEY_SOLITAIRE_META}_p$slot"

private fun profileRunKey(slot: Int): String =
    if (slot <= 1) KEY_SOLITAIRE_RUN else "${KEY_SOLITAIRE_RUN}_p$slot"
internal const val KEY_SOLITAIRE_FAST_MODE = "solitaire_roguelike_fast_mode"
internal const val KEY_SOLITAIRE_REDUCED_VFX = "solitaire_roguelike_reduced_vfx"
internal const val KEY_SOLITAIRE_TABLE_THEME = "solitaire_roguelike_table_theme"
internal const val KEY_SOLITAIRE_CARD_BACK = "solitaire_roguelike_card_back"
internal const val KEY_SOLITAIRE_GUIDE_DONE = "solitaire_roguelike_guide_done"
internal const val KEY_SOLITAIRE_BGM_TRACK = "solitaire_roguelike_bgm_track"
internal const val KEY_SOLITAIRE_BGM_VOLUME = "solitaire_roguelike_bgm_volume"
internal const val KEY_SOLITAIRE_CUSTOM_BGM_URI = "solitaire_roguelike_custom_bgm_uri"
internal const val KEY_SOLITAIRE_CUSTOM_BGM_NAME = "solitaire_roguelike_custom_bgm_name"
internal const val KEY_SOLITAIRE_SFX_ENABLED = "solitaire_roguelike_sfx_enabled"
internal const val KEY_SOLITAIRE_LIMIT_RESHUFFLE = "solitaire_roguelike_limit_reshuffle"
internal const val KEY_CLASSIC_SOLITAIRE_STATE = "solitaire_classic_state"
internal const val KEY_CLASSIC_SOLITAIRE_STATS = "solitaire_classic_stats"

internal val SolitairePaperSurface = Color(0xFFF5F2EB)
internal val SolitaireInkDark = Color(0xFF1F2422)
internal val SolitaireMutedInk = Color(0xFF57534E)
internal val SolitaireChipSoft = Color(0xFFE7E0D3)

private enum class SolitaireRoute {
    LOBBY, SETUP, TABLE, STAGE_CLEAR, SHOP, GAME_OVER, COLLECTION, SOLIDEX, UPGRADES, ACHIEVEMENTS, CLASSIC
}

private enum class SolitaireGuideStep(val message: String, val badge: String) {
    DRAW("点击左上蓝色牌库发牌，或点牌桌上任意牌开始接龙", "1/3"),
    STACK("点击亮黄高亮的目标列堆叠，或再点一次选中牌自动落位", "2/3"),
    SUBMIT("已凑出可计分长链！点右下 ▶ 结算得分（越过虚线额外加底分）", "3/3"),
    SHOP("过关商店：用金币购买「技能卡」或「道具」，点上方已装备卡可半价出售", "商店"),
    PERKS("技能卡槽：会联动触发的卡牌会自动抬升亮黄发光，点击可查看详情", "技巧")
}

private data class SolitaireSellBurstData(
    val perk: SolitaireRoguelikeEngine.PerkId,
    val topLeft: Offset,
    val refund: Int
)

private data class EvalPlaybackSnapshot(
    val tick: Int,
    val triggeredPerks: List<SolitaireRoguelikeEngine.PerkId>,
    val cardChips: Map<Int, Int>,
    val cardPositions: Map<Int, Offset> = emptyMap()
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
        val originalOrientation = runCatching { activity?.requestedOrientation }.getOrNull()
        val window = activity?.window
        val insetsController = runCatching {
            window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        }.getOrNull()
        runCatching {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        runCatching {
            insetsController?.let {
                it.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                it.hide(WindowInsetsCompat.Type.statusBars())
            }
        }
        onDispose {
            runCatching { insetsController?.show(WindowInsetsCompat.Type.statusBars()) }
            if (originalOrientation != null) {
                runCatching { activity?.requestedOrientation = originalOrientation }
            }
        }
    }

    var activeProfileSlot by remember {
        mutableIntStateOf(prefs.getInt(KEY_SOLITAIRE_ACTIVE_PROFILE, 1).coerceIn(1, 3))
    }
    var showProfileDialog by remember { mutableStateOf(false) }
    var profileVersion by remember { mutableIntStateOf(0) }
    var meta by remember {
        mutableStateOf(
            SolitaireRoguelikeEngine.decodeMeta(
                prefs.getString(profileMetaKey(activeProfileSlot), null)
            )
        )
    }
    var run by remember {
        val saved = SolitaireRoguelikeEngine.decodeRun(
            prefs.getString(profileRunKey(activeProfileSlot), null)
        )
        mutableStateOf(saved ?: SolitaireRoguelikeEngine.newRun(meta = meta))
    }
    var hasActiveSavedRun by remember {
        val saved = SolitaireRoguelikeEngine.decodeRun(
            prefs.getString(profileRunKey(activeProfileSlot), null)
        )
        mutableStateOf(saved != null && saved.phase != SolitaireRoguelikeEngine.Phase.GAME_OVER)
    }
    var classicStats by remember {
        mutableStateOf(ClassicSolitaireEngine.decodeStats(prefs.getString(KEY_CLASSIC_SOLITAIRE_STATS, null)))
    }
    var classicState by remember {
        val saved = ClassicSolitaireEngine.decodeState(prefs.getString(KEY_CLASSIC_SOLITAIRE_STATE, null))
        mutableStateOf(saved ?: ClassicSolitaireEngine.newGame(drawCount = 1))
    }
    var classicUndoStack by remember { mutableStateOf<List<ClassicSolitaireEngine.State>>(emptyList()) }
    fun persistClassicState(next: ClassicSolitaireEngine.State) {
        prefs.edit().putString(KEY_CLASSIC_SOLITAIRE_STATE, ClassicSolitaireEngine.encodeState(next)).apply()
    }
    fun persistClassicStats(next: ClassicSolitaireEngine.Stats) {
        prefs.edit().putString(KEY_CLASSIC_SOLITAIRE_STATS, ClassicSolitaireEngine.encodeStats(next)).apply()
    }

    var route by rememberSaveable { mutableStateOf(SolitaireRoute.LOBBY) }
    var previousRoute by rememberSaveable { mutableStateOf(SolitaireRoute.LOBBY) }
    var undoStack by remember { mutableStateOf<List<SolitaireRoguelikeEngine.RunState>>(emptyList()) }
    var selection by remember { mutableStateOf<SolitaireRoguelikeEngine.Selection?>(null) }
    var selectedHoldIndex by remember { mutableStateOf<Int?>(null) }
    var selectedDeck by rememberSaveable { mutableStateOf(run.starterDeck) }
    var compactStacks by rememberSaveable { mutableStateOf(false) }
    var fastMode by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_FAST_MODE, false)) }
    var reducedVfx by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_REDUCED_VFX, false)) }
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
    var showGlossary by remember { mutableStateOf(false) }
    var showScoreDetail by remember { mutableStateOf(false) }
    var showStageInfo by remember { mutableStateOf(false) }
    var showDeckViewer by remember { mutableStateOf(false) }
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
        runCatching {
            bgmPlayer.setVolume(bgmVolume)
            bgmPlayer.play(bgmTrack, context = context, customUri = customBgmUri)
        }
    }
    val toggleQuickMute: () -> Unit = {
        val next = if (bgmTrack == SolitaireBgmTrack.OFF) lastActiveBgmTrack else SolitaireBgmTrack.OFF
        bgmTrack = next
        prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, next.name).apply()
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> runCatching { bgmPlayer.setPaused(true) }
                Lifecycle.Event.ON_RESUME -> runCatching { bgmPlayer.setPaused(false) }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { bgmPlayer.stop() }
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
    var inspectedShopOfferId by remember { mutableStateOf<String?>(null) }
    var scoringBanner by remember { mutableStateOf<String?>(null) }
    var lastScorePopup by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var scoreStepSequence by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }
    var evalPlayback by remember { mutableStateOf<EvalPlaybackSnapshot?>(null) }
    var pendingPhaseRoute by remember { mutableStateOf<SolitaireRoute?>(null) }
    LaunchedEffect(route) {
        if (route != SolitaireRoute.TABLE) {
            lastScorePopup = null
            scoreStepSequence = null
            evalPlayback = null
            pendingPhaseRoute = null
        }
    }
    val cardPositions = remember { mutableMapOf<Int, Offset>() }
    var achievementToastText by remember { mutableStateOf<String?>(null) }
    var lastItemCast by remember { mutableStateOf<Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>?>(null) } // item, cardId, tick
    var itemCastTick by remember { mutableStateOf(0) }
    var perkPulseTick by remember { mutableStateOf(0) }
    var celebrationTick by remember { mutableStateOf(0) }
    fun notifyAchievements(newlyUnlocked: List<String>) {
        if (newlyUnlocked.isEmpty()) return
        val first = newlyUnlocked.first()
        val rewardTotal = newlyUnlocked.sumOf { SolitaireRoguelikeEngine.achievementRewardCoins(it) }
        achievementToastText = if (newlyUnlocked.size == 1) {
            "达成成就：${SolitaireRoguelikeEngine.achievementTitle(first)} (+${rewardTotal} 徽记)"
        } else {
            "达成 ${newlyUnlocked.size} 项成就 (+${rewardTotal} 徽记)"
        }
    }
    LaunchedEffect(achievementToastText) {
        if (achievementToastText != null) {
            delay(2600L)
            achievementToastText = null
        }
    }
    var newlyUnlockedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    LaunchedEffect(newlyUnlockedPerk) {
        if (newlyUnlockedPerk != null) {
            delay(2600L)
            newlyUnlockedPerk = null
        }
    }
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
        prefs.edit().putString(profileRunKey(activeProfileSlot), SolitaireRoguelikeEngine.encodeRun(next)).apply()
        hasActiveSavedRun = next.phase != SolitaireRoguelikeEngine.Phase.GAME_OVER
    }

    fun persistMeta(next: SolitaireRoguelikeEngine.MetaProgress) {
        prefs.edit().putString(profileMetaKey(activeProfileSlot), SolitaireRoguelikeEngine.encodeMeta(next)).apply()
        profileVersion++
    }

    fun switchProfileSlot(targetSlot: Int) {
        val safeSlot = targetSlot.coerceIn(1, 3)
        prefs.edit().putInt(KEY_SOLITAIRE_ACTIVE_PROFILE, safeSlot).apply()
        val loadedMeta = SolitaireRoguelikeEngine.decodeMeta(
            prefs.getString(profileMetaKey(safeSlot), null)
        )
        val loadedRun = SolitaireRoguelikeEngine.decodeRun(
            prefs.getString(profileRunKey(safeSlot), null)
        )
        activeProfileSlot = safeSlot
        meta = loadedMeta
        run = loadedRun ?: SolitaireRoguelikeEngine.newRun(meta = loadedMeta)
        hasActiveSavedRun = loadedRun != null && loadedRun.phase != SolitaireRoguelikeEngine.Phase.GAME_OVER
        undoStack = emptyList()
        selection = null
        profileVersion++
    }

    fun resetProfileSlot(targetSlot: Int) {
        val safeSlot = targetSlot.coerceIn(1, 3)
        prefs.edit()
            .remove(profileMetaKey(safeSlot))
            .remove(profileRunKey(safeSlot))
            .apply()
        if (safeSlot == activeProfileSlot) {
            val freshMeta = SolitaireRoguelikeEngine.MetaProgress()
            meta = freshMeta
            run = SolitaireRoguelikeEngine.newRun(meta = freshMeta)
            hasActiveSavedRun = false
            undoStack = emptyList()
            selection = null
        }
        profileVersion++
    }

    fun unlockAllPerksForSlot(targetSlot: Int) {
        val safeSlot = targetSlot.coerceIn(1, 3)
        val base = if (safeSlot == activeProfileSlot) {
            meta
        } else {
            SolitaireRoguelikeEngine.decodeMeta(prefs.getString(profileMetaKey(safeSlot), null))
        }
        val updated = base.copy(discoveredPerks = SolitaireRoguelikeEngine.PerkId.entries.toSet())
        prefs.edit()
            .putString(profileMetaKey(safeSlot), SolitaireRoguelikeEngine.encodeMeta(updated))
            .apply()
        if (safeSlot == activeProfileSlot) {
            meta = updated
        }
        profileVersion++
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
        lastScorePopup = null
        scoreStepSequence = null
        evalPlayback = null
        pendingPhaseRoute = null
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
            inspectedPerk != null -> {
                inspectedPerk = null
                inspectedShopOfferId = null
            }
            showScoreDetail -> showScoreDetail = false
            showStageInfo -> showStageInfo = false
            showThemeDialog -> showThemeDialog = false
            showGlossary -> showGlossary = false
            showRules -> showRules = false
            showPauseMenu -> showPauseMenu = false
            route == SolitaireRoute.SOLIDEX || route == SolitaireRoute.UPGRADES || route == SolitaireRoute.ACHIEVEMENTS -> route = previousRoute
            route == SolitaireRoute.SETUP -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.CLASSIC -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.TABLE -> showPauseMenu = true
            route == SolitaireRoute.STAGE_CLEAR -> route = SolitaireRoute.SHOP
            route == SolitaireRoute.SHOP -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.GAME_OVER -> route = SolitaireRoute.LOBBY
            else -> onBack()
        }
    }

    SolitaireTabletopBackground(
        theme = tableTheme,
        stage = run.stage,
        isDark = isDark,
        showWatermark = route == SolitaireRoute.TABLE
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = route,
                transitionSpec = {
                    val inDur = if (fastMode) 130 else 280
                    val scaleDur = if (fastMode) 140 else 300
                    val outDur = if (fastMode) 100 else 200
                    (fadeIn(animationSpec = tween(inDur)) + scaleIn(initialScale = 0.975f, animationSpec = tween(scaleDur)))
                        .togetherWith(fadeOut(animationSpec = tween(outDur)))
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
                        onOpenCollection = { navigate(SolitaireRoute.COLLECTION) },
                        onOpenUpgrades = { navigate(SolitaireRoute.UPGRADES) },
                        onOpenAchievements = { navigate(SolitaireRoute.ACHIEVEMENTS) },
                        onOpenTheme = { showThemeDialog = true },
                        bgmMuted = bgmTrack == SolitaireBgmTrack.OFF,
                        onOpenMusic = { showMusicDialog = true },
                        onOpenRules = { showRules = true },
                        onExit = onBack,
                        onOpenClassic = {
                            navigate(SolitaireRoute.CLASSIC)
                        },
                        classicWins = classicStats.wins,
                        activeProfileSlot = activeProfileSlot,
                        onOpenProfile = { showProfileDialog = true }
                    )

                    SolitaireRoute.CLASSIC -> SolitaireClassicScene(
                        state = classicState,
                        stats = classicStats,
                        cardBackColor = resolvedBackColor,
                        canUndo = classicUndoStack.isNotEmpty(),
                        fastMode = fastMode,
                        onDraw = {
                            val next = ClassicSolitaireEngine.draw(classicState)
                            if (next != classicState) {
                                classicUndoStack = (classicUndoStack + classicState).takeLast(20)
                                classicState = next
                                persistClassicState(next)
                            }
                        },
                        onStateChange = { next, pushUndo ->
                            if (pushUndo) {
                                classicUndoStack = (classicUndoStack + classicState).takeLast(20)
                            }
                            classicState = next
                            persistClassicState(next)
                        },
                        onUndo = {
                            classicUndoStack.lastOrNull()?.let { prev ->
                                classicState = prev
                                classicUndoStack = classicUndoStack.dropLast(1)
                                persistClassicState(prev)
                            }
                        },
                        onNewGame = { drawCount ->
                            val fresh = ClassicSolitaireEngine.newGame(drawCount = drawCount)
                            classicUndoStack = emptyList()
                            classicState = fresh
                            val nextStats = classicStats.copy(gamesPlayed = classicStats.gamesPlayed + 1)
                            classicStats = nextStats
                            persistClassicState(fresh)
                            persistClassicStats(nextStats)
                        },
                        onWinRecorded = { wonState ->
                            val nextStats = ClassicSolitaireEngine.recordWin(classicStats, wonState)
                            classicStats = nextStats
                            persistClassicStats(nextStats)
                            // Award Classic achievements & meta coins
                            val unlocked = meta.unlockedAchievements.toMutableSet()
                            val newlyUnlocked = mutableListOf<String>()
                            fun tryUnlock(id: String, condition: Boolean) {
                                if (condition && unlocked.add(id)) {
                                    newlyUnlocked.add(id)
                                }
                            }
                            tryUnlock("CLASSIC_FIRST_WIN", nextStats.wins >= 1)
                            tryUnlock("CLASSIC_SPEED_3M", wonState.elapsedSec in 1..180)
                            tryUnlock("CLASSIC_DRAW3_WIN", wonState.drawCount == 3)
                            tryUnlock("CLASSIC_WIN_5", nextStats.wins >= 5)
                            if (newlyUnlocked.isNotEmpty()) {
                                val bonusMeta = newlyUnlocked.sumOf { SolitaireRoguelikeEngine.achievementRewardCoins(it) }
                                val nextMeta = meta.copy(
                                    unlockedAchievements = unlocked,
                                    metaCoins = meta.metaCoins + bonusMeta
                                )
                                meta = nextMeta
                                persistMeta(nextMeta)
                                notifyAchievements(newlyUnlocked)
                            }
                        },
                        onBack = { route = SolitaireRoute.LOBBY },
                        onPlaySfx = { sfx -> sfxPlayer.play(sfx) },
                        onTickSecond = {
                            classicState = classicState.copy(elapsedSec = classicState.elapsedSec + 1)
                        }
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
                            val bothEmpty = run.stock.isEmpty() && run.waste.isEmpty()
                            val next = SolitaireRoguelikeEngine.drawCard(run)
                            if (bothEmpty || (wasEmpty && next == run)) {
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = if (bothEmpty) "已无抽牌次数" else "已无抽牌次数，金币不足无法重洗"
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
                                selectedHoldIndex = null
                                selection = SolitaireRoguelikeEngine.Selection(fromWaste = true)
                            }
                        },
                        onColumnTap = { colIdx, rowIdx ->
                            val curSel = selection
                            val curHold = selectedHoldIndex
                            val isLockedCol = run.lockedColumnIndex == colIdx
                            if (isLockedCol) return@SolitaireTableScene
                            if (curHold != null) {
                                val movedFromHold = SolitaireRoguelikeEngine.retrieveFromHold(run, curHold, colIdx)
                                if (movedFromHold != null) {
                                    markGuideDone(SolitaireGuideStep.STACK)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.STACK)
                                    pushUndo(run)
                                    selectedHoldIndex = null
                                    selection = null
                                    run = movedFromHold
                                    persistRun(movedFromHold)
                                    return@SolitaireTableScene
                                } else {
                                    selectedHoldIndex = null
                                }
                            }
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
                                    "请先点击选中一张牌，或拖到目标牌上使用「${item.shortTitle}」"
                                }
                            }
                        },
                        onUseItemAtSelection = { item, targetSel ->
                            val targetCardId = when {
                                targetSel?.fromWaste == true -> run.waste.lastOrNull()?.id
                                targetSel != null && targetSel.colIndex in run.tableau.indices ->
                                    run.tableau[targetSel.colIndex].getOrNull(targetSel.startRow)?.id
                                else -> null
                            }
                            val res = SolitaireRoguelikeEngine.useItemOnCard(run, item, targetSel)
                            if (res != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) SolitaireSfx.SHUFFLE else SolitaireSfx.ITEM)
                                pushUndo(run)
                                if (targetCardId != null) {
                                    itemCastTick++
                                    lastItemCast = Triple(item, targetCardId, itemCastTick)
                                }
                                selection = null
                                run = res
                                persistRun(res)
                                scoringBanner = "已使用「${item.shortTitle}」"
                            } else {
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                    "当前没有可重洗的废牌"
                                } else {
                                    "无法对该牌使用「${item.shortTitle}」"
                                }
                            }
                        },
                        onInspectPerk = { perk ->
                            markGuideDone(SolitaireGuideStep.PERKS)
                            inspectedPerk = perk
                            inspectedPerkCanSell = true
                            inspectedPerkUnlocked = true
                            inspectedShopOfferId = null
                        },
                        onSellPerk = { perk ->
                            val refund = (perk.cost / 2).coerceAtLeast(2)
                            SolitaireRoguelikeEngine.sellPerk(run, perk)?.let { sold ->
                                sfxPlayer.play(SolitaireSfx.SELL)
                                run = sold
                                persistRun(sold)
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
                                val preChains = SolitaireRoguelikeEngine.extractScoringChains(run)
                                val chipMap = buildMap {
                                    preChains.forEach { chain ->
                                        chain.forEach { card ->
                                            put(card.id, card.baseChipValue.toInt())
                                        }
                                    }
                                }
                                val prePositions = cardPositions.toMap()
                                val (nextRun, breakdown, nextMeta) = SolitaireRoguelikeEngine.submitScoreHand(run, meta)
                                val newlyUnlocked = (nextMeta.unlockedAchievements - meta.unlockedAchievements).toList()
                                perkPulseTick++
                                lastScorePopup = "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)}" to perkPulseTick
                                evalPlayback = EvalPlaybackSnapshot(
                                    tick = perkPulseTick,
                                    triggeredPerks = breakdown.triggeredPerks,
                                    cardChips = chipMap,
                                    cardPositions = prePositions
                                )
                                val stepLabels = buildList {
                                    add("底分 ${SolitaireRoguelikeEngine.formatScore(breakdown.baseChips)}")
                                    add("倍率 ×${SolitaireRoguelikeEngine.formatScore(breakdown.flatMult)}")
                                    if (breakdown.xMult > 1.001) {
                                        add("乘区 ×${String.format(java.util.Locale.US, "%.2f", breakdown.xMult)}")
                                    }
                                    add("总分 +${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)}")
                                }
                                scoreStepSequence = stepLabels to perkPulseTick
                                run = nextRun
                                meta = nextMeta
                                undoStack = emptyList()
                                selection = null
                                persistRun(nextRun)
                                persistMeta(nextMeta)
                                notifyAchievements(newlyUnlocked)
                                scoringBanner = "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)} 分！"
                                sfxPlayer.play(SolitaireSfx.SCORE)
                                if (nextRun.phase == SolitaireRoguelikeEngine.Phase.SHOP) {
                                    pendingPhaseRoute = if (nextRun.lastStageReward != null) {
                                        SolitaireRoute.STAGE_CLEAR
                                    } else {
                                        SolitaireRoute.SHOP
                                    }
                                } else if (nextRun.phase == SolitaireRoguelikeEngine.Phase.GAME_OVER) {
                                    pendingPhaseRoute = SolitaireRoute.GAME_OVER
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
                        selectedHoldIndex = selectedHoldIndex,
                        onHoldSlotTap = {
                            val curSel = selection
                            if (run.holdCards.size < run.maxHoldSlots && curSel != null && SolitaireRoguelikeEngine.canMoveToHold(run, curSel)) {
                                val moved = SolitaireRoguelikeEngine.moveToHold(run, curSel)
                                if (moved != null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.STACK)
                                    pushUndo(run)
                                    selection = null
                                    selectedHoldIndex = null
                                    run = moved
                                    persistRun(moved)
                                }
                            } else if (run.holdCards.isNotEmpty()) {
                                selection = null
                                selectedHoldIndex = if (selectedHoldIndex == 0) null else 0
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onHoldDragToCol = { holdIdx, targetCol ->
                            val moved = SolitaireRoguelikeEngine.retrieveFromHold(run, holdIdx, targetCol)
                            if (moved != null) {
                                markGuideDone(SolitaireGuideStep.STACK)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.STACK)
                                pushUndo(run)
                                selectedHoldIndex = null
                                selection = null
                                run = moved
                                persistRun(moved)
                            }
                        },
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
                        },
                        onUsePaidAction = { action ->
                            val updated = SolitaireRoguelikeEngine.usePaidTableAction(run, action, selection)
                            if (updated != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(SolitaireSfx.ITEM)
                                pushUndo(run)
                                val targetId = when {
                                    selection?.fromWaste == true -> run.waste.lastOrNull()?.id
                                    selection != null && selection!!.colIndex in run.tableau.indices ->
                                        run.tableau[selection!!.colIndex].getOrNull(selection!!.startRow)?.id
                                    else -> run.waste.lastOrNull()?.id
                                }
                                if (targetId != null) {
                                    itemCastTick++
                                    val mappedItem = when (action) {
                                        SolitaireRoguelikeEngine.PaidTableAction.RANK_UP -> SolitaireRoguelikeEngine.PowerItemType.RANK_UP
                                        SolitaireRoguelikeEngine.PaidTableAction.COLOR_FLIP -> SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP
                                        SolitaireRoguelikeEngine.PaidTableAction.RANK_DOWN -> SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN
                                    }
                                    lastItemCast = Triple(mappedItem, targetId, itemCastTick)
                                }
                                run = updated
                                persistRun(updated)
                                scoringBanner = "已使用「${action.title}」(-${action.cost} 金币)"
                            } else {
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = if (run.coins < action.cost) {
                                    "金币不足，「${action.title}」需 ${action.cost} 金币"
                                } else {
                                    "请先选中一张牌或翻开牌堆"
                                }
                            }
                        },
                        cardPositions = cardPositions,
                        scoreStepSequence = scoreStepSequence,
                        evalPlayback = evalPlayback,
                        reduceMotion = reducedVfx,
                        onPlaySfx = { sfx, pitch -> sfxPlayer.play(sfx, pitch) },
                        onPlaybackFinished = {
                            lastScorePopup = null
                            scoreStepSequence = null
                            evalPlayback = null
                            val nextRoute = pendingPhaseRoute
                            if (nextRoute != null) {
                                pendingPhaseRoute = null
                                scoringBanner = null
                                if (nextRoute == SolitaireRoute.GAME_OVER) {
                                    sfxPlayer.play(SolitaireSfx.ERROR)
                                } else {
                                    sfxPlayer.play(SolitaireSfx.CLEAR)
                                    celebrationTick++
                                }
                                route = nextRoute
                            }
                        }
                    )

                    SolitaireRoute.STAGE_CLEAR -> {
                        val reward = run.lastStageReward
                        if (reward != null) {
                            val showVictoryChoice = run.honorCleared18 && !run.isEndless && reward.stage == 18
                            SolitaireStageClearScene(
                                reward = reward,
                                totalCoins = run.coins,
                                fastMode = fastMode,
                                reduceMotion = reducedVfx,
                                showStage18VictoryChoice = showVictoryChoice,
                                onClaim = {
                                    sfxPlayer.play(SolitaireSfx.BUY)
                                    route = SolitaireRoute.SHOP
                                },
                                onFinishHonor = {
                                    val (finished, nextMeta) = SolitaireRoguelikeEngine.finishHonorRun(run, meta)
                                    run = finished
                                    meta = nextMeta
                                    persistRun(finished)
                                    persistMeta(nextMeta)
                                    sfxPlayer.play(SolitaireSfx.CLEAR)
                                    route = SolitaireRoute.GAME_OVER
                                },
                                onContinueEndless = {
                                    val endlessRun = SolitaireRoguelikeEngine.continueEndless(run)
                                    run = endlessRun
                                    persistRun(endlessRun)
                                    sfxPlayer.play(SolitaireSfx.BUY)
                                    route = SolitaireRoute.SHOP
                                }
                            )
                        } else {
                            route = SolitaireRoute.SHOP
                        }
                    }

                    SolitaireRoute.SHOP -> SolitaireShopScene(
                        run = run,
                        fastMode = fastMode,
                        reduceMotion = reducedVfx,
                        onBuy = { offerId ->
                            SolitaireRoguelikeEngine.buyOffer(run, offerId)?.let { bought ->
                                markGuideDone(SolitaireGuideStep.SHOP)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.BUY)
                                val firstNewPerk = bought.perks.firstOrNull { it !in meta.discoveredPerks }
                                run = bought
                                persistRun(bought)
                                if (firstNewPerk != null) {
                                    newlyUnlockedPerk = firstNewPerk
                                }
                                // Record newly discovered perk & evaluate achievements with reward tokens
                                val discovered = meta.discoveredPerks + bought.perks
                                val baseMeta = if (discovered.size != meta.discoveredPerks.size) {
                                    meta.copy(discoveredPerks = discovered)
                                } else meta
                                val (rewardedMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(bought, baseMeta)
                                if (rewardedMeta != meta) {
                                    meta = rewardedMeta
                                    persistMeta(rewardedMeta)
                                    notifyAchievements(newlyUnlocked)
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
                                val (rewardedMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(updated, meta)
                                if (newlyUnlocked.isNotEmpty()) {
                                    meta = rewardedMeta
                                    persistMeta(rewardedMeta)
                                    notifyAchievements(newlyUnlocked)
                                }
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
                        onApplyPackRun = { nextRun, sfx ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            sfxPlayer.play(sfx)
                            val firstNewPerk = nextRun.perks.firstOrNull { it !in meta.discoveredPerks }
                            run = nextRun
                            persistRun(nextRun)
                            if (firstNewPerk != null) {
                                newlyUnlockedPerk = firstNewPerk
                            }
                            val discovered = meta.discoveredPerks + nextRun.perks
                            val baseMeta = if (discovered.size != meta.discoveredPerks.size) {
                                meta.copy(discoveredPerks = discovered)
                            } else meta
                            val (rewardedMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(nextRun, baseMeta)
                            if (rewardedMeta != meta) {
                                meta = rewardedMeta
                                persistMeta(rewardedMeta)
                                notifyAchievements(newlyUnlocked)
                            }
                        },
                        onInspectPerk = { perk ->
                            inspectedPerk = perk
                            inspectedPerkCanSell = true
                            inspectedPerkUnlocked = true
                            inspectedShopOfferId = null
                        },
                        onInspectOfferPerk = { offer ->
                            offer.perk?.let { perk ->
                                inspectedPerk = perk
                                inspectedPerkCanSell = false
                                inspectedPerkUnlocked = true
                                inspectedShopOfferId = offer.id
                            }
                        },
                        onNextStage = {
                            val next = SolitaireRoguelikeEngine.advanceToNextStage(run)
                            undoStack = emptyList()
                            selection = null
                            run = next
                            persistRun(next)
                            route = SolitaireRoute.TABLE
                        },
                        onSkipStage = {
                            SolitaireRoguelikeEngine.skipToNextStage(run)?.let { skipped ->
                                sfxPlayer.play(SolitaireSfx.BUY)
                                undoStack = emptyList()
                                selection = null
                                run = skipped
                                persistRun(skipped)
                                scoringBanner = "已跳过普通关 +4 金币！"
                                route = SolitaireRoute.TABLE
                            }
                        },
                        onOpenDeckViewer = { showDeckViewer = true },
                        onBackToLobby = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.GAME_OVER -> SolitaireGameOverScene(
                        run = run,
                        meta = meta,
                        onRestart = { navigate(SolitaireRoute.SETUP) },
                        onOpenUpgrades = { navigate(SolitaireRoute.UPGRADES) },
                        onBackToLobby = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.COLLECTION -> SolitaireCollectionScene(
                        discoveredPerks = meta.discoveredPerks + run.perks,
                        onOpenPerkSolidex = { navigate(SolitaireRoute.SOLIDEX) },
                        onBack = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.SOLIDEX -> SolitaireSolidexScene(
                        discovered = meta.discoveredPerks + run.perks,
                        feltTopColor = tableTheme.resolveForStage(run.stage).top.let { c ->
                            val dim = if (isDark) 0.78f else 1f
                            Color(c.red * dim, c.green * dim, c.blue * dim, 1f)
                        },
                        onInspectPerk = { perk ->
                            inspectedPerk = perk
                            inspectedPerkCanSell = false
                            inspectedPerkUnlocked = perk in (meta.discoveredPerks + run.perks)
                            inspectedShopOfferId = null
                        },
                        onBack = { route = previousRoute }
                    )

                    SolitaireRoute.UPGRADES -> SolitaireUpgradesScene(
                        meta = meta,
                        feltTopColor = tableTheme.resolveForStage(run.stage).top.let { c ->
                            val dim = if (isDark) 0.78f else 1f
                            Color(c.red * dim, c.green * dim, c.blue * dim, 1f)
                        },
                        onUpgrade = { kind ->
                            SolitaireRoguelikeEngine.upgradeMeta(meta, kind)?.let { upgraded ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                meta = upgraded
                                persistMeta(upgraded)
                            }
                        },
                        onBack = { route = previousRoute }
                    )

                    SolitaireRoute.ACHIEVEMENTS -> SolitaireAchievementsScene(
                        meta = meta,
                        classicStats = classicStats,
                        feltTopColor = tableTheme.resolveForStage(run.stage).top.let { c ->
                            val dim = if (isDark) 0.78f else 1f
                            Color(c.red * dim, c.green * dim, c.blue * dim, 1f)
                        },
                        onBack = { route = previousRoute }
                    )
                }
            }

            // Stage-clear golden confetti particle burst
            if (!reducedVfx) {
                SolitaireConfettiOverlay(triggerTick = celebrationTick, fastMode = fastMode)
            }

            // Contextual interactive first-time coach-mark banner
            val activeGuideStep: SolitaireGuideStep? = remember(route, completedGuides, selection, run.perks.size, run.tableau, run.waste) {
                if (showPauseMenu || showRules || showGlossary || showScoreDetail || showStageInfo || inspectedPerk != null) {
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
                    reduceMotion = reducedVfx,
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

            // Achievement unlock toast banner (floating top overlay)
            achievementToastText?.let { toastText ->
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(60f)
                        .safeDrawingPadding()
                        .padding(top = 14.dp, start = 18.dp, end = 18.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xFF1F2422))
                        .border(1.4.dp, SolitaireGlowYellow, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = SolitaireGlowYellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = toastText,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireGlowYellow
                    )
                }
            }

            // "解锁新卡牌！" celebration overlay when a brand-new perk enters Solidex
            newlyUnlockedPerk?.let { perk ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .zIndex(62f)
                        .clickable { newlyUnlockedPerk = null }
                        .shadow(16.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xF01B1622))
                        .border(1.8.dp, SolitaireGlowYellow, RoundedCornerShape(20.dp))
                        .padding(horizontal = 24.dp, vertical = 18.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = SolitaireGlowYellow,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "解锁新卡牌！",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SolitaireGlowYellow
                            )
                        }
                        Box(modifier = Modifier.size(width = 76.dp, height = 104.dp)) {
                            SolitairePerkArtCard(
                                perk = perk,
                                unlocked = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Text(
                            text = perk.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = perk.desc,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.80f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.widthIn(max = 220.dp)
                        )
                    }
                }
            }

            // Floating toast pill (warm cream solitaire(ish) style)
            scoringBanner?.let { banner ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .safeDrawingPadding()
                        .padding(top = 64.dp)
                        .shadow(8.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.22f), spotColor = Color.Black.copy(alpha = 0.24f))
                        .clip(CircleShape)
                        .background(Color(0xF7FAF6EE))
                        .border(1.dp, Color.White.copy(alpha = 0.90f), CircleShape)
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = banner,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireInkDark,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Pause menu overlay (true full-screen edge-to-edge scrim)
            if (showPauseMenu) {
                SolitairePauseMenuOverlay(
                    fastMode = fastMode,
                    onResume = { showPauseMenu = false },
                    onOpenTheme = {
                        showPauseMenu = false
                        showThemeDialog = true
                    },
                    onOpenMusic = {
                        showPauseMenu = false
                        showMusicDialog = true
                    },
                    onToggleFast = {
                        fastMode = !fastMode
                        prefs.edit().putBoolean(KEY_SOLITAIRE_FAST_MODE, fastMode).apply()
                    },
                    reducedVfx = reducedVfx,
                    onToggleReducedVfx = {
                        reducedVfx = !reducedVfx
                        prefs.edit().putBoolean(KEY_SOLITAIRE_REDUCED_VFX, reducedVfx).apply()
                    },
                    onOpenRules = {
                        showPauseMenu = false
                        showRules = true
                    },
                    onOpenGlossary = {
                        showPauseMenu = false
                        showGlossary = true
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

            // Full-screen Perk showcase overlay (rendered inside root Box so WindowInsets match edge-to-edge)
            var lastShownPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
            if (inspectedPerk != null) {
                lastShownPerk = inspectedPerk
            }
            AnimatedVisibility(
                visible = inspectedPerk != null,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(100f),
                enter = fadeIn(animationSpec = tween(220)),
                exit = fadeOut(animationSpec = tween(180))
            ) {
                val perk = lastShownPerk ?: return@AnimatedVisibility
                val cardEnterScale = remember { Animatable(0.86f) }
                LaunchedEffect(Unit) {
                    cardEnterScale.snapTo(0.86f)
                    cardEnterScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                val refund = (perk.cost / 2).coerceAtLeast(2)
                val activeShopOffer = inspectedShopOfferId?.let { id ->
                    run.shopOffers.firstOrNull { it.id == id }
                }
                val rarity = SolitaireRoguelikeEngine.perkRarity(perk)
                val rarityColor = if (inspectedPerkUnlocked) perkRarityColor(rarity) else Color(0xFF475569)
                val categoryColor = perkCategoryColor(perk.category)
                val dismissOverlay: () -> Unit = {
                    inspectedPerk = null
                    inspectedShopOfferId = null
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xEE14161D))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = dismissOverlay
                    )
            ) {
                // Top-left diagonal rarity ribbon (flush corner tuck)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-38).dp, y = 24.dp)
                        .graphicsLayer { rotationZ = -45f }
                        .width(148.dp)
                        .background(rarityColor)
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (inspectedPerkUnlocked) "${perkRarityStars(rarity)} ${rarity.label}" else "未发现",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }

                // Centered showcase card & details
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .padding(bottom = 36.dp)
                        .graphicsLayer {
                            scaleX = cardEnterScale.value
                            scaleY = cardEnterScale.value
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val stageBadge = if (inspectedPerkUnlocked) SolitaireRoguelikeEngine.perkStageBadge(perk) else null
                    Box {
                        Box(
                            modifier = Modifier
                                .shadow(
                                    elevation = 24.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = Color.Black.copy(alpha = 0.55f),
                                    spotColor = Color.Black.copy(alpha = 0.65f)
                                )
                        ) {
                            SolitairePerkArtCard(
                                perk = perk,
                                unlocked = inspectedPerkUnlocked,
                                cornerRadius = 16.dp,
                                useFitImage = true,
                                modifier = Modifier
                                    .width(204.dp)
                                    .height(288.dp)
                            )
                        }
                        if (stageBadge != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = (-18).dp, y = 16.dp)
                                    .size(72.dp)
                                    .shadow(12.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0E1312))
                                    .border(2.dp, Color.White.copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${stageBadge.first}",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (inspectedPerkUnlocked) perk.title else "未解锁卡牌",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (inspectedPerkUnlocked) categoryColor else Color.White.copy(alpha = 0.14f)
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = perk.category,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = when {
                                !inspectedPerkUnlocked -> "尚未发现"
                                activeShopOffer != null && activeShopOffer.purchased -> "已购买"
                                activeShopOffer != null -> "商店售价 ${activeShopOffer.cost} 金币"
                                else -> "价值 ${perk.cost} 金币"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.68f)
                        )
                    }

                    Text(
                        text = if (inspectedPerkUnlocked) perk.desc else "在过关商店中购入此技能卡即可解锁完整图鉴与插画。",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.90f),
                        textAlign = TextAlign.Center,
                        lineHeight = 23.sp,
                        modifier = Modifier.widthIn(max = 300.dp)
                    )
                    if (stageBadge != null) {
                        Text(
                            text = stageBadge.second,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF4D4F),
                            textAlign = TextAlign.Center
                        )
                    }

                    // Prev / Next perk browsing (when browsing owned perks or Solidex)
                    val browsePool = when {
                        activeShopOffer != null -> emptyList()
                        inspectedPerkCanSell && run.perks.size > 1 -> run.perks
                        !inspectedPerkCanSell -> SolitaireRoguelikeEngine.PerkId.entries
                        else -> emptyList()
                    }
                    val browseIdx = browsePool.indexOf(perk)
                    if (browsePool.size > 1 && browseIdx >= 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "‹ 上一张",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                    .clickable {
                                        val prev = browsePool[(browseIdx - 1 + browsePool.size) % browsePool.size]
                                        inspectedPerk = prev
                                        inspectedPerkUnlocked = inspectedPerkCanSell || prev in (meta.discoveredPerks + run.perks)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                            Text(
                                text = "${browseIdx + 1} / ${browsePool.size}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.62f)
                            )
                            Text(
                                text = "下一张 ›",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                    .clickable {
                                        val next = browsePool[(browseIdx + 1) % browsePool.size]
                                        inspectedPerk = next
                                        inspectedPerkUnlocked = inspectedPerkCanSell || next in (meta.discoveredPerks + run.perks)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Bottom floating pill actions (adaptive by scenario)
                val slotsFull = run.perks.size >= run.maxPerkSlots
                val showShopBuy = activeShopOffer != null && !activeShopOffer.purchased
                val showSell = inspectedPerkCanSell
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(top = 12.dp, bottom = 36.dp),
                    horizontalArrangement = if (showShopBuy || showSell) Arrangement.SpaceBetween else Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showShopBuy) {
                        val blockedBySlotFull = perk != SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT && slotsFull
                        val affordable = !blockedBySlotFull && run.coins >= activeShopOffer.cost
                        val lockCost = SolitaireRoguelikeEngine.lockCostFor(run)
                        val canAffordLock = activeShopOffer.locked || run.coins >= lockCost
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    when {
                                        activeShopOffer.locked -> SolitaireInkDark
                                        canAffordLock -> Color.White.copy(alpha = 0.16f)
                                        else -> Color.White.copy(alpha = 0.08f)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (activeShopOffer.locked) SolitaireGlowYellow else Color.White.copy(alpha = 0.30f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    val updated = SolitaireRoguelikeEngine.toggleLockOffer(run, activeShopOffer.id)
                                    if (updated != null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sfxPlayer.play(if (activeShopOffer.locked) SolitaireSfx.DEAL else SolitaireSfx.ITEM)
                                        run = updated
                                        persistRun(updated)
                                        val (rewardedMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(updated, meta)
                                        if (newlyUnlocked.isNotEmpty()) {
                                            meta = rewardedMeta
                                            persistMeta(rewardedMeta)
                                            notifyAchievements(newlyUnlocked)
                                        }
                                        scoringBanner = if (activeShopOffer.locked) {
                                            "已解锁商品（不退还金币）"
                                        } else {
                                            "已锁定商品（-${lockCost} 金币）"
                                        }
                                    } else {
                                        sfxPlayer.play(SolitaireSfx.ERROR)
                                        scoringBanner = "金币不足，锁定需 $lockCost 金币"
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (activeShopOffer.locked) SolitaireGlowYellow else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (activeShopOffer.locked) "已锁定" else "锁定 $lockCost",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeShopOffer.locked) SolitaireGlowYellow else Color.White
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (affordable) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    1.dp,
                                    if (affordable) Color.White.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.14f),
                                    CircleShape
                                )
                                .clickable(enabled = affordable) {
                                    SolitaireRoguelikeEngine.buyOffer(run, activeShopOffer.id)?.let { bought ->
                                        markGuideDone(SolitaireGuideStep.SHOP)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sfxPlayer.play(SolitaireSfx.BUY)
                                        val firstNewPerk = bought.perks.firstOrNull { it !in meta.discoveredPerks }
                                        run = bought
                                        persistRun(bought)
                                        if (firstNewPerk != null) {
                                            newlyUnlockedPerk = firstNewPerk
                                        }
                                        val discovered = meta.discoveredPerks + bought.perks
                                        val baseMeta = if (discovered.size != meta.discoveredPerks.size) {
                                            meta.copy(discoveredPerks = discovered)
                                        } else meta
                                        val (rewardedMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(bought, baseMeta)
                                        if (rewardedMeta != meta) {
                                            meta = rewardedMeta
                                            persistMeta(rewardedMeta)
                                            notifyAchievements(newlyUnlocked)
                                        }
                                        dismissOverlay()
                                    }
                                }
                                .padding(horizontal = 22.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when {
                                    blockedBySlotFull -> "槽位已满"
                                    !affordable -> "金币不足"
                                    else -> "购买"
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (affordable) Color.White else Color.White.copy(alpha = 0.48f)
                            )
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (affordable) Color(0xFFFBBF24) else Color(0xFF94A3B8).copy(alpha = 0.4f))
                                    .border(1.2.dp, if (affordable) Color(0xFFF59E0B) else Color.Transparent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${activeShopOffer.cost}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (affordable) Color(0xFF78350F) else Color.White.copy(alpha = 0.65f)
                                )
                            }
                        }
                    } else if (showSell) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444).copy(alpha = 0.24f))
                                .border(1.dp, Color(0xFFF87171).copy(alpha = 0.45f), CircleShape)
                                .clickable {
                                    SolitaireRoguelikeEngine.sellPerk(run, perk)?.let { sold ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        run = sold
                                        persistRun(sold)
                                        scoringBanner = "已出售「${perk.title}」+$refund 金币"
                                    }
                                    dismissOverlay()
                                }
                                .padding(horizontal = 22.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "出售",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFECACA)
                            )
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFBBF24)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+$refund",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = dismissOverlay)
                            .padding(horizontal = 28.dp, vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "关闭",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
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

    // Music picker dialog (compact 2x2 layout with header mute switch)
    if (showMusicDialog) {
        var lastActiveTrack by remember {
            mutableStateOf(
                if (bgmTrack != SolitaireBgmTrack.OFF) bgmTrack else SolitaireBgmTrack.JAZZ_LOUNGE
            )
        }
        val isMuted = bgmTrack == SolitaireBgmTrack.OFF
        val builtInTracks = listOf(
            SolitaireBgmTrack.JAZZ_LOUNGE,
            SolitaireBgmTrack.BOSSA_CAFE,
            SolitaireBgmTrack.SWING_RAGTIME,
            SolitaireBgmTrack.LOFI_LOUNGE
        )
        Dialog(
            onDismissRequest = { showMusicDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            SolitaireDialogCard(modifier = Modifier.fillMaxWidth(0.88f)) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header row: Title + sleek mute toggle pill (dot uses SolitaireGlowYellow when muted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "音频设置",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireInkDark
                        )
                        val dotOffset by androidx.compose.animation.core.animateDpAsState(
                            targetValue = if (isMuted) 14.dp else 0.dp,
                            animationSpec = spring(dampingRatio = 0.68f, stiffness = 500f),
                            label = "mute_dot_offset"
                        )
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SolitaireInkDark)
                                .clickable {
                                    if (isMuted) {
                                        bgmTrack = lastActiveTrack
                                        prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, lastActiveTrack.name).apply()
                                    } else {
                                        lastActiveTrack = bgmTrack
                                        bgmTrack = SolitaireBgmTrack.OFF
                                        prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, SolitaireBgmTrack.OFF.name).apply()
                                    }
                                }
                                .padding(start = 10.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = "静音",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMuted) SolitaireGlowYellow else Color.White.copy(alpha = 0.90f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(30.dp)
                                    .height(16.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .padding(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = dotOffset)
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (isMuted) SolitaireGlowYellow else Color.White.copy(alpha = 0.85f))
                                )
                            }
                        }
                    }

                    // Compact 2x2 grid for built-in tracks
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        builtInTracks.chunked(2).forEach { rowTracks ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowTracks.forEach { t ->
                                    val selected = bgmTrack == t
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) SolitaireInkDark else SolitaireChipSoft.copy(alpha = 0.72f))
                                            .clickable {
                                                lastActiveTrack = t
                                                bgmTrack = t
                                                prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, t.name).apply()
                                            }
                                            .padding(horizontal = 11.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(SolitaireGlowYellow),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = SolitaireInkDark,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(
                                                text = t.title,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) Color.White else SolitaireInkDark,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = t.subtitle,
                                                fontSize = 10.sp,
                                                color = if (selected) Color.White.copy(alpha = 0.72f) else SolitaireMutedInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Slim single-row Custom Music card
                    val customSelected = bgmTrack == SolitaireBgmTrack.CUSTOM
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (customSelected) SolitaireInkDark else SolitaireChipSoft.copy(alpha = 0.72f))
                            .clickable {
                                if (customBgmUri == null) {
                                    audioPickerLauncher.launch(arrayOf("audio/*"))
                                } else {
                                    lastActiveTrack = SolitaireBgmTrack.CUSTOM
                                    bgmTrack = SolitaireBgmTrack.CUSTOM
                                    prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, SolitaireBgmTrack.CUSTOM.name).apply()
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
                                text = SolitaireBgmTrack.CUSTOM.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (customSelected) SolitaireGlowYellow else SolitaireInkDark
                            )
                            Text(
                                text = customBgmName ?: SolitaireBgmTrack.CUSTOM.subtitle,
                                fontSize = 10.sp,
                                color = if (customSelected) Color.White.copy(alpha = 0.76f) else SolitaireMutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .clip(CircleShape)
                                .background(if (customSelected) SolitaireGlowYellow else SolitaireInkDark)
                                .clickable { audioPickerLauncher.launch(arrayOf("audio/*")) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (customBgmUri == null) "导入" else "更换",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (customSelected) SolitaireInkDark else SolitaireGlowYellow
                            )
                        }
                    }

                    // Compact grouped Volume + SFX box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SolitaireChipSoft.copy(alpha = 0.56f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val sliderEnabled = !isMuted
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    .background(if (sliderEnabled) SolitaireChipSoft else Color(0xFFD6CEC0))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${(bgmVolume * 100).roundToInt()}%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (sliderEnabled) SolitaireInkDark else SolitaireMutedInk
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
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
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    sfxEnabled = !sfxEnabled
                                    prefs.edit().putBoolean(KEY_SOLITAIRE_SFX_ENABLED, sfxEnabled).apply()
                                    if (sfxEnabled) sfxPlayer.play(SolitaireSfx.STACK)
                                }
                                .padding(horizontal = 2.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text("操作音效", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = SolitaireInkDark)
                                Text("发牌 · 叠牌 · 计分", fontSize = 10.sp, color = SolitaireMutedInk)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (sfxEnabled) SolitaireInkDark else Color(0xFFD6CEC0))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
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
                    ScoreDetailLine("技能乘区", "× ${"%.2f".format(breakdown.xMult)}", accent = Color(0xFF7C3AED))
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
                        text = boss?.desc ?: "常规关卡：无额外负面限制",
                        style = MaterialTheme.typography.bodySmall,
                        color = SolitaireInkDark.copy(alpha = 0.88f),
                        lineHeight = 18.sp
                    )
                    ScoreDetailLine("本关目标分", SolitaireRoguelikeEngine.formatScore(run.targetScore))
                    ScoreDetailLine("剩余结算次数", "${run.handsLeft} / ${run.maxHands}")
                    ScoreDetailLine("牌库剩余张数", "${run.stock.size} 张")
                    // Deck Breakdown (suits & ranks across tableau + stock + waste)
                    val allCards = remember(run.tableau, run.stock, run.waste) {
                        run.tableau.flatten() + run.stock + run.waste
                    }
                    val suitCounts = remember(allCards) {
                        SolitaireRoguelikeEngine.Suit.entries.associateWith { s ->
                            allCards.count { it.suit == s }
                        }
                    }
                    val rankCounts = remember(allCards) {
                        (1..13).map { r ->
                            val lbl = when (r) {
                                1 -> "A"; 11 -> "J"; 12 -> "Q"; 13 -> "K"; else -> r.toString()
                            }
                            lbl to allCards.count { it.rank == r }
                        }
                    }
                    Text(
                        text = "当前牌组构成（共 ${allCards.size} 张）",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = SolitaireInkDark,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SolitaireRoguelikeEngine.Suit.entries.forEach { s ->
                            Text(
                                text = "${s.symbol} ${suitCounts[s] ?: 0}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (s.isRedDefault) Color(0xFFDC2626) else SolitaireInkDark
                            )
                        }
                    }
                    Text(
                        text = rankCounts.joinToString("  ") { "${it.first}:${it.second}" },
                        fontSize = 10.sp,
                        color = SolitaireMutedInk,
                        lineHeight = 15.sp
                    )
                    val (nextBossStage, nextBossChallenge) = remember(run.stage) {
                        SolitaireRoguelikeEngine.nextKingChallengePreview(run.stage, run.bossOrder)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEF2F2))
                            .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "下一位国王（第 $nextBossStage 关）",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF991B1B)
                            )
                            Text(
                                text = nextBossChallenge.title,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFDC2626)
                            )
                        }
                        Text(
                            text = nextBossChallenge.desc,
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp,
                            color = Color(0xFF7F1D1D).copy(alpha = 0.88f)
                        )
                    }
                    val goldCnt = allCards.count { it.totem == SolitaireRoguelikeEngine.Totem.GOLD }
                    val glassCnt = allCards.count { it.totem == SolitaireRoguelikeEngine.Totem.GLASS }
                    val echoCnt = allCards.count { it.totem == SolitaireRoguelikeEngine.Totem.ECHO }
                    val ironCnt = allCards.count { it.totem == SolitaireRoguelikeEngine.Totem.IRON }
                    val wildCnt = allCards.count { it.wild }
                    val flipCnt = allCards.count { it.colorFlipped }
                    val modTotal = goldCnt + glassCnt + echoCnt + ironCnt + wildCnt + flipCnt
                    Text(
                        text = if (modTotal > 0) {
                            "已改造牌：金$goldCnt 玻$glassCnt 回$echoCnt 铁$ironCnt 百搭$wildCnt 变色$flipCnt（本关有效）"
                        } else {
                            "提示：使用「变色/改点/图腾/百搭」改造的牌会在当前关卡持续生效。"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (modTotal > 0) Color(0xFFB45309) else SolitaireMutedInk,
                        lineHeight = 14.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0F766E).copy(alpha = 0.14f))
                                .border(1.dp, Color(0xFF0F766E).copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                                .clickable {
                                    showStageInfo = false
                                    showDeckViewer = true
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "查看完整牌库",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F766E)
                            )
                        }
                        SolitaireDialogButton(text = "知道了", onClick = { showStageInfo = false })
                    }
                }
            }
        }
    }

    if (showDeckViewer) {
        SolitaireDeckViewerDialog(
            run = run,
            onDismiss = { showDeckViewer = false }
        )
    }

    // Rules dialog
    if (showProfileDialog) {
        val slotMetas = remember(profileVersion, activeProfileSlot, meta) {
            (1..3).associateWith { slot ->
                if (slot == activeProfileSlot) {
                    meta
                } else {
                    SolitaireRoguelikeEngine.decodeMeta(
                        prefs.getString(profileMetaKey(slot), null)
                    )
                }
            }
        }
        SolitaireProfileDialog(
            activeSlot = activeProfileSlot,
            slotMetas = slotMetas,
            classicWins = classicStats.wins,
            onSwitchSlot = { switchProfileSlot(it) },
            onResetSlot = { resetProfileSlot(it) },
            onUnlockAllPerks = { unlockAllPerksForSlot(it) },
            onDismiss = { showProfileDialog = false }
        )
    }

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
                    Text("接龙奇旅 · 游戏规则与术语表", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SolitaireInkDark)
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text("【核心玩法与胜负】用有限的结算次数把牌叠成「红黑交替、点数降序」的长链冲破目标分！过关进商店买技能卡与道具，每 3 关迎战国王；次数耗尽仍未达标则本局结束并保留「皇家徽记」。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【底分与算分公式】总分 = 底分 × 倍率 × 乘区（无合法牌链时底分为 0）。\n• 单牌底分：A = 15，J/Q/K = 12，2~10 = 点数 + 2（如 7 为 9，10 为 12）。\n• 牌链奖励（每条）：2 张 +6；3~4 张 = 张数 × 7；5~7 张 = 张数 × 12；≥8 张 = 张数 × 18。\n• 高度虚线奖励：≥4 张 +20，≥6 张 +50，≥8 张 +100。\n• 图腾与技能卡：金边图腾 +10 底分、铁盾图腾 +20 底分，玻璃图腾 ×1.35 乘区，回响图腾额外复触 1 次。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【术语速查】\n• 底分：单牌与牌链基础分之和。\n• 倍率：加法叠加的倍数加成（+倍率）。\n• 乘区：独立乘法放大器（×乘区）。\n• 图腾：永久附着在单张牌上的特殊增益。\n• 付费功能槽：牌桌右下快捷花费金币执行「升一点 / 反转红黑 / 降一点」。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        if (route == SolitaireRoute.LOBBY) {
                            Text("【经典接龙模式】大厅新增独立「经典接龙」入口：标准 7 列 + 4 花色基础堆（A→K 升序），支持抽 1 / 抽 3、提示、撤销与自动收牌，并记录专属胜场与成就。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        }
                        Text("【第二行：牌库与技能卡】点牌库发牌；发完可重洗（默认免费，开启「限制重洗」后每关前 2 次免费，之后 1 金币/次）；右侧自由摆放技能卡，触发时抬升发光，上拖可出售。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【中央 6 列牌桌】支持点击选中/自动落位，也支持直接整叠拖拽移牌（空列放 K）；拖移时合法列实时高亮。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【下方道具与底栏】左侧微缩卡槽使用已购道具；右侧 3 个付费槽直接花金币「升一点/反转红黑/降一点」；底栏提供撤销、提示、菜单、信息（含牌组构成速览）与右下 ▶ 结算按钮；极速动画与音频在暂停菜单中开关。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        SolitaireDialogButton(text = "术语表", onClick = { showRules = false; showGlossary = true })
                        Spacer(modifier = Modifier.width(8.dp))
                        SolitaireDialogButton(text = "知道了", onClick = { showRules = false })
                    }
                }
            }
        }
    }

    if (showGlossary) {
        SolitaireGlossaryDialog(onDismiss = { showGlossary = false })
    }
}

// SolitaireLobbyScene, LobbyIconPill, SolitaireVolumeSlider, LobbyPrimaryButton extracted to SolitaireLobbyScene.kt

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

// =========================================================================
// 3. PURE PORTRAIT GAME TABLE SCENE (5-layer solitaire(ish) layout)
// =========================================================================
@OptIn(ExperimentalFoundationApi::class)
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
    onUseItemAtSelection: (SolitaireRoguelikeEngine.PowerItemType, SolitaireRoguelikeEngine.Selection?) -> Unit = { _, _ -> },
    onInspectPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onSellPerk: (SolitaireRoguelikeEngine.PerkId) -> Unit,
    onUndo: () -> Unit,
    onToggleFast: () -> Unit,
    onSubmit: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenRules: () -> Unit,
    bgmMuted: Boolean = false,
    onToggleMute: () -> Unit = {},
    onDirectMove: (SolitaireRoguelikeEngine.Selection, Int) -> Unit = { _, _ -> },
    scoreStepSequence: Pair<List<String>, Int>? = null,
    evalPlayback: EvalPlaybackSnapshot? = null,
    onUsePaidAction: (SolitaireRoguelikeEngine.PaidTableAction) -> Unit = {},
    cardPositions: MutableMap<Int, Offset> = mutableMapOf(),
    reduceMotion: Boolean = false,
    selectedHoldIndex: Int? = null,
    onHoldSlotTap: () -> Unit = {},
    onHoldDragToCol: (Int, Int) -> Unit = { _, _ -> },
    onPlaySfx: (SolitaireSfx, Float) -> Unit = { _, _ -> },
    onPlaybackFinished: () -> Unit = {}
) {
    val preview = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
    val hasValidMove = remember(run) { SolitaireRoguelikeEngine.hasAnyValidMove(run) }
    var activeHint by remember(run.tableau, run.waste) { mutableStateOf<SolitaireRoguelikeEngine.HintMove?>(null) }
    var hintMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(activeHint) {
        if (activeHint != null) {
            delay(2800L)
            activeHint = null
        }
    }
    LaunchedEffect(hintMessage) {
        if (hintMessage != null) {
            delay(1800L)
            hintMessage = null
        }
    }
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
    var activeDragStartRow by remember { mutableStateOf<Int?>(null) }
    var draggingCard by remember { mutableStateOf<SolitaireRoguelikeEngine.Card?>(null) }
    var hoverDropCol by remember { mutableStateOf<Int?>(null) }
    val sharedStackDragX = remember { Animatable(0f) }
    val sharedStackDragY = remember { Animatable(0f) }
    val sharedStackDragScale = remember { Animatable(1f) }
    val itemCardBoundsInRoot = remember { mutableMapOf<Int, androidx.compose.ui.geometry.Rect>() }
    val itemCardSelectionById = remember { mutableMapOf<Int, SolitaireRoguelikeEngine.Selection>() }
    var dockTopInRootY by remember { mutableStateOf(Float.MAX_VALUE) }
    var draggingItem by remember { mutableStateOf<SolitaireRoguelikeEngine.PowerItemType?>(null) }
    var draggingItemPosInRoot by remember { mutableStateOf(Offset.Zero) }
    var hoverItemTargetCardId by remember { mutableStateOf<Int?>(null) }
    var hoverReshuffleTable by remember { mutableStateOf(false) }
    var returningItem by remember { mutableStateOf<SolitaireRoguelikeEngine.PowerItemType?>(null) }
    var returningItemStart by remember { mutableStateOf(Offset.Zero) }
    var returningItemEnd by remember { mutableStateOf(Offset.Zero) }
    var returningItemTick by remember { mutableStateOf(0) }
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
    val shuffleWobbleX = remember { Animatable(0f) }
    val shuffleWobbleRot = remember { Animatable(0f) }

    // --- Track card locations & face-down cards so moves fly in and reveals 3D-flip ---
    val prevCardColMap = remember(run.stage) { mutableMapOf<Int, Int>() }
    val prevWasteIds = remember(run.stage) { mutableSetOf<Int>() }
    val prevFaceDownIds = remember(run.stage) { mutableSetOf<Int>() }
    val prevHandsLeftRef = remember(run.stage) { intArrayOf(run.handsLeft) }
    val flyingCountByCol = remember(run.stage) { mutableStateMapOf<Int, Int>() }
    val moveStartOffsetByCard = remember(run.tableau) {
        val isFullRedraw = prevHandsLeftRef[0] != run.handsLeft
        prevHandsLeftRef[0] = run.handsLeft
        val offsets = mutableMapOf<Int, Pair<Int, Int>>() // cardId -> (deltaColHint, fromWasteFlag 1/0)
        if (!isFullRedraw && !reduceMotion) {
            run.tableau.forEachIndexed { colIdx, col ->
                col.forEach { card ->
                    val oldCol = prevCardColMap[card.id]
                    when {
                        oldCol != null && oldCol != colIdx -> offsets[card.id] = (oldCol - colIdx) to 0
                        oldCol == null && card.id in prevWasteIds -> offsets[card.id] = 0 to 1
                    }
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
    LaunchedEffect(run.handsLeft, run.stage) {
        activeDragCol = null
        activeDragStartRow = null
        hoverDropCol = null
        draggingCard = null
        sharedStackDragX.snapTo(0f)
        sharedStackDragY.snapTo(0f)
        sharedStackDragScale.snapTo(1f)
        flyingCountByCol.clear()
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
    var globalDragPosInRoot by remember { mutableStateOf<Offset?>(null) }
    var quickTooltipPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var lastQuickTooltipPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var quickTooltipAnchor by remember { mutableStateOf(Offset.Zero) }
    var quickTooltipAnchorSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    val quickTipAnim = remember { Animatable(0f) }
    LaunchedEffect(quickTooltipPerk) {
        if (quickTooltipPerk != null) {
            lastQuickTooltipPerk = quickTooltipPerk
            quickTipAnim.snapTo(0f)
            quickTipAnim.animateTo(1f, solitaireTooltipEnterSpec())
        } else if (lastQuickTooltipPerk != null) {
            quickTipAnim.animateTo(0f, solitaireTooltipExitSpec())
            lastQuickTooltipPerk = null
        }
    }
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
    var sellBurstTick by remember { mutableStateOf(0) }

    // Cancelled perk drag return flight state
    var dragCardSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var returningPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var returnStart by remember { mutableStateOf(Offset.Zero) }
    var returnEnd by remember { mutableStateOf(Offset.Zero) }
    var returnStartScale by remember { mutableStateOf(1f) }
    var returnStartRot by remember { mutableStateOf(0f) }
    var returnEndRot by remember { mutableStateOf(0f) }
    var returnCardSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var returnTick by remember { mutableStateOf(0) }

    // Floating score popup progress when submitting a hand
    val scorePopupProgress = remember { Animatable(1f) }
    var activeScorePopupText by remember { mutableStateOf<String?>(null) }
    var activeEvalPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var activeEvalCardId by remember { mutableStateOf<Int?>(null) }
    var isEvalFastHeld by remember { mutableStateOf(false) }
    val isPlaybackActive = activeEvalPerk != null || activeEvalCardId != null || activeScorePopupText != null
    var playbackWasActive by remember { mutableStateOf(false) }
    LaunchedEffect(isPlaybackActive) {
        if (isPlaybackActive) {
            playbackWasActive = true
        } else if (playbackWasActive) {
            playbackWasActive = false
            onPlaybackFinished()
        }
    }
    val evalPerkBounce = remember { Animatable(1f) }
    LaunchedEffect(evalPlayback?.tick) {
        val snap = evalPlayback ?: return@LaunchedEffect
        // Step through a quick card-by-card highlight sweep (capped so big boards stay snappy)
        val cardIds = snap.cardChips.keys.take(8)
        for (cid in cardIds) {
            val beatMs = if (isEvalFastHeld) 28L else if (fastMode) 75L else 145L
            activeEvalCardId = cid
            delay((beatMs * 0.65f).toLong().coerceAtLeast(20L))
        }
        activeEvalCardId = null
        // Step through each triggered perk with bounce + angled yellow badge
        for (perk in snap.triggeredPerks.take(6)) {
            val beatMs = if (isEvalFastHeld) 32L else if (fastMode) 75L else 145L
            activeEvalPerk = perk
            evalPerkBounce.snapTo(1.24f)
            evalPerkBounce.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = if (isEvalFastHeld) 900f else 420f))
            delay(beatMs)
        }
        activeEvalPerk = null
        isEvalFastHeld = false
    }
    LaunchedEffect(lastScorePopup?.second, scoreStepSequence?.second) {
        val steps = scoreStepSequence?.first
        val pop = lastScorePopup ?: return@LaunchedEffect
        if (!steps.isNullOrEmpty() && scoreStepSequence.second == pop.second) {
            for (i in steps.indices) {
                val stepDur = if (isEvalFastHeld) 65L else if (fastMode) 140L else 260L
                activeScorePopupText = steps[i]
                scorePopupProgress.snapTo(0f)
                if (i < steps.lastIndex) {
                    delay(stepDur)
                } else {
                    scorePopupProgress.animateTo(1f, tween(if (isEvalFastHeld) 180 else if (fastMode) 420 else 780))
                }
            }
        } else {
            activeScorePopupText = pop.first
            scorePopupProgress.snapTo(0f)
            scorePopupProgress.animateTo(1f, tween(if (isEvalFastHeld) 200 else if (fastMode) 480 else 860))
        }
        activeScorePopupText = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { tableOriginInRoot = it.positionInRoot() }
            .pointerInput(isPlaybackActive) {
                if (!isPlaybackActive) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        isEvalFastHeld = event.changes.any { it.pressed }
                    }
                }
            }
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
                        text = run.kingChallenge?.let { "国王 · ${it.title}" }
                            ?: if (run.isEndless) "无尽 · 第 ${run.stage} 关" else "第 ${run.stage} 关",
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
                    .graphicsLayer {
                        translationX = shuffleWobbleX.value
                        rotationZ = shuffleWobbleRot.value
                    }
                    .scale(drawScale)
                    .clickable(
                        enabled = true,
                        interactionSource = drawInteraction,
                        indication = null
                    ) {
                        if (run.stock.isEmpty() && run.waste.isNotEmpty()) {
                            if (!reduceMotion) {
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
                                scope.launch {
                                    val stepMs = if (fastMode) 35 else 55
                                    shuffleWobbleX.animateTo(-7f, tween(stepMs))
                                    shuffleWobbleX.animateTo(7f, tween(stepMs))
                                    shuffleWobbleX.animateTo(-4f, tween(stepMs))
                                    shuffleWobbleX.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = 520f))
                                }
                                scope.launch {
                                    val stepMs = if (fastMode) 35 else 55
                                    shuffleWobbleRot.animateTo(-6f, tween(stepMs))
                                    shuffleWobbleRot.animateTo(6f, tween(stepMs))
                                    shuffleWobbleRot.animateTo(-3f, tween(stepMs))
                                    shuffleWobbleRot.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = 520f))
                                }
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
                if (run.limitReshuffles) {
                    val freeLeft = (2 - run.reshufflesUsedThisStage).coerceAtLeast(0)
                    val badgeBg = when {
                        freeLeft > 0 -> Color(0xFF0F172A).copy(alpha = 0.90f)
                        run.coins >= 1 -> Color(0xFFF59E0B)
                        else -> Color(0xFFDC2626)
                    }
                    val badgeText = if (freeLeft > 0) "免$freeLeft" else "1金"
                    val badgeFg = if (freeLeft > 0) SolitaireGlowYellow else Color(0xFF1F2422)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-2).dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeBg)
                            .border(0.9.dp, Color.White.copy(alpha = 0.40f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (freeLeft == 0 && run.coins < 1) Color.White else badgeFg
                        )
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
                    val wasteDragAnimX = remember(wasteTop.id) { Animatable(0f) }
                    val wasteDragAnimY = remember(wasteTop.id) { Animatable(0f) }
                    val wasteDragScale = remember(wasteTop.id) { Animatable(1f) }
                    var isDraggingWaste by remember(wasteTop.id) { mutableStateOf(false) }
                    val isWasteItemTarget = hoverItemTargetCardId == wasteTop.id
                    SolitairePlayingCardFace(
                        card = wasteTop,
                        isSelected = wasteSelected || isWasteItemTarget,
                        isChainHighlight = isWasteItemTarget || hoverReshuffleTable,
                        eyeTargetInRoot = globalDragPosInRoot,
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { coords ->
                                itemCardBoundsInRoot[wasteTop.id] = coords.boundsInRoot()
                                itemCardSelectionById[wasteTop.id] = SolitaireRoguelikeEngine.Selection(
                                    fromWaste = true,
                                    colIndex = -1,
                                    startRow = 0
                                )
                            }
                            .zIndex(if (isDraggingWaste) 30f else 1f)
                            .graphicsLayer {
                                translationX = wasteSlideX.value + wasteDragAnimX.value
                                translationY = wasteCastY.value + wasteDragAnimY.value
                                rotationY = wasteFlipY.value
                                rotationZ = if (isDraggingWaste) (wasteDragAnimX.value * 0.04f).coerceIn(-12f, 12f) else 0f
                                val s = if (isDraggingWaste) wasteDragScale.value else wastePopAnim.value
                                scaleX = s
                                scaleY = s
                                cameraDistance = 12f * density.density
                            }
                            .pointerInput(wasteTop.id, tableauLeftPx, tableauWidthPx, wasteLeftPx, wasteWidthPx, run.tableau, run.perks, run.lockedColumnIndex) {
                                detectDragGestures(
                                    onDragStart = {
                                        isDraggingWaste = true
                                        isAnyWasteDragging = true
                                        draggingCard = wasteTop
                                        scope.launch {
                                            wasteDragScale.animateTo(1.08f, spring(dampingRatio = 0.65f, stiffness = 700f))
                                        }
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val nextX = wasteDragAnimX.value + dragAmount.x
                                        val nextY = wasteDragAnimY.value + dragAmount.y
                                        globalDragPosInRoot = Offset(wasteLeftPx + wasteWidthPx * 0.5f + nextX, tableOriginInRoot.y + 180f + nextY)
                                        scope.launch {
                                            wasteDragAnimX.snapTo(nextX)
                                            wasteDragAnimY.snapTo(nextY)
                                        }
                                        hoverDropCol = if (nextY > 24f && tableauWidthPx > 0f) {
                                            val cx = wasteLeftPx + wasteWidthPx / 2f + nextX
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else {
                                            null
                                        }
                                    },
                                    onDragEnd = {
                                        globalDragPosInRoot = null
                                        val dx = wasteDragAnimX.value
                                        val dy = wasteDragAnimY.value
                                        val targetCol = if (dy > 28f && tableauWidthPx > 0f) {
                                            val cx = wasteLeftPx + wasteWidthPx / 2f + dx
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else {
                                            null
                                        }
                                        val canMove = targetCol != null &&
                                            targetCol != run.lockedColumnIndex &&
                                            SolitaireRoguelikeEngine.canStackOn(wasteTop, run.tableau[targetCol].lastOrNull(), run.perks)
                                        hoverDropCol = null
                                        draggingCard = null
                                        if (canMove) {
                                            isDraggingWaste = false
                                            isAnyWasteDragging = false
                                            scope.launch {
                                                wasteDragAnimX.snapTo(0f)
                                                wasteDragAnimY.snapTo(0f)
                                                wasteDragScale.snapTo(1f)
                                            }
                                            onDirectMove(SolitaireRoguelikeEngine.Selection(fromWaste = true), targetCol)
                                        } else {
                                            scope.launch {
                                                val stiff = if (fastMode) 900f else 520f
                                                val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                                val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                                launch { wasteDragAnimX.animateTo(0f, posSpec) }
                                                launch { wasteDragScale.animateTo(1f, scaleSpec) }
                                                wasteDragAnimY.animateTo(0f, posSpec)
                                                isDraggingWaste = false
                                                isAnyWasteDragging = false
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        hoverDropCol = null
                                        draggingCard = null
                                        scope.launch {
                                            val stiff = if (fastMode) 900f else 520f
                                            val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                            val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                            launch { wasteDragAnimX.animateTo(0f, posSpec) }
                                            launch { wasteDragScale.animateTo(1f, scaleSpec) }
                                            wasteDragAnimY.animateTo(0f, posSpec)
                                            isDraggingWaste = false
                                            isAnyWasteDragging = false
                                        }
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

            // Active Perks Fan (Balatro-style open cards resting directly on felt — no inner slot boxes!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .zIndex(8f),
                contentAlignment = Alignment.BottomStart
            ) {
                if (run.perks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "技能卡槽 (0/${run.maxPerkSlots})",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.55f)
                        )
                    }
                } else {
                    val totalPerks = run.perks.size
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 4.dp, end = 4.dp, bottom = 3.dp, top = 0.dp)
                    ) {
                        val cardWidth = 44.dp
                        val stepDp = if (totalPerks <= 1) 0.dp else {
                            ((maxWidth - cardWidth) / (totalPerks - 1)).coerceIn(16.dp, cardWidth + 4.dp)
                        }
                        run.perks.forEachIndexed { idx, perk ->
                            val isTriggered = perk in preview.triggeredPerks
                            val isEvalActive = activeEvalPerk == perk
                            val isBeingDragged = draggedPerk == perk
                            val isSlotHidden = isBeingDragged || returningPerk == perk
                            var cardOriginInTable by remember(perk) { mutableStateOf(Offset.Zero) }
                            var cardSizeInTable by remember(perk) { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
                            val refund = (perk.cost / 2).coerceAtLeast(2)
                            val fanCenter = (totalPerks - 1) / 2f
                            val fanTilt = ((idx - fanCenter) * 1.4f).coerceIn(-4.5f, 4.5f)
                            val perkInteraction = remember(perk) { MutableInteractionSource() }
                            val isPerkPressed by perkInteraction.collectIsPressedAsState()
                            val perkPressScale by animateFloatAsState(
                                targetValue = if (isPerkPressed) 0.94f else 1f,
                                animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
                                label = "perk_press_scale"
                            )
                            val liftDp by androidx.compose.animation.core.animateDpAsState(
                                targetValue = if (isTriggered || isEvalActive) (-10).dp else 0.dp,
                                animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                                label = "perk_slot_lift"
                            )
                            val topPadPx = with(density) { 11.dp.toPx() }
                            val liftPx = with(density) { liftDp.toPx() }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = stepDp * idx)
                                    .width(cardWidth)
                                    .fillMaxHeight()
                                    .padding(top = 11.dp)
                                    .zIndex(if (isEvalActive) 12f else if (isTriggered) 6f else idx.toFloat() * 0.1f)
                                    .onGloballyPositioned { coords ->
                                        val p = coords.positionInRoot() - tableOriginInRoot
                                        cardOriginInTable = Offset(p.x, p.y + topPadPx + liftPx)
                                        val hPx = (coords.size.height - topPadPx.roundToInt()).coerceAtLeast(1)
                                        cardSizeInTable = androidx.compose.ui.unit.IntSize(coords.size.width, hPx)
                                    }
                                    .pointerInput(perk, run.perks.size) {
                                        detectDragGestures(
                                            onDragStart = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                dragCardStartInTable = cardOriginInTable
                                                dragCardSize = cardSizeInTable
                                                dragDelta = Offset.Zero
                                                rawDragTilt = 0f
                                                draggedPerk = perk
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragDelta += dragAmount
                                                globalDragPosInRoot = tableOriginInRoot + dragCardStartInTable + dragDelta
                                                rawDragTilt = (dragAmount.x * 1.15f).coerceIn(-16f, 16f)
                                            },
                                            onDragEnd = {
                                                val p = draggedPerk
                                                val originPos = dragCardStartInTable
                                                val releaseTopLeft = originPos + dragDelta
                                                val shouldSell = p != null && dragDelta.y < -sellThresholdPx
                                                globalDragPosInRoot = null
                                                draggedPerk = null
                                                rawDragTilt = 0f
                                                dragDelta = Offset.Zero
                                                if (p != null) {
                                                    if (shouldSell) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        sellBurst = SolitaireSellBurstData(p, releaseTopLeft, refund)
                                                        sellBurstTick++
                                                        onSellPerk(p)
                                                    } else if ((releaseTopLeft - originPos).getDistance() > 6f) {
                                                        returnStart = releaseTopLeft
                                                        returnEnd = originPos
                                                        returnStartScale = smoothDragScale
                                                        returnStartRot = smoothDragTilt
                                                        returnEndRot = if (isTriggered) 0f else fanTilt
                                                        returnCardSize = dragCardSize
                                                        returningPerk = p
                                                        returnTick++
                                                    }
                                                }
                                            },
                                            onDragCancel = {
                                                globalDragPosInRoot = null
                                                draggedPerk = null
                                                rawDragTilt = 0f
                                                dragDelta = Offset.Zero
                                            }
                                        )
                                    }
                                    .combinedClickable(
                                        enabled = !isSlotHidden,
                                        interactionSource = perkInteraction,
                                        indication = null,
                                        onClick = {
                                            quickTooltipPerk = null
                                            onInspectPerk(perk)
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            quickTooltipAnchor = cardOriginInTable
                                            quickTooltipAnchorSize = cardSizeInTable
                                            quickTooltipPerk = perk
                                        }
                                    )
                            ) {
                                if (!isSlotHidden) {
                                    val perkBadgeLabel = when {
                                        perk.category == "乘区" -> Regex("×\\s*\\d+(?:\\.\\d+)?").find(perk.desc)?.value ?: "×1.2"
                                        perk.category == "倍率" -> Regex("\\+\\d+(?:\\.\\d+)?").find(perk.desc)?.value?.let { "$it 倍" } ?: "+倍"
                                        perk.category == "经济" -> "+$"
                                        perk.category == "成长" -> "+0.1x"
                                        else -> Regex("\\+\\d+").find(perk.desc)?.value ?: "+分"
                                    }
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        SolitairePerkArtCard(
                                            perk = perk,
                                            unlocked = true,
                                            isTriggered = isTriggered || isEvalActive,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .offset(y = if (isEvalActive) liftDp - 6.dp else liftDp)
                                                .graphicsLayer {
                                                    val s = perkPressScale * when {
                                                        isEvalActive -> evalPerkBounce.value * 1.12f
                                                        isTriggered -> perkPulseScale.value
                                                        else -> 1f
                                                    }
                                                    scaleX = s
                                                    scaleY = s
                                                    rotationZ = when {
                                                        isEvalActive -> -7f
                                                        isTriggered -> 0f
                                                        else -> fanTilt
                                                    }
                                                }
                                        )
                                        if (isEvalActive) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .offset(y = (-22).dp)
                                                    .graphicsLayer { rotationZ = 6f }
                                                    .shadow(6.dp, RoundedCornerShape(7.dp))
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .background(SolitaireGlowYellow)
                                                    .border(1.dp, Color(0xFF1F2422), RoundedCornerShape(7.dp))
                                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = perkBadgeLabel,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color(0xFF1F2422),
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Interactive 48.dp HOLD slot (1 slot base, expandable via maxHoldSlots)
            val holdSlotShape = RoundedCornerShape(10.dp)
            val holdTop = run.holdCards.firstOrNull()
            val canStashSelected = selection != null && SolitaireRoguelikeEngine.canMoveToHold(run, selection)
            val isHoldSelected = selectedHoldIndex == 0 && holdTop != null
            var holdLeftPx by remember { mutableStateOf(0f) }
            var holdWidthPx by remember { mutableStateOf(0f) }
            val holdDragX = remember(holdTop?.id) { Animatable(0f) }
            val holdDragY = remember(holdTop?.id) { Animatable(0f) }
            var isDraggingHold by remember(holdTop?.id) { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .padding(top = 8.dp)
                    .zIndex(if (isDraggingHold) 35f else if (isHoldSelected) 18f else 9f)
                    .onGloballyPositioned { coords ->
                        holdLeftPx = coords.positionInRoot().x
                        holdWidthPx = coords.size.width.toFloat()
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onHoldSlotTap
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Keep slot clipping/border on a background layer so lifted/selected cards are never clipped
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(holdSlotShape)
                        .background(
                            when {
                                canStashSelected -> SolitaireGlowYellow.copy(alpha = 0.22f)
                                isHoldSelected -> SolitaireGlowYellow.copy(alpha = 0.28f)
                                else -> Color.Black.copy(alpha = 0.16f)
                            }
                        )
                        .border(
                            width = if (canStashSelected || isHoldSelected) 1.6.dp else 1.dp,
                            color = when {
                                canStashSelected || isHoldSelected -> SolitaireGlowYellow
                                else -> Color.White.copy(alpha = 0.28f)
                            },
                            shape = holdSlotShape
                        )
                )
                if (holdTop != null) {
                    SolitairePlayingCardFace(
                        card = holdTop,
                        isSelected = isHoldSelected,
                        backColor = cardBackColor,
                        eyeTargetInRoot = globalDragPosInRoot,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationX = holdDragX.value
                                translationY = holdDragY.value
                                rotationZ = if (isDraggingHold) (holdDragX.value * 0.04f).coerceIn(-12f, 12f) else 0f
                                val s = if (isDraggingHold) 1.08f else 1f
                                scaleX = s
                                scaleY = s
                            }
                            .pointerInput(holdTop.id, tableauLeftPx, tableauWidthPx, holdLeftPx, holdWidthPx, run.tableau, run.perks, run.lockedColumnIndex) {
                                detectDragGestures(
                                    onDragStart = {
                                        isDraggingHold = true
                                        draggingCard = holdTop
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val nx = holdDragX.value + dragAmount.x
                                        val ny = holdDragY.value + dragAmount.y
                                        globalDragPosInRoot = Offset(holdLeftPx + holdWidthPx * 0.5f + nx, tableOriginInRoot.y + 180f + ny)
                                        scope.launch {
                                            holdDragX.snapTo(nx)
                                            holdDragY.snapTo(ny)
                                        }
                                        hoverDropCol = if (ny > 24f && tableauWidthPx > 0f) {
                                            val cx = holdLeftPx + holdWidthPx / 2f + nx
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else null
                                    },
                                    onDragEnd = {
                                        globalDragPosInRoot = null
                                        val dx = holdDragX.value
                                        val dy = holdDragY.value
                                        val targetCol = if (dy > 28f && tableauWidthPx > 0f) {
                                            val cx = holdLeftPx + holdWidthPx / 2f + dx
                                            (((cx - tableauLeftPx) / tableauWidthPx) * 6f).toInt().coerceIn(0, 5)
                                        } else null
                                        isDraggingHold = false
                                        hoverDropCol = null
                                        draggingCard = null
                                        scope.launch {
                                            holdDragX.snapTo(0f)
                                            holdDragY.snapTo(0f)
                                        }
                                        if (targetCol != null) {
                                            onHoldDragToCol(0, targetCol)
                                        }
                                    },
                                    onDragCancel = {
                                        globalDragPosInRoot = null
                                        isDraggingHold = false
                                        hoverDropCol = null
                                        draggingCard = null
                                        scope.launch {
                                            holdDragX.snapTo(0f)
                                            holdDragY.snapTo(0f)
                                        }
                                    }
                                )
                            }
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "HOLD",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (canStashSelected) SolitaireGlowYellow else Color.White.copy(alpha = 0.54f),
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = if (canStashSelected) "点按放入" else "${run.holdCards.size}/${run.maxHoldSlots}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canStashSelected) SolitaireGlowYellow else Color.White.copy(alpha = 0.36f)
                        )
                    }
                }
            }
        }

        // --- Layer 3: Main 6-Column Tableau with Live Height Bonus Dashed Lines ---
        val heightTiers = listOf(
            Triple(0.42f, 4, "+20"),
            Triple(0.62f, 6, "+50"),
            Triple(0.80f, 8, "+100")
        )
        var prevMaxChainLen by remember(run.stage) { mutableStateOf(preview.maxChainLength) }
        var burstTierInfo by remember { mutableStateOf<Pair<Int, String>?>(null) }
        val tierBurstProgress = remember { Animatable(1f) }
        LaunchedEffect(preview.maxChainLength, reduceMotion) {
            val cur = preview.maxChainLength
            val crossed = heightTiers.lastOrNull { (_, minLen, _) ->
                prevMaxChainLen < minLen && cur >= minLen
            }
            prevMaxChainLen = cur
            if (crossed != null && !reduceMotion) {
                burstTierInfo = crossed.second to crossed.third
                tierBurstProgress.snapTo(0f)
                tierBurstProgress.animateTo(1f, tween(durationMillis = if (fastMode) 560 else 860))
                burstTierInfo = null
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .zIndex(if (activeDragCol != null || flyingCountByCol.values.any { it > 0 }) 25f else 2f)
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
            // Crossing particle burst & floating "+20 / +50 / +100 底分!" pill when stack clears a height line
            val activeBurst = burstTierInfo
            val bp = tierBurstProgress.value
            if (activeBurst != null && bp < 0.99f) {
                val tierTriple = heightTiers.firstOrNull { it.second == activeBurst.first }
                if (tierTriple != null) {
                    HeightTierBurstOverlay(
                        bFrac = tierTriple.first,
                        bonusText = activeBurst.second,
                        bp = bp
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
                    val activeDropSource = draggingCard ?: selectedCard
                    val isSourceCol = if (draggingCard != null) activeDragCol == c else (selection?.fromWaste == false && selection.colIndex == c)
                    val canDropHere = !isLockedCol && activeDropSource != null &&
                        !isSourceCol &&
                        SolitaireRoguelikeEngine.canStackOn(activeDropSource, col.lastOrNull(), run.perks)
                    val isHoveredValid = canDropHere && hoverDropCol == c
                    val isHintTarget = activeHint?.targetCol == c
                    val isHintSourceCol = activeHint?.selection?.fromWaste == false && activeHint?.selection?.colIndex == c
                    val colChainLenForBorder = col.count { it.id in scoringCardIds }
                    val crossedHeightTier = colChainLenForBorder >= 4
                    val colGlow by animateColorAsState(
                        targetValue = when {
                            isLockedCol -> Color(0xFFF87171)
                            isHintTarget -> Color(0xFF34D399)
                            isHintSourceCol -> Color(0xFF60A5FA)
                            isHoveredValid -> Color(0xFFFFF066)
                            canDropHere -> SolitaireGlowYellow.copy(alpha = 0.82f)
                            crossedHeightTier -> SolitaireGlowYellow.copy(alpha = 0.90f)
                            else -> Color.Transparent
                        },
                        animationSpec = tween(120),
                        label = "col_glow"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .zIndex(
                                when {
                                    activeDragCol == c -> 40f
                                    (flyingCountByCol[c] ?: 0) > 0 -> 30f
                                    else -> 0f
                                }
                            )
                            .background(
                                color = when {
                                    isLockedCol -> Color(0xFFEF4444).copy(alpha = 0.16f)
                                    isHintTarget -> Color(0xFF34D399).copy(alpha = 0.24f)
                                    isHintSourceCol -> Color(0xFF60A5FA).copy(alpha = 0.18f)
                                    isHoveredValid -> SolitaireGlowYellow.copy(alpha = 0.28f)
                                    canDropHere -> SolitaireGlowYellow.copy(alpha = 0.14f)
                                    else -> Color.Black.copy(alpha = 0.10f)
                                },
                                shape = RoundedCornerShape(9.dp)
                            )
                            .border(
                                width = when {
                                    isHintTarget || isHintSourceCol || isHoveredValid -> 2.2.dp
                                    canDropHere || isLockedCol || crossedHeightTier -> 1.6.dp
                                    else -> 0.dp
                                },
                                color = colGlow,
                                shape = RoundedCornerShape(9.dp)
                            )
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
                                val stepDp = if (col.size <= 1) 0.dp else {
                                    val fitStep = maxOffset / (col.size - 1)
                                    when {
                                        fitStep >= idealStep -> idealStep
                                        fitStep >= 22.dp -> fitStep
                                        else -> fitStep.coerceAtLeast(12.dp)
                                    }
                                }
                                col.forEachIndexed { r, card ->
                                    key(card.id) {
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
                                    val isFlying = remember(card.id, c) { mutableStateOf(false) }

                                    LaunchedEffect(card.id, c, reduceMotion) {
                                        if (moveHint != null && !reduceMotion) {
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
                                            flyingCountByCol[c] = (flyingCountByCol[c] ?: 0) + 1
                                            try {
                                                flyX.snapTo(startXPx)
                                                flyY.snapTo(startYPx)
                                                flyRot.snapTo(startRot)
                                                flyScale.snapTo(if (fromWaste == 1) 0.88f else 1.07f)
                                                kotlinx.coroutines.coroutineScope {
                                                    launch { flyX.animateTo(0f, spring(dampingRatio = 0.74f, stiffness = stiff)) }
                                                    launch { flyY.animateTo(0f, spring(dampingRatio = 0.74f, stiffness = stiff)) }
                                                    launch { flyRot.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = stiff)) }
                                                    flyScale.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = stiff))
                                                }
                                            } finally {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                                                    flyX.snapTo(0f)
                                                    flyY.snapTo(0f)
                                                    flyRot.snapTo(0f)
                                                    flyScale.snapTo(1f)
                                                    isFlying.value = false
                                                    val left = (flyingCountByCol[c] ?: 1) - 1
                                                    if (left <= 0) flyingCountByCol.remove(c) else flyingCountByCol[c] = left
                                                }
                                            }
                                        } else {
                                            flyX.snapTo(0f)
                                            flyY.snapTo(0f)
                                            flyRot.snapTo(0f)
                                            flyScale.snapTo(1f)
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

                                    // P1: Item cast / totem morph feedback (in-place elastic bounce + brief flash)
                                    LaunchedEffect(lastItemCast?.third) {
                                        val cast = lastItemCast ?: return@LaunchedEffect
                                        if (cast.second == card.id) {
                                            val stiff = if (fastMode) 820f else 420f
                                            launch {
                                                flyScale.snapTo(1.26f)
                                                flyScale.animateTo(1f, spring(dampingRatio = 0.46f, stiffness = stiff))
                                            }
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
                                                else -> Unit
                                            }
                                        }
                                    }

                                    val canDragCard = !isLockedCol &&
                                        SolitaireRoguelikeEngine.isMovableStack(col, r, run.perks)
                                    val dragStartRow = activeDragStartRow
                                    val isInDraggedStack = activeDragCol == c && dragStartRow != null && r >= dragStartRow
                                    val isFreshlyTransformed = lastItemCast?.second == card.id && flyScale.value > 1.015f

                                    SolitairePlayingCardFace(
                                        card = card,
                                        isSelected = isSelected || isFreshlyTransformed || hoverItemTargetCardId == card.id,
                                        isChainHighlight = isScoring || isFreshlyTransformed || hoverItemTargetCardId == card.id,
                                        backColor = cardBackColor,
                                        eyeTargetInRoot = globalDragPosInRoot,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(cardH)
                                            .offset(y = stepDp * r)
                                            .onGloballyPositioned { coords ->
                                                val p = coords.positionInRoot() - tableOriginInRoot
                                                cardPositions[card.id] = Offset(
                                                    p.x + coords.size.width / 2f,
                                                    p.y + coords.size.height / 2f
                                                )
                                                if (card.faceUp) {
                                                    itemCardBoundsInRoot[card.id] = coords.boundsInRoot()
                                                    itemCardSelectionById[card.id] = SolitaireRoguelikeEngine.Selection(
                                                        fromWaste = false,
                                                        colIndex = c,
                                                        startRow = r
                                                    )
                                                } else {
                                                    itemCardBoundsInRoot.remove(card.id)
                                                    itemCardSelectionById.remove(card.id)
                                                }
                                            }
                                            .zIndex(if (isInDraggedStack) 30f + r else if (isFlying.value) 14f else r.toFloat())
                                            .graphicsLayer {
                                                val dx = if (isInDraggedStack) sharedStackDragX.value else 0f
                                                val dy = if (isInDraggedStack) sharedStackDragY.value else 0f
                                                translationX = flyX.value + dx
                                                translationY = flyY.value + dy
                                                rotationZ = flyRot.value + if (isInDraggedStack) (dx * 0.035f).coerceIn(-10f, 10f) else 0f
                                                rotationY = flipY.value
                                                val s = if (isInDraggedStack) sharedStackDragScale.value else flyScale.value
                                                scaleX = s
                                                scaleY = s
                                                cameraDistance = 12f * density.density
                                            }
                                            .then(
                                                if (canDragCard) {
                                                    Modifier.pointerInput(card.id, c, r, colPitchPx, run.tableau, run.perks, run.lockedColumnIndex) {
                                                        detectDragGestures(
                                                            onDragStart = {
                                                                activeDragCol = c
                                                                activeDragStartRow = r
                                                                draggingCard = card
                                                                scope.launch {
                                                                    sharedStackDragX.snapTo(0f)
                                                                    sharedStackDragY.snapTo(0f)
                                                                    sharedStackDragScale.animateTo(1.05f, spring(dampingRatio = 0.65f, stiffness = 700f))
                                                                }
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                val nextX = sharedStackDragX.value + dragAmount.x
                                                                val nextY = sharedStackDragY.value + dragAmount.y
                                                                cardPositions[card.id]?.let { cp ->
                                                                    globalDragPosInRoot = tableOriginInRoot + cp + Offset(nextX, nextY)
                                                                }
                                                                scope.launch {
                                                                    sharedStackDragX.snapTo(nextX)
                                                                    sharedStackDragY.snapTo(nextY)
                                                                }
                                                                if (colPitchPx > 0f) {
                                                                    val target = (c + (nextX / colPitchPx).roundToInt()).coerceIn(0, 5)
                                                                    hoverDropCol = if (target != c) target else null
                                                                }
                                                            },
                                                            onDragEnd = {
                                                                globalDragPosInRoot = null
                                                                val dx = sharedStackDragX.value
                                                                val targetCol = if (colPitchPx > 0f) {
                                                                    (c + (dx / colPitchPx).roundToInt()).coerceIn(0, 5)
                                                                } else c
                                                                val canMove = targetCol != c &&
                                                                    targetCol != run.lockedColumnIndex &&
                                                                    SolitaireRoguelikeEngine.canStackOn(card, run.tableau[targetCol].lastOrNull(), run.perks, run.kingChallenge)
                                                                hoverDropCol = null
                                                                draggingCard = null
                                                                if (canMove) {
                                                                    activeDragCol = null
                                                                    activeDragStartRow = null
                                                                    scope.launch {
                                                                        sharedStackDragX.snapTo(0f)
                                                                        sharedStackDragY.snapTo(0f)
                                                                        sharedStackDragScale.snapTo(1f)
                                                                    }
                                                                    onDirectMove(
                                                                        SolitaireRoguelikeEngine.Selection(
                                                                            fromWaste = false,
                                                                            colIndex = c,
                                                                            startRow = r
                                                                        ),
                                                                        targetCol
                                                                    )
                                                                } else {
                                                                    scope.launch {
                                                                        val stiff = if (fastMode) 900f else 520f
                                                                        val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                                                        val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                                                        launch { sharedStackDragX.animateTo(0f, posSpec) }
                                                                        launch { sharedStackDragScale.animateTo(1f, scaleSpec) }
                                                                        sharedStackDragY.animateTo(0f, posSpec)
                                                                        if (activeDragCol == c && activeDragStartRow == r) {
                                                                            activeDragCol = null
                                                                            activeDragStartRow = null
                                                                        }
                                                                    }
                                                                }
                                                            },
                                                            onDragCancel = {
                                                                globalDragPosInRoot = null
                                                                hoverDropCol = null
                                                                draggingCard = null
                                                                scope.launch {
                                                                    val stiff = if (fastMode) 900f else 520f
                                                                    val posSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.5f)
                                                                    val scaleSpec = spring<Float>(dampingRatio = 0.76f, stiffness = stiff, visibilityThreshold = 0.004f)
                                                                    launch { sharedStackDragX.animateTo(0f, posSpec) }
                                                                    launch { sharedStackDragScale.animateTo(1f, scaleSpec) }
                                                                    sharedStackDragY.animateTo(0f, posSpec)
                                                                    if (activeDragCol == c && activeDragStartRow == r) {
                                                                        activeDragCol = null
                                                                        activeDragStartRow = null
                                                                    }
                                                                }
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

        // --- Deadlock / Hint Message Pill ---
        val statusPillText = hintMessage ?: if (!hasValidMove && !canSubmit) "当前已无合法移动，可使用道具或弃牌重整" else null
        statusPillText?.let { pill ->
            val isHintPill = hintMessage != null
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pill,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isHintPill) Color(0xFF6EE7B7) else SolitaireGlowYellow,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF1F2422).copy(alpha = 0.88f))
                        .border(
                            0.9.dp,
                            if (isHintPill) Color(0xFF34D399).copy(alpha = 0.72f) else SolitaireGlowYellow.copy(alpha = 0.65f),
                            CircleShape
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // --- Layer 4: solitaire(ish) style white consumable cards (left) + 3 white stacked Switcher decks (right) ---
        val activeItems = run.items.filter { it.value > 0 }
        // (title, desc, alignEnd) — uses shared SolitaireAnchoredTooltipMotion
        var previewTooltip by remember { mutableStateOf<Triple<String, String, Boolean>?>(null) }
        var lastPreviewTooltip by remember { mutableStateOf<Triple<String, String, Boolean>?>(null) }
        val previewTipAnim = remember { Animatable(0f) }
        LaunchedEffect(previewTooltip) {
            if (previewTooltip != null) {
                lastPreviewTooltip = previewTooltip
                previewTipAnim.snapTo(0f)
                launch { previewTipAnim.animateTo(1f, solitaireTooltipEnterSpec()) }
                delay(2400L)
                previewTooltip = null
            } else if (lastPreviewTooltip != null) {
                previewTipAnim.animateTo(0f, solitaireTooltipExitSpec())
                lastPreviewTooltip = null
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .onGloballyPositioned { coords ->
                    dockTopInRootY = coords.positionInRoot().y
                }
        ) {
            lastPreviewTooltip?.let { (tipTitle, tipDesc, alignEnd) ->
                Popup(
                    alignment = if (alignEnd) Alignment.BottomEnd else Alignment.BottomStart,
                    offset = IntOffset(0, with(density) { (-78).dp.roundToPx() }),
                    onDismissRequest = { previewTooltip = null }
                ) {
                    SolitaireAnchoredTooltipMotion(
                        visible = previewTooltip != null,
                        progress = previewTipAnim.value,
                        pivotFractionX = if (alignEnd) 0.85f else 0.15f,
                        belowAnchor = false
                    ) {
                        Column(
                            modifier = Modifier
                                .shadow(6.dp, RoundedCornerShape(10.dp))
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1F2422))
                                .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                .clickable { previewTooltip = null }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tipTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SolitaireGlowYellow
                            )
                            Text(
                                text = tipDesc,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Left: Held consumable mini-cards (fanned white cards with bold icon & diagonal accent)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(if (activeItems.size > 4) (-6).dp else 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (activeItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(width = 38.dp, height = 50.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color.Black.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "道具",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.45f)
                        )
                    }
                } else {
                    activeItems.forEach { (item, count) ->
                        ConsumableItemMiniCard(
                            item = item,
                            count = count,
                            isBeingDragged = draggingItem == item,
                            onTap = {
                                previewTooltip = null
                                onUseItem(item)
                            },
                            onLongPress = {
                                previewTooltip = Triple(item.title, item.desc, false)
                            },
                            onDragStart = { startCenter ->
                                previewTooltip = null
                                draggingItem = item
                                draggingItemPosInRoot = startCenter
                                hoverItemTargetCardId = null
                                hoverReshuffleTable = false
                            },
                            onDragMove = { curCenter ->
                                draggingItemPosInRoot = curCenter
                                if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                    hoverItemTargetCardId = null
                                    hoverReshuffleTable = curCenter.y < dockTopInRootY - 12f
                                } else {
                                    hoverReshuffleTable = false
                                    // Prefer top-most face-up tableau card (highest startRow), then waste top
                                    val hitId = itemCardSelectionById.entries
                                        .filter { (cid, sel) ->
                                            val bounds = itemCardBoundsInRoot[cid] ?: return@filter false
                                            bounds.contains(curCenter) &&
                                                (sel.fromWaste || (sel.colIndex in run.tableau.indices &&
                                                    sel.startRow in run.tableau[sel.colIndex].indices &&
                                                    run.tableau[sel.colIndex][sel.startRow].faceUp))
                                        }
                                        .maxByOrNull { (_, sel) -> if (sel.fromWaste) 100 else sel.startRow }
                                        ?.key
                                    hoverItemTargetCardId = hitId
                                }
                            },
                            onDragFinish = { startCenter, endCenter ->
                                val isGlobal = item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE
                                val targetId = hoverItemTargetCardId
                                val shouldReshuffle = isGlobal && hoverReshuffleTable
                                val targetSel = targetId?.let { itemCardSelectionById[it] }
                                draggingItem = null
                                hoverItemTargetCardId = null
                                hoverReshuffleTable = false
                                if (shouldReshuffle) {
                                    onUseItemAtSelection(item, null)
                                } else if (!isGlobal && targetSel != null) {
                                    onUseItemAtSelection(item, targetSel)
                                } else {
                                    returningItem = item
                                    returningItemStart = endCenter
                                    returningItemEnd = startCenter
                                    returningItemTick++
                                }
                            },
                            onDragCancel = { startCenter, endCenter ->
                                draggingItem = null
                                hoverItemTargetCardId = null
                                hoverReshuffleTable = false
                                returningItem = item
                                returningItemStart = endCenter
                                returningItemEnd = startCenter
                                returningItemTick++
                            }
                        )
                    }
                }
            }

            // Right: 3 exact solitaire(ish) white stacked Switcher decks (▲▲, /, ▼▼) with price pill below
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                SolitaireRoguelikeEngine.PaidTableAction.entries.forEach { action ->
                    val canAfford = run.coins >= action.cost
                    val cardAlpha = if (canAfford) 1f else 0.52f
                    val topBounceY = remember(action) { Animatable(0f) }
                    val topScale = remember(action) { Animatable(1f) }
                    val switchDesc = when (action) {
                        SolitaireRoguelikeEngine.PaidTableAction.RANK_UP -> "花 ${action.cost} 金币，将选中牌点数 +1（K→A）"
                        SolitaireRoguelikeEngine.PaidTableAction.COLOR_FLIP -> "花 ${action.cost} 金币，翻转选中牌红/黑属性"
                        SolitaireRoguelikeEngine.PaidTableAction.RANK_DOWN -> "花 ${action.cost} 金币，将选中牌点数 -1（A→K）"
                    }
                    @OptIn(ExperimentalFoundationApi::class)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .combinedClickable(
                                onClick = {
                                    previewTooltip = null
                                    if (!reduceMotion) {
                                        scope.launch {
                                            topBounceY.snapTo(-16f)
                                            topBounceY.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = if (fastMode) 820f else 420f))
                                        }
                                        scope.launch {
                                            topScale.snapTo(1.14f)
                                            topScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = if (fastMode) 820f else 420f))
                                        }
                                    }
                                    onUsePaidAction(action)
                                },
                                onLongClick = {
                                    previewTooltip = Triple(action.title, switchDesc, true)
                                }
                            )
                    ) {
                        // White stacked card deck silhouette
                        Box(
                            modifier = Modifier
                                .size(width = 38.dp, height = 50.dp)
                                .graphicsLayer { alpha = cardAlpha }
                        ) {
                            // Bottom stacked layer 2
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .align(Alignment.BottomCenter)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFD5D2CE))
                                    .border(0.6.dp, Color.Black.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                            )
                            // Middle stacked layer 1
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .align(Alignment.BottomCenter)
                                    .offset(y = (-3).dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFEAE8E4))
                                    .border(0.6.dp, Color.Black.copy(alpha = 0.10f), RoundedCornerShape(6.dp))
                            )
                            // Top white crisp Switcher face (bounces up briefly when tapped)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .align(Alignment.TopCenter)
                                    .graphicsLayer {
                                        translationY = topBounceY.value
                                        scaleX = topScale.value
                                        scaleY = topScale.value
                                    }
                                    .shadow(2.dp, RoundedCornerShape(6.dp))
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                                    .border(0.7.dp, Color.Black.copy(alpha = 0.08f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Canvas(modifier = Modifier.size(22.dp, 28.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val red = Color(0xFFEF3455)
                                    val ink = Color(0xFF1F2422)
                                    when (action) {
                                        SolitaireRoguelikeEngine.PaidTableAction.RANK_UP -> {
                                            // Red upper chevron + black lower chevron pointing UP
                                            val top = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.12f, h * 0.44f)
                                                lineTo(w * 0.50f, h * 0.10f)
                                                lineTo(w * 0.88f, h * 0.44f)
                                                lineTo(w * 0.88f, h * 0.58f)
                                                lineTo(w * 0.50f, h * 0.25f)
                                                lineTo(w * 0.12f, h * 0.58f)
                                                close()
                                            }
                                            val bot = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.12f, h * 0.72f)
                                                lineTo(w * 0.50f, h * 0.38f)
                                                lineTo(w * 0.88f, h * 0.72f)
                                                lineTo(w * 0.88f, h * 0.86f)
                                                lineTo(w * 0.50f, h * 0.53f)
                                                lineTo(w * 0.12f, h * 0.86f)
                                                close()
                                            }
                                            drawPath(top, red)
                                            drawPath(bot, ink)
                                        }
                                        SolitaireRoguelikeEngine.PaidTableAction.COLOR_FLIP -> {
                                            // Bold red/black diagonal split card emblem
                                            val redHalf = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.16f, h * 0.12f)
                                                lineTo(w * 0.84f, h * 0.12f)
                                                lineTo(w * 0.16f, h * 0.62f)
                                                close()
                                            }
                                            val blackHalf = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.84f, h * 0.38f)
                                                lineTo(w * 0.84f, h * 0.88f)
                                                lineTo(w * 0.16f, h * 0.88f)
                                                close()
                                            }
                                            drawPath(redHalf, red)
                                            drawPath(blackHalf, ink)
                                        }
                                        SolitaireRoguelikeEngine.PaidTableAction.RANK_DOWN -> {
                                            // Black upper chevron + red lower chevron pointing DOWN
                                            val top = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.12f, h * 0.28f)
                                                lineTo(w * 0.50f, h * 0.62f)
                                                lineTo(w * 0.88f, h * 0.28f)
                                                lineTo(w * 0.88f, h * 0.14f)
                                                lineTo(w * 0.50f, h * 0.47f)
                                                lineTo(w * 0.12f, h * 0.14f)
                                                close()
                                            }
                                            val bot = androidx.compose.ui.graphics.Path().apply {
                                                moveTo(w * 0.12f, h * 0.56f)
                                                lineTo(w * 0.50f, h * 0.90f)
                                                lineTo(w * 0.88f, h * 0.56f)
                                                lineTo(w * 0.88f, h * 0.42f)
                                                lineTo(w * 0.50f, h * 0.75f)
                                                lineTo(w * 0.12f, h * 0.42f)
                                                close()
                                            }
                                            drawPath(top, ink)
                                            drawPath(bot, red)
                                        }
                                    }
                                }
                            }
                        }

                        // Dark rounded coin price pill cleanly BELOW each stack
                        Row(
                            modifier = Modifier
                                .height(16.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = if (canAfford) 0.42f else 0.24f))
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.5.dp)
                                    .clip(CircleShape)
                                    .background(if (canAfford) Color(0xFFFACC15) else Color.White.copy(alpha = 0.35f))
                            )
                            Text(
                                text = "${action.cost}",
                                fontSize = 9.5.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (canAfford) Color.White else Color.White.copy(alpha = 0.45f),
                                fontFamily = FontFamily.Monospace,
                                style = LocalTextStyle.current.copy(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        }
                    }
                }
            }
        }
        }

        // --- Layer 5: Bottom Action Bar (Coins | Undo + Hint + Menu + Info | ▶ Play/Submit) ---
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
                    .padding(horizontal = 11.dp, vertical = 8.dp),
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

            // Center utility icons (Undo, Hint, Menu, Stage Info)
            Row(
                modifier = Modifier.weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = if (canUndo) 0.28f else 0.14f))
                        .clickable(enabled = canUndo, onClick = onUndo),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "撤销",
                        tint = Color.White.copy(alpha = if (canUndo) 1f else 0.36f),
                        modifier = Modifier.size(17.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (activeHint != null) Color(0xFF10B981) else Color.Black.copy(alpha = 0.26f))
                        .clickable {
                            val hint = SolitaireRoguelikeEngine.findHintMove(run)
                            if (hint != null) {
                                activeHint = hint
                                if (hint.selection.fromWaste) {
                                    hintMessage = "提示：可将翻牌区顶牌移至第 ${hint.targetCol + 1} 列"
                                }
                            } else {
                                hintMessage = "暂无可提示移动，可发牌或重洗"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = "提示",
                        tint = if (activeHint != null) Color.White else SolitaireGlowYellow,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.26f))
                        .clickable(onClick = onOpenMenu),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "菜单", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.26f))
                        .clickable(onClick = onOpenStageInfo),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = "信息", tint = Color.White, modifier = Modifier.size(17.dp))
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
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = if (canSubmit) "结算本轮" else "弃牌重整",
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (canSubmit) {
                            "余 ${run.handsLeft}/${run.maxHands} · +${SolitaireRoguelikeEngine.formatScore(preview.totalScore)}"
                        } else {
                            "余 ${run.handsLeft}/${run.maxHands} · 重发"
                        },
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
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

        // --- Boss NPC Dialog Intro Banner ---
        val activeBoss = run.kingChallenge
        var dismissedBossStage by remember { mutableStateOf(-1) }
        LaunchedEffect(run.stage, activeBoss) {
            if (activeBoss != null && dismissedBossStage != run.stage) {
                kotlinx.coroutines.delay(if (fastMode) 1400L else 2800L)
                dismissedBossStage = run.stage
            }
        }
        if (activeBoss != null && dismissedBossStage != run.stage) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 74.dp, start = 18.dp, end = 18.dp)
                    .zIndex(85f)
                    .shadow(14.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xF57F1D1D))
                    .border(1.5.dp, Color(0xFFFDE047), RoundedCornerShape(16.dp))
                    .clickable { dismissedBossStage = run.stage }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F2422))
                            .border(1.dp, Color(0xFFFDE047), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "王",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFDE047)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "国王登场 · ${activeBoss.title}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFDE047)
                        )
                        Text(
                            text = activeBoss.desc,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // --- Quick Long-Press Perk Tooltip Overlay (uses shared SolitaireAnchoredTooltipMotion) ---
        lastQuickTooltipPerk?.let { tipPerk ->
            val catColor = perkCategoryColor(tipPerk.category)
            val tipProgress = quickTipAnim.value
            val tipAlpha = tipProgress.coerceIn(0f, 1f)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(90f)
                    .background(Color.Black.copy(alpha = 0.22f * tipAlpha))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { quickTooltipPerk = null }
            ) {
                val screenWPx = constraints.maxWidth.toFloat()
                val sideMarginPx = with(density) { 12.dp.toPx() }
                val tipWidthDp = (maxWidth - 24.dp).coerceAtMost(260.dp)
                val tipWidthPx = with(density) { tipWidthDp.toPx() }
                val gapPx = with(density) { 6.dp.toPx() }
                val arrowWPx = with(density) { 14.dp.toPx() }
                val arrowHPx = with(density) { 7.dp.toPx() }

                val anchorCenterX = quickTooltipAnchor.x + (quickTooltipAnchorSize.width.coerceAtLeast(1) / 2f)
                val anchorBottomY = quickTooltipAnchor.y + quickTooltipAnchorSize.height.coerceAtLeast(1)
                val tipLeftPx = (anchorCenterX - tipWidthPx / 2f)
                    .coerceIn(sideMarginPx, (screenWPx - tipWidthPx - sideMarginPx).coerceAtLeast(sideMarginPx))
                val tipTopPx = anchorBottomY + gapPx
                val arrowCenterInTipPx = (anchorCenterX - tipLeftPx)
                    .coerceIn(with(density) { 20.dp.toPx() }, (tipWidthPx - with(density) { 20.dp.toPx() }).coerceAtLeast(with(density) { 20.dp.toPx() }))
                val arrowFractionX = (arrowCenterInTipPx / tipWidthPx.coerceAtLeast(1f)).coerceIn(0.08f, 0.92f)

                SolitaireAnchoredTooltipMotion(
                    visible = quickTooltipPerk != null,
                    progress = tipProgress,
                    pivotFractionX = arrowFractionX,
                    belowAnchor = true,
                    modifier = Modifier
                        .offset { IntOffset(tipLeftPx.roundToInt(), tipTopPx.roundToInt()) }
                        .width(tipWidthDp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                    // Upward pointer triangle aimed at the long-pressed perk card
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                    ) {
                        val tri = androidx.compose.ui.graphics.Path().apply {
                            moveTo(arrowCenterInTipPx - arrowWPx / 2f, arrowHPx)
                            lineTo(arrowCenterInTipPx, 0f)
                            lineTo(arrowCenterInTipPx + arrowWPx / 2f, arrowHPx)
                            close()
                        }
                        drawPath(tri, color = Color(0xF51A1D24))
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(14.dp, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xF51A1D24))
                            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = tipPerk.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(catColor)
                                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = tipPerk.category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = tipPerk.desc,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                        Text(
                            text = "点按空白处关闭 · 单击放大或出售",
                            fontSize = 9.5.sp,
                            color = Color.White.copy(alpha = 0.50f)
                        )
                    }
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
            val wDp = if (dragCardSize.width > 0) with(density) { dragCardSize.width.toDp() } else 44.dp
            val hDp = if (dragCardSize.height > 0) with(density) { dragCardSize.height.toDp() } else 64.dp
            SolitairePerkArtCard(
                perk = perk,
                unlocked = true,
                isTriggered = isOverSellZone,
                modifier = Modifier
                    .zIndex(30f)
                    .width(wDp)
                    .height(hDp)
                    .graphicsLayer {
                        translationX = pos.x
                        translationY = pos.y
                        scaleX = smoothDragScale
                        scaleY = smoothDragScale
                        rotationZ = smoothDragTilt
                    }
            )
        }

        // --- Overlay 3: Slow Balatro Card-Shatter Sell Animation (swell/shiver -> angular shards + sparks + rising +refund) ---
        sellBurst?.let { burst ->
            val pAnim = remember(sellBurstTick) { Animatable(0f) }
            LaunchedEffect(sellBurstTick) {
                pAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = if (fastMode) 420 else 760, easing = FastOutSlowInEasing)
                )
                sellBurst = null
            }
            val p = pAnim.value
            // Phase 1 (0..0.24): swell & shiver before cracking apart; Phase 2 (0.24..1.0): card shatters into flying shards
            val cardAlpha = if (p < 0.20f) 1f else (1f - (p - 0.20f) / 0.16f).coerceIn(0f, 1f)
            val cardScale = if (p < 0.22f) 1.08f + (p / 0.22f) * 0.16f else 1.24f - (p - 0.22f) * 0.6f
            val cardRot = if (p < 0.24f) sin(p * 85f) * 8f else (p - 0.24f) * 32f
            val shardP = ((p - 0.18f) / 0.82f).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .zIndex(35f)
                    .offset { IntOffset(burst.topLeft.x.roundToInt(), burst.topLeft.y.roundToInt()) }
                    .width(44.dp)
                    .height(64.dp)
            ) {
                // Intact card swelling & shivering before shattering
                if (cardAlpha > 0.01f) {
                    SolitairePerkArtCard(
                        perk = burst.perk,
                        unlocked = true,
                        isTriggered = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = cardAlpha
                                scaleX = cardScale.coerceAtLeast(0.01f)
                                scaleY = cardScale.coerceAtLeast(0.01f)
                                rotationZ = cardRot
                            }
                    )
                }

                // 10 rotating angular card shards + 12 radial golden sparks bursting outward
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    if (shardP > 0.001f) {
                        val shardAlpha = (1f - shardP * shardP).coerceIn(0f, 1f)
                        val easeOut = 1f - (1f - shardP) * (1f - shardP)
                        val gravity = 28.dp.toPx() * shardP * shardP
                        val shardColors = listOf(
                            Color(0xFFF5F2EB),
                            Color(0xFFFDE047),
                            Color(0xFFE7E0D3),
                            Color(0xFFF59E0B),
                            Color(0xFF38BDF8)
                        )
                        for (i in 0 until 10) {
                            val baseAngle = (i * 36.0 + 18.0) * PI / 180.0
                            val reach = (34f + (i % 3) * 18f) * density.density * easeOut
                            val sx = cx + (cos(baseAngle) * reach).toFloat()
                            val sy = cy + (sin(baseAngle) * reach).toFloat() + gravity
                            val sz = (7.5f - (i % 2) * 1.8f).dp.toPx() * (1f - shardP * 0.45f)
                            val spin = (i * 22f + shardP * (if (i % 2 == 0) 240f else -210f)) * (PI / 180.0)
                            val cosR = cos(spin).toFloat()
                            val sinR = sin(spin).toFloat()
                            val path = androidx.compose.ui.graphics.Path().apply {
                                val pts = listOf(
                                    Offset(0f, -sz),
                                    Offset(sz * 0.85f, sz * 0.35f),
                                    Offset(-sz * 0.72f, sz * 0.75f)
                                )
                                pts.forEachIndexed { ptIdx, pt ->
                                    val rx = sx + pt.x * cosR - pt.y * sinR
                                    val ry = sy + pt.x * sinR + pt.y * cosR
                                    if (ptIdx == 0) moveTo(rx, ry) else lineTo(rx, ry)
                                }
                                close()
                            }
                            drawPath(
                                path = path,
                                color = shardColors[i % shardColors.size].copy(alpha = shardAlpha)
                            )
                        }
                    }

                    // 12 radial golden coin sparks
                    val sparkP = ((p - 0.14f) / 0.86f).coerceIn(0f, 1f)
                    if (sparkP > 0.001f) {
                        val maxDist = 58.dp.toPx()
                        val dist = maxDist * (1f - (1f - sparkP) * (1f - sparkP))
                        val sparkAlpha = (1f - sparkP).coerceIn(0f, 1f)
                        val sparkR = (4.2.dp.toPx() * (1f - sparkP * 0.6f)).coerceAtLeast(1.2f)
                        for (i in 0 until 12) {
                            val angle = (i * 30.0) * PI / 180.0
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
                }

                // Slow rising "+refund 金币" pop badge
                Text(
                    text = "+${burst.refund} 金币",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF78350F),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .wrapContentWidth(unbounded = true)
                        .graphicsLayer {
                            translationY = (-36f * p * density.density)
                            alpha = (1f - (p - 0.45f).coerceAtLeast(0f) / 0.55f).coerceIn(0f, 1f)
                            val pop = 0.88f + 0.30f * (1f - (p - 0.18f).coerceAtLeast(0f)).coerceIn(0f, 1f)
                            scaleX = pop
                            scaleY = pop
                        }
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xFFFDE68A))
                        .border(1.dp, Color(0xFFF59E0B), CircleShape)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        // --- Overlay 4: Zero-Stutter Synchronous Return Flight for Cancelled Perk Drag ---
        returningPerk?.let { perk ->
            val pAnim = remember(returnTick) { Animatable(0f) }
            LaunchedEffect(returnTick) {
                pAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = if (fastMode) 130 else 200,
                        easing = androidx.compose.animation.core.CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    )
                )
                returningPerk = null
            }
            val p = pAnim.value
            val curX = returnStart.x + (returnEnd.x - returnStart.x) * p
            val curY = returnStart.y + (returnEnd.y - returnStart.y) * p
            val s = returnStartScale + (1f - returnStartScale) * p
            val rot = returnStartRot + (returnEndRot - returnStartRot) * p
            val wDp = if (returnCardSize.width > 0) with(density) { returnCardSize.width.toDp() } else 44.dp
            val hDp = if (returnCardSize.height > 0) with(density) { returnCardSize.height.toDp() } else 64.dp
            SolitairePerkArtCard(
                perk = perk,
                unlocked = true,
                modifier = Modifier
                    .zIndex(28f)
                    .width(wDp)
                    .height(hDp)
                    .graphicsLayer {
                        translationX = curX
                        translationY = curY
                        scaleX = s
                        scaleY = s
                        rotationZ = rot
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

        // --- Overlay 6: Sequential Card Numeric Black Pill Pop (anchored directly on scored card) ---
        activeEvalCardId?.let { cid ->
            val chipVal = evalPlayback?.cardChips?.get(cid)
            val cardCenter = evalPlayback?.cardPositions?.get(cid)
            if (chipVal != null) {
                val popAnim = remember(cid, evalPlayback?.tick) { Animatable(0f) }
                LaunchedEffect(cid, evalPlayback?.tick) {
                    popAnim.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 480f))
                }
                val anchoredMod = if (cardCenter != null) {
                    Modifier
                        .offset {
                            IntOffset(
                                (cardCenter.x - 24.dp.toPx()).roundToInt(),
                                (cardCenter.y - 16.dp.toPx() - (12.dp.toPx() * popAnim.value)).roundToInt()
                            )
                        }
                        .zIndex(42f)
                } else {
                    Modifier
                        .align(Alignment.Center)
                        .zIndex(42f)
                }
                Box(
                    modifier = anchoredMod
                        .graphicsLayer {
                            val s = 0.72f + 0.34f * popAnim.value
                            scaleX = s
                            scaleY = s
                        }
                        .shadow(8.dp, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xF2111214))
                        .border(1.2.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+$chipVal",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }

        // --- Overlay 7: Tap-to-Skip / Fast-Forward Playback Pill ---
        if (isPlaybackActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(45f)
                    .padding(bottom = 112.dp)
                    .clip(CircleShape)
                    .background(Color(0xE81F2422))
                    .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.72f), CircleShape)
                    .clickable {
                        activeEvalCardId = null
                        activeEvalPerk = null
                        activeScorePopupText = null
                        isEvalFastHeld = false
                        playbackWasActive = false
                        onPlaybackFinished()
                    }
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (isEvalFastHeld) "×2 加速中 · 松开恢复" else "长按加速 · 点此跳过",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SolitaireGlowYellow
                )
            }
        }

        // --- Overlay 8: King Boss Entrance Banner ---
        val stageBoss = run.kingChallenge
        if (stageBoss != null) {
            KingBossEntranceBanner(
                stage = run.stage,
                stageBoss = stageBoss,
                fastMode = fastMode,
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(48f)
            )
        }

        // --- Overlay 9: Dragged Consumable Item & Return Flight ---
        ConsumableItemDragOverlay(
            draggingItem = draggingItem,
            draggingPosInRoot = draggingItemPosInRoot,
            tableOriginInRoot = tableOriginInRoot,
            hasTargetHit = hoverItemTargetCardId != null || hoverReshuffleTable,
            returningItem = returningItem,
            returningStart = returningItemStart,
            returningEnd = returningItemEnd,
            returningTick = returningItemTick,
            fastMode = fastMode,
            onReturnFinished = { returningItem = null }
        )
    }
}

@Composable
private fun HeightTierBurstOverlay(
    bFrac: Float,
    bonusText: String,
    bp: Float
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(18f)
    ) {
        val y = size.height * bFrac
        val fade = (1f - bp).coerceIn(0f, 1f)
        val cx = size.width * 0.48f
        drawLine(
            color = SolitaireGlowYellow.copy(alpha = fade * 0.85f),
            start = Offset(cx - size.width * 0.46f * bp, y),
            end = Offset(cx + size.width * 0.46f * bp, y),
            strokeWidth = 4.5f * fade + 1.5f
        )
        val count = 14
        for (i in 0 until count) {
            val dir = if (i % 2 == 0) 1f else -1f
            val rank = (i / 2 + 1).toFloat()
            val px = cx + dir * (size.width * 0.08f * rank * bp + 18f * bp)
            val arcY = y - (24f + (i % 3) * 18f) * kotlin.math.sin(bp * kotlin.math.PI).toFloat() + (i % 2) * 10f * bp
            val r = (7f - (i % 3) * 1.4f) * (1f - bp * 0.55f)
            val col = when (i % 3) {
                0 -> SolitaireGlowYellow
                1 -> Color(0xFFFEF08A)
                else -> Color(0xFFFFFFFF)
            }
            val pDiamond = androidx.compose.ui.graphics.Path().apply {
                moveTo(px, arcY - r)
                lineTo(px + r * 0.85f, arcY)
                lineTo(px, arcY + r)
                lineTo(px - r * 0.85f, arcY)
                close()
            }
            drawPath(pDiamond, color = col.copy(alpha = fade))
        }
    }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(19f)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = maxHeight * bFrac + 10.dp - (bp * 18f).dp)
                .graphicsLayer {
                    val pop = if (bp < 0.2f) 0.72f + (bp / 0.2f) * 0.40f else 1.12f - (bp - 0.2f) * 0.14f
                    scaleX = pop
                    scaleY = pop
                    alpha = if (bp < 0.65f) 1f else (1f - (bp - 0.65f) / 0.35f).coerceIn(0f, 1f)
                }
                .clip(CircleShape)
                .background(Color(0xFF1F2422).copy(alpha = 0.92f))
                .border(1.2.dp, SolitaireGlowYellow, CircleShape)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = "$bonusText 底分!",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = SolitaireGlowYellow
            )
        }
    }
}

@Composable
private fun KingBossEntranceBanner(
    stage: Int,
    stageBoss: SolitaireRoguelikeEngine.KingChallenge,
    fastMode: Boolean,
    modifier: Modifier = Modifier
) {
    var showBossBanner by remember(stage) { mutableStateOf(true) }
    var isDismissing by remember(stage) { mutableStateOf(false) }
    val scrimAnim = remember(stage) { Animatable(0f) }
    val portraitAnim = remember(stage) { Animatable(0f) }
    val bubbleAnim = remember(stage) { Animatable(0f) }

    LaunchedEffect(stage, isDismissing) {
        if (!isDismissing) {
            launch {
                scrimAnim.animateTo(1f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            }
            launch {
                portraitAnim.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 320f))
            }
            delay(140L)
            bubbleAnim.animateTo(1f, spring(dampingRatio = 0.64f, stiffness = 400f))
            delay(if (fastMode) 2200L else 3600L)
            isDismissing = true
        } else {
            launch {
                bubbleAnim.animateTo(0f, tween(durationMillis = 150, easing = androidx.compose.animation.core.FastOutLinearInEasing))
            }
            delay(40L)
            launch {
                portraitAnim.animateTo(0f, tween(durationMillis = 210, easing = androidx.compose.animation.core.FastOutLinearInEasing))
            }
            scrimAnim.animateTo(0f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
            delay(40L)
            showBossBanner = false
        }
    }
    if (!showBossBanner) return

    val (npcRank, npcAccent, npcLine) = when (stageBoss) {
        SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT -> Triple(
            13,
            SolitaireCardRed,
            "「红牌未免太嚣张了，本关所有红色牌的基础底分通通减半！」"
        )
        SolitaireRoguelikeEngine.KingChallenge.SHADOW_TABLE -> Triple(
            12,
            SolitaireCardBlack,
            "「全翻明牌哪有悬念？开局每列最底下给你扣上暗牌！」"
        )
        SolitaireRoguelikeEngine.KingChallenge.SHORT_CHAIN_TAX -> Triple(
            13,
            SolitaireCardBlack,
            "「小打小闹可不算本事——长度不足 4 张的牌链不计分！」"
        )
        SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN -> Triple(
            12,
            SolitaireCardRed,
            "「先别碰第 6 列！乖乖结算 1 次，本宫才帮你解锁。」"
        )
        SolitaireRoguelikeEngine.KingChallenge.HIGH_ULTIMATUM -> Triple(
            13,
            Color(0xFFB45309),
            "「想要额外 +8 金币？先把本关目标分提高到 ×1.4 吧！」"
        )
        SolitaireRoguelikeEngine.KingChallenge.NO_TENS -> Triple(
            13,
            Color(0xFF475569),
            "「我觉得数字 10 太碍眼了——本关把牌库里的 10 全部拿走！」"
        )
        SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT -> Triple(
            13,
            SolitaireCardBlack,
            "「黑桃和梅花风头太盛了，本关所有黑色牌基础底分减半！」"
        )
        SolitaireRoguelikeEngine.KingChallenge.ASCENDING_ORDER -> Triple(
            12,
            Color(0xFF0F766E),
            "「倒着叠牌玩腻了吧？本关改成点数升序（5→6→7）！」"
        )
        SolitaireRoguelikeEngine.KingChallenge.SAME_COLOR_OATH -> Triple(
            12,
            Color(0xFF7E22CE),
            "「异色太乱了，本关必须红叠红、黑叠黑！」"
        )
        SolitaireRoguelikeEngine.KingChallenge.MISER_TAX -> Triple(
            13,
            Color(0xFF9A3412),
            "「结算机会先扣你 1 次！不过撑过去的话额外赏你 +6 金币。」"
        )
    }

    val infinite = rememberInfiniteTransition(label = "royal_npc_bob")
    val nodY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 780, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "royal_npc_nod"
    )
    val eyeShift by infinite.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "royal_npc_eyes"
    )
    val scrimP = scrimAnim.value.coerceIn(0f, 1f)
    val portraitP = portraitAnim.value
    val portraitAlpha = portraitP.coerceIn(0f, 1f)
    val bubbleP = bubbleAnim.value
    val bubbleAlpha = bubbleP.coerceIn(0f, 1f)
    val density = LocalDensity.current
    val portraitDropPx = with(density) { (if (isDismissing) 32.dp else 48.dp).toPx() }
    val bubbleSlidePx = with(density) { 10.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.36f * scrimP))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { if (!isDismissing) isDismissing = true },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(0.86f)
        ) {
            // Beat 1: Frameless royal character rising onto the felt with gentle tilt + nod & eye glance
            Canvas(
                modifier = Modifier
                    .graphicsLayer {
                        val s = (if (isDismissing) 0.80f else 0.65f) + (if (isDismissing) 0.20f else 0.35f) * portraitP
                        scaleX = s
                        scaleY = s
                        alpha = portraitAlpha
                        translationY = nodY + (1f - portraitP) * portraitDropPx
                        rotationZ = if (isDismissing) (1f - portraitP) * 4f else (1f - portraitP) * -6f
                    }
                    .size(width = 124.dp, height = 132.dp)
            ) {
                drawGeometricCourtPortrait(
                    rank = npcRank,
                    accent = npcAccent,
                    eyeShiftX = eyeShift,
                    eyeShiftY = 0.4f
                )
            }

            // Beat 2: Playful borderless comic speech bubble blooming from pointer tip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val s = (if (isDismissing) 0.82f else 0.72f) + (if (isDismissing) 0.18f else 0.28f) * bubbleP
                        scaleX = s
                        scaleY = s
                        alpha = bubbleAlpha
                        translationY = -(1f - bubbleP) * bubbleSlidePx
                        rotationZ = -1.4f * bubbleAlpha
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                    }
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Canvas(modifier = Modifier.size(width = 20.dp, height = 10.dp)) {
                    val tri = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, size.height)
                        lineTo(size.width * 0.44f, 0f)
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(tri, color = Color.White)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = npcAccent.copy(alpha = 0.22f),
                            spotColor = Color.Black.copy(alpha = 0.28f)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "“",
                        fontSize = 38.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Black,
                        color = npcAccent.copy(alpha = 0.22f),
                        style = androidx.compose.ui.text.TextStyle(
                            platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                        ),
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                    Text(
                        text = npcLine.trim().removePrefix("「").removeSuffix("」"),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SolitaireInkDark,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp)
                    )
                    Text(
                        text = "”",
                        fontSize = 30.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = npcAccent.copy(alpha = 0.18f),
                        style = androidx.compose.ui.text.TextStyle(
                            platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                        ),
                        modifier = Modifier.align(Alignment.BottomEnd)
                    )
                }
            }
        }
    }
}

private fun powerItemAccent(item: SolitaireRoguelikeEngine.PowerItemType): Color = when (item) {
    SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE -> Color(0xFF10B981)
    SolitaireRoguelikeEngine.PowerItemType.WILD_CARD -> Color(0xFF3B82F6)
    SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> Color(0xFFEC4899)
    SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> Color(0xFF0EA5E9)
    SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> Color(0xFF6366F1)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD -> Color(0xFFF59E0B)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GLASS -> Color(0xFF06B6D4)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO -> Color(0xFFA855F7)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_IRON -> Color(0xFF475569)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_MAGIC -> Color(0xFF9333EA)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_CLONE -> Color(0xFF0D9488)
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_LUCKY -> Color(0xFFE11D48)
    SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK -> Color(0xFF14B8A6)
}

private fun powerItemGlyph(item: SolitaireRoguelikeEngine.PowerItemType): String = when (item) {
    SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE -> "↻"
    SolitaireRoguelikeEngine.PowerItemType.WILD_CARD -> "+"
    SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP -> "◐"
    SolitaireRoguelikeEngine.PowerItemType.RANK_UP -> "▲"
    SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN -> "▼"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD -> "★"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_GLASS -> "◆"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO -> "◎"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_IRON -> "■"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_MAGIC -> "✦"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_CLONE -> "⧉"
    SolitaireRoguelikeEngine.PowerItemType.TOTEM_LUCKY -> "♣"
    SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK -> "⧉"
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConsumableItemMiniCard(
    item: SolitaireRoguelikeEngine.PowerItemType,
    count: Int,
    isBeingDragged: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragFinish: (Offset, Offset) -> Unit,
    onDragCancel: (Offset, Offset) -> Unit
) {
    val itemAccent = powerItemAccent(item)
    val itemGlyph = powerItemGlyph(item)
    var slotCenterInRoot by remember(item) { mutableStateOf(Offset.Zero) }
    var dragAccum by remember(item) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .padding(top = 4.dp)
            .size(width = 38.dp, height = 50.dp)
            .onGloballyPositioned { coords ->
                val p = coords.positionInRoot()
                slotCenterInRoot = Offset(p.x + coords.size.width / 2f, p.y + coords.size.height / 2f)
            }
            .graphicsLayer {
                alpha = if (isBeingDragged) 0.28f else 1f
            }
            .shadow(3.dp, RoundedCornerShape(7.dp))
            .clip(RoundedCornerShape(7.dp))
            .background(Color.White)
            .border(0.8.dp, Color.Black.copy(alpha = 0.08f), RoundedCornerShape(7.dp))
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress
            )
            .pointerInput(item) {
                detectDragGestures(
                    onDragStart = {
                        dragAccum = Offset.Zero
                        onDragStart(slotCenterInRoot)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragAccum += dragAmount
                        onDragMove(slotCenterInRoot + dragAccum)
                    },
                    onDragEnd = {
                        val start = slotCenterInRoot
                        val end = slotCenterInRoot + dragAccum
                        dragAccum = Offset.Zero
                        onDragFinish(start, end)
                    },
                    onDragCancel = {
                        val start = slotCenterInRoot
                        val end = slotCenterInRoot + dragAccum
                        dragAccum = Offset.Zero
                        onDragCancel(start, end)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width, size.height * 0.42f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path, color = itemAccent.copy(alpha = 0.88f))
        }
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.2.dp, itemAccent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = itemGlyph,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = itemAccent
            )
        }
        if (count > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1F2422))
                    .padding(horizontal = 4.dp, vertical = 0.5.dp)
            ) {
                Text(
                    text = "$count",
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SolitaireGlowYellow
                )
            }
        }
    }
}

@Composable
private fun ConsumableItemDragOverlay(
    draggingItem: SolitaireRoguelikeEngine.PowerItemType?,
    draggingPosInRoot: Offset,
    tableOriginInRoot: Offset,
    hasTargetHit: Boolean,
    returningItem: SolitaireRoguelikeEngine.PowerItemType?,
    returningStart: Offset,
    returningEnd: Offset,
    returningTick: Int,
    fastMode: Boolean,
    onReturnFinished: () -> Unit
) {
    val density = LocalDensity.current
    val halfW = with(density) { 21.dp.toPx() }
    val halfH = with(density) { 27.dp.toPx() }

    if (draggingItem != null) {
        val accent = powerItemAccent(draggingItem)
        val glyph = powerItemGlyph(draggingItem)
        val localPos = draggingPosInRoot - tableOriginInRoot
        Box(
            modifier = Modifier
                .zIndex(52f)
                .offset { IntOffset((localPos.x - halfW).roundToInt(), (localPos.y - halfH).roundToInt()) }
                .size(width = 42.dp, height = 54.dp)
                .graphicsLayer {
                    val s = if (hasTargetHit) 1.22f else 1.12f
                    scaleX = s
                    scaleY = s
                }
                .shadow(10.dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(
                    width = if (hasTargetHit) 2.2.dp else 1.2.dp,
                    color = if (hasTargetHit) SolitaireGlowYellow else accent,
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, size.height)
                    lineTo(size.width, size.height * 0.42f)
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(path, color = accent.copy(alpha = 0.88f))
            }
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.2.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(glyph, fontSize = 13.sp, fontWeight = FontWeight.Black, color = accent)
            }
        }
    }

    if (returningItem != null) {
        val pAnim = remember(returningTick) { Animatable(0f) }
        LaunchedEffect(returningTick) {
            pAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = if (fastMode) 150 else 230, easing = FastOutSlowInEasing)
            )
            onReturnFinished()
        }
        val p = pAnim.value
        val curRoot = Offset(
            returningStart.x + (returningEnd.x - returningStart.x) * p,
            returningStart.y + (returningEnd.y - returningStart.y) * p
        )
        val localPos = curRoot - tableOriginInRoot
        val accent = powerItemAccent(returningItem)
        val glyph = powerItemGlyph(returningItem)
        Box(
            modifier = Modifier
                .zIndex(51f)
                .offset { IntOffset((localPos.x - halfW).roundToInt(), (localPos.y - halfH).roundToInt()) }
                .size(width = 38.dp, height = 50.dp)
                .graphicsLayer {
                    val s = 1.12f - 0.12f * p
                    scaleX = s
                    scaleY = s
                }
                .shadow(6.dp, RoundedCornerShape(7.dp))
                .clip(RoundedCornerShape(7.dp))
                .background(Color.White)
                .border(1.dp, accent, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(glyph, fontSize = 12.sp, fontWeight = FontWeight.Black, color = accent)
        }
    }
}

// SolitaireShopScene extracted to SolitaireShopScene.kt

// =========================================================================
@Composable
private fun SolitaireGameOverScene(
    run: SolitaireRoguelikeEngine.RunState,
    meta: SolitaireRoguelikeEngine.MetaProgress,
    onRestart: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onBackToLobby: () -> Unit
) {
    val context = LocalContext.current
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
            Text(
                text = if (run.honorCleared18) "荣耀通关！" else "闯关结束",
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = if (run.honorCleared18) SolitaireGlowYellow else Color.White
            )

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
                SummaryRow("累计获金币 / 利息", "${run.totalCoinsEarned} 金币 · ${run.totalInterestEarned} 利息")
                SummaryRow("购入 / 出售卡片", "买 ${run.cardsBought} 张 · 卖 ${run.cardsSold} 张")
                SummaryRow("历史最高单轮", SolitaireRoguelikeEngine.formatScore(meta.bestSingleScore))
                SummaryRow("本局获得徽记", "+${run.lastEarnedMeta}（总计 ${meta.metaCoins}）", highlight = true)
                if (meta.dailyStreak > 0) {
                    SummaryRow("每日挑战连胜", "${meta.dailyStreak} 天 · 最高 ${SolitaireRoguelikeEngine.formatScore(meta.dailyBestScore)}")
                }
            }

            if (meta.recentRuns.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.18f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("最近对局", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.78f))
                    meta.recentRuns.take(4).forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${if (entry.isDaily) "[每日] " else ""}${entry.deckTitle} · 第${entry.stage}关",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Text(
                                text = "最高 ${SolitaireRoguelikeEngine.formatScore(entry.bestSingleScore)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SolitaireGlowYellow
                            )
                        }
                    }
                }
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    .clickable {
                        val title = if (run.honorCleared18) "接龙奇旅 · 荣耀通关战绩" else "接龙奇旅 · 本局战绩"
                        val summary = buildString {
                            appendLine("【$title】")
                            appendLine("抵达关卡：第 ${run.stage} 关（击败国王 ${run.bossesDefeated} 位）")
                            appendLine("最高单轮：${SolitaireRoguelikeEngine.formatScore(run.bestSingleHandScore)}")
                            appendLine("最长牌链：${run.bestChainLength} 连")
                            appendLine("经济统计：获 ${run.totalCoinsEarned} 金币（利息 ${run.totalInterestEarned}）· 买 ${run.cardsBought} / 卖 ${run.cardsSold}")
                            append("皇家徽记：+${run.lastEarnedMeta}（总计 ${meta.metaCoins}）")
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, title)
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, "分享战绩"))
                        }
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "一键分享战绩",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SolitaireGlowYellow
                )
            }
            val canUpgrade =
                (meta.extraPerkSlotLevel < 2 && meta.metaCoins >= 20 + meta.extraPerkSlotLevel * 20) ||
                (meta.starterFlipLevel < 2 && meta.metaCoins >= 15 + meta.starterFlipLevel * 15) ||
                (meta.starterCoinLevel < 3 && meta.metaCoins >= 12 + meta.starterCoinLevel * 12) ||
                (meta.starterHandLevel < 2 && meta.metaCoins >= 14 + meta.starterHandLevel * 16) ||
                (meta.starterRerollDiscountLevel < 2 && meta.metaCoins >= 10 + meta.starterRerollDiscountLevel * 12) ||
                (meta.starterRankUpLevel < 2 && meta.metaCoins >= 8 + meta.starterRankUpLevel * 10)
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
    onResume: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenMusic: () -> Unit,
    onToggleFast: () -> Unit,
    reducedVfx: Boolean = false,
    onToggleReducedVfx: () -> Unit = {},
    onOpenRules: () -> Unit,
    onOpenGlossary: () -> Unit = {},
    onResetGuides: () -> Unit,
    onRestart: () -> Unit,
    onBackToLobby: () -> Unit,
    onExitAppGame: () -> Unit
) {
    Dialog(
        onDismissRequest = onResume,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .shadow(12.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFF5F2EB))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("暂停菜单", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF1F2422))
            }
            PauseMenuButton("继续牌局", Color(0xFF1F2422), SolitaireGlowYellow, onResume)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("外观主题", SolitaireChipSoft, SolitaireInkDark, onOpenTheme)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("音频设置", SolitaireChipSoft, SolitaireInkDark, onOpenMusic)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SolitaireChipSoft)
                        .clickable(onClick = onToggleFast)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("快速计分", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SolitaireInkDark)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (fastMode) SolitaireInkDark else Color(0xFFD6CEC0))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (fastMode) "开" else "关",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (fastMode) SolitaireGlowYellow else SolitaireMutedInk
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SolitaireChipSoft)
                        .clickable(onClick = onToggleReducedVfx)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("简化特效", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SolitaireInkDark)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (reducedVfx) SolitaireInkDark else Color(0xFFD6CEC0))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (reducedVfx) "开" else "关",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (reducedVfx) SolitaireGlowYellow else SolitaireMutedInk
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("规则说明", SolitaireChipSoft, SolitaireInkDark, onOpenRules)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("术语速查", SolitaireChipSoft, SolitaireInkDark, onOpenGlossary)
                }
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("重看引导", SolitaireChipSoft, SolitaireInkDark, onResetGuides)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    PauseMenuButton("重开新局", Color(0xFFF6E3E3), Color(0xFF9E3E41), onRestart)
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
                    .padding(vertical = 8.dp)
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
internal fun SolitaireDialogCard(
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
internal fun SolitaireDialogButton(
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
                                    SolitaireTableTheme.DUSK_PEAKS.swatch,
                                    SolitaireTableTheme.STARRY_FELT.swatch,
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
    reduceMotion: Boolean = false,
    onGotIt: () -> Unit,
    onSkipAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse = if (reduceMotion) {
        0.92f
    } else {
        val animated by rememberInfiniteTransition(label = "guide_pulse").animateFloat(
            initialValue = 0.65f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "guide_pulse_alpha"
        )
        animated
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1F2422))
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

private fun solitaireTooltipEnterSpec() = spring<Float>(dampingRatio = 0.68f, stiffness = 460f)

private fun solitaireTooltipExitSpec() = tween<Float>(
    durationMillis = 110,
    easing = androidx.compose.animation.core.FastOutLinearInEasing
)

@Composable
private fun SolitaireAnchoredTooltipMotion(
    visible: Boolean,
    progress: Float,
    pivotFractionX: Float,
    belowAnchor: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val slidePx = with(density) { 6.dp.toPx() }
    val clamped = progress.coerceIn(0f, 1f)
    val startScale = if (visible) 0.82f else 0.90f
    val tipScale = startScale + (1f - startScale) * progress
    val shiftMag = (1f - clamped) * (if (visible) slidePx else slidePx * 0.67f)
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = tipScale
            scaleY = tipScale
            alpha = clamped
            translationY = if (belowAnchor) -shiftMag else shiftMag
            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(
                pivotFractionX = pivotFractionX,
                pivotFractionY = if (belowAnchor) 0f else 1f
            )
        }
    ) {
        content()
    }
}
