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
    val panelTop: Color,
    val panelMid: Color,
    val panelBottom: Color,
    val recessed: Color,
    val metalTop: Color,
    val metalMid: Color,
    val metalBottom: Color,
)

private val DarkExtraColors = RadioFreeExtraColors(
    topBarContainer = DarkTopBar,
    topBarIcon = DarkTextPrimary,
    border = DarkBorder,
    stationIconBg = DarkStationIconBg,
    stationFallbackText = DarkStationFallbackText,
    activeCardHighlight = DarkCardHover,
    panelTop = DarkPanelTop,
    panelMid = DarkPanelMid,
    panelBottom = DarkPanelBottom,
    recessed = DarkRecessed,
    metalTop = DarkMetalTop,
    metalMid = DarkMetalMid,
    metalBottom = DarkMetalBottom,
)

private val LightExtraColors = RadioFreeExtraColors(
    topBarContainer = LightTopBar,
    topBarIcon = LightTextPrimary,
    border = LightBorder,
    stationIconBg = LightStationIconBg,
    stationFallbackText = LightStationFallbackText,
    activeCardHighlight = LightCardHover,
    panelTop = LightPanelTop,
    panelMid = LightPanelMid,
    panelBottom = LightPanelBottom,
    recessed = LightRecessed,
    metalTop = LightMetalTop,
    metalMid = LightMetalMid,
    metalBottom = LightMetalBottom,
)

val LocalRadioFreeColors = staticCompositionLocalOf { DarkExtraColors }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = Color(0xFF5A3922),
    onPrimaryContainer = Color(0xFFFFE3CF),
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = Color(0xFF352A6B),
    onSecondaryContainer = Color(0xFFE4DCFF),
    tertiary = Color(0xFF5C8BFF),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextMuted,
    surfaceContainerLowest = Color(0xFF1A2028),
    surfaceContainerLow = Color(0xFF232A34),
    surfaceContainer = Color(0xFF2A323D),
    surfaceContainerHigh = Color(0xFF333C48),
    surfaceContainerHighest = Color(0xFF3C4654),
    outline = DarkBorder,
    error = ErrorRed,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = Color(0xFFFFE1CC),
    onPrimaryContainer = Color(0xFF5A2D0C),
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = Color(0xFFE7E0FF),
    onSecondaryContainer = Color(0xFF241A5C),
    tertiary = Color(0xFF3F6FD8),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextMuted,
    surfaceContainerLowest = Color(0xFFFFFDF9),
    surfaceContainerLow = Color(0xFFF8F5EE),
    surfaceContainer = Color(0xFFF4F0E7),
    surfaceContainerHigh = Color(0xFFEFEAE0),
    surfaceContainerHighest = Color(0xFFE9E3D8),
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
