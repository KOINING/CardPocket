package com.koining.cardpocket.security

import com.koining.cardpocket.data.AccountData
import com.koining.cardpocket.data.BankCardData
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.VaultItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SecurityAndReminderAnalyzersTest {

    @Test
    fun securityAuditDetectsWeakReusedPasswordsAndWeakPinAndIgnoresTrash() {
        val items = listOf(
            VaultItem(
                type = ItemType.ACCOUNT,
                title = "账号A",
                account = AccountData(password = "123456", totpSecret = "")
            ),
            VaultItem(
                type = ItemType.ACCOUNT,
                title = "账号B",
                account = AccountData(password = "123456", totpSecret = "JBSWY3DPEHPK3PXP")
            ),
            VaultItem(
                type = ItemType.BANK_CARD,
                title = "工资卡",
                bankCard = BankCardData(pin = "123456")
            ),
            VaultItem(
                type = ItemType.ACCOUNT,
                title = "已删除账号",
                account = AccountData(password = "111"),
                deletedAt = System.currentTimeMillis()
            )
        )

        val report = SecurityAuditAnalyzer.analyze(items)
        assertEquals(2, report.totalAccounts)
        assertEquals(2, report.weakPasswordCount)
        assertEquals(2, report.reusedPasswordCount)
        assertEquals(1, report.weakPinCount)
        assertEquals(1, report.missing2FaCount)
        assertTrue(report.score < 60)
    }

    @Test
    fun cardReminderDetectsUpcomingRepaymentAndExpiringCards() {
        val today = LocalDate.of(2026, 12, 27)
        val items = listOf(
            VaultItem(
                type = ItemType.BANK_CARD,
                title = "白金信用卡",
                bankCard = BankCardData(
                    repaymentDay = "02日", // 6 days after Dec 27 -> Jan 2
                    expiryDate = "02/27"   // ~63 days away -> expiring soon
                )
            ),
            VaultItem(
                type = ItemType.BANK_CARD,
                title = "已过期卡",
                bankCard = BankCardData(
                    expiryDate = "10/26"   // already expired
                )
            )
        )

        val reminders = CardReminderAnalyzer.analyze(items, today)
        assertEquals(3, reminders.size)
        assertTrue(reminders.any { it.kind == ReminderKind.REPAYMENT_DUE && it.daysRemaining == 6L })
        assertTrue(reminders.any { it.kind == ReminderKind.CARD_EXPIRING_SOON })
        assertTrue(reminders.any { it.kind == ReminderKind.CARD_EXPIRED && it.isUrgent })
    }
}
