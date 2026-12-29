package com.koining.cardpocket.ui.controllers

import com.koining.cardpocket.data.AiConfig

/**
 * Domain controller encapsulating AI configuration state transitions,
 * validation, and user-facing feedback messages independently of VaultViewModel.
 */
object AiConfigController {

    data class AiToggleResult(
        val config: AiConfig,
        val toast: String,
        val allowed: Boolean
    )

    fun toggleEnabled(current: AiConfig, enabled: Boolean): AiToggleResult {
        val hasUsableConfig = current.savedProfiles.isNotEmpty() ||
            (current.baseUrl.isNotBlank() && current.apiKey.isNotBlank())
        if (enabled && !hasUsableConfig) {
            return AiToggleResult(
                config = current,
                toast = "请先保存至少一组配置",
                allowed = false
            )
        }
        return AiToggleResult(
            config = current.copy(enabled = enabled),
            toast = if (enabled) "已启用 AI 服务" else "已关闭 AI 服务",
            allowed = true
        )
    }

    fun saveConfig(next: AiConfig, customToast: String? = null): Pair<AiConfig, String> {
        val toast = customToast ?: "已保存 AI 配置"
        return next to toast
    }
}
