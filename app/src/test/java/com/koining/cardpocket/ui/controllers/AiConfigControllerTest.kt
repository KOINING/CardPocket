package com.koining.cardpocket.ui.controllers

import com.koining.cardpocket.data.AiConfig
import com.koining.cardpocket.data.AiProviderProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiConfigControllerTest {

    @Test
    fun toggleEnabled_blocksWhenNoSavedConfig() {
        val result = AiConfigController.toggleEnabled(AiConfig(), true)
        assertFalse(result.allowed)
        assertFalse(result.config.enabled)
        assertEquals("请先保存至少一组配置", result.toast)
    }

    @Test
    fun toggleEnabled_allowsWhenSavedProfileExists() {
        val cfg = AiConfig(
            savedProfiles = listOf(
                AiProviderProfile(
                    name = "DeepSeek",
                    providerName = "DeepSeek",
                    baseUrl = "https://api.deepseek.com/v1",
                    apiKey = "sk-test"
                )
            )
        )
        val result = AiConfigController.toggleEnabled(cfg, true)
        assertTrue(result.allowed)
        assertTrue(result.config.enabled)
        assertEquals("已启用 AI 服务", result.toast)
    }

    @Test
    fun saveConfig_usesCustomToastWhenProvided() {
        val cfg = AiConfig(providerName = "DeepSeek")
        val (_, toast) = AiConfigController.saveConfig(cfg, "已切换至 DeepSeek")
        assertEquals("已切换至 DeepSeek", toast)
    }
}
