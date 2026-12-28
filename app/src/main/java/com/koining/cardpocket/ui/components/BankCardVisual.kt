package com.koining.cardpocket.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.koining.cardpocket.data.BankCardData
import com.koining.cardpocket.security.PasswordUtils
import com.koining.cardpocket.ui.theme.cardGradientColors

@Composable
fun BankCardVisual(
    title: String,
    bankCard: BankCardData,
    isFavorite: Boolean,
    revealNumber: Boolean = false,
    onClick: (() -> Unit)? = null,
    onClickWithOrigin: ((android.graphics.Rect, android.graphics.Bitmap?) -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onCopyCardNumber: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = cardGradientColors(bankCard.colorTheme)
    val gradient = Brush.linearGradient(colors = palette)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hasClick = onClick != null || onClickWithOrigin != null
    val scale by animateFloatAsState(
        targetValue = if (hasClick && pressed) 0.972f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bank_card_press_scale"
    )
    val cardView = androidx.compose.ui.platform.LocalView.current
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val cardLayer = androidx.compose.ui.graphics.rememberGraphicsLayer()
    val lastScreenBounds = remember { android.graphics.Rect() }

    val displayNumber = if (revealNumber) {
        PasswordUtils.formatCardNumber(bankCard.cardNumber).ifBlank { "•••• •••• •••• ••••" }
    } else {
        PasswordUtils.maskCardNumber(bankCard.cardNumber)
    }

    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(218.dp)
            .scale(scale)
            .onGloballyPositioned { coords ->
                val boundsInWindow = coords.boundsInWindow()
                val viewLoc = IntArray(2)
                cardView.getLocationOnScreen(viewLoc)
                lastScreenBounds.set(
                    (boundsInWindow.left + viewLoc[0]).toInt(),
                    (boundsInWindow.top + viewLoc[1]).toInt(),
                    (boundsInWindow.right + viewLoc[0]).toInt(),
                    (boundsInWindow.bottom + viewLoc[1]).toInt()
                )
            }
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = palette.first().copy(alpha = 0.42f),
                spotColor = palette.last().copy(alpha = 0.45f)
            )
            .clip(shape)
            .drawWithContent {
                if (onClickWithOrigin != null && drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                    cardLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(cardLayer)
                } else {
                    drawContent()
                }
            }
            .background(gradient)
            // ColorOS 17 specular liquid-glass sheen overlay & rim light
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.12f)
                    )
                )
            )
            .luminousContourGlow(
                shape = shape,
                isDark = true,
                intensity = 1.45f,
                strokeWidth = 1.35.dp
            )
            .let {
                if (hasClick) {
                    it.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = {
                            if (onClickWithOrigin != null) {
                                val boundsCopy = android.graphics.Rect(lastScreenBounds)
                                coroutineScope.launch {
                                    val bmp = runCatching {
                                        cardLayer.toImageBitmap().asAndroidBitmap()
                                    }.getOrNull()
                                    onClickWithOrigin(boundsCopy, bmp)
                                }
                            } else {
                                onClick?.invoke()
                            }
                        }
                    )
                } else {
                    it
                }
            }
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Luminous floating orb highlight
        Box(
            modifier = Modifier
                .size(160.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.16f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bankCard.bankName.ifBlank { title },
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (title.isNotBlank() && title != bankCard.bankName) {
                        Text(
                            text = title,
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = bankCard.cardCategory.ifBlank { "银行卡" },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (onToggleFavorite != null) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "收藏",
                                tint = if (isFavorite) Color(0xFFFDE047) else Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Metallic EMV chip with specular rim
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .height(25.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFFB45309))
                        )
                    )
                    .border(0.8.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = displayNumber,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.weight(1f)
                )
                if (onCopyCardNumber != null && bankCard.cardNumber.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .clickable(onClick = onCopyCardNumber),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "复制卡号",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "持卡人",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 10.sp
                    )
                    Text(
                        text = bankCard.holderName.ifBlank { "未填写" },
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (bankCard.expiryDate.isNotBlank()) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "有效期",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 10.sp
                        )
                        Text(
                            text = bankCard.expiryDate,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
