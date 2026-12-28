package com.koining.cardpocket.security

import com.koining.cardpocket.data.BillingCycle
import com.koining.cardpocket.data.PrepaidCardItem
import com.koining.cardpocket.data.PrepaidCardMode
import com.koining.cardpocket.data.SubscriptionItem
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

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
}
