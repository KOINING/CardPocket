package com.koining.cardpocket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.koining.cardpocket.ui.components.ColorOs17AmbientBackground
import com.koining.cardpocket.ui.components.FloatingGlassTextButton
import com.koining.cardpocket.ui.components.LiquidGlassCard
import com.koining.cardpocket.ui.components.LiquidGlassPrimaryButton

@Composable
fun LockScreen(
    hasVault: Boolean,
    isLoading: Boolean,
    authError: String?,
    biometricReadyToUnlock: Boolean = false,
    onCreateVault: (password: String, includeSampleData: Boolean) -> Unit,
    onUnlockVault: (password: String) -> Unit,
    onBiometricUnlock: () -> Unit = {}
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var includeSampleData by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayError = localError ?: authError
    val strength = remember(password) { PasswordUtils.evaluateStrength(password) }

    fun submit() {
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

    ColorOs17AmbientBackground(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Layered 3D Fanned Card-Stack Hero Visual (ColorOS 17 Liquid Glass)
            FannedCardStackHero()

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "CardPocket",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(30.dp))

            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                elevation = 16.dp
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
                            LinearProgressIndicator(
                                progress = { strength.score },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape),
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = includeSampleData,
                                onCheckedChange = { includeSampleData = it }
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
                            CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                        }
                    } else {
                        LiquidGlassPrimaryButton(
                            text = if (hasVault) "解锁卡包" else "创建卡包",
                            onClick = { submit() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (hasVault && biometricReadyToUnlock && !isLoading) {
                        FloatingGlassTextButton(
                            text = "指纹 / 面部快速解锁",
                            leadingIcon = Icons.Filled.Fingerprint,
                            onClick = onBiometricUnlock,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        )
                    }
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
                .border(0.8.dp, Color.White.copy(alpha = 0.4f), cardShape)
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
                .border(0.8.dp, Color.White.copy(alpha = 0.45f), cardShape)
        )

        // Front frosted liquid-glass wallet card
        Box(
            modifier = Modifier
                .width(168.dp)
                .height(104.dp)
                .offset(y = 10.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = cardShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.18f)
                )
                .clip(cardShape)
                .background(
                    if (isDark) {
                        Brush.verticalGradient(
                            listOf(Color(0xFF1F2A3F).copy(alpha = 0.92f), Color(0xFF0F172A).copy(alpha = 0.94f))
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.94f), Color(0xFFEEF4FF).copy(alpha = 0.88f))
                        )
                    }
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.98f), Color.White.copy(alpha = 0.25f))
                    ),
                    shape = cardShape
                )
                .padding(14.dp)
        ) {
            // Gold EMV chip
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

            // Center-right lock crest badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Minimal masked dots motif at bottom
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
    val fieldBg = if (isDark) Color(0xFF0F172A).copy(alpha = 0.65f) else Color(0xFFF1F5FB)
    val fieldBorder = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFE2E8F0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(fieldBg)
            .border(width = 1.dp, color = fieldBorder, shape = RoundedCornerShape(18.dp))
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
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
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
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
