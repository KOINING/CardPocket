package com.koining.cardpocket.security

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.koining.cardpocket.MainActivity
import com.koining.cardpocket.R
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.Locale

/**
 * Posts an ongoing progress-centric Live Update notification for FocusTimer sessions.
 *
 * Follows official Android 16 / 17 Live Update guidelines:
 * - Declares POST_PROMOTED_NOTIFICATIONS (install-time non-runtime permission).
 * - Uses standard Notification.ProgressStyle (countdown) / standard style (stopwatch)
 *   with zero RemoteViews, setColorized(false), and IMPORTANCE_LOW channel.
 * - Uses string extra "android.requestPromotedOngoing" = true (compatible with compileSdk 36).
 * - Uses minimalist monochrome ring icon (ic_focus_ring) for crisp status-bar chip rendering.
 * - Preserves OS default paper-plane tracker icon with colored ProgressStyle segment.
 * - Omits static setShortCriticalText when setUsesChronometer(true) is active so the OS
 *   renders a live ticking timer in the status bar chip instead of a frozen string.
 * - Provides quick action buttons (暂停/继续, 结束) and deleteIntent dismissal tracking.
 */
object FocusLiveUpdateHelper {

    enum class Command {
        TOGGLE_PAUSE,
        STOP
    }

    const val CHANNEL_ID = "cardpocket_focus_live_updates"
    const val ACTION_LIVE_UPDATE_DISMISSED = "com.koining.cardpocket.ACTION_FOCUS_LIVE_UPDATE_DISMISSED"
    const val ACTION_LIVE_UPDATE_TOGGLE_PAUSE = "com.koining.cardpocket.ACTION_FOCUS_LIVE_UPDATE_TOGGLE_PAUSE"
    const val ACTION_LIVE_UPDATE_STOP = "com.koining.cardpocket.ACTION_FOCUS_LIVE_UPDATE_STOP"
    const val EXTRA_OPEN_FOCUS_TIMER = "com.koining.cardpocket.EXTRA_OPEN_FOCUS_TIMER"

    private const val CHANNEL_NAME = "专注时钟实时状态"
    private const val NOTIFICATION_ID = 20262
    private const val EXTRA_REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing"
    private const val PREFS_NAME = "cardpocket_focus_timer_prefs"
    private const val KEY_LIVE_UPDATE_ENABLED = "focus_live_update_enabled"

    @Volatile
    private var dismissedForCurrentSession: Boolean = false

    private val _commands = MutableSharedFlow<Command>(extraBufferCapacity = 4)
    val commands: SharedFlow<Command> = _commands.asSharedFlow()

    fun emitCommand(command: Command) {
        _commands.tryEmit(command)
    }

