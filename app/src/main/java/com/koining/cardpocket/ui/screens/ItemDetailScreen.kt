package com.koining.cardpocket.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.AttachmentMeta
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.VaultItem
import com.koining.cardpocket.security.PasswordStrength
import com.koining.cardpocket.security.PasswordUtils
import com.koining.cardpocket.security.WatermarkExporter
import com.koining.cardpocket.ui.components.BankCardVisual
import com.koining.cardpocket.ui.components.ColorOs17AmbientBackground
import com.koining.cardpocket.ui.components.FloatingGlassActionPill
import com.koining.cardpocket.ui.components.FloatingIslandTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard

@Composable
fun ItemDetailScreen(
    item: VaultItem,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onCopySensitive: (label: String, value: String) -> Unit,
    onLoadAttachment: (String, (Bitmap?) -> Unit) -> Unit = { _, _ -> },
    onNotify: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var revealCardNumber by remember { mutableStateOf(false) }
    val revealedFields = remember { mutableStateMapOf<String, Boolean>() }
    val attachmentBitmaps = remember(item.id) { mutableStateMapOf<String, Bitmap?>() }
    var previewAttachment by remember { mutableStateOf<AttachmentMeta?>(null) }
    var showWatermarkDialog by remember { mutableStateOf(false) }
    var watermarkText by remember { mutableStateOf("仅供办理指定业务使用，他用无效") }

    LaunchedEffect(item.id, item.attachments) {
        item.attachments.forEach { meta ->
            if (!attachmentBitmaps.containsKey(meta.id)) {
                onLoadAttachment(meta.id) { bmp ->
                    attachmentBitmaps[meta.id] = bmp
                }
            }
        }
    }

    ColorOs17AmbientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            FloatingIslandTopBar(
                title = item.type.displayName,
                onBack = onBack,
                actions = {
                    FloatingGlassActionPill {
                        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(38.dp)) {
                            Icon(
                                imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "收藏",
                                tint = if (item.isFavorite) Color(0xFFEAB308) else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onEdit, modifier = Modifier.size(38.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "编辑",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(38.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "删除",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            when (item.type) {
                ItemType.BANK_CARD -> {
                    val bank = item.bankCard
                    if (bank != null) {
                        BankCardVisual(
                            title = item.title,
                            bankCard = bank,
                            isFavorite = item.isFavorite,
                            revealNumber = revealCardNumber,
                            onClick = { revealCardNumber = !revealCardNumber },
                            onCopyCardNumber = { onCopySensitive("银行卡号", bank.cardNumber) }
                        )
                        Text(
                            text = "点击卡面可切换显示完整卡号",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        DetailSectionCard {
                            DetailFieldRow(
                                label = "完整卡号",
                                value = PasswordUtils.formatCardNumber(bank.cardNumber),
                                isSensitive = true,
                                isRevealed = revealCardNumber,
                                onToggleReveal = { revealCardNumber = !revealCardNumber },
                                onCopy = { onCopySensitive("银行卡号", bank.cardNumber) },
                                monospace = true
                            )
                            if (bank.bankName.isNotBlank()) {
                                HorizontalDivider()
                                DetailFieldRow(
                                    label = "发卡行",
                                    value = bank.bankName
                                )
                            }
                            if (bank.cardNetwork.isNotBlank()) {
                                HorizontalDivider()
                                DetailFieldRow(
                                    label = "卡组织",
                                    value = bank.cardNetwork
                                )
                            }
                            if (bank.holderName.isNotBlank()) {
                                HorizontalDivider()
                                DetailFieldRow(
                                    label = "持卡人姓名",
                                    value = bank.holderName
                                )
                            }
                            if (bank.expiryDate.isNotBlank()) {
                                HorizontalDivider()
                                DetailFieldRow(
                                    label = "有效期",
                                    value = bank.expiryDate,
                                    monospace = true
                                )
                            }
                            if (bank.cvv.isNotBlank()) {
                                HorizontalDivider()
                                val rev = revealedFields["cvv"] == true
                                DetailFieldRow(
                                    label = "安全码 (CVV/CVC)",
                                    value = bank.cvv,
                                    isSensitive = true,
                                    isRevealed = rev,
                                    onToggleReveal = { revealedFields["cvv"] = !rev },
                                    monospace = true
                                )
                            }
                            if (bank.pin.isNotBlank()) {
                                HorizontalDivider()
                                val rev = revealedFields["pin"] == true
                                DetailFieldRow(
                                    label = "交易/查询密码",
                                    value = bank.pin,
                                    isSensitive = true,
                                    isRevealed = rev,
                                    onToggleReveal = { revealedFields["pin"] = !rev },
                                    monospace = true
                                )
                            }
                            if (bank.billingDay.isNotBlank() || bank.repaymentDay.isNotBlank()) {
                                HorizontalDivider()
                                DetailFieldRow(
                                    label = "账单日 / 还款日",
                                    value = "${bank.billingDay.ifBlank { "-" }} / ${bank.repaymentDay.ifBlank { "-" }}"
                                )
                            }
                        }
                    }
                }

                ItemType.GOOGLE_ACCOUNT -> {
                    val g = item.googleAccount
                    if (g != null) {
                        val googleBlue = Color(0xFF4285F4)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = googleBlue.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Google · ${g.region.ifBlank { "默认地区" }}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = googleBlue,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                if (g.purpose.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = g.purpose,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (g.email.isNotBlank()) {
                                Text(
                                    text = g.email,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (g.totpSecret.isNotBlank()) {
                            LiveTotpCard(
                                secret = g.totpSecret,
                                onCopyCode = { code -> onCopySensitive("Google 动态验证码 (TOTP)", code) }
                            )
                        }

                        DetailSectionCard {
                            var hasPrev = false
                            if (g.email.isNotBlank()) {
                                DetailFieldRow(
                                    label = "Gmail 邮箱",
                                    value = g.email,
                                    onCopy = { onCopySensitive("Gmail 邮箱", g.email) }
                                )
                                hasPrev = true
                            }
                            if (g.password.isNotBlank()) {
                                if (hasPrev) HorizontalDivider()
                                val rev = revealedFields["google_pwd"] == true
                                val strength = PasswordUtils.evaluateStrength(g.password)
                                DetailFieldRow(
                                    label = "登录密码",
                                    value = g.password,
                                    isSensitive = true,
                                    isRevealed = rev,
                                    onToggleReveal = { revealedFields["google_pwd"] = !rev },
                                    onCopy = { onCopySensitive("谷歌密码", g.password) },
                                    monospace = true,
                                    badgeText = "强度：${strength.label}",
                                    badgeColor = when (strength) {
                                        PasswordStrength.WEAK -> Color(0xFFDC2626)
                                        PasswordStrength.FAIR -> Color(0xFFD97706)
                                        PasswordStrength.GOOD -> Color(0xFF2563EB)
                                        PasswordStrength.STRONG -> Color(0xFF059669)
                                    }
                                )
                                hasPrev = true
                            }
                            if (g.recoveryEmail.isNotBlank()) {
                                if (hasPrev) HorizontalDivider()
                                DetailFieldRow(
                                    label = "辅助邮箱",
                                    value = g.recoveryEmail,
                                    onCopy = { onCopySensitive("辅助邮箱", g.recoveryEmail) }
                                )
                                hasPrev = true
                            }
                            if (g.recoveryPhone.isNotBlank()) {
                                if (hasPrev) HorizontalDivider()
                                DetailFieldRow(
                                    label = "绑定手机号",
                                    value = g.recoveryPhone,
                                    onCopy = { onCopySensitive("绑定手机号", g.recoveryPhone) }
                                )
                                hasPrev = true
                            }
                            if (g.backupCodes.isNotBlank()) {
                                if (hasPrev) HorizontalDivider()
                                val rev = revealedFields["google_backup_codes"] == true
                                DetailFieldRow(
                                    label = "8 位备用恢复码 (Backup Codes)",
                                    value = g.backupCodes,
                                    isSensitive = true,
                                    isRevealed = rev,
                                    onToggleReveal = { revealedFields["google_backup_codes"] = !rev },
                                    onCopy = { onCopySensitive("Google 备用恢复码", g.backupCodes) },
                                    monospace = true
                                )
                            }
                        }
                    }
                }

                ItemType.ACCOUNT -> {
                    val acc = item.account
                    if (acc != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (acc.serviceName.isNotBlank()) {
                                Text(
                                    text = acc.serviceName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (acc.totpSecret.isNotBlank()) {
                            LiveTotpCard(
                                secret = acc.totpSecret,
                                onCopyCode = { code -> onCopySensitive("动态验证码 (TOTP)", code) }
                            )
                        }

                        DetailSectionCard {
                            if (acc.username.isNotBlank()) {
                                DetailFieldRow(
                                    label = "用户名 / 账号",
                                    value = acc.username,
                                    onCopy = { onCopySensitive("用户名", acc.username) }
                                )
                            }
                            if (acc.password.isNotBlank()) {
                                if (acc.username.isNotBlank()) HorizontalDivider()
                                val rev = revealedFields["password"] == true
                                val strength = PasswordUtils.evaluateStrength(acc.password)
                                DetailFieldRow(
                                    label = "登录密码",
                                    value = acc.password,
                                    isSensitive = true,
                                    isRevealed = rev,
                                    onToggleReveal = { revealedFields["password"] = !rev },
                                    onCopy = { onCopySensitive("密码", acc.password) },
                                    monospace = true,
                                    badgeText = "强度：${strength.label}",
                                    badgeColor = when (strength) {
                                        PasswordStrength.WEAK -> Color(0xFFDC2626)
                                        PasswordStrength.FAIR -> Color(0xFFD97706)
                                        PasswordStrength.GOOD -> Color(0xFF2563EB)
                                        PasswordStrength.STRONG -> Color(0xFF059669)
                                    }
                                )
                            }
                            if (acc.email.isNotBlank()) {
                                HorizontalDivider()
                                DetailFieldRow(
                                    label = "绑定邮箱",
                                    value = acc.email,
                                    onCopy = { onCopySensitive("邮箱", acc.email) }
                                )
                            }
                            if (acc.phone.isNotBlank()) {
                                HorizontalDivider()
                                DetailFieldRow(
                                    label = "绑定手机号",
                                    value = acc.phone,
                                    onCopy = { onCopySensitive("手机号", acc.phone) }
                                )
                            }
                            if (acc.websiteUrl.isNotBlank()) {
                                HorizontalDivider()
                                DetailFieldRow(
                                    label = "网站地址",
                                    value = acc.websiteUrl,
                                    onCopy = { onCopySensitive("网址", acc.websiteUrl) }
                                )
                            }
                            if (acc.recoveryNote.isNotBlank()) {
                                HorizontalDivider()
                                val rev = revealedFields["recovery"] == true
                                DetailFieldRow(
                                    label = "安全问题 / 恢复码",
                                    value = acc.recoveryNote,
                                    isSensitive = true,
                                    isRevealed = rev,
                                    onToggleReveal = { revealedFields["recovery"] = !rev },
                                    onCopy = { onCopySensitive("恢复码", acc.recoveryNote) },
                                    monospace = true
                                )
                            }
                        }
                    }
                }

                ItemType.CUSTOM_CARD -> {
                    val custom = item.customCard
                    if (custom != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = custom.categoryLabel.ifBlank { "自定义卡片" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        DetailSectionCard {
                            var hasPrev = false
                            if (custom.identifierNumber.isNotBlank()) {
                                DetailFieldRow(
                                    label = "主编号 / 卡号",
                                    value = custom.identifierNumber,
                                    onCopy = { onCopySensitive("主编号", custom.identifierNumber) },
                                    monospace = true
                                )
                                hasPrev = true
                            }
                            custom.fields.forEach { field ->
                                if (hasPrev) HorizontalDivider()
                                val key = "custom_${field.id}"
                                val rev = revealedFields[key] == true
                                DetailFieldRow(
                                    label = field.label.ifBlank { "字段" },
                                    value = field.value,
                                    isSensitive = field.isSensitive,
                                    isRevealed = rev,
                                    onToggleReveal = if (field.isSensitive) {
                                        { revealedFields[key] = !rev }
                                    } else null,
                                    onCopy = { onCopySensitive(field.label.ifBlank { "内容" }, field.value) },
                                    monospace = field.isSensitive
                                )
                                hasPrev = true
                            }
                        }
                    }
                }
            }

            // Encrypted Document Photos / Attachments
            if (item.attachments.isNotEmpty()) {
                DetailSectionCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "加密证件照 / 附件（点击预览或加防盗水印分享）",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item.attachments.forEach { meta ->
                                val bmp = attachmentBitmaps[meta.id]
                                Box(
                                    modifier = Modifier
                                        .size(width = 120.dp, height = 88.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .border(
                                            width = 0.8.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { previewAttachment = meta },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = meta.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = "解密中...",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tags & Notes
            if (item.tags.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.tags.forEach { tag ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            if (item.notes.isNotBlank()) {
                DetailSectionCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "备注信息",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.notes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        }
    }

    val currentPreview = previewAttachment
    if (currentPreview != null) {
        val previewBmp = attachmentBitmaps[currentPreview.id]
        AlertDialog(
            onDismissRequest = { previewAttachment = null },
            title = { Text(currentPreview.label.ifBlank { "加密证件照" }) },
            text = {
                if (previewBmp != null) {
                    Image(
                        bitmap = previewBmp.asImageBitmap(),
                        contentDescription = currentPreview.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Text("图片解密中或已丢失")
                }
            },
            confirmButton = {
                Button(
                    enabled = previewBmp != null,
                    onClick = { showWatermarkDialog = true }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("加水印分享")
                }
            },
            dismissButton = {
                TextButton(onClick = { previewAttachment = null }) {
                    Text("关闭")
                }
            }
        )
    }

    if (showWatermarkDialog && currentPreview != null) {
        val targetBmp = attachmentBitmaps[currentPreview.id]
        AlertDialog(
            onDismissRequest = { showWatermarkDialog = false },
            title = { Text("添加防盗用斜向水印") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "导出前将自动平铺斜向水印，原图仍安全加密保留在本地。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = watermarkText,
                        onValueChange = { watermarkText = it },
                        label = { Text("自定义水印文字") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = targetBmp != null,
                    onClick = {
                        if (targetBmp != null) {
                            val res = WatermarkExporter.shareWatermarkedBitmap(
                                context = context,
                                source = targetBmp,
                                watermarkText = watermarkText
                            )
                            res.onFailure {
                                onNotify("分享失败：${it.message ?: "未知错误"}")
                            }
                        }
                        showWatermarkDialog = false
                        previewAttachment = null
                    }
                ) {
                    Text("生成并分享")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWatermarkDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("移入回收站？") },
            text = { Text("「${item.title}」将移入回收站并保留 30 天，期间可随时在设置 -> 回收站中恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("移入回收站", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun LiveTotpCard(
    secret: String,
    onCopyCode: (String) -> Unit
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    androidx.compose.runtime.LaunchedEffect(secret) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            kotlinx.coroutines.delay(500L)
        }
    }

    val totpResult = remember(secret, nowMillis / 1000L) {
        com.koining.cardpocket.security.TotpGenerator.generateCode(secret, nowMillis)
    }

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        tintColor = MaterialTheme.colorScheme.primary,
        elevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            totpResult.onSuccess { totp ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "两步验证动态码 (TOTP)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = totp.formattedCode,
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${totp.remainingSeconds}s",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = FontFamily.Monospace,
                            color = if (totp.remainingSeconds <= 5) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                        IconButton(onClick = { onCopyCode(totp.code) }) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "复制动态码",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { totp.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = if (totp.remainingSeconds <= 5) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }.onFailure {
                Text(
                    text = "TOTP 密钥格式无效，请检查 Base32 密钥或 otpauth:// 链接",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun DetailSectionCard(content: @Composable () -> Unit) {
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun DetailFieldRow(
    label: String,
    value: String,
    isSensitive: Boolean = false,
    isRevealed: Boolean = true,
    onToggleReveal: (() -> Unit)? = null,
    onCopy: (() -> Unit)? = null,
    monospace: Boolean = false,
    badgeText: String? = null,
    badgeColor: Color? = null
) {
    val shownText = if (isSensitive && !isRevealed) {
        PasswordUtils.maskSecret(value)
    } else {
        value
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (badgeText != null && badgeColor != null) {
                    Surface(
                        color = badgeColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = shownText.ifBlank { "-" },
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                fontWeight = FontWeight.Medium
            )
        }

        if (isSensitive && onToggleReveal != null) {
            IconButton(onClick = onToggleReveal) {
                Icon(
                    imageVector = if (isRevealed) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (isRevealed) "隐藏" else "显示",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (onCopy != null && value.isNotBlank()) {
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "复制",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
