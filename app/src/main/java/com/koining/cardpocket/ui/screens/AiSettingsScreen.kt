package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.R
import com.koining.cardpocket.data.AiConfig
import com.koining.cardpocket.data.AiModelFetcher
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassPrimaryButton
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousConfirmBottomSheet
import com.koining.cardpocket.ui.components.LuminousDivider
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.LuminousSwitch
import com.koining.cardpocket.ui.components.LuminousTextField
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.launch
import java.util.Locale

private data class AiProviderPreset(
    val name: String,
    val baseUrl: String,
    val defaultModel: String,
    val maxTemperature: Float = 2.0f
)

private val AI_PROVIDER_PRESETS = listOf(
    AiProviderPreset("OpenAI 兼容", "https://api.openai.com/v1", "gpt-4o-mini", maxTemperature = 2.0f),
    AiProviderPreset("DeepSeek", "https://api.deepseek.com/v1", "deepseek-chat", maxTemperature = 2.0f),
    AiProviderPreset("Gemini", "https://generativelanguage.googleapis.com/v1beta/openai", "gemini-2.0-flash", maxTemperature = 2.0f),
    AiProviderPreset("Claude", "https://api.anthropic.com/v1", "claude-3-5-sonnet-latest", maxTemperature = 1.0f),
    AiProviderPreset("自定义", "", "", maxTemperature = 2.0f)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSettingsScreen(
    initialConfig: AiConfig,
    onBack: () -> Unit,
    onSave: (AiConfig) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    var enabled by remember(initialConfig) { mutableStateOf(initialConfig.enabled) }
    val initProviderName = initialConfig.providerName.ifBlank { "OpenAI 兼容" }
    val initPreset = AI_PROVIDER_PRESETS.find { it.name == initProviderName }
    var providerName by remember(initialConfig) { mutableStateOf(initProviderName) }
    val maxTemperature = remember(providerName) {
        AI_PROVIDER_PRESETS.find { it.name == providerName }?.maxTemperature ?: 2.0f
    }
    var baseUrl by remember(initialConfig) {
        mutableStateOf(
            initialConfig.baseUrl.ifBlank { initPreset?.baseUrl.orEmpty() }
        )
    }
    var apiKey by remember(initialConfig) { mutableStateOf(initialConfig.apiKey) }
    var modelName by remember(initialConfig) {
        mutableStateOf(
            initialConfig.modelName.ifBlank { initPreset?.defaultModel.orEmpty() }
        )
    }
    var systemPrompt by remember(initialConfig) { mutableStateOf(initialConfig.systemPrompt) }
    var temperature by remember(initialConfig) {
        val initMax = initPreset?.maxTemperature ?: 2.0f
        mutableFloatStateOf(initialConfig.temperature.coerceIn(0f, initMax))
    }

    var showApiKey by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    // Anchored model picker popup state
    var showModelMenu by remember { mutableStateOf(false) }
    var isFetchingModels by remember { mutableStateOf(false) }
    var fetchedModels by remember { mutableStateOf<List<String>>(emptyList()) }
    var fetchModelsError by remember { mutableStateOf<String?>(null) }

    // Connection test state
    var isTestingConnection by remember { mutableStateOf(false) }
    var connectionTestMessage by remember { mutableStateOf<String?>(null) }
    var connectionTestOk by remember { mutableStateOf<Boolean?>(null) }

    fun loadModels() {
        if (isFetchingModels) return
        fetchModelsError = null
        isFetchingModels = true
        scope.launch {
            val result = AiModelFetcher.fetchModels(baseUrl = baseUrl, apiKey = apiKey)
            result.onSuccess { models ->
                fetchedModels = models
                fetchModelsError = null
            }.onFailure { err ->
                fetchModelsError = err.message ?: "获取模型列表失败"
            }
            isFetchingModels = false
        }
    }

    fun runConnectionTest() {
        if (isTestingConnection) return
        isTestingConnection = true
        connectionTestMessage = null
        connectionTestOk = null
        scope.launch {
            val result = AiModelFetcher.testConnection(
                baseUrl = baseUrl,
                apiKey = apiKey,
                modelName = modelName
            )
            result.onSuccess { info ->
                // Share fetched models with the anchored picker to avoid a duplicate request
                fetchedModels = info.models
                fetchModelsError = null
                connectionTestOk = true
                connectionTestMessage = when (info.modelFound) {
                    true -> "连接成功 · ${info.latencyMs} ms · 共 ${info.modelCount} 个模型，当前模型可用"
                    false -> "连接成功 · ${info.latencyMs} ms · 共 ${info.modelCount} 个模型，未找到「${modelName.trim()}」"
                    null -> "连接成功 · ${info.latencyMs} ms · 共 ${info.modelCount} 个模型"
                }
            }.onFailure { err ->
                connectionTestOk = false
                connectionTestMessage = err.message ?: "连接失败"
            }
            isTestingConnection = false
        }
    }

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

                // Enable switch card (custom frameless AI icon)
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
                                painter = painterResource(id = R.drawable.ic_ai_settings),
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
                            text = "API Key 与接口配置将使用 AES-256-GCM 加密保存在本地卡包中；仅在点击选择模型时向您填写的接口查询可用模型列表。",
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
                                    fetchedModels = emptyList()
                                    fetchModelsError = null
                                    connectionTestMessage = null
                                    connectionTestOk = null
                                    temperature = temperature.coerceIn(0f, preset.maxTemperature)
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
                            onValueChange = {
                                baseUrl = it
                                fetchedModels = emptyList()
                            },
                            label = "API Base URL",
                            onCard = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                        )

                        LuminousTextField(
                            value = apiKey,
                            onValueChange = {
                                apiKey = it
                                fetchedModels = emptyList()
                            },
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

                        // Read-only model selector row (must pick from queried models, no manual typing)
                        val fieldBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF5F5F7)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(fieldBg)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        showModelMenu = true
                                        if (fetchedModels.isEmpty() && !isFetchingModels) {
                                            loadModels()
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "模型名称 (Model)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = modelName.ifBlank { "点击查询并选择模型" },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (modelName.isBlank()) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Box {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isDark) Color(0xFF3A3A3C) else Color(0xFFE9EBF0)
                                            )
                                            .padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "选择",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.UnfoldMore,
                                            contentDescription = "查询并选择模型",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = showModelMenu,
                                        onDismissRequest = { showModelMenu = false },
                                        shape = RoundedCornerShape(18.dp),
                                        containerColor = if (isDark) Color(0xFF2C2C2E) else Color.White,
                                        tonalElevation = 0.dp,
                                        shadowElevation = 0.dp,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isDark) {
                                                Color.White.copy(alpha = 0.14f)
                                            } else {
                                                Color(0xFFE5E7EB)
                                            }
                                        ),
                                        modifier = Modifier
                                            .widthIn(min = 176.dp, max = 264.dp)
                                            .heightIn(max = 300.dp)
                                    ) {
                                        when {
                                            isFetchingModels -> {
                                                Row(
                                                    modifier = Modifier
                                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp
                                                    )
                                                    Text(
                                                        text = "正在查询模型...",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            fetchModelsError != null -> {
                                                Column(
                                                    modifier = Modifier
                                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Text(
                                                        text = fetchModelsError ?: "查询失败",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color(0xFFEF4444)
                                                    )
                                                    Row(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(
                                                                if (isDark) Color(0xFF3A3A3C) else Color(0xFFF3F4F6)
                                                            )
                                                            .clickable { loadModels() }
                                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Refresh,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = "重新查询",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Medium,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }

                                            fetchedModels.isNotEmpty() -> {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${fetchedModels.size} 个模型",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Spacer(modifier = Modifier.size(16.dp))
                                                    Icon(
                                                        imageVector = Icons.Filled.Refresh,
                                                        contentDescription = "刷新模型列表",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clickable { loadModels() }
                                                    )
                                                }
                                                LuminousDivider()
                                                fetchedModels.forEach { id ->
                                                    val selected = modelName.trim() == id
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = id,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        },
                                                        trailingIcon = if (selected) {
                                                            {
                                                                Icon(
                                                                    imageVector = Icons.Filled.Check,
                                                                    contentDescription = null,
                                                                    tint = Color(0xFF0066FF),
                                                                    modifier = Modifier.size(18.dp)
                                                                )
                                                            }
                                                        } else {
                                                            null
                                                        },
                                                        onClick = {
                                                            modelName = id
                                                            showModelMenu = false
                                                        }
                                                    )
                                                }
                                            }

                                            else -> {
                                                DropdownMenuItem(
                                                    text = { Text("查询模型列表") },
                                                    trailingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Filled.Refresh,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    },
                                                    onClick = { loadModels() }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        LuminousTextField(
                            value = systemPrompt,
                            onValueChange = { systemPrompt = it },
                            label = "默认系统提示词（可选）",
                            singleLine = false,
                            minLines = 3,
                            onCard = true
                        )

                        LuminousTemperatureControl(
                            value = temperature,
                            maxValue = maxTemperature,
                            isDark = isDark,
                            onValueChange = { temperature = it }
                        )

                        LuminousDivider()

                        LuminousPillButton(
                            text = if (isTestingConnection) "测试中..." else "测试连接",
                            height = 44.dp,
                            showSubtleBorder = true,
                            onClick = { runConnectionTest() },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (connectionTestMessage != null) {
                            val ok = connectionTestOk == true
                            val statusColor = if (ok) Color(0xFF10B981) else Color(0xFFEF4444)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(statusColor.copy(alpha = 0.10f))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = connectionTestMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = statusColor
                                )
                            }
                        }
                    }
                }

                val hasAnyConfig = baseUrl.isNotBlank() || apiKey.isNotBlank() || modelName.isNotBlank() || systemPrompt.isNotBlank()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasAnyConfig) {
                        LuminousPillButton(
                            text = "清空配置",
                            textColor = Color(0xFFEF4444),
                            height = 48.dp,
                            onClick = { showClearConfirm = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    LiquidGlassPrimaryButton(
                        text = "保存配置",
                        height = 48.dp,
                        modifier = Modifier.weight(if (hasAnyConfig) 1.4f else 1f),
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
                fetchedModels = emptyList()
                fetchModelsError = null
                onSave(AiConfig())
                showClearConfirm = false
            },
            onDismissRequest = { showClearConfirm = false }
        )
    }
}

