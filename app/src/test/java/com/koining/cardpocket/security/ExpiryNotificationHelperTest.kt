package com.koining.cardpocket.security

import com.koining.cardpocket.data.CustomCardData
import com.koining.cardpocket.data.CustomField
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.PrepaidCardItem
import com.koining.cardpocket.data.SubscriptionItem
import com.koining.cardpocket.data.VaultItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExpiryNotificationHelperTest {

    @Test
    fun findUpcomingExpiryAlerts_detectsSubPrepaidAndCustomCardWithin7Days() {
        val today = LocalDate.of(2026, 12, 29)
        val subs = listOf(
            SubscriptionItem(name = "iCloud", amount = 21.0, nextBillingDate = "2027-01-01"),
            SubscriptionItem(name = "TooFar", amount = 10.0, nextBillingDate = "2027-02-01")
        )
        val prepaid = listOf(
            PrepaidCardItem(name = "咖啡卡", balance = 80.0, expiryDate = "2026-12-30")
        )
        val items = listOf(
            VaultItem(
                title = "护照",
                type = ItemType.CUSTOM_CARD,
                customCard = CustomCardData(
                    fields = listOf(CustomField(label = "有效期", value = "2026-12-29"))
                )
            )
        )

        val alerts = ExpiryNotificationHelper.findUpcomingExpiryAlerts(subs, prepaid, items, today = today)
        assertEquals(3, alerts.size)
        assertEquals("护照", alerts[0].title)
        assertEquals(0L, alerts[0].daysRemaining)
        assertEquals("咖啡卡", alerts[1].title)
        assertEquals(1L, alerts[1].daysRemaining)
        assertEquals("iCloud", alerts[2].title)
        assertEquals(3L, alerts[2].daysRemaining)
        assertTrue(alerts.all { it.message.isNotBlank() })
    }
}
