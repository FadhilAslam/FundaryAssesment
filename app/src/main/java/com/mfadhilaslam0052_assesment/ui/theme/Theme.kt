package com.mfadhilaslam0052_assesment.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF1E293B),          // Deep Slate 900
    onPrimary = White,
    primaryContainer = Color(0xFFF1F5F9),
    onPrimaryContainer = Color(0xFF1E293B),
    secondary = Color(0xFFD97706),        // Warm Amber
    onSecondary = White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = Color(0xFF059669),         // Emerald Green
    onTertiary = White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF065F46),
    background = Color(0xFFFAF6E8),       // Putih Tulang Ke-Kuningan (Soft Warm Cream / Vanilla-Yellowish Bone White)
    onBackground = Color(0xFF1E293B),     // Deep Slate 900
    surface = White,                      // Pure White Cards
    onSurface = Color(0xFF1E293B),        // Deep Slate 900
    surfaceVariant = Color(0xFFEFE8D6),   // Putih Tulang Ke-Kuningan Lebih Gelap
    onSurfaceVariant = Color(0xFF64748B), // Slate 600 Subtitles
    outline = Color(0xFFE2DBC8),          // Soft Warm Outline
    outlineVariant = Color(0xFFEFE8D6),   // Soft Outline
    error = Color(0xFFE11D48),
)

private val DarkColors = darkColorScheme(
    primary = Mint,
    onPrimary = Ink,
    primaryContainer = ColorTokens.DarkMintContainer,
    onPrimaryContainer = MintLight,
    secondary = VioletLight,
    onSecondary = Ink,
    secondaryContainer = ColorTokens.DarkVioletContainer,
    onSecondaryContainer = VioletLight,
    tertiary = ColorTokens.DarkCoral,
    onTertiary = Ink,
    tertiaryContainer = ColorTokens.DarkCoralContainer,
    onTertiaryContainer = CoralLight,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = ColorTokens.DarkMuted,
    outline = ColorTokens.DarkOutline,
    outlineVariant = ColorTokens.DarkOutlineVariant,
    error = ColorTokens.DarkError,
)

private object ColorTokens {
    val LightSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFF0F2F7)
    val LightOutline = androidx.compose.ui.graphics.Color(0xFF87909F)
    val LightOutlineVariant = androidx.compose.ui.graphics.Color(0xFFDDE1E8)
    val Error = androidx.compose.ui.graphics.Color(0xFFBA1A1A)
    val DarkMintContainer = androidx.compose.ui.graphics.Color(0xFF164F40)
    val DarkVioletContainer = androidx.compose.ui.graphics.Color(0xFF3E376B)
    val DarkCoral = androidx.compose.ui.graphics.Color(0xFFFFB3AF)
    val DarkCoralContainer = androidx.compose.ui.graphics.Color(0xFF703735)
    val DarkMuted = androidx.compose.ui.graphics.Color(0xFFAFB8C8)
    val DarkOutline = androidx.compose.ui.graphics.Color(0xFF8993A5)
    val DarkOutlineVariant = androidx.compose.ui.graphics.Color(0xFF1E2B42)
    val DarkError = androidx.compose.ui.graphics.Color(0xFFFFB4AB)
}

private val FundaryShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

// Fungsi ini menerapkan warna, tipografi, dan bentuk Fundary sekaligus mengikuti mode terang atau gelap perangkat.
@Composable
fun FundaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = FundaryTypography,
        shapes = FundaryShapes,
        content = content,
    )
}
