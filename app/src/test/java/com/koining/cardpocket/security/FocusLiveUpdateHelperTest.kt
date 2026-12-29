package com.koining.cardpocket.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusLiveUpdateHelperTest {

    @Test
    fun formatShortDuration_underOneHour_usesMmSs() {
        assertEquals("00:00", FocusLiveUpdateHelper.formatShortDuration(0L))
        assertEquals("00:00", FocusLiveUpdateHelper.formatShortDuration(-5L))
        assertEquals("05:09", FocusLiveUpdateHelper.formatShortDuration(309L))
        assertEquals("25:00", FocusLiveUpdateHelper.formatShortDuration(1500L))
        assertEquals("59:59", FocusLiveUpdateHelper.formatShortDuration(3599L))
    }

    @Test
    fun formatShortDuration_oneHourOrMore_usesCompactXhYm() {
        assertEquals("1h00m", FocusLiveUpdateHelper.formatShortDuration(3600L))
        assertEquals("1h25m", FocusLiveUpdateHelper.formatShortDuration(5100L))
        assertEquals("2h05m", FocusLiveUpdateHelper.formatShortDuration(7500L))
    }

    @Test
    fun dismissFlag_togglesCorrectly() {
        FocusLiveUpdateHelper.resetDismissed()
        assertFalse(FocusLiveUpdateHelper.isDismissedForCurrentSession())

        FocusLiveUpdateHelper.onUserDismissed()
        assertTrue(FocusLiveUpdateHelper.isDismissedForCurrentSession())

        FocusLiveUpdateHelper.resetDismissed()
        assertFalse(FocusLiveUpdateHelper.isDismissedForCurrentSession())
    }

    @Test
    fun adaptiveRefreshIntervalMs_scalesWithTotalDuration() {
        assertEquals(1000L, FocusLiveUpdateHelper.adaptiveRefreshIntervalMs(60_000L))
        assertEquals(1000L, FocusLiveUpdateHelper.adaptiveRefreshIntervalMs(3L * 60_000L))
        assertEquals(2000L, FocusLiveUpdateHelper.adaptiveRefreshIntervalMs(5L * 60_000L))
        assertEquals(2000L, FocusLiveUpdateHelper.adaptiveRefreshIntervalMs(15L * 60_000L))
        assertEquals(3000L, FocusLiveUpdateHelper.adaptiveRefreshIntervalMs(25L * 60_000L))
    }
}
