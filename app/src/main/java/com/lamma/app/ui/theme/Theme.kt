package com.lamma.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lamma.app.data.preferences.ThemeMode

val EmeraldDeep = Color(0xFF07261E)
val EmeraldFelt = Color(0xFF0B3B2E)
val EmeraldCard = Color(0xFF114B3B)
val GoldPrimary = Color(0xFFD4AF37)
val GoldLight = Color(0xFFE5C76B)
val IvoryBg = Color(0xFFFAF7F0)
val IvorySurface = Color(0xFFFFFFFF)
val SlateInk = Color(0xFF14211D)
val CrimsonAccent = Color(0xFFC0392B)
val PositiveGreen = Color(0xFF2ECC71)
val MutedTextDark = Color(0xFFB5C7C0)
val MutedTextLight = Color(0xFF52635D)

private val LammaDarkColors = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldCard,
    onPrimaryContainer = GoldLight,
    secondary = GoldLight,
    onSecondary = EmeraldDeep,
    background = EmeraldDeep,
    onBackground = IvoryBg,
    surface = EmeraldFelt,
    onSurface = IvoryBg,
    surfaceVariant = EmeraldCard,
    onSurfaceVariant = MutedTextDark,
    error = CrimsonAccent,
    onError = Color.White,
    outline = Color(0xFF286352)
)

private val LammaLightColors = lightColorScheme(
    primary = EmeraldFelt,
    onPrimary = IvoryBg,
    primaryContainer = Color(0xFFE1F0EA),
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldPrimary,
    onSecondary = EmeraldDeep,
    background = IvoryBg,
    onBackground = SlateInk,
    surface = IvorySurface,
    onSurface = SlateInk,
    surfaceVariant = Color(0xFFF0ECE1),
    onSurfaceVariant = MutedTextLight,
    error = CrimsonAccent,
    onError = Color.White,
    outline = Color(0xFFD2CBB8)
)

private val LammaTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
)

@Composable
fun LammaTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (useDark) LammaDarkColors else LammaLightColors,
        typography = LammaTypography,
        content = content
    )
}
