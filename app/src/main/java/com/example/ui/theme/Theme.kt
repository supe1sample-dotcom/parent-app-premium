package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SafeRideExtendedColors(
    val primaryTint: Color = SafeRidePrimaryTint,
    val blueBg: Color = SafeRideBlueBg,
    val surfaceCard: Color = SafeRideSurfaceCard,
    val mutedText: Color = SafeRideMutedText,
    val outlineStrong: Color = SafeRideOutlineStrong,
    val success: Color = SafeRideSuccess,
    val successBg: Color = SafeRideSuccessBg,
    val warning: Color = SafeRideWarning,
    val warningBg: Color = SafeRideWarningBg,
    val errorBg: Color = SafeRideErrorBg
)

val LocalSafeRideColors = staticCompositionLocalOf { SafeRideExtendedColors() }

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
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalSafeRideColors provides SafeRideExtendedColors()) {
        MaterialTheme(
            colorScheme = SafeRideLightColorScheme,
            typography = SafeRideTypography,
            shapes = SafeRideShapes,
            content = content
        )
    }
}
