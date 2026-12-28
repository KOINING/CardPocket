package com.koining.cardpocket.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.VaultItem
import com.koining.cardpocket.ui.VaultFilter
import com.koining.cardpocket.ui.VaultUiState
import com.koining.cardpocket.ui.components.BankCardVisual
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.FloatingGlassIconButton
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassChip
import com.koining.cardpocket.ui.components.LiquidGlassSearchBar
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.SharedViewOriginBox
import com.koining.cardpocket.ui.components.luminousContourGlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultHomeScreen(
    uiState: VaultUiState,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (VaultFilter) -> Unit,
    onOpenItem: (String) -> Unit,
    onOpenBankCardWithOrigin: ((String, android.graphics.Rect, android.graphics.Bitmap?) -> Unit)? = null,
    onOpenCardWithOrigin: ((String, android.graphics.Rect, android.graphics.Bitmap?) -> Unit)? = null,
    onAddItem: (ItemType) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCopySensitive: (label: String, value: String) -> Unit,
    onDismissReminder: (String) -> Unit = {},
    onOpenSecurityAudit: () -> Unit,
    onOpenSettings: () -> Unit,
    onLockNow: () -> Unit,
    onLoadSamples: () -> Unit
) {
    val active = uiState.activeItems
    val filtered = uiState.filteredItems
    val reminders = uiState.reminders
    val totalCount = active.size
    val bankCount = active.count { it.type == ItemType.BANK_CARD }
    val googleCount = active.count { it.type == ItemType.GOOGLE_ACCOUNT }
    val accountCount = active.count { it.type == ItemType.ACCOUNT }
    val customCount = active.count { it.type == ItemType.CUSTOM_CARD }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var isSearchManuallyExpanded by remember { mutableStateOf(false) }

    val isDark = isSystemInDarkTheme()
    val scrollFraction by remember {
        androidx.compose.runtime.derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 150f).coerceIn(0f, 1f)
        }
    }
    val rawSearchCollapse by remember(uiState.searchQuery) {
        androidx.compose.runtime.derivedStateOf {
            when {
                uiState.searchQuery.isNotBlank() -> 0f
                listState.firstVisibleItemIndex > 0 -> 1f
                else -> (listState.firstVisibleItemScrollOffset / 120f).coerceIn(0f, 1f)
            }
        }
    }
    LaunchedEffect(rawSearchCollapse) {
        if (rawSearchCollapse <= 0.05f) {
            isSearchManuallyExpanded = false
        }
    }
    val searchCollapseProgress by animateFloatAsState(
        targetValue = if (isSearchManuallyExpanded) 0f else rawSearchCollapse,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "search_collapse_progress"
    )
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 80.dp
    var isBankDeckExpanded by remember { mutableStateOf(false) }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { listState.firstVisibleItemIndex * 100000 + listState.firstVisibleItemScrollOffset },
            topBar = {
                CollapsingBlurTopBar(
                    title = "CardPocket",
                    subtitle = "共 $totalCount 项 · 银行卡 $bankCount · 谷歌 $googleCount · 账号 $accountCount · 证件 $customCount",
                    scrollFraction = scrollFraction,
                    actions = {
                        if (searchCollapseProgress > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .width((44f * searchCollapseProgress).dp)
                                    .graphicsLayer {
                                        val p = searchCollapseProgress
                                        scaleX = 0.72f + 0.28f * p
                                        scaleY = 0.72f + 0.28f * p
                                        translationX = (1f - p) * 14f
                                    },
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                FloatingGlassIconButton(
                                    icon = Icons.Filled.Search,
                                    contentDescription = "展开搜索",
                                    alpha = searchCollapseProgress,
                                    onClick = {
                                        isSearchManuallyExpanded = true
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(0)
                                        }
                                    }
                                )
                            }
                        }
                        FloatingGlassIconButton(
                            icon = Icons.Filled.Lock,
                            contentDescription = "立即锁定",
                            onClick = onLockNow
                        )
                    }
                )
            }
        ) {
            val bankCards = filtered.filter { it.type == ItemType.BANK_CARD && it.bankCard != null }
            val googleAccounts = filtered.filter { it.type == ItemType.GOOGLE_ACCOUNT && it.googleAccount != null }
            val otherItems = filtered.filter { it.type != ItemType.BANK_CARD && it.type != ItemType.GOOGLE_ACCOUNT }
            val useStackedDeck = bankCards.size >= com.koining.cardpocket.ui.components.BANK_CARD_STACK_THRESHOLD &&
                uiState.searchQuery.isBlank() &&
                (uiState.activeFilter == VaultFilter.ALL || uiState.activeFilter == VaultFilter.FAVORITES)

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = topPadding,
                    bottom = 114.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "search_bar") {
                    // Keep slot height stable so LazyColumn never jumps; smoothly fade/scale/lift with scroll
                    LiquidGlassSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchChange,
                        placeholder = "搜索银行卡、谷歌账号、密码或标签...",
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .graphicsLayer {
                                val p = searchCollapseProgress
                                alpha = (1f - p * 1.18f).coerceIn(0f, 1f)
                                scaleX = 1f - 0.08f * p
                                scaleY = 1f - 0.10f * p
                                translationY = -p * 18.dp.toPx()
                            }
                    )
                }

                item(key = "filter_chips") {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(VaultFilter.entries, key = { it.name }) { filter ->
                            LiquidGlassChip(
                                label = filter.label,
                                selected = uiState.activeFilter == filter,
                                onClick = { onSelectFilter(filter) }
                            )
                        }
                    }
                }

                if (reminders.isNotEmpty() && uiState.searchQuery.isBlank()) {
                    item(key = "reminders_section") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            reminders.take(2).forEach { rem ->
                                key(rem.reminderKey) {
                                    val dismissState = rememberSwipeToDismissBoxState(
                                        positionalThreshold = { totalDistance -> totalDistance * 0.38f },
                                        confirmValueChange = { value ->
                                            if (value == SwipeToDismissBoxValue.StartToEnd ||
                                                value == SwipeToDismissBoxValue.EndToStart
                                            ) {
                                                onDismissReminder(rem.reminderKey)
                                                true
                                            } else {
                                                false
                                            }
                                        }
                                    )
                                    val accent = if (rem.isUrgent) Color(0xFFE53935) else Color(0xFFF59E0B)
                                    val isSwiping = dismissState.dismissDirection != SwipeToDismissBoxValue.Settled
                                    val passedThreshold = isSwiping &&
                                        dismissState.targetValue != SwipeToDismissBoxValue.Settled
                                    val pillScale by animateFloatAsState(
                                        targetValue = when {
                                            passedThreshold -> 1.06f
                                            isSwiping -> 1f
                                            else -> 0.72f
                                        },
                                        animationSpec = spring(
                                            dampingRatio = 0.65f,
                                            stiffness = 420f
                                        ),
                                        label = "reminder_dismiss_pill_scale"
                                    )
                                    val pillAlpha by animateFloatAsState(
                                        targetValue = if (isSwiping) 1f else 0f,
                                        animationSpec = tween(160),
                                        label = "reminder_dismiss_pill_alpha"
                                    )
                                    val pillBgColor by animateColorAsState(
                                        targetValue = when {
                                            passedThreshold -> Color(0xFFE53935)
                                            isDark -> Color(0xFF2C2C2E)
                                            else -> Color.White
                                        },
                                        animationSpec = tween(160),
                                        label = "reminder_dismiss_pill_bg"
                                    )
                                    val pillIconTint by animateColorAsState(
                                        targetValue = if (passedThreshold) Color.White else Color(0xFFE53935),
                                        animationSpec = tween(160),
                                        label = "reminder_dismiss_pill_icon"
                                    )
                                    val pillTextColor by animateColorAsState(
                                        targetValue = when {
                                            passedThreshold -> Color.White
                                            isDark -> Color(0xFFF5F5F7)
                                            else -> Color(0xFF111111)
                                        },
                                        animationSpec = tween(160),
                                        label = "reminder_dismiss_pill_text"
                                    )

                                    SwipeToDismissBox(
                                        state = dismissState,
                                        backgroundContent = {
                                            val alignStart = dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 4.dp),
                                                contentAlignment = if (alignStart) Alignment.CenterStart else Alignment.CenterEnd
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .scale(pillScale)
                                                        .alpha(pillAlpha)
                                                        .shadow(
                                                            elevation = if (passedThreshold) 10.dp else 8.dp,
                                                            shape = CircleShape,
                                                            ambientColor = (if (passedThreshold) Color(0xFFE53935) else Color.Black)
                                                                .copy(alpha = if (isDark) 0.45f else 0.14f),
                                                            spotColor = (if (passedThreshold) Color(0xFFE53935) else Color.Black)
                                                                .copy(alpha = if (isDark) 0.45f else 0.16f)
                                                        )
                                                        .clip(CircleShape)
                                                        .background(pillBgColor)
                                                        .luminousContourGlow(
                                                            shape = CircleShape,
                                                            isDark = isDark || passedThreshold,
                                                            intensity = if (passedThreshold) 0.55f else 0.9f,
                                                            strokeWidth = 1.1.dp
                                                        )
                                                        .padding(horizontal = 14.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Close,
                                                        contentDescription = "忽略提醒",
                                                        tint = pillIconTint,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "忽略",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = pillTextColor
                                                    )
                                                }
                                            }
                                        }
                                    ) {
                                        LiquidGlassCard(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(18.dp),
                                            elevation = 2.dp,
                                            onClick = {
                                                onDismissReminder(rem.reminderKey)
                                                if (rem.kind == com.koining.cardpocket.security.ReminderKind.BACKUP_RECOMMENDED) {
                                                    onOpenSettings()
                                                } else {
                                                    onOpenItem(rem.itemId)
                                                }
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(accent.copy(alpha = 0.12f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.NotificationsActive,
                                                        contentDescription = null,
                                                        tint = accent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = rem.cardTitle,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = rem.message,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item(key = "empty_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            com.koining.cardpocket.ui.components.EmptyStateView(
                                type = if (active.isEmpty()) {
                                    com.koining.cardpocket.ui.components.EmptyStateType.VAULT
                                } else {
                                    com.koining.cardpocket.ui.components.EmptyStateType.SEARCH
                                },
                                title = if (active.isEmpty()) "卡包还是空的" else "没有找到匹配的卡片",
                                description = if (active.isEmpty()) {
                                    "点击右下角悬浮「+」按钮添加您的第一张银行卡、账号密码或证件卡片"
                                } else {
                                    "请尝试更换搜索关键词或切换分类筛选"
                                },
                                action = if (active.isEmpty()) {
                                    {
                                        com.koining.cardpocket.ui.components.LuminousPillButton(
                                            text = "加载示例卡片体验",
                                            height = 44.dp,
                                            onClick = onLoadSamples
                                        )
                                    }
                                } else null
                            )
                        }
                    }
                } else {
                    // 1. Bank Cards section
                    if (useStackedDeck) {
                        item(key = "bank_card_deck") {
                            com.koining.cardpocket.ui.components.StackedBankCardDeck(
                                bankCards = bankCards,
                                isExpanded = isBankDeckExpanded,
                                onToggleExpanded = { isBankDeckExpanded = !isBankDeckExpanded },
                                onOpenItem = onOpenItem,
                                onOpenItemWithOrigin = onOpenBankCardWithOrigin,
                                onToggleFavorite = onToggleFavorite,
                                onCopyCardNumber = { number -> onCopySensitive("银行卡号", number) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else if (bankCards.isNotEmpty()) {
                        items(bankCards, key = { it.id }) { item ->
                            val bankData = item.bankCard
                            if (bankData != null) {
                                BankCardVisual(
                                    title = item.title,
                                    bankCard = bankData,
                                    isFavorite = item.isFavorite,
                                    revealNumber = false,
                                    onClick = { onOpenItem(item.id) },
                                    onClickWithOrigin = if (onOpenBankCardWithOrigin != null) {
                                        { bounds, bmp -> onOpenBankCardWithOrigin(item.id, bounds, bmp) }
                                    } else null,
                                    onToggleFavorite = { onToggleFavorite(item.id) },
                                    onCopyCardNumber = {
                                        onCopySensitive("银行卡号", bankData.cardNumber)
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }

                    // 2. Dedicated Google Accounts Section (谷歌账号区)
                    if (googleAccounts.isNotEmpty()) {
                        item(key = "google_accounts_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "谷歌账号 (${googleAccounts.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                com.koining.cardpocket.ui.components.LuminousPillButton(
                                    text = "添加谷歌账号",
                                    leadingIcon = Icons.Filled.Add,
                                    height = 34.dp,
                                    onClick = { onAddItem(ItemType.GOOGLE_ACCOUNT) }
                                )
                            }
                        }
                        items(googleAccounts, key = { it.id }) { item ->
                            SharedViewOriginBox(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                enabled = onOpenCardWithOrigin != null
                            ) { captureAndLaunch ->
                                GoogleAccountListCard(
                                    item = item,
                                    onClick = {
                                        if (onOpenCardWithOrigin != null) {
                                            captureAndLaunch { bounds, bmp ->
                                                onOpenCardWithOrigin(item.id, bounds, bmp)
                                            }
                                        } else {
                                            onOpenItem(item.id)
                                        }
                                    },
                                    onToggleFavorite = { onToggleFavorite(item.id) },
                                    onQuickCopy = {
                                        val g = item.googleAccount
                                        if (g != null) {
                                            when {
                                                g.email.isNotBlank() -> onCopySensitive("Gmail 邮箱", g.email)
                                                g.password.isNotBlank() -> onCopySensitive("谷歌密码", g.password)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // 3. Other Accounts & Custom Cards
                    if (otherItems.isNotEmpty()) {
                        if (bankCards.isNotEmpty() || googleAccounts.isNotEmpty()) {
                            item(key = "other_items_header") {
                                Text(
                                    text = "其他账号与证件 (${otherItems.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                                )
                            }
                        }
                        items(otherItems, key = { it.id }) { item ->
                            SharedViewOriginBox(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                enabled = onOpenCardWithOrigin != null
                            ) { captureAndLaunch ->
                                when (item.type) {
                                    ItemType.ACCOUNT -> {
                                        AccountOrCustomListCard(
                                            item = item,
                                            onClick = {
                                                if (onOpenCardWithOrigin != null) {
                                                    captureAndLaunch { bounds, bmp ->
                                                        onOpenCardWithOrigin(item.id, bounds, bmp)
                                                    }
                                                } else {
                                                    onOpenItem(item.id)
                                                }
                                            },
                                            onToggleFavorite = { onToggleFavorite(item.id) },
                                            onQuickCopy = {
                                                val acc = item.account
                                                if (acc != null) {
                                                    when {
                                                        acc.password.isNotBlank() -> onCopySensitive("密码", acc.password)
                                                        acc.username.isNotBlank() -> onCopySensitive("用户名", acc.username)
                                                    }
                                                }
                                            },
                                            copyContentDescription = "复制密码"
                                        )
                                    }

                                    ItemType.CUSTOM_CARD -> {
                                        AccountOrCustomListCard(
                                            item = item,
                                            onClick = {
                                                if (onOpenCardWithOrigin != null) {
                                                    captureAndLaunch { bounds, bmp ->
                                                        onOpenCardWithOrigin(item.id, bounds, bmp)
                                                    }
                                                } else {
                                                    onOpenItem(item.id)
                                                }
                                            },
                                            onToggleFavorite = { onToggleFavorite(item.id) },
                                            onQuickCopy = {
                                                val custom = item.customCard
                                                if (custom != null && custom.identifierNumber.isNotBlank()) {
                                                    onCopySensitive("编号/卡号", custom.identifierNumber)
                                                }
                                            },
                                            copyContentDescription = "复制编号"
                                        )
                                    }

                                    ItemType.BANK_CARD, ItemType.GOOGLE_ACCOUNT -> Unit
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleAccountListCard(
    item: VaultItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickCopy: () -> Unit
) {
    val g = item.googleAccount ?: return
    val googleBlue = Color(0xFF4285F4)

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = 8.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(googleBlue.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "G",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = googleBlue
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (g.email.isNotBlank()) {
                    Text(
                        text = g.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (g.region.isNotBlank()) {
                        Text(
                            text = g.region,
                            style = MaterialTheme.typography.labelSmall,
                            color = googleBlue,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(googleBlue.copy(alpha = 0.10f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (g.purpose.isNotBlank()) {
                        Text(
                            text = g.purpose,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (g.totpSecret.isNotBlank()) {
                        Text(
                            text = "2FA",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF059669),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF059669).copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onQuickCopy, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "复制 Gmail",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "收藏",
                    tint = if (item.isFavorite) Color(0xFFEAB308) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AccountOrCustomListCard(
    item: VaultItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickCopy: () -> Unit,
    copyContentDescription: String
) {
    val isAccount = item.type == ItemType.ACCOUNT
    val icon = if (isAccount) Icons.Filled.Key else Icons.Filled.Badge
    val accentBg = if (isAccount) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    }
    val accentTint = if (isAccount) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }

    val primarySub = when (item.type) {
        ItemType.ACCOUNT -> item.account?.username?.ifBlank { item.account.email }
            ?: item.subtitle
        ItemType.CUSTOM_CARD -> item.customCard?.let {
            listOf(it.categoryLabel, it.identifierNumber).filter { s -> s.isNotBlank() }.joinToString(" · ")
        } ?: item.subtitle
        else -> item.subtitle
    }

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = 8.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (primarySub.isNotBlank()) {
                    Text(
                        text = primarySub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (item.tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.tags.take(3).forEach { tag ->
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            IconButton(onClick = onQuickCopy) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = copyContentDescription,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "收藏",
                    tint = if (item.isFavorite) Color(0xFFEAB308) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
