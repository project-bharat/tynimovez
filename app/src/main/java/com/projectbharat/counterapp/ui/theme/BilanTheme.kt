package com.projectbharat.counterapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class AppThemeMode(val storageValue: String) {
    DARK("dark"),
    ROSE("rose"),
    LIGHT("light"),
    SYSTEM("system");

    companion object {
        fun fromStorage(value: String?): AppThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: DARK
    }
}

@Immutable
data class BilanPalette(
    val isDark: Boolean,
    val canvas: Color,
    val canvasDeep: Color,
    val surface: Color,
    val surfaceCard: Color,
    val surfaceRaised: Color,
    val surfaceGlass: Color,
    val navSurface: Color,
    val hairline: Color,
    val hairlineSoft: Color,
    val hairlineStrong: Color,
    val ink: Color,
    val inkBright: Color,
    val inkSoft: Color,
    val inkMuted: Color,
    val inkDim: Color,
    val primaryPill: Color,
    val onPrimaryPill: Color,
    val auraPink: Color,
    val auraOrange: Color,
    val auraGold: Color,
    val accentPink: Color,
    val pinkWash: Color,
    val success: Color,
    val successWash: Color,
    val warning: Color,
    val warningWash: Color,
    val danger: Color,
    val dangerWash: Color
) {
    val auraBrush: Brush
        get() = Brush.linearGradient(listOf(auraPink, auraOrange))

    val auraWarmBrush: Brush
        get() = Brush.linearGradient(listOf(auraPink, auraOrange, auraGold))
}

val DarkBilanPalette = BilanPalette(
    isDark = true,
    canvas = Color(0xFF101012),
    canvasDeep = Color(0xFF0A0A0B),
    surface = Color(0xFF19191B),
    surfaceCard = Color(0xFF202024),
    surfaceRaised = Color(0xFF252529),
    surfaceGlass = Color(0xFF313032),
    navSurface = Color(0xEE18181B),
    hairline = Color(0xFF303032),
    hairlineSoft = Color(0xFF262629),
    hairlineStrong = Color(0xFF404044),
    ink = Color(0xFFF7F4EF),
    inkBright = Color(0xFFFCFBF9),
    inkSoft = Color(0xFFC2C2C1),
    inkMuted = Color(0xFFA3A3A3),
    inkDim = Color(0xFF76767A),
    primaryPill = Color(0xFFF7F4EF),
    onPrimaryPill = Color(0xFF101012),
    auraPink = Color(0xFFE64468),
    auraOrange = Color(0xFFE66121),
    auraGold = Color(0xFFF4A261),
    accentPink = Color(0xFFFD429C),
    pinkWash = Color(0xFF3A1B2B),
    success = Color(0xFF2AD96B),
    successWash = Color(0xFF142E1F),
    warning = Color(0xFFF5B759),
    warningWash = Color(0xFF2E2314),
    danger = Color(0xFFFF6B6B),
    dangerWash = Color(0xFF351A1C)
)

val LightBilanPalette = BilanPalette(
    isDark = false,
    canvas = Color(0xFFF7F4EF),
    canvasDeep = Color(0xFFEEEAE2),
    surface = Color(0xFFFFFFFF),
    surfaceCard = Color(0xFFFCFBF8),
    surfaceRaised = Color(0xFFF0ECE4),
    surfaceGlass = Color(0xFFE6E0D6),
    navSurface = Color(0xF2FFFFFF),
    hairline = Color(0xFFE2DDD3),
    hairlineSoft = Color(0xFFECE7DF),
    hairlineStrong = Color(0xFFD0C9BC),
    ink = Color(0xFF141416),
    inkBright = Color(0xFF0A0A0C),
    inkSoft = Color(0xFF43413E),
    inkMuted = Color(0xFF6B6760),
    inkDim = Color(0xFF8C877F),
    primaryPill = Color(0xFF141416),
    onPrimaryPill = Color(0xFFF7F4EF),
    auraPink = Color(0xFFD9365D),
    auraOrange = Color(0xFFD95519),
    auraGold = Color(0xFFD48830),
    accentPink = Color(0xFFD81B78),
    pinkWash = Color(0xFFFDE8F1),
    success = Color(0xFF0E8040),
    successWash = Color(0xFFE3F5EA),
    warning = Color(0xFFA25A0A),
    warningWash = Color(0xFFFBF1E1),
    danger = Color(0xFFB3261E),
    dangerWash = Color(0xFFFCE8E7)
)

