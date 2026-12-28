package com.koining.cardpocket.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TotpQrParserTest {
    @Test
    fun parsesStandardOtpAuthTotpUri() {
        val uri = "otpauth://totp/GitHub:koining%40example.com?secret=jbsw-y3dp%20ehpk-3pxp=&issuer=GitHub"
        val parsed = TotpQrParser.parse(uri)
        assertNotNull(parsed)
        assertEquals("JBSWY3DPEHPK3PXP", parsed?.secret)
        assertEquals("GitHub", parsed?.issuer)
        assertEquals("GitHub:koining@example.com", parsed?.accountLabel)
    }

    @Test
    fun parsesRawBase32Secret() {
        val parsed = TotpQrParser.parse("JBSW Y3DP EHPK 3PXP")
        assertNotNull(parsed)
        assertEquals("JBSWY3DPEHPK3PXP", parsed?.secret)
    }

    @Test
    fun rejectsUnrelatedText() {
        assertNull(TotpQrParser.parse("https://example.com"))
        assertNull(TotpQrParser.parse("otpauth://totp/Test?issuer=NoSecret"))
        assertNull(TotpQrParser.parse(""))
    }
}
