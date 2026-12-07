package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import com.example.data.model.ThemeMode

@Immutable
data class SafeRideExtendedColors(
    val headerBg: Color = SafeRidePrimary,
    val headerText: Color = SafeRideOnPrimary,
    val headerTint: Color = SafeRidePrimaryTint,
    val primaryTint: Color = SafeRidePrimaryTint,
    val blueBg: Color = SafeRideBlueBg,
    val surfaceCard: Color = SafeRideSurfaceCard,
    val mutedText: Color = SafeRideMutedText,
    val outlineStrong: Color = SafeRideOutlineStrong,
    val success: Color = SafeRideSuccess,
    val successBg: Color = SafeRideSuccessBg,
    val warning: Color = SafeRideWarning,
    val warningBg: Color = SafeRideWarningBg,
    val errorBg: Color = SafeRideErrorBg,
    val mapBackground: Color = SafeRideLightMapBg,
    val isDark: Boolean = false
)

private val LightExtendedColors = SafeRideExtendedColors()

private val DarkExtendedColors = SafeRideExtendedColors(
    headerBg = SafeRidePrimary,
    headerText = SafeRideOnPrimary,
    headerTint = SafeRidePrimaryTint,
    primaryTint = SafeRideDarkPrimaryTint,
    blueBg = SafeRideDarkBlueBg,
    surfaceCard = SafeRideDarkSurfaceCard,
    mutedText = SafeRideDarkMutedText,
    outlineStrong = SafeRideDarkOutlineStrong,
    success = SafeRideDarkSuccess,
    successBg = SafeRideDarkSuccessBg,
    warning = SafeRideDarkWarning,
    warningBg = SafeRideDarkWarningBg,
    errorBg = SafeRideDarkErrorBg,
    mapBackground = SafeRideDarkMapBg,
    isDark = true
)

val LocalSafeRideColors = staticCompositionLocalOf { LightExtendedColors }

private val SafeRideLightColorScheme = lightColorScheme(
    primary = SafeRidePrimary,
    onPrimary = SafeRideOnPrimary,
    primaryContainer = SafeRidePrimaryTint,
    onPrimaryContainer = SafeRidePrimary,
    secondary = SafeRideSecondary,
    onSecondary = SafeRideOnSecondary,
    secondaryContainer = SafeRideBlueBg,
    onSecondaryContainer = SafeRideSecondary,
    background = SafeRideSurface,
    onBackground = SafeRideOnSurface,
    surface = SafeRideSurface,
    onSurface = SafeRideOnSurface,
    surfaceVariant = SafeRideSurfaceCard,
    onSurfaceVariant = SafeRideMutedText,
    outline = SafeRideOutline,
    outlineVariant = SafeRideOutlineStrong,
    error = SafeRideError,
    onError = SafeRideOnPrimary,
    errorContainer = SafeRideErrorBg,
    onErrorContainer = SafeRideError
)

private val SafeRideDarkColorScheme = darkColorScheme(
    primary = SafeRideDarkPrimary,
    onPrimary = SafeRideDarkOnPrimary,
    primaryContainer = SafeRideDarkPrimaryTint,
    onPrimaryContainer = SafeRidePrimaryTint,
    secondary = SafeRideDarkSecondary,
    onSecondary = SafeRideDarkOnSecondary,
    secondaryContainer = SafeRideDarkBlueBg,
    onSecondaryContainer = SafeRideDarkSecondary,
    background = SafeRideDarkSurface,
    onBackground = SafeRideDarkOnSurface,
    surface = SafeRideDarkSurface,
    onSurface = SafeRideDarkOnSurface,
    surfaceVariant = SafeRideDarkSurfaceCard,
    onSurfaceVariant = SafeRideDarkMutedText,
    outline = SafeRideDarkOutline,
    outlineVariant = SafeRideDarkOutlineStrong,
    error = SafeRideDarkError,
    onError = SafeRideDarkOnPrimary,
    errorContainer = SafeRideDarkErrorBg,
    onErrorContainer = SafeRideDarkError
)

val SafeRideShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

object SafeRideTheme {
    val extendedColors: SafeRideExtendedColors
        @Composable get() = LocalSafeRideColors.current
}

@Composable
fun SafeRideParentTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDarkTheme) SafeRideDarkColorScheme else SafeRideLightColorScheme
    val extendedColors = if (useDarkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalSafeRideColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SafeRideTypography,
            shapes = SafeRideShapes,
            content = content
        )
    }
}
