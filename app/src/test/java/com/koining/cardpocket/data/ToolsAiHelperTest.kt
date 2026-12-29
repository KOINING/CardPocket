package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolsAiHelperTest {

    @Test
    fun parseLedgerDraftJson_parsesExpenseFromMarkdownFence() {
        val raw = """
            ```json
            {"type":"EXPENSE","amount":28.5,"category":"餐饮","date":"2026-12-28","note":"午饭牛肉面 微信"}
            ```
        """.trimIndent()
        val draft = ToolsAiHelper.parseLedgerDraftJson(raw, defaultDate = "2026-12-20")
        assertNotNull(draft)
        assertEquals(LedgerType.EXPENSE, draft!!.type)
        assertEquals(28.5, draft.amount, 0.001)
        assertEquals("餐饮", draft.category)
        assertEquals("2026-12-28", draft.date)
        assertEquals("午饭牛肉面 微信", draft.note)
    }

    @Test
    fun parseLedgerDraftJson_parsesIncomeAndFallsBackInvalidDateAndCategory() {
        val raw = """{"type":"INCOME","amount":"1500元","category":"奖金","date":"not-a-date","note":"年终小奖"}"""
        val draft = ToolsAiHelper.parseLedgerDraftJson(raw, defaultDate = "2026-12-28")
        assertNotNull(draft)
        assertEquals(LedgerType.INCOME, draft!!.type)
        assertEquals(1500.0, draft.amount, 0.001)
        assertEquals("其他", draft.category)
        assertEquals("2026-12-28", draft.date)
    }

    @Test
    fun parseLedgerDraftJson_returnsNullForZeroOrMissingAmount() {
        assertNull(ToolsAiHelper.parseLedgerDraftJson("""{"type":"EXPENSE","amount":0,"category":"餐饮"}"""))
        assertNull(ToolsAiHelper.parseLedgerDraftJson("""{"type":"EXPENSE","note":"没有金额"}"""))
    }

    @Test
    fun sanitizeZenQuote_stripsBracketsAndQuotesAndTruncates() {
        val raw = "「心静则风平，慢下来也是一种前进。」\n补充说明"
        assertEquals("心静则风平，慢下来也是一种前进。", ToolsAiHelper.sanitizeZenQuote(raw))
        assertTrue(ToolsAiHelper.pickLocalZenQuote(3).isNotBlank())
    }
}
