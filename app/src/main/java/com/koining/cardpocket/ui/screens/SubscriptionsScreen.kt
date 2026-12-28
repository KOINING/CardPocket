package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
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
import com.koining.cardpocket.data.BillingCycle
import com.koining.cardpocket.data.SubscriptionItem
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
import com.koining.cardpocket.ui.components.LuminousSwitch
import com.koining.cardpocket.ui.components.LuminousTextField
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import java.time.LocalDate

@Composable
fun SubscriptionsScreen(
    subscriptions: List<SubscriptionItem>,
    bankCardTitles: List<String>,
    onBack: () -> Unit,
    onSave: (SubscriptionItem) -> Unit,
    onDelete: (String) -> Unit,
    onRenew: (String) -> Unit
) {
    val listState = rememberLazyListState()
    var editingItem by remember { mutableStateOf<SubscriptionItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<SubscriptionItem?>(null) }

    val scrollFraction by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 90f).coerceIn(0f, 1f)
        }
    }
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 76.dp

    val monthlyTotal = remember(subscriptions) { ToolsCalculator.monthlyTotal(subscriptions) }
    val yearlyTotal = remember(subscriptions) { ToolsCalculator.yearlyTotal(subscriptions) }
    val autoRenewCount = remember(subscriptions) { subscriptions.count { it.autoRenew } }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = if (subscriptions.isEmpty()) 0f else scrollFraction,
            scrollSignal = { listState.firstVisibleItemIndex * 100000 + listState.firstVisibleItemScrollOffset },
            topBar = {
                CollapsingBlurTopBar(
                    title = "订阅管家",
                    scrollFraction = if (subscriptions.isEmpty()) 0f else scrollFraction,
                    onBack = onBack,
                    actions = {
                        FloatingGlassIconButton(
                            icon = Icons.Filled.Add,
                            contentDescription = "新增订阅",
                            onClick = {
                                editingItem = null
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
                            SubStatItem(
                                label = "每月折合",
                                value = "¥${ToolsCalculator.formatMoney(monthlyTotal)}",
                                color = Color(0xFF0066FF)
                            )
                            SubStatItem(
                                label = "每年预计",
                                value = "¥${ToolsCalculator.formatMoney(yearlyTotal)}",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            SubStatItem(
                                label = "自动续费",
                                value = "$autoRenewCount 项",
                                color = if (autoRenewCount > 0) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (subscriptions.isEmpty()) {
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
                                    imageVector = Icons.Filled.Autorenew,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "还没有记录订阅服务",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "点击右上角 + 添加会员、话费、云盘等周期扣费",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(subscriptions, key = { it.id }) { sub ->
                        val daysLeft = ToolsCalculator.daysUntilDate(sub.nextBillingDate)
                        val statusText = when {
                            daysLeft == null -> "未设置扣费日"
                            daysLeft < 0 -> "已逾期 ${-daysLeft} 天"
                            daysLeft == 0L -> "今天扣费"
                            else -> "还剩 $daysLeft 天"
                        }
                        val statusColor = when {
                            daysLeft == null -> MaterialTheme.colorScheme.onSurfaceVariant
                            daysLeft <= 3 -> Color(0xFFEF4444)
                            daysLeft <= 7 -> Color(0xFFF59E0B)
                            else -> Color(0xFF10B981)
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
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = sub.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = sub.cycle.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF0066FF),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFF0066FF).copy(alpha = 0.12f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        val meta = buildString {
                                            append(if (sub.autoRenew) "自动续费" else "手动续费")
                                            if (sub.linkedCardTitle.isNotBlank()) {
                                                append(" · ${sub.linkedCardTitle}")
                                            }
                                            if (sub.nextBillingDate.isNotBlank()) {
                                                append(" · ${sub.nextBillingDate}")
                                            }
                                        }
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${sub.currency}${ToolsCalculator.formatMoney(sub.amount)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = statusColor
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LuminousPillButton(
                                        text = "已续费",
                                        leadingIcon = Icons.Filled.Autorenew,
                                        height = 38.dp,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onRenew(sub.id) }
                                    )
                                    LuminousPillButton(
                                        text = "编辑",
                                        leadingIcon = Icons.Filled.Edit,
                                        height = 38.dp,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            editingItem = sub
                                            showEditor = true
                                        }
                                    )
                                    LuminousPillButton(
                                        text = "删除",
                                        leadingIcon = Icons.Filled.DeleteOutline,
                                        textColor = MaterialTheme.colorScheme.error,
                                        height = 38.dp,
                                        modifier = Modifier.weight(1f),
                                        onClick = { pendingDelete = sub }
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
        SubscriptionEditorDialog(
            initial = editingItem,
            bankCardTitles = bankCardTitles,
            onDismiss = { showEditor = false },
            onSave = { item ->
                onSave(item)
                showEditor = false
            }
        )
    }

    pendingDelete?.let { sub ->
        LuminousConfirmBottomSheet(
            title = "删除订阅「${sub.name}」？",
            message = "删除后无法恢复，将同步从每月固定支出统计中移除。",
            confirmText = "删除",
            isDestructive = true,
            onConfirm = {
                onDelete(sub.id)
                pendingDelete = null
            },
            onDismissRequest = { pendingDelete = null }
        )
    }
}

@Composable
private fun SubStatItem(label: String, value: String, color: Color) {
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
private fun SubscriptionEditorDialog(
    initial: SubscriptionItem?,
    bankCardTitles: List<String>,
    onDismiss: () -> Unit,
    onSave: (SubscriptionItem) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var amountText by remember {
        mutableStateOf(initial?.let { ToolsCalculator.formatMoney(it.amount) }.orEmpty())
    }
    var cycle by remember { mutableStateOf(initial?.cycle ?: BillingCycle.MONTHLY) }
    var nextBillingDate by remember {
        mutableStateOf(initial?.nextBillingDate?.ifBlank { LocalDate.now().plusMonths(1).toString() } ?: LocalDate.now().plusMonths(1).toString())
    }
    var linkedCard by remember { mutableStateOf(initial?.linkedCardTitle.orEmpty()) }
    var autoRenew by remember { mutableStateOf(initial?.autoRenew ?: true) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }

    val validAmount = amountText.toDoubleOrNull()
    val canSave = name.isNotBlank() && validAmount != null && validAmount >= 0.0

    LuminousDialog(
        title = if (initial == null) "新增订阅" else "编辑订阅",
        onDismissRequest = onDismiss,
        confirmText = "保存",
        confirmEnabled = canSave,
        dismissText = "取消",
        onConfirm = {
            if (canSave && validAmount != null) {
                onSave(
                    SubscriptionItem(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        name = name.trim(),
                        amount = validAmount,
                        cycle = cycle,
                        nextBillingDate = nextBillingDate.trim(),
                        linkedCardTitle = linkedCard.trim(),
                        autoRenew = autoRenew,
                        notes = notes.trim()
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
            LuminousTextField(
                value = name,
                onValueChange = { name = it },
                label = "服务名称 *",
                onCard = isDark
            )
            LuminousTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = "金额（元）*",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
                BillingCycle.entries.forEach { option ->
                    val selected = cycle == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) activeBg else Color.Transparent)
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null
                            ) { cycle = option }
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
            var showDatePicker by remember { mutableStateOf(false) }
            com.koining.cardpocket.ui.components.LuminousDateField(
                label = "下次扣费日",
                value = nextBillingDate,
                onClick = { showDatePicker = true },
                onCard = isDark
            )
            if (showDatePicker) {
                com.koining.cardpocket.ui.components.LuminousDatePickerDialog(
                    title = "选择下次扣费日",
                    initialDate = nextBillingDate,
                    onDismissRequest = { showDatePicker = false },
                    onDateSelected = {
                        nextBillingDate = it
                        showDatePicker = false
                    }
                )
            }
            if (bankCardTitles.isNotEmpty()) {
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    bankCardTitles.take(6).forEach { title ->
                        LiquidGlassChip(
                            label = title,
                            selected = linkedCard == title,
                            onClick = { linkedCard = if (linkedCard == title) "" else title }
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) Color(0xFF2C2C2E) else Color.White)
                    .clickable { autoRenew = !autoRenew }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "自动续费",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LuminousSwitch(
                    checked = autoRenew,
                    onCheckedChange = { autoRenew = it }
                )
            }
            LuminousDivider()
            LuminousTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "备注（可选）",
                onCard = isDark
            )
        }
    }
}
