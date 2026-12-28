package com.koining.cardpocket.ui.components

import androidx.compose.foundation.Canvas
import com.koining.cardpocket.ui.theme.LocalIsDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class EmptyStateType {
    TRASH,
    VAULT,
    SEARCH,
    TOTP,
    AUDIT_CLEAN,
    UNLOCK_HISTORY
}

/**
 * Clean borderless empty state rendered directly on the neutral page canvas
 * with a domain-relevant vector illustration (no large white card box).
 */
@Composable
fun EmptyStateView(
    type: EmptyStateType,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(136.dp)) {
            when (type) {
                EmptyStateType.TRASH -> drawTrashIllustration(isDark)
                EmptyStateType.VAULT -> drawVaultIllustration(isDark)
                EmptyStateType.SEARCH -> drawSearchIllustration(isDark)
                EmptyStateType.TOTP -> drawTotpIllustration(isDark)
                EmptyStateType.AUDIT_CLEAN -> drawAuditCleanIllustration(isDark)
                EmptyStateType.UNLOCK_HISTORY -> drawUnlockHistoryIllustration(isDark)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(18.dp))
            action()
        }
    }
}

private fun DrawScope.drawTrashIllustration(isDark: Boolean) {
    val w = size.width
    val h = size.height
    val halo = if (isDark) Color(0xFF1C1C1E) else Color(0xFFECEEF4)
    val surface = if (isDark) Color(0xFF2C2C2E) else Color.White
    val stroke = if (isDark) Color(0xFF8E8E93) else Color(0xFFB5BAC6)
    val subtleLine = if (isDark) Color(0xFF48484A) else Color(0xFFD5DAE4)
    val accent = Color(0xFF0066FF)

    // Soft ambient backdrop circle
    drawCircle(color = halo, radius = w * 0.40f, center = Offset(w * 0.5f, h * 0.52f))

    // Decorative floating card corner peeking gently above bin (clean/empty theme)
    rotate(degrees = -12f, pivot = Offset(w * 0.34f, h * 0.34f)) {
        drawRoundRect(
            color = accent.copy(alpha = if (isDark) 0.22f else 0.12f),
            topLeft = Offset(w * 0.26f, h * 0.20f),
            size = Size(w * 0.24f, h * 0.15f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
    }

    // Floating sparkle dots
    drawCircle(color = accent.copy(alpha = 0.55f), radius = 3.2.dp.toPx(), center = Offset(w * 0.78f, h * 0.26f))
    drawCircle(color = stroke.copy(alpha = 0.45f), radius = 2.2.dp.toPx(), center = Offset(w * 0.20f, h * 0.38f))
    drawCircle(color = stroke.copy(alpha = 0.35f), radius = 2.0.dp.toPx(), center = Offset(w * 0.80f, h * 0.54f))

    // Bin body
    val bodyLeft = w * 0.31f
    val bodyTop = h * 0.40f
    val bodyWidth = w * 0.38f
    val bodyHeight = h * 0.40f
    val bodyPath = Path().apply {
        moveTo(bodyLeft, bodyTop)
        lineTo(bodyLeft + bodyWidth, bodyTop)
        lineTo(bodyLeft + bodyWidth - w * 0.045f, bodyTop + bodyHeight - 8.dp.toPx())
        quadraticTo(
            bodyLeft + bodyWidth - w * 0.05f, bodyTop + bodyHeight,
            bodyLeft + bodyWidth - w * 0.09f, bodyTop + bodyHeight
        )
        lineTo(bodyLeft + w * 0.09f, bodyTop + bodyHeight)
        quadraticTo(
            bodyLeft + w * 0.05f, bodyTop + bodyHeight,
            bodyLeft + w * 0.045f, bodyTop + bodyHeight - 8.dp.toPx()
        )
        close()
    }
    drawPath(path = bodyPath, color = surface)
    drawPath(
        path = bodyPath,
        color = stroke,
        style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
    )

    // Three clean vertical ribs inside bin
    listOf(0.42f, 0.50f, 0.58f).forEach { rx ->
        drawLine(
            color = subtleLine,
            start = Offset(w * rx, h * 0.49f),
            end = Offset(w * (0.50f + (rx - 0.50f) * 0.82f), h * 0.71f),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Tilted lid above bin
    rotate(degrees = 7f, pivot = Offset(w * 0.62f, h * 0.34f)) {
        drawRoundRect(
            color = surface,
            topLeft = Offset(w * 0.27f, h * 0.305f),
            size = Size(w * 0.46f, 7.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        drawRoundRect(
            color = stroke,
            topLeft = Offset(w * 0.27f, h * 0.305f),
            size = Size(w * 0.46f, 7.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
        drawRoundRect(
            color = accent.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.44f, h * 0.255f),
            size = Size(w * 0.12f, 6.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
    }
}

private fun DrawScope.drawVaultIllustration(isDark: Boolean) {
    val w = size.width
    val h = size.height
    val halo = if (isDark) Color(0xFF1C1C1E) else Color(0xFFECEEF4)
    val surface = if (isDark) Color(0xFF2C2C2E) else Color.White
    val stroke = if (isDark) Color(0xFF8E8E93) else Color(0xFFB5BAC6)
    val subtle = if (isDark) Color(0xFF48484A) else Color(0xFFE0E4EC)
    val accent = Color(0xFF0066FF)

    drawCircle(color = halo, radius = w * 0.41f, center = Offset(w * 0.5f, h * 0.52f))

    // Back tilted card
    rotate(degrees = -10f, pivot = Offset(w * 0.46f, h * 0.48f)) {
        drawRoundRect(
            color = accent.copy(alpha = if (isDark) 0.25f else 0.14f),
            topLeft = Offset(w * 0.20f, h * 0.28f),
            size = Size(w * 0.54f, h * 0.36f),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
        )
    }

    // Front minimalist card
    drawRoundRect(
        color = surface,
        topLeft = Offset(w * 0.22f, h * 0.36f),
        size = Size(w * 0.56f, h * 0.38f),
        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(w * 0.22f, h * 0.36f),
        size = Size(w * 0.56f, h * 0.38f),
        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
    )

    // EMV chip & subtle placeholder lines
    drawRoundRect(
        color = accent.copy(alpha = 0.25f),
        topLeft = Offset(w * 0.30f, h * 0.45f),
        size = Size(w * 0.13f, h * 0.09f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawLine(
        color = subtle,
        start = Offset(w * 0.30f, h * 0.63f),
        end = Offset(w * 0.66f, h * 0.63f),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Small circular blue badge with lock dot motif
    val badgeCenter = Offset(w * 0.74f, h * 0.38f)
    drawCircle(color = accent, radius = 12.dp.toPx(), center = badgeCenter)
    drawLine(
        color = Color.White,
        start = Offset(badgeCenter.x - 4.dp.toPx(), badgeCenter.y),
        end = Offset(badgeCenter.x + 4.dp.toPx(), badgeCenter.y),
        strokeWidth = 2.2.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.White,
        start = Offset(badgeCenter.x, badgeCenter.y - 4.dp.toPx()),
        end = Offset(badgeCenter.x, badgeCenter.y + 4.dp.toPx()),
        strokeWidth = 2.2.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSearchIllustration(isDark: Boolean) {
    val w = size.width
    val h = size.height
    val halo = if (isDark) Color(0xFF1C1C1E) else Color(0xFFECEEF4)
    val surface = if (isDark) Color(0xFF2C2C2E) else Color.White
    val stroke = if (isDark) Color(0xFF8E8E93) else Color(0xFFB5BAC6)
    val subtle = if (isDark) Color(0xFF48484A) else Color(0xFFD5DAE4)
    val accent = Color(0xFF0066FF)

    drawCircle(color = halo, radius = w * 0.41f, center = Offset(w * 0.5f, h * 0.50f))

    // Card silhouette in background
    drawRoundRect(
        color = surface,
        topLeft = Offset(w * 0.19f, h * 0.30f),
        size = Size(w * 0.54f, h * 0.38f),
        cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx())
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(w * 0.19f, h * 0.30f),
        size = Size(w * 0.54f, h * 0.38f),
        cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx()),
        style = Stroke(width = 1.8.dp.toPx())
    )
    drawLine(
        color = subtle,
        start = Offset(w * 0.27f, h * 0.43f),
        end = Offset(w * 0.56f, h * 0.43f),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = subtle,
        start = Offset(w * 0.27f, h * 0.54f),
        end = Offset(w * 0.46f, h * 0.54f),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Magnifying glass overlay
    val lensCenter = Offset(w * 0.62f, h * 0.58f)
    val lensRadius = w * 0.155f
    drawLine(
        color = accent,
        start = Offset(lensCenter.x + lensRadius * 0.72f, lensCenter.y + lensRadius * 0.72f),
        end = Offset(w * 0.82f, h * 0.78f),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(color = surface, radius = lensRadius, center = lensCenter)
    drawCircle(
        color = accent,
        radius = lensRadius,
        center = lensCenter,
        style = Stroke(width = 3.dp.toPx())
    )
    drawCircle(
        color = accent.copy(alpha = 0.22f),
        radius = lensRadius * 0.45f,
        center = Offset(lensCenter.x - 3.dp.toPx(), lensCenter.y - 3.dp.toPx())
    )
}

private fun DrawScope.drawTotpIllustration(isDark: Boolean) {
    val w = size.width
    val h = size.height
    val halo = if (isDark) Color(0xFF1C1C1E) else Color(0xFFECEEF4)
    val surface = if (isDark) Color(0xFF2C2C2E) else Color.White
    val stroke = if (isDark) Color(0xFF8E8E93) else Color(0xFFB5BAC6)
    val subtle = if (isDark) Color(0xFF3A3A3C) else Color(0xFFE0E4EC)
    val accent = Color(0xFF0066FF)

    drawCircle(color = halo, radius = w * 0.41f, center = Offset(w * 0.5f, h * 0.52f))

    val center = Offset(w * 0.5f, h * 0.52f)
    val dialRadius = w * 0.28f

    // Clean clock/countdown ring
    drawCircle(color = surface, radius = dialRadius, center = center)
    drawCircle(
        color = subtle,
        radius = dialRadius,
        center = center,
        style = Stroke(width = 4.dp.toPx())
    )
    drawArc(
        color = accent,
        startAngle = -90f,
        sweepAngle = 230f,
        useCenter = false,
        topLeft = Offset(center.x - dialRadius, center.y - dialRadius),
        size = Size(dialRadius * 2f, dialRadius * 2f),
        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
    )

    // Top crown button motif
    drawRoundRect(
        color = stroke,
        topLeft = Offset(w * 0.43f, h * 0.16f),
        size = Size(w * 0.14f, 5.5.dp.toPx()),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
    )

    // Three clean dots representing 6-digit OTP code
    listOf(-12.dp, 0.dp, 12.dp).forEachIndexed { idx, dx ->
        drawCircle(
            color = if (idx == 0) accent else stroke.copy(alpha = 0.85f),
            radius = 3.2.dp.toPx(),
            center = Offset(center.x + dx.toPx(), center.y)
        )
    }

    // Small decorative sparkle
    drawCircle(color = accent.copy(alpha = 0.55f), radius = 3.dp.toPx(), center = Offset(w * 0.78f, h * 0.28f))
    drawCircle(color = stroke.copy(alpha = 0.4f), radius = 2.dp.toPx(), center = Offset(w * 0.20f, h * 0.72f))
}

private fun DrawScope.drawAuditCleanIllustration(isDark: Boolean) {
    val w = size.width
    val h = size.height
    val halo = if (isDark) Color(0xFF1C1C1E) else Color(0xFFECEEF4)
    val surface = if (isDark) Color(0xFF2C2C2E) else Color.White
    val stroke = if (isDark) Color(0xFF8E8E93) else Color(0xFFB5BAC6)
    val safeGreen = Color(0xFF059669)

    drawCircle(color = halo, radius = w * 0.41f, center = Offset(w * 0.5f, h * 0.51f))

    // Shield silhouette
    val shieldPath = Path().apply {
        moveTo(w * 0.50f, h * 0.20f)
        lineTo(w * 0.76f, h * 0.30f)
        lineTo(w * 0.74f, h * 0.53f)
        quadraticTo(w * 0.71f, h * 0.72f, w * 0.50f, h * 0.82f)
        quadraticTo(w * 0.29f, h * 0.72f, w * 0.26f, h * 0.53f)
        lineTo(w * 0.24f, h * 0.30f)
        close()
    }
    drawPath(path = shieldPath, color = surface)
    drawPath(
        path = shieldPath,
        color = stroke,
        style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
    )

    // Soft green inner halo & checkmark
    val center = Offset(w * 0.50f, h * 0.50f)
    drawCircle(
        color = safeGreen.copy(alpha = if (isDark) 0.22f else 0.12f),
        radius = w * 0.145f,
        center = center
    )
    val checkPath = Path().apply {
        moveTo(w * 0.42f, h * 0.50f)
        lineTo(w * 0.48f, h * 0.56f)
        lineTo(w * 0.59f, h * 0.44f)
    }
    drawPath(
        path = checkPath,
        color = safeGreen,
        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Subtle decorative sparkles
    drawCircle(color = safeGreen.copy(alpha = 0.55f), radius = 3.dp.toPx(), center = Offset(w * 0.80f, h * 0.27f))
    drawCircle(color = stroke.copy(alpha = 0.42f), radius = 2.2.dp.toPx(), center = Offset(w * 0.18f, h * 0.42f))
    drawCircle(color = safeGreen.copy(alpha = 0.35f), radius = 2.dp.toPx(), center = Offset(w * 0.22f, h * 0.74f))
}

private fun DrawScope.drawUnlockHistoryIllustration(isDark: Boolean) {
    val w = size.width
    val h = size.height
    val halo = if (isDark) Color(0xFF1C1C1E) else Color(0xFFECEEF4)
    val surface = if (isDark) Color(0xFF2C2C2E) else Color.White
    val stroke = if (isDark) Color(0xFF8E8E93) else Color(0xFFB5BAC6)
    val subtleLine = if (isDark) Color(0xFF48484A) else Color(0xFFD5DAE4)
    val accent = Color(0xFF0066FF)

    // Soft circular background halo
    drawCircle(color = halo, radius = w * 0.41f, center = Offset(w * 0.50f, h * 0.51f))

    // Back tilted log sheet for depth
    rotate(degrees = -7f, pivot = Offset(w * 0.46f, h * 0.50f)) {
        val backTopLeft = Offset(w * 0.25f, h * 0.24f)
        val backSize = Size(w * 0.46f, h * 0.54f)
        drawRoundRect(
            color = subtleLine.copy(alpha = if (isDark) 0.55f else 0.45f),
            topLeft = backTopLeft,
            size = backSize,
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
        )
    }

    // Front log card
    val cardTopLeft = Offset(w * 0.27f, h * 0.23f)
    val cardSize = Size(w * 0.46f, h * 0.55f)
    val corner = CornerRadius(12.dp.toPx(), 12.dp.toPx())
    drawRoundRect(
        color = surface,
        topLeft = cardTopLeft,
        size = cardSize,
        cornerRadius = corner
    )
    drawRoundRect(
        color = stroke,
        topLeft = cardTopLeft,
        size = cardSize,
        cornerRadius = corner,
        style = Stroke(width = 2.dp.toPx())
    )

    // Three clean horizontal history lines with status dots
    val lineYFractions = listOf(0.36f, 0.48f, 0.60f)
    val lineWidths = listOf(0.24f, 0.20f, 0.16f)
    lineYFractions.forEachIndexed { idx, yFrac ->
        val cy = h * yFrac
        drawCircle(
            color = if (idx == 0) accent.copy(alpha = 0.75f) else subtleLine,
            radius = 2.6.dp.toPx(),
            center = Offset(w * 0.36f, cy)
        )
        drawLine(
            color = subtleLine,
            start = Offset(w * 0.42f, cy),
            end = Offset(w * (0.42f + lineWidths[idx]), cy),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Bottom-right accent clock badge
    val badgeCenter = Offset(w * 0.70f, h * 0.68f)
    val badgeRadius = w * 0.145f
    drawCircle(color = surface, radius = badgeRadius, center = badgeCenter)
    drawCircle(
        color = accent.copy(alpha = if (isDark) 0.24f else 0.12f),
        radius = badgeRadius - 2.dp.toPx(),
        center = badgeCenter
    )
    drawCircle(
        color = accent,
        radius = badgeRadius,
        center = badgeCenter,
        style = Stroke(width = 2.dp.toPx())
    )
    // Clock hands
    drawLine(
        color = accent,
        start = badgeCenter,
        end = Offset(badgeCenter.x, badgeCenter.y - badgeRadius * 0.48f),
        strokeWidth = 2.2.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = accent,
        start = badgeCenter,
        end = Offset(badgeCenter.x + badgeRadius * 0.36f, badgeCenter.y + badgeRadius * 0.18f),
        strokeWidth = 2.2.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Subtle decorative sparkles
    drawCircle(color = accent.copy(alpha = 0.55f), radius = 3.dp.toPx(), center = Offset(w * 0.79f, h * 0.28f))
    drawCircle(color = stroke.copy(alpha = 0.42f), radius = 2.2.dp.toPx(), center = Offset(w * 0.19f, h * 0.40f))
    drawCircle(color = accent.copy(alpha = 0.35f), radius = 2.dp.toPx(), center = Offset(w * 0.22f, h * 0.74f))
}
