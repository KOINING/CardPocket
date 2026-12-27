package com.koining.cardpocket.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Upload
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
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
    faceAvailable: Boolean = biometricAvailable,
    onEnableFingerprint: () -> Unit = onEnableBiometric,
    onDisableFingerprint: () -> Unit = onDisableBiometric,
    onEnableFaceUnlock: () -> Unit = onEnableBiometric,
    onDisableFaceUnlock: () -> Unit = onDisableBiometric,
    onOpenSecurityAudit: () -> Unit,
    onOpenTrash: () -> Unit,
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
                        .height(76.dp)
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
                                Icon(imageVector = Icons.Filled.Fingerprint, contentDescription = null)
                            },
                            trailingContent = {
                                com.koining.cardpocket.ui.components.LuminousSwitch(
                                    checked = settings.isFingerprintEnabled,
                                    enabled = fingerprintAvailable,
                                    onCheckedChange = { checked ->
                                        if (checked) onEnableFingerprint() else onDisableFingerprint()
                                    }
                                )
                            }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("面部解锁") },
                            leadingContent = {
                                Icon(imageVector = Icons.Filled.Face, contentDescription = null)
                            },
                            trailingContent = {
                                com.koining.cardpocket.ui.components.LuminousSwitch(
                                    checked = settings.isFaceUnlockEnabled,
                                    enabled = faceAvailable,
                                    onCheckedChange = { checked ->
                                        if (checked) onEnableFaceUnlock() else onDisableFaceUnlock()
                                    }
                                )
                            }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "无操作自动锁定",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(1 to "1分钟", 3 to "3分钟", 5 to "5分钟", 15 to "15分钟", 0 to "关闭").forEach { (mins, label) ->
                                    LiquidGlassChip(
                                        label = label,
                                        selected = settings.autoLockMinutes == mins,
                                        onClick = { onUpdateSettings { it.copy(autoLockMinutes = mins) } }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("切至后台立即锁定") },
                            trailingContent = {
                                com.koining.cardpocket.ui.components.LuminousSwitch(
                                    checked = settings.lockOnBackground,
                                    onCheckedChange = { checked ->
                                        onUpdateSettings { it.copy(lockOnBackground = checked) }
                                    }
                                )
                            }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("禁止截屏与录屏保护") },
                            trailingContent = {
                                com.koining.cardpocket.ui.components.LuminousSwitch(
                                    checked = settings.preventScreenshots,
                                    onCheckedChange = { checked ->
                                        onUpdateSettings { it.copy(preventScreenshots = checked) }
                                    }
                                )
                            }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("修改主密码") },
                            leadingContent = {
                                Icon(imageVector = Icons.Filled.Key, contentDescription = null)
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
                                Icon(imageVector = Icons.Filled.Security, contentDescription = null)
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

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("回收站") },
                            leadingContent = {
                                Icon(imageVector = Icons.Filled.DeleteOutline, contentDescription = null)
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

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("新手引导") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null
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
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("导出加密备份文件 (.cpbak)") },
                            leadingContent = {
                                Icon(imageVector = Icons.Filled.Upload, contentDescription = null)
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier.clickable { showExportDialog = true }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("从加密备份文件导入") },
                            leadingContent = {
                                Icon(imageVector = Icons.Filled.Download, contentDescription = null)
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

                com.koining.cardpocket.ui.components.FloatingGlassTextButton(
                    text = "立即锁定卡包",
                    leadingIcon = Icons.Filled.Lock,
                    onClick = onLockNow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )

                Spacer(modifier = Modifier.height(104.dp))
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
                modifier = Modifier.clickable { replaceExisting = false }
            ) {
                RadioButton(
                    selected = !replaceExisting,
                    onClick = { replaceExisting = false },
                    colors = androidx.compose.material3.RadioButtonDefaults.colors(
                        selectedColor = androidx.compose.ui.graphics.Color(0xFF0066FF)
                    )
                )
                Text("合并到当前卡包（保留已有数据）", style = MaterialTheme.typography.bodySmall)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { replaceExisting = true }
            ) {
                RadioButton(
                    selected = replaceExisting,
                    onClick = { replaceExisting = true },
                    colors = androidx.compose.material3.RadioButtonDefaults.colors(
                        selectedColor = androidx.compose.ui.graphics.Color(0xFF0066FF)
                    )
                )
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
