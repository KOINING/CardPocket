package com.koining.cardpocket.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.VaultItem
import com.koining.cardpocket.security.TotpGenerator
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.FloatingGlassIconButton
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import kotlinx.coroutines.delay

@Composable
fun TotpHubScreen(
    items: List<VaultItem>,
    onOpenItem: (String) -> Unit,
    onAddAccount: () -> Unit,
    onCopyCode: (label: String, code: String) -> Unit
) {
    val totpItems = remember(items) {
        items.filter {
            !it.isTrashed && (
                (it.type == ItemType.ACCOUNT && !it.account?.totpSecret.isNullOrBlank()) ||
                (it.type == ItemType.GOOGLE_ACCOUNT && !it.googleAccount?.totpSecret.isNullOrBlank())
            )
        }
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(500L)
        }
    }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val scrollFraction by remember {
        androidx.compose.runtime.derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 90f).coerceIn(0f, 1f)
        }
    }
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 74.dp

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = if (totpItems.isEmpty()) 0f else scrollFraction,
            scrollSignal = { listState.firstVisibleItemIndex * 100000 + listState.firstVisibleItemScrollOffset },
            topBar = {
                CollapsingBlurTopBar(
                    title = "动态验证码",
                    scrollFraction = if (totpItems.isEmpty()) 0f else scrollFraction
                )
            }
        ) {
            if (totpItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 24.dp, end = 24.dp, top = topPadding, bottom = 104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "尚未绑定两步验证动态码",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "在任意谷歌账号或账号密码卡片中填写 TOTP 密钥（Base32 或 otpauth:// 链接），即可在此统一查看与一键复制 6 位动态验证码。",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            com.koining.cardpocket.ui.components.FloatingGlassTextButton(
                                text = "添加带 2FA 的账号",
                                leadingIcon = Icons.Filled.Add,
                                onClick = onAddAccount
                            )
                        }
                    }
                }
            } else {
                val tickSecond = nowMillis / 1000L
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = topPadding,
                        bottom = 114.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(totpItems, key = { it.id }) { item ->
                        val secret = when (item.type) {
                            ItemType.GOOGLE_ACCOUNT -> item.googleAccount?.totpSecret.orEmpty()
                            else -> item.account?.totpSecret.orEmpty()
                        }
                        if (secret.isBlank()) return@items
                        val sub = when (item.type) {
                            ItemType.GOOGLE_ACCOUNT -> item.googleAccount?.email.orEmpty()
                            else -> item.account?.let { a -> a.username.ifBlank { a.email.ifBlank { a.serviceName } } }.orEmpty()
                        }
                        val totpResult = remember(secret, tickSecond) {
                            TotpGenerator.generateCode(secret, nowMillis)
                        }

                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            elevation = 10.dp,
                            onClick = { onOpenItem(item.id) }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (sub.isNotBlank()) {
                                            Text(
                                                text = sub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    totpResult.onSuccess { totp ->
                                        val copyBtnBg = if (androidx.compose.foundation.isSystemInDarkTheme()) {
                                            androidx.compose.ui.graphics.Color(0xFF2C2C2E)
                                        } else {
                                            androidx.compose.ui.graphics.Color(0xFFF2F2F5)
                                        }
                                        FloatingGlassIconButton(
                                            icon = Icons.Filled.ContentCopy,
                                            contentDescription = "复制动态码",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            containerColor = copyBtnBg,
                                            size = 40.dp,
                                            onClick = { onCopyCode("${item.title} 动态码", totp.code) }
                                        )
                                    }
                                }

                                totpResult.onSuccess { totp ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = totp.formattedCode,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = if (totp.remainingSeconds <= 5) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = "${totp.remainingSeconds}s",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (totp.remainingSeconds <= 5) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    LinearProgressIndicator(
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
                                        text = "TOTP 密钥格式无效，点击卡片编辑修正",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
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
