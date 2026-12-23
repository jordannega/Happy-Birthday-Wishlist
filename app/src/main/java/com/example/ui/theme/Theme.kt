package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalWishbookStyle = staticCompositionLocalOf { WishbookStyle.NEUTRAL }

// ---------- FEMALE (Cream & Berry Coral) ----------
private val FemaleLightScheme = lightColorScheme(
    primary = BerryCoral,
    onPrimary = Color.White,
    primaryContainer = BerryCoralSoft,
    onPrimaryContainer = BerryCoralDeep,
    secondary = CandlelightGold,
    onSecondary = Color.White,
    secondaryContainer = CandlelightGoldSoft,
    onSecondaryContainer = Color(0xFF5D3A00),
    tertiary = PartySage,
    onTertiary = Color.White,
    tertiaryContainer = PartySageSoft,
    onTertiaryContainer = Color(0xFF104032),
    background = LinenCream,
    onBackground = WarmEspresso,
    surface = CardWhite,
    onSurface = WarmEspresso,
    surfaceVariant = PeachParchment,
    onSurfaceVariant = DustyPlum,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFFFFBF7),
    surfaceContainer = PeachParchment,
    surfaceContainerHigh = SoftBlush,
    surfaceContainerHighest = Color(0xFFF5E6DB),
    outline = Color(0xFFD8C5B8),
    outlineVariant = ParchmentBorder,
    error = SoftError,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = Color(0xFF410002),
)

private val FemaleDarkScheme = darkColorScheme(
    primary = DarkBerryCoral,
    onPrimary = Color(0xFF3F0313),
    primaryContainer = DarkBerryCoralContainer,
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = DarkGold,
    onSecondary = Color(0xFF3D2700),
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = Color(0xFFFFE0AA),
    tertiary = DarkSage,
    onTertiary = Color(0xFF00382B),
    tertiaryContainer = DarkSageContainer,
    onTertiaryContainer = Color(0xFFA7EFD6),
    background = DarkPlumBg,
    onBackground = DarkIvoryText,
    surface = DarkPlumCard,
    onSurface = DarkIvoryText,
    surfaceVariant = DarkPlumSurfaceHigh,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = Color(0xFF120D10),
    surfaceContainerLow = DarkPlumCard,
    surfaceContainer = DarkPlumSurfaceHigh,
    surfaceContainerHigh = Color(0xFF382A33),
    surfaceContainerHighest = Color(0xFF45343E),
    outline = Color(0xFF6B5661),
    outlineVariant = DarkParchmentBorder,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

// ---------- NEUTRAL (Silver, Platinum & Slate) ----------
private val NeutralLightScheme = lightColorScheme(
    primary = GraphitePrimary,
    onPrimary = Color.White,
    primaryContainer = GraphitePrimaryContainer,
    onPrimaryContainer = GraphiteOnPrimaryContainer,
    secondary = PewterSecondary,
    onSecondary = Color.White,
    secondaryContainer = PewterSecondaryContainer,
    onSecondaryContainer = Color(0xFF1F2937),
    tertiary = MineralTertiary,
    onTertiary = Color.White,
    tertiaryContainer = MineralTertiaryContainer,
    onTertiaryContainer = Color(0xFF15342D),
    background = SilverMistBg,
    onBackground = SlateInk,
    surface = CardWhite,
    onSurface = SlateInk,
    surfaceVariant = SilverSurface,
    onSurfaceVariant = SlateMutedInk,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFF9FAFB),
    surfaceContainer = SilverSurface,
    surfaceContainerHigh = SilverSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDBE0E6),
    outline = Color(0xFFB8C2CE),
    outlineVariant = SilverBorder,
    error = SoftError,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = Color(0xFF410002),
)

