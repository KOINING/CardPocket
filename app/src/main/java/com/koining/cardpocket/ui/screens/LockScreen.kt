package com.koining.cardpocket.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koining.cardpocket.security.PasswordStrength
import com.koining.cardpocket.security.PasswordUtils
import com.koining.cardpocket.ui.components.LuminousAmbientBackground
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassPrimaryButton
import com.koining.cardpocket.ui.components.luminousContourGlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockScreen(
    hasVault: Boolean,
    isLoading: Boolean,
    authError: String?,
    biometricReadyToUnlock: Boolean = false,
    fingerprintReadyToUnlock: Boolean = biometricReadyToUnlock,
    faceReadyToUnlock: Boolean = false,
    lockoutUntilMillis: Long = 0L,
    onCreateVault: (password: String, includeSampleData: Boolean) -> Unit,
    onUnlockVault: (password: String) -> Unit,
    onBiometricUnlock: () -> Unit = {},
    onFingerprintUnlock: () -> Unit = onBiometricUnlock,
    onFaceUnlock: () -> Unit = onBiometricUnlock
) {
    val anyBiometricReady = biometricReadyToUnlock || fingerprintReadyToUnlock || faceReadyToUnlock
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var includeSampleData by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    androidx.compose.runtime.LaunchedEffect(lockoutUntilMillis) {
        while (lockoutUntilMillis > System.currentTimeMillis()) {
            nowMillis = System.currentTimeMillis()
            kotlinx.coroutines.delay(500L)
        }
        nowMillis = System.currentTimeMillis()
    }
    val remainingCooldownSec = ((lockoutUntilMillis - nowMillis + 999L) / 1000L).coerceAtLeast(0L)
    val isLockedOut = remainingCooldownSec > 0L

    // Default to biometric-first view ONLY when vault exists AND at least one biometric is enabled & ready
    var usePasswordMode by remember(hasVault, anyBiometricReady) {
        mutableStateOf(!hasVault || !anyBiometricReady)
    }
    var preferFaceOnLock by remember(fingerprintReadyToUnlock, faceReadyToUnlock) {
        mutableStateOf(faceReadyToUnlock && !fingerprintReadyToUnlock)
    }
    var showMoreOptionsSheet by remember { mutableStateOf(false) }

    val displayError = when {
        isLockedOut -> com.koining.cardpocket.security.LockoutGuard.formatCooldownText(remainingCooldownSec)
        !localError.isNullOrBlank() -> localError
        else -> authError
    }
    val strength = remember(password) { PasswordUtils.evaluateStrength(password) }

    fun submit() {
        if (isLockedOut) return
        localError = null
        if (hasVault) {
            onUnlockVault(password)
        } else {
            when {
                password.length < 6 -> localError = "主密码长度至少需要 6 位"
                password != confirmPassword -> localError = "两次输入的主密码不一致"
                else -> onCreateVault(password, includeSampleData)
            }
        }
    }

    LuminousAmbientBackground(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FannedCardStackHero()

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "CardPocket",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(44.dp))

            AnimatedContent(
                targetState = usePasswordMode,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                },
                label = "lock_auth_mode"
            ) { isPasswordMode ->
                if (!isPasswordMode && hasVault && anyBiometricReady) {
                    val activeIsFace = preferFaceOnLock && faceReadyToUnlock
                    // Biometric-first minimalist unlock view
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val fpInteraction = remember { MutableInteractionSource() }
                        val fpPressed by fpInteraction.collectIsPressedAsState()
                        val fpScale by animateFloatAsState(
                            targetValue = if (fpPressed) 0.90f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "fp_scale"
                        )

                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(56.dp),
                                strokeWidth = 3.dp,
                                color = Color(0xFF0066FF)
                            )
                        } else {
                            Icon(
                                imageVector = if (activeIsFace) Icons.Filled.Face else Icons.Filled.Fingerprint,
                                contentDescription = if (activeIsFace) "点击进行面部解锁" else "点击进行指纹解锁",
                                tint = if (activeIsFace) Color(0xFF0066FF) else Color(0xFFD63E4D),
                                modifier = Modifier
                                    .size(68.dp)
                                    .scale(fpScale)
                                    .clickable(
                                        interactionSource = fpInteraction,
                                        indication = null,
                                        onClick = {
                                            if (activeIsFace) onFaceUnlock() else onFingerprintUnlock()
                                        }
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = if (activeIsFace) "点击进行面部解锁" else "点击进行指纹解锁",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (!displayError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = displayError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.height(52.dp))

                        val moreInteraction = remember { MutableInteractionSource() }
                        val morePressed by moreInteraction.collectIsPressedAsState()
                        val moreScale by animateFloatAsState(
                            targetValue = if (morePressed) 0.94f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "more_btn_scale"
                        )
                        Box(
                            modifier = Modifier
                                .scale(moreScale)
                                .clip(CircleShape)
                                .background(
                                    if (morePressed) {
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable(
                                    interactionSource = moreInteraction,
                                    indication = null,
                                    onClick = { showMoreOptionsSheet = true }
                                )
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "更多选项",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (morePressed) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                } else {
                    // Master password login / first-time vault creation card
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp),
                            elevation = 4.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                GlassPasswordField(
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        localError = null
                                    },
                                    placeholder = if (hasVault) "输入主密码" else "设置主密码（至少 6 位）",
                                    showPassword = showPassword,
                                    onToggleVisibility = { showPassword = !showPassword },
                                    imeAction = if (hasVault) ImeAction.Done else ImeAction.Next,
                                    onDone = { if (hasVault && !isLoading) submit() }
                                )

                                if (!hasVault && password.isNotEmpty()) {
                                    val barColor = when (strength) {
                                        PasswordStrength.WEAK -> Color(0xFFDC2626)
                                        PasswordStrength.FAIR -> Color(0xFFD97706)
                                        PasswordStrength.GOOD -> Color(0xFF2563EB)
                                        PasswordStrength.STRONG -> Color(0xFF059669)
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "密码强度",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = strength.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = barColor,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        com.koining.cardpocket.ui.components.LuminousLinearProgress(
                                            progress = strength.score,
                                            color = barColor
                                        )
                                    }
                                }

                                if (!hasVault) {
                                    GlassPasswordField(
                                        value = confirmPassword,
                                        onValueChange = {
                                            confirmPassword = it
                                            localError = null
                                        },
                                        placeholder = "确认主密码",
                                        showPassword = showPassword,
                                        onToggleVisibility = null,
                                        imeAction = ImeAction.Done,
                                        onDone = { if (!isLoading) submit() }
                                    )

                                    val sampleCheckInteraction = remember { MutableInteractionSource() }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(
                                                interactionSource = sampleCheckInteraction,
                                                indication = null,
                                                onClick = { includeSampleData = !includeSampleData }
                                            )
                                            .padding(horizontal = 4.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        com.koining.cardpocket.ui.components.LuminousCheckCircle(
                                            checked = includeSampleData,
                                            onCheckedChange = { includeSampleData = it },
                                            interactionSource = sampleCheckInteraction
                                        )
                                        Text(
                                            text = "预置示例卡片",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (!displayError.isNullOrBlank()) {
                                    Text(
                                        text = displayError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }

                                if (isLoading) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(26.dp),
                                            strokeWidth = 2.5.dp,
                                            color = Color(0xFF0066FF)
                                        )
                                    }
                                } else {
                                    LiquidGlassPrimaryButton(
                                        text = when {
                                            isLockedOut -> "冷却中 (${remainingCooldownSec}s)"
                                            hasVault -> "解锁卡包"
                                            else -> "创建卡包"
                                        },
                                        enabled = !isLockedOut,
                                        onClick = { submit() },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        if (hasVault && anyBiometricReady) {
                            Spacer(modifier = Modifier.height(16.dp))
                            val moreInteraction = remember { MutableInteractionSource() }
                            val morePressed by moreInteraction.collectIsPressedAsState()
                            val moreScale by animateFloatAsState(
                                targetValue = if (morePressed) 0.94f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "more_pwd_btn_scale"
                            )
                            Box(
                                modifier = Modifier
                                    .scale(moreScale)
                                    .clip(CircleShape)
                                    .background(
                                        if (morePressed) {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable(
                                        interactionSource = moreInteraction,
                                        indication = null,
                                        onClick = { showMoreOptionsSheet = true }
                                    )
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "更多选项",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = if (morePressed) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMoreOptionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreOptionsSheet = false },
            containerColor = Color.Transparent,
            dragHandle = null
        ) {
            com.koining.cardpocket.ui.components.FloatingSheetContainer(
                title = "选择解锁方式",
                subtitle = "所有验证均在本地离线完成"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (fingerprintReadyToUnlock) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable {
                                    showMoreOptionsSheet = false
                                    usePasswordMode = false
                                    preferFaceOnLock = false
                                    onFingerprintUnlock()
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "指纹解锁",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "使用已录入指纹快速安全解锁",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (faceReadyToUnlock) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable {
                                    showMoreOptionsSheet = false
                                    usePasswordMode = false
                                    preferFaceOnLock = true
                                    onFaceUnlock()
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0066FF).copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Face,
                                    contentDescription = null,
                                    tint = Color(0xFF0066FF),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "面部解锁",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "使用系统面部识别快速解锁",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable {
                                showMoreOptionsSheet = false
                                usePasswordMode = true
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0066FF).copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Key,
                                contentDescription = null,
                                tint = Color(0xFF0066FF),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "主密码登录",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "输入本地主密码解锁加密卡包",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    com.koining.cardpocket.ui.components.LuminousPillButton(
                        text = "取消",
                        onClick = { showMoreOptionsSheet = false },
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun FannedCardStackHero() {
    val isDark = isSystemInDarkTheme()
    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .width(210.dp)
            .height(136.dp),
        contentAlignment = Alignment.Center
    ) {
        // Back-left tilted crimson card
        Box(
            modifier = Modifier
                .width(156.dp)
                .height(96.dp)
                .offset(x = (-18).dp, y = (-8).dp)
                .rotate(-11f)
                .shadow(12.dp, cardShape, ambientColor = Color(0xFFB91C1C).copy(alpha = 0.35f))
                .clip(cardShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF991B1B), Color(0xFFDC2626), Color(0xFFF87171))
                    )
                )
                .luminousContourGlow(shape = cardShape, isDark = true, intensity = 1.25f, strokeWidth = 1.1.dp)
        )

        // Back-right tilted sapphire card
        Box(
            modifier = Modifier
                .width(156.dp)
                .height(96.dp)
                .offset(x = 18.dp, y = (-6).dp)
                .rotate(10f)
                .shadow(12.dp, cardShape, ambientColor = Color(0xFF1D4ED8).copy(alpha = 0.40f))
                .clip(cardShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF38BDF8))
                    )
                )
                .luminousContourGlow(shape = cardShape, isDark = true, intensity = 1.25f, strokeWidth = 1.1.dp)
        )

        // Front frosted liquid-glass wallet card
        Box(
            modifier = Modifier
                .width(168.dp)
                .height(104.dp)
                .offset(y = 10.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = cardShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.14f)
                )
                .clip(cardShape)
                .background(
                    if (isDark) {
                        Brush.verticalGradient(
                            listOf(Color(0xFF242428).copy(alpha = 0.94f), Color(0xFF161618).copy(alpha = 0.96f))
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.96f), Color(0xFFF5F5F7).copy(alpha = 0.92f))
                        )
                    }
                )
                .luminousContourGlow(shape = cardShape, isDark = isDark, intensity = 1f, strokeWidth = 1.2.dp)
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(20.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFFEF3C7), Color(0xFFF59E0B))
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "•••• •••• 8848",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun GlassPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    showPassword: Boolean,
    onToggleVisibility: (() -> Unit)?,
    imeAction: ImeAction,
    onDone: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val fieldBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF5F5F7)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(fieldBg)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(Color(0xFF0066FF)),
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = imeAction
                ),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (onToggleVisibility != null) {
            IconButton(
                onClick = onToggleVisibility,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
