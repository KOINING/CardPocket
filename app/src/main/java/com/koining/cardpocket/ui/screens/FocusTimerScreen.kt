package com.koining.cardpocket.ui.screens

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.BatteryManager
import android.os.SystemClock
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.koining.cardpocket.ui.components.LiquidGlassChip
import com.koining.cardpocket.ui.components.LuminousDialog
import com.koining.cardpocket.ui.components.LuminousRadius
import com.koining.cardpocket.ui.components.LuminousSwitch
import com.koining.cardpocket.ui.components.bleedHorizontal
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import com.koining.cardpocket.widget.FocusClockWidgetProvider
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale

private enum class FocusClockMode(val label: String) {
    CLOCK("时钟"),
    COUNTDOWN("倒计时"),
    STOPWATCH("正计时")
}

private enum class FocusClockStyle(val label: String) {
    FLIP("翻页"),
    MINIMAL("极简")
}

private enum class FocusClockTheme(val label: String) {
    AUTO("跟随"),
    LIGHT("浅色"),
    DARK("深色"),
    OLED("纯黑"),
    PAPER("暖米"),
    AMBER("琥珀")
}

private const val FOCUS_PREFS = "cardpocket_focus_timer_prefs"
private const val KEY_FOCUS_MINUTES_PREFIX = "focus_minutes_"
private const val KEY_STYLE = "focus_style"
private const val KEY_NIGHT_MODE = "focus_pure_black_night"
private const val KEY_THEME_PALETTE = "focus_theme_palette"
private const val KEY_COUNTDOWN_TOTAL_MS = "focus_countdown_total_ms"
private const val KEY_USE_12H = "focus_use_12h"
private const val KEY_TASK_LABEL = "focus_task_label"
private const val KEY_AUTO_POMODORO = "focus_auto_pomodoro"

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Full-screen desk ornament focus clock supporting:
 * - Real-time wall clock (second-by-second flip, 12/24h toggle)
 * - Countdown timer (presets + custom HH:MM:SS, task labels, auto Pomodoro loop, silent haptic completion)
 * - Stopwatch (count-up focus session)
 * Default 3D split-flap flip-clock style with optional minimal digital mode,
 * 6 low-saturation desk palettes (including warm paper & bedside amber), vertical brightness drag,
 * battery indicator, daily focus stats heatmap dialog, Live Update quick actions, and touch lock.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FocusTimerScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val systemDark = LocalIsDarkTheme.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val prefs = remember { context.getSharedPreferences(FOCUS_PREFS, Context.MODE_PRIVATE) }
    val todayKey = remember { KEY_FOCUS_MINUTES_PREFIX + LocalDate.now().toString() }
    var todayFocusMinutes by remember { mutableIntStateOf(prefs.getInt(todayKey, 0)) }
    var showStatsDialog by remember { mutableStateOf(false) }

    var mode by remember { mutableStateOf(FocusClockMode.CLOCK) }
    var style by remember {
        val saved = prefs.getString(KEY_STYLE, FocusClockStyle.FLIP.name)
        val initial = FocusClockStyle.entries.firstOrNull { it.name == saved } ?: FocusClockStyle.FLIP
        mutableStateOf(initial)
    }
    var use12Hour by remember { mutableStateOf(prefs.getBoolean(KEY_USE_12H, false)) }
    var clockTheme by remember {
        val saved = prefs.getString(KEY_THEME_PALETTE, null)
        val initial = when {
            saved != null -> FocusClockTheme.entries.firstOrNull { it.name == saved } ?: FocusClockTheme.AUTO
            prefs.getBoolean(KEY_NIGHT_MODE, false) -> FocusClockTheme.OLED
            else -> FocusClockTheme.AUTO
        }
        mutableStateOf(initial)
    }
    var taskLabel by remember { mutableStateOf(prefs.getString(KEY_TASK_LABEL, "") ?: "") }
    var autoPomodoro by remember { mutableStateOf(prefs.getBoolean(KEY_AUTO_POMODORO, false)) }
    var pomodoroRound by remember { mutableIntStateOf(0) }

    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var showTimePicker by remember { mutableStateOf(false) }
    var touchLocked by remember { mutableStateOf(false) }
    var lockHintVisible by remember { mutableStateOf(false) }
    var lastSessionWasBreak by remember { mutableStateOf(false) }

    // Brightness gesture state (null = follow theme default)
    var manualBrightness by remember { mutableStateOf<Float?>(null) }
    var showBrightnessHud by remember { mutableStateOf(false) }
    var brightnessHudLevel by remember { mutableFloatStateOf(0.5f) }

    // Battery status for desk-stand ambient HUD
    var batteryLevel by remember { mutableIntStateOf(-1) }
    var isCharging by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                intent ?: return
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                if (level >= 0) {
                    batteryLevel = ((level * 100) / scale).coerceIn(0, 100)
                }
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = context.registerReceiver(receiver, filter)
        if (sticky != null) {
            receiver.onReceive(context, sticky)
        }
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    // Real-time wall clock state
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    // Countdown state (elapsedRealtime-anchored for drift-free accuracy)
    val initialCountdownMs = remember {
        prefs.getLong(KEY_COUNTDOWN_TOTAL_MS, 25L * 60L * 1000L).coerceIn(10_000L, 24L * 3600L * 1000L)
    }
    var countdownTotalMs by remember { mutableLongStateOf(initialCountdownMs) }
    var countdownRemainingMs by remember { mutableLongStateOf(initialCountdownMs) }
    var countdownEndElapsedMs by remember { mutableLongStateOf(0L) }
    var countdownRunning by remember { mutableStateOf(false) }
    var countdownFinished by remember { mutableStateOf(false) }

    // Stopwatch state (elapsedRealtime-anchored)
    var stopwatchAccumulatedMs by remember { mutableLongStateOf(0L) }
    var stopwatchStartElapsedMs by remember { mutableLongStateOf(0L) }
    var stopwatchRunning by remember { mutableStateOf(false) }
    var lastRecordedStopwatchMin by remember { mutableIntStateOf(0) }

    // Anti-burn-in subtle pixel micro-shift (only active in OLED / Amber bedside modes)
    val burnInShiftEnabled = clockTheme == FocusClockTheme.OLED || clockTheme == FocusClockTheme.AMBER
    var shiftStep by remember { mutableIntStateOf(0) }
    val shiftTargets = remember {
        listOf(0 to 0, 2 to -1, -1 to 2, 1 to 1, -2 to -1)
    }
    val targetShift = if (burnInShiftEnabled) shiftTargets[shiftStep % shiftTargets.size] else (0 to 0)
    val offsetX by animateDpAsState(
        targetValue = targetShift.first.dp,
        animationSpec = tween(durationMillis = 2400, easing = LinearEasing),
        label = "burn_in_x"
    )
    val offsetY by animateDpAsState(
        targetValue = targetShift.second.dp,
        animationSpec = tween(durationMillis = 2400, easing = LinearEasing),
        label = "burn_in_y"
    )

    // Keep screen on & enter immersive full-screen; restore orientation, bars, and brightness on exit
    val originalBrightness = remember(activity) {
        activity?.window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    }
    DisposableEffect(activity, view) {
        val originalOrientation = activity?.requestedOrientation
            ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        val window = activity?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val insetsController = window?.let { WindowCompat.getInsetsController(it, view) }
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            val isConfigChange = activity?.isChangingConfigurations == true
            if (!isConfigChange) {
                com.koining.cardpocket.security.FocusLiveUpdateHelper.cancel(context)
                window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                window?.let { win ->
                    val lp = win.attributes
                    lp.screenBrightness = originalBrightness
                    win.attributes = lp
                }
                insetsController?.show(WindowInsetsCompat.Type.systemBars())
                activity?.requestedOrientation = originalOrientation
            }
        }
    }

    // Listen to Live Update quick action buttons (暂停/继续, 结束)
    LaunchedEffect(Unit) {
        com.koining.cardpocket.security.FocusLiveUpdateHelper.commands.collect { cmd ->
            when (cmd) {
                com.koining.cardpocket.security.FocusLiveUpdateHelper.Command.TOGGLE_PAUSE -> {
                    when (mode) {
                        FocusClockMode.COUNTDOWN -> {
                            countdownFinished = false
                            if (countdownRunning) {
                                countdownRemainingMs = (countdownEndElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                                countdownRunning = false
                            } else {
                                if (countdownRemainingMs <= 0L) countdownRemainingMs = countdownTotalMs
                                countdownEndElapsedMs = SystemClock.elapsedRealtime() + countdownRemainingMs
                                countdownRunning = true
                            }
                        }
                        FocusClockMode.STOPWATCH -> {
                            if (stopwatchRunning) {
                                stopwatchAccumulatedMs += SystemClock.elapsedRealtime() - stopwatchStartElapsedMs
                                stopwatchRunning = false
                            } else {
                                stopwatchStartElapsedMs = SystemClock.elapsedRealtime()
                                stopwatchRunning = true
                            }
                        }
                        FocusClockMode.CLOCK -> Unit
                    }
                }
                com.koining.cardpocket.security.FocusLiveUpdateHelper.Command.STOP -> {
                    when (mode) {
                        FocusClockMode.COUNTDOWN -> {
                            countdownRunning = false
                            countdownFinished = false
                            countdownRemainingMs = countdownTotalMs
                        }
                        FocusClockMode.STOPWATCH -> {
                            stopwatchRunning = false
                            stopwatchAccumulatedMs = 0L
                            lastRecordedStopwatchMin = 0
                        }
                        FocusClockMode.CLOCK -> Unit
                    }
                }
            }
        }
    }

    val activeTaskTitle = taskLabel.ifBlank {
        if (lastSessionWasBreak) "休息倒计时" else "专注倒计时"
    }

    // Automatically sync Android 16/17 promoted Live Update notification with active session
    LaunchedEffect(mode, countdownRunning, stopwatchRunning, lastSessionWasBreak, countdownTotalMs, activeTaskTitle) {
        when {
            mode == FocusClockMode.COUNTDOWN && countdownRunning -> {
                com.koining.cardpocket.security.FocusLiveUpdateHelper.resetDismissed()
                while (countdownRunning && !com.koining.cardpocket.security.FocusLiveUpdateHelper.isDismissedForCurrentSession()) {
                    val rem = (countdownEndElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                    val sec = ((rem + 999L) / 1000L).coerceAtLeast(0L)
                    val shortLabel = com.koining.cardpocket.security.FocusLiveUpdateHelper.formatShortDuration(sec)
                    com.koining.cardpocket.security.FocusLiveUpdateHelper.showCountdown(
                        context = context,
                        title = activeTaskTitle,
                        remainingMs = rem,
                        totalMs = countdownTotalMs,
                        shortText = shortLabel,
                        isBreak = lastSessionWasBreak,
                        isPaused = false
                    )
                    if (rem <= 0L) break
                    delay(com.koining.cardpocket.security.FocusLiveUpdateHelper.adaptiveRefreshIntervalMs(countdownTotalMs))
                }
            }
            mode == FocusClockMode.COUNTDOWN && !countdownRunning && !countdownFinished && countdownRemainingMs < countdownTotalMs && countdownRemainingMs > 0L -> {
                val sec = ((countdownRemainingMs + 999L) / 1000L).coerceAtLeast(0L)
                val shortLabel = com.koining.cardpocket.security.FocusLiveUpdateHelper.formatShortDuration(sec)
                com.koining.cardpocket.security.FocusLiveUpdateHelper.showCountdown(
                    context = context,
                    title = activeTaskTitle,
                    remainingMs = countdownRemainingMs,
                    totalMs = countdownTotalMs,
                    shortText = shortLabel,
                    isBreak = lastSessionWasBreak,
                    isPaused = true
                )
            }
            mode == FocusClockMode.STOPWATCH && stopwatchRunning -> {
                com.koining.cardpocket.security.FocusLiveUpdateHelper.resetDismissed()
                while (stopwatchRunning && !com.koining.cardpocket.security.FocusLiveUpdateHelper.isDismissedForCurrentSession()) {
                    val elapsed = stopwatchAccumulatedMs + (SystemClock.elapsedRealtime() - stopwatchStartElapsedMs)
                    val sec = (elapsed / 1000L).coerceAtLeast(0L)
                    val shortLabel = com.koining.cardpocket.security.FocusLiveUpdateHelper.formatShortDuration(sec)
                    com.koining.cardpocket.security.FocusLiveUpdateHelper.showStopwatch(
                        context = context,
                        title = taskLabel.ifBlank { "正向专注计时" },
                        elapsedMs = elapsed,
                        shortText = shortLabel,
                        isPaused = false
                    )
                    delay(5000L)
                }
            }
            mode == FocusClockMode.STOPWATCH && !stopwatchRunning && stopwatchAccumulatedMs > 0L -> {
                val sec = (stopwatchAccumulatedMs / 1000L).coerceAtLeast(0L)
                val shortLabel = com.koining.cardpocket.security.FocusLiveUpdateHelper.formatShortDuration(sec)
                com.koining.cardpocket.security.FocusLiveUpdateHelper.showStopwatch(
                    context = context,
                    title = taskLabel.ifBlank { "正向专注计时" },
                    elapsedMs = stopwatchAccumulatedMs,
                    shortText = shortLabel,
                    isPaused = true
                )
            }
            else -> com.koining.cardpocket.security.FocusLiveUpdateHelper.cancel(context)
        }
    }

    val isNightDimPalette = clockTheme == FocusClockTheme.OLED || clockTheme == FocusClockTheme.AMBER

    // Automatically dim window brightness in OLED / Amber bedside mode unless user dragged manually
    LaunchedEffect(isNightDimPalette, manualBrightness, activity) {
        val win = activity?.window ?: return@LaunchedEffect
        val lp = win.attributes
        lp.screenBrightness = manualBrightness ?: if (isNightDimPalette) 0.08f else originalBrightness
        win.attributes = lp
    }

    // Auto-hide brightness HUD after drag ends
    LaunchedEffect(showBrightnessHud, brightnessHudLevel) {
        if (showBrightnessHud) {
            delay(1_200L)
            showBrightnessHud = false
        }
    }

    // Auto-hide touch-lock hint whisper after 1.5s
    LaunchedEffect(lockHintVisible) {
        if (lockHintVisible) {
            delay(1_500L)
            lockHintVisible = false
        }
    }

    // Auto-hide controls after 3s of inactivity (keep visible while dialogs are open)
    LaunchedEffect(controlsVisible, interactionTick, showTimePicker, showStatsDialog) {
        if (controlsVisible && !showTimePicker && !showStatsDialog) {
            delay(3_000L)
            controlsVisible = false
        }
    }

    // Helper to persist earned focus minutes locally and update home-screen widget
    fun addFocusMinutes(mins: Int) {
        if (mins <= 0) return
        todayFocusMinutes += mins
        prefs.edit().putInt(todayKey, todayFocusMinutes).apply()
        FocusClockWidgetProvider.updateAll(context)
    }

    // Unified accurate tick loop + 60s anti-burn-in shift + optional auto-Pomodoro loop
    LaunchedEffect(mode, countdownRunning, stopwatchRunning, autoPomodoro) {
        var lastShiftMinute = -1
        while (true) {
            val currentNow = LocalDateTime.now()
            now = currentNow
            if (currentNow.minute != lastShiftMinute) {
                lastShiftMinute = currentNow.minute
                shiftStep += 1
            }

            if (countdownRunning) {
                val rem = (countdownEndElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                countdownRemainingMs = rem
                if (rem <= 0L) {
                    countdownRunning = false
                    if (!lastSessionWasBreak) {
                        addFocusMinutes((countdownTotalMs / 60_000L).toInt().coerceAtLeast(1))
                        pomodoroRound += 1
                    }
                    // Silent gentle multi-pulse vibration (no sound)
                    repeat(3) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        delay(220L)
                    }
                    if (autoPomodoro) {
                        delay(600L)
                        val nextMinutes = if (lastSessionWasBreak) 25 else 5
                        val nextMs = nextMinutes * 60L * 1000L
                        lastSessionWasBreak = !lastSessionWasBreak
                        countdownTotalMs = nextMs
                        countdownRemainingMs = nextMs
                        countdownFinished = false
                        countdownEndElapsedMs = SystemClock.elapsedRealtime() + nextMs
                        countdownRunning = true
                    } else {
                        countdownFinished = true
                        controlsVisible = true
                        interactionTick += 1
                    }
                }
            }

            if (stopwatchRunning) {
                val elapsed = stopwatchAccumulatedMs + (SystemClock.elapsedRealtime() - stopwatchStartElapsedMs)
                val fullMinutes = (elapsed / 60_000L).toInt()
                if (fullMinutes > lastRecordedStopwatchMin) {
                    addFocusMinutes(fullMinutes - lastRecordedStopwatchMin)
                    lastRecordedStopwatchMin = fullMinutes
                }
            }

            // Align tick neatly near next wall-clock second boundary for crisp flip timing
            val sleepMs = if (countdownRunning || stopwatchRunning) 120L else (1000L - (System.currentTimeMillis() % 1000L)).coerceIn(80L, 1000L)
            delay(sleepMs)
        }
    }

    val effectiveDark = when (clockTheme) {
        FocusClockTheme.AUTO -> systemDark
        FocusClockTheme.LIGHT, FocusClockTheme.PAPER -> false
        FocusClockTheme.DARK, FocusClockTheme.OLED, FocusClockTheme.AMBER -> true
    }
    val isDarkBg = effectiveDark
    val bgColor = when (clockTheme) {
        FocusClockTheme.OLED -> Color.Black
        FocusClockTheme.AMBER -> Color(0xFF0A0704)
        FocusClockTheme.PAPER -> Color(0xFFF4EFE6)
        FocusClockTheme.DARK -> Color(0xFF0A0A0C)
        FocusClockTheme.LIGHT -> Color(0xFFF3F4F8)
        FocusClockTheme.AUTO -> if (systemDark) Color(0xFF0A0A0C) else Color(0xFFF3F4F8)
    }
    val cardTopColor = when (clockTheme) {
        FocusClockTheme.OLED -> Color(0xFF17171A)
        FocusClockTheme.AMBER -> Color(0xFF1B140C)
        FocusClockTheme.PAPER -> Color(0xFFFAF6EE)
        FocusClockTheme.DARK -> Color(0xFF202024)
        FocusClockTheme.LIGHT -> Color.White
        FocusClockTheme.AUTO -> if (systemDark) Color(0xFF202024) else Color.White
    }
    val cardBottomColor = when (clockTheme) {
        FocusClockTheme.OLED -> Color(0xFF121215)
        FocusClockTheme.AMBER -> Color(0xFF150F09)
        FocusClockTheme.PAPER -> Color(0xFFEDE6D9)
        FocusClockTheme.DARK -> Color(0xFF1A1A1E)
        FocusClockTheme.LIGHT -> Color(0xFFF6F7FB)
        FocusClockTheme.AUTO -> if (systemDark) Color(0xFF1A1A1E) else Color(0xFFF6F7FB)
    }
    val digitColor = when (clockTheme) {
        FocusClockTheme.OLED -> Color(0xFFE4E4E7)
        FocusClockTheme.AMBER -> Color(0xFFE59A3C)
        FocusClockTheme.PAPER -> Color(0xFF2F2A24)
        FocusClockTheme.DARK -> Color(0xFFF4F4F5)
        FocusClockTheme.LIGHT -> Color(0xFF18181B)
        FocusClockTheme.AUTO -> if (systemDark) Color(0xFFF4F4F5) else Color(0xFF18181B)
    }
    val subTextColor = when (clockTheme) {
        FocusClockTheme.OLED -> Color(0xFF71717A)
        FocusClockTheme.AMBER -> Color(0xFF9C6D32)
        FocusClockTheme.PAPER -> Color(0xFF7A7064)
        FocusClockTheme.DARK -> Color(0xFFA1A1AA)
        FocusClockTheme.LIGHT -> Color(0xFF6B7280)
        FocusClockTheme.AUTO -> if (systemDark) Color(0xFFA1A1AA) else Color(0xFF6B7280)
    }
    val creaseColor = when {
        clockTheme == FocusClockTheme.PAPER -> Color(0xFFD8CEBC)
        clockTheme == FocusClockTheme.AMBER -> Color.Black.copy(alpha = 0.80f)
        isDarkBg -> Color.Black.copy(alpha = 0.72f)
        else -> Color(0xFFDDE2EC)
    }

    // Subtle breathing glow when countdown finishes
    val finishPulse by rememberInfiniteTransition(label = "finish_pulse").animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "finish_pulse_alpha"
    )

    // Compute display HH:MM:SS for active mode
    val amPmLabel = if (mode == FocusClockMode.CLOCK && use12Hour) {
        if (now.hour < 12) "AM" else "PM"
    } else {
        null
    }
    val (displayH, displayM, displayS, progress) = when (mode) {
        FocusClockMode.CLOCK -> {
            val hValue = if (use12Hour) {
                when (val mod = now.hour % 12) {
                    0 -> 12
                    else -> mod
                }
            } else {
                now.hour
            }
            val hh = String.format(Locale.US, "%02d", hValue)
            val mm = String.format(Locale.US, "%02d", now.minute)
            val ss = String.format(Locale.US, "%02d", now.second)
            Quadruple(hh, mm, ss, 1f)
        }
        FocusClockMode.COUNTDOWN -> {
            val totalSec = ((countdownRemainingMs + 999L) / 1000L).coerceAtLeast(0L)
            val h = totalSec / 3600L
            val m = (totalSec % 3600L) / 60L
            val s = totalSec % 60L
            val p = if (countdownTotalMs > 0L) (countdownRemainingMs.toFloat() / countdownTotalMs.toFloat()).coerceIn(0f, 1f) else 0f
            Quadruple(
                String.format(Locale.US, "%02d", h),
                String.format(Locale.US, "%02d", m),
                String.format(Locale.US, "%02d", s),
                p
            )
        }
        FocusClockMode.STOPWATCH -> {
            val elapsedMs = if (stopwatchRunning) {
                stopwatchAccumulatedMs + (SystemClock.elapsedRealtime() - stopwatchStartElapsedMs)
            } else {
                stopwatchAccumulatedMs
            }
            val totalSec = (elapsedMs / 1000L).coerceAtLeast(0L)
            val h = (totalSec / 3600L).coerceAtMost(99L)
            val m = (totalSec % 3600L) / 60L
            val s = totalSec % 60L
            Quadruple(
                String.format(Locale.US, "%02d", h),
                String.format(Locale.US, "%02d", m),
                String.format(Locale.US, "%02d", s),
                1f
            )
        }
    }

    val weekdayLabel = remember(now.dayOfWeek) {
        now.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.CHINA)
    }
    val dateSubtitle = remember(now.monthValue, now.dayOfMonth, weekdayLabel, amPmLabel) {
        val base = "${now.monthValue}月${now.dayOfMonth}日  $weekdayLabel"
        if (amPmLabel != null) "$base  ·  $amPmLabel" else base
    }

    fun bumpInteraction() {
        controlsVisible = true
        interactionTick += 1
    }

    fun toggleOrientation() {
        bumpInteraction()
        val act = activity ?: return
        act.requestedOrientation = if (isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .pointerInput(touchLocked, isNightDimPalette, showTimePicker, showStatsDialog) {
                if (touchLocked || showTimePicker || showStatsDialog) return@pointerInput
                var inEdgeZone = false
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val inHorizontalEdge = offset.x <= w * 0.16f || offset.x >= w * 0.84f
                        val inVerticalMiddle = offset.y in (h * 0.25f)..(h * 0.75f)
                        inEdgeZone = inHorizontalEdge && inVerticalMiddle
                    },
                    onDragEnd = { inEdgeZone = false },
                    onDragCancel = { inEdgeZone = false },
                    onVerticalDrag = { _, dragAmount ->
                        if (!inEdgeZone) return@detectVerticalDragGestures
                        val base = manualBrightness
                            ?: if (isNightDimPalette) 0.08f else 0.55f
                        val next = (base - dragAmount / 650f).coerceIn(0.02f, 1.0f)
                        manualBrightness = next
                        brightnessHudLevel = next
                        showBrightnessHud = true
                    }
                )
            }
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (touchLocked) {
                        lockHintVisible = true
                        return@combinedClickable
                    }
                    if (countdownFinished) {
                        countdownFinished = false
                    }
                    controlsVisible = !controlsVisible
                    if (controlsVisible) interactionTick += 1
                },
                onLongClick = {
                    if (touchLocked) {
                        touchLocked = false
                        lockHintVisible = false
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        bumpInteraction()
                    }
                }
            )
            .safeDrawingPadding()
    ) {
        // Floating top-left back button (auto-hides with controls)
        AnimatedVisibility(
            visible = controlsVisible && !touchLocked,
            enter = fadeIn(animationSpec = tween(200)),
            exit = fadeOut(animationSpec = tween(260)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = if (isLandscape) 18.dp else 14.dp, top = if (isLandscape) 10.dp else 18.dp)
        ) {
            val btnBg = if (isDarkBg) Color(0xFF1C1C1E).copy(alpha = 0.86f) else Color.White.copy(alpha = 0.90f)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = if (isDarkBg) 0.45f else 0.10f),
                        spotColor = Color.Black.copy(alpha = if (isDarkBg) 0.45f else 0.10f)
                    )
                    .clip(CircleShape)
                    .background(btnBg)
                    .luminousContourGlow(
                        shape = CircleShape,
                        isDark = isDarkBg,
                        intensity = if (isDarkBg) 0.72f else 0.85f,
                        strokeWidth = 0.9.dp
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = digitColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Subtle ambient battery indicator (top-right, ideal for desk-stand landscape mode)
        if (batteryLevel in 0..100) {
            val fillColor = when {
                isCharging -> Color(0xFF10B981)
                batteryLevel <= 20 -> Color(0xFFEF4444)
                else -> subTextColor
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = if (isLandscape) 20.dp else 16.dp, top = if (isLandscape) 16.dp else 26.dp)
                    .alpha(if (controlsVisible) 0.85f else 0.45f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                BatteryLevelIcon(
                    level = batteryLevel,
                    isCharging = isCharging,
                    outlineColor = subTextColor.copy(alpha = 0.72f),
                    fillColor = fillColor
                )
                Text(
                    text = "$batteryLevel%",
                    fontSize = 11.sp,
                    color = if (isCharging || batteryLevel <= 20) fillColor else subTextColor,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Subtle date / focus status caption + clickable stats chip + Pomodoro one-tap next cycle button
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (isLandscape) 12.dp else 28.dp)
                .alpha(if (mode == FocusClockMode.CLOCK || controlsVisible || countdownFinished || lockHintVisible) 1f else 0.35f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = when {
                    lockHintVisible -> "屏幕已锁定 · 长按任意处解锁"
                    mode == FocusClockMode.CLOCK -> dateSubtitle
                    mode == FocusClockMode.COUNTDOWN -> if (countdownFinished) {
                        if (lastSessionWasBreak) "休息结束，准备开始专注" else "专注完成，休息一下吧"
                    } else {
                        if (pomodoroRound > 0 && !lastSessionWasBreak) "$activeTaskTitle · 第 ${pomodoroRound + 1} 轮" else activeTaskTitle
                    }
                    else -> taskLabel.ifBlank { "正向专注计时" }
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = if (countdownFinished || lockHintVisible) Color(0xFF0066FF) else subTextColor
            )
            if (controlsVisible && !countdownFinished) {
                Text(
                    text = if (todayFocusMinutes > 0) "今日已专注 $todayFocusMinutes 分钟 · 统计" else "专注统计",
                    style = MaterialTheme.typography.labelSmall,
                    color = subTextColor.copy(alpha = 0.85f),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            bumpInteraction()
                            showStatsDialog = true
                        }
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                )
            }
            if (mode == FocusClockMode.COUNTDOWN && countdownFinished && !touchLocked) {
                val nextMinutes = if (lastSessionWasBreak) 25 else 5
                val nextLabel = if (lastSessionWasBreak) "开始专注 25 分钟" else "休息 5 分钟"
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0066FF))
                        .clickable {
                            val nextMs = nextMinutes * 60L * 1000L
                            lastSessionWasBreak = !lastSessionWasBreak
                            countdownTotalMs = nextMs
                            countdownRemainingMs = nextMs
                            countdownFinished = false
                            countdownEndElapsedMs = SystemClock.elapsedRealtime() + nextMs
                            countdownRunning = true
                            controlsVisible = false
                        }
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = nextLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }

        // Main ornament display (with ±3dp anti-burn-in micro-shift)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isLandscape) 24.dp else 18.dp)
                .offset(x = offsetX, y = offsetY),
            contentAlignment = Alignment.Center
        ) {
            val availW = maxWidth
            val availH = maxHeight
            val clockAlpha = if (countdownFinished) finishPulse else 1f

            if (style == FocusClockStyle.FLIP) {
                val cardGap = if (isLandscape) 12.dp else 7.dp
                val colonW = if (isLandscape) 18.dp else 10.dp
                // Row has 5 children (3 cards + 2 colons) => 4 gaps of cardGap
                val maxCardW = ((availW - cardGap * 4 - colonW * 2) / 3f).coerceAtMost(if (isLandscape) 220.dp else 120.dp)
                val maxCardH = (availH * (if (isLandscape) 0.62f else 0.24f)).coerceIn(84.dp, 240.dp)
                val cardW = maxCardW.coerceAtLeast(64.dp)
                val cardH = minOf(maxCardH, cardW * 1.18f)
                val fontSize = with(LocalDensity.current) {
                    minOf(cardH.toPx() * 0.54f, cardW.toPx() * 0.56f).toSp()
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(cardGap),
                    modifier = Modifier
                        .graphicsLayer { alpha = clockAlpha }
                        .clickable(
                            enabled = !touchLocked && mode == FocusClockMode.COUNTDOWN && !countdownRunning,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            bumpInteraction()
                            showTimePicker = true
                        }
                ) {
                    FlipDigitCard(
                        value = displayH,
                        width = cardW,
                        height = cardH,
                        fontSize = fontSize,
                        topColor = cardTopColor,
                        bottomColor = cardBottomColor,
                        digitColor = digitColor,
                        creaseColor = creaseColor,
                        isDark = isDarkBg
                    )
                    ClockColon(
                        color = subTextColor.copy(alpha = 0.55f),
                        size = (cardH * 0.08f).coerceIn(5.dp, 12.dp),
                        width = colonW
                    )
                    FlipDigitCard(
                        value = displayM,
                        width = cardW,
                        height = cardH,
                        fontSize = fontSize,
                        topColor = cardTopColor,
                        bottomColor = cardBottomColor,
                        digitColor = digitColor,
                        creaseColor = creaseColor,
                        isDark = isDarkBg
                    )
                    ClockColon(
                        color = subTextColor.copy(alpha = 0.55f),
                        size = (cardH * 0.08f).coerceIn(5.dp, 12.dp),
                        width = colonW
                    )
                    FlipDigitCard(
                        value = displayS,
                        width = cardW,
                        height = cardH,
                        fontSize = fontSize,
                        topColor = cardTopColor,
                        bottomColor = cardBottomColor,
                        digitColor = digitColor,
                        creaseColor = creaseColor,
                        isDark = isDarkBg
                    )
                }
            } else {
                val targetFontPx = with(LocalDensity.current) {
                    minOf(availW.toPx() * 0.19f, availH.toPx() * (if (isLandscape) 0.44f else 0.22f))
                }
                val minimalFontSize = with(LocalDensity.current) { targetFontPx.toSp() }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.graphicsLayer { alpha = clockAlpha }
                ) {
                    Text(
                        text = "$displayH:$displayM:$displayS",
                        fontSize = minimalFontSize,
                        fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                        color = digitColor,
                        modifier = Modifier.clickable(
                            enabled = mode == FocusClockMode.COUNTDOWN && !countdownRunning,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            bumpInteraction()
                            showTimePicker = true
                        }
                    )
                    if (mode == FocusClockMode.COUNTDOWN) {
                        Box(
                            modifier = Modifier
                                .width((availW * 0.62f).coerceIn(180.dp, 460.dp))
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(subTextColor.copy(alpha = 0.20f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progress)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFF06B6D4))
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Transient brightness slider feedback HUD (rendered above clock cards)
        AnimatedVisibility(
            visible = showBrightnessHud,
            enter = fadeIn(animationSpec = tween(140)),
            exit = fadeOut(animationSpec = tween(220)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (isLandscape) 40.dp else 88.dp)
        ) {
            val hudBg = if (isDarkBg) Color(0xFF1C1C1E).copy(alpha = 0.94f) else Color.White.copy(alpha = 0.96f)
            val hudOuterShadow = if (isDarkBg) Color.Black.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.12f)
            val hudContactShadow = if (isDarkBg) Color.Black.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.06f)
            Row(
                modifier = Modifier
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        ambientColor = hudOuterShadow,
                        spotColor = hudOuterShadow
                    )
                    .shadow(
                        elevation = 3.dp,
                        shape = CircleShape,
                        ambientColor = hudContactShadow,
                        spotColor = hudContactShadow
                    )
                    .clip(CircleShape)
                    .background(hudBg)
                    .luminousContourGlow(
                        shape = CircleShape,
                        isDark = isDarkBg,
                        intensity = if (isDarkBg) 0.78f else 0.90f,
                        strokeWidth = 1.dp
                    )
                    .clickable {
                        manualBrightness = null
                        showBrightnessHud = false
                    }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LightMode,
                    contentDescription = null,
                    tint = if (clockTheme == FocusClockTheme.AMBER) Color(0xFFE59A3C) else Color(0xFFF59E0B),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "亮度 ${(brightnessHudLevel * 100).toInt()}% · 点此自动",
                    style = MaterialTheme.typography.labelMedium,
                    color = digitColor
                )
            }
        }

        // Translucent floating control capsule (auto-hides after 3s)
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(320)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (isLandscape) 14.dp else 26.dp, start = 12.dp, end = 12.dp)
        ) {
            val capsuleBg = if (isDarkBg) Color(0xFF1C1C1E).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.94f)
            val outerShadowColor = if (isDarkBg) Color.Black.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.11f)
            val contactShadowColor = if (isDarkBg) Color.Black.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.06f)
            val capsuleModifier = Modifier
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = outerShadowColor,
                    spotColor = outerShadowColor
                )
                .shadow(
                    elevation = 3.dp,
                    shape = CircleShape,
                    ambientColor = contactShadowColor,
                    spotColor = contactShadowColor
                )
                .clip(CircleShape)
                .background(capsuleBg)
                .luminousContourGlow(
                    shape = CircleShape,
                    isDark = isDarkBg,
                    intensity = if (isDarkBg) 0.78f else 0.90f,
                    strokeWidth = 1.dp
                )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Mode switcher pill
                Row(
                    modifier = capsuleModifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    FocusClockMode.entries.forEach { option ->
                        val selected = mode == option
                        val pillBg = when {
                            selected && isDarkBg -> Color.White.copy(alpha = 0.16f)
                            selected -> Color(0xFF1C1C1E)
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .then(
                                    if (selected) {
                                        Modifier
                                            .shadow(
                                                elevation = 4.dp,
                                                shape = CircleShape,
                                                ambientColor = Color.Black.copy(alpha = if (isDarkBg) 0.35f else 0.14f),
                                                spotColor = Color.Black.copy(alpha = if (isDarkBg) 0.35f else 0.14f)
                                            )
                                            .clip(CircleShape)
                                            .background(pillBg)
                                            .luminousContourGlow(
                                                shape = CircleShape,
                                                isDark = true,
                                                intensity = if (isDarkBg) 0.65f else 0.50f,
                                                strokeWidth = 0.9.dp
                                            )
                                    } else {
                                        Modifier
                                            .clip(CircleShape)
                                            .background(Color.Transparent)
                                    }
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    bumpInteraction()
                                    mode = option
                                    countdownFinished = false
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = when {
                                    selected -> Color.White
                                    isDarkBg -> Color(0xFFE4E4E7)
                                    else -> Color(0xFF3F3F46)
                                }
                            )
                        }
                    }
                }

                // Action controls capsule
                Row(
                    modifier = capsuleModifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (mode == FocusClockMode.COUNTDOWN) {
                        IconButton(
                            onClick = {
                                bumpInteraction()
                                showTimePicker = true
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "设置时间",
                                tint = digitColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                bumpInteraction()
                                countdownFinished = false
                                if (countdownRunning) {
                                    countdownRemainingMs = (countdownEndElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                                    countdownRunning = false
                                } else {
                                    if (countdownRemainingMs <= 0L) countdownRemainingMs = countdownTotalMs
                                    countdownEndElapsedMs = SystemClock.elapsedRealtime() + countdownRemainingMs
                                    countdownRunning = true
                                }
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = if (countdownRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (countdownRunning) "暂停" else "开始",
                                tint = Color(0xFF0066FF),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                bumpInteraction()
                                countdownRunning = false
                                countdownFinished = false
                                countdownRemainingMs = countdownTotalMs
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "重置",
                                tint = digitColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else if (mode == FocusClockMode.STOPWATCH) {
                        IconButton(
                            onClick = {
                                bumpInteraction()
                                if (stopwatchRunning) {
                                    stopwatchAccumulatedMs += SystemClock.elapsedRealtime() - stopwatchStartElapsedMs
                                    stopwatchRunning = false
                                } else {
                                    stopwatchStartElapsedMs = SystemClock.elapsedRealtime()
                                    stopwatchRunning = true
                                }
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = if (stopwatchRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (stopwatchRunning) "暂停" else "开始",
                                tint = Color(0xFF0066FF),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                bumpInteraction()
                                stopwatchRunning = false
                                stopwatchAccumulatedMs = 0L
                                lastRecordedStopwatchMin = 0
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "重置",
                                tint = digitColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // 12/24 hour format toggle (CLOCK mode)
                    if (mode == FocusClockMode.CLOCK) {
                        Text(
                            text = if (use12Hour) "12H" else "24H",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = digitColor,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    bumpInteraction()
                                    val next12 = !use12Hour
                                    use12Hour = next12
                                    prefs.edit().putBoolean(KEY_USE_12H, next12).apply()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }

                    // Flip / Minimal style toggle
                    Text(
                        text = if (style == FocusClockStyle.FLIP) "极简" else "翻页",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = digitColor,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                bumpInteraction()
                                val nextStyle = if (style == FocusClockStyle.FLIP) FocusClockStyle.MINIMAL else FocusClockStyle.FLIP
                                style = nextStyle
                                prefs.edit().putString(KEY_STYLE, nextStyle.name).apply()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )

                    // Touch lock button (long-press anywhere to unlock)
                    IconButton(
                        onClick = {
                            touchLocked = true
                            controlsVisible = false
                            lockHintVisible = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "锁定屏幕防误触",
                            tint = digitColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // One-tap Landscape / Portrait switch
                    IconButton(
                        onClick = { toggleOrientation() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ScreenRotation,
                            contentDescription = "切换横竖屏",
                            tint = digitColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // 6-palette desk theme cycler (跟随 / 浅色 / 深色 / 纯黑 / 暖米 / 琥珀)
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                bumpInteraction()
                                val entries = FocusClockTheme.entries
                                val nextTheme = entries[(clockTheme.ordinal + 1) % entries.size]
                                clockTheme = nextTheme
                                manualBrightness = null
                                prefs.edit().putString(KEY_THEME_PALETTE, nextTheme.name).apply()
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = "切换配色主题",
                            tint = when (clockTheme) {
                                FocusClockTheme.AMBER -> Color(0xFFE59A3C)
                                FocusClockTheme.PAPER -> Color(0xFFB59F82)
                                FocusClockTheme.OLED -> Color(0xFFF59E0B)
                                else -> digitColor
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = clockTheme.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = digitColor
                        )
                    }
                }
            }
        }
    }

    if (showStatsDialog) {
        val minutesMap = remember(todayFocusMinutes) {
            FocusStatsCalculator.parseMinutesMap(prefs.all)
        }
        FocusStatsDialog(
            minutesByDate = minutesMap,
            onDismiss = {
                showStatsDialog = false
                bumpInteraction()
            }
        )
    }

    if (showTimePicker) {
        CountdownTimePickerDialog(
            initialTotalSeconds = (countdownTotalMs / 1000L).toInt(),
            initialTaskLabel = taskLabel,
            initialAutoPomodoro = autoPomodoro,
            onDismiss = {
                showTimePicker = false
                bumpInteraction()
            },
            onConfirm = { totalSeconds, newTaskLabel, newAutoPomodoro ->
                val ms = totalSeconds.toLong().coerceAtLeast(10L) * 1000L
                val trimmedTask = newTaskLabel.trim().take(10)
                countdownRunning = false
                countdownFinished = false
                countdownTotalMs = ms
                countdownRemainingMs = ms
                taskLabel = trimmedTask
                autoPomodoro = newAutoPomodoro
                prefs.edit()
                    .putLong(KEY_COUNTDOWN_TOTAL_MS, ms)
                    .putString(KEY_TASK_LABEL, trimmedTask)
                    .putBoolean(KEY_AUTO_POMODORO, newAutoPomodoro)
                    .apply()
                showTimePicker = false
                bumpInteraction()
            }
        )
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun BatteryLevelIcon(
    level: Int,
    isCharging: Boolean,
    outlineColor: Color,
    fillColor: Color
) {
    val clamped = level.coerceIn(0, 100) / 100f
    androidx.compose.foundation.Canvas(
        modifier = Modifier.size(width = 22.dp, height = 11.dp)
    ) {
        val strokePx = 1.2.dp.toPx()
        val capW = 2.dp.toPx()
        val capGap = 1.dp.toPx()
        val bodyW = size.width - capW - capGap
        val bodyH = size.height
        val bodyRadius = androidx.compose.ui.geometry.CornerRadius(2.6.dp.toPx(), 2.6.dp.toPx())

        // Outer battery body outline
        drawRoundRect(
            color = outlineColor,
            topLeft = androidx.compose.ui.geometry.Offset(strokePx / 2f, strokePx / 2f),
            size = androidx.compose.ui.geometry.Size(bodyW - strokePx, bodyH - strokePx),
            cornerRadius = bodyRadius,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokePx)
        )

        // Positive terminal cap
        val capH = bodyH * 0.42f
        drawRoundRect(
            color = outlineColor,
            topLeft = androidx.compose.ui.geometry.Offset(bodyW + capGap, (bodyH - capH) / 2f),
            size = androidx.compose.ui.geometry.Size(capW, capH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.dp.toPx(), 1.dp.toPx())
        )

        // Inner proportional charge fill
        val pad = strokePx + 1.dp.toPx()
        val maxFillW = (bodyW - pad * 2f).coerceAtLeast(0f)
        val fillW = (maxFillW * clamped).coerceAtLeast(if (clamped > 0f) 1.5.dp.toPx() else 0f)
        if (fillW > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = androidx.compose.ui.geometry.Offset(pad, pad),
                size = androidx.compose.ui.geometry.Size(fillW, bodyH - pad * 2f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.4.dp.toPx(), 1.4.dp.toPx())
            )
        }

        // Subtle charging lightning bolt overlay
        if (isCharging) {
            val cx = bodyW / 2f
            val cy = bodyH / 2f
            val bolt = androidx.compose.ui.graphics.Path().apply {
                moveTo(cx + 0.8.dp.toPx(), cy - 3.6.dp.toPx())
                lineTo(cx - 1.9.dp.toPx(), cy + 0.3.dp.toPx())
                lineTo(cx + 0.1.dp.toPx(), cy + 0.3.dp.toPx())
                lineTo(cx - 0.8.dp.toPx(), cy + 3.6.dp.toPx())
                lineTo(cx + 1.9.dp.toPx(), cy - 0.3.dp.toPx())
                lineTo(cx - 0.1.dp.toPx(), cy - 0.3.dp.toPx())
                close()
            }
            drawPath(path = bolt, color = Color.White.copy(alpha = 0.92f))
        }
    }
}
