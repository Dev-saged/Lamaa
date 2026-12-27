package com.lamma.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lamma.app.R
import com.lamma.app.data.preferences.ThemePreset

// Authentic Playing Card Colors (Always Crisp & Recognizable)
val CardPaperWhite = Color(0xFFFFFFFF)
val CardPaperIvory = Color(0xFFFFFDF8)
val SuitCrimson = Color(0xFFC62828)     // Authentic Hearts & Diamonds Ruby Red
val SuitOnyx = Color(0xFF181A1F)        // Authentic Spades & Clubs Deep Black
val GoldPrimary = Color(0xFFC59B27)     // Luxury Matte Gold Trim
val GoldLight = Color(0xFFE6C86E)
val CrimsonAccent = Color(0xFFC62828)
val GoldInk = Color(0xFF805C0E)         // ذهبي مقروء على الورق (تباين 5:1 فأكثر)
val PositiveGreen = Color(0xFF14724A)

data class LammaExtendedColors(
    val cardFace: Color,
    val cardInnerBorder: Color,
    val suitRed: Color,
    val suitBlack: Color,
    val goldAccent: Color,
    val positive: Color,
    val negative: Color,
    val felt: Color,
    val feltEdge: Color,
    val onFelt: Color,
    val isDark: Boolean,
    // حزام شريط الحالة: أغمق من رأس التطبيق، وأيقونات النظام فوقه فاتحة
    val statusBand: Color
)

val LocalLammaColors = staticCompositionLocalOf {
    LammaExtendedColors(
        cardFace = CardPaperWhite,
        cardInnerBorder = Color(0xFFE5D8B8),
        suitRed = SuitCrimson,
        suitBlack = SuitOnyx,
        goldAccent = GoldInk,
        positive = PositiveGreen,
        negative = SuitCrimson,
        felt = Color(0xFF1F5A45),
        feltEdge = Color(0xFF6B4A2B),
        onFelt = Color(0xFFF3EAD6),
        isDark = false,
        statusBand = Color(0xFF17402F)
    )
}

// MODEL 1 (DEFAULT): Royal Ivory Deck - Warm card-paper ivory, crisp white cards, gold trim, onyx & crimson suits
private val RoyalIvoryColors = lightColorScheme(
    primary = Color(0xFF181A1F),          // Onyx Suit Black for strong luxury buttons & headers
    onPrimary = Color(0xFFFFFDF8),
    primaryContainer = Color(0xFFF3EAD6), // Soft Champagne Gold container
    onPrimaryContainer = Color(0xFF2C220A),
    secondary = SuitCrimson,              // Authentic Card Red
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9E0CD),
    onSecondaryContainer = SuitOnyx,
    background = Color(0xFFF6F2EA),       // Warm Linen / Deck Ivory
    onBackground = SuitOnyx,
    surface = CardPaperWhite,             // Crisp Playing Card Face
    onSurface = SuitOnyx,
    surfaceVariant = Color(0xFFEDE6D8),
    onSurfaceVariant = Color(0xFF5A554C),
    error = SuitCrimson,
    onError = Color.White,
    outline = Color(0xFFD8CCB4),
    surfaceContainerLowest = CardPaperIvory,
    surfaceContainerLow = CardPaperIvory,
    surfaceContainer = CardPaperIvory,
    surfaceContainerHigh = CardPaperIvory,
    surfaceContainerHighest = Color(0xFFEDE6D8)
)

