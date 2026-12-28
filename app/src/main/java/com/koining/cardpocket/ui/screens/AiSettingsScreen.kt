package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.AiConfig
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassPrimaryButton
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousConfirmBottomSheet
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.LuminousSwitch
import com.koining.cardpocket.ui.components.LuminousTextField
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import java.util.Locale

private data class AiProviderPreset(
    val name: String,
    val baseUrl: String,
    val defaultModel: String
)

private val AI_PROVIDER_PRESETS = listOf(
    AiProviderPreset("OpenAI 兼容", "https://api.openai.com/v1", "gpt-4o-mini"),
    AiProviderPreset("DeepSeek", "https://api.deepseek.com/v1", "deepseek-chat"),
    AiProviderPreset("Gemini", "https://generativelanguage.googleapis.com/v1beta/openai", "gemini-2.0-flash"),
    AiProviderPreset("Claude", "https://api.anthropic.com/v1", "claude-3-5-sonnet-latest"),
    AiProviderPreset("自定义", "", "")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSettingsScreen(
    initialConfig: AiConfig,
    onBack: () -> Unit,
    onSave: (AiConfig) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    var enabled by remember(initialConfig) { mutableStateOf(initialConfig.enabled) }
    var providerName by remember(initialConfig) { mutableStateOf(initialConfig.providerName.ifBlank { "OpenAI 兼容" }) }
    var baseUrl by remember(initialConfig) { mutableStateOf(initialConfig.baseUrl) }
    var apiKey by remember(initialConfig) { mutableStateOf(initialConfig.apiKey) }
    var modelName by remember(initialConfig) { mutableStateOf(initialConfig.modelName) }
    var systemPrompt by remember(initialConfig) { mutableStateOf(initialConfig.systemPrompt) }
    var temperature by remember(initialConfig) { mutableFloatStateOf(initialConfig.temperature.coerceIn(0f, 1.5f)) }

    var showApiKey by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val transparentListColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = "AI 设置",
                    scrollFraction = scrollFraction,
                    onBack = onBack
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .imePadding()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .statusBarsPadding()
                        .height(62.dp)
                )

                // Enable switch card
                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    ListItem(
                        colors = transparentListColors,
                        headlineContent = {
                            Text("启用 AI 能力预配置", fontWeight = FontWeight.SemiBold)
                        },
                        supportingContent = {
                            Text("保存 API Key、接口地址与模型参数，供后续 AI 功能调用")
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF8B5CF6),
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        trailingContent = {
                            LuminousSwitch(
                                checked = enabled,
                                onCheckedChange = { enabled = it }
                            )
                        },
                        modifier = Modifier.clickable { enabled = !enabled }
                    )
                }

                // Encryption notice (frameless icon)
                LiquidGlassCard(shape = RoundedCornerShape(18.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "API Key 与接口配置将使用 AES-256-GCM 加密保存在本地卡包中，锁定后从内存清除；当前版本不发起任何网络请求。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "服务商预设",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                val chipBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE6E6EC)
                val chipActiveBg = if (isDark) Color(0xFF48484A) else Color.White
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AI_PROVIDER_PRESETS.forEach { preset ->
                        val selected = providerName == preset.name
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) chipActiveBg else chipBg)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    providerName = preset.name
                                    if (preset.baseUrl.isNotEmpty()) {
                                        baseUrl = preset.baseUrl
                                    }
                                    if (preset.defaultModel.isNotEmpty()) {
                                        modelName = preset.defaultModel
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "接口配置",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LuminousTextField(
                            value = baseUrl,
                            onValueChange = { baseUrl = it },
                            label = "API Base URL",
                            onCard = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            supportingText = { Text("例如：https://api.openai.com/v1") }
                        )

                        LuminousTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            label = "API Key",
                            onCard = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (showApiKey) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(onClick = { showApiKey = !showApiKey }) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showApiKey) "隐藏 Key" else "显示 Key"
                                    )
                                }
                            }
                        )

                        LuminousTextField(
                            value = modelName,
                            onValueChange = { modelName = it },
                            label = "模型名称 (Model)",
                            onCard = true,
                            supportingText = { Text("例如：gpt-4o-mini / deepseek-chat / gemini-2.0-flash") }
                        )

                        LuminousTextField(
                            value = systemPrompt,
                            onValueChange = { systemPrompt = it },
                            label = "默认系统提示词（可选）",
                            singleLine = false,
                            minLines = 3,
                            onCard = true
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "温度 (Temperature)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f", temperature),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Slider(
                                value = temperature,
                                onValueChange = { temperature = it },
                                valueRange = 0f..1.5f
                            )
                        }
                    }
                }

                LiquidGlassPrimaryButton(
                    text = "保存配置",
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onSave(
                            AiConfig(
                                enabled = enabled,
                                providerName = providerName.trim(),
                                baseUrl = baseUrl.trim(),
                                apiKey = apiKey.trim(),
                                modelName = modelName.trim(),
                                systemPrompt = systemPrompt.trim(),
                                temperature = (temperature * 10f).toInt() / 10f
                            )
                        )
                    }
                )

                if (baseUrl.isNotBlank() || apiKey.isNotBlank() || modelName.isNotBlank() || systemPrompt.isNotBlank()) {
                    LuminousPillButton(
                        text = "清空已保存配置",
                        leadingIcon = Icons.Filled.DeleteOutline,
                        height = 42.dp,
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(32.dp)
                )
            }
        }
    }

    if (showClearConfirm) {
        LuminousConfirmBottomSheet(
            title = "清空 AI 配置？",
            message = "将移除本地加密保存的 API Key、接口地址和模型参数。",
            confirmText = "清空",
            isDestructive = true,
            onConfirm = {
                enabled = false
                baseUrl = ""
                apiKey = ""
                modelName = ""
                systemPrompt = ""
                temperature = 0.7f
                onSave(AiConfig())
                showClearConfirm = false
            },
            onDismissRequest = { showClearConfirm = false }
        )
    }
}
