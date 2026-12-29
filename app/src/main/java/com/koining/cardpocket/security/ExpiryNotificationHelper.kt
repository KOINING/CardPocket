package com.koining.cardpocket.security

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.koining.cardpocket.MainActivity
import com.koining.cardpocket.R
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.PrepaidCardItem
import com.koining.cardpocket.data.SubscriptionItem
import com.koining.cardpocket.data.VaultItem
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class ExpiryAlert(
    val id: String,
    val title: String,
    val daysRemaining: Long,
    val message: String
)

/**
 * Pure local expiry notification helper (zero backend, zero extra dependencies).
 * Only includes non-sensitive display names and days remaining — never card numbers, CVV,
 * passwords, or ID numbers.
 */
object ExpiryNotificationHelper {

    const val CHANNEL_ID = "cardpocket_expiry_reminders"
    private const val CHANNEL_NAME = "到期与续费提醒"
    private const val NOTIFICATION_ID = 20261
    private const val PREFS_NAME = "cardpocket_expiry_notify_prefs"
    private const val KEY_LAST_NOTIFY_DATE = "last_expiry_notify_date"

    fun findUpcomingExpiryAlerts(
        subscriptions: List<SubscriptionItem>,
        prepaidCards: List<PrepaidCardItem>,
        items: List<VaultItem>,
        today: LocalDate = LocalDate.now(),
        lookaheadDays: Long = 7L
    ): List<ExpiryAlert> {
        val alerts = mutableListOf<ExpiryAlert>()

        for (sub in subscriptions) {
            val date = parseIsoDate(sub.nextBillingDate) ?: continue
            val days = ChronoUnit.DAYS.between(today, date)
            if (days in 0..lookaheadDays) {
                val whenText = when (days) {
                    0L -> "今天续费"
                    1L -> "明天续费"
                    else -> "$days 天后续费"
                }
                alerts += ExpiryAlert(
                    id = "sub_${sub.id}",
                    title = sub.name.ifBlank { "订阅" },
                    daysRemaining = days,
                    message = "订阅「${sub.name.ifBlank { "未命名" }}」将于$whenText"
                )
            }
        }

        for (card in prepaidCards) {
            val date = parseIsoDate(card.expiryDate) ?: continue
            val days = ChronoUnit.DAYS.between(today, date)
            if (days in 0..lookaheadDays) {
                val whenText = when (days) {
                    0L -> "今天到期"
                    1L -> "明天到期"
                    else -> "$days 天后到期"
                }
                alerts += ExpiryAlert(
                    id = "prepaid_${card.id}",
                    title = card.name.ifBlank { "储值卡" },
                    daysRemaining = days,
                    message = "储值卡「${card.name.ifBlank { "未命名" }}」将于$whenText"
                )
            }
        }

        for (item in items) {
            if (item.isTrashed) continue
            val rawDate = when (item.type) {
                ItemType.CUSTOM_CARD -> item.customCard?.fields
                    ?.firstOrNull { it.label.contains("有效期") || it.label.contains("到期") }
                    ?.value.orEmpty()
                else -> ""
            }
            val date = parseIsoDate(rawDate) ?: continue
            val days = ChronoUnit.DAYS.between(today, date)
            if (days in 0..lookaheadDays) {
                val whenText = when (days) {
                    0L -> "今天到期"
                    1L -> "明天到期"
                    else -> "$days 天后到期"
                }
                alerts += ExpiryAlert(
                    id = "card_${item.id}",
                    title = item.title.ifBlank { "证件" },
                    daysRemaining = days,
                    message = "证件/卡片「${item.title.ifBlank { "未命名" }}」将于$whenText"
                )
            }
        }

        return alerts.sortedBy { it.daysRemaining }
    }

    private fun parseIsoDate(raw: String): LocalDate? {
        val clean = raw.trim()
        if (clean.length < 10) return null
        return runCatching { LocalDate.parse(clean.substring(0, 10)) }.getOrNull()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "仅在本地检查订阅续费、储值卡与证件临期情况并发送提醒"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun notifyIfNeeded(
        context: Context,
        alerts: List<ExpiryAlert>,
        today: LocalDate = LocalDate.now()
    ) {
        if (alerts.isEmpty()) return
        if (!hasNotificationPermission(context)) return

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val todayStr = today.toString()
        if (prefs.getString(KEY_LAST_NOTIFY_DATE, null) == todayStr) return

        ensureChannel(context)
        val first = alerts.first()
        val summaryTitle = if (alerts.size == 1) {
            "即将到期提醒"
        } else {
            "有 ${alerts.size} 项即将到期或续费"
        }
        val summaryBody = if (alerts.size == 1) {
            first.message
        } else {
            "${first.message}，点击查看全部"
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(summaryTitle)
            .setContentText(summaryBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summaryBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            prefs.edit().putString(KEY_LAST_NOTIFY_DATE, todayStr).apply()
        }
    }
}
