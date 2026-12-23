package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.AccentTheme

enum class WishbookStyle(
    val storageKey: String,
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewBg: Color,
) {
    NEUTRAL(
        storageKey = "NEUTRAL",
        label = "Prefer not to say",
        shortLabel = "Neutral",
        subtitle = "Silver & slate",
        previewPrimary = Color(0xFF475569),
        previewSecondary = Color(0xFF94A3B8),
        previewBg = Color(0xFFE5E7EB),
    ),
    MALE(
        storageKey = "MALE",
        label = "Male",
        shortLabel = "Male",
        subtitle = "Navy & steel",
        previewPrimary = Color(0xFF1B4965),
        previewSecondary = Color(0xFFA66E24),
        previewBg = Color(0xFFDFECF5),
    ),
    FEMALE(
        storageKey = "FEMALE",
        label = "Female",
        shortLabel = "Female",
        subtitle = "Cream & coral",
        previewPrimary = Color(0xFFD4455B),
        previewSecondary = Color(0xFFC4831D),
        previewBg = Color(0xFFFCE4E8),
    );

    fun defaultAccent(): AccentTheme = when (this) {
        NEUTRAL -> AccentTheme.SAGE
        MALE -> AccentTheme.SKY
        FEMALE -> AccentTheme.CORAL
    }

    fun confettiColors(): List<Color> = when (this) {
        NEUTRAL -> listOf(
            Color(0xFF475569),
            Color(0xFF94A3B8),
            Color(0xFFCBD5E1),
            Color(0xFF3F625A),
            Color(0xFF64748B),
            Color(0xFFE2E8F0),
        )
        MALE -> listOf(
            Color(0xFF1B4965),
            Color(0xFF2B74A3),
            Color(0xFFA66E24),
            Color(0xFF1D6F66),
            Color(0xFF6FAFD9),
            Color(0xFF4B6478),
        )
        FEMALE -> listOf(
            Color(0xFFD4455B),
            Color(0xFFF4BA58),
            Color(0xFF2E7D67),
            Color(0xFF724AB0),
            Color(0xFF2B74A3),
            Color(0xFFEE8DC1),
        )
    }

    companion object {
        fun fromKey(key: String?): WishbookStyle =
            entries.firstOrNull { it.storageKey == key } ?: NEUTRAL
    }
}

// ---------- FEMALE (Current warm cream & berry coral) ----------
val LinenCream = Color(0xFFFFF8F1)
val CardWhite = Color(0xFFFFFFFF)
val PeachParchment = Color(0xFFFFF1E6)
val SoftBlush = Color(0xFFFDEEF0)
val ParchmentBorder = Color(0xFFEFE2D8)
val WarmEspresso = Color(0xFF231A1D)
val DustyPlum = Color(0xFF6B5B61)

val BerryCoral = Color(0xFFD4455B)
val BerryCoralDeep = Color(0xFFB33246)
val BerryCoralSoft = Color(0xFFFCE4E8)

val CandlelightGold = Color(0xFFC4831D)
val CandlelightGoldSoft = Color(0xFFFFF2D6)

val PartySage = Color(0xFF2E7D67)
val PartySageSoft = Color(0xFFE4F4EE)

val SoftError = Color(0xFFBA1A1A)
val SoftErrorContainer = Color(0xFFFFDAD6)

val DarkPlumBg = Color(0xFF171115)
val DarkPlumCard = Color(0xFF231A20)
val DarkPlumSurfaceHigh = Color(0xFF2E222A)
val DarkParchmentBorder = Color(0xFF42323B)
val DarkIvoryText = Color(0xFFFAF2ED)
val DarkMutedText = Color(0xFFCBB8BF)

val DarkBerryCoral = Color(0xFFF26D82)
val DarkBerryCoralContainer = Color(0xFF5A1D29)
val DarkGold = Color(0xFFF4BA58)
val DarkGoldContainer = Color(0xFF4C3309)
val DarkSage = Color(0xFF6CC5A8)
val DarkSageContainer = Color(0xFF173D31)

// ---------- NEUTRAL (Silver, platinum & slate) ----------
val SilverMistBg = Color(0xFFF3F4F6)
val SilverSurface = Color(0xFFECEFF2)
val SilverSurfaceHigh = Color(0xFFE3E7EC)
val SilverBorder = Color(0xFFD4DAE1)
val SlateInk = Color(0xFF111827)
val SlateMutedInk = Color(0xFF525E6E)

val GraphitePrimary = Color(0xFF475569)
val GraphitePrimaryContainer = Color(0xFFE2E8F0)
val GraphiteOnPrimaryContainer = Color(0xFF1E293B)
val PewterSecondary = Color(0xFF64748B)
val PewterSecondaryContainer = Color(0xFFE8ECF0)
val MineralTertiary = Color(0xFF3F625A)
val MineralTertiaryContainer = Color(0xFFE0ECE9)

