package com.noha.geomenow.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LightColorScheme = lightColorScheme(
    primary = GeoMeNowColors.Teal500,
    onPrimary = GeoMeNowColors.White,
    primaryContainer = GeoMeNowColors.Teal50,
    onPrimaryContainer = GeoMeNowColors.Teal900,
    secondary = GeoMeNowColors.Teal700,
    onSecondary = GeoMeNowColors.White,
    secondaryContainer = GeoMeNowColors.Teal100,
    onSecondaryContainer = GeoMeNowColors.Teal900,
    tertiary = GeoMeNowColors.AiPurple,
    onTertiary = GeoMeNowColors.White,
    tertiaryContainer = GeoMeNowColors.AiSurface,
    onTertiaryContainer = GeoMeNowColors.OnAi,
    background = GeoMeNowColors.Neutral50,
    onBackground = GeoMeNowColors.Neutral900,
    surface = GeoMeNowColors.White,
    onSurface = GeoMeNowColors.Neutral900,
    surfaceVariant = GeoMeNowColors.Neutral100,
    onSurfaceVariant = GeoMeNowColors.Neutral600,
    outline = GeoMeNowColors.Outline,
    outlineVariant = GeoMeNowColors.OutlineSubtle,
    error = GeoMeNowColors.Error,
    onError = GeoMeNowColors.White,
    errorContainer = GeoMeNowColors.ErrorContainer,
    onErrorContainer = GeoMeNowColors.OnError,
    inverseSurface = GeoMeNowColors.Neutral900,
    inverseOnSurface = GeoMeNowColors.White,
    inversePrimary = GeoMeNowColors.Teal300,
    scrim = GeoMeNowColors.Scrim
)

private val ColorSchemeDarkAiContainer = androidx.compose.ui.graphics.Color(0xFF3A2A5C)

private val DarkColorScheme = darkColorScheme(
    primary = GeoMeNowColors.Teal300,
    onPrimary = GeoMeNowColors.Teal900,
    primaryContainer = GeoMeNowColors.Teal700,
    onPrimaryContainer = GeoMeNowColors.Teal50,
    secondary = GeoMeNowColors.Teal100,
    onSecondary = GeoMeNowColors.Teal900,
    secondaryContainer = GeoMeNowColors.Teal700,
    onSecondaryContainer = GeoMeNowColors.Teal50,
    tertiary = GeoMeNowColors.AiPurple,
    onTertiary = GeoMeNowColors.White,
    tertiaryContainer = ColorSchemeDarkAiContainer,
    onTertiaryContainer = GeoMeNowColors.AiSurface,
    background = GeoMeNowColors.DarkBackground,
    onBackground = GeoMeNowColors.White,
    surface = GeoMeNowColors.DarkSurface,
    onSurface = GeoMeNowColors.White,
    surfaceVariant = GeoMeNowColors.DarkSurfaceVariant,
    onSurfaceVariant = GeoMeNowColors.Neutral400,
    outline = GeoMeNowColors.Neutral700,
    outlineVariant = GeoMeNowColors.Neutral800,
    error = GeoMeNowColors.Error,
    onError = GeoMeNowColors.White,
    errorContainer = GeoMeNowColors.OnError,
    onErrorContainer = GeoMeNowColors.ErrorContainer,
    scrim = GeoMeNowColors.Scrim
)

data class GeoMeNowThemeExtended(
    val colors: GeoMeNowColors = GeoMeNowColors,
    val spacing: GeoMeNowSpacing = GeoMeNowSpacing,
    val shapes: GeoMeNowShapes = GeoMeNowShapes,
    val elevation: GeoMeNowElevation = GeoMeNowElevation,
    val type: GeoMeNowType = GeoMeNowType
)

val LocalGeoMeNowTheme = staticCompositionLocalOf { GeoMeNowThemeExtended() }

object GeoTheme {
    val colors: GeoMeNowColors
        @Composable
        @ReadOnlyComposable
        get() = LocalGeoMeNowTheme.current.colors

    val spacing: GeoMeNowSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalGeoMeNowTheme.current.spacing

    val shapes: GeoMeNowShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalGeoMeNowTheme.current.shapes

    val elevation: GeoMeNowElevation
        @Composable
        @ReadOnlyComposable
        get() = LocalGeoMeNowTheme.current.elevation

    val type: GeoMeNowType
        @Composable
        @ReadOnlyComposable
        get() = LocalGeoMeNowTheme.current.type

    val colorScheme: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme
}

@Composable
fun GeoMeNowTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    CompositionLocalProvider(LocalGeoMeNowTheme provides GeoMeNowThemeExtended()) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GeoMeNowTypography,
            shapes = GeoMeNowMaterialShapes,
            content = content
        )
    }
}
