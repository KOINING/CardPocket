package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.R
import com.koining.cardpocket.ui.components.CollapsingBlurTopBar
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.ProgressiveBlurTopContainer
import com.koining.cardpocket.ui.components.luminousContourGlow
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme

@Composable
fun AppIntroScreen(
    onBack: () -> Unit,
    onOpenOnboarding: () -> Unit = {}
) {
    val isDark = LocalIsDarkTheme.current
    val scrollState = rememberScrollState()
    val scrollFraction by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }

    LuminousAmbientBackground {
        ProgressiveBlurTopContainer(
            blurStrength = scrollFraction,
            scrollSignal = { scrollState.value },
            topBar = {
                CollapsingBlurTopBar(
                    title = "应用介绍",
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

                // Hero overview card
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
                            text = "纯本地离线加密卡包，安全收纳银行卡、账号与证件",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IntroBadgeChip(
                                icon = Icons.Filled.VerifiedUser,
                                text = "AES-256-GCM 加密",
                                tint = Color(0xFF059669)
                            )
                            IntroBadgeChip(
                                icon = Icons.Filled.Security,
                                text = "纯离线零上传",
                                tint = Color(0xFF0066FF)
                            )
                        }
                    }
                }

                // Feature 1: Stacked Bank Card Wallet
                IntroFeatureCard(
                    icon = Icons.Filled.CreditCard,
                    iconTint = Color(0xFF0066FF),
                    title = "智能卡包管理",
                    description = "银行卡支持堆叠收纳与展开浏览，自动识别发卡行与卡面配色；点击卡片直达详情，轻松管理还款日与到期提醒。"
                ) {
                    WalletStackIllustration(isDark = isDark)
                }

                // Feature 2: Offline Dual-Engine OCR
                IntroFeatureCard(
                    icon = Icons.Filled.DocumentScanner,
                    iconTint = Color(0xFF0EA5E9),
                    title = "离线拍照识别卡片",
                    description = "内置本地 ML Kit 中英文双引擎 OCR，拍照即可智能提取卡号、有效期、安全码与卡面配色；全程离线处理，照片识别后即刻销毁。"
                ) {
                    OfflineOcrIllustration(isDark = isDark)
                }

                // Feature 3: Accounts, ID Cards & TOTP Hub
                IntroFeatureCard(
                    icon = Icons.Filled.Timer,
                    iconTint = Color(0xFF6366F1),
                    title = "账号证件与动态验证码",
                    description = "支持 Google 账号、常规账号、Wi-Fi、证件与自定义敏感字段管理；内置实时 TOTP 两步验证动态码中心，一键复制使用。"
                ) {
                    TotpHubIllustration(isDark = isDark)
                }

                // Feature 4: Biometric & Sensitive Field Protection
                IntroFeatureCard(
                    icon = Icons.Filled.Fingerprint,
                    iconTint = Color(0xFFD63E4D),
                    title = "指纹与二次安全验证",
                    description = "所有数据采用 AES-256-GCM 加密存储在本地，支持指纹解锁、防截屏录屏保护与后台自动锁定；查看密码/安全码时需二次验证。"
                ) {
                    SecurityLockIllustration(isDark = isDark)
                }

                // Feature 5: Security Audit, Backup & Trash
                IntroFeatureCard(
                    icon = Icons.Filled.Shield,
                    iconTint = Color(0xFF10B981),
                    title = "安全体检与加密备份",
                    description = "自动检测弱密码、重复密码与未开启 2FA 的账号，提供评分与整改建议；支持导出/导入加密 .cpbak 备份文件，并配备回收站防误删。"
                ) {
                    AuditBackupIllustration(isDark = isDark)
                }

                // Feature 6: Fluid Design & Appearance
                IntroFeatureCard(
                    icon = Icons.Filled.AutoAwesome,
                    iconTint = Color(0xFFF59E0B),
                    title = "流体设计与浅深外观",
                    description = "浮岛式导航搭配凝光视效轮廓流光与柔性弹性反馈；支持跟随系统、浅色与深色模式自由切换，轮廓流光也可按需独立关闭。"
                ) {
                    ThemeAppearanceIllustration(isDark = isDark)
                }

                // Feature 7: Everyday Toolbox & Optional AI
                IntroFeatureCard(
                    icon = Icons.Filled.AutoAwesome,
                    iconTint = Color(0xFF8B5CF6),
                    title = "日常工具箱与可选 AI",
                    description = "内置订阅管理、储值卡、极简记账、立体木鱼（含功德日历与今日禅语）、3D 骰子与每日一签；开启自定义 AI 后可体验一句话记账、脱敏月度消费分析与动态签文，核心卡包数据始终仅存本机。"
                ) {}

                com.koining.cardpocket.ui.components.LuminousPillButton(
                    text = "重看新手引导",
                    leadingIcon = Icons.Filled.AutoAwesome,
                    height = 46.dp,
                    onClick = onOpenOnboarding,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun IntroBadgeChip(
    icon: ImageVector,
    text: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(tint.copy(alpha = 0.12f))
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
private fun IntroFeatureCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    illustration: @Composable () -> Unit
) {
    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp
            )

            illustration()
        }
    }
}

