package com.koining.cardpocket.security

import com.koining.cardpocket.data.CardColorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OcrCardParserTest {

    @Test
    fun parseBankCard_extractsExpiryCvvHolderAndFallbackMetadata() {
        val raw = """
            招商银行
            CREDIT CARD
            4563 5100 9912 4408
            VALID THRU 08/2029
            ZHANG SAN
            UNIONPAY
            CVV2: 386
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(rawText = raw, dominantTheme = CardColorTheme.OBSIDIAN)
        assertEquals("4563510099124408", result.cardNumber)
        assertEquals("08/29", result.expiryDate)
        assertEquals("386", result.cvv)
        assertEquals("ZHANG SAN", result.holderName)
        assertEquals(CardColorTheme.OBSIDIAN, result.suggestedTheme)
    }

    @Test
    fun parseBankCard_backSideExtractsStandaloneCvvIgnoringHotline() {
        val raw = """
            客户服务热线 95588
            400-820-5555
            AUTHORIZED SIGNATURE
            742
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(rawText = raw, isBackSide = true)
        assertEquals("742", result.cvv)
        assertEquals("", result.holderName)
    }

    @Test
    fun parseBankCard_textFallbackWhenNoCardNumber() {
        val raw = """
            中国建设银行
            储蓄卡
            MASTERCARD
            黑金卡
            EXP 11-27
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(rawText = raw)
        assertEquals("中国建设银行", result.bankName)
        assertEquals("储蓄卡", result.cardCategory)
        assertEquals("Mastercard", result.cardNetwork)
        assertEquals("11/27", result.expiryDate)
        assertEquals(CardColorTheme.OBSIDIAN, result.suggestedTheme)
    }

    @Test
    fun classifyThemeFromArgb_mapsCoreColorFamilies() {
        assertEquals(CardColorTheme.SAPPHIRE, OcrCardParser.classifyThemeFromArgb(0xFF1A5FD6.toInt()))
        assertEquals(CardColorTheme.CRIMSON, OcrCardParser.classifyThemeFromArgb(0xFFD62839.toInt()))
        assertEquals(CardColorTheme.EMERALD, OcrCardParser.classifyThemeFromArgb(0xFF1D9A6C.toInt()))
        assertEquals(CardColorTheme.AMBER_GOLD, OcrCardParser.classifyThemeFromArgb(0xFFE0A422.toInt()))
        assertEquals(CardColorTheme.AURORA_PURPLE, OcrCardParser.classifyThemeFromArgb(0xFF7B42C7.toInt()))
        assertEquals(CardColorTheme.OBSIDIAN, OcrCardParser.classifyThemeFromArgb(0xFF1A1D24.toInt()))
        assertNull(OcrCardParser.classifyThemeFromArgb(0xFFF6F6F6.toInt()))
    }

    @Test
    fun parseBankCard_handlesMultilineValidThruAndNoisySeparators() {
        val raw = """
            中国银行
            VALID THRU
            O8|29
            LI MING
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(rawText = raw)
        assertEquals("中国银行", result.bankName)
        assertEquals("08/29", result.expiryDate)
        assertEquals("LI MING", result.holderName)
    }

    @Test
    fun parseBankCard_repairsEmbossedDigitConfusionsAndPrefersLuhnBinMatch() {
        val raw = """
            招商银行
            62I4 83O1 88B8 6625
            1234 5678 9012 3457
            VALID THRU 09/29
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(rawText = raw)
        assertEquals("6214830188886625", result.cardNumber)
        assertEquals(true, result.isCardNumberLuhnValid)
        assertEquals("招商银行", result.bankName)
    }

    @Test
    fun parseBankCard_mergesAdjacentSplitCardNumberLines() {
        val raw = """
            6214 8301
            8888 6625
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(rawText = raw)
        assertEquals("6214830188886625", result.cardNumber)
        assertEquals(true, result.isCardNumberLuhnValid)
    }

    @Test
    fun parseBankCard_autoDetectsBackSideAndKeepsThemeNull() {
        val raw = """
            AUTHORIZED SIGNATURE
            客户服务热线 95555
            742
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(
            rawText = raw,
            dominantTheme = CardColorTheme.CRIMSON,
            isBackSide = null
        )
        assertEquals(true, result.isLikelyBackSide)
        assertEquals("742", result.cvv)
        assertNull(result.suggestedTheme)
    }

    @Test
    fun parseBankCard_extractsLabelLessCvvFromTailPlusThreeDigits() {
        val raw = """
            招商银行
            6214 8301 8888 6625
            09/29
            6625 386
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(rawText = raw)
        assertEquals("6214830188886625", result.cardNumber)
        assertEquals("09/29", result.expiryDate)
        assertEquals("386", result.cvv)
    }

    @Test
    fun parseBankCard_extractsLabelLessStandaloneThreeDigitLine() {
        val raw = """
            6214 8301 8888 6625
            VALID THRU 11/28
            519
        """.trimIndent()

        val result = OcrCardParser.parseBankCard(rawText = raw)
        assertEquals("6214830188886625", result.cardNumber)
        assertEquals("11/28", result.expiryDate)
        assertEquals("519", result.cvv)
    }
}
