package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LpDarkColorScheme = darkColorScheme(
    primary = RoyalViolet,
    onPrimary = OnAccent,
    primaryContainer = DeepIris,
    onPrimaryContainer = SoftLavender,
    secondary = ElectricAmethyst,
    onSecondary = OnAccent,
    secondaryContainer = ElevatedPlum,
    onSecondaryContainer = InkPrimary,
    tertiary = LuminousOrchid,
    onTertiary = OnAccent,
    background = ObsidianBg,
    onBackground = InkPrimary,
    surface = MidnightSurface,
    onSurface = InkPrimary,
    surfaceVariant = VelvetCard,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = VelvetCard,
    surfaceContainerHigh = ElevatedPlum,
    surfaceContainerHighest = ColorTokens.SurfaceHighest,
    outline = GlassBorder,
    outlineVariant = SubtleDivider,
    error = HeartCrimson,
    onError = OnAccent
)

private object ColorTokens {
    val SurfaceHighest = androidx.compose.ui.graphics.Color(0xFF2D1F4F)
}

val LpShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LPMessageTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LpDarkColorScheme,
        typography = Typography,
        shapes = LpShapes,
        content = content
    )
}
