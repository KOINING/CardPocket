package com.koining.cardpocket.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.AccountData
import com.koining.cardpocket.data.AttachmentMeta
import com.koining.cardpocket.data.BankCardData
import com.koining.cardpocket.data.CardColorTheme
import com.koining.cardpocket.data.CustomCardData
import com.koining.cardpocket.data.CustomField
import com.koining.cardpocket.data.GoogleAccountData
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.VaultItem
import com.koining.cardpocket.security.BankBinDatabase
import com.koining.cardpocket.security.OcrCardParser
import com.koining.cardpocket.security.OnDeviceOcrScanner
import com.koining.cardpocket.security.PasswordGeneratorConfig
import com.koining.cardpocket.security.PasswordUtils
import com.koining.cardpocket.ui.components.BankCardVisual
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.FloatingGlassTextButton
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.bleedHorizontal
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.theme.cardGradientColors
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditItemScreen(
    existingItem: VaultItem?,
    defaultType: ItemType,
    onBack: () -> Unit,
    onSave: (VaultItem) -> Unit,
    onSaveAttachment: (Bitmap, String, (AttachmentMeta) -> Unit) -> Unit = { _, _, _ -> },
    onLoadAttachment: (String, (Bitmap?) -> Unit) -> Unit = { _, _ -> },
    onDeleteAttachment: (String) -> Unit = {},
    onNotify: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val isEditing = existingItem != null
    val itemType = existingItem?.type ?: defaultType

    var title by remember { mutableStateOf(existingItem?.title.orEmpty()) }
    var tagsText by remember { mutableStateOf(existingItem?.tags?.joinToString(", ").orEmpty()) }
    var notes by remember { mutableStateOf(existingItem?.notes.orEmpty()) }
    var isFavorite by remember { mutableStateOf(existingItem?.isFavorite ?: false) }

    // Bank Card states
    var bankName by remember { mutableStateOf(existingItem?.bankCard?.bankName.orEmpty()) }
    var cardCategory by remember { mutableStateOf(existingItem?.bankCard?.cardCategory ?: "储蓄卡") }
    var cardNetwork by remember { mutableStateOf(existingItem?.bankCard?.cardNetwork.orEmpty()) }
    var cardNumber by remember { mutableStateOf(existingItem?.bankCard?.cardNumber.orEmpty()) }
    var holderName by remember { mutableStateOf(existingItem?.bankCard?.holderName.orEmpty()) }
    var expiryDate by remember { mutableStateOf(existingItem?.bankCard?.expiryDate.orEmpty()) }
    var cvv by remember { mutableStateOf(existingItem?.bankCard?.cvv.orEmpty()) }
    var pin by remember { mutableStateOf(existingItem?.bankCard?.pin.orEmpty()) }
    var billingDay by remember { mutableStateOf(existingItem?.bankCard?.billingDay.orEmpty()) }
    var repaymentDay by remember { mutableStateOf(existingItem?.bankCard?.repaymentDay.orEmpty()) }
    var colorTheme by remember { mutableStateOf(existingItem?.bankCard?.colorTheme ?: CardColorTheme.SAPPHIRE) }
    var lastAutoBankName by remember { mutableStateOf<String?>(null) }
    var detectedBinSummary by remember { mutableStateOf<String?>(null) }

    // Google Account states
    var googleEmail by remember { mutableStateOf(existingItem?.googleAccount?.email.orEmpty()) }
    var googlePassword by remember { mutableStateOf(existingItem?.googleAccount?.password.orEmpty()) }
    var googleRecoveryEmail by remember { mutableStateOf(existingItem?.googleAccount?.recoveryEmail.orEmpty()) }
    var googleRecoveryPhone by remember { mutableStateOf(existingItem?.googleAccount?.recoveryPhone.orEmpty()) }
    var googleRegion by remember { mutableStateOf(existingItem?.googleAccount?.region ?: "美区") }
    var googlePurpose by remember { mutableStateOf(existingItem?.googleAccount?.purpose ?: "主号") }
    var googleTotpSecret by remember { mutableStateOf(existingItem?.googleAccount?.totpSecret.orEmpty()) }
    var googleBackupCodes by remember { mutableStateOf(existingItem?.googleAccount?.backupCodes.orEmpty()) }
    var showGooglePassword by remember { mutableStateOf(false) }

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

    // Encrypted photo attachments
    val attachments = remember {
        mutableStateListOf<AttachmentMeta>().apply {
            addAll(existingItem?.attachments.orEmpty())
        }
    }
    val attachmentBitmaps = remember { mutableStateMapOf<String, Bitmap?>() }

    LaunchedEffect(attachments.size) {
        attachments.forEach { meta ->
            if (!attachmentBitmaps.containsKey(meta.id)) {
                onLoadAttachment(meta.id) { bmp ->
                    attachmentBitmaps[meta.id] = bmp
                }
            }
        }
    }

    var isOcrProcessing by remember { mutableStateOf(false) }
    var pendingOcrFilePath by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    fun applyBinLookup(rawNumber: String) {
        val info = BankBinDatabase.lookup(rawNumber)
        if (info != null) {
            if (info.bankName.isNotBlank() && (bankName.isBlank() || bankName == lastAutoBankName)) {
                bankName = info.bankName
                lastAutoBankName = info.bankName
            }
            if (info.cardNetwork.isNotBlank()) {
                cardNetwork = info.cardNetwork
            }
            cardCategory = info.cardCategory
            colorTheme = info.suggestedTheme
            detectedBinSummary = listOf(info.bankName, info.cardNetwork, info.cardCategory)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
        } else {
            detectedBinSummary = null
        }
    }

    val ocrCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val filePath = pendingOcrFilePath
        pendingOcrFilePath = null
        val tempFile = filePath?.let { java.io.File(it) }
        if (!success || tempFile == null || !tempFile.exists()) {
            runCatching { tempFile?.delete() }
            return@rememberLauncherForActivityResult
        }
        val bitmap = OnDeviceOcrScanner.loadFullResBitmap(tempFile, maxDim = 1800)
        // Immediately remove plaintext camera capture from cache after decoding into memory.
        runCatching { tempFile.delete() }
        if (bitmap == null) {
            onNotify("无法读取拍摄照片，请重试")
            return@rememberLauncherForActivityResult
        }
        isOcrProcessing = true
        when (itemType) {
            ItemType.BANK_CARD -> {
                val dominantTheme = OnDeviceOcrScanner.extractDominantTheme(bitmap)
                OnDeviceOcrScanner.recognizeBankCardDual(
                    bitmap = bitmap,
                    onSuccess = { rawText ->
                        isOcrProcessing = false
                        val parsed = OcrCardParser.parseBankCard(
                            rawText = rawText,
                            dominantTheme = dominantTheme,
                            isBackSide = null
                        )
                        val existingDigits = PasswordUtils.normalizeCardNumber(cardNumber)
                        val existingIsValid = existingDigits.length in 15..19 && OcrCardParser.isValidLuhn(existingDigits)
                        val shouldUpdateCardNumber = parsed.cardNumber.isNotBlank() && (
                            parsed.isCardNumberLuhnValid || !existingIsValid
                            )
                        if (shouldUpdateCardNumber) {
                            cardNumber = parsed.cardNumber
                            applyBinLookup(parsed.cardNumber)
                        }
                        if (parsed.bankName.isNotBlank() && (bankName.isBlank() || bankName == lastAutoBankName)) {
                            bankName = parsed.bankName
                            lastAutoBankName = parsed.bankName
                        }
                        if (parsed.cardNetwork.isNotBlank() && (cardNetwork.isBlank() || parsed.binInfo == null)) {
                            cardNetwork = parsed.cardNetwork
                        }
                        if (parsed.cardCategory.isNotBlank() && parsed.binInfo == null) {
                            cardCategory = parsed.cardCategory
                        }
                        if (parsed.expiryDate.isNotBlank()) {
                            expiryDate = parsed.expiryDate
                        }
                        if (parsed.cvv.isNotBlank()) {
                            cvv = parsed.cvv
                        }
                        if (parsed.holderName.isNotBlank()) {
                            holderName = parsed.holderName
                        }
                        if (!parsed.isLikelyBackSide && parsed.suggestedTheme != null) {
                            colorTheme = parsed.suggestedTheme
                        }
                        if (!parsed.hasAnyRecognizedField()) {
                            onNotify("未识别到清晰卡片信息，请对准卡面重试")
                        } else {
                            onNotify("银行卡已识别")
                        }
                    },
                    onError = { err ->
                        isOcrProcessing = false
                        onNotify(err)
                    }
                )
            }

            ItemType.CUSTOM_CARD -> {
                OnDeviceOcrScanner.recognizeText(
                    bitmap = bitmap,
                    onSuccess = { rawText ->
                        isOcrProcessing = false
                        val parsed = OcrCardParser.parseChinaIdCard(rawText)
                        if (parsed.idNumber.isNotBlank()) {
                            identifierNumber = parsed.idNumber
                            if (title.isBlank()) title = "居民身份证"
                        }
                        if (parsed.holderName.isNotBlank()) {
                            val nameIdx = customFields.indexOfFirst { it.label == "姓名" }
                            if (nameIdx >= 0) {
                                customFields[nameIdx] = customFields[nameIdx].copy(value = parsed.holderName)
                            } else {
                                customFields.add(0, CustomField(label = "姓名", value = parsed.holderName, isSensitive = false))
                            }
                        }
                        if (parsed.idNumber.isBlank() && parsed.holderName.isBlank()) {
                            onNotify("未识别到证件号，请调整角度重试")
                        } else {
                            onNotify("离线证件识别成功")
                        }
                    },
                    onError = { err ->
                        isOcrProcessing = false
                        onNotify(err)
                    }
                )
            }

            ItemType.ACCOUNT, ItemType.GOOGLE_ACCOUNT -> {
                isOcrProcessing = false
            }
        }
    }

    fun launchOcrCamera() {
        if (isOcrProcessing) return
        val dir = java.io.File(context.cacheDir, "ocr_temp").apply { mkdirs() }
        val tempFile = java.io.File(dir, "scan_${System.currentTimeMillis()}.jpg")
        pendingOcrFilePath = tempFile.absolutePath
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        ocrCameraLauncher.launch(uri)
    }

    var pendingQrFilePath by remember { mutableStateOf<String?>(null) }
    val totpQrCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingQrFilePath
        pendingQrFilePath = null
        val file = path?.let { java.io.File(it) }
        if (!success || file == null || !file.exists()) {
            runCatching { file?.delete() }
            return@rememberLauncherForActivityResult
        }
        val bitmap = try {
            OnDeviceOcrScanner.loadFullResBitmap(file, maxDim = 1800)
        } finally {
            runCatching { file.delete() }
        }
        if (bitmap == null) {
            onNotify("无法读取二维码图片，请重试")
            return@rememberLauncherForActivityResult
        }
        val rawQr = runCatching { decodeQrFromBitmap(bitmap) }.getOrNull()
        val parsed = com.koining.cardpocket.security.TotpQrParser.parse(rawQr)
        if (parsed != null) {
            if (itemType == ItemType.GOOGLE_ACCOUNT) {
                googleTotpSecret = parsed.secret
            } else {
                totpSecret = parsed.secret
            }
            onNotify("已导入 2FA 动态码密钥")
        } else {
            onNotify("未识别到有效的 TOTP 二维码")
        }
    }

    fun launchTotpQrCamera() {
        val dir = java.io.File(context.cacheDir, "ocr_temp").apply { mkdirs() }
        val tempFile = java.io.File(dir, "qr_${System.currentTimeMillis()}.jpg")
        pendingQrFilePath = tempFile.absolutePath
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        totpQrCameraLauncher.launch(uri)
    }

    val photoCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap == null) return@rememberLauncherForActivityResult
        val label = "证件照 ${attachments.size + 1}"
        onSaveAttachment(bitmap, label) { meta ->
            attachments.add(meta)
            attachmentBitmaps[meta.id] = bitmap
        }
    }

    val photoGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val bmp = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
        if (bmp == null) {
            onNotify("无法读取所选图片")
            return@rememberLauncherForActivityResult
        }
        val label = "附件 ${attachments.size + 1}"
        onSaveAttachment(bmp, label) { meta ->
            attachments.add(meta)
            attachmentBitmaps[meta.id] = bmp
        }
    }

    fun saveNow() {
        val resolvedTitle = title.trim()
        if (resolvedTitle.isBlank()) {
            validationError = when (itemType) {
                ItemType.BANK_CARD -> "请填写「卡片名称」"
                ItemType.GOOGLE_ACCOUNT -> "请填写「账号备注名」"
                ItemType.ACCOUNT -> "请填写「标题」"
                ItemType.CUSTOM_CARD -> "请填写「卡片标题」"
            }
            return
        }

        val parsedTags = tagsText
            .split(",", "，", " ")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val subtitle = when (itemType) {
            ItemType.BANK_CARD -> listOf(bankName.trim(), cardNetwork.trim(), cardCategory.trim())
                .filter { it.isNotEmpty() }
                .joinToString(" · ")
            ItemType.GOOGLE_ACCOUNT -> listOf(googleEmail.trim(), googleRegion.trim(), googlePurpose.trim())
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
                    cardNetwork = cardNetwork.trim(),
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
            googleAccount = if (itemType == ItemType.GOOGLE_ACCOUNT) {
                GoogleAccountData(
                    email = googleEmail.trim(),
                    password = googlePassword,
                    recoveryEmail = googleRecoveryEmail.trim(),
                    recoveryPhone = googleRecoveryPhone.trim(),
                    region = googleRegion.trim(),
                    purpose = googlePurpose.trim(),
                    totpSecret = googleTotpSecret.trim(),
                    backupCodes = googleBackupCodes.trim()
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
            attachments = attachments.toList(),
            createdAt = existingItem?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        onSave(resultItem)
    }

    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    com.koining.cardpocket.ui.components.LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            modifier = Modifier.imePadding(),
            topBar = {
                CollapsingBlurTopBar(
                    title = if (isEditing) "编辑${itemType.displayName}" else "新增${itemType.displayName}",
                    scrollFraction = scrollFraction,
                    onBack = onBack,
                    actions = {
                        FloatingGlassTextButton(
                            text = "保存",
                            height = 44.dp,
                            onClick = { saveNow() }
                        )
                    }
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .statusBarsPadding()
                        .height(62.dp)
                )

            when (itemType) {
                ItemType.BANK_CARD -> {
                    BankCardVisual(
                        title = title.ifBlank { "银行卡预览" },
                        bankCard = BankCardData(
                            bankName = bankName.ifBlank { "发卡银行" },
                            cardCategory = cardCategory,
                            cardNetwork = cardNetwork,
                            cardNumber = cardNumber,
                            holderName = holderName,
                            expiryDate = expiryDate,
                            colorTheme = colorTheme
                        ),
                        isFavorite = isFavorite,
                        revealNumber = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "卡面配色",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                        com.koining.cardpocket.ui.components.LuminousPillButton(
                            text = if (isOcrProcessing) "识别中..." else "拍照识别卡片",
                            leadingIcon = Icons.Filled.DocumentScanner,
                            height = 40.dp,
                            onClick = { launchOcrCamera() }
                        )
                    }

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
                                    .luminousContourGlow(
                                        shape = CircleShape,
                                        isDark = true,
                                        intensity = if (selected) 1.35f else 0.7f,
                                        strokeWidth = 1.2.dp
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

                    LuminousFormField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("卡片名称（如：招行工资卡）*") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LuminousFormField(
                        value = cardNumber,
                        onValueChange = { newVal ->
                            cardNumber = newVal
                            applyBinLookup(newVal)
                        },
                        label = { Text("银行卡号（输入前 6 位自动离线识别银行）") },
                        supportingText = {
                            if (!detectedBinSummary.isNullOrBlank()) {
                                Text(
                                    text = "已离线识别：$detectedBinSummary",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else if (cardNetwork.isNotBlank()) {
                                Text(text = "卡组织：$cardNetwork")
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    LuminousFormField(
                        value = bankName,
                        onValueChange = { bankName = it },
                        label = { Text("发卡银行（如：招商银行）") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("储蓄卡", "信用卡", "联名卡").forEach { cat ->
                            com.koining.cardpocket.ui.components.LiquidGlassChip(
                                label = cat,
                                selected = cardCategory == cat,
                                onClick = { cardCategory = cat }
                            )
                        }
                    }

                    LuminousFormField(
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
                        LuminousFormField(
                            value = expiryDate,
                            onValueChange = { expiryDate = it },
                            label = { Text("有效期 (MM/YY)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        LuminousFormField(
                            value = cvv,
                            onValueChange = { cvv = it },
                            label = { Text("安全码 (CVV)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    LuminousFormField(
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
                            LuminousFormField(
                                value = billingDay,
                                onValueChange = { billingDay = it },
                                label = { Text("账单日（如 15日）") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            LuminousFormField(
                                value = repaymentDay,
                                onValueChange = { repaymentDay = it },
                                label = { Text("还款日（如 05日）") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                ItemType.GOOGLE_ACCOUNT -> {
                    LuminousFormField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("账号备注名（如：Google 美区主号）*") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = googleEmail,
                        onValueChange = { googleEmail = it },
                        label = { Text("Gmail 邮箱（如 name@gmail.com）") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = googlePassword,
                        onValueChange = { googlePassword = it },
                        label = { Text("登录密码") },
                        singleLine = true,
                        visualTransformation = if (showGooglePassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Row {
                                IconButton(onClick = { showGeneratorDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Filled.Casino,
                                        contentDescription = "生成强密码",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { showGooglePassword = !showGooglePassword }) {
                                    Icon(
                                        imageVector = if (showGooglePassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = "切换显示"
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "账号地区",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier
                            .bleedHorizontal(16.dp)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("美区", "日区", "港区", "新加坡", "英国", "土耳其", "其他").forEach { r ->
                            com.koining.cardpocket.ui.components.LiquidGlassChip(
                                label = r,
                                selected = googleRegion == r,
                                onClick = { googleRegion = r }
                            )
                        }
                    }

                    Text(
                        text = "账号用途",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier
                            .bleedHorizontal(16.dp)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("主号", "AI 专用", "Play 商店", "工作", "备用").forEach { p ->
                            com.koining.cardpocket.ui.components.LiquidGlassChip(
                                label = p,
                                selected = googlePurpose == p,
                                onClick = { googlePurpose = p }
                            )
                        }
                    }

                    LuminousFormField(
                        value = googleRecoveryEmail,
                        onValueChange = { googleRecoveryEmail = it },
                        label = { Text("辅助邮箱（用于找回账号）") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = googleRecoveryPhone,
                        onValueChange = { googleRecoveryPhone = it },
                        label = { Text("绑定手机号") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = googleTotpSecret,
                        onValueChange = { googleTotpSecret = it },
                        label = { Text("2FA 两步验证密钥 (TOTP Secret 或 otpauth://)") },
                        supportingText = {
                            if (googleTotpSecret.isNotBlank()) {
                                val preview = com.koining.cardpocket.security.TotpGenerator.generateCode(googleTotpSecret)
                                preview.onSuccess {
                                    Text("有效密钥 · 当前动态码：${it.formattedCode}")
                                }.onFailure {
                                    Text(
                                        text = "密钥格式无效（需要 Base32 密钥或 otpauth:// 链接）",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else {
                                Text("绑定后自动同步至底部「动态码」Tab，每 30 秒生成 6 位验证码")
                            }
                        },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { launchTotpQrCamera() }) {
                                Icon(
                                    imageVector = Icons.Filled.QrCodeScanner,
                                    contentDescription = "扫码导入 TOTP 密钥",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = googleBackupCodes,
                        onValueChange = { googleBackupCodes = it },
                        label = { Text("8 位备用恢复码 (Google Backup Codes)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ItemType.ACCOUNT -> {
                    LuminousFormField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("标题（如：GitHub 账号）*") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = serviceName,
                        onValueChange = { serviceName = it },
                        label = { Text("应用或网站名称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("用户名 / 登录账号") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("登录密码") },
                        singleLine = true,
                        visualTransformation = if (showAccountPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Row {
                                IconButton(onClick = { showGeneratorDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Filled.Casino,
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
                    LuminousFormField(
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
                        trailingIcon = {
                            IconButton(onClick = { launchTotpQrCamera() }) {
                                Icon(
                                    imageVector = Icons.Filled.QrCodeScanner,
                                    contentDescription = "扫码导入 TOTP 密钥",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("绑定邮箱") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("绑定手机号") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = websiteUrl,
                        onValueChange = { websiteUrl = it },
                        label = { Text("网站地址 (URL)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
                        value = recoveryNote,
                        onValueChange = { recoveryNote = it },
                        label = { Text("安全问题 / 2FA 恢复码") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ItemType.CUSTOM_CARD -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "证件与自定义信息",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                        com.koining.cardpocket.ui.components.LuminousPillButton(
                            text = if (isOcrProcessing) "识别中..." else "拍照识别证件",
                            leadingIcon = Icons.Filled.DocumentScanner,
                            height = 40.dp,
                            onClick = { launchOcrCamera() }
                        )
                    }
                    LuminousFormField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("卡片标题（如：身份证 / 家庭 Wi-Fi）*") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .bleedHorizontal(16.dp)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("身份证/证件", "会员卡", "安全笔记", "Wi-Fi").forEach { cat ->
                            com.koining.cardpocket.ui.components.LiquidGlassChip(
                                label = cat,
                                selected = customCategory == cat,
                                onClick = { customCategory = cat }
                            )
                        }
                    }
                    LuminousFormField(
                        value = customCategory,
                        onValueChange = { customCategory = it },
                        label = { Text("自定义分类名称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LuminousFormField(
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
                        com.koining.cardpocket.ui.components.LuminousPillButton(
                            text = "添加字段",
                            leadingIcon = Icons.Filled.Add,
                            height = 40.dp,
                            onClick = {
                                customFields.add(CustomField(label = "", value = "", isSensitive = false))
                            }
                        )
                    }

                    customFields.forEachIndexed { idx, field ->
                        val isDarkField = com.koining.cardpocket.ui.theme.LocalIsDarkTheme.current
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            elevation = 2.dp
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "字段 ${idx + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    MaterialTheme.colorScheme.error.copy(
                                                        alpha = if (isDarkField) 0.20f else 0.10f
                                                    )
                                                )
                                                .clickable { customFields.removeAt(idx) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "删除字段",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    LuminousFormField(
                                        value = field.label,
                                        onValueChange = { customFields[idx] = field.copy(label = it) },
                                        label = { Text("字段名") },
                                        singleLine = true,
                                        onCard = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    LuminousFormField(
                                        value = field.value,
                                        onValueChange = { customFields[idx] = field.copy(value = it) },
                                        label = { Text("字段内容") },
                                        onCard = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                com.koining.cardpocket.ui.components.LuminousDivider(horizontalInset = 14.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            customFields[idx] = field.copy(isSensitive = !field.isSensitive)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "敏感字段（默认遮罩隐藏）",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    com.koining.cardpocket.ui.components.LuminousSwitch(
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

            // Encrypted Document Photos / Attachments
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                elevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "本地加密证件照 / 附件",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        com.koining.cardpocket.ui.components.LuminousPillButton(
                            text = "拍照加密",
                            leadingIcon = Icons.Filled.CameraAlt,
                            height = 44.dp,
                            showSubtleBorder = true,
                            onClick = { photoCameraLauncher.launch(null) },
                            modifier = Modifier.weight(1f)
                        )
                        com.koining.cardpocket.ui.components.LuminousPillButton(
                            text = "相册导入",
                            leadingIcon = Icons.Filled.AddPhotoAlternate,
                            height = 44.dp,
                            showSubtleBorder = true,
                            onClick = { photoGalleryLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (attachments.isNotEmpty()) {
                        val isDarkThumb = com.koining.cardpocket.ui.theme.LocalIsDarkTheme.current
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            attachments.forEach { meta ->
                                val bmp = attachmentBitmaps[meta.id]
                                Box(
                                    modifier = Modifier
                                        .size(width = 112.dp, height = 84.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .luminousContourGlow(
                                            shape = RoundedCornerShape(14.dp),
                                            isDark = isDarkThumb,
                                            intensity = 0.85f,
                                            strokeWidth = 1.dp
                                        )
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
                                            text = meta.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.62f))
                                            .clickable {
                                                attachments.remove(meta)
                                                attachmentBitmaps.remove(meta.id)
                                                onDeleteAttachment(meta.id)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "删除附件",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Common fields: Tags, Favorite, Notes
            LuminousFormField(
                value = tagsText,
                onValueChange = { tagsText = it },
                label = { Text("标签（逗号或空格分隔，如：常用, 工作）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = 2.dp,
                enableContourGlow = false
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isFavorite = !isFavorite }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "收藏置顶此卡片",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    com.koining.cardpocket.ui.components.LuminousSwitch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it }
                    )
                }
            }

            LuminousFormField(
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

    if (!validationError.isNullOrBlank()) {
        com.koining.cardpocket.ui.components.LuminousDialog(
            title = "提示",
            onDismissRequest = { validationError = null },
            confirmText = "知道了",
            onConfirm = { validationError = null },
            dismissText = ""
        ) {
            Text(
                text = validationError.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showGeneratorDialog) {
        PasswordGeneratorDialog(
            onDismiss = { showGeneratorDialog = false },
            onApply = { generated ->
                if (itemType == ItemType.GOOGLE_ACCOUNT) {
                    googlePassword = generated
                    showGooglePassword = true
                } else {
                    password = generated
                    showAccountPassword = true
                }
                showGeneratorDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PasswordGeneratorDialog(
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    val isDark = com.koining.cardpocket.ui.theme.LocalIsDarkTheme.current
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
    val strength = remember(preview) { PasswordUtils.evaluateStrength(preview) }
    val strengthColor = when (strength) {
        com.koining.cardpocket.security.PasswordStrength.WEAK -> Color(0xFFDC2626)
        com.koining.cardpocket.security.PasswordStrength.FAIR -> Color(0xFFD97706)
        com.koining.cardpocket.security.PasswordStrength.GOOD -> Color(0xFF0066FF)
        com.koining.cardpocket.security.PasswordStrength.STRONG -> Color(0xFF059669)
    }
    val cardBg = if (isDark) Color(0xFF2C2C2E) else Color.White

    com.koining.cardpocket.ui.components.LuminousDialog(
        title = "随机强密码生成器",
        onDismissRequest = onDismiss,
        confirmText = "使用此密码",
        onConfirm = { onApply(preview) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Password preview card with strength badge & circular refresh action
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = preview,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0066FF).copy(alpha = 0.12f))
                            .clickable { preview = regenerate() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "重新生成",
                            tint = Color(0xFF0066FF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(strengthColor)
                    )
                    Text(
                        text = "强度：${strength.label}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = strengthColor
                    )
                }
            }

            // Sleek continuous-style length slider (no stepped tick dots, round elevated thumb)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "密码长度",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${length.toInt()} 位",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0066FF),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF0066FF).copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                val sliderInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                val sliderPressed by sliderInteraction.collectIsPressedAsState()
                val sliderDragged by sliderInteraction.collectIsDraggedAsState()
                val thumbScale by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (sliderPressed || sliderDragged) 1.28f else 1f,
                    animationSpec = androidx.compose.animation.core.spring(
                        dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                        stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                    ),
                    label = "slider_thumb_scale"
                )
                Slider(
                    value = length,
                    onValueChange = {
                        val next = kotlin.math.round(it)
                        if (next != length) {
                            length = next
                            preview = regenerate()
                        }
                    },
                    valueRange = 8f..32f,
                    interactionSource = sliderInteraction,
                    thumb = {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = thumbScale
                                    scaleY = thumbScale
                                }
                                .background(Color.White, CircleShape)
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(Color(0xFF0066FF).copy(alpha = if (sliderPressed || sliderDragged) 0.26f else 0.18f))
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0066FF))
                            )
                        }
                    },
                    track = { sliderState ->
                        val fraction = ((sliderState.value - sliderState.valueRange.start) /
                            (sliderState.valueRange.endInclusive - sliderState.valueRange.start)).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(if (isDark) Color(0xFF3A3A3C) else Color(0xFFE0E0E5))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0066FF))
                            )
                        }
                    }
                )
            }

            // Grouped white card with clean LuminousSwitch toggles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
            ) {
                GeneratorOptionRow("大写字母 (A-Z)", upper) { upper = it; preview = regenerate() }
                com.koining.cardpocket.ui.components.LuminousDivider()
                GeneratorOptionRow("小写字母 (a-z)", lower) { lower = it; preview = regenerate() }
                com.koining.cardpocket.ui.components.LuminousDivider()
                GeneratorOptionRow("数字 (0-9)", digits) { digits = it; preview = regenerate() }
                com.koining.cardpocket.ui.components.LuminousDivider()
                GeneratorOptionRow("特殊符号 (!@#...)", symbols) { symbols = it; preview = regenerate() }
                com.koining.cardpocket.ui.components.LuminousDivider()
                GeneratorOptionRow("排除易混淆 (0/O/1/l/I)", excludeAmbiguous) {
                    excludeAmbiguous = it; preview = regenerate()
                }
            }
        }
    }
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
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        com.koining.cardpocket.ui.components.LuminousSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun LuminousFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    minLines: Int = 1,
    onCard: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null
) {
    com.koining.cardpocket.ui.components.LuminousTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        singleLine = singleLine,
        minLines = minLines,
        onCard = onCard,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        supportingText = supportingText
    )
}

private fun decodeQrFromBitmap(bitmap: Bitmap): String? {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= 0 || height <= 0) return null
    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
    val source = com.google.zxing.RGBLuminanceSource(width, height, pixels)
    val reader = com.google.zxing.qrcode.QRCodeReader()
    val hints = mapOf(
        com.google.zxing.DecodeHintType.TRY_HARDER to true,
        com.google.zxing.DecodeHintType.CHARACTER_SET to "UTF-8"
    )
    return runCatching {
        reader.decode(
            com.google.zxing.BinaryBitmap(com.google.zxing.common.HybridBinarizer(source)),
            hints
        ).text
    }.recoverCatching {
        reader.reset()
        reader.decode(
            com.google.zxing.BinaryBitmap(com.google.zxing.common.GlobalHistogramBinarizer(source)),
            hints
        ).text
    }.getOrNull()
}
