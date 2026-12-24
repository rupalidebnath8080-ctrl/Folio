package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val FolioDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ChampagneOnPrimary,
    primaryContainer = ChampagneContainer,
    onPrimaryContainer = ChampagneOnContainer,
    secondary = AlpineSlate,
    onSecondary = AlpineOnSecondary,
    secondaryContainer = AlpineContainer,
    onSecondaryContainer = AlpineOnContainer,
    tertiary = OfflineEmerald,
    background = ObsidianBackground,
    onBackground = GalleryIvory,
    surface = ObsidianSurface,
    onSurface = GalleryIvory,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = GalleryMuted,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceContainerHigh,
    surfaceContainerHighest = ObsidianOutlineVariant,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant
)

private val FolioLightColorScheme = lightColorScheme(
    primary = BurnishedAmber,
    onPrimary = BurnishedOnPrimary,
    primaryContainer = BurnishedContainer,
    onPrimaryContainer = BurnishedOnContainer,
    secondary = DeepSlate,
    onSecondary = AlabasterSurface,
    secondaryContainer = AlabasterSurfaceContainerHigh,
    onSecondaryContainer = InkCharcoal,
    tertiary = OfflineEmerald,
    background = AlabasterBackground,
    onBackground = InkCharcoal,
    surface = AlabasterSurface,
    onSurface = InkCharcoal,
    surfaceVariant = AlabasterSurfaceVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = AlabasterSurface,
    surfaceContainerLow = AlabasterBackground,
    surfaceContainer = AlabasterSurfaceContainer,
    surfaceContainerHigh = AlabasterSurfaceContainerHigh,
    surfaceContainerHighest = AlabasterOutlineVariant,
    outline = AlabasterOutline,
    outlineVariant = AlabasterOutlineVariant
)

val FolioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FolioTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FolioDarkColorScheme else FolioLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FolioTypography,
        shapes = FolioShapes,
        content = content
    )
}
