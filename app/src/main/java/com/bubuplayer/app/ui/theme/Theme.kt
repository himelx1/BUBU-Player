package com.bubuplayer.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bubuplayer.app.data.model.ThemeMode

val MxBlue = Color(0xFF2D8CFF)
val MxRedBadge = Color(0xFFE5493A)
val MxGreen = Color(0xFF34C759)
val MxIndigo = Color(0xFF5D76FF)
val MxGold = Color(0xFFFFB300)

val ClassicThemeSwatches: List<Long> = listOf(
    0xFF2D8CFFL, // MX Blue
    0xFF1976D2L, // Deep Blue
    0xFF00BCD4L, // Cyan
    0xFF009688L, // Teal
    0xFF4CAF50L, // Green
    0xFF8BC34AL, // Lime
    0xFFFFB300L, // Gold / Amber
    0xFFFF9800L, // Orange
    0xFFFF5722L, // Deep Orange
    0xFFE91E63L, // Pink
    0xFF9C27B0L, // Purple
    0xFF673AB7L, // Deep Purple
    0xFF3F51B5L, // Indigo
    0xFFF44336L, // Red
    0xFF607D8BL, // Blue Grey
    0xFF795548L  // Brown
)

data class BubuColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val bottomBar: Color
)

val LocalBubuColors = staticCompositionLocalOf {
    BubuColors(
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF121417),
        surfaceElevated = Color(0xFF1A1D21),
        divider = Color(0xFF262A30),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFF9EA6B0),
        textTertiary = Color(0xFF6E7781),
        accent = MxBlue,
        bottomBar = Color(0xFF0D0F12)
    )
}

private val BubuTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun BUBUPlayerTheme(
    themeMode: ThemeMode,
    accentHex: Long,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.ADAPTIVE -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val accent = Color(accentHex)

    val miniColors = if (useDark) {
        BubuColors(
            isDark = true,
            background = Color(0xFF000000),
            surface = Color(0xFF121417),
            surfaceElevated = Color(0xFF1A1D21),
            divider = Color(0xFF262A30),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFF9EA6B0),
            textTertiary = Color(0xFF6E7781),
            accent = accent,
            bottomBar = Color(0xFF0D0F12)
        )
    } else {
        BubuColors(
            isDark = false,
            background = Color(0xFFFFFFFF),
            surface = Color(0xFFF3F5F8),
            surfaceElevated = Color(0xFFFFFFFF),
            divider = Color(0xFFE1E5EA),
            textPrimary = Color(0xFF111315),
            textSecondary = Color(0xFF5A626D),
            textTertiary = Color(0xFF8C959F),
            accent = accent,
            bottomBar = Color(0xFFF7F8FA)
        )
    }

    val m3Scheme = if (useDark) {
        darkColorScheme(
            primary = accent,
            background = miniColors.background,
            surface = miniColors.surface,
            surfaceVariant = miniColors.surfaceElevated,
            onPrimary = Color.White,
            onBackground = miniColors.textPrimary,
            onSurface = miniColors.textPrimary,
            onSurfaceVariant = miniColors.textSecondary,
            outline = miniColors.divider
        )
    } else {
        lightColorScheme(
            primary = accent,
            background = miniColors.background,
            surface = miniColors.surface,
            surfaceVariant = miniColors.surfaceElevated,
            onPrimary = Color.White,
            onBackground = miniColors.textPrimary,
            onSurface = miniColors.textPrimary,
            onSurfaceVariant = miniColors.textSecondary,
            outline = miniColors.divider
        )
    }

    CompositionLocalProvider(LocalBubuColors provides miniColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = BubuTypography,
            content = content
        )
    }
}
