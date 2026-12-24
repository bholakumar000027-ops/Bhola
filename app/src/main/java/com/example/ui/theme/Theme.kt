package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioColorScheme = darkColorScheme(
    primary = BrandViolet,
    onPrimary = TextPrimary,
    primaryContainer = StudioCardElevated,
    onPrimaryContainer = BrandVioletSoft,
    secondary = BrandCyan,
    onSecondary = StudioBackground,
    secondaryContainer = ColorTokens.CyanContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = BrandMagenta,
    onTertiary = TextPrimary,
    background = StudioBackground,
    onBackground = TextPrimary,
    surface = StudioSecondaryBg,
    onSurface = TextPrimary,
    surfaceVariant = StudioCard,
    onSurfaceVariant = TextSecondary,
    outline = StudioBorder,
    outlineVariant = ColorTokens.OutlineSubtle,
    error = StatusError,
    onError = TextPrimary
)

private object ColorTokens {
    val CyanContainer = androidx.compose.ui.graphics.Color(0xFF0E3444)
    val OutlineSubtle = androidx.compose.ui.graphics.Color(0xFF1F2A42)
}

val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AIVideoEditorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        typography = Typography,
        shapes = StudioShapes,
        content = content
    )
}
