package com.koining.cardpocket.security

import com.koining.cardpocket.data.CardColorTheme
import com.koining.cardpocket.data.VaultSettings
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AdvancedFeaturesTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun bankBinDatabase_recognizesMajorChineseBanksAndNetworks() {
        val cmb = BankBinDatabase.lookup("6214 8301 2345 6789")
        assertNotNull(cmb)
        assertEquals("招商银行", cmb!!.bankName)
        assertEquals("银联", cmb.cardNetwork)
        assertEquals("储蓄卡", cmb.cardCategory)
        assertEquals(CardColorTheme.CRIMSON, cmb.suggestedTheme)

        val ccb = BankBinDatabase.lookup("6217001234567890123")
        assertNotNull(ccb)
        assertEquals("中国建设银行", ccb!!.bankName)
        assertEquals("银联", ccb.cardNetwork)
        assertEquals(CardColorTheme.SAPPHIRE, ccb.suggestedTheme)

        val visaFallback = BankBinDatabase.lookup("4111111111111111")
        assertNotNull(visaFallback)
        assertEquals("Visa", visaFallback!!.cardNetwork)
        assertEquals("信用卡", visaFallback.cardCategory)

        val mcFallback = BankBinDatabase.lookup("5500001111222233")
        assertNotNull(mcFallback)
        assertEquals("Mastercard", mcFallback!!.cardNetwork)

        assertNull(BankBinDatabase.lookup("12345"))
    }

    @Test
    fun ocrCardParser_extractsBankCardAndExpiry() {
        val raw = """
            CHINA MERCHANTS BANK
            6225 8812 3456 7897
            VALID THRU 08/29
            ZHANG SAN
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(raw)
        assertEquals("6225881234567897", result.cardNumber)
        assertEquals("08/29", result.expiryDate)
        assertNotNull(result.binInfo)
        assertEquals("招商银行", result.binInfo!!.bankName)
    }

    @Test
    fun ocrCardParser_extractsChinaIdCardAndValidatesChecksum() {
        // Valid 18-digit sample ID (11010519491231002X)
        assertTrue(OcrCardParser.isValidChinaIdChecksum("11010519491231002X"))
        assertFalse(OcrCardParser.isValidChinaIdChecksum("110105194912310021"))

        val raw = """
            姓名 张三
            性别 男 民族 汉
            公民身份号码 11010519491231002X
        """.trimIndent()
        val parsed = OcrCardParser.parseChinaIdCard(raw)
        assertEquals("11010519491231002X", parsed.idNumber)
        assertEquals("张三", parsed.holderName)
    }

    @Test
    fun encryptedAttachmentManager_roundTripReEncryptAndDelete() {
        val manager = EncryptedAttachmentManager(tempFolder.root)
        val salt1 = CryptoEngine.generateSalt()
        val key1 = CryptoEngine.deriveKey("MasterPass1!".toCharArray(), salt1, 10_000)
        val key2 = CryptoEngine.deriveKey("NewMaster2@".toCharArray(), CryptoEngine.generateSalt(), 10_000)

        val plainBytes = "sensitive-id-card-photo-bytes".toByteArray()
        val id = manager.saveEncryptedBytes(plainBytes, key1)

        // Decrypt with correct key
        val loaded = manager.loadDecryptedBytes(id, key1).getOrThrow()
        assertArrayEquals(plainBytes, loaded)

        // Decrypt with wrong key fails
        assertTrue(manager.loadDecryptedBytes(id, key2).isFailure)

        // Re-encrypt all to key2
        manager.reEncryptAll(key1, key2)
        assertTrue(manager.loadDecryptedBytes(id, key1).isFailure)
        val loadedAfterReEncrypt = manager.loadDecryptedBytes(id, key2).getOrThrow()
        assertArrayEquals(plainBytes, loadedAfterReEncrypt)

        // Delete removes file
        manager.deleteAttachment(id)
        assertTrue(manager.loadDecryptedBytes(id, key2).isFailure)
    }

    @Test
    fun lockoutGuard_escalatesEveryFiveFailuresAndResetsOnSuccess() {
        var settings = VaultSettings()
        val baseTime = 1_000_000L

        // 1..4 failures -> no cooldown
        repeat(4) {
            settings = LockoutGuard.recordFailedAttempt(settings, baseTime)
            assertEquals(0L, LockoutGuard.remainingCooldownSeconds(settings, baseTime))
        }

        // 5th failure -> 30s cooldown
        settings = LockoutGuard.recordFailedAttempt(settings, baseTime)
        assertEquals(5, settings.failedUnlockAttempts)
        assertEquals(30L, LockoutGuard.remainingCooldownSeconds(settings, baseTime))

        // 10th failure -> 60s cooldown
        repeat(5) {
            settings = LockoutGuard.recordFailedAttempt(settings, baseTime)
        }
        assertEquals(10, settings.failedUnlockAttempts)
        assertEquals(60L, LockoutGuard.remainingCooldownSeconds(settings, baseTime))

        // 15th failure -> 300s cooldown
        repeat(5) {
            settings = LockoutGuard.recordFailedAttempt(settings, baseTime)
        }
        assertEquals(15, settings.failedUnlockAttempts)
        assertEquals(300L, LockoutGuard.remainingCooldownSeconds(settings, baseTime))

        // Reset on success
        val reset = LockoutGuard.resetOnSuccess(settings)
        assertEquals(0, reset.failedUnlockAttempts)
        assertEquals(0L, reset.lockoutUntilMillis)
    }

    @Test
    fun backupReminder_triggersOnChangeCountOrThirtyDays() {
        val now = 1_700_000_000_000L
        val thirtyOneDaysAgo = now - 31L * 24L * 60L * 60L * 1000L

        // No items -> no reminder
        assertNull(
            CardReminderAnalyzer.analyzeBackupReminder(
                activeItemCount = 0,
                settings = VaultSettings(changesSinceLastBackup = 10),
                nowMillis = now
            )
        )

        // >= 5 changes -> reminder
        val byChanges = CardReminderAnalyzer.analyzeBackupReminder(
            activeItemCount = 3,
            settings = VaultSettings(changesSinceLastBackup = 5),
            nowMillis = now
        )
        assertNotNull(byChanges)
        assertEquals(ReminderKind.BACKUP_RECOMMENDED, byChanges!!.kind)

        // >= 30 days since last backup -> reminder
        val byTime = CardReminderAnalyzer.analyzeBackupReminder(
            activeItemCount = 3,
            settings = VaultSettings(lastBackupAt = thirtyOneDaysAgo, changesSinceLastBackup = 0),
            nowMillis = now
        )
        assertNotNull(byTime)
        assertEquals(ReminderKind.BACKUP_RECOMMENDED, byTime!!.kind)

        // Recent backup and < 5 changes -> no reminder
        assertNull(
            CardReminderAnalyzer.analyzeBackupReminder(
                activeItemCount = 3,
                settings = VaultSettings(lastBackupAt = now - 3_600_000L, changesSinceLastBackup = 2),
                nowMillis = now
            )
        )
    }

    @Test
    fun googleAccount_isAuditedForWeakPasswordAndMissing2Fa() {
        val items = listOf(
            com.koining.cardpocket.data.VaultItem(
                type = com.koining.cardpocket.data.ItemType.GOOGLE_ACCOUNT,
                title = "Google 备用号",
                googleAccount = com.koining.cardpocket.data.GoogleAccountData(
                    email = "test.alt@gmail.com",
                    password = "password123",
                    recoveryEmail = "recovery@outlook.com",
                    region = "日区",
                    purpose = "备用",
                    totpSecret = "",
                    backupCodes = "1234 5678"
                )
            )
        )
        val report = SecurityAuditAnalyzer.analyze(items)
        assertEquals(1, report.totalAccounts)
        assertEquals(1, report.weakPasswordCount)
        assertEquals(1, report.missing2FaCount)
    }
}