// MODEL 2: Pearl & Crimson Luxury - Bright pearl white backdrop, ruby red accents, jet black ink, gold crown
private val PearlCrimsonColors = lightColorScheme(
    primary = Color(0xFFB71C1C),          // Deep Ruby Crimson
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDECEC), // Rose Pearl tint
    onPrimaryContainer = Color(0xFF6E0E0E),
    secondary = SuitOnyx,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAECEF),
    onSecondaryContainer = SuitOnyx,
    background = Color(0xFFF4F5F7),       // Bright Pearl Gray-White
    onBackground = Color(0xFF111318),
    surface = CardPaperWhite,
    onSurface = Color(0xFF111318),
    surfaceVariant = Color(0xFFE8EAEE),
    onSurfaceVariant = Color(0xFF525866),
    error = Color(0xFFB71C1C),
    onError = Color.White,
    outline = Color(0xFFD5D9E0),
    surfaceContainerLowest = CardPaperWhite,
    surfaceContainerLow = CardPaperWhite,
    surfaceContainer = CardPaperWhite,
    surfaceContainerHigh = CardPaperWhite,
    surfaceContainerHighest = Color(0xFFE8EAEE)
)

// MODEL 3: Warm Diwan Linen & Emerald Trim - Light cream card table, royal emerald primary, gold & red card accents
private val WarmDiwanColors = lightColorScheme(
    primary = Color(0xFF0F5132),          // Royal Card-Table Emerald (Light Mode)
    onPrimary = Color(0xFFFFFDF9),
    primaryContainer = Color(0xFFE2F1EA), // Soft Mint-Sage highlight
    onPrimaryContainer = Color(0xFF093621),
    secondary = Color(0xFFB8860B),        // Antique Gold
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF7EED6),
    onSecondaryContainer = Color(0xFF4F3802),
    background = Color(0xFFF3EFE6),       // Warm Cream Table
    onBackground = Color(0xFF19241E),
    surface = CardPaperIvory,
    onSurface = Color(0xFF19241E),
    surfaceVariant = Color(0xFFE8E2D4),
    onSurfaceVariant = Color(0xFF4E5B54),
    error = SuitCrimson,
    onError = Color.White,
    outline = Color(0xFFCEC5B0),
    surfaceContainerLowest = CardPaperIvory,
    surfaceContainerLow = CardPaperIvory,
    surfaceContainer = CardPaperIvory,
    surfaceContainerHigh = CardPaperIvory,
    surfaceContainerHighest = Color(0xFFE8E2D4)
)

// OPTIONAL MODEL 4: Night Felt (Dark Mode)
private val NightFeltColors = darkColorScheme(
    primary = GoldLight,
    onPrimary = Color(0xFF07261E),
    primaryContainer = Color(0xFF114B3B),
    onPrimaryContainer = GoldLight,
    secondary = Color(0xFFE55353),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1B5A47),
    onSecondaryContainer = Color(0xFFFAF7F0),
    background = Color(0xFF07261E),
    onBackground = Color(0xFFFAF7F0),
    surface = Color(0xFF0B3B2E),
    onSurface = Color(0xFFFAF7F0),
    surfaceVariant = Color(0xFF134E3D),
    onSurfaceVariant = Color(0xFFB5C7C0),
    error = Color(0xFFE55353),
    onError = Color.White,
    outline = Color(0xFF286352),
    surfaceContainerLowest = Color(0xFF0B3B2E),
    surfaceContainerLow = Color(0xFF0B3B2E),
    surfaceContainer = Color(0xFF0B3B2E),
    surfaceContainerHigh = Color(0xFF0B3B2E),
    surfaceContainerHighest = Color(0xFF134E3D)
)

private val Baloo = FontFamily(
    Font(R.font.baloo_medium, FontWeight.Medium),
    Font(R.font.baloo_bold, FontWeight.Bold),
    Font(R.font.baloo_extrabold, FontWeight.ExtraBold)
)

private fun baloo(weight: FontWeight, size: Int, line: Int) = TextStyle(
    fontFamily = Baloo,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    fontFeatureSettings = "tnum"
)