@Composable
private fun illustrationCanvasBg(isDark: Boolean): Color =
    if (isDark) Color(0xFF26262A) else Color(0xFFF3F4F6)

@Composable
private fun WalletStackIllustration(isDark: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(illustrationCanvasBg(isDark)),
        contentAlignment = Alignment.Center
    ) {
        // Back crimson card
        Box(
            modifier = Modifier
                .width(142.dp)
                .height(74.dp)
                .offset(x = (-22).dp, y = (-8).dp)
                .rotate(-8f)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(listOf(Color(0xFF991B1B), Color(0xFFE11D48)))
                )
                .luminousContourGlow(RoundedCornerShape(12.dp), isDark = true, intensity = 0.9f, strokeWidth = 1.dp)
        )
        // Front sapphire card
        Column(
            modifier = Modifier
                .width(152.dp)
                .height(78.dp)
                .offset(x = 18.dp, y = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF38BDF8)))
                )
                .luminousContourGlow(RoundedCornerShape(12.dp), isDark = true, intensity = 0.95f, strokeWidth = 1.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFFEF3C7), Color(0xFFF59E0B))))
                )
                Text(
                    text = "智能识别配色",
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "6214 •••• •••• 6625",
                fontSize = 10.sp,
                color = Color.White,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun OfflineOcrIllustration(isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(illustrationCanvasBg(isDark))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(106.dp)
                .height(66.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
                .border(1.5.dp, Color(0xFF38BDF8), RoundedCornerShape(10.dp))
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Color(0xFF38BDF8).copy(alpha = 0.85f))
                )
                Text(
                    text = "6214 8301\n8888 6625",
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OcrExtractedTag(label = "卡号", value = "Luhn 校验", color = Color(0xFF059669))
            OcrExtractedTag(label = "有效期", value = "MM / YY", color = Color(0xFF0066FF))
            OcrExtractedTag(label = "安全码", value = "CVV 3位", color = Color(0xFFF59E0B))
        }
    }
}

@Composable
private fun OcrExtractedTag(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(color.copy(alpha = 0.14f))
                .padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun TotpHubIllustration(isDark: Boolean) {
    val cardBg = if (isDark) Color(0xFF1C1C1E) else Color.White
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(illustrationCanvasBg(isDark))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(cardBg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Google 主号",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "485 199",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF0066FF)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0066FF).copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "24s",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0066FF)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0066FF))
            )
        }
    }
}

@Composable
private fun SecurityLockIllustration(isDark: Boolean) {
    val cardBg = if (isDark) Color(0xFF1C1C1E) else Color.White
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(illustrationCanvasBg(isDark))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(cardBg)
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Fingerprint,
                contentDescription = null,
                tint = Color(0xFFD63E4D),
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = "指纹解锁查看",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(cardBg)
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Key,
                contentDescription = null,
                tint = Color(0xFF0066FF),
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "主密码二次验证",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AuditBackupIllustration(isDark: Boolean) {
    val cardBg = if (isDark) Color(0xFF1C1C1E) else Color.White
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(illustrationCanvasBg(isDark))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(cardBg)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF10B981),
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = "安全评分",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "92 分",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(cardBg)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Backup,
                contentDescription = null,
                tint = Color(0xFF2563EB),
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = "离线备份",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = ".cpbak",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ThemeAppearanceIllustration(isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(illustrationCanvasBg(isDark))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LightMode,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "浅色模式",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF111111)
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1C1C1E))
                .luminousContourGlow(RoundedCornerShape(12.dp), isDark = true, intensity = 0.85f, strokeWidth = 1.dp)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.DarkMode,
                contentDescription = null,
                tint = Color(0xFF60A5FA),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "深色模式",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF5F5F7)
            )
        }
    }
}
