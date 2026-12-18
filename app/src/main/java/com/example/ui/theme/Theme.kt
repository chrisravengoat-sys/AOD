package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val EclipseDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = PureBlack,
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = TextPrimary,
    secondary = LuminousViolet,
    onSecondary = PureBlack,
    secondaryContainer = LuminousVioletContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = AmberPulse,
    onTertiary = PureBlack,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianOutline,
    error = CrimsonLow,
    onError = PureBlack
)

val EclipseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun EclipseAodTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EclipseDarkColorScheme,
        typography = Typography,
        shapes = EclipseShapes,
        content = content
    )
}
