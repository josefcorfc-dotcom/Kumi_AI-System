package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AlephDarkColorScheme = darkColorScheme(
    primary = Cyan400,
    onPrimary = Obsidian950,
    primaryContainer = Cyan950,
    onPrimaryContainer = Cyan300,
    secondary = Emerald400,
    onSecondary = Obsidian950,
    secondaryContainer = Emerald950,
    onSecondaryContainer = Emerald300,
    tertiary = Violet400,
    onTertiary = Obsidian950,
    tertiaryContainer = Violet950,
    onTertiaryContainer = Violet300,
    background = Obsidian950,
    onBackground = Slate100,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    surfaceContainerLowest = Obsidian950,
    surfaceContainerLow = Slate900,
    surfaceContainer = Slate850,
    surfaceContainerHigh = Slate800,
    surfaceContainerHighest = Slate700,
    outline = Slate700,
    outlineVariant = Slate800,
    error = Rose400,
    onError = Obsidian950,
    errorContainer = Rose950,
    onErrorContainer = Rose400
)

private val AlephShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlephSigmaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AlephDarkColorScheme,
        typography = Typography,
        shapes = AlephShapes,
        content = content
    )
}
