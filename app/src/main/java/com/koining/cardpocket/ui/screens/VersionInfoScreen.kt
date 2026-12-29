package com.koining.cardpocket.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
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
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.BuildConfig
import com.koining.cardpocket.R
import com.koining.cardpocket.data.ReleaseChecker
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassPrimaryButton
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LuminousDivider
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import kotlinx.coroutines.launch

private const val LATEST_RELEASE_URL = ReleaseChecker.LATEST_RELEASE_URL

@Composable
fun VersionInfoScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }
    var latestExpanded by remember { mutableStateOf(true) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var updateStatusColor by remember { mutableStateOf(Color(0xFF059669)) }
    var latestReleaseUrl by remember { mutableStateOf(LATEST_RELEASE_URL) }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = "版本信息",
                    scrollFraction = scrollFraction,
                    onBack = onBack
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

                // Hero app version summary card
                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "CardPocket",
                            modifier = Modifier
                                .size(72.dp)
                                .graphicsLayer {
                                    scaleX = 1.45f
                                    scaleY = 1.45f
                                }
                        )

                        Text(
                            text = "CardPocket",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "版本 v${BuildConfig.VERSION_NAME}  ·  Build ${BuildConfig.VERSION_CODE}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VersionBadgeChip(
                                icon = Icons.Filled.VerifiedUser,
                                text = "AES-256-GCM 离线加密",
                                tint = Color(0xFF059669)
                            )
                            VersionBadgeChip(
                                icon = Icons.Filled.Security,
                                text = "卡包数据纯离线",
                                tint = Color(0xFF0066FF)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LiquidGlassPrimaryButton(
                            text = "查看应用更新",
                            leadingIcon = Icons.Filled.SystemUpdate,
                            height = 44.dp,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(latestReleaseUrl)
                                ).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching {
                                    context.startActivity(intent)
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        "未找到可用浏览器",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                    indication = null,
                                    enabled = !checkingUpdate
                                ) {
                                    checkingUpdate = true
                                    updateStatus = null
                                    scope.launch {
                                        val res = ReleaseChecker.checkLatestRelease(BuildConfig.VERSION_NAME)
                                        checkingUpdate = false
                                        res.onSuccess { info ->
                                            latestReleaseUrl = info.releaseUrl
                                            when {
                                                info.hasUpdate && info.latestVersion != null -> {
                                                    updateStatus = "发现新版本 v${info.latestVersion}，点击上方按钮前往下载"
                                                    updateStatusColor = Color(0xFF0066FF)
                                                }
                                                info.latestVersion != null -> {
                                                    updateStatus = "当前已是最新版本 v${BuildConfig.VERSION_NAME}"
                                                    updateStatusColor = Color(0xFF059669)
                                                }
                                                else -> {
                                                    updateStatus = "已连接到 Release 页面，请点击上方按钮查看"
                                                    updateStatusColor = Color(0xFF059669)
                                                }
                                            }
                                        }.onFailure { err ->
                                            updateStatus = err.message ?: "检查更新失败，请稍后重试"
                                            updateStatusColor = Color(0xFFEF4444)
                                        }
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            if (checkingUpdate) {
                                androidx.compose.material3.CircularProgressIndicator(
                                    modifier = Modifier.size(13.dp),
                                    strokeWidth = 1.6.dp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (checkingUpdate) "正在检查最新版本..." else "检查是否有新版本",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (checkingUpdate) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF0066FF)
                            )
                        }

                        updateStatus?.let { statusText ->
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = updateStatusColor
                            )
                        }
                    }
                }

                // Current release illustrated changelog card (ColorOS-style collapsible section)
                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "更新日志",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFF0066FF).copy(alpha = 0.12f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "v${BuildConfig.VERSION_NAME}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0066FF)
                                    )
                                }
                            }
                            com.koining.cardpocket.ui.components.FloatingGlassIconButton(
                                icon = if (latestExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = if (latestExpanded) "收起" else "展开",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                containerColor = if (isDark) Color(0xFF2E2E2E) else Color.White,
                                size = 34.dp,
                                onClick = { latestExpanded = !latestExpanded }
                            )
                        }

                        AnimatedVisibility(
                            visible = latestExpanded,
                            enter = fadeIn(
                                animationSpec = androidx.compose.animation.core.tween(
                                    durationMillis = 220,
                                    easing = androidx.compose.animation.core.FastOutSlowInEasing
                                )
                            ) + expandVertically(
                                animationSpec = androidx.compose.animation.core.tween(
                                    durationMillis = 260,
                                    easing = androidx.compose.animation.core.FastOutSlowInEasing
                                )
                            ),
                            exit = fadeOut(
                                animationSpec = androidx.compose.animation.core.tween(
                                    durationMillis = 160,
                                    easing = androidx.compose.animation.core.FastOutSlowInEasing
                                )
                            ) + shrinkVertically(
                                animationSpec = androidx.compose.animation.core.tween(
                                    durationMillis = 240,
                                    easing = androidx.compose.animation.core.FastOutSlowInEasing
                                )
                            )
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(14.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                                // Section 1: Smart OCR
                                ChangelogGroup(title = "智能识别") {
                                    ChangelogBullet(
                                        "升级全分辨率双模型离线 OCR（Latin + 中文），结合高对比度灰度复扫、凸字字符纠错与 Luhn + BIN 联合打分，大幅提升银行卡号识别准确率。"
                                    )
                                    OcrRecognitionPreviewIllustration()
                                    ChangelogBullet(
                                        "合并正面与背面拍照入口为单个「拍照识别卡片」按钮，自动识别卡面正反面并兼容无 CVV/安全码字样的签名栏 3 位安全码。"
                                    )
                                    DualSideScanPreviewIllustration()
                                    ChangelogBullet(
                                        "自动识别有效期（支持跨行 VALID THRU 与多种分隔符）、持卡人姓名、银行名称、卡组织与卡面主色。"
                                    )
                                }

                                LuminousDivider()

                                // Section 2: Security & Privacy
                                ChangelogGroup(title = "安全与隐私") {
                                    ChangelogBullet(
                                        "详情页查看银行卡安全码、交易密码、账号密码、备用恢复码及自定义敏感字段时，新增统一底部验证弹窗；已启用指纹解锁时支持指纹验证与一键切换密码。"
                                    )
                                    SensitiveVerifyPreviewIllustration()
                                    ChangelogBullet(
                                        "新增/编辑页面所有带 * 的必填项增加严格空值校验，未填写时使用应用统一居中弹窗提示。"
                                    )
                                }

                                LuminousDivider()

                                // Section 3: Motion & Interaction
                                ChangelogGroup(title = "流畅动效与交互") {
                                    ChangelogBullet(
                                        "优化堆叠卡包一镜到底返回动画：后排卡片采用真实布局缩进，返回时保持前方卡片层级并精准落回原位，消除缩放跳变。"
                                    )
                                    StackedCardMotionPreviewIllustration()
                                    ChangelogBullet(
                                        "接入金标联盟 SharedView Kit 与 Jetpack Compose 共享元素双通道无缝转场，自动适配设备能力。"
                                    )
                                }

                                LuminousDivider()

                                // Section 4: Visual Polish
                                ChangelogGroup(title = "视觉体验") {
                                    ChangelogBullet(
                                        "Toast 图标统一升级为无框叠卡应用图标样式，银行卡识别成功提示精简为「已识别」。"
                                    )
                                    ChangelogBullet(
                                        "随机强密码生成器按钮图标更换为骰子样式，功能语义更直观。"
                                    )
                                    ChangelogBullet(
                                        "设置页「版本信息」升级为独立图文更新日志页面，查阅更清晰。"
                                    )
                                }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun VersionBadgeChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.10f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ChangelogGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        content()
    }
}

