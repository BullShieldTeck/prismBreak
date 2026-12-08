package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun PrismBreakTheme(
    activeGameTheme: GameTheme = GameThemes.NeonCyber,
    content: @Composable () -> Unit
) {
    val colorScheme = if (activeGameTheme.isLight) {
        lightColorScheme(
            primary = activeGameTheme.accentPrimary,
            onPrimary = activeGameTheme.onAccentPrimary,
            primaryContainer = activeGameTheme.surfaceCard,
            onPrimaryContainer = activeGameTheme.textPrimary,
            secondary = activeGameTheme.accentSecondary,
            onSecondary = Color.White,
            secondaryContainer = activeGameTheme.surfaceElevated,
            onSecondaryContainer = activeGameTheme.textPrimary,
            tertiary = activeGameTheme.accentTertiary,
            onTertiary = Color.White,
            background = activeGameTheme.bgBottom,
            onBackground = activeGameTheme.textPrimary,
            surface = activeGameTheme.surfaceCard,
            onSurface = activeGameTheme.textPrimary,
            surfaceVariant = activeGameTheme.surfaceElevated,
            onSurfaceVariant = activeGameTheme.textSecondary,
            outline = activeGameTheme.cardBorder,
            error = DangerRed,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = activeGameTheme.accentPrimary,
            onPrimary = activeGameTheme.onAccentPrimary,
            primaryContainer = activeGameTheme.surfaceCard,
            onPrimaryContainer = activeGameTheme.textPrimary,
            secondary = activeGameTheme.accentSecondary,
            onSecondary = DeepSpaceBlack,
            secondaryContainer = activeGameTheme.surfaceElevated,
            onSecondaryContainer = activeGameTheme.textPrimary,
            tertiary = activeGameTheme.accentTertiary,
            onTertiary = DeepSpaceBlack,
            background = activeGameTheme.bgBottom,
            onBackground = activeGameTheme.textPrimary,
            surface = activeGameTheme.surfaceCard,
            onSurface = activeGameTheme.textPrimary,
            surfaceVariant = activeGameTheme.surfaceElevated,
            onSurfaceVariant = activeGameTheme.textSecondary,
            outline = activeGameTheme.accentPrimary.copy(alpha = 0.45f),
            error = DangerRed,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
