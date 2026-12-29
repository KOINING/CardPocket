package com.koining.cardpocket.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FocusStatsCalculatorTest {

    @Test
    fun parseMinutesMap_filtersInvalidKeysAndNonPositiveValues() {
        val raw = mapOf(
            "focus_minutes_2026-12-28" to 25,
            "focus_minutes_2026-12-29" to 50L,
            "focus_minutes_2026-12-27" to 0,
            "focus_minutes_bad-date" to 10,
            "focus_style" to "FLIP"
        )
        val parsed = FocusStatsCalculator.parseMinutesMap(raw)
        assertEquals(2, parsed.size)
        assertEquals(25, parsed[LocalDate.of(2026, 12, 28)])
        assertEquals(50, parsed[LocalDate.of(2026, 12, 29)])
    }

    @Test
    fun summarize_computesStreakMonthTotalAndLast7Days() {
        val today = LocalDate.of(2026, 12, 29)
        val map = mapOf(
            LocalDate.of(2026, 12, 29) to 30,
            LocalDate.of(2026, 12, 28) to 45,
            LocalDate.of(2026, 12, 27) to 25,
            LocalDate.of(2026, 12, 25) to 60, // gap on 26th breaks streak at 3
            LocalDate.of(2026, 11, 30) to 90  // previous month excluded from month total
        )
        val summary = FocusStatsCalculator.summarize(
            minutesByDate = map,
            today = today,
            displayMonth = YearMonth.of(2026, 12)
        )
        assertEquals(30, summary.todayMinutes)
        assertEquals(3, summary.streakDays)
        assertEquals(160, summary.monthTotalMinutes)
        assertEquals(7, summary.last7Days.size)
        assertEquals(today.minusDays(6), summary.last7Days.first().date)
        assertEquals(today, summary.last7Days.last().date)
        assertEquals(30, summary.last7Days.last().minutes)
    }

    @Test
    fun heatLevel_bucketsCorrectly() {
        assertEquals(0, FocusStatsCalculator.heatLevel(0))
        assertEquals(1, FocusStatsCalculator.heatLevel(15))
        assertEquals(2, FocusStatsCalculator.heatLevel(25))
        assertEquals(3, FocusStatsCalculator.heatLevel(60))
        assertEquals(4, FocusStatsCalculator.heatLevel(120))
    }
}