private val NeutralDarkScheme = darkColorScheme(
    primary = Color(0xFFCBD5E1),
    onPrimary = Color(0xFF111827),
    primaryContainer = Color(0xFF2D3542),
    onPrimaryContainer = Color(0xFFE2E8F0),
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF27303C),
    onSecondaryContainer = Color(0xFFCBD5E1),
    tertiary = Color(0xFF86B6A7),
    onTertiary = Color(0xFF0B2921),
    tertiaryContainer = Color(0xFF1D3B34),
    onTertiaryContainer = Color(0xFFC0E5D9),
    background = DarkGraphiteBg,
    onBackground = DarkSilverText,
    surface = DarkGraphiteCard,
    onSurface = DarkSilverText,
    surfaceVariant = DarkGraphiteSurfaceHigh,
    onSurfaceVariant = DarkSilverMuted,
    surfaceContainerLowest = Color(0xFF0C0E11),
    surfaceContainerLow = DarkGraphiteCard,
    surfaceContainer = DarkGraphiteSurfaceHigh,
    surfaceContainerHigh = Color(0xFF2F3540),
    surfaceContainerHighest = Color(0xFF3B4351),
    outline = Color(0xFF566070),
    outlineVariant = DarkGraphiteBorder,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

// ---------- MALE (Navy, Steel Blue & Brushed Brass) ----------
private val MaleLightScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyPrimaryContainer,
    onPrimaryContainer = NavyOnPrimaryContainer,
    secondary = BrassSecondary,
    onSecondary = Color.White,
    secondaryContainer = BrassSecondaryContainer,
    onSecondaryContainer = Color(0xFF4A2E07),
    tertiary = PineTealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = PineTealTertiaryContainer,
    onTertiaryContainer = Color(0xFF0A3934),
    background = StoneIceBg,
    onBackground = MidnightInk,
    surface = CardWhite,
    onSurface = MidnightInk,
    surfaceVariant = SteelSurface,
    onSurfaceVariant = SteelMutedInk,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = SteelSurface,
    surfaceContainerHigh = SteelSurfaceHigh,
    surfaceContainerHighest = Color(0xFFD2DFEC),
    outline = Color(0xFFAEC2D6),
    outlineVariant = SteelBorder,
    error = SoftError,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = Color(0xFF410002),
)

private val MaleDarkScheme = darkColorScheme(
    primary = Color(0xFF6FAFD9),
    onPrimary = Color(0xFF072336),
    primaryContainer = Color(0xFF173A54),
    onPrimaryContainer = Color(0xFFCDE7FA),
    secondary = Color(0xFFE5B262),
    onSecondary = Color(0xFF3A2300),
    secondaryContainer = Color(0xFF4A310B),
    onSecondaryContainer = Color(0xFFFFE0AA),
    tertiary = Color(0xFF63C4B8),
    onTertiary = Color(0xFF003731),
    tertiaryContainer = Color(0xFF103F3A),
    onTertiaryContainer = Color(0xFFA9EFE6),
    background = DarkNavyBg,
    onBackground = DarkIceText,
    surface = DarkNavyCard,
    onSurface = DarkIceText,
    surfaceVariant = DarkNavySurfaceHigh,
    onSurfaceVariant = DarkIceMuted,
    surfaceContainerLowest = Color(0xFF080E15),
    surfaceContainerLow = DarkNavyCard,
    surfaceContainer = DarkNavySurfaceHigh,
    surfaceContainerHigh = Color(0xFF273A4F),
    surfaceContainerHighest = Color(0xFF324860),
    outline = Color(0xFF4A647E),
    outlineVariant = DarkNavyBorder,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val WishbookShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun WishbookTheme(
    style: WishbookStyle = WishbookStyle.NEUTRAL,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = when (style) {
        WishbookStyle.NEUTRAL -> if (darkTheme) NeutralDarkScheme else NeutralLightScheme
        WishbookStyle.MALE -> if (darkTheme) MaleDarkScheme else MaleLightScheme
        WishbookStyle.FEMALE -> if (darkTheme) FemaleDarkScheme else FemaleLightScheme
    }
    CompositionLocalProvider(LocalWishbookStyle provides style) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = WishbookShapes,
            content = content,
        )
    }
}
