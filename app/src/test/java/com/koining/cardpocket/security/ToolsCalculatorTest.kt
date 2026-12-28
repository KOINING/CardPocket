package com.koining.cardpocket.security

import com.koining.cardpocket.data.BillingCycle
import com.koining.cardpocket.data.LedgerEntry
import com.koining.cardpocket.data.LedgerType
import com.koining.cardpocket.data.PrepaidCardItem
import com.koining.cardpocket.data.PrepaidCardMode
import com.koining.cardpocket.data.SubscriptionItem
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ToolsCalculatorTest {
    @Test
    fun calculatesMonthlyAndYearlyTotals() {
        val subs = listOf(
            SubscriptionItem(name = "Music", amount = 18.0, cycle = BillingCycle.MONTHLY),
            SubscriptionItem(name = "Cloud", amount = 60.0, cycle = BillingCycle.QUARTERLY),
            SubscriptionItem(name = "Video", amount = 240.0, cycle = BillingCycle.YEARLY)
        )
        assertEquals(58.0, ToolsCalculator.monthlyTotal(subs), 0.001)
        assertEquals(696.0, ToolsCalculator.yearlyTotal(subs), 0.001)
    }

    @Test
    fun advancesBillingDateByCycle() {
        assertEquals(
            "2027-01-15",
            ToolsCalculator.advanceBillingDate("2026-12-15", BillingCycle.MONTHLY)
        )
        assertEquals(
            "2027-03-15",
            ToolsCalculator.advanceBillingDate("2026-12-15", BillingCycle.QUARTERLY)
        )
        assertEquals(
            "2027-12-15",
            ToolsCalculator.advanceBillingDate("2026-12-15", BillingCycle.YEARLY)
        )
    }

    @Test
    fun calculatesDaysUntilAndPrepaidTotals() {
        val today = LocalDate.of(2026, 12, 28)
        assertEquals(3L, ToolsCalculator.daysUntilDate("2026-12-31", today))
        val cards = listOf(
            PrepaidCardItem(name = "Haircut", mode = PrepaidCardMode.BALANCE, balance = 320.5),
            PrepaidCardItem(name = "Coffee", mode = PrepaidCardMode.BALANCE, balance = 79.5),
            PrepaidCardItem(name = "Gym", mode = PrepaidCardMode.COUNT, balance = 12.0)
        )
        assertEquals(400.0, ToolsCalculator.totalPrepaidBalance(cards), 0.001)
        assertEquals(12, ToolsCalculator.totalPrepaidCounts(cards))
    }

    @Test
    fun calculatesLedgerMonthSummary() {
        val entries = listOf(
            LedgerEntry(type = LedgerType.EXPENSE, amount = 45.0, category = "餐饮", date = "2026-12-20"),
            LedgerEntry(type = LedgerType.EXPENSE, amount = 120.0, category = "购物", date = "2026-12-25"),
            LedgerEntry(type = LedgerType.EXPENSE, amount = 30.0, category = "餐饮", date = "2026-12-28"),
            LedgerEntry(type = LedgerType.INCOME, amount = 8000.0, category = "工资", date = "2026-12-15"),
            LedgerEntry(type = LedgerType.EXPENSE, amount = 999.0, category = "其他", date = "2026-11-30")
        )
        val dec = ToolsCalculator.filterLedgerByMonth(entries, YearMonth.of(2026, 12))
        assertEquals(4, dec.size)
        assertEquals(195.0, ToolsCalculator.ledgerExpenseTotal(dec), 0.001)
        assertEquals(8000.0, ToolsCalculator.ledgerIncomeTotal(dec), 0.001)
        val byCat = ToolsCalculator.ledgerExpenseByCategory(dec)
        assertEquals("购物", byCat[0].first)
        assertEquals(120.0, byCat[0].second, 0.001)
        assertEquals("餐饮", byCat[1].first)
        assertEquals(75.0, byCat[1].second, 0.001)
    }
}
