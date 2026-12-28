package com.koining.cardpocket.security

import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.VaultItem
import com.koining.cardpocket.data.VaultSettings
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

enum class ReminderKind {
    REPAYMENT_DUE,
    CARD_EXPIRED,
    CARD_EXPIRING_SOON,
    BACKUP_RECOMMENDED
}

data class CardReminder(
    val itemId: String,
    val cardTitle: String,
    val kind: ReminderKind,
    val daysRemaining: Long,
    val message: String,
    val isUrgent: Boolean
) {
    val reminderKey: String get() = "${itemId}_${kind.name}"
}

object CardReminderAnalyzer {
    const val BACKUP_REMINDER_TARGET_ID = "__backup_settings__"
    const val BACKUP_INTERVAL_DAYS = 30L
    const val BACKUP_CHANGES_THRESHOLD = 5
    private const val REPAYMENT_LOOKAHEAD_DAYS = 10L
    private const val EXPIRY_LOOKAHEAD_DAYS = 90L

    fun analyzeBackupReminder(
        activeItemCount: Int,
        settings: VaultSettings,
        nowMillis: Long = System.currentTimeMillis()
    ): CardReminder? {
        if (activeItemCount <= 0) return null
        val thirtyDaysMs = BACKUP_INTERVAL_DAYS * 24L * 60L * 60L * 1000L
        return when {
            settings.changesSinceLastBackup >= BACKUP_CHANGES_THRESHOLD -> {
                CardReminder(
                    itemId = BACKUP_REMINDER_TARGET_ID,
                    cardTitle = "定期备份提醒",
                    kind = ReminderKind.BACKUP_RECOMMENDED,
                    daysRemaining = 0L,
                    message = "已新增/修改 ${settings.changesSinceLastBackup} 项卡片，建议导出加密备份",
                    isUrgent = false
                )
            }
            settings.lastBackupAt > 0L && (nowMillis - settings.lastBackupAt) >= thirtyDaysMs -> {
                val days = ((nowMillis - settings.lastBackupAt) / (24L * 60L * 60L * 1000L)).coerceAtLeast(30L)
                CardReminder(
                    itemId = BACKUP_REMINDER_TARGET_ID,
                    cardTitle = "定期备份提醒",
                    kind = ReminderKind.BACKUP_RECOMMENDED,
                    daysRemaining = 0L,
                    message = "已超过 $days 天未导出加密备份，点击前往备份",
                    isUrgent = false
                )
            }
            settings.lastBackupAt == 0L && activeItemCount >= 3 -> {
                CardReminder(
                    itemId = BACKUP_REMINDER_TARGET_ID,
                    cardTitle = "定期备份提醒",
                    kind = ReminderKind.BACKUP_RECOMMENDED,
                    daysRemaining = 0L,
                    message = "尚未导出过加密备份，建议导出 .cpbak 防丢失",
                    isUrgent = false
                )
            }
            else -> null
        }
    }

    fun analyze(
        items: List<VaultItem>,
        today: LocalDate = LocalDate.now()
    ): List<CardReminder> {
        val reminders = mutableListOf<CardReminder>()
        val bankItems = items.filter { !it.isTrashed && it.type == ItemType.BANK_CARD && it.bankCard != null }

        for (item in bankItems) {
            val bank = item.bankCard ?: continue

            // 1. Credit card repayment day reminder
            val repayDay = parseDayOfMonth(bank.repaymentDay)
            if (repayDay != null) {
                val nextDate = nextOccurrenceOfDay(today, repayDay)
                val daysUntil = ChronoUnit.DAYS.between(today, nextDate)
                if (daysUntil in 0..REPAYMENT_LOOKAHEAD_DAYS) {
                    val msg = when (daysUntil) {
                        0L -> "今天是还款日（${repayDay}日），请及时确认账单"
                        else -> "距本月/下月还款日（${nextDate.monthValue}月${nextDate.dayOfMonth}日）还有 $daysUntil 天"
                    }
                    reminders += CardReminder(
                        itemId = item.id,
                        cardTitle = item.title,
                        kind = ReminderKind.REPAYMENT_DUE,
                        daysRemaining = daysUntil,
                        message = msg,
                        isUrgent = daysUntil <= 3
                    )
                }
            }

            // 2. Card expiration date reminder (MM/YY or MM/YYYY)
            val expiryMonth = parseExpiryYearMonth(bank.expiryDate)
            if (expiryMonth != null) {
                val expiryEndDate = expiryMonth.atEndOfMonth()
                val daysUntilExpiry = ChronoUnit.DAYS.between(today, expiryEndDate)
                when {
                    daysUntilExpiry < 0 -> {
                        reminders += CardReminder(
                            itemId = item.id,
                            cardTitle = item.title,
                            kind = ReminderKind.CARD_EXPIRED,
                            daysRemaining = daysUntilExpiry,
                            message = "卡片已于 ${bank.expiryDate} 过期，请及时换卡并更新信息",
                            isUrgent = true
                        )
                    }
                    daysUntilExpiry <= EXPIRY_LOOKAHEAD_DAYS -> {
                        reminders += CardReminder(
                            itemId = item.id,
                            cardTitle = item.title,
                            kind = ReminderKind.CARD_EXPIRING_SOON,
                            daysRemaining = daysUntilExpiry,
                            message = "卡片将于 ${bank.expiryDate} 到期（剩余约 $daysUntilExpiry 天）",
                            isUrgent = daysUntilExpiry <= 30
                        )
                    }
                }
            }
        }

        return reminders.sortedWith(
            compareByDescending<CardReminder> { it.isUrgent }
                .thenBy { it.daysRemaining }
        )
    }

    internal fun parseDayOfMonth(raw: String): Int? {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        val day = digits.toIntOrNull() ?: return null
        return if (day in 1..31) day else null
    }

    internal fun nextOccurrenceOfDay(today: LocalDate, dayOfMonth: Int): LocalDate {
        val thisMonthLen = today.lengthOfMonth()
        val candidateThisMonth = today.withDayOfMonth(dayOfMonth.coerceAtMost(thisMonthLen))
        return if (!candidateThisMonth.isBefore(today)) {
            candidateThisMonth
        } else {
            val nextMonth = today.plusMonths(1)
            nextMonth.withDayOfMonth(dayOfMonth.coerceAtMost(nextMonth.lengthOfMonth()))
        }
    }

    internal fun parseExpiryYearMonth(raw: String): YearMonth? {
        val trimmed = raw.trim()
        val parts = trimmed.split("/", "-", ".")
        if (parts.size != 2) return null
        val month = parts[0].trim().toIntOrNull() ?: return null
        val yearRaw = parts[1].trim().toIntOrNull() ?: return null
        if (month !in 1..12) return null
        val fullYear = when {
            yearRaw in 0..99 -> 2000 + yearRaw
            yearRaw in 2000..2150 -> yearRaw
            else -> return null
        }
        return YearMonth.of(fullYear, month)
    }
}
