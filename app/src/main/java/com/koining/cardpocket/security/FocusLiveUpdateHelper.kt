package com.koining.cardpocket.security

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.koining.cardpocket.MainActivity
import com.koining.cardpocket.R

/**
 * Posts an ongoing progress-centric Live Update notification for FocusTimer sessions.
 * - On Android 16 / 17 (API 36+): uses standard Notification.ProgressStyle +
 *   promoted-ongoing request so supporting OS shells (including ColorOS / Pixel) can render
 *   it as a live status-bar capsule.
 * - On Android 15 and below: gracefully falls back to a standard ongoing chronometer notification.
 * Silent (zero sound, zero vibration spam).
 */
object FocusLiveUpdateHelper {

    const val CHANNEL_ID = "cardpocket_focus_live_updates"
    private const val CHANNEL_NAME = "专注时钟实时状态"
    private const val NOTIFICATION_ID = 20262
    private const val EXTRA_REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing"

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
        shortText: String
    ) {
        if (!ExpiryNotificationHelper.hasNotificationPermission(context)) return
        ensureChannel(context)

        val safeTotal = totalMs.coerceAtLeast(1L)
        val safeRem = remainingMs.coerceIn(0L, safeTotal)
        val elapsedProgress = (safeTotal - safeRem).coerceIn(0L, safeTotal)
        val targetWhenMs = System.currentTimeMillis() + safeRem
        val contentIntent = buildLaunchIntent(context)

        val notification: Notification = if (Build.VERSION.SDK_INT >= 36) {
            buildApi36ProgressNotification(
                context = context,
                title = title,
                contentText = "正在倒计时 · $shortText",
                progress = ((elapsedProgress * 100L) / safeTotal).toInt().coerceIn(0, 100),
                targetWhenMs = targetWhenMs,
                isCountdown = true,
                shortCriticalText = shortText,
                contentIntent = contentIntent
            )
        } else {
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText("正在倒计时 · $shortText")
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setWhen(targetWhenMs)
                .setShowWhen(true)
                .setProgress(100, ((elapsedProgress * 100L) / safeTotal).toInt().coerceIn(0, 100), false)
                .setContentIntent(contentIntent)
                .build()
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    fun showStopwatch(
        context: Context,
        elapsedMs: Long,
        shortText: String
    ) {
        if (!ExpiryNotificationHelper.hasNotificationPermission(context)) return
        ensureChannel(context)

        val startWhenMs = System.currentTimeMillis() - elapsedMs.coerceAtLeast(0L)
        val contentIntent = buildLaunchIntent(context)

        val notification: Notification = if (Build.VERSION.SDK_INT >= 36) {
            val extras = Bundle().apply {
                putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true)
            }
            Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("正向专注计时")
                .setContentText("已专注 · $shortText")
                .setCategory(Notification.CATEGORY_PROGRESS)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setUsesChronometer(true)
                .setWhen(startWhenMs)
                .setShowWhen(true)
                .setShortCriticalText(shortText)
                .addExtras(extras)
                .setContentIntent(contentIntent)
                .build()
        } else {
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("正向专注计时")
                .setContentText("已专注 · $shortText")
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setUsesChronometer(true)
                .setWhen(startWhenMs)
                .setShowWhen(true)
                .setContentIntent(contentIntent)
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
        shortCriticalText: String,
        contentIntent: PendingIntent
    ): Notification {
        val style = Notification.ProgressStyle()
            .setStyledByProgress(true)
            .setProgress(progress)

        val extras = Bundle().apply {
            putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true)
        }

        return Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(contentText)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setStyle(style)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(isCountdown)
            .setWhen(targetWhenMs)
            .setShowWhen(true)
            .setShortCriticalText(shortCriticalText)
            .addExtras(extras)
            .setContentIntent(contentIntent)
            .build()
    }

    private fun buildLaunchIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
