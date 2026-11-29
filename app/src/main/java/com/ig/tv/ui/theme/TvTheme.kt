package com.ig.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme

private val IgTvColorScheme = darkColorScheme(
    primary = Color(0xFFE1306C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF4A1230),
    onPrimaryContainer = Color(0xFFFFD9E2),
    secondary = Color(0xFF833AB4),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFFCAF45),
    onTertiary = Color(0xFF1A1200),
    background = Color(0xFF0A0A0D),
    onBackground = Color(0xFFF5F5F7),
    surface = Color(0xFF14141A),
    onSurface = Color(0xFFF5F5F7),
    surfaceVariant = Color(0xFF22222C),
    onSurfaceVariant = Color(0xFFB8B8C6),
    scrim = Color(0xFF000000)
)

private val IgTvTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    )
)

@Composable
fun InstagramTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IgTvColorScheme,
        typography = IgTvTypography,
        content = content
    )
}
