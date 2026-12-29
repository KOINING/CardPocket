package com.koining.cardpocket.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import com.koining.cardpocket.ui.components.bleedHorizontal
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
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

private const val FOCUS_PREFS = "cardpocket_focus_timer_prefs"
private const val KEY_FOCUS_MINUTES_PREFIX = "focus_minutes_"
private const val KEY_STYLE = "focus_style"
private const val KEY_NIGHT_MODE = "focus_pure_black_night"
private const val KEY_COUNTDOWN_TOTAL_MS = "focus_countdown_total_ms"
private const val KEY_USE_12H = "focus_use_12h"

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
 * - Countdown timer (presets + custom HH:MM:SS, pomodoro break loop, silent haptic completion)
 * - Stopwatch (count-up focus session)
 * Default 3D split-flap flip-clock style with optional minimal digital mode,
 * one-tap landscape/portrait switch, OLED pure black low-brightness night mode, touch lock, and ±3dp burn-in shift.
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

    var mode by remember { mutableStateOf(FocusClockMode.CLOCK) }
    var style by remember {
        val saved = prefs.getString(KEY_STYLE, FocusClockStyle.FLIP.name)
        val initial = FocusClockStyle.entries.firstOrNull { it.name == saved } ?: FocusClockStyle.FLIP
        mutableStateOf(initial)
    }
    var use12Hour by remember { mutableStateOf(prefs.getBoolean(KEY_USE_12H, false)) }
    var pureBlackNight by remember {
        val initial = if (prefs.contains(KEY_NIGHT_MODE)) {
            prefs.getBoolean(KEY_NIGHT_MODE, systemDark)
        } else {
            systemDark
        }
        mutableStateOf(initial)
    }
    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var showTimePicker by remember { mutableStateOf(false) }
    var touchLocked by remember { mutableStateOf(false) }
    var lockHintVisible by remember { mutableStateOf(false) }
    var lastSessionWasBreak by remember { mutableStateOf(false) }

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

    // Anti-burn-in subtle pixel micro-shift every 60 seconds
    var shiftStep by remember { mutableIntStateOf(0) }
    val shiftTargets = remember {
        listOf(0 to 0, 3 to -2, -2 to 3, 2 to 2, -3 to -2)
    }
    val offsetX by animateDpAsState(
        targetValue = shiftTargets[shiftStep % shiftTargets.size].first.dp,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "burn_in_x"
    )
    val offsetY by animateDpAsState(
        targetValue = shiftTargets[shiftStep % shiftTargets.size].second.dp,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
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

    // Automatically sync Android 16/17 promoted Live Update notification with active session
    LaunchedEffect(mode, countdownRunning, stopwatchRunning, lastSessionWasBreak, countdownTotalMs) {
        when {
            mode == FocusClockMode.COUNTDOWN && countdownRunning -> {
                com.koining.cardpocket.security.FocusLiveUpdateHelper.resetDismissed()
                while (countdownRunning && !com.koining.cardpocket.security.FocusLiveUpdateHelper.isDismissedForCurrentSession()) {
                    val rem = (countdownEndElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                    val sec = ((rem + 999L) / 1000L).coerceAtLeast(0L)
                    val shortLabel = com.koining.cardpocket.security.FocusLiveUpdateHelper.formatShortDuration(sec)
                    com.koining.cardpocket.security.FocusLiveUpdateHelper.showCountdown(
                        context = context,
                        title = if (lastSessionWasBreak) "休息倒计时" else "专注倒计时",
                        remainingMs = rem,
                        totalMs = countdownTotalMs,
                        shortText = shortLabel,
                        isBreak = lastSessionWasBreak
                    )
                    if (rem <= 0L) break
                    delay(com.koining.cardpocket.security.FocusLiveUpdateHelper.adaptiveRefreshIntervalMs(countdownTotalMs))
                }
            }
            mode == FocusClockMode.STOPWATCH && stopwatchRunning -> {
                com.koining.cardpocket.security.FocusLiveUpdateHelper.resetDismissed()
                val elapsed = stopwatchAccumulatedMs + (SystemClock.elapsedRealtime() - stopwatchStartElapsedMs)
                val sec = (elapsed / 1000L).coerceAtLeast(0L)
                val shortLabel = com.koining.cardpocket.security.FocusLiveUpdateHelper.formatShortDuration(sec)
                com.koining.cardpocket.security.FocusLiveUpdateHelper.showStopwatch(
                    context = context,
                    elapsedMs = elapsed,
                    shortText = shortLabel
                )
            }
            else -> com.koining.cardpocket.security.FocusLiveUpdateHelper.cancel(context)
        }
    }

    // Automatically dim window brightness in pure black OLED night mode for comfortable bedside use
    LaunchedEffect(pureBlackNight, activity) {
        val win = activity?.window ?: return@LaunchedEffect
        val lp = win.attributes
        lp.screenBrightness = if (pureBlackNight) 0.08f else originalBrightness
        win.attributes = lp
    }

    // Auto-hide touch-lock hint whisper after 1.5s
    LaunchedEffect(lockHintVisible) {
        if (lockHintVisible) {
            delay(1_500L)
            lockHintVisible = false
        }
    }

    // Auto-hide controls after 3s of inactivity (keep visible while time picker dialog is open)
    LaunchedEffect(controlsVisible, interactionTick, showTimePicker) {
        if (controlsVisible && !showTimePicker) {
            delay(3_000L)
            controlsVisible = false
        }
    }

    // Helper to persist earned focus minutes locally
    fun addFocusMinutes(mins: Int) {
        if (mins <= 0) return
        todayFocusMinutes += mins
        prefs.edit().putInt(todayKey, todayFocusMinutes).apply()
    }

    // Unified accurate tick loop + 60s anti-burn-in shift
    LaunchedEffect(mode, countdownRunning, stopwatchRunning) {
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
                    countdownFinished = true
                    controlsVisible = true
                    interactionTick += 1
                    addFocusMinutes((countdownTotalMs / 60_000L).toInt().coerceAtLeast(1))
                    // Silent gentle multi-pulse vibration (no sound)
                    repeat(3) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        delay(220L)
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

    val isDarkBg = pureBlackNight || systemDark
    val bgColor = when {
        pureBlackNight -> Color.Black
        systemDark -> Color(0xFF0A0A0C)
        else -> Color(0xFFF3F4F8)
    }
    val cardTopColor = when {
        pureBlackNight -> Color(0xFF17171A)
        systemDark -> Color(0xFF202024)
        else -> Color.White
    }
    val cardBottomColor = when {
        pureBlackNight -> Color(0xFF121215)
        systemDark -> Color(0xFF1A1A1E)
        else -> Color(0xFFF6F7FB)
    }
    val digitColor = when {
        pureBlackNight -> Color(0xFFE4E4E7)
        systemDark -> Color(0xFFF4F4F5)
        else -> Color(0xFF18181B)
    }
    val subTextColor = when {
        pureBlackNight -> Color(0xFF71717A)
        systemDark -> Color(0xFFA1A1AA)
        else -> Color(0xFF6B7280)
    }
    val creaseColor = when {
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
        // Subtle date / focus status caption + Pomodoro one-tap next cycle button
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
                        if (lastSessionWasBreak) "休息倒计时" else "专注倒计时"
                    }
                    else -> "正向专注计时"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = if (countdownFinished || lockHintVisible) Color(0xFF0066FF) else subTextColor
            )
            if (controlsVisible && todayFocusMinutes > 0 && !countdownFinished) {
                Text(
                    text = "今日已专注 $todayFocusMinutes 分钟",
                    style = MaterialTheme.typography.labelSmall,
                    color = subTextColor.copy(alpha = 0.8f)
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
                val cardGap = if (isLandscape) 12.dp else 8.dp
                val colonW = if (isLandscape) 18.dp else 10.dp
                val maxCardW = ((availW - cardGap * 2 - colonW * 2) / 3f).coerceAtMost(if (isLandscape) 220.dp else 120.dp)
                val maxCardH = (availH * (if (isLandscape) 0.62f else 0.24f)).coerceIn(84.dp, 240.dp)
                val cardW = maxCardW.coerceAtLeast(64.dp)
                val cardH = minOf(maxCardH, cardW * 1.18f)
                val fontSize = with(LocalDensity.current) { (cardH.toPx() * 0.58f).toSp() }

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
                    IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = digitColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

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
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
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
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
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

                    // Pure black OLED night mode toggle
                    IconButton(
                        onClick = {
                            bumpInteraction()
                            val nextNight = !pureBlackNight
                            pureBlackNight = nextNight
                            prefs.edit().putBoolean(KEY_NIGHT_MODE, nextNight).apply()
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = if (pureBlackNight) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "切换纯黑夜览",
                            tint = if (pureBlackNight) Color(0xFFF59E0B) else digitColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        CountdownTimePickerDialog(
            initialTotalSeconds = (countdownTotalMs / 1000L).toInt(),
            onDismiss = {
                showTimePicker = false
                bumpInteraction()
            },
            onConfirm = { totalSeconds ->
                val ms = totalSeconds.toLong().coerceAtLeast(10L) * 1000L
                countdownRunning = false
                countdownFinished = false
                countdownTotalMs = ms
                countdownRemainingMs = ms
                prefs.edit().putLong(KEY_COUNTDOWN_TOTAL_MS, ms).apply()
                showTimePicker = false
                bumpInteraction()
            }
        )
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun ClockColon(
    color: Color,
    size: Dp,
    width: Dp
) {
    Column(
        modifier = Modifier.width(width),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(size * 1.4f)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
private fun FlipDigitCard(
    value: String,
    width: Dp,
    height: Dp,
    fontSize: TextUnit,
    topColor: Color,
    bottomColor: Color,
    digitColor: Color,
    creaseColor: Color,
    isDark: Boolean = false
) {
    var previousValue by remember { mutableStateOf(value) }
    var activeFlipValue by remember { mutableStateOf(value) }
    val flipProgress = remember { Animatable(1f) } // 0f -> 1f

    LaunchedEffect(value) {
        if (value != activeFlipValue) {
            previousValue = activeFlipValue
            activeFlipValue = value
            flipProgress.snapTo(0f)
            flipProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
            previousValue = value
        }
    }

    val progress = flipProgress.value
    val isFlipping = progress < 0.999f
    val cornerRadius = (height * 0.14f).coerceIn(12.dp, 26.dp)
    val shape = RoundedCornerShape(cornerRadius)
    val density = LocalDensity.current.density

    val outerShadowColor = if (isDark) {
        Color.Black.copy(alpha = 0.50f)
    } else {
        Color.Black.copy(alpha = 0.11f)
    }
    val contactShadowColor = if (isDark) {
        Color.Black.copy(alpha = 0.35f)
    } else {
        Color.Black.copy(alpha = 0.06f)
    }

    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = outerShadowColor,
                spotColor = outerShadowColor
            )
            .shadow(
                elevation = 3.dp,
                shape = shape,
                ambientColor = contactShadowColor,
                spotColor = contactShadowColor
            )
            .clip(shape)
            .luminousContourGlow(
                shape = shape,
                isDark = isDark,
                intensity = if (isDark) 0.72f else 0.85f,
                strokeWidth = 1.dp
            )
    ) {
        // Static base: top half shows NEW value, bottom half shows OLD value during flip
        HalfDigitPanel(
            text = activeFlipValue,
            fontSize = fontSize,
            isTop = true,
            bgColor = topColor,
            digitColor = digitColor,
            height = height,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        HalfDigitPanel(
            text = if (isFlipping && progress < 0.5f) previousValue else activeFlipValue,
            fontSize = fontSize,
            isTop = false,
            bgColor = bottomColor,
            digitColor = digitColor,
            height = height,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Animated upper flap folding down (0f -> 0.5f) with progressive angle-based shadow
        if (isFlipping && progress < 0.5f) {
            val foldFraction = (progress / 0.5f).coerceIn(0f, 1f)
            val angle = -foldFraction * 90f
            HalfDigitPanel(
                text = previousValue,
                fontSize = fontSize,
                isTop = true,
                bgColor = topColor,
                digitColor = digitColor,
                height = height,
                shadowAlpha = foldFraction * 0.18f,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        rotationX = angle
                        cameraDistance = 16f * density
                    }
            )
        }

        // Animated lower flap unfolding down (0.5f -> 1f) with receding angle-based shadow
        if (isFlipping && progress >= 0.5f) {
            val unfoldFraction = ((progress - 0.5f) / 0.5f).coerceIn(0f, 1f)
            val angle = (1f - unfoldFraction) * 90f
            HalfDigitPanel(
                text = activeFlipValue,
                fontSize = fontSize,
                isTop = false,
                bgColor = bottomColor,
                digitColor = digitColor,
                height = height,
                shadowAlpha = (1f - unfoldFraction) * 0.16f,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        rotationX = angle
                        cameraDistance = 16f * density
                    }
            )
        }

        // Center split-flap hinge crease + subtle side hinge notches
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.4.dp)
                .align(Alignment.Center)
                .background(creaseColor)
        )
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 10.dp)
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(creaseColor)
        )
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 10.dp)
                .align(Alignment.CenterEnd)
                .clip(RoundedCornerShape(topStart = 2.dp, bottomStart = 2.dp))
                .background(creaseColor)
        )
    }
}

