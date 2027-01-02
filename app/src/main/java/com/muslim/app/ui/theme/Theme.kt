package com.muslim.app.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// ---------------------------------------------------------------------------
// MUSLIM brand palette — deep black, near-black surfaces, deep navy,
// deep blue-purple, elegant purple accents and subtle electric blue.
// ---------------------------------------------------------------------------

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9D8CFF),
    onPrimary = Color(0xFF150B45),
    primaryContainer = Color(0xFF2A1E6E),
    onPrimaryContainer = Color(0xFFEFEAFF),
    secondary = Color(0xFF6FBEFF),
    onSecondary = Color(0xFF041B3A),
    secondaryContainer = Color(0xFF13315F),
    onSecondaryContainer = Color(0xFFDDEBFF),
    tertiary = Color(0xFF63E6D6),
    onTertiary = Color(0xFF032E2A),
    tertiaryContainer = Color(0xFF0F4A45),
    onTertiaryContainer = Color(0xFFCFFFF8),
    background = Color(0xFF05060F),
    onBackground = Color(0xFFF1F3FF),
    surface = Color(0xFF0C1024),
    onSurface = Color(0xFFF1F3FF),
    surfaceVariant = Color(0xFF171D3C),
    onSurfaceVariant = Color(0xFF9BA3C7),
    outline = Color(0xFF3B437A),
    outlineVariant = Color(0xFF232A52),
    error = Color(0xFFFF8C9B),
    onError = Color(0xFF3D0712),
    errorContainer = Color(0xFF55182A),
    onErrorContainer = Color(0xFFFFD9DF),
    inverseSurface = Color(0xFFEDEFFF),
    inverseOnSurface = Color(0xFF14182E),
    inversePrimary = Color(0xFF5A48D6),
    scrim = Color(0xFF000000),
    surfaceTint = Color(0xFF9D8CFF),
    surfaceBright = Color(0xFF252C58),
    surfaceDim = Color(0xFF070914),
    surfaceContainerLowest = Color(0xFF070914),
    surfaceContainerLow = Color(0xFF0B0F22),
    surfaceContainer = Color(0xFF101530),
    surfaceContainerHigh = Color(0xFF171D3E),
    surfaceContainerHighest = Color(0xFF1E264C)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF5A45E0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF2C2780),
    onPrimaryContainer = Color(0xFFF3F0FF),
    secondary = Color(0xFF1F6FE5),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4EBFF),
    onSecondaryContainer = Color(0xFF0A1D4D),
    tertiary = Color(0xFF0B7D75),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC6F4EF),
    onTertiaryContainer = Color(0xFF042B27),
    background = Color(0xFFF4F5FC),
    onBackground = Color(0xFF0D1028),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0D1028),
    surfaceVariant = Color(0xFFE9EBF8),
    onSurfaceVariant = Color(0xFF565D82),
    outline = Color(0xFFB5BCE0),
    outlineVariant = Color(0xFFD9DDF2),
    error = Color(0xFFBF2C3C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDADF),
    onErrorContainer = Color(0xFF41000A),
    inverseSurface = Color(0xFF1B1F3B),
    inverseOnSurface = Color(0xFFF1F3FF),
    inversePrimary = Color(0xFFB6A8FF),
    scrim = Color(0xFF000000),
    surfaceTint = Color(0xFF5A45E0),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFDDE0F2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFF),
    surfaceContainer = Color(0xFFF1F2FC),
    surfaceContainerHigh = Color(0xFFE9EBF9),
    surfaceContainerHighest = Color(0xFFE1E4F5)
)

val MuslimGold = Color(0xFFF2B33D)
val MuslimViolet = Color(0xFF8E78FF)
val MuslimBlue = Color(0xFF58A9FF)
val MuslimCyan = Color(0xFF5FE3D3)
val MuslimSuccess = Color(0xFF58D6A5)
val MuslimWarning = Color(0xFFF6B75A)
val MuslimDanger = Color(0xFFFF7D8F)

private val Sans = FontFamily.SansSerif

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    letterSpacing: Double = 0.0
) = TextStyle(
    fontFamily = Sans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp
)

// Letter spacing stays at 0 for body styles so Arabic script remains naturally connected.
private val MuslimTypography = Typography(
    displayLarge = style(54, 62, FontWeight.ExtraBold, -0.6),
    displayMedium = style(44, 52, FontWeight.ExtraBold, -0.5),
    displaySmall = style(36, 44, FontWeight.Bold, -0.35),
    headlineLarge = style(31, 40, FontWeight.Bold, -0.25),
    headlineMedium = style(26, 35, FontWeight.Bold, -0.2),
    headlineSmall = style(22, 31, FontWeight.Bold, -0.1),
    titleLarge = style(20, 28, FontWeight.SemiBold, -0.05),
    titleMedium = style(16, 24, FontWeight.SemiBold),
    titleSmall = style(14, 21, FontWeight.SemiBold),
    bodyLarge = style(16, 26, FontWeight.Normal),
    bodyMedium = style(14, 23, FontWeight.Normal),
    bodySmall = style(12, 19, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.SemiBold),
    labelMedium = style(12, 16, FontWeight.SemiBold),
    labelSmall = style(11, 15, FontWeight.Medium)
)

private val MuslimShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun MuslimTheme(themeMode: String = "dark", content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        "light" -> false
        "system" -> isSystemInDarkTheme()
        else -> true
    }
    val colors = if (dark) DarkColors else LightColors
    val palette = if (dark) DarkMuslimPalette else LightMuslimPalette
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity()
            val window = activity?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    CompositionLocalProvider(LocalMuslimPalette provides palette) {
        MaterialTheme(colorScheme = colors, typography = MuslimTypography, shapes = MuslimShapes, content = content)
    }
}
