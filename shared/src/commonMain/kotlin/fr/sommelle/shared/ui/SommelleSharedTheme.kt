package fr.sommelle.shared.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Palette partagée Pilmil « Carnet de terrain × Objet-Outil », identique à Android. */
object SharedColors {
    val LightBg = Color(0xFFF9F8F6)
    val LightSurface = Color(0xFFFFFFFF)
    val LightContainer = Color(0xFFE9ECF5)
    val LightSurfaceVariant = Color(0xFFF1EFEA)
    val LightInk = Color(0xFF141413)
    val LightInkMuted = Color(0xFF52524E)
    val LightAccent = Color(0xFF2F3A6B)
    val LightBorder = Color(0xFF73716B)
    val LightDivider = Color(0xFFD8D6D0)
    val LightError = Color(0xFF9E2A2B)

    val DarkBg = Color(0xFF111110)
    val DarkSurface = Color(0xFF1A1917)
    val DarkContainer = Color(0xFF262420)
    val DarkInk = Color(0xFFF2F0EB)
    val DarkInkMuted = Color(0xFFB8B4AA)
    val DarkAccent = Color(0xFFD4A56A)
    val DarkBorder = Color(0xFF8A867C)
    val DarkDivider = Color(0xFF2E2C27)
    val DarkError = Color(0xFFE07A5F)
}

private val LightScheme = lightColorScheme(
    primary = SharedColors.LightAccent,
    onPrimary = SharedColors.LightBg,
    primaryContainer = SharedColors.LightContainer,
    onPrimaryContainer = SharedColors.LightAccent,
    secondary = SharedColors.LightAccent,
    onSecondary = SharedColors.LightBg,
    background = SharedColors.LightBg,
    onBackground = SharedColors.LightInk,
    surface = SharedColors.LightSurface,
    onSurface = SharedColors.LightInk,
    surfaceVariant = SharedColors.LightSurfaceVariant,
    onSurfaceVariant = SharedColors.LightInkMuted,
    outline = SharedColors.LightBorder,
    outlineVariant = SharedColors.LightDivider,
    error = SharedColors.LightError,
    onError = SharedColors.LightSurface,
)

private val DarkScheme = darkColorScheme(
    primary = SharedColors.DarkAccent,
    onPrimary = SharedColors.DarkBg,
    primaryContainer = SharedColors.DarkContainer,
    onPrimaryContainer = SharedColors.DarkInk,
    secondary = SharedColors.DarkAccent,
    onSecondary = SharedColors.DarkBg,
    background = SharedColors.DarkBg,
    onBackground = SharedColors.DarkInk,
    surface = SharedColors.DarkSurface,
    onSurface = SharedColors.DarkInk,
    surfaceVariant = SharedColors.DarkContainer,
    onSurfaceVariant = SharedColors.DarkInkMuted,
    outline = SharedColors.DarkBorder,
    outlineVariant = SharedColors.DarkDivider,
    error = SharedColors.DarkError,
    onError = SharedColors.DarkBg,
)

private val SharedTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 48.sp, lineHeight = 56.sp, fontFeatureSettings = "tnum"),
    displayMedium = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp, fontFeatureSettings = "tnum"),
    displaySmall = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp, fontFeatureSettings = "tnum"),
    headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 33.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp, fontFeatureSettings = "tnum"),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.08.em,
        fontFeatureSettings = "tnum",
    ),
)

private val SharedShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp),
)

@Composable
fun SommelleSharedTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = SharedTypography,
        shapes = SharedShapes,
        content = content,
    )
}
