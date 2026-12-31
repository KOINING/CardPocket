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
    var undoStack by remember { mutableStateOf<List<SolitaireRoguelikeEngine.RunState>>(emptyList()) }
    var selection by remember { mutableStateOf<SolitaireRoguelikeEngine.Selection?>(null) }
    var selectedHoldIndex by remember { mutableStateOf<Int?>(null) }
    var selectedDeck by rememberSaveable { mutableStateOf(run.starterDeck) }
    var customSeedInput by rememberSaveable { mutableStateOf("") }
    var compactStacks by rememberSaveable { mutableStateOf(false) }
    var fastMode by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_FAST_MODE, false)) }
    var vfxEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_VFX_ENABLED, true)) }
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
    val sfxPlayer = remember { SolitaireSfxPlayer() }
    DisposableEffect(sfxPlayer) {
        onDispose { runCatching { sfxPlayer.release() } }
    }
    LaunchedEffect(sfxEnabled) {
        sfxPlayer.enabled = sfxEnabled
    }
    var limitReshuffles by rememberSaveable { mutableStateOf(prefs.getBoolean(KEY_SOLITAIRE_LIMIT_RESHUFFLE, true)) }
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
            showScoreDetail = false
            showStageInfo = false
            showDeckViewer = false
            showRestartConfirm = false
            showRedrawConfirm = false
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
        undoStack = emptyList()
        selection = null
        selectedHoldIndex = null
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
            undoStack = emptyList()
            selection = null
            selectedHoldIndex = null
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

    fun pushUndo(snapshot: SolitaireRoguelikeEngine.RunState) {
        undoStack = (undoStack + snapshot).takeLast(10)
    }

    fun startFreshRun(deck: SolitaireRoguelikeEngine.StarterDeck, isDaily: Boolean) {
        val fresh = SolitaireRoguelikeEngine.newRun(
            meta = meta,
            deck = deck,
            isDaily = isDaily,
            limitReshuffles = if (isDaily) true else limitReshuffles,
            customSeed = if (isDaily) "" else customSeedInput
        )
        undoStack = emptyList()
        selection = null
        selectedHoldIndex = null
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
            newlyUnlockedPerk != null -> newlyUnlockedPerk = null
            showProfileDialog -> showProfileDialog = false
            showDeckViewer -> showDeckViewer = false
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
            route == SolitaireRoute.COLLECTION -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.SOLIDEX || route == SolitaireRoute.UPGRADES || route == SolitaireRoute.ACHIEVEMENTS -> route = previousRoute
            route == SolitaireRoute.SETUP -> route = SolitaireRoute.LOBBY
            route == SolitaireRoute.CLASSIC -> route = SolitaireRoute.LOBBY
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
                                undoStack = emptyList()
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
                                        .filter { it != run.lockedColumnIndex && SolitaireRoguelikeEngine.canStackOn(wasteCard, run.tableau[it].lastOrNull(), run.allPerks, run.activeChallenges) }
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
                                if (rowIdx != null && SolitaireRoguelikeEngine.isMovableStack(run.tableau[colIdx], rowIdx, run.allPerks, run.activeChallenges)) {
                                    markGuideDone(SolitaireGuideStep.DRAW)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selection = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = colIdx, startRow = rowIdx)
                                }
                            } else if (!curSel.fromWaste && curSel.colIndex == colIdx && (rowIdx == null || curSel.startRow == rowIdx)) {
                                // Smart one-handed auto-move on re-tap!
                                val srcCard = run.tableau[colIdx].getOrNull(curSel.startRow)
                                val bestCol = if (srcCard != null) {
                                    (0 until 6)
                                        .filter { it != colIdx && it != run.lockedColumnIndex && SolitaireRoguelikeEngine.canStackOn(srcCard, run.tableau[it].lastOrNull(), run.allPerks, run.activeChallenges) }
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
                                } else if (rowIdx != null && SolitaireRoguelikeEngine.isMovableStack(run.tableau[colIdx], rowIdx, run.allPerks, run.activeChallenges)) {
                                    selection = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = colIdx, startRow = rowIdx)
                                } else {
                                    selection = null
                                }
                            }
                        },
                        onOpenScoreDetail = { showScoreDetail = true },
                        onOpenStageInfo = { showStageInfo = true },
                        onUseItem = { item ->
                            val curSel = selection ?: if (item != SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE && run.waste.isNotEmpty()) {
                                SolitaireRoguelikeEngine.Selection(fromWaste = true)
                            } else null
                            val targetCardId = when {
                                curSel?.fromWaste == true -> run.waste.lastOrNull()?.id
                                curSel != null && curSel.colIndex in run.tableau.indices ->
                                    run.tableau[curSel.colIndex].getOrNull(curSel.startRow)?.id
                                else -> null
                            }
                            val res = SolitaireRoguelikeEngine.useItemOnCard(run, item, curSel)
                            if (res != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sfxPlayer.play(if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) SolitaireSfx.SHUFFLE else SolitaireSfx.ITEM)
                                if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                    undoStack = emptyList()
                                } else {
                                    pushUndo(run)
                                }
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
                                val stock = run.items[item] ?: 0
                                scoringBanner = when {
                                    stock <= 0 -> "「${item.title}」库存不足，可在商店购买补货"
                                    item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE -> "当前没有可重洗的废牌"
                                    else -> "请先选中一张牌或翻开牌堆，再使用「${item.shortTitle}」"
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
                                if (item == SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE) {
                                    undoStack = emptyList()
                                } else {
                                    pushUndo(run)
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
                            val sold = SolitaireRoguelikeEngine.sellPerk(run, perk, meta)
                            if (sold != null) {
                                pushUndo(run)
                                sfxPlayer.play(SolitaireSfx.SELL)
                                run = sold
                                persistRun(sold)
                                scoringBanner = "已出售「${perk.title}」+$refund 金币"
                            } else if (perk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT) {
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "请先出售其他技能腾出槽位后再出售扩容腰包"
                            }
                        },
                        onUndo = {
                            undoStack.lastOrNull()?.let { prev ->
                                sfxPlayer.play(SolitaireSfx.DEAL)
                                run = prev
                                undoStack = undoStack.dropLast(1)
                                selection = null
                                selectedHoldIndex = null
                                persistRun(prev)
                            }
                        },
                        onToggleFast = {
                            fastMode = !fastMode
                            prefs.edit().putBoolean(KEY_SOLITAIRE_FAST_MODE, fastMode).apply()
                        },
                        onSubmit = {
                            val (preview, scoreTrace) = SolitaireRoguelikeEngine.evaluateScoreWithTrace(run)
                            val canSubmit = preview.totalScore > 0.0
                            if (canSubmit) {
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
                                evalPlayback = EvalPlaybackSnapshot(
                                    tick = perkPulseTick,
                                    triggeredPerks = breakdown.triggeredPerks,
                                    cardChips = chipMap,
                                    cardPositions = prePositions,
                                    steps = evalSteps,
                                    finalBaseChips = breakdown.baseChips,
                                    finalBonusMult = breakdown.bonusMult,
                                    finalTotalScore = breakdown.totalScore
                                )
                                val stepLabels = listOf(
                                    "底分 ${SolitaireRoguelikeEngine.formatScore(breakdown.baseChips)}",
                                    "倍率 ×${SolitaireRoguelikeEngine.formatMult(breakdown.bonusMult)}",
                                    "总分 +${SolitaireRoguelikeEngine.formatScore(breakdown.totalScore)}"
                                )
                                scoreStepSequence = stepLabels to perkPulseTick
                                val (dailyMeta, claimedGoals) = SolitaireRoguelikeEngine.applyDailyGoalRewards(nextRun, nextMeta)
                                run = nextRun
                                meta = dailyMeta
                                undoStack = emptyList()
                                selection = null
                                selectedHoldIndex = null
                                persistRun(nextRun)
                                persistMeta(dailyMeta)
                                notifyAchievements(newlyUnlocked)
                                if (claimedGoals.isNotEmpty() && newlyUnlocked.isEmpty()) {
                                    val bonus = claimedGoals.sumOf { it.rewardCoins }
                                    achievementToastText = "今日目标达成：${claimedGoals.first().title} (+$bonus XP)"
                                }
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
                                val cur = selectedHoldIndex
                                selectedHoldIndex = when {
                                    cur == null -> 0
                                    cur + 1 < run.holdCards.size -> cur + 1
                                    else -> null
                                }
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
                        onDropSlotTap = {
                            val curSel = selection ?: if (run.waste.isNotEmpty()) SolitaireRoguelikeEngine.Selection(fromWaste = true) else null
                            val dropped = SolitaireRoguelikeEngine.dropCard(run, curSel)
                            if (dropped != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sfxPlayer.play(SolitaireSfx.DEAL)
                                pushUndo(run)
                                selection = null
                                selectedHoldIndex = null
                                run = dropped
                                persistRun(dropped)
                                scoringBanner = "已弃置该牌（本回合剩余 DROP ${dropped.remainingDropsThisTurn}/${dropped.maxDropCells}）"
                            } else {
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = if (run.remainingDropsThisTurn <= 0) {
                                    "本回合 DROP 弃置格次数已用完（下回合刷新）"
                                } else {
                                    "请先选中一张可弃置的列顶明牌或废牌"
                                }
                            }
                        },
                        cardPositions = cardPositions,
                        scoreStepSequence = scoreStepSequence,
                        evalPlayback = evalPlayback,
                        reduceMotion = reducedVfx,
                        vfxEnabled = vfxEnabled,
                        onReorderPerk = { fromIdx, toIdx ->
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
                        shouldPlayBossIntro = run.kingChallenge != null && seenBossIntroKey != "${run.runSeedCode}_${run.stage}",
                        onBossIntroPlayed = { seenBossIntroKey = "${run.runSeedCode}_${run.stage}" },
                        onPlaySfx = { sfx, pitch -> sfxPlayer.play(sfx, pitch) },
                        onPlaybackFinished = {
                            lastScorePopup = null
                            scoreStepSequence = null
                            evalPlayback = null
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
                                val newPerks = bought.perks.filter { it !in meta.discoveredPerks }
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
                                val discovered = meta.discoveredPerks + bought.perks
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
                        onPlaySfx = { sfx -> sfxPlayer.play(sfx) },
                        onApplyPackRun = { nextRun, sfx ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            sfxPlayer.play(sfx)
                            val newPerks = nextRun.perks.filter { it !in meta.discoveredPerks }
                            val finalPackRun = if (newPerks.isNotEmpty()) {
                                nextRun.copy(runDiscoveredPerks = nextRun.runDiscoveredPerks + newPerks)
                            } else nextRun
                            run = finalPackRun
                            persistRun(finalPackRun)
                            if (newPerks.isNotEmpty()) {
                                newlyUnlockedPerk = newPerks.first()
                                updateRecentlyDiscovered(recentlyDiscoveredPerks + newPerks)
                            }
                            val discovered = meta.discoveredPerks + nextRun.perks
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
                            selectedHoldIndex = null
                            run = next
                            persistRun(next)
                            route = SolitaireRoute.TABLE
                        },
                        onSkipStage = {
                            SolitaireRoguelikeEngine.skipToNextStage(run)?.let { skipped ->
                                sfxPlayer.play(SolitaireSfx.BUY)
                                undoStack = emptyList()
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
                                scoringBanner = "已跳过普通关 +4 金币！"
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
                                scoringBanner = "已出售 ${perk.title} +$refund 金币"
                            } else if (perk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT) {
                                sfxPlayer.play(SolitaireSfx.ERROR)
                                scoringBanner = "请先出售其他技能腾出槽位后再出售扩容腰包"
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
                        onInspectPerk = { perk ->
                            inspectedPerk = perk
                            inspectedPerkCanSell = false
                            inspectedPerkUnlocked = perk in (meta.discoveredPerks + run.allPerks)
                            updateRecentlyDiscovered(recentlyDiscoveredPerks - perk)
                            inspectedShopOfferId = null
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
                showDeckViewer, showThemeDialog, showMusicDialog, showProfileDialog, showRestartConfirm, showRedrawConfirm, evalPlayback
            ) {
                if (showPauseMenu || showRules || showGlossary || showScoreDetail || showStageInfo || inspectedPerk != null ||
                    showDeckViewer || showThemeDialog || showMusicDialog || showProfileDialog || showRestartConfirm || showRedrawConfirm ||
                    evalPlayback != null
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
                            run.perks.isNotEmpty() && SolitaireGuideStep.PERKS !in completedGuides -> SolitaireGuideStep.PERKS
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
                    vfxEnabled = vfxEnabled,
                    onToggleVfxEnabled = {
                        vfxEnabled = !vfxEnabled
                        prefs.edit().putBoolean(KEY_SOLITAIRE_VFX_ENABLED, vfxEnabled).apply()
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
                var swipeDirection by remember { mutableStateOf(0) }
                var liveDragX by remember { mutableStateOf(0f) }
                val cardEnterScale = remember { Animatable(if (reducedVfx) 1f else 0.86f) }
                val cardSlideX = remember { Animatable(0f) }
                LaunchedEffect(perk, reducedVfx) {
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
                    activeShopOffer != null -> emptyList()
                    inspectedPerkCanSell && run.allPerks.size > 1 -> run.allPerks
                    !inspectedPerkCanSell -> SolitaireRoguelikeEngine.PerkId.entries
                    else -> emptyList()
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xEE14161D))
                        .pointerInput(perk, swipePool, inspectedPerkCanSell, meta.discoveredPerks, run.perks) {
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
                                        val idx = swipePool.indexOf(perk)
                                        val threshold = 56.dp.toPx()
                                        if (idx >= 0 && kotlin.math.abs(totalDrag) > threshold) {
                                            val nextIdx = if (totalDrag < 0f) {
                                                swipeDirection = 1
                                                (idx + 1) % swipePool.size
                                            } else {
                                                swipeDirection = -1
                                                (idx - 1 + swipePool.size) % swipePool.size
                                            }
                                            val nextPerk = swipePool[nextIdx]
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            inspectedPerk = nextPerk
                                            inspectedPerkUnlocked = inspectedPerkCanSell || nextPerk in (meta.discoveredPerks + run.allPerks)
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
                        inspectedPerkCanSell && run.allPerks.size > 1 -> run.allPerks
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
                                        swipeDirection = -1
                                        val prev = browsePool[(browseIdx - 1 + browsePool.size) % browsePool.size]
                                        inspectedPerk = prev
                                        inspectedPerkUnlocked = inspectedPerkCanSell || prev in (meta.discoveredPerks + run.allPerks)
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
                                        swipeDirection = 1
                                        val next = browsePool[(browseIdx + 1) % browsePool.size]
                                        inspectedPerk = next
                                        inspectedPerkUnlocked = inspectedPerkCanSell || next in (meta.discoveredPerks + run.allPerks)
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
                    horizontalArrangement = when {
                        showShopBuy -> Arrangement.spacedBy(10.dp)
                        showSell -> Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                        else -> Arrangement.Center
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showShopBuy) {
                        val alreadyOwned = perk in run.allPerks
                        val blockedBySlotFull = !SolitaireRoguelikeEngine.isPowerCard(perk) && slotsFull
                        val affordable = !alreadyOwned && !blockedBySlotFull && run.coins >= activeShopOffer.cost
                        val lockCost = SolitaireRoguelikeEngine.lockCostFor(run)
                        val canAffordLock = activeShopOffer.locked || run.coins >= lockCost
                        Row(
                            modifier = Modifier
                                .height(46.dp)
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
                                .padding(horizontal = 16.dp),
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
                                .weight(1f)
                                .height(46.dp)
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
                                        val newPerks = bought.perks.filter { it !in meta.discoveredPerks }
                                        val finalBought = if (newPerks.isNotEmpty()) {
                                            bought.copy(runDiscoveredPerks = bought.runDiscoveredPerks + newPerks)
                                        } else bought
                                        run = finalBought
                                        persistRun(finalBought)
                                        if (newPerks.isNotEmpty()) {
                                            newlyUnlockedPerk = newPerks.first()
                                            updateRecentlyDiscovered(recentlyDiscoveredPerks + newPerks)
                                        }
                                        val discovered = meta.discoveredPerks + bought.perks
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
                                        dismissOverlay()
                                    }
                                }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = when {
                                    alreadyOwned -> "已拥有"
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
                        val blockedByExtraSlot = perk == SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT &&
                            run.perks.size > (run.maxPerkSlots - 1).coerceAtLeast(1)
                        Row(
                            modifier = Modifier
                                .height(46.dp)
                                .clip(CircleShape)
                                .background(
                                    if (blockedByExtraSlot) Color.White.copy(alpha = 0.08f)
                                    else Color(0xFFEF4444).copy(alpha = 0.24f)
                                )
                                .border(
                                    1.dp,
                                    if (blockedByExtraSlot) Color.White.copy(alpha = 0.16f)
                                    else Color(0xFFF87171).copy(alpha = 0.45f),
                                    CircleShape
                                )
                                .clickable {
                                    val sold = SolitaireRoguelikeEngine.sellPerk(run, perk, meta)
                                    if (sold != null) {
                                        if (route == SolitaireRoute.TABLE) pushUndo(run)
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        sfxPlayer.play(SolitaireSfx.SELL)
                                        run = sold
                                        persistRun(sold)
                                        scoringBanner = "已出售「${perk.title}」+$refund 金币"
                                        dismissOverlay()
                                    } else if (blockedByExtraSlot) {
                                        sfxPlayer.play(SolitaireSfx.ERROR)
                                        scoringBanner = "请先出售其他技能腾出槽位后再出售扩容腰包"
                                    }
                                }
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
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = dismissOverlay)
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
                selectedHoldIndex = null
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
                    ScoreDetailLine("计分牌叠", "${breakdown.chainCount} 叠（最长 ${breakdown.maxChainLength} 张）")
                    breakdown.stacks.forEachIndexed { idx, st ->
                        ScoreDetailLine(
                            "第 ${idx + 1} 叠（${st.chainLength}连）",
                            "${SolitaireRoguelikeEngine.formatScore(st.stackPoints)} × ${SolitaireRoguelikeEngine.formatMult(st.stackBonus)}× = ${SolitaireRoguelikeEngine.formatScore(st.stackScore)}",
                            accent = Color(0xFFD97706)
                        )
                    }
                    ScoreDetailLine("合计基础底分", SolitaireRoguelikeEngine.formatScore(breakdown.baseChips))
                    ScoreDetailLine("综合奖励倍率", "× ${SolitaireRoguelikeEngine.formatMult(breakdown.bonusMult)}", accent = Color(0xFF7C3AED))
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
                        text = if (run.activeChallenges.isNotEmpty()) {
                            "国王挑战 · " + run.activeChallenges.joinToString(" + ") { it.title }
                        } else {
                            "第 ${run.stage} 关"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (boss != null) Color(0xFFDC2626) else SolitaireInkDark
                    )
                    Text(
                        text = "当前生效规则总览",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = SolitaireInkDark
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SolitaireInkDark.copy(alpha = 0.06f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (run.activeChallenges.isEmpty()) {
                            Text(
                                text = "• 国王规则：常规关卡，无额外限制",
                                fontSize = 11.5.sp,
                                color = SolitaireInkDark.copy(alpha = 0.85f),
                                lineHeight = 16.sp
                            )
                        } else {
                            run.activeChallenges.forEach { ch ->
                                Text(
                                    text = "• 国王规则【${ch.title}】：${ch.desc}",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFFB91C1C),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                        if (run.powerCards.isNotEmpty()) {
                            Text(
                                text = "• 破规能力（不占技能槽）：" + run.powerCards.joinToString("、") { it.title },
                                fontSize = 11.5.sp,
                                color = Color(0xFF1D4ED8),
                                lineHeight = 16.sp
                            )
                        }
                        Text(
                            text = "• 初始牌组【${run.starterDeck.title}】：${run.starterDeck.desc}",
                            fontSize = 11.5.sp,
                            color = SolitaireInkDark.copy(alpha = 0.86f),
                            lineHeight = 16.sp
                        )
                        if (run.limitReshuffles) {
                            Text(
                                text = "• 挑战限制：每关前 2 次洗牌免费，之后递增扣金币",
                                fontSize = 11.5.sp,
                                color = Color(0xFFB45309),
                                lineHeight = 16.sp
                            )
                        }
                    }
                    if (run.isDaily) {
                        val todayGoals = remember(run.dailySeedKey, run.bestChainLength, run.bestSingleHandScore, run.stage, run.allPerks.size, run.bossesDefeated, meta.dailyCompletedDate) {
                            SolitaireRoguelikeEngine.dailyGoalsForDate(
                                dateKey = run.dailySeedKey.ifBlank { SolitaireRoguelikeEngine.todaySeedKey() },
                                run = run,
                                meta = meta
                            )
                        }
                        Text(
                            text = "今日微目标",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SolitaireInkDark,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            todayGoals.forEach { goal ->
                                Text(
                                    text = "${if (goal.isCompleted) "✓" else "○"} ${goal.title} (+${goal.rewardCoins} XP)",
                                    fontSize = 11.sp,
                                    fontWeight = if (goal.isCompleted) FontWeight.Bold else FontWeight.Normal,
                                    color = if (goal.isCompleted) Color(0xFF047857) else SolitaireInkDark.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                    ScoreDetailLine("本关目标分", SolitaireRoguelikeEngine.formatScore(run.targetScore))
                    ScoreDetailLine("剩余结算次数", "${run.handsLeft} / ${run.maxHands}")
                    ScoreDetailLine("牌库剩余张数", "${run.stock.size} 张")
                    // Deck Breakdown (suits & ranks across tableau + stock + waste)
                    val allCards = remember(run.tableau, run.stock, run.waste, run.holdCards) {
                        run.tableau.flatten() + run.stock + run.waste + run.holdCards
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
                    val (nextBossStage, nextBossChallenges) = remember(run.stage, run.bossOrder) {
                        SolitaireRoguelikeEngine.nextKingChallengesPreview(run.stage, run.bossOrder)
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
                                text = nextBossChallenges.joinToString(" + ") { it.title },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFDC2626)
                            )
                        }
                        nextBossChallenges.forEach { ch ->
                            Text(
                                text = "• ${ch.title}：${ch.desc}",
                                fontSize = 10.5.sp,
                                lineHeight = 15.sp,
                                color = Color(0xFF7F1D1D).copy(alpha = 0.88f)
                            )
                        }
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
                        Text("【核心玩法与胜负】用有限的结算次数把牌叠成「红黑交替、点数降序」的长链冲破目标分！过关进商店购置技能卡、点数强化卡、道具或 3 选 1 盲包（可锁定商品留到下关，也可跳过非国王关直接 +4 金币），每 3 关迎战国王并在击败后领取「皇冠赐福 3 选 1」；通过第 12 关可选择「荣誉结算」或继续「无尽模式」冲榜，次数耗尽未达标则结束并累计「皇家经验（XP）」。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【底分与算分公式】逐叠独立结算：总分 = Σ (单叠基础分 × 单叠奖励倍率)（无合法牌链时为 0）。\n• 单牌底分：A = 15，J/Q/K = 12，2~10 = 点数 + 2（点数锻造与商店点数强化卡可永久叠加同点数底分或倍率）。\n• 叠牌高度倍率（Stack Bonus）：2 连 1×、3 连 1.5×、4 连 2.5×、5 连 4×、6 连 7×、7 连 11×、8 连 16×、9 连 22×、10 连起 30×（每多 1 张 +8×）；牌桌虚线标示 4/6/8 张关键档位。\n• 完整接龙与全盘完美：单叠 ≥ 13 张触发「完整接龙 ×1.5」（单轮多条叠加额外赏金）；结算时至少 8 张计分牌且全桌无任何暗牌和散牌触发「全盘完美 ×1.25 与 +3 金币」。\n• 成长连乘与复触：成长卡拥有独立倍率，每次单牌触发（含回响/复触）都会先连乘当前倍率再永久自增，是后期爆分核心。\n• 图腾效果：金边 +10 底分/+1 金币，铁盾 +20 底分，玻璃倍率 ×1.35，回响额外复触 1 次；魔术 30% 产道具，复制在链尾复制同点数入牌库，幸运 35% +3 金币并永久强化同点数 +4 底分。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【术语速查】\n• 底分：单叠内所有计分牌与筹码技能的点数之和。\n• 倍率：由叠牌高度倍率起步，受 +倍率（加法）与倍乘/成长（连乘）共同放大。\n• 倍乘：直接对当前单叠倍率执行乘法放大（×倍率）。\n• 成长：每次触发先连乘当前倍率、再永久提升自身系数的滚雪球技能。\n• 持久牌库与焚毁删牌：图腾、改点、变色、百搭与复制进牌库的牌均会跨关永久保留；「焚毁删牌」可将无用牌永久移出整局牌库，精简卡组。\n• 虚拟牌（「虚」）：青蓝幽灵边框的本关临时实体牌，可正常叠牌计分或弃置，过关后自动消散，不污染永久牌库。\n• 留叠弃散：回合结算后，有效计分牌叠会留在桌上继续延伸，未成叠的散牌自动弃掉并补发新牌。\n• 破规能力卡：规则类能力卡拥有独立栏位，不占用 5 个核心技能槽。\n• 特权复制券：商店每轮可购 1 张特权复制券（12 金），随机复制 1 张已有常规技能卡并突破 5 槽上限，同名技能效果叠加触发。\n• 国王多规则叠加：第 9 关起国王关同时叠加 2 条规则，无尽 21 关起最多叠加 3 条。\n• 改牌卡堆（Switchers）：牌桌右下 3 叠改牌卡（升一点 / 变色 / 降一点）消耗库存使用，开局自带各 1 张，可在商店 3 金补货。\n• 弃置格（DROP）：顶栏最右提供弃置格，每回合可将卡手的列顶明牌直接弃入废牌并翻开下方暗牌（可通过规则卡/赐福扩至 3 次）。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        if (route == SolitaireRoute.LOBBY) {
                            Text("【经典接龙模式】大厅新增独立「经典接龙」入口：标准 7 列 + 4 花色基础堆（A→K 升序），支持抽 1 / 抽 3、提示、撤销与自动收牌，并记录专属胜场与成就。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        }
                        Text("【第二行：牌库、技能卡与暂存槽】左侧点牌库发牌，发完可重洗（默认开启「限制重洗」：每关前 2 次免费，第 3 次起费用递增 1、2、3… 金币，可在开局设置关闭）；中间摆放技能卡，触发时抬升发光，上拖可出售；右侧「暂存槽（HOLD）」可暂存单张顶牌随时取回，「弃置格（DROP）」可每回合弃掉卡手牌并翻开下方暗牌（均可扩至 3 格）。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【中央 6 列牌桌】支持点击选中/自动落位，也支持直接整叠拖拽移牌（空列放 K）；拖移时合法列实时高亮。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
                        Text("【下方道具与底栏】左侧微缩卡槽使用已购道具；右侧 3 叠改牌卡消耗库存执行「升一点 / 变色 / 降一点」（商店 3 金补货）；底栏提供撤销、提示、菜单、信息（含牌组构成速览）与右下 ▶ 结算按钮（预览 0 分时变为「弃牌重整」，耗 1 次出牌重洗牌桌）；极速动画与音频在暂停菜单中开关。", style = MaterialTheme.typography.bodySmall, color = SolitaireInkDark.copy(alpha = 0.90f), lineHeight = 18.sp)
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


private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
