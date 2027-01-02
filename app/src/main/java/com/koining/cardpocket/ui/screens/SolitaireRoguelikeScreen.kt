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
import androidx.compose.animation.scaleOut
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

internal const val KEY_SOLITAIRE_RUN = "solitaire_roguelike_run"
internal const val KEY_SOLITAIRE_META = "solitaire_roguelike_meta"
internal const val KEY_SOLITAIRE_ACTIVE_PROFILE = "solitaire_roguelike_active_profile"

private fun profileMetaKey(slot: Int): String =
    if (slot <= 1) KEY_SOLITAIRE_META else "${KEY_SOLITAIRE_META}_p$slot"

private fun profileRunKey(slot: Int): String =
    if (slot <= 1) KEY_SOLITAIRE_RUN else "${KEY_SOLITAIRE_RUN}_p$slot"

private fun profileClassicStatsKey(slot: Int): String =
    if (slot <= 1) KEY_CLASSIC_SOLITAIRE_STATS else "${KEY_CLASSIC_SOLITAIRE_STATS}_p$slot"

private fun profileClassicStateKey(slot: Int): String =
    if (slot <= 1) KEY_CLASSIC_SOLITAIRE_STATE else "${KEY_CLASSIC_SOLITAIRE_STATE}_p$slot"
internal const val KEY_SOLITAIRE_FAST_MODE = "solitaire_roguelike_fast_mode"
internal const val KEY_SOLITAIRE_VFX_ENABLED = "solitaire_roguelike_vfx_enabled"
internal const val KEY_SOLITAIRE_REDUCED_VFX = "solitaire_roguelike_reduced_vfx"
internal const val KEY_SOLITAIRE_TABLE_THEME = "solitaire_roguelike_table_theme"
internal const val KEY_SOLITAIRE_CARD_BACK = "solitaire_roguelike_card_back"
internal const val KEY_SOLITAIRE_GUIDE_DONE = "solitaire_roguelike_guide_done"
private const val KEY_SOLITAIRE_RECENT_PERKS = "solitaire_roguelike_recent_perks"
internal const val KEY_SOLITAIRE_BGM_TRACK = "solitaire_roguelike_bgm_track"
internal const val KEY_SOLITAIRE_BGM_VOLUME = "solitaire_roguelike_bgm_volume"
internal const val KEY_SOLITAIRE_CUSTOM_BGM_URI = "solitaire_roguelike_custom_bgm_uri"
internal const val KEY_SOLITAIRE_CUSTOM_BGM_NAME = "solitaire_roguelike_custom_bgm_name"
internal const val KEY_SOLITAIRE_SFX_ENABLED = "solitaire_roguelike_sfx_enabled"
internal const val KEY_SOLITAIRE_LIMIT_RESHUFFLE = "solitaire_roguelike_limit_reshuffle"
internal const val KEY_SOLITAIRE_COMPACT_UNITS = "solitaire_roguelike_compact_units"
internal const val KEY_SOLITAIRE_ANTI_MISCLICK = "solitaire_roguelike_anti_misclick"
internal const val KEY_SOLITAIRE_INSTANT_SKIP_EVAL = "solitaire_roguelike_instant_skip_eval"
internal const val KEY_CLASSIC_SOLITAIRE_STATE = "solitaire_classic_state"
internal const val KEY_CLASSIC_SOLITAIRE_STATS = "solitaire_classic_stats"

internal val SolitairePaperSurface = Color(0xFFF5F2EB)
internal val SolitaireInkDark = Color(0xFF1F2422)
internal val SolitaireMutedInk = Color(0xFF57534E)
internal val SolitaireChipSoft = Color(0xFFE7E0D3)

private enum class SolitaireRoute {
    LOBBY, SETUP, TABLE, STAGE_CLEAR, SHOP, GAME_OVER, COLLECTION, SOLIDEX, UPGRADES, ACHIEVEMENTS, CLASSIC
}

