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
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8EA8FF),
    onPrimary = Color(0xFF0A1633),
    primaryContainer = Color(0xFF24386F),
    onPrimaryContainer = Color(0xFFDDE6FF),
    secondary = Color(0xFFC3A8FF),
    onSecondary = Color(0xFF241243),
    secondaryContainer = Color(0xFF3B2B63),
    onSecondaryContainer = Color(0xFFEEE3FF),
    tertiary = Color(0xFF5FD4C6),
    onTertiary = Color(0xFF042B27),
    tertiaryContainer = Color(0xFF16433E),
    onTertiaryContainer = Color(0xFFC8F5EF),
    background = Color(0xFF070C18),
    onBackground = Color(0xFFEEF1FA),
    surface = Color(0xFF0F172B),
    onSurface = Color(0xFFEEF1FA),
    surfaceVariant = Color(0xFF1B2742),
    onSurfaceVariant = Color(0xFFAAB6D1),
    outline = Color(0xFF3A4868),
    outlineVariant = Color(0xFF252F49),
    error = Color(0xFFFF8F9B),
    onError = Color(0xFF3B0710),
    errorContainer = Color(0xFF5B1B28),
    onErrorContainer = Color(0xFFFFD9DE),
    inverseSurface = Color(0xFFE7EBF5),
    inverseOnSurface = Color(0xFF182033),
    inversePrimary = Color(0xFF3F5CA8),
    scrim = Color(0xFF000000),
    surfaceTint = Color(0xFF8EA8FF)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF3459C9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE5FF),
    onPrimaryContainer = Color(0xFF0A1B4A),
    secondary = Color(0xFF6B47B8),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECDEFF),
    onSecondaryContainer = Color(0xFF241043),
    tertiary = Color(0xFF0E7A70),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC4F2EC),
    onTertiaryContainer = Color(0xFF032B27),
    background = Color(0xFFF6F8FD),
    onBackground = Color(0xFF141B2D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141B2D),
    surfaceVariant = Color(0xFFE9EDF8),
    onSurfaceVariant = Color(0xFF4D5A74),
    outline = Color(0xFFB4BED3),
    outlineVariant = Color(0xFFDCE2EF),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    inverseSurface = Color(0xFF2A3244),
    inverseOnSurface = Color(0xFFEEF1FA),
    inversePrimary = Color(0xFFAFC4FF),
    scrim = Color(0xFF000000),
    surfaceTint = Color(0xFF3459C9)
)

private val BaseTypography = Typography()

private val MuslimTypography = BaseTypography.copy(
    headlineLarge = BaseTypography.headlineLarge.copy(fontWeight = FontWeight.Bold),
    headlineMedium = BaseTypography.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = BaseTypography.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = BaseTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = BaseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = BaseTypography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = BaseTypography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
)

private val MuslimShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
    MaterialTheme(colorScheme = colors, typography = MuslimTypography, shapes = MuslimShapes, content = content)
}
