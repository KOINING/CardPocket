package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AiModelFetcherTest {

    @Test
    fun buildModelsUrl_handlesTrailingSlashAndExistingModelsPath() {
        assertEquals("https://api.openai.com/v1/models", AiModelFetcher.buildModelsUrl("https://api.openai.com/v1"))
        assertEquals("https://api.openai.com/v1/models", AiModelFetcher.buildModelsUrl("https://api.openai.com/v1/"))
        assertEquals("https://api.example.com/v1/models", AiModelFetcher.buildModelsUrl("https://api.example.com/v1/models"))
    }

    @Test
    fun parseModelIds_parsesOpenAiDataFormatAndSortsUnique() {
        val body = """
            {
              "object": "list",
              "data": [
                {"id": "gpt-4o-mini"},
                {"id": "deepseek-chat"},
                {"id": "gpt-4o-mini"}
              ]
            }
        """.trimIndent()
        assertEquals(listOf("deepseek-chat", "gpt-4o-mini"), AiModelFetcher.parseModelIds(body))
    }

    @Test
    fun parseModelIds_parsesGeminiModelsFormat() {
        val body = """
            {
              "models": [
                {"name": "models/gemini-2.0-flash"},
                {"name": "models/gemini-1.5-pro"}
              ]
            }
        """.trimIndent()
        assertEquals(listOf("gemini-1.5-pro", "gemini-2.0-flash"), AiModelFetcher.parseModelIds(body))
    }
}
