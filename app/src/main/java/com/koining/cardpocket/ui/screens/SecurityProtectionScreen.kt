package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentPasteOff
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.VaultSettings
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousDialog
import com.koining.cardpocket.ui.components.LuminousDivider
import com.koining.cardpocket.ui.components.LuminousRadioCircle
import com.koining.cardpocket.ui.components.LuminousSwitch
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme

@Composable
fun SecurityProtectionScreen(
    settings: VaultSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((VaultSettings) -> VaultSettings) -> Unit,
    onOpenUnlockHistory: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }
    val transparentListColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    var showAutoLockDialog by remember { mutableStateOf(false) }
    var showClipboardClearDialog by remember { mutableStateOf(false) }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = "锁定与安全保护",
                    scrollFraction = scrollFraction,
                    onBack = onBack
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .statusBarsPadding()
                        .height(62.dp)
                )

                Text(
                    text = "锁定策略",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val autoLockLabel = when (settings.autoLockMinutes) {
                            1 -> "1分钟"
                            3 -> "3分钟"
                            5 -> "5分钟"
                            15 -> "15分钟"
                            0 -> "关闭"
                            else -> "${settings.autoLockMinutes}分钟"
                        }
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("无操作自动锁定") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    tint = Color(0xFFFF9500),
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            trailingContent = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = autoLockLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            modifier = Modifier.clickable { showAutoLockDialog = true }
                        )

                        LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("切至后台立即锁定") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.PhonelinkLock,
                                    contentDescription = null,
                                    tint = Color(0xFF5856D6),
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            trailingContent = {
                                LuminousSwitch(
                                    checked = settings.lockOnBackground,
                                    onCheckedChange = { checked ->
                                        onUpdateSettings { it.copy(lockOnBackground = checked) }
                                    }
                                )
                            },
                            modifier = Modifier.clickable {
                                onUpdateSettings { it.copy(lockOnBackground = !settings.lockOnBackground) }
                            }
                        )
                    }
                }

                Text(
                    text = "隐私防护",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("禁止截屏与录屏保护") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = Color(0xFF00BFA5),
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            trailingContent = {
                                LuminousSwitch(
                                    checked = settings.preventScreenshots,
                                    onCheckedChange = { checked ->
                                        onUpdateSettings { it.copy(preventScreenshots = checked) }
                                    }
                                )
                            },
                            modifier = Modifier.clickable {
                                onUpdateSettings { it.copy(preventScreenshots = !settings.preventScreenshots) }
                            }
                        )

                        LuminousDivider()

                        val clipboardClearLabel = when (settings.clipboardAutoClearSeconds) {
                            15 -> "15秒"
                            30 -> "30秒"
                            60 -> "60秒"
                            120 -> "2分钟"
                            0 -> "关闭"
                            else -> "${settings.clipboardAutoClearSeconds}秒"
                        }
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("剪贴板自动清理") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.ContentPasteOff,
                                    contentDescription = null,
                                    tint = Color(0xFF0EA5E9),
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            trailingContent = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = clipboardClearLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            modifier = Modifier.clickable { showClipboardClearDialog = true }
                        )
                    }
                }

                Text(
                    text = "审计",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    ListItem(
                        colors = transparentListColors,
                        headlineContent = { Text("解锁记录") },
                        supportingContent = { Text("查看近期成功与失败的解锁时间与方式") },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        trailingContent = {
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.clickable { onOpenUnlockHistory() }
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

    if (showAutoLockDialog) {
        val cardBg = if (isDark) Color(0xFF2C2C2E) else Color.White
        val options = listOf(1 to "1分钟", 3 to "3分钟", 5 to "5分钟", 15 to "15分钟", 0 to "关闭")
        var pendingMinutes by remember(settings.autoLockMinutes) {
            mutableStateOf(settings.autoLockMinutes)
        }
        LuminousDialog(
            title = "无操作自动锁定",
            onDismissRequest = { showAutoLockDialog = false },
            confirmText = "确定",
            dismissText = "取消",
            onConfirm = {
                onUpdateSettings { it.copy(autoLockMinutes = pendingMinutes) }
                showAutoLockDialog = false
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
            ) {
                options.forEachIndexed { idx, (mins, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { pendingMinutes = mins }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (pendingMinutes == mins) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LuminousRadioCircle(selected = pendingMinutes == mins)
                    }
                    if (idx < options.lastIndex) {
                        LuminousDivider()
                    }
                }
            }
        }
    }

    if (showClipboardClearDialog) {
        val cardBg = if (isDark) Color(0xFF2C2C2E) else Color.White
        val options = listOf(15 to "15秒", 30 to "30秒", 60 to "60秒", 120 to "2分钟", 0 to "关闭")
        var pendingSeconds by remember(settings.clipboardAutoClearSeconds) {
            mutableStateOf(settings.clipboardAutoClearSeconds)
        }
        LuminousDialog(
            title = "剪贴板自动清理",
            onDismissRequest = { showClipboardClearDialog = false },
            confirmText = "确定",
            dismissText = "取消",
            onConfirm = {
                onUpdateSettings { it.copy(clipboardAutoClearSeconds = pendingSeconds) }
                showClipboardClearDialog = false
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
            ) {
                options.forEachIndexed { idx, (secs, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { pendingSeconds = secs }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (pendingSeconds == secs) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LuminousRadioCircle(selected = pendingSeconds == secs)
                    }
                    if (idx < options.lastIndex) {
                        LuminousDivider()
                    }
                }
            }
        }
    }
}
