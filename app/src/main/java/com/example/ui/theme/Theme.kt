package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkBrownColorScheme = darkColorScheme(
    primary = ParsibanPalettes.darkBrownPrimary,
    onPrimary = ParsibanPalettes.darkBrownOnPrimary,
    primaryContainer = ParsibanPalettes.darkBrownPrimaryContainer,
    onPrimaryContainer = Color(0xFFFFE7C7),
    secondary = ParsibanPalettes.darkBrownSecondary,
    onSecondary = Color(0xFF281607),
    secondaryContainer = Color(0xFF472D1B),
    onSecondaryContainer = Color(0xFFF6DFC8),
    tertiary = ParsibanPalettes.darkBrownTertiary,
    onTertiary = Color(0xFF0A241E),
    tertiaryContainer = Color(0xFF20453B),
    onTertiaryContainer = Color(0xFFCDECE2),
    background = ParsibanPalettes.darkBrownBg,
    onBackground = ParsibanPalettes.darkBrownText,
    surface = ParsibanPalettes.darkBrownSurface,
    onSurface = ParsibanPalettes.darkBrownText,
    surfaceVariant = ParsibanPalettes.darkBrownSurfaceVar,
    onSurfaceVariant = ParsibanPalettes.darkBrownTextSub,
    outline = ParsibanPalettes.darkBrownOutline,
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3F0B07),
    errorContainer = Color(0xFF6B1B14),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val PaperLightColorScheme = lightColorScheme(
    primary = Color(0xFF6B3E1E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF1DAC3),
    onPrimaryContainer = Color(0xFF2A1608),
    secondary = Color(0xFF8C5A34),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E4D4),
    onSecondaryContainer = Color(0xFF331D0B),
    tertiary = Color(0xFF2B6A61),
    onTertiary = Color.White,
    background = Color(0xFFFAF3E8),
    onBackground = Color(0xFF261A12),
    surface = Color(0xFFFFFBF4),
    onSurface = Color(0xFF261A12),
    surfaceVariant = Color(0xFFEFE3D3),
    onSurfaceVariant = Color(0xFF5D4635),
    outline = Color(0xFFB79E87)
)

private val MinimalSlateColorScheme = lightColorScheme(
    primary = Color(0xFF2E3A46),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE3EA),
    onPrimaryContainer = Color(0xFF141B22),
    secondary = Color(0xFF586573),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8EDF1),
    onSecondaryContainer = Color(0xFF202830),
    tertiary = Color(0xFF3F6E6A),
    background = Color(0xFFF7F8FA),
    onBackground = Color(0xFF161A1E),
    surface = Color.White,
    onSurface = Color(0xFF161A1E),
    surfaceVariant = Color(0xFFEBEEF2),
    onSurfaceVariant = Color(0xFF4F5A65),
    outline = Color(0xFFC2C9D2)
)

private val PersianClassicColorScheme = darkColorScheme(
    primary = Color(0xFF4CD2D2),
    onPrimary = Color(0xFF062528),
    primaryContainer = Color(0xFF114B5F),
    onPrimaryContainer = Color(0xFFC6F7F7),
    secondary = Color(0xFFE8C067),
    onSecondary = Color(0xFF2B1E04),
    secondaryContainer = Color(0xFF4F3B13),
    onSecondaryContainer = Color(0xFFFFECC2),
    tertiary = Color(0xFF9AC2F7),
    background = Color(0xFF0B162B),
    onBackground = Color(0xFFEEF3FC),
    surface = Color(0xFF13223E),
    onSurface = Color(0xFFEEF3FC),
    surfaceVariant = Color(0xFF1C3054),
    onSurfaceVariant = Color(0xFFB6C5E1),
    outline = Color(0xFF3B5784)
)

