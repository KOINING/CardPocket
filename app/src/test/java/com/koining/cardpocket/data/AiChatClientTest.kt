package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AiChatClientTest {

    @Test
    fun buildChatUrl_supportsOpenAiAndAnthropic() {
        assertEquals(
            "https://api.openai.com/v1/chat/completions",
            AiChatClient.buildChatUrl("https://api.openai.com/v1")
        )
        assertEquals(
            "https://api.deepseek.com/v1/chat/completions",
            AiChatClient.buildChatUrl("https://api.deepseek.com/v1/")
        )
        assertEquals(
            "https://api.anthropic.com/v1/messages",
            AiChatClient.buildChatUrl("https://api.anthropic.com/v1")
        )
    }

    @Test
    fun parseFortuneJson_stripsMarkdownFenceAndCornerBrackets() {
        val raw = """
            ```json
            {
              "level": "上签",
              "title": "顺势而为",
              "quote": "「把步子放慢一点，风会替你辨别方向。」",
              "goodFor": "散步、整理桌面",
              "avoid": "熬夜刷手机"
            }
            ```
        """.trimIndent()
        val parsed = AiChatClient.parseFortuneJson(raw)
        assertNotNull(parsed)
        assertEquals("上签", parsed?.level)
        assertEquals("顺势而为", parsed?.title)
        assertEquals("把步子放慢一点，风会替你辨别方向。", parsed?.quote)
        assertEquals("散步、整理桌面", parsed?.goodFor)
        assertEquals("熬夜刷手机", parsed?.avoid)
    }

    @Test
    fun parseFortuneJson_returnsNullOnInvalidPayload() {
        assertNull(AiChatClient.parseFortuneJson("not json at all"))
        assertNull(AiChatClient.parseFortuneJson("""{"level":"上签"}"""))
    }
}
