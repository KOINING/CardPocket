package com.koining.cardpocket.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.koining.cardpocket.data.CardColorTheme

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFFB45309),
    background = Color(0xFFF6F8FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE9EEF5),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0B1F44),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFFBBF24),
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

fun cardGradientColors(theme: CardColorTheme): List<Color> = when (theme) {
    CardColorTheme.SAPPHIRE -> listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF0EA5E9))
    CardColorTheme.OBSIDIAN -> listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155))
    CardColorTheme.EMERALD -> listOf(Color(0xFF064E3B), Color(0xFF059669), Color(0xFF10B981))
    CardColorTheme.AMBER_GOLD -> listOf(Color(0xFF78350F), Color(0xFFB45309), Color(0xFFD97706))
    CardColorTheme.CRIMSON -> listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C), Color(0xFFDC2626))
    CardColorTheme.AURORA_PURPLE -> listOf(Color(0xFF3B0764), Color(0xFF6D28D9), Color(0xFF8B5CF6))
}

@Composable
fun CardPocketTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    typography: Typography = Typography(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
