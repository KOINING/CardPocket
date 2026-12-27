package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.AccountData
import com.koining.cardpocket.data.BankCardData
import com.koining.cardpocket.data.CardColorTheme
import com.koining.cardpocket.data.CustomCardData
import com.koining.cardpocket.data.CustomField
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.VaultItem
import com.koining.cardpocket.security.PasswordGeneratorConfig
import com.koining.cardpocket.security.PasswordUtils
import com.koining.cardpocket.ui.components.BankCardVisual
import com.koining.cardpocket.ui.theme.cardGradientColors
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditItemScreen(
    existingItem: VaultItem?,
    defaultType: ItemType,
    onBack: () -> Unit,
    onSave: (VaultItem) -> Unit
) {
    val isEditing = existingItem != null
    val itemType = existingItem?.type ?: defaultType

    var title by remember { mutableStateOf(existingItem?.title.orEmpty()) }
    var tagsText by remember { mutableStateOf(existingItem?.tags?.joinToString(", ").orEmpty()) }
    var notes by remember { mutableStateOf(existingItem?.notes.orEmpty()) }
    var isFavorite by remember { mutableStateOf(existingItem?.isFavorite ?: false) }

    // Bank Card states
    var bankName by remember { mutableStateOf(existingItem?.bankCard?.bankName.orEmpty()) }
    var cardCategory by remember { mutableStateOf(existingItem?.bankCard?.cardCategory ?: "储蓄卡") }
    var cardNumber by remember { mutableStateOf(existingItem?.bankCard?.cardNumber.orEmpty()) }
    var holderName by remember { mutableStateOf(existingItem?.bankCard?.holderName.orEmpty()) }
    var expiryDate by remember { mutableStateOf(existingItem?.bankCard?.expiryDate.orEmpty()) }
    var cvv by remember { mutableStateOf(existingItem?.bankCard?.cvv.orEmpty()) }
    var pin by remember { mutableStateOf(existingItem?.bankCard?.pin.orEmpty()) }
    var billingDay by remember { mutableStateOf(existingItem?.bankCard?.billingDay.orEmpty()) }
    var repaymentDay by remember { mutableStateOf(existingItem?.bankCard?.repaymentDay.orEmpty()) }
    var colorTheme by remember { mutableStateOf(existingItem?.bankCard?.colorTheme ?: CardColorTheme.SAPPHIRE) }

    // Account states
    var serviceName by remember { mutableStateOf(existingItem?.account?.serviceName.orEmpty()) }
    var websiteUrl by remember { mutableStateOf(existingItem?.account?.websiteUrl.orEmpty()) }
    var username by remember { mutableStateOf(existingItem?.account?.username.orEmpty()) }
    var email by remember { mutableStateOf(existingItem?.account?.email.orEmpty()) }
    var phone by remember { mutableStateOf(existingItem?.account?.phone.orEmpty()) }
    var password by remember { mutableStateOf(existingItem?.account?.password.orEmpty()) }
    var totpSecret by remember { mutableStateOf(existingItem?.account?.totpSecret.orEmpty()) }
    var recoveryNote by remember { mutableStateOf(existingItem?.account?.recoveryNote.orEmpty()) }
    var showAccountPassword by remember { mutableStateOf(false) }
    var showGeneratorDialog by remember { mutableStateOf(false) }

    // Custom Card states
    var customCategory by remember { mutableStateOf(existingItem?.customCard?.categoryLabel ?: "身份证/证件") }
    var identifierNumber by remember { mutableStateOf(existingItem?.customCard?.identifierNumber.orEmpty()) }
    val customFields = remember {
        mutableStateListOf<CustomField>().apply {
            val existing = existingItem?.customCard?.fields.orEmpty()
            if (existing.isNotEmpty()) {
                addAll(existing)
            } else if (itemType == ItemType.CUSTOM_CARD) {
                add(CustomField(label = "字段名称", value = "", isSensitive = false))
            }
        }
    }

    var validationError by remember { mutableStateOf<String?>(null) }

    fun saveNow() {
        val resolvedTitle = title.trim().ifBlank {
            when (itemType) {
                ItemType.BANK_CARD -> bankName.trim()
                ItemType.ACCOUNT -> serviceName.trim()
                ItemType.CUSTOM_CARD -> customCategory.trim()
            }
        }
        if (resolvedTitle.isBlank()) {
            validationError = "请填写卡片标题或名称"
            return
        }

        val parsedTags = tagsText
            .split(",", "，", " ")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val subtitle = when (itemType) {
            ItemType.BANK_CARD -> listOf(bankName.trim(), cardCategory.trim())
                .filter { it.isNotEmpty() }
                .joinToString(" · ")
            ItemType.ACCOUNT -> username.trim().ifBlank { email.trim() }
            ItemType.CUSTOM_CARD -> customCategory.trim()
        }

        val resultItem = VaultItem(
            id = existingItem?.id ?: UUID.randomUUID().toString(),
            type = itemType,
            title = resolvedTitle,
            subtitle = subtitle,
            tags = parsedTags,
            isFavorite = isFavorite,
            notes = notes.trim(),
            bankCard = if (itemType == ItemType.BANK_CARD) {
                BankCardData(
                    bankName = bankName.trim(),
                    cardCategory = cardCategory.trim(),
                    cardNumber = PasswordUtils.normalizeCardNumber(cardNumber).ifBlank { cardNumber.trim() },
                    holderName = holderName.trim(),
                    expiryDate = expiryDate.trim(),
                    cvv = cvv.trim(),
                    pin = pin.trim(),
                    billingDay = billingDay.trim(),
                    repaymentDay = repaymentDay.trim(),
                    colorTheme = colorTheme
                )
            } else null,
            account = if (itemType == ItemType.ACCOUNT) {
                AccountData(
                    serviceName = serviceName.trim(),
                    websiteUrl = websiteUrl.trim(),
                    username = username.trim(),
                    email = email.trim(),
                    phone = phone.trim(),
                    password = password,
                    totpSecret = totpSecret.trim(),
                    recoveryNote = recoveryNote.trim()
                )
            } else null,
            customCard = if (itemType == ItemType.CUSTOM_CARD) {
                CustomCardData(
                    categoryLabel = customCategory.trim(),
                    identifierNumber = identifierNumber.trim(),
                    fields = customFields.filter { it.label.isNotBlank() || it.value.isNotBlank() }
                )
            } else null,
            createdAt = existingItem?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        onSave(resultItem)
    }

    com.koining.cardpocket.ui.components.ColorOs17AmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            com.koining.cardpocket.ui.components.FloatingIslandTopBar(
                title = if (isEditing) "编辑${itemType.displayName}" else "新增${itemType.displayName}",
                onBack = onBack,
                actions = {
                    com.koining.cardpocket.ui.components.LiquidGlassCard(
                        shape = CircleShape,
                        tintColor = MaterialTheme.colorScheme.primary,
                        elevation = 6.dp,
                        onClick = { saveNow() }
                    ) {
                        Text(
                            text = "保存",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            if (!validationError.isNullOrBlank()) {
                Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            when (itemType) {
                ItemType.BANK_CARD -> {
                    BankCardVisual(
                        title = title.ifBlank { "银行卡预览" },
                        bankCard = BankCardData(
                            bankName = bankName.ifBlank { "发卡银行" },
                            cardCategory = cardCategory,
                            cardNumber = cardNumber,
                            holderName = holderName,
                            expiryDate = expiryDate,
                            colorTheme = colorTheme
                        ),
                        isFavorite = isFavorite,
                        revealNumber = true
                    )

                    Text(
                        text = "卡面配色",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CardColorTheme.entries.forEach { theme ->
                            val selected = colorTheme == theme
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(cardGradientColors(theme)))
                                    .border(
                                        width = if (selected) 3.dp else 0.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { colorTheme = theme },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = theme.displayName,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("卡片名称（如：招行工资卡）*") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bankName,
                        onValueChange = { bankName = it },
                        label = { Text("发卡银行（如：招商银行）") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("储蓄卡", "信用卡", "联名卡").forEach { cat ->
                            FilterChip(
                                selected = cardCategory == cat,
                                onClick = { cardCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = { cardNumber = it },
                        label = { Text("银行卡号") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = holderName,
                        onValueChange = { holderName = it },
                        label = { Text("持卡人姓名") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = { expiryDate = it },
                            label = { Text("有效期 (MM/YY)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cvv,
                            onValueChange = { cvv = it },
                            label = { Text("安全码 (CVV)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it },
                        label = { Text("交易/查询密码（加密保存）") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (cardCategory == "信用卡") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = billingDay,
                                onValueChange = { billingDay = it },
                                label = { Text("账单日（如 15日）") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = repaymentDay,
                                onValueChange = { repaymentDay = it },
                                label = { Text("还款日（如 05日）") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                ItemType.ACCOUNT -> {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("标题（如：GitHub 账号）*") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = serviceName,
                        onValueChange = { serviceName = it },
                        label = { Text("应用或网站名称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("用户名 / 登录账号") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("登录密码") },
                        singleLine = true,
                        visualTransformation = if (showAccountPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Row {
                                IconButton(onClick = { showGeneratorDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = "生成强密码",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { showAccountPassword = !showAccountPassword }) {
                                    Icon(
                                        imageVector = if (showAccountPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = "切换显示"
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = totpSecret,
                        onValueChange = { totpSecret = it },
                        label = { Text("两步验证密钥 (TOTP Secret 或 otpauth://)") },
                        supportingText = {
                            if (totpSecret.isNotBlank()) {
                                val preview = com.koining.cardpocket.security.TotpGenerator.generateCode(totpSecret)
                                preview.onSuccess {
                                    Text("有效密钥 · 当前动态码：${it.formattedCode}")
                                }.onFailure {
                                    Text(
                                        text = "密钥格式无效（需要 Base32 密钥或 otpauth:// 链接）",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else {
                                Text("可选：绑定后详情页将每 30 秒自动生成 6 位动态验证码")
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("绑定邮箱") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("绑定手机号") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = websiteUrl,
                        onValueChange = { websiteUrl = it },
                        label = { Text("网站地址 (URL)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = recoveryNote,
                        onValueChange = { recoveryNote = it },
                        label = { Text("安全问题 / 2FA 恢复码") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ItemType.CUSTOM_CARD -> {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("卡片标题（如：身份证 / 家庭 Wi-Fi）*") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("身份证/证件", "会员卡", "安全笔记", "Wi-Fi").forEach { cat ->
                            FilterChip(
                                selected = customCategory == cat,
                                onClick = { customCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customCategory,
                        onValueChange = { customCategory = it },
                        label = { Text("自定义分类名称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = identifierNumber,
                        onValueChange = { identifierNumber = it },
                        label = { Text("主编号 / 证件号 / 卡号") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "自定义字段",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedButton(
                            onClick = {
                                customFields.add(CustomField(label = "", value = "", isSensitive = false))
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("添加字段")
                        }
                    }

                    customFields.forEachIndexed { idx, field ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = field.label,
                                        onValueChange = { customFields[idx] = field.copy(label = it) },
                                        label = { Text("字段名") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { customFields.removeAt(idx) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "删除字段",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = field.value,
                                    onValueChange = { customFields[idx] = field.copy(value = it) },
                                    label = { Text("字段内容") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "敏感字段（默认遮罩隐藏）",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Switch(
                                        checked = field.isSensitive,
                                        onCheckedChange = {
                                            customFields[idx] = field.copy(isSensitive = it)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Common fields: Tags, Favorite, Notes
            OutlinedTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                label = { Text("标签（逗号或空格分隔，如：常用, 工作）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "收藏置顶此卡片",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = isFavorite,
                    onCheckedChange = { isFavorite = it }
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("备注信息") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            com.koining.cardpocket.ui.components.LiquidGlassPrimaryButton(
                text = "加密保存",
                onClick = { saveNow() },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))
        }
        }
    }

    if (showGeneratorDialog) {
        PasswordGeneratorDialog(
            onDismiss = { showGeneratorDialog = false },
            onApply = { generated ->
                password = generated
                showAccountPassword = true
                showGeneratorDialog = false
            }
        )
    }
}

@Composable
private fun PasswordGeneratorDialog(
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    var length by remember { mutableFloatStateOf(16f) }
    var upper by remember { mutableStateOf(true) }
    var lower by remember { mutableStateOf(true) }
    var digits by remember { mutableStateOf(true) }
    var symbols by remember { mutableStateOf(true) }
    var excludeAmbiguous by remember { mutableStateOf(true) }

    fun regenerate(): String = PasswordUtils.generatePassword(
        PasswordGeneratorConfig(
            length = length.toInt(),
            includeUppercase = upper,
            includeLowercase = lower,
            includeDigits = digits,
            includeSymbols = symbols,
            excludeAmbiguous = excludeAmbiguous
        )
    )

    var preview by remember { mutableStateOf(regenerate()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("随机强密码生成器") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = preview,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { preview = regenerate() }) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "重新生成"
                            )
                        }
                    }
                }

                Text(
                    text = "密码长度：${length.toInt()} 位（强度：${PasswordUtils.evaluateStrength(preview).label}）",
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = length,
                    onValueChange = {
                        length = it
                        preview = regenerate()
                    },
                    valueRange = 8f..32f,
                    steps = 23
                )

                GeneratorOptionRow("包含大写字母 (A-Z)", upper) { upper = it; preview = regenerate() }
                GeneratorOptionRow("包含小写字母 (a-z)", lower) { lower = it; preview = regenerate() }
                GeneratorOptionRow("包含数字 (0-9)", digits) { digits = it; preview = regenerate() }
                GeneratorOptionRow("包含特殊符号 (!@#...)", symbols) { symbols = it; preview = regenerate() }
                GeneratorOptionRow("排除易混淆字符 (0/O/1/l/I)", excludeAmbiguous) {
                    excludeAmbiguous = it; preview = regenerate()
                }
            }
        },
        confirmButton = {
            Button(onClick = { onApply(preview) }) {
                Text("使用此密码")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun GeneratorOptionRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}
