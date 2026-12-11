package com.lamma.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lamma.app.data.preferences.ThemePreset

// Authentic Playing Card Colors (Always Crisp & Recognizable)
val CardPaperWhite = Color(0xFFFFFFFF)
val CardPaperIvory = Color(0xFFFFFDF8)
val SuitCrimson = Color(0xFFC62828)     // Authentic Hearts & Diamonds Ruby Red
val SuitOnyx = Color(0xFF181A1F)        // Authentic Spades & Clubs Deep Black
val GoldPrimary = Color(0xFFC59B27)     // Luxury Matte Gold Trim
val GoldLight = Color(0xFFE6C86E)
val CrimsonAccent = Color(0xFFC62828)
val PositiveGreen = Color(0xFF1B8A5A)

data class LammaExtendedColors(
    val cardFace: Color,
    val cardInnerBorder: Color,
    val suitRed: Color,
    val suitBlack: Color,
    val goldAccent: Color,
    val watermarkAlpha: Float,
    val isDark: Boolean
)

val LocalLammaColors = staticCompositionLocalOf {
    LammaExtendedColors(
        cardFace = CardPaperWhite,
        cardInnerBorder = Color(0xFFE5D8B8),
        suitRed = SuitCrimson,
        suitBlack = SuitOnyx,
        goldAccent = GoldPrimary,
        watermarkAlpha = 0.08f,
        isDark = false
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
    secondaryContainer = Color(0xFFFCE8E8),
    onSecondaryContainer = Color(0xFF7A1414),
    background = Color(0xFFF6F2EA),       // Warm Linen / Deck Ivory
    onBackground = SuitOnyx,
    surface = CardPaperWhite,             // Crisp Playing Card Face
    onSurface = SuitOnyx,
    surfaceVariant = Color(0xFFEDE6D8),
    onSurfaceVariant = Color(0xFF5A554C),
    error = SuitCrimson,
    onError = Color.White,
    outline = Color(0xFFD8CCB4)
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
    outline = Color(0xFFD5D9E0)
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
    outline = Color(0xFFCEC5B0)
)

// OPTIONAL MODEL 4: Night Felt (Dark Mode)
private val NightFeltColors = darkColorScheme(
    primary = GoldLight,
    onPrimary = Color(0xFF07261E),
    primaryContainer = Color(0xFF114B3B),
    onPrimaryContainer = GoldLight,
    secondary = Color(0xFFE55353),
    onSecondary = Color.White,
    background = Color(0xFF07261E),
    onBackground = Color(0xFFFAF7F0),
    surface = Color(0xFF0B3B2E),
    onSurface = Color(0xFFFAF7F0),
    surfaceVariant = Color(0xFF134E3D),
    onSurfaceVariant = Color(0xFFB5C7C0),
    error = Color(0xFFE55353),
    onError = Color.White,
    outline = Color(0xFF286352)
)

private val LammaTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp)
)

@Composable
fun LammaTheme(
    themePreset: ThemePreset = ThemePreset.ROYAL_IVORY,
    content: @Composable () -> Unit
) {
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
            goldAccent = Color(0xFFB8891E),
            watermarkAlpha = 0.08f,
            isDark = false
        )
        ThemePreset.PEARL_CRIMSON -> LammaExtendedColors(
            cardFace = CardPaperWhite,
            cardInnerBorder = Color(0xFFF0C6C6),
            suitRed = Color(0xFFB71C1C),
            suitBlack = Color(0xFF111318),
            goldAccent = Color(0xFFC59B27),
            watermarkAlpha = 0.08f,
            isDark = false
        )
        ThemePreset.WARM_DIWAN -> LammaExtendedColors(
            cardFace = CardPaperIvory,
            cardInnerBorder = Color(0xFFC4D8CC),
            suitRed = SuitCrimson,
            suitBlack = Color(0xFF16241D),
            goldAccent = Color(0xFFB08415),
            watermarkAlpha = 0.09f,
            isDark = false
        )
        ThemePreset.NIGHT_FELT -> LammaExtendedColors(
            cardFace = Color(0xFF0E4133),
            cardInnerBorder = Color(0xFF286855),
            suitRed = Color(0xFFFF6B6B),
            suitBlack = Color(0xFFF5EFE0),
            goldAccent = GoldLight,
            watermarkAlpha = 0.10f,
            isDark = true
        )
    }

    CompositionLocalProvider(LocalLammaColors provides extended) {
        MaterialTheme(
            colorScheme = scheme,
            typography = LammaTypography,
            content = content
        )
    }
}