internal enum class SolitaireGuideStep(val message: String, val badge: String) {
    DRAW("点击左上蓝色牌库发牌，或点牌桌上任意牌开始接龙", "1/3"),
    STACK("点击亮黄高亮的目标列堆叠，或再点一次选中牌自动落位", "2/3"),
    SUBMIT("已凑出可计分长链！点右下 ▶ 结算得分（越过虚线解锁高额叠牌倍率）", "3/3"),
    SHOP("过关商店：用金币购买「技能卡」或「道具」，点上方已装备卡可半价出售", "商店"),
    PERKS("技能卡槽：会联动触发的卡牌会自动抬升亮黄发光，点击可查看详情", "技巧")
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
        mutableStateOf(ClassicSolitaireEngine.decodeStats(prefs.getString(profileClassicStatsKey(activeProfileSlot), null)))
    }
    var classicState by remember {
        val saved = ClassicSolitaireEngine.decodeState(prefs.getString(profileClassicStateKey(activeProfileSlot), null))
        mutableStateOf(saved ?: ClassicSolitaireEngine.newGame(drawCount = 1))
    }
    var classicUndoStack by remember { mutableStateOf<List<ClassicSolitaireEngine.State>>(emptyList()) }
    fun persistClassicState(next: ClassicSolitaireEngine.State) {
        prefs.edit().putString(profileClassicStateKey(activeProfileSlot), ClassicSolitaireEngine.encodeState(next)).apply()
    }
    fun persistClassicStats(next: ClassicSolitaireEngine.Stats) {
        prefs.edit().putString(profileClassicStatsKey(activeProfileSlot), ClassicSolitaireEngine.encodeStats(next)).apply()
        profileVersion++
    }

    var route by rememberSaveable { mutableStateOf(SolitaireRoute.LOBBY) }
    var previousRoute by rememberSaveable { mutableStateOf(SolitaireRoute.LOBBY) }
    var selection by remember { mutableStateOf<SolitaireRoguelikeEngine.Selection?>(null) }
    var selectedHoldIndex by remember { mutableStateOf<Int?>(null) }
    var selectedDeck by rememberSaveable { mutableStateOf(run.starterDeck) }
    var customSeedInput by rememberSaveable { mutableStateOf("") }
    var compactStacks by rememberSaveable { mutableStateOf(false) }
    var fastMode by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_FAST_MODE, false)) }
    var vfxEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_VFX_ENABLED, true)) }
    var reducedVfx by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_REDUCED_VFX, false)) }
    var instantSkipEval by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_INSTANT_SKIP_EVAL, false)) }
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
                Lifecycle.Event.ON_PAUSE -> {
                    runCatching { bgmPlayer.setPaused(true) }
                    if (route == SolitaireRoute.CLASSIC) {
                        runCatching { persistClassicState(classicState) }
                    }
                }
                Lifecycle.Event.ON_RESUME -> runCatching { bgmPlayer.setPaused(false) }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (route == SolitaireRoute.CLASSIC) {
                runCatching { persistClassicState(classicState) }
            }
            runCatching { bgmPlayer.stop() }
        }
    }
    var sfxEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_SFX_ENABLED, true)) }
    val sfxPlayer = remember { SolitaireSfxPlayer(context.applicationContext).apply { enabled = sfxEnabled } }
    DisposableEffect(sfxPlayer) {
        onDispose { runCatching { sfxPlayer.release() } }
    }
    LaunchedEffect(sfxEnabled) {
        sfxPlayer.enabled = sfxEnabled
    }
    var limitReshuffles by rememberSaveable { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_LIMIT_RESHUFFLE, true)) }
    var showRestartConfirm by remember { mutableStateOf(false) }
    var showRedrawConfirm by remember { mutableStateOf(false) }
    var showFinalSubmitConfirm by remember { mutableStateOf(false) }
    var inspectedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    var inspectedPerkCanSell by remember { mutableStateOf(false) }
    var inspectedPerkUnlocked by remember { mutableStateOf(true) }
    var inspectedPerkPool by remember { mutableStateOf<List<SolitaireRoguelikeEngine.PerkId>>(emptyList()) }
    var inspectedPerkIndex by remember { mutableIntStateOf(0) }
    var inspectedShopOfferId by remember { mutableStateOf<String?>(null) }
    var scoringBanner by remember { mutableStateOf<String?>(null) }
    var lastScorePopup by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var scoreStepSequence by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }
    var evalPlayback by remember { mutableStateOf<EvalPlaybackSnapshot?>(null) }
    var evalPreSubmitRun by remember { mutableStateOf<SolitaireRoguelikeEngine.RunState?>(null) }
    var rejectedColIndex by remember { mutableStateOf<Int?>(null) }
    var rejectedColTick by remember { mutableIntStateOf(0) }
    var pendingPhaseRoute by remember { mutableStateOf<SolitaireRoute?>(null) }
    LaunchedEffect(route) {
        if (route != SolitaireRoute.TABLE) {
            lastScorePopup = null
            scoreStepSequence = null
            evalPlayback = null
            evalPreSubmitRun = null
            pendingPhaseRoute = null
            showScoreDetail = false
            showStageInfo = false
            showDeckViewer = false
            showRestartConfirm = false
            showRedrawConfirm = false
            showFinalSubmitConfirm = false
            inspectedPerk = null
            inspectedShopOfferId = null
        }
    }
    val cardPositions = remember { mutableMapOf<Int, Offset>() }
    var achievementToastText by remember { mutableStateOf<String?>(null) }
    var lastItemCast by remember { mutableStateOf<Triple<SolitaireRoguelikeEngine.PowerItemType, Int, Int>?>(null) } // item, cardId, tick
    var seenDealStageKey by rememberSaveable { mutableStateOf("") }
    var seenBossIntroKey by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(route) {
        if (route != SolitaireRoute.TABLE) {
            lastItemCast = null
        }
    }
    var itemCastTick by remember { mutableStateOf(0) }
    var perkPulseTick by remember { mutableStateOf(0) }
    var celebrationTick by remember { mutableStateOf(0) }
    fun notifyAchievements(newlyUnlocked: List<String>) {
        if (newlyUnlocked.isEmpty()) return
        val first = newlyUnlocked.first()
        val rewardTotal = newlyUnlocked.sumOf { SolitaireRoguelikeEngine.achievementRewardCoins(it) }
        achievementToastText = if (newlyUnlocked.size == 1) {
            "达成成就：${SolitaireRoguelikeEngine.achievementTitle(first)} (+${rewardTotal} XP)"
        } else {
            "达成 ${newlyUnlocked.size} 项成就 (+${rewardTotal} XP)"
        }
    }
    LaunchedEffect(achievementToastText) {
        if (achievementToastText != null) {
            delay(2600L)
            achievementToastText = null
        }
    }
    var newlyUnlockedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
    fun recentPerksKey(slot: Int): String = "${KEY_SOLITAIRE_RECENT_PERKS}_slot_$slot"
    fun loadRecentPerks(slot: Int): Set<SolitaireRoguelikeEngine.PerkId> {
        val raw = prefs.getString(recentPerksKey(slot), null)
            ?: if (slot == 1) prefs.getString(KEY_SOLITAIRE_RECENT_PERKS, "") ?: "" else ""
        return raw.split(",").mapNotNull { name ->
            SolitaireRoguelikeEngine.PerkId.entries.firstOrNull { it.name == name }
        }.toSet()
    }
    var recentlyDiscoveredPerks by remember {
        mutableStateOf(loadRecentPerks(activeProfileSlot))
    }
    fun updateRecentlyDiscovered(next: Set<SolitaireRoguelikeEngine.PerkId>) {
        recentlyDiscoveredPerks = next
        prefs.edit().putString(recentPerksKey(activeProfileSlot), next.joinToString(",") { it.name }).apply()
    }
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
        selection = null
        selectedHoldIndex = null
        evalPlayback = null
        evalPreSubmitRun = null
        pendingPhaseRoute = null
        lastScorePopup = null
        scoreStepSequence = null
        scoringBanner = null
        seenDealStageKey = ""
        seenBossIntroKey = ""
        recentlyDiscoveredPerks = loadRecentPerks(safeSlot)
        classicStats = ClassicSolitaireEngine.decodeStats(
            prefs.getString(profileClassicStatsKey(safeSlot), null)
        )
        classicState = ClassicSolitaireEngine.decodeState(
            prefs.getString(profileClassicStateKey(safeSlot), null)
        ) ?: ClassicSolitaireEngine.newGame(drawCount = 1)
        classicUndoStack = emptyList()
        profileVersion++
    }

    fun resetProfileSlot(targetSlot: Int) {
        val safeSlot = targetSlot.coerceIn(1, 3)
        prefs.edit()
            .remove(profileMetaKey(safeSlot))
            .remove(profileRunKey(safeSlot))
            .remove(recentPerksKey(safeSlot))
            .remove(profileClassicStatsKey(safeSlot))
            .remove(profileClassicStateKey(safeSlot))
            .apply()
        if (safeSlot == activeProfileSlot) {
            val freshMeta = SolitaireRoguelikeEngine.MetaProgress()
            meta = freshMeta
            run = SolitaireRoguelikeEngine.newRun(meta = freshMeta)
            classicStats = ClassicSolitaireEngine.Stats()
            classicState = ClassicSolitaireEngine.newGame(drawCount = 1)
            classicUndoStack = emptyList()
            hasActiveSavedRun = false
            selection = null
            selectedHoldIndex = null
            evalPlayback = null
            evalPreSubmitRun = null
            pendingPhaseRoute = null
            lastScorePopup = null
            scoreStepSequence = null
            scoringBanner = null
            seenDealStageKey = ""
            seenBossIntroKey = ""
            recentlyDiscoveredPerks = emptySet()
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
        val slotRun = if (safeSlot == activeProfileSlot) {
            run
        } else {
            SolitaireRoguelikeEngine.decodeRun(prefs.getString(profileRunKey(safeSlot), null))
                ?: SolitaireRoguelikeEngine.RunState()
        }
        val withAllPerks = base.copy(discoveredPerks = SolitaireRoguelikeEngine.PerkId.entries.toSet())
        val (updated, newlyAch) = SolitaireRoguelikeEngine.applyAchievementRewards(slotRun, withAllPerks)
        prefs.edit()
            .putString(profileMetaKey(safeSlot), SolitaireRoguelikeEngine.encodeMeta(updated))
            .apply()
        if (safeSlot == activeProfileSlot) {
            meta = updated
            notifyAchievements(newlyAch)
        }
        profileVersion++
    }

    fun navigate(target: SolitaireRoute) {
        previousRoute = route
        route = target
    }


    fun startFreshRun(deck: SolitaireRoguelikeEngine.StarterDeck, isDaily: Boolean) {
        val fresh = SolitaireRoguelikeEngine.newRun(
            meta = meta,
            deck = deck,
            isDaily = isDaily,
            limitReshuffles = if (isDaily) true else limitReshuffles,
            customSeed = if (isDaily) "" else customSeedInput
        )
        selection = null
        selectedHoldIndex = null
        showPauseMenu = false
        lastScorePopup = null
        scoreStepSequence = null
        evalPlayback = null
        evalPreSubmitRun = null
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

    val executeSubmitHand: () -> Unit = {
        if (evalPlayback == null && pendingPhaseRoute == null) {
            val (preview, scoreTrace) = SolitaireRoguelikeEngine.evaluateScoreWithTrace(run)
            if (preview.totalScore > 0.0) {
markGuideDone(SolitaireGuideStep.SUBMIT)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val preChains = SolitaireRoguelikeEngine.extractScoringChains(run)
        val chipMap = buildMap {
            preChains.forEach { chain ->
                chain.forEach { card ->
                    put(card.id, (card.baseChipValue + (run.rankBonusChips[card.rank] ?: 0)).toInt())
                }
            }
        }
        val prePositions = cardPositions.toMap()
        val (nextRun, breakdown, nextMeta) = SolitaireRoguelikeEngine.submitScoreHand(run, meta)
        val newlyUnlocked = (nextMeta.unlockedAchievements - meta.unlockedAchievements).toList()
        perkPulseTick++
        lastScorePopup = "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)}" to perkPulseTick
        val evalSteps = buildEvalSteps(scoreTrace, breakdown)
        if (!instantSkipEval) {
            evalPreSubmitRun = run
            evalPlayback = EvalPlaybackSnapshot(
                tick = perkPulseTick,
                triggeredPerks = breakdown.triggeredPerks,
                cardChips = chipMap,
                cardPositions = prePositions,
                steps = evalSteps,
                finalBaseChips = breakdown.baseChips,
                finalBonusMult = breakdown.bonusMult,
                finalTotalScore = breakdown.totalScore,
                scoreBeforeEval = run.currentScore
            )
        }
        val stepLabels = listOf(
            "底分 ${SolitaireRoguelikeEngine.formatScore(breakdown.baseChips)}",
            "倍率 ${SolitaireRoguelikeEngine.formatMult(breakdown.bonusMult)}x",
            "总分 +${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)}"
        )
        scoreStepSequence = stepLabels to perkPulseTick
        val (dailyMeta, claimedGoals) = SolitaireRoguelikeEngine.applyDailyGoalRewards(nextRun, nextMeta)
        run = nextRun
        meta = dailyMeta
        selection = null
        selectedHoldIndex = null
        persistRun(nextRun)
        persistMeta(dailyMeta)
        notifyAchievements(newlyUnlocked)
        if (claimedGoals.isNotEmpty() && newlyUnlocked.isEmpty()) {
            val bonus = claimedGoals.sumOf { it.rewardCoins }
            achievementToastText = "今日目标达成：${claimedGoals.first().title} (+$bonus XP)"
        }
        if (instantSkipEval) {
            scoringBanner = "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)} 分！"
        }
        sfxPlayer.play(SolitaireSfx.SCORE)
        val targetRoute = when (nextRun.phase) {
            SolitaireRoguelikeEngine.Phase.SHOP ->
                if (nextRun.lastStageReward != null) SolitaireRoute.STAGE_CLEAR else SolitaireRoute.SHOP
            SolitaireRoguelikeEngine.Phase.GAME_OVER -> SolitaireRoute.GAME_OVER
            else -> null
        }
        if (targetRoute != null) {
            if (instantSkipEval) {
                route = targetRoute
            } else {
                pendingPhaseRoute = targetRoute
            }
        }
            }
        }
    }

    BackHandler {
        when {
            newlyUnlockedPerk != null -> newlyUnlockedPerk = null
            showProfileDialog -> showProfileDialog = false
            showDeckViewer -> showDeckViewer = false
            inspectedPerk != null -> {
                inspectedPerk = null
                inspectedShopOfferId = null
            }
            showScoreDetail -> showScoreDetail = false
            showStageInfo -> showStageInfo = false
            showRedrawConfirm -> showRedrawConfirm = false
            showFinalSubmitConfirm -> showFinalSubmitConfirm = false
            showMusicDialog -> showMusicDialog = false
            showThemeDialog -> showThemeDialog = false
            showGlossary -> showGlossary = false
            showRules -> showRules = false
            showPauseMenu -> showPauseMenu = false
            route == SolitaireRoute.COLLECTION -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.SOLIDEX || route == SolitaireRoute.UPGRADES || route == SolitaireRoute.ACHIEVEMENTS -> route = previousRoute
            route == SolitaireRoute.SETUP -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.CLASSIC -> {
                persistClassicState(classicState)
                route = SolitaireRoute.LOBBY
            }
            route == SolitaireRoute.TABLE -> showPauseMenu = true
            route == SolitaireRoute.STAGE_CLEAR -> {
                val mustChooseHonor = run.honorCleared18 && !run.isEndless && run.lastStageReward?.stage == SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE
                if (!mustChooseHonor) route = SolitaireRoute.SHOP
            }
            route == SolitaireRoute.SHOP -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.GAME_OVER -> route = SolitaireRoute.LOBBY
            else -> onBack()
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalSolitaireReduceMotion provides reducedVfx
    ) {
    SolitaireTabletopBackground(
        theme = tableTheme,
        stage = run.stage,
        isDark = isDark,
        showWatermark = route == SolitaireRoute.TABLE,
        reduceMotion = reducedVfx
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
                            route = when {
                                run.phase == SolitaireRoguelikeEngine.Phase.SHOP &&
                                    run.honorCleared18 && !run.isEndless && run.lastStageReward?.stage == SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE ->
                                    SolitaireRoute.STAGE_CLEAR
                                run.phase == SolitaireRoguelikeEngine.Phase.SHOP -> SolitaireRoute.SHOP
                                run.phase == SolitaireRoguelikeEngine.Phase.GAME_OVER -> SolitaireRoute.GAME_OVER
                                else -> SolitaireRoute.TABLE
                            }
                        },
                        onNewRun = { navigate(SolitaireRoute.SETUP) },
                        onDaily = { startFreshRun(selectedDeck, isDaily = true) },
                        onOpenSolidex = { navigate(SolitaireRoute.SOLIDEX) },
                        onOpenCollection = { navigate(SolitaireRoute.COLLECTION) },
                        hasUnseenCollection = recentlyDiscoveredPerks.isNotEmpty(),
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
                        reduceMotion = reducedVfx,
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
                            if (classicState.won) return@SolitaireClassicScene
                            classicUndoStack.lastOrNull()?.let { prev ->
                                val restored = prev.copy(elapsedSec = classicState.elapsedSec)
                                classicState = restored
                                classicUndoStack = classicUndoStack.dropLast(1)
                                persistClassicState(restored)
                            }
                        },
                        onNewGame = { drawCount ->
                            val abandoned = !classicState.won && classicState.moves > 0
                            val fresh = ClassicSolitaireEngine.newGame(drawCount = drawCount)
                            classicUndoStack = emptyList()
                            classicState = fresh
                            val nextStats = classicStats.copy(
                                gamesPlayed = classicStats.gamesPlayed + 1,
                                currentStreak = if (abandoned) 0 else classicStats.currentStreak
                            )
                            classicStats = nextStats
                            persistClassicState(fresh)
                            persistClassicStats(nextStats)
                        },
                        onWinRecorded = { wonState ->
                            classicUndoStack = emptyList()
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
                        onBack = {
                            persistClassicState(classicState)
                            route = SolitaireRoute.LOBBY
                        },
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
                        customSeed = customSeedInput,
                        onCustomSeedChange = { customSeedInput = it },
                        onStart = { startFreshRun(selectedDeck, isDaily = false) },
                        onStartDaily = { startFreshRun(selectedDeck, isDaily = true) },
                        onStartClassic = { navigate(SolitaireRoute.CLASSIC) },
                        classicWins = classicStats.wins,
                        onBack = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.TABLE -> SolitaireTableScene(
                        run = evalPreSubmitRun ?: run,
                        cardBackColor = resolvedBackColor,
                        selection = selection,
                        compactStacks = compactStacks,
                        fastMode = fastMode,
                        lastItemCast = lastItemCast,
                        perkPulseTick = perkPulseTick,
                        lastScorePopup = lastScorePopup,
                        onToggleCompact = { compactStacks = !compactStacks },
                        onDrawCard = {
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val wasEmpty = run.stock.isEmpty() && run.waste.size > 1
                            val cannotDrawMore = run.stock.isEmpty() && run.waste.size <= 1
                            val next = SolitaireRoguelikeEngine.drawCard(run)
                            if (cannotDrawMore || (wasEmpty && next == run)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = when {
                                    run.stock.isEmpty() && run.waste.isEmpty() -> "牌库与弃牌堆已空"
                                    run.stock.isEmpty() && run.waste.size == 1 -> "牌库已空，无需重洗"
                                    else -> "金币不足"
                                }
                            } else {
                                markGuideDone(SolitaireGuideStep.DRAW)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(if (wasEmpty) SolitaireSfx.SHUFFLE else SolitaireSfx.DEAL)
                                selection = null
                                run = next
                                persistRun(next)
                            }
                        },
                        onSelectWasteIndex = { wIdx ->
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val wasSame = selection?.fromWaste == true &&
                                (selection?.wasteIndex == wIdx || (selection?.wasteIndex == -1 && wIdx == run.waste.lastIndex))
                            val pickedCard = run.waste.getOrNull(wIdx)
                            if (wasSame && pickedCard != null) {
                                val bestCol = (0 until 6)
                                    .filter { it != run.lockedColumnIndex && SolitaireRoguelikeEngine.canAutoStackOn(pickedCard, run.tableau[it].lastOrNull(), run.allPerks, run.activeChallenges) }
                                    .sortedByDescending { run.tableau[it].size }
                                    .firstOrNull()
                                if (bestCol != null) {
                                    val sel = SolitaireRoguelikeEngine.Selection(fromWaste = true, wasteIndex = wIdx)
                                    val moved = SolitaireRoguelikeEngine.moveSelection(run, sel, bestCol)
                                    if (moved != null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sfxPlayer.play(SolitaireSfx.STACK)
                                        run = moved
                                        selection = null
                                        persistRun(moved)
                                    } else {
                                        selection = null
                                    }
                                } else {
                                    selection = null
                                }
                            } else if (pickedCard != null) {
                                markGuideDone(SolitaireGuideStep.DRAW)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedHoldIndex = null
                                selection = SolitaireRoguelikeEngine.Selection(fromWaste = true, wasteIndex = wIdx)
                            } else {
                                selection = null
                            }
                        },
                        onSelectWaste = {
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val wasWaste = selection?.fromWaste == true
                            if (wasWaste) {
                                val wasteCard = run.waste.lastOrNull()
                                val bestCol = if (wasteCard != null) {
                                    (0 until 6)
                                        .filter { it != run.lockedColumnIndex && SolitaireRoguelikeEngine.canAutoStackOn(wasteCard, run.tableau[it].lastOrNull(), run.allPerks, run.activeChallenges) }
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
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val curSel = selection
                            val curHold = selectedHoldIndex
                            val isLockedCol = run.lockedColumnIndex == colIdx
                            if (isLockedCol) {
                                rejectedColIndex = colIdx
                                rejectedColTick++
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                return@SolitaireTableScene
                            }
                            if (curHold != null) {
                                val movedFromHold = SolitaireRoguelikeEngine.retrieveFromHold(run, curHold, colIdx)
                                if (movedFromHold != null) {
                                    markGuideDone(SolitaireGuideStep.STACK)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.STACK)
                                    selectedHoldIndex = null
                                    selection = null
                                    run = movedFromHold
                                    persistRun(movedFromHold)
                                    return@SolitaireTableScene
                                } else {
                                    rejectedColIndex = colIdx
                                    rejectedColTick++
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.ERROR)
                                    selectedHoldIndex = null
                                }
                            }
                            if (curSel == null) {
                                if (rowIdx != null && SolitaireRoguelikeEngine.isMovableStack(run.tableau[colIdx], rowIdx, run.allPerks, run.activeChallenges)) {
                                    val tapSel = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = colIdx, startRow = rowIdx)
                                    val srcCard = run.tableau[colIdx].getOrNull(rowIdx)
                                    // Smart single-tap auto-move to the best legal target column (prefers non-empty stacks)
                                    val bestCol = if (srcCard != null) {
                                        (0 until 6)
                                            .filter { it != colIdx && it != run.lockedColumnIndex && SolitaireRoguelikeEngine.canAutoStackOn(srcCard, run.tableau[it].lastOrNull(), run.allPerks, run.activeChallenges) }
                                            .sortedByDescending { run.tableau[it].size }
                                            .firstOrNull()
                                    } else null
                                    val smartMoved = if (bestCol != null) SolitaireRoguelikeEngine.moveSelection(run, tapSel, bestCol) else null
                                    if (smartMoved != null) {
                                        markGuideDone(SolitaireGuideStep.STACK)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sfxPlayer.play(SolitaireSfx.STACK)
                                        selection = null
                                        run = smartMoved
                                        persistRun(smartMoved)
                                    } else {
                                        markGuideDone(SolitaireGuideStep.DRAW)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selection = tapSel
                                    }
                                } else if (rowIdx != null) {
                                    rejectedColIndex = colIdx
                                    rejectedColTick++
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.ERROR)
                                }
                            } else if (!curSel.fromWaste && curSel.colIndex == colIdx && (rowIdx == null || curSel.startRow == rowIdx)) {
                                selection = null
                            } else {
                                val moved = SolitaireRoguelikeEngine.moveSelection(run, curSel, colIdx)
                                if (moved != null) {
                                    markGuideDone(SolitaireGuideStep.STACK)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.STACK)
                                    selection = null
                                    run = moved
                                    persistRun(moved)
                                } else if (rowIdx != null && SolitaireRoguelikeEngine.isMovableStack(run.tableau[colIdx], rowIdx, run.allPerks, run.activeChallenges)) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selection = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = colIdx, startRow = rowIdx)
                                } else {
                                    rejectedColIndex = colIdx
                                    rejectedColTick++
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    sfxPlayer.play(SolitaireSfx.ERROR)
                                    selection = null
                                }
                            }
                        },
                        onOpenScoreDetail = { showScoreDetail = true },
                        onOpenStageInfo = { showStageInfo = true },
                        onDrawMysteryCard = {
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            SolitaireRoguelikeEngine.drawMysteryActiveCard(run)?.let { (drawnState, drawnItem) ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(SolitaireSfx.BUY)
                                run = drawnState
                                persistRun(drawnState)
                                scoringBanner = "盲抽获得「${drawnItem.title}」，拖动到明牌即可施放"
                            } ?: run {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                val need = SolitaireRoguelikeEngine.mysteryCardDrawCost(run)
                                scoringBanner = "金币不足，抽取神秘主动卡需 $need 金币"
                            }
                        },
                        onUseItem = { item ->
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val currentStock = run.items[item] ?: 0
                            if (item in SolitaireRoguelikeEngine.SWITCHER_TYPES && currentStock <= 0 && selection == null) {
                                val bought = SolitaireRoguelikeEngine.buySwitcherOnTable(run, item)
                                if (bought != null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    sfxPlayer.play(SolitaireSfx.BUY)
                                    run = bought
                                    persistRun(bought)
                                    scoringBanner = "已购买「${item.title}」，拖动到明牌即可施放"
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sfxPlayer.play(SolitaireSfx.ERROR)
                                    scoringBanner = "金币不足，「${item.shortTitle}」需 ${SolitaireRoguelikeEngine.switcherCoinCost(run, item)} 金币"
                                }
                                return@SolitaireTableScene
                            }
                            val curSel = selection ?: if (item != SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE && run.waste.isNotEmpty()) {
                                SolitaireRoguelikeEngine.Selection(fromWaste = true)
                            } else null
                            val targetCardId = when {
                                curSel?.fromWaste == true -> SolitaireRoguelikeEngine.resolveWasteIndex(run, curSel)?.let { run.waste[it].id }
                                curSel != null && curSel.colIndex in run.tableau.indices ->
                                    run.tableau[curSel.colIndex].getOrNull(curSel.startRow)?.id
                                else -> null
                            }
                            val res = SolitaireRoguelikeEngine.useItemOnCard(run, item, curSel)
                            if (res != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) SolitaireSfx.SHUFFLE else SolitaireSfx.ITEM)
                                if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                } else {
                                }
                                if (targetCardId != null) {
                                    itemCastTick++
                                    lastItemCast = Triple(item, targetCardId, itemCastTick)
                                }
                                if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE ||
                                    item == SolitaireRoguelikeEngine.PowerItemType.BURN_CARD
                                ) {
                                    selection = null
                                }
                                run = res
                                persistRun(res)
                                scoringBanner = "已使用「${item.shortTitle}」"
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                val stock = run.items[item] ?: 0
                                val rejectReason = SolitaireRoguelikeEngine.itemSelectionRejectionReason(run, item, curSel)
                                scoringBanner = when {
                                    item in SolitaireRoguelikeEngine.SWITCHER_TYPES &&
                                        !SolitaireRoguelikeEngine.canUseSwitcher(run, item) ->
                                        "金币不足，「${item.shortTitle}」需 ${SolitaireRoguelikeEngine.switcherCoinCost(run, item)} 金币"
                                    item !in SolitaireRoguelikeEngine.SWITCHER_TYPES && stock <= 0 ->
                                        "「${item.title}」库存不足，可在商店购买补货"
                                    item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE -> "当前没有可洗牌的卡牌"
                                    item == SolitaireRoguelikeEngine.PowerItemType.BURN_CARD &&
                                        run.masterDeck.isNotEmpty() && run.masterDeck.size <= 6 ->
                                        "牌库至少需保留 6 张牌，无法继续焚毁"
                                    rejectReason != null -> rejectReason
                                    else -> "请先选中一张牌或翻开牌堆，再使用「${item.shortTitle}」"
                                }
                            }
                        },
                        onUseItemAtSelection = { item, targetSel ->
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val targetCardId = when {
                                targetSel?.fromWaste == true -> SolitaireRoguelikeEngine.resolveWasteIndex(run, targetSel)?.let { run.waste[it].id }
                                targetSel != null && targetSel.colIndex in run.tableau.indices ->
                                    run.tableau[targetSel.colIndex].getOrNull(targetSel.startRow)?.id
                                else -> null
                            }
                            val res = SolitaireRoguelikeEngine.useItemOnCard(run, item, targetSel)
                            if (res != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) SolitaireSfx.SHUFFLE else SolitaireSfx.ITEM)
                                if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                } else {
                                }
                                if (targetCardId != null) {
                                    itemCastTick++
                                    lastItemCast = Triple(item, targetCardId, itemCastTick)
                                }
                                selection = null
                                run = res
                                persistRun(res)
                                scoringBanner = "已使用「${item.shortTitle}」"
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                val rejectReason = SolitaireRoguelikeEngine.itemSelectionRejectionReason(run, item, targetSel)
                                scoringBanner = when {
                                    item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE -> "当前没有可洗牌的卡牌"
                                    rejectReason != null -> rejectReason
                                    else -> "无法对该牌使用「${item.shortTitle}」"
                                }
                            }
                        },
                        onInspectPerk = { perk ->
                            markGuideDone(SolitaireGuideStep.PERKS)
                            inspectedPerk = perk
                            inspectedPerkCanSell = true
                            inspectedPerkUnlocked = true
                            inspectedPerkPool = run.allPerks
                            inspectedPerkIndex = run.allPerks.indexOf(perk).coerceAtLeast(0)
                            inspectedShopOfferId = null
                        },
                        onSellPerk = { perk ->
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val refund = (perk.cost / 2).coerceAtLeast(2)
                            val sold = SolitaireRoguelikeEngine.sellPerk(run, perk, meta)
                            if (sold != null) {
                                sfxPlayer.play(SolitaireSfx.SELL)
                                run = sold
                                persistRun(sold)
                                val (achMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(sold, meta)
                                if (achMeta != meta) {
                                    meta = achMeta
                                    persistMeta(achMeta)
                                    notifyAchievements(newlyUnlocked)
                                }
                                scoringBanner = "已出售「${perk.title}」+$refund 金币"
                            } else if (perk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "请先出售其他技能腾出槽位后再出售扩容腰包"
                            } else if (perk == SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "请先取出暂存格中的牌后再出售暂存扩容"
                            }
                        },
                        onToggleFast = {
                            fastMode = !fastMode
                            prefs.edit().putBoolean(KEY_SOLITAIRE_FAST_MODE, fastMode).apply()
                        },
                        onSubmit = {
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val preview = SolitaireRoguelikeEngine.calculateScorePreview(run)
                            val canSubmit = preview.totalScore > 0.0
                            if (canSubmit) {
                                val willClearNow = run.targetScore > 0.0 && (run.currentScore + preview.totalScore) >= run.targetScore
                                if (run.handsLeft <= 1 && !willClearNow) {
                                    showFinalSubmitConfirm = true
                                } else {
                                    executeSubmitHand()
                                }
                            } else if (run.handsLeft <= 1) {
                                showRedrawConfirm = true
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.SHUFFLE)
                                val (redrawn, nextMeta) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(run, meta)
                                run = redrawn
                                meta = nextMeta
                                selection = null
                                selectedHoldIndex = null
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
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val curSel = selection
                            if (curSel != null) {
                                when {
                                    run.holdCards.size >= run.maxHoldSlots -> {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sfxPlayer.play(SolitaireSfx.ERROR)
                                        scoringBanner = "暂存槽已满（${run.holdCards.size}/${run.maxHoldSlots}）"
                                    }
                                    !SolitaireRoguelikeEngine.canMoveToHold(run, curSel) -> {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sfxPlayer.play(SolitaireSfx.ERROR)
                                        scoringBanner = "暂存槽仅支持单张顶牌"
                                    }
                                    else -> {
                                        val moved = SolitaireRoguelikeEngine.moveToHold(run, curSel)
                                        if (moved != null) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            sfxPlayer.play(SolitaireSfx.STACK)
                                            selection = null
                                            selectedHoldIndex = null
                                            run = moved
                                            persistRun(moved)
                                        }
                                    }
                                }
                            } else if (run.holdCards.isNotEmpty()) {
                                selection = null
                                val cur = selectedHoldIndex
                                // Single-tap quick auto-place when 1 card is held (or tapping the already-selected held card)
                                val autoIdx = when {
                                    cur != null && cur in run.holdCards.indices -> cur
                                    run.holdCards.size == 1 -> 0
                                    else -> null
                                }
                                val autoCol = autoIdx?.let { SolitaireRoguelikeEngine.findAutoTargetForHold(run, it) }
                                if (autoIdx != null && autoCol != null) {
                                    val moved = SolitaireRoguelikeEngine.retrieveFromHold(run, autoIdx, autoCol)
                                    if (moved != null) {
                                        markGuideDone(SolitaireGuideStep.STACK)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sfxPlayer.play(SolitaireSfx.STACK)
                                        selectedHoldIndex = null
                                        run = moved
                                        persistRun(moved)
                                        return@SolitaireTableScene
                                    }
                                }
                                selectedHoldIndex = when {
                                    cur == null -> 0
                                    cur + 1 < run.holdCards.size -> cur + 1
                                    else -> null
                                }
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onHoldDragToCol = { holdIdx, targetCol ->
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val moved = SolitaireRoguelikeEngine.retrieveFromHold(run, holdIdx, targetCol)
                            if (moved != null) {
                                markGuideDone(SolitaireGuideStep.STACK)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.STACK)
                                selectedHoldIndex = null
                                selection = null
                                run = moved
                                persistRun(moved)
                            } else {
                                rejectedColIndex = targetCol
                                rejectedColTick++
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                            }
                        },
                        onDirectMove = { sel, dstCol ->
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val moved = SolitaireRoguelikeEngine.moveSelection(run, sel, dstCol)
                            if (moved != null) {
                                markGuideDone(SolitaireGuideStep.STACK)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.STACK)
                                selection = null
                                run = moved
                                persistRun(moved)
                            } else {
                                rejectedColIndex = dstCol
                                rejectedColTick++
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                            }
                        },
                        cardPositions = cardPositions,
                        scoreStepSequence = scoreStepSequence,
                        evalPlayback = evalPlayback,
                        reduceMotion = reducedVfx,
                        vfxEnabled = vfxEnabled,
                        onReorderPerk = { fromIdx, toIdx ->
                            if (evalPlayback != null || pendingPhaseRoute != null) return@SolitaireTableScene
                            val reordered = SolitaireRoguelikeEngine.reorderPerk(run, fromIdx, toIdx)
                            if (reordered.perks != run.perks) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.DEAL, 1.15f)
                                run = reordered
                                persistRun(reordered)
                            }
                        },
                        shouldPlayDealIntro = seenDealStageKey != "${run.runSeedCode}_${run.stage}",
                        onDealIntroPlayed = { seenDealStageKey = "${run.runSeedCode}_${run.stage}" },
                        shouldPlayBossIntro = run.activeChallenges.isNotEmpty() && seenBossIntroKey != "${run.runSeedCode}_${run.stage}",
                        onBossIntroPlayed = { seenBossIntroKey = "${run.runSeedCode}_${run.stage}" },
                        rejectedColIndex = rejectedColIndex,
                        rejectedColTick = rejectedColTick,
                        onPlaySfx = { sfx, pitch -> sfxPlayer.play(sfx, pitch) },
                        onPlaybackFinished = {
                            lastScorePopup = null
                            scoreStepSequence = null
                            evalPlayback = null
                            evalPreSubmitRun = null
                            val nextRoute = pendingPhaseRoute
                            if (nextRoute != null) {
                                showPauseMenu = false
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
                            val showVictoryChoice = run.honorCleared18 && !run.isEndless && reward.stage == SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE
                            val nextPreview = SolitaireRoguelikeEngine.previewNextStage(run)
                            val nextBossChallenges = listOfNotNull(nextPreview.kingChallenge) + nextPreview.extraKingChallenges
                            SolitaireStageClearScene(
                                reward = reward,
                                totalCoins = run.coins,
                                fastMode = fastMode,
                                reduceMotion = reducedVfx,
                                showStage18VictoryChoice = showVictoryChoice,
                                nextChallenges = nextBossChallenges,
                                onClaim = {
                                    sfxPlayer.play(SolitaireSfx.BUY)
                                    route = SolitaireRoute.SHOP
                                },
                                onFinishHonor = {
                                    val prevAch = meta.unlockedAchievements
                                    val (finished, honorMeta) = SolitaireRoguelikeEngine.finishHonorRun(run, meta)
                                    val newlyUnlocked = (honorMeta.unlockedAchievements - prevAch).toList()
                                    val (finalMeta, claimedGoals) = SolitaireRoguelikeEngine.applyDailyGoalRewards(finished, honorMeta)
                                    run = finished
                                    meta = finalMeta
                                    persistRun(finished)
                                    persistMeta(finalMeta)
                                    notifyAchievements(newlyUnlocked)
                                    if (claimedGoals.isNotEmpty() && newlyUnlocked.isEmpty()) {
                                        val bonus = claimedGoals.sumOf { it.rewardCoins }
                                        achievementToastText = "今日目标达成：${claimedGoals.first().title} (+$bonus XP)"
                                    }
                                    sfxPlayer.play(SolitaireSfx.CLEAR)
                                    route = SolitaireRoute.GAME_OVER
                                },
                                onContinueEndless = {
                                    val endlessRun = SolitaireRoguelikeEngine.continueEndless(run)
                                    run = endlessRun
                                    persistRun(endlessRun)
                                    sfxPlayer.play(SolitaireSfx.BUY)
                                    route = SolitaireRoute.SHOP
                                },
                                onPlaySfx = { sfx -> sfxPlayer.play(sfx) }
                            )
                        } else {
                            LaunchedEffect(Unit) { route = SolitaireRoute.SHOP }
                        }
                    }

                    SolitaireRoute.SHOP -> SolitaireShopScene(
                        run = run,
                        themeAccentBase = tableTheme.resolveForStage(run.stage).bottom,
                        cardBackColor = resolvedBackColor,
                        fastMode = fastMode,
                        reduceMotion = reducedVfx,
                        onReorderPerk = { fromIdx, toIdx ->
                            val reordered = SolitaireRoguelikeEngine.reorderPerk(run, fromIdx, toIdx)
                            if (reordered != run) {
                                sfxPlayer.play(SolitaireSfx.DEAL, 1.15f)
                                run = reordered
                                persistRun(reordered)
                            }
                        },
                        onChooseCrownBlessing = { blessing ->
                            val updated = SolitaireRoguelikeEngine.chooseCrownBlessing(run, blessing)
                            if (updated != run) {
                                sfxPlayer.play(SolitaireSfx.CLEAR)
                                run = updated
                                persistRun(updated)
                                scoringBanner = "已获得王冠祝福「${blessing.title}」"
                            }
                        },
                        onBuy = { offerId ->
                            SolitaireRoguelikeEngine.buyOffer(run, offerId)?.let { bought ->
                                markGuideDone(SolitaireGuideStep.SHOP)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.BUY)
                                val newPerks = bought.allPerks.filter { it !in meta.discoveredPerks }
                                val finalBought = if (newPerks.isNotEmpty()) {
                                    bought.copy(runDiscoveredPerks = bought.runDiscoveredPerks + newPerks)
                                } else bought
                                run = finalBought
                                persistRun(finalBought)
                                if (newPerks.isNotEmpty()) {
                                    newlyUnlockedPerk = newPerks.first()
                                    updateRecentlyDiscovered(recentlyDiscoveredPerks + newPerks)
                                }
                                // Record newly discovered perk & evaluate achievements with reward tokens
                                val discovered = meta.discoveredPerks + bought.allPerks
                                val baseMeta = if (discovered.size != meta.discoveredPerks.size) {
                                    meta.copy(discoveredPerks = discovered)
                                } else meta
                                val (achMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(bought, baseMeta)
                                val (rewardedMeta, claimedGoals) = SolitaireRoguelikeEngine.applyDailyGoalRewards(bought, achMeta)
                                if (rewardedMeta != meta) {
                                    meta = rewardedMeta
                                    persistMeta(rewardedMeta)
                                    notifyAchievements(newlyUnlocked)
                                    if (claimedGoals.isNotEmpty() && newlyUnlocked.isEmpty()) {
                                        val bonus = claimedGoals.sumOf { it.rewardCoins }
                                        achievementToastText = "今日目标达成：${claimedGoals.first().title} (+$bonus XP)"
                                    }
                                }
                            }
                        },
                        onBuyAndAttachToDeck = { offerId, targetCardId ->
                            val offer = run.shopOffers.firstOrNull { it.id == offerId }
                            val targetCard = run.masterDeck.firstOrNull { it.id == targetCardId }
                                ?: (run.stock + run.waste + run.holdCards + run.tableau.flatten()).firstOrNull { it.id == targetCardId }
                            SolitaireRoguelikeEngine.buyOfferAndAttachToDeckCard(run, offerId, targetCardId)?.let { stamped ->
                                markGuideDone(SolitaireGuideStep.SHOP)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(SolitaireSfx.BUY)
                                run = stamped
                                persistRun(stamped)
                                val itemTitle = offer?.item?.title ?: "强化"
                                val cardLabel = targetCard?.let { c ->
                                    if (c.wild) "* 百搭牌" else "${c.suit.symbol}${c.rankLabel}"
                                } ?: "目标牌"
                                scoringBanner = "已将「$itemTitle」永久印刻至 $cardLabel"
                                val (achMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(stamped, meta)
                                val (rewardedMeta, claimedGoals) = SolitaireRoguelikeEngine.applyDailyGoalRewards(stamped, achMeta)
                                if (rewardedMeta != meta) {
                                    meta = rewardedMeta
                                    persistMeta(rewardedMeta)
                                    notifyAchievements(newlyUnlocked)
                                    if (claimedGoals.isNotEmpty() && newlyUnlocked.isEmpty()) {
                                        val bonus = claimedGoals.sumOf { it.rewardCoins }
                                        achievementToastText = "今日目标达成：${claimedGoals.first().title} (+$bonus XP)"
                                    }
                                }
                            } ?: run {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "附着失败，请确认金币充足"
                            }
                        },
                        onReroll = {
                            SolitaireRoguelikeEngine.rerollShop(run)?.let { rerolled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.SHUFFLE)
                                run = rerolled
                                persistRun(rerolled)
                            } ?: run {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "金币不足，刷新需要 ${run.rerollCost} 金币"
                            }
                        },
                        onPlaySfx = { sfx -> sfxPlayer.play(sfx) },
                        onShowBanner = { msg -> scoringBanner = msg },
                        onApplyPackRun = { nextRun, sfx ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            sfxPlayer.play(sfx)
                            val newPerks = nextRun.allPerks.filter { it !in meta.discoveredPerks }
                            val finalPackRun = if (newPerks.isNotEmpty()) {
                                nextRun.copy(runDiscoveredPerks = nextRun.runDiscoveredPerks + newPerks)
                            } else nextRun
                            run = finalPackRun
                            persistRun(finalPackRun)
                            if (newPerks.isNotEmpty()) {
                                newlyUnlockedPerk = newPerks.first()
                                updateRecentlyDiscovered(recentlyDiscoveredPerks + newPerks)
                            }
                            val discovered = meta.discoveredPerks + nextRun.allPerks
                            val baseMeta = if (discovered.size != meta.discoveredPerks.size) {
                                meta.copy(discoveredPerks = discovered)
                            } else meta
                            val (achMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(nextRun, baseMeta)
                            val (rewardedMeta, claimedGoals) = SolitaireRoguelikeEngine.applyDailyGoalRewards(nextRun, achMeta)
                            if (rewardedMeta != meta) {
                                meta = rewardedMeta
                                persistMeta(rewardedMeta)
                                notifyAchievements(newlyUnlocked)
                                if (claimedGoals.isNotEmpty() && newlyUnlocked.isEmpty()) {
                                    val bonus = claimedGoals.sumOf { it.rewardCoins }
                                    achievementToastText = "今日目标达成：${claimedGoals.first().title} (+$bonus XP)"
                                }
                            }
                        },
                        onInspectPerk = { perk ->
                            inspectedPerk = perk
                            inspectedPerkCanSell = true
                            inspectedPerkUnlocked = true
                            inspectedShopOfferId = null
                            inspectedPerkPool = run.allPerks
                            inspectedPerkIndex = run.allPerks.indexOf(perk).coerceAtLeast(0)
                        },
                        onInspectOfferPerk = { offer ->
                            offer.perk?.let { perk ->
                                inspectedPerk = perk
                                inspectedPerkCanSell = false
                                inspectedPerkUnlocked = true
                                inspectedShopOfferId = offer.id
                                inspectedPerkPool = emptyList()
                                inspectedPerkIndex = 0
                            }
                        },
                        onNextStage = {
                            val next = SolitaireRoguelikeEngine.advanceToNextStage(run)
                            if (next.phase == SolitaireRoguelikeEngine.Phase.PLAYING) {
                                selection = null
                                selectedHoldIndex = null
                                run = next
                                persistRun(next)
                                route = SolitaireRoute.TABLE
                            }
                        },
                        onSkipStage = {
                            val skipBonus = SolitaireRoguelikeEngine.skipStageRewardCoins(run.stage + 1)
                            SolitaireRoguelikeEngine.skipToNextStage(run)?.let { skipped ->
                                sfxPlayer.play(SolitaireSfx.BUY)
                                selection = null
                                selectedHoldIndex = null
                                run = skipped
                                persistRun(skipped)
                                val (achMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(skipped, meta)
                                val (rewardedMeta, claimedGoals) = SolitaireRoguelikeEngine.applyDailyGoalRewards(skipped, achMeta)
                                if (rewardedMeta != meta) {
                                    meta = rewardedMeta
                                    persistMeta(rewardedMeta)
                                    notifyAchievements(newlyUnlocked)
                                    if (claimedGoals.isNotEmpty() && newlyUnlocked.isEmpty()) {
                                        val bonus = claimedGoals.sumOf { it.rewardCoins }
                                        achievementToastText = "今日目标达成：${claimedGoals.first().title} (+$bonus XP)"
                                    }
                                }
                                scoringBanner = "已跳过普通关 +$skipBonus 金币！"
                                route = SolitaireRoute.TABLE
                            }
                        },
                        onSellPerk = { perk ->
                            val sold = SolitaireRoguelikeEngine.sellPerk(run, perk, meta)
                            if (sold != null) {
                                val refund = (perk.cost / 2).coerceAtLeast(2)
                                sfxPlayer.play(SolitaireSfx.SELL)
                                run = sold
                                persistRun(sold)
                                val (achMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(sold, meta)
                                if (achMeta != meta) {
                                    meta = achMeta
                                    persistMeta(achMeta)
                                    notifyAchievements(newlyUnlocked)
                                }
                                scoringBanner = "已出售 ${perk.title} +$refund 金币"
                            } else if (perk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "请先出售其他技能腾出槽位后再出售扩容腰包"
                            } else if (perk == SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "请先取出暂存格中的牌后再出售暂存扩容"
                            }
                        },
                        onOpenDeckViewer = { showDeckViewer = true },
                        onBackToLobby = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.GAME_OVER -> SolitaireGameOverScene(
                        run = run,
                        meta = meta,
                        newlyDiscoveredPerks = run.runDiscoveredPerks,
                        onOpenSolidex = { navigate(SolitaireRoute.SOLIDEX) },
                        onRestart = { navigate(SolitaireRoute.SETUP) },
                        onOpenUpgrades = { navigate(SolitaireRoute.UPGRADES) },
                        onBackToLobby = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.COLLECTION -> SolitaireCollectionScene(
                        discoveredPerks = meta.discoveredPerks + run.allPerks,
                        meta = meta,
                        newPerkCount = recentlyDiscoveredPerks.size,
                        reduceMotion = reducedVfx,
                        onOpenPerkSolidex = { navigate(SolitaireRoute.SOLIDEX) },
                        onBack = { route = SolitaireRoute.LOBBY }
                    )

                    SolitaireRoute.SOLIDEX -> SolitaireSolidexScene(
                        discovered = meta.discoveredPerks + run.allPerks,
                        recentlyDiscovered = recentlyDiscoveredPerks,
                        reduceMotion = reducedVfx,
                        feltTopColor = tableTheme.resolveForStage(run.stage).top.let { c ->
                            val dim = if (isDark) 0.78f else 1f
                            Color(c.red * dim, c.green * dim, c.blue * dim, 1f)
                        },
                        onInspectPerk = { perk, pool ->
                            inspectedPerk = perk
                            inspectedPerkCanSell = false
                            inspectedPerkUnlocked = perk in (meta.discoveredPerks + run.allPerks)
                            updateRecentlyDiscovered(recentlyDiscoveredPerks - perk)
                            inspectedShopOfferId = null
                            inspectedPerkPool = pool
                            inspectedPerkIndex = pool.indexOf(perk).coerceAtLeast(0)
                        },
                        onClearAllNew = { updateRecentlyDiscovered(emptySet()) },
                        onBack = { route = previousRoute }
                    )

                    SolitaireRoute.UPGRADES -> SolitaireUpgradesScene(
                        meta = meta,
                        feltTopColor = tableTheme.resolveForStage(run.stage).top.let { c ->
                            val dim = if (isDark) 0.78f else 1f
                            Color(c.red * dim, c.green * dim, c.blue * dim, 1f)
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
            if (vfxEnabled && !reducedVfx) {
                SolitaireConfettiOverlay(triggerTick = celebrationTick, fastMode = fastMode, reduceMotion = reducedVfx)
            }

            // Contextual interactive first-time coach-mark banner
            val activeGuideStep: SolitaireGuideStep? = remember(
                route, completedGuides, selection, run.perks.size, run.tableau, run.waste,
                showPauseMenu, showRules, showGlossary, showScoreDetail, showStageInfo, inspectedPerk,
                showDeckViewer, showThemeDialog, showMusicDialog, showProfileDialog, showRestartConfirm, showRedrawConfirm, showFinalSubmitConfirm, evalPlayback
            ) {
                if (showPauseMenu || showRules || showGlossary || showScoreDetail || showStageInfo || inspectedPerk != null ||
                    showDeckViewer || showThemeDialog || showMusicDialog || showProfileDialog || showRestartConfirm || showRedrawConfirm || showFinalSubmitConfirm ||
                    evalPlayback != null || run.pendingCrownBlessings.isNotEmpty() || run.pendingPackChoices.isNotEmpty()
                ) {
                    null
                } else when (route) {
                    SolitaireRoute.SHOP -> if (SolitaireGuideStep.SHOP !in completedGuides) SolitaireGuideStep.SHOP else null
                    SolitaireRoute.TABLE -> {
                        val canSubmitNow = SolitaireRoguelikeEngine.calculateScorePreview(run).totalScore > 0.0
                        when {
                            SolitaireGuideStep.DRAW !in completedGuides -> SolitaireGuideStep.DRAW
                            selection != null && SolitaireGuideStep.STACK !in completedGuides -> SolitaireGuideStep.STACK
                            canSubmitNow && SolitaireGuideStep.SUBMIT !in completedGuides -> SolitaireGuideStep.SUBMIT
                            run.allPerks.isNotEmpty() && SolitaireGuideStep.PERKS !in completedGuides -> SolitaireGuideStep.PERKS
                            else -> null
                        }
                    }
                    else -> null
                }
            }
            activeGuideStep?.let { step ->
                SolitaireGuideSpotlightOverlay(
                    step = step,
                    reduceMotion = reducedVfx
                )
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

            // Achievement unlock toast banner (floating top overlay, above modal overlays)
            var lastAchievementToast by remember { mutableStateOf("") }
            if (achievementToastText != null) lastAchievementToast = achievementToastText!!
            AnimatedVisibility(
                visible = achievementToastText != null,
                enter = if (reducedVfx) fadeIn(tween(80)) else fadeIn(tween(150)) + slideInVertically(tween(180)) { -it / 2 },
                exit = if (reducedVfx) fadeOut(tween(80)) else fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 2 },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(152f)
                    .safeDrawingPadding()
                    .padding(top = 14.dp, start = 18.dp, end = 18.dp)
            ) {
                Row(
                    modifier = Modifier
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
                        text = lastAchievementToast,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolitaireGlowYellow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // "解锁新卡牌！" celebration overlay when a brand-new perk enters Solidex
            var lastNewlyUnlockedPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
            if (newlyUnlockedPerk != null) lastNewlyUnlockedPerk = newlyUnlockedPerk
            AnimatedVisibility(
                visible = newlyUnlockedPerk != null,
                enter = if (reducedVfx) fadeIn(tween(80)) else fadeIn(tween(180)) + scaleIn(tween(220), initialScale = 0.88f),
                exit = if (reducedVfx) fadeOut(tween(80)) else fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.92f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(62f)
            ) {
                val perk = lastNewlyUnlockedPerk ?: return@AnimatedVisibility
                Box(
                    modifier = Modifier
                        .solitairePressable(scaleDown = 0.96f) { newlyUnlockedPerk = null }
                        .shadow(22.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF212432), Color(0xFF141722))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(22.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        SolitaireGlowYellow.copy(alpha = 0.15f),
                                        Color.Transparent
                                    ),
                                    center = Offset(300f, 0f),
                                    radius = 380f
                                )
                            )
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 26.dp, vertical = 20.dp)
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
                        val newStampScale = remember(perk) { Animatable(if (reducedVfx) 1f else 1.9f) }
                        LaunchedEffect(perk, reducedVfx) {
                            if (reducedVfx) {
                                newStampScale.snapTo(1f)
                            } else {
                                newStampScale.snapTo(1.9f)
                                newStampScale.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 480f))
                            }
                        }
                        Box(modifier = Modifier.size(width = 76.dp, height = 104.dp)) {
                            SolitairePerkArtCard(
                                perk = perk,
                                unlocked = true,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 12.dp, y = (-8).dp)
                                    .graphicsLayer {
                                        scaleX = newStampScale.value
                                        scaleY = newStampScale.value
                                        rotationZ = -14f
                                    }
                                    .shadow(4.dp, RoundedCornerShape(6.dp))
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFEF3455))
                                    .border(1.2.dp, SolitaireGlowYellow, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "NEW!",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp
                                )
                            }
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

            // Floating toast pill (unified dark translucent glass style, always above overlays)
            var lastScoringBanner by remember { mutableStateOf("") }
            if (scoringBanner != null) lastScoringBanner = scoringBanner!!
            AnimatedVisibility(
                visible = scoringBanner != null,
                enter = if (reducedVfx) fadeIn(tween(80)) else fadeIn(tween(150)) + slideInVertically(tween(180)) { -it / 2 },
                exit = if (reducedVfx) fadeOut(tween(80)) else fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 2 },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(150f)
                    .safeDrawingPadding()
                    .padding(top = 64.dp, start = 16.dp, end = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.34f), spotColor = Color.Black.copy(alpha = 0.40f))
                        .clip(CircleShape)
                        .background(Color(0xE614171F))
                        .border(1.dp, SolitaireGlowYellow.copy(alpha = 0.45f), CircleShape)
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = lastScoringBanner,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Pause menu overlay (unified dark bottom sheet)
            AnimatedVisibility(
                visible = showPauseMenu,
                enter = fadeIn(tween(170)),
                exit = fadeOut(tween(140)),
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(110f)
            ) {
                SolitairePauseMenuOverlay(
                    fastMode = fastMode,
                    instantSkipEval = instantSkipEval,
                    onSelectScoringPace = { fast, skip ->
                        fastMode = fast
                        instantSkipEval = skip
                        prefs.edit()
                            .putBoolean(KEY_SOLITAIRE_FAST_MODE, fast)
                            .putBoolean(KEY_SOLITAIRE_INSTANT_SKIP_EVAL, skip)
                            .apply()
                    },
                    vfxEnabled = vfxEnabled,
                    reducedVfx = reducedVfx,
                    onSelectVisualMotion = { vfx, reduced ->
                        vfxEnabled = vfx
                        reducedVfx = reduced
                        prefs.edit()
                            .putBoolean(KEY_SOLITAIRE_VFX_ENABLED, vfx)
                            .putBoolean(KEY_SOLITAIRE_REDUCED_VFX, reduced)
                            .apply()
                    },
                    onResume = { showPauseMenu = false },
                    onOpenTheme = {
                        showPauseMenu = false
                        showThemeDialog = true
                    },
                    onOpenMusic = {
                        showPauseMenu = false
                        showMusicDialog = true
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

            // Full-screen Perk showcase overlay (rendered inside root Box so WindowInsets match edge-to-edge)
            var lastShownPerk by remember { mutableStateOf<SolitaireRoguelikeEngine.PerkId?>(null) }
            var lastInspectedFromShop by remember { mutableStateOf(false) }
            if (inspectedPerk != null) {
                lastShownPerk = inspectedPerk
                lastInspectedFromShop = inspectedShopOfferId != null &&
                    run.shopOffers.any { it.id == inspectedShopOfferId }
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
                var swipeDirection by remember { mutableStateOf(0) }
                var liveDragX by remember { mutableStateOf(0f) }
                val cardEnterScale = remember { Animatable(if (reducedVfx) 1f else 0.86f) }
                val cardSlideX = remember { Animatable(0f) }
                LaunchedEffect(perk, inspectedPerkIndex, reducedVfx) {
                    if (reducedVfx) {
                        cardEnterScale.snapTo(1f)
                        cardSlideX.snapTo(0f)
                        swipeDirection = 0
                    } else {
                        val dir = swipeDirection
                        swipeDirection = 0
                        cardEnterScale.snapTo(if (dir == 0) 0.86f else 0.92f)
                        cardSlideX.snapTo(dir * 64f)
                        launch {
                            cardSlideX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.76f,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        cardEnterScale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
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
                val swipePool = when {
                    activeShopOffer != null || lastInspectedFromShop -> emptyList()
                    inspectedPerkCanSell && run.allPerks.size > 1 -> run.allPerks
                    !inspectedPerkCanSell -> if (inspectedPerkPool.isNotEmpty()) inspectedPerkPool else SolitaireRoguelikeEngine.PerkId.entries
                    else -> emptyList()
                }
                val browseIdx = if (swipePool.isNotEmpty()) {
                    inspectedPerkIndex.takeIf { it in swipePool.indices && swipePool[it] == perk }
                        ?: swipePool.indexOf(perk).coerceAtLeast(0)
                } else 0
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xEE14161D))
                        .pointerInput(perk, browseIdx, swipePool, inspectedPerkCanSell, meta.discoveredPerks, run.allPerks) {
                            if (swipePool.size > 1) {
                                var totalDrag = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        totalDrag = 0f
                                        liveDragX = 0f
                                    },
                                    onHorizontalDrag = { _, dragAmount ->
                                        totalDrag += dragAmount
                                        if (!reducedVfx) {
                                            liveDragX = totalDrag.coerceIn(-90f, 90f)
                                        }
                                    },
                                    onDragCancel = {
                                        liveDragX = 0f
                                    },
                                    onDragEnd = {
                                        liveDragX = 0f
                                        val idx = browseIdx
                                        val threshold = 56.dp.toPx()
                                        if (idx in swipePool.indices && kotlin.math.abs(totalDrag) > threshold) {
                                            val nextIdx = if (totalDrag < 0f) {
                                                swipeDirection = 1
                                                (idx + 1) % swipePool.size
                                            } else {
                                                swipeDirection = -1
                                                (idx - 1 + swipePool.size) % swipePool.size
                                            }
                                            val nextPerk = swipePool[nextIdx]
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            inspectedPerkIndex = nextIdx
                                            inspectedPerk = nextPerk
                                            inspectedPerkUnlocked = inspectedPerkCanSell || nextPerk in (meta.discoveredPerks + run.allPerks)
                                            if (!inspectedPerkCanSell && nextPerk in recentlyDiscoveredPerks) {
                                                updateRecentlyDiscovered(recentlyDiscoveredPerks - nextPerk)
                                            }
                                        }
                                    }
                                )
                            }
                        }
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
                            translationX = cardSlideX.value + liveDragX * 0.45f
                            rotationZ = if (reducedVfx) 0f else (liveDragX / 90f) * 4.5f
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
                    val growthSpec = if (inspectedPerkUnlocked) SolitaireRoguelikeEngine.growthPerkSpec(perk) else null
                    val growthOwned = inspectedPerkCanSell || (inspectedShopOfferId == null && route != SolitaireRoute.SOLIDEX && perk in run.allPerks)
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
                        if (growthSpec != null) {
                            val multVal = if (growthOwned) {
                                SolitaireRoguelikeEngine.currentGrowthMult(run, perk)
                            } else {
                                growthSpec.first
                            }
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 12.dp, y = 12.dp)
                                    .shadow(12.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF1F2433), Color(0xFF111520))
                                        )
                                    )
                                    .border(1.2.dp, SolitaireGlowYellow.copy(alpha = 0.55f), CircleShape)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (growthOwned) "当前" else "初始",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = "${SolitaireRoguelikeEngine.formatMult(multVal)}x",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = SolitaireGlowYellow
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
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (inspectedPerkUnlocked) categoryColor else Color.White.copy(alpha = 0.14f)
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (inspectedPerkUnlocked) perk.category else "尚未发现",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        if (inspectedPerkUnlocked && (perk in run.powerCards || SolitaireRoguelikeEngine.isPowerCard(perk))) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF0EA5E9).copy(alpha = 0.24f))
                                    .border(0.8.dp, Color(0xFF38BDF8).copy(alpha = 0.48f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "能量卡 · 不占槽位",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7DD3FC)
                                )
                            }
                        }
                    }

                    Text(
                        text = buildHighlightedCardDesc(
                            if (inspectedPerkUnlocked) perk.desc else "在过关商店中购入此技能卡即可解锁完整图鉴与插画。"
                        ),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.92f),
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
                    val browsePool = swipePool
                    if (browsePool.size > 1 && browseIdx in browsePool.indices) {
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
                                    .solitairePressable(scaleDown = 0.94f) {
                                        swipeDirection = -1
                                        val prevIdx = (browseIdx - 1 + browsePool.size) % browsePool.size
                                        val prev = browsePool[prevIdx]
                                        inspectedPerkIndex = prevIdx
                                        inspectedPerk = prev
                                        inspectedPerkUnlocked = inspectedPerkCanSell || prev in (meta.discoveredPerks + run.allPerks)
                                        if (!inspectedPerkCanSell && prev in recentlyDiscoveredPerks) {
                                            updateRecentlyDiscovered(recentlyDiscoveredPerks - prev)
                                        }
                                    }
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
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
                                    .solitairePressable(scaleDown = 0.94f) {
                                        swipeDirection = 1
                                        val nextIdx = (browseIdx + 1) % browsePool.size
                                        val next = browsePool[nextIdx]
                                        inspectedPerkIndex = nextIdx
                                        inspectedPerk = next
                                        inspectedPerkUnlocked = inspectedPerkCanSell || next in (meta.discoveredPerks + run.allPerks)
                                        if (!inspectedPerkCanSell && next in recentlyDiscoveredPerks) {
                                            updateRecentlyDiscovered(recentlyDiscoveredPerks - next)
                                        }
                                    }
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Bottom floating pill actions (owned perks can be sold in both Table and Shop)
                val showSell = inspectedPerkCanSell && activeShopOffer == null
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(top = 12.dp, bottom = 36.dp),
                    horizontalArrangement = if (showSell) {
                        Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    } else {
                        Arrangement.Center
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showSell) {
                        val blockedByExtraSlot = perk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT &&
                            run.perks.size > (run.maxPerkSlots - 1).coerceAtLeast(1)
                        val blockedByExtraHold = perk == SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL &&
                            run.holdCards.size > (run.maxHoldSlots - 1).coerceAtLeast(1)
                        val sellBlocked = blockedByExtraSlot || blockedByExtraHold
                        Row(
                            modifier = Modifier
                                .height(46.dp)
                                .solitairePressable(scaleDown = 0.95f, hapticType = null) {
                                    val sold = SolitaireRoguelikeEngine.sellPerk(run, perk, meta)
                                    if (sold != null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        sfxPlayer.play(SolitaireSfx.SELL)
                                        run = sold
                                        persistRun(sold)
                                        val (achMeta, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(sold, meta)
                                        if (achMeta != meta) {
                                            meta = achMeta
                                            persistMeta(achMeta)
                                            notifyAchievements(newlyUnlocked)
                                        }
                                        scoringBanner = "已出售「${perk.title}」+$refund 金币"
                                        dismissOverlay()
                                    } else if (blockedByExtraSlot) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sfxPlayer.play(SolitaireSfx.ERROR)
                                        scoringBanner = "请先出售其他技能腾出槽位后再出售扩容腰包"
                                    } else if (blockedByExtraHold) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sfxPlayer.play(SolitaireSfx.ERROR)
                                        scoringBanner = "请先移出暂存区卡牌后再出售暂存扩容"
                                    }
                                }
                                .clip(CircleShape)
                                .background(
                                    if (sellBlocked) Color.White.copy(alpha = 0.08f)
                                    else Color(0xFFEF4444).copy(alpha = 0.24f)
                                )
                                .border(
                                    1.dp,
                                    if (sellBlocked) Color.White.copy(alpha = 0.16f)
                                    else Color(0xFFF87171).copy(alpha = 0.45f),
                                    CircleShape
                                )
                                .padding(horizontal = 22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (blockedByExtraSlot) "需先腾槽" else "出售",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (blockedByExtraSlot) Color.White.copy(alpha = 0.50f) else Color(0xFFFECACA)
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
                            .height(46.dp)
                            .solitairePressable(scaleDown = 0.95f, onClick = dismissOverlay)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .padding(horizontal = 22.dp),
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

    // Appearance picker sheet (in-window bottom sheet matching Lobby Settings sheet, full edge-to-edge)
    AnimatedVisibility(
        visible = showThemeDialog,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(150)),
        modifier = Modifier
            .fillMaxSize()
            .zIndex(120f)
    ) {
        val previewColors = tableTheme.resolveForStage(run.stage)
        BackHandler { showThemeDialog = false }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { showThemeDialog = false },
            contentAlignment = Alignment.BottomCenter
        ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                        .background(Color(0xFF171A21))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.24f))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "外观主题",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "${tableTheme.title} · ${cardBackTheme.title}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SolitaireGlowYellow
                        )
                    }

                    // Live tabletop + fanned card preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(previewColors.top, previewColors.mid, previewColors.bottom)
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy((-14).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SolitaireBlueCardBack(
                                modifier = Modifier
                                    .width(62.dp)
                                    .height(88.dp)
                                    .graphicsLayer { rotationZ = -9f },
                                stackLayers = 2,
                                backColor = resolvedBackColor
                            )
                            SolitairePlayingCardFace(
                                card = SolitaireRoguelikeEngine.Card(id = -11, suit = SolitaireRoguelikeEngine.Suit.HEARTS, rank = 1),
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(92.dp)
                                    .graphicsLayer { rotationZ = 0f }
                            )
                            SolitairePlayingCardFace(
                                card = SolitaireRoguelikeEngine.Card(id = -12, suit = SolitaireRoguelikeEngine.Suit.SPADES, rank = 13),
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(92.dp)
                                    .graphicsLayer { rotationZ = 9f }
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "牌桌绒布 · ${tableTheme.title}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        SolitaireTableThemeSwatches(
                            tableTheme = tableTheme,
                            onSelectTableTheme = { t ->
                                tableTheme = t
                                prefs.edit().putString(KEY_SOLITAIRE_TABLE_THEME, t.name).apply()
                            }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "卡背配色 · ${cardBackTheme.title}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        SolitaireCardBackSwatches(
                            cardBackTheme = cardBackTheme,
                            onSelectCardBackTheme = { b ->
                                cardBackTheme = b
                                prefs.edit().putString(KEY_SOLITAIRE_CARD_BACK, b.name).apply()
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .solitairePressable(scaleDown = 0.96f) { showThemeDialog = false }
                            .clip(CircleShape)
                            .background(SolitaireGlowYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "完成",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = SolitaireInkDark
                        )
                    }
                }
            }
    }

    // Audio picker sheet (unified dark bottom sheet matching Lobby Settings / Theme / Pause Menu)
    AnimatedVisibility(
        visible = showMusicDialog,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(150)),
        modifier = Modifier
            .fillMaxSize()
            .zIndex(120f)
    ) {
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
        val dotOffset by androidx.compose.animation.core.animateDpAsState(
            targetValue = if (isMuted) 14.dp else 0.dp,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 500f),
            label = "mute_dot_offset"
        )
        BackHandler { showMusicDialog = false }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { showMusicDialog = false },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(Color(0xFF171A21))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "音频设置",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "背景音乐与牌桌操作音效",
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.60f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .solitairePressable(scaleDown = 0.94f) {
                                if (isMuted) {
                                    bgmTrack = lastActiveTrack
                                    prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, lastActiveTrack.name).apply()
                                } else {
                                    lastActiveTrack = bgmTrack
                                    bgmTrack = SolitaireBgmTrack.OFF
                                    prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, SolitaireBgmTrack.OFF.name).apply()
                                }
                            }
                            .clip(CircleShape)
                            .background(if (isMuted) SolitaireGlowYellow.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.12f))
                            .border(
                                1.dp,
                                if (isMuted) SolitaireGlowYellow.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.22f),
                                CircleShape
                            )
                            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = "静音",
                            fontSize = 12.sp,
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

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                // 2x2 grid for built-in tracks
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    builtInTracks.chunked(2).forEach { rowTracks ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowTracks.forEach { t ->
                                val selected = bgmTrack == t
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .solitairePressable(scaleDown = 0.96f) {
                                            lastActiveTrack = t
                                            bgmTrack = t
                                            prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, t.name).apply()
                                        }
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) SolitaireGlowYellow.copy(alpha = 0.18f)
                                            else Color.White.copy(alpha = 0.07f)
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) SolitaireGlowYellow else Color.White.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 13.dp, vertical = 12.dp),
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
                                                tint = Color(0xFF141824),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = t.title,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) SolitaireGlowYellow else Color.White,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = t.subtitle,
                                            fontSize = 10.5.sp,
                                            color = Color.White.copy(alpha = 0.62f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Custom Music row
                val customSelected = bgmTrack == SolitaireBgmTrack.CUSTOM
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .solitairePressable(scaleDown = 0.97f) {
                            if (customBgmUri == null) {
                                audioPickerLauncher.launch(arrayOf("audio/*"))
                            } else {
                                lastActiveTrack = SolitaireBgmTrack.CUSTOM
                                bgmTrack = SolitaireBgmTrack.CUSTOM
                                prefs.edit().putString(KEY_SOLITAIRE_BGM_TRACK, SolitaireBgmTrack.CUSTOM.name).apply()
                            }
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (customSelected) SolitaireGlowYellow.copy(alpha = 0.18f)
                            else Color.White.copy(alpha = 0.07f)
                        )
                        .border(
                            width = if (customSelected) 1.5.dp else 1.dp,
                            color = if (customSelected) SolitaireGlowYellow else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = SolitaireBgmTrack.CUSTOM.title,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (customSelected) SolitaireGlowYellow else Color.White
                        )
                        Text(
                            text = customBgmName ?: SolitaireBgmTrack.CUSTOM.subtitle,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.64f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .solitairePressable(scaleDown = 0.94f) { audioPickerLauncher.launch(arrayOf("audio/*")) }
                            .clip(CircleShape)
                            .background(if (customSelected) SolitaireGlowYellow else Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (customBgmUri == null) "导入" else "更换",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (customSelected) Color(0xFF141824) else Color.White
                        )
                    }
                }

                // Volume + SFX section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val sliderEnabled = !isMuted
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "音乐音量",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sliderEnabled) Color.White else Color.White.copy(alpha = 0.45f)
                        )
                        Text(
                            text = "${(bgmVolume * 100).roundToInt()}%",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (sliderEnabled) SolitaireGlowYellow else Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.widthIn(min = 34.dp)
                        )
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
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.10f))
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .solitairePressable(scaleDown = 0.98f) {
                                val nextEnabled = !sfxEnabled
                                sfxEnabled = nextEnabled
                                sfxPlayer.enabled = nextEnabled
                                prefs.edit().putBoolean(KEY_SOLITAIRE_SFX_ENABLED, nextEnabled).apply()
                                if (nextEnabled) sfxPlayer.play(SolitaireSfx.STACK)
                            }
                            .clip(RoundedCornerShape(10.dp))
                            .padding(horizontal = 2.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("操作音效", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("发牌 · 叠牌 · 计分", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.60f))
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sfxEnabled) SolitaireGlowYellow else Color.White.copy(alpha = 0.12f))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (sfxEnabled) "已开启" else "已关闭",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (sfxEnabled) Color(0xFF141824) else Color.White.copy(alpha = 0.62f)
                            )
                        }
                    }
                }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .solitairePressable(scaleDown = 0.96f) { showMusicDialog = false }
                        .clip(CircleShape)
                        .background(SolitaireGlowYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "完成",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = SolitaireInkDark
                    )
                }
            }
        }
    }

    SolitaireAnimatedOverlay(visible = showRestartConfirm, zIndex = 135f) {
        SolitaireConfirmDialog(
            title = "重开新局？",
            message = "当前牌局进度（第 ${run.stage} 关）将会结束，已获得的皇家经验与图鉴会永久保留。",
            confirmText = "重开新局",
            destructive = true,
            onConfirm = {
                showRestartConfirm = false
                navigate(SolitaireRoute.SETUP)
            },
            onDismiss = { showRestartConfirm = false }
        )
    }

    SolitaireAnimatedOverlay(visible = showRedrawConfirm, zIndex = 135f) {
        SolitaireConfirmDialog(
            title = "确认结束本局？",
            message = "当前仅剩最后 1 次结算机会且场上无可计分牌链，继续操作将直接结束本局结算。",
            confirmText = "确认结束",
            destructive = true,
            onConfirm = {
                showRedrawConfirm = false
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val (redrawn, nextMeta) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(run, meta)
                run = redrawn
                meta = nextMeta
                selection = null
                selectedHoldIndex = null
                persistRun(redrawn)
                persistMeta(nextMeta)
                if (redrawn.phase == SolitaireRoguelikeEngine.Phase.GAME_OVER) {
                    sfxPlayer.play(SolitaireSfx.ERROR)
                    route = SolitaireRoute.GAME_OVER
                } else {
                    sfxPlayer.play(SolitaireSfx.SHUFFLE)
                    scoringBanner = "已弃牌重整牌桌"
                }
            },
            onDismiss = { showRedrawConfirm = false }
        )
    }

    SolitaireAnimatedOverlay(visible = showFinalSubmitConfirm, zIndex = 135f) {
        val previewNow = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
        val shortfall = (run.targetScore - (run.currentScore + previewNow.totalScore)).coerceAtLeast(1.0)
        SolitaireConfirmDialog(
            title = "确认结算最后一手？",
            message = "当前预计得分 +${SolitaireRoguelikeEngine.formatScore(previewNow.totalScore)}，距离目标还差 ${SolitaireRoguelikeEngine.formatScore(shortfall)} 分。提交后本局将直接结束！",
            confirmText = "确认结算",
            destructive = true,
            onConfirm = {
                showFinalSubmitConfirm = false
                executeSubmitHand()
            },
            onDismiss = { showFinalSubmitConfirm = false }
        )
    }

    // Score breakdown full-screen overlay (Solitaire(ish) Results-style cardless dark view)
    SolitaireAnimatedOverlay(visible = showScoreDetail, zIndex = 115f) {
        val breakdown = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
        SolitaireFullScreenOverlay(
            title = "本轮算分明细",
            subtitle = "${breakdown.chainCount} 叠计分 · 最长 ${breakdown.maxChainLength} 张",
            onDismiss = { showScoreDetail = false },
            bottomBar = {
                SolitaireOverlayPillButton(text = "知道了", primary = false, onClick = { showScoreDetail = false })
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero preview score (Results-style)
                Column(
                    modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "预计本轮得分",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.62f)
                    )
                    Text(
                        text = "+${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)}",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF34D399)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ScoreDetailLine("计分牌叠", "${breakdown.chainCount} 叠（最长 ${breakdown.maxChainLength} 张）")
                    breakdown.stacks.forEachIndexed { idx, st ->
                        ScoreDetailLine(
                            "第 ${idx + 1} 叠（${st.chainLength}连）",
                            "${SolitaireRoguelikeEngine.formatScore(st.stackPoints)} × ${SolitaireRoguelikeEngine.formatMult(st.stackBonus)}x = ${SolitaireRoguelikeEngine.formatScore(st.stackScore)}",
                            accent = SolitaireGlowYellow
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.10f))
                    )
                    ScoreDetailLine("合计基础底分", SolitaireRoguelikeEngine.formatScore(breakdown.baseChips))
                    ScoreDetailLine("综合奖励倍率", "${SolitaireRoguelikeEngine.formatMult(breakdown.bonusMult)}x", accent = Color(0xFFC084FC))
                    if (breakdown.solitaireCount > 0) {
                        ScoreDetailLine(
                            "完整接龙（${breakdown.solitaireCount} 条）",
                            if (breakdown.solitaireCount >= 2) "列倍率 1.5x · +${breakdown.solitaireCount * 2} 金" else "列倍率 1.5x",
                            accent = SolitaireGlowYellow
                        )
                    }
                    if (breakdown.isPerfectBoard) {
                        ScoreDetailLine("全盘完美匹配", "总分 1.25x · +3 金", accent = Color(0xFF6EE7B7))
                    }
                    if (breakdown.bonusCoins > 0) {
                        ScoreDetailLine("额外金币", "+${breakdown.bonusCoins} 金币", accent = SolitaireGlowYellow)
                    }
                }

                if (breakdown.triggeredPerks.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "即将触发技能",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SolitaireGlowYellow
                        )
                        Text(
                            text = breakdown.triggeredPerks.joinToString("、") { it.title },
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.86f),
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        }
    }

    // Stage / King Challenge Journey full-screen view (Solitaire(ish) Journey deep plum vertical timeline)
    SolitaireAnimatedOverlay(visible = showStageInfo, zIndex = 115f) {
        val boss = run.kingChallenge
        val allCards = remember(run.tableau, run.stock, run.waste, run.holdCards) {
            run.tableau.flatten() + run.stock + run.waste + run.holdCards
        }
        val suitCounts = remember(allCards) {
            SolitaireRoguelikeEngine.Suit.entries.associateWith { s ->
                allCards.count { it.suit == s }
            }
        }
        val modTotal = remember(allCards) {
            allCards.count { it.totem != null || it.wild || it.colorFlipped }
        }
        val (nextBossStage, nextBossChallenges) = remember(run.stage, run.bossOrder) {
            SolitaireRoguelikeEngine.nextKingChallengesPreview(run.stage, run.bossOrder)
        }
        val journeyTopStage = if (boss != null) run.stage else nextBossStage
        val journeyStages = remember(run.stage, journeyTopStage) {
            (journeyTopStage downTo run.stage).toList()
        }
        SolitaireFullScreenOverlay(
            title = "关卡旅程",
            subtitle = "第 ${run.stage} 关 · 初始牌组「${run.starterDeck.title}」",
            onDismiss = { showStageInfo = false },
            topColor = Color(0xF73D0B25),
            bottomColor = Color(0xFA190512),
            bottomBar = {
                SolitaireOverlayPillButton(
                    text = "查看完整牌库",
                    primary = false,
                    onClick = {
                        showStageInfo = false
                        showDeckViewer = true
                    }
                )
                SolitaireOverlayPillButton(
                    text = "关闭",
                    primary = true,
                    onClick = { showStageInfo = false }
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Authentic Solitaire(ish) Journey vertical stage timeline (Boss at top -> Current at bottom)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val upcomingBossRules = if (boss != null) run.activeChallenges else nextBossChallenges
                    if (upcomingBossRules.isNotEmpty()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "♛ 国王挑战 · " + upcomingBossRules.joinToString(" + ") { it.title },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFDA4AF)
                            )
                            upcomingBossRules.forEach { ch ->
                                Text(
                                    text = ch.desc,
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.72f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    journeyStages.forEach { st ->
                        val isCurrent = st == run.stage
                        val isBossStage = st % 3 == 0
                        val stageTarget = if (isCurrent) run.targetScore else SolitaireRoguelikeEngine.targetScoreForStage(st)
                        val coinPips = if (isBossStage) 6 else 4
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isCurrent) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                                Text(
                                    text = " ··· ",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.45f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(if (isCurrent) 38.dp else 32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isBossStage -> Color(0xFFEF4444)
                                            else -> Color(0xFFEC4899)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isBossStage) "♛" else "$st",
                                    fontSize = if (isCurrent) 16.sp else 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isBossStage) "第 $st 关 · 国王目标" else "目标分",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFF472B6)
                                )
                                Text(
                                    text = SolitaireRoguelikeEngine.formatScore(stageTarget),
                                    fontSize = if (isCurrent) 28.sp else 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    repeat(coinPips) {
                                        SolitaireCoinIcon(size = 12.dp)
                                    }
                                }
                            }
                            if (isCurrent) {
                                Text(
                                    text = " ··· ",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.45f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                            }
                        }
                    }
                }

                // Compact 3-column key metrics strip (cardless dark glass)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("当前得分", fontSize = 11.sp, color = Color.White.copy(alpha = 0.62f))
                        Text(
                            text = SolitaireRoguelikeEngine.formatScore(run.currentScore),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                    Box(modifier = Modifier.width(1.dp).height(26.dp).background(Color.White.copy(alpha = 0.16f)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("剩余结算", fontSize = 11.sp, color = Color.White.copy(alpha = 0.62f))
                        Text(
                            text = "${run.handsLeft} / ${run.maxHands}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = SolitaireGlowYellow
                        )
                    }
                    Box(modifier = Modifier.width(1.dp).height(26.dp).background(Color.White.copy(alpha = 0.16f)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("牌库余牌", fontSize = 11.sp, color = Color.White.copy(alpha = 0.62f))
                        Text(
                            text = "${run.stock.size} 张",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                // Extra active rules (Boss challenges are already shown in the journey header above)
                val hasExtraRules = run.powerCards.isNotEmpty() || run.limitReshuffles
                if (hasExtraRules) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "本局附加规则",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (run.powerCards.isNotEmpty()) {
                            Text(
                                text = "• 破规能力：${run.powerCards.joinToString("、") { it.title }}",
                                fontSize = 12.sp,
                                color = Color(0xFF93C5FD),
                                lineHeight = 17.sp
                            )
                        }
                        if (run.limitReshuffles) {
                            Text(
                                text = "• 洗牌限制：每关前 2 次免费，后续递增扣金币",
                                fontSize = 11.5.sp,
                                color = SolitaireGlowYellow.copy(alpha = 0.90f),
                                lineHeight = 16.5.sp
                            )
                        }
                    }
                }

                // Daily goals (only when in daily run)
                if (run.isDaily) {
                    val todayGoals = remember(run.dailySeedKey, run.bestChainLength, run.bestSingleHandScore, run.stage, run.allPerks.size, run.bossesDefeated, meta.dailyCompletedDate) {
                        SolitaireRoguelikeEngine.dailyGoalsForDate(
                            dateKey = run.dailySeedKey.ifBlank { SolitaireRoguelikeEngine.todaySeedKey() },
                            run = run,
                            meta = meta
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "今日微目标",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        todayGoals.forEach { goal ->
                            Text(
                                text = "${if (goal.isCompleted) "✓" else "○"} ${goal.title} (+${goal.rewardCoins} XP)",
                                fontSize = 12.sp,
                                fontWeight = if (goal.isCompleted) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (goal.isCompleted) Color(0xFF34D399) else Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                // Compact 1-row deck overview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "牌组 ${allCards.size} 张",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (modTotal > 0) {
                            Text(
                                text = "改造 $modTotal",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SolitaireGlowYellow,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SolitaireGlowYellow.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SolitaireRoguelikeEngine.Suit.entries.forEach { s ->
                            Text(
                                text = "${s.symbol}${suitCounts[s] ?: 0}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (s.isRedDefault) Color(0xFFFF6B7A) else Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }
    }

    SolitaireAnimatedOverlay(visible = showDeckViewer, zIndex = 115f) {
        SolitaireDeckViewerDialog(
            run = run,
            onDismiss = { showDeckViewer = false }
        )
    }

    // Rules dialog
    SolitaireAnimatedOverlay(visible = showProfileDialog, zIndex = 120f) {
        val slotMetas = remember(profileVersion, activeProfileSlot, meta, run.perks) {
            (1..3).associateWith { slot ->
                if (slot == activeProfileSlot) {
                    meta.copy(discoveredPerks = meta.discoveredPerks + run.allPerks)
                } else {
                    SolitaireRoguelikeEngine.decodeMeta(
                        prefs.getString(profileMetaKey(slot), null)
                    )
                }
            }
        }
        val slotClassicWins = remember(profileVersion, activeProfileSlot, classicStats) {
            (1..3).associateWith { slot ->
                if (slot == activeProfileSlot) {
                    classicStats.wins
                } else {
                    ClassicSolitaireEngine.decodeStats(
                        prefs.getString(profileClassicStatsKey(slot), null)
                    ).wins
                }
            }
        }
        SolitaireProfileDialog(
            activeSlot = activeProfileSlot,
            slotMetas = slotMetas,
            slotClassicWins = slotClassicWins,
            onSwitchSlot = { switchProfileSlot(it) },
            onResetSlot = { resetProfileSlot(it) },
            onUnlockAllPerks = { unlockAllPerksForSlot(it) },
            onDismiss = { showProfileDialog = false }
        )
    }

    SolitaireAnimatedOverlay(visible = showRules, zIndex = 115f) {
        SolitaireFullScreenOverlay(
            title = if (route == SolitaireRoute.TABLE) "本关规则与术语速查" else "游戏规则与玩法",
            subtitle = if (route == SolitaireRoute.TABLE) "第 ${run.stage} 关生效限制、祝福与核心机制" else "核心机制、算分公式与牌桌操作指南",
            onDismiss = { showRules = false },
            bottomBar = {
                SolitaireOverlayPillButton(
                    text = "术语表",
                    primary = false,
                    onClick = { showRules = false; showGlossary = true }
                )
                SolitaireOverlayPillButton(
                    text = "知道了",
                    primary = true,
                    onClick = { showRules = false }
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (route == SolitaireRoute.TABLE) {
                    val activeChallenges = run.activeChallenges
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = if (activeChallenges.isNotEmpty()) "本关生效规则（${activeChallenges.size}）" else "本关生效规则",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (activeChallenges.isNotEmpty()) Color(0xFFFCA5A5) else Color(0xFF7DD3FC)
                        )
                        if (activeChallenges.isEmpty()) {
                            Text(
                                text = "当前为常规关卡，无额外国王限制。",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.80f),
                                lineHeight = 18.sp
                            )
                        } else {
                            activeChallenges.forEach { ch ->
                                Text(
                                    text = "• ${ch.title}：${ch.desc}",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.92f),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
                if (route == SolitaireRoute.TABLE) {
                    val rankChips = run.rankBonusChips.filterValues { it > 0 }
                    val rankMults = run.rankMultBonuses.filterValues { it > 0.001 }
                    val enhancedRanks = (rankChips.keys + rankMults.keys).sorted()
                    val activeGrowths = run.allPerks
                        .distinct()
                        .mapNotNull { p ->
                            SolitaireRoguelikeEngine.growthPerkSpec(p)?.let {
                                p to SolitaireRoguelikeEngine.currentGrowthMult(run, p)
                            }
                        }
                        .filter { it.second > 1.001 }
                    val activePowers = run.powerCards
                    val deckCards = run.masterDeck.ifEmpty { run.tableau.flatten() + run.stock + run.waste + run.holdCards }
                    val totemCounts = deckCards
                        .mapNotNull { it.totem }
                        .groupingBy { it }
                        .eachCount()
                    val coatingCounts = deckCards
                        .mapNotNull { it.coating }
                        .groupingBy { it }
                        .eachCount()
                    val wildCount = deckCards.count { it.wild }
                    val blessings = run.crownBlessings
                    val hasAnyEnhancement = blessings.isNotEmpty() ||
                        enhancedRanks.isNotEmpty() ||
                        activeGrowths.isNotEmpty() ||
                        activePowers.isNotEmpty() ||
                        totemCounts.isNotEmpty() ||
                        coatingCounts.isNotEmpty() ||
                        wildCount > 0
                    if (hasAnyEnhancement) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "当前生效强化",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SolitaireGlowYellow
                            )
                            if (blessings.isNotEmpty()) {
                                blessings.forEach { bl ->
                                    Text(
                                        text = "• 王冠祝福「${bl.title}」：${bl.desc}",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.90f),
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                            if (enhancedRanks.isNotEmpty()) {
                                val summary = enhancedRanks.joinToString("  ·  ") { r ->
                                    val lbl = when (r) {
                                        1 -> "A"
                                        11 -> "J"
                                        12 -> "Q"
                                        13 -> "K"
                                        else -> r.toString()
                                    }
                                    val parts = buildList {
                                        rankChips[r]?.let { add("+$it 分") }
                                        rankMults[r]?.let { add("+${SolitaireRoguelikeEngine.formatMult(it)}x") }
                                    }
                                    "$lbl ${parts.joinToString("/")}"
                                }
                                Text(
                                    text = "• 点数强化：$summary",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.90f),
                                    lineHeight = 18.sp
                                )
                            }
                            if (totemCounts.isNotEmpty() || coatingCounts.isNotEmpty() || wildCount > 0) {
                                val cardTags = buildList {
                                    totemCounts.forEach { (totem, count) -> add("${totem.title}×$count") }
                                    coatingCounts.forEach { (coating, count) -> add("${coating.title}×$count") }
                                    if (wildCount > 0) add("百搭×$wildCount")
                                }
                                Text(
                                    text = "• 牌库附着：${cardTags.joinToString("  ·  ")}",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.90f),
                                    lineHeight = 18.sp
                                )
                            }
                            if (activeGrowths.isNotEmpty()) {
                                val growthText = activeGrowths.joinToString("  ·  ") { (perk, mult) ->
                                    "${perk.title} ${SolitaireRoguelikeEngine.formatMult(mult)}x"
                                }
                                Text(
                                    text = "• 成长倍率：$growthText",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.90f),
                                    lineHeight = 18.sp
                                )
                            }
                            if (activePowers.isNotEmpty()) {
                                activePowers.forEach { power ->
                                    Text(
                                        text = "• 破规「${power.title}」：${power.desc}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF93C5FD),
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
                val ruleSections = if (route == SolitaireRoute.TABLE) {
                    val scorePreview = remember(run) { SolitaireRoguelikeEngine.calculateScorePreview(run) }
                    val liveSolitaireStatus = buildString {
                        if (scorePreview.solitaireCount > 0) {
                            append("【当前牌面已达成 ${scorePreview.solitaireCount} 条】")
                        } else if (run.maxSolitairesInHand > 0) {
                            append("（本局单手最高 ${run.maxSolitairesInHand} 条）")
                        }
                    }
                    val livePerfectStatus = buildString {
                        if (scorePreview.isPerfectBoard) {
                            append("【当前牌面已达成！】")
                        } else if (run.perfectBoardsCount > 0) {
                            append("（本局已触发 ${run.perfectBoardsCount} 次）")
                        }
                    }
                    listOf(
                        "算分速查" to "• 总分 = Σ (单叠底分 × 单叠倍率) · A=15、J/Q/K=12、2~10=点数+2\n• 高度倍率：4/6/8/10/12 张累加 +1.2x/+1.5x/+2x/+4x/+8x（满 12 张 17.7x）",
                        "特殊触发奖励（完整接龙 · 全盘完美）" to "• 完整接龙$liveSolitaireStatus：单列合法牌链达到 ≥13 张时触发，该列倍率独立连乘 1.5x；同一次结算达成 ≥2 条完整接龙，额外再赏每条 +2 金币（如 2 条 +4 金）。\n• 全盘完美$livePerfectStatus：结算时全桌计分牌 ≥8 张，且桌上无任何暗牌与未成链散牌时触发，本次全桌总分连乘 1.25x 并额外 +3 金币。",
                        "图腾与镀膜速查" to "• 图腾（9 种）：金边 +10分/+1金｜铁盾 +20分｜玻璃 1.35x倍率｜回响 复触1次｜魔术 +8分且30%产道具｜复制 +10分且链尾复制同点数入库｜幸运 +6分且35%得+3金与同点永久+4分｜刷新 +6分、返1次免费重洗并翻1张暗牌｜谜题 随机复刻金边/玻璃/铁盾/幸运。\n• 镀膜（4 种，与图腾共存）：箔金 +15底分｜全息 +0.35x倍率｜电击 相邻牌各+12底分｜蜕变 参与结算后点数永久+1（K→A）。",
                        "操作与术语速查" to "• 改牌卡堆（Switchers）：右下「升一点 / 变色 / 降一点」仅本关临时生效，不污染下关永久牌库；免费次用完可单击暗槽花金币买出 1 张白卡，或直接拖到明牌扣费（本关 2 金起递增，封顶 5 金）。\n• 神秘主动卡（?）：左下暗槽可花金币盲抽 1 张随机主动道具卡。\n• 虚影牌（「虚」）：本关临时实体牌，过关消散，不可施加永久图腾/镀膜。\n• 破规卡：不占核心技能槽，收口于右上关卡徽章 ✦N 中。"
                    )
                } else {
                    buildList {
                        add("核心玩法与胜负" to "用有限的结算次数把牌叠成「红黑交替、点数降序」的长链冲破目标分！过关进商店购置技能卡、点数强化卡、道具或 3 选 1 盲盒卡包（也可跳过非国王关直接领 +4~6 金币），每 3 关迎战国王并在击败后领取「王冠祝福 3 选 1」；通过第 12 关可选择「荣誉结算」或继续「无尽模式」冲榜，次数耗尽未达标则结束并累计「皇家经验（XP）」。")
                        add("底分与算分公式" to "逐叠独立结算：总分 = Σ (单叠基础分 × 单叠奖励倍率)（无合法牌链时为 0）。\n• 单牌底分：A = 15，J/Q/K = 12，2~10 = 点数 + 2（点数锻造与商店点数强化卡可永久叠加同点数底分或倍率）。\n• 叠牌高度倍率（5 档越线累加）：起手 1x，单列每越过牌桌右侧虚线（4 / 6 / 8 / 10 / 12 张）依次往该列倍率累加 +1.2x / +1.5x / +2x / +4x / +8x（满 12 张累计 17.7x）。\n• 完整接龙与全盘完美：单叠 ≥ 13 张触发「完整接龙（该列倍率连乘 1.5x；同手 ≥ 2 条额外每条 +2 金币）」；结算时至少 8 张计分牌且全桌无任何暗牌和散牌触发「全盘完美（本次全桌总分连乘 1.25x 并 +3 金币）」。\n• 成长连乘与复触：点数成长卡每次触发都会永久提升自身倍率，并在该叠结算时按当前倍率连乘 1 次，是后期爆分核心。\n• 图腾效果（9 种）：金边 +10 底分/+1 金币，铁盾 +20 底分，玻璃倍率 1.35x，回响额外复触 1 次，魔术 +8 底分并 30% 产道具，复制 +10 底分并在链尾复制同点数入牌库，幸运 +6 底分并 35% 得 +3 金币与永久强化同点数 +4 底分，刷新 +6 底分并返还 1 次免费重洗与翻开 1 张暗牌，谜题随机复刻金边/玻璃/铁盾/幸运。\n• 镀膜效果（4 种，与图腾独立共存）：箔金 +15 底分，全息 +0.35x 倍率，电击令相邻计分牌各 +12 底分，蜕变每次结算后点数永久 +1（K→A）。")
                        add("核心术语速览" to "• 持久牌库与焚毁删牌：图腾、镀膜、花色印章、百搭与复制进牌库的牌均会跨关永久保留；「焚毁删牌」可将无用牌永久移出整局牌库。\n• 虚影牌（「虚」）：青蓝幽灵边框的本关临时实体牌，可正常叠牌计分，过关后自动消散，不可施加永久图腾/镀膜。\n• 清叠留散：回合结算后，已计分的有效牌叠清入废牌堆（下方暗牌自动翻开，空列补发 1 张新牌），未成叠的散牌留在桌上继续衔接。\n• 破规技能卡：规则类技能卡不占用 5 个核心技能槽，购买后收口在牌桌右上角关卡徽章的 ✦N 标识中。\n• 国王多规则叠加：第 9 关起国王关同时叠加 2 条规则，无尽 21 关起最多叠加 3 条。\n• 改牌卡堆（Switchers）与神秘卡（?）：右下 3 叠改牌卡（升一点 / 变色 / 降一点）仅本关临时生效，不污染下关牌库；免费次用完后可单击暗槽花金币买出 1 张白卡，或直接拖到明牌扣费使用（本关 2 金起递增，封顶 5 金）。左下 ? 暗槽可花金币随机抽取 1 张主动道具卡。\n• 翻牌落位格与暂存槽（HOLD）：左上翻牌区默认 1 格（可通过「翻牌扩容」技能卡或「翻牌暗格」王冠祝福扩至最多 3 格同时展示多张翻开牌）；顶栏右侧暂存槽默认未解锁，可通过「暂存扩容」技能卡或「黄金暗袋」王冠祝福解锁并扩容（最多 3 格，每格可暂存 1 张顶牌）。")
                        if (route == SolitaireRoute.LOBBY) {
                            add("经典接龙模式" to "大厅提供独立「经典接龙」入口：标准 7 列 + 4 花色基础堆（A→K 升序），支持抽 1 / 抽 3、提示、撤销与自动收牌，并记录专属胜场与成就。")
                        }
                        add("牌桌与操作指南" to "中央 6 列支持单击智能走牌、点击选中落位以及整叠拖拽移牌（空列放 K，升序国王关放 A；万能连接牌需手动选列或拖拽落位防误触）。底栏提供金币余额、菜单设置、规则信息与右下 ▶ 结算按钮（预览 0 分时变为「重发」，耗 1 次出牌重洗牌桌）。")
                    }
                }
                ruleSections.forEach { (heading, body) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = heading,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SolitaireGlowYellow
                        )
                        Text(
                            text = body,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.84f),
                            lineHeight = 18.5.sp
                        )
                    }
                }
            }
        }
    }

    SolitaireAnimatedOverlay(visible = showGlossary, zIndex = 120f) {
        SolitaireGlossaryDialog(onDismiss = { showGlossary = false })
    }
    }
    }
}

// SolitaireLobbyScene, LobbyIconPill, SolitaireVolumeSlider, LobbyPrimaryButton extracted to SolitaireLobbyScene.kt


private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