@Composable
private fun ChangelogBullet(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 7.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
        )
    }
}

/**
 * Illustrated preview 1: Full-res bank card offline OCR scanner card.
 */
@Composable
private fun OcrRecognitionPreviewIllustration() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFEDF3FF), Color(0xFFF6F1FF))
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .height(112.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1E3A8A), Color(0xFF2563EB))
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BANK CARD",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Icon(
                        imageVector = Icons.Filled.DocumentScanner,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "6214  8301  ••••  6625",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("卡号", "有效期", "银行", "配色").forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Illustrated preview 2: Unified front & back card recognition diagram.
 */
@Composable
private fun DualSideScanPreviewIllustration() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF3F4F6))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Front card mockup
        Box(
            modifier = Modifier
                .weight(1f)
                .height(88.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF1F2937), Color(0xFF374151))))
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("正面", fontSize = 10.sp, color = Color.White.copy(alpha = 0.75f))
                Box(
                    modifier = Modifier
                        .size(width = 20.dp, height = 14.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFF59E0B))
                )
                Text(
                    "卡号 · 有效期 · 配色",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }

        // Back card mockup
        Box(
            modifier = Modifier
                .weight(1f)
                .height(88.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF475569))))
                .padding(top = 10.dp, bottom = 10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "背面",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(Color.White.copy(alpha = 0.92f))
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("6625", fontSize = 10.sp, color = Color(0xFF475569))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text("386", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                    }
                }
                Text(
                    text = "无 CVV 字样也可识别",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            }
        }
    }
}

/**
 * Illustrated preview 3: Fingerprint & Password bottom-sheet verification diagram.
 */
@Composable
private fun SensitiveVerifyPreviewIllustration() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF3F4F6))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Fingerprint sheet mockup
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("取消", fontSize = 9.sp, color = Color(0xFF6B7280))
                Text("使用密码", fontSize = 9.sp, color = Color(0xFF0066FF), fontWeight = FontWeight.Medium)
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD63E4D).copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Fingerprint,
                    contentDescription = null,
                    tint = Color(0xFFD63E4D),
                    modifier = Modifier.size(22.dp)
                )
            }
            Text("指纹验证查看", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827))
        }

        // Password sheet mockup
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Text("取消", fontSize = 9.sp, color = Color(0xFF6B7280))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF3F4F6))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(11.dp)
                    )
                    Text("••••••••", fontSize = 10.sp, color = Color(0xFF374151))
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text("密码验证查看", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827))
        }
    }
}

/**
 * Illustrated preview 4: Stacked bank card smooth return diagram.
 */
@Composable
private fun StackedCardMotionPreviewIllustration() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(106.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFFF1F5F9), Color(0xFFEFF6FF)))
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // Rear card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF3B82F6))))
        )
        // Middle card
        Box(
            modifier = Modifier
                .padding(top = 18.dp)
                .fillMaxWidth()
                .padding(horizontal = 7.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF1F2937), Color(0xFF374151))))
        )
        // Front card
        Box(
            modifier = Modifier
                .padding(top = 36.dp)
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFBE123C), Color(0xFFE11D48))))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CreditCard,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "一镜到底 · 层级精准归位",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}
