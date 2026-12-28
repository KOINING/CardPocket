package com.koining.cardpocket.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.koining.cardpocket.data.CardColorTheme
import com.koining.cardpocket.data.ThemeMode

val LocalIsDarkTheme = compositionLocalOf { false }

/**
 * Authentic ColorOS 17 Neutral-Minimalist Palette:
 * - Clean neutral porcelain gray canvas (#F5F5F7) / pure OLED black (#000000)
 * - Crisp solid white content cards (#FFFFFF) / dark slate (#1C1C1E) for high legibility
 * - Charcoal black (#111111) primary ink with restrained ColorOS Blue (#0066FF) accents
 */
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0066FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF2FF),
    onPrimaryContainer = Color(0xFF0047B3),
    secondary = Color(0xFF111111),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDEDEF),
    onSecondaryContainer = Color(0xFF111111),
    tertiary = Color(0xFFF59E0B),
    background = Color(0xFFF0F0F3),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFECECEF),
    onSurfaceVariant = Color(0xFF737378),
    outline = Color(0xFFDCDCE0),
    error = Color(0xFFE53935),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFF5F5F7),
    onSecondary = Color(0xFF111111),
    secondaryContainer = Color(0xFF2C2C2E),
    onSecondaryContainer = Color(0xFFF5F5F7),
    tertiary = Color(0xFFFBBF24),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F5F7),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFF5F5F7),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFF8E8E93),
    outline = Color(0xFF3A3A3C),
    error = Color(0xFFFF5A5F),
    onError = Color.White
)

fun cardGradientColors(theme: CardColorTheme): List<Color> = when (theme) {
    CardColorTheme.SAPPHIRE -> listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF0EA5E9))
    CardColorTheme.OBSIDIAN -> listOf(Color(0xFF141519), Color(0xFF23252C), Color(0xFF343740))
    CardColorTheme.EMERALD -> listOf(Color(0xFF064E3B), Color(0xFF059669), Color(0xFF10B981))
    CardColorTheme.AMBER_GOLD -> listOf(Color(0xFF78350F), Color(0xFFB45309), Color(0xFFD97706))
    CardColorTheme.CRIMSON -> listOf(Color(0xFF881337), Color(0xFFBE123C), Color(0xFFE11D48))
    CardColorTheme.AURORA_PURPLE -> listOf(Color(0xFF3B0764), Color(0xFF6D28D9), Color(0xFF8B5CF6))
}

@Composable
fun CardPocketTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    darkTheme: Boolean = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    },
    typography: Typography = Typography(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as? android.app.Activity)?.window
            if (window != null) {
                val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        androidx.compose.material3.LocalContentColor provides colorScheme.onBackground
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
