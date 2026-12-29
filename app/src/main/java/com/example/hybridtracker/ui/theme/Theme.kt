package com.example.hybridtracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val HybridDarkColorScheme = darkColorScheme(
    primary = ElectricLime,        // Swap to CrispOrange anytime
    onPrimary = TextOnAccent,
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondary
)

@Composable
fun HybridTrackerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HybridDarkColorScheme,
        typography = AppTypography,
        content = content
    )
}