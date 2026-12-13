package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LunarDarkColorScheme = darkColorScheme(
    primary = MoonGold,
    onPrimary = DeepSpaceVoid,
    primaryContainer = MoonGoldDark,
    onPrimaryContainer = MoonGold,
    secondary = CraterTeal,
    onSecondary = DeepSpaceVoid,
    secondaryContainer = CraterTealDark,
    onSecondaryContainer = CraterTeal,
    tertiary = CometBlue,
    onTertiary = DeepSpaceVoid,
    error = NebulaCoral,
    onError = DeepSpaceVoid,
    errorContainer = NebulaCoralDark,
    onErrorContainer = NebulaCoral,
    background = DeepSpaceVoid,
    onBackground = StarlightWhite,
    surface = LunarSlateSurface,
    onSurface = StarlightWhite,
    surfaceVariant = LunarSlateElevated,
    onSurfaceVariant = MoonDustMuted,
    outline = LunarBorder
)

private val MoonShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun MoonOPolyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LunarDarkColorScheme,
        typography = MoonTypography,
        shapes = MoonShapes,
        content = content
    )
}
