package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ObsidianDarkScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianBg,
    primaryContainer = Color(0xFF0A332E),
    onPrimaryContainer = ElectricCyan,
    secondary = AmberGold,
    onSecondary = ObsidianBg,
    secondaryContainer = Color(0xFF36260E),
    onSecondaryContainer = AmberGold,
    tertiary = CoralRose,
    onTertiary = Color.White,
    background = ObsidianBg,
    onBackground = AlabasterText,
    surface = ObsidianSurface,
    onSurface = AlabasterText,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = MutedSlateText,
    outline = ObsidianOutline,
)

private val IvoryLightScheme = lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6FAF2),
    onPrimaryContainer = Color(0xFF00382F),
    secondary = WarmAmberDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEBC8),
    onSecondaryContainer = Color(0xFF422300),
    tertiary = CoralRose,
    onTertiary = Color.White,
    background = IvoryBg,
    onBackground = InkDarkText,
    surface = IvorySurface,
    onSurface = InkDarkText,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = InkMutedText,
    outline = IvoryOutline,
)

val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AllFontsKeysTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ObsidianDarkScheme else IvoryLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = StudioShapes,
        content = content,
    )
}