val DarkGraphiteBg = Color(0xFF111317)
val DarkGraphiteCard = Color(0xFF1B1F26)
val DarkGraphiteSurfaceHigh = Color(0xFF252A33)
val DarkGraphiteBorder = Color(0xFF363D49)
val DarkSilverText = Color(0xFFF1F5F9)
val DarkSilverMuted = Color(0xFFB3BECB)

// ---------- MALE (Midnight navy, steel blue & brushed brass) ----------
val StoneIceBg = Color(0xFFF3F6FA)
val SteelSurface = Color(0xFFE8EFF6)
val SteelSurfaceHigh = Color(0xFFDDE7F0)
val SteelBorder = Color(0xFFC9D7E5)
val MidnightInk = Color(0xFF101D2A)
val SteelMutedInk = Color(0xFF4A5D70)

val NavyPrimary = Color(0xFF1B4965)
val NavyPrimaryContainer = Color(0xFFD9E9F4)
val NavyOnPrimaryContainer = Color(0xFF0E2B3E)
val BrassSecondary = Color(0xFFA66E24)
val BrassSecondaryContainer = Color(0xFFF7ECD9)
val PineTealTertiary = Color(0xFF1D6F66)
val PineTealTertiaryContainer = Color(0xFFD9EFEC)

val DarkNavyBg = Color(0xFF0C131C)
val DarkNavyCard = Color(0xFF15202D)
val DarkNavySurfaceHigh = Color(0xFF1E2D3E)
val DarkNavyBorder = Color(0xFF2E4257)
val DarkIceText = Color(0xFFEFF5FA)
val DarkIceMuted = Color(0xFFAFC1D3)

data class StationeryAccent(
    val container: Color,
    val accent: Color,
    val onAccent: Color = Color.White,
    val softBadge: Color,
    val border: Color,
)

fun AccentTheme.toPalette(isDark: Boolean): StationeryAccent = when (this) {
    AccentTheme.CORAL -> if (isDark) {
        StationeryAccent(Color(0xFF3A1E24), Color(0xFFF26D82), Color(0xFF2D0A10), Color(0xFF54252E), Color(0xFF6D3340))
    } else {
        StationeryAccent(Color(0xFFFFEFF1), Color(0xFFD4455B), Color.White, Color(0xFFFCDDE2), Color(0xFFF4C5CD))
    }
    AccentTheme.GOLD -> if (isDark) {
        StationeryAccent(Color(0xFF352814), Color(0xFFF4BA58), Color(0xFF2B1B00), Color(0xFF4B3817), Color(0xFF694D1E))
    } else {
        StationeryAccent(Color(0xFFFFF6E4), Color(0xFFC4831D), Color.White, Color(0xFFFBEBC7), Color(0xFFF1D7A0))
    }
    AccentTheme.SAGE -> if (isDark) {
        StationeryAccent(Color(0xFF172D26), Color(0xFF6CC5A8), Color(0xFF002117), Color(0xFF204237), Color(0xFF2E5C4E))
    } else {
        StationeryAccent(Color(0xFFECF7F2), Color(0xFF2E7D67), Color.White, Color(0xFFD6EDE4), Color(0xFFB7DEC8))
    }
    AccentTheme.LAVENDER -> if (isDark) {
        StationeryAccent(Color(0xFF291F38), Color(0xFFC3A1F0), Color(0xFF220D40), Color(0xFF3B2B52), Color(0xFF533D73))
    } else {
        StationeryAccent(Color(0xFFF5F0FC), Color(0xFF724AB0), Color.White, Color(0xFFE7DAF7), Color(0xFFD5C1EE))
    }
    AccentTheme.SKY -> if (isDark) {
        StationeryAccent(Color(0xFF162836), Color(0xFF7AC2EE), Color(0xFF001E30), Color(0xFF1F394D), Color(0xFF2E536E))
    } else {
        StationeryAccent(Color(0xFFECF5FC), Color(0xFF2B74A3), Color.White, Color(0xFFD5E9F8), Color(0xFFB7D7F0))
    }
    AccentTheme.ROSE -> if (isDark) {
        StationeryAccent(Color(0xFF361D2E), Color(0xFFEE8DC1), Color(0xFF2F0820), Color(0xFF4F2843), Color(0xFF6D395D))
    } else {
        StationeryAccent(Color(0xFFFDF0F6), Color(0xFFBA3D7B), Color.White, Color(0xFFF8DAEA), Color(0xFFEDBCDA))
    }
}