private val LammaTypography = Typography(
    displaySmall = baloo(FontWeight.ExtraBold, 36, 44),
    headlineMedium = baloo(FontWeight.ExtraBold, 26, 36),
    headlineSmall = baloo(FontWeight.ExtraBold, 24, 32),
    titleLarge = baloo(FontWeight.Bold, 20, 28),
    titleMedium = baloo(FontWeight.Bold, 17, 24),
    titleSmall = baloo(FontWeight.Bold, 15, 22),
    bodyLarge = baloo(FontWeight.Medium, 16, 24),
    bodyMedium = baloo(FontWeight.Medium, 14, 21),
    bodySmall = baloo(FontWeight.Medium, 13, 19),
    labelLarge = baloo(FontWeight.Bold, 14, 20),
    labelMedium = baloo(FontWeight.Bold, 13, 18),
    labelSmall = baloo(FontWeight.Bold, 12, 16)
)

fun lammaPalette(themePreset: ThemePreset): Pair<ColorScheme, LammaExtendedColors> {
    val scheme = when (themePreset) {
        ThemePreset.ROYAL_IVORY -> RoyalIvoryColors
        ThemePreset.PEARL_CRIMSON -> PearlCrimsonColors
        ThemePreset.WARM_DIWAN -> WarmDiwanColors
        ThemePreset.NIGHT_FELT -> NightFeltColors
    }

    val extended = when (themePreset) {
        ThemePreset.ROYAL_IVORY -> LammaExtendedColors(
            cardFace = CardPaperWhite,
            cardInnerBorder = Color(0xFFE4D5B2),
            suitRed = SuitCrimson,
            suitBlack = SuitOnyx,
            goldAccent = GoldInk,
            positive = PositiveGreen,
            negative = SuitCrimson,
            felt = Color(0xFF1F5A45),
            feltEdge = Color(0xFF6B4A2B),
            onFelt = Color(0xFFF3EAD6),
            isDark = false,
            statusBand = Color(0xFF17402F)
        )
        ThemePreset.PEARL_CRIMSON -> LammaExtendedColors(
            cardFace = CardPaperWhite,
            cardInnerBorder = Color(0xFFF0C6C6),
            suitRed = Color(0xFFB71C1C),
            suitBlack = Color(0xFF111318),
            goldAccent = GoldInk,
            positive = PositiveGreen,
            negative = SuitCrimson,
            felt = Color(0xFF7A1620),
            feltEdge = Color(0xFF6B4A2B),
            onFelt = Color(0xFFF3EAD6),
            isDark = false,
            statusBand = Color(0xFF5C0F17)
        )
        ThemePreset.WARM_DIWAN -> LammaExtendedColors(
            cardFace = CardPaperIvory,
            cardInnerBorder = Color(0xFFC4D8CC),
            suitRed = SuitCrimson,
            suitBlack = Color(0xFF16241D),
            goldAccent = GoldInk,
            positive = PositiveGreen,
            negative = SuitCrimson,
            felt = Color(0xFF0F5132),
            feltEdge = Color(0xFF6B4A2B),
            onFelt = Color(0xFFF3EAD6),
            isDark = false,
            statusBand = Color(0xFF0A3A24)
        )
        ThemePreset.NIGHT_FELT -> LammaExtendedColors(
            cardFace = Color(0xFF0E4133),
            cardInnerBorder = Color(0xFF286855),
            suitRed = Color(0xFFFF6B6B),
            suitBlack = Color(0xFFF5EFE0),
            goldAccent = GoldLight,
            positive = Color(0xFF6FDCA4),
            negative = Color(0xFFFF9A94),
            felt = Color(0xFF155A45),
            feltEdge = Color(0xFFB08A3E),
            onFelt = Color(0xFFF3EAD6),
            isDark = true,
            statusBand = Color(0xFF010705)
        )
    }

    return scheme to extended
}

@Composable
fun LammaTheme(
    themePreset: ThemePreset = ThemePreset.ROYAL_IVORY,
    content: @Composable () -> Unit
) {
    val (scheme, extended) = remember(themePreset) { lammaPalette(themePreset) }
    CompositionLocalProvider(LocalLammaColors provides extended) {
        MaterialTheme(
            colorScheme = scheme,
            typography = LammaTypography,
            content = content
        )
    }
}
