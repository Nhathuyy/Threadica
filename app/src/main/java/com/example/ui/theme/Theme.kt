package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SignalExtendedColors(
    val opportunity: Color,
    val opportunitySubtle: Color,
    val momentum: Color,
    val momentumSubtle: Color,
    val risk: Color,
    val riskSubtle: Color,
    val info: Color,
    val infoSubtle: Color,
    val border: Color,
    val surfaceSubtle: Color,
    val inkMuted: Color,
    val primarySubtle: Color
)

private val LightExtendedColors = SignalExtendedColors(
    opportunity = SignalOpportunity,
    opportunitySubtle = SignalOpportunitySubtle,
    momentum = SignalMomentum,
    momentumSubtle = SignalMomentumSubtle,
    risk = SignalRisk,
    riskSubtle = SignalRiskSubtle,
    info = SignalInfo,
    infoSubtle = SignalInfoSubtle,
    border = SignalBorder,
    surfaceSubtle = SignalSurfaceSubtle,
    inkMuted = SignalInkMuted,
    primarySubtle = SignalPrimarySubtle
)

private val DarkExtendedColors = SignalExtendedColors(
    opportunity = SignalDarkOpportunity,
    opportunitySubtle = SignalDarkOpportunitySubtle,
    momentum = SignalDarkMomentum,
    momentumSubtle = SignalDarkMomentumSubtle,
    risk = SignalDarkRisk,
    riskSubtle = SignalDarkRiskSubtle,
    info = SignalDarkPrimary,
    infoSubtle = SignalDarkPrimarySubtle,
    border = SignalDarkBorder,
    surfaceSubtle = SignalDarkSurfaceSubtle,
    inkMuted = SignalDarkInkMuted,
    primarySubtle = SignalDarkPrimarySubtle
)

val LocalSignalColors = staticCompositionLocalOf { LightExtendedColors }

private val ThreadicaLightColorScheme = lightColorScheme(
    primary = SignalPrimary,
    onPrimary = SignalPrimaryForeground,
    primaryContainer = SignalPrimarySubtle,
    onPrimaryContainer = SignalPrimaryDark,
    secondary = SignalOpportunity,
    onSecondary = Color.White,
    secondaryContainer = SignalOpportunitySubtle,
    onSecondaryContainer = SignalInk,
    tertiary = SignalMomentum,
    onTertiary = Color.White,
    tertiaryContainer = SignalMomentumSubtle,
    onTertiaryContainer = SignalInk,
    error = SignalRisk,
    onError = Color.White,
    errorContainer = SignalRiskSubtle,
    onErrorContainer = SignalRisk,
    background = SignalBackground,
    onBackground = SignalInk,
    surface = SignalSurface,
    onSurface = SignalInk,
    surfaceVariant = SignalSurfaceSubtle,
    onSurfaceVariant = SignalInkMuted,
    outline = SignalBorder,
    outlineVariant = SignalBorder
)

private val ThreadicaDarkColorScheme = darkColorScheme(
    primary = SignalDarkPrimary,
    onPrimary = Color(0xFF0A1633),
    primaryContainer = SignalDarkPrimarySubtle,
    onPrimaryContainer = SignalDarkInk,
    secondary = SignalDarkOpportunity,
    onSecondary = Color(0xFF05241A),
    secondaryContainer = SignalDarkOpportunitySubtle,
    onSecondaryContainer = SignalDarkInk,
    tertiary = SignalDarkMomentum,
    onTertiary = Color(0xFF2E1E04),
    tertiaryContainer = SignalDarkMomentumSubtle,
    onTertiaryContainer = SignalDarkInk,
    error = SignalDarkRisk,
    onError = Color(0xFF330C12),
    errorContainer = SignalDarkRiskSubtle,
    onErrorContainer = SignalDarkRisk,
    background = SignalDarkBackground,
    onBackground = SignalDarkInk,
    surface = SignalDarkSurface,
    onSurface = SignalDarkInk,
    surfaceVariant = SignalDarkSurfaceSubtle,
    onSurfaceVariant = SignalDarkInkMuted,
    outline = SignalDarkBorder,
    outlineVariant = SignalDarkBorder
)

val ThreadicaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object ThreadicaTheme {
    val colors: SignalExtendedColors
        @Composable get() = LocalSignalColors.current
}

@Composable
fun ThreadicaAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ThreadicaDarkColorScheme else ThreadicaLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalSignalColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ThreadicaTypography,
            shapes = ThreadicaShapes,
            content = content
        )
    }
}
