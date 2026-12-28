package com.koining.cardpocket.ui.screens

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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.VaultItem
import com.koining.cardpocket.ui.VaultViewModel
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassPrimaryButton
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import java.util.concurrent.TimeUnit

@Composable
fun TrashScreen(
    trashedItems: List<VaultItem>,
    onBack: () -> Unit,
    onRestore: (String) -> Unit,
    onDeletePermanently: (String) -> Unit,
    onEmptyTrash: () -> Unit
) {
    var showEmptyConfirm by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scrollFraction by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 90f).coerceIn(0f, 1f)
        }
    }
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 74.dp

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = if (trashedItems.isEmpty()) 0f else scrollFraction,
            scrollSignal = { listState.firstVisibleItemIndex * 100000 + listState.firstVisibleItemScrollOffset },
            topBar = {
                CollapsingBlurTopBar(
                    title = "回收站 (${trashedItems.size})",
                    scrollFraction = if (trashedItems.isEmpty()) 0f else scrollFraction,
                    onBack = onBack,
                    actions = {
                        if (trashedItems.isNotEmpty()) {
                            com.koining.cardpocket.ui.components.FloatingGlassTextButton(
                                text = "清空",
                                height = 44.dp,
                                onClick = { showEmptyConfirm = true }
                            )
                        }
                    }
                )
            }
        ) {
            if (trashedItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topPadding, bottom = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    com.koining.cardpocket.ui.components.EmptyStateView(
                        type = com.koining.cardpocket.ui.components.EmptyStateType.TRASH,
                        title = "回收站为空",
                        description = "已删除的卡片将在这里保留 ${VaultViewModel.TRASH_RETENTION_DAYS} 天，期间可随时恢复"
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = topPadding,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(trashedItems, key = { it.id }) { item ->
                        val deletedAt = item.deletedAt ?: System.currentTimeMillis()
                        val elapsedDays = TimeUnit.MILLISECONDS.toDays(
                            (System.currentTimeMillis() - deletedAt).coerceAtLeast(0L)
                        )
                        val remainingDays = (VaultViewModel.TRASH_RETENTION_DAYS - elapsedDays).coerceAtLeast(1L)

                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${item.type.displayName} · 还剩 $remainingDays 天自动清除",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                val isDark = isSystemInDarkTheme()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LiquidGlassPrimaryButton(
                                        text = "恢复",
                                        leadingIcon = Icons.Filled.Restore,
                                        height = 44.dp,
                                        onClick = { onRestore(item.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    com.koining.cardpocket.ui.components.FloatingGlassTextButton(
                                        text = "彻底删除",
                                        leadingIcon = Icons.Filled.DeleteForever,
                                        textColor = MaterialTheme.colorScheme.error,
                                        containerColor = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F5),
                                        height = 44.dp,
                                        onClick = { onDeletePermanently(item.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEmptyConfirm) {
        com.koining.cardpocket.ui.components.LuminousDialog(
            title = "确认清空回收站？",
            onDismissRequest = { showEmptyConfirm = false },
            confirmText = "彻底清空",
            isDestructiveConfirm = true,
            onConfirm = {
                showEmptyConfirm = false
                onEmptyTrash()
            }
        ) {
            Text(
                text = "清空后，回收站内的 ${trashedItems.size} 张卡片将被永久删除且无法恢复。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