val RoseBilanPalette = BilanPalette(
    isDark = true,
    canvas = Color(0xFF161015),
    canvasDeep = Color(0xFF0E0A0E),
    surface = Color(0xFF211720),
    surfaceCard = Color(0xFF291D27),
    surfaceRaised = Color(0xFF322330),
    surfaceGlass = Color(0xFF3F2C3C),
    navSurface = Color(0xEE1D141C),
    hairline = Color(0xFF3E2C3B),
    hairlineSoft = Color(0xFF31222F),
    hairlineStrong = Color(0xFF543C4F),
    ink = Color(0xFFFDF2F6),
    inkBright = Color(0xFFFFFFFF),
    inkSoft = Color(0xFFD8BFC9),
    inkMuted = Color(0xFFAE909D),
    inkDim = Color(0xFF816773),
    primaryPill = Color(0xFFFCE8EF),
    onPrimaryPill = Color(0xFF1B1119),
    auraPink = Color(0xFFF472B6),
    auraOrange = Color(0xFFFB923C),
    auraGold = Color(0xFFF8C682),
    accentPink = Color(0xFFFD429C),
    pinkWash = Color(0xFF442035),
    success = Color(0xFF4ADE80),
    successWash = Color(0xFF163322),
    warning = Color(0xFFFBBF24),
    warningWash = Color(0xFF382813),
    danger = Color(0xFFFF7A85),
    dangerWash = Color(0xFF3F1C22)
)

val LocalBilanPalette = staticCompositionLocalOf { DarkBilanPalette }

object BilanTheme {
    val palette: BilanPalette
        @Composable get() = LocalBilanPalette.current
}

/**
 * Suno-inspired typographic pairing:
 * - Light editorial serif for emotional display titles and hero numerals.
 * - Clean neo-grotesque sans-serif for functional UI, buttons, labels, and body copy.
 */
private val BilanTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Light,
        fontSize = 64.sp,
        lineHeight = 68.sp,
        letterSpacing = (-1.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Light,
        fontSize = 48.sp,
        lineHeight = 52.sp,
        letterSpacing = (-1.0).sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Light,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Light,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.15).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

@Composable
fun BilanAppTheme(
    mode: AppThemeMode,
    content: @Composable () -> Unit
) {
    val palette = when (mode) {
        AppThemeMode.DARK -> DarkBilanPalette
        AppThemeMode.ROSE -> RoseBilanPalette
        AppThemeMode.LIGHT -> LightBilanPalette
        AppThemeMode.SYSTEM -> if (isSystemInDarkTheme()) DarkBilanPalette else LightBilanPalette
    }
    val useDark = palette.isDark
    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = palette.primaryPill,
            onPrimary = palette.onPrimaryPill,
            primaryContainer = palette.surfaceRaised,
            onPrimaryContainer = palette.ink,
            secondary = palette.auraPink,
            onSecondary = Color.White,
            secondaryContainer = palette.pinkWash,
            onSecondaryContainer = palette.ink,
            tertiary = palette.auraOrange,
            onTertiary = Color.White,
            background = palette.canvas,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.surfaceRaised,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.hairlineStrong,
            outlineVariant = palette.hairline,
            error = palette.danger,
            onError = Color(0xFF1A0708),
            errorContainer = palette.dangerWash,
            onErrorContainer = palette.danger
        )
    } else {
        lightColorScheme(
            primary = palette.primaryPill,
            onPrimary = palette.onPrimaryPill,
            primaryContainer = palette.surfaceRaised,
            onPrimaryContainer = palette.ink,
            secondary = palette.auraPink,
            onSecondary = Color.White,
            secondaryContainer = palette.pinkWash,
            onSecondaryContainer = palette.ink,
            tertiary = palette.auraOrange,
            onTertiary = Color.White,
            background = palette.canvas,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.surfaceRaised,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.hairlineStrong,
            outlineVariant = palette.hairline,
            error = palette.danger,
            onError = Color.White,
            errorContainer = palette.dangerWash,
            onErrorContainer = palette.danger
        )
    }

    CompositionLocalProvider(LocalBilanPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BilanTypography,
            content = content
        )
    }
}
