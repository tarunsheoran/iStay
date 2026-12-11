package com.tarun.istay.ui.theme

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
    primary = BrandTeal,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = Color(0xFF3B4CCA),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3E6FF),
    onSecondaryContainer = Color(0xFF151F6B),
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = Color(0xFF5C3300),
    error = Red,
    onError = Color.White,
    errorContainer = RedContainerLight,
    onErrorContainer = Color(0xFF7A1418),
    background = LightBackground,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurface,
    surfaceContainerHighest = LightSurfaceVariant,
    outline = LightOutline,
    outlineVariant = Color(0xFFE5E5EA)
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF00382C),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = Color(0xFF9AA5FF),
    onSecondary = Color(0xFF151F6B),
    secondaryContainer = Color(0xFF26307F),
    onSecondaryContainer = Color(0xFFE3E6FF),
    tertiary = Amber,
    onTertiary = Color(0xFF3D2A05),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = Color(0xFFFFDDA6),
    error = Color(0xFFFF6B6E),
    onError = Color(0xFF3B1214),
    errorContainer = RedContainerDark,
    onErrorContainer = Color(0xFFFFC9C9),
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = Color(0xFF2C2C2E)
)

/** Generous, Apple-like rounded corners. */
val IStayShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * Dynamic colour (wallpaper-based colours on Android 12+) is OFF by default,
 * so iStay always looks like iStay, which is the same choice Apple makes for its apps.
 */
@Composable
fun IStayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = IStayShapes,
        content = content
    )
}
