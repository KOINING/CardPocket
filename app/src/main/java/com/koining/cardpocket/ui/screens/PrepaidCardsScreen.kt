package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.koining.cardpocket.R
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.PrepaidCardItem
import com.koining.cardpocket.data.PrepaidCardMode
import com.koining.cardpocket.security.ToolsCalculator
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.FloatingGlassIconButton
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassChip
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousConfirmBottomSheet
import com.koining.cardpocket.ui.components.LuminousDialog
import com.koining.cardpocket.ui.components.LuminousDivider
import com.koining.cardpocket.ui.components.LuminousPillButton
import com.koining.cardpocket.ui.components.LuminousTextField
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrepaidCardsScreen(
    cards: List<PrepaidCardItem>,
    onBack: () -> Unit,
    onSave: (PrepaidCardItem) -> Unit,
    onDelete: (String) -> Unit,
    onAdjustBalance: (id: String, delta: Double, note: String) -> Unit
) {
    val listState = rememberLazyListState()
    var editingCard by remember { mutableStateOf<PrepaidCardItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PrepaidCardItem?>(null) }
    var pendingAdjust by remember { mutableStateOf<Pair<PrepaidCardItem, Boolean>?>(null) } // Boolean: isTopUp
    var viewingHistoryCard by remember { mutableStateOf<PrepaidCardItem?>(null) }

    val scrollFraction by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 90f).coerceIn(0f, 1f)
        }
    }
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 76.dp

    val totalBalance = remember(cards) { ToolsCalculator.totalPrepaidBalance(cards) }
    val totalCounts = remember(cards) { ToolsCalculator.totalPrepaidCounts(cards) }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = if (cards.isEmpty()) 0f else scrollFraction,
            scrollSignal = { listState.firstVisibleItemIndex * 100000 + listState.firstVisibleItemScrollOffset },
            topBar = {
                CollapsingBlurTopBar(
                    title = "储值次卡",
                    scrollFraction = if (cards.isEmpty()) 0f else scrollFraction,
                    onBack = onBack,
                    actions = {
                        FloatingGlassIconButton(
                            icon = Icons.Filled.Add,
                            contentDescription = "新增储值/次卡",
                            onClick = {
                                editingCard = null
                                showEditor = true
                            }
                        )
                    }
                )
            }
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topPadding,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "summary") {
                    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PrepaidStatItem(
                                label = "储值总额",
                                value = "¥${ToolsCalculator.formatMoney(totalBalance)}",
                                color = Color(0xFF10B981)
                            )
                            PrepaidStatItem(
                                label = "剩余次数",
                                value = "$totalCounts 次",
                                color = Color(0xFF0066FF)
                            )
                            PrepaidStatItem(
                                label = "卡片数量",
                                value = "${cards.size} 张",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (cards.isEmpty()) {
                    item(key = "empty") {
                        LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "还没有记录储值卡或次卡",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "点击右上角 + 添加理发、健身、咖啡或购物卡",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(cards, key = { it.id }) { card ->
                        val ratio = if (card.initialBalance > 0.0) {
                            (card.balance / card.initialBalance).toFloat().coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val accent = if (card.mode == PrepaidCardMode.BALANCE) Color(0xFF10B981) else Color(0xFF0066FF)
                        val balanceText = if (card.mode == PrepaidCardMode.BALANCE) {
                            "¥${ToolsCalculator.formatMoney(card.balance)}"
                        } else {
                            "${card.balance.toInt()} 次"
                        }

                        LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = card.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = card.mode.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(accent.copy(alpha = 0.12f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        val sub = listOfNotNull(
                                            card.merchant.takeIf { it.isNotBlank() },
                                            card.expiryDate.takeIf { it.isNotBlank() }?.let { "有效期 $it" }
                                        ).joinToString(" · ")
                                        if (sub.isNotBlank()) {
                                            Text(
                                                text = sub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = balanceText,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(accent)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LuminousPillButton(
                                        text = if (card.mode == PrepaidCardMode.COUNT) "-1次" else "消费",
                                        leadingIcon = Icons.Filled.Remove,
                                        height = 38.dp,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (card.mode == PrepaidCardMode.COUNT) {
                                                onAdjustBalance(card.id, -1.0, "扣减 1 次")
                                            } else {
                                                pendingAdjust = card to false
                                            }
                                        }
                                    )
                                    LuminousPillButton(
                                        text = if (card.mode == PrepaidCardMode.COUNT) "+1次" else "充值",
                                        leadingIcon = Icons.Filled.Add,
                                        height = 38.dp,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (card.mode == PrepaidCardMode.COUNT) {
                                                onAdjustBalance(card.id, 1.0, "增加 1 次")
                                            } else {
                                                pendingAdjust = card to true
                                            }
                                        }
                                    )
                                    LuminousPillButton(
                                        text = "明细",
                                        leadingIcon = Icons.Filled.History,
                                        height = 38.dp,
                                        modifier = Modifier.weight(1f),
                                        onClick = { viewingHistoryCard = card }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LuminousPillButton(
                                        text = "编辑",
                                        leadingIcon = Icons.Filled.Edit,
                                        height = 36.dp,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            editingCard = card
                                            showEditor = true
                                        }
                                    )
                                    LuminousPillButton(
                                        text = "删除",
                                        leadingIcon = ImageVector.vectorResource(id = R.drawable.ic_remove_circle),
                                        textColor = MaterialTheme.colorScheme.error,
                                        height = 36.dp,
                                        modifier = Modifier.weight(1f),
                                        onClick = { pendingDelete = card }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        PrepaidCardEditorDialog(
            initial = editingCard,
            onDismiss = { showEditor = false },
            onSave = { item ->
                onSave(item)
                showEditor = false
            }
        )
    }

    pendingAdjust?.let { (card, isTopUp) ->
        AdjustBalanceDialog(
            card = card,
            isTopUp = isTopUp,
            onDismiss = { pendingAdjust = null },
            onConfirm = { amount, note ->
                val delta = if (isTopUp) amount else -amount
                onAdjustBalance(card.id, delta, note)
                pendingAdjust = null
            }
        )
    }

    viewingHistoryCard?.let { card ->
        val isDark = LocalIsDarkTheme.current
        val cardBg = if (isDark) Color(0xFF2C2C2E) else Color.White
        val formatter = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }
        LuminousDialog(
            title = "${card.name} · 变动明细",
            onDismissRequest = { viewingHistoryCard = null },
            confirmText = "关闭",
            dismissText = "",
            onConfirm = { viewingHistoryCard = null }
        ) {
            if (card.records.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .padding(vertical = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暂无消费或充值记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .verticalScroll(rememberScrollState())
                ) {
                    card.records.forEachIndexed { idx, rec ->
                        val isPlus = rec.delta > 0
                        val deltaStr = if (card.mode == PrepaidCardMode.BALANCE) {
                            "${if (isPlus) "+" else ""}¥${ToolsCalculator.formatMoney(rec.delta)}"
                        } else {
                            "${if (isPlus) "+" else ""}${rec.delta.toInt()} 次"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = rec.note.ifBlank { if (isPlus) "充值" else "消费" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = formatter.format(Date(rec.timestampMillis)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = deltaStr,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isPlus) Color(0xFF10B981) else Color(0xFFEF4444)
                            )
                        }
                        if (idx < card.records.lastIndex) {
                            LuminousDivider()
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { card ->
        LuminousConfirmBottomSheet(
            title = "删除「${card.name}」？",
            message = "删除后无法恢复，历史消费/充值明细也将一并移除。",
            confirmText = "删除",
            isDestructive = true,
            onConfirm = {
                onDelete(card.id)
                pendingDelete = null
            },
            onDismissRequest = { pendingDelete = null }
        )
    }
}

@Composable
private fun PrepaidStatItem(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PrepaidCardEditorDialog(
    initial: PrepaidCardItem?,
    onDismiss: () -> Unit,
    onSave: (PrepaidCardItem) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var merchant by remember { mutableStateOf(initial?.merchant.orEmpty()) }
    var mode by remember { mutableStateOf(initial?.mode ?: PrepaidCardMode.BALANCE) }
    var balanceText by remember {
        mutableStateOf(initial?.let { ToolsCalculator.formatMoney(it.balance) }.orEmpty())
    }
    var expiryDate by remember { mutableStateOf(initial?.expiryDate.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }

    val parsedBalance = balanceText.toDoubleOrNull()
    val canSave = name.isNotBlank() && parsedBalance != null && parsedBalance >= 0.0

    LuminousDialog(
        title = if (initial == null) "新增储值/次卡" else "编辑储值/次卡",
        onDismissRequest = onDismiss,
        confirmText = "保存",
        confirmEnabled = canSave,
        dismissText = "取消",
        onConfirm = {
            if (canSave) {
                val initBal = if (initial == null) {
                    parsedBalance!!
                } else {
                    maxOf(initial.initialBalance, parsedBalance!!)
                }
                onSave(
                    PrepaidCardItem(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        name = name.trim(),
                        merchant = merchant.trim(),
                        mode = mode,
                        balance = parsedBalance!!,
                        initialBalance = initBal,
                        expiryDate = expiryDate.trim(),
                        notes = notes.trim(),
                        records = initial?.records.orEmpty()
                    )
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val isDark = LocalIsDarkTheme.current
            LuminousTextField(
                value = name,
                onValueChange = { name = it },
                label = "卡片名称 *",
                onCard = isDark
            )
            val trackBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE6E6EC)
            val activeBg = if (isDark) Color(0xFF48484A) else Color.White
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(trackBg)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrepaidCardMode.entries.forEach { option ->
                    val selected = mode == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) activeBg else Color.Transparent)
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null
                            ) { mode = option }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.displayName,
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
            LuminousTextField(
                value = balanceText,
                onValueChange = { balanceText = it },
                label = if (mode == PrepaidCardMode.BALANCE) "当前余额（元）*" else "剩余次数 *",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                onCard = isDark
            )
            LuminousTextField(
                value = merchant,
                onValueChange = { merchant = it },
                label = "门店/品牌（可选）",
                onCard = isDark
            )
            var showExpiryPicker by remember { mutableStateOf(false) }
            com.koining.cardpocket.ui.components.LuminousDateField(
                label = "有效期（可选）",
                value = expiryDate,
                placeholder = "点击选择日期",
                onClick = { showExpiryPicker = true },
                onCard = isDark
            )
            if (showExpiryPicker) {
                com.koining.cardpocket.ui.components.LuminousDatePickerDialog(
                    title = "选择有效期",
                    initialDate = expiryDate,
                    onDismissRequest = { showExpiryPicker = false },
                    onDateSelected = {
                        expiryDate = it
                        showExpiryPicker = false
                    }
                )
            }
            LuminousTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "备注（可选）",
                onCard = isDark
            )
        }
    }
}

@Composable
private fun AdjustBalanceDialog(
    card: PrepaidCardItem,
    isTopUp: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, note: String) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val amount = amountText.toDoubleOrNull()
    val canConfirm = amount != null && amount > 0.0

    LuminousDialog(
        title = if (isTopUp) "充值 · ${card.name}" else "记录消费 · ${card.name}",
        onDismissRequest = onDismiss,
        confirmText = "确认",
        confirmEnabled = canConfirm,
        dismissText = "取消",
        onConfirm = {
            if (canConfirm) {
                onConfirm(amount!!, note)
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LuminousTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = if (isTopUp) "充值金额（元）*" else "消费金额（元）*",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                onCard = isDark
            )
            LuminousTextField(
                value = note,
                onValueChange = { note = it },
                label = "备注（可选）",
                onCard = isDark
            )
        }
    }
}
