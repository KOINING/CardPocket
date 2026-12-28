package com.koining.cardpocket.security

import com.koining.cardpocket.data.BillingCycle
import com.koining.cardpocket.data.LedgerEntry
import com.koining.cardpocket.data.LedgerType
import com.koining.cardpocket.data.PrepaidCardItem
import com.koining.cardpocket.data.PrepaidCardMode
import com.koining.cardpocket.data.SubscriptionItem
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

object ToolsCalculator {
    fun monthlyTotal(subscriptions: List<SubscriptionItem>): Double =
        subscriptions.sumOf { sub ->
            when (sub.cycle) {
                BillingCycle.MONTHLY -> sub.amount
                BillingCycle.QUARTERLY -> sub.amount / 3.0
                BillingCycle.YEARLY -> sub.amount / 12.0
            }
        }

    fun yearlyTotal(subscriptions: List<SubscriptionItem>): Double =
        subscriptions.sumOf { sub ->
            when (sub.cycle) {
                BillingCycle.MONTHLY -> sub.amount * 12.0
                BillingCycle.QUARTERLY -> sub.amount * 4.0
                BillingCycle.YEARLY -> sub.amount
            }
        }

    fun daysUntilDate(dateStr: String, today: LocalDate = LocalDate.now()): Long? {
        val date = parseLocalDate(dateStr) ?: return null
        return ChronoUnit.DAYS.between(today, date)
    }

    fun advanceBillingDate(dateStr: String, cycle: BillingCycle, today: LocalDate = LocalDate.now()): String {
        val base = parseLocalDate(dateStr) ?: today
        return base.plusMonths(cycle.months).toString()
    }

    fun parseLocalDate(raw: String): LocalDate? {
        val trimmed = raw.trim().replace('/', '-').replace('.', '-')
        if (trimmed.isEmpty()) return null
        return runCatching { LocalDate.parse(trimmed) }.getOrNull()
    }

    fun totalPrepaidBalance(cards: List<PrepaidCardItem>): Double =
        cards.filter { it.mode == PrepaidCardMode.BALANCE }.sumOf { it.balance.coerceAtLeast(0.0) }

    fun totalPrepaidCounts(cards: List<PrepaidCardItem>): Int =
        cards.filter { it.mode == PrepaidCardMode.COUNT }.sumOf { it.balance.coerceAtLeast(0.0).toInt() }

    fun filterLedgerByMonth(entries: List<LedgerEntry>, yearMonth: YearMonth): List<LedgerEntry> =
        entries.filter { entry ->
            val d = parseLocalDate(entry.date) ?: return@filter false
            d.year == yearMonth.year && d.month == yearMonth.month
        }.sortedWith(
            compareByDescending<LedgerEntry> { it.date }
                .thenByDescending { it.createdAt }
        )

    fun ledgerExpenseTotal(entries: List<LedgerEntry>): Double =
        entries.filter { it.type == LedgerType.EXPENSE }.sumOf { it.amount.coerceAtLeast(0.0) }

    fun ledgerIncomeTotal(entries: List<LedgerEntry>): Double =
        entries.filter { it.type == LedgerType.INCOME }.sumOf { it.amount.coerceAtLeast(0.0) }

    fun ledgerExpenseByCategory(entries: List<LedgerEntry>): List<Pair<String, Double>> =
        entries.filter { it.type == LedgerType.EXPENSE }
            .groupBy { it.category.ifBlank { "其他" } }
            .mapValues { (_, list) -> list.sumOf { it.amount.coerceAtLeast(0.0) } }
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

    fun formatMoney(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            amount.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", amount)
        }
    }
}
