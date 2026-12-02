package com.radiofree.wave.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class RadioFreeExtraColors(
    val topBarContainer: Color,
    val topBarIcon: Color,
    val border: Color,
    val stationIconBg: Color,
    val stationFallbackText: Color,
    val activeCardHighlight: Color,
)

private val DarkExtraColors = RadioFreeExtraColors(
    topBarContainer = DarkTopBar,
    topBarIcon = DarkPrimaryLight,
    border = DarkBorder,
    stationIconBg = DarkStationIconBg,
    stationFallbackText = DarkStationFallbackText,
    activeCardHighlight = DarkCardHover,
)

private val LightExtraColors = RadioFreeExtraColors(
    topBarContainer = LightTopBar,
    topBarIcon = LightPrimary,
    border = LightBorder,
    stationIconBg = LightStationIconBg,
    stationFallbackText = LightStationFallbackText,
    activeCardHighlight = LightPrimaryContainer,
)

val LocalRadioFreeColors = staticCompositionLocalOf { DarkExtraColors }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryLight,
    onPrimary = Color(0xFF0A1D36),
    primaryContainer = DarkPrimary,
    onPrimaryContainer = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder,
    error = ErrorRed,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightPrimaryHover,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextMuted,
    outline = LightBorder,
    error = ErrorRed,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7A1C1C),
)

@Composable
fun RadioFreeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalRadioFreeColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RadioFreeTypography,
            content = content,
        )
    }
}
