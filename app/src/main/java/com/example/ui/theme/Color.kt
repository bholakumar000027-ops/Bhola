package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val StudioBackground = Color(0xFF080B14)
val StudioSecondaryBg = Color(0xFF101827)
val StudioCard = Color(0xFF172033)
val StudioCardElevated = Color(0xFF1E2942)
val StudioBorder = Color(0xFF283552)

val BrandViolet = Color(0xFF8B5CF6)
val BrandVioletSoft = Color(0xFFA78BFA)
val BrandCyan = Color(0xFF06B6D4)
val BrandMagenta = Color(0xFFEC4899)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFCBD5E1)
val TextMuted = Color(0xFF94A3B8)

val StatusSuccess = Color(0xFF10B981)
val StatusWarning = Color(0xFFF59E0B)
val StatusError = Color(0xFFEF4444)

val BrandGradient = Brush.linearGradient(
    colors = listOf(BrandViolet, BrandCyan, BrandMagenta)
)

val BrandPrimaryGradient = Brush.horizontalGradient(
    colors = listOf(BrandViolet, BrandCyan)
)

val BrandAccentGradient = Brush.horizontalGradient(
    colors = listOf(BrandViolet, BrandMagenta)
)

val CardGlowGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF1E2942), Color(0xFF141C2E))
)