private val OceanicDeepColorScheme = darkColorScheme(
    primary = Color(0xFF70C4FF),
    onPrimary = Color(0xFF03233A),
    primaryContainer = Color(0xFF154467),
    onPrimaryContainer = Color(0xFFCBE9FF),
    secondary = Color(0xFF6BD8BA),
    onSecondary = Color(0xFF04261E),
    secondaryContainer = Color(0xFF18483E),
    background = Color(0xFF091924),
    onBackground = Color(0xFFE8F4FA),
    surface = Color(0xFF102534),
    onSurface = Color(0xFFE8F4FA),
    surfaceVariant = Color(0xFF1A3548),
    onSurfaceVariant = Color(0xFF9FC0D4),
    outline = Color(0xFF335B74)
)

private val EmeraldGardenColorScheme = lightColorScheme(
    primary = Color(0xFF1C6B4C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC9EEDF),
    onPrimaryContainer = Color(0xFF07281A),
    secondary = Color(0xFF4E7D5C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0EFE4),
    tertiary = Color(0xFF8A5D2E),
    background = Color(0xFFF3F9F5),
    onBackground = Color(0xFF10241A),
    surface = Color(0xFFFBFEFC),
    onSurface = Color(0xFF10241A),
    surfaceVariant = Color(0xFFE1EEE5),
    onSurfaceVariant = Color(0xFF3E5948),
    outline = Color(0xFF9CBAA7)
)

private val AmberSunsetColorScheme = darkColorScheme(
    primary = Color(0xFFFFB469),
    onPrimary = Color(0xFF3A1D03),
    primaryContainer = Color(0xFF643410),
    onPrimaryContainer = Color(0xFFFFE1C2),
    secondary = Color(0xFFE88D72),
    onSecondary = Color(0xFF3B1209),
    secondaryContainer = Color(0xFF5D2618),
    tertiary = Color(0xFFEAD484),
    background = Color(0xFF21120E),
    onBackground = Color(0xFFFBECE4),
    surface = Color(0xFF2E1A14),
    onSurface = Color(0xFFFBECE4),
    surfaceVariant = Color(0xFF42261D),
    onSurfaceVariant = Color(0xFFD6B5A7),
    outline = Color(0xFF7B4C3D)
)

private val HighContrastNightColorScheme = darkColorScheme(
    primary = Color(0xFFFFD84D),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF4A3D00),
    onPrimaryContainer = Color(0xFFFFF3B0),
    secondary = Color(0xFF6CF2FF),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF004852),
    tertiary = Color(0xFF9BFF9E),
    background = Color(0xFF050505),
    onBackground = Color.White,
    surface = Color(0xFF121212),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF222222),
    onSurfaceVariant = Color(0xFFE0E0E0),
    outline = Color(0xFF9E9E9E)
)

fun colorSchemeForTheme(themeId: ParsibanThemeId): ColorScheme = when (themeId) {
    ParsibanThemeId.DARK_BROWN -> DarkBrownColorScheme
    ParsibanThemeId.PAPER_LIGHT -> PaperLightColorScheme
    ParsibanThemeId.MINIMAL_SLATE -> MinimalSlateColorScheme
    ParsibanThemeId.PERSIAN_CLASSIC -> PersianClassicColorScheme
    ParsibanThemeId.OCEANIC_DEEP -> OceanicDeepColorScheme
    ParsibanThemeId.EMERALD_GARDEN -> EmeraldGardenColorScheme
    ParsibanThemeId.AMBER_SUNSET -> AmberSunsetColorScheme
    ParsibanThemeId.HIGH_CONTRAST_NIGHT -> HighContrastNightColorScheme
}

private val ParsibanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun ParsibanTheme(
    themeId: ParsibanThemeId = ParsibanThemeId.DARK_BROWN,
    fontId: ParsibanFontId = ParsibanFontId.VAZIRMATN,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colors = colorSchemeForTheme(themeId)
    val typography = buildParsibanTypography(fontId.fontFamily, fontScale)
    MaterialTheme(
        colorScheme = colors,
        typography = typography,
        shapes = ParsibanShapes,
        content = content
    )
}
