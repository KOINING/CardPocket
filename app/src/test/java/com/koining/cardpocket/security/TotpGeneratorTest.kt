package com.koining.cardpocket.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TotpGeneratorTest {

    // RFC 6238 Appendix B test secret for SHA1: ASCII "12345678901234567890"
    // Base32 encoded: GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ
    private val rfcSecret = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ"

    @Test
    fun matchesRfc6238TestVectorAt59Seconds() {
        // RFC 6238 8-digit value at t=59s is 94287082 -> 6-digit value is 287082
        val result = TotpGenerator.generateCode(
            secretInput = rfcSecret,
            nowMillis = 59_000L,
            periodSeconds = 30,
            digits = 6
        ).getOrThrow()

        assertEquals("287082", result.code)
        assertEquals("287 082", result.formattedCode)
        assertEquals(1, result.remainingSeconds)
    }

    @Test
    fun parsesOtpAuthUriAndIgnoresSpaces() {
        val uri = "otpauth://totp/GitHub:koining?secret=JBSW Y3DP EHPK 3PXP&issuer=GitHub"
        val extracted = TotpGenerator.extractSecret(uri)
        assertEquals("JBSW Y3DP EHPK 3PXP", extracted)
        assertTrue(TotpGenerator.isValidSecret(uri))

        val codeFromUri = TotpGenerator.generateCode(uri, nowMillis = 1_700_000_000_000L).getOrThrow()
        val codeFromRaw = TotpGenerator.generateCode("JBSWY3DPEHPK3PXP", nowMillis = 1_700_000_000_000L).getOrThrow()
        assertEquals(codeFromRaw.code, codeFromUri.code)
    }

    @Test
    fun invalidBase32SecretFailsGracefully() {
        assertFalse(TotpGenerator.isValidSecret("INVALID!@#0189"))
        assertTrue(TotpGenerator.generateCode("INVALID!@#0189").isFailure)
    }
}
