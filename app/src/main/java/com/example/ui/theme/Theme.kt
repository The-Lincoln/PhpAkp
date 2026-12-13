package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DroidCleanColorScheme = darkColorScheme(
    primary = Cyan400,
    onPrimary = Slate950,
    primaryContainer = Cyan950,
    onPrimaryContainer = Cyan300,
    secondary = Blue600,
    onSecondary = Slate100,
    secondaryContainer = Slate800,
    onSecondaryContainer = Slate300,
    tertiary = Amber400,
    onTertiary = Slate950,
    tertiaryContainer = Amber950,
    onTertiaryContainer = Amber300,
    error = Rose400,
    onError = Slate950,
    errorContainer = Rose950,
    onErrorContainer = Rose300,
    background = Slate900,
    onBackground = Slate100,
    surface = Slate950,
    onSurface = Slate100,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    outline = Slate700,
    outlineVariant = Slate800
)

private val DroidCleanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun DroidCleanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DroidCleanColorScheme,
        typography = DroidCleanTypography,
        shapes = DroidCleanShapes,
        content = content
    )
}