    fun isEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_LIVE_UPDATE_ENABLED, true)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_LIVE_UPDATE_ENABLED, enabled).apply()
        if (!enabled) {
            cancel(context)
        } else {
            dismissedForCurrentSession = false
        }
    }

    fun onUserDismissed() {
        dismissedForCurrentSession = true
    }

    fun resetDismissed() {
        dismissedForCurrentSession = false
    }

    fun isDismissedForCurrentSession(): Boolean = dismissedForCurrentSession

    fun canPostPromotedNotifications(context: Context): Boolean {
        if (!ExpiryNotificationHelper.hasNotificationPermission(context)) return false
        return if (Build.VERSION.SDK_INT >= 36) {
            runCatching {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.canPostPromotedNotifications()
            }.getOrDefault(false)
        } else {
            true
        }
    }

    fun openPromotionSettings(context: Context) {
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= 36) {
                add(
                    Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
            add(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            add(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }

        for (intent in candidates) {
            try {
                context.startActivity(intent)
                return
            } catch (_: ActivityNotFoundException) {
                // Try next fallback
            } catch (_: SecurityException) {
                // Try next fallback
            }
        }
    }

    fun formatShortDuration(totalSeconds: Long): String {
        val sec = totalSeconds.coerceAtLeast(0L)
        return if (sec >= 3600L) {
            val h = sec / 3600L
            val m = (sec % 3600L) / 60L
            String.format(Locale.US, "%dh%02dm", h, m)
        } else {
            String.format(Locale.US, "%02d:%02d", sec / 60L, sec % 60L)
        }
    }

    /**
     * Adaptive refresh interval for ProgressStyle updates:
     * - <= 3 min: 1s (smooth visual movement on short timers)
     * - <= 15 min: 2s
     * - > 15 min: 3s (avoids ColorOS notification throttling & unnecessary wakeups)
     */
    fun adaptiveRefreshIntervalMs(totalMs: Long): Long = when {
        totalMs <= 3L * 60_000L -> 1000L
        totalMs <= 15L * 60_000L -> 2000L
        else -> 3000L
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "专注倒计时/正计时进行时在通知栏或系统实况窗显示实时进度"
                    setSound(null, null)
                    enableVibration(false)
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun showCountdown(
        context: Context,
        title: String,
        remainingMs: Long,
        totalMs: Long,
        shortText: String,
        isBreak: Boolean = false,
        isPaused: Boolean = false
    ) {
        if (!isEnabled(context)) return
        if (dismissedForCurrentSession) return
        if (!ExpiryNotificationHelper.hasNotificationPermission(context)) return
        ensureChannel(context)

        val safeTotal = totalMs.coerceAtLeast(1L)
        val safeRem = remainingMs.coerceIn(0L, safeTotal)
        val elapsedProgress = (safeTotal - safeRem).coerceIn(0L, safeTotal)
        val progressPerMille = ((elapsedProgress * 1000L) / safeTotal).toInt().coerceIn(0, 1000)
        val targetWhenMs = System.currentTimeMillis() + safeRem
        val contentIntent = buildLaunchIntent(context)
        val deleteIntent = buildBroadcastIntent(context, ACTION_LIVE_UPDATE_DISMISSED, 3)
        val pauseResumeIntent = buildBroadcastIntent(context, ACTION_LIVE_UPDATE_TOGGLE_PAUSE, 4)
        val stopIntent = buildBroadcastIntent(context, ACTION_LIVE_UPDATE_STOP, 5)
        val contentLabel = when {
            isPaused && isBreak -> "休息已暂停 · 剩余 $shortText"
            isPaused -> "专注已暂停 · 剩余 $shortText"
            isBreak -> "休息进行中 · 剩余 $shortText"
            else -> "专注进行中 · 剩余 $shortText"
        }
        val toggleLabel = if (isPaused) "继续" else "暂停"

        val notification: Notification = if (Build.VERSION.SDK_INT >= 36) {
            buildApi36ProgressNotification(
                context = context,
                title = title,
                contentText = contentLabel,
                progress = progressPerMille,
                targetWhenMs = targetWhenMs,
                isCountdown = true,
                isBreak = isBreak,
                isPaused = isPaused,
                toggleLabel = toggleLabel,
                shortText = shortText,
                contentIntent = contentIntent,
                deleteIntent = deleteIntent,
                pauseResumeIntent = pauseResumeIntent,
                stopIntent = stopIntent
            )
        } else {
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_focus_ring)
                .setContentTitle(title)
                .setContentText(contentLabel)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(!isPaused)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setUsesChronometer(!isPaused)
                .setChronometerCountDown(true)
                .setWhen(targetWhenMs)
                .setShowWhen(!isPaused)
                .setProgress(1000, progressPerMille, false)
                .addAction(0, toggleLabel, pauseResumeIntent)
                .addAction(0, "结束", stopIntent)
                .setContentIntent(contentIntent)
                .setDeleteIntent(deleteIntent)
                .build()
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    fun showStopwatch(
        context: Context,
        title: String = "正向专注计时",
        elapsedMs: Long,
        shortText: String,
        isPaused: Boolean = false
    ) {
        if (!isEnabled(context)) return
        if (dismissedForCurrentSession) return
        if (!ExpiryNotificationHelper.hasNotificationPermission(context)) return
        ensureChannel(context)

        val startWhenMs = System.currentTimeMillis() - elapsedMs.coerceAtLeast(0L)
        val contentIntent = buildLaunchIntent(context)
        val deleteIntent = buildBroadcastIntent(context, ACTION_LIVE_UPDATE_DISMISSED, 3)
        val pauseResumeIntent = buildBroadcastIntent(context, ACTION_LIVE_UPDATE_TOGGLE_PAUSE, 4)
        val stopIntent = buildBroadcastIntent(context, ACTION_LIVE_UPDATE_STOP, 5)
        val contentLabel = if (isPaused) "已暂停 · 已专注 $shortText" else "正在计时 · 已专注 $shortText"
        val toggleLabel = if (isPaused) "继续" else "暂停"

        val notification: Notification = if (Build.VERSION.SDK_INT >= 36) {
            val extras = Bundle().apply {
                putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true)
            }
            Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_focus_ring)
                .setLargeIcon(android.graphics.drawable.Icon.createWithBitmap(getAccentRingBitmap(isBreak = false)))
                .setContentTitle(title)
                .setContentText(contentLabel)
                .setCategory(Notification.CATEGORY_PROGRESS)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setOngoing(!isPaused)
                .setOnlyAlertOnce(true)
                .setUsesChronometer(!isPaused)
                .setWhen(startWhenMs)
                .setShowWhen(!isPaused)
                .apply {
                    if (isPaused) {
                        setShortCriticalText(shortText)
                    }
                }
                .addAction(Notification.Action.Builder(null, toggleLabel, pauseResumeIntent).build())
                .addAction(Notification.Action.Builder(null, "结束", stopIntent).build())
                .addExtras(extras)
                .setContentIntent(contentIntent)
                .setDeleteIntent(deleteIntent)
                .build()
        } else {
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_focus_ring)
                .setContentTitle(title)
                .setContentText(contentLabel)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(!isPaused)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setUsesChronometer(!isPaused)
                .setWhen(startWhenMs)
                .setShowWhen(!isPaused)
                .addAction(0, toggleLabel, pauseResumeIntent)
                .addAction(0, "结束", stopIntent)
                .setContentIntent(contentIntent)
                .setDeleteIntent(deleteIntent)
                .build()
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    fun cancel(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }

    @androidx.annotation.RequiresApi(36)
    private fun buildApi36ProgressNotification(
        context: Context,
        title: String,
        contentText: String,
        progress: Int,
        targetWhenMs: Long,
        isCountdown: Boolean,
        isBreak: Boolean,
        isPaused: Boolean,
        toggleLabel: String,
        shortText: String,
        contentIntent: PendingIntent,
        deleteIntent: PendingIntent,
        pauseResumeIntent: PendingIntent,
        stopIntent: PendingIntent
    ): Notification {
        val segmentColor = if (isBreak) Color.parseColor("#10B981") else Color.parseColor("#3B82F6")
        val style = Notification.ProgressStyle()
            .setStyledByProgress(true)
            .setProgressSegments(
                listOf(Notification.ProgressStyle.Segment(1000).setColor(segmentColor))
            )
            .setProgress(progress)

        val extras = Bundle().apply {
            putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true)
        }

        // Omit static setShortCriticalText while running so the OS status-bar chip displays
        // the live ticking Chronometer countdown from setWhen + setChronometerCountDown.
        return Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_focus_ring)
            .setLargeIcon(android.graphics.drawable.Icon.createWithBitmap(getAccentRingBitmap(isBreak)))
            .setContentTitle(title)
            .setContentText(contentText)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setStyle(style)
            .setOngoing(!isPaused)
            .setOnlyAlertOnce(true)
            .setUsesChronometer(!isPaused)
            .setChronometerCountDown(isCountdown)
            .setWhen(targetWhenMs)
            .setShowWhen(!isPaused)
            .apply {
                if (isPaused) {
                    setShortCriticalText(shortText)
                }
            }
            .addAction(Notification.Action.Builder(null, toggleLabel, pauseResumeIntent).build())
            .addAction(Notification.Action.Builder(null, "结束", stopIntent).build())
            .addExtras(extras)
            .setContentIntent(contentIntent)
            .setDeleteIntent(deleteIntent)
            .build()
    }

    @Volatile
    private var cachedFocusRingBitmap: android.graphics.Bitmap? = null
    @Volatile
    private var cachedBreakRingBitmap: android.graphics.Bitmap? = null

    private fun getAccentRingBitmap(isBreak: Boolean): android.graphics.Bitmap {
        val existing = if (isBreak) cachedBreakRingBitmap else cachedFocusRingBitmap
        if (existing != null && !existing.isRecycled) return existing

        val size = 96
        val bmp = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        val stroke = 11f
        val inset = stroke / 2f + 10f
        val rect = android.graphics.RectF(inset, inset, size - inset, size - inset)
        val accentHex = if (isBreak) "#10B981" else "#3B82F6"
        val accentColor = Color.parseColor(accentHex)

        // Subtle crisp white base ring
        val basePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = stroke
            color = Color.WHITE
            alpha = 225
        }
        canvas.drawOval(rect, basePaint)

        // Colored accent arc sweeping top-right for unmistakable visual identity
        val arcPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = android.graphics.Paint.Cap.ROUND
            color = accentColor
        }
        canvas.drawArc(rect, -90f, 115f, false, arcPaint)

        // Crisp accent dot at 12 o'clock
        val dotPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            style = android.graphics.Paint.Style.FILL
            color = accentColor
        }
        canvas.drawCircle(size / 2f, inset, stroke * 0.56f, dotPaint)

        if (isBreak) {
            cachedBreakRingBitmap = bmp
        } else {
            cachedFocusRingBitmap = bmp
        }
        return bmp
    }

    private fun buildLaunchIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_FOCUS_TIMER, true)
        }
        return PendingIntent.getActivity(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildBroadcastIntent(
        context: Context,
        action: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, FocusLiveUpdateDismissReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
