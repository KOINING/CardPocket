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

    @Test
    fun friendlyHttpError_translatesCommonStatusCodes() {
        assertEquals(
            "API Key 无效或无权限（HTTP 401），请检查 AI 设置",
            AiChatClient.friendlyHttpError(401)
        )
        assertEquals(
            "请求过于频繁或额度不足（HTTP 429），请稍后再试",
            AiChatClient.friendlyHttpError(429)
        )
        assertEquals(
            "连接超时，请检查网络或代理设置后重试",
            AiChatClient.friendlyExceptionMessage(java.net.SocketTimeoutException("timeout"))
        )
    }

    @Test
    fun parseFortuneJson_handlesThinkBlocksAndArrayFields() {
        val raw = """
            <think>
            思考一下今天的签文 {注意不是最终结果}
            </think>
            {
              "level": "顺心签",
              "title": "清风徐来",
              "quote": "“把节奏放稳，好消息会在路上。”",
              "good_for": ["散步", "早睡"],
              "avoid": ["熬夜"]
            }
        """.trimIndent()
        val parsed = AiChatClient.parseFortuneJson(raw)
        assertNotNull(parsed)
        assertEquals("顺心签", parsed?.level)
        assertEquals("清风徐来", parsed?.title)
        assertEquals("把节奏放稳，好消息会在路上。", parsed?.quote)
        assertEquals("散步、早睡", parsed?.goodFor)
        assertEquals("熬夜", parsed?.avoid)
    }
}
