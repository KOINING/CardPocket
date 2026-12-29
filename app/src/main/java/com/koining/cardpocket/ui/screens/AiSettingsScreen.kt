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
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.R
import com.koining.cardpocket.data.AiConfig
import com.koining.cardpocket.data.AiModelFetcher
import com.koining.cardpocket.data.AiProviderProfile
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
import java.net.URI
import java.util.Locale
import java.util.UUID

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

private fun extractHostLabel(url: String): String {
    val trimmed = url.trim()
    if (trimmed.isEmpty()) return ""
    return runCatching { URI(trimmed).host?.takeIf { it.isNotBlank() } }.getOrNull()
        ?: trimmed.removePrefix("https://").removePrefix("http://").substringBefore("/")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSettingsScreen(
    initialConfig: AiConfig,
    onBack: () -> Unit,
    onSave: (AiConfig, String?) -> Unit,
    onToggleEnabled: (Boolean) -> Unit = {}
) {
    val isDark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    // Backward-compatible migration: if user has legacy single config with no savedProfiles, expose it as the first saved profile
    val migratedProfiles = remember(initialConfig) {
        if (initialConfig.savedProfiles.isNotEmpty()) {
            initialConfig.savedProfiles
        } else if (initialConfig.baseUrl.isNotBlank() && initialConfig.apiKey.isNotBlank()) {
            val legacyProvider = initialConfig.providerName.ifBlank { "OpenAI 兼容" }
            listOf(
                AiProviderProfile(
                    id = initialConfig.activeProfileId ?: "legacy-${legacyProvider.hashCode()}",
                    name = legacyProvider,
                    providerName = legacyProvider,
                    baseUrl = initialConfig.baseUrl,
                    apiKey = initialConfig.apiKey,
                    modelName = initialConfig.modelName,
                    systemPrompt = initialConfig.systemPrompt,
                    temperature = initialConfig.temperature
                )
            )
        } else {
            emptyList()
        }
    }

    var savedProfiles by remember(initialConfig) { mutableStateOf(migratedProfiles) }
    var activeProfileId by remember(initialConfig) {
        mutableStateOf(
            initialConfig.activeProfileId?.takeIf { id -> migratedProfiles.any { it.id == id } }
                ?: migratedProfiles.firstOrNull()?.id
        )
    }
    var profileToDelete by remember { mutableStateOf<AiProviderProfile?>(null) }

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

                // Master AI service switch (takes effect immediately, decoupled from config form)
                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    ListItem(
                        colors = transparentListColors,
                        headlineContent = {
                            Text("启用 AI 服务", fontWeight = FontWeight.SemiBold)
                        },
                        supportingContent = {
                            Text("开启后将使用当前选中的已保存配置")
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
                                onCheckedChange = { checked ->
                                    if (checked && savedProfiles.isEmpty()) {
                                        onToggleEnabled(true)
                                    } else {
                                        enabled = checked
                                        onToggleEnabled(checked)
                                    }
                                }
                            )
                        },
                        modifier = Modifier.clickable {
                            val next = !enabled
                            if (next && savedProfiles.isEmpty()) {
                                onToggleEnabled(true)
                            } else {
                                enabled = next
                                onToggleEnabled(next)
                            }
                        }
                    )
                }

                if (savedProfiles.isNotEmpty()) {
                    Text(
                        text = "已配置",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            savedProfiles.forEachIndexed { idx, profile ->
                                val isActive = activeProfileId == profile.id
                                val host = extractHostLabel(profile.baseUrl)
                                val (monogram, monogramColor) = remember(profile.providerName, profile.baseUrl, profile.modelName) {
                                    providerMonogramAndColor(profile.providerName, profile.baseUrl, profile.modelName)
                                }
                                val subParts = listOfNotNull(
                                    profile.modelName.takeIf { it.isNotBlank() },
                                    host.takeIf { it.isNotBlank() }
                                )
                                ListItem(
                                    colors = transparentListColors,
                                    leadingContent = {
                                        Box(
                                            modifier = Modifier.size(28.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = monogram,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = monogramColor
                                            )
                                        }
                                    },
                                    headlineContent = {
                                        Text(
                                            text = profile.name.ifBlank { profile.providerName },
                                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    supportingContent = if (subParts.isNotEmpty()) {
                                        {
                                            Text(
                                                text = subParts.joinToString(" · "),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    trailingContent = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            if (isActive) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "当前使用中",
                                                    tint = Color(0xFF0066FF),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { profileToDelete = profile },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "移除配置",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier.clickable {
                                        val presetMax = AI_PROVIDER_PRESETS
                                            .find { it.name == profile.providerName }?.maxTemperature ?: 2.0f
                                        activeProfileId = profile.id
                                        providerName = profile.providerName
                                        baseUrl = profile.baseUrl
                                        apiKey = profile.apiKey
                                        modelName = profile.modelName
                                        systemPrompt = profile.systemPrompt
                                        temperature = profile.temperature.coerceIn(0f, presetMax)
                                        fetchedModels = emptyList()
                                        fetchModelsError = null
                                        connectionTestMessage = null
                                        connectionTestOk = null
                                        onSave(
                                            AiConfig(
                                                enabled = enabled,
                                                providerName = profile.providerName,
                                                baseUrl = profile.baseUrl,
                                                apiKey = profile.apiKey,
                                                modelName = profile.modelName,
                                                systemPrompt = profile.systemPrompt,
                                                temperature = profile.temperature.coerceIn(0f, presetMax),
                                                activeProfileId = profile.id,
                                                savedProfiles = savedProfiles
                                            ),
                                            "已切换至 ${profile.name.ifBlank { profile.providerName }}"
                                        )
                                    }
                                )
                                if (idx < savedProfiles.lastIndex) {
                                    LuminousDivider()
                                }
                            }
                        }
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
                                    val existing = savedProfiles.find { it.providerName == preset.name }
                                    if (existing != null) {
                                        activeProfileId = existing.id
                                        baseUrl = existing.baseUrl
                                        apiKey = existing.apiKey
                                        modelName = existing.modelName
                                        systemPrompt = existing.systemPrompt
                                        temperature = existing.temperature.coerceIn(0f, preset.maxTemperature)
                                    } else {
                                        activeProfileId = null
                                        baseUrl = preset.baseUrl
                                        apiKey = ""
                                        modelName = preset.defaultModel
                                        systemPrompt = ""
                                        temperature = temperature.coerceIn(0f, preset.maxTemperature)
                                    }
                                    fetchedModels = emptyList()
                                    fetchModelsError = null
                                    connectionTestMessage = null
                                    connectionTestOk = null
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
                                fetchModelsError = null
                                connectionTestMessage = null
                                connectionTestOk = null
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
                                fetchModelsError = null
                                connectionTestMessage = null
                                connectionTestOk = null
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
                                    height = 46.dp,
                                    showSubtleBorder = true,
                                    onClick = { showClearConfirm = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            LiquidGlassPrimaryButton(
                                text = "保存配置",
                                height = 46.dp,
                                modifier = Modifier.weight(if (hasAnyConfig) 1.4f else 1f),
                                onClick = {
                                    val cleanProvider = providerName.trim().ifBlank { "自定义" }
                                    val cleanUrl = baseUrl.trim()
                                    val cleanKey = apiKey.trim()
                                    val cleanModel = modelName.trim()
                                    val cleanPrompt = systemPrompt.trim()
                                    val cleanTemp = kotlin.math.round(temperature * 10f) / 10f

                                    val existingIdx = savedProfiles.indexOfFirst { p ->
                                        (activeProfileId != null && p.id == activeProfileId) ||
                                            (p.providerName == cleanProvider && p.baseUrl.equals(cleanUrl, ignoreCase = true))
                                    }
                                    val shouldSaveProfile = cleanUrl.isNotBlank() || cleanKey.isNotBlank()
                                    val updatedProfiles = if (!shouldSaveProfile) {
                                        savedProfiles
                                    } else if (existingIdx >= 0) {
                                        val existing = savedProfiles[existingIdx]
                                        val updated = existing.copy(
                                            name = if (cleanProvider == "自定义") extractHostLabel(cleanUrl).ifBlank { "自定义" } else cleanProvider,
                                            providerName = cleanProvider,
                                            baseUrl = cleanUrl,
                                            apiKey = cleanKey,
                                            modelName = cleanModel,
                                            systemPrompt = cleanPrompt,
                                            temperature = cleanTemp,
                                            updatedAt = System.currentTimeMillis()
                                        )
                                        activeProfileId = updated.id
                                        savedProfiles.toMutableList().apply { set(existingIdx, updated) }
                                    } else {
                                        val newProfile = AiProviderProfile(
                                            id = UUID.randomUUID().toString(),
                                            name = if (cleanProvider == "自定义") extractHostLabel(cleanUrl).ifBlank { "自定义" } else cleanProvider,
                                            providerName = cleanProvider,
                                            baseUrl = cleanUrl,
                                            apiKey = cleanKey,
                                            modelName = cleanModel,
                                            systemPrompt = cleanPrompt,
                                            temperature = cleanTemp,
                                            updatedAt = System.currentTimeMillis()
                                        )
                                        activeProfileId = newProfile.id
                                        listOf(newProfile) + savedProfiles
                                    }
                                    savedProfiles = updatedProfiles

                                    onSave(
                                        AiConfig(
                                            enabled = enabled,
                                            providerName = cleanProvider,
                                            baseUrl = cleanUrl,
                                            apiKey = cleanKey,
                                            modelName = cleanModel,
                                            systemPrompt = cleanPrompt,
                                            temperature = cleanTemp,
                                            activeProfileId = activeProfileId,
                                            savedProfiles = updatedProfiles
                                        ),
                                        null
                                    )
                                }
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(32.dp)
                )
            }
        }
    }

    val pendingDelete = profileToDelete
    if (pendingDelete != null) {
        LuminousConfirmBottomSheet(
            title = "删除「${pendingDelete.name.ifBlank { pendingDelete.providerName }}」？",
            message = "删除后将无法一键复用该配置，其他已保存配置不受影响。",
            confirmText = "删除",
            isDestructive = true,
            onConfirm = {
                val wasActive = pendingDelete.id == activeProfileId
                val remaining = savedProfiles.filterNot { it.id == pendingDelete.id }
                savedProfiles = remaining
                val nextActive = if (wasActive) {
                    remaining.firstOrNull()
                } else {
                    remaining.find { it.id == activeProfileId }
                }
                activeProfileId = nextActive?.id
                if (nextActive == null) {
                    val preset = AI_PROVIDER_PRESETS.find { it.name == providerName }
                    baseUrl = preset?.baseUrl.orEmpty()
                    apiKey = ""
                    modelName = preset?.defaultModel.orEmpty()
                    systemPrompt = ""
                    temperature = 0.7f
                } else if (wasActive) {
                    val presetMax = AI_PROVIDER_PRESETS
                        .find { it.name == nextActive.providerName }?.maxTemperature ?: 2.0f
                    providerName = nextActive.providerName
                    baseUrl = nextActive.baseUrl
                    apiKey = nextActive.apiKey
                    modelName = nextActive.modelName
                    systemPrompt = nextActive.systemPrompt
                    temperature = nextActive.temperature.coerceIn(0f, presetMax)
                }
                fetchedModels = emptyList()
                fetchModelsError = null
                connectionTestMessage = null
                connectionTestOk = null
                onSave(
                    AiConfig(
                        enabled = enabled && remaining.isNotEmpty(),
                        providerName = nextActive?.providerName ?: providerName,
                        baseUrl = nextActive?.baseUrl ?: "",
                        apiKey = nextActive?.apiKey ?: "",
                        modelName = nextActive?.modelName ?: "",
                        systemPrompt = nextActive?.systemPrompt ?: "",
                        temperature = nextActive?.temperature ?: 0.7f,
                        activeProfileId = activeProfileId,
                        savedProfiles = remaining
                    ),
                    "已删除「${pendingDelete.name.ifBlank { pendingDelete.providerName }}」"
                )
                profileToDelete = null
            },
            onDismissRequest = { profileToDelete = null }
        )
    }

    if (showClearConfirm) {
        LuminousConfirmBottomSheet(
            title = "清空当前表单？",
            message = "仅清空当前输入的表单内容以便新建配置，不会删除「已配置」列表中的记录。",
            confirmText = "清空",
            isDestructive = true,
            onConfirm = {
                activeProfileId = null
                val preset = AI_PROVIDER_PRESETS.find { it.name == providerName }
                baseUrl = preset?.baseUrl.orEmpty()
                apiKey = ""
                modelName = preset?.defaultModel.orEmpty()
                systemPrompt = ""
                temperature = 0.7f
                fetchedModels = emptyList()
                fetchModelsError = null
                connectionTestMessage = null
                connectionTestOk = null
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
    val clamped = value.coerceIn(0f, maxValue)
    val fraction = if (maxValue > 0f) (clamped / maxValue).coerceIn(0f, 1f) else 0f

    val accentColor = when {
        fraction < 0.35f -> Color(0xFF3B82F6)
        fraction < 0.70f -> Color(0xFF8B5CF6)
        else -> Color(0xFFF59E0B)
    }
    val trackBg = if (isDark) Color(0xFF3A3A3C) else Color(0xFFE7E9EF)
    val pillBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF5F5F7)

    var lastHapticStep by remember { mutableStateOf(kotlin.math.round(clamped * 10f).toInt()) }

    fun updateFromFraction(raw: Float) {
        val next = (kotlin.math.round(raw.coerceIn(0f, 1f) * maxValue * 10f) / 10f).coerceIn(0f, maxValue)
        val nextStep = kotlin.math.round(next * 10f).toInt()
        if (nextStep != lastHapticStep) {
            lastHapticStep = nextStep
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
            onValueChange(next)
        }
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

        // Quick preset chips matched to provider temperature range
        val presets = if (maxValue <= 1.01f) {
            listOf(0.1f to "精确", 0.5f to "均衡", 0.9f to "创意")
        } else {
            listOf(0.2f to "精确", 0.7f to "均衡", 1.2f to "创意", 1.6f to "发散")
        }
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
                            lastHapticStep = kotlin.math.round(presetVal * 10f).toInt()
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

private fun providerMonogramAndColor(
    providerName: String,
    baseUrl: String,
    modelName: String
): Pair<String, Color> {
    val combined = "$providerName $modelName $baseUrl".lowercase(Locale.ROOT)
    return when {
        combined.contains("deepseek") -> "D" to Color(0xFF2563EB)
        combined.contains("claude") || combined.contains("anthropic") -> "C" to Color(0xFFF59E0B)
        combined.contains("gemini") || combined.contains("google") -> "G" to Color(0xFF8B5CF6)
        combined.contains("qwen") || combined.contains("dashscope") || combined.contains("通义") -> "Q" to Color(0xFF6366F1)
        combined.contains("glm") || combined.contains("zhipu") || combined.contains("智谱") -> "Z" to Color(0xFF0EA5E9)
        combined.contains("kimi") || combined.contains("moonshot") -> "K" to Color(0xFFEC4899)
        combined.contains("doubao") || combined.contains("volcengine") -> "B" to Color(0xFF14B8A6)
        combined.contains("openai") && !combined.contains("兼容") -> "O" to Color(0xFF10B981)
        else -> {
            val source = modelName.trim().ifBlank { providerName.trim() }.ifBlank { baseUrl.trim() }
            val ch = source.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "A"
            val palette = listOf(
                Color(0xFF2563EB),
                Color(0xFF10B981),
                Color(0xFF8B5CF6),
                Color(0xFFF59E0B),
                Color(0xFF0EA5E9),
                Color(0xFFEC4899),
                Color(0xFF14B8A6)
            )
            val idx = kotlin.math.abs(source.hashCode()) % palette.size
            ch to palette[idx]
        }
    }
}

