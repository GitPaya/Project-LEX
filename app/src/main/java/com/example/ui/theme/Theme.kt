package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class LexExtendedColors(
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val emerald: Color,
    val emeraldContainer: Color,
    val onEmeraldContainer: Color,
    val burgundy: Color,
    val burgundyContainer: Color,
    val onBurgundyContainer: Color,
    val heroOverlayStart: Color,
    val heroOverlayEnd: Color
)

val LightExtendedColors = LexExtendedColors(
    gold = BurnishedGold,
    goldContainer = SoftGoldTint,
    onGoldContainer = Color(0xFF5D410F),
    emerald = SageEmerald,
    emeraldContainer = EmeraldTint,
    onEmeraldContainer = Color(0xFF12422E),
    burgundy = LegalBurgundy,
    burgundyContainer = BurgundyTint,
    onBurgundyContainer = Color(0xFF5B1822),
    heroOverlayStart = Color(0x330E1726),
    heroOverlayEnd = Color(0xE60E1726)
)

val DarkExtendedColors = LexExtendedColors(
    gold = BrightBrass,
    goldContainer = DarkGoldTint,
    onGoldContainer = Color(0xFFF3D598),
    emerald = MintEmerald,
    emeraldContainer = DarkEmeraldTint,
    onEmeraldContainer = Color(0xFFA7E8C9),
    burgundy = CrimsonSoft,
    burgundyContainer = DarkBurgundyTint,
    onBurgundyContainer = Color(0xFFF3B0BA),
    heroOverlayStart = Color(0x400A101B),
    heroOverlayEnd = Color(0xF00A101B)
)

val LocalLexColors = staticCompositionLocalOf { LightExtendedColors }

private val LexLightColorScheme = lightColorScheme(
    primary = OxfordNavy,
    onPrimary = WarmParchment,
    primaryContainer = Color(0xFFDCE4F2),
    onPrimaryContainer = OxfordNavy,
    secondary = BurnishedGold,
    onSecondary = Color.White,
    secondaryContainer = SoftGoldTint,
    onSecondaryContainer = Color(0xFF51380C),
    tertiary = LegalBurgundy,
    onTertiary = Color.White,
    tertiaryContainer = BurgundyTint,
    onTertiaryContainer = Color(0xFF5C1924),
    background = WarmParchment,
    onBackground = InkCharcoal,
    surface = CreamCard,
    onSurface = InkCharcoal,
    surfaceVariant = SoftIvory,
    onSurfaceVariant = MutedInk,
    outline = SlateOutlineLight,
    outlineVariant = Color(0xFFE6DEC9),
    error = LegalBurgundy,
    onError = Color.White
)

private val LexDarkColorScheme = darkColorScheme(
    primary = BrightBrass,
    onPrimary = OxfordNavy,
    primaryContainer = OxfordSlate,
    onPrimaryContainer = ParchmentTextDark,
    secondary = MintEmerald,
    onSecondary = OxfordNavy,
    secondaryContainer = DarkEmeraldTint,
    onSecondaryContainer = Color(0xFFA7E8C9),
    tertiary = CrimsonSoft,
    onTertiary = OxfordNavy,
    tertiaryContainer = DarkBurgundyTint,
    onTertiaryContainer = Color(0xFFF3B0BA),
    background = MidnightBg,
    onBackground = ParchmentTextDark,
    surface = DeepChambers,
    onSurface = ParchmentTextDark,
    surfaceVariant = OxfordSlate,
    onSurfaceVariant = MutedTextDark,
    outline = SlateOutlineDark,
    outlineVariant = Color(0xFF1F2D45),
    error = CrimsonSoft,
    onError = OxfordNavy
)

val LexShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LexTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LexDarkColorScheme else LexLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalLexColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LexTypography,
            shapes = LexShapes,
            content = content
        )
    }
}
