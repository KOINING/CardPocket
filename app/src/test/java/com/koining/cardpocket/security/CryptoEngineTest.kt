package com.koining.cardpocket.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import javax.crypto.AEADBadTagException

class CryptoEngineTest {

    @Test
    fun encryptAndDecryptRoundTripSucceeds() {
        val plaintext = "招商银行 6214830188886621 / 密码: P@ssw0rd!2026"
        val password = "MasterVault#Password123".toCharArray()

        val payload = CryptoEngine.encryptWithPassword(plaintext, password)
        val decrypted = CryptoEngine.decryptWithPassword(payload, password)

        assertEquals(plaintext, decrypted)
        assertNotEquals(plaintext, payload.cipherTextBase64)
    }

    @Test
    fun decryptWithWrongPasswordThrowsAEADBadTagException() {
        val payload = CryptoEngine.encryptWithPassword(
            "secret-data",
            "CorrectPassword!".toCharArray()
        )
        try {
            CryptoEngine.decryptWithPassword(payload, "WrongPassword!".toCharArray())
            fail("Expected AEADBadTagException when decrypting with wrong password")
        } catch (_: AEADBadTagException) {
            // Expected
        }
    }

    @Test
    fun tamperedCipherTextFailsAuthentication() {
        val password = "TamperTestPassword!".toCharArray()
        val payload = CryptoEngine.encryptWithPassword("sensitive-card-info", password)
        val corrupted = payload.copy(
            cipherTextBase64 = payload.cipherTextBase64.reversed()
        )
        try {
            CryptoEngine.decryptWithPassword(corrupted, password)
            fail("Expected decryption to fail for tampered ciphertext")
        } catch (_: Exception) {
            // Expected
        }
    }

    @Test
    fun samePlaintextProducesDistinctCiphertextsDueToRandomSaltAndIv() {
        val password = "SamePassword123!".toCharArray()
        val p1 = CryptoEngine.encryptWithPassword("identical", password)
        val p2 = CryptoEngine.encryptWithPassword("identical", password)

        assertNotEquals(p1.saltBase64, p2.saltBase64)
        assertNotEquals(p1.ivBase64, p2.ivBase64)
        assertNotEquals(p1.cipherTextBase64, p2.cipherTextBase64)
    }

    @Test
    fun passwordGeneratorHonorsLengthAndCharacterSets() {
        val pwd = PasswordUtils.generatePassword(
            PasswordGeneratorConfig(
                length = 20,
                includeUppercase = true,
                includeLowercase = true,
                includeDigits = true,
                includeSymbols = true,
                excludeAmbiguous = true
            )
        )
        assertEquals(20, pwd.length)
        assertTrue(pwd.any { it.isUpperCase() })
        assertTrue(pwd.any { it.isLowerCase() })
        assertTrue(pwd.any { it.isDigit() })
        assertTrue(pwd.any { !it.isLetterOrDigit() })
        assertTrue(pwd.none { it in "0O1lI" })
        assertEquals(PasswordStrength.STRONG, PasswordUtils.evaluateStrength(pwd))
    }

    @Test
    fun cardNumberFormattingAndMaskingWorkAsExpected() {
        assertEquals("6214 8301 8888 6621", PasswordUtils.formatCardNumber("6214830188886621"))
        assertEquals("6214 •••• •••• 6621", PasswordUtils.maskCardNumber("6214-8301-8888-6621"))
        assertEquals("•••• 1234", PasswordUtils.maskCardNumber("1234"))
    }
}
