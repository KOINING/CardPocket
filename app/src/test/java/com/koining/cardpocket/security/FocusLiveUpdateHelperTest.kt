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
}