@Composable
private fun LuminousTemperatureControl(
    value: Float,
    maxValue: Float,
    isDark: Boolean,
    onValueChange: (Float) -> Unit
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val clamped = value.coerceIn(0f, maxValue)
    val fraction = if (maxValue > 0f) (clamped / maxValue).coerceIn(0f, 1f) else 0f

    val accentColor = when {
        fraction < 0.35f -> Color(0xFF3B82F6)
        fraction < 0.70f -> Color(0xFF8B5CF6)
        else -> Color(0xFFF59E0B)
    }
    val trackBg = if (isDark) Color(0xFF3A3A3C) else Color(0xFFE7E9EF)
    val pillBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF5F5F7)

    fun updateFromFraction(raw: Float) {
        val next = (((raw.coerceIn(0f, 1f) * maxValue) * 10f).toInt() / 10f).coerceIn(0f, maxValue)
        if (kotlin.math.abs(next - clamped) >= 0.09f) {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
        }
        onValueChange(next)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(pillBg)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "温度",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "0.0–${String.format(Locale.US, "%.1f", maxValue)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(accentColor.copy(alpha = if (isDark) 0.22f else 0.12f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f", clamped),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
        }

        // Custom sleek rounded track with gradient fill & circular floating thumb
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
                .pointerInput(maxValue) {
                    detectTapGestures { offset ->
                        updateFromFraction(offset.x / size.width.coerceAtLeast(1))
                    }
                }
                .pointerInput(maxValue) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        updateFromFraction(change.position.x / size.width.toFloat().coerceAtLeast(1f))
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val thumbSize = 20.dp
            val trackHeight = 7.dp
            val maxOffsetDp = (maxWidth - thumbSize).coerceAtLeast(0.dp)
            val thumbOffset = maxOffsetDp * fraction

            // Inactive track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(RoundedCornerShape(100.dp))
                    .background(trackBg)
            )
            // Gradient active track
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceAtLeast(0.02f))
                    .height(trackHeight)
                    .clip(RoundedCornerShape(100.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFFF59E0B))
                        )
                    )
            )
            // Floating circular thumb
            Box(
                modifier = Modifier
                    .padding(start = thumbOffset)
                    .size(thumbSize)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(if (isDark) Color(0xFFF4F4F5) else Color.White)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(accentColor.copy(alpha = 0.20f))
                        .padding(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(accentColor)
                    )
                }
            }
        }

        // Quick preset chips
        val presets = listOf(0.2f to "精确", 0.7f to "均衡", 1.0f to "创意")
            .filter { it.first <= maxValue + 0.001f }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { (presetVal, label) ->
                val selected = kotlin.math.abs(clamped - presetVal) < 0.06f
                val chipBg = if (selected) {
                    if (isDark) Color(0xFF48484A) else Color.White
                } else {
                    Color.Transparent
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(chipBg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            onValueChange(presetVal)
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$label ${String.format(Locale.US, "%.1f", presetVal)}",
                        style = MaterialTheme.typography.labelSmall,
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
    }
}

