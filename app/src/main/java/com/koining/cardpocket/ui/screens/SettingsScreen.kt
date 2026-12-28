package com.koining.cardpocket.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentPasteOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.ThemeMode
import com.koining.cardpocket.data.VaultSettings
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassChip
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: VaultSettings,
    biometricAvailable: Boolean,
    auditScore: Int,
    trashedCount: Int,
    onBack: (() -> Unit)? = null,
    onUpdateSettings: ((VaultSettings) -> VaultSettings) -> Unit,
    onEnableBiometric: () -> Unit = {},
    onDisableBiometric: () -> Unit = {},
    fingerprintAvailable: Boolean = biometricAvailable,
    onEnableFingerprint: () -> Unit = onEnableBiometric,
    onDisableFingerprint: () -> Unit = onDisableBiometric,
    onOpenSecurityAudit: () -> Unit,
    onOpenTrash: () -> Unit,
    onOpenVersionInfo: () -> Unit = {},
    onOpenAppIntro: () -> Unit = {},
    onOpenOnboarding: () -> Unit = {},
    onBackupExported: () -> Unit = {},
    onChangeMasterPassword: (oldPwd: String, newPwd: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onBuildBackup: (backupPwd: String, onResult: (Result<String>) -> Unit) -> Unit,
    onImportBackup: (json: String, backupPwd: String, replaceExisting: Boolean, onResult: (Boolean, String) -> Unit) -> Unit,
    onLockNow: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current

    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAutoLockDialog by remember { mutableStateOf(false) }
    var showThemeModeDialog by remember { mutableStateOf(false) }
    var showClipboardClearDialog by remember { mutableStateOf(false) }
    var showUnlockHistoryDialog by remember { mutableStateOf(false) }

    val transparentListColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val content = pendingExportJson
        pendingExportJson = null
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onBackupExported()
                onNotify("加密备份已成功导出")
            }.onFailure {
                onNotify("导出备份文件失败：${it.message}")
            }
        }
    }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                }
            }.onSuccess { text ->
                if (!text.isNullOrBlank()) {
                    pendingImportJson = text
                    showImportDialog = true
                } else {
                    onNotify("所选备份文件为空")
                }
            }.onFailure {
                onNotify("读取备份文件失败：${it.message}")
            }
        }
    }

    val scrollState = rememberScrollState()
    val scrollFraction by androidx.compose.runtime.remember {
        androidx.compose.runtime.derivedStateOf {
            (scrollState.value / 90f).coerceIn(0f, 1f)
        }
    }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = "设置",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .statusBarsPadding()
                        .height(62.dp)
                )

                Text(
                    text = "安全与隐私",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("指纹解锁") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.Fingerprint,
                                    tint = Color(0xFFFF3B30)
                                )
                            },
                            trailingContent = {
                                com.koining.cardpocket.ui.components.LuminousSwitch(
                                    checked = settings.isFingerprintEnabled,
                                    enabled = fingerprintAvailable,
                                    onCheckedChange = { checked ->
                                        if (checked) onEnableFingerprint() else onDisableFingerprint()
                                    }
                                )
                            },
                            modifier = Modifier.clickable(enabled = fingerprintAvailable) {
                                if (settings.isFingerprintEnabled) onDisableFingerprint() else onEnableFingerprint()
                            }
                        )

                        com.koining.cardpocket.ui.components.LuminousDivider()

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
                                SettingsIconBadge(
                                    icon = Icons.Filled.Timer,
                                    tint = Color(0xFFFF9500)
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

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("切至后台立即锁定") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.PhonelinkLock,
                                    tint = Color(0xFF5856D6)
                                )
                            },
                            trailingContent = {
                                com.koining.cardpocket.ui.components.LuminousSwitch(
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

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("禁止截屏与录屏保护") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.VisibilityOff,
                                    tint = Color(0xFF00BFA5)
                                )
                            },
                            trailingContent = {
                                com.koining.cardpocket.ui.components.LuminousSwitch(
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

                        com.koining.cardpocket.ui.components.LuminousDivider()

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
                                SettingsIconBadge(
                                    icon = Icons.Filled.ContentPasteOff,
                                    tint = Color(0xFF0EA5E9)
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

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("修改主密码") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.Key,
                                    tint = Color(0xFFF59E0B)
                                )
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier.clickable { showChangePasswordDialog = true }
                        )

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        val failedCount = settings.unlockHistory.count { !it.success }
                        val unlockLogLabel = when {
                            settings.unlockHistory.isEmpty() -> "暂无记录"
                            failedCount > 0 -> "含 $failedCount 次失败"
                            else -> "无异常"
                        }
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("解锁记录") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.History,
                                    tint = if (failedCount > 0) Color(0xFFEF4444) else Color(0xFF64748B)
                                )
                            },
                            trailingContent = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = unlockLogLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (failedCount > 0) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            modifier = Modifier.clickable { showUnlockHistoryDialog = true }
                        )
                    }
                }

                Text(
                    text = "体检与数据管理",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("密码安全体检中心") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.Security,
                                    tint = Color(0xFF10B981)
                                )
                            },
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${auditScore}分",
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
                            modifier = Modifier.clickable { onOpenSecurityAudit() }
                        )

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("回收站") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.DeleteOutline,
                                    tint = Color(0xFFEF4444)
                                )
                            },
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (trashedCount > 0) {
                                        Text(
                                            text = "$trashedCount",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            modifier = Modifier.clickable { onOpenTrash() }
                        )

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("新手引导") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.AutoAwesome,
                                    tint = Color(0xFF8B5CF6)
                                )
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier.clickable { onOpenOnboarding() }
                        )
                    }
                }

                Text(
                    text = "离线加密备份",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val backupStatusLabel = remember(settings.lastBackupAt) {
                            if (settings.lastBackupAt <= 0L) {
                                "从未备份"
                            } else {
                                val days = ((System.currentTimeMillis() - settings.lastBackupAt) / (24L * 60L * 60L * 1000L))
                                    .coerceAtLeast(0L)
                                if (days == 0L) "今天已备份" else "${days}天前"
                            }
                        }
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("导出加密备份文件 (.cpbak)") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.Upload,
                                    tint = Color(0xFF2563EB)
                                )
                            },
                            trailingContent = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = backupStatusLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (settings.lastBackupAt <= 0L) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            modifier = Modifier.clickable { showExportDialog = true }
                        )

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("从加密备份文件导入") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.Download,
                                    tint = Color(0xFF0891B2)
                                )
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier.clickable {
                                importFileLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                            }
                        )
                    }
                }

                Text(
                    text = "主题外观",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val themeModeLabel = when (settings.themeMode) {
                            ThemeMode.SYSTEM -> "跟随系统"
                            ThemeMode.LIGHT -> "浅色模式"
                            ThemeMode.DARK -> "深色模式"
                        }
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("外观模式") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.DarkMode,
                                    tint = Color(0xFF0066FF)
                                )
                            },
                            trailingContent = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = themeModeLabel,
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
                            modifier = Modifier.clickable { showThemeModeDialog = true }
                        )

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("凝光视效（轮廓流光）") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.BlurOn,
                                    tint = Color(0xFF6366F1)
                                )
                            },
                            trailingContent = {
                                com.koining.cardpocket.ui.components.LuminousSwitch(
                                    checked = settings.luminousEffectEnabled,
                                    onCheckedChange = { checked ->
                                        onUpdateSettings { it.copy(luminousEffectEnabled = checked) }
                                    }
                                )
                            },
                            modifier = Modifier.clickable {
                                onUpdateSettings { it.copy(luminousEffectEnabled = !settings.luminousEffectEnabled) }
                            }
                        )
                    }
                }

                Text(
                    text = "关于",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("版本信息") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.Info,
                                    tint = Color(0xFF64748B)
                                )
                            },
                            trailingContent = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "v${com.koining.cardpocket.BuildConfig.VERSION_NAME}",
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
                            modifier = Modifier.clickable { onOpenVersionInfo() }
                        )

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("应用介绍") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.MenuBook,
                                    tint = Color(0xFF0EA5E9)
                                )
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier.clickable { onOpenAppIntro() }
                        )

                        com.koining.cardpocket.ui.components.LuminousDivider()

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("隐私政策") },
                            leadingContent = {
                                SettingsIconBadge(
                                    icon = Icons.Filled.Policy,
                                    tint = Color(0xFF4F46E5)
                                )
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier.clickable { showPrivacyDialog = true }
                        )
                    }
                }

                com.koining.cardpocket.ui.components.LuminousPillButton(
                    text = "立即锁定卡包",
                    leadingIcon = Icons.Filled.Lock,
                    height = 50.dp,
                    onClick = onLockNow,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }

    if (showAutoLockDialog) {
        val isDarkDlg = com.koining.cardpocket.ui.theme.LocalIsDarkTheme.current
        val cardBg = if (isDarkDlg) Color(0xFF2C2C2E) else Color.White
        val options = listOf(1 to "1分钟", 3 to "3分钟", 5 to "5分钟", 15 to "15分钟", 0 to "关闭")
        var pendingMinutes by remember(settings.autoLockMinutes) {
            mutableStateOf(settings.autoLockMinutes)
        }
        com.koining.cardpocket.ui.components.LuminousDialog(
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
                        com.koining.cardpocket.ui.components.LuminousRadioCircle(
                            selected = pendingMinutes == mins
                        )
                    }
                    if (idx < options.lastIndex) {
                        com.koining.cardpocket.ui.components.LuminousDivider()
                    }
                }
            }
        }
    }

    if (showThemeModeDialog) {
        val isDarkDlg = com.koining.cardpocket.ui.theme.LocalIsDarkTheme.current
        val cardBg = if (isDarkDlg) Color(0xFF2C2C2E) else Color.White
        val options = listOf(
            ThemeMode.SYSTEM to "跟随系统",
            ThemeMode.LIGHT to "浅色模式",
            ThemeMode.DARK to "深色模式"
        )
        var pendingMode by remember(settings.themeMode) {
            mutableStateOf(settings.themeMode)
        }
        com.koining.cardpocket.ui.components.LuminousDialog(
            title = "外观模式",
            onDismissRequest = { showThemeModeDialog = false },
            confirmText = "确定",
            dismissText = "取消",
            onConfirm = {
                onUpdateSettings { it.copy(themeMode = pendingMode) }
                showThemeModeDialog = false
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
            ) {
                options.forEachIndexed { idx, (mode, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { pendingMode = mode }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (pendingMode == mode) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        com.koining.cardpocket.ui.components.LuminousRadioCircle(
                            selected = pendingMode == mode
                        )
                    }
                    if (idx < options.lastIndex) {
                        com.koining.cardpocket.ui.components.LuminousDivider()
                    }
                }
            }
        }
    }

    if (showClipboardClearDialog) {
        val isDarkDlg = com.koining.cardpocket.ui.theme.LocalIsDarkTheme.current
        val cardBg = if (isDarkDlg) Color(0xFF2C2C2E) else Color.White
        val options = listOf(15 to "15秒", 30 to "30秒", 60 to "60秒", 120 to "2分钟", 0 to "关闭")
        var pendingSeconds by remember(settings.clipboardAutoClearSeconds) {
            mutableStateOf(settings.clipboardAutoClearSeconds)
        }
        com.koining.cardpocket.ui.components.LuminousDialog(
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
                        com.koining.cardpocket.ui.components.LuminousRadioCircle(
                            selected = pendingSeconds == secs
                        )
                    }
                    if (idx < options.lastIndex) {
                        com.koining.cardpocket.ui.components.LuminousDivider()
                    }
                }
            }
        }
    }

    if (showUnlockHistoryDialog) {
        val isDarkDlg = com.koining.cardpocket.ui.theme.LocalIsDarkTheme.current
        val cardBg = if (isDarkDlg) Color(0xFF2C2C2E) else Color.White
        val formatter = remember { SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault()) }
        com.koining.cardpocket.ui.components.LuminousDialog(
            title = "解锁记录",
            onDismissRequest = { showUnlockHistoryDialog = false },
            confirmText = if (settings.unlockHistory.isNotEmpty()) "清空记录" else "关闭",
            isDestructiveConfirm = settings.unlockHistory.isNotEmpty(),
            dismissText = if (settings.unlockHistory.isNotEmpty()) "关闭" else "",
            onConfirm = {
                if (settings.unlockHistory.isNotEmpty()) {
                    onUpdateSettings { it.copy(unlockHistory = emptyList()) }
                    onNotify("已清空解锁记录")
                }
                showUnlockHistoryDialog = false
            }
        ) {
            if (settings.unlockHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(cardBg)
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暂无解锁记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(cardBg)
                        .verticalScroll(rememberScrollState())
                ) {
                    settings.unlockHistory.forEachIndexed { idx, entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${entry.method} · ${if (entry.success) "解锁成功" else "验证失败"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = if (entry.success) MaterialTheme.colorScheme.onSurface else Color(0xFFEF4444)
                                )
                                Text(
                                    text = formatter.format(Date(entry.timestampMillis)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (entry.success) "成功" else "失败",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (entry.success) Color(0xFF10B981) else Color(0xFFEF4444),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background((if (entry.success) Color(0xFF10B981) else Color(0xFFEF4444)).copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (idx < settings.unlockHistory.lastIndex) {
                            com.koining.cardpocket.ui.components.LuminousDivider()
                        }
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        com.koining.cardpocket.ui.components.LuminousDialog(
            title = "隐私政策",
            onDismissRequest = { showPrivacyDialog = false },
            confirmText = "已了解",
            dismissText = "关闭",
            onConfirm = { showPrivacyDialog = false }
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "1. 纯本地离线运行\nCardPocket 未申请网络权限，不会向任何服务器上传、收集或分析您的个人数据与操作日志。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "2. 端到端本地加密\n所有银行卡号、账号密码及证件照附件均使用 AES-256-GCM 加密保存在应用私有目录，不会写入系统相册或外部共享存储。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "3. 生物识别与主密码\n指纹解锁仅调用 Android 系统安全接口，密钥受 Android Keystore 保护，应用从不保存明文主密码。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "4. 备份与数据主权\n导出备份文件时需由您自行设置加密密码并妥善保管。卸载应用前请确认已导出备份，本地加密数据无法在忘记主密码的情况下找回。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showChangePasswordDialog) {
        ChangeMasterPasswordDialog(
            onDismiss = { showChangePasswordDialog = false },
            onConfirm = { oldPwd, newPwd, cb ->
                onChangeMasterPassword(oldPwd, newPwd) { ok, msg ->
                    if (ok) showChangePasswordDialog = false
                    cb(ok, msg)
                }
            }
        )
    }

    if (showExportDialog) {
        BackupPasswordDialog(
            title = "设置备份文件加密密码",
            subtitle = "导出文件将使用此密码通过 AES-256-GCM 加密。导入恢复时需要输入相同密码。",
            confirmLabel = "选择保存位置",
            onDismiss = { showExportDialog = false },
            onConfirm = { backupPwd, setError ->
                onBuildBackup(backupPwd) { res ->
                    res.onSuccess { json ->
                        showExportDialog = false
                        pendingExportJson = json
                        val ts = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                        exportFileLauncher.launch("CardPocket_Backup_$ts.cpbak.json")
                    }.onFailure { err ->
                        setError(err.message ?: "生成备份失败")
                    }
                }
            }
        )
    }

    if (showImportDialog && pendingImportJson != null) {
        ImportBackupDialog(
            onDismiss = {
                showImportDialog = false
                pendingImportJson = null
            },
            onConfirm = { backupPwd, replaceExisting, setError ->
                val raw = pendingImportJson ?: return@ImportBackupDialog
                onImportBackup(raw, backupPwd, replaceExisting) { ok, msg ->
                    if (ok) {
                        showImportDialog = false
                        pendingImportJson = null
                    } else {
                        setError(msg)
                    }
                }
            }
        )
    }
}

@Composable
private fun ChangeMasterPasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, (Boolean, String) -> Unit) -> Unit
) {
    var oldPwd by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var confirmPwd by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    com.koining.cardpocket.ui.components.LuminousDialog(
        title = "修改主密码",
        onDismissRequest = onDismiss,
        confirmText = "确认修改",
        onConfirm = {
            when {
                newPwd.length < 6 -> error = "新主密码长度至少需要 6 位"
                newPwd != confirmPwd -> error = "两次输入的新密码不一致"
                else -> onConfirm(oldPwd, newPwd) { ok, msg ->
                    if (!ok) error = msg
                }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            com.koining.cardpocket.ui.components.LuminousTextField(
                value = oldPwd,
                onValueChange = { oldPwd = it; error = null },
                label = "当前主密码",
                visualTransformation = PasswordVisualTransformation()
            )
            com.koining.cardpocket.ui.components.LuminousTextField(
                value = newPwd,
                onValueChange = { newPwd = it; error = null },
                label = "新主密码（至少 6 位）",
                visualTransformation = PasswordVisualTransformation()
            )
            com.koining.cardpocket.ui.components.LuminousTextField(
                value = confirmPwd,
                onValueChange = { confirmPwd = it; error = null },
                label = "确认新主密码",
                visualTransformation = PasswordVisualTransformation()
            )
            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun BackupPasswordDialog(
    title: String,
    subtitle: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, (String) -> Unit) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    com.koining.cardpocket.ui.components.LuminousDialog(
        title = title,
        onDismissRequest = onDismiss,
        confirmText = confirmLabel,
        onConfirm = {
            if (password.length < 6) {
                error = "备份密码长度至少需要 6 位"
            } else {
                onConfirm(password) { error = it }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            com.koining.cardpocket.ui.components.LuminousTextField(
                value = password,
                onValueChange = { password = it; error = null },
                label = "备份密码（至少 6 位）",
                visualTransformation = PasswordVisualTransformation()
            )
            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ImportBackupDialog(
    onDismiss: () -> Unit,
    onConfirm: (password: String, replaceExisting: Boolean, setError: (String) -> Unit) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var replaceExisting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    com.koining.cardpocket.ui.components.LuminousDialog(
        title = "解密并导入备份",
        onDismissRequest = onDismiss,
        confirmText = "开始导入",
        onConfirm = {
            if (password.isEmpty()) {
                error = "请输入备份密码"
            } else {
                onConfirm(password, replaceExisting) { error = it }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            com.koining.cardpocket.ui.components.LuminousTextField(
                value = password,
                onValueChange = { password = it; error = null },
                label = "输入备份文件密码",
                visualTransformation = PasswordVisualTransformation()
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { replaceExisting = false }
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                com.koining.cardpocket.ui.components.LuminousRadioCircle(selected = !replaceExisting)
                Text("合并到当前卡包（保留已有数据）", style = MaterialTheme.typography.bodySmall)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { replaceExisting = true }
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                com.koining.cardpocket.ui.components.LuminousRadioCircle(selected = replaceExisting)
                Text("覆盖当前卡包（替换全部数据）", style = MaterialTheme.typography.bodySmall)
            }
            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SettingsIconBadge(
    icon: ImageVector,
    tint: Color
) {
    Box(
        modifier = Modifier.size(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