@Composable
private fun HalfDigitPanel(
    text: String,
    fontSize: TextUnit,
    isTop: Boolean,
    bgColor: Color,
    digitColor: Color,
    height: Dp,
    shadowAlpha: Float = 0f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height / 2)
            .clipToBounds()
            .background(bgColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(
                    align = if (isTop) Alignment.Top else Alignment.Bottom,
                    unbounded = true
                )
                .height(height),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = fontSize,
                lineHeight = fontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                style = androidx.compose.ui.text.TextStyle(
                    platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                        includeFontPadding = false
                    )
                ),
                color = digitColor,
                maxLines = 1
            )
        }
        if (shadowAlpha > 0.005f) {
            val shadowBrush = if (isTop) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = shadowAlpha * 0.25f),
                        Color.Black.copy(alpha = shadowAlpha)
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = shadowAlpha),
                        Color.Black.copy(alpha = shadowAlpha * 0.20f)
                    )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(shadowBrush)
            )
        }
    }
}

@Composable
private fun CountdownTimePickerDialog(
    initialTotalSeconds: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var hours by remember { mutableIntStateOf((initialTotalSeconds / 3600).coerceIn(0, 23)) }
    var minutes by remember { mutableIntStateOf(((initialTotalSeconds % 3600) / 60).coerceIn(0, 59)) }
    var seconds by remember { mutableIntStateOf((initialTotalSeconds % 60).coerceIn(0, 59)) }

    val presets = listOf(5 to "5分", 15 to "15分", 25 to "25分", 45 to "45分", 60 to "60分")

    LuminousDialog(
        title = "设置倒计时",
        onDismissRequest = onDismiss,
        confirmText = "确定",
        confirmEnabled = (hours * 3600 + minutes * 60 + seconds) >= 10,
        dismissText = "取消",
        onConfirm = {
            onConfirm(hours * 3600 + minutes * 60 + seconds)
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .bleedHorizontal(20.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { (mins, label) ->
                    val selected = hours == mins / 60 && minutes == mins % 60 && seconds == 0
                    LiquidGlassChip(
                        label = label,
                        selected = selected,
                        onClick = {
                            hours = mins / 60
                            minutes = mins % 60
                            seconds = 0
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TimeUnitStepper("时", hours, 0, 23) { hours = it }
                TimeUnitStepper("分", minutes, 0, 59) { minutes = it }
                TimeUnitStepper("秒", seconds, 0, 59) { seconds = it }
            }
        }
    }
}

@Composable
private fun TimeUnitStepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = { onChange(if (value >= max) min else value + 1) },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "增加$label",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
        Box(
            modifier = Modifier
                .width(56.dp)
                .clip(RoundedCornerShape(LuminousRadius.Inner))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = String.format(Locale.US, "%02d", value),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IconButton(
            onClick = { onChange(if (value <= min) max else value - 1) },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = "减少$label",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
